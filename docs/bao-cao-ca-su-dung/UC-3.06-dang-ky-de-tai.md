# UC 3.6 · Đăng ký đề tài

| | |
| :--- | :--- |
| Tác nhân | Sinh viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.4 |
| Màn hình | `#topic/<mã>`, `#registrations` |
| Tài khoản mẫu | `24020196` |

## Mô tả

Sinh viên gửi hồ sơ vào đề tài đang nhận đăng ký rồi theo dõi kết quả. Hệ thống lưu bản chụp hồ sơ tại lúc gửi, nên thay đổi hồ sơ sau đó không ảnh hưởng đơn đã nộp.

## Giao diện

![Hộp thoại xác nhận trước khi gửi hồ sơ.](hinh/uc-3-06-xac-nhan-dang-ky.png)

*Hộp thoại xác nhận trước khi gửi hồ sơ.*

![Đăng ký của tôi. Khi một đơn được duyệt, đơn còn lại tự hủy.](hinh/uc-3-06-dang-ky-cua-toi.png)

*Đăng ký của tôi. Khi một đơn được duyệt, đơn còn lại tự hủy.*

![Đề tài đủ người hiện cảnh báo và không còn nút đăng ký.](hinh/uc-3-06-het-chi-tieu.png)

*Đề tài đủ người hiện cảnh báo và không còn nút đăng ký.*

## Luồng chính

1. Mở đề tài, bấm Đăng ký đề tài.
2. Hệ thống kiểm tra ca đăng ký, chỉ tiêu, GPA và năm học.
3. Nếu chưa đạt tiêu chí, sinh viên nhập lý do đăng ký ngoại lệ.
4. Bấm Gửi đăng ký. Giảng viên nhận thông báo.

## Quy tắc và trường hợp ngoại lệ

- Chỉ đăng ký được khi ca đang mở và đề tài còn chỗ.
- Bấm đúp hoặc gửi lại chỉ tạo một đơn nhờ khóa `Idempotency-Key`.
- Sinh viên đang tham gia một đề tài không đăng ký thêm được.

## Cài đặt

- Giao diện: [TopicRegistrationForm.js](../../nckh-demo/src/main/resources/static/js/forms/TopicRegistrationForm.js), [TopicSearchForm.js](../../nckh-demo/src/main/resources/static/js/forms/TopicSearchForm.js)
- Xử lý nghiệp vụ: [TopicRegistrationManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicRegistrationManager.java)
- API:
  - `GET /api/v1/registrations/topics/{topic}/eligibility`
  - `POST /api/v1/registrations/topics/{topic}`
  - `GET /api/v1/registrations`

## Kiểm thử

`DS-04` và `UI-08` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.5](UC-3.05-ho-so-ca-nhan.md) · [Tiếp: UC 3.7](UC-3.07-nop-bao-cao.md)
