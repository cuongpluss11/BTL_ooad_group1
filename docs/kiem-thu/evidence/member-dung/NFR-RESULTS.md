# Kiểm thử NFR của Dũng · 24/12/2026

Đo bằng [`check-nfr-dung.py`](../../../../scripts/check-nfr-dung.py) trên stack `nckh-qa-dung` (Docker Desktop, Windows 11), mã ứng dụng `0571df6`. Từ bản này tới `main` `b984fc9` chỉ có phần tải tệp và quét ClamAV thay đổi, không đụng tới ca đăng ký và đồng bộ Khoa.

Số liệu thô: [`nfr-raw.txt`](nfr-raw.txt). Nhật ký kiểm toán, tác vụ đồng bộ và yêu cầu WireMock nhận được: [`nfr-db-wiremock.txt`](nfr-db-wiremock.txt).

| Ca | Kết quả đo | Đánh giá |
|---|---|---|
| BG-03, tự mở ca | Ca chuyển OPEN sau giờ hẹn 0,66 s. Sinh viên nhận thông báo, có `SHIFT_OPENED`. | Đạt ngưỡng 60 s (1 lượt). |
| BG-03, tự đóng ca | Ca chuyển CLOSED sau giờ hẹn 0,77 s. Đề tài đủ sinh viên sang IN_PROGRESS, đơn còn chờ chuyển REJECTED, có `SHIFT_CLOSED`. | Đạt ngưỡng 60 s (1 lượt). |
| BG-03, đồng bộ Khoa | Tác vụ COMPLETED sau giờ đóng ca 1,48 s. WireMock nhận đúng 1 yêu cầu. | Đạt ngưỡng 5 phút (1 lượt). |
| FI-01, `503` | Gửi lại sau 2,04 s, 2,05 s và 2,06 s, đúng mức lùi 2 s của lần đầu. Tác vụ tự COMPLETED ở lần gửi thứ hai. | Đạt 3/3 lượt theo kịch bản đã sửa. Xem Điểm 1. |
| FI-01, `429` kèm `Retry-After: 3` | Gửi lại sau 3,05 s, tác vụ tự COMPLETED. | Đạt (1 lượt). |
| FI-01, phản hồi chậm 5 s | Tác vụ ghi lỗi và về PENDING, `retry_count=1`. Lần gửi thứ hai cách lần đầu 5,54 đến 5,55 s ở cả ba lượt, sau đó COMPLETED. | Đạt 3/3 lượt. |
| FI-01, `422` | Tác vụ chuyển FAILED_INTERVENTION_REQUIRED và admin có thông báo trong vòng 60 s sau giờ đóng ca. Admin bấm gửi lại thì COMPLETED, giữ nguyên khóa và nội dung. | Đạt 3/3 lượt. |
| RCV-03, lease quá hạn | Đặt tác vụ về IN_PROGRESS với hạn đã qua 10 s. Worker lấy lại, ghi `SYSTEM_FACULTY_SYNC_RECOVERED` và gửi lại cùng `Idempotency-Key`, cùng nội dung. | Đạt (1 lượt). |
| JUnit `FacultyFaultInjectionTest` | 4 ca: `429` theo `Retry-After`, `503` lùi theo hàm mũ, timeout thử lại được, `422` không thử lại. Toàn bộ `mvn -B test` trên `b984fc9`: 56 ca, 0 lỗi ([`junit.txt`](junit.txt)). | Đạt. |

## Ghi chú về kịch bản

1. Kịch bản FI-01 đã được sửa trong ngày 24/12/2026. Bản cũ yêu cầu `503` chờ đúng `Retry-After`, còn thiết kế chỉ nêu `Retry-After` cho `429` và cho lỗi `5xx` lùi theo hàm mũ. Hai lượt đầu ghi FAIL trong `nfr-raw.txt` vì chấm theo bản cũ. Mã ứng dụng không đổi.
2. `ke-hoach-kiem-thu.md` ghi cột `lease_until`, còn bảng `faculty_sync_tasks` lưu hạn lease ở `next_retry_at`. Chỗ này chưa sửa.

## Giới hạn

- BG-03 và RCV-03 chỉ chạy một lượt vì script cần dữ liệu mẫu mới.
- RCV-03 dịch hạn lease trong DB, không chờ đủ 2 phút.
- WireMock chỉ ghi nhận yêu cầu, không khử trùng lặp. Phép đo chứng minh hệ thống gửi lại đúng khóa cũ, chưa chứng minh phía Khoa bỏ qua bản trùng.
