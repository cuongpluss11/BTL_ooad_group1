# UC 3.22 · Phân công hội đồng

| | |
| :--- | :--- |
| Tác nhân | Trưởng khoa |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.14 |
| Màn hình | `#councils`, `#councils/APPEAL` |
| Tài khoản mẫu | `dean01` |

## Mô tả

Trưởng khoa lập hội đồng nghiệm thu cho đề tài hoặc hội đồng phúc khảo cho đơn khiếu nại. Hệ thống chặn các trường hợp xung đột lợi ích.

## Giao diện

![Đơn phúc khảo đang chờ phân công.](hinh/uc-3-22-phan-cong.png)

*Đơn phúc khảo đang chờ phân công.*

![Chọn đề tài và thành viên.](hinh/uc-3-22-hoi-dong-phuc-khao.png)

*Chọn đề tài và thành viên.*

## Luồng chính

1. Mở Phân công hội đồng, chọn loại hội đồng.
2. Bấm Phân công, chọn đề tài và thành viên.
3. Với hội đồng nghiệm thu, nhập thêm thứ tự phiên, giờ và phòng nếu có.
4. Lưu. Thành viên được phân công nhận thông báo.

## Quy tắc và trường hợp ngoại lệ

- Không chọn được giảng viên hướng dẫn, chính Trưởng khoa, hoặc người đã chấm vòng đầu khi lập hội đồng phúc khảo (422).
- Mỗi vòng của một đề tài chỉ có một hội đồng (409).

## Cài đặt

- Giao diện: [CouncilAssignmentForm.js](../../nckh-demo/src/main/resources/static/js/forms/CouncilAssignmentForm.js)
- Xử lý nghiệp vụ: [ScheduleAndCouncilManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ScheduleAndCouncilManager.java)
- API:
  - `GET /api/v1/councils/candidates`
  - `POST /api/v1/councils/assignments`

## Kiểm thử

`DS-06` đạt cho cả hai loại hội đồng.

## Hạn chế

- Đặc tả yêu cầu số thành viên tối thiểu. Bản demo chấp nhận từ 1 đến 30 người và chưa có mức tối thiểu cấu hình được.
- Danh sách chọn vẫn hiện người có xung đột; hệ thống chỉ báo lỗi khi lưu.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.21](UC-3.21-lich-trinh-dot.md) · [Tiếp: UC 3.23](UC-3.23-bao-cao-dot.md)
