# UC 3.17 · Quản lý lịch hẹn

| | |
| :--- | :--- |
| Tác nhân | Giảng viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.18 |
| Màn hình | `#appointments` |
| Tài khoản mẫu | `gv01` |

## Mô tả

Giảng viên khai báo giờ rảnh và phản hồi yêu cầu gặp của sinh viên. Lịch đã xác nhận được nhắc trước 30 phút.

## Giao diện

![Một lịch đã xác nhận và một lịch đang chờ.](hinh/uc-3-17-danh-sach.png)

*Một lịch đã xác nhận và một lịch đang chờ.*

![Khai báo ghi chú và khung giờ rảnh.](hinh/uc-3-17-lich-ranh.png)

*Khai báo ghi chú và khung giờ rảnh.*

![Từ chối phải có lý do.](hinh/uc-3-17-tu-choi.png)

*Từ chối phải có lý do.*

## Luồng chính

1. Mở Quản lý lịch hẹn.
2. Bấm Xác nhận, hoặc Từ chối kèm lý do.
3. Khi xác nhận, hệ thống đặt lịch nhắc cho cả hai người trên web và email.
4. Có thể hủy lịch đã xác nhận nếu nêu lý do.

## Quy tắc và trường hợp ngoại lệ

- Không xác nhận được hai lịch trùng giờ (409).
- Từ chối hoặc hủy thiếu lý do trả 422.
- Lịch bị hủy thì việc nhắc cũng bị hủy.

## Cài đặt

- Giao diện: [AppointmentManagementForm.js](../../nckh-demo/src/main/resources/static/js/forms/AppointmentManagementForm.js)
- Xử lý nghiệp vụ: [AppointmentCoordinator](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java)
- API:
  - `GET /api/v1/appointments/supervision`
  - `POST /api/v1/appointments/{id}/confirm`
  - `POST /api/v1/appointments/{id}/reject`
  - `POST /api/v1/appointments/{id}/cancel`
  - `PUT /api/v1/appointments/schedule-note`

## Kiểm thử

`CONC-03`, `BG-01` đạt. Nhắc lịch tới sau 0,48 đến 1,01 s kể từ mốc nhắc, đủ hai email.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.16](UC-3.16-gui-thong-bao-nhom.md) · [Tiếp: UC 3.18](UC-3.18-phe-duyet-de-tai.md)
