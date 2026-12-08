# Baseline Log 05 — Tài liệu Xác định các Cơ chế Thiết kế & Khung nhìn Kiến trúc (Assignment 3)

> **Nguồn chuẩn hóa (Single Source of Truth):** `Tài liệu về xác định các cơ chế thiết kế.docx` — Nhóm 1 (ĐH Công nghệ - ĐHQGHN), Google Drive ID: `1V2vMcMdKlfCww4b6UEEQe5ZhrD4oUXTD` (đã đồng bộ 100% văn bản, 14 bảng biểu, 25 sơ đồ mục 2.4 tại `assignment 03/Thiết kế kiến trúc/diagrams-2.4/puml/` và 4 sơ đồ khung nhìn Mục 3–5).
> **Mục đích:** Cung cấp ngữ cảnh đầy đủ cho các agent/thành viên khi thực hiện các tài liệu và pha tiếp theo (**Thiết kế chi tiết: Use-Case Design, Subsystem Design, Class Design, Database Design; Tài liệu mô tả kiến trúc thực thi & phân tán; Cài đặt & Kiểm thử**) mà không phải đọc lại toàn bộ `.docx`/PNG.
> **Cập nhật gần nhất (2026-12-08):** Bổ sung cơ chế thứ 8 (**Phân tán — Mục `2.4.8`**, `Hình 2.4.8a`–`2.4.8b`, tổng 27 sơ đồ Mục `2.4`) theo chuẩn IBM/RUP (`Eg_08` + `Eg_10`), giữ nguyên vai trò áp dụng phân tán của *Tài liệu mô tả kiến trúc phân tán* (chi tiết xem [18-DISTRIBUTION-MECHANISM-2.4.8-CHANGELOG.md](18-DISTRIBUTION-MECHANISM-2.4.8-CHANGELOG.md)).

---

## 1. Thông tin chung & Quyết định kiến trúc đã chốt
- **Hệ thống:** Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) — Ứng dụng Web trực tuyến, Spring Boot (`NCKH-Backend.jar`, Java/Docker), MySQL 8.x InnoDB, Spring Security, Spring Data JPA/Hibernate, HikariCP, SSE, Spring Mail, Spring RestClient, ClamAV (`clamd`).
- **Quyết định tinh chỉnh quan trọng so với Report 1/2 (`R-01` → `R-13`):**
  - **Cập nhật `R-01` (Đăng nhập dựa trên `UserDB`, tách hoàn toàn khỏi `IUniversityDBSystem`):** Hệ thống đảm bảo toàn bộ thông tin tài khoản (`Account`, `AccountRole`, `Role`) đã được khởi tạo sẵn trong `UserDB` (mật khẩu lưu dạng `passwordHash` băm một chiều bằng `BCrypt`, tuyệt đối không lưu văn bản thuần). `AuthenticationManager` ủy quyền cho `AuthenticationProvider` (Spring Security + `UserDetailsService` + `BCrypt`) truy vấn `UserDB.findByUsername(username)` để xác thực trực tiếp trên CSDL nội bộ và gọi `UserDB.saveLoginAttemptState(account)` để quản lý đếm sai/khóa 30 phút. `IUniversityDBSystem` chỉ phục vụ `syncStudentAcademicInfo(studentCode : String) : StudentProfile` cho `StudentProfileManager` (UC 2.3). Đã loại bỏ `getAccountIdentity`, `AccountIdentityDTO` và `createAccount`.
  - **Cập nhật `R-02`:** Khóa tạm thời **30 phút** (cấu hình qua `SystemConfig`) sau **05 lần** đăng nhập sai trong **05 phút** theo tài khoản/IP; phát cảnh báo Admin trong **≤ 01 phút** qua `IAuditLogSystem` → `INotificationSystem`.
  - **Cập nhật `R-03`:** Quét mã độc **đồng bộ** trong `HttpRequestThread` qua `IFileSecurityAndStorageSystem` (`ClamAV/clamd`), chặn `.exe, .bat, .sh, .vbs, .cmd, .msi`, ngưỡng động qua `SystemConfig` (`5 MB` CV, `50 MB` loại khác), áp dụng bắt buộc cho 4 lớp điều khiển: `StudentProfileManager`, `ReportTrackingManager`, `TopicCatalogManager`, **`GradeAppealManager`**.
  - **Cập nhật `R-04`:** RBAC đa vai trò `Account` – `AccountRole` (`UNIQUE(accountId, roleId)`) – `Role`; thuộc tính học vụ SV (`studentCode, className, academicYear`) nằm ở `StudentProfile` (1–1 với `Account`); thuộc tính nhân sự GV/Hội đồng/Trưởng khoa/Admin (`lecturerCode, academicTitle, specialization, generalScheduleNote, expertiseArea, facultyName, termPeriod, adminLevel`) nằm ở hồ sơ mở rộng gắn `accountId`.
  - **Cập nhật `R-05` & `R-06`:** Ghi `AuditLog` bất biến (lưu ≥ 24 tháng, DB grants chỉ `INSERT`/`SELECT`) cho 100% sự kiện trọng yếu; Admin chỉ tra cứu chỉ đọc qua `retrieveAuditLogs(filter)` và bị che điểm số phía máy chủ qua `-maskScoreForAdmin(logs)`.
  - **Cập nhật `R-07` & `R-08`:** Phê duyệt SV khóa theo thứ tự cố định `Account (SV)` → `ResearchTopic` + `UNIQUE(studentId, periodId)` trên `StudentPeriodMembership`; bổ sung `-finalDefenseScore : float` trên `ResearchTopic` (lưu điểm trung bình khi 100% thành viên hội đồng đã chấm; ẩn với SV trước `resultPublishDate`).
  - **Cập nhật `R-09` & `R-10`:** Tệp lưu trên `FileStorage` theo `storageKey`, quản lý siêu dữ liệu qua `AttachmentMetadata` (`AttachmentDB`), không lộ URL công khai; thông báo tách `NotificationRecipient` (`UNIQUE(notificationId, accountId)`, lưu `readAt`, `deliveryStatus`) + Transactional Outbox (`OutboxEvent`).

---

## 2. Bảng ánh xạ Cơ chế Phân tích → Thiết kế → Cài đặt (Mục 2.1 – 2.3)

| Cơ chế phân tích | Cơ chế thiết kế | Cơ chế cài đặt |
| :--- | :--- | :--- |
| **Tính nhất quán** *(Persistence & Data Consistency)* | Relational Persistence; ORM; Data Access Layer; File Storage; Backup & Recovery | MySQL 8.x InnoDB, Spring Data JPA, Hibernate, Connector/J, `AttachmentDB`, `AttachmentMetadata`, kho tệp độc lập (`FileStorage`), full backup + binary log. |
| **Giao tiếp** *(Communication)* | Notification Service; Event-driven Processing; Transactional Outbox; Asynchronous Messaging | `NotificationSystem`, `NotificationRecipient`, `OutboxEvent` trên MySQL, worker (`NotificationWorker`), SSE, Spring Mail. |
| **Bảo mật** *(Security)* | Authentication; Session Management; RBAC; Object-level Authorization; Intrusion Detection; File Validation; Malware Scanning; Secure File Storage | Spring Security, opaque token phía server (`SessionTokenStore`), `Role`, `AccountRole`, HTTPS/TLS 1.3, `@PreAuthorize`, Spring `MultipartFile`, ClamAV (`clamd`). |
| **Giao dịch & đồng thời** | Declarative Transaction Management; Pessimistic/Optimistic Locking; Unique Constraint; Idempotency; Transaction Isolation | Spring `@Transactional`, `SELECT ... FOR UPDATE`, `UNIQUE`, `StudentPeriodMembership`, `@Version` trên `EvaluationRecord`. |
| **Tiến trình chạy ngầm** | Scheduled Jobs; Persistent Task Execution; Recovery Mechanism | `BackgroundJobSchedulerSystem`, `ScheduledJob`, Spring `TaskScheduler`, worker (`ScheduledJobHandler`), MySQL. |
| **Giao tiếp hệ thống ngoài** | Subsystem Proxy; Adapter; RESTful API Integration; Persistent Retry | `UniversityDBSystem`, `FacultyManagementSystem`, Spring `RestClient`, JSON/HTTPS, `FacultySyncTask`. |
| **Ghi nhật ký** | Audit Logging; Append-only Records; Controlled Read Access | `AuditLogSystem`, `AuditEvent`, `AuditLogFilter`, JPA `INSERT`, DB grants (`INSERT`/`SELECT`), kho lưu trữ được bảo vệ. |
| **Phân tán** *(Distribution)* | Thin Client; Web API (RESTful Request/Response); DTO Boundary; Server-Push Event Stream | HTML5/CSS3/JavaScript, `Fetch API`, `EventSource`, Spring Web MVC, Jackson (JSON), HTTPS/TLS 1.3, `SseEmitter`. |

---

## 3. Đặc tả chi tiết 8 Cơ chế Cài đặt (Mục 2.4 — Hợp đồng Lớp, Interface & Operation chuẩn)

> Tất cả 27 biểu đồ (`2.4.1a`–`2.4.8b`) đã được kiểm chứng đạt **0 lỗi** ở cả 4 cấp độ (**Class / Dependency / Operation / Reply**). Các phần tử `«role»` chung gồm 21 vai trò: `SecureClient`, `WebSecurity`, `SecuredOperation`, `FileClient`, `PersistencyClient`, `DBClass`, `PersistentClass`, `RecoveryOperator`, `TransactionClient`, `NotificationClient`, `NotificationDelivery`, `JobClient`, `ScheduledJobHandler`, `UniversityClient`, `FacultyClient`, `AuditClient`, `WebClient`, `WebApiEndpoint`, `RequestDTO`, `ResponseDTO`, `ApplicationManager`.

### 3.1. Bảo mật (`2.4.1` — Hình `2.4.1a`–`2.4.1e`)
- **Xác thực & Phiên (`2.4.1a`–`2.4.1c`):**
  - `SignInForm <<boundary>>`: `+login() : void`
  - `AuthenticationManager <<control>>`: `+login(username : String, password : String) : String`, `+logout(token : String) : void`, `-checkTemporaryLock(username : String, ip : String) : boolean`, `-validateAccessEligibility() : boolean`
  - `UserAccountManager <<control>>`: `+lockAccount(accountId : String, reason : String) : void`, `+updateRoles(accountId : String, roles : List<Role>) : void` → cập nhật `UserDB` và gọi ngay `SessionTokenStore.revokeByAccountId(accountId)`.
  - `AuthenticationProvider <<Interface>>`: `+authenticate(authentication : Authentication) : Authentication` (Spring Security + `UserDetailsService` + `BCrypt`, truy vấn `UserDB.findByUsername(username)` để đối chiếu `passwordHash` & trạng thái tài khoản, trả về `Authentication` chứa `accountId` & `roles`).
  - `SessionTokenStore <<framework>>`: `+createToken(accountId : String, roles : List<Role>) : String` (opaque token, TTL 30 phút không hoạt động, cookie `Secure/HttpOnly/SameSite`), `+validate(token : String) : SessionContext`, `+revoke(token : String) : void`, `+revokeByAccountId(accountId : String) : void`.
  - `WebSecurity <<role>>` (`SecurityFilterChain`): `+processRequest(request : HttpRequest) : HttpResponse`, `-establishSecurityContext(context : SessionContext) : void`, `-clearSecurityContext() : void` (luôn chạy trong `finally`).
  - `SecuredOperation <<role>>`: `+execute(resourceId : String) : Object`, `-authorize(context : SessionContext, resourceId : String) : boolean` (`@PreAuthorize` + object-level check), `-performBusinessOperation() : Object`.
  - `UserDB <<Persistence>>`: `+findByUsername(username : String) : Account`, `+saveLoginAttemptState(account : Account) : void`.
  - `Account <<entity>>`: `-accountId`, `-username`, `-passwordHash : String` (BCrypt), `-status : AccountStatusEnum`, `-failedLoginAttempts : int`, `-lockedUntil : DateTime`; quan hệ `1 — 0..*` `AccountRole` (`UNIQUE(accountId, roleId)`) `0..* — 1` `Role`. Toàn bộ tài khoản được đảm bảo khởi tạo sẵn trong `UserDB`.
  - Phiên lỗi (`401`), sai mật khẩu hoặc vượt quyền (`403`) ghi `AuditEvent` độc lập (`REQUIRES_NEW`).
- **Bảo mật tệp đính kèm (`2.4.1d`–`2.4.1e`):**
  - Lớp điều khiển gọi: `StudentProfileManager`, `ReportTrackingManager`, `TopicCatalogManager`, `GradeAppealManager`.
  - `IFileSecurityAndStorageSystem <<Interface>>` / `FileSecurityAndStorageSystem <<subsystem>>`:
    - `+uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata`
    - `+retrieveAttachment(fileId : String) : FileData`
    - Nội bộ: `-verifyFileExtensionAndSize(file, type)`, `-verifyObjectLevelAuthorization(fileId)`, `-scanMalware(stream)`, `-storeAttachment(file)`.
  - Luồng đồng bộ trong `HttpRequestThread`: `SystemConfig.getValue(...)` → kiểm tra đuôi/dung lượng → `ClamAV.scanStream(stream)` → nếu mã độc hoặc lỗi quét: ghi `IAuditLogSystem.recordImmutableLog(...) [REQUIRES_NEW]` + gửi `INotificationSystem.broadcastNotification(...)` cảnh báo Admin, không phát hành tệp → nếu sạch: `FileStorage.write(storageKey, data)` → `AttachmentDB.saveMetadata(meta)` + `IAuditLogSystem.recordImmutableLog(...)` trong business TX.
  - `AttachmentMetadata <<entity>>`: `fileId, storageKey, size, contentType, checksum, scanStatus, storageStatus, uploadedAt`.
  - `AttachmentDB <<Persistence>>`: `+saveMetadata(meta) : AttachmentMetadata`, `+findById(fileId) : AttachmentMetadata`, `+markUnavailable(fileId) : void`.
  - Tải xuống qua `retrieveAttachment(fileId)`: kiểm tra quyền mức đối tượng, không cung cấp URL công khai; đánh dấu `unavailable` nếu thiếu tệp vật lý sau restore.

### 3.2. Lưu trữ bền vững (`2.4.2` — Hình `2.4.2a`–`2.4.2g`)
- **Phân vùng 6 lớp Persistence + `DBManager`:**
  - `UserDB`: `Account`, `Role`, `AccountRole`, `StudentProfile`.
  - `ResearchTopicDB`: `ResearchPeriod`, `RegistrationShift`, `ResearchTopic`, `TopicRegistration`, `ProgressReport`, `StudentPeriodMembership`.
  - `EvaluationDB`: `CouncilAssignment`, `EvaluationRecord`, `GradeAppeal`.
  - `InteractionDB`: `Appointment`, `Notification`, `NotificationRecipient`.
  - `AdminDB`: `SystemErrorReport`, `AuditLog`, `SystemConfig`.
  - `AttachmentDB`: `AttachmentMetadata` (tham chiếu `FileStorage` qua `storageKey`).
  - Thực thể kỹ thuật bền vững trên MySQL: `ScheduledJob`, `FacultySyncTask`, `OutboxEvent`.
  - Hợp đồng DTO/enum (không tạo bảng): `FileData`, `AttachmentType`, `AuditEvent`, `AuditLogFilter`.
- **Hạ tầng ORM & Khởi tạo:** `PersistencyClient` → `TransactionInterceptor` → `PlatformTransactionManager` + `DBClass` → `JpaRepository` (`findById`, `save`, `delete`, `bindRepositoryProxies`) → `EntityManager` (`find`, `persist`, `remove`, `flush`) → `DataSource` (HikariCP: `initializeConnectionPool`, `getConnection`) → `MySQL` (InnoDB). `SpringBoot.initializePersistence()` khởi tạo `DataSource`, `EntityManagerFactory` (`initializeJpaAndHibernate`, `createEntityManager`) và `JpaRepository`.
- **Chính sách Xóa:** Dữ liệu nghiên cứu, điểm lịch sử và `AuditLog` không xóa vật lý (từ chối hoặc chuyển trạng thái mềm).
- **Sao lưu & Phục hồi (`BackupProcess`, `BackupStorage`, `RecoveryOperator`):**
  - Full backup MySQL `02:00` hằng ngày (`mysqldump --single-transaction`), binary log `≤ 15 phút`, kho tệp `≤ 24 giờ` tới `BackupStorage` (miền sự cố độc lập). Cấu hình khuyến nghị: `innodb_flush_log_at_trx_commit = 1`, `sync_binlog = 1`.
  - Sự cố Loại 1 (lỗi app, lưu trữ nguyên vẹn): **RPO = 0**, InnoDB crash recovery + `restartAppAndTriggerFallbackRecovery()`.
  - Sự cố Loại 2 (mất lưu trữ chính): **CSDL RPO ≤ 15 phút**, **Tệp RPO ≤ 24 giờ**, **RTO ≤ 02 giờ**. Sau phục hồi chạy `reconcileBusinessIntegrityAndAttachmentChecksums()`.

### 3.3. Quản lý giao dịch và đồng thời (`2.4.3` — Hình `2.4.3a`–`2.4.3d`)
- `TransactionClient` (`+executeOperation()`, `-retryInNewTransaction(boundedAttempts)`) → `TransactionInterceptor` (`+intercept()`) → `PlatformTransactionManager` (`getTransaction`, `commit`, `rollback`) + `DBClass` (`ResearchTopicDB`, `EvaluationDB`).
- `ResearchTopicDB`: `+lockStudentAndTopic(studentId, topicId) : ResearchTopic`, `+saveMembership(m : StudentPeriodMembership) : void`.
  - Thứ tự khóa cố định: `Account (SV)` → `ResearchTopic` (`SELECT ... FOR UPDATE`); ràng buộc `UNIQUE(studentId, periodId)` trên `StudentPeriodMembership`; đủ trần (`1–5 SV`) chuyển `FULL_QUOTA`, từ chối đơn chờ của đề tài & hủy đơn chờ khác của SV trong cùng đợt, ghi `AuditLog` + `OutboxEvent` trong cùng TX.
- `EvaluationDB`: `+lockEvaluationRound(topicId) : EvaluationState`, `+saveScoreWithVersionCheck(r : EvaluationRecord) : void`.
  - `UNIQUE(round, topicId, evaluatorId)`; khóa bản ghi điều phối lượt chấm; khi đạt **100%** thành viên được phân công mới tính điểm trung bình lưu `ResearchTopic.finalDefenseScore` và chuyển `EVALUATED`; ẩn điểm trước `resultPublishDate`; `@Version` trên `EvaluationRecord` chống ghi đè khi sửa điểm chưa chốt (`isFinalized = false`); phúc khảo tạo `EvaluationRecord` mới bảo toàn lịch sử.
- Không gửi Email hoặc gọi API hệ thống ngoài bên trong transaction đang giữ khóa nghiệp vụ.

### 3.4. Giao tiếp (`2.4.4` — Hình `2.4.4a`–`2.4.4b`)
- `INotificationSystem <<Interface>>` / `NotificationSystem <<subsystem>>`:
  - `+sendUserNotification(recipient : Account, notification : Notification) : void`
  - `+broadcastNotification(recipients : List<Account>, notification : Notification) : void`
  - `+revokeNotification(notification : Notification) : boolean`
  - `+markAsRead(recipient : Account, notification : Notification) : void`
- `InteractionDB`: `saveNotificationAndRecipients(...)`, `checkRevokedAndRecipientStatus(notificationId) : boolean`, `recordDeliveryStatus(recipient, status)`, `markRecipientRead(notificationId, accountId)`, `markRevoked(notificationId)`.
- `Notification <<entity>>` (`notificationId, title, content, isRevoked, sentAt`) `1 — 0..*` `NotificationRecipient <<entity>>` (`notificationId, accountId, readAt, deliveryStatus`, `UNIQUE(notificationId, accountId)`).
- `OutboxEvent <<entity>>` (`eventId, payload, status, retryCount, nextRetryAt`): lưu trong cùng business TX; `NotificationWorker <<worker>>` (`pollAndDispatchOutbox()`) chạy trên `AsyncWorkerThread` sau commit, claim nguyên tử, kiểm tra `isRevoked`, phân phối qua `NotificationDelivery.deliver(channel, event) : DeliveryResult` (SSE / JavaMailSender), lưu `retryCount`/`nextRetryAt` nếu lỗi tạm thời.
- `revokeNotification` ẩn trên Web và hủy Outbox chưa gửi (không cam kết thu hồi Email đã gửi rời SMTP). Khi SSE reconnect, client truy vấn bù từ dữ liệu bền vững.

### 3.5. Tiến trình chạy ngầm (`2.4.5` — Hình `2.4.5a`–`2.4.5b`)
- `IBackgroundJobSchedulerSystem <<Interface>>` / `BackgroundJobSchedulerSystem <<subsystem>>`:
  - `+schedulePhaseGateJobs(period : ResearchPeriod) : void` *(lớp gọi: `ScheduleAndCouncilManager`, `≤ 01 phút`, gồm hạn phúc khảo 07 ngày làm việc)*
  - `+scheduleShiftJobs(shift : RegistrationShift) : void` *(lớp gọi: `RegistrationShiftManager`; sửa/hủy tăng `scheduleVersion`)*
  - `+scheduleAppointmentReminder(appointment : Appointment) : void` *(lớp gọi: `AppointmentCoordinator`, nhắc trước 30 phút)*
  - `+cancelAppointmentReminder(appointment : Appointment) : void` *(lớp gọi: `AppointmentCoordinator`)*
  - `+scheduleReportDeadlineJob(period : ResearchPeriod) : void` *(lớp gọi: `ScheduleAndCouncilManager`, nội bộ `-markOverdueReports(periodId)`)*
  - `+executeFallbackRecovery() : void` *(lớp gọi: `SpringBoot` startup lifecycle, phục hồi 100% job đến hạn bị lỡ hoặc `RUNNING` gián đoạn)*
- `ScheduledJob <<entity>>`: đúng **8 thuộc tính** (`jobId, jobType, targetId, scheduledAt, status, retryCount, nextRetryAt, scheduleVersion`); operations: `persist`, `resetInterruptedOrMissedDueJobs`, `findDueJobs`, `atomicClaim`, `updateStatus`, `saveRetryState`.
- `TaskScheduler` (`pollDueJobs()`) trên `TaskSchedulerThread` quét `findDueJobs(now)` và điều phối sang `ScheduledJobHandler` trên `AsyncWorkerThread`.
- `ScheduledJobHandler` (dịch vụ dùng chung tầng Business Services, **không gọi ngược lên Application Managers**): `execute(job)` → `atomicClaim(PENDING -> RUNNING)` → `-verifyTargetStateAndVersion(job)` (nếu hủy/lỗi thời → `SKIPPED`) → `-applyBusinessStateChange(job)` → gọi có điều kiện `INotificationSystem` / `IFacultyManagementSystem` / `IAuditLogSystem` → commit `DONE` (nếu lỗi: rollback business TX, lưu `saveRetryState` trong `REQUIRES_NEW`). Quy tắc thời hạn luôn đối chiếu đồng hồ máy chủ.

### 3.6. Giao tiếp hệ thống ngoài (`2.4.6` — Hình `2.4.6a`–`2.4.6c`)
- **Cụm Nhà trường (Read-only REST/HTTPS):**
  - `UniversityClient` (`StudentProfileManager`) → `IUniversityDBSystem` / `UniversityDBSystem`: `+syncStudentAcademicInfo(studentCode : String) : StudentProfile` → `UniversityAPI` (`GET /students/{studentCode}/academic` qua Spring `RestClient`).
  - Khi hợp lệ: `UserDB.updateReadOnlyAcademicFields(profile)` cập nhật chỉ các trường học vụ chỉ đọc (GPA, CPA, lớp, khóa học) trong local TX, không ghi đè dữ liệu tự khai báo; timeout/404 giữ nguyên hồ sơ cũ. Tuyệt đối không ghi sang `UniversityAPI`.
- **Cụm Khoa (Asynchronous Persistent Sync):**
  - `FacultyClient` (`ScheduledJobHandler` khi đóng ca tự động, hoặc `RegistrationShiftManager` khi đóng ca thủ công/retry) → `IFacultyManagementSystem` / `FacultyManagementSystem`:
    - `+exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String` (cố định `approvedPayload`, sinh `idempotencyKey`, lưu `FacultySyncTask` trong cùng TX đóng ca)
    - `+retrySync(taskId : String) : void` (đưa lại tác vụ vào hàng đợi với nguyên `approvedPayload` & `idempotencyKey` ban đầu)
  - `FacultySyncTask <<entity>>`: `taskId, shiftId, approvedPayload, status, retryCount, nextRetryAt, idempotencyKey`.
  - `FacultySyncWorker <<worker>>` (`processPendingSyncTasks()` trên `AsyncWorkerThread` ngoài khóa nghiệp vụ): claim nguyên tử → `POST /faculty/sync` (HTTPS) → `200 OK` (`COMPLETED`), lỗi mạng/`5xx` (lưu `retryCount`, `nextRetryAt`), lỗi hợp đồng `4xx` (`FAILED_INTERVENTION_REQUIRED`).

### 3.7. Ghi nhật ký (`2.4.7` — Hình `2.4.7a`–`2.4.7b`)
- `IAuditLogSystem <<Interface>>` / `AuditLogSystem <<subsystem>>`:
  - `+recordImmutableLog(event : AuditEvent) : AuditLog`
  - `+retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>`
  - Nội bộ: `-maskScoreForAdmin(logs : List<AuditLog>) : List<AuditLog>`
- `AuditEvent <<DTO>>` & `AuditLog <<entity>>`: `logId` (trên entity), `actorType (USER, SYSTEM, UNAUTHENTICATED)`, `actorId`, `username`, `activeRole`, `action`, `targetType`, `targetId`, `oldValue`, `newValue`, `outcome`, `ipAddress`, `timestamp`. Không lưu mật khẩu/opaque token.
- `AdminDB`: `+insertAuditLog(log : AuditLog) : AuditLog`, `+findAuditLogs(filter : AuditLogFilter) : List<AuditLog>` (DB grants chỉ `INSERT` & `SELECT`; lưu ≥ 24 tháng).
- **3 kịch bản chuẩn (`2.4.7b`):**
  1. Thay đổi nghiệp vụ hợp lệ: `Propagation.REQUIRED` (cùng TX, lỗi audit → rollback TX).
  2. Xác thực thất bại / vượt quyền / thao tác từ chối: `Propagation.REQUIRES_NEW` (TX độc lập) + gửi cảnh báo an ninh nghiêm trọng cho Admin qua `INotificationSystem`.
  3. Admin tra cứu chỉ đọc: `retrieveAuditLogs(filter)` → `AdminDB.findAuditLogs(filter)` → `-maskScoreForAdmin(logs)`.

### 3.8. Phân tán (`2.4.8` — Hình `2.4.8a`–`2.4.8b`)
- **Kiến trúc Web Thin Client – Fat Server (same-origin, không dùng Java RMI hay `ServiceRegistry`):**
  - `WebClient <<role>>` (21 Form/View HTML5/CSS3/JS): `+invokeEndpoint(url, request : RequestDTO) : ResponseDTO`, `+subscribeEvents(streamUrl) : void`.
  - `FetchAPI <<framework>>`: `+fetch(url, payload) : HttpResponse` (HTTPS/TLS 1.3, JSON hoặc `multipart/form-data`, cookie phiên).
  - `EventSource <<framework>>`: `+connect(streamUrl) : void`, `+reconnect() : void` (kênh đẩy SSE một chiều).
  - `WebSecurity <<role>>` (`2.4.1`): `+processRequest(request : HttpRequest) : HttpResponse` (xác thực phiên & CSRF; trả `401` khi phiên không hợp lệ).
  - `SpringWebMVC <<framework>>` (`Middleware::Web Transport & JSON`): `+routeRequest(request) : HttpResponse`, `+registerEmitter(accountId, emitter) : void`, `+handleError(ex) : HttpResponse`.
  - `JacksonSerializer <<framework>>`: `+deserialize(json, type) : RequestDTO`, `+serialize(dto) : String`.
  - `WebApiEndpoint <<role>>` (`Application::Web API`): `+handleRequest(request : RequestDTO) : ResponseDTO`, `+openEventStream(context : SessionContext) : SseEmitter`, `-mapToResponseDTO(result) : ResponseDTO`. Tách biệt hợp đồng DTO tại biên, không tuần tự hóa trực tiếp JPA Entity.
  - `ApplicationManager <<role>>` (11 lớp Manager/Coordinator): `+executeUseCase(input) : Object`.
- **2 kịch bản chuẩn (`2.4.8b`):**
  1. Đồng bộ Request/Response (HTTPS/JSON): `WebClient` → `FetchAPI` → `WebSecurity` → `SpringWebMVC` → `JacksonSerializer.deserialize` → `WebApiEndpoint` → `ApplicationManager` → `mapToResponseDTO` → `JacksonSerializer.serialize` (`200 OK`) hoặc `handleError(ex)` (`400 / 403 / 409 / 500`).
  2. Đẩy sự kiện SSE & kết nối lại: `WebClient` → `EventSource` → `WebSecurity` → `SpringWebMVC` → `WebApiEndpoint.openEventStream` → `registerEmitter` (`text/event-stream`); khi rớt mạng trong phiên hợp lệ: `EventSource.reconnect()` + `FetchAPI.fetch(missedNotificationsUrl)` truy vấn bù chống trùng theo ID.
- **Liên kết sang *Tài liệu mô tả kiến trúc phân tán*:** Mục `2.4.8` chuẩn hóa mẫu giao tiếp Client–Server; khi áp dụng ở bước *Describe Distribution*, mô hình gói bổ sung `Application::Web API` và `Middleware::Web Transport & JSON` (xem chi tiết tại `18-DISTRIBUTION-MECHANISM-2.4.8-CHANGELOG.md`).

---

## 4. Khung nhìn Logic — Kiến trúc 4 tầng & Phụ thuộc Gói (Mục 3 — Hình `3.1` & `3.2`)
- **4 tầng kiến trúc (Hình `3.1`):**
  1. `<<layer>> Presentation` (Client Side) — **21 lớp Form/View** → phụ thuộc `Application`.
  2. `<<layer>> Application` (Server Side) — **6 gói hoạt động, 11 lớp Manager/Coordinator** → phụ thuộc `Business Services` **VÀ** phụ thuộc có chủ ý trực tiếp xuống `Middleware` (chỉ 2 gói: `Security Framework` cho `@PreAuthorize` và `ORM & RDBMS Driver` cho `@Transactional`). **Không** phụ thuộc trực tiếp vào 6 `<<subsystem>>`.
  3. `<<layer>> Business Services` (Server Side) → phụ thuộc `Middleware`:
     - `Domain` (6 gói con: `User`, `ResearchTopic`, `Interaction`, `Evaluation`, `Admin`, `Attachment` — **20 lớp thực thể thiết kế**).
     - `ExternalSystemInterfaces` (**6 interface** + các DTO/enum).
     - `Persistence` (`DBManager`, **6 lớp `*DB`**, `OutboxEvent`, `ScheduledJob`, `FacultySyncTask`) → phụ thuộc `ORM & RDBMS Driver`.
     - **6 `<<subsystem>>`** hiện thực `ExternalSystemInterfaces`: `UniversityDBSystem`, `BackgroundJobSchedulerSystem`, `NotificationSystem`, `AuditLogSystem`, `FacultyManagementSystem`, `FileSecurityAndStorageSystem`.
  4. `<<layer>> Middleware` (Server Side) — **5 gói**:
     - `Security Framework` (dùng bởi `Application`, `FileSecurityAndStorageSystem`, `AuditLogSystem`)
     - `HTTP & Mail Client` (dùng bởi `UniversityDBSystem`, `FacultyManagementSystem`, `NotificationSystem`)
     - `File Storage & Malware Scanner Engine` (dùng bởi `FileSecurityAndStorageSystem`)
     - `Scheduler & Async Execution Engine` (dùng bởi `BackgroundJobSchedulerSystem`, `NotificationSystem`)
     - `ORM & RDBMS Driver` (dùng bởi `Persistence`, `Application`)

---

## 5. Khung nhìn Tiến trình & Ánh xạ Phần tử (Mục 4 — Hình `4.1`)
- **6 tiến trình (`<<process>>`) & 3 nhóm luồng (`<<thread>>`):**
  - `ClientBrowserProcess` (18 Form/View của SV, GV, Hội đồng, Trưởng khoa + `SignInForm`) — HTTPS / SSE → `ApplicationServerProcess`.
  - `AdminBrowserProcess` (`SignInForm`, `UserAccountManagementForm`, `RegistrationShiftManagementForm`, `SystemConfigAndErrorForm`) — HTTPS / SSE → `ApplicationServerProcess`.
  - `ApplicationServerProcess` (composition 1 → `1..* HttpRequestThread`, `0..* TaskSchedulerThread`, `0..* AsyncWorkerThread`; `TaskSchedulerThread --dispatches--> AsyncWorkerThread`):
    - **11 Manager/Coordinator:** đều chạy trên `HttpRequestThread`.
    - **6 Subsystem:** `UniversityDBSystem`, `FileSecurityAndStorageSystem` (`HttpRequestThread`); `FacultyManagementSystem`, `NotificationSystem`, `AuditLogSystem` (`HttpRequestThread`, `AsyncWorkerThread`); `BackgroundJobSchedulerSystem` (`HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread`).
    - **Thành phần kỹ thuật:** `SecurityFilterChain`, `UserDetailsService` (`HttpRequestThread`); `SessionTokenStore`, `SSE Publisher` (`ApplicationServerProcess`); `TaskScheduler` (`TaskSchedulerThread`); `ScheduledJobHandler`, `NotificationWorker`, `JavaMailSender` (`AsyncWorkerThread`); `Spring RestClient` (`HttpRequestThread`, `AsyncWorkerThread`).
  - `MySQLServerProcess` (JDBC từ `ApplicationServerProcess`, Backup/Restore từ `BackupProcess`).
  - `ClamAVProcess` (`clamd` từ `ApplicationServerProcess`).
  - `BackupProcess` (lịch độc lập sao lưu CSDL, binary log & kho tệp).

---

## 6. Khung nhìn Triển khai (Mục 5 — Hình `5.1`)
| Node / Môi trường | Stereotype / Artifact | Tiến trình / Vai trò | Kết nối chính |
| :--- | :--- | :--- | :--- |
| **Client Node** | `<<device>>` / `Web Browser` | `ClientBrowserProcess` | HTTPS/TLS 1.3 + SSE → Application Server |
| **Administrator Workstation Node** | `<<device>>` / `Web Browser` | `AdminBrowserProcess` | HTTPS/TLS 1.3 + SSE → Application Server |
| **Application Server Node** | `<<device>>` / `Docker / Java JVM` / `NCKH-Backend.jar` | `ApplicationServerProcess` (`HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread`) | JDBC/TCP → DB; File I/O → File Storage; `clamd` → Malware Scanner; REST/HTTPS → University & Faculty; SMTP/TLS → Mail Server |
| **Internal Database Node** | `<<node>>` / `MySQL 8.x InnoDB` | `MySQLServerProcess` | JDBC/TCP từ App Server; Backup/Restore từ Backup Execution |
| **File Storage Node** | `<<storage resource>>` (`Persistent Volume`) | Lưu tệp sạch theo `storageKey` | File I/O từ App Server; Backup/Restore từ Backup Execution |
| **Malware Scanner Node** | `<<executionEnvironment>>` / `ClamAV / clamd` | `ClamAVProcess` | `clamd` từ App Server; Daily update ← Malware Signature Feed |
| **Backup Execution Environment** | `<<executionEnvironment>>` / `Backup Tools / Scripts` | `BackupProcess` | Backup/Restore ↔ DB & File Storage; Secure storage access → Backup Storage |
| **Backup Storage Node** | `<<storage resource>>` (`Independent Storage`) | Kho full backup, binlog, file archive | Miền sự cố độc lập với dữ liệu chính |
| **4 Hệ thống ngoài** | `<<external system>>` | `University DB System Node` (REST API mock: Read-only academic data), `Faculty Management System Node` (Integration API), `Mail Server Node` (SMTP/TLS), `Malware Signature Feed` | Tích hợp từ App Server / Malware Scanner |
