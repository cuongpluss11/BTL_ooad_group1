# UC 3.10 · Khiếu nại điểm

| | |
| :--- | :--- |
| Tác nhân | Sinh viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.6 |
| Màn hình | `#appeals` |
| Tài khoản mẫu | `24020052` |

## Mô tả

Thành viên nhóm gửi đơn đề nghị phúc khảo sau khi có kết quả. Đơn có mã theo dõi để nhóm biết đang xử lý tới đâu.

## Giao diện

![Bước đầu: chọn đề tài để kiểm tra thời hạn.](hinh/uc-3-10-gui-khieu-nai.png)

*Bước đầu: chọn đề tài để kiểm tra thời hạn.*

![Đơn đã gửi, có mã theo dõi và tệp minh chứng.](hinh/uc-3-10-don-cua-toi.png)

*Đơn đã gửi, có mã theo dõi và tệp minh chứng.*

## Luồng chính

1. Bấm Gửi khiếu nại, chọn đề tài.
2. Hệ thống kiểm tra thời hạn.
3. Nhập lý do, đính kèm minh chứng rồi gửi.
4. Đề tài chuyển sang trạng thái Đang phúc khảo, Trưởng khoa nhận thông báo để lập hội đồng.

## Quy tắc và trường hợp ngoại lệ

- Chỉ nhận đơn trong 7 ngày làm việc sau khi công bố. Cuối tuần và ngày lễ không tính.
- Bắt buộc có lý do và minh chứng PDF, DOCX hoặc ZIP.
- Mỗi đề tài chỉ có một đơn đang mở (409 nếu gửi thêm).

## Cài đặt

- Giao diện: [GradeAppealSubmissionForm.js](../../nckh-demo/src/main/resources/static/js/forms/GradeAppealSubmissionForm.js)
- Xử lý nghiệp vụ: [GradeAppealManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/GradeAppealManager.java)
- API:
  - `GET /api/v1/appeals/topics/{topic}/window`
  - `POST /api/v1/appeals/topics/{topic}`
  - `GET /api/v1/appeals`

## Kiểm thử

`DS-06` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.9](UC-3.09-xem-ket-qua.md) · [Tiếp: UC 3.11](UC-3.11-de-xuat-de-tai.md)
