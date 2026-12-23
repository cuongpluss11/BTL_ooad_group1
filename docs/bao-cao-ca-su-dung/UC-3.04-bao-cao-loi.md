# UC 3.4 · Báo cáo lỗi hệ thống

| | |
| :--- | :--- |
| Tác nhân | Mọi người dùng, kể cả khách |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#reportError` |
| Tài khoản mẫu | Khách |

## Mô tả

Gửi phản ánh sự cố kỹ thuật tới Admin. Khách chưa đăng nhập vẫn gửi được nếu để lại email nhận phản hồi.

## Giao diện

![Khách gửi báo cáo lỗi kèm email liên hệ.](hinh/uc-3-04-gui-bao-loi.png)

*Khách gửi báo cáo lỗi kèm email liên hệ.*

## Luồng chính

1. Mở Báo cáo lỗi.
2. Nhập tiêu đề và mô tả. Khách nhập thêm email.
3. Người đã đăng nhập có thể đính kèm tệp.
4. Bấm Gửi báo cáo lỗi. Admin nhận thông báo và xử lý ở UC 3.27.

## Quy tắc và trường hợp ngoại lệ

- Khách bỏ trống hoặc nhập sai email thì bị từ chối (400).
- Khách không được đính kèm tệp.
- Tệp cho phép: PDF, PNG, JPG, ZIP. Mọi tệp đều được quét mã độc.

## Cài đặt

- Giao diện: [SystemConfigAndErrorForm.js](../../nckh-demo/src/main/resources/static/js/forms/SystemConfigAndErrorForm.js)
- Xử lý nghiệp vụ: [SystemErrorReportManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/SystemErrorReportManager.java)
- API:
  - `POST /api/v1/error-reports`

## Kiểm thử

Nhóm `UC 3.4 & 3.27` của `check-demo.py` và `UI-14` đạt.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.3](UC-3.03-xem-thong-bao.md) · [Tiếp: UC 3.5](UC-3.05-ho-so-ca-nhan.md)
