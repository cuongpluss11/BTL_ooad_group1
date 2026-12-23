# UC 3.15 · Theo dõi báo cáo

| | |
| :--- | :--- |
| Tác nhân | Giảng viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.9 |
| Màn hình | `#tracking` |
| Tài khoản mẫu | `gv01` |

## Mô tả

Giảng viên xem báo cáo của các nhóm mình hướng dẫn, chấm điểm quá trình, nhận xét và nhắc nhóm quá hạn.

## Giao diện

![Danh sách báo cáo đã nộp.](hinh/uc-3-15-theo-doi.png)

*Danh sách báo cáo đã nộp.*

![Nhập điểm quá trình và nhận xét.](hinh/uc-3-15-cham-diem.png)

*Nhập điểm quá trình và nhận xét.*

## Luồng chính

1. Mở Theo dõi báo cáo.
2. Xem trước hoặc tải tệp.
3. Bấm Chấm báo cáo, nhập điểm và nhận xét, bấm Lưu đánh giá.
4. Với nhóm quá hạn chưa nộp, gửi nhắc nhở.

## Quy tắc và trường hợp ngoại lệ

- Điểm từ 0 đến 10, bắt buộc có nhận xét.
- Chỉ giảng viên hướng dẫn được chấm (403).
- Hai lần nhắc cách nhau ít nhất 24 giờ. Admin đổi được khoảng này.

## Cài đặt

- Giao diện: [ReportTrackingForm.js](../../nckh-demo/src/main/resources/static/js/forms/ReportTrackingForm.js)
- Xử lý nghiệp vụ: [ReportTrackingManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ReportTrackingManager.java)
- API:
  - `GET /api/v1/reports/tracking`
  - `PUT /api/v1/reports/{id}/evaluation`
  - `POST /api/v1/reports/topics/{topic}/remind`

## Kiểm thử

Nhóm `reports and appointments` đạt: sinh viên đọc lại đúng điểm 8,5.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.14](UC-3.14-quan-ly-sinh-vien-tham-gia.md) · [Tiếp: UC 3.16](UC-3.16-gui-thong-bao-nhom.md)
