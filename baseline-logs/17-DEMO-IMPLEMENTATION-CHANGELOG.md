# Baseline Log 17 — Cài đặt và nhật ký triển khai Cổng NCKH UET

- **Dự án:** Hệ thống quản lý sinh viên nghiên cứu khoa học, Nhóm 1, Trường Đại học Công nghệ, ĐHQGHN.
- **Phạm vi:** Từ commit đầu tiên có mã nguồn và Docker Compose đến các thay đổi đã thực hiện trong workspace ngày 06/12/2026.
- **Nguồn đối chiếu:** [Baseline Log 16](16-DEMO-IMPLEMENTATION-PLAN.md), commit `9ab3c03` của repository này, mã đang chạy trong `assignment-03-nckh/nckh-demo` và các log build còn lưu dưới `nckh-demo/target`.

## 1. Mốc khởi tạo và bằng chứng

| Mốc | Thay đổi | Bằng chứng |
| --- | --- | --- |
| 25/09/2026 | Khởi tạo dự án mô hình chung Visual Paradigm. | `1b93362` · `Khoi tao file du an vpp chung` |
| 18/11/2026 | Bổ sung phần thiết kế Assignment 2 và package người dùng. | `a59bff1`, `0149bac` |
| 06/12/2026, 14:12 (UTC+7) | Thêm bản demo Spring Boot, cấu hình Docker Compose, migration, giao diện và script kiểm chứng. Đây là mốc sớm nhất Git lưu cho cây `nckh-demo/`. | `git log --reverse -- nckh-demo` · commit `9ab3c03` |
| 06/12/2026, sau mốc Git | Hoàn thiện giao diện UET, chuyển đề tài thành không gian nghiên cứu theo vai trò, thêm thu gọn sidebar và chế độ English. | Mã đang làm việc và các mục 4.1–4.4 bên dưới |

## 2. Thành phần cài đặt

### 2.1. Dịch vụ Docker Compose

| Dịch vụ | Image hoặc bản build | Cổng và dữ liệu |
| --- | --- | --- |
| Backend | `nckh-demo-backend:latest`, build với `maven:3.9-eclipse-temurin-21`, chạy bằng `eclipse-temurin:21-jre` với người dùng `nckh`. | `127.0.0.1:8080`, tệp nghiệp vụ gắn từ volume `file-storage` vào `/var/nckh/files`. |
| MySQL | `mysql:8.0`, InnoDB và `utf8mb4`, database `nckh_db`, múi giờ UTC+7. | Cổng nội bộ `3306`, volume `mysql-data`. |
| ClamAV | `clamav/clamav:stable`, dịch vụ `clamd`. | Cổng nội bộ `3310`, volume `clamav-data`. |
| Mailpit | `axllent/mailpit:v1.27` nhận email giả lập. | SMTP nội bộ `1025`, giao diện `127.0.0.1:8025`. |
| WireMock | `wiremock/wiremock:3.13.2`, đọc ánh xạ Nhà trường và Khoa từ `mock-server/mappings/`. | `127.0.0.1:8091` cho Nhà trường và `127.0.0.1:8092` cho Khoa. |

Dockerfile chép `pom.xml` và chạy `mvn -B dependency:go-offline` trước khi chép `src/`. Lớp này tải thư viện và plugin Maven trong lần build đầu. Khi lớp còn trong cache và `pom.xml` giữ nguyên, các lần cập nhật giao diện có thể tái sử dụng lớp đó. Compose đợi MySQL và ClamAV khỏe rồi mới bật backend.

- `compose.tls.yml` bật TLS 1.3 và cookie `Secure` khi cung cấp kho khóa PKCS#12 qua `tls/server.p12`.
- `compose.mock-clamav.yml` bật profile thử nghiệm `demo-mock-clamav`, dùng mô phỏng nhận diện mẫu kiểm thử EICAR. Kịch bản quét đầy đủ dùng dịch vụ ClamAV mặc định.
- Hướng dẫn chạy lại trong thư mục `nckh-demo` là `docker compose up -d --build`. Lệnh `docker compose up -d --build backend` cập nhật riêng bản build ứng dụng khi các dịch vụ phụ đã sẵn sàng.

### 2.2. Công nghệ ứng dụng và công cụ kiểm chứng

| Thành phần | Khai báo hoặc phiên bản ghi nhận |
| --- | --- |
| Java và Maven | Java 21, Maven 3.9 trong Dockerfile, Spring Boot parent/plugin 3.3.13, artifact `vn.edu.vnu.uet:nckh-demo:1.0.0`. |
| Phụ thuộc trực tiếp | `spring-boot-starter-web`, `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `spring-boot-starter-mail`, `spring-boot-starter-actuator`, `flyway-mysql` và `mysql-connector-j` phạm vi runtime. |
| Thư viện chính trong JAR | Tomcat 10.1.42, Jackson 2.17.3, Spring Security 6.3.10, Spring Data JPA 3.3.13, Hibernate 6.5.3.Final, HikariCP 5.1.0, Flyway 10.10.0, MySQL Connector/J 8.3.0, Micrometer 1.13.15 và Logback 1.5.18. |
| Giao diện | HTML, CSS và JavaScript ES modules trong `src/main/resources/static`. Fetch, multipart và EventSource dùng API của trình duyệt. |
| Công cụ có sẵn ở máy kiểm chứng | Docker CLI 29.8.0, Java Temurin 21.0.13.1, Maven 3.9.16, Python 3.13.0, Node.js 24.13.0 và Git 2.50.1.Windows.1. Chrome cùng MySQL 8.4.11 chạy kiểm tra giao diện với database riêng. |

`pom.xml` là danh mục phụ thuộc khai báo. Có thể đối chiếu toàn bộ thư viện đóng gói bằng `jar tf target/nckh-demo-1.0.0.jar` và mục `BOOT-INF/lib/`. Phiên bản trên phản ánh cấu hình và công cụ quan sát được tại thời điểm lập log.

## 3. Phạm vi mã nguồn ở bản Docker đầu tiên

| Phần | Cài đặt tại mốc `9ab3c03` |
| --- | --- |
| Khởi động và cấu hình | `NckhApplication.java`, `application.yml`, `Dockerfile`, `docker-compose.yml` và các cấu hình TLS, ClamAV mô phỏng. Spring Boot phục vụ API và tài nguyên web tĩnh. |
| CSDL | Flyway `V1` tạo 27 bảng nghiệp vụ, khóa ngoại, khóa thành viên đang hoạt động và trigger bảo vệ nhật ký. `V2` nạp 11 tài khoản demo, 6 đề tài, 5 đợt và dữ liệu trình diễn. `V3` bổ sung phạm vi vòng phúc khảo và phiên bản báo cáo. `V4` thêm đợt hiện hành và thông báo theo đề tài. |
| API và phân quyền | Các lớp dưới `api/controller` nhận yêu cầu, các manager trong `service` kiểm tra nghiệp vụ. Xác thực DB với BCrypt, token phiên trong cookie, CSRF, kiểm tra quyền theo vai trò và theo đối tượng, nhật ký kiểm toán. |
| Luồng sinh viên và giảng viên | Tra cứu đề tài, hồ sơ và đồng bộ học vụ, đề xuất, đăng ký, duyệt/hủy phân công, đặt hẹn, quản lý nhóm, tài liệu, thông báo, nộp và theo dõi báo cáo. |
| Hội đồng và điều phối | Duyệt đề tài, công bố đợt, phân công hội đồng, chấm nghiệm thu, phúc khảo, ca đăng ký, quản lý tài khoản, nhật ký và thông báo chung. |
| Tích hợp và xử lý nền | Các subsystem Nhà trường, Khoa, thông báo, tệp, lập lịch và kiểm toán. MySQL lưu job, outbox và tác vụ đồng bộ để xử lý lại. Mailpit nhận email, SSE chuyển thông báo web, ClamAV quét tệp. |
| Kiểm chứng | `scripts/check-demo.py` định nghĩa `DS-01` đến `DS-10`. `target/compose-start.log` và `target/workspace-build.log` ghi build thành công. `target/workspace-qa.log` ghi các container của stack QA đã khởi động. |

## 4. Nhật ký thay đổi sau bản Docker đầu tiên

### 4.1. 06/12/2026 — Bổ sung nhận diện UET và khung giao diện đại học

| Trạng thái trước | Thay đổi đã thực hiện | Tệp và kiểm chứng |
| --- | --- | --- |
| Logo dạng chữ, điều hướng và trang tổng quan bản demo đầu tiên. | Thêm ảnh UET gốc và favicon, điều hướng trái theo vai trò, menu trên điện thoại, thẻ đề tài và các mốc của đợt hiện hành. Tiêu đề, bảng và biểu mẫu dùng CSS chung. | `static/images/uet.webp`, `index.html`, `css/app.css`, `js/app.js`, `js/ui.js`, `js/research.js`, `SecurityConfig.java`. Maven package thành công. Chrome kiểm tra logo, đăng nhập, lọc đề tài, lịch và điều hướng ở kích thước desktop/mobile. |

### 4.2. 06/12/2026 — Tổ chức trang đề tài theo vai trò

| Phạm vi | Thay đổi đã thực hiện | Tệp và kiểm chứng |
| --- | --- | --- |
| Sinh viên | Mã và tên đề tài hiện hành xuất hiện trên sidebar khi được duyệt, mở trực tiếp trang đề tài. Mục Đề tài của tôi hướng dẫn sinh viên chưa tham gia. Đường dẫn cũ `#reports` dẫn đến trang phù hợp. | `js/app.js`, `js/research.js`. Chrome kiểm tra duyệt/hủy phân công qua SSE và đường dẫn cũ. |
| Giảng viên | Danh sách đề tài hướng dẫn dạng thẻ. Trang đề tài có Trang chủ, Thông báo, Tài liệu, Báo cáo và Thành viên. | `js/research.js`, `css/app.css`. Kiểm tra mở thẻ, đổi mục và quyền quản lý tệp theo vai trò. |
| Hội đồng, Trưởng khoa, Quản trị | Nhóm điều hướng theo nhiệm vụ. Mã đề tài xuất hiện khi nghiệm thu, phúc khảo, phân công và chọn đề tài cho ca đăng ký. | `js/oversight.js`, `GradeAppealManager.java`, `ScheduleAndCouncilManager.java`, `README.md`. Chrome kiểm tra cả năm vai trò trên Spring Boot và MySQL cục bộ. |

### 4.3. 06/12/2026 — Sidebar thu gọn và chế độ English

- Nút trên đầu trang thu sidebar desktop thành cột biểu tượng và mã đề tài. Tooltip và tên truy cập vẫn giúp nhận biết từng mục. Trên điện thoại, menu mở từ nút hamburger.
- Bộ chọn Tiếng Việt/English áp dụng cho điều hướng, các trang theo vai trò, biểu mẫu, trạng thái và định dạng ngày. Nội dung do người dùng nhập được hiển thị theo dữ liệu đã lưu. Trình duyệt lưu lựa chọn ngôn ngữ và trạng thái sidebar bằng `nckh-language` và `nckh-sidebar-collapsed`.
- Cập nhật `index.html`, `css/app.css`, `js/{api,app,ui,research,oversight}.js`. Thêm `js/i18n.js` và `js/messages-en.js` để tra cứu bản dịch. Tích hợp bằng ES modules sẵn có và dùng lại cấu hình Docker ở mục 2.
- Maven package và kiểm tra cú pháp JavaScript thành công. Chrome xác nhận sidebar desktop thu/mở, menu ở chiều rộng 320 px, hai lựa chọn được giữ sau tải lại, mã đề tài vẫn nhìn thấy, nhãn và biểu mẫu tiếng Anh của năm vai trò, lỗi đăng nhập tiếng Anh và giá trị bộ lọc được giữ khi đổi ngôn ngữ. Bài kiểm tra chạy trên Spring Boot với database MySQL 8.4.11 riêng.

### 4.4. 06/12/2026 — Thiết lập quy trình nhật ký triển khai

Thêm log 17 vào chỉ mục baseline và ghi quy tắc cập nhật trong `AGENTS.md` ở checkout tài liệu và thư mục ứng dụng đang phát triển.

## 5. Cách cập nhật log khi sửa mã

Mỗi đợt thay đổi mã hoặc cấu hình cần một mục mới trong phần 4, hoặc một dòng bổ sung vào mục đang thực hiện nếu cùng một thay đổi. Ghi ngày theo UTC+7, chức năng hoặc lỗi, tệp chính, ảnh hưởng đến bản build/dữ liệu và kết quả kiểm chứng thực tế. Khi có phụ thuộc, image, cổng hoặc migration mới, cập nhật thêm mục 2 hoặc 3. Có thể ghi mã commit khi đã tạo commit.

Mẫu ngắn cho mục tiếp theo

| Ngày | Thay đổi | Tệp chính | Ảnh hưởng vận hành | Kiểm chứng |
| --- | --- | --- | --- | --- |
| DD/MM/YYYY | Tóm tắt chức năng hoặc lỗi đã xử lý | Đường dẫn và commit nếu có | Image, biến môi trường, cổng, migration hoặc lệnh chạy liên quan | Lệnh, kịch bản và kết quả quan sát được |
