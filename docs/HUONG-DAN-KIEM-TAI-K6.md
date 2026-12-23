# Hướng dẫn kiểm tải bằng k6 trên Kaggle

Cách chạy lại các hồ sơ `LT-01` đến `LT-05`. Kết quả đã đo nằm ở [Báo cáo kiểm thử, Mục 6](BAO-CAO-KIEM-THU.md#6-kiểm-tải).

## 1. Kiến trúc phát tải từ Kaggle vào hệ thống NCKH

Kaggle Notebook cung cấp miễn phí môi trường Linux 4 vCPU / 30 GB RAM có kết nối Internet đầu ra, dùng làm máy phát tải riêng để không tranh CPU, RAM với Docker trên máy cá nhân:

```text
[Kaggle Notebook (k6 Load Generator)]
          │  HTTPS (TLS 1.3)
          ▼
[Cloudflare Quick Tunnel / Public Server URL]
          │  HTTP/HTTPS nội bộ
          ▼
[Docker Stack: Spring Boot (nckh-demo) + MySQL 8.0 + ClamAV + WireMock]
```

**Bước chuẩn bị trước khi mở Kaggle:**
1. Trên máy chạy hệ thống, khởi động stack QA (dùng `compose.mock-clamav.yml` nếu máy giới hạn RAM khi kéo tải 500 CCU, hoặc giữ ClamAV thật khi đo upload thực tế):
   ```bash
   cd nckh-demo
   docker compose -p nckh-load up -d --build
   ```
2. Mở đường hầm HTTPS công khai bằng Cloudflare Tunnel (miễn phí, không cần tài khoản) hoặc đường hầm SSH dự phòng nếu `trycloudflare.com` bị lỗi DNS (`NXDOMAIN`):
   ```bash
   # Cách 1: Cloudflare Quick Tunnel (cài 1 lần: winget install Cloudflare.cloudflared)
   cloudflared tunnel --url http://localhost:8080

   # Cách 2 (dự phòng khi trycloudflare.com trả NXDOMAIN, không cần cài thêm phần mềm):
   # Dùng serveo.net qua OpenSSH có sẵn trên Windows/macOS/Linux (chịu tải tốt >= 150 VUs).
   # Lưu ý: phiên ẩn danh hết hạn sau 10 phút; mở ngay trước khi chạy Cell 1 hoặc thêm SSH key miễn phí tại https://console.serveo.net/ssh/keys.
   ssh -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -R 80:127.0.0.1:8080 serveo.net

   # Cách 3 (khi mạng chặn cổng 22, hạn 60 phút, phù hợp smoke/upload; >= 150 VUs gói free có thể reset TCP):
   ssh -p 443 -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -R0:127.0.0.1:8080 a.pinggy.io
   ```
   Sao chép đường dẫn HTTPS nhận được (`https://<subdomain>.trycloudflare.com`, `https://<id>.serveousercontent.com` hoặc `https://<id>.free.pinggy.net`) để điền vào biến `BASE_URL` trên Kaggle. Trước khi chạy Kaggle, có thể kiểm nhanh `curl -sS <BASE_URL>/actuator/health` trả `{"status":"UP"}`.
3. Tạo Notebook mới trên [kaggle.com/code](https://www.kaggle.com/code) → mở bảng phải **Notebook Options** → bật **Internet: ON** (Accelerator để **None / CPU** là đủ).

## 2. Danh mục 05 Hồ sơ Kiểm tải (`LT-01` đến `LT-05`)

| Mã hồ sơ | Biến `PROFILE` | Mức tải (VUs / Thời lượng) | Chỉ tiêu NFR đối chiếu (`Supplementary Spec` Mục 5) |
| :--- | :--- | :--- | :--- |
| **LT-01** | `smoke` | `10 VUs` trong `30s` | Xác nhận kết nối tunnel, CSRF + cookie phiên 5 tài khoản SV, `http_req_failed == 0%`. |
| **LT-02** | `standard_150` | Ramp `0 → 50 → 120 → 150 → 0 VUs` (`3 phút`) | **Tải chuẩn 100–150 CCU:** `P95 xem danh sách/bảng điểm < 1500 ms`, `P95 tìm kiếm/lọc đa tiêu chí < 2000 ms`, `error < 1%`. |
| **LT-03** | `peak_500` | Ramp `0 → 150 → 350 → 500 → 0 VUs` (`4 phút`) | **Đỉnh cao điểm ≥ 500 CCU:** không sập dịch vụ (`5xx < 1%`), thông lượng đạt **`≥ 250 yêu cầu tra cứu/phút`** và **`≥ 100 giao dịch/phút`**. |
| **LT-04** | `spike_500` | Bùng nổ mở ca đăng ký: `20 → 500 VUs` trong `20s`, giữ `60s`, giảm `20s` | Kiểm chứng chống nghẽn cổ chai HikariCP/Tomcat và tự hồi phục độ trễ sau đột biến. |
| **LT-05** | `upload_50mb` | `10 VUs` tuần tự tải lên/tải xuống tệp mẫu (`5 MB` CV & `20–50 MB` báo cáo) | **SLA tệp ≤ 50 MB:** `P95 upload/download < 10000 ms` *(khuyến nghị đo trên mạng LAN/VPS tốc độ cao để tránh giới hạn băng thông upload gia đình/tunnel)*. |

---

## 3. Mã nguồn Kaggle Notebook (Copy-paste chạy tuần tự 05 Cell)

### Cell 1: Cài đặt `k6` trên Kaggle và kiểm tra `/actuator/health`

```python
import os, subprocess, urllib.request, json

# === CẤU HÌNH ĐỊA CHỈ HỆ THỐNG ĐÍCH (thay bằng URL Cloudflare Tunnel hoặc Server của bạn) ===
os.environ["BASE_URL"] = "https://YOUR-TUNNEL-SUBDOMAIN.trycloudflare.com"
os.environ["DEMO_PASSWORD"] = "Demo@123456"

# Tải và cài Grafana k6 vào /tmp/bin (không đóng gói tệp nhị phân 61 MB vào Kaggle output)
!mkdir -p /tmp/bin /kaggle/working/results
!curl -sSL https://github.com/grafana/k6/releases/download/v0.54.0/k6-v0.54.0-linux-amd64.tar.gz \
  | tar -xz -C /tmp/bin --strip-components=1 k6-v0.54.0-linux-amd64/k6
!chmod +x /tmp/bin/k6
!/tmp/bin/k6 version

# Kiểm tra hệ thống đích đang UP
health_url = os.environ["BASE_URL"].rstrip("/") + "/actuator/health"
req = urllib.request.Request(health_url, headers={"User-Agent": "nckh-kaggle-k6"})
with urllib.request.urlopen(req, timeout=15) as resp:
    body = json.loads(resp.read().decode())
    print("Health Check:", resp.status, body)
    assert resp.status == 200 and body.get("status") == "UP", "Backend chưa sẵn sàng!"
```

### Cell 2: Tải script k6

```python
!curl -sSL https://raw.githubusercontent.com/cuongpluss11/BTL_ooad_group1/main/nckh-demo/scripts/nckh-sla-k6.js \
  -o /kaggle/working/nckh-sla-k6.js
```

Mã nguồn nằm ở [`nckh-sla-k6.js`](../nckh-demo/scripts/nckh-sla-k6.js).

### Cell 3: Chạy tuần tự các hồ sơ kiểm tải và xuất báo cáo JSON/CSV

```python
import os, subprocess, gzip, shutil

K6 = "/tmp/bin/k6"
SCRIPT = "/kaggle/working/nckh-sla-k6.js"
OUT_DIR = "/kaggle/working/results"

def run_profile(profile_name, extra_env=None):
    env = os.environ.copy()
    env["PROFILE"] = profile_name
    if extra_env:
        env.update(extra_env)
    summary_file = f"{OUT_DIR}/{profile_name}_summary.json"
    csv_tmp = f"/tmp/{profile_name}_raw.csv"
    csv_gz = f"{OUT_DIR}/{profile_name}_raw.csv.gz"
    cmd = [
        K6, "run",
        "--summary-export", summary_file,
        "--out", f"csv={csv_tmp}",
        SCRIPT
    ]
    print(f"\n================ RUNNING PROFILE: {profile_name} ================")
    res = subprocess.run(cmd, env=env)
    print(f"Exit code ({profile_name}): {res.returncode} (0 = đạt toàn bộ threshold)")
    if os.path.exists(csv_tmp):
        with open(csv_tmp, "rb") as f_in, gzip.open(csv_gz, "wb", compresslevel=6) as f_out:
            shutil.copyfileobj(f_in, f_out)
        os.remove(csv_tmp)
        print(f"Saved {csv_gz} ({os.path.getsize(csv_gz)/1024/1024:.2f} MB)")

# 1. Smoke test xác nhận thông luồng
run_profile("smoke")

# 2. Tải chuẩn SLA (100 - 150 CCU)
run_profile("standard_150")

# 3. Tải đỉnh cao điểm (500 CCU)
run_profile("peak_500")

# 4. Kiểm thử tải lên tệp CV 4.5 MB (bật UPLOAD_MB="4.5" theo ngưỡng CV <= 5 MB)
run_profile("upload_50mb", {"UPLOAD_MB": "4.5"})
```

### Cell 4: Tự động tổng hợp bảng Đạt/Không đạt SLA và vẽ biểu đồ báo cáo trên Kaggle

```python
import json, glob, os
import pandas as pd
import matplotlib.pyplot as plt

OUT_DIR = "/kaggle/working/results"

def metric_val(summary, name, key):
    return summary.get("metrics", {}).get(name, {}).get(key, None)

rows = []
for path in sorted(glob.glob(f"{OUT_DIR}/*_summary.json")):
    prof = os.path.basename(path).replace("_summary.json", "")
    with open(path) as f:
        s = json.load(f)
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
        sla_pass = sla_pass and (p95_list is not None and p95_list < 1500) and (p95_search is not None and p95_search < 2000)
    elif prof == "upload_50mb":
        sla_pass = sla_pass and (p95_upload is not None and p95_upload < 10000)

    rows.append({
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
        "SLA": "ĐẠT" if sla_pass else "KHÔNG ĐẠT"
    })

df_summary = pd.DataFrame(rows)
display(df_summary)
df_summary.to_csv(f"{OUT_DIR}/nckh_sla_report.csv", index=False)

# Vẽ biểu đồ P95 Latency theo thời gian cho standard_150 và peak_500
fig, axes = plt.subplots(1, 2, figsize=(15, 5))
for ax, prof, sla_line in zip(axes, ["standard_150", "peak_500"], [1500, 2000]):
    csv_path = f"{OUT_DIR}/{prof}_raw.csv"
    if not os.path.exists(csv_path):
        csv_path = f"{OUT_DIR}/{prof}_raw.csv.gz"
    if not os.path.exists(csv_path):
        ax.set_title(f"{prof} (chưa có dữ liệu)")
        continue
    raw = pd.read_csv(csv_path, usecols=["metric_name", "timestamp", "metric_value"])
    dur = raw[raw["metric_name"] == "http_req_duration"].copy()
    dur["sec"] = (dur["timestamp"] - dur["timestamp"].min()) // 5 * 5
    agg = dur.groupby("sec")["metric_value"].agg(
        p50=lambda x: x.quantile(0.50),
        p95=lambda x: x.quantile(0.95)
    ).reset_index()
    ax.plot(agg["sec"], agg["p50"], label="P50 (ms)", color="#1f77b4")
    ax.plot(agg["sec"], agg["p95"], label="P95 (ms)", color="#d62728")
    ax.axhline(sla_line, linestyle="--", color="#2ca02c", label=f"Ngưỡng SLA ({sla_line} ms)")
    ax.set_title(f"Độ trễ HTTP — {prof}")
    ax.set_xlabel("Thời gian (giây)")
    ax.set_ylabel("Độ trễ (ms)")
    ax.grid(True, alpha=0.3)
    ax.legend()

plt.tight_layout()
plt.savefig(f"{OUT_DIR}/nckh_k6_latency_charts.png", dpi=180)
plt.show()
```

### Cell 5: Giám sát & tinh chỉnh phía máy chủ khi chạy `500 CCU`

Chạy song song trên máy chủ Docker trong lúc Kaggle phát tải để ghi nhận CPU, RAM và kết nối MySQL:

```bash
# Theo dõi tài nguyên container theo thời gian thực
docker stats --format "table {{.Name}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.NetIO}}"

# Kiểm tra không có lỗi 500 hoặc timeout kết nối HikariCP trong log backend
docker compose -p nckh-load logs --tail 200 backend | grep -E "ERROR|Hikari|Exception|500" || echo "Không có lỗi nghiêm trọng"
```

**Lưu ý kỹ thuật khi kiểm tải qua Kaggle:**
- **Phân biệt độ trễ mạng tunnel và độ trễ xử lý máy chủ:** Cloudflare Tunnel thêm khoảng `30–120 ms` RTT từ cụm Kaggle (US) về máy đặt tại Việt Nam; khi báo cáo nên ghi rõ cả kết quả đo từ Kaggle (mô phỏng người dùng qua Internet) và kết quả đo nội mạng Docker (`k6 run /scripts/load-test.js`) để thấy rõ độ trễ thuần của backend.
- **Tránh tự kích hoạt cơ chế khóa tài khoản (`NFR-05`):** Không dùng mật khẩu sai trong kịch bản `k6` vì 5 lần sai trong 5 phút từ cùng IP Kaggle sẽ khóa tài khoản trong 30 phút.
- **Đo tệp 50 MB (`LT-05`):** Với băng thông upload gia đình qua tunnel miễn phí, 10 luồng × 50 MB có thể nghẽn đường truyền Internet chứ không phải nghẽn Spring Boot; nên chạy thử với `UPLOAD_MB=4.5` qua tunnel trước, còn bài `50 MB` chạy trên VPS/LAN nội bộ cùng mạng Docker.
- **Tinh chỉnh khi kéo 500 CCU:** Nếu quan sát `HikariPool` chờ kết nối ở đỉnh 500 VUs, kiểm tra `spring.datasource.hikari.maximum-pool-size` (mặc định `30`) và `server.tomcat.threads.max` (mặc định `200`).
- **Tránh tunnel làm sai số đo:** `localhost.run` miễn phí tự chèn trễ khi bận nên không dùng để đo.
