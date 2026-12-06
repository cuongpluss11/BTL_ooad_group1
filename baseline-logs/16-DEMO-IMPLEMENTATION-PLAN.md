# Baseline Log 16 — Kế hoạch Chi tiết Cài đặt Demo (Hệ thống Quản lý Sinh viên NCKH)

- **Tài liệu DOCX đích:** `Kế hoạch chi tiết cài đặt Demo (Hệ thống Quản lý Sinh viên NCKH).docx` (thư mục `Thiết kế chi tiết`)
- **Ngăn xếp công nghệ:** Java 21, Spring Boot 3.3.x, Spring Security 6, Spring Data JPA/Hibernate, Flyway (`V1` 27 bảng + `V2` seed data), MySQL 8.0 InnoDB, ClamAV (`clamd` + profile `demo-mock-clamav`), Mailpit SMTP, WireMock (`UniversityAPI` & `FacultyAPI`), HTML5/CSS3/Vanilla JS + SSE, Docker Compose 1-lệnh.
- **Trọng tâm:** Truy vết 1-1 từ mọi phần tử thiết kế (`19 Forms`, `11 Controllers`, `11 Managers`, `6 *DB`, `6 Subsystems` với đóng gói package-private tuyệt đối) sang cây thư mục `vn.edu.vnu.uet.nckh`, lộ trình 05 pha / 04 tuần phân công 05 thành viên Nhóm 1, và **10 kịch bản trình diễn live (`DS-01` → `DS-10`)** chứng minh đủ 07 cơ chế thiết kế.

## 1. Tóm tắt 10 Kịch bản Chứng minh Trực tiếp (`DS-01` → `DS-10`)
1. `DS-01`: Brute-force 5 lần sai khóa 30 phút (`REQUIRES_NEW`) + lỗi chung `401` + cảnh báo Admin.
2. `DS-02`: Đồng bộ chỉ đọc `UniversityAPI` Mock + quét virus `EICAR` fail-closed bằng `ClamAV`.
3. `DS-03`: Phê duyệt đề tài khóa `isCoreLocked = true` + whitelist chặn sửa `maxQuota/title`.
4. `DS-04`: Script bắn 20 luồng duyệt đồng thời slot cuối (`Account → ResearchTopic` lock + `uq_active_student_period`) → tự động `FULL_QUOTA`, từ chối đơn chờ & hủy đơn khác.
5. `DS-05`: `@Version` trả `409 Conflict` khi chấm điểm đồng thời + ẩn `finalDefenseScore` trước `resultPublishDate`.
6. `DS-06`: Khiếu nại điểm 07 ngày làm việc + chống xung đột lợi ích HĐ phúc khảo + tạo `EvaluationRecord(APPEAL)` giữ nguyên điểm cũ.
7. `DS-07`: Transactional Outbox đẩy SSE `< 1s` + Email Mailpit + thu hồi thông báo Admin.
8. `DS-08`: Đóng ca tự động (`ScheduledJob`) + `FacultySyncWorker` retry `503` / `FAILED_INTERVENTION_REQUIRED` `422` / Admin `retrySync` giữ nguyên `idempotencyKey`.
9. `DS-09`: Khóa tài khoản thu hồi phiên DB + đóng SSE tức thời + chặn khóa Admin duy nhất.
10. `DS-10`: `AuditLog` che điểm `[MASKED]` cho Admin + Trigger MySQL chặn `UPDATE`/`DELETE`.

## 2. Mã nguồn PlantUML 03 Sơ đồ Kế hoạch Demo (Visual Paradigm Style)

### `demo_01_docker_topology.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam NodeBorderColor #2C3E50
skinparam NodeBackgroundColor #F5FAFE
skinparam ComponentBorderColor #2C3E50
skinparam ComponentBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageStyle folder
skinparam ActivityBorderColor #2C3E50
skinparam ActivityBackgroundColor #B3E5FC
skinparam ActivityDiamondBorderColor #2C3E50
skinparam ActivityDiamondBackgroundColor #FFF5B8
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

node "Host Machine / Demo Server (Docker Compose)" {
  node "Web Browser (Client & Admin)" <<device>> #FFF5B8 {
    component "HTML5 / CSS3 / Vanilla JS\n(Fetch API + EventSource SSE)" as Browser #FFF5B8
  }

  node "nckh-backend Container\n(Java 21 / Spring Boot 3.x)" <<executionEnvironment>> #81D4FA {
    artifact "NCKH-Backend.jar\n(Controllers, Managers, 6 Subsystems,\nTaskScheduler, Workers, Static UI)" as AppJar #B3E5FC
  }

  node "nckh-mysql Container\n(MySQL 8.0 InnoDB)" <<executionEnvironment>> #CFD8DC {
    database "nckh_db\n(27 Tables + Flyway V1/V2\n+ Audit Triggers)" as MySQL #CFD8DC
  }

  node "nckh-clamav Container\n(ClamAV clamd)" <<executionEnvironment>> #E0F2F1 {
    component "clamd :3310\n(EICAR Test Support)" as ClamAV #E0F2F1
  }

  node "nckh-file-storage\n(Docker Volume)" <<storage resource>> #CFD8DC {
    folder "/var/nckh/files" as Vol #CFD8DC
  }

  node "nckh-mailpit Container\n(Demo SMTP Server)" <<executionEnvironment>> #ECEFF1 {
    component "SMTP :1025\nWeb UI :8025" as Mailpit #ECEFF1
  }

  node "nckh-external-mock Container\n(WireMock / Spring Stub)" <<executionEnvironment>> #ECEFF1 {
    component "UniversityAPI Mock (:8091)\nFacultyAPI Mock (:8092)" as MockApi #ECEFF1
  }
}

Browser --> AppJar : HTTPS / JSON / SSE (:8080)
AppJar --> MySQL : JDBC / TCP (:3306)
AppJar --> ClamAV : TCP Stream (:3310)
AppJar --> Vol : File I/O (storageKey)
AppJar --> Mailpit : SMTP (:1025)
AppJar --> MockApi : REST / JSON (RestClient)
@enduml
```

### `demo_02_design_to_code_map.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam NodeBorderColor #2C3E50
skinparam NodeBackgroundColor #F5FAFE
skinparam ComponentBorderColor #2C3E50
skinparam ComponentBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageStyle folder
skinparam ActivityBorderColor #2C3E50
skinparam ActivityBackgroundColor #B3E5FC
skinparam ActivityDiamondBorderColor #2C3E50
skinparam ActivityDiamondBackgroundColor #FFF5B8
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

left to right direction
package "Design Architecture (As3)" {
  component "Presentation\n(19 Forms + 2 Ext)" as D_Pres #FFF5B8
  component "Application::Web API\n(11 ApiControllers + DTOs)" as D_Web #81D4FA
  component "Application\n(11 Managers / Coordinators)" as D_App #81D4FA
  component "Business Services::Domain\n(22 Entities + 18 Enums)" as D_Dom #B3E5FC
  component "Business Services::Persistence\n(6 *DB + 5 Tech Entities)" as D_Per #81D4FA
  component "ExternalSystemInterfaces\n(6 I*System) + 6 Subsystems" as D_Sub #E0F2F1
  component "Middleware::Security & Config\n(FilterChain, TokenStore, Clock)" as D_Mid #E1F5FE
}

package "Maven Source Tree (vn.edu.vnu.uet.nckh)" {
  folder "src/main/resources/static/\n(pages/, js/, css/)" as C_Pres #FFF5B8
  folder "api/controller/ & api/dto/\n(*ApiController.java)" as C_Web #81D4FA
  folder "service/\n(*Manager.java, Coordinator)" as C_App #81D4FA
  folder "domain/model/ & domain/enums/\n(@Entity JPA Classes)" as C_Dom #B3E5FC
  folder "persistence/\n(*DB.java + *JpaRepository)" as C_Per #81D4FA
  folder "subsystem/interfaces/ & impl/\n(university, faculty, notif,\nfilesec, scheduler, audit)" as C_Sub #E0F2F1
  folder "security/ & config/\n(SecurityConfig, Flyway V1/V2)" as C_Mid #E1F5FE
}

D_Pres ..> C_Pres : maps to
D_Web ..> C_Web : maps to
D_App ..> C_App : maps to
D_Dom ..> C_Dom : maps to
D_Per ..> C_Per : maps to
D_Sub ..> C_Sub : maps to
D_Mid ..> C_Mid : maps to
@enduml
```

### `demo_03_sprint_roadmap.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam NodeBorderColor #2C3E50
skinparam NodeBackgroundColor #F5FAFE
skinparam ComponentBorderColor #2C3E50
skinparam ComponentBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageStyle folder
skinparam ActivityBorderColor #2C3E50
skinparam ActivityBackgroundColor #B3E5FC
skinparam ActivityDiamondBorderColor #2C3E50
skinparam ActivityDiamondBackgroundColor #FFF5B8
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

start
:Phase 0 (Tuan 1 - 3 ngay): Khoi tao Repo, Spring Boot 3,\nDocker Compose (MySQL 8, ClamAV, Mailpit, WireMock),\nFlyway V1 (27 bang) & V2 (Seed Data);
:Phase 1 (Tuan 1-2 - 5 ngay): SecurityFilterChain, BCrypt,\nSessionTokenStore, LoginAttemptTracker, UC 2.1, UC 2.19,\nAuditLogSystem (Append-only + Masking);
fork
  :Phase 2A (Tuan 2 - 5 ngay): ResearchPeriod (UC 2.13),\nRegistrationShift (UC 2.15), Topic Proposal/Search/Approval\n(UC 2.2, 2.7, 2.10, 2.17 + isCoreLocked);
fork again
  :Phase 2B (Tuan 2-3 - 5 ngay): StudentProfile (UC 2.3 + UniAPI),\nTopicRegistration (UC 2.4 Idempotency + UC 2.8 Locking\nAccount->Topic + StudentPeriodMembership);
end fork
fork
  :Phase 3A (Tuan 3 - 5 ngay): FileSecurityAndStorageSystem\n(ClamAV fail-closed + SHA-256), ProgressReport (UC 2.5, 2.9),\nAppointment (UC 2.16, 2.18);
fork again
  :Phase 3B (Tuan 3-4 - 5 ngay): CouncilAssignment (UC 2.14),\nDefenseEvaluation (UC 2.11 @Version + Score Hide),\nGradeAppeal (UC 2.6, 2.12 - 7 ngay lam viec);
end fork
:Phase 4 (Tuan 4 - 5 ngay): NotificationSystem (Outbox + SSE + Mailpit),\nBackgroundJobSchedulerSystem + Startup Recovery B3,\nFacultyManagementSystem (Retry/Backoff) & 10 Demo E2E Scripts;
stop
@enduml
```

