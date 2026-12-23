# UC 3.24 · Quản lý người dùng

| | |
| :--- | :--- |
| Tác nhân | Quản trị viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.19 |
| Màn hình | `#accounts`, `#audit` |
| Tài khoản mẫu | `admin01` |

## Mô tả

Admin tìm tài khoản, gán vai trò, khóa hoặc mở khóa. Phần khóa tài khoản cài đặt quan hệ mở rộng Khóa/Mở khóa tài khoản. Admin tra cứu các thao tác trong Nhật ký kiểm toán.

## Giao diện

![Danh sách tài khoản và bộ lọc.](hinh/uc-3-24-tai-khoan.png)

*Danh sách tài khoản và bộ lọc.*

![Gán một hoặc nhiều vai trò.](hinh/uc-3-24-phan-quyen.png)

*Gán một hoặc nhiều vai trò.*

![Khóa tài khoản phải có lý do.](hinh/uc-3-24-khoa-tai-khoan.png)

*Khóa tài khoản phải có lý do.*

![Nhật ký kiểm toán chỉ đọc.](hinh/uc-3-24-nhat-ky.png)

*Nhật ký kiểm toán chỉ đọc.*

## Luồng chính

1. Mở Quản lý tài khoản, lọc theo tên, vai trò hoặc trạng thái.
2. Bấm Phân quyền để đổi vai trò, hoặc Khóa kèm lý do.
3. Hệ thống ngắt mọi phiên của tài khoản bị khóa, giữ nguyên dữ liệu cũ và báo cho người dùng.

## Quy tắc và trường hợp ngoại lệ

- Luôn phải còn ít nhất một Admin hoạt động (409).
- Thiếu lý do khóa trả 422.
- Điểm và nhận xét trong nhật ký hiện là `[MASKED]`. Không ai sửa hay xóa được nhật ký.

## Cài đặt

- Giao diện: [UserAccountManagementForm.js](../../nckh-demo/src/main/resources/static/js/forms/UserAccountManagementForm.js)
- Xử lý nghiệp vụ: [UserAccountManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/UserAccountManager.java)
- API:
  - `GET /api/v1/admin/accounts`
  - `PUT /api/v1/admin/accounts/{id}/roles`
  - `POST /api/v1/admin/accounts/{id}/lock`
  - `POST /api/v1/admin/accounts/{id}/unlock`
  - `GET /api/v1/admin/audit`

## Kiểm thử

`DS-09`, `DS-10`, `UI-13`, `UI-18` đạt. Tài khoản bị khóa về màn hình đăng nhập sau 0,118 đến 0,138 s.

## Hạn chế

- Đặc tả có bước mở báo cáo vi phạm để xác minh trước khi khóa. Bản demo chỉ yêu cầu nhập lý do.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.23](UC-3.23-bao-cao-dot.md) · [Tiếp: UC 3.25](UC-3.25-quan-ly-danh-sach-de-tai.md)
