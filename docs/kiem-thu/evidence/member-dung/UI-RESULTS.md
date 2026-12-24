# Kiểm thử giao diện của Dũng · 24/12/2026

Đo bằng Playwright ([`check-ui-dung.py`](../../../../scripts/check-ui-dung.py)) trên Chrome 159, khung 1440×950, stack `nckh-qa-dung` (cổng 8183), mã ứng dụng `0571df6`. Chạy ba lượt liên tiếp, kết quả thô ở [`ui-raw.txt`](ui-raw.txt).

| Ca | Kết quả đo | Đánh giá |
|---|---|---|
| UI-10, đề tài chờ duyệt (`NCKH-003`) | Tên, mục tiêu và chỉ tiêu tối đa đều sửa được. | Đạt 3/3 lượt. |
| UI-10, đề tài đã duyệt (`NCKH-001`) | Biểu mẫu không còn ba trường cốt lõi. Giảng viên chỉ sửa được tiêu chí tuyển chọn, sản phẩm dự kiến và tài liệu hướng dẫn. | Đạt 3/3 lượt. |
| UI-11, bỏ trống lý do | Bảy thao tác đều bị chặn và không gửi yêu cầu ghi nào: từ chối đơn, hủy phân công, từ chối lịch hẹn, từ chối đề tài, khóa tài khoản, từ chối báo cáo lỗi, hủy ca. | Đạt 3/3 lượt. |
| UI-11, xác nhận trước khi thực hiện | Hủy phân công, hủy ca, khóa tài khoản và thu hồi thông báo đều mở hộp thoại. | Đạt 3/3 lượt. |
| UI-11, thông báo lỗi tiếng Việt | Chrome tiếng Anh hiện "Please fill out this field." dù giao diện đang là tiếng Việt. Chrome tiếng Việt hiện "Vui lòng điền vào trường này." | Không đạt. Xem Lỗi 1. |
| UI-13, thu hồi phiên | Trang của sinh viên về màn hình đăng nhập sau 0,118 s, 0,138 s và 0,132 s, tính từ lúc admin bấm khóa. Trang hiện "Phiên đăng nhập đã được thu hồi.", `/auth/me` trả 401. | Đạt 3/3 lượt. |

Cả ba lượt không có ngoại lệ JavaScript hay phản hồi 5xx.

## Giới hạn

- Đơn đăng ký, phân công, lịch hẹn, báo cáo lỗi, ca và thông báo ở UI-11 dùng dữ liệu giả lập trong trình duyệt. Duyệt đề tài và khóa tài khoản dùng dữ liệu thật của stack.
- UI-10 chỉ kiểm biểu mẫu, chưa gọi thẳng API để thử sửa trường đã khóa.

## Lỗi, chưa sửa mã

1. Thông báo bắt buộc nhập theo ngôn ngữ của trình duyệt, không theo ngôn ngữ chọn trong ứng dụng, vì biểu mẫu dùng thông báo có sẵn của trình duyệt. Có thể sửa bằng `setCustomValidity()` với chuỗi đã dịch.
