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

Image runtime của ứng dụng cài thêm gói `libarchive-tools` để liệt kê nội dung RAR bằng `bsdtar`.

| Dịch vụ | Image hoặc bản build | Cổng và dữ liệu |
| --- | --- | --- |
| Backend | `nckh-demo-backend:latest`, build với `maven:3.9-eclipse-temurin-21`, chạy bằng `eclipse-temurin:21-jre` với người dùng `nckh`. | `127.0.0.1:8080`, tệp nghiệp vụ gắn từ volume `file-storage` vào `/var/nckh/files`. |
| MySQL | `mysql:8.0`, InnoDB và `utf8mb4`, database `nckh_db`, múi giờ UTC+7. | Cổng nội bộ `3306`, volume `mysql-data`. |
| ClamAV | `clamav/clamav:stable`, dịch vụ `clamd`. | Cổng nội bộ `3310`, volume `clamav-data`. |
| Mailpit | `axllent/mailpit:v1.27` nhận email giả lập. | SMTP nội bộ `1025`, giao diện `127.0.0.1:8025`. |
| WireMock | `nckh-demo-external-mock:latest`, build từ `wiremock/wiremock:3.13.2` và đóng gói ánh xạ Nhà trường, Khoa từ `mock-server/mappings/`. | `127.0.0.1:8091` cho Nhà trường và `127.0.0.1:8092` cho Khoa. |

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
| Công cụ format | `spotless-maven-plugin` 2.44.0 với palantir-java-format 2.50.0 (Java); Prettier 3.3.3 chạy qua `npx` (JS, CSS). |
| Giao diện | HTML, CSS và JavaScript ES modules trong `src/main/resources/static`. Fetch, multipart và EventSource dùng API của trình duyệt. |
| Công cụ có sẵn ở máy kiểm chứng | Docker CLI 29.8.0, Java Temurin 21.0.13.1, Maven 3.9.16, Python 3.13.0, Node.js 24.13.0 và Git 2.50.1.Windows.1. Chrome cùng MySQL 8.4.11 chạy kiểm tra giao diện với database riêng. |

`pom.xml` là danh mục phụ thuộc khai báo. Có thể đối chiếu toàn bộ thư viện đóng gói bằng `jar tf target/nckh-demo-1.0.0.jar` và mục `BOOT-INF/lib/`. Phiên bản trên phản ánh cấu hình và công cụ quan sát được tại thời điểm lập log.

## 3. Phạm vi mã nguồn ở bản Docker đầu tiên

| Phần | Cài đặt tại mốc `9ab3c03` |
| --- | --- |
| Khởi động và cấu hình | `NckhApplication.java`, `application.yml`, `Dockerfile`, `docker-compose.yml` và các cấu hình TLS, ClamAV mô phỏng. Spring Boot phục vụ API và tài nguyên web tĩnh. |
| CSDL | Flyway `V1` tạo 27 bảng nghiệp vụ, khóa ngoại, khóa thành viên đang hoạt động và trigger bảo vệ nhật ký. `V2` nạp 11 tài khoản demo, 6 đề tài, 5 đợt và dữ liệu trình diễn. `V3` bổ sung phạm vi vòng phúc khảo và phiên bản báo cáo. `V4` thêm đợt hiện hành và thông báo theo đề tài. `V5` nạp 3 tham số động khóa đăng nhập vào `system_configs`. `V6` đổi tên ca mẫu thành `Ca đăng ký mẫu`. |
| CSDL sau khi cập nhật demo | `V7` dùng 5 MSSV làm tên đăng nhập mẫu và thay nội dung 6 đề tài mẫu sang chủ đề LLM. `V8` thêm `research_topic_messages`, nâng tổng số bảng do ứng dụng tạo lên 28. `V9` bổ sung liên kết tệp và thông báo chat. `V10` nạp ba đề tài mô hình hóa phần mềm. `V11` sửa danh tính demo cũ trong bản chụp đăng ký. `V12` thêm khung giờ rảnh của giảng viên. `V13` bổ sung tiêu chí, lý do ngoại lệ, nhận xét duyệt và đích thông báo trên ba bảng hiện có. |
| CSDL từ `V14` đến `V15` | `V14` thêm chỉ mục hồ sơ theo sinh viên và trạng thái, đồng thời hủy các đơn chờ còn tồn tại của sinh viên đã được duyệt trong đợt chưa tổng kết. `V15` thêm `report_assignments` và `report_assignment_submissions`, nâng số bảng nghiệp vụ của demo lên 30. |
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
| Tài liệu phân công & hướng dẫn Docker | `[Quản trị dự án]` | Thêm tài liệu phân chia hiện thực hóa 19 UC / 192 sơ đồ và bổ sung Mục 7 hướng dẫn chạy `nckh-demo` bằng Docker (`docker compose up -d --build`, `compose.mock-clamav.yml`, `mvn test`, `check-demo.py`). | `docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md`. |
| Cập nhật `README.md` & sửa mã hóa `AGENTS.md` | `[Mở rộng Demo/UX]` | Bổ sung badges và bảng **Công nghệ sử dụng** chi tiết vào `nckh-demo/README.md`, cập nhật đường dẫn thư mục `BTL_ooad_group1/nckh-demo`, bổ sung mô tả migration `V5`, các UC/NFR mở rộng, 17 kiểm chứng `check-demo.py` và lệnh đo tải `k6`; sửa lại UTF-8 cho `nckh-demo/AGENTS.md`. | `nckh-demo/README.md`, `nckh-demo/AGENTS.md`. |
| Đồng bộ quy tắc nhóm `.agent/` | `[Quản trị dự án]` | Đưa thư mục quy tắc làm việc `.agents/rules/` lên kho GitHub để các thành viên dùng chung quy chuẩn baseline logs, formatting và rà soát tài liệu. | `.agents/rules/{always-reread-working-doc,gdocs-doc-formatting,humanizer,use-baseline-logs}.md`. |

### 4.8. 07/12/2026 — `[Mở rộng Demo/UX]` Khung giờ rảnh theo ngày, giờ cho Giảng viên & đồng bộ Đặt lịch Sinh viên

| Hạng mục | Phân loại | Thay đổi đã thực hiện | Tệp chính & kiểm chứng |
| --- | --- | --- | --- |
| Lưu trữ & API khung giờ rảnh | `[Mở rộng Demo/UX]` | Thêm Flyway `V12__staff_availability_slots.sql` bổ sung cột `available_slots_json JSON NULL` trên `staff_profiles` (giữ nguyên số bảng). Bổ sung `GET /api/v1/appointments/schedule-note` cho Giảng viên xem lại lịch hiện có; mở rộng `GET /api/v1/appointments/schedule-note/{lecturer}` và `PUT /api/v1/appointments/schedule-note` nhận/trả danh sách `slots` (`startTime`, `endTime`), tự lọc bỏ khung giờ đã qua và sắp xếp theo thời gian. | `V12__staff_availability_slots.sql`, `Actions.java`, `AppointmentDTO.java`, `UserDB.java`, `AppointmentCoordinator.java`, `AppointmentApiController.java`. |
| Giao diện chọn ngày/giờ & đồng bộ đặt lịch | `[Mở rộng Demo/UX]` | Modal **Cập nhật lịch rảnh** của Giảng viên hiển thị ghi chú hiện tại, bộ chọn `Ngày` + `Từ giờ` + `Đến giờ`, thêm/xóa khung giờ trực quan; modal **Đặt lịch hẹn** của Sinh viên hiển thị các nút chọn nhanh khung giờ rảnh của Giảng viên (bấm để tự điền `startTime`/`endTime`) kèm hỗ trợ song ngữ VI/EN. Bổ sung kiểm chứng API đồng bộ lịch vào `scripts/check-demo.py`. | `AppointmentManagementForm.js`, `AppointmentBookingForm.js`, `app.css`, `messages-en.js`, `scripts/check-demo.py`. Kiểm chứng: `mvn -B test` đạt **11/11 PASS**; `node --check` toàn bộ JS đạt. |

### 4.8. 07/12/2026 — `[Mở rộng Demo/UX]` Đồng bộ trạng thái ca đăng ký Việt/Anh

- `GET /api/v1/periods/current` trả trạng thái từng ca đã lưu trong CSDL. Trang Tổng quan hiển thị tình trạng đăng ký trong đợt. Trang Lịch NCKH hiển thị từng ca cùng giờ mở, giờ đóng theo lịch và trạng thái thực tế. Khi quản trị viên đóng ca, bảng quản trị cập nhật sau khi yêu cầu thành công. Các màn hình đăng ký đang hiển thị kiểm tra thay đổi mỗi 5 giây.
- Nhãn Việt/Anh của bộ lọc, thẻ đề tài, chi tiết đề tài và bảng trạng thái dùng chung bộ nhãn. Flyway tự áp dụng `V6__rename_demo_registration_shift.sql` để bỏ chữ “đang mở” khỏi tên ca mẫu trên bản cài mới và bản nâng cấp.
- Tệp chính gồm `ScheduleAndCouncilApiController.java`, `ResearchPeriodDTO.java`, `ResearchTopicDB.java`, `ScheduleAndCouncilManager.java`, `static/js/{app,ui,research,oversight,messages-en}.js` và `scripts/check-demo.py`.
- Maven chạy đạt 11/11 kiểm thử. Kiểm tra cú pháp JavaScript và Python thành công. Chromium với Spring Boot và MySQL riêng xác nhận trạng thái Việt/Anh, đóng thủ công trước hạn, cập nhật trên trang đang mở, ẩn nút đăng ký và đổi hồ sơ đang chờ sang đã từ chối. API công khai cũng trả đúng trạng thái khi tạo, hủy, mở tự động và đóng tự động. Bước `mvn package` dừng ở plugin đóng gói JAR do lỗi tải phụ thuộc từ Maven Central.

### 4.9. 07/12/2026 UTC+7 — Hiện thực Form và View theo Assignment 03

| Hạng mục | Thay đổi và tệp chính |
| --- | --- |
| Ánh xạ 21 Form/View | Tạo 20 mô-đun mang đúng tên Form UML trong `static/js/forms/`. `static/js/views/PeriodReportStatisticalView.js` hiện thực bảng tổng hợp đợt. Hai tài liệu trong `docs/` chứa liên kết tới mô-đun của đủ 19 UC và hai Form/View mở rộng. |
| Điểm tích hợp | `research.js` và `oversight.js` khai báo ánh xạ route. `app.js` điều phối phiên, điều hướng, SSE và tải dữ liệu định kỳ. `TopicSearchForm` gọi `TopicRegistrationForm` ở trang chi tiết. `TopicSupervisionForm` gọi `TopicProposalForm`. `ResearchWorkspaceView` gọi `ReportSubmissionForm` ở tab báo cáo và các phần quản lý tài liệu, thông báo ở `TopicSupervisionForm`. |
| Thành phần dùng chung | `HomeView`, `ResearchWorkspaceView` và `NotificationView` chứa các màn hình tổng hợp hoặc dùng chung. `components/` chứa bảng báo cáo, bảng lịch hẹn, biểu mẫu nhập điểm và phần trình bày đề tài. `api.js` và `ui.js` dùng chung thao tác multipart, xử lý JSON, trường ngày/số và liên kết tải tệp. |
| Ảnh hưởng vận hành | Thay đổi nằm ở tài nguyên tĩnh Spring Boot. Các route, quyền hiển thị, nhãn Việt/Anh, payload API và cơ chế CSRF/idempotency dùng hợp đồng hiện có. Bản build ứng dụng đóng gói thêm các mô-đun ES, theo quy trình Docker Compose hiện có. |
| Kiểm chứng | `node --check` đạt trên 35 mô-đun. Node VM so sánh HTML của 32 route và tab với phiên bản trước, kiểm tra giới hạn theo vai trò và các luồng đăng nhập, đăng ký, tải báo cáo, đề xuất, nhập điểm nghiệm thu và thông báo workspace với API mô phỏng. Đối chiếu đủ 19 UC, 21 Form/View và liên kết trong tài liệu. Chrome headless không khởi tạo được trang trong môi trường kiểm tra, nên kết quả đợt này ở mức mô-đun giao diện và API mô phỏng. |

[Báo cáo kỹ thuật kiến trúc NCKH](../docs/BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md) · [Phân chia công việc thiết kế ca sử dụng](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md)

### 4.10. 07/12/2026 UTC+7 — Trang khách, dữ liệu nhóm, xem trước CV và trao đổi đề tài

**Mở rộng demo ngoài Assignment 03.** Phạm vi này được kiểm chứng theo demo. Các điểm tích hợp với xác thực, hồ sơ, workspace và dữ liệu mẫu dùng lại thành phần đã có. Nguồn truy vết của trang khách mới, preview CV và chat là mục này và mục 4.11.

| Hạng mục | Thay đổi và tệp chính |
| --- | --- |
| Trang khách | Đổi tên hiển thị thành **Nghiên cứu khoa học**. `GuestLandingView.js` đưa `SignInForm.js` lên trang khách, dùng bố cục hai cột, tông xanh UET và liên kết công khai tới tra cứu, lịch và báo cáo lỗi. `index.html`, `app.js`, `app.css` và `messages-en.js` hỗ trợ giao diện khách và hiển thị song ngữ. |
| Tài khoản và đề tài mẫu | `V7__group_demo_accounts_and_llm_topics.sql` chuyển ba tài khoản sinh viên mẫu sang MSSV 24020052, 24020196, 24020214 và thêm 24020097, 24020025. Sáu đề tài mẫu chuyển sang LLM trong tối ưu hóa toán học, đánh giá LLM và mô hình hóa yêu cầu. Khóa chính cũ giữ liên kết với các tình huống đã nạp. `mock-server/mappings/university.json`, `check-demo.py` và `load-test.js` dùng mã mới. |
| Xem trước CV | `StudentProfileForm.js` mở PDF, PNG và JPEG trong hộp xem trước, cạnh nút tải xuống. `StudentProfileApiController` sử dụng cùng kiểm tra chủ tệp với đường tải xuống. `HttpFiles` sử dụng MIME đã được xác định khi quét. `SecurityConfig` cho phép nhúng cùng origin tại endpoint xem trước và giữ chính sách hiện có ở các route khác. |
| Trao đổi đề tài | `ResearchChatView.js` thêm tab trao đổi cho giảng viên hướng dẫn và sinh viên thuộc đề tài. `ResearchWorkspaceApiController` và `ResearchWorkspaceManager` kiểm tra quyền theo đề tài. `ResearchTopicDB` đọc/ghi `research_topic_messages` do `V8__research_topic_messages.sql` tạo. Tin nhắn cập nhật mỗi 2,5 giây và có tải lịch sử. **Đề tài của tôi** hiển thị các nhóm đã tham gia khi thiếu đề tài trong đợt hiện hành. |
| Vận hành | Build lại backend để Flyway áp dụng `V7` và `V8` trên volume hiện có. Khởi động lại `external-mock` trên stack đã chạy để WireMock nạp năm mã sinh viên. Tài khoản sinh viên demo dùng MSSV và mật khẩu demo chung. Tệp CV đã tải và dữ liệu người dùng liên kết qua các ID hiện có. |
| Kiểm chứng | Maven đạt 11/11 kiểm thử. `node --check` đạt trên 37 mô-đun và Python kiểm tra cú pháp `check-demo.py` thành công. MySQL 8.4 độc lập áp dụng `V1`–`V8`, xác nhận 5 MSSV, 6 đề tài LLM, thành viên mẫu và 28 bảng. Kiểm tra Spring Boot xác nhận năm lượt đăng nhập/đồng bộ, xem trước CV đúng MIME và quyền, chặn người ngoài nhóm, gửi tin hai chiều và tải lịch sử. Chrome kiểm tra trang khách ở 1440 px và 390 px, đăng nhập bằng preset, mở hộp xem CV và nhận tin khi tab chat đang mở. |

[Hướng dẫn chạy và tài khoản demo](../nckh-demo/README.md) · [Báo cáo kỹ thuật](../docs/BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md) · [Phân chia công việc](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md)

### 4.11. 07/12/2026 UTC+7 — Tệp chat, thông báo tin nhắn và đề tài mô hình hóa phần mềm

**Mở rộng demo ngoài Assignment 03.** Khi đối soát, dùng bộ 19 UC, 192 sơ đồ, sáu subsystem và 27 bảng cho baseline thiết kế. Các endpoint, DTO, giá trị enum, cột và bảng được liệt kê ở mục 4.10–4.11 có nguồn truy vết ở mã demo, migration và bài kiểm chứng dưới đây. Việc dùng lại subsystem và bảng lõi thể hiện điểm tích hợp của demo. Số bảng của ứng dụng sau `V10` là **28**, gồm 27 bảng baseline và một bảng mở rộng `research_topic_messages`. [Báo cáo kỹ thuật, mục 2.5 và 5.4](../docs/BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md) · [Phân chia công việc](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md)

| Hạng mục | Thay đổi, ánh xạ và ảnh hưởng vận hành |
| --- | --- |
| Gửi tệp trong hội thoại | `ResearchChatView.js` gửi một tệp tối đa 10 MB, kèm chữ hoặc gửi riêng tệp. `POST /api/v1/workspaces/{id}/messages` giữ JSON cho tin chữ và thêm multipart gồm `file` và phần JSON `data` tùy chọn. `ResearchWorkspaceApiController` chuyển yêu cầu vào `ResearchWorkspaceManager`, lớp này kiểm tra quyền theo đề tài và dùng `IFileSecurityAndStorageSystem` với `CHAT_ATTACHMENT`. File Security kiểm dung lượng, định dạng thực và quét ClamAV. Ảnh PNG/JPEG hiển thị trực tiếp. PDF, DOCX, PPTX, ZIP có liên kết tải xuống. |
| Lưu và đọc tệp | `ResearchTopicDB` nối tin nhắn với metadata tệp. `WorkspaceDTO.MessageDTO` có dữ liệu đính kèm tùy chọn gồm tên, MIME và kích thước. `GET /api/v1/workspaces/{id}/messages/{message}/file` kiểm tra cả đề tài lẫn ID tin. `HttpFiles` trả ảnh với MIME đã xác minh, `?download=true` dùng đường tải xuống. Tệp dùng volume hiện có và được dọn nếu giao dịch gửi bị rollback. |
| Thông báo mới | `ResearchWorkspaceManager` lấy các tài khoản sinh viên thuộc nhóm và giảng viên phụ trách đang hoạt động, kiểm tra vai trò và bỏ người gửi. `INotificationSystem.sendResearchChatNotification()` ghi thông báo web, người nhận và outbox cùng giao dịch với tin nhắn. Worker SSE phát sau commit. `InteractionDB` lọc thông báo chat theo quyền đang có và loại chúng khỏi thông báo chung của đề tài. `NotificationDTO` có `research_chat_message_id`; `NotificationView.js` liên kết **Mở hội thoại**. `app.js` cập nhật số chưa đọc và hiện toast tin nhắn ngay khi người nhận đang đăng nhập. Trang hội thoại giữ polling để cập nhật dự phòng. |
| Migration `V9` | Mở rộng `chk_att_type` với `CHAT_ATTACHMENT`. Thêm `research_topic_messages.attachment_file_id` và `notifications.research_chat_message_id` dạng nullable, có khóa ngoại. Khóa duy nhất của `research_chat_message_id` bảo đảm một bản ghi thông báo cho mỗi tin. Tin chữ và thông báo trước `V9` vẫn đọc được. Không phát thông báo hồi tố. |
| Migration `V10` và tên theo ngôn ngữ | `V10__software_modeling_demo_topics.sql` nạp `NCKH-007` về biểu đồ trạng thái UML, `NCKH-008` về đối soát biểu đồ UML với LLM và `NCKH-009` về chuyển BPMN sang mô hình miền. Các đề tài gắn ca mẫu nếu ca còn mở hoặc sắp mở. `messages-en.js` dùng lại **Student Research Portal** trong English. Nhãn tiếng Việt là **Nghiên cứu khoa học**. |
| Vận hành | Build lại backend để áp dụng `V9` và `V10` trên volume hiện có. Phần mở rộng dùng MySQL, ClamAV, SSE, outbox và thư mục tệp hiện tại. |
| Kiểm chứng | Maven đạt 11/11 kiểm thử. Spring Boot và MySQL 8.4 cục bộ xác nhận ba đề tài mới, gửi ảnh riêng và tài liệu kèm chữ, chặn tệp sai định dạng, chặn người ngoài nhóm hoặc truy cập chéo đề tài, MIME/tải xuống và phân trang. Kiểm tra thông báo ở cả hai vai trò, SSE, đánh dấu đã đọc, loại người gửi và giữ luồng thông báo chung. Ca nâng cấp MySQL từ `V8` qua `V9`–`V10` giữ tin chữ cũ, thông báo cũ và trạng thái ca đã đóng. Chrome xác nhận chuyển ngôn ngữ, tải ảnh lên từ form, ảnh hiển thị, toast mới và mở hội thoại từ hộp thư. `scripts/check-demo.py` bổ sung các kịch bản hồi quy tương ứng. |

### 4.12. 07/12/2026 UTC+7 — Xem trước tệp đính kèm trong chat

**Mở rộng demo ngoài Assignment 03.** `ResearchChatView.js` thêm nút **Xem trước** cạnh **Tải tệp** cho các định dạng chat hỗ trợ. PNG/JPEG mở ảnh và PDF mở trình xem trong hộp thoại. DOCX và PPTX hiển thị phần chữ trích xuất. ZIP liệt kê các mục trong gói.

`GET /api/v1/workspaces/{id}/messages/{message}/file/preview` đi qua `ResearchWorkspaceApiController` và `ResearchWorkspaceManager`, dùng cùng quyền với đường tải tệp. `HttpFiles` trả ảnh và PDF theo MIME đã xác định khi quét. `SecurityConfig` cho phép nhúng cùng origin ở đúng đường dẫn xem trước. File Security dùng `ChatDocumentPreview` để đọc XML với thực thể ngoài bị tắt, giới hạn 512 KiB XML mỗi phần, 12.000 ký tự mỗi phần, 20 slide hoặc 200 mục ZIP. Bản xem trước có nhãn nếu bị cắt theo giới hạn. Luồng này dùng bảng, volume và quyền tệp của `V9`.

Maven đạt 11/11 kiểm thử. Spring Boot và MySQL kiểm tra tải và xem trước ảnh/PDF, trích chữ DOCX/PPTX, liệt kê ZIP và từ chối yêu cầu xem từ người ngoài nhóm. Chrome mở được từng dạng xem ngay trong hội thoại. Kịch bản tích hợp trong `scripts/check-demo.py` kiểm tra tiêu đề MIME, quyền và dữ liệu trả về. [Báo cáo kỹ thuật, mục 2.5](../docs/BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md) · [Kịch bản kiểm chứng](../nckh-demo/scripts/check-demo.py)

### 4.13. 07/12/2026 UTC+7 — Sửa đồng bộ học vụ và danh tính hồ sơ demo cũ

**Sửa dữ liệu và vận hành của phần mở rộng demo ngoài Assignment 03.** Hai lỗi xuất hiện sau khi `V7` đổi MSSV và tên tài khoản sinh viên mẫu.

| Triệu chứng | Nguyên nhân và bản sửa |
| --- | --- |
| **Đồng bộ từ Nhà trường** báo không lấy được dữ liệu học vụ | Log WireMock cho thấy tiến trình đang chạy vẫn khớp đường dẫn theo `2402000[1-3]`, nên trả 404 cho `24020052`. `mock-server/Dockerfile` đóng gói các mapping hiện tại vào image `nckh-demo-external-mock:latest`. Compose tạo lại container khi image thay đổi và chờ healthcheck WireMock ở cả cấu hình mặc định lẫn `compose.mock-clamav.yml`. |
| **Hồ sơ tại thời điểm đăng ký** hiện tên và MSSV demo cũ | `V7` đổi `accounts` và `student_profiles`, trong khi màn hình giảng viên đọc `topic_registrations.profile_snapshot_json` đã lưu trước đó. `V11` dùng `student_id` ổn định và MSSV cũ để sửa hai khóa JSON `full_name` và `student_code` cho `sv01`–`sv03`. Điểm, CV, kỹ năng, trạng thái, thời điểm nộp và các bản chụp ngoài phạm vi được giữ. Schema demo có 28 bảng. |
| Vận hành và kiểm chứng | Build lại `backend` và `external-mock` trên stack `nckh-demo` hiện có và Flyway áp dụng `V11`. WireMock trả HTTP 200 cho cả 5 MSSV. `POST /api/v1/profile/sync` trả 200 cho tài khoản `24020052`. API giảng viên trả bản chụp hiện có của tài khoản này với tên và MSSV đã sửa. Bài kiểm tra MySQL 8.4 độc lập nâng cấp từ V10 xác nhận cả ba bản chụp cũ được sửa, giữ điểm, CV, kỹ năng, trạng thái và bỏ qua các bản chụp đã đúng hoặc thuộc tài khoản khác. |

[Docker Compose](../nckh-demo/docker-compose.yml) · [Migration V11](../nckh-demo/src/main/resources/db/migration/V11__align_legacy_demo_registration_identity.sql) · [Báo cáo kỹ thuật](../docs/BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

### 4.14. 07/12/2026 UTC+7 — Hồ sơ ứng tuyển, tiêu chí ngoại lệ và đồng bộ nhiều vai trò

| Loại thay đổi | Phạm vi triển khai và ánh xạ |
| --- | --- |
| `[Thiết kế chi tiết]` UC 2.3, UC 2.4 và UC 2.8 | `UserDB.findStudentProfileSnapshot`, `TopicRegistrationManager`, `ResearchTopicDB`, `RegistrationDTO` và `ApplicantApprovalForm` hiển thị bản chụp đầy đủ gồm định danh, lớp, khóa, GPA, CPA, email, số điện thoại, kỹ năng, hướng nghiên cứu, kinh nghiệm và CV. Giao dịch đăng ký và cập nhật hồ sơ dùng thứ tự khóa tài khoản rồi hồ sơ. Các trường thiếu trong hồ sơ nộp trước thay đổi hiển thị dấu gạch. Duyệt, từ chối, hủy phân công, chỉ tiêu, tư cách thành viên và hủy các đơn khác cùng đợt vẫn theo luồng gốc. |
| `[Mở rộng Demo/UX]` trên UC 2.2, UC 2.4, UC 2.7 và UC 2.8 | `TopicProposalForm` và `TopicSupervisionForm` nhập GPA tối thiểu, chọn năm 1, 2 hoặc 3. `TopicEligibility` tính năm hiện tại theo năm nhập học trong trường khóa tuyển sinh và quy ước bắt đầu năm học vào ngày 1 tháng 9 theo giờ Việt Nam. Tiêu chí bỏ trống được xem là không giới hạn. Khi hồ sơ không đạt hoặc thiếu dữ liệu đối chiếu, `TopicRegistrationForm` hiển thị cảnh báo và mở nhánh ngoại lệ có lý do bắt buộc. API kiểm tra lại trong giao dịch trước khi lưu. Cảnh báo và tiêu chí tại lúc nộp đi cùng bản chụp. Giảng viên hướng dẫn có thể xem trước CV đã nộp và nhập nhận xét tùy chọn khi duyệt, sinh viên đọc tại Đăng ký của tôi. |
| `[Mở rộng Demo/UX]` lối tắt và làm mới dữ liệu | `GET /api/v1/workspaces/shortcut` ưu tiên thành viên đang hoạt động ở đợt hiện hành, sau đó chọn nhóm hoạt động được duyệt gần nhất. `/workspaces/current` chỉ phục vụ đợt hiện hành theo hợp đồng API của nó. `app.js` đối chiếu lại thanh bên khi tải trang, nhận SSE, nối lại hoặc quay lại tab. Các màn hình tra cứu, ca đăng ký, hồ sơ ứng tuyển, nhóm, theo dõi báo cáo, lịch hẹn, hội đồng, phúc khảo và xử lý lỗi làm mới dữ liệu đang hiển thị mỗi 5 giây khi tab hoạt động. Trình cập nhật tạm bỏ qua biểu mẫu trong cửa sổ đang mở. Chat tiếp tục dùng luồng cập nhật riêng. |
| `[Mở rộng Demo/UX]` trên UC thông báo | `NotificationSystem` và `InteractionDB` lưu `target_path` do server xác định. `NotificationView` và toast mở đúng mục theo vai trò, với liên kết cụ thể đến đơn đăng ký, từng đề tài hoặc báo cáo khi có mã đối tượng. Thông báo chat và thông báo nhóm có cùng quyền truy cập như không gian đề tài. Thông báo cũ dùng mục tương ứng theo loại khi nhận diện được, hoặc trang chi tiết thông báo. Liên kết thuộc kênh web. |
| Vận hành | Flyway `V13` bổ sung các cột nullable trên `research_topics`, `topic_registrations`, `notifications`. Lược đồ Assignment 03 có 27 bảng, bản demo có 28 bảng. Backend Docker trên cổng `8080` đã áp dụng `V13` trên volume hiện có. Health check trả `UP`, API đọc hồ sơ, nhóm và lối tắt sinh viên, hồ sơ ứng tuyển và thông báo đều hoạt động. |
| Kiểm chứng | JUnit 11 ca và kiểm tra cú pháp 37 mô-đun JS đạt. `check-demo.py` trên stack `nckh-review-qa` qua 18 kịch bản gồm đối chiếu GPA/năm học, bắt buộc lý do ngoại lệ, phân quyền CV, bản chụp sau khi chỉnh hồ sơ, 20 yêu cầu duyệt đồng thời, SSE, xử lý báo cáo, lịch hẹn, hội đồng, phúc khảo, thu hồi phiên, chuyển đợt và 28 bảng. Chrome với hai phiên độc lập xác nhận giảng viên đặt tiêu chí, sinh viên thấy cảnh báo ngay ở chi tiết đề tài, giảng viên mở đúng hồ sơ từ Inbox, sinh viên nhận nhận xét và thấy thanh bên đổi mã sau duyệt rồi trở về danh sách sau hủy phân công. |

[Migration V13](../nckh-demo/src/main/resources/db/migration/V13__application_review_and_notification_links.sql) · [Kịch bản kiểm thử Docker](../nckh-demo/scripts/check-demo.py) · [Báo cáo kỹ thuật](../docs/BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

### 4.15. 07/12/2026 UTC+7 — Duyệt một đề tài và giao báo cáo theo đề tài

| Phân loại | Thay đổi và tác động |
| --- | --- |
| `[Theo báo cáo thiết kế]` UC 2.4 và UC 2.8 | Sinh viên có thể gửi đơn cho nhiều đề tài khi chưa được duyệt. Giảng viên duyệt qua luồng hiện hành với khóa tài khoản và giao dịch lưu thành viên, trạng thái đơn, chỉ tiêu và nhật ký. |
| `[Mở rộng Demo]` Điều kiện tham gia và đề xuất | Mở rộng kiểm tra tham gia đến mọi đợt chưa tổng kết. Khi duyệt, hệ thống tự hủy các đơn còn chờ của sinh viên trên mọi đợt. `V14` dọn các đơn chờ tồn tại từ trước và giữ lịch sử của các đơn đã duyệt. Đề xuất mới bắt buộc có GPA tối thiểu và ít nhất một lựa chọn năm 1, 2 hoặc 3. Sinh viên thấy cảnh báo đối chiếu hồ sơ học vụ từ Trường và có thể gửi nguyện vọng ngoại lệ cho giảng viên. Các đề tài cũ có thể tiếp tục dùng tiêu chí đã lưu. |
| `[Theo báo cáo thiết kế]` UC 2.5 và UC 2.9 | Phần **Báo cáo theo đợt** dùng hạn chung và các loại báo cáo định kỳ, tổng kết. Phần này phục vụ nộp phiên bản, theo dõi, chấm điểm quá trình, nhắc hạn và hồ sơ nghiệm thu theo thiết kế. |
| `[Mở rộng Demo]` Báo cáo được giao | Giảng viên hướng dẫn tạo mục có tên, yêu cầu và hạn riêng theo UTC+7. Thành viên đang hoạt động nộp tệp cho nhóm tại đề tài đã duyệt thuộc đợt chưa tổng kết. Mỗi lượt nộp có người nộp, thời điểm và trạng thái đúng hạn hoặc nộp trễ. Hai sự kiện `REPORT_ASSIGNMENT_CREATED` và `REPORT_ASSIGNMENT_SUBMITTED` xuất hiện trong nhật ký quản trị. Thông báo liên kết đến tab Báo cáo. |
| Vận hành và kiểm chứng | Flyway áp dụng đủ `V1`–`V15` trên MySQL 8.4.11 thử nghiệm. JUnit đạt 11/11, 38 mô-đun JavaScript qua kiểm tra cú pháp. Chạy các kịch bản tới `DS-06` với MySQL riêng, API học vụ và trình quét mô phỏng. Kiểm tra dữ liệu cũ của `V14`, 20 yêu cầu duyệt đồng thời, hai giảng viên duyệt cùng sinh viên ở hai đợt, phân quyền tệp báo cáo và nhật ký. Chrome xác nhận biểu mẫu đề xuất bắt buộc GPA và năm học, chặn đăng ký sau duyệt, tạo và tải tệp báo cáo từ hai tài khoản. |

[UC 2.5 và 2.9](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md) · [Migration V14](../nckh-demo/src/main/resources/db/migration/V14__cancel_pending_after_topic_approval.sql) · [Migration V15](../nckh-demo/src/main/resources/db/migration/V15__workspace_report_assignments.sql) · [Kiểm chứng tích hợp](../nckh-demo/scripts/check-demo.py)

### 4.16. 07/12/2026 UTC+7 — Sơ đồ thiết kế UC 2.5 dựng bằng Visual Paradigm (Hoàng Xuân Lực)

Phạm vi là tài liệu Thiết kế ca sử dụng; mã nguồn, cấu hình và phụ thuộc của `nckh-demo` giữ nguyên. Gồm đủ 10 hình 2.5.1a đến 2.5.5b (a: tuần tự, b: VOPC) cho năm bước giao diện hệ thống con, bảo mật, lưu trữ và giao tác, phân tán Web API, thiết kế tích hợp. Hình do plugin [Ucd25Plugin.java](../docs/ucd-2.5/vp-plugin/src/Ucd25Plugin.java) dựng trong Visual Paradigm CE 18.1 từ một mô hình lớp dùng chung, lưu tại [UC2.5-Nop-bao-cao.vpp](../docs/ucd-2.5/UC2.5-Nop-bao-cao.vpp), ảnh xuất ở `docs/ucd-2.5/png/`. Mỗi VOPC chỉ hiện thao tác của bước tương ứng. Plugin chỉ dùng khi vẽ, đặt trong thư mục plugin `nckh.ucd25` của Visual Paradigm trên máy người vẽ và không tham gia bản build.

So với hình mẫu ở Log `10a`:

- `ProgressReport` khai báo `createWithDeadlineTag` và có `reportType`, `phaseNumber`, `versionNo`, `submissionStatus : ReportStatusEnum`.
- Kiểm tra thành viên dùng `existsMembershipInTopic(studentId, topicId)` để xét đúng đề tài thay vì đợt. Thao tác này chưa có trong bảng chuẩn.
- Thêm `findReportsByTopic`, `validateReportTypeAndMilestone` và các thao tác hiển thị trên `ReportSubmissionForm`.
- 3b và 5b có dependency từ `ReportTrackingManager` đến `ProgressReport`.
- `submitReport` nhận `FileData` ở bước 1 đến 3 và `File` ở bước 4, 5.

Bổ sung cùng ngày sau khi đối chiếu với mã nguồn (không sửa mã):

- 3a, 5a thêm `verifySubmissionWindow`: chỉ nhận báo cáo khi đề tài `IN_PROGRESS` hoặc `UNDER_EVALUATION` và trước `defenseDate`.
- 3a, 5a thêm chống nộp trùng bằng `Idempotency-Key` và khóa đề tài (`findTopicByIdForUpdate`, `findReportByIdempotencyKey`, `saveIdempotencyRecord`); khóa đi trong `dto.idempotencyKey` nên chữ ký `submitProgressReport` giữ nguyên.
- 2a, 2b, 5a, 5b chuyển nhật ký 403 sang `ApiExceptionHandler` → `SecurityIntrusionRecorder` → `recordRejectedLog` (`REQUIRES_NEW`).
- `submitReport` thêm tham số `reportType`; `ProgressReport` thêm `progressNote`, `submittedBy`.

Các điểm này khác hình mẫu `10a` và bảng chữ ký chuẩn ở Log `10`; phần mô tả trong tài liệu thiết kế cần cập nhật theo.

Tên phương thức giữ theo tài liệu thiết kế; `createWithDeadlineTag` tương ứng `markSubmitted` trong Thiết kế lớp (Log `14`) và mã nguồn. Endpoint, chữ ký ba giao diện hệ thống con và mã trả về trên hình theo thiết kế, khác mã Java hiện tại; VOPC không hiện nhãn `(from ...)` theo cấu hình Visual Paradigm trong [Phân chia công việc, mục 3.1](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md).

Kiểm chứng: plugin xuất đủ 10 ảnh và lưu `.vpp`. Đối chiếu tự động trên mã dựng hình cho thấy mọi đường đời có lớp trong VOPC cùng bước và mọi thông điệp gọi thao tác đều có thao tác khớp tên, số tham số trên lớp nhận. Thông điệp HTTP được xem là giao thức nên các thao tác controller tương ứng không xuất hiện dưới dạng lời gọi ở 4a. Lời gọi đi qua `SecurityFilterChain` (kể cả đến `ApiExceptionHandler` ở 2a) ở 2a, 5a không có quan hệ trực tiếp trên VOPC (chỉ ghi `protected by`). 5b gộp cả luồng lấy biểu mẫu đã vẽ ở 4a. Chưa mở `.vpp` bằng giao diện Visual Paradigm. Ảnh có dòng chữ của bản Community.

`Hinh_2_5_5a_docs.png` là bản thu nhỏ 5600x4311 của Hình 2.5.5a để chèn vào Google Docs, nơi ảnh bị giới hạn 25 megapixel; ảnh gốc giữ nguyên.

### 4.17. 07/12/2026 UTC+7 — Sơ đồ thiết kế UC 2.9 dựng bằng Visual Paradigm (Hoàng Xuân Lực)

Phạm vi là tài liệu Thiết kế ca sử dụng; mã nguồn, cấu hình và phụ thuộc của `nckh-demo` giữ nguyên. Gồm đủ 10 hình 2.9.1a đến 2.9.5b (a: tuần tự, b: VOPC) của UC Theo dõi báo cáo, theo cùng năm bước như UC 2.5. Hình do plugin [Ucd29Plugin.java](../docs/ucd-2.9/vp-plugin/src/Ucd29Plugin.java) dựng trong Visual Paradigm CE 18.1, lưu tại [UC2.9-Theo-doi-bao-cao.vpp](../docs/ucd-2.9/UC2.9-Theo-doi-bao-cao.vpp), ảnh xuất ở `docs/ucd-2.9/png/`. Plugin chỉ dùng khi vẽ (thư mục plugin `nckh.ucd29`), không tham gia bản build.

So với hình mẫu ở Log `10b` và bảng chữ ký chuẩn ở Log `10`:

- Thêm luồng xem danh sách (`viewTopicReports`, `displayReportList`).
- `ReportTrackingManager` thêm các thao tác kiểm tra `verifyLecturerSupervisesTopic`, `verifyEvaluationAllowed`, `verifyReminderAllowed`; `ResearchTopicDB` thêm `findActiveMembers`; thêm đường đời `AdminDB`.
- Nhật ký 403 đi qua `ApiExceptionHandler` → `SecurityIntrusionRecorder` → `recordRejectedLog` (`REQUIRES_NEW`) thay vì Manager gọi `recordImmutableLog`.
- Nhắc hạn chỉ cho phép khi đã quá `reportDeadline`, chưa có báo cáo định kỳ và chưa nhắc trong khoảng `report_reminder_cooldown_hours`; mỗi lần nhắc được ghi nhật ký.
- Điểm hoặc nhận xét không hợp lệ trả 400 (mẫu ghi 422).

Endpoint, tên phương thức và mã trả về trên hình theo thiết kế, khác mã Java hiện tại: mã dùng `/api/v1/reports/...`, nhắc hạn trả 200 và cho phép sinh viên tải tệp. Phần mô tả trong tài liệu thiết kế cần theo hình.

Kiểm chứng: plugin xuất đủ 10 ảnh và lưu `.vpp`. Đối chiếu tự động trên mã dựng hình cho thấy mọi đường đời có lớp trong VOPC cùng bước và mọi thông điệp gọi thao tác đều có thao tác khớp tên, số tham số. Ngoại lệ giống UC 2.5: thông điệp HTTP thay cho lời gọi controller ở 4a và lời gọi `doFilterInternal` ở 5a; lời gọi đi qua `SecurityFilterChain` ở 2a, 5a không có quan hệ trực tiếp trên VOPC. `ResearchTopic`, `ResearchPeriod` có trên VOPC 3b, 5b như dữ liệu trả về, không có đường đời. Đã xem ảnh và sửa nhãn điều kiện bị đè (1a, 3a, 5a), ghi chú bị khung cắt (2a, 5a), dòng chữ Community đè lên hộp (4b) và thiếu `saveFile` ở 5a; sau lần xuất cuối đã xem lại 1a, 2a, 3a, 4b, 5a. Chưa mở `.vpp` bằng giao diện Visual Paradigm. Hình 2.9.5a lớn hơn 25 megapixel nên cần bản thu nhỏ nếu chèn vào Google Docs.

`Hinh_2_9_5a_docs.png` là bản thu nhỏ 3930x5980 của Hình 2.9.5a để chèn vào Google Docs (giới hạn 25 megapixel); ảnh gốc giữ nguyên.

### 4.18. 07/12/2026 UTC+7 — Sơ đồ thiết kế UC 2.16 dựng bằng Visual Paradigm (Hoàng Xuân Lực)

Gồm tài liệu Thiết kế ca sử dụng và hai sửa đổi mã đặt lịch hẹn; cấu hình, phụ thuộc, cổng và migration giữ nguyên. Gồm đủ 10 hình 2.16.1a đến 2.16.5b (a: tuần tự, b: VOPC) của UC Đặt lịch hẹn. Hình do plugin [Ucd216Plugin.java](../docs/ucd-2.16/vp-plugin/src/Ucd216Plugin.java) dựng trong Visual Paradigm CE 18.1, lưu tại [UC2.16-Dat-lich-hen.vpp](../docs/ucd-2.16/UC2.16-Dat-lich-hen.vpp), ảnh xuất ở `docs/ucd-2.16/png/`. Plugin chỉ dùng khi vẽ (thư mục plugin `nckh.ucd216`).

So với hình mẫu ở Log `10d` và bảng chữ ký chuẩn ở Log `10` (chỉnh theo hành vi của mã):

- Hình 5a có cả luồng xem lịch biểu; `getLecturerScheduleNote` nhận thêm `studentId` để kiểm tra quyền và trả ghi chú kèm khung giờ rảnh chưa kết thúc (`ScheduleNoteDTO`, mẫu ghi `String`).
- Ghi chú lịch rảnh nằm ở `StaffProfile` (mẫu đặt ở `Account`).
- Đặt lịch khóa hai tài khoản (`findByIdForUpdate`) thay cho `findById` giảng viên; kiểm tra đúng đề tài bằng `findTopicById` và `existsActiveMembership`.
- `existsConfirmedOverlap` nhận cả sinh viên, giảng viên, giờ bắt đầu và kết thúc (mẫu: `lecturerId`, `scheduledAt`).
- `Appointment` dùng `startTime`, `endTime`, `meetingMode`, `locationOrMeetingLink`, `discussionContent` như bảng dữ liệu.
- Dữ liệu sai trả 400 (mẫu ghi 422); 403 được ghi nhật ký qua `SecurityIntrusionRecorder`.

Tên trên hình khác tên trong mã (tên hình -> tên mã): `bookAppointment` -> `book`; `getLecturerScheduleNote` -> `scheduleNote` (service), `note` (controller); `postAppointment` -> `book` (controller); `filterFutureSlots` -> `parseFutureSlots`; `verifyStudentSupervision` và `validateAppointmentRequest` -> các `require` trong `book`; `existsMembershipWithSupervisor` -> `isStudentSupervisedBy`; `findTopicById` -> `findTopicSupervisor`; `existsActiveMembership` -> `member`; `findByIdForUpdate` -> `lock`; `sendUserNotification` -> `sendLinked`. Endpoint theo thiết kế (mã dùng `/api/v1/appointments` và `/api/v1/appointments/schedule-note/{lecturer}`); thành công khi đặt lịch là 201 `AppointmentDTO` theo thiết kế, mã trả 200 kèm `id`.

Sửa mã cùng đợt:

- [AppointmentCoordinator.java](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java): thông báo yêu cầu lịch hẹn mới ghi giờ bắt đầu và kết thúc của lịch hẹn (`HH:mm dd/MM/yyyy`) thay cho ngày gửi yêu cầu.
- Cùng tệp trên và [InteractionDB.java](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/InteractionDB.java) (`existsPendingOverlap`): sinh viên đã có yêu cầu `PENDING` trùng giờ, với bất kỳ giảng viên nào, thì yêu cầu mới trả 409. Hình 2.16.3 và 2.16.5 có bước kiểm tra này (mẫu thiết kế chỉ kiểm tra lịch `CONFIRMED`).
- [check-demo.py](../nckh-demo/scripts/check-demo.py): thêm kiểm tra gửi trùng yêu cầu đang chờ và giờ hẹn trong thông báo.

Ảnh hưởng vận hành: cần build lại image backend; dữ liệu đã có giữ nguyên, kể cả các yêu cầu `PENDING` trùng nhau tạo trước đó.

Kiểm chứng: plugin xuất đủ 10 ảnh, lưu `.vpp`; đã xem cả 10 ảnh. Đối chiếu tự động: không thông điệp nào thiếu thao tác khớp tên và số tham số; ngoại lệ giống UC 2.5, 2.9 (thông điệp HTTP ở 4a, 5a; lời gọi qua `SecurityFilterChain` ở 2a, 5a; lớp dữ liệu không có đường đời ở 3b, 5b). Chưa mở `.vpp` bằng giao diện Visual Paradigm. Mã: `mvn -B test` trong container Maven 3.9 / Temurin 21 đạt 11/11; `check-demo.py --project nckh-qa` trên stack QA mới (cổng 8180) đạt toàn bộ kịch bản; đã xóa stack và volume QA sau khi chạy. Hình 2.16.5a lớn hơn 25 megapixel nên cần bản thu nhỏ nếu chèn vào Google Docs.

`Hinh_2_16_5a_docs.png` là bản thu nhỏ 4600x5215 của Hình 2.16.5a để chèn vào Google Docs (giới hạn 25 megapixel); ảnh gốc giữ nguyên.

### 4.19. 07/12/2026 UTC+7 — Sơ đồ thiết kế UC 2.18 dựng bằng Visual Paradigm (Hoàng Xuân Lực)

Gồm tài liệu Thiết kế ca sử dụng và hai sửa đổi mã xử lý lịch hẹn; cấu hình, phụ thuộc, cổng và migration giữ nguyên. Gồm đủ 10 hình 2.18.1a đến 2.18.5b (a: tuần tự, b: VOPC) của UC Quản lý lịch hẹn. Hình do plugin [Ucd218Plugin.java](../docs/ucd-2.18/vp-plugin/src/Ucd218Plugin.java) dựng trong Visual Paradigm CE 18.1, lưu tại [UC2.18-Quan-ly-lich-hen.vpp](../docs/ucd-2.18/UC2.18-Quan-ly-lich-hen.vpp), ảnh xuất ở `docs/ucd-2.18/png/`. Plugin chỉ dùng khi vẽ (thư mục plugin `nckh.ucd218`).

So với hình mẫu ở Log `10d` (chỉnh theo hành vi của mã):

- Thêm luồng xem lịch hẹn vào hình tuần tự; danh sách trả lịch ở mọi trạng thái (cần để hủy lịch đã xác nhận), mới nhất trước, tối đa 100.
- Thứ tự xử lý: đọc lịch hẹn và kiểm tra đúng giảng viên (403) trước, rồi khóa hai tài khoản, rồi khóa bản ghi lịch hẹn. Mẫu chỉ khóa bản ghi và kiểm tra quyền sau khi khóa.
- Giờ hẹn đã qua trả 409 khi xác nhận hoặc hủy (từ chối vẫn được), lý do trống trả 400 (mẫu ghi 422). Kiểm tra giờ và trạng thái chạy trước kiểm tra lý do.
- `existsConfirmedOverlap` nhận sinh viên, giảng viên, giờ bắt đầu và kết thúc (mẫu: `lecturerId`, `scheduledAt`).
- Đặt hoặc hủy lịch nhắc chạy trước khi lưu trạng thái mới (mẫu: sau).
- Thêm ghi nhật ký `recordImmutableLog` sau mỗi quyết định và `recordRejectedLog` khi bị 403 (mẫu không có).
- `Appointment` dùng `startTime`, `endTime`, `scheduleVersion` như bảng dữ liệu.
- Hình 1a dùng `rejectAppointment` và `cancelAppointment` riêng (mẫu có thông điệp `rejectOrCancelAppointment` không nằm trong lớp nào).
- Sinh viên cũng hủy được lịch đã xác nhận trong mã; UC này chỉ vẽ tác nhân Giảng viên.

Tên trên hình khác tên trong mã (tên hình -> tên mã): `getPendingAppointments` -> `list` (service), `supervision` (controller); `confirmAppointment`, `rejectAppointment`, `cancelAppointment` -> `decide`; `postConfirm`, `postReject`, `postCancel` -> `decide` (controller); `findAppointmentsByLecturerAndStatus` -> `findAppointmentsByParticipant`; `findAppointmentById` -> `findAppointmentParticipants`; `saveAppointment` -> `updateAppointmentDecision`; `markConfirmed`, `markRejectedOrCancelled` -> đổi `newStatus` trong `decide`; `findByIdForUpdate` -> `lock`; `scheduleAppointmentReminder`, `cancelAppointmentReminder` -> `schedule`, `cancel`; `sendUserNotification` -> `sendLinked`; `recordImmutableLog` -> `record`. Endpoint theo thiết kế (mã dùng `/api/v1/appointments/supervision` và `/api/v1/appointments/{id}/{action}`); thành công là 200 `AppointmentDTO` theo thiết kế, mã trả 200 không có nội dung.

Sửa mã cùng đợt:

- [AppointmentCoordinator.java](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/AppointmentCoordinator.java): thông báo xác nhận, từ chối, hủy ghi giờ bắt đầu và kết thúc (`HH:mm dd/MM/yyyy`), từ chối và hủy kèm lý do (trước đó: giờ dạng ISO khi xác nhận, chỉ có lý do khi từ chối hoặc hủy).
- Cùng tệp: yêu cầu `PENDING` đã quá giờ từ chối được để đóng lại; xác nhận và hủy sau giờ hẹn vẫn trả 409.
- [AppointmentTable.js](../nckh-demo/src/main/resources/static/js/components/AppointmentTable.js): ẩn nút "Xác nhận" khi giờ hẹn đã qua.
- [check-demo.py](../nckh-demo/scripts/check-demo.py): thêm kiểm tra nội dung thông báo và từ chối yêu cầu quá giờ.

Ảnh hưởng vận hành: cần build lại image backend; dữ liệu giữ nguyên, yêu cầu quá giờ cũ còn `PENDING` đến khi giảng viên từ chối.

Kiểm chứng: plugin xuất đủ 10 ảnh, lưu `.vpp`; đã xem cả 10 ảnh. Đối chiếu tự động: không thông điệp nào thiếu thao tác khớp tên và số tham số; ngoại lệ giống UC 2.5, 2.9, 2.16 (thông điệp HTTP ở 4a, 5a; lời gọi qua `SecurityFilterChain` ở 2a, 5a; lớp dữ liệu `Account` không có đường đời ở 3b, 5b). Chưa mở `.vpp` bằng giao diện Visual Paradigm. Mã: `mvn -B test` trong container Maven 3.9 / Temurin 21 đạt 11/11; `check-demo.py --project nckh-qa` trên stack QA mới (cổng 8180) đạt toàn bộ kịch bản; gọi `renderAppointmentsTable` trên stack đó: lịch tương lai có "Xác nhận" và "Từ chối", lịch đã qua chỉ có "Từ chối". Đã xóa stack và volume QA. Hình 2.18.5a lớn hơn 25 megapixel nên cần bản thu nhỏ nếu chèn vào Google Docs.

`Hinh_2_18_5a_docs.png` là bản thu nhỏ 4400x5528 của Hình 2.18.5a để chèn vào Google Docs (giới hạn 25 megapixel); ảnh gốc giữ nguyên.

### 4.20. 08/12/2026 UTC+7 — Dựng lại 40 sơ đồ UC 2.5, 2.9, 2.16, 2.18 cho chữ to hơn (Hoàng Xuân Lực)

Lý do: giảng viên yêu cầu chữ trong hình tối thiểu bằng 70% chữ văn bản (Arial 13, tức 9,1pt trên trang), hình quá lớn được châm chước. Mỗi hình giữ nguyên một khối, không tách.

Thay đổi, chỉ ở cách trình bày (lớp, thao tác, thông điệp, quan hệ và bội số giữ nguyên):

- Chữ trong hình đổi sang Arial 14px.
- Biểu đồ tuần tự: tự xuống dòng nhãn và tên đường đời, thu khoảng cách giữa các đường đời và thông điệp, chọn cách ngắt dòng cho cỡ chữ lớn nhất khi đặt vừa một trang.
- Biểu đồ lớp VOPC: xếp lớp theo lưới, ngắt dòng thành viên trong khung, đường nối vuông góc được định tuyến tự động để không đè lên nhau.

Tệp chính: bốn plugin `docs/ucd-*/vp-plugin/src/Ucd*Plugin.java`, `docs/ucd-*/png/`, bốn tệp `.vpp`. Bản `_docs` của 2.9.5a, 2.16.5a, 2.18.5a được tạo lại theo ảnh mới; `Hinh_2_5_5a_docs.png` bị xóa vì ảnh gốc đã dưới 25 megapixel.

Cỡ chữ khi đặt vừa trang 468x625pt:

| Hình | UC 2.5 | UC 2.9 | UC 2.16 | UC 2.18 |
| --- | --- | --- | --- | --- |
| 1a / 1b | 9,4 / 11,1 | 7,0 / 9,8 | 9,2 / 11,0 | 6,3 / 10,3 |
| 2a / 2b | 5,9 / 10,7 | 6,0 / 10,8 | 6,9 / 11,1 | 7,0 / 11,0 |
| 3a / 3b | 6,6 / 7,6 | 4,9 / 7,7 | 5,5 / 7,2 | 4,1 / 6,7 |
| 4a / 4b | 11,2 / 13,0 | 8,4 / 13,0 | 11,7 / 13,0 | 7,5 / 13,0 |
| 5a / 5b | 3,5 / 5,9 | 2,3 / 5,7 | 3,0 / 6,0 | 2,8 / 5,7 |

16/40 hình đạt từ 9,1pt. Chữ trong ghi chú (note) nhỏ hơn chữ còn lại khoảng 14% vì Visual Paradigm không nhận phông đặt cho note.

Ảnh hưởng vận hành: không (không đổi mã ứng dụng, image, thư viện, cổng hay migration).

Kiểm chứng: bốn plugin biên dịch, xuất đủ 40 ảnh và lưu `.vpp`; đã xem ảnh xuất ra. Chưa mở `.vpp` bằng giao diện Visual Paradigm. Đã thay 40 hình trong Google Docs "Thiết kế ca sử dụng" bằng ảnh của commit `80c49fa` (rộng tối đa 468pt, cao tối đa 620pt, chữ không quá 13pt; đoạn chứa hình đặt giãn dòng 1.0). Đọc lại tài liệu: 40/40 hình đúng nguồn, kích thước và chú thích. Chưa kiểm tra được ngắt trang vì bản PDF vượt giới hạn xuất của công cụ.

### 4.21. 10/12/2026 UTC+7 — Sửa 20 sơ đồ tuần tự: nhãn và khung không còn đè lên đường đời (Hoàng Xuân Lực)

Lỗi: ở sơ đồ tuần tự của UC 2.5, 2.9, 2.16, 2.18, nhãn thông điệp, ghi chú và khung `alt` đè lên đường đời; nét đứt của đường đời bị khuất bên trong khung.

Thay đổi, chỉ ở cách trình bày (đường đời, thông điệp và điều kiện giữ nguyên):

- Dãn đường đời để mỗi nhãn và ghi chú nằm trọn trong một khoảng trống.
- Đặt mép khung `alt` sao cho thẻ `alt` và điều kiện không cắt qua đường đời; khung ngoài mở rộng sang đường đời liền trước khi lồng nhau.
- Khai báo các đường đời được khung bao phủ (`addCoveredLifeLine`) để VP vẽ nét đứt xuyên qua khung.

Tệp chính: bốn plugin `docs/ucd-*/vp-plugin/src/Ucd*Plugin.java`, 20 ảnh `Hinh_*a.png` trong `docs/ucd-*/png/`, bốn tệp `.vpp`. Bản `_docs` của 2.9.5a, 2.16.5a, 2.18.5a được tạo lại; thêm `Hinh_2_5_5a_docs.png` vì ảnh gốc vượt 24 megapixel.

Cỡ chữ khi đặt vừa trang 468x625pt (đổi lại chỗ trống cho nhãn nên nhỏ hơn mục 4.20; biểu đồ lớp không đổi):

| Hình | UC 2.5 | UC 2.9 | UC 2.16 | UC 2.18 |
| --- | --- | --- | --- | --- |
| 1a | 8,2 | 6,0 | 8,2 | 5,4 |
| 2a | 4,2 | 4,5 | 4,6 | 5,0 |
| 3a | 6,0 | 4,5 | 5,0 | 3,6 |
| 4a | 10,5 | 8,1 | 11,0 | 7,1 |
| 5a | 2,9 | 2,1 | 2,3 | 2,4 |

Ảnh hưởng vận hành: không (không đổi mã ứng dụng, image, thư viện, cổng hay migration).

Kiểm chứng: bốn plugin biên dịch, xuất ảnh và lưu `.vpp`; đã xem cả 20 sơ đồ tuần tự. Chưa mở `.vpp` bằng giao diện Visual Paradigm. Đã thay 20 sơ đồ tuần tự trong Google Docs "Thiết kế ca sử dụng" bằng ảnh của commit `72bf109` (rộng tối đa 468pt, cao tối đa 620pt). Đọc lại tài liệu: 20/20 hình đúng nguồn và kích thước, vẫn đứng trước đúng chú thích, tổng số ảnh không đổi (44). Chưa kiểm tra ngắt trang.

### 4.22. 10/12/2026 UTC+7 — Sơ đồ tuần tự: nhãn không đè mũi tên, ngoặc tham số xuống dòng dưới (Hoàng Xuân Lực)

Lỗi: ô nhãn che nửa trên của đầu mũi tên; nhiều nhãn bị ngắt ngay sau dấu `(`.

Thay đổi ở cả 20 sơ đồ tuần tự của UC 2.5, 2.9, 2.16, 2.18 (nội dung giữ nguyên):

- Đặt ô nhãn cách mũi tên 7px và tăng khoảng cách dọc giữa các thông điệp, khung, ghi chú tương ứng.
- Nhãn phải xuống dòng thì cả cụm trong ngoặc bắt đầu ở dòng dưới; cặp ngoặc rỗng `()` vẫn đi liền tên.

Tệp chính: bốn plugin `docs/ucd-*/vp-plugin/src/Ucd*Plugin.java`, 20 ảnh `Hinh_*a.png` và các bản `_docs`, bốn tệp `.vpp`.

Cỡ chữ khi đặt vừa trang 468x625pt:

| Hình | UC 2.5 | UC 2.9 | UC 2.16 | UC 2.18 |
| --- | --- | --- | --- | --- |
| 1a | 8,4 | 5,4 | 7,3 | 5,1 |
| 2a | 4,2 | 4,3 | 4,3 | 4,9 |
| 3a | 5,6 | 3,9 | 4,4 | 3,1 |
| 4a | 9,4 | 6,9 | 10,1 | 6,5 |
| 5a | 2,8 | 1,8 | 2,2 | 2,1 |

Ảnh hưởng vận hành: không (không đổi mã ứng dụng, image, thư viện, cổng hay migration).

Kiểm chứng: bốn plugin biên dịch, xuất ảnh và lưu `.vpp`; đã xem cả 20 sơ đồ tuần tự. Chưa mở `.vpp` bằng giao diện Visual Paradigm. Đã thay 20 sơ đồ tuần tự trong tài liệu "Thiết kế ca sử dụng" trên Google Docs bằng ảnh ở commit `9298dcb`; đọc lại tài liệu thấy đủ 20 ảnh đúng nguồn và kích thước, tổng số ảnh không đổi (44). Chưa kiểm tra ngắt trang.

### 4.23. 10/12/2026 UTC+7 — Thêm formatter và format toàn bộ mã của demo

Thay đổi, chỉ ở cách trình bày:

- Thêm `.editorconfig`, `.prettierrc.json` và plugin `spotless-maven-plugin` 2.44.0 (palantir-java-format 2.50.0, bỏ import thừa).
- Format mã Java bằng `mvn spotless:apply`; format JS, CSS bằng `npx prettier@3.3.3 --write "src/main/resources/static/**/*.{js,css}" scripts/load-test.js`.
- Không đụng tới migration SQL và HTML.

Tệp chính: `nckh-demo/pom.xml`, `nckh-demo/src/`.

Ảnh hưởng vận hành: thêm một plugin Maven, không gắn vào vòng đời build; không đổi image, cổng hay migration.

Kiểm chứng: `mvn -B test` trong image `maven:3.9-eclipse-temurin-21` qua 11/11 trước và sau khi format; `node --check` qua mọi tệp JS. Chưa chạy `check-demo.py` và chưa xem giao diện.

Bổ sung cùng đợt — dọn mã, giữ nguyên hành vi:

- `ResearchTopicDB`: gộp mệnh đề `WHERE` dùng chung của tìm và đếm đề tài; cỡ trang thành hằng `TOPIC_PAGE_SIZE`.
- `AppointmentCoordinator`: tách điều kiện khung giờ rảnh hợp lệ thành `isUpcomingSlot`.
- `ui.js`: đổi tên biến `local` thành `hasTimezone`.

Kiểm chứng sau khi dọn: `mvn -B test` qua 11/11; `check-demo.py` trên stack QA riêng in 19 dòng `PASS`; API tìm đề tài trả đúng khi lọc và phân trang; trang tra cứu đề tài hiển thị được ở chế độ khách.

### 4.24. 10/12/2026 UTC+7 — Sơ đồ tuần tự: đánh số phân tầng và sửa lỗi trình bày (Hoàng Xuân Lực)

Thay đổi ở cả 20 sơ đồ tuần tự của UC 2.5, 2.9, 2.16, 2.18 (nội dung thông điệp giữ nguyên):

- Đánh số lời gọi theo tầng (1, 1.1, 1.1.1...) theo thanh kích hoạt; thông điệp trả về không đánh số. Trong mỗi nhánh `alt`, số đi theo lời gọi của đúng nhánh đó (ví dụ 3 → 3.1).
- Không ngắt dòng tại dấu chấm (`dto.comment`, `report.attachmentFileId` đi liền).
- Dòng ghi chú ngắn không còn bị ngắt vụn.
- Hộp đường đời đủ rộng để dấu `:` không đứng riêng một dòng.

Tệp chính: bốn plugin `docs/ucd-*/vp-plugin/src/Ucd*Plugin.java`, 20 ảnh `Hinh_*a.png` và các bản `_docs`, bốn tệp `.vpp`.

Cỡ chữ khi đặt vừa trang 468x625pt:

| Hình | UC 2.5 | UC 2.9 | UC 2.16 | UC 2.18 |
| --- | --- | --- | --- | --- |
| 1a | 7,7 | 5,4 | 7,3 | 5,0 |
| 2a | 4,0 | 4,2 | 4,3 | 4,5 |
| 3a | 5,6 | 3,9 | 4,4 | 3,1 |
| 4a | 9,3 | 7,0 | 10,0 | 6,4 |
| 5a | 2,7 | 1,8 | 2,2 | 2,1 |

Ảnh hưởng vận hành: không (không đổi mã ứng dụng, image, thư viện, cổng hay migration).

Kiểm chứng: bốn plugin biên dịch, xuất ảnh và lưu `.vpp`; đã xem các ảnh xuất ra. Chưa mở `.vpp` bằng giao diện Visual Paradigm. Đã thay 20 sơ đồ tuần tự trong tài liệu "Thiết kế ca sử dụng" trên Google Docs bằng ảnh ở commit `2a5fe4a`; đọc lại tài liệu thấy đủ 20 ảnh đúng nguồn và kích thước, tổng số ảnh không đổi (44). Chưa kiểm tra ngắt trang.

### 4.25. 11/12/2026 UTC+7 — Đồng bộ hợp đồng API với thiết kế ca sử dụng 2.2

- **UC 2.1.** `AuthApiController` nhận `LoginRequestDTO`. Dữ liệu nội bộ `LoginOutcome` được ánh xạ ra `AuthResultDTO`, còn token phiên đi qua cookie. JSON đầu vào vẫn gồm `username` và `password`.
- **UC 2.4.** `TopicRegistrationManager` trả kết quả có kiểu để Controller phân biệt tạo mới (201) và phát lại cùng khóa (200). Giữ hợp đồng JSON `registrationId` và `status` của phiếu nhận và quy tắc 409 khi khóa đã dùng cho đề tài khác.
- **UC 2.5.** Thêm GET ngữ cảnh nộp báo cáo vào `ProgressReportApiController`. `ReportSubmissionForm.js` dùng loại báo cáo và mốc do máy chủ trả về. POST multipart giữ trường `id`, trả 201 khi tạo phiên bản mới và 200 khi phát lại kết quả cùng khóa. Kiểm tra thành viên, quy tắc thời hạn, ghi phiên bản và quét tệp tiếp tục do máy chủ thực thi.
- **UC 2.15.** `AdminShiftApiController` trả 202 kèm mã và trạng thái xếp hàng của tác vụ. Giữ trường `id` trong JSON và thêm `task_id`, `shift_id`, `status`, `retry_count`. Worker lấy tác vụ đã commit và gửi lại cùng payload và khóa khi cần retry. Xem tiến trình bằng endpoint danh sách tác vụ.
- **Ảnh hưởng vận hành.** Các client kiểm tra đúng mã HTTP cần cập nhật kỳ vọng 201 cho lần tạo đơn/báo cáo và 202 cho yêu cầu đóng ca. Giữ đường dẫn POST và trường định danh cho client đang dùng. Không cần migration hoặc cấu hình mới.
- **Kiểm chứng.** Maven trong Docker chạy 14 bài, gồm 3 bài hợp đồng Controller, với 0 lỗi và 0 bài bỏ qua. `scripts/check-demo.py` đạt DS-01 đến DS-10, các ca mở rộng và phục hồi B3 trên stack QA độc lập dùng profile mô phỏng ClamAV của repo. Kiểm tra cú pháp JavaScript và Python đều đạt. [Baseline Log 19 và hình thiết kế 2.2](19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md) · [Điểm vào API trong hướng dẫn phân công](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md#51-hiện-thực-hóa-và-làm-gọn-mã-theo-từng-uc)

### 4.26. 11/12/2026 UTC+7 — Đối chiếu 15 ca sử dụng còn lại với bản 2.2

Đối chiếu phần diễn giải trong Word với Sequence/VOPC phân tán và tích hợp cuối trong XML, sau đó lần từ Form/View đến Controller, Manager và nơi lưu dữ liệu hoặc giao diện hệ thống con. Bảng dưới đây ghi điểm vào và kết quả đối chiếu cho từng UC. Các đường dẫn API trong bảng dùng tiền tố `/api/v1`. [Bản Word 2.2](https://drive.google.com/file/d/1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS/view) · [XML Visual Paradigm](https://drive.google.com/drive/folders/1DSHUnOBKddT4zFrD_WGCaUdXkB_mBpnL) · [Danh mục mã hình](19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md)

| UC và cặp tích hợp cuối | Điểm vào trong demo | Thay đổi và điểm đã đối chiếu |
| --- | --- | --- |
| 2.2 · 2.2.4a/b | `GET /topics`, `GET /topics/{id}/files/{file}` | Nhận `keyword`, `page` và `size`, giữ `q` và cỡ trang mặc định cho giao diện hiện có. Nội dung tệp cần phiên hợp lệ, đề tài hiển thị được và đúng liên kết tệp. Kiểm chứng lại ẩn điểm đối với người chưa được xem. |
| 2.3 · 2.3.5a/b | `POST /profile/sync`, `PUT /profile` | Khi Nhà trường lỗi, trả hồ sơ hiện có với `warning` theo Word/XML. Giao diện hiển thị cảnh báo và dữ liệu học vụ đã có được giữ. Cuộc gọi Nhà trường nằm trước giao tác cập nhật cục bộ. |
| 2.6 · 2.6.5a/b | `POST /appeals/topics/{topic}` | Kiểm tra lý do trước khi quét tệp. Trả 201 với `GradeAppealDTO` và giữ `id`. Kiểm tra quyền thành viên, cửa sổ bảy ngày làm việc và đơn đang mở dưới khóa đề tài. |
| 2.7 · 2.7.5a/b | `POST /topics` | Trả 201 với `TopicDetailDTO`, gồm trạng thái chờ duyệt và tệp đã lưu nếu có. Giữ `id`. Giữ kiểm tra vai trò, mốc đề xuất, chỉ tiêu và hàng đợi thông báo. |
| 2.8 · 2.8.5a/b | `POST /registrations/{id}/{action}` | Trả `RegistrationDTO` sau quyết định, báo 422 nếu từ chối thiếu lý do hợp lệ. Rà khóa sinh viên rồi đề tài, vòng đời đơn và chỉ tiêu bằng kịch bản duyệt đồng thời. |
| 2.9 · 2.9.5a/b | `PUT /reports/{id}/evaluation`, `POST /reports/topics/{topic}/remind` | Trả `ProgressReportDTO` sau khi chấm, 422 cho điểm hoặc nhận xét không hợp lệ, 204 khi nhận yêu cầu nhắc thành công. Kiểm thử tải theo quyền, nhắc khi quá hạn và chặn nhắc lặp. |
| 2.10 · 2.10.5a/b | `POST /evaluations/topics/{topic}/{action}` | Trả `TopicDetailDTO` sau duyệt hoặc từ chối. Kiểm tra khóa trường cốt lõi, quyền quyết định và lý do từ chối. Endpoint dùng quyền Hội đồng hoặc Trưởng khoa theo demo. |
| 2.11 · 2.11.5a/b | `PUT /evaluations/topics/{topic}` | Trả dữ liệu `EvaluationRecordDTO` sau lưu, giữ `evaluationId`, `version`, `score` và `completed` cho client. Giữ kiểm tra phiên bản và chỉ tổng hợp đủ phiếu trong cùng giao tác. |
| 2.12 · 2.12.5a/b | `POST /appeals/{id}/resolve` | Trả `GradeAppealDTO` kèm mã, phiên bản phiếu vừa lưu và cờ hoàn tất. Kiểm tra độc lập với hội đồng nghiệm thu khi chấm. Chỉ cập nhật điểm đề tài khi đủ phiếu, bảo toàn phiếu nghiệm thu. |
| 2.13 · 2.13.4a/b | `POST /periods` | Trả 201 với `ResearchPeriodDTO` và `id`. Mốc thiếu hoặc sai thứ tự trả 422. Các job chuyển giai đoạn và nhắc hạn dùng cơ chế lập lịch bền vững đang có. |
| 2.14 · 2.14.4a/b | `POST /councils/assignments` | Trả 201 với danh sách `CouncilAssignmentDTO` đã lưu cho vòng tương ứng. Xung đột lợi ích trả 422. Kiểm chứng danh sách trả về và việc tách hội đồng nghiệm thu/phúc khảo. |
| 2.16 · 2.16.5a/b | `GET /appointments/schedule-note/{lecturer}`, `POST /appointments` | Trả 201 với `AppointmentDTO` trạng thái `PENDING` và `id`. Giữ kiểm tra quan hệ hướng dẫn, khung giờ và lịch trùng. |
| 2.17 · 2.17.5a/b | `PUT /topics/{id}` | Trả `TopicDetailDTO` đã cập nhật. Rà danh sách trường được sửa khi đề tài đã khóa và luồng quét/lưu tệp multipart. Thử lại sửa trường cốt lõi và xác nhận bị từ chối. |
| 2.18 · 2.18.5a/b | `POST /appointments/{id}/{action}` | Trả `AppointmentDTO` sau xác nhận, từ chối hoặc hủy. Lý do bắt buộc phải hợp lệ, trả 422 nếu thiếu. Giữ lịch nhắc theo phiên bản và quyền theo đối tượng. |
| 2.19 · 2.19.5a/b | `PUT /admin/accounts/{id}/roles`, `POST /admin/accounts/{id}/{action}` | Trả `AccountSummaryDTO`. Khi vai trò thực sự đổi, lưu thông báo cho tài khoản. Giữ thu hồi phiên trong giao tác và đóng SSE sau commit, cùng bảo vệ quản trị viên hoạt động cuối cùng. |

Các truy vấn lấy bản ghi phản hồi dùng khóa định danh và chạy sau thao tác ghi trong cùng giao tác. Endpoint tạo vẫn trả `id` để các Form hiện có hoạt động, đồng thời bổ sung các trường DTO và mã 201. Các API cập nhật trả DTO ngay để client có thể dùng trạng thái mới. Demo tiếp tục dùng các route ổn định ở trên. Lỗi JSON hoặc multipart sai cấu trúc trả 400, còn các kiểm tra nghiệp vụ đã nêu trả 422. Không cần migration hay thay đổi cấu hình triển khai.

- **Kiểm chứng.** Maven trong Docker đạt 14/14 bài, không lỗi và không bỏ qua. E2E `scripts/check-demo.py` trên image cuối đạt DS-01 đến DS-10, các ca mở rộng và phục hồi B3. Stack QA dùng MySQL, WireMock, Mailpit và profile mô phỏng ClamAV của repo. Đã kiểm tra cú pháp Python, JavaScript và chạy `git diff --check`.

### 4.27. 11/12/2026 UTC+7 — Đồng bộ mã với thiết kế hệ thống con 2.1

- **Ranh giới hệ thống con.** Sáu lớp triển khai trong audit, faculty, filesecurity, notification, scheduler và university chuyển sang tầm nhìn gói. Manager và các hệ thống con vẫn nhận phụ thuộc qua các giao diện I*System.
- **UC 2.3.** UniversityDBSystem, UniversityApiAdapter và AcademicProfileMapper kiểm tra mã sinh viên, lớp, năm học và xử lý riêng hồ sơ vắng ở Nhà trường, dữ liệu lỗi, dịch vụ không sẵn sàng. POST /api/v1/profile/sync tiếp tục trả HTTP 200 kèm hồ sơ hiện có và warning ở các nhánh lỗi.
- **UC 2.15 và 2.18.** FacultySyncWorker tính thời hạn lease hai phút từ lúc nhận từng tác vụ, với độ chính xác mili-giây. AppointmentCoordinator dùng scheduleAppointmentReminder và cancelAppointmentReminder qua IBackgroundJobSchedulerSystem.
- **Vận hành.** Bản build dùng lược đồ, cấu hình, cổng và route Web API hiện có.
- **Kiểm chứng.** Maven đạt 16 bài với 0 lỗi. AcademicProfileMapperTest kiểm tra dữ liệu hợp lệ và trường học vụ rỗng. scripts/check-demo.py đạt 19 kịch bản, gồm DS-01–DS-10 và phục hồi B3, trên MySQL, WireMock, Mailpit và cấu hình ClamAV mô phỏng. DS-02 đối chiếu thêm phản hồi nguồn 404, 503 và phản hồi 200 có dữ liệu không hợp lệ.
- **Bàn giao.** [Bản phân công hệ thống con](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-HE-THONG-CON.md) · [Nhật ký Word và XML](20-SUBSYSTEM-DESIGN-RUP-2.0-CHANGELOG.md)

### 4.28. 12/12/2026 (UTC+7) — Kiểm tra mốc đóng nhận báo cáo sau khi quét tệp

- UC 2.5 đã kiểm tra giờ bảo vệ trước khi quét tệp. Nếu quá trình quét đi qua mốc này, ứng dụng vẫn có thể ghi báo cáo với thời điểm sau giờ đóng nhận.
- `ReportTrackingManager.submit` dùng cùng một thời điểm máy chủ sau khi quét để kiểm tra giờ đóng nhận và xác định `ON_TIME` hoặc `LATE`. Từ giờ bảo vệ, yêu cầu mới nhận HTTP 409, giao dịch được rollback và cơ chế lưu tệp dọn dữ liệu đã ghi trong giao dịch. Yêu cầu phát lại hợp lệ theo `Idempotency-Key` vẫn trả biên nhận hiện có.
- Tệp chính `nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ReportTrackingManager.java`. Kiểm thử `ReportTrackingManagerTest` mô phỏng lượt quét hoàn tất đúng giờ bảo vệ, xác nhận HTTP 409 và không gửi thông báo hay ghi nhật ký nộp thành công. Maven chạy 17 kiểm thử, 0 lỗi.
- [Đối chiếu thiết kế lớp và kiểm chứng XML](21-CLASS-DESIGN-RUP-1.1-CHANGELOG.md).

### 4.29. 17/12/2026 (UTC+7) — Đồng bộ mã nguồn với Thiết kế lớp v1.1

- **Thống nhất Enum `RoleCodeEnum`:** Loại bỏ tệp trùng lặp `domain/enums/RoleCode.java`, chuyển `Actions.Roles` và `UserAccountManager.roles` sang dùng `RoleCodeEnum` khớp Hình 3.1 (`cd.xml`).
- **Hoàn thiện phương thức lớp miền theo `cd.xml` (Hình 3.1–3.5):** Bổ sung đầy đủ các thao tác miền còn thiếu trên 18 lớp `domain/model/` (giữ nguyên tính bất biến của Java `record` và toàn bộ hợp đồng hiện có): `Account` (`isActive`, `isTemporarilyLocked`, `resetFailedAttempts`), `Role` (`getAuthorityName`), `StudentProfile` (`updateSelfDeclaredInfo`, `attachCv`), `StaffProfile` (`updateGeneralScheduleNote`), `ResearchPeriod` (`validateChronologicalMilestones`, `isProposalOpen`, `isResultsPublished`, `incrementScheduleVersion`), `RegistrationShift` (`openShift`, `closeShift`, `cancelShift`), `ResearchTopic` (`rejectWithReason`, `finalizeDefenseScore`), `TopicRegistration` (`approve`, `reject`, `cancelDueToOtherApproval`, `unassign`), `ProgressReport` (`evaluate`, `markNotSubmitted`), `CouncilAssignment` (`isDefenseCouncil`, `isAppealCouncil`), `EvaluationRecord` (`updateScore`, `finalizeRecord`), `GradeAppeal` (`resolve`, `reject`), `Appointment` (`confirm`, `reject`, `cancel`, `markReminderSent`), `Notification` (`revoke`), `NotificationRecipient` (`markRead`, `updateDeliveryStatus`), `AttachmentMetadata` (`markUnavailable`, `isDownloadable`), `SystemConfig` (`asInt`, `asLong`) và `UserSession` (`isExpired`).
- **Tách `LoginAttemptPersistenceHelper` chạy `REQUIRES_NEW` (`NS-02` / `FIX-B2`):** Tạo bean mới `security/LoginAttemptPersistenceHelper.java` (`@Transactional(propagation = Propagation.REQUIRES_NEW)`), gắn `REQUIRES_NEW` cho `LoginAttemptTracker.unknownAttempt`, và tách giao dịch đăng nhập thành công trong `AuthenticationManager.login` qua `TransactionTemplate` để không giữ khóa hàng `FOR UPDATE` xuyên qua `BCrypt` và `REQUIRES_NEW` (tránh tự khóa chờ trên MySQL InnoDB).
- **Trạng thái `SKIPPED` cho tác vụ nền lỗi thời (`Hình 4.8`, `Bảng 6.1` dòng 5):** Cập nhật `ScheduledJobHandler.dispatch` và các nhánh xử lý trả về kết quả thực thi để ghi trạng thái `SKIPPED` thay vì `COMPLETED` khi `schedule_version` đã thay đổi hoặc trạng thái mục tiêu không còn phù hợp.
- **Vận hành và phạm vi giữ nguyên:** Không thay đổi migration Flyway (`V1`–`V15`), image, cổng, thư viện hay route Web API. Giữ nguyên kiến trúc `SqlStore` (`JdbcTemplate`) + Java `record` cho 6 `*DB` (chỉ `EvaluationRecord` dùng JPA `@Version`), giữ 15 Controller/15 Manager và hành vi HTTP `409 Conflict` khi sửa trường cốt lõi đã khóa (`NS-05`, khớp UCD v2.2).
- **Kiểm chứng:** Bổ sung kiểm thử cho toàn bộ phương thức miền mới trong `DomainRulesAndStateTest`, thêm `ScheduledJobHandlerTest` (2 test) và `LoginAttemptPersistenceHelperTest` (1 test). Chạy `mvn -o -B test` đạt **21/21 kiểm thử** (10 lớp test, 0 lỗi, 0 bỏ qua).

### 4.30. 21/12/2026 13:55 (UTC+7) — Rà soát và bổ sung đầy đủ 28 Ca sử dụng chức năng (phân tách rõ 19 UC chính & 09 UC phụ)

Rà soát toàn bộ mã nguồn `nckh-demo` (15 Controller, 15 Manager, 6 `*DB`, 6 Subsystem và giao diện SPA) đối chiếu từng yêu cầu trong [Baseline Log 02 — 28 UC](02-USE-CASE-MODEL-28-UCS.md) và [Baseline Log 01 — SRS/RBAC](01-REQUIREMENTS-NFR-GLOSSARY.md). Để phục vụ trình bày báo cáo demo mạch lạc, các hạng mục bổ sung được phân tách thành đúng **02 nhóm phạm vi**:

#### 4.30.1. Nhóm A — 19 UC chính đã phân tích & thiết kế chi tiết (`2.1`–`2.19` trong Report 2 & UCD As3)

- **11/19 UC chính đã đầy đủ từ trước:** `2.1` (`3.1` Đăng nhập), `2.3` (`3.5` Hồ sơ cá nhân), `2.5` (`3.7` Nộp báo cáo), `2.7` (`3.11` Đề xuất đề tài), `2.8` (`3.12` Phê duyệt SV), `2.9` (`3.15` Theo dõi báo cáo), `2.13` (`3.21` Lên lịch trình đợt), `2.14` (`3.22` Phân công hội đồng), `2.16` (`3.8` Đặt lịch hẹn), `2.17` (`3.13` Quản lý đề tài hướng dẫn), `2.18` (`3.17` Quản lý lịch hẹn).
- **08/19 UC chính được bổ sung hoàn thiện các điểm biên trong đợt này:**

| Mã PT/TK ↔ UC Model | Thiếu sót phát hiện | Thay đổi bổ sung & tệp chính |
| --- | --- | --- |
| **`2.2` ↔ `UC 3.2`** *(Extend: Lọc đề tài)* | Backend đã có tham số `area` nhưng UI thiếu trường lọc lĩnh vực và thiếu tùy chọn trạng thái `UNDER_EVALUATION`, `UNDER_APPEAL`. | Bổ sung ô lọc **Lĩnh vực** (`area`) và đầy đủ trạng thái công khai trong `static/js/forms/TopicSearchForm.js`. |
| **`2.4` ↔ `UC 3.6`** *(Extend: Cảnh báo hết chỉ tiêu)* | Khi `FULL_QUOTA` chỉ ẩn nút đăng ký mà chưa hiển thị cảnh báo hết chỉ tiêu. | Thêm banner **Cảnh báo hết chỉ tiêu** trên trang chi tiết đề tài trong `TopicSearchForm.js`. |
| **`2.6` ↔ `UC 3.10`** *(Khiếu nại điểm)* | Bảng khiếu nại chưa hiện mã theo dõi đơn (`appeal_id`) và liên kết tải tệp minh chứng đã nộp. | Bổ sung `g.evidence_file_id` và `t.topic_code` vào `EvaluationDB.APPEAL_DETAILS`; hiển thị cột **Mã theo dõi** và nút **Minh chứng** trong `GradeAppealSubmissionForm.js`. |
| **`2.10` ↔ `UC 3.18`** *(Include: Xem chi tiết đề tài)* | Modal duyệt đề tài chỉ hiện mỗi mô tả, thiếu tiêu chí tuyển chọn, GPA/năm học và sản phẩm dự kiến. | Mở rộng `ResearchTopicDB.findPendingTopicsForCouncil` và nâng cấp modal **Xem chi tiết** trong `TopicApprovalForm.js`. |
| **`2.11` & `2.12` ↔ `UC 3.19`, `3.20`** *(Đánh giá & Phúc khảo)* | Chưa có kiểm tra tường minh `!actor.equals(supervisor_id)` tại thời điểm chấm điểm; phúc khảo mới gửi thông báo cho 1 SV gửi đơn. | Bổ sung kiểm tra tường minh chống xung đột lợi ích GVHD trong `CouncilEvaluationManager.evaluate()` và `GradeAppealManager.resolve()`; gửi kết quả phúc khảo tới toàn bộ thành viên đang hoạt động của đề tài. |
| **`2.15` ↔ `UC 3.28`** *(Quản lý ca đăng ký)* | Tạo ca mới chỉ gửi thông báo cho SV, chưa gửi cho GV. | Gửi thông báo lịch ca mới cho cả `STUDENT` và `LECTURER` trong `RegistrationShiftManager.create()`. |
| **`2.19` ↔ `UC 3.24`** *(Extend: Khóa/Mở khóa TK)* | `UserAccountManager.lock()` ghi nhật ký nhưng chưa gửi thông báo Web/Email kèm lý do cho người dùng. | Bổ sung `notify.sendLinked(..., "BOTH", "#notifications")` trong `UserAccountManager.lock()`. |

#### 4.30.2. Nhóm B — 09 UC phụ còn lại (`R-11`, nằm trong Use Case Model 28 UC, cài đặt hoàn thiện trên Demo)

- **02/09 UC phụ đã đầy đủ từ trước:** `UC 3.4` (Báo cáo lỗi hệ thống — hỗ trợ khách chưa đăng nhập), `UC 3.16` (Giảng viên gửi thông báo nhóm).
- **07/09 UC phụ được bổ sung hoàn thiện trong đợt này:**

| Mã UC phụ (`R-11`) | Thiếu sót phát hiện | Thay đổi bổ sung & tệp chính |
| --- | --- | --- |
| **`UC 3.3`** *(Xem thông báo)* | Chưa phân biệt trực quan chưa đọc/đã đọc, click mở thông báo chưa tự đánh dấu đã đọc, câu thông báo rỗng chưa khớp đặc tả. | Nâng cấp `NotificationView.js` và `app.css` (`.entry-unread`, nhãn `Chưa đọc`/`Đã đọc`, tự gọi `POST /notifications/{id}/read` khi mở, câu rỗng `"Bạn chưa có thông báo mới nào."`). |
| **`UC 3.9`** *(Xem kết quả)* | Thiếu trang/tab xem tổng hợp điểm quá trình, điểm nghiệm thu, nhận xét hội đồng, kết quả phúc khảo và thông báo chặn `"Kết quả đánh giá chưa được công bố."` trước `result_publish_date`. | Thêm `GET /api/v1/evaluations/results` và `GET /api/v1/evaluations/topics/{topic}/result` (`EvaluationApiController`, `CouncilEvaluationManager`, `EvaluationDB`, `ResearchTopicDB`, `TopicResultDTO`) chặn tuyệt đối `ADMIN` (`403`) và ẩn điểm nghiệm thu/hội đồng trước mốc công bố với sinh viên; thêm `EvaluationResultView.js`, mục **Kết quả đánh giá** (`#results`) trong `app.js`/`research.js` và tab **Kết quả** trong `ResearchWorkspaceView.js`. |
| **`UC 3.14`** *(Quản lý DS SV tham gia)* | Tab Thành viên workspace chỉ hiện danh sách tên (`List<String>`), GVHD không xem được hồ sơ chi tiết hay hủy phân công tại đây; bước hủy phân công chưa kiểm tra bài nộp mục báo cáo được giao. | Bổ sung `ResearchTopicDB.findActiveMemberProfilesForTopic`, `findOpenShiftForTopic`, `countReportAssignmentSubmissionsByTopic`, mở rộng `WorkspaceDTO` thêm `memberProfiles` (ẩn GPA/CPA/SĐT/CV với sinh viên theo quy tắc riêng tư 2.5.6) & `canUnassignMembers`; nâng cấp tab **Thành viên** trong `ResearchWorkspaceView.js` cho GVHD xem hồ sơ và **Hủy phân công** kèm Popup xác nhận; siết kiểm tra bài nộp trong `TopicRegistrationManager.decide("unassign")`. |
| **`UC 3.23`** *(Tạo báo cáo đợt NCKH)* | Thiếu biểu đồ trực quan, thiếu chọn chỉ tiêu thống kê, thiếu xuất file báo cáo và ghi nhật ký xuất báo cáo. | Bổ sung `GET /api/v1/periods/{id}/report?format=csv\|json&metrics=...` (`ScheduleAndCouncilApiController`, `ScheduleAndCouncilManager.exportReport`, `ResearchTopicDB.findPeriodTopicsForReport`, chống CSV injection, ghi `AuditLog` `PERIOD_REPORT_EXPORTED`); thêm biểu đồ SVG phân bố trạng thái đề tài, chọn chỉ tiêu và xuất CSV/JSON trên `PeriodReportStatisticalView.js` + nhãn kiểm toán trong `UserAccountManagementForm.js`. |
| **`UC 3.25`** *(Quản lý DS đề tài — Admin)* | Dropdown sửa chỉ tiêu chưa hiện số SV hiện tại (`đã duyệt/tối đa`). | Hiển thị `(current/max SV)` trong modal `Đề tài / chỉ tiêu` của `RegistrationShiftManagementForm.js`. |
| **`UC 3.26`** *(Quản lý thông báo — Admin)* | Admin chưa chọn được nhóm người dùng nhận thông báo (luôn gửi toàn hệ thống). | Mở rộng `Actions.Announcement` thêm `targetRoles` tùy chọn (giữ tương thích ngược 100%), thêm `UserDB.activeWithRoles`, cập nhật `NotificationManager.send`, `NotificationApiController` và thêm bộ chọn nhóm người nhận trong `NotificationView.js`. |
| **`UC 3.27`** *(Phản hồi báo cáo lỗi)* | Tiếp nhận (`take`) chưa báo người gửi; báo cáo lỗi ẩn danh (UC 3.4) chưa gửi email phản hồi tới `sender_email`. | Thêm `INotificationSystem.sendDirectEmail` (`NotificationSystem`, chạy `afterCommit` an toàn) và gửi thông báo/email phản hồi ở cả 3 nhánh `take`, `resolve`, `reject` trong `SystemErrorReportManager`. |

- **Vận hành & tương thích:** Giữ nguyên kiến trúc 4 tầng, lược đồ CSDL (`V1`–`V15`, không cần migration mới), image Docker, cổng và toàn bộ hợp đồng API cũ. Bổ sung đầy đủ bản dịch tiếng Anh trong `static/js/messages-en.js` (0 khóa trùng lặp) và mở rộng kịch bản hồi quy trong `scripts/check-demo.py`.
- **Kiểm chứng:**
  - Bổ sung 11 kiểm thử đơn vị mới (`UseCase28GapClosureTest`: 9 test; `UseCaseApiContractTest`: +2 test). Chạy `mvn -o -B test` đạt **32/32 kiểm thử** (11 lớp test, 0 lỗi, 0 thất bại, 0 bỏ qua).
  - Kiểm tra cú pháp `node --check` đạt **39/39 mô-đun JS**; kiểm tra `messages-en.js` đạt **0 khóa trùng lặp**; `python3 -m py_compile scripts/check-demo.py` đạt; `git diff --check` đạt sạch.

### 4.31. 23/12/2026 (UTC+7) — Kiểm thử phần Hoàng Xuân Lực chạy trên GitHub Actions

- **Thay đổi:** Thêm script cho các ca được giao trong [bảng phân công kiểm thử](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md): `BG-01`, `FI-03`, `RCV-02`, `LT-04`, `UI-04`, `UI-05`, `UI-09`, `UI-12`. Thêm 4 kiểm thử đơn vị cho tác vụ nhắc lịch hẹn và workflow chạy tất cả trên máy ảo GitHub.
- **Tệp chính:** `nckh-demo/scripts/check-nfr-luc.py`, `check-load-luc.py`, `check-ui-luc.py`, `nckh-demo/src/test/java/vn/edu/vnu/uet/nckh/subsystem/scheduler/AppointmentReminderJobTest.java`, `.github/workflows/test-luc.yml`, `nckh-demo/evidence/member-luc/`.
- **Ảnh hưởng vận hành:** Không đổi mã ứng dụng, image, thư viện của demo hay migration. Playwright và k6 v0.54.0 chỉ cài trên máy ảo. Stack `nckh-qa-luc` dùng cổng 8182, 8122, 8192, 8292.
- **Kiểm chứng:** `LT-04`, `BG-01`, `FI-03` đạt; `mvn -B test` 38 ca, 0 lỗi. Năm ca còn lại chưa đạt hoàn toàn: `UI-04` tràn ngang 173 px ở 390 px và ngắt chữ nút "Tải tệp" ở 768 px, 390 px; `UI-05` còn lỗi 401 của `/auth/me` trên Console, chưa kiểm Safari thật; `UI-09` thiếu thanh tiến độ; `UI-12` có 1/25 thông báo tới sau 2.397 ms (ngưỡng 1 s); `RCV-02` có 1/27 lần thu hồi vẫn lọt 1 email. Chi tiết trong `nckh-demo/evidence/member-luc/`.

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
| **`[19 UC chính · Thiết kế chi tiết]`** | `10a–10d` / `19` (UCD 19 UC `2.1`–`2.19`), `11a–11b` / `20` (SSD 6 Subsystem), `14` / `21` (Class Design), `15` (Database Design — 27 bảng), `16` (Demo Plan `DS-01`–`DS-10`) | 11 Controller/Manager lõi cho đúng **19 UC chính** (`3.1, 3.2, 3.5, 3.6, 3.7, 3.8, 3.10, 3.11, 3.12, 3.13, 3.15, 3.17, 3.18, 3.19, 3.20, 3.21, 3.22, 3.24, 3.28`), 6 `*DB`, 6 `I*System` & các lớp package-private, 20 Enum (`domain/enums/`), các lớp miền (`domain/model/`), Flyway `V1` (27 bảng + trigger bất biến), `V2` (seed), `V5` (3 tham số khóa đăng nhập `R-02`), cấu hình Hikari pool 30 & `--sync-binlog=1` (`RPO=0`), 403/401 Audit `REQUIRES_NEW`, che điểm `[MASKED]`, whitelist `NS-05`, đối soát SHA-256, `Idempotency-Key` đăng ký/báo cáo, xóa `ScheduledWorkflowCoordinator` (`R-12`). |
| **`[09 UC phụ · R-11 / Mở rộng SRS]`** | `01-REQUIREMENTS` (`NFR 6`), `02-USE-CASE-MODEL-28-UCS` (**09 UC phụ còn lại `R-11`**: `3.3, 3.4, 3.9, 3.14, 3.16, 3.23, 3.25, 3.26, 3.27`), `15-DATABASE-DESIGN` (`system_error_reports`, `system_configs`, `sm_01: SUMMARIZED`) — **nằm ngoài 19 UC chính của `UCD`** | `NotificationApiController`/`NotificationManager` (`UC 3.3` xem/đánh dấu đã đọc SSE, `UC 3.26` gửi theo nhóm vai trò & thu hồi); `SystemErrorReportApiController`/`SystemErrorReportManager` (`UC 3.4` gửi ẩn danh/đăng nhập, `UC 3.27` Admin tiếp nhận/xử lý/từ chối & email phản hồi); `SystemConfigApiController`/`SystemConfigManager` (`NFR 6`); `/evaluations/results` & `/evaluations/topics/{topic}/result` (`UC 3.9` + `EvaluationResultView.js`); `/periods/{id}/summary`, `/report` (CSV/JSON) & `/summarize` (`UC 3.23` + biểu đồ SVG); quản lý hồ sơ thành viên & hủy phân công (`UC 3.14`); gửi thông báo nhóm GVHD (`UC 3.16`); quản lý đề tài & chỉ tiêu trong ca (`UC 3.25`). |
| **`[Mở rộng Demo/UX & QA]`** | Không thuộc tài liệu thiết kế gốc; bổ sung riêng cho bản demo vận hành, trải nghiệm UET và kiểm thử tự động | `ResearchWorkspaceApiController`/`ResearchWorkspaceManager` (không gian nhóm theo vai trò, tài liệu nội bộ `RESEARCH_WORKSPACE`, chat nhóm `V8`–`V9`, báo cáo giao riêng `V15`), Flyway `V3` (phiên bản báo cáo `version_no`, phạm vi vòng phúc khảo `appeal_id`/`round_scope`), `V4` (đợt hiện hành `current_research_period`, thông báo theo đề tài `research_topic_id`), `V6`–`V14`, giao diện thương hiệu UET (`uet.webp`), thu gọn sidebar desktop, chuyển đổi song ngữ VI/EN (`i18n.js`, `messages-en.js`), WireMock/Mailpit/`compose.mock-clamav.yml`, `scripts/check-demo.py` (19 kịch bản) và `scripts/load-test.js` (`k6` 100–150 CCU). |

### 6.1. Quy tắc ranh giới tầng bắt buộc giữ nguyên khi mở rộng

1. **Tầng Web API (`api/controller/`, `api/dto/`, `api/advice/`):**
   - Toàn bộ 15 `*ApiController` chỉ gọi `*Manager` (không gọi trực tiếp `*DB` hay `I*System`), nhận/trả Java `record` DTO (hoặc `ResponseEntity<Resource>` / `SseEmitter`).
   - Giữ `@JsonInclude(JsonInclude.Include.NON_NULL)` trên `TopicDetailDTO.finalDefenseScore` và `TopicResultDTO` để bảo vệ quyền xem điểm trước ngày công bố (`NS-04`).
   - Mọi ngoại lệ `403`/`401` đều đi qua `SecurityIntrusionRecorder` (`REQUIRES_NEW`) ghi `audit_logs` bất kể transaction chính rollback.
2. **Tầng Application (`service/`):**
   - Chứa 14 `*Manager`/`Coordinator` điều phối giao dịch (`@Transactional`) và kiểm tra quyền mức đối tượng.
   - Không chứa bất kỳ câu SQL trực tiếp nào; mọi thao tác CSDL đi qua 6 lớp `*DB`.
3. **Tầng Domain (`domain/enums/`, `domain/model/`):**
   - Chứa đủ 20 Enum chuẩn theo `Class Design` (`cd_01`–`cd_05`) và 25+ lớp miền đóng gói quy tắc lõi (`Account.recordFailedLogin`, `ResearchTopic.updateSupervisedInfo` theo `NS-05`, `ProgressReport.markSubmitted`, `AuditLog.copyWithMaskedScores`, `EvaluationRecord` với `@Version`).
4. **Tầng Persistence (`persistence/`):**
   - Toàn bộ truy vấn SQL tập trung trong 6 lớp: `UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB` (cùng `EvaluationRecordRepository` JPA cho `@Version`).
   - Các phương thức SQL thô trong `SqlStore` để `protected` — trình biên dịch sẽ báo lỗi ngay nếu lớp ngoài gói `persistence` gọi SQL trực tiếp.
   - Baseline đối soát Assignment 03 có **27 bảng**. Lược đồ demo hiện hành (`V1`–`V15`) có **30 bảng** (27 bảng baseline + `research_topic_messages`, `report_assignments`, `report_assignment_submissions`). Tham số cấu hình tiếp tục lưu trong `system_configs`.
5. **Tầng Subsystem (`subsystem/`):**
   - 6 lớp triển khai có tầm nhìn gói, tương ứng 6 giao diện công khai `I*System` (`UniversityDBSystem`, `FacultyManagementSystem`, `NotificationSystem`, `FileSecurityAndStorageSystem`, `BackgroundJobSchedulerSystem`, `AuditLogSystem`).
   - Mọi lớp trợ giúp bên trong (`*Adapter`, `*Client`, `*Worker`, `*Handler`, `*Policy`, `*Sanitizer`, `*Filter`, `*Registry`) để **package-private** (`Zero Public Internal Visibility`).
   - **Không gọi ngược lên `service/` (`R-12`):** `ScheduledJobHandler` xử lý trực tiếp qua `*DB` và `I*System`.

### 6.2. Danh mục 15 nhóm API hiện có (gắn nhãn nguồn 19 UC chính vs. 09 UC phụ vs. Mở rộng Demo)

| Controller | Tiền tố / Đường dẫn chính | Nguồn gốc | Nhóm chức năng |
| --- | --- | --- | --- |
| `AuthApiController` | `/api/v1/auth/{csrf,login,me,logout}` | `[19 UC chính]` (`2.1`) | Xác thực DB + BCrypt, cookie phiên mờ, CSRF |
| `TopicCatalogApiController` | `/api/v1/topics/**` | `[19 UC chính]` (`2.2, 2.7, 2.17`) | Tra cứu/lọc, chi tiết, đề xuất, cập nhật (`NS-05`), tài liệu hướng dẫn |
| `StudentProfileApiController` | `/api/v1/profile/**` | `[19 UC chính]` (`2.3`) | Hồ sơ tự khai, đồng bộ học vụ từ Trường, tải/xem CV |
| `TopicRegistrationApiController` | `/api/v1/registrations/**` | `[19 UC chính]` (`2.4, 2.8`) + `[09 UC phụ]` (`3.14`) | Đăng ký (`Idempotency-Key`), duyệt/từ chối (`2.4, 2.8`); hủy phân công SV (`3.14`) |
| `ProgressReportApiController` | `/api/v1/reports/**` | `[19 UC chính]` (`2.5, 2.9`) | Nộp báo cáo (`Idempotency-Key`), chấm quá trình, nhắc hạn (kèm `version_no` ở `V3`) |
| `AppointmentApiController` | `/api/v1/appointments/**` | `[19 UC chính]` (`2.16, 2.18`) | Đặt hẹn, ghi chú & khung giờ rảnh, xác nhận/từ chối/hủy, chống trùng giờ |
| `EvaluationApiController` | `/api/v1/evaluations/**` | `[19 UC chính]` (`2.10, 2.11`) + `[09 UC phụ]` (`3.9`) | Duyệt đề tài, chấm nghiệm thu hội đồng (`@Version`); `/results` & `/topics/{topic}/result` (`UC 3.9`) |
| `GradeAppealApiController` | `/api/v1/appeals/**` | `[19 UC chính]` (`2.6, 2.12`) | Cửa sổ 7 ngày làm việc, nộp phúc khảo & hội đồng chấm lại |
| `ScheduleAndCouncilApiController` | `/api/v1/periods/**`, `/api/v1/councils/**` | `[19 UC chính]` (`2.13, 2.14`) + `[09 UC phụ]` (`3.23`) | Công bố đợt, phân công hội đồng (`2.13, 2.14`); `/periods/current` (`[Mở rộng Demo/UX]`); `/summary`, `/report` (CSV/JSON) & `/summarize` (`UC 3.23`) |
| `AdminShiftApiController` | `/api/v1/admin/shifts/**`, `/api/v1/admin/faculty-sync/**` | `[19 UC chính]` (`2.15`) + `[09 UC phụ]` (`3.25`) | Quản lý ca đăng ký, đóng/hủy ca, đồng bộ Khoa (`2.15`); đưa đề tài vào ca & chỉnh chỉ tiêu (`3.25`) |
| `UserAccountApiController` | `/api/v1/admin/accounts/**`, `/api/v1/admin/audit` | `[19 UC chính]` (`2.19`) | Quản lý tài khoản/vai trò, khóa/mở khóa phiên tức thời, tra cứu nhật ký có lọc |
| `NotificationApiController` | `/api/v1/notifications/**` | `[09 UC phụ]` (`3.3, 3.26`) | Hộp thư, SSE `/stream`, đánh dấu đã đọc (`3.3`), gửi theo nhóm vai trò & thu hồi thông báo chung (`3.26`) |
| `SystemErrorReportApiController` | `/api/v1/error-reports`, `/api/v1/admin/error-reports/**` | `[09 UC phụ]` (`3.4, 3.27`) | Báo cáo lỗi ẩn danh/đăng nhập (`3.4`) và tiếp nhận/xử lý/từ chối (`3.27`) |
| `SystemConfigApiController` | `/api/v1/admin/configs/**` | `[Mở rộng SRS]` (`NFR 6`) | Xem & chỉnh tham số động `system_configs` |
| `ResearchWorkspaceApiController` | `/api/v1/workspaces/**` | `[09 UC phụ]` (`3.14, 3.16`) + `[Mở rộng Demo/UX]` | Hồ sơ thành viên (`3.14`), thông báo nhóm GVHD (`3.16`); không gian đề tài, tài liệu riêng, chat nhóm & báo cáo giao riêng (`[Mở rộng Demo/UX]`) |

### 6.3. Quy trình kiểm chứng chuẩn khi sửa mã về sau

1. **Unit test & cú pháp JS (chạy tại `assignment-03-nckh/nckh-demo`):**
   - `mvn -B test` (hiện có 5 lớp test / 11 test case dưới `src/test/java/vn/edu/vnu/uet/nckh/`).
   - `node --check src/main/resources/static/js/*.js`.
2. **Kiểm chứng tích hợp toàn hệ thống (Docker Compose QA + MySQL 8.0 + ClamAV + Mailpit + WireMock):**
   - Khởi động/build lại stack QA (cổng `8180`/`8125`/`8191`/`8192` với CSDL trống) và chạy:
     `python scripts/check-demo.py --project nckh-sync-qa`
   - Kiểm tra đủ 19 dòng `PASS` (`DS-01`–`DS-10`, tiêu chí và đăng ký ngoại lệ, báo cáo được giao, workspace, báo cáo/lịch hẹn, chuyển đợt hiện hành, `UC 3.4`/`UC 3.27`, `NFR 6`, `UC 3.23`, Startup Recovery B3).
3. **Đo tải SLA bằng `k6` (Docker `grafana/k6:latest`):**
   - `docker run --rm --network <compose_network> -v "${PWD}\scripts:/scripts:ro" -e BASE_URL=http://backend:8080 -e TARGET_VUS=120 grafana/k6:latest run /scripts/load-test.js`

### 6.4. Lưu ý kỹ thuật cần nhớ khi bảo trì

- **Độ chính xác `DATETIME(3)` trong MySQL:** Mọi cột khóa thuê/so sánh bằng dấu `=` với mốc thời gian (`lease` trong `FacultySyncWorker`) phải cắt về mili-giây (`truncatedTo(ChronoUnit.MILLIS)`), nếu để nano-giây sẽ không khớp khi `UPDATE ... WHERE next_retry_at=?`.
- **Constructor tiêm phụ thuộc Spring:** Nếu một `@Component` có thêm constructor package-private phục vụ unit test (như `ClamAvScanClient`), bắt buộc gắn `@Autowired` trên constructor chính để Spring Boot không tìm constructor rỗng lúc khởi động.
- **Đính kèm ẩn danh trên `system_error_reports`:** Cột `attachment_metadata.owner_account_id` có ràng buộc `NOT NULL` và khóa ngoại tới `accounts`, nên khách ẩn danh gửi báo cáo lỗi dạng JSON (không đính kèm tệp), còn người dùng đã đăng nhập có thể đính kèm tệp `ERROR_ATTACHMENT`.
- **Tái sử dụng lớp cache Docker:** Giữ `pom.xml` ổn định khi chỉ sửa mã nguồn Java/JS để bước `RUN mvn -B dependency:go-offline` trong `Dockerfile` dùng cache (build lại chỉ mất ~15 giây).

### 6.5. 18/12/2026 09:00 (UTC+7) — Bổ sung kịch bản kiểm thử tổng hợp (UI, 28 UC, NFR & Kiểm tải Kaggle + `k6`)

- **Tệp mới:** [`docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md).
- **Nội dung chính:**
  - **18 kịch bản kiểm thử Giao diện (`UI-01`–`UI-18`):** bám sát `app.js`, 21 `*Form.js`, 06 `*View.js`, đa vai trò, VI/EN, thu gọn sidebar, responsive 4 khung hình, đa trình duyệt, xem trước CV/chat, SSE real-time và thu hồi phiên.
  - **28 kịch bản kiểm thử Chức năng (`FT-01`–`FT-28`):** phủ đủ 100% 28 UC (`3.1`–`3.28`, gồm 19 UC lõi và 09 UC mở rộng `R-11`), gắn tài khoản mẫu, endpoint thực tế và mã kịch bản tự động `DS-01`–`DS-10`.
  - **15 kịch bản kiểm thử Phi chức năng (`NFR-01`–`NFR-15`):** ánh xạ đủ chỉ tiêu `Supplementary Specification v2.0` (tranh chấp suất cuối, `@Version` 409, idempotency, RPO/RTO, khóa 30p/5 lần sai, RBAC 7×5, ClamAV fail-closed, `[MASKED]` audit + trigger, Startup Recovery B3, SSE `< 1s`, cấu hình động, Docker `≤ 30p`).
  - **05 hồ sơ kiểm tải `k6` chạy trên Kaggle Notebook (`LT-01`–`LT-05`):** hướng dẫn Cloudflare Tunnel + 05 cell Kaggle chạy thẳng (`smoke`, `standard_150`, `peak_500`, `spike_500`, `upload_50mb` khớp `PUT /api/v1/profile` với multipart `data`/`file` và `topic_id`), tự xuất bảng SLA CSV và vẽ biểu đồ độ trễ P50/P95.
- **Ảnh hưởng & kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`; đã đối chiếu trực tiếp toàn bộ endpoint, tên khóa JSON (`topic_id`) và tên part multipart (`data`, `file`) với các `*ApiController.java` hiện hành và kiểm tra `0` liên kết cục bộ bị gãy.

### 6.6. 22/12/2026 12:04 (UTC+7) — Đồng bộ ghi vết và kiểm soát quyền hệ thống con với SSD bản chính thức

- **Phạm vi thay đổi (`nckh-demo`):**
  1. `persistence/AttachmentDB.java`: gắn `@Transactional(propagation = Propagation.REQUIRES_NEW)` cho `markUnavailable(String fileId)` để việc đánh dấu `UNAVAILABLE` khi mất tệp vật lý không bị hoàn tác khi ném lỗi `404` (khớp `Hình 2.4.2`).
  2. `subsystem/filesecurity/MalwareAlert.java` & `FileSecurityAndStorageSystem.java`: bổ sung `scannerUnavailable(...)` ghi `SCANNER_UNAVAILABLE` và cảnh báo Admin khi `ClamAV` lỗi `IOException` (fail-closed, khớp `Hình 2.4.1`); bổ sung gọi `IAuditLogSystem.record(...)` ghi `FILE_UPLOADED` sau khi lưu metadata thành công (`Hình 2.4.1`); bổ sung gọi `IAuditLogSystem.rejected(...)` ghi `FILE_MISSING_AFTER_RESTORE` khi phát hiện tệp vật lý bị mất trong `retrieveAttachment` (`Hình 2.4.2`).
  3. `persistence/AdminDB.java` & `subsystem/scheduler/ScheduledJobHandler.java`: cho `resetInterruptedJobs()` trả về tổng số bản ghi được đặt lại, bổ sung `countOverduePendingJobs(LocalDateTime now)`, và ghi nhật ký `SYSTEM_JOB_FALLBACK_RECOVERY` trong `executeFallbackRecovery()` khi `resetCount > 0 || overdueCount > 0` (khớp `Hình 2.5.6`).
  4. `persistence/AdminDB.java` & `subsystem/faculty/FacultySyncWorker.java`: cho `recoverFacultyTasks(LocalDateTime now)` trả về số tác vụ thu hồi và ghi nhật ký `SYSTEM_FACULTY_SYNC_RECOVERED` khi `recovered > 0` (khớp `Hình 2.2.4`).
  5. `subsystem/audit/AuditLogSystem.java`: bổ sung kiểm tra phòng thủ chiều sâu vai trò `ADMIN` trực tiếp trong `retrieveAuditLogs(AuditLogFilter)` dựa trên `SecurityContextHolder` / `PrincipalAccount`, ném `403 FORBIDDEN` nếu tài khoản đã xác thực không mang vai trò `ADMIN` (khớp `Hình 2.6.3`).
- **Ảnh hưởng vận hành & kiểm chứng:** Không thay đổi schema CSDL, cổng, cấu hình Docker hay chữ ký API REST công khai. Trên môi trường VM đám mây hiện tại, kho cục bộ `~/.m2` chưa có sẵn phụ thuộc Spring Boot và Maven Central trả mã `429 Too Many Requests` nên chưa chạy được `mvn test` tại chỗ; đã rà soát tĩnh toàn bộ import, kiểu dữ liệu, chữ ký constructor tiêm phụ thuộc Spring và đối chiếu không xung đột với 11 lớp test hiện hành (khuyến nghị chạy lại `mvn -B test` trên máy cục bộ/CI có cache Maven).


## 23/12/2026, 08:56 (UTC+7) — Xem trước tệp tải lên

- Giao diện thêm **Xem trước** cho tài liệu đề tài, báo cáo, bài nộp theo mục, minh chứng và tệp báo lỗi. Qua cùng API tải tệp, tham số tùy chọn `preview=true` trả nội dung sau khi kiểm tra quyền truy cập và trạng thái lưu trữ.
- Tệp chính gồm `HttpFiles.java`, các controller phục vụ tệp, `AttachmentDocumentPreview.java`, `SecurityConfig.java`, `ui.js`, các biểu mẫu có tệp, Dockerfile và hai README. PDF/ảnh hiển thị trực tiếp, DOCX/PPTX có bản đọc văn bản, ZIP/RAR có danh sách mục. Cần build lại image để cài công cụ đọc RAR.
- Kiểm chứng trên Windows bằng Maven: 41/41 ca đạt, gồm 7 ca mới trong `AttachmentPreviewTest`. Toàn bộ mô-đun JavaScript qua `node --check`. Chưa chạy E2E trên trình duyệt do Docker Engine chưa hoạt động.

## 23/12/2026 (UTC+7) — Lịch tháng bên cạnh các mốc

MonthCalendar.js, PeriodScheduleForm.js, ReportAssignmentForm.js, messages-en.js và app.css bổ sung lịch tháng VI/EN cho đợt NCKH, ca đăng ký và hạn báo cáo được giao. Lịch dùng ngày Việt Nam, phân màu mốc và chuyển tháng ngay trên trang. Thay đổi ở giao diện. Đã kiểm tra cú pháp bốn mô-đun, chuyển tháng và ngày nhuận bằng Node.

## 23/12/2026 (UTC+7) — Phân nhóm tính năng trong README

Hai README đưa lịch tháng và xem trước tệp vào nhóm tiện ích demo ngoài 28 ca sử dụng. Đã đối chiếu các tiêu đề liên kết và kiểm tra diff. Thay đổi chỉ ở tài liệu.

## 23/12/2026 20:38 (UTC+7) — Cấu hình môi trường cho Docker Compose

Thêm `nckh-demo/.env.example` để sao chép thành `.env` khi chạy demo. Mẫu giữ các cổng và profile mặc định, có chỗ điền mật khẩu MySQL và keystore TLS. Cập nhật `nckh-demo/.gitignore` để giữ cấu hình cục bộ ngoài Git. Đã kiểm tra quy tắc ignore và xác thực cấu hình Compose mặc định cùng cấu hình TLS bằng `config --quiet`.

## 23/12/2026 23:01 (UTC+7) — Chặn tệp quá cỡ ở `api.js` và tối ưu timeout/buffer `ClamAvScanClient` (nhánh `test/lam`)

- **Tác giả:** Nguyễn Tuấn Lâm (`24020196`).
- **Thay đổi & tệp chính:**
  - `nckh-demo/src/main/resources/static/js/api.js`: bổ sung `uploadLimitMb(path)` (`5 MB` cho `/profile`, `10 MB` cho `/error-reports` và `*/messages`, `50 MB` cho các luồng còn lại) kiểm tra `file.size` trước khi gửi `FormData` và bọc `fetch()` trong `try/catch` để không lọt `"Failed to fetch"`. Khắc phục triệt để lỗi `UI-15` khi tải tệp `52 MB`, `100 MB`... mà vẫn giữ nguyên `spring.servlet.multipart.max-file-size: 50MB` / `max-request-size: 51MB`.
  - `nckh-demo/src/main/resources/application.yml`: thêm `nckh.clamd-timeout-ms: ${CLAMD_TIMEOUT_MS:30000}`; giữ nguyên `max-file-size: 50MB` và `max-request-size: 51MB`.
  - `nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/ClamAvScanClient.java`: đọc `nckh.clamd-timeout-ms` thay cho hằng `8000` (giữ `connect` timeout `2500 ms` cho fail-closed `FI-04`); bọc `BufferedOutputStream`/`BufferedInputStream` và tăng buffer `zINSTREAM` từ `32 KB` lên `256 KB`.
  - Cập nhật báo cáo và dữ liệu đo thực tế trong `nckh-demo/evidence/member-lam/` (`UI-RESULTS.md`, `NFR-RESULTS.md`, `ui-raw.json`, `nfr-raw.json`, `screenshots/`, `k6/*`).
- **Ảnh hưởng vận hành:** Không đổi schema/migration Flyway, image Docker, cổng hay chữ ký API REST. Không sửa `ApiExceptionHandler.java`, `SecurityConfig.java`, `AuthApiController.java`, `app.js`, `messages-en.js`, `TESTING-PLAN.md` hay `baseline-logs/25-...`. Lỗi Console `401` khi chưa đăng nhập (`/api/v1/auth/me`) giữ nguyên ngoài phạm vi sửa.
- **Kiểm chứng:**
  - `node --check nckh-demo/src/main/resources/static/js/api.js`: đạt (`0` lỗi).
  - `mvn -B test` (container Maven 3.9.9 / JDK 21 cài `libarchive-tools`): **48/48 PASS** (`0` lỗi, `0` thất bại, `0` bỏ qua).
  - `check-ui-lam.py` (`nckh-qa-lam`, cổng `8184`, ClamAV thật): **`UI-07`, `UI-08`, `UI-15` đạt 100%** (CV `6 MB` và `52 MB` trên 03 form Báo cáo, Khiếu nại điểm, Tài liệu HD đều bị chặn ngay tại `api.js` với thông báo tiếng Việt `5 MB`/`50 MB`, `0` `ERR_CONNECTION_RESET`, `0` `"Failed to fetch"`, `0` ngoại lệ JS, `0` lỗi `500`).
  - `check-nfr-lam.py`: **`BG-04`, `FI-04`, `RCV-04` đạt 100%** (`FI-04` đúng `8` email cảnh báo Mailpit; `RCV-04` `RTO = 11,073 s`).
  - `check-load-lam.py` (`LT-05`, ClamAV thật): hết sạch lỗi `503 SCANNER_UNAVAILABLE` (`0,000%` lỗi ở cả 3 mức): `upload_50mb` CV `4,5 MB` (`267` lượt, `P95 = 1.507,5 ms`, exit `0`), `upload_10mb` (`5/5` `201`, Upload `P95 = 1.864,8 ms`, Download `P95 = 219,3 ms`, exit `0`), `upload_45mb` (`5/5` `201`, Upload TB `6.082,9 ms`, `P95 = 11.079,4 ms`, Download `P95 = 2.119,4 ms`, exit `99` — vượt ngưỡng `10 s` đúng `1,08 s` trên Docker cục bộ). Đỉnh CPU giảm mạnh (`backend` `938,69%` → `204,92%`, `mysql` `308,79%` → `125,55%`, `clamav` `285,20%` → `191,90%`).

## 23/12/2026 23:19 (UTC+7) — Tối ưu buffer `256 KB` ở `LocalFileStorageAdapter`, `LT-05` đạt `3/3` hồ sơ SLA (nhánh `test/lam`)

- **Tác giả:** Nguyễn Tuấn Lâm (`24020196`).
- **Thay đổi & tệp chính:**
  - `nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/LocalFileStorageAdapter.java`: bọc `BufferedOutputStream` (`256 KB`) và nâng mảng đệm đọc/băm `SHA-256` từ `32 KB` lên `256 KB` trong `writeTempWithDigest`. Giữ nguyên kích thước tệp kiểm thử `45 MB` và cấu hình `application.yml` (`50MB`).
  - Cập nhật báo cáo và dữ liệu đo mới trong `nckh-demo/evidence/member-lam/k6/` (`RESULTS.md`, `lt-05-raw.json`, `docker-stats.txt`, `upload_*_summary.json`, `upload_*_raw.csv.gz`).
- **Ảnh hưởng vận hành:** Không đổi schema/migration Flyway, image Docker, cổng hay chữ ký API REST.
- **Kiểm chứng:**
  - `mvn -B test` (container Maven 3.9.9 / JDK 21 cài `libarchive-tools`): **48/48 PASS** (`0` lỗi, `0` thất bại, `0` bỏ qua).
  - `check-load-lam.py --iters-45 10` (`nckh-qa-lam`, cổng `8184`, ClamAV thật): **Đạt `3/3` hồ sơ (`exit_code = 0`, `0,000%` lỗi, `100,00%` checks)**:
    - `upload_50mb` (CV `4,5 MB`, `10 VUs / 75s`): `301` lượt (`1.355 MB`), Upload TB `453,1 ms`, **P95 = `1.226,2 ms`**, Max `2.024,9 ms` (`exit_code = 0`).
    - `upload_10mb` (PDF `10 MB`, `5/5`): Upload TB `465,8 ms`, **P95 = `1.181,0 ms`**, Download **P95 = `136,9 ms`** (`exit_code = 0`).
    - `upload_45mb` (PDF `45 MB`, `10/10`): Upload TB `2.572,4 ms`, **P95 = `5.033,5 ms`**, Max `6.061,2 ms`, Download **P95 = `470,5 ms`** (`exit_code = 0`).
  - Đỉnh CPU: `backend` `204,18%`, `mysql` `119,71%`, `clamav` `135,97%`; `0` dòng `ERROR`, `0` lỗi `Hikari`; stack QA đã dọn sạch.

## 24/12/2026 02:15 (UTC+7) — Kết quả kiểm thử phần Vũ Việt Dũng (nhánh `test/dung`)

- **Thay đổi:** thêm `nckh-demo/evidence/member-dung/`, `scripts/check-nfr-dung.py`, `scripts/check-ui-dung.py` và lớp test `FacultyFaultInjectionTest.java`. Không sửa mã ứng dụng, cấu hình, image, cổng hay migration.
- **Bản được đo:** stack `nckh-qa-dung` chạy mã `0571df6`; JUnit chạy trên `b984fc9`.
- **Đạt:** `BG-03`, `RCV-03`, `UI-10`, `UI-13`, FI-01 nhánh timeout và `422`. `LT-03` `peak_500`: 338.747 yêu cầu, 0% lỗi, P95 372 ms, đo trong mạng Docker nội bộ, không qua Kaggle. `mvn -B test`: 56/56.
- **Sửa kịch bản `FI-01` trong `nckh-demo/TESTING-PLAN.md`:** bản cũ yêu cầu `503` chờ theo `Retry-After`, khác với thiết kế. Bản mới cho `503` lùi theo hàm mũ và thêm nhánh `429` chờ theo `Retry-After`. Đo lại: `503` gửi lại sau 2,06 s, `429` sau 3,05 s, cả bốn nhánh đạt.
- **Không đạt một phần:** `UI-11` chặn đúng khi thiếu lý do nhưng thông báo lỗi theo ngôn ngữ trình duyệt.

## 24/12/2026 02:36 (UTC+7) — Sửa câu chữ giao diện VI/EN (nhánh `fix/ui-copy-review`)

- Áp dụng 47 đề xuất trong `COPY-REVIEW.md` của Lực, Dũng, Lâm và Duy Anh vào `static/js/**`, `messages-en.js` và thông báo lỗi Java. Phần của Cường đã áp dụng từ trước.
- Khác đề xuất một chỗ: câu xác nhận duyệt đề tài nêu thêm lĩnh vực và mô tả, vì hệ thống khóa cả hai trường này.
- Sửa thêm các câu lộ từ nội bộ mà biên bản chưa nêu: "trường cốt lõi", "cửa sổ đăng ký", "tác vụ", `Idempotency-Key`, mô tả cấu hình đăng nhập.
- Bổ sung nhãn cho 30 loại thao tác trong Nhật ký kiểm toán, trước đây hiện mã thô. Bổ sung bản tiếng Anh cho tiêu đề thông báo và lỗi tải tệp.
- Sửa nút **Khóa** tài khoản hiện "Cohort" trong bản tiếng Anh.
- `scripts/check-ui-dung.py`: đổi tên nút theo câu mới. Không đổi API, CSDL hay tiêu đề thông báo.
- Kiểm chứng trên stack tạm (ClamAV giả lập): `mvn -B test` 56/56, `check-demo.py` 20/20, `node --check` 40/40. Đã mở các trang của 5 vai trò bằng cả hai ngôn ngữ trên Chrome, không có lỗi JavaScript hay 5xx.

## 24/12/2026 03:15 (UTC+7) — Dọn mã nguồn và xóa kịch bản bảo vệ (nhánh `chore/don-ma-nguon`)

- **Xóa mã thừa:** `ResearchPeriod.resolveStatusAt`, `topicLink` trong `ui.js`, một import thừa trong `NotificationView.js`, hai nhóm CSS (`.editor-list`, `.nobreak`), 9 khóa dịch không còn dùng, biến và import thừa trong `check-nfr-lam.py`.
- **Định dạng:** chạy `spotless:apply` cho Java, `prettier` cho JS, CSS, HTML. Thêm `.gitattributes` để mã nguồn luôn dùng LF; trước đây `spotless:check` báo lỗi trên Windows vì CRLF.
- **Giữ lại:** các lớp và phương thức miền chỉ có kiểm thử gọi tới, như `OutboxEvent` hay `ResearchTopic.incrementApprovedStudents`, vì chúng có trong Thiết kế lớp.
- **Tài liệu:** xóa `docs/KICH-BAN-BAO-VE-KIEN-TRUC-15-PHUT.md` và liên kết tới tệp này. Kịch bản mới sẽ viết sau.
- **Bằng chứng kiểm thử:** 176 tệp trong `nckh-demo/evidence/` không đổi. `.gitignore` nay cho phép tệp `.log` trong thư mục này. Bốn tệp `.log` k6 mà biên bản của Duy Anh dẫn tới chưa có trên Git, cần bổ sung.
- **Tương thích:** không đổi API, CSDL, cấu hình, image hay cổng.
- **Kiểm chứng:** JUnit 56/56, `check-demo.py` 20/20 (ClamAV giả lập), `node --check` 40/40, `spotless:check` đạt. Đã mở các trang của 5 vai trò bằng VI và EN trên Chrome, không có lỗi JavaScript hay 5xx.
