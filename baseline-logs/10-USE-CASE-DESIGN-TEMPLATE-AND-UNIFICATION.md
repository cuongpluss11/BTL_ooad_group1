# Baseline Log 10 — Bản mẫu Tài liệu Thiết kế Ca sử dụng (Use-Case Design) & Hợp nhất Mô hình (Assignment 3 — v1.2)

> **Tài liệu đích:** `Thiết kế ca sử dụng` (Google Drive ID: `17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU`, bản mẫu cập nhật `1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS`, Nhóm 1 — ĐH Công nghệ, ĐHQGHN).
> **Phiên bản:** `v1.2` (`05/12/2026`) — đã hoàn thiện toàn bộ các điểm rà soát `P1`/`P2` theo Rubric 4,5 điểm (`Danh_gia_Use_Case_Design_theo_rubric.docx`): chốt chữ ký canonical giữa Sequence ↔ VOPC ↔ Bảng 3.1–3.2, sửa chiều phụ thuộc `SecurityFilterChain`, tách `LoginOutcome`/`AuthResultDTO`, bổ sung `LoginAttemptTracker` & thu hồi phiên trong cùng TX DB, thống nhất enum `GUIDANCE_DOC`, bổ sung nhánh hủy ca (UC 2.15) & mở khóa/bảo vệ Admin duy nhất (UC 2.19), khóa đọc lại trạng thái trước ghi (UC 2.4, 2.6, 2.8, 2.10, 2.11, 2.12, 2.14, 2.15, 2.17, 2.18), kiểm tra membership/GVHD (UC 2.16) và nâng cấp Mục 3 Hợp nhất.

---

## 1. Khung Bản mẫu Tài liệu `Thiết kế ca sử dụng`

```text
Trang bìa & Mục lục & Lịch sử sửa đổi (v1.0 -> v1.1 -> v1.2)
1. Giới thiệu
   1.1. Mục đích
   1.2. Đối tượng dự kiến và đề xuất cách đọc
   1.3. Phạm vi dự án (19 ca sử dụng tiêu biểu; làm rõ 2 Form/View ngoài phạm vi 19 UC)
   1.4. Tài liệu tham khảo
   1.5. Phương pháp, quy ước thiết kế ca sử dụng & Ma trận 19 ca sử dụng
        1.5.1. Quy ước mô hình hóa UML & PlantUML bắt buộc
        1.5.2. Mẫu tương tác bảo mật dùng chung (Protected HTTP Request)
        1.5.3. Ma trận ánh xạ và lộ trình tích hợp 19 ca sử dụng tiêu biểu
2. Thiết kế hiện thực hóa 19 ca sử dụng theo từng bước tích hợp (2.1 -> 2.19)
3. Hợp nhất lớp, hệ thống con và phụ thuộc gói (Unify Classes and Subsystems)
   3.1. Bảng hợp nhất chữ ký canonical (Web API Controller, Manager, Persistence & DTO biên)
   3.2. Biểu đồ lớp thiết kế hợp nhất từ 19 VOPC (Consolidated Design Class Diagram)
   3.3. Biểu đồ phụ thuộc gói và Ma trận phụ thuộc có căn cứ lớp
   3.4. Đánh giá kiểm chuẩn Use-Case Design dựa trên bằng chứng (Checkpoints)
Phụ lục: Danh mục hình ảnh biểu đồ thiết kế
```

---

## 2. Quy ước Mô hình hóa UML & PlantUML Bắt buộc (Mục 1.5.1 & 1.5.2)

### 2.1. Quy ước mô hình hóa UML & PlantUML bắt buộc

Trong tài liệu này, nhóm cụ thể hóa **5 hoạt động cốt lõi của Use-Case Design theo Lecture 11 (slide 5)** (*Describe interaction among design objects*, *Simplify sequence diagrams using subsystems*, *Describe persistence-related behavior*, *Refine the flow of events description*, *Unify classes and subsystems*) thành **5 lượt tích hợp tăng dần** (*Giao diện hệ thống con → Bảo mật → Lưu trữ bền vững & Giao dịch/Đồng thời → Phân tán Web API/DTO → Thiết kế cuối cùng tích hợp tất cả*), tuân thủ 8 quy ước bắt buộc sau:

| # | Quy tắc bắt buộc | Cơ sở tham chiếu | Cách áp dụng trong toàn bộ bộ PlantUML `10a`–`10d` |
| :-: | :--- | :--- | :--- |
| **Q1** | **Bỏ toàn bộ stereotype phân tích** (`<<boundary>>`, `<<control>>`, `<<entity>>`) | Comment Google Doc `"chú ý bỏ các stereotype"` + `rut_kinh_nghiem.md` | Lớp thiết kế không mang stereotype phân tích; chỉ giữ `<<Interface>>` cho 6 giao diện hệ thống con và nhãn gói `(from ...)` trên VOPC. |
| **Q2** | **Đối tượng trên Sequence Diagram có dấu hai chấm `:` trước tên lớp** | `rut_kinh_nghiem.md` + `Eg_11` | Khai báo `":SignInForm"`, `":AuthenticationManager"`, `":UserDB"`, `":IAuditLogSystem"`... (trừ `actor`). |
| **Q3** | **Subsystem chỉ biểu diễn bằng Interface; KHÔNG vẽ mũi tên đi ra từ Interface** | Lecture 11 Slide 11, 27, 44 | Chỉ gọi vào 6 `<<Interface>>` (`I*System`); mũi tên đứt nét trả kết quả không phải lời gọi đi ra; chi tiết bên trong (MySQL/ClamAV/SMTP/worker) để sang *Subsystem Design*. |
| **Q4** | **KHÔNG đưa lớp `Database` / `MySQL` trực tiếp vào Use-Case Design** | `rut_kinh_nghiem.md` + `Eg_11` | Mọi thao tác đọc/ghi đi qua 5 lớp Persistence trực tiếp (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`); riêng `AttachmentDB` được đóng gói bên trong `FileSecurityAndStorageSystem` (*Subsystem Design*). |
| **Q5** | **Chữ ký `camelCase` đồng nhất tuyệt đối giữa Sequence ↔ VOPC ↔ Bảng 3.1–3.2** | Rubric Review `P1` | Bỏ `// responsibility()`. Tên hàm, số/kiểu tham số, kiểu trả về khớp 1-1. Hàm trả `void` không đặt tên biến kết quả giả trên mũi tên trả về (`--> : void`). |
| **Q6** | **Phân tán theo Web API (`DA`), KHÔNG dùng `java.rmi`; giữ đúng chiều phụ thuộc tầng** | `DA` Mục 2.2 + Rubric Review `P1` | Trình duyệt HTML5/CSS3/JS (`*Form`) gửi `Fetch API` HTTPS/JSON hoặc `multipart/form-data` tới `*ApiController`. Trên VOPC, **không** vẽ association ngược `SecurityFilterChain --> *ApiController` (vi phạm chiều `Middleware → Application`); biểu diễn `*ApiController ..> SecurityFilterChain : protected by` và không đặt bội số trên mũi tên dependency (`..>`). |
| **Q7** | **Tách biệt DTO biên (`Web API`) với truy vấn/thực thể (`Business Services`)** | Rubric Review `P2` | `*DB` chỉ nhận tiêu chí truy vấn thuộc `Business Services` (`TopicSearchCriteria`, `AccountFilter`) và trả thực thể/trang thực thể (`Page<ResearchTopic>`, `Page<Account>`); Manager/Controller ánh xạ sang DTO biên (`TopicSummaryDTO`, `AuthResultDTO`), tuyệt đối không tuần tự hóa `passwordHash` hoặc `finalDefenseScore` trước `resultPublishDate`. |
| **Q8** | **Kiểm tra trạng thái & quyền dưới khóa; tuân thủ `R-01`–`R-13`, `A1`–`A4`, `B2`–`B4`** | `DE`, `DM`, `RT`, `DA` + Rubric Review `P1` | Mọi đường cập nhật cùng tài nguyên dùng chung giao thức khóa/phiên bản (`SELECT ... FOR UPDATE` + `refresh`, `@Version`, `UNIQUE`); enum `AttachmentType` chuẩn gồm `CV`, `PROGRESS_REPORT`, `GUIDANCE_DOC`, `APPEAL_EVIDENCE`; kiểm tra liên kết `fileId` thuộc đúng đối tượng khi tải tệp (`401/403/404`). |

### 2.2. Mẫu tương tác bảo mật dùng chung (`Protected HTTP Request`)

Để tránh lặp lại cơ học các nhánh `401 Unauthorized` / `403 CSRF Invalid` / `403 Forbidden (RBAC)` trên hàng trăm khung nhìn mà vẫn đảm bảo chặt chẽ ngữ nghĩa bảo mật, tất cả các yêu cầu HTTP tới endpoint yêu cầu xác thực trong Mục 2 đều đi qua cơ chế chuẩn sau:
1. Trình duyệt gửi yêu cầu HTTPS kèm cookie `NCKH_SESSION` (`HttpOnly; Secure; SameSite=Lax`) và header `X-CSRF-TOKEN` (đối với `POST`/`PUT`/`PATCH`/`DELETE`).
2. `SecurityFilterChain` xác thực CSRF token và gọi `SessionTokenStore.validate(opaqueToken)` (truy vấn bảng phiên MySQL kèm kiểm tra trạng thái `ACTIVE`, vai trò hiệu lực hiện hành và chính sách 30 phút không hoạt động — *sliding idle timeout*, cập nhật `lastAccessedAt` khi hợp lệ).
3. Nếu phiên hết hạn/bị thu hồi → trả ngay `HTTP 401 Unauthorized`; nếu CSRF không hợp lệ hoặc vai trò không thỏa `@PreAuthorize(...)` → ghi `IAuditLogSystem.recordImmutableLog(...)` (`Propagation.REQUIRES_NEW`) và trả ngay `HTTP 403 Forbidden`.
4. Nếu hợp lệ → thiết lập `SecurityContext` cho luồng `HttpRequestThread`, chuyển tiếp runtime qua `DispatcherServlet` tới `*ApiController` tương ứng và luôn gọi `clearSecurityContext()` trong khối `finally`.

---

## 3. Ma trận Ánh xạ & Lộ trình Tích hợp cho 19 Ca sử dụng Tiêu biểu (Mục 1.5.3)

| UC | Tên Ca sử dụng | Tác nhân | Boundary (`Presentation`) | Web API (`Application::Web API`) | Control (`Application`) | Persistence (`*DB`) | Subsystem Interfaces (`I*System`) | Cơ chế tích hợp trọng tâm | File Log |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :-: |
| **2.1** | Đăng nhập | Mọi người dùng | `SignInForm` | `AuthApiController` | `AuthenticationManager` | `UserDB` | `IAuditLogSystem` | `AuthenticationProvider (BCrypt)`, `LoginAttemptTracker` (đếm IP/username khi Account không tồn tại), `SessionTokenStore` (MySQL 30p sliding), tách `LoginOutcome` vs `AuthResultDTO`, `REQUIRES_NEW`, `401` lỗi chung, SSE sau đăng nhập (`R-01`, `R-02`) | `10a` |
| **2.2** | Tra cứu đề tài | Mọi người dùng | `TopicSearchForm` | `TopicCatalogApiController` | `TopicCatalogManager` | `ResearchTopicDB`, `UserDB` | `IFileSecurityAndStorageSystem` | Lọc công khai chỉ đề tài đã duyệt, ẩn `finalDefenseScore` trước `resultPublishDate`, `Page<ResearchTopic>` → `Page<TopicSummaryDTO>`, tải tệp kiểm tra `fileId` thuộc `topicId` + `401/403/404` (`B4`) | `10a` |
| **2.3** | Quản lý hồ sơ cá nhân | Sinh viên | `StudentProfileForm` | `StudentProfileApiController` | `StudentProfileManager` | `UserDB` | `IUniversityDBSystem`, `IFileSecurityAndStorageSystem`, `IAuditLogSystem` | Tách `GET` chỉ đọc và `POST /sync` đồng bộ (REST ngoài TX, local TX chỉ ghi trường học vụ hợp lệ), quét `CV` ≤ 5 MB đồng bộ fail-closed + dọn tệp mồ côi khi rollback (`R-03`, `B4`) | `10a` |
| **2.4** | Đăng ký đề tài | Sinh viên | `TopicRegistrationForm` | `TopicRegistrationApiController` | `TopicRegistrationManager` | `ResearchTopicDB`, `UserDB` | `INotificationSystem`, `IAuditLogSystem` | `Idempotency-Key` phạm vi `(studentId, operation, key)` + `UNIQUE` + so khớp `topicId`, khóa/đọc trạng thái ca & đề tài phối hợp UC 2.8 & 2.15, Outbox + Audit cùng TX | `10a` |
| **2.5** | Nộp báo cáo | Sinh viên | `ReportSubmissionForm` | `ProgressReportApiController` | `ReportTrackingManager` | `ResearchTopicDB` | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem` | Kiểm tra `reportType`/mốc, quyền thành viên & giờ server gắn `ON_TIME`/`LATE`, quét `PROGRESS_REPORT` ≤ 50 MB đồng bộ fail-closed + dọn tệp mồ côi khi rollback (`R-03`) | `10a` |
| **2.6** | Khiếu nại điểm | Sinh viên | `GradeAppealSubmissionForm` | `GradeAppealApiController` | `GradeAppealManager` | `EvaluationDB`, `ResearchTopicDB` | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem` | Khóa `ResearchTopic` chống tạo 2 đơn đồng thời (`UNIQUE(topicId)` đang mở), kiểm tra đã công bố + cửa sổ 7 ngày làm việc + thành viên nhóm, quét `APPEAL_EVIDENCE` (`R-03`, `R-05`) | `10b` |
| **2.7** | Đề xuất đề tài nghiên cứu | Giảng viên | `TopicProposalForm` | `TopicCatalogApiController` | `TopicCatalogManager` | `ResearchTopicDB`, `UserDB` | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem` | Kiểm tra đợt mở theo giờ server & chỉ tiêu `1–5 SV`, quét tệp **`GUIDANCE_DOC`** (`DE 2.4.2`), lưu `PENDING_APPROVAL` + thông báo Hội đồng + Audit cùng TX (`R-05`) | `10b` |
| **2.8** | Phê duyệt sinh viên | Giảng viên | `ApplicantApprovalForm` | `TopicRegistrationApiController` | `TopicRegistrationManager` | `ResearchTopicDB` | `INotificationSystem`, `IAuditLogSystem` | Khóa bi quan thứ tự `Account(SV) → ResearchTopic` + `refresh` (`B2`), **đọc lại & kiểm tra `reg.status == PENDING`, quyền GVHD, ca/đợt hợp lệ**, `StudentPeriodMembership` `UNIQUE(studentId, periodId)` (`R-07`), nhánh từ chối có khóa & kiểm tra trạng thái, `FULL_QUOTA` + thông báo đơn bị hủy | `10b` |
| **2.9** | Theo dõi báo cáo | Giảng viên | `ReportTrackingForm` | `ProgressReportApiController` | `ReportTrackingManager` | `ResearchTopicDB` | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem` | Kiểm tra quyền GVHD + liên kết `fileId` thuộc `reportId` (`403/404`), kiểm tra trạng thái cho phép sửa điểm quá trình, chống nhắc hạn trùng lặp (cooldown), bảo toàn lịch sử + Audit | `10b` |
| **2.10** | Phê duyệt đề tài | Hội đồng khoa | `TopicApprovalForm` | `EvaluationApiController` | `CouncilEvaluationManager` | `ResearchTopicDB` | `INotificationSystem`, `IAuditLogSystem` | Khóa `ResearchTopic` (`findTopicByIdForUpdate`) kiểm tra `PENDING_APPROVAL` & chống tự duyệt dưới khóa đảm bảo duy nhất 1 kết quả cuối, khóa trường cốt lõi `isCoreLocked = true` + Audit + thông báo | `10b` |
| **2.11** | Đánh giá đề tài | Hội đồng khoa | `DefenseEvaluationForm` | `EvaluationApiController` | `CouncilEvaluationManager` | `EvaluationDB`, `ResearchTopicDB` | `IFileSecurityAndStorageSystem`, `IAuditLogSystem` | **Khóa `lockEvaluationRound(topicId)` TRƯỚC** rồi mới đọc phân công & trạng thái dưới khóa, `@Version` theo `dto.version` + `flush()`, tổng hợp `finalDefenseScore` khi đủ 100% thành viên hợp lệ duy nhất, ẩn điểm trước `resultPublishDate`, tải báo cáo kiểm tra `fileId` thuộc `topicId` (`R-08`, `B2`, `B4`) | `10c` |
| **2.12** | Phúc khảo | Hội đồng khoa | `AppealResolutionForm` | `GradeAppealApiController` | `GradeAppealManager` | `EvaluationDB`, `ResearchTopicDB` | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem` | Khóa `GradeAppeal` (`findAppealByIdForUpdate`), kiểm tra hội đồng phúc khảo & `fileId` thuộc `appealId`, tạo `EvaluationRecord (APPEAL)` mới giữ nguyên điểm cũ; **hỗ trợ quy tắc tổng hợp nhiều thành viên hội đồng phúc khảo** trước khi chuyển `RESOLVED` | `10c` |
| **2.13** | Lên lịch trình các đợt NCKH | Trưởng khoa | `PeriodScheduleForm` | `ScheduleAndCouncilApiController` | `ScheduleAndCouncilManager` | `ResearchTopicDB` | `IBackgroundJobSchedulerSystem`, `INotificationSystem`, `IAuditLogSystem` | Kiểm tra mốc tuần tự theo múi giờ `Asia/Ho_Chi_Minh` & lịch ngày làm việc, lưu đợt + `schedulePhaseGateJobs` + `scheduleReportDeadlineJob` + thông báo + Audit cùng TX (`R-05`) | `10c` |
| **2.14** | Phân công hội đồng | Trưởng khoa | `CouncilAssignmentForm` | `ScheduleAndCouncilApiController` | `ScheduleAndCouncilManager` | `EvaluationDB`, `ResearchTopicDB`, `UserDB` | `INotificationSystem`, `IAuditLogSystem` | **Khóa `lockEvaluationRound(topicId)`** phối hợp UC 2.11/2.12, chống xung đột lợi ích (GVHD ≠ HĐ; HĐ phúc khảo ≠ HĐ sơ khảo) & chống phân công trùng (`UNIQUE`), kiểm tra trạng thái đề tài/phúc khảo + Audit (`R-05`) | `10c` |
| **2.15** | Quản lý ca đăng ký | Quản trị viên | `RegistrationShiftManagementForm` | `AdminShiftApiController` | `RegistrationShiftManager` | `ResearchTopicDB` | `IBackgroundJobSchedulerSystem`, `IFacultyManagementSystem`, `INotificationSystem`, `IAuditLogSystem` | Đủ **4 nhánh Create / Cancel / Close / Retry**: kiểm tra đợt khi tạo, khóa ca + tăng `scheduleVersion` khi hủy, khóa ca + `findApprovedTopicsAndGroupsForShift` + `exportApprovedTopicsAndGroups` trong cùng TX đóng ca (HTTP chạy sau commit trên worker), `retrySync` requeue tác vụ hợp lệ (`R-12`) | `10c` |
| **2.16** | Đặt lịch hẹn | Sinh viên | `AppointmentBookingForm` | `AppointmentApiController` | `AppointmentCoordinator` | `InteractionDB`, `ResearchTopicDB`, `UserDB` | `INotificationSystem` | **Bổ sung kiểm tra `existsMembershipWithSupervisor(studentId, lecturerId)`** (đúng nhóm & đúng GVHD), kiểm tra thời điểm tương lai & chống trùng lịch `CONFIRMED`, lưu `PENDING` + thông báo | `10d` |
| **2.17** | Quản lý đề tài hướng dẫn | Giảng viên | `TopicSupervisionForm` | `TopicCatalogApiController` | `TopicCatalogManager` | `ResearchTopicDB` | `IFileSecurityAndStorageSystem`, `IAuditLogSystem` | Khóa đề tài (`findTopicByIdForUpdate`), bảo vệ trường cốt lõi bằng **whitelist** khi `isCoreLocked == true` (không tin DTO), quét **`GUIDANCE_DOC`** (`DE 2.4.2`) + xử lý lỗi upload/dọn tệp mồ côi + Audit | `10d` |
| **2.18** | Quản lý lịch hẹn | Giảng viên | `AppointmentManagementForm` | `AppointmentApiController` | `AppointmentCoordinator` | `InteractionDB` | `IBackgroundJobSchedulerSystem`, `INotificationSystem` | Khóa `Appointment` (`findAppointmentByIdForUpdate`), guard chặt `PENDING→CONFIRMED/REJECTED`, `CONFIRMED→CANCELLED`, kiểm tra quá hạn & xung đột lịch, tạo/hủy job nhắc 30p cùng TX | `10d` |
| **2.19** | Quản lý người dùng | Quản trị viên | `UserAccountManagementForm` | `UserAccountApiController` | `UserAccountManager` | `UserDB` | `INotificationSystem`, `IAuditLogSystem` | Đủ nhánh `updateRoles` / `lockAccount` / `unlockAccount` (kèm `listAccounts`), **kiểm tra nguyên tử `countActiveAdmins()` không gỡ/khóa ADMIN duy nhất**, thu hồi bản ghi phiên MySQL **trong cùng TX DB** (`revokeDbSessionsInTx`) + `afterCommit` đóng SSE (`notifyCloseSseConnections`) kèm xử lý lỗi callback (`R-04`, `R-12`, `A3`) | `10d` |

> **Phạm vi 19/21 Form:** 19 lớp Form/View trong bảng trên tương ứng 1-1 với 19 ca sử dụng đã phân tích trong `Phân tích ca sử dụng`. Hai lớp ranh giới còn lại trong `DE` (`PeriodReportStatisticalView` và `SystemConfigAndErrorForm`) thuộc nhóm 9 ca sử dụng chưa phân tích (Báo cáo thống kê đợt NCKH, Cấu hình hệ thống, Báo cáo lỗi hệ thống) và sẽ được hiện thực hóa ở pha mở rộng.

---

## 4. Mục 3 của Tài liệu Thiết kế Ca sử dụng — Hợp nhất Lớp, Hệ thống con & Phụ thuộc Gói

### 4.1. Bảng hợp nhất Chữ ký Canonical sau 19 Ca sử dụng

#### Bảng 3.1 — Hợp nhất Chữ ký Canonical: 11 Web API Controllers (`Application::Web API`) & 11 Lớp Điều khiển (`Application`)

| Gói (`Application`) | Web API Controller & Chữ ký Endpoint (`Application::Web API`) | Lớp Điều khiển & Chữ ký Canonical (`Application`) |
| :--- | :--- | :--- |
| `User Activities` | `AuthApiController`:<br>`+postLogin(req : LoginRequestDTO, httpReq : HttpServletRequest) : ResponseEntity<AuthResultDTO>`<br>`+postLogout(httpReq : HttpServletRequest) : ResponseEntity<Void>` | `AuthenticationManager`:<br>`+login(username : String, password : String, ipAddress : String) : LoginOutcome`<br>`+logout(token : String) : void`<br>`-checkTemporaryLock(username : String, ipAddress : String) : boolean` |
| `User Activities` | `TopicCatalogApiController`:<br>`+getTopics(criteria : TopicSearchQueryDTO, page : PageRequest) : ResponseEntity<Page<TopicSummaryDTO>>`<br>`+getTopicDetail(topicId : String) : ResponseEntity<TopicDetailDTO>`<br>`+getTopicAttachment(topicId : String, fileId : String) : ResponseEntity<Resource>`<br>`+postTopicProposal(dto : TopicProposalDTO, outline : MultipartFile) : ResponseEntity<TopicDetailDTO>`<br>`+getSupervisedTopics() : ResponseEntity<List<TopicSummaryDTO>>`<br>`+putSupervisedTopic(topicId : String, dto : TopicUpdateDTO, guidanceDoc : MultipartFile) : ResponseEntity<TopicDetailDTO>` | `TopicCatalogManager`:<br>`+searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<TopicSummaryDTO>`<br>`+getTopicDetail(topicId : String) : TopicDetailDTO`<br>`+downloadTopicAttachment(topicId : String, fileId : String) : FileData`<br>`+proposeTopic(lecturerId : String, dto : TopicProposalDTO, file : FileData) : ResearchTopic`<br>`+getSupervisedTopics(lecturerId : String) : List<ResearchTopic>`<br>`+updateSupervisedTopic(lecturerId : String, topicId : String, dto : TopicUpdateDTO, file : FileData) : ResearchTopic` |
| `Student Activities` | `StudentProfileApiController`:<br>`+getMyProfile() : ResponseEntity<StudentProfileDTO>`<br>`+postSyncAcademicInfo() : ResponseEntity<StudentProfileDTO>`<br>`+putMyProfile(dto : StudentProfileUpdateDTO, cv : MultipartFile) : ResponseEntity<StudentProfileDTO>` | `StudentProfileManager`:<br>`+getOwnProfile(studentAccountId : String) : StudentProfileDTO`<br>`+syncAcademicInfo(studentAccountId : String) : StudentProfile`<br>`+updateStudentProfile(studentAccountId : String, dto : StudentProfileUpdateDTO, cvFile : FileData) : StudentProfile` |
| `Student & Lecturer Activities` | `TopicRegistrationApiController`:<br>`+getOpenTopics(shiftId : String) : ResponseEntity<List<TopicSummaryDTO>>`<br>`+postRegistration(req : RegistrationRequestDTO, idempotencyKey : String) : ResponseEntity<RegistrationDTO>`<br>`+getPendingRegistrations() : ResponseEntity<List<RegistrationDTO>>`<br>`+postApprove(registrationId : String) : ResponseEntity<RegistrationDTO>`<br>`+postReject(registrationId : String, req : RejectReasonDTO) : ResponseEntity<RegistrationDTO>` | `TopicRegistrationManager`:<br>`+getOpenTopicsInShift(shiftId : String) : List<ResearchTopic>`<br>`+submitRegistration(studentId : String, topicId : String, idempotencyKey : String) : TopicRegistration`<br>`+getPendingRegistrationsByLecturer(lecturerId : String) : List<TopicRegistration>`<br>`+approveStudentRegistration(lecturerId : String, registrationId : String) : TopicRegistration`<br>`+rejectStudentRegistration(lecturerId : String, registrationId : String, reason : String) : TopicRegistration` |
| `Student & Lecturer Activities` | `ProgressReportApiController`:<br>`+getSubmissionContext(topicId : String) : ResponseEntity<ReportContextDTO>`<br>`+postProgressReport(topicId : String, dto : ReportSubmitDTO, file : MultipartFile) : ResponseEntity<ProgressReportDTO>`<br>`+getTopicReports(topicId : String) : ResponseEntity<List<ProgressReportDTO>>`<br>`+getReportFile(reportId : String, fileId : String) : ResponseEntity<Resource>`<br>`+putReportEvaluation(reportId : String, dto : ProcessEvaluationDTO) : ResponseEntity<ProgressReportDTO>`<br>`+postOverdueReminder(topicId : String) : ResponseEntity<Void>` | `ReportTrackingManager`:<br>`+getSubmissionContext(studentId : String, topicId : String) : ReportContextDTO`<br>`+submitProgressReport(studentId : String, topicId : String, dto : ReportSubmitDTO, file : FileData) : ProgressReport`<br>`+getReportsBySupervisor(lecturerId : String, topicId : String) : List<ProgressReport>`<br>`+downloadReportFile(actorId : String, reportId : String, fileId : String) : FileData`<br>`+evaluateProgressReport(lecturerId : String, reportId : String, score : float, comment : String) : ProgressReport`<br>`+sendOverdueReminder(lecturerId : String, topicId : String) : void` |
| `Student & Lecturer Activities` | `AppointmentApiController`:<br>`+getLecturerScheduleNote(lecturerId : String) : ResponseEntity<ScheduleNoteDTO>`<br>`+postAppointment(dto : AppointmentRequestDTO) : ResponseEntity<AppointmentDTO>`<br>`+getPendingAppointments() : ResponseEntity<List<AppointmentDTO>>`<br>`+postConfirm(appointmentId : String) : ResponseEntity<AppointmentDTO>`<br>`+postReject(appointmentId : String, req : RejectReasonDTO) : ResponseEntity<AppointmentDTO>`<br>`+postCancel(appointmentId : String, req : CancelReasonDTO) : ResponseEntity<AppointmentDTO>` | `AppointmentCoordinator`:<br>`+getLecturerScheduleNote(lecturerId : String) : String`<br>`+bookAppointment(studentId : String, dto : AppointmentRequestDTO) : Appointment`<br>`+getPendingAppointments(lecturerId : String) : List<Appointment>`<br>`+confirmAppointment(lecturerId : String, appointmentId : String) : Appointment`<br>`+rejectAppointment(lecturerId : String, appointmentId : String, reason : String) : Appointment`<br>`+cancelAppointment(actorId : String, appointmentId : String, reason : String) : Appointment` |
| `Council Activities` | `EvaluationApiController`:<br>`+getPendingTopics() : ResponseEntity<List<TopicSummaryDTO>>`<br>`+postApproveTopic(topicId : String) : ResponseEntity<TopicDetailDTO>`<br>`+postRejectTopic(topicId : String, req : RejectReasonDTO) : ResponseEntity<TopicDetailDTO>`<br>`+getAssignedTopics() : ResponseEntity<List<CouncilAssignmentDTO>>`<br>`+getDefenseReportFile(topicId : String, fileId : String) : ResponseEntity<Resource>`<br>`+putDefenseEvaluation(topicId : String, dto : EvaluationInputDTO) : ResponseEntity<EvaluationRecordDTO>` | `CouncilEvaluationManager`:<br>`+getPendingApprovalTopics() : List<ResearchTopic>`<br>`+approveTopic(councilMemberId : String, topicId : String) : ResearchTopic`<br>`+rejectTopic(councilMemberId : String, topicId : String, reason : String) : ResearchTopic`<br>`+getAssignedDefenseTopics(councilMemberId : String) : List<CouncilAssignment>`<br>`+downloadDefenseReport(councilMemberId : String, topicId : String, fileId : String) : FileData`<br>`+submitDefenseEvaluation(councilMemberId : String, topicId : String, dto : EvaluationInputDTO) : EvaluationRecord` |
| `Council Activities` | `GradeAppealApiController`:<br>`+getAppealWindow(topicId : String) : ResponseEntity<AppealWindowDTO>`<br>`+postGradeAppeal(topicId : String, dto : AppealSubmitDTO, evidence : MultipartFile) : ResponseEntity<GradeAppealDTO>`<br>`+getAssignedAppeals() : ResponseEntity<List<GradeAppealDTO>>`<br>`+getAppealEvidence(appealId : String, fileId : String) : ResponseEntity<Resource>`<br>`+postResolveAppeal(appealId : String, dto : AppealResolutionDTO) : ResponseEntity<GradeAppealDTO>` | `GradeAppealManager`:<br>`+getAppealEligibility(studentId : String, topicId : String) : AppealWindowDTO`<br>`+submitGradeAppeal(studentId : String, topicId : String, dto : AppealSubmitDTO, evidenceFile : FileData) : GradeAppeal`<br>`+getAssignedAppeals(councilMemberId : String) : List<GradeAppeal>`<br>`+downloadAppealEvidence(councilMemberId : String, appealId : String, fileId : String) : FileData`<br>`+resolveGradeAppeal(councilMemberId : String, appealId : String, dto : AppealResolutionDTO) : GradeAppeal` |
| `Dean Activities` | `ScheduleAndCouncilApiController`:<br>`+postResearchPeriod(dto : PeriodScheduleDTO) : ResponseEntity<ResearchPeriodDTO>`<br>`+getCandidates(type : CouncilTypeEnum) : ResponseEntity<CouncilCandidatesDTO>`<br>`+postCouncilAssignments(dto : CouncilAssignmentDTO) : ResponseEntity<List<CouncilAssignmentDTO>>` | `ScheduleAndCouncilManager`:<br>`+publishResearchPeriod(deanId : String, dto : PeriodScheduleDTO) : ResearchPeriod`<br>`+getUnassignedTargetsAndMembers(assignmentType : CouncilTypeEnum) : CouncilCandidatesDTO`<br>`+assignCouncil(deanId : String, dto : CouncilAssignmentDTO) : List<CouncilAssignment>` |
| `Admin Activities` | `UserAccountApiController`:<br>`+getAccounts(filter : AccountFilterQueryDTO, page : PageRequest) : ResponseEntity<Page<AccountSummaryDTO>>`<br>`+putAccountRoles(accountId : String, req : RoleUpdateDTO) : ResponseEntity<AccountSummaryDTO>`<br>`+postLockAccount(accountId : String, req : LockReasonDTO) : ResponseEntity<AccountSummaryDTO>`<br>`+postUnlockAccount(accountId : String, req : LockReasonDTO) : ResponseEntity<AccountSummaryDTO>` | `UserAccountManager`:<br>`+listAccounts(filter : AccountFilter, page : PageRequest) : Page<AccountSummaryDTO>`<br>`+updateRoles(adminId : String, accountId : String, roleIds : List<String>) : Account`<br>`+lockAccount(adminId : String, accountId : String, reason : String) : Account`<br>`+unlockAccount(adminId : String, accountId : String, reason : String) : Account` |
| `Admin Activities` | `AdminShiftApiController`:<br>`+postShift(dto : ShiftCreateDTO) : ResponseEntity<ShiftDTO>`<br>`+postCancelShift(shiftId : String, req : CancelReasonDTO) : ResponseEntity<ShiftDTO>`<br>`+postCloseShift(shiftId : String) : ResponseEntity<SyncTaskStatusDTO>`<br>`+postRetrySync(taskId : String) : ResponseEntity<Void>` | `RegistrationShiftManager`:<br>`+getPublishedPeriodsWithoutShift() : List<ResearchPeriod>`<br>`+createRegistrationShift(adminId : String, dto : ShiftCreateDTO) : RegistrationShift`<br>`+cancelRegistrationShift(adminId : String, shiftId : String, reason : String) : RegistrationShift`<br>`+closeShiftAndExportToFaculty(adminId : String, shiftId : String) : String`<br>`+retryFacultySync(adminId : String, taskId : String) : void` |

#### Bảng 3.2 — Hợp nhất 6 Lớp Persistence (`Business Services::Persistence`) & Thành phần Bảo mật Hỗ trợ

| Thành phần | Thực thể / Vai trò | Tập phương thức thiết kế canonical (`camelCase`) |
| :--- | :--- | :--- |
| `UserDB` | `Account`, `Role`, `AccountRole`, `StudentProfile` | `+findByUsername(username : String) : Account`, `+findById(accountId : String) : Account`, `+findByIdForUpdate(accountId : String) : Account`, `+countActiveAdmins() : long`, `+saveLoginAttemptState(account : Account) : void`, `+findStudentProfileByAccountId(accountId : String) : StudentProfile`, `+updateReadOnlyAcademicFields(profile : StudentProfile) : StudentProfile`, `+saveStudentProfile(profile : StudentProfile) : StudentProfile`, `+findAccountsByFilter(filter : AccountFilter, page : PageRequest) : Page<Account>`, `+findAvailableCouncilMembers() : List<Account>`, `+saveAccountAndRoles(account : Account, roles : List<AccountRole>) : Account`, `+updateAccountStatus(account : Account) : Account` |
| `ResearchTopicDB` | `ResearchPeriod`, `RegistrationShift`, `ResearchTopic`, `TopicRegistration`, `ProgressReport`, `StudentPeriodMembership` | `+searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<ResearchTopic>`, `+findTopicById(topicId : String) : ResearchTopic`, `+findTopicByIdForUpdate(topicId : String) : ResearchTopic`, `+findTopicsBySupervisor(lecturerId : String) : List<ResearchTopic>`, `+findTopicsByStatus(status : TopicStatusEnum) : List<ResearchTopic>`, `+findApprovedTopicsAndGroupsForShift(shiftId : String) : List<ResearchTopic>`, `+saveTopic(topic : ResearchTopic) : ResearchTopic`, `+findActivePeriod() : ResearchPeriod`, `+findPeriodById(periodId : String) : ResearchPeriod`, `+findPublishedPeriodsWithoutShift() : List<ResearchPeriod>`, `+savePeriod(period : ResearchPeriod) : ResearchPeriod`, `+findShiftById(shiftId : String) : RegistrationShift`, `+findShiftByIdForUpdate(shiftId : String) : RegistrationShift`, `+findOpenTopicsInShift(shiftId : String) : List<ResearchTopic>`, `+saveShift(shift : RegistrationShift) : RegistrationShift`, `+findRegistrationById(registrationId : String) : TopicRegistration`, `+findRegistrationByIdForUpdate(registrationId : String) : TopicRegistration`, `+findRegistrationByStudentAndIdempotencyKey(studentId : String, key : String) : TopicRegistration`, `+findPendingRegistrationsByLecturer(lecturerId : String) : List<TopicRegistration>`, `+existsMembership(studentId : String, periodId : String) : boolean`, `+existsMembershipWithSupervisor(studentId : String, lecturerId : String) : boolean`, `+lockStudentAndTopic(studentId : String, topicId : String) : ResearchTopic`, `+saveRegistration(reg : TopicRegistration) : TopicRegistration`, `+saveMembership(m : StudentPeriodMembership) : StudentPeriodMembership`, `+cancelOtherPendingRegistrations(studentId : String, periodId : String, excludeRegId : String) : int`, `+rejectRemainingPendingForTopic(topicId : String, reason : String) : List<TopicRegistration>`, `+saveProgressReport(report : ProgressReport) : ProgressReport`, `+findReportsByTopic(topicId : String) : List<ProgressReport>`, `+findReportById(reportId : String) : ProgressReport` |
| `EvaluationDB` | `CouncilAssignment`, `EvaluationRecord`, `GradeAppeal` | `+findAssignmentsByMember(memberId : String) : List<CouncilAssignment>`, `+findAssignmentsByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<CouncilAssignment>`, `+saveAssignments(assignments : List<CouncilAssignment>) : List<CouncilAssignment>`, `+lockEvaluationRound(topicId : String) : EvaluationRoundState`, `+saveScoreWithVersionCheck(record : EvaluationRecord, expectedVersion : long) : EvaluationRecord`, `+findScoresByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<EvaluationRecord>`, `+existsOpenAppealForTopic(topicId : String) : boolean`, `+findAppealById(appealId : String) : GradeAppeal`, `+findAppealByIdForUpdate(appealId : String) : GradeAppeal`, `+findPendingAppealsByCouncilMember(memberId : String) : List<GradeAppeal>`, `+saveGradeAppeal(appeal : GradeAppeal) : GradeAppeal` |
| `InteractionDB` | `Appointment`, `Notification`, `NotificationRecipient` | `+saveAppointment(appointment : Appointment) : Appointment`, `+findAppointmentById(appointmentId : String) : Appointment`, `+findAppointmentByIdForUpdate(appointmentId : String) : Appointment`, `+existsConfirmedOverlap(lecturerId : String, scheduledAt : DateTime) : boolean`, `+findAppointmentsByLecturerAndStatus(lecturerId : String, status : AppointmentStatusEnum) : List<Appointment>` |
| `AdminDB` | `SystemErrorReport`, `AuditLog`, `SystemConfig` | `+getConfigValue(key : String) : String` *(các thao tác `insertAuditLog`/`findAuditLogs` thuộc `AuditLogSystem` trong Subsystem Design)* |
| `AttachmentDB` *(Subsystem Design)* | `AttachmentMetadata` | *Đóng gói hoàn toàn trong `FileSecurityAndStorageSystem` (`saveMetadata`, `findById`, `markUnavailable`); không xuất hiện trực tiếp trên VOPC của 19 UC.* |
| `LoginAttemptTracker` & `SessionTokenStore` (`Security Framework`) | Theo dõi đếm sai IP/username & Quản lý phiên MySQL + SSE | `LoginAttemptTracker`: `+isBlocked(username : String, ip : String) : boolean`, `+recordIpUsernameFailure(username : String, ip : String) : void`, `+resetOnSuccess(username : String, ip : String) : void`.<br>`SessionTokenStore`: `+createToken(accountId : String, roles : List<Role>) : String`, `+validate(token : String) : SessionContext`, `+revoke(token : String) : void`, `+revokeDbSessionsInTx(accountId : String) : void`, `+notifyCloseSseConnections(accountId : String) : void`. |

#### Bảng 3.3 — Hợp đồng DTO Biên (`Web API`) vs Tham số Miền (`Business Services`) & Kiểm soát Dữ liệu Nhạy cảm

| Nhóm DTO / Hợp đồng | Gói sở hữu | Nguồn ánh xạ | Chính sách che/bảo vệ dữ liệu |
| :--- | :--- | :--- | :--- |
| `LoginOutcome` (nội bộ) vs `AuthResultDTO` (biên) | `Application::User Activities` vs `Application::Web API` | `Account` + `Role` + `SessionTokenStore` | `opaqueToken` chỉ có trong `LoginOutcome` để `AuthApiController` đưa vào `Set-Cookie (HttpOnly; Secure; SameSite)`; `AuthResultDTO` không bao giờ chứa `passwordHash` hay `opaqueToken`. |
| `TopicSearchCriteria` (miền) vs `TopicSearchQueryDTO` & `TopicSummaryDTO` / `TopicDetailDTO` (biên) | `Business Services::Domain::ResearchTopic` vs `Application::Web API` | `ResearchTopicDB.searchTopics` (`Page<ResearchTopic>`) + `UserDB` | `Persistence` không phụ thuộc `Web API` DTO; `TopicSummaryDTO`/`TopicDetailDTO` chỉ xuất đề tài đã duyệt cho khách công khai và **ẩn `finalDefenseScore`** khi `serverNow < period.resultPublishDate`. |
| `AccountFilter` (miền) vs `AccountFilterQueryDTO` & `AccountSummaryDTO` (biên) | `Business Services::Domain::User` vs `Application::Web API` | `UserDB.findAccountsByFilter` (`Page<Account>`) | Tuyệt đối loại trừ `passwordHash`, `failedLoginAttempts`, `lockedUntil` nội bộ khỏi phản hồi không phải quản trị; không tuần tự hóa thực thể JPA trực tiếp. |
| `FileData`, `AttachmentType`, `AuditEvent`, `AuditLogFilter` | `Business Services::ExternalSystemInterfaces` | Hợp đồng dùng chung giữa `Application` & `6 Subsystems` | Enum `AttachmentType` chuẩn gồm đúng 4 giá trị: `CV` (≤ 5 MB), `PROGRESS_REPORT`, `GUIDANCE_DOC`, `APPEAL_EVIDENCE` (≤ 50 MB). |

---

### 4.2. Biểu đồ Lớp Thiết kế Hợp nhất từ 19 VOPC (Consolidated Design Class Diagram — PlantUML)

> **Phạm vi biểu đồ:** Thể hiện toàn bộ 19 lớp Form/View, 11 Web API Controllers, 11 Managers, 5 lớp `*DB` dùng trực tiếp ở cấp UC, 6 `<<Interface>>` hệ thống con, 16 thực thể miền cốt lõi tham gia 19 UC và các thành phần `Security Framework`. Hai Form ngoài phạm vi 19 UC (`PeriodReportStatisticalView`, `SystemConfigAndErrorForm`) và `AttachmentDB` (nội bộ `FileSecurityAndStorageSystem`) không đưa vào biểu đồ VOPC hợp nhất này. Chiều phụ thuộc giữ 100% một chiều từ trên xuống (`Application::Web API ..> Middleware::Security Framework`, không có mũi tên ngược `Middleware → Application`).

```plantuml
@startuml
title Hình 3.1 — Biểu đồ Lớp Thiết kế Hợp nhất (Consolidated Design Class Diagram từ 19 VOPC)
left to right direction
skinparam classAttributeIconSize 0
skinparam shadowing false
skinparam nodesep 14
skinparam ranksep 36
hide members

package "Presentation (19 Forms trong phạm vi 19 UC)" {
  class SignInForm
  class TopicSearchForm
  class StudentProfileForm
  class TopicRegistrationForm
  class ReportSubmissionForm
  class ReportTrackingForm
  class TopicProposalForm
  class ApplicantApprovalForm
  class TopicSupervisionForm
  class TopicApprovalForm
  class DefenseEvaluationForm
  class GradeAppealSubmissionForm
  class AppealResolutionForm
  class PeriodScheduleForm
  class CouncilAssignmentForm
  class RegistrationShiftManagementForm
  class AppointmentBookingForm
  class AppointmentManagementForm
  class UserAccountManagementForm
}

package "Application::Web API" {
  class AuthApiController
  class TopicCatalogApiController
  class StudentProfileApiController
  class TopicRegistrationApiController
  class ProgressReportApiController
  class EvaluationApiController
  class GradeAppealApiController
  class ScheduleAndCouncilApiController
  class AdminShiftApiController
  class AppointmentApiController
  class UserAccountApiController
}

package "Application (11 Managers)" {
  class AuthenticationManager
  class TopicCatalogManager
  class StudentProfileManager
  class TopicRegistrationManager
  class ReportTrackingManager
  class AppointmentCoordinator
  class CouncilEvaluationManager
  class GradeAppealManager
  class ScheduleAndCouncilManager
  class UserAccountManager
  class RegistrationShiftManager
}

package "Middleware::Security Framework" {
  class SecurityFilterChain
  class AuthenticationProvider
  class SessionTokenStore
  class LoginAttemptTracker
}

package "Business Services::ExternalSystemInterfaces" {
  interface IUniversityDBSystem <<Interface>>
  interface IFacultyManagementSystem <<Interface>>
  interface INotificationSystem <<Interface>>
  interface IFileSecurityAndStorageSystem <<Interface>>
  interface IBackgroundJobSchedulerSystem <<Interface>>
  interface IAuditLogSystem <<Interface>>
}

package "Business Services::Persistence (5 *DB cấp UC)" {
  class UserDB
  class ResearchTopicDB
  class EvaluationDB
  class InteractionDB
  class AdminDB
}

package "Business Services::Domain" {
  class Account
  class Role
  class AccountRole
  class StudentProfile
  class ResearchPeriod
  class RegistrationShift
  class ResearchTopic
  class TopicRegistration
  class ProgressReport
  class StudentPeriodMembership
  class CouncilAssignment
  class EvaluationRecord
  class GradeAppeal
  class Appointment
  class Notification
  class AttachmentMetadata
}

note bottom of AdminDB
  AttachmentDB thuộc nội bộ
  FileSecurityAndStorageSystem
  (mô hình hóa tại Subsystem Design).
end note

' Presentation -> Web API (HTTPS/JSON)
SignInForm ..> AuthApiController : HTTPS/JSON
TopicSearchForm ..> TopicCatalogApiController
TopicProposalForm ..> TopicCatalogApiController
TopicSupervisionForm ..> TopicCatalogApiController
StudentProfileForm ..> StudentProfileApiController
TopicRegistrationForm ..> TopicRegistrationApiController
ApplicantApprovalForm ..> TopicRegistrationApiController
ReportSubmissionForm ..> ProgressReportApiController
ReportTrackingForm ..> ProgressReportApiController
TopicApprovalForm ..> EvaluationApiController
DefenseEvaluationForm ..> EvaluationApiController
GradeAppealSubmissionForm ..> GradeAppealApiController
AppealResolutionForm ..> GradeAppealApiController
PeriodScheduleForm ..> ScheduleAndCouncilApiController
CouncilAssignmentForm ..> ScheduleAndCouncilApiController
RegistrationShiftManagementForm ..> AdminShiftApiController
AppointmentBookingForm ..> AppointmentApiController
AppointmentManagementForm ..> AppointmentApiController
UserAccountManagementForm ..> UserAccountApiController

' Web API -> Managers & Security (top-down only)
AuthApiController --> AuthenticationManager
TopicCatalogApiController --> TopicCatalogManager
StudentProfileApiController --> StudentProfileManager
TopicRegistrationApiController --> TopicRegistrationManager
ProgressReportApiController --> ReportTrackingManager
EvaluationApiController --> CouncilEvaluationManager
GradeAppealApiController --> GradeAppealManager
ScheduleAndCouncilApiController --> ScheduleAndCouncilManager
AdminShiftApiController --> RegistrationShiftManager
AppointmentApiController --> AppointmentCoordinator
UserAccountApiController --> UserAccountManager
"Application::Web API" ..> SecurityFilterChain : protected by
SecurityFilterChain --> SessionTokenStore

' Managers -> Security / Persistence
AuthenticationManager --> AuthenticationProvider
AuthenticationManager --> SessionTokenStore
AuthenticationManager --> LoginAttemptTracker
AuthenticationManager --> UserDB
UserAccountManager --> SessionTokenStore
UserAccountManager --> UserDB
StudentProfileManager --> UserDB
TopicCatalogManager --> ResearchTopicDB
TopicCatalogManager --> UserDB
TopicRegistrationManager --> ResearchTopicDB
TopicRegistrationManager --> UserDB
ReportTrackingManager --> ResearchTopicDB
CouncilEvaluationManager --> EvaluationDB
CouncilEvaluationManager --> ResearchTopicDB
GradeAppealManager --> EvaluationDB
GradeAppealManager --> ResearchTopicDB
ScheduleAndCouncilManager --> ResearchTopicDB
ScheduleAndCouncilManager --> EvaluationDB
ScheduleAndCouncilManager --> UserDB
RegistrationShiftManager --> ResearchTopicDB
AppointmentCoordinator --> InteractionDB
AppointmentCoordinator --> ResearchTopicDB
AppointmentCoordinator --> UserDB

' Managers -> Subsystem Interfaces
AuthenticationManager ..> IAuditLogSystem
TopicCatalogManager ..> IFileSecurityAndStorageSystem
TopicCatalogManager ..> INotificationSystem
TopicCatalogManager ..> IAuditLogSystem
StudentProfileManager ..> IUniversityDBSystem
StudentProfileManager ..> IFileSecurityAndStorageSystem
StudentProfileManager ..> IAuditLogSystem
TopicRegistrationManager ..> INotificationSystem
TopicRegistrationManager ..> IAuditLogSystem
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> INotificationSystem
ReportTrackingManager ..> IAuditLogSystem
AppointmentCoordinator ..> INotificationSystem
AppointmentCoordinator ..> IBackgroundJobSchedulerSystem
CouncilEvaluationManager ..> IFileSecurityAndStorageSystem
CouncilEvaluationManager ..> INotificationSystem
CouncilEvaluationManager ..> IAuditLogSystem
GradeAppealManager ..> IFileSecurityAndStorageSystem
GradeAppealManager ..> INotificationSystem
GradeAppealManager ..> IAuditLogSystem
ScheduleAndCouncilManager ..> IBackgroundJobSchedulerSystem
ScheduleAndCouncilManager ..> INotificationSystem
ScheduleAndCouncilManager ..> IAuditLogSystem
UserAccountManager ..> INotificationSystem
UserAccountManager ..> IAuditLogSystem
RegistrationShiftManager ..> IFacultyManagementSystem
RegistrationShiftManager ..> IBackgroundJobSchedulerSystem
RegistrationShiftManager ..> INotificationSystem
RegistrationShiftManager ..> IAuditLogSystem

' Persistence -> Domain
UserDB --> Account
UserDB --> StudentProfile
ResearchTopicDB --> ResearchPeriod
ResearchTopicDB --> RegistrationShift
ResearchTopicDB --> ResearchTopic
ResearchTopicDB --> TopicRegistration
ResearchTopicDB --> ProgressReport
ResearchTopicDB --> StudentPeriodMembership
EvaluationDB --> CouncilAssignment
EvaluationDB --> EvaluationRecord
EvaluationDB --> GradeAppeal
InteractionDB --> Appointment
InteractionDB --> Notification

' Core Domain Associations
Account "1" -- "0..*" AccountRole
Role "1" -- "0..*" AccountRole
Account "1" -- "0..1" StudentProfile
ResearchPeriod "1" -- "0..*" RegistrationShift
ResearchPeriod "1" -- "0..*" ResearchTopic
ResearchTopic "1" -- "0..*" TopicRegistration
ResearchTopic "1" -- "0..*" ProgressReport
ResearchTopic "1" -- "0..*" StudentPeriodMembership
ResearchTopic "1" -- "0..*" CouncilAssignment
ResearchTopic "1" -- "0..*" EvaluationRecord
ResearchTopic "1" -- "0..*" GradeAppeal
Account "1" -- "0..*" Appointment
@enduml
```

---

### 4.3. Biểu đồ Phụ thuộc Gói & Ma trận Phụ thuộc có Căn cứ Lớp

#### Bảng 3.4 — Ma trận Phụ thuộc Gói sau Thiết kế Ca sử dụng (Căn cứ trực tiếp từ 19 VOPC)

| Gói nguồn (`A`) | Gói đích (`B`) | Căn cứ quan hệ lớp cụ thể từ 19 VOPC | Trạng thái so với `DE`/`DA` |
| :--- | :--- | :--- | :--- |
| `Presentation` | `Application::Web API` | 19 `*Form ..> 11 *ApiController` (hợp đồng HTTPS/JSON/Multipart) | Khớp `DA` |
| `Application::Web API` | 6 gói hoạt động `Application` | 11 `*ApiController --> 11 *Manager/*Coordinator` | Khớp `DA` |
| `Application::Web API` | `Middleware::Web Transport & JSON`, `Middleware::Security Framework` | Spring Web MVC / Jackson DTO, `SecurityFilterChain`, CSRF/Cookie | Khớp `DA` |
| 6 gói hoạt động `Application` | `Business Services::Domain`, `Persistence`, `ExternalSystemInterfaces` | Các `*Manager` gọi `*DB` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`) và 6 `I*System` | Khớp `DE`/`DA` *(bổ sung `CouncilEvaluationManager ..> IFileSecurityAndStorageSystem` trong hướng sẵn có)* |
| 6 gói hoạt động `Application` | `Middleware::Security Framework`, `Middleware::ORM & RDBMS Driver` | `@PreAuthorize`, `AuthenticationProvider`, `SessionTokenStore`, `LoginAttemptTracker`, `@Transactional` | Khớp ngoại lệ có chủ ý `DE 5.2` & `DA` |
| `Business Services::Persistence` | `Business Services::Domain`, `Middleware::ORM & RDBMS Driver` | 6 `*DB` ánh xạ 20 thực thể `Domain` qua JPA/Hibernate (không phụ thuộc ngược `Web API`) | Khớp `DE`/`DM` |
| `6 Subsystems` (`Business Services`) | `ExternalSystemInterfaces`, `Domain`, `Persistence`, 6 gói `Middleware` | Hiện thực 6 `I*System`, sử dụng `HTTP & Mail`, `Async Engine`, `File/ClamAV`, `Web Transport (SSE)`, `Security` | Khớp `DE`/`DM`/`DA` |

```plantuml
@startuml
title Hình 3.2 — Biểu đồ Phụ thuộc Gói theo Tầng sau Thiết kế Ca sử dụng (Unify Packages & Subsystems)
top to bottom direction
skinparam shadowing false
skinparam nodesep 25
skinparam ranksep 35

package "1. Presentation (Client Side)" {
  package "Presentation (19 Forms trong 19 UC)" as P_UI
}

package "2. Application (Server Side)" {
  package "Web API (11 Controllers & DTOs)" as P_API
  package "6 Activity Packages\n(User, Student, Student & Lecturer,\nCouncil, Dean, Admin Activities)" as P_Act
}

package "3. Business Services (Server Side)" {
  package "ExternalSystemInterfaces\n(6 I*System & 4 DTO/Enum)" as P_ExtIf
  package "Domain\n(6 sub-packages, 20 Entities)" as P_Domain
  package "Persistence\n(DBManager, 6 *DB, OutboxEvent)" as P_Persist
  package "6 Subsystems\n(UniversityDB, FacultyManagement, Notification,\nFileSecurityAndStorage, BackgroundJobScheduler, AuditLog)" as P_Sub
}

package "4. Middleware (Server Side)" {
  package "Web Transport & JSON" as M_Web
  package "Security Framework" as M_Sec
  package "ORM & RDBMS Driver" as M_Orm
  package "HTTP & Mail Client" as M_Http
  package "Scheduler & Async Engine" as M_Async
  package "File Storage & ClamAV Engine" as M_File
}

P_UI ..> P_API : HTTPS / JSON / Multipart / SSE
P_API ..> P_Act
P_API ..> M_Web
P_API ..> M_Sec

P_Act ..> P_ExtIf
P_Act ..> P_Domain
P_Act ..> P_Persist
P_Act ..> M_Sec : @PreAuthorize / Auth / Session
P_Act ..> M_Orm : @Transactional

P_ExtIf ..> P_Domain
P_Persist ..> P_Domain
P_Persist ..> M_Orm

P_Sub ..|> P_ExtIf
P_Sub ..> P_Domain
P_Sub ..> P_Persist
P_Sub ..> M_Web : SSE
P_Sub ..> M_Sec
P_Sub ..> M_Http
P_Sub ..> M_Async
P_Sub ..> M_File
@enduml
```

---

### 4.4. Đánh giá Kiểm chuẩn Use-Case Design dựa trên Bằng chứng (Checkpoints theo Slide 38–39 & 44)

| # | Tiêu chí kiểm chuẩn (Lecture 11 Slide 38–39 & 44) | Kết quả kiểm chứng | Bằng chứng & Phạm vi giới hạn |
| :-: | :--- | :---: | :--- |
| 1 | Các luồng chính, thay thế và ngoại lệ nghiệp vụ trọng yếu của 19 UC đã được hiện thực? | **Đạt (trên 19 UC)** | 19/19 UC có cặp Sequence/VOPC cuối kèm nhánh từ chối/xung đột/rollback (`2.15` đủ cả 4 nhánh Create/Cancel/Close/Retry; `2.19` đủ Role/Lock/Unlock + bảo vệ Admin duy nhất); 9 UC mở rộng ngoài phạm vi được ghi rõ ở Mục 1.5.3. |
| 2 | Nhất quán chữ ký Sequence ↔ VOPC ↔ Bảng hợp nhất 3.1–3.2? | **Đã kiểm tự động** | Bộ kiểm tra tự động đối chiếu 192 PlantUML xác nhận 0 stereotype phân tích, 0 cú pháp `// ...()`, 0 lời gọi đi ra từ `<<Interface>>`, 100% đối tượng Sequence có `:`, 0 hàm `void` trả biến giả, 100% enum tệp dùng `GUIDANCE_DOC`/`CV`/`PROGRESS_REPORT`/`APPEAL_EVIDENCE`. |
| 3 | Phân bổ trách nhiệm và chiều phụ thuộc tầng có giữ nguyên tắc phân tầng không? | **Đạt** | Không còn mũi tên ngược `SecurityFilterChain --> *ApiController`; `Persistence` chỉ nhận tiêu chí miền (`TopicSearchCriteria`, `AccountFilter`) và trả thực thể; `AttachmentDB` giữ trong *Subsystem Design*. |
| 4 | Khóa đồng thời, phiên và tính toàn vẹn giao dịch đã được tích hợp nhất quán? | **Đạt mức thiết kế** | Đọc/kiểm tra lại trạng thái dưới khóa ở `2.4`, `2.6`, `2.8`, `2.10`, `2.11`, `2.12`, `2.14`, `2.15`, `2.17`, `2.18`, `2.19`; thu hồi phiên DB trong cùng TX cập nhật quyền + `afterCommit` đóng SSE. *(Hiệu năng thực tế và độ chịu tải sẽ kiểm chứng ở giai đoạn Cài đặt & Kiểm thử.)* |
| 5 | Bố cục tài liệu và khả năng truy vết cho Subsystem Design & Class Design? | **Sẵn sàng bàn giao** | VOPC đặt ngay sau Sequence cho từng bước; Bảng 3.1–3.4 và Hình 3.1–3.2 cung cấp chữ ký canonical và ma trận phụ thuộc gói; mã nguồn 192 PlantUML lưu đồng bộ trong `baseline-logs/`. |
