# UC 3.14 · Quản lý danh sách sinh viên tham gia

| | |
| :--- | :--- |
| Tác nhân | Giảng viên |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#workspace/<đề tài>/members` |
| Tài khoản mẫu | `gv01` |

## Mô tả

Giảng viên xem hồ sơ thành viên nhóm và hủy phân công khi cần.

## Giao diện

![Danh sách thành viên đề tài.](hinh/uc-3-14-thanh-vien.png)

*Danh sách thành viên đề tài.*

![Hủy phân công phải nhập lý do.](hinh/uc-3-14-huy-phan-cong.png)

*Hủy phân công phải nhập lý do.*

## Luồng chính

1. Mở đề tài, chọn Thành viên.
2. Bấm Xem hồ sơ để xem thông tin sinh viên.
3. Bấm Hủy phân công, nhập lý do và xác nhận.
4. Hệ thống giảm số sinh viên đã duyệt, cho phép sinh viên đăng ký đề tài khác và gửi thông báo.

## Quy tắc và trường hợp ngoại lệ

- Chỉ hủy được khi ca đăng ký đang mở và đề tài chưa có báo cáo nào.
- Sinh viên trong nhóm không thấy GPA, CPA, số điện thoại và CV của nhau.

## Cài đặt

- Giao diện: [ResearchWorkspaceView.js](../../nckh-demo/src/main/resources/static/js/views/ResearchWorkspaceView.js)
- Xử lý nghiệp vụ: [TopicRegistrationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicRegistrationManager.java)
- API:
  - `GET /api/v1/workspaces/{id}`
  - `POST /api/v1/registrations/{id}/unassign`

## Kiểm thử

`UseCase28GapClosureTest` kiểm việc ẩn dữ liệu riêng tư, đạt 9/9 ca.

## Hạn chế

- Đặc tả xét báo cáo của riêng sinh viên bị hủy. Bản demo xét cả đề tài: một thành viên đã nộp báo cáo thì không hủy được ai trong nhóm.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.13](UC-3.13-quan-ly-de-tai-huong-dan.md) · [Tiếp: UC 3.15](UC-3.15-theo-doi-bao-cao.md)
