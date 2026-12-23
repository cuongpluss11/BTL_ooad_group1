# UC 3.12 · Phê duyệt sinh viên

| | |
| :--- | :--- |
| Tác nhân | Giảng viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.8 |
| Màn hình | `#applicants` |
| Tài khoản mẫu | `gv01` |

## Mô tả

Giảng viên xem hồ sơ sinh viên đăng ký vào đề tài của mình rồi duyệt hoặc từ chối. Các bước cập nhật liên quan nằm trong cùng một giao dịch để không vượt chỉ tiêu.

## Giao diện

![Hai sinh viên cùng đăng ký một đề tài chỉ nhận một người.](hinh/uc-3-12-ho-so-dang-ky.png)

*Hai sinh viên cùng đăng ký một đề tài chỉ nhận một người.*

![Hồ sơ của sinh viên tại lúc gửi đơn.](hinh/uc-3-12-xem-ho-so.png)

*Hồ sơ của sinh viên tại lúc gửi đơn.*

![Từ chối phải có lý do.](hinh/uc-3-12-tu-choi.png)

*Từ chối phải có lý do.*

## Luồng chính

1. Mở Hồ sơ đăng ký, bấm Xem hồ sơ.
2. Bấm Duyệt, hoặc Từ chối kèm lý do.
3. Hệ thống cập nhật số sinh viên và hủy các đơn đang chờ khác của sinh viên vừa được duyệt.
4. Nếu đề tài đủ người, đơn còn lại tự bị từ chối. Sinh viên nhận thông báo trên web và email.

## Quy tắc và trường hợp ngoại lệ

- Chỉ giảng viên hướng dẫn được xử lý, và chỉ khi ca đăng ký đang mở.
- Từ chối thiếu lý do trả 422.
- Hai yêu cầu tranh suất cuối thì chỉ một yêu cầu thành công.

## Cài đặt

- Giao diện: [ApplicantApprovalForm.js](../../nckh-demo/src/main/resources/static/js/forms/ApplicantApprovalForm.js)
- Xử lý nghiệp vụ: [TopicRegistrationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicRegistrationManager.java)
- API:
  - `GET /api/v1/registrations/applicants`
  - `POST /api/v1/registrations/{id}/approve`
  - `POST /api/v1/registrations/{id}/reject`

## Kiểm thử

`DS-04` đạt. `CONC-01`: 20 yêu cầu tranh suất cuối, 1 thành công, 19 nhận 409.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.11](UC-3.11-de-xuat-de-tai.md) · [Tiếp: UC 3.13](UC-3.13-quan-ly-de-tai-huong-dan.md)
