# Baseline Log 10b — Thiết kế Ca sử dụng theo từng bước tích hợp: UC 2.6 – UC 2.10

> **Phạm vi:** Hiện thực hóa thiết kế theo từng bước tích hợp (*Subsystem Interfaces → Security → Persistence & Transaction → Distribution Web API → Integrated Final Design*) kèm **100% mã PlantUML** (Sequence Diagram + VOPC liền kề) cho 5 ca sử dụng: **UC 2.6 (Khiếu nại điểm)**, **UC 2.7 (Đề xuất đề tài nghiên cứu)**, **UC 2.8 (Phê duyệt sinh viên)**, **UC 2.9 (Theo dõi báo cáo)** và **UC 2.10 (Phê duyệt đề tài)**.
> **Quy ước chuẩn:** Theo [10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md](file:///home/antigravity/.gemini/jetski/brain/v1/default/jetski_remote_agents_3p_devbox/31edcb71-38e9-4eef-9b43-305fa4126bce/10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md).

---

## 2.6. Khiếu nại điểm (UC 2.6)

### Bảng 2.6 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.6)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `CouncilEvaluationForm` | `GradeAppealSubmissionForm` (`Presentation`) | Tách riêng màn hình gửi đơn phúc khảo của Sinh viên (`DE Bảng 3.1`). |
| `EvaluationAndAppealManager` | `GradeAppealManager` (`Application::Council Activities`) + `GradeAppealApiController` | Tách từ `EvaluationAndAppealManager`. |
| `ResearchPeriod`, `ResearchTopic`, `GradeAppeal` | Thực thể `Domain` + `EvaluationDB`, `ResearchTopicDB` | Đối chiếu cửa sổ 07 ngày làm việc tính từ `ResearchPeriod.resultPublishDate` theo đồng hồ máy chủ; chuyển `ResearchTopic → UNDER_APPEAL`. |
| `Notification` + thiếu quét tệp & Audit | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | **Bổ sung quét mã độc tệp minh chứng đồng bộ ≤ 50 MB (`R-03`)** và ghi `AuditLog` (`R-05`). |

### 2.6.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)
- Tách `CouncilEvaluationForm → GradeAppealSubmissionForm` và `EvaluationAndAppealManager → GradeAppealManager`; bổ sung `IFileSecurityAndStorageSystem` (`R-03`), `INotificationSystem` và `IAuditLogSystem` (`R-05`).

```plantuml
@startuml
title Hình 2.6.1a — Biểu đồ tuần tự UC 2.6 Khiếu nại điểm (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":GradeAppealSubmissionForm" as Form
participant ":GradeAppealManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":GradeAppeal" as Appeal
participant ":ResearchTopic" as Topic
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : submitAppeal(topicId, reason, evidenceFile)
activate Form
Form -> Mgr : submitGradeAppeal(studentId, topicId, dto, evidenceFile)
activate Mgr
opt evidenceFile attached
  Mgr -> IFile : uploadSecureAttachment(evidenceFile, APPEAL_EVIDENCE)
  activate IFile
  IFile --> Mgr : attachmentMetadata
  deactivate IFile
end
Mgr -> Appeal : createPendingAppeal(studentId, topicId, dto, attachmentMetadata)
activate Appeal
Appeal --> Mgr : gradeAppeal
deactivate Appeal
Mgr -> Topic : changeStatus(UNDER_APPEAL)
activate Topic
Topic --> Mgr : updatedTopic
deactivate Topic
Mgr -> INotif : broadcastNotification(deanAndCouncilAccounts, newAppealNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(submitAppealEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : appealTrackingCode
deactivate Mgr
Form --> S : displayAppealConfirmation()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.6.1b — VOPC UC 2.6 Khiếu nại điểm (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class GradeAppealSubmissionForm {
  (from Presentation)
  --
  +submitAppeal(topicId : String, reason : String, evidenceFile : FileData) : void
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +getAppealEligibility(studentId : String, topicId : String) : AppealWindowDTO
  +submitGradeAppeal(studentId : String, topicId : String, dto : AppealSubmitDTO, evidenceFile : FileData) : GradeAppeal
}

class GradeAppeal {
  (from Business Services::Domain::Evaluation)
  -appealId : String
  -reason : String
  -evidenceFileId : String
  -status : AppealStatusEnum
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -status : TopicStatusEnum
  --
  +changeStatus(newStatus : TopicStatusEnum) : void
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

GradeAppealSubmissionForm "1" --> "1" GradeAppealManager
GradeAppealManager "1" --> "0..*" GradeAppeal
GradeAppealManager "1" --> "0..*" ResearchTopic
GradeAppealManager ..> IFileSecurityAndStorageSystem
GradeAppealManager ..> INotificationSystem
GradeAppealManager ..> IAuditLogSystem
@enduml
```

### 2.6.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate` xác thực phiên & CSRF; `@PreAuthorize("hasRole('STUDENT')")` + kiểm tra đối tượng (sinh viên là thành viên của `topicId` đã được công bố điểm); quét tệp minh chứng đồng bộ qua `IFileSecurityAndStorageSystem` (`R-03`, fail-closed).

```plantuml
@startuml
title Hình 2.6.2a — Biểu đồ tuần tự UC 2.6 Khiếu nại điểm (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":GradeAppealSubmissionForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":GradeAppealManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":IAuditLogSystem" as IAudit

S -> Form : submitAppeal(topicId, reason, evidenceFile)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(studentId, STUDENT)
deactivate TokenStore
SecFilter -> Mgr : submitGradeAppeal(studentId, topicId, dto, evidenceFile)
activate Mgr
Mgr -> Mgr : verifyStudentOwnsTopic(studentId, topicId)
alt Not a member of topic
  Mgr -> IAudit : recordImmutableLog(forbiddenAppealEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : error403Forbidden
else Authorized student
  Mgr -> IFile : uploadSecureAttachment(evidenceFile, APPEAL_EVIDENCE)
  activate IFile
  alt File clean
    IFile --> Mgr : attachmentMetadata
    Mgr --> SecFilter : appealCreated
  else Malware / Invalid / ClamAV error
    IFile --> Mgr : throw SecurityFileException
    deactivate IFile
    Mgr --> SecFilter : error422Or503
    deactivate Mgr
  end
end
SecFilter --> Form : response
deactivate SecFilter
Form --> S : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.6.2b — VOPC UC 2.6 Khiếu nại điểm (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class GradeAppealSubmissionForm {
  (from Presentation)
  --
  +submitAppeal(topicId : String, reason : String, evidenceFile : FileData) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +submitGradeAppeal(studentId : String, topicId : String, dto : AppealSubmitDTO, evidenceFile : FileData) : GradeAppeal
  -verifyStudentOwnsTopic(studentId : String, topicId : String) : void
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

GradeAppealSubmissionForm "1" --> "1" GradeAppealManager
GradeAppealManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
GradeAppealManager ..> IFileSecurityAndStorageSystem
GradeAppealManager ..> IAuditLogSystem
@enduml
```

### 2.6.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Trong `@Transactional`, đối chiếu cửa sổ 07 ngày làm việc kể từ `ResearchPeriod.resultPublishDate` (từ `ResearchTopicDB`), lưu `GradeAppeal` qua `EvaluationDB.saveGradeAppeal`, chuyển trạng thái `ResearchTopic → UNDER_APPEAL` qua `ResearchTopicDB.saveTopic`, phát thông báo & ghi Audit cùng commit nguyên tử.

```plantuml
@startuml
title Hình 2.6.3a — Biểu đồ tuần tự UC 2.6 Khiếu nại điểm (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":GradeAppealSubmissionForm" as Form
participant ":GradeAppealManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":EvaluationDB" as EvalDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : submitAppeal(topicId, reason, evidenceFile)
activate Form
Form -> Mgr : submitGradeAppeal(studentId, topicId, dto, evidenceFile)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> TopicDB : findTopicById(topicId)
activate TopicDB
TopicDB --> Mgr : topic
deactivate TopicDB
Mgr -> TopicDB : findPeriodById(topic.periodId)
activate TopicDB
TopicDB --> Mgr : period
deactivate TopicDB
Mgr -> Mgr : verifyAppealWindow7WorkingDays(period.resultPublishDate, serverNow)
alt Within 7 working days
  Mgr -> EvalDB : saveGradeAppeal(pendingAppeal)
  activate EvalDB
  EvalDB --> Mgr : savedAppeal
  deactivate EvalDB
  Mgr -> TopicDB : saveTopic(topicWithUnderAppealStatus)
  activate TopicDB
  TopicDB --> Mgr : updatedTopic
  deactivate TopicDB
  Mgr -> INotif : broadcastNotification(deanAndCouncil, newAppealNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(submitAppealEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : savedAppeal
else Expired > 7 working days
  Mgr --> Form : throw AppealWindowExpiredException
end
deactivate Mgr
Form --> S : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.6.3b — VOPC UC 2.6 Khiếu nại điểm (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class GradeAppealSubmissionForm {
  (from Presentation)
  --
  +submitAppeal(topicId : String, reason : String, evidenceFile : FileData) : void
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +submitGradeAppeal(studentId : String, topicId : String, dto : AppealSubmitDTO, evidenceFile : FileData) : GradeAppeal
  -verifyAppealWindow7WorkingDays(publishedAt : DateTime, now : DateTime) : boolean
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicById(topicId : String) : ResearchTopic
  +findPeriodById(periodId : String) : ResearchPeriod
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +saveGradeAppeal(appeal : GradeAppeal) : GradeAppeal
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

GradeAppealSubmissionForm "1" --> "1" GradeAppealManager
GradeAppealManager "1" --> "1" ResearchTopicDB
GradeAppealManager "1" --> "1" EvaluationDB
GradeAppealManager ..> INotificationSystem
GradeAppealManager ..> IAuditLogSystem
@enduml
```

### 2.6.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `GradeAppealSubmissionForm` gửi `POST /api/topics/{topicId}/appeals` (`multipart/form-data` + Cookie + CSRF) tới `GradeAppealApiController` (`Application::Web API`) và nhận `HTTP 201 Created (GradeAppealDTO)`.

```plantuml
@startuml
title Hình 2.6.4a — Biểu đồ tuần tự UC 2.6 Khiếu nại điểm (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":GradeAppealSubmissionForm" as Form
participant ":GradeAppealApiController" as Api
participant ":GradeAppealManager" as Mgr

S -> Form : submitAppeal(topicId, reason, evidenceFile)
activate Form
Form -> Api : POST /api/topics/{topicId}/appeals (multipart/form-data + Cookie + CSRF)
activate Api
Api -> Mgr : submitGradeAppeal(studentId, topicId, appealSubmitDTO, fileData)
activate Mgr
Mgr --> Api : GradeAppeal
deactivate Mgr
Api --> Form : HTTP 201 Created (GradeAppealDTO)
deactivate Api
Form --> S : displayTrackingCode()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.6.4b — VOPC UC 2.6 Khiếu nại điểm (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class GradeAppealSubmissionForm {
  (from Presentation)
  --
  +submitAppeal(topicId : String, reason : String, evidenceFile : File) : void
}

class GradeAppealApiController {
  (from Application::Web API)
  --
  +getAppealWindow(topicId : String) : ResponseEntity<AppealWindowDTO>
  +postGradeAppeal(topicId : String, dto : AppealSubmitDTO, evidence : MultipartFile) : ResponseEntity<GradeAppealDTO>
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +getAppealEligibility(studentId : String, topicId : String) : AppealWindowDTO
  +submitGradeAppeal(studentId : String, topicId : String, dto : AppealSubmitDTO, evidenceFile : FileData) : GradeAppeal
}

GradeAppealSubmissionForm ..> GradeAppealApiController : HTTPS / multipart/form-data
GradeAppealApiController "1" --> "1" GradeAppealManager
@enduml
```

### 2.6.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.6)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. Sinh viên gửi `POST /api/topics/{topicId}/appeals` (`multipart/form-data` + Cookie + CSRF) qua mẫu `Protected HTTP Request` → `GradeAppealApiController` → `GradeAppealManager.submitGradeAppeal`.
2. Nếu có tệp minh chứng, quét đồng bộ trước khi giữ khóa DB lâu qua `IFileSecurityAndStorageSystem.uploadSecureAttachment(fileData, APPEAL_EVIDENCE)` (`R-03`, ≤ 50 MB, fail-closed; nếu TX rollback sau đó sẽ đánh dấu/dọn tệp mồ côi).
3. Trong `@Transactional`:
   - Khóa bản ghi đề tài `ResearchTopicDB.findTopicByIdForUpdate(topicId)` để **chống tạo hai đơn khiếu nại đồng thời** cho cùng một đề tài (kết hợp ràng buộc duy nhất cho đơn đang mở ở CSDL).
   - Kiểm tra đủ 4 điều kiện: (a) sinh viên thuộc nhóm đề tài (`existsMembership`), (b) kết quả điểm đã được công bố (`serverNow >= period.resultPublishDate`), (c) còn trong cửa sổ **07 ngày làm việc** từ `resultPublishDate`, và (d) chưa có đơn khiếu nại đang mở (`!EvaluationDB.existsOpenAppealForTopic(topicId)`).
   - Lưu `GradeAppeal (PENDING)` qua `EvaluationDB.saveGradeAppeal`, chuyển `ResearchTopic.status = UNDER_APPEAL` qua `ResearchTopicDB.saveTopic`, gửi thông báo Trưởng khoa/Hội đồng qua `INotificationSystem.broadcastNotification`, ghi `IAuditLogSystem.recordImmutableLog` (`REQUIRED`) → trả `HTTP 201 Created (GradeAppealDTO)`.

```plantuml
@startuml
title Hình 2.6.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.6: Khiếu nại điểm (Integrated Final)
autonumber
skinparam shadowing false

actor "Student" as S
participant ":GradeAppealSubmissionForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":GradeAppealApiController" as Api
participant ":GradeAppealManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":ResearchTopicDB" as TopicDB
participant ":EvaluationDB" as EvalDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

S -> Form : submitAppeal(topicId, reason, evidenceFile)
activate Form
Form -> SecFilter : POST /api/topics/{topicId}/appeals (multipart/form-data + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(studentId, STUDENT)
deactivate TokenStore
SecFilter -> Api : postGradeAppeal(topicId, dto, multipartEvidence)
activate Api
Api -> Mgr : submitGradeAppeal(studentId, topicId, dto, fileData)
activate Mgr
opt evidenceFile attached
  Mgr -> IFile : uploadSecureAttachment(fileData, APPEAL_EVIDENCE)
  activate IFile
  note right of IFile : Sync ClamAV scan <= 50MB (R-03, fail-closed)\nOutside long DB lock
  IFile --> Mgr : attachmentMetadata
  deactivate IFile
end
note right of Mgr : @PreAuthorize("hasRole('STUDENT')")\n@Transactional (REQUIRED)
Mgr -> TopicDB : findTopicByIdForUpdate(topicId)
activate TopicDB
note right of TopicDB : Pessimistic lock prevents concurrent duplicate appeals
TopicDB --> Mgr : lockedTopic
deactivate TopicDB
Mgr -> TopicDB : existsMembership(studentId, lockedTopic.periodId)
activate TopicDB
TopicDB --> Mgr : isMember
deactivate TopicDB
alt Not authorized for topic
  Mgr -> IAudit : recordImmutableLog(forbiddenAppealEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : throw AccessDeniedException
  Api --> SecFilter : HTTP 403 Forbidden
else Authorized member
  Mgr -> TopicDB : findPeriodById(lockedTopic.periodId)
  activate TopicDB
  TopicDB --> Mgr : period
  deactivate TopicDB
  Mgr -> EvalDB : existsOpenAppealForTopic(topicId)
  activate EvalDB
  EvalDB --> Mgr : hasOpenAppeal
  deactivate EvalDB
  Mgr -> Mgr : verifyAppealWindow7WorkingDays(period.resultPublishDate, serverNow)
  alt Duplicate open appeal exists
    Mgr --> Api : throw DuplicateAppealException
    Api --> SecFilter : HTTP 409 Conflict (ErrorDTO)
  else Result not published OR appeal window > 7 working days
    Mgr --> Api : throw AppealWindowExpiredException
    Api --> SecFilter : HTTP 422 Unprocessable Entity (ErrorDTO)
  else Published & within 7 working days & no open appeal
    Mgr -> EvalDB : saveGradeAppeal(pendingAppeal)
    activate EvalDB
    EvalDB --> Mgr : savedAppeal
    deactivate EvalDB
    Mgr -> TopicDB : saveTopic(topicUnderAppeal)
    activate TopicDB
    TopicDB --> Mgr : updatedTopic
    deactivate TopicDB
    Mgr -> INotif : broadcastNotification(deanAndCouncil, newAppealNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr -> IAudit : recordImmutableLog(submitAppealEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : savedAppeal
    deactivate Mgr
    Api --> SecFilter : HTTP 201 Created (GradeAppealDTO)
    deactivate Api
  end
end
SecFilter --> Form : response
deactivate SecFilter
Form --> S : displayAppealOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.6.5b — VOPC Thiết kế cuối cùng UC 2.6: Khiếu nại điểm (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class GradeAppealSubmissionForm {
  (from Presentation)
  --
  +submitAppeal(topicId : String, reason : String, evidenceFile : File) : void
  +displayAppealOutcome() : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class GradeAppealApiController {
  (from Application::Web API)
  --
  +getAppealWindow(topicId : String) : ResponseEntity<AppealWindowDTO>
  +postGradeAppeal(topicId : String, dto : AppealSubmitDTO, evidence : MultipartFile) : ResponseEntity<GradeAppealDTO>
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +getAppealEligibility(studentId : String, topicId : String) : AppealWindowDTO
  +submitGradeAppeal(studentId : String, topicId : String, dto : AppealSubmitDTO, evidenceFile : FileData) : GradeAppeal
  -verifyAppealWindow7WorkingDays(publishedAt : DateTime, now : DateTime) : boolean
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicByIdForUpdate(topicId : String) : ResearchTopic
  +findPeriodById(periodId : String) : ResearchPeriod
  +existsMembership(studentId : String, periodId : String) : boolean
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +existsOpenAppealForTopic(topicId : String) : boolean
  +saveGradeAppeal(appeal : GradeAppeal) : GradeAppeal
}

class GradeAppeal {
  (from Business Services::Domain::Evaluation)
  -appealId : String
  -reason : String
  -evidenceFileId : String
  -status : AppealStatusEnum
  -submittedAt : DateTime
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -periodId : String
  -status : TopicStatusEnum
}

class ResearchPeriod {
  (from Business Services::Domain::ResearchTopic)
  -periodId : String
  -resultPublishDate : DateTime
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

GradeAppealSubmissionForm ..> GradeAppealApiController : HTTPS / multipart/form-data
GradeAppealApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
GradeAppealApiController "1" --> "1" GradeAppealManager
GradeAppealManager "1" --> "1" ResearchTopicDB
GradeAppealManager "1" --> "1" EvaluationDB
GradeAppealManager ..> IFileSecurityAndStorageSystem
GradeAppealManager ..> INotificationSystem
GradeAppealManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopicDB "1" --> "0..*" ResearchPeriod
EvaluationDB "1" --> "0..*" GradeAppeal
ResearchTopic "1" -- "0..*" GradeAppeal
@enduml
```
---

## 2.7. Đề xuất đề tài nghiên cứu (UC 2.7)

### Bảng 2.7 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.7)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `TopicManagementForm` | `TopicProposalForm` (`Presentation`) | Tách riêng biểu mẫu đề xuất đề tài (`DE Bảng 3.1`). |
| `TopicCatalogManager` | `TopicCatalogManager` + `TopicCatalogApiController` | Kiểm tra đợt mở theo đồng hồ server, ràng buộc chỉ tiêu `1–5 SV`, lưu đề tài `PENDING_APPROVAL`. |
| `ResearchPeriod`, `ResearchTopic`, `LecturerAccount` | `ResearchPeriod`, `ResearchTopic`, `Account` + `ResearchTopicDB`, `UserDB` | Thay `LecturerAccount` bằng `Account` (`R-04`). |
| `Notification` + thiếu Audit & quét tệp | `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | Quét tệp đề cương (nếu có) đồng bộ (`R-03`), phát thông báo Hội đồng qua `INotificationSystem.broadcastNotification`, ghi Audit (`R-05`). |

### 2.7.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.7.1a — Biểu đồ tuần tự UC 2.7 Đề xuất đề tài (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":TopicProposalForm" as Form
participant ":TopicCatalogManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":ResearchTopic" as Topic
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

L -> Form : submitTopicProposal(proposalInput, outlineFile)
activate Form
Form -> Mgr : proposeTopic(lecturerId, dto, outlineFile)
activate Mgr
opt outlineFile attached
  Mgr -> IFile : uploadSecureAttachment(outlineFile, GUIDANCE_DOC)
  activate IFile
  IFile --> Mgr : attachmentMetadata
  deactivate IFile
end
Mgr -> Topic : createPendingTopic(lecturerId, dto, attachmentMetadata)
activate Topic
Topic --> Mgr : researchTopic
deactivate Topic
Mgr -> INotif : broadcastNotification(councilAccounts, newProposalNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(proposeTopicEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : researchTopic
deactivate Mgr
Form --> L : displayPendingApprovalStatus()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.7.1b — VOPC UC 2.7 Đề xuất đề tài (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicProposalForm {
  (from Presentation)
  --
  +submitTopicProposal(proposalInput : TopicProposalDTO, outlineFile : FileData) : void
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +proposeTopic(lecturerId : String, dto : TopicProposalDTO, file : FileData) : ResearchTopic
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -title : String
  -maxStudents : int
  -status : TopicStatusEnum
  -isCoreLocked : boolean
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicProposalForm "1" --> "1" TopicCatalogManager
TopicCatalogManager "1" --> "0..*" ResearchTopic
TopicCatalogManager ..> IFileSecurityAndStorageSystem
TopicCatalogManager ..> INotificationSystem
TopicCatalogManager ..> IAuditLogSystem
@enduml
```

### 2.7.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate` xác thực phiên & CSRF; `@PreAuthorize("hasRole('LECTURER')")`; tệp đề cương (nếu đính kèm) bắt buộc qua `IFileSecurityAndStorageSystem` (fail-closed).

```plantuml
@startuml
title Hình 2.7.2a — Biểu đồ tuần tự UC 2.7 Đề xuất đề tài (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":TopicProposalForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicCatalogManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile

L -> Form : submitTopicProposal(dto, outlineFile)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
deactivate TokenStore
SecFilter -> Mgr : proposeTopic(lecturerId, dto, outlineFile)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('LECTURER')")
opt outlineFile attached
  Mgr -> IFile : uploadSecureAttachment(outlineFile, GUIDANCE_DOC)
  activate IFile
  IFile --> Mgr : attachmentMetadata
  deactivate IFile
end
Mgr --> SecFilter : researchTopic
deactivate Mgr
SecFilter --> Form : response
deactivate SecFilter
Form --> L : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.7.2b — VOPC UC 2.7 Đề xuất đề tài (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicProposalForm {
  (from Presentation)
  --
  +submitTopicProposal(dto : TopicProposalDTO, outlineFile : FileData) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +proposeTopic(lecturerId : String, dto : TopicProposalDTO, file : FileData) : ResearchTopic
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

TopicProposalForm "1" --> "1" TopicCatalogManager
TopicCatalogManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
TopicCatalogManager ..> IFileSecurityAndStorageSystem
@enduml
```

### 2.7.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Truy vấn đợt hiện hành `ResearchTopicDB.findActivePeriod()` kiểm tra thời hạn đề xuất theo đồng hồ máy chủ; lưu `ResearchTopic (PENDING_APPROVAL, isCoreLocked = false)` qua `ResearchTopicDB.saveTopic`, lấy danh sách Hội đồng qua `UserDB.findAvailableCouncilMembers()`, phát thông báo & ghi Audit trong cùng `@Transactional`.

```plantuml
@startuml
title Hình 2.7.3a — Biểu đồ tuần tự UC 2.7 Đề xuất đề tài (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":TopicProposalForm" as Form
participant ":TopicCatalogManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":UserDB" as UserDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

L -> Form : submitTopicProposal(dto, outlineFile)
activate Form
Form -> Mgr : proposeTopic(lecturerId, dto, outlineFile)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> TopicDB : findActivePeriod()
activate TopicDB
TopicDB --> Mgr : activePeriod
deactivate TopicDB
alt Proposal window open & 1 <= maxStudents <= 5
  Mgr -> TopicDB : saveTopic(newPendingTopic)
  activate TopicDB
  TopicDB --> Mgr : savedTopic
  deactivate TopicDB
  Mgr -> UserDB : findAvailableCouncilMembers()
  activate UserDB
  UserDB --> Mgr : councilAccounts
  deactivate UserDB
  Mgr -> INotif : broadcastNotification(councilAccounts, newProposalNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(proposeTopicEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : savedTopic
else Period closed or invalid quota
  Mgr --> Form : throw BusinessRuleException
end
deactivate Mgr
Form --> L : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.7.3b — VOPC UC 2.7 Đề xuất đề tài (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicProposalForm {
  (from Presentation)
  --
  +submitTopicProposal(dto : TopicProposalDTO, outlineFile : FileData) : void
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +proposeTopic(lecturerId : String, dto : TopicProposalDTO, file : FileData) : ResearchTopic
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findActivePeriod() : ResearchPeriod
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findAvailableCouncilMembers() : List<Account>
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicProposalForm "1" --> "1" TopicCatalogManager
TopicCatalogManager "1" --> "1" ResearchTopicDB
TopicCatalogManager "1" --> "1" UserDB
TopicCatalogManager ..> INotificationSystem
TopicCatalogManager ..> IAuditLogSystem
@enduml
```

### 2.7.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `TopicProposalForm` gửi `POST /api/topics` (`multipart/form-data` + Cookie + CSRF) tới `TopicCatalogApiController`, nhận `HTTP 201 Created (TopicDetailDTO)`.

```plantuml
@startuml
title Hình 2.7.4a — Biểu đồ tuần tự UC 2.7 Đề xuất đề tài (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":TopicProposalForm" as Form
participant ":TopicCatalogApiController" as Api
participant ":TopicCatalogManager" as Mgr

L -> Form : submitTopicProposal(dto, outlineFile)
activate Form
Form -> Api : POST /api/topics (multipart/form-data + Cookie + CSRF)
activate Api
Api -> Mgr : proposeTopic(lecturerId, proposalDTO, fileData)
activate Mgr
Mgr --> Api : ResearchTopic
deactivate Mgr
Api --> Form : HTTP 201 Created (TopicDetailDTO)
deactivate Api
Form --> L : displayPendingApprovalStatus()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.7.4b — VOPC UC 2.7 Đề xuất đề tài (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicProposalForm {
  (from Presentation)
  --
  +submitTopicProposal(dto : Object, outlineFile : File) : void
}

class TopicCatalogApiController {
  (from Application::Web API)
  --
  +postTopicProposal(dto : TopicProposalDTO, outline : MultipartFile) : ResponseEntity<TopicDetailDTO>
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +proposeTopic(lecturerId : String, dto : TopicProposalDTO, file : FileData) : ResearchTopic
}

TopicProposalForm ..> TopicCatalogApiController : HTTPS / multipart/form-data
TopicCatalogApiController "1" --> "1" TopicCatalogManager
@enduml
```

### 2.7.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.7)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. Giảng viên gửi `POST /api/topics` (`multipart/form-data` + Cookie + CSRF) qua `SecurityFilterChain` → `TopicCatalogApiController` → `TopicCatalogManager.proposeTopic`.
2. Máy chủ kiểm tra `@PreAuthorize("hasRole('LECTURER')")`, đối chiếu đợt đang mở (`ResearchTopicDB.findActivePeriod`) theo đồng hồ máy chủ và chỉ tiêu `1 <= maxStudents <= 5`.
3. Nếu đính kèm đề cương, gọi `IFileSecurityAndStorageSystem.uploadSecureAttachment(fileData, GUIDANCE_DOC)` (hợp đồng enum `GUIDANCE_DOC` theo `DE 2.4.2`, quét `ClamAV` đồng bộ ≤ 50 MB, fail-closed; đánh dấu/dọn tệp mồ côi nếu giao dịch DB rollback).
4. Trong `@Transactional`: lưu `ResearchTopic (PENDING_APPROVAL, isCoreLocked = false)` qua `ResearchTopicDB.saveTopic`, truy vấn danh sách Hội đồng từ `UserDB`, gửi `INotificationSystem.broadcastNotification` và ghi `IAuditLogSystem.recordImmutableLog` (`REQUIRED`) → trả `HTTP 201 Created (TopicDetailDTO)`.

```plantuml
@startuml
title Hình 2.7.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.7: Đề xuất đề tài nghiên cứu (Integrated Final)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":TopicProposalForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicCatalogApiController" as Api
participant ":TopicCatalogManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":UserDB" as UserDB
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

L -> Form : submitTopicProposal(dto, outlineFile)
activate Form
Form -> SecFilter : POST /api/topics (multipart/form-data + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
deactivate TokenStore
SecFilter -> Api : postTopicProposal(dto, multipartOutline)
activate Api
Api -> Mgr : proposeTopic(lecturerId, dto, fileData)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('LECTURER')")
Mgr -> TopicDB : findActivePeriod()
activate TopicDB
TopicDB --> Mgr : activePeriodOrNull
deactivate TopicDB
alt Proposal window closed or maxStudents not in 1..5
  Mgr --> Api : throw BusinessRuleException
  Api --> SecFilter : HTTP 422 Unprocessable Entity (ErrorDTO)
else Valid proposal
  opt outlineFile attached
    Mgr -> IFile : uploadSecureAttachment(fileData, GUIDANCE_DOC)
    activate IFile
    IFile --> Mgr : attachmentMetadata
    deactivate IFile
  end
  note right of Mgr : @Transactional (REQUIRED)
  Mgr -> TopicDB : saveTopic(newPendingTopic)
  activate TopicDB
  TopicDB --> Mgr : savedTopic
  deactivate TopicDB
  Mgr -> UserDB : findAvailableCouncilMembers()
  activate UserDB
  UserDB --> Mgr : councilAccounts
  deactivate UserDB
  Mgr -> INotif : broadcastNotification(councilAccounts, newProposalNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(proposeTopicEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : savedTopic
  deactivate Mgr
  Api --> SecFilter : HTTP 201 Created (TopicDetailDTO)
  deactivate Api
end
SecFilter --> Form : response
deactivate SecFilter
Form --> L : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.7.5b — VOPC Thiết kế cuối cùng UC 2.7: Đề xuất đề tài nghiên cứu (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicProposalForm {
  (from Presentation)
  --
  +submitTopicProposal(dto : Object, outlineFile : File) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicCatalogApiController {
  (from Application::Web API)
  --
  +postTopicProposal(dto : TopicProposalDTO, outline : MultipartFile) : ResponseEntity<TopicDetailDTO>
}

class TopicCatalogManager {
  (from Application::User Activities)
  --
  +proposeTopic(lecturerId : String, dto : TopicProposalDTO, file : FileData) : ResearchTopic
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findActivePeriod() : ResearchPeriod
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findAvailableCouncilMembers() : List<Account>
}

class ResearchPeriod {
  (from Business Services::Domain::ResearchTopic)
  -periodId : String
  -proposalStart : DateTime
  -proposalEnd : DateTime
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -title : String
  -maxStudents : int
  -status : TopicStatusEnum
  -isCoreLocked : boolean
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicProposalForm ..> TopicCatalogApiController : HTTPS/JSON
TopicCatalogApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
TopicCatalogApiController "1" --> "1" TopicCatalogManager
TopicCatalogManager "1" --> "1" ResearchTopicDB
TopicCatalogManager "1" --> "1" UserDB
TopicCatalogManager ..> IFileSecurityAndStorageSystem
TopicCatalogManager ..> INotificationSystem
TopicCatalogManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchPeriod
ResearchTopicDB "1" --> "0..*" ResearchTopic
@enduml
```

---

## 2.8. Phê duyệt sinh viên (UC 2.8) — *UC Trọng tâm Đồng thời & Khóa Bi quan (`R-07`, `B2`)*

### Bảng 2.8 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.8)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `TopicManagementForm` | `ApplicantApprovalForm` (`Presentation`) | Tách riêng màn hình duyệt hồ sơ sinh viên đăng ký (`DE Bảng 3.1`). |
| `RegistrationManager` | `TopicRegistrationManager` + `TopicRegistrationApiController` | Điều phối giao dịch nguyên tử phê duyệt / từ chối (bắt buộc lý do). |
| `ResearchTopic`, `TopicRegistration`, `StudentProfile` | `ResearchTopic`, `TopicRegistration`, `StudentPeriodMembership`, `Account` + `ResearchTopicDB`, `UserDB` | **Khóa bi quan theo thứ tự cố định `Account (SV) → ResearchTopic` (`SELECT ... FOR UPDATE`) + `refresh` (`B2`)** chống deadlock & vượt trần chỉ tiêu; ràng buộc `UNIQUE(studentId, periodId)` trên `StudentPeriodMembership` (`R-07`). |
| `Notification` + thiếu Audit | `INotificationSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | Khắc phục lỗi ảnh phân tích (gọi thông báo từ Manager thay vì Entity); bổ sung Audit (`R-05`). |

### 2.8.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)
- Tách `TopicManagementForm → ApplicantApprovalForm`, `RegistrationManager → TopicRegistrationManager`; đưa `StudentPeriodMembership` vào mô hình miền; chuyển toàn bộ thông báo về `TopicRegistrationManager → INotificationSystem` và bổ sung `IAuditLogSystem`.

```plantuml
@startuml
title Hình 2.8.1a — Biểu đồ tuần tự UC 2.8 Phê duyệt sinh viên (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ApplicantApprovalForm" as Form
participant ":TopicRegistrationManager" as Mgr
participant ":ResearchTopic" as Topic
participant ":TopicRegistration" as Reg
participant ":StudentPeriodMembership" as Mem
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

L -> Form : approveRegistration(registrationId)
activate Form
Form -> Mgr : approveStudentRegistration(lecturerId, registrationId)
activate Mgr
Mgr -> Topic : checkQuotaAndIncrement()
activate Topic
Topic --> Mgr : updatedTopic
deactivate Topic
Mgr -> Reg : markApproved()
activate Reg
Reg --> Mgr : approvedReg
deactivate Reg
Mgr -> Mem : createMembership(studentId, periodId, topicId)
activate Mem
Mem --> Mgr : membership
deactivate Mem
Mgr -> INotif : sendUserNotification(studentAccount, approvalNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(approveStudentEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : approvedReg
deactivate Mgr
Form --> L : displayApprovalSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.8.1b — VOPC UC 2.8 Phê duyệt sinh viên (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ApplicantApprovalForm {
  (from Presentation)
  --
  +approveRegistration(registrationId : String) : void
  +rejectRegistration(registrationId : String, reason : String) : void
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +getPendingRegistrationsByLecturer(lecturerId : String) : List<TopicRegistration>
  +approveStudentRegistration(lecturerId : String, registrationId : String) : TopicRegistration
  +rejectStudentRegistration(lecturerId : String, registrationId : String, reason : String) : TopicRegistration
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -maxStudents : int
  -approvedCount : int
  -status : TopicStatusEnum
}

class TopicRegistration {
  (from Business Services::Domain::ResearchTopic)
  -registrationId : String
  -status : RegistrationStatusEnum
  -rejectionReason : String
}

class StudentPeriodMembership {
  (from Business Services::Domain::ResearchTopic)
  -membershipId : String
  -studentId : String
  -periodId : String
  -topicId : String
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ApplicantApprovalForm "1" --> "1" TopicRegistrationManager
TopicRegistrationManager "1" --> "0..*" ResearchTopic
TopicRegistrationManager "1" --> "0..*" TopicRegistration
TopicRegistrationManager "1" --> "0..*" StudentPeriodMembership
TopicRegistrationManager ..> INotificationSystem
TopicRegistrationManager ..> IAuditLogSystem
ResearchTopic "1" -- "0..*" TopicRegistration
ResearchTopic "1" -- "0..*" StudentPeriodMembership
@enduml
```

### 2.8.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate` kiểm tra phiên & CSRF; `@PreAuthorize("hasRole('LECTURER')")` kết hợp kiểm tra quyền mức đối tượng (`topic.supervisorId == lecturerId`; vi phạm ghi `IAuditLogSystem [REQUIRES_NEW]` + trả `403 Forbidden`).

```plantuml
@startuml
title Hình 2.8.2a — Biểu đồ tuần tự UC 2.8 Phê duyệt sinh viên (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ApplicantApprovalForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicRegistrationManager" as Mgr
participant ":IAuditLogSystem" as IAudit

L -> Form : approveRegistration(registrationId)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
deactivate TokenStore
SecFilter -> Mgr : approveStudentRegistration(lecturerId, registrationId)
activate Mgr
Mgr -> Mgr : verifyLecturerOwnsTopic(lecturerId, registration.topicId)
alt Not supervisor of this topic
  Mgr -> IAudit : recordImmutableLog(forbiddenApprovalEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : error403Forbidden
else Authorized supervisor
  Mgr --> SecFilter : approvedRegistration
  deactivate Mgr
end
SecFilter --> Form : response
deactivate SecFilter
Form --> L : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.8.2b — VOPC UC 2.8 Phê duyệt sinh viên (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ApplicantApprovalForm {
  (from Presentation)
  --
  +approveRegistration(registrationId : String) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +approveStudentRegistration(lecturerId : String, registrationId : String) : TopicRegistration
  -verifyLecturerOwnsTopic(lecturerId : String, topicId : String) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ApplicantApprovalForm "1" --> "1" TopicRegistrationManager
TopicRegistrationManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
TopicRegistrationManager ..> IAuditLogSystem
@enduml
```

### 2.8.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch/Đồng thời (`with Persistence & Concurrency` — `R-07`, `B2`)
- **Trọng tâm kỹ thuật (`R-07` & `B2`):**
  1. Trong `@Transactional(REQUIRED)`, gọi `ResearchTopicDB.lockStudentAndTopic(studentId, topicId)` khóa bi quan theo **thứ tự cố định `Account (SV) → ResearchTopic` (`SELECT ... FOR UPDATE`)** và làm mới (`refresh`) trạng thái mới nhất từ CSDL để tránh đọc snapshot cũ trong JPA Persistence Context (`B2`).
  2. Kiểm tra lại `existsMembership(studentId, periodId) == false` và `approvedCount < maxStudents` sau khi đã giữ khóa.
  3. Lưu `StudentPeriodMembership` (`UNIQUE(studentId, periodId)` bảo vệ lớp thứ hai ở mức CSDL), cập nhật `TopicRegistration → APPROVED`, hủy các đơn chờ khác của SV trong cùng đợt (`cancelOtherPendingRegistrations`), tăng `approvedCount`; nếu chạm trần `maxStudents` chuyển `ResearchTopic → FULL_QUOTA` và từ chối tự động các đơn chờ còn lại (`rejectRemainingPendingForTopic`).
  4. Ghi `INotificationSystem` (Outbox) và `IAuditLogSystem` trong cùng giao dịch (không gửi Email đồng bộ khi đang giữ khóa).

```plantuml
@startuml
title Hình 2.8.3a — Biểu đồ tuần tự UC 2.8 Phê duyệt sinh viên (Bước 3: Tích hợp Persistence & Concurrency)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ApplicantApprovalForm" as Form
participant ":TopicRegistrationManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

L -> Form : approveRegistration(registrationId)
activate Form
Form -> Mgr : approveStudentRegistration(lecturerId, registrationId)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)\nFixed lock order: Account(SV) -> ResearchTopic
Mgr -> TopicDB : findRegistrationById(registrationId)
activate TopicDB
TopicDB --> Mgr : reg
deactivate TopicDB
Mgr -> TopicDB : lockStudentAndTopic(reg.studentId, reg.topicId)
activate TopicDB
note right of TopicDB : SELECT ... FOR UPDATE + refresh\n(avoid stale JPA First-Level Cache - B2)
TopicDB --> Mgr : lockedFreshTopic
deactivate TopicDB
Mgr -> TopicDB : existsMembership(reg.studentId, lockedFreshTopic.periodId)
activate TopicDB
TopicDB --> Mgr : alreadyApproved
deactivate TopicDB

alt !alreadyApproved & approvedCount < maxStudents & reg.status == PENDING
  Mgr -> TopicDB : saveMembership(studentPeriodMembership)
  activate TopicDB
  note right of TopicDB : UNIQUE(studentId, periodId)
  TopicDB --> Mgr : savedMembership
  deactivate TopicDB
  Mgr -> TopicDB : saveRegistration(approvedReg)
  activate TopicDB
  TopicDB --> Mgr : savedReg
  deactivate TopicDB
  Mgr -> TopicDB : cancelOtherPendingRegistrations(reg.studentId, lockedFreshTopic.periodId, reg.registrationId)
  activate TopicDB
  TopicDB --> Mgr : cancelledCount
  deactivate TopicDB
  Mgr -> TopicDB : saveTopic(topicWithIncrementedCount)
  activate TopicDB
  TopicDB --> Mgr : updatedTopic
  deactivate TopicDB
  opt updatedTopic.approvedCount == updatedTopic.maxStudents
    Mgr -> TopicDB : rejectRemainingPendingForTopic(updatedTopic.topicId, "FULL_QUOTA")
    activate TopicDB
    TopicDB --> Mgr : autoRejectedRegs
    deactivate TopicDB
    Mgr -> INotif : broadcastNotification(rejectedStudents, fullQuotaNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
  end
  Mgr -> INotif : sendUserNotification(studentAccount, approvalNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(approveStudentEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : savedReg
else Already approved in period OR Quota full
  Mgr --> Form : throw ConcurrencyConflictException (rollback TX)
end
deactivate Mgr
Form --> L : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.8.3b — VOPC UC 2.8 Phê duyệt sinh viên (Bước 3: Tích hợp Persistence & Concurrency)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ApplicantApprovalForm {
  (from Presentation)
  --
  +approveRegistration(registrationId : String) : void
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +approveStudentRegistration(lecturerId : String, registrationId : String) : TopicRegistration
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findRegistrationById(registrationId : String) : TopicRegistration
  +lockStudentAndTopic(studentId : String, topicId : String) : ResearchTopic
  +existsMembership(studentId : String, periodId : String) : boolean
  +saveMembership(m : StudentPeriodMembership) : StudentPeriodMembership
  +saveRegistration(reg : TopicRegistration) : TopicRegistration
  +cancelOtherPendingRegistrations(studentId : String, periodId : String, excludeRegId : String) : int
  +saveTopic(topic : ResearchTopic) : ResearchTopic
  +rejectRemainingPendingForTopic(topicId : String, reason : String) : List<TopicRegistration>
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -maxStudents : int
  -approvedCount : int
  -status : TopicStatusEnum
}

class StudentPeriodMembership {
  (from Business Services::Domain::ResearchTopic)
  -membershipId : String
  -studentId : String
  -periodId : String
  -topicId : String
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ApplicantApprovalForm "1" --> "1" TopicRegistrationManager
TopicRegistrationManager "1" --> "1" ResearchTopicDB
TopicRegistrationManager ..> INotificationSystem
TopicRegistrationManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopicDB "1" --> "0..*" StudentPeriodMembership
@enduml
```

### 2.8.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `ApplicantApprovalForm` gửi `POST /api/registrations/{registrationId}/approve` hoặc `POST /api/registrations/{registrationId}/reject` (JSON `{reason}`, Cookie + CSRF) tới `TopicRegistrationApiController`; khi tranh chấp chỉ tiêu hoặc SV đã trúng tuyển đề tài khác trả `HTTP 409 Conflict`.

```plantuml
@startuml
title Hình 2.8.4a — Biểu đồ tuần tự UC 2.8 Phê duyệt sinh viên (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ApplicantApprovalForm" as Form
participant ":TopicRegistrationApiController" as Api
participant ":TopicRegistrationManager" as Mgr

L -> Form : approveOrRejectRegistration(registrationId, decision, reason)
activate Form
alt Approve
  Form -> Api : POST /api/registrations/{id}/approve (Cookie + CSRF)
  activate Api
  Api -> Mgr : approveStudentRegistration(lecturerId, id)
  activate Mgr
  Mgr --> Api : TopicRegistration
  deactivate Mgr
  Api --> Form : HTTP 200 OK (RegistrationDTO)
  deactivate Api
else Reject
  Form -> Api : POST /api/registrations/{id}/reject (RejectReasonDTO + Cookie + CSRF)
  activate Api
  Api -> Mgr : rejectStudentRegistration(lecturerId, id, reason)
  activate Mgr
  Mgr --> Api : TopicRegistration
  deactivate Mgr
  Api --> Form : HTTP 200 OK (RegistrationDTO)
  deactivate Api
end
Form --> L : refreshPendingList()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.8.4b — VOPC UC 2.8 Phê duyệt sinh viên (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ApplicantApprovalForm {
  (from Presentation)
  --
  +approveRegistration(registrationId : String) : void
  +rejectRegistration(registrationId : String, reason : String) : void
}

class TopicRegistrationApiController {
  (from Application::Web API)
  --
  +getPendingRegistrations() : ResponseEntity<List<RegistrationDTO>>
  +postApprove(registrationId : String) : ResponseEntity<RegistrationDTO>
  +postReject(registrationId : String, req : RejectReasonDTO) : ResponseEntity<RegistrationDTO>
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +getPendingRegistrationsByLecturer(lecturerId : String) : List<TopicRegistration>
  +approveStudentRegistration(lecturerId : String, registrationId : String) : TopicRegistration
  +rejectStudentRegistration(lecturerId : String, registrationId : String, reason : String) : TopicRegistration
}

ApplicantApprovalForm ..> TopicRegistrationApiController : HTTPS/JSON (Fetch API)
TopicRegistrationApiController "1" --> "1" TopicRegistrationManager
@enduml
```

### 2.8.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.8)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. **Phê duyệt (`POST /api/registrations/{id}/approve`):** Qua mẫu `Protected HTTP Request` (`@PreAuthorize("hasRole('LECTURER')")`) → trong `@Transactional`:
   - Nạp sơ bộ `registrationId` để lấy `studentId`, `topicId`, sau đó khóa bi quan theo thứ tự cố định **`Account (SV) → ResearchTopic`** qua `ResearchTopicDB.lockStudentAndTopic(studentId, topicId)` kèm `refresh` (`B2`).
   - **Đọc lại bản ghi đơn đăng ký (`findRegistrationByIdForUpdate`) và ca đăng ký (`findShiftById`) dưới khóa**, xác nhận đầy đủ 5 điều kiện hiện hành: (a) `freshTopic.supervisorId == lecturerId`, (b) `freshReg.status == PENDING`, (c) ca đăng ký/đợt còn cho phép xét duyệt và `freshTopic.status == APPROVED`, (d) `!existsMembership(studentId, periodId)`, (e) `approvedCount < maxStudents`.
   - Tạo `StudentPeriodMembership` (`UNIQUE(studentId, periodId)`), cập nhật `freshReg → APPROVED`, hủy toàn bộ đơn chờ khác của SV trong cùng đợt (`cancelOtherPendingRegistrations`), tăng `approvedCount`; nếu chạm trần `maxStudents` đặt `freshTopic.status = FULL_QUOTA`, tự động từ chối các đơn chờ còn lại của đề tài (`rejectRemainingPendingForTopic`) và gửi thông báo tới các SV bị từ chối tự động.
   - Lưu Outbox (`INotificationSystem`) và `IAuditLogSystem` cùng commit → trả `HTTP 200 OK` (nếu đơn không còn `PENDING` / hết chỉ tiêu / SV đã trúng tuyển / ca đã đóng trả `HTTP 409 Conflict`).
2. **Từ chối (`POST /api/registrations/{id}/reject`):** Kiểm tra `reason` không rỗng (trống trả `422`) → trong `@Transactional` khóa đơn (`findRegistrationByIdForUpdate`) và nạp `ResearchTopic` kiểm tra `topic.supervisorId == lecturerId` (`403` + Audit `REQUIRES_NEW` nếu sai quyền) và `freshReg.status == PENDING` (`409` nếu đã xử lý) → cập nhật `REJECTED`, gửi thông báo lý do cho SV và ghi Audit cùng commit → trả `HTTP 200 OK`.

```plantuml
@startuml
title Hình 2.8.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.8: Phê duyệt sinh viên (Integrated Final)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ApplicantApprovalForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":TopicRegistrationApiController" as Api
participant ":TopicRegistrationManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

L -> Form : decideRegistration(registrationId, action, reason)
activate Form
alt Approve
  Form -> SecFilter : POST /api/registrations/{id}/approve (Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
  deactivate TokenStore
  SecFilter -> Api : postApprove(registrationId)
  activate Api
  Api -> Mgr : approveStudentRegistration(lecturerId, registrationId)
  activate Mgr
  note right of Mgr : @PreAuthorize("hasRole('LECTURER')")\n@Transactional (REQUIRED)
  Mgr -> TopicDB : findRegistrationById(registrationId)
  activate TopicDB
  TopicDB --> Mgr : regRef
  deactivate TopicDB
  Mgr -> TopicDB : lockStudentAndTopic(regRef.studentId, regRef.topicId)
  activate TopicDB
  note right of TopicDB : Fixed lock order: Account(SV) -> ResearchTopic\nSELECT ... FOR UPDATE + refresh (B2)
  TopicDB --> Mgr : freshTopic
  deactivate TopicDB
  Mgr -> TopicDB : findRegistrationByIdForUpdate(registrationId)
  activate TopicDB
  TopicDB --> Mgr : freshReg
  deactivate TopicDB
  Mgr -> TopicDB : findShiftById(freshTopic.shiftId)
  activate TopicDB
  TopicDB --> Mgr : shift
  deactivate TopicDB
  alt freshTopic.supervisorId != lecturerId
    Mgr -> IAudit : recordImmutableLog(forbiddenApprovalEvent)
    activate IAudit
    note right of IAudit : REQUIRES_NEW
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : throw AccessDeniedException
    Api --> SecFilter : HTTP 403 Forbidden
  else Authorized supervisor
    Mgr -> TopicDB : existsMembership(freshReg.studentId, freshTopic.periodId)
    activate TopicDB
    TopicDB --> Mgr : alreadyApproved
    deactivate TopicDB
    alt freshReg.status == PENDING & shift allows approval & freshTopic.status == APPROVED & !alreadyApproved & approvedCount < maxStudents
      Mgr -> TopicDB : saveMembership(membership)
      activate TopicDB
      note right of TopicDB : UNIQUE(studentId, periodId)
      TopicDB --> Mgr : savedMembership
      deactivate TopicDB
      Mgr -> TopicDB : saveRegistration(approvedReg)
      activate TopicDB
      TopicDB --> Mgr : savedReg
      deactivate TopicDB
      Mgr -> TopicDB : cancelOtherPendingRegistrations(freshReg.studentId, freshTopic.periodId, freshReg.registrationId)
      activate TopicDB
      TopicDB --> Mgr : cancelledCount
      deactivate TopicDB
      Mgr -> TopicDB : saveTopic(updatedTopicWithStatus)
      activate TopicDB
      TopicDB --> Mgr : savedTopic
      deactivate TopicDB
      opt savedTopic.approvedCount == savedTopic.maxStudents (status = FULL_QUOTA)
        Mgr -> TopicDB : rejectRemainingPendingForTopic(savedTopic.topicId, "FULL_QUOTA")
        activate TopicDB
        TopicDB --> Mgr : autoRejectedRegs
        deactivate TopicDB
        Mgr -> INotif : broadcastNotification(rejectedStudents, fullQuotaNotif)
        activate INotif
        INotif --> Mgr : void
        deactivate INotif
      end
      Mgr -> INotif : sendUserNotification(studentAccount, approvalNotif)
      activate INotif
      INotif --> Mgr : void
      deactivate INotif
      Mgr -> IAudit : recordImmutableLog(approveStudentEvent)
      activate IAudit
      IAudit --> Mgr : auditLog
      deactivate IAudit
      Mgr --> Api : savedReg
      Api --> SecFilter : HTTP 200 OK (RegistrationDTO)
    else Registration not PENDING / Shift closed / Quota full / Already approved
      Mgr --> Api : throw ConcurrencyConflictException
      deactivate Mgr
      Api --> SecFilter : HTTP 409 Conflict (ErrorDTO)
      deactivate Api
    end
  end
  SecFilter --> Form : response
  deactivate SecFilter
else Reject with mandatory reason
  Form -> SecFilter : POST /api/registrations/{id}/reject (RejectReasonDTO + Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
  deactivate TokenStore
  SecFilter -> Api : postReject(registrationId, req)
  activate Api
  Api -> Mgr : rejectStudentRegistration(lecturerId, registrationId, req.reason)
  activate Mgr
  alt Reason is blank
    Mgr --> Api : throw ValidationException
    Api --> SecFilter : HTTP 422 Unprocessable Entity
  else Non-blank reason
    note right of Mgr : @Transactional (REQUIRED)
    Mgr -> TopicDB : findRegistrationByIdForUpdate(registrationId)
    activate TopicDB
    TopicDB --> Mgr : freshReg
    deactivate TopicDB
    Mgr -> TopicDB : findTopicById(freshReg.topicId)
    activate TopicDB
    TopicDB --> Mgr : topic
    deactivate TopicDB
    alt topic.supervisorId != lecturerId
      Mgr -> IAudit : recordImmutableLog(forbiddenRejectEvent)
      activate IAudit
      note right of IAudit : REQUIRES_NEW
      IAudit --> Mgr : auditLog
      deactivate IAudit
      Mgr --> Api : throw AccessDeniedException
      Api --> SecFilter : HTTP 403 Forbidden
    else freshReg.status != PENDING
      Mgr --> Api : throw ConcurrencyConflictException
      Api --> SecFilter : HTTP 409 Conflict
    else Authorized & PENDING
      Mgr -> TopicDB : saveRegistration(rejectedReg)
      activate TopicDB
      TopicDB --> Mgr : savedReg
      deactivate TopicDB
      Mgr -> INotif : sendUserNotification(studentAccount, rejectionNotif)
      activate INotif
      INotif --> Mgr : void
      deactivate INotif
      Mgr -> IAudit : recordImmutableLog(rejectStudentEvent)
      activate IAudit
      IAudit --> Mgr : auditLog
      deactivate IAudit
      Mgr --> Api : savedReg
      deactivate Mgr
      Api --> SecFilter : HTTP 200 OK (RegistrationDTO)
      deactivate Api
    end
  end
  SecFilter --> Form : response
  deactivate SecFilter
end
Form --> L : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.8.5b — VOPC Thiết kế cuối cùng UC 2.8: Phê duyệt sinh viên (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ApplicantApprovalForm {
  (from Presentation)
  --
  +decideRegistration(registrationId : String, action : ApprovalActionEnum, reason : String) : void
  +displayOutcome() : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class TopicRegistrationApiController {
  (from Application::Web API)
  --
  +getPendingRegistrations() : ResponseEntity<List<RegistrationDTO>>
  +postApprove(registrationId : String) : ResponseEntity<RegistrationDTO>
  +postReject(registrationId : String, req : RejectReasonDTO) : ResponseEntity<RegistrationDTO>
}

class TopicRegistrationManager {
  (from Application::Student & Lecturer Activities)
  --
  +getPendingRegistrationsByLecturer(lecturerId : String) : List<TopicRegistration>
  +approveStudentRegistration(lecturerId : String, registrationId : String) : TopicRegistration
  +rejectStudentRegistration(lecturerId : String, registrationId : String, reason : String) : TopicRegistration
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findRegistrationById(registrationId : String) : TopicRegistration
  +findRegistrationByIdForUpdate(registrationId : String) : TopicRegistration
  +findTopicById(topicId : String) : ResearchTopic
  +findShiftById(shiftId : String) : RegistrationShift
  +lockStudentAndTopic(studentId : String, topicId : String) : ResearchTopic
  +existsMembership(studentId : String, periodId : String) : boolean
  +saveMembership(m : StudentPeriodMembership) : StudentPeriodMembership
  +saveRegistration(reg : TopicRegistration) : TopicRegistration
  +cancelOtherPendingRegistrations(studentId : String, periodId : String, excludeRegId : String) : int
  +saveTopic(topic : ResearchTopic) : ResearchTopic
  +rejectRemainingPendingForTopic(topicId : String, reason : String) : List<TopicRegistration>
}

class RegistrationShift {
  (from Business Services::Domain::ResearchTopic)
  -shiftId : String
  -status : ShiftStatusEnum
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -shiftId : String
  -periodId : String
  -supervisorId : String
  -maxStudents : int
  -approvedCount : int
  -status : TopicStatusEnum
}

class TopicRegistration {
  (from Business Services::Domain::ResearchTopic)
  -registrationId : String
  -studentId : String
  -status : RegistrationStatusEnum
  -rejectionReason : String
}

class StudentPeriodMembership {
  (from Business Services::Domain::ResearchTopic)
  -membershipId : String
  -studentId : String
  -periodId : String
  -topicId : String
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ApplicantApprovalForm ..> TopicRegistrationApiController : HTTPS/JSON
TopicRegistrationApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
TopicRegistrationApiController "1" --> "1" TopicRegistrationManager
TopicRegistrationManager "1" --> "1" ResearchTopicDB
TopicRegistrationManager ..> INotificationSystem
TopicRegistrationManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" RegistrationShift
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopicDB "1" --> "0..*" TopicRegistration
ResearchTopicDB "1" --> "0..*" StudentPeriodMembership
ResearchTopic "1" -- "0..*" TopicRegistration
ResearchTopic "1" -- "0..*" StudentPeriodMembership
@enduml
```
---

## 2.9. Theo dõi báo cáo (UC 2.9)

### Bảng 2.9 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.9)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `ReportSubmissionForm` | `ReportTrackingForm` (`Presentation`) | Tách riêng màn hình theo dõi & chấm báo cáo của GVHD (`DE Bảng 3.1`). |
| `ReportTrackingManager` | `ReportTrackingManager` + `ProgressReportApiController` | Xem danh sách báo cáo của nhóm hướng dẫn, tải tệp qua `IFileSecurityAndStorageSystem.retrieveAttachment` (`403/404` `B4`), chấm điểm quá trình hoặc gửi nhắc hạn. |
| `ResearchTopic`, `ProgressReport`, `AuditLog`, `Notification` | `ResearchTopic`, `ProgressReport` + `ResearchTopicDB` + `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem` | Chấm điểm quá trình (0–10) + nhận xét + ghi Audit + thông báo nhóm SV trong cùng `@Transactional`. |

### 2.9.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.9.1a — Biểu đồ tuần tự UC 2.9 Theo dõi báo cáo (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ReportTrackingForm" as Form
participant ":ReportTrackingManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":ProgressReport" as Report
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

opt Download student report file
  L -> Form : downloadReportFile(reportId, fileId)
  activate Form
  Form -> Mgr : downloadReportFile(lecturerId, reportId, fileId)
  activate Mgr
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  IFile --> Mgr : fileData
  deactivate IFile
  Mgr --> Form : fileData
  deactivate Mgr
  Form --> L : saveFile()
end

alt Evaluate submitted report
  L -> Form : submitProcessScore(reportId, score, comment)
  Form -> Mgr : evaluateProgressReport(lecturerId, reportId, score, comment)
  activate Mgr
  Mgr -> Report : recordProcessEvaluation(score, comment)
  activate Report
  Report --> Mgr : evaluatedReport
  deactivate Report
  Mgr -> IAudit : recordImmutableLog(processScoreEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr -> INotif : broadcastNotification(groupMembers, processGradeNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr --> Form : evaluatedReport
  deactivate Mgr
  Form --> L : showEvaluationSaved()
else Send overdue reminder
  L -> Form : sendOverdueReminder(topicId)
  Form -> Mgr : sendOverdueReminder(lecturerId, topicId)
  activate Mgr
  Mgr -> INotif : broadcastNotification(groupMembers, overdueReminderNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr --> Form : reminderSent
  deactivate Mgr
  Form --> L : showReminderSent()
end
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.9.1b — VOPC UC 2.9 Theo dõi báo cáo (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportTrackingForm {
  (from Presentation)
  --
  +downloadReportFile(reportId : String, fileId : String) : void
  +submitProcessScore(reportId : String, score : float, comment : String) : void
  +sendOverdueReminder(topicId : String) : void
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +getReportsBySupervisor(lecturerId : String, topicId : String) : List<ProgressReport>
  +downloadReportFile(actorId : String, reportId : String, fileId : String) : FileData
  +evaluateProgressReport(lecturerId : String, reportId : String, score : float, comment : String) : ProgressReport
  +sendOverdueReminder(lecturerId : String, topicId : String) : void
}

class ProgressReport {
  (from Business Services::Domain::ResearchTopic)
  -reportId : String
  -processScore : float
  -lecturerComment : String
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +retrieveAttachment(fileId : String) : FileData
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportTrackingForm "1" --> "1" ReportTrackingManager
ReportTrackingManager "1" --> "0..*" ProgressReport
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> INotificationSystem
ReportTrackingManager ..> IAuditLogSystem
@enduml
```

### 2.9.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- Xác thực phiên & CSRF qua `SecurityFilterChain` + `SessionTokenStore`; `@PreAuthorize("hasRole('LECTURER')")` + kiểm tra đối tượng (`topic.supervisorId == lecturerId`); tải tệp báo cáo qua `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` có nhánh `403/404` (`B4`).

```plantuml
@startuml
title Hình 2.9.2a — Biểu đồ tuần tự UC 2.9 Theo dõi báo cáo (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ReportTrackingForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ReportTrackingManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":IAuditLogSystem" as IAudit

L -> Form : downloadReportFile(reportId, fileId)
activate Form
Form -> SecFilter : processRequest(cookieToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
deactivate TokenStore
SecFilter -> Mgr : downloadReportFile(lecturerId, reportId, fileId)
activate Mgr
Mgr -> Mgr : verifyLecturerSupervisesReport(lecturerId, reportId)
alt Not supervisor of this topic
  Mgr -> IAudit : recordImmutableLog(forbiddenDownloadEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : error403Forbidden
else Authorized supervisor
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  alt CLEAN & exists
    IFile --> Mgr : fileData
    Mgr --> SecFilter : fileData
  else Unavailable / not CLEAN
    IFile --> Mgr : throw AttachmentUnavailableException
    deactivate IFile
    Mgr --> SecFilter : error404NotFound
    deactivate Mgr
  end
end
SecFilter --> Form : response
deactivate SecFilter
Form --> L : downloadOrShowError()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.9.2b — VOPC UC 2.9 Theo dõi báo cáo (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportTrackingForm {
  (from Presentation)
  --
  +downloadReportFile(reportId : String, fileId : String) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +downloadReportFile(actorId : String, reportId : String, fileId : String) : FileData
  -verifyLecturerSupervisesReport(lecturerId : String, reportId : String) : void
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +retrieveAttachment(fileId : String) : FileData
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportTrackingForm "1" --> "1" ReportTrackingManager
ReportTrackingManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> IAuditLogSystem
@enduml
```

### 2.9.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Truy xuất `ProgressReport` và `ResearchTopic` qua `ResearchTopicDB`; trong `@Transactional` lưu điểm quá trình (`ResearchTopicDB.saveProgressReport`), ghi `AuditLog` (giá trị cũ/mới) và phát thông báo Outbox cùng commit.

```plantuml
@startuml
title Hình 2.9.3a — Biểu đồ tuần tự UC 2.9 Theo dõi báo cáo (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ReportTrackingForm" as Form
participant ":ReportTrackingManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

L -> Form : submitProcessScore(reportId, score, comment)
activate Form
Form -> Mgr : evaluateProgressReport(lecturerId, reportId, score, comment)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> TopicDB : findReportById(reportId)
activate TopicDB
TopicDB --> Mgr : report
deactivate TopicDB
Mgr -> TopicDB : saveProgressReport(evaluatedReport)
activate TopicDB
TopicDB --> Mgr : savedReport
deactivate TopicDB
Mgr -> IAudit : recordImmutableLog(processScoreEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr -> INotif : broadcastNotification(groupMembers, processGradeNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr --> Form : savedReport
deactivate Mgr
Form --> L : displaySavedEvaluation()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.9.3b — VOPC UC 2.9 Theo dõi báo cáo (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportTrackingForm {
  (from Presentation)
  --
  +submitProcessScore(reportId : String, score : float, comment : String) : void
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +evaluateProgressReport(lecturerId : String, reportId : String, score : float, comment : String) : ProgressReport
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findReportById(reportId : String) : ProgressReport
  +findReportsByTopic(topicId : String) : List<ProgressReport>
  +saveProgressReport(report : ProgressReport) : ProgressReport
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportTrackingForm "1" --> "1" ReportTrackingManager
ReportTrackingManager "1" --> "1" ResearchTopicDB
ReportTrackingManager ..> INotificationSystem
ReportTrackingManager ..> IAuditLogSystem
@enduml
```

### 2.9.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `ReportTrackingForm` gọi `GET /api/topics/{topicId}/reports`, `GET /api/reports/{reportId}/files/{fileId}`, `PUT /api/reports/{reportId}/evaluation` và `POST /api/topics/{topicId}/reports/remind` qua `ProgressReportApiController`.

```plantuml
@startuml
title Hình 2.9.4a — Biểu đồ tuần tự UC 2.9 Theo dõi báo cáo (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ReportTrackingForm" as Form
participant ":ProgressReportApiController" as Api
participant ":ReportTrackingManager" as Mgr

L -> Form : submitProcessScore(reportId, score, comment)
activate Form
Form -> Api : PUT /api/reports/{reportId}/evaluation (ProcessEvaluationDTO + Cookie + CSRF)
activate Api
Api -> Mgr : evaluateProgressReport(lecturerId, reportId, dto.score, dto.comment)
activate Mgr
Mgr --> Api : ProgressReport
deactivate Mgr
Api --> Form : HTTP 200 OK (ProgressReportDTO)
deactivate Api
Form --> L : updateReportRow()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.9.4b — VOPC UC 2.9 Theo dõi báo cáo (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportTrackingForm {
  (from Presentation)
  --
  +downloadReportFile(reportId : String, fileId : String) : void
  +submitProcessScore(reportId : String, score : float, comment : String) : void
  +sendOverdueReminder(topicId : String) : void
}

class ProgressReportApiController {
  (from Application::Web API)
  --
  +getTopicReports(topicId : String) : ResponseEntity<List<ProgressReportDTO>>
  +getReportFile(reportId : String, fileId : String) : ResponseEntity<Resource>
  +putReportEvaluation(reportId : String, dto : ProcessEvaluationDTO) : ResponseEntity<ProgressReportDTO>
  +postOverdueReminder(topicId : String) : ResponseEntity<Void>
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +getReportsBySupervisor(lecturerId : String, topicId : String) : List<ProgressReport>
  +downloadReportFile(actorId : String, reportId : String, fileId : String) : FileData
  +evaluateProgressReport(lecturerId : String, reportId : String, score : float, comment : String) : ProgressReport
  +sendOverdueReminder(lecturerId : String, topicId : String) : void
}

ReportTrackingForm ..> ProgressReportApiController : HTTPS/JSON (Fetch API)
ProgressReportApiController "1" --> "1" ReportTrackingManager
@enduml
```

### 2.9.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.9)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. GVHD tải tệp báo cáo (`GET /api/reports/{reportId}/files/{fileId}`): qua mẫu `Protected HTTP Request`, xác nhận GVHD sở hữu đề tài và **`fileId == report.attachmentFileId`** (tránh IDOR), rồi gọi `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` (từ chối trả `403`, không khớp/chưa sạch/unavailable trả `404` theo `B4`).
2. GVHD chấm điểm quá trình (`PUT /api/reports/{reportId}/evaluation`, CSRF): kiểm tra điểm trong `[0.0, 10.0]` và đề tài chưa chốt điểm nghiệm thu/khóa đợt, lưu `ProgressReport` qua `ResearchTopicDB`, bảo toàn lịch sử thay đổi qua `IAuditLogSystem` (giá trị cũ/mới) và phát `INotificationSystem.broadcastNotification` cho nhóm SV trong cùng `@Transactional`.
3. GVHD nhắc hạn (`POST /api/topics/{topicId}/reports/remind`, CSRF): kiểm tra quyền GVHD và áp dụng giới hạn chống gửi nhắc lặp không chủ ý (cooldown theo `topicId`) trước khi phát `INotificationSystem.broadcastNotification`.

```plantuml
@startuml
title Hình 2.9.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.9: Theo dõi báo cáo (Integrated Final)
autonumber
skinparam shadowing false

actor "Lecturer" as L
participant ":ReportTrackingForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ProgressReportApiController" as Api
participant ":ReportTrackingManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

opt Download submitted report file
  L -> Form : downloadReportFile(reportId, fileId)
  activate Form
  Form -> SecFilter : GET /api/reports/{reportId}/files/{fileId} (Cookie)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
  deactivate TokenStore
  SecFilter -> Api : getReportFile(reportId, fileId)
  activate Api
  Api -> Mgr : downloadReportFile(lecturerId, reportId, fileId)
  activate Mgr
  Mgr -> TopicDB : findReportById(reportId)
  activate TopicDB
  TopicDB --> Mgr : report
  deactivate TopicDB
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  alt Authorized & CLEAN
    IFile --> Mgr : fileData
    Mgr --> Api : fileData
    Api --> SecFilter : HTTP 200 OK (stream)
  else Forbidden / Not found or unavailable
    IFile --> Mgr : throw AccessDeniedOrUnavailableException
    deactivate IFile
    Mgr --> Api : error403Or404
    deactivate Mgr
    Api --> SecFilter : HTTP 403 / 404
    deactivate Api
  end
  SecFilter --> Form : fileOrError
  deactivate SecFilter
  Form --> L : saveOrShowError()
end

alt Evaluate submitted report
  L -> Form : submitProcessScore(reportId, score, comment)
  Form -> SecFilter : PUT /api/reports/{reportId}/evaluation (DTO + Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
  deactivate TokenStore
  SecFilter -> Api : putReportEvaluation(reportId, dto)
  activate Api
  Api -> Mgr : evaluateProgressReport(lecturerId, reportId, dto.score, dto.comment)
  activate Mgr
  note right of Mgr : @PreAuthorize("hasRole('LECTURER')")\n@Transactional (REQUIRED)
  Mgr -> TopicDB : findReportById(reportId)
  activate TopicDB
  TopicDB --> Mgr : report
  deactivate TopicDB
  alt Score in 0..10 & authorized supervisor
    Mgr -> TopicDB : saveProgressReport(evaluatedReport)
    activate TopicDB
    TopicDB --> Mgr : savedReport
    deactivate TopicDB
    Mgr -> IAudit : recordImmutableLog(processScoreEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr -> INotif : broadcastNotification(groupMembers, processGradeNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr --> Api : savedReport
    Api --> SecFilter : HTTP 200 OK (ProgressReportDTO)
  else Invalid score or forbidden
    Mgr --> Api : throw ValidationOrAccessException
    deactivate Mgr
    Api --> SecFilter : HTTP 422 / 403
    deactivate Api
  end
  SecFilter --> Form : response
  deactivate SecFilter
else Send overdue reminder
  L -> Form : sendOverdueReminder(topicId)
  Form -> SecFilter : POST /api/topics/{topicId}/reports/remind (Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(lecturerId, LECTURER)
  deactivate TokenStore
  SecFilter -> Api : postOverdueReminder(topicId)
  activate Api
  Api -> Mgr : sendOverdueReminder(lecturerId, topicId)
  activate Mgr
  Mgr -> TopicDB : findTopicById(topicId)
  activate TopicDB
  TopicDB --> Mgr : topic
  deactivate TopicDB
  Mgr -> INotif : broadcastNotification(groupMembers, overdueReminderNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr --> Api : void
  deactivate Mgr
  Api --> SecFilter : HTTP 204 No Content
  deactivate Api
  SecFilter --> Form : response
  deactivate SecFilter
end
Form --> L : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.9.5b — VOPC Thiết kế cuối cùng UC 2.9: Theo dõi báo cáo (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class ReportTrackingForm {
  (from Presentation)
  --
  +downloadReportFile(reportId : String, fileId : String) : void
  +submitProcessScore(reportId : String, score : float, comment : String) : void
  +sendOverdueReminder(topicId : String) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class ProgressReportApiController {
  (from Application::Web API)
  --
  +getTopicReports(topicId : String) : ResponseEntity<List<ProgressReportDTO>>
  +getReportFile(reportId : String, fileId : String) : ResponseEntity<Resource>
  +putReportEvaluation(reportId : String, dto : ProcessEvaluationDTO) : ResponseEntity<ProgressReportDTO>
  +postOverdueReminder(topicId : String) : ResponseEntity<Void>
}

class ReportTrackingManager {
  (from Application::Student & Lecturer Activities)
  --
  +getReportsBySupervisor(lecturerId : String, topicId : String) : List<ProgressReport>
  +downloadReportFile(actorId : String, reportId : String, fileId : String) : FileData
  +evaluateProgressReport(lecturerId : String, reportId : String, score : float, comment : String) : ProgressReport
  +sendOverdueReminder(lecturerId : String, topicId : String) : void
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicById(topicId : String) : ResearchTopic
  +findReportById(reportId : String) : ProgressReport
  +findReportsByTopic(topicId : String) : List<ProgressReport>
  +saveProgressReport(report : ProgressReport) : ProgressReport
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -supervisorId : String
}

class ProgressReport {
  (from Business Services::Domain::ResearchTopic)
  -reportId : String
  -attachmentFileId : String
  -processScore : float
  -lecturerComment : String
}

interface IFileSecurityAndStorageSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +retrieveAttachment(fileId : String) : FileData
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

ReportTrackingForm ..> ProgressReportApiController : HTTPS/JSON
ProgressReportApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
ProgressReportApiController "1" --> "1" ReportTrackingManager
ReportTrackingManager "1" --> "1" ResearchTopicDB
ReportTrackingManager ..> IFileSecurityAndStorageSystem
ReportTrackingManager ..> INotificationSystem
ReportTrackingManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopicDB "1" --> "0..*" ProgressReport
ResearchTopic "1" -- "0..*" ProgressReport
@enduml
```

---

## 2.10. Phê duyệt đề tài (UC 2.10)

### Bảng 2.10 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.10)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `CouncilEvaluationForm` | `TopicApprovalForm` (`Presentation`) | Tách riêng màn hình duyệt đề tài của Hội đồng khoa (`DE Bảng 3.1`). |
| `EvaluationAndAppealManager` | `CouncilEvaluationManager` + `EvaluationApiController` | Phê duyệt chuyển `APPROVED` + khóa trường cốt lõi (`isCoreLocked = true`); từ chối bắt buộc lý do. |
| `ResearchTopic`, `AuditLog`, `Notification` | `ResearchTopic` + `ResearchTopicDB` + `INotificationSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | `@PreAuthorize("hasRole('COUNCIL_MEMBER')")`, `@Transactional` nguyên tử gồm cập nhật trạng thái + Audit + thông báo GVHD. |

### 2.10.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.10.1a — Biểu đồ tuần tự UC 2.10 Phê duyệt đề tài (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":TopicApprovalForm" as Form
participant ":CouncilEvaluationManager" as Mgr
participant ":ResearchTopic" as Topic
participant ":IAuditLogSystem" as IAudit
participant ":INotificationSystem" as INotif

alt Approve topic
  C -> Form : approveTopic(topicId)
  activate Form
  Form -> Mgr : approveTopic(councilMemberId, topicId)
  activate Mgr
  Mgr -> Topic : approveAndLockCoreFields()
  activate Topic
  Topic --> Mgr : approvedTopic
  deactivate Topic
  Mgr -> IAudit : recordImmutableLog(approveTopicEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr -> INotif : sendUserNotification(supervisorAccount, topicApprovedNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr --> Form : approvedTopic
  deactivate Mgr
else Reject topic
  C -> Form : rejectTopic(topicId, reason)
  Form -> Mgr : rejectTopic(councilMemberId, topicId, reason)
  activate Mgr
  Mgr -> Topic : rejectWithReason(reason)
  activate Topic
  Topic --> Mgr : rejectedTopic
  deactivate Topic
  Mgr -> IAudit : recordImmutableLog(rejectTopicEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr -> INotif : sendUserNotification(supervisorAccount, topicRejectedNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr --> Form : rejectedTopic
  deactivate Mgr
end
Form --> C : displayDecisionResult()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.10.1b — VOPC UC 2.10 Phê duyệt đề tài (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicApprovalForm {
  (from Presentation)
  --
  +approveTopic(topicId : String) : void
  +rejectTopic(topicId : String, reason : String) : void
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +getPendingApprovalTopics() : List<ResearchTopic>
  +approveTopic(councilMemberId : String, topicId : String) : ResearchTopic
  +rejectTopic(councilMemberId : String, topicId : String, reason : String) : ResearchTopic
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -status : TopicStatusEnum
  -isCoreLocked : boolean
  -rejectionReason : String
  --
  +approveAndLockCoreFields() : void
  +rejectWithReason(reason : String) : void
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicApprovalForm "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager "1" --> "0..*" ResearchTopic
CouncilEvaluationManager ..> INotificationSystem
CouncilEvaluationManager ..> IAuditLogSystem
@enduml
```

### 2.10.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate` xác thực phiên & CSRF; `@PreAuthorize("hasRole('COUNCIL_MEMBER')")` + chặn xung đột lợi ích (thành viên Hội đồng không tự duyệt đề tài do chính mình đề xuất).

```plantuml
@startuml
title Hình 2.10.2a — Biểu đồ tuần tự UC 2.10 Phê duyệt đề tài (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":TopicApprovalForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":CouncilEvaluationManager" as Mgr
participant ":IAuditLogSystem" as IAudit

C -> Form : approveTopic(topicId)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
deactivate TokenStore
SecFilter -> Mgr : approveTopic(memberId, topicId)
activate Mgr
Mgr -> Mgr : verifyNoSelfApprovalConflict(memberId, topic)
alt Self-approval conflict
  Mgr -> IAudit : recordImmutableLog(conflictDeniedEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : error403Forbidden
else Authorized
  Mgr --> SecFilter : approvedTopic
  deactivate Mgr
end
SecFilter --> Form : response
deactivate SecFilter
Form --> C : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.10.2b — VOPC UC 2.10 Phê duyệt đề tài (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicApprovalForm {
  (from Presentation)
  --
  +approveTopic(topicId : String) : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +approveTopic(councilMemberId : String, topicId : String) : ResearchTopic
  -verifyNoSelfApprovalConflict(memberId : String, topic : ResearchTopic) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicApprovalForm "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
CouncilEvaluationManager ..> IAuditLogSystem
@enduml
```

### 2.10.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Truy vấn `ResearchTopicDB.findTopicsByStatus(PENDING_APPROVAL)`; trong `@Transactional`, kiểm tra trạng thái `PENDING_APPROVAL` (tránh hai thành viên duyệt đè nhau), cập nhật `ResearchTopicDB.saveTopic`, ghi `AuditLog` và Outbox `INotificationSystem` trong cùng giao dịch.

```plantuml
@startuml
title Hình 2.10.3a — Biểu đồ tuần tự UC 2.10 Phê duyệt đề tài (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":TopicApprovalForm" as Form
participant ":CouncilEvaluationManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IAuditLogSystem" as IAudit
participant ":INotificationSystem" as INotif

C -> Form : approveTopic(topicId)
activate Form
Form -> Mgr : approveTopic(memberId, topicId)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> TopicDB : findTopicById(topicId)
activate TopicDB
TopicDB --> Mgr : topic
deactivate TopicDB
alt topic.status == PENDING_APPROVAL
  Mgr -> TopicDB : saveTopic(approvedAndLockedTopic)
  activate TopicDB
  TopicDB --> Mgr : savedTopic
  deactivate TopicDB
  Mgr -> IAudit : recordImmutableLog(approveTopicEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr -> INotif : sendUserNotification(supervisorAccount, topicApprovedNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr --> Form : savedTopic
else Already processed
  Mgr --> Form : throw IllegalStateConflictException
end
deactivate Mgr
Form --> C : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.10.3b — VOPC UC 2.10 Phê duyệt đề tài (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicApprovalForm {
  (from Presentation)
  --
  +approveTopic(topicId : String) : void
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +getPendingApprovalTopics() : List<ResearchTopic>
  +approveTopic(councilMemberId : String, topicId : String) : ResearchTopic
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicsByStatus(status : TopicStatusEnum) : List<ResearchTopic>
  +findTopicById(topicId : String) : ResearchTopic
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicApprovalForm "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager "1" --> "1" ResearchTopicDB
CouncilEvaluationManager ..> INotificationSystem
CouncilEvaluationManager ..> IAuditLogSystem
@enduml
```

### 2.10.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `TopicApprovalForm` gửi `GET /api/council/topics/pending`, `POST /api/council/topics/{topicId}/approve` hoặc `POST /api/council/topics/{topicId}/reject` (JSON `{reason}`, Cookie + CSRF) tới `EvaluationApiController`.

```plantuml
@startuml
title Hình 2.10.4a — Biểu đồ tuần tự UC 2.10 Phê duyệt đề tài (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":TopicApprovalForm" as Form
participant ":EvaluationApiController" as Api
participant ":CouncilEvaluationManager" as Mgr

C -> Form : approveTopic(topicId)
activate Form
Form -> Api : POST /api/council/topics/{topicId}/approve (Cookie + CSRF)
activate Api
Api -> Mgr : approveTopic(memberId, topicId)
activate Mgr
Mgr --> Api : ResearchTopic
deactivate Mgr
Api --> Form : HTTP 200 OK (TopicDetailDTO)
deactivate Api
Form --> C : refreshPendingTopics()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.10.4b — VOPC UC 2.10 Phê duyệt đề tài (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicApprovalForm {
  (from Presentation)
  --
  +approveTopic(topicId : String) : void
  +rejectTopic(topicId : String, reason : String) : void
}

class EvaluationApiController {
  (from Application::Web API)
  --
  +getPendingTopics() : ResponseEntity<List<TopicSummaryDTO>>
  +postApproveTopic(topicId : String) : ResponseEntity<TopicDetailDTO>
  +postRejectTopic(topicId : String, req : RejectReasonDTO) : ResponseEntity<TopicDetailDTO>
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +getPendingApprovalTopics() : List<ResearchTopic>
  +approveTopic(councilMemberId : String, topicId : String) : ResearchTopic
  +rejectTopic(councilMemberId : String, topicId : String, reason : String) : ResearchTopic
}

TopicApprovalForm ..> EvaluationApiController : HTTPS/JSON (Fetch API)
EvaluationApiController "1" --> "1" CouncilEvaluationManager
@enduml
```

### 2.10.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.10)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. Thành viên Hội đồng gửi `POST /api/council/topics/{topicId}/approve` hoặc `/reject` (Cookie + CSRF) qua mẫu `Protected HTTP Request` → `EvaluationApiController` → `CouncilEvaluationManager`.
2. Trong `@Transactional`, máy chủ **khóa bi quan bản ghi đề tài `ResearchTopicDB.findTopicByIdForUpdate(topicId)`** (đảm bảo duy nhất một quyết định cuối cùng khi nhiều thành viên Hội đồng cùng thao tác), kiểm tra `@PreAuthorize("hasRole('COUNCIL_MEMBER')")`, chặn tự phê duyệt đề tài của chính mình (`403` + Audit `REQUIRES_NEW`) và kiểm tra lại `topic.status == PENDING_APPROVAL` dưới khóa (nếu đã có kết quả trả `409 Conflict`).
3. Thực thi nghiệp vụ trong cùng giao dịch:
   - **Phê duyệt:** đặt `status = APPROVED`, `isCoreLocked = true` qua `ResearchTopicDB.saveTopic`, ghi `IAuditLogSystem` và gửi `INotificationSystem.sendUserNotification` tới GVHD → trả `HTTP 200 OK`.
   - **Từ chối:** kiểm tra `reason` bắt buộc (trống trả `422`), đặt `status = REJECTED`, lưu lý do, ghi Audit & thông báo GVHD → trả `HTTP 200 OK`.

```plantuml
@startuml
title Hình 2.10.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.10: Phê duyệt đề tài (Integrated Final)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":TopicApprovalForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":EvaluationApiController" as Api
participant ":CouncilEvaluationManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IAuditLogSystem" as IAudit
participant ":INotificationSystem" as INotif

C -> Form : submitTopicDecision(topicId, decision, reason)
activate Form
alt Approve
  Form -> SecFilter : POST /api/council/topics/{topicId}/approve (Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
  deactivate TokenStore
  SecFilter -> Api : postApproveTopic(topicId)
  activate Api
  Api -> Mgr : approveTopic(memberId, topicId)
  activate Mgr
  note right of Mgr : @PreAuthorize("hasRole('COUNCIL_MEMBER')")\n@Transactional (REQUIRED)
  Mgr -> TopicDB : findTopicByIdForUpdate(topicId)
  activate TopicDB
  note right of TopicDB : Pessimistic lock ensures single final council decision
  TopicDB --> Mgr : lockedTopic
  deactivate TopicDB
  alt lockedTopic.supervisorId == memberId
    Mgr -> IAudit : recordImmutableLog(conflictDeniedEvent)
    activate IAudit
    note right of IAudit : REQUIRES_NEW
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : throw AccessDeniedException
    Api --> SecFilter : HTTP 403 Forbidden
  else lockedTopic.status != PENDING_APPROVAL
    Mgr --> Api : throw IllegalStateConflictException
    Api --> SecFilter : HTTP 409 Conflict
  else Valid approval
    Mgr -> TopicDB : saveTopic(approvedAndCoreLockedTopic)
    activate TopicDB
    TopicDB --> Mgr : savedTopic
    deactivate TopicDB
    Mgr -> IAudit : recordImmutableLog(approveTopicEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr -> INotif : sendUserNotification(supervisorAccount, topicApprovedNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr --> Api : savedTopic
    deactivate Mgr
    Api --> SecFilter : HTTP 200 OK (TopicDetailDTO)
    deactivate Api
  end
  SecFilter --> Form : response
  deactivate SecFilter
else Reject with mandatory reason
  Form -> SecFilter : POST /api/council/topics/{topicId}/reject (RejectReasonDTO + Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
  deactivate TokenStore
  SecFilter -> Api : postRejectTopic(topicId, req)
  activate Api
  Api -> Mgr : rejectTopic(memberId, topicId, req.reason)
  activate Mgr
  alt Reason is blank
    Mgr --> Api : throw ValidationException
    Api --> SecFilter : HTTP 422 Unprocessable Entity
  else Non-blank reason
    note right of Mgr : @Transactional (REQUIRED)
    Mgr -> TopicDB : findTopicByIdForUpdate(topicId)
    activate TopicDB
    TopicDB --> Mgr : lockedTopic
    deactivate TopicDB
    alt lockedTopic.supervisorId == memberId
      Mgr -> IAudit : recordImmutableLog(conflictDeniedEvent)
      activate IAudit
      note right of IAudit : REQUIRES_NEW
      IAudit --> Mgr : auditLog
      deactivate IAudit
      Mgr --> Api : throw AccessDeniedException
      Api --> SecFilter : HTTP 403 Forbidden
    else lockedTopic.status != PENDING_APPROVAL
      Mgr --> Api : throw IllegalStateConflictException
      Api --> SecFilter : HTTP 409 Conflict
    else Valid rejection
      Mgr -> TopicDB : saveTopic(rejectedTopic)
      activate TopicDB
      TopicDB --> Mgr : savedTopic
      deactivate TopicDB
      Mgr -> IAudit : recordImmutableLog(rejectTopicEvent)
      activate IAudit
      IAudit --> Mgr : auditLog
      deactivate IAudit
      Mgr -> INotif : sendUserNotification(supervisorAccount, topicRejectedNotif)
      activate INotif
      INotif --> Mgr : void
      deactivate INotif
      Mgr --> Api : savedTopic
      deactivate Mgr
      Api --> SecFilter : HTTP 200 OK (TopicDetailDTO)
      deactivate Api
    end
  end
  SecFilter --> Form : response
  deactivate SecFilter
end
Form --> C : displayDecisionOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.10.5b — VOPC Thiết kế cuối cùng UC 2.10: Phê duyệt đề tài (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class TopicApprovalForm {
  (from Presentation)
  --
  +submitTopicDecision(topicId : String, decision : ApprovalActionEnum, reason : String) : void
  +displayDecisionOutcome() : void
}

class SecurityFilterChain {
  (from Middleware::Security Framework)
  --
  +doFilterInternal(request : HttpServletRequest, response : HttpServletResponse, chain : FilterChain) : void
}

class SessionTokenStore {
  (from Middleware::Security Framework)
  --
  +validate(token : String) : SessionContext
}

class EvaluationApiController {
  (from Application::Web API)
  --
  +getPendingTopics() : ResponseEntity<List<TopicSummaryDTO>>
  +postApproveTopic(topicId : String) : ResponseEntity<TopicDetailDTO>
  +postRejectTopic(topicId : String, req : RejectReasonDTO) : ResponseEntity<TopicDetailDTO>
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +getPendingApprovalTopics() : List<ResearchTopic>
  +approveTopic(councilMemberId : String, topicId : String) : ResearchTopic
  +rejectTopic(councilMemberId : String, topicId : String, reason : String) : ResearchTopic
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicsByStatus(status : TopicStatusEnum) : List<ResearchTopic>
  +findTopicByIdForUpdate(topicId : String) : ResearchTopic
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -supervisorId : String
  -status : TopicStatusEnum
  -isCoreLocked : boolean
  -rejectionReason : String
}

interface INotificationSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +sendUserNotification(recipient : Account, notification : Notification) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

TopicApprovalForm ..> EvaluationApiController : HTTPS/JSON
EvaluationApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
EvaluationApiController "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager "1" --> "1" ResearchTopicDB
CouncilEvaluationManager ..> INotificationSystem
CouncilEvaluationManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchTopic
@enduml
```
