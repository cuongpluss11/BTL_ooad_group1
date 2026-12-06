# Baseline Log 17 — Cài đặt và nhật ký triển khai Cổng NCKH UET

- **Dự án:** Hệ thống quản lý sinh viên nghiên cứu khoa học, Nhóm 1, Trường Đại học Công nghệ, ĐHQGHN.
- **Phạm vi:** Từ commit đầu tiên có mã nguồn và Docker Compose đến các thay đổi đã thực hiện trong workspace ngày 07/12/2026.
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
| Phụ thuộc trực tiếp | `spring-boot-starter-web`, `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `spring-boot-starter-mail`, `spring-boot-starter-actuator`, `flyway-mysql`, `mysql-connector-j` (runtime) và `spring-boot-starter-test` (test). |
| Thư viện chính trong JAR | Tomcat 10.1.42, Jackson 2.17.3, Spring Security 6.3.10, Spring Data JPA 3.3.13, Hibernate 6.5.3.Final, HikariCP 5.1.0, Flyway 10.10.0, MySQL Connector/J 8.3.0, Micrometer 1.13.15 và Logback 1.5.18. |
| Giao diện | HTML, CSS và JavaScript ES modules trong `src/main/resources/static`. Fetch, multipart và EventSource dùng API của trình duyệt. |
| Công cụ có sẵn ở máy kiểm chứng | Docker CLI 29.8.0, Java Temurin 21.0.13.1, Maven 3.9.16, Python 3.13.0, Node.js 24.13.0 và Git 2.50.1.Windows.1. Chrome cùng MySQL 8.4.11 chạy kiểm tra giao diện với database riêng. |

`pom.xml` là danh mục phụ thuộc khai báo. Có thể đối chiếu toàn bộ thư viện đóng gói bằng `jar tf target/nckh-demo-1.0.0.jar` và mục `BOOT-INF/lib/`. Phiên bản trên phản ánh cấu hình và công cụ quan sát được tại thời điểm lập log.

## 3. Phạm vi mã nguồn ở bản Docker đầu tiên

| Phần | Cài đặt tại mốc `9ab3c03` |
| --- | --- |
| Khởi động và cấu hình | `NckhApplication.java`, `application.yml`, `Dockerfile`, `docker-compose.yml` và các cấu hình TLS, ClamAV mô phỏng. Spring Boot phục vụ API và tài nguyên web tĩnh. |
| CSDL | Flyway `V1` tạo 27 bảng nghiệp vụ, khóa ngoại, khóa thành viên đang hoạt động và trigger bảo vệ nhật ký. `V2` nạp 11 tài khoản demo, 6 đề tài, 5 đợt và dữ liệu trình diễn. `V3` bổ sung phạm vi vòng phúc khảo và phiên bản báo cáo. `V4` thêm đợt hiện hành và thông báo theo đề tài. `V5` nạp 3 tham số động khóa đăng nhập vào `system_configs`. `V6` đổi tên ca mẫu thành `Ca đăng ký mẫu`. |
| API và phân quyền | Các lớp dưới `api/controller` nhận yêu cầu, các manager trong `service` kiểm tra nghiệp vụ. Xác thực DB với BCrypt, token phiên trong cookie, CSRF, kiểm tra quyền theo vai trò và theo đối tượng, nhật ký kiểm toán. |
| Luồng sinh viên và giảng viên | Tra cứu đề tài, hồ sơ và đồng bộ học vụ, đề xuất, đăng ký, duyệt/hủy phân công, đặt hẹn, quản lý nhóm, tài liệu, thông báo, nộp và theo dõi báo cáo. |
| Hội đồng và điều phối | Duyệt đề tài, công bố đợt, phân công hội đồng, chấm nghiệm thu, phúc khảo, ca đăng ký, quản lý tài khoản, nhật ký và thông báo chung. |
| Tích hợp và xử lý nền | Các subsystem Nhà trường, Khoa, thông báo, tệp, lập lịch và kiểm toán. MySQL lưu job, outbox và tác vụ đồng bộ để xử lý lại. Mailpit nhận email, SSE chuyển thông báo web, ClamAV quét tệp. |
| Kiểm chứng | `scripts/check-demo.py` định nghĩa `DS-01` đến `DS-10`. `target/compose-start.log` và `target/workspace-build.log` ghi build thành công. `target/workspace-qa.log` ghi các container của stack QA đã khởi động. |

## 4. Nhật ký thay đổi sau bản Docker đầu tiên

### 4.1. 06/12/2026 — `[Mở rộng Demo/UX]` Bổ sung nhận diện UET và khung giao diện đại học

| Trạng thái trước | Thay đổi đã thực hiện | Tệp và kiểm chứng |
| --- | --- | --- |
| Logo dạng chữ, điều hướng và trang tổng quan bản demo đầu tiên. | Thêm ảnh UET gốc và favicon, điều hướng trái theo vai trò, menu trên điện thoại, thẻ đề tài và các mốc của đợt hiện hành. Tiêu đề, bảng và biểu mẫu dùng CSS chung. | `static/images/uet.webp`, `index.html`, `css/app.css`, `js/app.js`, `js/ui.js`, `js/research.js`, `SecurityConfig.java`. Maven package thành công. Chrome kiểm tra logo, đăng nhập, lọc đề tài, lịch và điều hướng ở kích thước desktop/mobile. |

### 4.2. 06/12/2026 — `[Mở rộng Demo/UX]` Tổ chức trang đề tài theo vai trò (`ResearchWorkspace`)

| Phạm vi | Thay đổi đã thực hiện | Tệp và kiểm chứng |
| --- | --- | --- |
| Sinh viên | Mã và tên đề tài hiện hành xuất hiện trên sidebar khi được duyệt, mở trực tiếp trang đề tài. Mục Đề tài của tôi hướng dẫn sinh viên chưa tham gia. Đường dẫn cũ `#reports` dẫn đến trang phù hợp. | `js/app.js`, `js/research.js`. Chrome kiểm tra duyệt/hủy phân công qua SSE và đường dẫn cũ. |
| Giảng viên | Danh sách đề tài hướng dẫn dạng thẻ. Trang đề tài có Trang chủ, Thông báo, Tài liệu, Báo cáo và Thành viên. | `js/research.js`, `css/app.css`. Kiểm tra mở thẻ, đổi mục và quyền quản lý tệp theo vai trò. |
| Hội đồng, Trưởng khoa, Quản trị | Nhóm điều hướng theo nhiệm vụ. Mã đề tài xuất hiện khi nghiệm thu, phúc khảo, phân công và chọn đề tài cho ca đăng ký. | `js/oversight.js`, `GradeAppealManager.java`, `ScheduleAndCouncilManager.java`, `README.md`. Chrome kiểm tra cả năm vai trò trên Spring Boot và MySQL cục bộ. |

### 4.3. 06/12/2026 — `[Mở rộng Demo/UX]` Sidebar thu gọn và chế độ English

- Nút trên đầu trang thu sidebar desktop thành cột biểu tượng và mã đề tài. Tooltip và tên truy cập vẫn giúp nhận biết từng mục. Trên điện thoại, menu mở từ nút hamburger.
- Bộ chọn Tiếng Việt/English áp dụng cho điều hướng, các trang theo vai trò, biểu mẫu, trạng thái và định dạng ngày. Nội dung do người dùng nhập được hiển thị theo dữ liệu đã lưu. Trình duyệt lưu lựa chọn ngôn ngữ và trạng thái sidebar bằng `nckh-language` và `nckh-sidebar-collapsed`.
- Cập nhật `index.html`, `css/app.css`, `js/{api,app,ui,research,oversight}.js`. Thêm `js/i18n.js` và `js/messages-en.js` để tra cứu bản dịch. Tích hợp bằng ES modules sẵn có và dùng lại cấu hình Docker ở mục 2.
- Maven package và kiểm tra cú pháp JavaScript thành công. Chrome xác nhận sidebar desktop thu/mở, menu ở chiều rộng 320 px, hai lựa chọn được giữ sau tải lại, mã đề tài vẫn nhìn thấy, nhãn và biểu mẫu tiếng Anh của năm vai trò, lỗi đăng nhập tiếng Anh và giá trị bộ lọc được giữ khi đổi ngôn ngữ. Bài kiểm tra chạy trên Spring Boot với database MySQL 8.4.11 riêng.

### 4.4. 06/12/2026 — `[Quản trị dự án]` Thiết lập quy trình nhật ký triển khai

Thêm log 17 vào chỉ mục baseline và ghi quy tắc cập nhật trong `AGENTS.md` ở checkout tài liệu và thư mục ứng dụng đang phát triển.

### 4.5. 06/12/2026 — `[Thiết kế chi tiết]` Đồng bộ sâu Thiết kế Chi tiết (Wave 0 – Wave 6)

| Hạng mục | Thay đổi đã thực hiện | Tệp chính & kiểm chứng |
| --- | --- | --- |
| Hạ tầng & tham số động (Wave 0) | Bổ sung `spring-boot-starter-test`, tăng `spring.datasource.hikari.maximum-pool-size` lên `30`, thêm `--sync-binlog=1` cho MySQL (`RPO = 0`), thêm Flyway `V5__auth_lockout_configs.sql` (3 tham số khóa đăng nhập động, giữ nguyên 27 bảng nghiệp vụ), dọn các tệp `.vpp.bak_*` và thêm luật `.gitignore`. | `pom.xml`, `application.yml`, `docker-compose.yml`, `V5__auth_lockout_configs.sql`, `BTL_ooad_group1-push/.gitignore`. |
| Bảo mật, kiểm toán & hành vi NFR (Wave 1) | Ghi `AuditLog` (`REQUIRES_NEW`) cho `401/403` (`UNAUTHENTICATED_ACCESS`, `ACCESS_DENIED`, `OBJECT_ACCESS_DENIED`) và cảnh báo Admin khi vượt quyền vùng quản trị/hội đồng; chuẩn hóa `UNAUTHENTICATED`, đủ cột `previous_data_value`/`new_data_value`, bộ lọc tra cứu nhật ký; hoàn thiện `FacultySyncWorker` (`Retry-After`, audit thành công/lỗi, cảnh báo Admin khi 422/`FAILED_INTERVENTION_REQUIRED`, cắt lease theo mili-giây khớp `DATETIME(3)`); áp dụng whitelist `NS-05` cho `selectionCriteria` & `expectedProducts` khi `is_core_locked=true`; đọc động ngưỡng khóa đăng nhập từ `system_configs`; tách `AttachmentReconciliationService` đối soát SHA-256; hỗ trợ `Idempotency-Key` khi nộp báo cáo. | `SecurityConfig.java`, `SecurityIntrusionRecorder.java`, `ApiExceptionHandler.java`, `AuditLogSystem.java`, `FacultySyncWorker.java`, `FacultyApiClient.java`, `FacultySyncRecoveryHandler.java`, `TopicCatalogManager.java`, `ReportTrackingManager.java`, `AttachmentReconciliationService.java`, `static/js/{oversight,research}.js`. |
| Miền, Persistence & 06 Subsystem (Wave 2–4) | Bổ sung đủ 20 Enum chuẩn (`domain/enums/`) và 25+ lớp miền (`domain/model/`); chuyển toàn bộ truy vấn SQL vào 6 lớp `*DB` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`) và hạ tầm nhìn `SqlStore` xuống `protected` để ép ở mức biên dịch; chuẩn hóa 6 giao diện `I*System` và tách các lớp nội bộ package-private (`UniversityApiAdapter`, `AcademicProfileMapper`, `FacultyPayloadSerializer`, `FacultyApiClient`, `FacultySyncRecoveryHandler`, `SsePublisherRegistry`, `EmailNotificationChannel`, `OutboxRecoveryHandler`, `FileValidationPolicy`, `ClamAvScanClient`, `LocalFileStorageAdapter`, `AttachmentReconciliationService`, `JobPollingScheduler`, `ScheduledJobHandler`, `AuditEventSanitizer`, `ScoreMaskingFilter`, `SecurityAlertEvaluator`); xóa `ScheduledWorkflowCoordinator` để triệt tiêu hoàn toàn lời gọi ngược `subsystem -> service` (`R-12`). | `domain/enums/*`, `domain/model/*`, `persistence/*DB.java`, `persistence/SqlStore.java`, `subsystem/*`, `service/*`. |
| Tầng API DTO & Kiểm thử (Wave 5–6) | Tạo bộ Java `record` DTO tường minh trong `api/dto/` và chuẩn hóa toàn bộ 13 `*ApiController` (ẩn hoàn toàn `final_defense_score` bằng `@JsonInclude(NON_NULL)` khi chưa đủ điều kiện); bổ sung 5 lớp JUnit 5/Mockito (11 test case) trong `src/test/` và 4 kịch bản kiểm chứng mới trong `scripts/check-demo.py` (403 Audit, whitelist `NS-05`, cảnh báo đồng bộ Khoa 422, Startup Recovery B3). | `api/dto/*`, `api/controller/*`, `src/test/java/.../*Test.java`, `scripts/check-demo.py`. Kiểm chứng: `mvn -B test` đạt 11/11 PASS; `node --check` tất cả JS đạt; Docker Compose QA (`nckh-sync-qa`) chạy `python scripts/check-demo.py --project nckh-sync-qa` đạt 100% (`DS-01`–`DS-10`, workspace, báo cáo/lịch hẹn, chuyển đợt hiện hành và Startup Recovery B3). |

### 4.6. 06/12/2026 — `[Mở rộng theo SRS/CSDL]` & `[Mở rộng Demo/QA]` Hoàn thiện Mục 6.3 & Đo tải SLA k6

| Hạng mục | Phân loại | Thay đổi đã thực hiện | Tệp chính & kết quả kiểm chứng |
| --- | --- | --- | --- |
| `UC 3.4` & `UC 3.27` — Báo cáo lỗi hệ thống & Quản trị xử lý | `[Mở rộng theo SRS/CSDL]` | Cho phép gửi báo cáo lỗi ẩn danh (JSON) hoặc có đăng nhập kèm tệp minh chứng `ERROR_ATTACHMENT` tối đa 10 MB (quét ClamAV); mở `POST /api/v1/error-reports` công khai (có CSRF); Admin lọc/tiếp nhận (`NEW -> IN_PROGRESS`), giải quyết (`RESOLVED`), từ chối (`REJECTED`), tải tệp minh chứng và tự động thông báo người gửi + ghi `AuditLog`. Thêm mục **Báo cáo lỗi** (`#reportError`) và **Xử lý báo cáo lỗi** (`#errorReports`) hỗ trợ song ngữ VI/EN. | `SystemErrorReportApiController.java`, `SystemErrorReportManager.java`, `SystemErrorReportDTO.java`, `AdminDB.java`, `SecurityConfig.java`, `AttachmentType.java`, `FileValidationPolicy.java`, `static/js/{app,oversight,ui,messages-en}.js`. |
| `NFR 6` — Quản trị tham số động `system_configs` | `[Mở rộng theo SRS/CSDL]` | Thêm `GET /api/v1/admin/configs` (ẩn bộ đếm `COUNTER`) và `PUT /api/v1/admin/configs/{key}` (kiểm tra kiểu `INTEGER`/`STRING`, ghi `SYSTEM_CONFIG_UPDATED` kèm giá trị cũ/mới vào `audit_logs`). Thêm trang **Cấu hình hệ thống** (`#configs`) cho Admin. | `SystemConfigApiController.java`, `SystemConfigManager.java`, `SystemConfigDTO.java`, `AdminDB.java`, `static/js/{app,oversight,messages-en}.js`. |
| `UC 3.23` — Trưởng khoa tổng hợp đợt NCKH | `[Mở rộng theo SRS/CSDL]` | Thêm `GET /api/v1/periods/{id}/summary` tổng hợp số liệu đợt (tổng đề tài, phân rã theo trạng thái, điểm nghiệm thu TB, số sinh viên tham gia, số báo cáo đã nộp, số đơn phúc khảo đang mở, cờ `can_summarize`) và `POST /api/v1/periods/{id}/summarize` kiểm tra điều kiện `RESULTS_PUBLISHED` & không còn phúc khảo mở, chuyển sang `SUMMARIZED`, hủy job nền dư, gửi thông báo và ghi `PERIOD_SUMMARIZED`. Thêm trang **Tổng hợp đợt NCKH** (`#summary`) cho Trưởng khoa. | `ScheduleAndCouncilApiController.java`, `ScheduleAndCouncilManager.java`, `PeriodSummaryDTO.java`, `ResearchTopicDB.java`, `EvaluationDB.java`, `static/js/{app,oversight,ui,messages-en}.js`. |
| Đo tải SLA `k6` (100–150 CCU) & mở rộng `check-demo.py` | `[Mở rộng Demo/QA]` | Tạo `scripts/load-test.js` tăng tải 4 pha `50 -> 120 -> 150 -> 0` VUs trong 80 giây (hỗn hợp API công khai và sinh viên đã đăng nhập) với ngưỡng `http_req_failed < 1%`, `p(95) < 500ms`, `p(99) < 1200ms`. Bổ sung kiểm chứng `UC 3.4`/`UC 3.27`, `NFR 6`, `UC 3.23` và khôi phục `sv02` sau `DS-09` trong `scripts/check-demo.py`. | `scripts/load-test.js`, `scripts/check-demo.py`. Kết quả: `mvn -B test` đạt **11/11 PASS**; `node --check` tất cả JS đạt; `python scripts/check-demo.py --project nckh-sync-qa` đạt **17/17 PASS**; chạy `grafana/k6:latest` đạt **150 VUs tối đa, 31.857 request (395,3 req/s), 0,00% lỗi, 38.227/38.227 checks PASS, latency avg = 113,28 ms, p(95) = 290,69 ms, p(99) = 383,86 ms, max = 676,24 ms**. |

### 4.7. 07/12/2026 — `[Quản trị dự án]` & `[Mở rộng Demo/UX]` Cập nhật tài liệu Docker, Công nghệ sử dụng, Phân công & Quy tắc `.agent`

| Hạng mục | Phân loại | Thay đổi đã thực hiện | Tệp chính & kiểm chứng |
| --- | --- | --- | --- |
| Tài liệu phân công & hướng dẫn Docker | `[Quản trị dự án]` | Thêm tài liệu phân chia hiện thực hóa 19 UC / 192 sơ đồ và bổ sung Mục 7 hướng dẫn chạy `nckh-demo` bằng Docker (`docker compose up -d --build`, `compose.mock-clamav.yml`, `mvn test`, `check-demo.py`). | `doc/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md`. |
| Cập nhật `README.md` & sửa mã hóa `AGENTS.md` | `[Mở rộng Demo/UX]` | Bổ sung badges và bảng **Công nghệ sử dụng** chi tiết vào `nckh-demo/README.md`, cập nhật đường dẫn thư mục `BTL_ooad_group1/nckh-demo`, bổ sung mô tả migration `V5`, các UC/NFR mở rộng, 17 kiểm chứng `check-demo.py` và lệnh đo tải `k6`; sửa lại UTF-8 cho `nckh-demo/AGENTS.md`. | `nckh-demo/README.md`, `nckh-demo/AGENTS.md`. |
| Đồng bộ quy tắc nhóm `.agent/` | `[Quản trị dự án]` | Đưa thư mục quy tắc làm việc `.agent/rule/` lên kho GitHub để các thành viên dùng chung quy chuẩn baseline logs, formatting và rà soát tài liệu. | `.agent/rule/{always-reread-working-doc,gdocs-doc-formatting,humanizer,use-baseline-logs}.md`. |

### 4.8. 07/12/2026 — `[Mở rộng Demo/UX]` Đồng bộ trạng thái ca đăng ký Việt/Anh

- `GET /api/v1/periods/current` trả trạng thái từng ca đã lưu trong CSDL. Trang Tổng quan hiển thị tình trạng đăng ký trong đợt. Trang Lịch NCKH hiển thị từng ca cùng giờ mở, giờ đóng theo lịch và trạng thái thực tế. Khi quản trị viên đóng ca, bảng quản trị cập nhật sau khi yêu cầu thành công. Các màn hình đăng ký đang hiển thị kiểm tra thay đổi mỗi 5 giây.
- Nhãn Việt/Anh của bộ lọc, thẻ đề tài, chi tiết đề tài và bảng trạng thái dùng chung bộ nhãn. Flyway tự áp dụng `V6__rename_demo_registration_shift.sql` để bỏ chữ “đang mở” khỏi tên ca mẫu trên bản cài mới và bản nâng cấp.
- Tệp chính gồm `ScheduleAndCouncilApiController.java`, `ResearchPeriodDTO.java`, `ResearchTopicDB.java`, `ScheduleAndCouncilManager.java`, `static/js/{app,ui,research,oversight,messages-en}.js` và `scripts/check-demo.py`.
- Maven chạy đạt 11/11 kiểm thử. Kiểm tra cú pháp JavaScript và Python thành công. Chromium với Spring Boot và MySQL riêng xác nhận trạng thái Việt/Anh, đóng thủ công trước hạn, cập nhật trên trang đang mở, ẩn nút đăng ký và đổi hồ sơ đang chờ sang đã từ chối. API công khai cũng trả đúng trạng thái khi tạo, hủy, mở tự động và đóng tự động. Bước `mvn package` dừng ở plugin đóng gói JAR do lỗi tải phụ thuộc từ Maven Central.

## 5. Cách cập nhật log khi sửa mã

Mỗi đợt thay đổi mã hoặc cấu hình cần một mục mới trong phần 4, hoặc một dòng bổ sung vào mục đang thực hiện nếu cùng một thay đổi. Ghi ngày theo UTC+7, chức năng hoặc lỗi, tệp chính, ảnh hưởng đến bản build/dữ liệu và kết quả kiểm chứng thực tế. Khi có phụ thuộc, image, cổng hoặc migration mới, cập nhật thêm mục 2 hoặc 3. Có thể ghi mã commit khi đã tạo commit.

Mẫu ngắn cho mục tiếp theo

| Ngày | Thay đổi | Tệp chính | Ảnh hưởng vận hành | Kiểm chứng |
| --- | --- | --- | --- | --- |
| DD/MM/YYYY | Tóm tắt chức năng hoặc lỗi đã xử lý | Đường dẫn và commit nếu có | Image, biến môi trường, cổng, migration hoặc lệnh chạy liên quan | Lệnh, kịch bản và kết quả quan sát được |

## 6. Bản đồ kiến trúc, Phân biệt Thiết kế vs. Mở rộng & Hướng dẫn bảo trì

### 6.0. Phân biệt rõ nội dung theo Tài liệu Thiết kế và Phần Mở rộng

Để tránh nhầm lẫn khi đối chiếu mã nguồn với bộ báo cáo Assignment 2/3 (`Thiết kế chi tiết`) hoặc khi bảo trì về sau, toàn bộ thành phần trong `nckh-demo` được gắn nhãn nguồn gốc theo 3 nhóm sau:

| Nhãn phân loại | Nguồn tham chiếu | Phạm vi thành phần trong mã nguồn |
| --- | --- | --- |
| **`[Thiết kế chi tiết]`** | `10a–10d` (UCD 19 UC), `11a–11b` (SSD 6 Subsystem), `14` (Class Design), `15` (Database Design — 27 bảng), `16` (Demo Plan `DS-01`–`DS-10`) | 11 Controller/Manager lõi + `NotificationApiController`/`NotificationManager` (`UC 3.3`, `UC 3.16`), 6 `*DB`, 6 `I*System` & các lớp package-private, 20 Enum (`domain/enums/`), các lớp miền (`domain/model/`), Flyway `V1` (27 bảng + trigger bất biến), `V2` (seed), `V5` (3 tham số khóa đăng nhập `R-02`), cấu hình Hikari pool 30 & `--sync-binlog=1` (`RPO=0`), 403/401 Audit `REQUIRES_NEW`, che điểm `[MASKED]`, whitelist `NS-05`, đối soát SHA-256, `Idempotency-Key` đăng ký/báo cáo, xóa `ScheduledWorkflowCoordinator` (`R-12`). |
| **`[Mở rộng theo SRS/CSDL]`** | `01-REQUIREMENTS` (`NFR 6`), `02-USE-CASE-MODEL-28-UCS` (`UC 3.4`, `UC 3.23`, `UC 3.27`), `15-DATABASE-DESIGN` (`system_error_reports`, `system_configs`, `sm_01: SUMMARIZED`) — **nằm ngoài 19 UC lõi của `UCD 10a–10d`** | `SystemErrorReportApiController`/`SystemErrorReportManager` (`UC 3.4` gửi ẩn danh/đăng nhập, `UC 3.27` Admin xử lý); `SystemConfigApiController`/`SystemConfigManager` (quản trị `system_configs`); endpoint `/periods/{id}/summary` & `/periods/{id}/summarize` trên `ScheduleAndCouncilApiController`/`ScheduleAndCouncilManager` (`UC 3.23`). Không tạo thêm bảng mới (vẫn giữ đúng 27 bảng). |
| **`[Mở rộng Demo/UX & QA]`** | Không thuộc tài liệu thiết kế gốc; bổ sung riêng cho bản demo vận hành, trải nghiệm UET và kiểm thử tự động | `ResearchWorkspaceApiController`/`ResearchWorkspaceManager` (không gian nhóm theo vai trò, tài liệu nội bộ `RESEARCH_WORKSPACE`), Flyway `V3` (phiên bản báo cáo `version_no`, phạm vi vòng phúc khảo `appeal_id`/`round_scope`) & `V4` (đợt hiện hành `current_research_period`, thông báo theo đề tài `research_topic_id`), giao diện thương hiệu UET (`uet.webp`), thu gọn sidebar desktop, chuyển đổi song ngữ VI/EN (`i18n.js`, `messages-en.js`), WireMock/Mailpit/`compose.mock-clamav.yml`, `scripts/check-demo.py` (17 kịch bản) và `scripts/load-test.js` (`k6` 100–150 CCU). |

### 6.1. Quy tắc ranh giới tầng bắt buộc giữ nguyên khi mở rộng

1. **Tầng Web API (`api/controller/`, `api/dto/`, `api/advice/`):**
   - Toàn bộ 15 `*ApiController` chỉ gọi `*Manager` (không gọi trực tiếp `*DB` hay `I*System`), nhận/trả Java `record` DTO (hoặc `ResponseEntity<Resource>` / `SseEmitter`).
   - Giữ `@JsonInclude(JsonInclude.Include.NON_NULL)` trên `TopicDetailDTO.finalDefenseScore` để bảo vệ quyền xem điểm trước ngày công bố (`NS-04`).
   - Mọi ngoại lệ `403`/`401` đều đi qua `SecurityIntrusionRecorder` (`REQUIRES_NEW`) ghi `audit_logs` bất kể transaction chính rollback.
2. **Tầng Application (`service/`):**
   - Chứa 14 `*Manager`/`Coordinator` điều phối giao dịch (`@Transactional`) và kiểm tra quyền mức đối tượng.
   - Không chứa bất kỳ câu SQL trực tiếp nào; mọi thao tác CSDL đi qua 6 lớp `*DB`.
3. **Tầng Domain (`domain/enums/`, `domain/model/`):**
   - Chứa đủ 20 Enum chuẩn theo `Class Design` (`cd_01`–`cd_05`) và 25+ lớp miền đóng gói quy tắc lõi (`Account.recordFailedLogin`, `ResearchTopic.updateSupervisedInfo` theo `NS-05`, `ProgressReport.markSubmitted`, `AuditLog.copyWithMaskedScores`, `EvaluationRecord` với `@Version`).
4. **Tầng Persistence (`persistence/`):**
   - Toàn bộ truy vấn SQL tập trung trong 6 lớp: `UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB` (cùng `EvaluationRecordRepository` JPA cho `@Version`).
   - Các phương thức SQL thô trong `SqlStore` để `protected` — trình biên dịch sẽ báo lỗi ngay nếu lớp ngoài gói `persistence` gọi SQL trực tiếp.
   - Giữ đúng **27 bảng nghiệp vụ** (kiểm tra tự động ở `DS-10`); không tạo bảng mới cho tham số cấu hình mà lưu trong `system_configs`.
5. **Tầng Subsystem (`subsystem/`):**
   - 6 facade `public` tương ứng 6 interface `I*System` (`UniversityDBSystem`, `FacultyManagementSystem`, `NotificationSystem`, `FileSecurityAndStorageSystem`, `BackgroundJobSchedulerSystem`, `AuditLogSystem`).
   - Mọi lớp trợ giúp bên trong (`*Adapter`, `*Client`, `*Worker`, `*Handler`, `*Policy`, `*Sanitizer`, `*Filter`, `*Registry`) để **package-private** (`Zero Public Internal Visibility`).
   - **Không gọi ngược lên `service/` (`R-12`):** `ScheduledJobHandler` xử lý trực tiếp qua `*DB` và `I*System`.

### 6.2. Danh mục 15 nhóm API hiện có (gắn nhãn nguồn Thiết kế vs. Mở rộng)

| Controller | Tiền tố / Đường dẫn chính | Nguồn gốc | Nhóm chức năng |
| --- | --- | --- | --- |
| `AuthApiController` | `/api/v1/auth/{csrf,login,me,logout}` | `[Thiết kế chi tiết]` | Xác thực DB + BCrypt, cookie phiên mờ, CSRF |
| `TopicCatalogApiController` | `/api/v1/topics/**` | `[Thiết kế chi tiết]` | Tra cứu, chi tiết, đề xuất, cập nhật (`NS-05`), tài liệu hướng dẫn |
| `StudentProfileApiController` | `/api/v1/profile/**` | `[Thiết kế chi tiết]` | Hồ sơ tự khai, đồng bộ học vụ từ Trường, tải/xem CV |
| `TopicRegistrationApiController` | `/api/v1/registrations/**` | `[Thiết kế chi tiết]` | Đăng ký (`Idempotency-Key`), duyệt/từ chối/hủy phân công |
| `ProgressReportApiController` | `/api/v1/reports/**` | `[Thiết kế chi tiết]` | Nộp báo cáo (`Idempotency-Key`), chấm quá trình, nhắc hạn (kèm `version_no` ở `V3`) |
| `AppointmentApiController` | `/api/v1/appointments/**` | `[Thiết kế chi tiết]` | Đặt hẹn, ghi chú lịch rảnh, xác nhận/từ chối/hủy, chống trùng giờ |
| `EvaluationApiController` | `/api/v1/evaluations/**` | `[Thiết kế chi tiết]` | Duyệt đề tài, chấm nghiệm thu hội đồng (`@Version`) |
| `GradeAppealApiController` | `/api/v1/appeals/**` | `[Thiết kế chi tiết]` | Cửa sổ 7 ngày làm việc, nộp phúc khảo & hội đồng chấm lại |
| `ScheduleAndCouncilApiController` | `/api/v1/periods/**`, `/api/v1/councils/**` | `[Thiết kế chi tiết]` + `[Mở rộng theo SRS/CSDL]` | Công bố đợt, phân công hội đồng (thiết kế); `/periods/current` (`[Mở rộng Demo/UX]`); `/summary` & `/summarize` (`UC 3.23`, `[Mở rộng theo SRS/CSDL]`) |
| `AdminShiftApiController` | `/api/v1/admin/shifts/**`, `/api/v1/admin/faculty-sync/**` | `[Thiết kế chi tiết]` | Quản lý ca đăng ký, đóng/hủy ca, theo dõi & thử lại đồng bộ Khoa |
| `UserAccountApiController` | `/api/v1/admin/accounts/**`, `/api/v1/admin/audit` | `[Thiết kế chi tiết]` | Quản lý tài khoản/vai trò, khóa phiên tức thời, tra cứu nhật ký có lọc |
| `NotificationApiController` | `/api/v1/notifications/**` | `[Thiết kế chi tiết]` | Hộp thư, SSE `/stream`, đánh dấu đã đọc, gửi/thu hồi thông báo chung (`UC 3.3`, `UC 3.16`) |
| `SystemErrorReportApiController` | `/api/v1/error-reports`, `/api/v1/admin/error-reports/**` | `[Mở rộng theo SRS/CSDL]` | Báo cáo lỗi ẩn danh/đăng nhập (`UC 3.4`) và tiếp nhận/xử lý (`UC 3.27`) |
| `SystemConfigApiController` | `/api/v1/admin/configs/**` | `[Mở rộng theo SRS/CSDL]` | Xem & chỉnh tham số động `system_configs` (`NFR 6`) |
| `ResearchWorkspaceApiController` | `/api/v1/workspaces/**` | `[Mở rộng Demo/UX]` | Không gian đề tài hiện hành, tài liệu riêng (`RESEARCH_WORKSPACE`) và thông báo nhóm (`V4`) |

### 6.3. Quy trình kiểm chứng chuẩn khi sửa mã về sau

1. **Unit test & cú pháp JS (chạy tại `assignment-03-nckh/nckh-demo`):**
   - `mvn -B test` (hiện có 5 lớp test / 11 test case dưới `src/test/java/vn/edu/vnu/uet/nckh/`).
   - `node --check src/main/resources/static/js/*.js`.
2. **Kiểm chứng tích hợp toàn hệ thống (Docker Compose QA + MySQL 8.0 + ClamAV + Mailpit + WireMock):**
   - Khởi động/build lại stack QA (cổng `8180`/`8125`/`8191`/`8192` với CSDL trống) và chạy:
     `python scripts/check-demo.py --project nckh-sync-qa`
   - Kiểm tra đủ 17 dòng `PASS` (`DS-01`–`DS-10`, workspace, báo cáo/lịch hẹn, chuyển đợt hiện hành, `UC 3.4`/`UC 3.27`, `NFR 6`, `UC 3.23`, Startup Recovery B3).
3. **Đo tải SLA bằng `k6` (Docker `grafana/k6:latest`):**
   - `docker run --rm --network <compose_network> -v "${PWD}\scripts:/scripts:ro" -e BASE_URL=http://backend:8080 -e TARGET_VUS=120 grafana/k6:latest run /scripts/load-test.js`

### 6.4. Lưu ý kỹ thuật cần nhớ khi bảo trì

- **Độ chính xác `DATETIME(3)` trong MySQL:** Mọi cột khóa thuê/so sánh bằng dấu `=` với mốc thời gian (`lease` trong `FacultySyncWorker`) phải cắt về mili-giây (`truncatedTo(ChronoUnit.MILLIS)`), nếu để nano-giây sẽ không khớp khi `UPDATE ... WHERE next_retry_at=?`.
- **Constructor tiêm phụ thuộc Spring:** Nếu một `@Component` có thêm constructor package-private phục vụ unit test (như `ClamAvScanClient`), bắt buộc gắn `@Autowired` trên constructor chính để Spring Boot không tìm constructor rỗng lúc khởi động.
- **Đính kèm ẩn danh trên `system_error_reports`:** Cột `attachment_metadata.owner_account_id` có ràng buộc `NOT NULL` và khóa ngoại tới `accounts`, nên khách ẩn danh gửi báo cáo lỗi dạng JSON (không đính kèm tệp), còn người dùng đã đăng nhập có thể đính kèm tệp `ERROR_ATTACHMENT`.
- **Tái sử dụng lớp cache Docker:** Giữ `pom.xml` ổn định khi chỉ sửa mã nguồn Java/JS để bước `RUN mvn -B dependency:go-offline` trong `Dockerfile` dùng cache (build lại chỉ mất ~15 giây).
