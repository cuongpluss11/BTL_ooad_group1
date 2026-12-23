# UC 3.28 · Quản lý ca đăng ký

| | |
| :--- | :--- |
| Tác nhân | Quản trị viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.15 |
| Màn hình | `#shifts` |
| Tài khoản mẫu | `admin01` |

## Mô tả

Admin tạo ca đăng ký trong thời gian của đợt. Ca tự mở và đóng theo giờ. Khi ca đóng, hệ thống gửi danh sách đề tài và nhóm sinh viên đã duyệt sang Khoa.

## Giao diện

![Danh sách ca và tình trạng đồng bộ với Khoa.](hinh/uc-3-28-ca-dang-ky.png)

*Danh sách ca và tình trạng đồng bộ với Khoa.*

![Nhập giờ mở, giờ đóng, số sinh viên tối thiểu và chọn đề tài.](hinh/uc-3-28-tao-ca.png)

*Nhập giờ mở, giờ đóng, số sinh viên tối thiểu và chọn đề tài.*

## Luồng chính

1. Bấm Tạo ca đăng ký, chọn đợt.
2. Nhập tên ca, giờ mở, giờ đóng, số sinh viên tối thiểu và chọn đề tài.
3. Sinh viên và giảng viên nhận thông báo.
4. Ca đóng theo lịch hoặc khi Admin bấm Đóng ca, sau đó danh sách được gửi sang Khoa.

## Quy tắc và trường hợp ngoại lệ

- Giờ của ca phải nằm trong thời gian đăng ký của đợt và không trùng ca khác.
- Chỉ gửi sang Khoa các đề tài đạt số sinh viên tối thiểu.
- Khoa lỗi tạm thời thì hệ thống tự gửi lại với cùng khóa. Khoa từ chối dữ liệu thì Admin xem và bấm gửi lại.
- Hủy ca phải có lý do.

## Cài đặt

- Giao diện: [RegistrationShiftManagementForm.js](../../nckh-demo/src/main/resources/static/js/forms/RegistrationShiftManagementForm.js)
- Xử lý nghiệp vụ: [RegistrationShiftManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/RegistrationShiftManager.java)
- API:
  - `GET, POST /api/v1/admin/shifts`
  - `POST /api/v1/admin/shifts/{id}/close`
  - `POST /api/v1/admin/shifts/{id}/cancel`
  - `GET /api/v1/admin/faculty-sync`
  - `POST /api/v1/admin/faculty-sync/{id}/retry`

## Kiểm thử

`DS-08`, `BG-03`, `FI-01`, `RCV-03` đạt. Ca mở sau 0,66 s, đóng sau 0,77 s, đồng bộ xong sau 1,48 s.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.27](UC-3.27-phan-hoi-bao-cao-loi.md)
