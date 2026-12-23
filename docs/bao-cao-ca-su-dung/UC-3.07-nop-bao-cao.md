# UC 3.7 · Nộp báo cáo

| | |
| :--- | :--- |
| Tác nhân | Sinh viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.5 |
| Màn hình | `#workspace/<đề tài>/reports` |
| Tài khoản mẫu | `24020052` |

## Mô tả

Thành viên nhóm nộp báo cáo định kỳ hoặc báo cáo tổng kết theo hạn của đợt. Nộp lại sẽ tạo phiên bản mới, bản cũ vẫn được giữ. Demo có thêm các mục báo cáo riêng do giảng viên giao.

## Giao diện

![Biểu mẫu nộp báo cáo.](hinh/uc-3-07-nop-bao-cao.png)

*Biểu mẫu nộp báo cáo.*

![Báo cáo vừa nộp có nhãn Đúng hạn.](hinh/uc-3-07-danh-sach-bao-cao.png)

*Báo cáo vừa nộp có nhãn Đúng hạn.*

## Luồng chính

1. Mở đề tài của mình, chọn Báo cáo.
2. Bấm Nộp báo cáo, chọn loại, nhập ghi chú và chọn tệp.
3. Hệ thống quét tệp, lưu phiên bản, gắn nhãn đúng hạn hoặc trễ hạn.
4. Giảng viên hướng dẫn nhận thông báo.

## Quy tắc và trường hợp ngoại lệ

- Tệp PDF, DOCX, RAR, ZIP, tối đa 50 MB.
- Quá hạn vẫn nộp được nhưng có nhãn trễ hạn. Đến giờ nghiệm thu thì ngừng nhận.
- Người ngoài nhóm không nộp và không tải được tệp (403).

## Cài đặt

- Giao diện: [ReportSubmissionForm.js](../../nckh-demo/src/main/resources/static/js/forms/ReportSubmissionForm.js), [ReportAssignmentForm.js](../../nckh-demo/src/main/resources/static/js/forms/ReportAssignmentForm.js)
- Xử lý nghiệp vụ: [ReportTrackingManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ReportTrackingManager.java)
- API:
  - `GET /api/v1/reports/topics/{topic}/context`
  - `POST /api/v1/reports/topics/{topic}`
  - `GET /api/v1/reports/{id}/files/{file}`

## Kiểm thử

Nhóm `reports and appointments` và `assigned reports` đạt. Tệp 45 MB tải lên với P95 5,03 s và 8,41 s ở hai lượt đo (`LT-05`, `RCV-05`).

## Hạn chế

- Trên điện thoại 390 px, trang tràn ngang 173 px và nút Nộp báo cáo nằm ngoài khung nhìn (`UI-04`).
- Chưa có thanh tiến độ đề tài (`UI-09`).

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.6](UC-3.06-dang-ky-de-tai.md) · [Tiếp: UC 3.8](UC-3.08-dat-lich-hen.md)
