# UC 3.9 · Xem kết quả

| | |
| :--- | :--- |
| Tác nhân | Sinh viên |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#results`, `#workspace/<đề tài>/results` |
| Tài khoản mẫu | `24020052` |

## Mô tả

Sinh viên xem điểm quá trình, điểm nghiệm thu, nhận xét của hội đồng và kết quả phúc khảo của các đề tài mình tham gia.

## Giao diện

![Hai đề tài đầu chưa tới ngày công bố nên điểm bị ẩn. Đề tài thứ ba đã có điểm 7,5.](hinh/uc-3-09-ket-qua.png)

*Hai đề tài đầu chưa tới ngày công bố nên điểm bị ẩn. Đề tài thứ ba đã có điểm 7,5.*

## Luồng chính

1. Mở Kết quả đánh giá.
2. Xem từng đề tài: trạng thái, ngày công bố, điểm và nhận xét.
3. Bấm Khiếu nại điểm nếu còn thời hạn.

## Quy tắc và trường hợp ngoại lệ

- Trước ngày công bố, điểm nghiệm thu và nhận xét hội đồng bị ẩn, trang báo Kết quả đánh giá chưa được công bố.
- Sinh viên ngoài nhóm và Admin không xem được điểm (403).

## Cài đặt

- Giao diện: [EvaluationResultView.js](../../nckh-demo/src/main/resources/static/js/views/EvaluationResultView.js)
- Xử lý nghiệp vụ: [CouncilEvaluationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/CouncilEvaluationManager.java)
- API:
  - `GET /api/v1/evaluations/results`
  - `GET /api/v1/evaluations/topics/{topic}/result`

## Kiểm thử

Nhóm `UC 3.9 & 3.26` và `UI-16` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.8](UC-3.08-dat-lich-hen.md) · [Tiếp: UC 3.10](UC-3.10-khieu-nai-diem.md)
