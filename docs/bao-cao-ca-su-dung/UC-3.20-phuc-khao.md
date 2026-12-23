# UC 3.20 · Phúc khảo

| | |
| :--- | :--- |
| Tác nhân | Thành viên hội đồng phúc khảo |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.12 |
| Màn hình | `#review` |
| Tài khoản mẫu | `hd02` |

## Mô tả

Hội đồng phúc khảo xem đơn và minh chứng, rồi chấm lại. Điểm của vòng đầu vẫn được lưu để đối chiếu.

## Giao diện

![Đơn được phân công, kèm điểm gốc và minh chứng.](hinh/uc-3-20-danh-sach.png)

*Đơn được phân công, kèm điểm gốc và minh chứng.*

![Phiếu chấm phúc khảo.](hinh/uc-3-20-ghi-phieu.png)

*Phiếu chấm phúc khảo.*

## Luồng chính

1. Mở Hội đồng phúc khảo.
2. Xem lý do và minh chứng.
3. Bấm Nhập điểm, nhập điểm và nhận xét.
4. Khi đủ phiếu, đơn chuyển sang Đã giải quyết và cả nhóm sinh viên nhận thông báo.

## Quy tắc và trường hợp ngoại lệ

- Người đã chấm vòng đầu và giảng viên hướng dẫn không được chấm phúc khảo (403).
- Bắt buộc có nhận xét.

## Cài đặt

- Giao diện: [AppealResolutionForm.js](../../nckh-demo/src/main/resources/static/js/forms/AppealResolutionForm.js)
- Xử lý nghiệp vụ: [GradeAppealManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/GradeAppealManager.java)
- API:
  - `GET /api/v1/appeals/assigned`
  - `GET /api/v1/appeals/{id}/files/{file}`
  - `POST /api/v1/appeals/{id}/resolve`

## Kiểm thử

`DS-06` đạt: hai phiếu 8,2 và 8,8 cho điểm mới 8,5, phiếu vòng đầu giữ nguyên.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.19](UC-3.19-danh-gia-de-tai.md) · [Tiếp: UC 3.21](UC-3.21-lich-trinh-dot.md)
