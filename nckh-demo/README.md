# Cổng nghiên cứu sinh viên UET

Ứng dụng demo tiếng Việt cho Hệ thống quản lý sinh viên nghiên cứu khoa học của Trường Đại học Công nghệ, Đại học Quốc gia Hà Nội. Mã nguồn nằm trong `nckh-demo`. Các tài liệu tham chiếu nằm trong [baseline-logs](../baseline-logs) và [Thiết kế chi tiết](../assignment%2003/Thi%E1%BA%BFt%20k%E1%BA%BF%20chi%20ti%E1%BA%BFt).

## Chạy bằng Docker

Từ thư mục `assignment-03-nckh/nckh-demo`, chạy với Docker Engine và Docker Compose đang hoạt động.

```powershell
docker compose up -d --build
docker compose ps
```

| Thành phần | Địa chỉ |
| --- | --- |
| Cổng NCKH | [localhost:8080](http://localhost:8080) |
| Health check | [localhost:8080/actuator/health](http://localhost:8080/actuator/health) |
| Mailpit | [localhost:8025](http://localhost:8025) |
| Mock Nhà trường | `http://localhost:8091/university/students/24020001/academic` |
| Mock Khoa | `http://localhost:8092/faculty/sync` |

Lần đầu, Compose tải image và đợi MySQL cùng ClamAV sẵn sàng. MySQL và cổng quét ClamAV ở trong mạng Docker. Flyway tự chạy khi backend khởi động.

- **V1** tạo 27 bảng nghiệp vụ InnoDB, khóa ngoại, ràng buộc chỉ tiêu, khóa duy nhất cho thành viên đang hoạt động và trigger chống sửa hoặc xóa nhật ký.
- **V2** nạp 11 tài khoản giả lập, 6 đề tài và 5 đợt mẫu ở các giai đoạn khác nhau. Mốc được tính theo giờ Việt Nam tại lần chạy migration để có thể demo song song các nghiệp vụ.
- **V3** bổ sung phạm vi hội đồng theo từng đơn phúc khảo và số phiên bản nộp báo cáo. Số bảng nghiệp vụ vẫn là 27.
- **V4** cấu hình một đợt hiển thị trên lịch NCKH và gắn thông báo của giảng viên với đề tài. Đợt mới sẽ hiển thị sau khi Trưởng khoa công bố.

Dữ liệu MySQL và tệp đính kèm nằm trong các volume `mysql-data` và `file-storage`. Có thể tạm dừng bằng `docker compose stop` và chạy lại bằng `docker compose up -d`. Xem quá trình migrate hoặc lỗi khởi động bằng `docker compose logs --tail 60 backend`.

Mặc định ứng dụng dùng HTTP trên loopback. Khi có kho khóa PKCS#12 và chứng chỉ tin cậy, đặt kho khóa vào `tls/server.p12`, truyền mật khẩu qua biến `NCKH_TLS_PASSWORD` và chạy lệnh sau để bật TLS 1.3 cùng cookie `Secure`.

```powershell
docker compose -f docker-compose.yml -f compose.tls.yml up -d --build
```

Máy ít RAM có thể chạy profile mô phỏng ClamAV. Profile này chỉ nhận dạng mẫu kiểm thử EICAR chuẩn qua SHA-256. Các phép kiểm chứng quét mã độc dùng Compose mặc định với ClamAV thật.

```powershell
docker compose -f docker-compose.yml -f compose.mock-clamav.yml up -d --build
```

## Tài khoản demo và ca sử dụng

Bấm **Đăng nhập → Tài khoản trình diễn** để điền nhanh tài khoản. Mật khẩu demo chung là `Demo@123456`. CSDL lưu các giá trị BCrypt có salt riêng.

| Vai trò | Tài khoản | Luồng trên web |
| --- | --- | --- |
| Mọi người dùng | Tất cả | Đăng nhập và tra cứu đề tài đã duyệt, UC 2.1–2.2 |
| Sinh viên | `sv01`, `sv02`, `sv03` | Hồ sơ, đồng bộ học vụ, đăng ký, nộp báo cáo và khiếu nại, UC 2.3–2.6. Đặt lịch hẹn, UC 2.16 |
| Giảng viên | `gv01`, `gv02` | Đề xuất, duyệt hồ sơ sinh viên, theo dõi báo cáo, UC 2.7–2.9. Quản lý đề tài và lịch hẹn, UC 2.17–2.18 |
| Thành viên Hội đồng | `hd01`, `hd02`, `hd03` | Duyệt đề tài, nghiệm thu và phúc khảo, UC 2.10–2.12 |
| Trưởng khoa | `dean01` | Công bố lịch và phân công hội đồng, UC 2.13–2.14 |
| Quản trị viên | `admin01`, `admin02` | Tạo, đóng và hủy ca, thử lại đồng bộ Khoa, phân quyền và khóa tài khoản, UC 2.15, 2.19 |

`dean01` có thêm vai trò giảng viên và hội đồng. `gv01` và `gv02` cũng là thành viên hội đồng. Quyền trên từng đề tài, nhóm, tệp, phiếu điểm và đơn được kiểm tra ở backend. Có thể dùng hai cửa sổ với hồ sơ trình duyệt riêng để xem SSE và mô phỏng các vai trò cùng lúc.

Ngoài 19 UC trong phạm vi Assignment 3, demo có hộp thông báo, gửi và thu hồi thông báo chung, quản lý chỉ tiêu trong ca và đọc nhật ký đã che điểm.

Sinh viên chọn mã đề tài trên thanh điều hướng để mở đề tài đã tham gia trong đợt hiện hành. Mục **Đề tài của tôi** hướng dẫn tra cứu và đăng ký khi sinh viên chưa tham gia. Giảng viên vào **Đề tài hướng dẫn** và chọn tên đề tài trên thẻ. Trong trang đề tài, mở **Thông báo** để gửi cho thành viên nhóm hoặc **Tài liệu** để thêm tệp hướng dẫn. Hội đồng, Trưởng khoa và Quản trị dùng các mục theo vai trò để chấm, phân công và điều phối đề tài.

Nút cạnh tiêu đề cổng thu gọn hoặc mở rộng thanh điều hướng trên máy tính. Bộ chọn **Tiếng Việt / English** ở thanh trên đổi ngôn ngữ giao diện. Trình duyệt nhớ cả hai lựa chọn khi tải lại.

## Kiến trúc và tiến trình

| Tầng | Hiện thực |
| --- | --- |
| Presentation | HTML, CSS và JavaScript trong `src/main/resources/static`. Fetch API, multipart và EventSource |
| Application | `api/controller`, các DTO yêu cầu và `service`. Phân quyền Spring Security và giao dịch theo luồng nghiệp vụ |
| Business Services | `domain`, sáu facade `*DB` và sáu subsystem qua `I*System`. JPA và `@Version` cho phiếu điểm, truy vấn SQL có tham số cho dữ liệu tổng hợp và khóa MySQL |
| Middleware | `security`, `config`, HikariCP, Flyway, REST client, SMTP, bộ lập lịch và ClamAV |

Luồng chính đi từ Trưởng khoa công bố đợt, giảng viên đề xuất, Hội đồng duyệt và khóa trường cốt lõi, đến Quản trị viên mở ca để sinh viên đăng ký. Duyệt sinh viên khóa Account trước ResearchTopic và chốt thành viên trong một giao dịch. Khi hết chỉ tiêu, các đơn chờ của đề tài bị từ chối và các đơn khác của người trúng tuyển trong cùng đợt bị hủy.

Khi đóng ca, hệ thống chốt danh sách nhóm và ghi tác vụ đồng bộ Khoa trong cùng giao dịch. Worker gửi bản chụp sau commit, thử lại lỗi tạm thời và giữ khóa idempotency cho lần gửi lại. Hệ thống lưu lịch nhắc hẹn, đóng ca và mốc đợt trong MySQL để xử lý công việc còn lại khi khởi động lại.

Nghiệm thu và phúc khảo lưu từng phiếu, chỉ tổng hợp khi đủ thành viên được phân công. Kết quả nghiệm thu chỉ hiển thị cho sinh viên của nhóm sau mốc công bố. Hội đồng phúc khảo độc lập và giữ nguyên phiếu nghiệm thu ban đầu. Cửa sổ khiếu nại bỏ qua thứ Bảy, Chủ nhật và danh sách ngày nghỉ trong `system_configs.working_day_holidays`.

Bản demo dùng một mốc báo cáo cho mỗi đợt và giữ lịch sử các lần nộp. Phiếu đánh giá dùng entity JPA có `@Version`. Các truy vấn nghiệp vụ còn lại đi qua facade `*DB` sử dụng JDBC và DDL Assignment 3. Cấu hình TLS tùy chọn dành cho môi trường có chứng chỉ. Chỉ tiêu tải, SLA và phương án sao lưu ở máy độc lập thuộc môi trường triển khai.

## Kiểm chứng DS-01 đến DS-10

Chạy script trên **một stack mới**, vì các kịch bản thay đổi hồ sơ, ca đăng ký, điểm và trạng thái tài khoản mẫu. Stack QA dùng cổng và volume độc lập với bản demo.

```powershell
$env:NCKH_PORT='8180'
$env:NCKH_MAILPIT_PORT='8125'
$env:NCKH_UNIVERSITY_PORT='8191'
$env:NCKH_FACULTY_PORT='8192'
docker compose -p nckh-qa up -d --build
# Đợi http://localhost:8180/actuator/health trả UP, sau đó chạy.
python scripts/check-demo.py
docker compose -p nckh-qa stop
```

| Mã | Điều kiện script kiểm tra |
| --- | --- |
| DS-01 | Cùng phản hồi 401, 5 lần sai, khóa 30 phút, cảnh báo Admin |
| DS-02 | Đồng bộ dữ liệu học vụ, giữ thông tin tự khai, ClamAV chặn EICAR |
| DS-03 | Chặn tự duyệt, Hội đồng phê duyệt, khóa tên và chỉ tiêu đối với giảng viên |
| DS-04 | Idempotency, 20 yêu cầu duyệt song song, một thành viên cho suất cuối |
| DS-05 | Chấm đồng thời trả 409, tổng hợp đủ hội đồng, ẩn điểm trước công bố |
| DS-06 | Cửa sổ khiếu nại, một đơn đang mở, hội đồng độc lập, lưu phiếu chấm ban đầu |
| DS-07 | SSE, gửi email Mailpit và thu hồi thông báo |
| DS-08 | Đóng ca theo lịch, lỗi 503 thử lại, lỗi 422 cần xử lý và giữ nguyên idempotency key |
| DS-09 | Thu hồi phiên và SSE, khóa tài khoản, giữ tối thiểu một Admin hoạt động |
| DS-10 | Admin thấy `[MASKED]`, MySQL chặn UPDATE/DELETE audit và đủ 27 bảng |
