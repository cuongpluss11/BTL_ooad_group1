# UC 3.19 · Đánh giá đề tài

| | |
| :--- | :--- |
| Tác nhân | Thành viên hội đồng nghiệm thu |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.11 |
| Màn hình | `#defense` |
| Tài khoản mẫu | `hd01` |

## Mô tả

Từng thành viên được phân công đọc báo cáo tổng kết và chấm điểm trên phiếu riêng. Khi mọi người đã chấm, hệ thống tính điểm trung bình.

## Giao diện

![Các đề tài được phân công và phiếu của mình.](hinh/uc-3-19-danh-sach.png)

*Các đề tài được phân công và phiếu của mình.*

![Phiếu chấm nghiệm thu.](hinh/uc-3-19-nhap-diem.png)

*Phiếu chấm nghiệm thu.*

## Luồng chính

1. Mở Chấm nghiệm thu.
2. Bấm Báo cáo tổng kết để đọc bài.
3. Bấm Nhập điểm, nhập điểm 0 đến 10 và nhận xét.
4. Khi đủ phiếu, đề tài chuyển sang Đã đánh giá.

## Quy tắc và trường hợp ngoại lệ

- Giảng viên hướng dẫn và người không được phân công không chấm được (403).
- Hai phiên cùng sửa một phiếu thì phiên lưu sau nhận 409.
- Chỉ chấm được từ ngày nghiệm thu tới trước ngày công bố.

## Cài đặt

- Giao diện: [DefenseEvaluationForm.js](../../nckh-demo/src/main/resources/static/js/forms/DefenseEvaluationForm.js)
- Xử lý nghiệp vụ: [CouncilEvaluationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/CouncilEvaluationManager.java)
- API:
  - `GET /api/v1/evaluations/assigned`
  - `GET /api/v1/evaluations/topics/{topic}/reports`
  - `PUT /api/v1/evaluations/topics/{topic}`

## Kiểm thử

`DS-05` và `CONC-02` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.18](UC-3.18-phe-duyet-de-tai.md) · [Tiếp: UC 3.20](UC-3.20-phuc-khao.md)
