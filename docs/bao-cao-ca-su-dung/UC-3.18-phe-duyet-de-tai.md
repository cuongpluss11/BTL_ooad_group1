# UC 3.18 · Phê duyệt đề tài

| | |
| :--- | :--- |
| Tác nhân | Thành viên hội đồng khoa |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.10 |
| Màn hình | `#approvals` |
| Tài khoản mẫu | `hd01` |

## Mô tả

Hội đồng khoa đọc đề xuất rồi duyệt hoặc từ chối. Đề tài được duyệt sẽ công khai và khóa các trường chính.

## Giao diện

![Đề tài đang chờ duyệt.](hinh/uc-3-18-danh-sach.png)

*Đề tài đang chờ duyệt.*

![Xem chi tiết trước khi quyết định.](hinh/uc-3-18-chi-tiet.png)

*Xem chi tiết trước khi quyết định.*

## Luồng chính

1. Mở Phê duyệt đề tài, bấm Xem chi tiết.
2. Bấm Phê duyệt, hoặc Từ chối kèm lý do.
3. Giảng viên nhận kết quả.

## Quy tắc và trường hợp ngoại lệ

- Không được tự duyệt đề tài mình hướng dẫn (403).
- Từ chối thiếu lý do trả 422.
- Quá hạn phê duyệt của đợt thì không xử lý được.

## Cài đặt

- Giao diện: [TopicApprovalForm.js](../../nckh-demo/src/main/resources/static/js/forms/TopicApprovalForm.js)
- Xử lý nghiệp vụ: [CouncilEvaluationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/CouncilEvaluationManager.java)
- API:
  - `GET /api/v1/evaluations/pending`
  - `POST /api/v1/evaluations/topics/{topic}/approve`
  - `POST /api/v1/evaluations/topics/{topic}/reject`

## Kiểm thử

`DS-03` và `UI-11` đạt phần chặn thiếu lý do.

## Hạn chế

- Thông báo thiếu lý do hiện theo ngôn ngữ trình duyệt, không theo ngôn ngữ đang chọn trong ứng dụng (`UI-11`). Lỗi này có ở mọi biểu mẫu nhập lý do.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.17](UC-3.17-quan-ly-lich-hen.md) · [Tiếp: UC 3.19](UC-3.19-danh-gia-de-tai.md)
