# LT-03 `peak_500` của Dũng · 24/12/2026

## Bối cảnh

Dùng nguyên script k6 ở Cell 2 của [tài liệu kịch bản](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md) và k6 v0.54.0. Tải tăng 0 → 150 → 350 → 500 rồi giảm về 0 trong 4 phút.

Khác bảng phân công, k6 chạy trong mạng Docker nội bộ, không qua Kaggle và đường hầm. Hệ thống và k6 dùng chung một máy (Docker Desktop, 16 CPU logic, 7,4 GiB RAM), ClamAV ở chế độ giả lập, mã ứng dụng `0571df6`. Số đo không gồm độ trễ Internet, nên không so trực tiếp được với `LT-01`, `LT-02` đo qua đường hầm.

## Kết quả

Số liệu chính là lượt 2. Lượt 1 chạy trùng lúc với Maven trên cùng máy, chỉ để tham khảo.

| Chỉ số | Lượt 2 | Lượt 1 | Ngưỡng |
| :--- | ---: | ---: | :--- |
| Tổng yêu cầu | 338.747 | 303.643 | |
| Yêu cầu/giây | 1.405,2 | 1.259,0 | |
| Tỉ lệ lỗi | 0,000% | 0,000% | dưới 1% (NFR), dưới 2% (script) |
| Checks | 100% | 100% | trên 98% |
| P50 (ms) | 129 | 151 | |
| P95 chung (ms) | 372 | 426 | |
| P95 danh sách (ms) | 348 | 399 | dưới 3.000 |
| P95 tìm kiếm (ms) | 281 | 327 | dưới 4.000 |
| P99 (ms) | 522 | 598 | |
| Chậm nhất (ms) | 1.309 | 1.431 | |
| Yêu cầu tra cứu/phút | 31.617 | 28.327 | từ 250 |
| "Giao dịch"/phút | 10.539 | 9.442 | từ 100, xem Giới hạn |
| Exit code | 0 | 0 | 0 |

Cả hai lượt đạt mọi ngưỡng.

## Diễn biến lượt 2

| Giây | Người dùng cao nhất | Yêu cầu/giây | P50 (ms) | P95 (ms) |
| :--- | ---: | ---: | ---: | ---: |
| 0-30 | 141 | 646 | 31 | 133 |
| 30-60 | 275 | 1.469 | 68 | 204 |
| 60-90 | 372 | 1.700 | 110 | 334 |
| 90-120 | 422 | 1.642 | 156 | 390 |
| 120-150 | 472 | 1.598 | 193 | 435 |
| 150-180 | 500 | 1.603 | 210 | 452 |
| 180-210 | 428 | 1.621 | 127 | 361 |
| 210-240 | 260 | 1.011 | 60 | 201 |

Từ khoảng 370 người dùng, thông lượng giữ quanh 1.600 đến 1.700 yêu cầu/giây còn độ trễ tăng dần. Khi tải giảm, độ trễ giảm theo.

## Máy chủ

- Sau tải, `/actuator/health` trả 200 UP. Log backend không có dòng ERROR hay lỗi hết kết nối Hikari.
- Lượt 2, 100% là một nhân: backend cao nhất 288%, trung bình 222%; MySQL cao nhất 261%, trung bình 202%. RAM cao nhất 874 MiB và 545 MiB.

## Giới hạn

Script đếm mỗi lần kiểm tra điều kiện đăng ký (`GET .../eligibility`) là một giao dịch. Đây là yêu cầu chỉ đọc, nên con số 10.539/phút chưa chứng minh được ngưỡng 100 giao dịch ghi/phút.

## Tệp thô

[`peak_500_summary.json`](peak_500_summary.json), [`peak_500_raw.csv.gz`](peak_500_raw.csv.gz), [`peak_500_console.txt`](peak_500_console.txt) và [`docker-stats.txt`](docker-stats.txt) là của lượt 2. Lượt 1 có [bản tổng hợp](run1/peak_500_summary.json) và [số liệu Docker](run1/docker-stats.txt).
