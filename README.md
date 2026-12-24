# Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học - Nhóm 1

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

## Chạy nhanh

Cần cài sẵn Git và [Docker Desktop](https://www.docker.com/products/docker-desktop/) (hoặc Docker Engine kèm Compose v2). Không cần cài Java, Maven hay MySQL.

**Cấu hình máy:** Docker cần tối thiểu 2 CPU và 4 GB RAM, nên có 4 CPU và 6 GB RAM, trống khoảng 10 GB ổ đĩa. Máy 8 GB RAM nên dùng lệnh bỏ qua ClamAV thật ở bảng cuối mục này. Số đo thực tế nằm ở [Mục 2.5](#25-tài-nguyên-sử-dụng-và-cấu-hình-máy).

Mở Docker Desktop rồi chạy:

```bash
git clone https://github.com/cuongpluss11/BTL_ooad_group1.git
cd BTL_ooad_group1
docker compose up -d --build
```

Lần đầu phải tải image và dữ liệu quét virus nên lâu hơn các lần sau. Khi `docker compose logs -f backend` hiện dòng `Started NckhApplication` thì mở các link dưới đây.

| Mở gì | Link | Ghi chú |
| :--- | :--- | :--- |
| **Trang web hệ thống** | **<http://localhost:8080>** | Đăng nhập bằng tài khoản mẫu bên dưới |
| Tra cứu đề tài | <http://localhost:8080/#topics> | Khách xem được, không cần đăng nhập |
| Lịch NCKH | <http://localhost:8080/#periods> | Khách xem được, không cần đăng nhập |
| Hộp thư thử (Mailpit) | <http://localhost:8025> | Xem các email hệ thống đã gửi |
| Trạng thái ứng dụng | <http://localhost:8080/actuator/health> | Trả về `{"status":"UP"}` khi sẵn sàng |
| API Nhà trường giả lập | <http://localhost:8091/university/students/24020052/academic> | Dữ liệu học vụ mẫu của một sinh viên |
| API Khoa giả lập | <http://localhost:8092/__admin/requests> | Các yêu cầu đồng bộ mà hệ thống đã gửi sang Khoa |

Mọi tài khoản mẫu dùng chung mật khẩu `Demo@123456`:

| Vai trò | Tài khoản |
| :--- | :--- |
| Sinh viên | `24020052`, `24020196`, `24020214`, `24020097`, `24020025` |
| Giảng viên kiêm thành viên hội đồng | `gv01`, `gv02` |
| Hội đồng khoa | `hd01`, `hd02`, `hd03` |
| Trưởng khoa | `dean01` |
| Quản trị viên | `admin01`, `admin02` |

| Khi cần | Lệnh hoặc cách làm |
| :--- | :--- |
| Máy ít RAM, bỏ qua ClamAV thật (cần Compose 2.24.4 trở lên) | `docker compose -f docker-compose.yml -f compose.mock-clamav.yml up -d --build` |
| Xem dịch vụ nào đang chạy | `docker compose ps` |
| Dừng, giữ nguyên dữ liệu | `docker compose stop` |
| Bật lại | `docker compose up -d` |
| Xóa toàn bộ dữ liệu, về lại dữ liệu mẫu | `docker compose down -v` rồi `docker compose up -d` |
| Cổng 8080 đã có ứng dụng khác dùng | Tạo tệp `.env` ở thư mục gốc, ghi `NCKH_PORT=8081`, chạy lại rồi mở <http://localhost:8081> |

## Thành viên nhóm

| STT | Họ và tên | MSSV |
| :---: | :--- | :---: |
| 1 | Nguyễn Mạnh Cường | `24020052` |
| 2 | Tạ Duy Anh | `24020025` |
| 3 | Vũ Việt Dũng | `24020097` |
| 4 | Nguyễn Tuấn Lâm | `24020196` |
| 5 | Hoàng Xuân Lực | `24020214` |

> **Tài liệu liên quan:**
> - **Báo cáo cài đặt thử nghiệm hệ thống (báo cáo demo):** xem trên [Google Docs](https://docs.google.com/document/d/1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I/edit). README này dùng cùng số liệu với báo cáo.
> - **Kế hoạch kiểm thử chi tiết (chức năng, phi chức năng, đồng thời, bảo mật, chịu tải):** xem tại **[`ke-hoach-kiem-thu.md`](docs/kiem-thu/ke-hoach-kiem-thu.md)**.
> - **Báo cáo 28 ca sử dụng, có ảnh giao diện:** xem tại [`docs/ca-su-dung/`](docs/ca-su-dung/README.md).
> - **Báo cáo phi chức năng:** xem tại [`docs/kiem-thu/bao-cao-phi-chuc-nang.md`](docs/kiem-thu/bao-cao-phi-chuc-nang.md).
> - **Báo cáo kiểm thử:** xem tại [`docs/kiem-thu/bao-cao-kiem-thu.md`](docs/kiem-thu/bao-cao-kiem-thu.md).
> - **Hướng dẫn chạy lại kiểm tải k6:** xem tại [`docs/kiem-thu/huong-dan-kiem-tai-k6.md`](docs/kiem-thu/huong-dan-kiem-tai-k6.md).
> - **Bảng đối chiếu API thiết kế và API cài đặt:** xem tại [`docs/thiet-ke/anh-xa-api.md`](docs/thiet-ke/anh-xa-api.md).
> - **Bảng ánh xạ tên thao tác giữa thiết kế và mã nguồn:** xem tại [`docs/thiet-ke/anh-xa-ten-thao-tac.md`](docs/thiet-ke/anh-xa-ten-thao-tac.md).

---

## 1. Cấu trúc cài đặt và tổ chức mã nguồn

Toàn bộ mã nguồn ứng dụng gồm **163 tệp Java** (`src/main/java`), **40 mô-đun JavaScript ES6** (`src/main/resources/static/js`), **15 tệp migration Flyway** (`V1`-`V15`), **16 lớp kiểm thử JUnit 5 (56 ca)**, **18 kịch bản kiểm thử và đo tải** trong [`scripts/`](scripts/) và **08 bộ bằng chứng** trong [`docs/kiem-thu/evidence/`](docs/kiem-thu/evidence/). Số liệu kiểm kê trên nhánh `main` tại bản `46f9182` (24/12/2026).

```text
BTL_ooad_group1/
├── README.md
├── pom.xml                         # Spring Boot 3.3.13, Java 21, Security, Data JPA, Mail, Actuator, Flyway, MySQL
├── Dockerfile                      # Multi-stage build: maven:3.9-temurin-21 -> temurin:21-jre (non-root user nckh)
├── docker-compose.yml              # Stack đầy đủ: backend, mysql:8.0, clamav, mailpit, external-mock
├── compose.tls.yml                 # Ghi đè bật HTTPS / TLS 1.3 (PKCS#12) và cookie Secure
├── compose.mock-clamav.yml         # Ghi đè chạy profile demo-mock-clamav cho máy ít RAM
├── docs/
│   ├── ca-su-dung/                 # 28 tệp, mỗi ca sử dụng một tệp kèm ảnh giao diện
│   ├── kiem-thu/                   # Kế hoạch, báo cáo kiểm thử, báo cáo phi chức năng, hướng dẫn k6
│   │   └── evidence/               # 08 bộ bằng chứng: level2 đến level4 và member-* của 05 thành viên
│   ├── thiet-ke/                   # Mô hình Visual Paradigm, bảng ánh xạ API và tên thao tác
│   └── hinh/                       # Hình của báo cáo demo
├── mock-server/                    # Image WireMock 3.13.2 mô phỏng UniversityAPI (8091) và FacultyAPI (8092)
├── scripts/
│   ├── check-demo.py               # Bộ kiểm thử E2E tự động (20 nhóm DS-01..DS-10 + mở rộng + B3)
│   ├── check-level3.py             # Bộ kiểm thử đồng thời, giao dịch và phục hồi/sao lưu (CONC-01..03, REC-01..02)
│   ├── check-level4.py             # Bộ kiểm thử bảo mật, RBAC, ClamAV fail-closed và TLS 1.3 (SEC-01..05)
│   ├── check-ui-*.py               # Kiểm thử giao diện bằng Playwright (04 tệp)
│   ├── check-nfr-*.py              # Tiến trình nền, tiêm lỗi, phục hồi: BG, FI, RCV (05 tệp)
│   ├── check-load-*.py             # Kiểm tải và đối soát của từng thành viên (03 tệp)
│   ├── aggregate-k6-duyanh.py      # Tổng hợp kết quả k6
│   ├── load-test.js                # Kịch bản k6 tải chuẩn 150 người dùng ảo
│   └── nckh-sla-k6.js              # Kịch bản k6 theo ngưỡng của Đặc tả bổ sung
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

![Sơ đồ triển khai các dịch vụ của bản thử nghiệm trong Docker Compose](docs/hinh/hinh-2-1-trien-khai-docker.png)

Yêu cầu máy cài **Docker Engine / Docker Desktop** và **Docker Compose v2**. Chạy từ thư mục gốc của kho:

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

### 2.5. Tài nguyên sử dụng và cấu hình máy

Số liệu lấy từ `docker stats` trong các đợt kiểm tải tháng 12/2026. Với CPU, 100% tương đương một nhân. RAM là tổng cao nhất tại một thời điểm của `backend`, `mysql` và `clamav` (nếu có đo).

| Tình huống đo | CPU trung bình | CPU cao nhất | RAM cao nhất | Số liệu |
| :--- | ---: | ---: | ---: | :--- |
| Tối đa 150 người dùng ảo qua Internet, không đo ClamAV | 20% | 104% | 1,1 GB | [Cường](docs/kiem-thu/evidence/member-cuong/k6/docker-stats.txt) |
| Tải 150 và 500 người dùng ảo, tệp 10 MB và 45 MB, ClamAV thật | 156% | 331% | 2,2 GB | [Duy Anh](docs/kiem-thu/evidence/member-duyanh/k6/docker-stats.txt) |
| Tải tệp 4,5 MB, 10 MB và 45 MB, ClamAV thật | 117% | 309% | 1,9 GB | [Lâm](docs/kiem-thu/evidence/member-lam/k6/docker-stats.txt) |
| Tăng đột ngột lên 500 người dùng ảo, không đo ClamAV | 241% | 322% | 1,0 GB | [Lực](docs/kiem-thu/evidence/member-luc/k6/docker-stats.txt) |
| Đỉnh 500 người dùng ảo nội mạng, ClamAV giả lập | 424% | 531% | 1,4 GB | [Dũng](docs/kiem-thu/evidence/member-dung/k6/docker-stats.txt) |

Các đợt đo chạy trên những máy khác nhau nên không so trực tiếp với nhau. Trong hai đợt có ClamAV thật, RAM cao nhất của từng dịch vụ là khoảng 1,1 GB cho `clamav`, 0,7 GB cho `backend` và 0,5 GB cho `mysql`. Đợt của Lâm chạy ổn định khi Docker chỉ có 3,7 GB RAM.

Cấu hình đề xuất, suy ra từ số đo trên:

| Cách chạy | CPU cho Docker | RAM cho Docker | RAM của máy |
| :--- | ---: | ---: | ---: |
| Bỏ qua ClamAV thật (`compose.mock-clamav.yml`) | 2 | 2 GB | 8 GB |
| Đầy đủ dịch vụ, tối thiểu | 2 | 4 GB | 8 GB |
| Đầy đủ dịch vụ, nên dùng | 4 | 6 GB | 16 GB |

- Mailpit và API giả lập chưa được đo, ước tính thêm 0,3 đến 0,5 GB.
- ClamAV dùng khoảng gấp đôi RAM trong lúc nạp mẫu virus mới ([tài liệu ClamAV](https://github.com/Cisco-Talos/clamav-documentation/blob/main/src/manual/Installing/Docker.md)).
- Trên Windows, WSL 2 mặc định chỉ dùng tối đa một nửa RAM của máy. Có thể đổi `memory` và `processors` trong tệp `%UserProfile%\.wslconfig` ([hướng dẫn của Microsoft](https://learn.microsoft.com/en-us/windows/wsl/wsl-config)).
- Lần chạy đầu tải khoảng 0,9 GB image đã nén, chưa kể thư viện Maven.
- Xem mức dùng trên máy đang chạy bằng lệnh `docker stats`.

---

## 3. Ánh xạ từ Thiết kế sang Cài đặt

### 3.1. Ánh xạ tầng kiến trúc, lớp thiết kế và 06 hệ thống con

| Phần tử trong Bộ tài liệu Thiết kế chi tiết | Hiện thực trong mã nguồn | Ghi chú kỹ thuật & phạm vi |
| :--- | :--- | :--- |
| **Presentation (`19 *Form` lõi + `02` mở rộng)** | `src/main/resources/static/js/forms/` (`21` tệp) + `views/` (`07` tệp) + `components/` (`05` tệp) | Giao diện SPA gọi `/api/v1/**`, mở luồng `EventSource` SSE tại `/api/v1/notifications/stream`. |
| **Application::Web API (`11` Controller lõi)** | `api/controller/` (`11` Controller lõi + `04` Controller mở rộng + `HttpFiles`) và `api/dto/` (`28` DTO) | Tách hoàn toàn thực thể miền khỏi JSON trả ra; tên phương thức xử lý khớp Thiết kế lớp, trừ `addTopic` của `AdminShiftApiController` được đặt là `attach`. Khác biệt về đường dẫn API nằm tại [`docs/thiet-ke/anh-xa-api.md`](docs/thiet-ke/anh-xa-api.md). |
| **Application (`11` Service Manager lõi)** | `service/` (`11` Manager lõi + `04` Manager mở rộng + `WorkingDayCalendar` + `TopicEligibility`) | Đủ chức năng các thao tác trong Thiết kế lớp, phần lớn dùng tên ngắn hơn ([bảng ánh xạ tên thao tác](docs/thiet-ke/anh-xa-ten-thao-tac.md)). Quản lý ranh giới giao dịch `@Transactional`, kiểm tra quyền mức đối tượng và điều phối `*DB` cùng `06` `I*System`. |
| **Business Services::Domain (`06` gói miền, `26` thực thể, `20` Enum)** | `domain/model/` (`26` thực thể + `Rules`) và `domain/enums/` (`20/20` Enum khớp 100%) | Phẳng hóa cây gói vật lý thành `model` và `enums` nhưng giữ nguyên quy tắc không tham chiếu đối tượng chéo miền (chỉ liên kết qua `String ID`). |
| **Business Services::Persistence (`06 *DB`)** | `persistence/` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`, `SqlStore`) + `persistence/repo/EvaluationRecordRepository` | Dùng `SqlStore` (`JdbcTemplate` + `SELECT FOR UPDATE`) cho 25/26 thực thể `record` và Spring Data JPA `@Version` trên `EvaluationRecord` để phát hiện xung đột ghi đè (`409 Conflict`). |
| **ExternalSystemInterfaces & `06 <<subsystem>>`** | `subsystem/interfaces/` (`06` giao diện `I*System`) và `06` gói riêng: `university/`, `faculty/`, `notification/`, `filesecurity/`, `scheduler/`, `audit/` | Giữ đúng đóng gói `package-private` của Java: các lớp nội bộ ẩn hoàn toàn khỏi `service/`, mọi lời gọi đi qua `I*System` và worker nền không gọi ngược lên `service/`. |
| **Middleware::Security Framework (`05` lớp)** | `security/`: `SecurityConfig` + `OpaqueSessionAuthFilter` (vai trò `SecurityFilterChain`), `PasswordEncoder` BCrypt (`AuthenticationProvider`), `SessionTokenStore`, `LoginAttemptTracker` + `LoginAttemptPersistenceHelper` (`REQUIRES_NEW`) | Bảo đảm ranh giới proxy Spring cho giao dịch độc lập `REQUIRES_NEW` khi đếm đăng nhập sai và ghi nhật ký từ chối (`SecurityIntrusionRecorder`). |

### 3.2. Ánh xạ 28 ca sử dụng sang lớp cài đặt

Bản thử nghiệm cài đặt đủ 28 ca trong Mô hình ca sử dụng (`3.1` đến `3.28`). Trong đó, **19 ca lõi** có thiết kế chi tiết tại các mục `2.1` đến `2.19` của tài liệu Thiết kế ca sử dụng; **09 ca bổ sung** được cài đặt theo Mô hình ca sử dụng. Mỗi tên ca dẫn tới tệp mô tả riêng gồm luồng chính, ảnh giao diện, kết quả kiểm thử và hạn chế.

| Ca sử dụng | Vai trò | Mục thiết kế | Màn hình | Controller | Lớp điều phối |
| :--- | :--- | :--- | :--- | :--- | :--- |
| [3.1 Đăng nhập](docs/ca-su-dung/UC-3.01-dang-nhap.md) | Dùng chung | 2.1 | `SignInForm` | `AuthApiController` | `AuthenticationManager` |
| [3.2 Tra cứu đề tài](docs/ca-su-dung/UC-3.02-tra-cuu-de-tai.md) | Dùng chung | 2.2 | `TopicSearchForm` | `TopicCatalogApiController` | `TopicCatalogManager` |
| [3.3 Xem thông báo](docs/ca-su-dung/UC-3.03-xem-thong-bao.md) | Dùng chung | Bổ sung | `NotificationView` | `NotificationApiController` | `NotificationManager` |
| [3.4 Báo cáo lỗi hệ thống](docs/ca-su-dung/UC-3.04-bao-cao-loi.md) | Dùng chung | Bổ sung | `SystemConfigAndErrorForm` | `SystemErrorReportApiController` | `SystemErrorReportManager` |
| [3.5 Quản lý hồ sơ cá nhân](docs/ca-su-dung/UC-3.05-ho-so-ca-nhan.md) | Sinh viên | 2.3 | `StudentProfileForm` | `StudentProfileApiController` | `StudentProfileManager` |
| [3.6 Đăng ký đề tài](docs/ca-su-dung/UC-3.06-dang-ky-de-tai.md) | Sinh viên | 2.4 | `TopicRegistrationForm` | `TopicRegistrationApiController` | `TopicRegistrationManager` |
| [3.7 Nộp báo cáo](docs/ca-su-dung/UC-3.07-nop-bao-cao.md) | Sinh viên | 2.5 | `ReportSubmissionForm` | `ProgressReportApiController` | `ReportTrackingManager` |
| [3.8 Đặt lịch hẹn](docs/ca-su-dung/UC-3.08-dat-lich-hen.md) | Sinh viên | 2.16 | `AppointmentBookingForm` | `AppointmentApiController` | `AppointmentCoordinator` |
| [3.9 Xem kết quả](docs/ca-su-dung/UC-3.09-xem-ket-qua.md) | Sinh viên | Bổ sung | `EvaluationResultView` | `EvaluationApiController` | `CouncilEvaluationManager` |
| [3.10 Khiếu nại điểm](docs/ca-su-dung/UC-3.10-khieu-nai-diem.md) | Sinh viên | 2.6 | `GradeAppealSubmissionForm` | `GradeAppealApiController` | `GradeAppealManager` |
| [3.11 Đề xuất đề tài nghiên cứu](docs/ca-su-dung/UC-3.11-de-xuat-de-tai.md) | Giảng viên | 2.7 | `TopicProposalForm` | `TopicCatalogApiController` | `TopicCatalogManager` |
| [3.12 Phê duyệt sinh viên](docs/ca-su-dung/UC-3.12-phe-duyet-sinh-vien.md) | Giảng viên | 2.8 | `ApplicantApprovalForm` | `TopicRegistrationApiController` | `TopicRegistrationManager` |
| [3.13 Quản lý đề tài hướng dẫn](docs/ca-su-dung/UC-3.13-quan-ly-de-tai-huong-dan.md) | Giảng viên | 2.17 | `TopicSupervisionForm` | `TopicCatalogApiController` | `TopicCatalogManager` |
| [3.14 Quản lý danh sách sinh viên tham gia](docs/ca-su-dung/UC-3.14-quan-ly-sinh-vien-tham-gia.md) | Giảng viên | Bổ sung | `ResearchWorkspaceView` | `TopicRegistrationApiController` | `TopicRegistrationManager` |
| [3.15 Theo dõi báo cáo](docs/ca-su-dung/UC-3.15-theo-doi-bao-cao.md) | Giảng viên | 2.9 | `ReportTrackingForm` | `ProgressReportApiController` | `ReportTrackingManager` |
| [3.16 Gửi thông báo](docs/ca-su-dung/UC-3.16-gui-thong-bao-nhom.md) | Giảng viên | Bổ sung | `ResearchWorkspaceView` | `ResearchWorkspaceApiController` | `ResearchWorkspaceManager` |
| [3.17 Quản lý lịch hẹn](docs/ca-su-dung/UC-3.17-quan-ly-lich-hen.md) | Giảng viên | 2.18 | `AppointmentManagementForm` | `AppointmentApiController` | `AppointmentCoordinator` |
| [3.18 Phê duyệt đề tài](docs/ca-su-dung/UC-3.18-phe-duyet-de-tai.md) | Hội đồng khoa | 2.10 | `TopicApprovalForm` | `EvaluationApiController` | `CouncilEvaluationManager` |
| [3.19 Đánh giá đề tài](docs/ca-su-dung/UC-3.19-danh-gia-de-tai.md) | Hội đồng khoa | 2.11 | `DefenseEvaluationForm` | `EvaluationApiController` | `CouncilEvaluationManager` |
| [3.20 Phúc khảo](docs/ca-su-dung/UC-3.20-phuc-khao.md) | Hội đồng khoa | 2.12 | `AppealResolutionForm` | `GradeAppealApiController` | `GradeAppealManager` |
| [3.21 Lên lịch trình các đợt NCKH](docs/ca-su-dung/UC-3.21-lich-trinh-dot.md) | Trưởng khoa | 2.13 | `PeriodScheduleForm` | `ScheduleAndCouncilApiController` | `ScheduleAndCouncilManager` |
| [3.22 Phân công hội đồng](docs/ca-su-dung/UC-3.22-phan-cong-hoi-dong.md) | Trưởng khoa | 2.14 | `CouncilAssignmentForm` | `ScheduleAndCouncilApiController` | `ScheduleAndCouncilManager` |
| [3.23 Tạo báo cáo đợt NCKH](docs/ca-su-dung/UC-3.23-bao-cao-dot.md) | Trưởng khoa | Bổ sung | `PeriodReportStatisticalView` | `ScheduleAndCouncilApiController` | `ScheduleAndCouncilManager` |
| [3.24 Quản lý người dùng](docs/ca-su-dung/UC-3.24-quan-ly-nguoi-dung.md) | Quản trị viên | 2.19 | `UserAccountManagementForm` | `UserAccountApiController` | `UserAccountManager` |
| [3.25 Quản lý danh sách đề tài](docs/ca-su-dung/UC-3.25-quan-ly-danh-sach-de-tai.md) | Quản trị viên | Bổ sung | `RegistrationShiftManagementForm` | `AdminShiftApiController` | `RegistrationShiftManager` |
| [3.26 Quản lý thông báo](docs/ca-su-dung/UC-3.26-quan-ly-thong-bao.md) | Quản trị viên | Bổ sung | `NotificationView` | `NotificationApiController` | `NotificationManager` |
| [3.27 Phản hồi báo cáo yêu cầu](docs/ca-su-dung/UC-3.27-phan-hoi-bao-cao-loi.md) | Quản trị viên | Bổ sung | `SystemConfigAndErrorForm` | `SystemErrorReportApiController` | `SystemErrorReportManager` |
| [3.28 Quản lý ca đăng ký](docs/ca-su-dung/UC-3.28-quan-ly-ca-dang-ky.md) | Quản trị viên | 2.15 | `RegistrationShiftManagementForm` | `AdminShiftApiController` | `RegistrationShiftManager` |

Tài khoản mẫu cho từng vai trò nằm ở mục [Chạy nhanh](#chạy-nhanh).

### 3.3. Ánh xạ 06 hệ thống con

Mỗi hệ thống con là một gói riêng trong `subsystem/`, tầng nghiệp vụ chỉ gọi qua giao diện tương ứng. Bốn lớp thiết kế được gộp vào lớp khác, nghiệp vụ không đổi.

| Hệ thống con (gói) | Lớp cùng tên với thiết kế | Lớp gộp hoặc bổ sung |
| :--- | :--- | :--- |
| Cơ sở dữ liệu Nhà trường (`university/`) | `UniversityDBSystem`, `UniversityApiAdapter`, `AcademicProfileMapper` | Không có |
| Quản lý Khoa (`faculty/`) | `FacultyManagementSystem`, `FacultyPayloadSerializer`, `FacultySyncWorker`, `FacultyApiClient`, `FacultySyncRecoveryHandler` | `FacultySyncTaskRepository` gộp vào `AdminDB` |
| Thông báo (`notification/`) | `NotificationSystem`, `NotificationWorker`, `SsePublisherRegistry`, `EmailNotificationChannel`, `OutboxRecoveryHandler` | `OutboxRepository` gộp vào `InteractionDB`; `SseNotificationChannel` gộp vào `SsePublisherRegistry` |
| Bảo mật và lưu trữ tệp (`filesecurity/`) | `FileSecurityAndStorageSystem`, `FileValidationPolicy`, `ClamAvScanClient`, `LocalFileStorageAdapter`, `AttachmentReconciliationService` | Bổ sung `MalwareAlert` để cảnh báo tệp nhiễm mã độc và `AttachmentDocumentPreview` để xem trước tệp |
| Lập lịch tác vụ nền (`scheduler/`) | `BackgroundJobSchedulerSystem`, `JobPollingScheduler`, `ScheduledJobHandler` | `ScheduledJobRepository` gộp vào `AdminDB` |
| Nhật ký kiểm toán (`audit/`) | `AuditLogSystem`, `AuditEventSanitizer`, `SecurityAlertEvaluator`, `ScoreMaskingFilter` | Không có |

### Tính năng bổ sung của demo

Các tiện ích dưới đây chỉ có ở bản trình diễn và nằm ngoài 28 ca sử dụng.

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

## 4. Kiểm thử hệ thống

Số liệu dưới đây tổng hợp các đợt kiểm thử từ 06/12 đến 24/12/2026, trùng với Mục 4 của báo cáo demo. Cách đo và lệnh chạy nằm trong [`ke-hoach-kiem-thu.md`](docs/kiem-thu/ke-hoach-kiem-thu.md), kết quả từng ca nằm trong [Báo cáo kiểm thử](docs/kiem-thu/bao-cao-kiem-thu.md).

| Nhóm kiểm thử | Số ca | Đạt | Chưa trọn vẹn | Bằng chứng |
| :--- | ---: | ---: | ---: | :--- |
| Đơn vị và hợp đồng API (JUnit 5, 16 lớp) | 56 | 56 | 0 | [Báo cáo kiểm thử, Mục 3.1](docs/kiem-thu/bao-cao-kiem-thu.md#31-đơn-vị-và-kiểm-tra-tĩnh) |
| Chức năng đầu-cuối (`check-demo.py`) | 20 nhóm | 20 | 0 | [`level2-0325ff8`](docs/kiem-thu/evidence/level2-0325ff8/RESULTS.md) |
| Đồng thời và phục hồi (`check-level3.py`) | 5 | 5 | 0 | [`level3-e238158`](docs/kiem-thu/evidence/level3-e238158/RESULTS.md) |
| Bảo mật (`check-level4.py`) | 5 | 5 | 0 | [`level4-e238158`](docs/kiem-thu/evidence/level4-e238158/RESULTS.md) |
| Giao diện (`UI-01` đến `UI-18`) | 18 | 10 | 8 | `docs/kiem-thu/evidence/member-*/UI-RESULTS.md` |
| Tiến trình nền, tiêm lỗi, phục hồi (`BG`, `FI`, `RCV`) | 15 | 12 | 3 | `docs/kiem-thu/evidence/member-*/NFR-RESULTS.md` |
| Kiểm tải (`LT-01` đến `LT-05`) | 5 | 5 | 0 | `docs/kiem-thu/evidence/member-*/k6/RESULTS.md` |

- **Kiểm tra tĩnh:** `node --check` đạt 40/40 tệp JavaScript.
- **Đầu-cuối:** sáu lượt từ 22/12 đến 24/12/2026 đều đạt 20/20 nhóm, độ trễ SSE từ 0,306 đến 0,382 giây ở năm lượt có ghi lại. Hai lượt ngày 24/12 dùng ClamAV giả lập.
- **Phục hồi:** hàng đợi chạy bù xong sau 12,25 giây (`REC-01`), khôi phục cơ sở dữ liệu mất 7,33 giây (`REC-02`).
- **Tải chuẩn 150 người dùng ảo:** 395,3 yêu cầu/giây, P95 290,7 ms, 0% lỗi (nội mạng, 06/12/2026).
- **Tải 500 người dùng ảo:** 0% lỗi khi đo nội mạng, P95 372,2 ms ở `LT-03` (ClamAV giả lập) và 1.141,1 ms ở `load_500`.
- **Tệp lớn, ClamAV thật:** tệp PDF 45 MB tải lên với P95 5,03 và 8,41 giây ở hai lượt đo, ngưỡng là 10 giây.
- **Chỉ tiêu không đạt:** thông báo toàn trường tới 10.513 tài khoản mất từ 6,4 đến 126,1 giây, ngưỡng là 01 giây.

Cấp độ 3 và 4 chạy trên bản `e238158` ngày 22/12/2026, chưa chạy lại trên bản `main` hiện tại. API Nhà trường và API Khoa là dịch vụ giả lập.

Lệnh chạy nhanh kiểm thử tĩnh và đơn vị tại thư mục gốc:

```bash
mvn -B test
find src/main/resources/static/js -name '*.js' -exec node --check {} +
```

---

## 5. Hạn chế đã biết

Cả 28 ca sử dụng đều chạy được luồng chính. Tám ca còn hạn chế hoặc khác đặc tả:

| Ca sử dụng | Hạn chế hoặc điểm khác đặc tả |
| :--- | :--- |
| [3.7 Nộp báo cáo](docs/ca-su-dung/UC-3.07-nop-bao-cao.md) | Trang tràn ngang 173 px trên điện thoại 390 px. Chưa có thanh tiến độ đề tài. |
| [3.11 Đề xuất đề tài nghiên cứu](docs/ca-su-dung/UC-3.11-de-xuat-de-tai.md) | Chỉ nhận văn bản thường và tệp đính kèm, chưa hỗ trợ định dạng LaTeX/Beamer như đặc tả. |
| [3.14 Quản lý danh sách sinh viên tham gia](docs/ca-su-dung/UC-3.14-quan-ly-sinh-vien-tham-gia.md) | Đặc tả xét báo cáo của riêng sinh viên bị hủy phân công. Bản thử nghiệm xét báo cáo của cả đề tài. |
| [3.18 Phê duyệt đề tài](docs/ca-su-dung/UC-3.18-phe-duyet-de-tai.md) | Thông báo thiếu lý do hiện theo ngôn ngữ của trình duyệt, không theo ngôn ngữ đang chọn. |
| [3.22 Phân công hội đồng](docs/ca-su-dung/UC-3.22-phan-cong-hoi-dong.md) | Chưa có số thành viên tối thiểu cấu hình được. Danh sách chọn vẫn hiện người có xung đột, hệ thống báo lỗi khi lưu. |
| [3.23 Tạo báo cáo đợt NCKH](docs/ca-su-dung/UC-3.23-bao-cao-dot.md) | Xuất báo cáo và chốt đợt là hai thao tác riêng, trong khi đặc tả gộp thành một. |
| [3.24 Quản lý người dùng](docs/ca-su-dung/UC-3.24-quan-ly-nguoi-dung.md) | Đặc tả có bước mở báo cáo vi phạm trước khi khóa tài khoản. Bản thử nghiệm chỉ yêu cầu nhập lý do. |
| [3.26 Quản lý thông báo](docs/ca-su-dung/UC-3.26-quan-ly-thong-bao.md) | Thông báo tới 10.513 tài khoản cần tới 126,1 giây, chưa đạt ngưỡng 01 giây. Thu hồi đúng lúc email đang gửi vẫn để lọt 1 trong 27 lần thử. |

Lỗi còn mở và hướng xử lý nằm trong [Báo cáo kiểm thử, Mục 7](docs/kiem-thu/bao-cao-kiem-thu.md#7-lỗi-còn-mở).
