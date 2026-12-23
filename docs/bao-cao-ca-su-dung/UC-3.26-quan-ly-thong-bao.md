# UC 3.26 · Quản lý thông báo

| | |
| :--- | :--- |
| Tác nhân | Quản trị viên |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#announcements` |
| Tài khoản mẫu | `admin01` |

## Mô tả

Admin gửi thông báo cho toàn hệ thống hoặc từng nhóm vai trò, qua web, email hoặc cả hai, và thu hồi khi gửi nhầm.

## Giao diện

![Soạn thông báo chung.](hinh/uc-3-26-soan-thong-bao.png)

*Soạn thông báo chung.*

![Danh sách thông báo đã gửi.](hinh/uc-3-26-da-gui.png)

*Danh sách thông báo đã gửi.*

![Hộp thoại thu hồi nêu rõ email đã gửi không lấy lại được.](hinh/uc-3-26-thu-hoi.png)

*Hộp thoại thu hồi nêu rõ email đã gửi không lấy lại được.*

## Luồng chính

1. Mở Thông báo chung, bấm Gửi thông báo.
2. Nhập tiêu đề, nội dung, chọn nhóm nhận và kênh gửi.
3. Để thu hồi, bấm Thu hồi rồi xác nhận.

## Quy tắc và trường hợp ngoại lệ

- Bỏ trống nhóm nhận thì gửi toàn hệ thống.
- Thu hồi sẽ ẩn thông báo trên web và hủy email chưa gửi.

## Cài đặt

- Giao diện: [NotificationView.js](../../nckh-demo/src/main/resources/static/js/views/NotificationView.js)
- Xử lý nghiệp vụ: [NotificationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/NotificationManager.java)
- API:
  - `POST /api/v1/notifications`
  - `GET /api/v1/notifications/sent`
  - `POST /api/v1/notifications/{id}/revoke`

## Kiểm thử

`DS-07` và nhóm `UC 3.9 & 3.26` đạt.

## Hạn chế

- Gửi tới 10.513 tài khoản thì người cuối nhận sau 126,1 s, chưa đạt yêu cầu dưới 1 s (`HN-06`).
- Thu hồi ngay lúc email đang gửi vẫn để lọt 1 trong 27 lần thử (`RCV-02`).

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.25](UC-3.25-quan-ly-danh-sach-de-tai.md) · [Tiếp: UC 3.27](UC-3.27-phan-hoi-bao-cao-loi.md)
