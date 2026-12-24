# LT-01 và LT-02 của Cường · 22/12/2026

## Bối cảnh đường hầm và phiên chạy Kaggle CLI

`trycloudflare.com` trả `NXDOMAIN` trên cả `1.1.1.1` và `8.8.8.8` nên Kaggle không phân giải được tên miền. Đã chuyển sang đường hầm SSH không cần tài khoản qua `serveo.net` (`ssh -R 80:127.0.0.1:8181 serveo.net`), xác minh DNS công khai và chạy phiên bản 4 của notebook `cuongpluss/nckh-cuong-qa-k6` bằng Kaggle CLI (`k6 v0.54.0`, `/actuator/health` trả `200 UP`).

Trước bản 4 có thử thêm `pinggy.io` ở bản 3 (hạn 60 phút, cổng 443): `LT-01` đạt `0%` lỗi, nhưng ở đỉnh `150 VUs` của `LT-02` gói miễn phí của Pinggy tự đóng `3.489/24.990` kết nối TCP (`13,96%`, `connection reset by peer`) dù backend không báo lỗi. `serveo.net` chịu tải `150 VUs` ổn định hơn và giữ trọn phiên bản 4 trong khung 10 phút ẩn danh.

## Kết quả đo tải từ Kaggle

| Hồ sơ | VUs / Thời lượng | Tổng req | RPS | Tra cứu/phút | GD/phút | Tỉ lệ lỗi | Checks đạt | P50 (ms) | P95 chung (ms) | P95 Danh sách (ms) | P95 Tìm kiếm (ms) | Exit code & SLA |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| **LT-01 (`smoke`)** | 10 VUs / 30s | 307 | 7,60 | 164,9 | 55,0 | 0,00% | 100,00% (301/301) | 486,8 | 563,3 | 549,9 (< 1500) | 541,8 (< 2000) | `0` (Đạt) |
| **LT-02 (`standard_150`)** | 0 → 50 → 120 → 150 → 100 → 0 VUs / 3p | 22.083 | 116,85 | 2.627,7 (≥ 250) | 875,9 (≥ 100) | 0,475% (105/22.083) | 99,524% (21.972/22.077) | 626,2 | 1.338,2 | 1.376,2 (< 1500) | 1.326,8 (< 2000) | `0` (Đạt) |

## Quan sát máy chủ và phân tích lỗi đường hầm

- Log container `nckh-qa-cuong-backend-1` trong toàn bộ đợt chạy ghi nhận `0` bản ghi `ERROR`, `0` lỗi `Hikari` và `0` phản hồi HTTP `500`.
- `105` yêu cầu lỗi (`0,475%`) trong `standard_150` phát sinh ở tầng đường hầm (`79` lỗi HTTP/2 `INTERNAL_ERROR` và `26` phản hồi `502` từ proxy khi SSH cục bộ chạm ngưỡng kết nối ngắn hạn), nằm trong ngưỡng cho phép `< 1%`.
- Tài nguyên container ghi nhận trong [`docker-stats.txt`](docker-stats.txt) (87 mẫu trong lúc chạy tải):
  - `nckh-qa-cuong-backend-1`: đỉnh CPU `58,81%`, RAM cuối đợt `592 MiB / 7,4 GiB`.
  - `nckh-qa-cuong-mysql-1`: đỉnh CPU `48,64%`, RAM cuối đợt `500,8 MiB / 7,4 GiB`.

## Tệp bằng chứng đi kèm

- [`smoke_summary.json`](smoke_summary.json) và [`smoke_raw.csv.gz`](smoke_raw.csv.gz) (`31 KB`)
- [`standard_150_summary.json`](standard_150_summary.json) và [`standard_150_raw.csv.gz`](standard_150_raw.csv.gz) (`1,91 MB`, nén từ tệp CSV gốc để không vượt ngưỡng 100 MB của GitHub)
- [`docker-stats.txt`](docker-stats.txt)
