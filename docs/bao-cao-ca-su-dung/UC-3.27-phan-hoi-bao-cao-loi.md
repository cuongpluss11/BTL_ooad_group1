# UC 3.27 · Phản hồi báo cáo yêu cầu

| | |
| :--- | :--- |
| Tác nhân | Quản trị viên |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#errorReports` |
| Tài khoản mẫu | `admin01` |

## Mô tả

Admin tiếp nhận báo cáo lỗi từ UC 3.4, ghi kết quả xử lý hoặc từ chối. Người gửi được báo ở mỗi bước.

## Giao diện

![Báo cáo của khách đã được tiếp nhận.](hinh/uc-3-27-danh-sach.png)

*Báo cáo của khách đã được tiếp nhận.*

![Nhập kết quả xử lý.](hinh/uc-3-27-giai-quyet.png)

*Nhập kết quả xử lý.*

## Luồng chính

1. Mở Xử lý báo cáo lỗi, lọc theo trạng thái.
2. Bấm Tiếp nhận.
3. Bấm Giải quyết và nhập kết quả, hoặc Từ chối kèm lý do.
4. Người có tài khoản nhận thông báo, khách nhận email.

## Quy tắc và trường hợp ngoại lệ

- Chỉ tiếp nhận được báo cáo mới.
- Báo cáo đã kết thúc thì không xử lý lại được.

## Cài đặt

- Giao diện: [SystemConfigAndErrorForm.js](../../nckh-demo/src/main/resources/static/js/forms/SystemConfigAndErrorForm.js)
- Xử lý nghiệp vụ: [SystemErrorReportManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/SystemErrorReportManager.java)
- API:
  - `GET /api/v1/admin/error-reports`
  - `POST /api/v1/admin/error-reports/{id}/take`
  - `POST /api/v1/admin/error-reports/{id}/resolve`
  - `POST /api/v1/admin/error-reports/{id}/reject`

## Kiểm thử

Nhóm `UC 3.4 & 3.27` và `UI-14` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.26](UC-3.26-quan-ly-thong-bao.md) · [Tiếp: UC 3.28](UC-3.28-quan-ly-ca-dang-ky.md)
