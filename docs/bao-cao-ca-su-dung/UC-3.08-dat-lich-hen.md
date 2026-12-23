# UC 3.8 · Đặt lịch hẹn

| | |
| :--- | :--- |
| Tác nhân | Sinh viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.16 |
| Màn hình | `#booking` |
| Tài khoản mẫu | `24020052` |

## Mô tả

Sinh viên xem ghi chú và khung giờ rảnh của giảng viên hướng dẫn, rồi gửi yêu cầu gặp trực tiếp hoặc trực tuyến.

## Giao diện

![Chọn một khung giờ rảnh thì hệ thống điền sẵn giờ bắt đầu và kết thúc.](hinh/uc-3-08-dat-lich.png)

*Chọn một khung giờ rảnh thì hệ thống điền sẵn giờ bắt đầu và kết thúc.*

![Các yêu cầu đang chờ giảng viên phản hồi.](hinh/uc-3-08-lich-cua-toi.png)

*Các yêu cầu đang chờ giảng viên phản hồi.*

## Luồng chính

1. Bấm Đặt lịch hẹn, chọn đề tài.
2. Chọn khung giờ rảnh hoặc tự nhập giờ.
3. Chọn hình thức, nhập địa điểm hoặc đường dẫn, nội dung trao đổi.
4. Bấm Gửi yêu cầu. Giảng viên nhận thông báo và phản hồi ở UC 3.17.

## Quy tắc và trường hợp ngoại lệ

- Chỉ đặt được với giảng viên hướng dẫn của nhóm mình.
- Giờ kết thúc phải sau giờ bắt đầu và ở tương lai.
- Yêu cầu trùng khung giờ với yêu cầu đang chờ bị từ chối (409).

## Cài đặt

- Giao diện: [AppointmentBookingForm.js](../../nckh-demo/src/main/resources/static/js/forms/AppointmentBookingForm.js)
- Xử lý nghiệp vụ: [AppointmentCoordinator](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java)
- API:
  - `GET /api/v1/appointments/schedule-note/{lecturer}`
  - `POST /api/v1/appointments`
  - `GET /api/v1/appointments`

## Kiểm thử

Nhóm `reports and appointments` và `CONC-03` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.7](UC-3.07-nop-bao-cao.md) · [Tiếp: UC 3.9](UC-3.09-xem-ket-qua.md)
