# LT-04 `spike_500` của Lực · 23/12/2026

## Bối cảnh

Dùng nguyên script k6 ở Cell 2 của [tài liệu kịch bản](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md) và k6 v0.54.0. Khác bảng phân công, hệ thống và k6 chạy trên cùng một máy ảo GitHub Actions (4 vCPU, 16 GB RAM), không qua Kaggle và đường hầm. Số đo không gồm độ trễ Internet, k6 dùng chung CPU với hệ thống, nên không so trực tiếp được với `LT-01`, `LT-02` đo qua đường hầm.

## Kết quả ba lượt

| Lượt | Tổng yêu cầu | Yêu cầu/giây | Tỉ lệ lỗi | Checks | P50 (ms) | P95 chung (ms) | P95 danh sách (ms) | P95 tìm kiếm (ms) | P99 (ms) | Exit code |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| [1](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51125070080) | 193.483 | 1.423,6 | 0,000% | 100% | 138 | 368 | 347 | 309 | 582 | 0 |
| [2](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51126857152) | 148.787 | 1.096,0 | 0,000% | 100% | 215 | 501 | 471 | 435 | 667 | 0 |
| [3](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51131712433) | 222.899 | 1.644,1 | 0,000% | 100% | 113 | 288 | 267 | 240 | 437 | 0 |

Cả ba lượt đạt ngưỡng trong script: lỗi dưới 3%, checks trên 97%. Hồ sơ này không đặt ngưỡng độ trễ. Ba lượt chạy lại cũng đạt với lỗi 0%: [lượt 4](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51135565339) P95 432 ms, [lượt 5](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51139874040) 419 ms, [lượt 6](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51146958985) 468 ms.

## Diễn biến lượt 2, lượt chậm nhất

| Giây | Người dùng cao nhất | Yêu cầu/giây | P50 (ms) | P95 (ms) |
| :--- | ---: | ---: | ---: | ---: |
| 0-10 | 11 | 78 | 4 | 8 |
| 20-30 | 337 | 1.200 | 97 | 310 |
| 40-50 | 500 | 1.294 | 295 | 612 |
| 90-100 | 500 | 1.546 | 244 | 472 |
| 110-120 | 240 | 1.403 | 28 | 149 |
| 120-130 | 40 | 272 | 2 | 7 |
| 130-140 | 9 | 50 | 2 | 3 |

Khi tải giảm còn 40 người dùng, P95 trở về 7 ms.

## Máy chủ

- Sau tải, `/actuator/health` trả 200 UP. Log backend có 0 dòng ERROR và 0 lần hết kết nối Hikari ở cả ba lượt.
- CPU cao nhất, 100% là một nhân: backend 230%, 218%, 188%; MySQL 162%, 165%, 164%.

## Tệp thô

[`spike_500_summary.json`](spike_500_summary.json), [`spike_500_raw.csv.gz`](spike_500_raw.csv.gz) và [`docker-stats.txt`](docker-stats.txt) là của lượt 4 (164.955 yêu cầu, P95 432 ms). Tệp thô của các lượt khác ở artifact `member-luc` của lượt đó, cần đăng nhập GitHub để tải.
