# Nghiên cứu khoa học UET (`nckh-demo`)

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.13-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6.3-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-10-CC0200?style=flat-square&logo=flyway&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker%20Compose-v2-2496ED?style=flat-square&logo=docker&logoColor=white)
![ClamAV](https://img.shields.io/badge/ClamAV-clamd-333333?style=flat-square)
![Frontend](https://img.shields.io/badge/HTML5%20%7C%20CSS3%20%7C%20Vanilla%20JS-SSE-F7DF1E?style=flat-square&logo=javascript&logoColor=black)
![k6](https://img.shields.io/badge/k6-Load%20Test-7D64FF?style=flat-square&logo=k6&logoColor=white)

Ứng dụng demo song ngữ (**Tiếng Việt / English**) cho **Hệ thống quản lý sinh viên nghiên cứu khoa học** của Trường Đại học Công nghệ, Đại học Quốc gia Hà Nội (Nhóm 1 — OOAD). Mã nguồn nằm trong `nckh-demo/` của kho lưu trữ `BTL_ooad_group1`, tài liệu thiết kế và nhật ký đồng bộ nằm trong [baseline-logs](../baseline-logs) và [doc](../docs).

---

## Công nghệ sử dụng

| Lớp / Thành phần | Công nghệ & Phiên bản | Vai trò trong hệ thống |
| :--- | :--- | :--- |
| **Ngôn ngữ & Build** | Java 21 (Eclipse Temurin), Maven 3.9 | Biên dịch, đóng gói `nckh-demo-1.0.0.jar`, chạy JUnit 5 / Mockito |
| **Backend Framework** | Spring Boot `3.3.13` (`Web`, `Security`, `Data JPA`, `Mail`, `Actuator`) | REST API (15 controllers), xác thực phiên mờ + CSRF, SSE, gửi email, `/actuator/health` |
| **Truy cập dữ liệu** | MySQL `8.0` (InnoDB, `utf8mb4`), HikariCP (`pool=30`), Flyway `10`, JDBC + JPA `@Version` | 28 bảng, khóa bi quan/lạc quan, migration `V1`–`V11`, trigger bất biến `audit_logs` |
| **Quét mã độc & Lưu trữ** | ClamAV (`clamav/clamav:stable`, cổng `3310`) + Local Storage (`SHA-256`) | Quét `zINSTREAM` fail-closed, kiểm tra magic bytes, đối soát checksum định kỳ |
| **Tích hợp & Giả lập** | WireMock `3.13.2`, Mailpit `v1.27` | Giả lập `UniversityAPI` (`8091`), `FacultyAPI` (`8092`) và SMTP inbox (`8025`) |
| **Giao diện Web** | HTML5, CSS3, Vanilla JavaScript (ES Modules), Fetch API, `EventSource` SSE | SPA phân vai trò (VI/EN), thu gọn sidebar, nhận thông báo & thu hồi phiên thời gian thực |
| **Container & Kiểm thử** | Docker, Docker Compose, JUnit 5 / Mockito, Python `check-demo.py`, Grafana `k6` | Triển khai 1 lệnh, kiểm thử đơn vị, 17 kịch bản E2E (`DS-01`–`DS-10`+) & đo tải 150 CCU |

---

## Chạy bằng Docker

Yêu cầu: **Docker Desktop** (hoặc Docker Engine + Docker Compose v2) đang chạy. Từ thư mục `BTL_ooad_group1/nckh-demo`:

```powershell
docker compose up -d --build
docker compose ps
```

| Thành phần | Địa chỉ / Cổng | Ghi chú |
| :--- | :--- | :--- |
| **Cổng NCKH (Web + API)** | [http://localhost:8080](http://localhost:8080) | Giao diện người dùng & REST API `/api/v1/**` |
| **Health check** | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) | Trả về `{"status":"UP"}` khi hệ thống sẵn sàng |
| **Mailpit (Email giả lập)** | [http://localhost:8025](http://localhost:8025) | Xem email thông báo, nhắc hạn, cảnh báo bảo mật |
| **Mock Nhà trường** | `http://localhost:8091/university/students/24020052/academic` | WireMock trả dữ liệu học vụ mô phỏng cho năm tài khoản nhóm |
| **Mock Khoa** | `http://localhost:8092/faculty/sync` | WireMock nhận payload đồng bộ cuối ca |

Lần chạy đầu, Compose đợi `mysql`, `clamav` và `external-mock` sẵn sàng rồi khởi động `backend`. Flyway tự động áp dụng các migration `V1`–`V11`.

- **V1**: Tạo 27 bảng nghiệp vụ InnoDB, khóa ngoại, ràng buộc chỉ tiêu, khóa duy nhất thành viên đang hoạt động (`uq_active_student_period`) và trigger chống `UPDATE`/`DELETE` trên `audit_logs`.
- **V2**: Nạp 11 tài khoản mẫu, 6 đề tài và 5 đợt NCKH ở các giai đoạn khác nhau (tính theo giờ UTC+7 tại thời điểm chạy để demo song song mọi luồng).
- **V3**: Bổ sung phạm vi hội đồng theo từng đơn phúc khảo (`appeal_id`, `round_scope`) và số phiên bản nộp báo cáo (`version_no`). Giữ nguyên 27 bảng.
- **V4**: Cấu hình đợt hiện hành (`current_research_period`) và thông báo gắn theo đề tài (`research_topic_id`).
- **V5**: Nạp 3 tham số cấu hình khóa đăng nhập động (`auth_max_failed_attempts`, `auth_failed_window_minutes`, `auth_lockout_minutes`) vào `system_configs`.
- **V6**: Đổi tên ca mẫu thành `Ca đăng ký mẫu`.
- **V7**: Dùng MSSV của năm thành viên làm tên đăng nhập sinh viên demo, thay nội dung sáu đề tài mẫu bằng các chủ đề LLM và giữ khóa chính của dữ liệu mẫu đã có.
- **V8**: Thêm bảng `research_topic_messages` để lưu lịch sử trao đổi trong từng đề tài.
- **V9**: Thêm đính kèm tin nhắn và liên kết giữa thông báo và tin nhắn.
- **V10**: Nạp ba đề tài mẫu về mô hình hóa phần mềm (`NCKH-007`–`NCKH-009`).
- **V11**: Đồng bộ tên và MSSV trong bản chụp đăng ký cũ của ba tài khoản được đổi danh tính ở `V7`. Điểm, CV, thời điểm nộp và trạng thái đã lưu được giữ để phản ánh hồ sơ tại lúc đăng ký.

Khi cập nhật stack đang chạy, dùng `docker compose up -d --build` để áp dụng migration và cập nhật WireMock. Docker đóng gói cấu hình Nhà trường và Khoa trong image `nckh-demo-external-mock`, nên mỗi lần thay đổi mapping thì lần build tiếp theo sẽ tạo image mới để Compose nạp cấu hình.

### Các lệnh vận hành thường dùng

```powershell
# Xem log backend / quá trình migrate
docker compose logs -f --tail 80 backend

# Tạm dừng và bật lại (giữ nguyên dữ liệu DB & tệp đã tải lên)
docker compose stop
docker compose up -d

# Dừng và xóa sạch dữ liệu volume để reset lại từ đầu
docker compose down -v
docker compose up -d --build
```

### Tùy chọn TLS 1.3 và chế độ tiết kiệm RAM (Mock ClamAV)

- **Bật TLS 1.3 + cookie `Secure`:** đặt kho khóa PKCS#12 vào `tls/server.p12`, truyền mật khẩu qua biến `NCKH_TLS_PASSWORD`:
  ```powershell
  docker compose -f docker-compose.yml -f compose.tls.yml up -d --build
  ```
- **Máy ít RAM (bỏ container ClamAV thật):** bật profile `demo-mock-clamav` (chỉ nhận diện mẫu kiểm thử `EICAR` chuẩn theo SHA-256):
  ```powershell
  docker compose -f docker-compose.yml -f compose.mock-clamav.yml up -d --build
  ```

---

## Tài khoản demo và phân loại phạm vi 28 Ca sử dụng

Bấm **Đăng nhập → Tài khoản trình diễn** để điền nhanh tài khoản. Mật khẩu chung cho toàn bộ tài khoản mẫu là `Demo@123456`.

Trong báo cáo demo, toàn bộ **28 Ca sử dụng** (`UC 3.1`–`3.28` theo `Use Case Model v2.0`) được phân tách rõ thành **02 nhóm phạm vi chính** (cùng nhóm mở rộng UX demo riêng biệt):

| Vai trò | Tài khoản mẫu | **Nhóm 1: 19 UC chính** *(đã phân tích `2.1`–`2.19` & thiết kế chi tiết As3)* | **Nhóm 2: 09 UC phụ còn lại** *(thuộc mô hình 28 UC `R-11`, cài đặt bổ sung trên Demo)* |
| :--- | :--- | :--- | :--- |
| **Mọi người dùng / Khách** | Tất cả / Khách | `2.1` (`3.1` Đăng nhập), `2.2` (`3.2` Tra cứu & lọc đề tài) | `3.3` Xem thông báo *(SSE thời gian thực)*, `3.4` Báo cáo lỗi hệ thống *(hỗ trợ chưa đăng nhập)* |
| **Sinh viên** | `24020052`, `24020196`, `24020214`, `24020097`, `24020025` | `2.3` (`3.5` Hồ sơ & đồng bộ học vụ), `2.4` (`3.6` Đăng ký đề tài), `2.5` (`3.7` Nộp báo cáo), `2.16` (`3.8` Đặt lịch hẹn), `2.6` (`3.10` Khiếu nại điểm) | `3.9` Xem kết quả đánh giá *(điểm quá trình, điểm nghiệm thu sau công bố, phúc khảo)* |
| **Giảng viên** | `gv01`, `gv02` | `2.7` (`3.11` Đề xuất đề tài), `2.8` (`3.12` Phê duyệt SV), `2.17` (`3.13` Quản lý đề tài HD), `2.9` (`3.15` Theo dõi báo cáo), `2.18` (`3.17` Quản lý lịch hẹn) | `3.14` Quản lý DS SV tham gia *(xem hồ sơ & hủy phân công)*, `3.16` Gửi thông báo nhóm SV |
| **Thành viên Hội đồng** | `hd01`, `hd02`, `hd03` | `2.10` (`3.18` Phê duyệt đề tài), `2.11` (`3.19` Đánh giá đề tài), `2.12` (`3.20` Phúc khảo) | — |
| **Trưởng khoa** | `dean01` | `2.13` (`3.21` Lên lịch trình đợt), `2.14` (`3.22` Phân công hội đồng) | `3.23` Tạo báo cáo đợt NCKH *(biểu đồ, xuất CSV/JSON, chốt `SUMMARIZED`)* |
| **Quản trị viên** | `admin01`, `admin02` | `2.19` (`3.24` Quản lý người dùng & Khóa/Mở TK), `2.15` (`3.28` Quản lý ca đăng ký & Đồng bộ Khoa) | `3.25` Quản lý DS đề tài & chỉ tiêu ca, `3.26` Quản lý thông báo theo nhóm & thu hồi, `3.27` Phản hồi báo cáo lỗi *(+ `NFR 6` cấu hình động)* |

`dean01` kiêm nhiệm vai trò giảng viên và hội đồng; `gv01`, `gv02` kiêm nhiệm hội đồng. Có thể dùng 2 cửa sổ trình duyệt độc lập để kiểm tra SSE thời gian thực giữa các vai trò. Nút cạnh tiêu đề thu gọn thanh điều hướng, bộ chọn **Tiếng Việt / English** chuyển ngôn ngữ tức thời.

Để thử chat ngay với dữ liệu mẫu, đăng nhập `24020052`, vào **Đề tài của tôi** và mở **Sửa mô hình tối ưu do LLM sinh bằng phản hồi từ bộ giải**. Dùng `gv01` ở cửa sổ riêng để mở cùng đề tài qua **Đề tài hướng dẫn**, rồi chọn tab **Trao đổi đề tài**. Mỗi tin có thể đính kèm một tệp tối đa 10 MB. Nút **Xem trước** mở ảnh PNG/JPEG, PDF, phần chữ của DOCX/PPTX hoặc danh sách mục trong ZIP. Người nhận có thông báo trong hộp thư và toast khi đang mở ứng dụng. Tệp CV PDF, PNG hoặc JPEG đã tải lên có thể xem trực tiếp trong **Hồ sơ cá nhân**.

**Nhóm 3 — Mở rộng Demo/UX ngoài 28 UC (ngoài Assignment 03):** Trang khách, không gian đề tài & trao đổi nhóm (`V8`–`V9`), xem trước CV/tệp chat, khung giờ rảnh theo ngày (`V12`), tiêu chí ngoại lệ (`V13`), mục báo cáo giao riêng theo đề tài (`V15`), thu gọn sidebar và giao diện song ngữ VI/EN (**Nghiên cứu khoa học** / **Student Research Portal**). Xem phân loại chi tiết tại [Baseline Log 17](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md).

---

## Kiến trúc và tiến trình

| Tầng | Hiện thực trong `nckh-demo` |
| :--- | :--- |
| **Presentation** | HTML5, CSS3 và JavaScript ES Modules trong `src/main/resources/static` (Fetch API, multipart, `EventSource` SSE) |
| **Web API & DTO** | 15 `*ApiController` và Java `record` DTO trong `api/controller/` & `api/dto/`, xử lý lỗi tập trung `ApiExceptionHandler` |
| **Application & Domain** | 14 `*Manager`/`Coordinator` trong `service/`, 20 Enum trong `domain/enums/`, các lớp miền trong `domain/model/` |
| **Persistence** | 06 lớp `*DB` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`) với `SqlStore` giới hạn `protected` + JPA `@Version` trên `EvaluationRecord` |
| **Subsystems** | 06 giao diện `I*System` và 06 subsystem (`university`, `faculty`, `notification`, `filesecurity`, `scheduler`, `audit`) đóng gói nội bộ package-private, không gọi ngược lên `service` (`R-12`) |

---

## Kiểm thử tự động (`mvn test`, `check-demo.py` & `k6`)

### 1. Unit test (32 bài) và kiểm tra cú pháp JS (39 mô-đun)

```powershell
mvn -B test
Get-ChildItem -Recurse src/main/resources/static/js -Filter *.js | ForEach-Object { node --check $_.FullName }
```

### 2. Kiểm chứng E2E trên Docker QA (19 kịch bản)

Chạy trên **một project Compose độc lập** (`nckh-qa`, cổng `8180`) với CSDL mới để không ảnh hưởng stack demo:

```powershell
$env:NCKH_PORT='8180'
$env:NCKH_MAILPIT_PORT='8125'
$env:NCKH_UNIVERSITY_PORT='8191'
$env:NCKH_FACULTY_PORT='8192'
docker compose -p nckh-qa up -d --build
# Đợi http://localhost:8180/actuator/health trả UP, sau đó chạy:
python scripts/check-demo.py --project nckh-qa
docker compose -p nckh-qa down -v
```

| Mã | Điều kiện kiểm chứng tự động |
| :--- | :--- |
| `DS-01` | Phản hồi `401` đồng nhất, 5 lần sai khóa 30 phút (`V5`), cảnh báo Admin, audit `ACCESS_DENIED`/`UNAUTHENTICATED_ACCESS` |
| `DS-02` | Đồng bộ học vụ chỉ đọc, giữ thông tin tự khai, ClamAV thật chặn tệp `EICAR` (`422`) |
| `DS-03` | Chặn tự duyệt đề tài (`403`), Hội đồng duyệt khóa trường cốt lõi & whitelist `NS-05` |
| `DS-04` | `Idempotency-Key`, 20 luồng duyệt song song suất cuối, đúng 1 thành viên hoạt động (`FULL_QUOTA`) |
| `DS-05` | `@Version` trả `409` khi chấm đồng thời, tổng hợp đủ 100% hội đồng, ẩn `final_defense_score` trước công bố |
| `DS-06` | Cửa sổ 7 ngày làm việc, 1 đơn mở, hội đồng phúc khảo độc lập, bảo toàn phiếu chấm ban đầu |
| `DS-07` | Outbox đẩy SSE `< 1s`, gửi email Mailpit và thu hồi thông báo tức thời |
| `DS-08` | Đóng ca tự động, lỗi `503` retry, lỗi `422` chuyển `FAILED_INTERVENTION_REQUIRED` + cảnh báo Admin + retry giữ `idempotency_key` |
| `DS-09` | Thu hồi phiên DB & đóng SSE tức thời khi khóa tài khoản, bảo vệ Admin hoạt động cuối cùng |
| `DS-10` | Admin thấy `[MASKED]` ở nhật ký, trigger MySQL chặn `UPDATE`/`DELETE`, lược đồ có 28 bảng |
| Mở rộng & B3 | Không gian nhóm (`workspace`), báo cáo/lịch hẹn, chuyển đợt hiện hành, `UC 3.4` & `UC 3.27`, `NFR 6` (`system_configs`), `UC 3.23` (`SUMMARIZED`) và **Startup Recovery B3** |

### 3. Đo tải SLA bằng Grafana `k6` (100–150 CCU)

```powershell
$net = (docker inspect nckh-qa-backend-1 --format '{{range $k,$v := .NetworkSettings.Networks}}{{$k}}{{end}}').Trim()
docker run --rm --network $net -v "${PWD}\scripts:/scripts:ro" -e BASE_URL=http://backend:8080 -e TARGET_VUS=120 grafana/k6:latest run /scripts/load-test.js
```
