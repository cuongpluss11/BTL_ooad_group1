"""Tổng hợp kết quả k6 từ docs/kiem-thu/evidence/member-*/k6/ thành CSV & biểu đồ PNG.

Chạy sau khi tất cả thành viên (kể cả member-dung LT-03 peak_500) đã gộp vào main:
    python -X utf8 scripts/aggregate-k6-duyanh.py
"""

import argparse
import gzip
import json
from pathlib import Path


def metric_val(summary, name, key):
    return summary.get("metrics", {}).get(name, {}).get(key)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--evidence", default="docs/kiem-thu/evidence")
    parser.add_argument("--out", default="docs/kiem-thu/evidence/kaggle-k6-summary")
    args = parser.parse_args()

    import matplotlib.pyplot as plt
    import pandas as pd

    evidence_dir = Path(args.evidence)
    out_dir = Path(args.out)
    out_dir.mkdir(parents=True, exist_ok=True)

    rows = []
    raw_by_profile = {}
    for path in sorted(evidence_dir.glob("member-*/k6/*_summary.json")):
        member = path.parents[1].name
        prof = path.name.replace("_summary.json", "")
        s = json.loads(path.read_text(encoding="utf-8"))
        reqs = metric_val(s, "http_reqs", "count") or 0
        rps = metric_val(s, "http_reqs", "rate") or 0
        err_rate = (metric_val(s, "http_req_failed", "value") or 0) * 100
        p50 = metric_val(s, "http_req_duration", "med")
        p95 = metric_val(s, "http_req_duration", "p(95)")
        p99 = metric_val(s, "http_req_duration", "p(99)")
        p95_list = metric_val(s, "nckh_list_duration", "p(95)")
        p95_search = metric_val(s, "nckh_search_duration", "p(95)")
        p95_upload = metric_val(s, "nckh_upload_duration", "p(95)")
        search_rpm = (metric_val(s, "nckh_search_requests", "rate") or 0) * 60
        tx_rpm = (metric_val(s, "nckh_biz_tx_requests", "rate") or 0) * 60

        sla_pass = err_rate < 1.0
        if prof == "standard_150":
            sla_pass = (
                sla_pass
                and (p95_list is not None and p95_list < 1500)
                and (p95_search is not None and p95_search < 2000)
            )
        elif prof.startswith("upload_"):
            sla_pass = sla_pass and (p95_upload is not None and p95_upload < 10000)

        rows.append(
            {
                "Thành viên": member,
                "Hồ sơ": prof,
                "Tổng Req": int(reqs),
                "RPS": round(rps, 1),
                "Tra cứu/phút": round(search_rpm, 1),
                "GD/phút": round(tx_rpm, 1),
                "Lỗi (%)": round(err_rate, 3),
                "P50 (ms)": round(p50, 1) if p50 else None,
                "P95 chung (ms)": round(p95, 1) if p95 else None,
                "P99 (ms)": round(p99, 1) if p99 else None,
                "P95 Danh sách (ms)": round(p95_list, 1) if p95_list else None,
                "P95 Tìm kiếm (ms)": round(p95_search, 1) if p95_search else None,
                "P95 Upload (ms)": round(p95_upload, 1) if p95_upload else None,
                "SLA": "ĐẠT" if sla_pass else "KHÔNG ĐẠT",
            }
        )
        gz_path = path.with_name(f"{prof}_raw.csv.gz")
        csv_path = path.with_name(f"{prof}_raw.csv")
        if gz_path.exists():
            raw_by_profile.setdefault(prof, gz_path)
        elif csv_path.exists():
            raw_by_profile.setdefault(prof, csv_path)

    df_summary = pd.DataFrame(rows)
    df_summary.to_csv(out_dir / "nckh_sla_report.csv", index=False, encoding="utf-8-sig")

    fig, axes = plt.subplots(1, 2, figsize=(15, 5))
    for ax, prof, sla_line in zip(axes, ["standard_150", "peak_500"], [1500, 2000]):
        src = raw_by_profile.get(prof)
        if not src:
            ax.set_title(f"{prof} (chưa có dữ liệu)")
            continue
        if src.suffix == ".gz":
            with gzip.open(src, "rt", encoding="utf-8") as fh:
                raw = pd.read_csv(fh, usecols=["metric_name", "timestamp", "metric_value"])
        else:
            raw = pd.read_csv(src, usecols=["metric_name", "timestamp", "metric_value"])
        dur = raw[raw["metric_name"] == "http_req_duration"].copy()
        dur["sec"] = (dur["timestamp"] - dur["timestamp"].min()) // 5 * 5
        agg = (
            dur.groupby("sec")["metric_value"]
            .agg(
                p50=lambda x: x.quantile(0.50),
                p95=lambda x: x.quantile(0.95),
            )
            .reset_index()
        )
        ax.plot(agg["sec"], agg["p50"], label="P50 (ms)", color="#1f77b4")
        ax.plot(agg["sec"], agg["p95"], label="P95 (ms)", color="#d62728")
        ax.axhline(sla_line, linestyle="--", color="#2ca02c", label=f"Ngưỡng SLA ({sla_line} ms)")
        ax.set_title(f"Độ trễ HTTP — {prof}")
        ax.set_xlabel("Thời gian (giây)")
        ax.set_ylabel("Độ trễ (ms)")
        ax.grid(True, alpha=0.3)
        ax.legend()

    plt.tight_layout()
    plt.savefig(out_dir / "nckh_k6_latency_charts.png", dpi=180)
    print(df_summary.to_string(index=False))


if __name__ == "__main__":
    main()
