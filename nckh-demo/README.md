# Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (`nckh-demo`)

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.13-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6.3-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-10-CC0200?style=flat-square&logo=flyway&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker%20Compose-v2-2496ED?style=flat-square&logo=docker&logoColor=white)
![ClamAV](https://img.shields.io/badge/ClamAV-clamd-333333?style=flat-square)
![Frontend](https://img.shields.io/badge/HTML5%20%7C%20CSS3%20%7C%20Vanilla%20JS-SSE-F7DF1E?style=flat-square&logo=javascript&logoColor=black)
![k6](https://img.shields.io/badge/k6-Load%20Test-7D64FF?style=flat-square&logo=k6&logoColor=white)

Ứng dụng cài đặt thử nghiệm cho **Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học** cấp Khoa tại Trường Đại học Công nghệ, ĐHQGHN (Nhóm 1, môn Phân tích và Thiết kế Hướng đối tượng).

> **Tài liệu liên quan:**
> - **Kế hoạch kiểm thử chi tiết (chức năng, phi chức năng, đồng thời, bảo mật, chịu tải):** xem tại **[`TESTING-PLAN.md`](TESTING-PLAN.md)**.
> - **Báo cáo 28 ca sử dụng, có ảnh giao diện:** xem tại [`../docs/bao-cao-ca-su-dung/`](../docs/bao-cao-ca-su-dung/README.md).
> - **Báo cáo phi chức năng:** xem tại [`../docs/BAO-CAO-PHI-CHUC-NANG.md`](../docs/BAO-CAO-PHI-CHUC-NANG.md).
> - **Báo cáo kiểm thử:** xem tại [`../docs/BAO-CAO-KIEM-THU.md`](../docs/BAO-CAO-KIEM-THU.md).
> - **Bảng đối chiếu API thiết kế và API cài đặt:** xem tại [`../docs/anh-xa-api-thiet-ke-va-demo.md`](../docs/anh-xa-api-thiet-ke-va-demo.md).
> - **Nhật ký thay đổi và truy vết thiết kế:** xem tại [`../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md`](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md).

---

## 1. Cấu trúc cài đặt và tổ chức mã nguồn

Toàn bộ mã nguồn ứng dụng gồm **163 tệp Java** (`src/main/java`), **40 mô-đun JavaScript ES6** (`src/main/resources/static/js`), **15 tệp migration Flyway** (`V1`-`V15`), **16 lớp kiểm thử JUnit 5 (56 ca)**, **các kịch bản kiểm thử tích hợp và chịu tải** trong [`scripts/`](scripts/) và **03 bộ biên bản bằng chứng** (`evidence/`).

```text
nckh-demo/
├── Dockerfile                      # Multi-stage build: maven:3.9-temurin-21 -> temurin:21-jre (non-root user nckh)
├── pom.xml                         # Spring Boot 3.3.13, Java 21, Security, Data JPA, Mail, Actuator, Flyway, MySQL
├── docker-compose.yml              # Stack đầy đủ: backend, mysql:8.0, clamav, mailpit, external-mock
├── compose.tls.yml                 # Ghi đè bật HTTPS / TLS 1.3 (PKCS#12) và cookie Secure
├── compose.mock-clamav.yml         # Ghi đè chạy profile demo-mock-clamav cho máy ít RAM
├── TESTING-PLAN.md                 # Kế hoạch và kết quả kiểm thử chi tiết (05 cấp độ)
├── evidence/                       # Biên bản và ảnh bằng chứng kiểm thử (level2 đến level4 và member-* của từng thành viên)
├── mock-server/                    # Image WireMock 3.13.2 mô phỏng UniversityAPI (8091) và FacultyAPI (8092)
├── scripts/
│   ├── check-demo.py               # Bộ kiểm thử E2E tự động (20 nhóm DS-01..DS-10 + mở rộng + B3)
│   ├── check-level3.py             # Bộ kiểm thử đồng thời, giao dịch và phục hồi/sao lưu (CONC-01..03, REC-01..02)
│   ├── check-level4.py             # Bộ kiểm thử bảo mật, RBAC, ClamAV fail-closed và TLS 1.3 (SEC-01..05)
│   └── load-test.js                # Kịch bản đo tải Grafana k6 (100-150 CCU SLA và stress test)
└── src/
    ├── main/
    │   ├── java/vn/edu/vnu/uet/nckh/
    │   │   ├── NckhApplication.java        # Điểm khởi chạy ứng dụng Spring Boot (@EnableScheduling)
    │   │   ├── api/
    │   │   │   ├── advice/                 # ApiExceptionHandler (chuẩn hóa lỗi HTTP & ghi audit từ chối)
    │   │   │   ├── controller/             # 15 *ApiController + HttpFiles (11 lõi + 4 mở rộng)
    │   │   │   └── dto/                    # 28 DTO biên (Java record cách ly thực thể miền)
    │   │   ├── config/                     # ClockConfig (đồng hồ máy chủ Asia/Ho_Chi_Minh)
    │   │   ├── domain/
    │   │   │   ├── enums/                  # 20 kiểu liệt kê khớp 100% Thiết kế lớp
    │   │   │   └── model/                  # 26 thực thể (21 miền + 5 kỹ thuật) + lớp kiểm tra Rules
    │   │   ├── persistence/
    │   │   │   ├── *DB.java & SqlStore.java # 06 lớp *DB + SqlStore (JdbcTemplate khóa SELECT FOR UPDATE)
    │   │   │   └── repo/                   # EvaluationRecordRepository (Spring Data JPA + @Version)
    │   │   ├── security/                   # 07 lớp: SecurityConfig, OpaqueSessionAuthFilter, SessionTokenStore,
    │   │   │                               # LoginAttemptTracker, LoginAttemptPersistenceHelper, PrincipalAccount, SecurityIntrusionRecorder
    │   │   ├── service/                    # 15 lớp điều phối nghiệp vụ (11 lõi + 4 mở rộng) + WorkingDayCalendar + TopicEligibility
    │   │   └── subsystem/
    │   │       ├── interfaces/             # 06 giao diện I*System + 04 kiểu trao đổi công khai
    │   │       ├── university/             # 03 lớp (IUniversityDBSystem, đóng gói package-private)
    │   │       ├── faculty/                # 05 lớp (IFacultyManagementSystem, đóng gói package-private)
    │   │       ├── notification/           # 05 lớp (INotificationSystem, SSE + Mail + Outbox)
    │   │       ├── filesecurity/           # 07 lớp (IFileSecurityAndStorageSystem, ClamAV + SHA-256 + đối soát)
    │   │       ├── scheduler/              # 03 lớp (IBackgroundJobSchedulerSystem, JobPollingScheduler + Handler)
    │   │       └── audit/                  # 04 lớp (IAuditLogSystem, Sanitizer + ScoreMaskingFilter + Alert)
    │   └── resources/
    │       ├── application.yml             # Cấu hình HikariCP (pool=30, REPEATABLE_READ), multipart 50MB, Flyway
    │       ├── db/migration/               # 15 tệp Flyway V1..V15 (27 bảng lõi + 03 bảng mở rộng demo = 30 bảng)
    │       └── static/
    │           ├── index.html, css/app.css, images/uet.webp
    │           └── js/
    │               ├── forms/              # 21 biểu mẫu (19 biểu mẫu UC lõi + 02 mở rộng)
    │               ├── views/              # 07 màn hình (Home, Guest, Notification, Result, Report, Workspace, Chat)
    │               ├── components/         # 05 thành phần giao diện dùng lại
    │               └── *.js                # 07 mô-đun lõi (app, api, ui, i18n, messages-en, research, oversight)
    └── test/java/vn/edu/vnu/uet/nckh/      # 16 lớp kiểm thử JUnit 5 / Mockito (56 ca)
```

---

## 2. Môi trường thực thi và hướng dẫn triển khai

### 2.1. Ngăn xếp công nghệ và phiên bản

| Tầng / Thành phần | Công nghệ & Phiên bản | Cấu hình trọng yếu |
| :--- | :--- | :--- |
| **Runtime & Build** | Eclipse Temurin Java 21, Maven 3.9 | Đóng gói `nckh-demo-1.0.0.jar`, chạy non-root user `nckh` trong container |
| **Backend Web & Security** | Spring Boot `3.3.13`, Spring Security `6.3` | REST API `/api/v1/**`, phiên mờ (opaque session SHA-256), CSRF cookie `XSRF-TOKEN`, SSE, `/actuator/health` |
| **Cơ sở dữ liệu** | MySQL `8.0` (InnoDB, `utf8mb4_unicode_ci`) | `REPEATABLE READ`, `innodb_flush_log_at_trx_commit=1`, `sync_binlog=1`, múi giờ `+07:00`, HikariCP pool `30` |
| **Quản lý lược đồ** | Flyway `10` (`flyway-mysql`) | Tự động áp dụng `V1`-`V15` (30 bảng, 02 trigger chống sửa/xóa `audit_logs`, 03 cột sinh `UNIQUE`) |
| **Quét mã độc & Lưu trữ** | ClamAV (`clamav/clamav:stable`, cổng `3310`) + Volume cục bộ | Quét đồng bộ `zINSTREAM` fail-closed, kiểm tra magic bytes, tính `SHA-256`, giới hạn `50 MB` (`5 MB` cho CV) |
| **Dịch vụ ngoài giả lập** | Mailpit `v1.27` (SMTP `1025`, Web `8025`), WireMock `3.13.2` | Giả lập `UniversityAPI` (`8091`), `FacultyAPI` (`8092`) và máy chủ SMTP kiểm thử |
| **Giao diện Web** | HTML5, CSS3, Vanilla JS (ES Modules), Fetch API, `EventSource` | SPA phân vai trò, hỗ trợ song ngữ Tiếng Việt / English, cập nhật thông báo thời gian thực qua SSE |

### 2.2. Các dịch vụ Docker Compose và cổng mặc định

Yêu cầu máy cài **Docker Engine / Docker Desktop** và **Docker Compose v2**. Chạy từ thư mục `BTL_ooad_group1/nckh-demo`:

```bash
docker compose up -d --build
docker compose ps
```

| Dịch vụ Compose | Image / Build | Cổng cục bộ (mặc định) | Vai trò và kiểm tra sẵn sàng |
| :--- | :--- | :--- | :--- |
| `backend` | Build từ `./Dockerfile` | `127.0.0.1:8080` (`NCKH_PORT`) | Web UI, REST API `/api/v1/**`, SSE và `/actuator/health` (`{"status":"UP"}`) |
| `mysql` | `mysql:8.0` | Nội bộ `3306` | CSDL `nckh_db`, healthcheck `SELECT 1`, lưu bền vững qua volume `mysql-data` |
| `clamav` | `clamav/clamav:stable` | Nội bộ `3310` | Dịch vụ quét mã độc thật `clamd`, lưu định nghĩa virus qua volume `clamav-data` |
| `mailpit` | `axllent/mailpit:v1.27` | `127.0.0.1:8025` (`NCKH_MAILPIT_PORT`) | Giao diện xem toàn bộ email gửi đi qua SMTP cổng `1025` |
| `external-mock` | Build từ `./mock-server` | `127.0.0.1:8091`, `127.0.0.1:8092` | WireMock mô phỏng API học vụ Nhà trường (`8091`) và API đồng bộ Khoa (`8092`) |

### 2.3. Tùy chọn vận hành (TLS 1.3, Mock ClamAV và quản lý vòng đời)

- **Chế độ bật HTTPS (TLS 1.3) và cookie `Secure`:** đặt keystore PKCS#12 tại `tls/server.p12` và truyền mật khẩu qua `NCKH_TLS_PASSWORD`:
  ```bash
  NCKH_TLS_PASSWORD="<keystore-password>" docker compose -f docker-compose.yml -f compose.tls.yml up -d --build
  ```
- **Chế độ tiết kiệm RAM (không chạy container ClamAV thật):** bật profile `demo-mock-clamav` (nhận diện mẫu `EICAR` chuẩn theo `SHA-256`):
  ```bash
  docker compose -f docker-compose.yml -f compose.mock-clamav.yml up -d --build
  ```
- **Vận hành thường nhật:**
  ```bash
  docker compose logs -f --tail 80 backend   # Theo dõi log khởi động và Flyway
  docker compose stop && docker compose up -d # Dừng/bật giữ nguyên dữ liệu DB và tệp
  docker compose down -v                     # Xóa sạch volume để khởi tạo lại dữ liệu mẫu từ đầu
  ```

### 2.4. Lược đồ Migration Flyway (`V1` đến `V15`)

| Nhóm phạm vi | Migration | Nội dung thay đổi lược đồ / dữ liệu |
| :--- | :--- | :--- |
| **Lõi thiết kế (19 UC)** | `V1`, `V3` | `V1`: Khởi tạo **27 bảng chuẩn** InnoDB, 42 khóa ngoại, 09 ràng buộc `CHECK`, 02 cột sinh `UNIQUE` (`active_student_period`, `open_topic_guard`), 02 trigger chống `UPDATE`/`DELETE` trên `audit_logs`. `V3`: Bổ sung `council_assignments.appeal_id`, `round_scope`, `progress_reports.version_no` và khóa duy nhất tương ứng (vẫn giữ đúng 27 bảng lõi). |
| **Cấu hình & dữ liệu mẫu** | `V2`, `V5`, `V6`, `V7`, `V10`, `V11` | Nạp 11 tài khoản demo (`24020052`, `24020196`, `24020214`, `24020097`, `24020025`, `gv01`, `gv02`, `hd01`-`hd03`, `dean01`, `admin01`-`admin02`), 09 đề tài mẫu, 05 đợt NCKH theo mốc giờ UTC+7, tham số khóa đăng nhập động (`V5`) và đồng bộ danh tính bản chụp (`V11`). |
| **Mở rộng UX / Demo** | `V4`, `V8`, `V9`, `V12`, `V13`, `V14`, `V15` | `V4`: cấu hình đợt hiện hành và thông báo gắn đề tài; `V8`-`V9`: thêm bảng `research_topic_messages` (`+1` bảng) và đính kèm/thông báo hội thoại; `V12`: khung giờ rảnh giảng viên theo ngày; `V13`: tiêu chí ngoại lệ GPA/năm học và liên kết điều hướng thông báo; `V14`: tối ưu hủy đơn chờ đa đợt; `V15`: thêm `report_assignments` và `report_assignment_submissions` (`+2` bảng) nâng tổng số lên **30 bảng**. |

---

## 3. Ánh xạ từ Thiết kế sang Cài đặt

### 3.1. Ánh xạ tầng kiến trúc, lớp thiết kế và 06 hệ thống con

| Phần tử trong Bộ tài liệu Thiết kế chi tiết | Hiện thực trong mã nguồn `nckh-demo` | Ghi chú kỹ thuật & phạm vi |
| :--- | :--- | :--- |
| **Presentation (`19 *Form` lõi + `02` mở rộng)** | `src/main/resources/static/js/forms/` (`21` tệp) + `views/` (`07` tệp) + `components/` (`04` tệp) | Giao diện SPA gọi `/api/v1/**`, mở luồng `EventSource` SSE tại `/api/v1/notifications/stream`. |
| **Application::Web API (`11` Controller lõi)** | `api/controller/` (`11` Controller lõi + `04` Controller mở rộng + `HttpFiles`) và `api/dto/` (`28` DTO) | Tách hoàn toàn thực thể miền khỏi JSON trả ra; `05` Controller đổi tên phương thức handler gọn hơn so với biểu đồ tuần tự (chi tiết tại [`docs/anh-xa-api-thiet-ke-va-demo.md`](../docs/anh-xa-api-thiet-ke-va-demo.md)). |
| **Application (`11` Service Manager lõi)** | `service/` (`11` Manager lõi khớp **33/33** tên phương thức với Thiết kế lớp + `04` Manager mở rộng + `WorkingDayCalendar` + `TopicEligibility`) | Quản lý ranh giới giao dịch `@Transactional`, kiểm tra quyền mức đối tượng và điều phối `*DB` cùng `06` `I*System`. |
| **Business Services::Domain (`06` gói miền, `26` thực thể, `20` Enum)** | `domain/model/` (`26` thực thể + `Rules`) và `domain/enums/` (`20/20` Enum khớp 100%) | Phẳng hóa cây gói vật lý thành `model` và `enums` nhưng giữ nguyên quy tắc không tham chiếu đối tượng chéo miền (chỉ liên kết qua `String ID`). |
| **Business Services::Persistence (`06 *DB`)** | `persistence/` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`, `SqlStore`) + `persistence/repo/EvaluationRecordRepository` | Dùng `SqlStore` (`JdbcTemplate` + `SELECT FOR UPDATE`) cho 25/26 thực thể `record` và Spring Data JPA `@Version` trên `EvaluationRecord` để phát hiện xung đột ghi đè (`409 Conflict`). |
| **ExternalSystemInterfaces & `06 <<subsystem>>`** | `subsystem/interfaces/` (`06` giao diện `I*System`) và `06` gói riêng: `university/`, `faculty/`, `notification/`, `filesecurity/`, `scheduler/`, `audit/` | Giữ đúng đóng gói `package-private` của Java: các lớp nội bộ ẩn hoàn toàn khỏi `service/`, mọi lời gọi đi qua `I*System` và worker nền không gọi ngược lên `service/`. |
| **Middleware::Security Framework (`04` lớp)** | `security/`: `SecurityConfig` + `OpaqueSessionAuthFilter` (vai trò `SecurityFilterChain`), `PasswordEncoder` BCrypt (`AuthenticationProvider`), `SessionTokenStore` (khớp 4/4 hàm), `LoginAttemptTracker` + `LoginAttemptPersistenceHelper` (`REQUIRES_NEW`) | Bảo đảm ranh giới proxy Spring cho giao dịch độc lập `REQUIRES_NEW` khi đếm đăng nhập sai và ghi nhật ký từ chối (`SecurityIntrusionRecorder`). |

### 3.2. Phân biệt phạm vi: 19 Ca sử dụng cốt lõi và Trọn bộ 28 Ca sử dụng

Bộ tài liệu Thiết kế chi tiết (Thiết kế ca sử dụng, Thiết kế hệ thống con, Thiết kế lớp, Thiết kế CSDL 27 bảng) đặc tả sâu **19 ca sử dụng cốt lõi** (`2.1`-`2.19`). Mã nguồn `nckh-demo` cài đặt đầy đủ **19 ca sử dụng cốt lõi** này đồng thời bổ sung **09 ca sử dụng còn lại** từ Mô hình ca sử dụng để khép kín **trọn bộ 28 ca sử dụng (`3.1`-`3.28`)**, cùng một số tiện ích trải nghiệm người dùng riêng cho bản trình diễn.

| Vai trò | Tài khoản mẫu (MK: `Demo@123456`) | **Nhóm 1: 19 UC cốt lõi** *(đã thiết kế chi tiết — 11 Controller, 11 Manager, 27 bảng)* | **Nhóm 2: 09 UC bổ sung** *(hoàn thiện trọn bộ 28 UC — thêm 03 cặp Controller/Manager)* |
| :--- | :--- | :--- | :--- |
| **Mọi người dùng / Khách** | Tất cả / Khách | `2.1` (`3.1` Đăng nhập), `2.2` (`3.2` Tra cứu & lọc đề tài) | `3.3` Xem thông báo thời gian thực (`NotificationApiController`), `3.4` Báo cáo lỗi hệ thống kể cả khi chưa đăng nhập (`SystemErrorReportApiController`) |
| **Sinh viên** | `24020052`, `24020196`, `24020214`, `24020097`, `24020025` | `2.3` (`3.5` Hồ sơ & đồng bộ học vụ), `2.4` (`3.6` Đăng ký đề tài), `2.5` (`3.7` Nộp báo cáo), `2.16` (`3.8` Đặt lịch hẹn), `2.6` (`3.10` Khiếu nại điểm) | `3.9` Xem kết quả đánh giá (điểm quá trình, điểm nghiệm thu sau ngày công bố, trạng thái phúc khảo) |
| **Giảng viên** | `gv01`, `gv02` | `2.7` (`3.11` Đề xuất đề tài), `2.8` (`3.12` Phê duyệt SV), `2.17` (`3.13` Quản lý đề tài HD), `2.9` (`3.15` Theo dõi báo cáo), `2.18` (`3.17` Quản lý lịch hẹn) | `3.14` Quản lý danh sách SV tham gia (xem hồ sơ & hủy phân công khi chưa có báo cáo/điểm), `3.16` Gửi thông báo cho nhóm SV hướng dẫn |
| **Hội đồng khoa** | `hd01`, `hd02`, `hd03` | `2.10` (`3.18` Phê duyệt đề tài), `2.11` (`3.19` Đánh giá nghiệm thu), `2.12` (`3.20` Phúc khảo điểm) | *(Đã đủ trong 19 UC cốt lõi)* |
| **Trưởng khoa** | `dean01` | `2.13` (`3.21` Lên lịch trình đợt), `2.14` (`3.22` Phân công hội đồng) | `3.23` Tạo báo cáo tổng kết đợt NCKH (thống kê, xuất CSV/JSON, chốt `SUMMARIZED`) |
| **Quản trị viên** | `admin01`, `admin02` | `2.19` (`3.24` Quản lý tài khoản & Khóa/Mở TK), `2.15` (`3.28` Quản lý ca đăng ký & Đồng bộ Khoa) | `3.25` Quản lý danh sách đề tài & chỉ tiêu trong ca, `3.26` Quản lý thông báo theo nhóm & thu hồi, `3.27` Phản hồi báo cáo lỗi + cấu hình động `SystemConfigApiController` |

### Tính năng bổ sung của demo

**Nhóm 3** gồm các tiện ích riêng của bản trình diễn, ngoài 28 ca sử dụng ở hai nhóm trên.

- **Lịch tháng.** Trên trang Lịch NCKH, lịch nằm cạnh bảng mốc và cho phép chuyển tháng. Viền xanh đánh dấu hôm nay theo giờ Việt Nam. Chấm xanh lá đánh dấu ngày mở, chấm cam đánh dấu ngày đóng hoặc đến hạn, chấm tím đánh dấu các mốc khác như nghiệm thu và công bố điểm. Tên từng mốc xuất hiện dưới lịch, kể cả khi nhiều mốc cùng ngày. Trong mục Báo cáo được giao, lịch hiển thị hạn nộp của từng bài.
- **Xem trước tệp tải lên.** Người có quyền truy cập có thể mở bản xem ngay trên trình duyệt. [Định dạng và cách xem trước](#xem-trước-tệp-tải-lên)
- **Tiện ích khác.** Trang chào khách, không gian nhóm và hội thoại đề tài, lịch rảnh theo khung giờ, tiêu chí ngoại lệ GPA/năm học, giao mục báo cáo riêng theo đề tài và giao diện song ngữ VI/EN.

---

### Xem trước tệp tải lên

Chọn **Xem trước** cạnh tệp trong danh sách tài liệu đề tài, báo cáo tiến độ/tổng kết, bài nộp theo mục, minh chứng phúc khảo hoặc tệp đính kèm báo lỗi. Bản xem mở ở thẻ mới để bạn có thể quay lại biểu mẫu đang làm. CV và tệp trong hội thoại mở ngay tại màn hình hiện tại. Quyền xem trước giống quyền tải tệp, kể cả với tệp đã nộp trước khi cập nhật.

| Định dạng được phép tại từng màn hình | Nội dung xem trước |
| --- | --- |
| PDF, PNG, JPG/JPEG | Trang PDF hoặc ảnh gốc |
| DOCX, PPTX | Văn bản trong tài liệu Word hoặc văn bản theo từng slide PowerPoint |
| ZIP, RAR | Danh sách tên tệp bên trong, tối đa 200 mục |

Bản xem văn bản dài có thể được rút gọn. Với tệp nén bị hỏng hoặc có danh sách tên tệp được mã hóa, hệ thống có thể không đọc được danh sách. Chọn liên kết tải bên cạnh để lấy bản gốc.

Image ứng dụng có sẵn `bsdtar` để đọc danh sách RAR. Sau khi cập nhật mã nguồn, chạy `docker compose up -d --build`. Nếu chạy Java trực tiếp, Linux cần `bsdtar` (gói `libarchive-tools` trên Ubuntu), Windows dùng `tar.exe` của hệ thống.

## 4. Kiểm thử hệ thống và bằng chứng đã thực thi

Toàn bộ chiến lược, ma trận kịch bản kiểm thử chức năng (19/28 UC), kiểm thử phi chức năng (đồng thời, phục hồi, bảo mật, TLS 1.3), kiểm thử chịu tải Grafana `k6` cùng biên bản thực chạy được quản lý đầy đủ tại **[`TESTING-PLAN.md`](TESTING-PLAN.md)**.

Tóm tắt các đợt kiểm thử đã thực hiện:
- **Cấp độ 1 (Đơn vị & tĩnh, 24/12/2026, `4945246`):** JUnit 5 đạt `56/56` ca trên 16 lớp; `node --check` đạt `40/40` tệp JavaScript.
- **Cấp độ 2 (E2E & giao diện, commit `0325ff8` và `e238158`):** `20/20` nhóm kịch bản `scripts/check-demo.py` đạt mã thoát `0` trên stack QA sạch với ClamAV thật (SSE `0,364s` trên `e238158`, `0,331s` trên `0325ff8`); kiểm thử trình duyệt Chrome (Playwright) đạt trên 05 tài khoản vai trò ở desktop `1440×900` và mobile `390×844` ([`evidence/level2-0325ff8/RESULTS.md`](evidence/level2-0325ff8/RESULTS.md)). Chạy lại ngày 24/12/2026 trên `4945246` với ClamAV giả lập: `20/20`, SSE `0,382s`.
- **Cấp độ 3 (Đồng thời & phục hồi, commit `e238158`):** `5/5` ca PASS (`CONC-01`–`CONC-03`, `REC-01` `12,25s`, `REC-02` RTO `7,33s`) qua `scripts/check-level3.py` ([`evidence/level3-e238158/RESULTS.md`](evidence/level3-e238158/RESULTS.md)).
- **Cấp độ 4 (Bảo mật & TLS 1.3, commit `e238158`):** `5/5` ca PASS (`SEC-01`–`SEC-05`, đàm phán `TLSv1.3`, ClamAV fail-closed `503`, trigger `audit_logs` `SQLSTATE 45000`) qua `scripts/check-level4.py` ([`evidence/level4-e238158/RESULTS.md`](evidence/level4-e238158/RESULTS.md)).
- **Cấp độ 5 (Đo tải `k6`):** Kịch bản tải chuẩn `150 VUs` (`scripts/load-test.js`, mốc `06/12/2026`) đạt `395,3 req/s`, `p(95) = 290,69 ms`, `p(99) = 383,86 ms`, `0,00%` lỗi; tải đỉnh `500 VUs` (`LT-03`) đạt `0%` lỗi, `p(95) = 372 ms` nội mạng; tệp PDF 45 MB tải lên với `p(95)` 5,03 s và 8,41 s ở hai lượt đo.
- **Giao diện, tiến trình nền, tiêm lỗi:** `UI` đạt trọn vẹn 10/18 ca, `BG`/`FI`/`RCV` đạt 12/15 ca. Lỗi còn mở nằm trong [Báo cáo kiểm thử, Mục 7](../docs/BAO-CAO-KIEM-THU.md#7-lỗi-còn-mở).

Lệnh chạy nhanh kiểm thử tĩnh và đơn vị tại thư mục `nckh-demo`:

```bash
mvn -B test
find src/main/resources/static/js -name '*.js' -exec node --check {} +
```
