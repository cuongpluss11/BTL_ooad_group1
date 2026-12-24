# LT-05 `upload_50mb` của Lâm · 23/12/2026

## Bối cảnh

Chạy lại bằng [`check-load-lam.py`](../../../../../scripts/check-load-lam.py) (`--iters-45 10`) và `grafana/k6:latest` trên mạng nội bộ Docker sạch (`nckh-qa-lam_default`, đích `http://backend:8080`) với **ClamAV thật** (`clamav/clamav:stable`, giới hạn `File size limit = 104.857.600 byte`), sau khi hoàn tất cả hai tối ưu buffer `256 KB`:
- [`ClamAvScanClient.java`](../../../../../src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/ClamAvScanClient.java): `nckh.clamd-timeout-ms: ${CLAMD_TIMEOUT_MS:30000}` + `BufferedOutputStream`/`BufferedInputStream` (`256 KB`).
- [`LocalFileStorageAdapter.java`](../../../../../src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/LocalFileStorageAdapter.java): `BufferedOutputStream` (`256 KB`) + mảng đệm `256 KB` khi ghi tệp tạm và băm `SHA-256`.

*(Giữ nguyên đúng tệp PDF `45 MB` theo `ke-hoach-kiem-thu.md` và `application.yml` ở `50MB`. Chưa chạy bài CV `4,5 MB` qua đường hầm Kaggle Web vì môi trường chưa cấu hình `~/.kaggle/kaggle.json`.)*

- Bài CV `4,5 MB` dùng nguyên văn kịch bản Cell 2 (`nckh-sla-k6.js`, `PROFILE=upload_50mb`, `UPLOAD_MB=4.5`, tối đa `10 VUs` trong `75s`).
- Bài báo cáo PDF `10 MB` (`5` lượt) và `45 MB` (`10` lượt) chạy tuần tự `1 VU` qua `POST /api/v1/reports/topics/topic-report` và tải lại `GET /api/v1/reports/{id}/files/{file}`.

## Kết quả đo cuối (đạt 3/3 hồ sơ SLA)

| Hồ sơ | Quy mô | Tổng req | Tỉ lệ lỗi | Checks | Upload TB (ms) | Upload P95 (ms) | Upload Max (ms) | Download P95 (ms) | Exit code & SLA (`P95 < 10s`) |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| **`upload_50mb` (CV `4,5 MB`)** | `10 VUs / 75s` (`301` lượt, `1.355 MB` gửi) | 312 | **`0,000%`** | `100,00%` (306/306) | 453,1 | **1.226,2** | 2.024,9 | — | **`0` (Đạt)** |
| **`upload_10mb` (PDF `10 MB`)** | `1 VU × 5` lượt (`50 MB` gửi) | 17 | **`0,000%`** | `100,00%` (11/11) | 465,8 | **1.181,0** | 1.408,5 | **136,9** | **`0` (Đạt)** |
| **`upload_45mb` (PDF `45 MB`)** | `1 VU × 10` lượt (`450 MB` gửi) | 32 | **`0,000%`** | `100,00%` (21/21) | 2.572,4 | **5.033,5** | 6.061,2 | **470,5** | **`0` (Đạt)** |

## Tiến triển qua 3 lần đo (từ bản gốc → tối ưu ClamAV → tối ưu thêm Storage)

| Hồ sơ | Bản gốc (`8f7eb03`) | Sau tối ưu `ClamAvScanClient` | Sau tối ưu thêm `LocalFileStorageAdapter` (`256 KB`) |
| :--- | :--- | :--- | :--- |
| `upload_50mb` (CV `4,5 MB`) | `185` lượt · `P95 = 4.528,8 ms` (`0`) | `267` lượt · `P95 = 1.507,5 ms` (`0`) | **`301` lượt · `P95 = 1.226,2 ms` (`0`)** |
| `upload_10mb` (PDF `10 MB`) | `1/15` lỗi · `P95 = 34.736,1 ms` (`99`) | `0` lỗi · `P95 = 1.864,8 ms` (`0`) | **`0` lỗi · `P95 = 1.181,0 ms` (`0`)** |
| `upload_45mb` (PDF `45 MB`) | `2/13` lỗi · `P95 = 17.162,9 ms` (`99`) | `0` lỗi · `P95 = 11.079,4 ms` (`99`) | **`0` lỗi · `P95 = 5.033,5 ms` (`0`, `max = 6,06 s`)** |

## Tài nguyên máy chủ & log

- Sau khi kết thúc đợt đo, `/actuator/health` trả `{"status":"UP"}`.
- Log `backend`: `0` dòng `ERROR`, `0` lỗi hết kết nối `Hikari`.
- Đỉnh CPU container trong [`docker-stats.txt`](docker-stats.txt) (`100%` tương đương 1 nhân):
  - `nckh-qa-lam-backend-1`: `204,18%` *(giảm từ `938,69%`)*
  - `nckh-qa-lam-mysql-1`: `119,71%` *(giảm từ `308,79%`)*
  - `nckh-qa-lam-clamav-1`: `135,97%` *(giảm từ `285,20%`)*

## Tệp bằng chứng đi kèm

- [`upload_50mb_summary.json`](upload_50mb_summary.json) và [`upload_50mb_raw.csv.gz`](upload_50mb_raw.csv.gz)
- [`upload_10mb_summary.json`](upload_10mb_summary.json) và [`upload_10mb_raw.csv.gz`](upload_10mb_raw.csv.gz)
- [`upload_45mb_summary.json`](upload_45mb_summary.json) và [`upload_45mb_raw.csv.gz`](upload_45mb_raw.csv.gz)
- [`docker-stats.txt`](docker-stats.txt), [`lt-05-raw.json`](lt-05-raw.json)
