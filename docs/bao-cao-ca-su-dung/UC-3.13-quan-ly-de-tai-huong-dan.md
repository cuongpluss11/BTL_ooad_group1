# UC 3.13 · Quản lý đề tài hướng dẫn

| | |
| :--- | :--- |
| Tác nhân | Giảng viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.17 |
| Màn hình | `#supervision` |
| Tài khoản mẫu | `gv01` |

## Mô tả

Giảng viên xem các đề tài mình hướng dẫn, sửa thông tin và quản lý tài liệu. Phạm vi sửa phụ thuộc vào việc đề tài đã được duyệt hay chưa.

## Giao diện

![Đề tài chờ duyệt có nút Cập nhật. Đề tài đã duyệt chỉ có nút Sửa thông tin bổ sung.](hinh/uc-3-13-de-tai-huong-dan.png)

*Đề tài chờ duyệt có nút Cập nhật. Đề tài đã duyệt chỉ có nút Sửa thông tin bổ sung.*

![Biểu mẫu của đề tài đã duyệt nêu rõ các trường không sửa được.](hinh/uc-3-13-sua-thong-tin.png)

*Biểu mẫu của đề tài đã duyệt nêu rõ các trường không sửa được.*

## Luồng chính

1. Mở Đề tài hướng dẫn.
2. Bấm Cập nhật hoặc Sửa thông tin bổ sung.
3. Lưu thay đổi, hoặc bấm Tệp của đề tài để thêm và xóa tài liệu.

## Quy tắc và trường hợp ngoại lệ

- Sau khi duyệt, tên, lĩnh vực, mô tả, mục tiêu và chỉ tiêu bị khóa. Yêu cầu sửa trả 409.
- Tài liệu PDF, DOCX, PPTX, RAR, ZIP, tối đa 50 MB.
- Giảng viên khác không sửa được (403).

## Cài đặt

- Giao diện: [TopicSupervisionForm.js](../../nckh-demo/src/main/resources/static/js/forms/TopicSupervisionForm.js)
- Xử lý nghiệp vụ: [TopicCatalogManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicCatalogManager.java)
- API:
  - `GET /api/v1/topics/supervision`
  - `PUT /api/v1/topics/{id}`
  - `DELETE /api/v1/topics/{id}/files/{file}`

## Kiểm thử

`DS-03` và `UI-10` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.12](UC-3.12-phe-duyet-sinh-vien.md) · [Tiếp: UC 3.14](UC-3.14-quan-ly-sinh-vien-tham-gia.md)
