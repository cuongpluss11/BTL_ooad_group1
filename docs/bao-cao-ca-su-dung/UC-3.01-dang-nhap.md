# UC 3.1 · Đăng nhập

| | |
| :--- | :--- |
| Tác nhân | Mọi người dùng |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.1 |
| Màn hình | Trang chủ khi chưa đăng nhập |
| Tài khoản mẫu | `24020052` |

## Mô tả

Người dùng đăng nhập bằng tài khoản được cấp. Hệ thống xác định vai trò và chỉ hiện menu thuộc vai trò đó. Một tài khoản có thể có nhiều vai trò, ví dụ giảng viên kiêm thành viên hội đồng.

## Giao diện

![Trang đăng nhập. Mục Tài khoản mẫu chỉ có ở bản demo.](hinh/uc-3-01-dang-nhap.png)

*Trang đăng nhập. Mục Tài khoản mẫu chỉ có ở bản demo.*

![Đăng nhập sai. Thông báo không cho biết sai tên hay sai mật khẩu.](hinh/uc-3-01-sai-mat-khau.png)

*Đăng nhập sai. Thông báo không cho biết sai tên hay sai mật khẩu.*

## Luồng chính

1. Nhập tên đăng nhập và mật khẩu, bấm Đăng nhập.
2. Hệ thống kiểm tra mật khẩu với mã băm BCrypt, tạo phiên và ghi nhật ký.
3. Trang Tổng quan mở ra với menu theo vai trò.
4. Bấm Đăng xuất để thu hồi phiên.

## Quy tắc và trường hợp ngoại lệ

- Sai tên hoặc sai mật khẩu đều trả 401 với cùng một thông báo.
- Sai 5 lần trong 5 phút thì khóa 30 phút và cảnh báo Admin. Admin đổi được các ngưỡng này trong Cấu hình hệ thống.
- Phiên hết hạn sau 30 phút không hoạt động.

## Cài đặt

- Giao diện: [SignInForm.js](../../nckh-demo/src/main/resources/static/js/forms/SignInForm.js)
- Xử lý nghiệp vụ: [AuthenticationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AuthenticationManager.java)
- API:
  - `POST /api/v1/auth/login`
  - `GET /api/v1/auth/me`
  - `POST /api/v1/auth/logout`

## Kiểm thử

`DS-01`, `SEC-01`, `BG-04`, `BG-05` đạt. `UI-01` chưa so thông báo lỗi với tài khoản không tồn tại trên giao diện; API đã kiểm ở `SEC-01`.

---

[Danh sách ca sử dụng](README.md) · [Tiếp: UC 3.2](UC-3.02-tra-cuu-de-tai.md)
