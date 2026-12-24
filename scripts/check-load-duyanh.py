"""RCV-05 k6 (Tạ Duy Anh): chạy load-test.js nội mạng (150 & 500 VUs) và tải PDF 10 MB / 45 MB qua ClamAV thật.

python -X utf8 scripts/check-load-duyanh.py --project nckh-qa-duyanh --port 8185 --out docs/kiem-thu/evidence/member-duyanh/k6
"""

import argparse
import gzip
import json
import re
import shutil
import subprocess
import sys
import threading
import urllib.request
from collections import defaultdict
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
LOAD_TEST_JS = REPO / "scripts" / "load-test.js"

REPORT_UPLOAD_JS = r"""
import http from "k6/http";
import { check, sleep } from "k6";
import { Trend, Rate } from "k6/metrics";

const BASE_URL = (__ENV.BASE_URL || "http://backend:8080").replace(/\/$/, "");
const PASSWORD = __ENV.DEMO_PASSWORD || "Demo@123456";
const UPLOAD_MB = Number(__ENV.UPLOAD_MB || 10);
const ITERATIONS = Number(__ENV.ITERATIONS || 5);

const uploadDuration = new Trend("nckh_upload_duration", true);
const downloadDuration = new Trend("nckh_download_duration", true);
const appErrorRate = new Rate("nckh_error_rate");

export const options = {
  vus: 1,
  iterations: ITERATIONS,
  thresholds: {
    http_req_failed: ["rate<0.02"],
    nckh_upload_duration: ["p(95)<10000"],
    nckh_download_duration: ["p(95)<10000"],
    checks: ["rate>0.98"]
  },
  summaryTrendStats: ["avg", "min", "med", "p(90)", "p(95)", "p(99)", "max"]
};

function makePdf(sizeMb) {
  const targetLen = Math.max(2048, Math.floor(sizeMb * 1024 * 1024));
  const head =
    "%PDF-1.4\n" +
    "1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n" +
    "2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n" +
    "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 200 200]/Contents 4 0 R>>endobj\n" +
    "4 0 obj<</Length 26>>stream\n0 0 0 rg 10 10 20 20 re f\nendstream\nendobj\n";
  const tail = "%%EOF\n";
  const padLen = Math.max(0, targetLen - head.length - tail.length);
  const block = "%0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF\n";
  const body = block.repeat(Math.floor(padLen / block.length)) + "%" + "A".repeat(Math.max(0, (padLen % block.length) - 2)) + "\n";
  return head + body.slice(0, padLen) + tail;
}

const PDF_BYTES = makePdf(UPLOAD_MB);

export function setup() {
  const jar = new http.CookieJar();
  const csrfRes = http.get(`${BASE_URL}/api/v1/auth/csrf`, { jar });
  const xsrf = csrfRes.json("token");
  const loginRes = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    JSON.stringify({ username: "24020052", password: PASSWORD }),
    { jar, headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": xsrf } }
  );
  check(loginRes, { "setup login 200": (r) => r.status === 200 });
  const cookies = jar.cookiesForURL(`${BASE_URL}/api/v1/auth/login`);
  const session = cookies["NCKH_SESSION"][0];
  const xsrfAfter = cookies["XSRF-TOKEN"] ? cookies["XSRF-TOKEN"][0] : xsrf;
  return { session, xsrf: xsrfAfter };
}

export default function (data) {
  const headers = {
    Cookie: `NCKH_SESSION=${data.session}; XSRF-TOKEN=${data.xsrf}`,
    "X-CSRF-TOKEN": data.xsrf
  };
  const formData = {
    data: http.file(
      JSON.stringify({ reportType: "PERIODIC", phaseNumber: 1, note: `RCV-05 ${UPLOAD_MB}MB iter ${__ITER}` }),
      "data.json",
      "application/json"
    ),
    file: http.file(PDF_BYTES, `report_${UPLOAD_MB}mb_${__ITER}.pdf`, "application/pdf")
  };
  const up = http.post(`${BASE_URL}/api/v1/reports/topics/topic-report`, formData, { headers, timeout: "60s" });
  uploadDuration.add(up.timings.duration);
  const upOk = check(up, { [`POST report ${UPLOAD_MB}MB 201`]: (r) => r.status === 201 });
  appErrorRate.add(!upOk);

  if (upOk) {
    const reportId = up.json("id");
    const listRes = http.get(`${BASE_URL}/api/v1/reports`, { headers, timeout: "30s" });
    const items = listRes.status === 200 ? listRes.json() : [];
    const found = Array.isArray(items) ? items.find((x) => x.report_id === reportId) : null;
    if (found && found.attachment_file_id) {
      const dl = http.get(`${BASE_URL}/api/v1/reports/${reportId}/files/${found.attachment_file_id}`, { headers, timeout: "60s" });
      downloadDuration.add(dl.timings.duration);
      const dlOk = check(dl, { [`GET report ${UPLOAD_MB}MB 200`]: (r) => r.status === 200 });
      appErrorRate.add(!dlOk);
    }
  }
  sleep(0.5);
}
"""


def watch_containers(project, target, stop):
    names = [f"{project}-backend-1", f"{project}-mysql-1", f"{project}-clamav-1"]
    with open(target, "w", encoding="utf-8") as out:
        while not stop.is_set():
            out.write(subprocess.run(["docker", "stats", "--no-stream", *names], capture_output=True, text=True).stdout)
            stop.wait(2)


def run_k6_docker(network, out_dir, script_name, profile_label, env_map):
    summary_name = f"{profile_label}_summary.json"
    raw_name = f"{profile_label}_raw.csv"
    cmd = [
        "docker",
        "run",
        "--rm",
        "--network",
        network,
        "-v",
        f"{out_dir.resolve()}:/work",
    ]
    for k, v in env_map.items():
        cmd.extend(["-e", f"{k}={v}"])
    cmd.extend(
        [
            "grafana/k6:latest",
            "run",
            "--summary-export",
            f"/work/{summary_name}",
            "--out",
            f"csv=/work/{raw_name}",
            f"/work/{script_name}",
        ]
    )
    print(f"\n==> Running k6 profile: {profile_label} ({env_map})", flush=True)
    res = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    (out_dir / f"{profile_label}.log").write_text(res.stdout + "\n" + res.stderr, encoding="utf-8")
    raw_path = out_dir / raw_name
    gz_path = out_dir / f"{raw_name}.gz"
    if raw_path.exists():
        with open(raw_path, "rb") as src, gzip.open(gz_path, "wb", compresslevel=6) as dst:
            shutil.copyfileobj(src, dst)
        raw_path.unlink()
    summary_path = out_dir / summary_name
    summary = json.loads(summary_path.read_text(encoding="utf-8")) if summary_path.exists() else {}
    print(f"Exit code ({profile_label}): {res.returncode}", flush=True)
    return res.returncode, summary


def summarize(code, summary):
    m = summary.get("metrics", {})

    def gv(name, key):
        return m.get(name, {}).get(key)

    return {
        "exit_code": code,
        "http_reqs": gv("http_reqs", "count"),
        "http_req_rate": gv("http_reqs", "rate"),
        "http_req_failed": gv("http_req_failed", "value"),
        "checks_rate": gv("checks", "value"),
        "http_avg_ms": gv("http_req_duration", "avg"),
        "http_med_ms": gv("http_req_duration", "med"),
        "http_p95_ms": gv("http_req_duration", "p(95)"),
        "http_p99_ms": gv("http_req_duration", "p(99)"),
        "http_max_ms": gv("http_req_duration", "max"),
        "upload_p95_ms": gv("nckh_upload_duration", "p(95)"),
        "upload_max_ms": gv("nckh_upload_duration", "max"),
        "download_p95_ms": gv("nckh_download_duration", "p(95)"),
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--project", default="nckh-qa-duyanh")
    parser.add_argument("--port", default="8185")
    parser.add_argument("--out", default="docs/kiem-thu/evidence/member-duyanh/k6")
    parser.add_argument("--iters-10", default="5")
    parser.add_argument("--iters-45", default="5")
    args = parser.parse_args()

    out_dir = Path(args.out)
    out_dir.mkdir(parents=True, exist_ok=True)
    network = f"{args.project}_default"

    load_js_copy = out_dir / "load-test.js"
    load_js_copy.write_text(LOAD_TEST_JS.read_text(encoding="utf-8"), encoding="utf-8")
    report_js_path = out_dir / "nckh-report-upload-k6.js"
    report_js_path.write_text(REPORT_UPLOAD_JS, encoding="utf-8")

    stats_file = out_dir / "docker-stats.txt"
    stop = threading.Event()
    watcher = threading.Thread(target=watch_containers, args=(args.project, stats_file, stop))
    watcher.start()
    results = {}
    try:
        c150, s150 = run_k6_docker(
            network, out_dir, load_js_copy.name, "load_150", {"BASE_URL": "http://backend:8080", "TARGET_VUS": "150"}
        )
        results["load_150"] = summarize(c150, s150)

        c500, s500 = run_k6_docker(
            network, out_dir, load_js_copy.name, "load_500", {"BASE_URL": "http://backend:8080", "TARGET_VUS": "500"}
        )
        results["load_500"] = summarize(c500, s500)

        c10, s10 = run_k6_docker(
            network,
            out_dir,
            report_js_path.name,
            "upload_10mb",
            {"BASE_URL": "http://backend:8080", "UPLOAD_MB": "10", "ITERATIONS": args.iters_10},
        )
        results["upload_10mb"] = summarize(c10, s10)

        c45, s45 = run_k6_docker(
            network,
            out_dir,
            report_js_path.name,
            "upload_45mb",
            {"BASE_URL": "http://backend:8080", "UPLOAD_MB": "45", "ITERATIONS": args.iters_45},
        )
        results["upload_45mb"] = summarize(c45, s45)
    finally:
        stop.set()
        watcher.join()
        load_js_copy.unlink(missing_ok=True)
        report_js_path.unlink(missing_ok=True)

    with urllib.request.urlopen(f"http://127.0.0.1:{args.port}/actuator/health", timeout=15) as resp:
        results["health_after"] = json.loads(resp.read().decode())

    log = subprocess.run(
        ["docker", "logs", f"{args.project}-backend-1"],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    rows = (log.stdout + log.stderr).splitlines()
    results["backend_error_lines"] = sum(" ERROR " in r for r in rows)
    results["backend_hikari_errors"] = sum("Connection is not available" in r for r in rows)
    results["backend_500_lines"] = sum(" 500 " in r for r in rows)

    peak_cpu = defaultdict(float)
    for row in stats_file.read_text(encoding="utf-8").splitlines():
        found = re.match(r"\S+\s+(\S+)\s+([\d.]+)%", row)
        if found:
            peak_cpu[found[1]] = max(peak_cpu[found[1]], float(found[2]))
    results["peak_cpu_pct"] = dict(peak_cpu)

    (out_dir / "rcv05-load-raw.json").write_text(json.dumps(results, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(results, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
