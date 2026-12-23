# Kiểm thử NFR của Dũng · 24/12/2026

Đo bằng [`check-nfr-dung.py`](../../scripts/check-nfr-dung.py) trên stack `nckh-qa-dung` (Docker Desktop, Windows 11), mã ứng dụng `0571df6`. Từ bản này tới `main` `b984fc9` chỉ có phần tải tệp và quét ClamAV thay đổi, không đụng tới ca đăng ký và đồng bộ Khoa.

Số liệu thô: [`nfr-raw.txt`](nfr-raw.txt). Nhật ký kiểm toán, tác vụ đồng bộ và yêu cầu WireMock nhận được: [`nfr-db-wiremock.txt`](nfr-db-wiremock.txt).

| Ca | Kết quả đo | Đánh giá |
|---|---|---|
| BG-03, tự mở ca | Ca chuyển OPEN sau giờ hẹn 0,66 s. Sinh viên nhận thông báo, có `SHIFT_OPENED`. | Đạt ngưỡng 60 s (1 lượt). |
| BG-03, tự đóng ca | Ca chuyển CLOSED sau giờ hẹn 0,77 s. Đề tài đủ sinh viên sang IN_PROGRESS, đơn còn chờ chuyển REJECTED, có `SHIFT_CLOSED`. | Đạt ngưỡng 60 s (1 lượt). |
| BG-03, đồng bộ Khoa | Tác vụ COMPLETED sau giờ đóng ca 1,48 s. WireMock nhận đúng 1 yêu cầu. | Đạt ngưỡng 5 phút (1 lượt). |
| FI-01, `503` kèm `Retry-After: 3` | Gửi lại sau 2,04 s và 2,05 s, sớm hơn 3 s. Tác vụ vẫn tự COMPLETED ở lần gửi thứ hai. | Không đạt theo kịch bản. Xem Điểm 1. |
| FI-01, phản hồi chậm 5 s | Tác vụ ghi lỗi và về PENDING, `retry_count=1`. Lần gửi thứ hai cách lần đầu 5,54 s ở cả hai lượt, sau đó COMPLETED. | Đạt 2/2 lượt. |
| FI-01, `422` | Tác vụ chuyển FAILED_INTERVENTION_REQUIRED và admin có thông báo trong vòng 60 s sau giờ đóng ca. Admin bấm gửi lại thì COMPLETED, giữ nguyên khóa và nội dung. | Đạt 2/2 lượt. |
| RCV-03, lease quá hạn | Đặt tác vụ về IN_PROGRESS với hạn đã qua 10 s. Worker lấy lại, ghi `SYSTEM_FACULTY_SYNC_RECOVERED` và gửi lại cùng `Idempotency-Key`, cùng nội dung. | Đạt (1 lượt). |
| JUnit `FacultyFaultInjectionTest` | 4 ca: `429` theo `Retry-After`, `503` lùi theo hàm mũ, timeout thử lại được, `422` không thử lại. Toàn bộ `mvn -B test` trên `b984fc9`: 56 ca, 0 lỗi ([`junit.txt`](junit.txt)). | Đạt. |

## Điểm cần nhóm thống nhất, chưa sửa mã

1. Kịch bản FI-01 và thiết kế nói khác nhau về `503`. `TESTING-PLAN.md` yêu cầu chờ đúng `Retry-After`, còn thiết kế chỉ nêu `Retry-After` cho `429`, lỗi `5xx` lùi theo hàm mũ. `FacultyApiClient` làm theo thiết kế, nên lần gửi lại đầu tiên luôn sau khoảng 2 s. Nhóm cần sửa kịch bản, hoặc cho `503` đọc `Retry-After` rồi sửa cả thiết kế.
2. `TESTING-PLAN.md` ghi cột `lease_until`, còn bảng `faculty_sync_tasks` lưu hạn lease ở `next_retry_at`.

## Giới hạn

- BG-03 và RCV-03 chỉ chạy một lượt vì script cần dữ liệu mẫu mới.
- RCV-03 dịch hạn lease trong DB, không chờ đủ 2 phút.
- WireMock chỉ ghi nhận yêu cầu, không khử trùng lặp. Phép đo chứng minh hệ thống gửi lại đúng khóa cũ, chưa chứng minh phía Khoa bỏ qua bản trùng.
