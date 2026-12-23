# LT-05 `upload_50mb` của Lâm · 23/12/2026

## Bối cảnh

Chạy bằng [`check-load-lam.py`](../../../scripts/check-load-lam.py) và `grafana/k6:latest` trên mạng nội bộ Docker (`nckh-qa-lam_default`, đích `http://backend:8080`) với **ClamAV thật** (`clamav/clamav:stable`, giới hạn `File size limit = 104.857.600 byte`), mã ứng dụng `origin/main` `8f7eb03`. Chưa chạy bài CV `4,5 MB` qua đường hầm Kaggle Web vì môi trường chưa cấu hình `~/.kaggle/kaggle.json`.

- Bài CV `4,5 MB` dùng nguyên văn kịch bản Cell 2 (`nckh-sla-k6.js`, `PROFILE=upload_50mb`, `UPLOAD_MB=4.5`, tối đa `10 VUs` trong `75s`).
- Bài báo cáo PDF `10 MB` và `45 MB` chạy tuần tự `1 VU × 5 lượt` qua `POST /api/v1/reports/topics/topic-report` và tải lại `GET /api/v1/reports/{id}/files/{file}`.

## Kết quả đo

| Hồ sơ | Quy mô | Tổng req | Tỉ lệ lỗi | Checks | Upload TB (ms) | Upload P95 (ms) | Upload Max (ms) | Download P95 (ms) | Exit code & SLA (`P95 < 10s`) |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| **`upload_50mb` (CV `4,5 MB`)** | `10 VUs / 75s` (`185` lượt, `873 MB`) | 196 | `0,000%` | `100,00%` (190/190) | 1.488,6 | **4.528,8** | 7.821,8 | — | `0` (**Đạt**) |
| **`upload_10mb` (PDF `10 MB`)** | `1 VU × 5` lượt (`52 MB` gửi) | 15 | `6,667%` (1/15) | `90,00%` (9/10) | 11.840,6 | **34.736,1** | 41.713,7 | **675,5** | `99` (**Không đạt**) |
| **`upload_45mb` (PDF `45 MB`)** | `1 VU × 5` lượt (`236 MB` gửi) | 13 | `15,385%` (2/13) | `77,78%` (7/9) | 13.737,1 | **17.162,9** | 17.399,4 | **1.863,8** | `99` (**Không đạt**) |

Ghi nhận chi tiết thành công/thất bại:
- `upload_10mb`: `4/5` lượt tải lên trả `201` (P95 của các yêu cầu thành công là `6,05 s`); `1/5` lượt thất bại (`21:26:25.941`).
- `upload_45mb`: `3/5` lượt tải lên trả `201` (P95 của các yêu cầu thành công là `15,01 s`); `2/5` lượt thất bại (`21:27:43.914` và `21:28:03.424`).
- Tải xuống (`GET`) đạt SLA trên cả hai kích thước: `10 MB` P95 `675,5 ms` (`max 719,5 ms`), `45 MB` P95 `1.863,8 ms` (`max 1.943,9 ms`).

## Tài nguyên máy chủ & log

- Sau khi kết thúc đợt đo, `/actuator/health` trả `{"status":"UP"}`.
- Log `backend`: `0` dòng `ERROR`, `0` lỗi hết kết nối `Hikari`.
- Đỉnh CPU container trong [`docker-stats.txt`](docker-stats.txt) (`100%` tương đương 1 nhân):
  - `nckh-qa-lam-backend-1`: `938,69%`
  - `nckh-qa-lam-mysql-1`: `308,79%`
  - `nckh-qa-lam-clamav-1`: `285,20%`
- Truy vấn `audit_logs` sau đợt đo: `FILE_UPLOADED = 192`, `PROFILE_UPDATED = 185`, `REPORT_SUBMITTED = 7`, **`SCANNER_UNAVAILABLE = 3`**.

## Nguyên nhân lỗi ở `10 MB` và `45 MB` (chưa sửa mã)

1. Ba lượt tải lên thất bại (`1` lượt `10 MB` và `2` lượt `45 MB`) đều khớp đúng `3` bản ghi `SCANNER_UNAVAILABLE` trong `audit_logs` (không phải do giới hạn dung lượng của ClamAV, vì `clamd` đang cấu hình `File size limit = 100 MB`).
2. `ClamAvScanClient.java:38` đặt cứng `socket.setSoTimeout(8000)` (`8 giây`). Khi ClamAV cần hơn `8 giây` để quét tệp `10 MB` (dưới tải nóng ngay sau `873 MB` CV) hoặc `45 MB`, `SocketTimeoutException` rơi vào nhánh fail-closed `503` của `FileSecurityAndStorageSystem.java:67-71`.
3. Với tệp `45 MB` đi qua đường quét ClamAV thật trên máy cá nhân, ngay cả `3` lượt thành công cũng có `P95 = 15,01 s`, vượt ngưỡng `10 s` của đặc tả.

## Tệp bằng chứng đi kèm

- [`upload_50mb_summary.json`](upload_50mb_summary.json) và [`upload_50mb_raw.csv.gz`](upload_50mb_raw.csv.gz)
- [`upload_10mb_summary.json`](upload_10mb_summary.json) và [`upload_10mb_raw.csv.gz`](upload_10mb_raw.csv.gz)
- [`upload_45mb_summary.json`](upload_45mb_summary.json) và [`upload_45mb_raw.csv.gz`](upload_45mb_raw.csv.gz)
- [`docker-stats.txt`](docker-stats.txt), [`lt-05-raw.json`](lt-05-raw.json)
