# LT-05 `upload_50mb` của Lâm · 23/12/2026

## Bối cảnh

Chạy lại bằng [`check-load-lam.py`](../../../scripts/check-load-lam.py) và `grafana/k6:latest` trên mạng nội bộ Docker sạch (`nckh-qa-lam_default`, đích `http://backend:8080`) với **ClamAV thật** (`clamav/clamav:stable`, giới hạn `File size limit = 104.857.600 byte`), sau khi cập nhật `nckh.clamd-timeout-ms: ${CLAMD_TIMEOUT_MS:30000}` trong [`application.yml`](../../../src/main/resources/application.yml) và bọc `BufferedOutputStream`/`BufferedInputStream` (buffer `256 KB`) trong [`ClamAvScanClient.java`](../../../src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/ClamAvScanClient.java). Chưa chạy bài CV `4,5 MB` qua đường hầm Kaggle Web vì môi trường chưa cấu hình `~/.kaggle/kaggle.json`.

- Bài CV `4,5 MB` dùng nguyên văn kịch bản Cell 2 (`nckh-sla-k6.js`, `PROFILE=upload_50mb`, `UPLOAD_MB=4.5`, tối đa `10 VUs` trong `75s`).
- Bài báo cáo PDF `10 MB` và `45 MB` chạy tuần tự `1 VU × 5 lượt` qua `POST /api/v1/reports/topics/topic-report` và tải lại `GET /api/v1/reports/{id}/files/{file}`.

## Kết quả đo (sau tối ưu `ClamAvScanClient`)

| Hồ sơ | Quy mô | Tổng req | Tỉ lệ lỗi | Checks | Upload TB (ms) | Upload P95 (ms) | Upload Max (ms) | Download P95 (ms) | Exit code & SLA (`P95 < 10s`) |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| **`upload_50mb` (CV `4,5 MB`)** | `10 VUs / 75s` (`267` lượt, `1.202 MB` gửi) | 278 | **`0,000%`** | `100,00%` (272/272) | 619,9 | **1.507,5** | 2.707,4 | — | `0` (**Đạt**) |
| **`upload_10mb` (PDF `10 MB`)** | `1 VU × 5` lượt (`50 MB` gửi) | 17 | **`0,000%`** | `100,00%` (11/11) | 685,8 | **1.864,8** | 2.227,7 | **219,3** | `0` (**Đạt**) |
| **`upload_45mb` (PDF `45 MB`)** | `1 VU × 5` lượt (`225 MB` gửi) | 17 | **`0,000%`** | `100,00%` (11/11) | 6.082,9 | **11.079,4** | 12.292,6 | **2.119,4** | `99` (**Chưa đạt P95**, `0` lỗi) |

## So sánh trước và sau khi sửa `ClamAvScanClient`

| Hồ sơ | Tỉ lệ lỗi (trước → sau) | Upload TB (trước → sau) | Upload P95 (trước → sau) | Download P95 (trước → sau) |
| :--- | :--- | :--- | :--- | :--- |
| `upload_50mb` (CV `4,5 MB`) | `0,000%` → **`0,000%`** (`185` → `267` lượt) | `1.488,6 ms` → **`619,9 ms`** | `4.528,8 ms` → **`1.507,5 ms`** | — |
| `upload_10mb` (PDF `10 MB`) | `6,667% (1/15)` → **`0,000% (0/17)`** | `11.840,6 ms` → **`685,8 ms`** | `34.736,1 ms` → **`1.864,8 ms`** | `675,5 ms` → **`219,3 ms`** |
| `upload_45mb` (PDF `45 MB`) | `15,385% (2/13)` → **`0,000% (0/17)`** | `13.737,1 ms` → **`6.082,9 ms`** | `17.162,9 ms` → **`11.079,4 ms`** | `1.863,8 ms` → **`2.119,4 ms`** |

## Tài nguyên máy chủ & log

- Sau khi kết thúc đợt đo, `/actuator/health` trả `{"status":"UP"}`.
- Log `backend`: `0` dòng `ERROR`, `0` lỗi hết kết nối `Hikari`.
- Đỉnh CPU container trong [`docker-stats.txt`](docker-stats.txt) (`100%` tương đương 1 nhân):
  - `nckh-qa-lam-backend-1`: `204,92%` *(giảm từ `938,69%`)*
  - `nckh-qa-lam-mysql-1`: `125,55%` *(giảm từ `308,79%`)*
  - `nckh-qa-lam-clamav-1`: `191,90%` *(giảm từ `285,20%`)*

## Nhận xét sau sửa

1. Toàn bộ lỗi `503 SCANNER_UNAVAILABLE` giả đã được loại bỏ trên cả `10 MB` (`5/5` đạt `201`) và `45 MB` (`5/5` đạt `201`), tỉ lệ lỗi về `0,000%` và checks đạt `100,00%` ở cả 03 hồ sơ.
2. `upload_50mb` (CV `4,5 MB`) tăng thông lượng `+44%` (`185` → `267` lượt), P95 giảm `3,0×` (`4,53 s` → `1,51 s`). `upload_10mb` chuyển từ `FAIL` sang `PASS` với P95 `1,86 s`.
3. Với `upload_45mb`, thời gian trung bình giảm từ `13,74 s` xuống `6,08 s`, tải xuống đạt `P95 = 2,12 s`; riêng P95 tải lên (`11,08 s`, `max 12,29 s`) vẫn vượt ngưỡng `10 s` đúng `1,08 s` do chi phí quét ClamAV thật trên tệp `45 MB` ở môi trường Docker cục bộ.

## Tệp bằng chứng đi kèm

- [`upload_50mb_summary.json`](upload_50mb_summary.json) và [`upload_50mb_raw.csv.gz`](upload_50mb_raw.csv.gz)
- [`upload_10mb_summary.json`](upload_10mb_summary.json) và [`upload_10mb_raw.csv.gz`](upload_10mb_raw.csv.gz)
- [`upload_45mb_summary.json`](upload_45mb_summary.json) và [`upload_45mb_raw.csv.gz`](upload_45mb_raw.csv.gz)
- [`docker-stats.txt`](docker-stats.txt), [`lt-05-raw.json`](lt-05-raw.json)
