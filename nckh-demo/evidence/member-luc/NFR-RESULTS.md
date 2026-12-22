# Kiểm thử NFR của Lực · 23/12/2026

Đo trên máy ảo GitHub Actions (Ubuntu, 4 vCPU, 16 GB RAM), mỗi lượt dựng stack `nckh-qa-luc` mới. Mã ứng dụng ở `main` `c52e052`. Ba lượt: [1](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51125070080) (`dd30d52`), [2](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51126857152) (`2c86472`), [3](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51131712433) (`9e99405`). Nhóm này chạy lại ở [lượt 5](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51139874040) và [lượt 6](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51146958985), kết quả tương tự; lượt 4 không dựng được stack do Maven Central trả 429. Script: [`check-nfr-luc.py`](../../scripts/check-nfr-luc.py).

| Ca | Kết quả đo | Đánh giá |
|---|---|---|
| BG-01, nhắc trước 30 phút | `scheduled_at` đúng bằng giờ hẹn trừ 30 phút. SV và GV nhận "Lịch hẹn sắp bắt đầu" qua SSE sau 0,82 s, 1,01 s và 0,48 s (ba lượt). Đủ 2 email trên Mailpit sau 0,94 s, 1,71 s và 0,86 s. Job COMPLETED, `is_reminder_sent=1`. | Đạt ngưỡng 60 s ở cả ba lượt. |
| BG-01, hủy trước giờ nhắc | Job CANCELLED. Sau mốc nhắc 6 s không có thông báo hay email nhắc nào của lịch đã hủy. | Đạt ở cả ba lượt. |
| FI-03, dừng Mailpit | SSE tới sau 94 ms, 181 ms và 200 ms. WEB DELIVERED; EMAIL về PENDING, `retry_count=1`, có `next_retry_at`. | Đạt ngưỡng 1 s, hai kênh độc lập. |
| FI-03, bật lại Mailpit | Email của SV chuyển DELIVERED sau 1,3 s, 1,2 s và 1,6 s; Mailpit có đủ 5 email cho 5 người nhận. | Đạt. |
| RCV-02, lease quá hạn | Lease còn hạn giữ nguyên IN_PROGRESS. Lease quá hạn 11 phút được lấy lại và gửi DELIVERED sau 5,3 s, 5,0 s và 4,9 s, đúng 1 email. | Đạt ở cả ba lượt. |
| RCV-02, thu hồi khi email đang kẹt | Lượt 1: outbox CANCELLED nhưng 1 email vẫn tới Mailpit (1 lần thử). Lượt 2, 3, 5, 6: 24 lần thử, 0 email. Lượt 6 có thêm 2 lần thu hồi đúng lúc thư đang IN_PROGRESS, 0 email. | Chưa ổn định: 1/27 lần còn lọt 1 email. Xem Lỗi 1. |
| RCV-02, worker gặp thông báo đã thu hồi | Đặt lại outbox về PENDING, worker chuyển CANCELLED và không gửi thêm email (lượt 2, 3). | Đạt. |
| JUnit `AppointmentReminderJobTest` | 4 ca: gửi đúng hai kênh, bỏ qua khi `schedule_version` lệch, bỏ qua khi lịch đã bắt đầu, không nhắc hai lần. Toàn bộ `mvn -B test`: 38 ca, 0 lỗi. | Đạt. |

## Vấn đề ghi nhận, chưa sửa mã

1. **Email vẫn có thể tới người nhận sau khi thu hồi.** `NotificationWorker.dispatch()` kiểm tra `is_revoked` rồi mới gọi SMTP, giữa hai bước không kiểm tra lại. Thu hồi đúng lúc này thì outbox ghi CANCELLED nhưng thư vẫn đi. Đây là cách giải thích từ mã nguồn cho email lọt ở lượt 1. Lượt 6 bắt được 2 lần thư đang IN_PROGRESS lúc thu hồi nhưng không lần nào lọt email, nên nguyên nhân chưa được tái hiện chủ động.
2. **SMTP dừng quá khoảng 33 s thì mất email.** Sau 5 lần thử, outbox chuyển FAILED và không gửi lại khi SMTP hoạt động trở lại (0 email sau khi bật lại 10 s, cả năm lượt).
3. **Kịch bản lệch lược đồ.** `TESTING-PLAN.md` ghi cột `lease_until`, còn bảng `outbox_events` lưu hạn lease ở `next_retry_at`.
