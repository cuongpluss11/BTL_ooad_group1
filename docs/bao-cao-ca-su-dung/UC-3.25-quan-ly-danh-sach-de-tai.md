# UC 3.25 · Quản lý danh sách đề tài

| | |
| :--- | :--- |
| Tác nhân | Quản trị viên |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#shifts` |
| Tài khoản mẫu | `admin01` |

## Mô tả

Admin đưa đề tài đã duyệt vào ca đăng ký và điều chỉnh chỉ tiêu khi cần.

## Giao diện

![Chọn đề tài và nhập chỉ tiêu mới.](hinh/uc-3-25-de-tai-chi-tieu.png)

*Chọn đề tài và nhập chỉ tiêu mới.*

## Luồng chính

1. Mở Ca đăng ký, bấm Đề tài / chỉ tiêu ở ca cần sửa.
2. Chọn đề tài. Danh sách hiện số sinh viên đã duyệt trên chỉ tiêu.
3. Nhập chỉ tiêu mới nếu cần, bấm Cập nhật.

## Quy tắc và trường hợp ngoại lệ

- Đề tài phải đã duyệt, cùng đợt và chưa thuộc ca khác.
- Chỉ tiêu không nhỏ hơn số sinh viên đã duyệt và nằm trong khoảng 1 đến 5.
- Hạ chỉ tiêu bằng đúng số đã duyệt thì đề tài đủ người, đơn đang chờ tự bị từ chối.

## Cài đặt

- Giao diện: [RegistrationShiftManagementForm.js](../../nckh-demo/src/main/resources/static/js/forms/RegistrationShiftManagementForm.js)
- Xử lý nghiệp vụ: [RegistrationShiftManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/RegistrationShiftManager.java)
- API:
  - `GET /api/v1/admin/periods/{period}/eligible-topics`
  - `POST /api/v1/admin/shifts/{id}/topics`

## Kiểm thử

`DS-08` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.24](UC-3.24-quan-ly-nguoi-dung.md) · [Tiếp: UC 3.26](UC-3.26-quan-ly-thong-bao.md)
