# RCV-05 `k6` nội mạng (`150` / `500` VUs & PDF `10` / `45` MB) của Tạ Duy Anh · 23/12/2026

## Bối cảnh & Các bước thực hiện

Chạy bằng [`check-load-duyanh.py`](../../../scripts/check-load-duyanh.py) và container `grafana/k6:latest` trên mạng Docker nội bộ `nckh-qa-duyanh_default` (đích `http://backend:8080`, **ClamAV thật**), mã ứng dụng `main` (`1459fb1`). Các bài chạy không qua tunnel Internet để đo trực tiếp hiệu năng backend/MySQL/ClamAV trên cùng máy chủ:
1. Sao chép [`scripts/load-test.js`](../../../scripts/load-test.js) vào thư mục làm việc để `k6` chạy 2 mức `TARGET_VUS=150` (`load_150`) và `TARGET_VUS=500` (`load_500`), mỗi bài xuất `--summary-export` JSON và `--out csv` (nén `.csv.gz`).
2. Sinh kịch bản `nckh-report-upload-k6.js` tạo tệp PDF hợp lệ chuẩn `%PDF-1.4` kích thước `10 MB` (`upload_10mb`) và `45 MB` (`upload_45mb`), chạy tuần tự `1 VU × 5` lượt gồm `POST /api/v1/reports/topics/topic-report` (qua ClamAV thật + lưu đĩa) và tải lại `GET /api/v1/reports/{id}/files/{file}`.
3. Song song quá trình phát tải, luồng giám sát ghi `docker stats --no-stream` mỗi 2 giây cho 3 container (`backend`, `mysql`, `clamav`) vào [`docker-stats.txt`](docker-stats.txt); kết thúc đợt chạy kiểm tra `/actuator/health` và quét log `backend` tìm `ERROR`, lỗi kết nối `Hikari` và phản hồi `500`.

## Kết quả đo

| Hồ sơ | Cấu hình tải | Tổng req | RPS | Tỉ lệ lỗi | Checks | Avg (ms) | P50 (ms) | P95 (ms) | P99 (ms) | Max (ms) | Exit code & Ghi chú |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| **`load_150`** (`load-test.js`) | `50 → 120 → 150 → 0` VUs / `80s` | 25.352 | 314,7 | 0,000% | 100,00% (30.421/30.421) | 200,95 | 161,56 | **519,55** | 791,36 | 1.727,5 | `99` (`p(95)` vượt `500 ms` trong `load-test.js`, đạt `< 1.500 ms` NFR) |
| **`load_500`** (`load-test.js`) | `50 → 500 → 500 → 0` VUs / `80s` | 36.407 | 451,6 | 0,000% | 100,00% (43.687/43.687) | 535,54 | 518,62 | **1.141,14** | 1.490,00 | 2.834,4 | `99` (`load-test.js` đặt cứng ngưỡng `p(95)<500`, `p(99)<1200`; `0%` lỗi ở `500 VUs`) |
| **`upload_10mb`** (PDF `10 MB`) | `1 VU × 5` lượt (`POST` + `GET`) | 17 | 2,9 | 0,000% | 100,00% (10/10) | 191,67 | 67,09 | **1.065,3** *(up)* / **120,8** *(down)* | 1.078,5 | 1.131,1 | `0` (**Đạt** `P95 < 10s`) |
| **`upload_45mb`** (PDF `45 MB`) | `1 VU × 5` lượt (`POST` + `GET`) | 17 | 0,53 | 0,000% | 100,00% (10/10) | 1.572,81 | 129,08 | **8.413,3** *(up)* / **2.526,6** *(down)* | 8.559,4 | 9.143,5 | `0` (**Đạt** `P95 < 10s`) |

## Tài nguyên máy chủ & log `backend`

- Sau toàn bộ đợt đo tải, `/actuator/health` trả `{"status":"UP"}`.
- Log `nckh-qa-duyanh-backend-1`: `0` lỗi `Hikari` (`Connection is not available`), `0` phản hồi `500`. Ghi nhận `4` dòng `ERROR` ở thời điểm `22:57:53`–`22:57:58` khi `RCV-05-DB` chạy `mysql` khôi phục DB (`DROP/CREATE` bảng tạm thời làm poller nền báo thiếu bảng trong vài giây, tự phục hồi ngay sau khi khôi phục xong; trong suốt các bài `k6` từ `22:59` trở đi có `0` dòng `ERROR`).
- Đỉnh CPU container trong [`docker-stats.txt`](docker-stats.txt) (`100%` tương đương 1 nhân):
  - `nckh-qa-duyanh-backend-1`: `234,63%`
  - `nckh-qa-duyanh-mysql-1`: `134,47%`
  - `nckh-qa-duyanh-clamav-1`: `130,53%`

## Tệp bằng chứng đi kèm

- [`load_150_summary.json`](load_150_summary.json), [`load_150_raw.csv.gz`](load_150_raw.csv.gz), [`load_150.log`](load_150.log)
- [`load_500_summary.json`](load_500_summary.json), [`load_500_raw.csv.gz`](load_500_raw.csv.gz), [`load_500.log`](load_500.log)
- [`upload_10mb_summary.json`](upload_10mb_summary.json), [`upload_10mb_raw.csv.gz`](upload_10mb_raw.csv.gz), [`upload_10mb.log`](upload_10mb.log)
- [`upload_45mb_summary.json`](upload_45mb_summary.json), [`upload_45mb_raw.csv.gz`](upload_45mb_raw.csv.gz), [`upload_45mb.log`](upload_45mb.log)
- [`docker-stats.txt`](docker-stats.txt), [`rcv05-load-raw.json`](rcv05-load-raw.json)
