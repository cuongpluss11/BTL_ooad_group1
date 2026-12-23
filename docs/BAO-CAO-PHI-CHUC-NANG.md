# Báo cáo các yêu cầu phi chức năng

Cập nhật 24/12/2026. Tài liệu trình bày cách bản demo `nckh-demo` đáp ứng các yêu cầu trong Đặc tả bổ sung ([Log 01, Mục 3](../baseline-logs/01-REQUIREMENTS-NFR-GLOSSARY.md)) và kết quả đo của từng yêu cầu. Cách đo, dữ liệu và điều kiện chạy nằm trong [Báo cáo kiểm thử](BAO-CAO-KIEM-THU.md).

## 1. Tóm tắt

| Nhóm | Kết quả |
| :--- | :--- |
| Hiệu năng | Đạt các ngưỡng về độ trễ, thông lượng và 500 người dùng. **Thông báo toàn trường không đạt.** |
| Toàn vẹn dữ liệu | Đạt |
| Bảo mật | Đạt trên các mẫu đã thử |
| Tiến trình nền | Đạt |
| Độ tin cậy | Đạt với sự cố loại 1. Chưa có sao lưu theo lịch. |
| Dễ sử dụng | Đạt một phần. Còn lỗi trên điện thoại, chưa thử với người dùng thật. |
| Hỗ trợ, triển khai | Đạt |

Hai việc nên làm trước nếu đưa vào dùng thật là tăng tốc gửi thông báo toàn trường và thiết lập sao lưu tự động.

## 2. Hiệu năng

| Yêu cầu | Ngưỡng | Kết quả đo | Đánh giá |
| :--- | :--- | :--- | :--- |
| Xem danh sách, 100-150 người dùng | P95 < 1,5 s | 1.376 ms qua Internet; 5 ms nội mạng | Đạt |
| Tìm kiếm, lọc | P95 < 2,0 s | 1.327 ms qua Internet; 7 ms nội mạng | Đạt |
| Tải lên tệp tới 50 MB | P95 < 10 s | 5,03 s và 8,41 s (45 MB); 1,46 s (50 MB) | Đạt |
| Tải xuống tệp tới 50 MB | P95 < 10 s | 0,47 s và 2,53 s (45 MB); 0,25 s (50 MB) | Đạt |
| Thông báo cho từng người | < 1,0 s | Tối đa 242 ms khi có 150 người dùng | Đạt |
| Thông báo hiện trên giao diện | < 1,0 s | 24/25 lần từ 203 đến 445 ms, một lần 2.397 ms | Đạt 24/25 |
| Thông báo toàn trường | < 1,0 s | 6,4 đến 126,1 s với 10.513 tài khoản | **Không đạt** |
| Đăng ký, xét duyệt | ≥ 100 giao dịch/phút | 122 giao dịch/phút; thử tiếp đạt 600 | Đạt |
| Tra cứu | ≥ 250 yêu cầu/phút | 301, chạy cùng lúc với giao dịch ghi | Đạt |
| Sức chứa giờ cao điểm | ≥ 500 người dùng | 500 người dùng ảo, 0% lỗi | Đạt |
| Quy mô dữ liệu | 10.000 SV, 500 GV, 300 đề tài | 10.005 SV, 508 GV và cán bộ, 319 đề tài | Đạt |

Các tệp lớn được đo ở nhiều máy khác nhau nên có hai hoặc ba số.

**Cách cài đặt**

- Danh sách được chia trang ở máy chủ. Kết nối CSDL dùng chung một nhóm tối đa 30 kết nối.
- Thông báo được ghi vào bảng chờ gửi trong cùng giao dịch với nghiệp vụ, sau đó tiến trình nền đẩy tới trình duyệt qua SSE và gửi email.
- Tệp tải lên được lưu, tính SHA-256 và quét mã độc trước khi báo thành công, nên thời gian tải lên đã gồm thời gian quét.

**Vì sao thông báo toàn trường chậm.** Mỗi vòng quét chỉ lấy 24 thông báo rồi nghỉ 250 ms. Với 10.513 người nhận, riêng thời gian nghỉ đã khoảng 110 giây. Hướng sửa là lấy nhiều thông báo hơn mỗi vòng và quét tiếp ngay khi bảng chờ còn việc.

## 3. Toàn vẹn dữ liệu

| Yêu cầu | Cách cài đặt | Kết quả kiểm thử |
| :--- | :--- | :--- |
| Không vượt chỉ tiêu 1 đến 5 sinh viên | Khóa dòng đề tài trong giao dịch duyệt | 20 yêu cầu tranh suất cuối: 1 thành công, 19 nhận 409 |
| Mỗi sinh viên chỉ tham gia một đề tài trong đợt | Ràng buộc duy nhất trong CSDL, tự hủy đơn đang chờ khác | Không có bản ghi trùng (`DS-04`) |
| Bấm đúp chỉ tạo một bản ghi | Khóa `Idempotency-Key` khi đăng ký và nộp báo cáo | Gửi lại nhận đúng mã cũ (`DS-04`, `UI-08`) |
| Chấm điểm đồng thời không ghi đè | Phiếu riêng cho từng người, kiểm tra số phiên bản | 2 phiên cùng sửa: 1 thành công, 1 nhận 409 |
| Chỉ tính điểm khi đủ phiếu | Tính trung bình khi mọi thành viên được phân công đã chấm | Đạt (`DS-05`) |
| Dữ liệu đúng sau khôi phục | Đối soát tệp với SHA-256, đánh dấu tệp thiếu hoặc sai | Không sai lệch chỉ tiêu, thành viên, điểm (`RCV-05`) |

## 4. Bảo mật

| Yêu cầu | Cách cài đặt | Kết quả kiểm thử |
| :--- | :--- | :--- |
| Không lưu mật khẩu dạng thường | Lưu mã băm BCrypt | Không lộ mã băm trong phản hồi nào đã thử |
| Phiên hết hạn sau 30 phút | Mã phiên ngẫu nhiên, CSDL chỉ giữ bản băm; kênh SSE không tự gia hạn | 200 ở phút 29, 401 ở phút 31 |
| Chống dò mật khẩu | Sai 5 lần trong 5 phút thì khóa 30 phút, báo Admin | Admin nhận cảnh báo sau 2,59 s |
| Phân quyền theo 5 vai trò | Kiểm tra vai trò ở API và quyền sở hữu ở tầng nghiệp vụ | 13/13, 14/14 và 5/5 yêu cầu vượt quyền bị chặn, báo Admin sau 0,32 s |
| Mã hóa đường truyền | TLS 1.3 qua `compose.tls.yml` | Nhận TLS 1.3, từ chối TLS 1.2 |
| Chống giả mạo yêu cầu | Mã CSRF, cookie `HttpOnly` và `Secure` | Thiếu mã CSRF trả 403 |
| Quét mã độc mọi tệp | Kiểm tra đuôi, nội dung thật của tệp, rồi quét bằng ClamAV | Chặn `.exe`, PDF giả và mẫu EICAR. ClamAV dừng thì từ chối tệp (503) |
| Ẩn điểm trước ngày công bố | API không trả điểm; Admin không xem được điểm | Đạt (`UI-16`, `DS-05`) |
| Nhật ký không sửa được | Trigger MySQL chặn sửa và xóa; điểm hiện `[MASKED]` với Admin | Đạt (`SEC-04`, `FI-05`) |

Ngưỡng 99,99% của đặc tả cần số liệu vận hành lâu dài. Kết quả ở đây chỉ cho biết mọi yêu cầu vượt quyền trong mẫu thử đều bị chặn.

Bản chạy mặc định dùng HTTP để dễ trình diễn. Khi triển khai thật phải bật TLS.

## 5. Tiến trình chạy ngầm

| Yêu cầu | Ngưỡng | Kết quả đo | Đánh giá |
| :--- | :--- | :--- | :--- |
| Mở và đóng ca đăng ký | ≤ 1 phút | 0,66 s và 0,77 s | Đạt |
| Chuyển giai đoạn của đợt | ≤ 1 phút | 1,71 s | Đạt |
| Gắn nhãn trễ hạn | 100% tệp nộp sau hạn | Các bài nộp sau hạn trong mẫu thử đều có nhãn | Đạt trên mẫu thử |
| Nhắc lịch hẹn trước 30 phút | Web và email cho cả hai người | Tới sau 0,48-1,01 s kể từ mốc nhắc, đủ 2 email | Đạt |
| Gửi danh sách sang Khoa | ≤ 5 phút | 1,48 s | Đạt |
| Xử lý bù sau gián đoạn | 100% việc bị lỡ | Cả 3 loại việc chạy bù xong sau 12,25 s | Đạt |

Việc chạy ngầm được lưu trong CSDL nên không mất khi khởi động lại. Khi API Khoa lỗi tạm thời, hệ thống gửi lại với khoảng chờ tăng dần và cùng một khóa để Khoa không nhận trùng. Khi Khoa từ chối dữ liệu, Admin được báo để xem và gửi lại.

## 6. Độ tin cậy

| Yêu cầu | Ngưỡng | Kết quả | Đánh giá |
| :--- | :--- | :--- | :--- |
| Sự cố loại 1, hỏng ứng dụng | RPO = 0 | Giữ 1.151/1.151 đăng ký đã xác nhận khi tắt đột ngột | Đạt |
| Thời gian phục hồi | RTO ≤ 2 giờ | Khởi động lại 10-13,55 s; khôi phục CSDL 7,33-28,77 s | Đạt trên dữ liệu thử |
| Sự cố loại 2, mất nơi lưu trữ chính | CSDL ≤ 15 phút, tệp ≤ 24 giờ | Mới thử sao lưu và khôi phục thủ công | Chưa cài đặt sao lưu theo lịch |
| Thời gian hoạt động | ≥ 99,5%/tháng | Cần vận hành ít nhất một tháng | Chưa kiểm được |

Khi dịch vụ ngoài gặp lỗi:

- **API Nhà trường:** hồ sơ cũ được giữ nguyên, sinh viên thấy cảnh báo.
- **ClamAV:** hệ thống từ chối tệp mới, các chức năng khác vẫn chạy.
- **Máy chủ thư:** thông báo trên web vẫn tới. Email được thử lại 5 lần, nhưng sẽ mất nếu máy chủ thư dừng quá khoảng 33 giây.

## 7. Dễ sử dụng

| Yêu cầu | Kết quả | Đánh giá |
| :--- | :--- | :--- |
| Giao diện tiếng Việt | Tiếng Việt đầy đủ, có thêm tiếng Anh. Nhiều thông báo lỗi nghiệp vụ chưa có bản tiếng Anh. | Đạt phần tiếng Việt |
| Trình duyệt | Luồng chính chạy trên Chrome, Edge, Firefox và WebKit | Đạt, chưa thử Safari thật |
| Các cỡ màn hình | 1440 và 1366 px đạt. Ở 768 px nút Tải tệp bị ngắt chữ. Ở 390 px trang Báo cáo tràn ngang 173 px. | Đạt một phần |
| Thông báo lỗi rõ ràng | Nêu nguyên nhân bằng tiếng Việt. Riêng lỗi thiếu lý do hiện theo ngôn ngữ trình duyệt. | Đạt một phần |
| Nhãn màu trạng thái, thanh tiến độ | Có nhãn màu. Chưa có thanh tiến độ. | Đạt một phần |
| Tối đa 3 lần nhấp từ trang chính | Menu dẫn thẳng tới từng chức năng, chưa đếm số lần nhấp | Chưa đo |
| 90% người mới làm quen trong 10 phút | Cần người dùng thật tham gia | Chưa đo |

## 8. Hỗ trợ và triển khai

| Yêu cầu | Kết quả | Đánh giá |
| :--- | :--- | :--- |
| Đổi tham số không cần sửa mã | Admin đổi ngưỡng khóa đăng nhập, giới hạn tệp, ngày nghỉ, khoảng cách nhắc nộp trong Cấu hình hệ thống | Đạt |
| Triển khai bằng Docker trong 30 phút | Dựng từ đầu mất 76-89 s trên GitHub Actions | Đạt |
| Kiến trúc mô-đun | Sáu hệ thống con sau giao diện riêng, thay được dịch vụ ngoài bằng bản giả lập | Đạt |
| Xuất dữ liệu | Báo cáo đợt ra CSV, JSON; gửi danh sách sang Khoa bằng REST | Đạt |

## 9. Việc còn thiếu

1. Gửi thông báo toàn trường quá chậm.
2. Chưa có sao lưu theo lịch và diễn tập sự cố loại 2.
3. Mất email khi máy chủ thư dừng quá 33 giây.
4. Thu hồi thông báo đúng lúc email đang gửi vẫn để lọt 1 trong 27 lần thử.
5. Trang Báo cáo tràn ngang trên điện thoại.
6. Chưa đo với người dùng thật, chưa theo dõi thời gian hoạt động, chưa kiểm việc lưu nhật ký 24 tháng và kho tệp 100 GB.
