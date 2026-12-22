"""LT-04 spike_500 (Hoàng Xuân Lực): chạy đúng kịch bản k6 của nhóm và tóm tắt theo từng mốc 10 giây.

    python scripts/check-load-luc.py --k6 k6 --out target/luc/k6
"""
import argparse
import csv
import gzip
import json
import os
import re
import shutil
import subprocess
import sys
import threading
import urllib.request
from collections import defaultdict
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
GUIDE = REPO / "docs" / "KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md"


def percentile(values, p):
    ordered = sorted(values)
    return ordered[max(0, -(-len(ordered) * p // 100) - 1)]


def watch_containers(project, target, stop):
    """Ghi docker stats liên tục trong lúc phát tải."""
    names = [f"{project}-backend-1", f"{project}-mysql-1"]
    with open(target, "w", encoding="utf-8") as out:
        while not stop.is_set():
            out.write(subprocess.run(["docker", "stats", "--no-stream", *names], capture_output=True, text=True).stdout)
            stop.wait(2)


def main(args):
    out = Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    # Lấy nguyên văn Cell 2 để số đo so được với các hồ sơ khác của nhóm.
    code = re.search(r"%%writefile [^\n]*nckh-sla-k6\.js\n(.*?)\n```", GUIDE.read_text(encoding="utf-8"), re.S).group(1)
    script = out / "nckh-sla-k6.js"
    script.write_text(code, encoding="utf-8")
    raw, summary = out / "spike_500_raw.csv", out / "spike_500_summary.json"
    stop = threading.Event()
    watcher = threading.Thread(target=watch_containers, args=(args.project, out / "docker-stats.txt", stop))
    watcher.start()
    try:
        result = subprocess.run([args.k6, "run", "--quiet", "--summary-export", str(summary), "--out", f"csv={raw}", str(script)],
                                env={**os.environ, "PROFILE": "spike_500", "BASE_URL": f"http://127.0.0.1:{args.port}"},
                                stdout=open(out / "k6.log", "w", encoding="utf-8"), stderr=subprocess.STDOUT)
    finally:
        stop.set()
        watcher.join()

    windows, users, first = defaultdict(lambda: [[], 0]), {}, None
    with open(raw, newline="", encoding="utf-8") as source:
        for row in csv.DictReader(source):
            stamp = int(row["timestamp"])
            first = first or stamp
            window = (stamp - first) // 10 * 10
            if row["metric_name"] == "http_req_duration":
                windows[window][0].append(float(row["metric_value"]))
            elif row["metric_name"] == "http_req_failed":
                windows[window][1] += float(row["metric_value"])
            elif row["metric_name"] == "vus":
                users[window] = max(users.get(window, 0), int(float(row["metric_value"])))
    with open(raw, "rb") as source, gzip.open(f"{raw}.gz", "wb", compresslevel=6) as target:
        shutil.copyfileobj(source, target)
    raw.unlink()
    script.unlink()

    metrics = json.loads(summary.read_text(encoding="utf-8"))["metrics"]
    time_, failed = metrics["http_req_duration"], metrics["http_req_failed"]
    lines = [f"Mã thoát k6: {result.returncode} (0 = đạt mọi ngưỡng trong kịch bản)",
             f"Tổng: {metrics['http_reqs']['count']} yêu cầu, {metrics['http_reqs']['rate']:.1f} yêu cầu/giây, lỗi {failed['value']:.3%}, "
             f"checks {metrics['checks']['value']:.3%}, trung vị {time_['med']:.0f} ms, p95 {time_['p(95)']:.0f} ms, p99 {time_['p(99)']:.0f} ms, "
             f"lớn nhất {time_['max']:.0f} ms",
             f"p95 danh sách {metrics['nckh_list_duration']['p(95)']:.0f} ms, tìm kiếm {metrics['nckh_search_duration']['p(95)']:.0f} ms",
             "giây | người dùng cao nhất | yêu cầu/giây | trung vị ms | p95 ms | lỗi"]
    for window, (values, errors) in sorted(windows.items()):
        if values:
            lines.append(f"{window}-{window + 10} | {users.get(window, 0)} | {len(values) / 10:.0f} | {percentile(values, 50):.0f} | "
                         f"{percentile(values, 95):.0f} | {errors:.0f}")
    with urllib.request.urlopen(f"http://127.0.0.1:{args.port}/actuator/health", timeout=15) as response:
        lines.append(f"Sau tải: /actuator/health trả {response.status} {json.loads(response.read())['status']}")
    log = subprocess.run(["docker", "logs", f"{args.project}-backend-1"], capture_output=True, text=True, encoding="utf-8", errors="replace")
    rows = (log.stdout + log.stderr).splitlines()
    lines.append(f"Log backend: {sum(' ERROR ' in row for row in rows)} dòng ERROR, "
                 f"{sum('Connection is not available' in row for row in rows)} lần hết kết nối Hikari")
    peak = defaultdict(float)
    for row in (out / "docker-stats.txt").read_text(encoding="utf-8").splitlines():
        found = re.match(r"\S+\s+(\S+)\s+([\d.]+)%", row)
        if found:
            peak[found[1]] = max(peak[found[1]], float(found[2]))
    lines.append("CPU cao nhất (100% là một nhân): " + ", ".join(f"{name} {value:.0f}%" for name, value in peak.items()))
    (out / "lt-04.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("\n".join(lines))
    return 0 if result.returncode in (0, 99) else 2


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--k6", default="k6")
    parser.add_argument("--project", default="nckh-qa-luc")
    parser.add_argument("--port", default="8182")
    parser.add_argument("--out", default="target/luc/k6")
    sys.exit(main(parser.parse_args()))
