# UC 3.3 · Xem thông báo

| | |
| :--- | :--- |
| Tác nhân | Mọi người dùng đã đăng nhập |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#notifications` |
| Tài khoản mẫu | `24020052` |

## Mô tả

Hộp thông báo gom tin từ hệ thống, giảng viên và Admin. Thông báo mới hiện ngay nhờ kết nối SSE, không cần tải lại trang.

## Giao diện

![Hộp thông báo của sinh viên với ba tin chưa đọc.](hinh/uc-3-03-thong-bao.png)

*Hộp thông báo của sinh viên với ba tin chưa đọc.*

## Luồng chính

1. Mở Hộp thông báo từ menu hoặc nút trên thanh đầu trang.
2. Đọc danh sách, tin mới nhất ở trên.
3. Bấm Xem chi tiết để mở trang liên quan, hoặc Đánh dấu đã đọc.
4. Hệ thống giảm số tin chưa đọc.

## Quy tắc và trường hợp ngoại lệ

- Mỗi người chỉ đọc và đánh dấu được thông báo của mình.
- Thông báo bị thu hồi biến mất khỏi hộp thư trên web.
- Khi mất kết nối, trình duyệt tự nối lại và lấy các tin còn thiếu.

## Cài đặt

- Giao diện: [NotificationView.js](../../nckh-demo/src/main/resources/static/js/views/NotificationView.js)
- Xử lý nghiệp vụ: [NotificationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/NotificationManager.java)
- API:
  - `GET /api/v1/notifications`
  - `GET /api/v1/notifications/stream`
  - `POST /api/v1/notifications/{id}/read`

## Kiểm thử

`DS-07` đạt, SSE tới sau 0,382 s (24/12/2026). `UI-12`: 24/25 lần dưới 1 s, một lần 2,397 s.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.2](UC-3.02-tra-cuu-de-tai.md) · [Tiếp: UC 3.4](UC-3.04-bao-cao-loi.md)
