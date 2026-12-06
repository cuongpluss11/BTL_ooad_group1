# Baseline Log 10c — Thiết kế Ca sử dụng theo từng bước tích hợp: UC 2.11 – UC 2.15

> **Phạm vi:** Hiện thực hóa thiết kế theo từng bước tích hợp (*Subsystem Interfaces → Security → Persistence & Transaction → Distribution Web API → Integrated Final Design*) kèm **100% mã PlantUML** (Sequence Diagram + VOPC liền kề) cho 5 ca sử dụng: **UC 2.11 (Đánh giá đề tài)**, **UC 2.12 (Phúc khảo)**, **UC 2.13 (Lên lịch trình các đợt NCKH)**, **UC 2.14 (Phân công hội đồng)** và **UC 2.15 (Quản lý ca đăng ký)**.
> **Quy ước chuẩn:** Theo [10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md](file:///home/antigravity/.gemini/jetski/brain/v1/default/jetski_remote_agents_3p_devbox/31edcb71-38e9-4eef-9b43-305fa4126bce/10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md).

---

## 2.11. Đánh giá đề tài (UC 2.11) — *UC Trọng tâm Chấm đồng thời & Khóa Lạc quan/Bi quan (`R-08`, `B2`)*

### Bảng 2.11 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.11)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `CouncilEvaluationForm` | `DefenseEvaluationForm` (`Presentation`) | Tách riêng màn hình chấm điểm nghiệm thu (`DE Bảng 3.1`). |
| `EvaluationAndAppealManager` | `CouncilEvaluationManager` + `EvaluationApiController` | Điều phối xem báo cáo cuối (`retrieveAttachment`), ghi điểm thành viên độc lập, tổng hợp điểm trung bình khi đủ **100%** thành viên. |
| `CouncilAssignment`, `ResearchTopic`, `ProgressReport`, `EvaluationRecord` | Thực thể `Domain` + `EvaluationDB`, `ResearchTopicDB` | `UNIQUE(round, topicId, evaluatorId)`; `@Version` trên `EvaluationRecord` chống ghi đè khi sửa điểm chưa chốt (`isFinalized = false`); `lockEvaluationRound(topicId)` điều phối chốt `finalDefenseScore` (`R-08`); ẩn điểm với SV trước `resultPublishDate`. |
| `AuditLog` + bổ sung tải tệp & thông báo | `IFileSecurityAndStorageSystem`, `IAuditLogSystem`, `INotificationSystem`, `SecurityFilterChain`, `SessionTokenStore` | Tải tệp báo cáo có nhánh `403/404` (`B4`), ghi Audit từng lần chấm/chốt (`REQUIRED`), xử lý xung đột `@Version` trả `409 Conflict` (`B2`). |

### 2.11.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.11.1a — Biểu đồ tuần tự UC 2.11 Đánh giá đề tài (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":DefenseEvaluationForm" as Form
participant ":CouncilEvaluationManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":EvaluationRecord" as Eval
participant ":ResearchTopic" as Topic
participant ":IAuditLogSystem" as IAudit

opt Download final report & products
  C -> Form : downloadDefenseReport(topicId, fileId)
  activate Form
  Form -> Mgr : downloadDefenseReport(memberId, topicId, fileId)
  activate Mgr
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  IFile --> Mgr : fileData
  deactivate IFile
  Mgr --> Form : fileData
  deactivate Mgr
  Form --> C : saveFile()
end

C -> Form : submitDefenseScore(topicId, score, comment, version)
Form -> Mgr : submitDefenseEvaluation(memberId, topicId, dto)
activate Mgr
Mgr -> Eval : recordMemberScore(memberId, score, comment)
activate Eval
Eval --> Mgr : evaluationRecord
deactivate Eval
Mgr -> IAudit : recordImmutableLog(defenseScoreEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
opt 100% assigned council members completed
  Mgr -> Topic : finalizeDefenseScore(averageScore)
  activate Topic
  Topic --> Mgr : evaluatedTopic
  deactivate Topic
end
Mgr --> Form : evaluationRecord
deactivate Mgr
Form --> C : displayScoreSaved()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.11.1b — VOPC UC 2.11 Đánh giá đề tài (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class DefenseEvaluationForm {
  (from Presentation)
  --
  +downloadDefenseReport(topicId : String, fileId : String) : void
  +submitDefenseScore(topicId : String, score : float, comment : String, version : long) : void
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +getAssignedDefenseTopics(councilMemberId : String) : List<CouncilAssignment>
  +downloadDefenseReport(councilMemberId : String, topicId : String, fileId : String) : FileData
  +submitDefenseEvaluation(councilMemberId : String, topicId : String, dto : EvaluationInputDTO) : EvaluationRecord
}

class EvaluationRecord {
  (from Business Services::Domain::Evaluation)
  -recordId : String
  -round : EvaluationRoundEnum
  -score : float
  -comment : String
  -isFinalized : boolean
  -version : long
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -finalDefenseScore : float
  -status : TopicStatusEnum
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

DefenseEvaluationForm "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager "1" --> "0..*" EvaluationRecord
CouncilEvaluationManager "1" --> "0..*" ResearchTopic
CouncilEvaluationManager ..> IFileSecurityAndStorageSystem
CouncilEvaluationManager ..> IAuditLogSystem
@enduml
```

### 2.11.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate`; `@PreAuthorize("hasRole('COUNCIL_MEMBER')")` kết hợp kiểm tra quyền đối tượng (`CouncilAssignment` tồn tại cho `(memberId, topicId, DEFENSE)` — vi phạm trả `403` + ghi `IAuditLogSystem [REQUIRES_NEW]`). Tải báo cáo kiểm tra quyền + `CLEAN` qua `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` (`403/404` `B4`).

```plantuml
@startuml
title Hình 2.11.2a — Biểu đồ tuần tự UC 2.11 Đánh giá đề tài (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":DefenseEvaluationForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":CouncilEvaluationManager" as Mgr
participant ":IAuditLogSystem" as IAudit

C -> Form : submitDefenseScore(topicId, score, comment, version)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
deactivate TokenStore
SecFilter -> Mgr : submitDefenseEvaluation(memberId, topicId, dto)
activate Mgr
Mgr -> Mgr : verifyMemberAssignedToDefenseCouncil(memberId, topicId)
alt Not assigned to this defense council
  Mgr -> IAudit : recordImmutableLog(forbiddenEvalEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : error403Forbidden
else Authorized council member
  Mgr --> SecFilter : evaluationRecord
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
title Hình 2.11.2b — VOPC UC 2.11 Đánh giá đề tài (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class DefenseEvaluationForm {
  (from Presentation)
  --
  +submitDefenseScore(topicId : String, score : float, comment : String, version : long) : void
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
  +submitDefenseEvaluation(councilMemberId : String, topicId : String, dto : EvaluationInputDTO) : EvaluationRecord
  -verifyMemberAssignedToDefenseCouncil(memberId : String, topicId : String) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

DefenseEvaluationForm "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
CouncilEvaluationManager ..> IAuditLogSystem
@enduml
```

### 2.11.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch/Đồng thời (`with Persistence & Concurrency` — `R-08`, `B2`)
- Trong `@Transactional(REQUIRED)`:
  1. Gọi `EvaluationDB.lockEvaluationRound(topicId)` (khóa bi quan bản ghi điều phối lượt chấm kèm `refresh` từ DB) để tuần tự hóa kiểm tra đủ 100% thành viên khi nhiều giám khảo nộp điểm cùng lúc.
  2. Lưu/cập nhật đầu điểm của thành viên qua `EvaluationDB.saveScoreWithVersionCheck(record)` kiểm tra ràng buộc `UNIQUE(round, topicId, evaluatorId)` và `@Version` (nếu xung đột phiên bản `OptimisticLockException` → rollback và trả `409 Conflict` để người dùng tải lại phiên bản mới nhất, không tự ghi đè vô hạn theo `B2`).
  3. Đọc danh sách `EvaluationRecord` đã chấm (`findScoresByTopicAndRound`); khi số đầu điểm đạt **100%** tổng `CouncilAssignment` → tính điểm trung bình lưu `ResearchTopic.finalDefenseScore` và chuyển `status = EVALUATED` qua `ResearchTopicDB.saveTopic` (vẫn ẩn với sinh viên cho tới `resultPublishDate`). Ghi `IAuditLogSystem` trong cùng giao dịch.

```plantuml
@startuml
title Hình 2.11.3a — Biểu đồ tuần tự UC 2.11 Đánh giá đề tài (Bước 3: Tích hợp Persistence & Concurrency)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":DefenseEvaluationForm" as Form
participant ":CouncilEvaluationManager" as Mgr
participant ":EvaluationDB" as EvalDB
participant ":ResearchTopicDB" as TopicDB
participant ":IAuditLogSystem" as IAudit

C -> Form : submitDefenseScore(topicId, score, comment, version)
activate Form
Form -> Mgr : submitDefenseEvaluation(memberId, topicId, dto)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> EvalDB : lockEvaluationRound(topicId)
activate EvalDB
note right of EvalDB : SELECT ... FOR UPDATE + refresh round state
EvalDB --> Mgr : roundState
deactivate EvalDB
Mgr -> EvalDB : saveScoreWithVersionCheck(evaluationRecord)
activate EvalDB
note right of EvalDB : UNIQUE(round, topicId, evaluatorId)\n+ @Version optimistic check
alt Version matches & valid
  EvalDB --> Mgr : savedRecord
  deactivate EvalDB
  Mgr -> IAudit : recordImmutableLog(defenseScoreEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr -> EvalDB : findScoresByTopicAndRound(topicId, INITIAL_DEFENSE)
  activate EvalDB
  EvalDB --> Mgr : allSubmittedScores
  deactivate EvalDB
  opt allSubmittedScores.size() == roundState.totalAssignedMembers
    Mgr -> TopicDB : saveTopic(topicWithFinalDefenseScoreAndEvaluated)
    activate TopicDB
    note right of TopicDB : Hidden from students until resultPublishDate
    TopicDB --> Mgr : finalizedTopic
    deactivate TopicDB
    Mgr -> IAudit : recordImmutableLog(finalizeTopicScoreEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
  end
  Mgr --> Form : savedRecord
else OptimisticLockException — stale @Version
  EvalDB --> Mgr : throw OptimisticLockConflictException
  Mgr --> Form : conflictReloadRequired
end
deactivate Mgr
Form --> C : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.11.3b — VOPC UC 2.11 Đánh giá đề tài (Bước 3: Tích hợp Persistence & Concurrency)
skinparam classAttributeIconSize 0
skinparam shadowing false

class DefenseEvaluationForm {
  (from Presentation)
  --
  +submitDefenseScore(topicId : String, score : float, comment : String, version : long) : void
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +submitDefenseEvaluation(councilMemberId : String, topicId : String, dto : EvaluationInputDTO) : EvaluationRecord
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +findAssignmentsByMember(memberId : String) : List<CouncilAssignment>
  +lockEvaluationRound(topicId : String) : EvaluationRoundState
  +saveScoreWithVersionCheck(record : EvaluationRecord) : EvaluationRecord
  +findScoresByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<EvaluationRecord>
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class EvaluationRecord {
  (from Business Services::Domain::Evaluation)
  -recordId : String
  -round : EvaluationRoundEnum
  -evaluatorId : String
  -score : float
  -comment : String
  -isFinalized : boolean
  -version : long
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -finalDefenseScore : float
  -status : TopicStatusEnum
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

DefenseEvaluationForm "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager "1" --> "1" EvaluationDB
CouncilEvaluationManager "1" --> "1" ResearchTopicDB
CouncilEvaluationManager ..> IAuditLogSystem
EvaluationDB "1" --> "0..*" EvaluationRecord
ResearchTopicDB "1" --> "0..*" ResearchTopic
@enduml
```

### 2.11.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `DefenseEvaluationForm` gọi `GET /api/evaluations/assigned`, `GET /api/evaluations/topics/{topicId}/files/{fileId}` và `PUT /api/evaluations/topics/{topicId}` (JSON mang `score`, `comment`, `version`, Cookie + CSRF) tới `EvaluationApiController`; xung đột `@Version` trả `HTTP 409 Conflict`.

```plantuml
@startuml
title Hình 2.11.4a — Biểu đồ tuần tự UC 2.11 Đánh giá đề tài (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":DefenseEvaluationForm" as Form
participant ":EvaluationApiController" as Api
participant ":CouncilEvaluationManager" as Mgr

C -> Form : submitDefenseScore(topicId, score, comment, version)
activate Form
Form -> Api : PUT /api/evaluations/topics/{topicId} (EvaluationInputDTO + Cookie + CSRF)
activate Api
Api -> Mgr : submitDefenseEvaluation(memberId, topicId, dto)
activate Mgr
Mgr --> Api : EvaluationRecord
deactivate Mgr
Api --> Form : HTTP 200 OK (EvaluationRecordDTO)
deactivate Api
Form --> C : updateEvaluationStatus()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.11.4b — VOPC UC 2.11 Đánh giá đề tài (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class DefenseEvaluationForm {
  (from Presentation)
  --
  +downloadDefenseReport(topicId : String, fileId : String) : void
  +submitDefenseScore(topicId : String, score : float, comment : String, version : long) : void
}

class EvaluationApiController {
  (from Application::Web API)
  --
  +getAssignedTopics() : ResponseEntity<List<CouncilAssignmentDTO>>
  +getDefenseReportFile(topicId : String, fileId : String) : ResponseEntity<Resource>
  +putDefenseEvaluation(topicId : String, dto : EvaluationInputDTO) : ResponseEntity<EvaluationRecordDTO>
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +getAssignedDefenseTopics(councilMemberId : String) : List<CouncilAssignment>
  +downloadDefenseReport(councilMemberId : String, topicId : String, fileId : String) : FileData
  +submitDefenseEvaluation(councilMemberId : String, topicId : String, dto : EvaluationInputDTO) : EvaluationRecord
}

DefenseEvaluationForm ..> EvaluationApiController : HTTPS/JSON (Fetch API)
EvaluationApiController "1" --> "1" CouncilEvaluationManager
@enduml
```

### 2.11.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.11)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. **Tải báo cáo cuối kỳ (`GET /api/evaluations/topics/{topicId}/files/{fileId}`):** Qua mẫu `Protected HTTP Request`, kiểm tra thành viên thuộc hội đồng nghiệm thu của `topicId` và **`fileId` thực sự thuộc báo cáo cuối của `topicId`** (tránh IDOR), rồi gọi `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` (trả `403`/`404` theo `B4`; ghi nhận đồng bộ quan hệ `CouncilEvaluationManager ..> IFileSecurityAndStorageSystem` với `DE Bảng 3.3`).
2. **Ghi điểm nghiệm thu (`PUT /api/evaluations/topics/{topicId}`, CSRF):** Xác thực `@PreAuthorize("hasRole('COUNCIL_MEMBER')")`, kiểm tra điểm `0..10` và có nhận xét → trong `@Transactional`:
   - **Khóa lượt chấm TRƯỚC (`EvaluationDB.lockEvaluationRound(topicId)`)** để tuần tự hóa đồng bộ với các giám khảo khác và với thao tác điều chỉnh phân công (UC 2.14).
   - **Đọc lại danh sách phân công (`findAssignmentsByTopicAndRound`) và trạng thái đề tài (`ResearchTopicDB.findTopicById`) ngay dưới khóa**, xác nhận thành viên thuộc phân công hợp lệ và đề tài chưa chốt điểm/chưa hết đợt chấm.
   - Gọi `EvaluationDB.saveScoreWithVersionCheck(evaluationRecord, dto.version)` (đối chiếu `@Version` theo `dto.version` từ request + ràng buộc `UNIQUE(round, topicId, evaluatorId)` và `flush()` xuống CSDL; lệch phiên bản trả `409 Conflict` để tải lại theo `B2`).
   - Ghi `IAuditLogSystem.recordImmutableLog(defenseScoreEvent)`.
   - Đếm số đầu điểm hợp lệ duy nhất (`findScoresByTopicAndRound`); **chỉ khi đạt đúng 100%** tổng số thành viên hợp lệ trong phân công hiện hành mới tính điểm trung bình lưu `ResearchTopic.finalDefenseScore` và chuyển `status = EVALUATED` qua `ResearchTopicDB.saveTopic` (**tuyệt đối không công bố điểm với sinh viên trước `resultPublishDate`**) + ghi `AuditLog` chốt điểm → trả `HTTP 200 OK`.

```plantuml
@startuml
title Hình 2.11.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.11: Đánh giá đề tài (Integrated Final)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":DefenseEvaluationForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":EvaluationApiController" as Api
participant ":CouncilEvaluationManager" as Mgr
participant ":EvaluationDB" as EvalDB
participant ":ResearchTopicDB" as TopicDB
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":IAuditLogSystem" as IAudit

opt Download final report & products
  C -> Form : downloadDefenseReport(topicId, fileId)
  activate Form
  Form -> SecFilter : GET /api/evaluations/topics/{topicId}/files/{fileId} (Cookie)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
  deactivate TokenStore
  SecFilter -> Api : getDefenseReportFile(topicId, fileId)
  activate Api
  Api -> Mgr : downloadDefenseReport(memberId, topicId, fileId)
  activate Mgr
  Mgr -> TopicDB : findReportsByTopic(topicId)
  activate TopicDB
  TopicDB --> Mgr : topicReports
  deactivate TopicDB
  note right of Mgr : Verify member assigned & fileId belongs to topicId
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  alt Authorized & fileId linked & CLEAN
    IFile --> Mgr : fileData
    Mgr --> Api : fileData
    Api --> SecFilter : HTTP 200 OK (stream)
  else Forbidden or not linked / unavailable
    IFile --> Mgr : throw AccessDeniedOrUnavailableException
    deactivate IFile
    Mgr --> Api : error403Or404
    deactivate Mgr
    Api --> SecFilter : HTTP 403 / 404
    deactivate Api
  end
  SecFilter --> Form : fileOrError
  deactivate SecFilter
end

C -> Form : submitDefenseScore(topicId, score, comment, version)
Form -> SecFilter : PUT /api/evaluations/topics/{topicId} (EvaluationInputDTO + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
deactivate TokenStore
SecFilter -> Api : putDefenseEvaluation(topicId, dto)
activate Api
Api -> Mgr : submitDefenseEvaluation(memberId, topicId, dto)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('COUNCIL_MEMBER')")\n@Transactional (REQUIRED)
alt Invalid score (not in 0..10) or empty comment
  Mgr --> Api : throw ValidationException
  Api --> SecFilter : HTTP 422 Unprocessable Entity
else Valid input
  Mgr -> EvalDB : lockEvaluationRound(topicId)
  activate EvalDB
  note right of EvalDB : Lock round FIRST (SELECT ... FOR UPDATE)\ncoordinated with UC 2.14
  EvalDB --> Mgr : roundState
  deactivate EvalDB
  Mgr -> EvalDB : findAssignmentsByTopicAndRound(topicId, INITIAL_DEFENSE)
  activate EvalDB
  EvalDB --> Mgr : freshAssignments
  deactivate EvalDB
  Mgr -> TopicDB : findTopicById(topicId)
  activate TopicDB
  TopicDB --> Mgr : freshTopic
  deactivate TopicDB
  alt Member not in freshAssignments
    Mgr -> IAudit : recordImmutableLog(forbiddenEvalEvent)
    activate IAudit
    note right of IAudit : REQUIRES_NEW
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : throw AccessDeniedException
    Api --> SecFilter : HTTP 403 Forbidden
  else Topic already finalized or ineligible status
    Mgr --> Api : throw IllegalStateConflictException
    Api --> SecFilter : HTTP 409 Conflict
  else Authorized & eligible
    Mgr -> EvalDB : saveScoreWithVersionCheck(evaluationRecord, dto.version)
    activate EvalDB
    note right of EvalDB : Check @Version == dto.version + UNIQUE + flush()
    alt OptimisticLockException (stale @Version)
      EvalDB --> Mgr : throw OptimisticLockConflictException
      Mgr --> Api : throw OptimisticLockConflictException
      Api --> SecFilter : HTTP 409 Conflict (ErrorDTO)
    else Saved & flushed
      EvalDB --> Mgr : savedRecord
      deactivate EvalDB
      Mgr -> IAudit : recordImmutableLog(defenseScoreEvent)
      activate IAudit
      IAudit --> Mgr : auditLog
      deactivate IAudit
      Mgr -> EvalDB : findScoresByTopicAndRound(topicId, INITIAL_DEFENSE)
      activate EvalDB
      EvalDB --> Mgr : distinctValidScores
      deactivate EvalDB
      opt distinctValidScores.size() == freshAssignments.size()
        Mgr -> TopicDB : saveTopic(topicWithFinalDefenseScoreAndEvaluated)
        activate TopicDB
        note right of TopicDB : Do NOT publish to students before resultPublishDate
        TopicDB --> Mgr : finalizedTopic
        deactivate TopicDB
        Mgr -> IAudit : recordImmutableLog(finalizeScoreEvent)
        activate IAudit
        IAudit --> Mgr : auditLog
        deactivate IAudit
      end
      Mgr --> Api : savedRecord
      deactivate Mgr
      Api --> SecFilter : HTTP 200 OK (EvaluationRecordDTO)
      deactivate Api
    end
  end
end
SecFilter --> Form : response
deactivate SecFilter
Form --> C : displayEvaluationOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.11.5b — VOPC Thiết kế cuối cùng UC 2.11: Đánh giá đề tài (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class DefenseEvaluationForm {
  (from Presentation)
  --
  +downloadDefenseReport(topicId : String, fileId : String) : void
  +submitDefenseScore(topicId : String, score : float, comment : String, version : long) : void
  +displayEvaluationOutcome() : void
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
  +getAssignedTopics() : ResponseEntity<List<CouncilAssignmentDTO>>
  +getDefenseReportFile(topicId : String, fileId : String) : ResponseEntity<Resource>
  +putDefenseEvaluation(topicId : String, dto : EvaluationInputDTO) : ResponseEntity<EvaluationRecordDTO>
}

class CouncilEvaluationManager {
  (from Application::Council Activities)
  --
  +getAssignedDefenseTopics(councilMemberId : String) : List<CouncilAssignment>
  +downloadDefenseReport(councilMemberId : String, topicId : String, fileId : String) : FileData
  +submitDefenseEvaluation(councilMemberId : String, topicId : String, dto : EvaluationInputDTO) : EvaluationRecord
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +lockEvaluationRound(topicId : String) : EvaluationRoundState
  +findAssignmentsByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<CouncilAssignment>
  +saveScoreWithVersionCheck(record : EvaluationRecord, expectedVersion : long) : EvaluationRecord
  +findScoresByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<EvaluationRecord>
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicById(topicId : String) : ResearchTopic
  +findReportsByTopic(topicId : String) : List<ProgressReport>
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class CouncilAssignment {
  (from Business Services::Domain::Evaluation)
  -assignmentId : String
  -round : EvaluationRoundEnum
  -memberId : String
}

class EvaluationRecord {
  (from Business Services::Domain::Evaluation)
  -recordId : String
  -round : EvaluationRoundEnum
  -evaluatorId : String
  -score : float
  -comment : String
  -isFinalized : boolean
  -version : long
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -finalDefenseScore : float
  -status : TopicStatusEnum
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

DefenseEvaluationForm ..> EvaluationApiController : HTTPS/JSON
EvaluationApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
EvaluationApiController "1" --> "1" CouncilEvaluationManager
CouncilEvaluationManager "1" --> "1" EvaluationDB
CouncilEvaluationManager "1" --> "1" ResearchTopicDB
CouncilEvaluationManager ..> IFileSecurityAndStorageSystem
CouncilEvaluationManager ..> IAuditLogSystem
EvaluationDB "1" --> "0..*" CouncilAssignment
EvaluationDB "1" --> "0..*" EvaluationRecord
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopic "1" -- "0..*" CouncilAssignment
ResearchTopic "1" -- "0..*" EvaluationRecord
@enduml
```
---

## 2.12. Phúc khảo (UC 2.12)

### Bảng 2.12 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.12)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `CouncilEvaluationForm` | `AppealResolutionForm` (`Presentation`) | Tách riêng màn hình giải quyết phúc khảo (`DE Bảng 3.1`, khớp `RT 2.12`). |
| `EvaluationAndAppealManager` | `GradeAppealManager` + `GradeAppealApiController` | Tải tệp minh chứng (`retrieveAttachment`, `403/404`), giải quyết đơn phúc khảo và bảo toàn lịch sử điểm. |
| `GradeAppeal`, `EvaluationRecord`, `AuditLog`, `Notification` | `GradeAppeal`, `EvaluationRecord`, `ResearchTopic` + `EvaluationDB`, `ResearchTopicDB` + `IFileSecurityAndStorageSystem`, `INotificationSystem`, `IAuditLogSystem` | Khóa bi quan `GradeAppeal`, **tạo bản ghi `EvaluationRecord` mới (`round = APPEAL`) giữ nguyên điểm cũ**, cập nhật `ResearchTopic.finalDefenseScore` & `status = EVALUATED`, Audit + thông báo SV. |

### 2.12.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.12.1a — Biểu đồ tuần tự UC 2.12 Phúc khảo (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":AppealResolutionForm" as Form
participant ":GradeAppealManager" as Mgr
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":GradeAppeal" as Appeal
participant ":EvaluationRecord" as Eval
participant ":IAuditLogSystem" as IAudit
participant ":INotificationSystem" as INotif

opt Download appeal evidence file
  C -> Form : downloadEvidence(appealId, fileId)
  activate Form
  Form -> Mgr : downloadAppealEvidence(memberId, appealId, fileId)
  activate Mgr
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  IFile --> Mgr : fileData
  deactivate IFile
  Mgr --> Form : fileData
  deactivate Mgr
  Form --> C : saveFile()
end

C -> Form : submitAppealResolution(appealId, newScore, resolutionComment)
Form -> Mgr : resolveGradeAppeal(memberId, appealId, dto)
activate Mgr
Mgr -> Appeal : markResolved(newScore, resolutionComment)
activate Appeal
Appeal --> Mgr : resolvedAppeal
deactivate Appeal
Mgr -> Eval : createAppealEvaluationRecord(newScore, resolutionComment)
activate Eval
note right of Eval : New record preserves original score history
Eval --> Mgr : newEvalRecord
deactivate Eval
Mgr -> IAudit : recordImmutableLog(appealResolutionEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr -> INotif : broadcastNotification(studentGroup, finalAppealResultNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr --> Form : resolvedAppeal
deactivate Mgr
Form --> C : displayResolutionSaved()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.12.1b — VOPC UC 2.12 Phúc khảo (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class AppealResolutionForm {
  (from Presentation)
  --
  +downloadEvidence(appealId : String, fileId : String) : void
  +submitAppealResolution(appealId : String, newScore : float, comment : String) : void
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +getAssignedAppeals(councilMemberId : String) : List<GradeAppeal>
  +downloadAppealEvidence(councilMemberId : String, appealId : String, fileId : String) : FileData
  +resolveGradeAppeal(councilMemberId : String, appealId : String, dto : AppealResolutionDTO) : GradeAppeal
}

class GradeAppeal {
  (from Business Services::Domain::Evaluation)
  -appealId : String
  -status : AppealStatusEnum
  -resolutionComment : String
  -resolvedScore : float
}

class EvaluationRecord {
  (from Business Services::Domain::Evaluation)
  -recordId : String
  -round : EvaluationRoundEnum
  -score : float
  -comment : String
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

AppealResolutionForm "1" --> "1" GradeAppealManager
GradeAppealManager "1" --> "0..*" GradeAppeal
GradeAppealManager "1" --> "0..*" EvaluationRecord
GradeAppealManager ..> IFileSecurityAndStorageSystem
GradeAppealManager ..> INotificationSystem
GradeAppealManager ..> IAuditLogSystem
@enduml
```

### 2.12.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate`; `@PreAuthorize("hasRole('COUNCIL_MEMBER')")` + kiểm tra thành viên thuộc Hội đồng phúc khảo được phân công (không trùng hội đồng sơ khảo); tải tệp minh chứng kiểm tra quyền & `CLEAN` qua `IFileSecurityAndStorageSystem` (`403/404`).

```plantuml
@startuml
title Hình 2.12.2a — Biểu đồ tuần tự UC 2.12 Phúc khảo (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":AppealResolutionForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":GradeAppealManager" as Mgr
participant ":IAuditLogSystem" as IAudit

C -> Form : submitAppealResolution(appealId, newScore, comment)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
deactivate TokenStore
SecFilter -> Mgr : resolveGradeAppeal(memberId, appealId, dto)
activate Mgr
Mgr -> Mgr : verifyMemberAssignedToAppealCouncil(memberId, appealId)
alt Not assigned to appeal council
  Mgr -> IAudit : recordImmutableLog(forbiddenAppealResolveEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> SecFilter : error403Forbidden
else Authorized appeal council member
  Mgr --> SecFilter : resolvedAppeal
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
title Hình 2.12.2b — VOPC UC 2.12 Phúc khảo (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class AppealResolutionForm {
  (from Presentation)
  --
  +submitAppealResolution(appealId : String, newScore : float, comment : String) : void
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
  +resolveGradeAppeal(councilMemberId : String, appealId : String, dto : AppealResolutionDTO) : GradeAppeal
  -verifyMemberAssignedToAppealCouncil(memberId : String, appealId : String) : void
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

AppealResolutionForm "1" --> "1" GradeAppealManager
GradeAppealManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
GradeAppealManager ..> IAuditLogSystem
@enduml
```

### 2.12.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Trong `@Transactional`: `EvaluationDB.findAppealByIdForUpdate(appealId)` khóa bi quan bản ghi `GradeAppeal` tránh xử lý trùng → lưu bản ghi `EvaluationRecord` mới (`round = APPEAL`, không sửa đè bản ghi sơ khảo) → cập nhật `GradeAppeal (RESOLVED)` qua `EvaluationDB.saveGradeAppeal` → cập nhật `ResearchTopic.finalDefenseScore` và trả `status = EVALUATED` qua `ResearchTopicDB.saveTopic` → ghi Audit (điểm cũ/mới) và phát thông báo SV cùng commit.

```plantuml
@startuml
title Hình 2.12.3a — Biểu đồ tuần tự UC 2.12 Phúc khảo (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":AppealResolutionForm" as Form
participant ":GradeAppealManager" as Mgr
participant ":EvaluationDB" as EvalDB
participant ":ResearchTopicDB" as TopicDB
participant ":IAuditLogSystem" as IAudit
participant ":INotificationSystem" as INotif

C -> Form : submitAppealResolution(appealId, newScore, comment)
activate Form
Form -> Mgr : resolveGradeAppeal(memberId, appealId, dto)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> EvalDB : findAppealByIdForUpdate(appealId)
activate EvalDB
EvalDB --> Mgr : lockedAppeal
deactivate EvalDB
alt lockedAppeal.status == PENDING
  Mgr -> EvalDB : saveScoreWithVersionCheck(newAppealEvalRecord)
  activate EvalDB
  note right of EvalDB : Insert new EvaluationRecord (round = APPEAL)\nOriginal defense scores remain intact
  EvalDB --> Mgr : savedEvalRecord
  deactivate EvalDB
  Mgr -> EvalDB : saveGradeAppeal(resolvedAppeal)
  activate EvalDB
  EvalDB --> Mgr : savedAppeal
  deactivate EvalDB
  Mgr -> TopicDB : saveTopic(topicWithUpdatedFinalScore)
  activate TopicDB
  TopicDB --> Mgr : updatedTopic
  deactivate TopicDB
  Mgr -> IAudit : recordImmutableLog(appealResolutionEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr -> INotif : broadcastNotification(studentGroup, finalAppealResultNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr --> Form : savedAppeal
else Already resolved
  Mgr --> Form : throw IllegalStateConflictException
end
deactivate Mgr
Form --> C : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.12.3b — VOPC UC 2.12 Phúc khảo (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class AppealResolutionForm {
  (from Presentation)
  --
  +submitAppealResolution(appealId : String, newScore : float, comment : String) : void
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +resolveGradeAppeal(councilMemberId : String, appealId : String, dto : AppealResolutionDTO) : GradeAppeal
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +findAppealByIdForUpdate(appealId : String) : GradeAppeal
  +saveScoreWithVersionCheck(record : EvaluationRecord) : EvaluationRecord
  +saveGradeAppeal(appeal : GradeAppeal) : GradeAppeal
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +saveTopic(topic : ResearchTopic) : ResearchTopic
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

AppealResolutionForm "1" --> "1" GradeAppealManager
GradeAppealManager "1" --> "1" EvaluationDB
GradeAppealManager "1" --> "1" ResearchTopicDB
GradeAppealManager ..> INotificationSystem
GradeAppealManager ..> IAuditLogSystem
@enduml
```

### 2.12.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `AppealResolutionForm` gửi `GET /api/appeals/assigned`, `GET /api/appeals/{appealId}/evidence/{fileId}` và `POST /api/appeals/{appealId}/resolve` (JSON `AppealResolutionDTO`, Cookie + CSRF) tới `GradeAppealApiController`.

```plantuml
@startuml
title Hình 2.12.4a — Biểu đồ tuần tự UC 2.12 Phúc khảo (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":AppealResolutionForm" as Form
participant ":GradeAppealApiController" as Api
participant ":GradeAppealManager" as Mgr

C -> Form : submitAppealResolution(appealId, newScore, comment)
activate Form
Form -> Api : POST /api/appeals/{appealId}/resolve (AppealResolutionDTO + Cookie + CSRF)
activate Api
Api -> Mgr : resolveGradeAppeal(memberId, appealId, dto)
activate Mgr
Mgr --> Api : GradeAppeal
deactivate Mgr
Api --> Form : HTTP 200 OK (GradeAppealDTO)
deactivate Api
Form --> C : refreshAppealList()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.12.4b — VOPC UC 2.12 Phúc khảo (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class AppealResolutionForm {
  (from Presentation)
  --
  +downloadEvidence(appealId : String, fileId : String) : void
  +submitAppealResolution(appealId : String, newScore : float, comment : String) : void
}

class GradeAppealApiController {
  (from Application::Web API)
  --
  +getAssignedAppeals() : ResponseEntity<List<GradeAppealDTO>>
  +getAppealEvidence(appealId : String, fileId : String) : ResponseEntity<Resource>
  +postResolveAppeal(appealId : String, dto : AppealResolutionDTO) : ResponseEntity<GradeAppealDTO>
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +getAssignedAppeals(councilMemberId : String) : List<GradeAppeal>
  +downloadAppealEvidence(councilMemberId : String, appealId : String, fileId : String) : FileData
  +resolveGradeAppeal(councilMemberId : String, appealId : String, dto : AppealResolutionDTO) : GradeAppeal
}

AppealResolutionForm ..> GradeAppealApiController : HTTPS/JSON (Fetch API)
GradeAppealApiController "1" --> "1" GradeAppealManager
@enduml
```

### 2.12.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.12)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. Thành viên Hội đồng phúc khảo xem tệp minh chứng qua `GET /api/appeals/{appealId}/evidence/{fileId}`: xác thực phiên, kiểm tra phân công hội đồng phúc khảo và xác nhận **`fileId == appeal.evidenceFileId`** trước khi gọi `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` (`403`/`404`).
2. Gửi kết quả chấm phúc khảo `POST /api/appeals/{appealId}/resolve` (Cookie + CSRF): kiểm tra điểm `0..10` và nhận xét bắt buộc → trong `@Transactional`:
   - Khóa bản ghi `GradeAppeal` (`EvaluationDB.findAppealByIdForUpdate`) và đọc danh sách phân công Hội đồng phúc khảo (`findAssignmentsByTopicAndRound(lockedAppeal.topicId, APPEAL)`).
   - Kiểm tra thành viên thuộc hội đồng phúc khảo và đơn ở trạng thái `PENDING` / `IN_REVIEW` (chưa `RESOLVED`).
   - Lưu **bản ghi `EvaluationRecord` mới (`round = APPEAL`, `UNIQUE(round, topicId, evaluatorId)`)** — bảo toàn nguyên vẹn toàn bộ lịch sử điểm sơ khảo cũ — và ghi `IAuditLogSystem`.
   - **Quy tắc tổng hợp Hội đồng phúc khảo nhiều thành viên:** Không tự chuyển `RESOLVED` ngay ở lượt chấm đầu tiên nếu hội đồng có nhiều thành viên; chỉ khi số đầu điểm phúc khảo hợp lệ bằng **100%** số thành viên được phân công trong `appealAssignments` mới tính điểm trung bình phúc khảo, chuyển `GradeAppeal → RESOLVED`, cập nhật `ResearchTopic.finalDefenseScore` & `status = EVALUATED`, ghi `AuditLog` chốt phúc khảo và gửi thông báo nhóm sinh viên qua `INotificationSystem.broadcastNotification` → trả `HTTP 200 OK`.

```plantuml
@startuml
title Hình 2.12.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.12: Phúc khảo (Integrated Final)
autonumber
skinparam shadowing false

actor "CouncilMember" as C
participant ":AppealResolutionForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":GradeAppealApiController" as Api
participant ":GradeAppealManager" as Mgr
participant ":EvaluationDB" as EvalDB
participant ":ResearchTopicDB" as TopicDB
participant ":IFileSecurityAndStorageSystem" as IFile
participant ":IAuditLogSystem" as IAudit
participant ":INotificationSystem" as INotif

opt Download appeal evidence
  C -> Form : downloadEvidence(appealId, fileId)
  activate Form
  Form -> SecFilter : GET /api/appeals/{appealId}/evidence/{fileId} (Cookie)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
  deactivate TokenStore
  SecFilter -> Api : getAppealEvidence(appealId, fileId)
  activate Api
  Api -> Mgr : downloadAppealEvidence(memberId, appealId, fileId)
  activate Mgr
  Mgr -> EvalDB : findAppealById(appealId)
  activate EvalDB
  EvalDB --> Mgr : appeal
  deactivate EvalDB
  note right of Mgr : Verify member assigned & fileId == appeal.evidenceFileId
  Mgr -> IFile : retrieveAttachment(fileId)
  activate IFile
  alt Authorized & fileId linked & CLEAN
    IFile --> Mgr : fileData
    Mgr --> Api : fileData
    Api --> SecFilter : HTTP 200 OK (stream)
  else Forbidden or not linked / unavailable
    IFile --> Mgr : throw AccessDeniedOrUnavailableException
    deactivate IFile
    Mgr --> Api : error403Or404
    deactivate Mgr
    Api --> SecFilter : HTTP 403 / 404
    deactivate Api
  end
  SecFilter --> Form : fileOrError
  deactivate SecFilter
end

C -> Form : submitAppealResolution(appealId, newScore, comment)
Form -> SecFilter : POST /api/appeals/{appealId}/resolve (AppealResolutionDTO + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(memberId, COUNCIL_MEMBER)
deactivate TokenStore
SecFilter -> Api : postResolveAppeal(appealId, dto)
activate Api
Api -> Mgr : resolveGradeAppeal(memberId, appealId, dto)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('COUNCIL_MEMBER')")\n@Transactional (REQUIRED)
Mgr -> EvalDB : findAppealByIdForUpdate(appealId)
activate EvalDB
EvalDB --> Mgr : lockedAppeal
deactivate EvalDB
Mgr -> EvalDB : findAssignmentsByTopicAndRound(lockedAppeal.topicId, APPEAL)
activate EvalDB
EvalDB --> Mgr : appealAssignments
deactivate EvalDB
alt Member not assigned to appeal council
  Mgr -> IAudit : recordImmutableLog(forbiddenAppealResolveEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : throw AccessDeniedException
  Api --> SecFilter : HTTP 403 Forbidden
else Invalid score or empty comment
  Mgr --> Api : throw ValidationException
  Api --> SecFilter : HTTP 422 Unprocessable Entity
else lockedAppeal.status == RESOLVED
  Mgr --> Api : throw IllegalStateConflictException
  Api --> SecFilter : HTTP 409 Conflict
else Valid appeal member score
  Mgr -> EvalDB : saveScoreWithVersionCheck(newAppealEvalRecord, dto.version)
  activate EvalDB
  note right of EvalDB : Insert new EvaluationRecord (round = APPEAL)\nPreserve all initial defense records
  EvalDB --> Mgr : savedEvalRecord
  deactivate EvalDB
  Mgr -> IAudit : recordImmutableLog(appealMemberScoreEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr -> EvalDB : findScoresByTopicAndRound(lockedAppeal.topicId, APPEAL)
  activate EvalDB
  EvalDB --> Mgr : appealScores
  deactivate EvalDB
  alt appealScores.size() == appealAssignments.size() (100% completed)
    Mgr -> EvalDB : saveGradeAppeal(resolvedAppealWithAvgScore)
    activate EvalDB
    EvalDB --> Mgr : savedAppeal
    deactivate EvalDB
    Mgr -> TopicDB : saveTopic(topicWithResolvedFinalScore)
    activate TopicDB
    TopicDB --> Mgr : updatedTopic
    deactivate TopicDB
    Mgr -> IAudit : recordImmutableLog(appealFinalizedEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr -> INotif : broadcastNotification(studentGroup, finalAppealResultNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
  else Waiting for remaining appeal council members
    Mgr -> EvalDB : saveGradeAppeal(inReviewAppeal)
    activate EvalDB
    EvalDB --> Mgr : savedAppeal
    deactivate EvalDB
  end
  Mgr --> Api : savedAppeal
  deactivate Mgr
  Api --> SecFilter : HTTP 200 OK (GradeAppealDTO)
  deactivate Api
end
SecFilter --> Form : response
deactivate SecFilter
Form --> C : displayResolutionOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.12.5b — VOPC Thiết kế cuối cùng UC 2.12: Phúc khảo (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class AppealResolutionForm {
  (from Presentation)
  --
  +downloadEvidence(appealId : String, fileId : String) : void
  +submitAppealResolution(appealId : String, newScore : float, comment : String) : void
  +displayResolutionOutcome() : void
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
  +getAssignedAppeals() : ResponseEntity<List<GradeAppealDTO>>
  +getAppealEvidence(appealId : String, fileId : String) : ResponseEntity<Resource>
  +postResolveAppeal(appealId : String, dto : AppealResolutionDTO) : ResponseEntity<GradeAppealDTO>
}

class GradeAppealManager {
  (from Application::Council Activities)
  --
  +getAssignedAppeals(councilMemberId : String) : List<GradeAppeal>
  +downloadAppealEvidence(councilMemberId : String, appealId : String, fileId : String) : FileData
  +resolveGradeAppeal(councilMemberId : String, appealId : String, dto : AppealResolutionDTO) : GradeAppeal
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +findAppealById(appealId : String) : GradeAppeal
  +findAppealByIdForUpdate(appealId : String) : GradeAppeal
  +findAssignmentsByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<CouncilAssignment>
  +findScoresByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<EvaluationRecord>
  +saveScoreWithVersionCheck(record : EvaluationRecord, expectedVersion : long) : EvaluationRecord
  +saveGradeAppeal(appeal : GradeAppeal) : GradeAppeal
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +saveTopic(topic : ResearchTopic) : ResearchTopic
}

class GradeAppeal {
  (from Business Services::Domain::Evaluation)
  -appealId : String
  -topicId : String
  -evidenceFileId : String
  -status : AppealStatusEnum
  -resolvedScore : float
  -resolutionComment : String
}

class EvaluationRecord {
  (from Business Services::Domain::Evaluation)
  -recordId : String
  -round : EvaluationRoundEnum
  -score : float
  -comment : String
  -version : long
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -finalDefenseScore : float
  -status : TopicStatusEnum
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

AppealResolutionForm ..> GradeAppealApiController : HTTPS/JSON
GradeAppealApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
GradeAppealApiController "1" --> "1" GradeAppealManager
GradeAppealManager "1" --> "1" EvaluationDB
GradeAppealManager "1" --> "1" ResearchTopicDB
GradeAppealManager ..> IFileSecurityAndStorageSystem
GradeAppealManager ..> INotificationSystem
GradeAppealManager ..> IAuditLogSystem
EvaluationDB "1" --> "0..*" GradeAppeal
EvaluationDB "1" --> "0..*" EvaluationRecord
ResearchTopicDB "1" --> "0..*" ResearchTopic
ResearchTopic "1" -- "0..*" GradeAppeal
ResearchTopic "1" -- "0..*" EvaluationRecord
@enduml
```
---

## 2.13. Lên lịch trình các đợt NCKH (UC 2.13)

### Bảng 2.13 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.13)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `DeanManagementView` | `PeriodScheduleForm` (`Presentation`) | Tách riêng biểu mẫu thiết lập đợt NCKH (`DE Bảng 3.1`). |
| `ScheduleAndCouncilManager` | `ScheduleAndCouncilManager` + `ScheduleAndCouncilApiController` | Kiểm tra tính tuần tự toàn bộ các mốc giai đoạn (đề xuất → đăng ký → thực hiện → nộp báo cáo → nghiệm thu → công bố điểm → +7 ngày làm việc phúc khảo). |
| `ResearchPeriod`, `Notification` + thiếu `AuditLog` | `ResearchPeriod` + `ResearchTopicDB` + `IBackgroundJobSchedulerSystem`, `INotificationSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | Đăng ký cổng chuyển giai đoạn (`schedulePhaseGateJobs`) & mốc quá hạn báo cáo (`scheduleReportDeadlineJob`), phát thông báo toàn Khoa và **bổ sung Audit (`R-05`)** trong cùng `@Transactional`. |

### 2.13.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.13.1a — Biểu đồ tuần tự UC 2.13 Lên lịch trình các đợt NCKH (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":PeriodScheduleForm" as Form
participant ":ScheduleAndCouncilManager" as Mgr
participant ":ResearchPeriod" as Period
participant ":IBackgroundJobSchedulerSystem" as ISched
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

D -> Form : publishPeriodSchedule(scheduleInput)
activate Form
Form -> Mgr : publishResearchPeriod(deanId, dto)
activate Mgr
Mgr -> Period : createPublishedPeriod(dto)
activate Period
Period --> Mgr : publishedPeriod
deactivate Period
Mgr -> ISched : schedulePhaseGateJobs(publishedPeriod)
activate ISched
ISched --> Mgr : void
deactivate ISched
Mgr -> ISched : scheduleReportDeadlineJob(publishedPeriod)
activate ISched
ISched --> Mgr : void
deactivate ISched
Mgr -> INotif : broadcastNotification(allFacultyAccounts, periodPublishedNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(publishPeriodEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : publishedPeriod
deactivate Mgr
Form --> D : displayPublishSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.13.1b — VOPC UC 2.13 Lên lịch trình các đợt NCKH (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class PeriodScheduleForm {
  (from Presentation)
  --
  +publishPeriodSchedule(scheduleInput : PeriodScheduleDTO) : void
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +publishResearchPeriod(deanId : String, dto : PeriodScheduleDTO) : ResearchPeriod
}

class ResearchPeriod {
  (from Business Services::Domain::ResearchTopic)
  -periodId : String
  -name : String
  -proposalStart : DateTime
  -proposalEnd : DateTime
  -reportDeadline : DateTime
  -resultPublishDate : DateTime
  -status : PeriodStatusEnum
}

interface IBackgroundJobSchedulerSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +schedulePhaseGateJobs(period : ResearchPeriod) : void
  +scheduleReportDeadlineJob(period : ResearchPeriod) : void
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

PeriodScheduleForm "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager "1" --> "0..*" ResearchPeriod
ScheduleAndCouncilManager ..> IBackgroundJobSchedulerSystem
ScheduleAndCouncilManager ..> INotificationSystem
ScheduleAndCouncilManager ..> IAuditLogSystem
@enduml
```

### 2.13.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate`; `@PreAuthorize("hasRole('DEAN')")` (vi phạm ghi `IAuditLogSystem [REQUIRES_NEW]` + trả `403 Forbidden`).

```plantuml
@startuml
title Hình 2.13.2a — Biểu đồ tuần tự UC 2.13 Lên lịch trình các đợt NCKH (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":PeriodScheduleForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ScheduleAndCouncilManager" as Mgr
participant ":IAuditLogSystem" as IAudit

D -> Form : publishPeriodSchedule(dto)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(actorId, roles)
deactivate TokenStore
alt Has role DEAN
  SecFilter -> Mgr : publishResearchPeriod(actorId, dto)
  activate Mgr
  note right of Mgr : @PreAuthorize("hasRole('DEAN')")
  Mgr --> SecFilter : publishedPeriod
  deactivate Mgr
  SecFilter --> Form : success
else Not DEAN
  SecFilter -> IAudit : recordImmutableLog(forbiddenPeriodPublishEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> SecFilter : auditLog
  deactivate IAudit
  SecFilter --> Form : error403Forbidden
end
deactivate SecFilter
Form --> D : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.13.2b — VOPC UC 2.13 Lên lịch trình các đợt NCKH (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class PeriodScheduleForm {
  (from Presentation)
  --
  +publishPeriodSchedule(dto : PeriodScheduleDTO) : void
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

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +publishResearchPeriod(deanId : String, dto : PeriodScheduleDTO) : ResearchPeriod
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

PeriodScheduleForm "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
SecurityFilterChain ..> IAuditLogSystem
@enduml
```

### 2.13.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Trong `@Transactional`: kiểm tra tính hợp lệ và không chồng lấn mốc thời gian → `ResearchTopicDB.savePeriod(publishedPeriod)` → đăng ký `ScheduledJob` bền vững (`schedulePhaseGateJobs` & `scheduleReportDeadlineJob`) → lưu Outbox thông báo toàn Khoa → ghi `IAuditLogSystem` cùng commit nguyên tử (nếu lỗi bất kỳ bước nào, rollback cả đợt lẫn job).

```plantuml
@startuml
title Hình 2.13.3a — Biểu đồ tuần tự UC 2.13 Lên lịch trình các đợt NCKH (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":PeriodScheduleForm" as Form
participant ":ScheduleAndCouncilManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IBackgroundJobSchedulerSystem" as ISched
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

D -> Form : publishPeriodSchedule(dto)
activate Form
Form -> Mgr : publishResearchPeriod(deanId, dto)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)\nValidate sequential milestones
alt Valid milestones
  Mgr -> TopicDB : savePeriod(publishedPeriod)
  activate TopicDB
  TopicDB --> Mgr : savedPeriod
  deactivate TopicDB
  Mgr -> ISched : schedulePhaseGateJobs(savedPeriod)
  activate ISched
  ISched --> Mgr : void
  deactivate ISched
  Mgr -> ISched : scheduleReportDeadlineJob(savedPeriod)
  activate ISched
  ISched --> Mgr : void
  deactivate ISched
  Mgr -> INotif : broadcastNotification(allFacultyAccounts, periodPublishedNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(publishPeriodEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : savedPeriod
else Invalid milestone order
  Mgr --> Form : throw InvalidTimelineException
end
deactivate Mgr
Form --> D : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.13.3b — VOPC UC 2.13 Lên lịch trình các đợt NCKH (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class PeriodScheduleForm {
  (from Presentation)
  --
  +publishPeriodSchedule(dto : PeriodScheduleDTO) : void
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +publishResearchPeriod(deanId : String, dto : PeriodScheduleDTO) : ResearchPeriod
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +savePeriod(period : ResearchPeriod) : ResearchPeriod
}

interface IBackgroundJobSchedulerSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +schedulePhaseGateJobs(period : ResearchPeriod) : void
  +scheduleReportDeadlineJob(period : ResearchPeriod) : void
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

PeriodScheduleForm "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager "1" --> "1" ResearchTopicDB
ScheduleAndCouncilManager ..> IBackgroundJobSchedulerSystem
ScheduleAndCouncilManager ..> INotificationSystem
ScheduleAndCouncilManager ..> IAuditLogSystem
@enduml
```

### 2.13.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `PeriodScheduleForm` gửi `POST /api/dean/periods` (JSON `PeriodScheduleDTO`, Cookie + CSRF) tới `ScheduleAndCouncilApiController`, nhận `HTTP 201 Created (ResearchPeriodDTO)`.

```plantuml
@startuml
title Hình 2.13.4a — Biểu đồ tuần tự UC 2.13 Lên lịch trình các đợt NCKH (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":PeriodScheduleForm" as Form
participant ":ScheduleAndCouncilApiController" as Api
participant ":ScheduleAndCouncilManager" as Mgr

D -> Form : publishPeriodSchedule(dto)
activate Form
Form -> Api : POST /api/dean/periods (PeriodScheduleDTO + Cookie + CSRF)
activate Api
Api -> Mgr : publishResearchPeriod(deanId, dto)
activate Mgr
Mgr --> Api : ResearchPeriod
deactivate Mgr
Api --> Form : HTTP 201 Created (ResearchPeriodDTO)
deactivate Api
Form --> D : displayPublishSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.13.4b — VOPC UC 2.13 Lên lịch trình các đợt NCKH (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class PeriodScheduleForm {
  (from Presentation)
  --
  +publishPeriodSchedule(dto : PeriodScheduleDTO) : void
}

class ScheduleAndCouncilApiController {
  (from Application::Web API)
  --
  +postResearchPeriod(dto : PeriodScheduleDTO) : ResponseEntity<ResearchPeriodDTO>
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +publishResearchPeriod(deanId : String, dto : PeriodScheduleDTO) : ResearchPeriod
}

PeriodScheduleForm ..> ScheduleAndCouncilApiController : HTTPS/JSON (Fetch API)
ScheduleAndCouncilApiController "1" --> "1" ScheduleAndCouncilManager
@enduml
```

### 2.13.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.13)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. Trưởng khoa gửi `POST /api/dean/periods` (Cookie + CSRF) qua `SecurityFilterChain` → `ScheduleAndCouncilApiController` → `ScheduleAndCouncilManager`.
2. Kiểm tra `@PreAuthorize("hasRole('DEAN')")` và tính tuần tự toàn bộ các mốc thời gian theo múi giờ chuẩn `Asia/Ho_Chi_Minh` cùng lịch ngày làm việc cho cửa sổ phúc khảo 07 ngày làm việc (lỗi mốc trả `422`; nếu cho phép điều chỉnh đợt đã công bố thì tăng `scheduleVersion` để vô hiệu job lịch cũ).
3. Trong `@Transactional`: lưu `ResearchPeriod (PUBLISHED)` qua `ResearchTopicDB.savePeriod`, đăng ký job cổng giai đoạn (`schedulePhaseGateJobs`, bao gồm tự động chốt cửa sổ phúc khảo 07 ngày làm việc) và job kiểm tra hạn báo cáo (`scheduleReportDeadlineJob`) qua `IBackgroundJobSchedulerSystem`, gửi thông báo toàn Khoa qua `INotificationSystem.broadcastNotification`, ghi `IAuditLogSystem.recordImmutableLog` (`R-05`) → trả `HTTP 201 Created`.

```plantuml
@startuml
title Hình 2.13.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.13: Lên lịch trình các đợt NCKH (Integrated Final)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":PeriodScheduleForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ScheduleAndCouncilApiController" as Api
participant ":ScheduleAndCouncilManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IBackgroundJobSchedulerSystem" as ISched
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

D -> Form : publishPeriodSchedule(dto)
activate Form
Form -> SecFilter : POST /api/dean/periods (PeriodScheduleDTO + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(deanId, DEAN)
deactivate TokenStore
SecFilter -> Api : postResearchPeriod(dto)
activate Api
Api -> Mgr : publishResearchPeriod(deanId, dto)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('DEAN')")\n@Transactional (REQUIRED)
Mgr -> Mgr : validatePeriodMilestones(dto)
alt Invalid milestone chronology
  Mgr --> Api : throw InvalidTimelineException
  Api --> SecFilter : HTTP 422 Unprocessable Entity (ErrorDTO)
else Valid milestones
  Mgr -> TopicDB : savePeriod(publishedPeriod)
  activate TopicDB
  TopicDB --> Mgr : savedPeriod
  deactivate TopicDB
  Mgr -> ISched : schedulePhaseGateJobs(savedPeriod)
  activate ISched
  ISched --> Mgr : void
  deactivate ISched
  Mgr -> ISched : scheduleReportDeadlineJob(savedPeriod)
  activate ISched
  ISched --> Mgr : void
  deactivate ISched
  Mgr -> INotif : broadcastNotification(allFacultyAccounts, periodPublishedNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(publishPeriodEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : savedPeriod
  deactivate Mgr
  Api --> SecFilter : HTTP 201 Created (ResearchPeriodDTO)
  deactivate Api
end
SecFilter --> Form : response
deactivate SecFilter
Form --> D : displayPublishOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.13.5b — VOPC Thiết kế cuối cùng UC 2.13: Lên lịch trình các đợt NCKH (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class PeriodScheduleForm {
  (from Presentation)
  --
  +publishPeriodSchedule(dto : PeriodScheduleDTO) : void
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

class ScheduleAndCouncilApiController {
  (from Application::Web API)
  --
  +postResearchPeriod(dto : PeriodScheduleDTO) : ResponseEntity<ResearchPeriodDTO>
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +publishResearchPeriod(deanId : String, dto : PeriodScheduleDTO) : ResearchPeriod
  -validatePeriodMilestones(dto : PeriodScheduleDTO) : void
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +savePeriod(period : ResearchPeriod) : ResearchPeriod
}

class ResearchPeriod {
  (from Business Services::Domain::ResearchTopic)
  -periodId : String
  -name : String
  -proposalStart : DateTime
  -proposalEnd : DateTime
  -reportDeadline : DateTime
  -resultPublishDate : DateTime
  -status : PeriodStatusEnum
}

interface IBackgroundJobSchedulerSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +schedulePhaseGateJobs(period : ResearchPeriod) : void
  +scheduleReportDeadlineJob(period : ResearchPeriod) : void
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

PeriodScheduleForm ..> ScheduleAndCouncilApiController : HTTPS/JSON
ScheduleAndCouncilApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
ScheduleAndCouncilApiController "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager "1" --> "1" ResearchTopicDB
ScheduleAndCouncilManager ..> IBackgroundJobSchedulerSystem
ScheduleAndCouncilManager ..> INotificationSystem
ScheduleAndCouncilManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchPeriod
@enduml
```

---

## 2.14. Phân công hội đồng (UC 2.14)

### Bảng 2.14 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.14)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `DeanManagementView` | `CouncilAssignmentForm` (`Presentation`) | Tách riêng màn hình phân công hội đồng nghiệm thu & phúc khảo (`DE Bảng 3.1`). |
| `ScheduleAndCouncilManager` | `ScheduleAndCouncilManager` + `ScheduleAndCouncilApiController` | Kiểm tra chống xung đột lợi ích: GVHD không thuộc hội đồng nghiệm thu; thành viên hội đồng phúc khảo không trùng thành viên hội đồng sơ khảo. |
| `ResearchTopic`, `CouncilMemberAccount`, `CouncilAssignment` (thiếu `GradeAppeal` trên ảnh R2) | `ResearchTopic`, `GradeAppeal`, `Account`, `CouncilAssignment` + `EvaluationDB`, `ResearchTopicDB`, `UserDB` | Thay `CouncilMemberAccount` bằng `Account` có vai trò `COUNCIL_MEMBER` (`R-04`), bổ sung rõ `GradeAppeal` khi phân công hội đồng phúc khảo. |
| `Notification` + thiếu `AuditLog` | `INotificationSystem`, `IAuditLogSystem`, `SecurityFilterChain`, `SessionTokenStore` | `@PreAuthorize("hasRole('DEAN')")`, **bổ sung `IAuditLogSystem` (`R-05`)** và thông báo thành viên được phân công trong cùng `@Transactional`. |

### 2.14.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.14.1a — Biểu đồ tuần tự UC 2.14 Phân công hội đồng (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":CouncilAssignmentForm" as Form
participant ":ScheduleAndCouncilManager" as Mgr
participant ":CouncilAssignment" as Assign
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

D -> Form : assignCouncilMembers(targetId, councilType, memberIds)
activate Form
Form -> Mgr : assignCouncil(deanId, dto)
activate Mgr
Mgr -> Mgr : verifyConflictOfInterest(dto)
Mgr -> Assign : createAssignments(targetId, councilType, memberIds)
activate Assign
Assign --> Mgr : assignmentList
deactivate Assign
Mgr -> INotif : broadcastNotification(assignedAccounts, councilAssignmentNotif)
activate INotif
INotif --> Mgr : void
deactivate INotif
Mgr -> IAudit : recordImmutableLog(assignCouncilEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : assignmentList
deactivate Mgr
Form --> D : displayAssignmentSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.14.1b — VOPC UC 2.14 Phân công hội đồng (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class CouncilAssignmentForm {
  (from Presentation)
  --
  +assignCouncilMembers(targetId : String, councilType : CouncilTypeEnum, memberIds : List<String>) : void
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +getUnassignedTargetsAndMembers(assignmentType : CouncilTypeEnum) : CouncilCandidatesDTO
  +assignCouncil(deanId : String, dto : CouncilAssignmentDTO) : List<CouncilAssignment>
  -verifyConflictOfInterest(dto : CouncilAssignmentDTO) : void
}

class CouncilAssignment {
  (from Business Services::Domain::Evaluation)
  -assignmentId : String
  -topicId : String
  -appealId : String
  -memberId : String
  -round : EvaluationRoundEnum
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

CouncilAssignmentForm "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager "1" --> "0..*" CouncilAssignment
ScheduleAndCouncilManager ..> INotificationSystem
ScheduleAndCouncilManager ..> IAuditLogSystem
@enduml
```

### 2.14.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate`; `@PreAuthorize("hasRole('DEAN')")`; kiểm tra mọi `memberId` đều có vai trò `COUNCIL_MEMBER` đang `ACTIVE`.

```plantuml
@startuml
title Hình 2.14.2a — Biểu đồ tuần tự UC 2.14 Phân công hội đồng (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":CouncilAssignmentForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ScheduleAndCouncilManager" as Mgr

D -> Form : assignCouncilMembers(dto)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(deanId, DEAN)
deactivate TokenStore
SecFilter -> Mgr : assignCouncil(deanId, dto)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('DEAN')")\nVerify all candidates hold active COUNCIL_MEMBER role
Mgr --> SecFilter : assignmentList
deactivate Mgr
SecFilter --> Form : response
deactivate SecFilter
Form --> D : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.14.2b — VOPC UC 2.14 Phân công hội đồng (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class CouncilAssignmentForm {
  (from Presentation)
  --
  +assignCouncilMembers(dto : CouncilAssignmentDTO) : void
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

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +assignCouncil(deanId : String, dto : CouncilAssignmentDTO) : List<CouncilAssignment>
}

CouncilAssignmentForm "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
@enduml
```

### 2.14.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Truy vấn `ResearchTopicDB.findTopicById` (và `EvaluationDB.findAppealById` + `findAssignmentsByTopicAndRound(topicId, INITIAL_DEFENSE)` nếu là hội đồng phúc khảo) cùng `UserDB.findAvailableCouncilMembers()`; kiểm tra 2 quy tắc chống xung đột lợi ích; trong `@Transactional` lưu `EvaluationDB.saveAssignments`, phát Outbox & ghi `IAuditLogSystem`.

```plantuml
@startuml
title Hình 2.14.3a — Biểu đồ tuần tự UC 2.14 Phân công hội đồng (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":CouncilAssignmentForm" as Form
participant ":ScheduleAndCouncilManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":EvaluationDB" as EvalDB
participant ":UserDB" as UserDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

D -> Form : assignCouncilMembers(dto)
activate Form
Form -> Mgr : assignCouncil(deanId, dto)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)
Mgr -> TopicDB : findTopicById(dto.topicId)
activate TopicDB
TopicDB --> Mgr : topic
deactivate TopicDB
opt dto.councilType == APPEAL
  Mgr -> EvalDB : findAppealById(dto.appealId)
  activate EvalDB
  EvalDB --> Mgr : gradeAppeal
  deactivate EvalDB
  Mgr -> EvalDB : findAssignmentsByTopicAndRound(dto.topicId, INITIAL_DEFENSE)
  activate EvalDB
  EvalDB --> Mgr : initialCouncilAssignments
  deactivate EvalDB
end
Mgr -> UserDB : findAvailableCouncilMembers()
activate UserDB
UserDB --> Mgr : validMembers
deactivate UserDB
alt No supervisor conflict & no initial-council overlap
  Mgr -> EvalDB : saveAssignments(newAssignments)
  activate EvalDB
  EvalDB --> Mgr : savedAssignments
  deactivate EvalDB
  Mgr -> INotif : broadcastNotification(assignedAccounts, councilAssignmentNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(assignCouncilEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : savedAssignments
else Conflict of interest violated
  Mgr --> Form : throw ConflictOfInterestException
end
deactivate Mgr
Form --> D : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.14.3b — VOPC UC 2.14 Phân công hội đồng (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class CouncilAssignmentForm {
  (from Presentation)
  --
  +assignCouncilMembers(dto : CouncilAssignmentDTO) : void
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +assignCouncil(deanId : String, dto : CouncilAssignmentDTO) : List<CouncilAssignment>
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicById(topicId : String) : ResearchTopic
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +findAppealById(appealId : String) : GradeAppeal
  +findAssignmentsByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<CouncilAssignment>
  +saveAssignments(assignments : List<CouncilAssignment>) : List<CouncilAssignment>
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

CouncilAssignmentForm "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager "1" --> "1" ResearchTopicDB
ScheduleAndCouncilManager "1" --> "1" EvaluationDB
ScheduleAndCouncilManager "1" --> "1" UserDB
ScheduleAndCouncilManager ..> INotificationSystem
ScheduleAndCouncilManager ..> IAuditLogSystem
@enduml
```

### 2.14.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `CouncilAssignmentForm` gửi `GET /api/dean/councils/candidates?type=...` và `POST /api/dean/councils/assignments` (JSON `CouncilAssignmentDTO`, Cookie + CSRF) tới `ScheduleAndCouncilApiController`.

```plantuml
@startuml
title Hình 2.14.4a — Biểu đồ tuần tự UC 2.14 Phân công hội đồng (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":CouncilAssignmentForm" as Form
participant ":ScheduleAndCouncilApiController" as Api
participant ":ScheduleAndCouncilManager" as Mgr

D -> Form : assignCouncilMembers(dto)
activate Form
Form -> Api : POST /api/dean/councils/assignments (CouncilAssignmentDTO + Cookie + CSRF)
activate Api
Api -> Mgr : assignCouncil(deanId, dto)
activate Mgr
Mgr --> Api : List<CouncilAssignment>
deactivate Mgr
Api --> Form : HTTP 201 Created (List<CouncilAssignmentDTO>)
deactivate Api
Form --> D : displayAssignmentSuccess()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.14.4b — VOPC UC 2.14 Phân công hội đồng (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class CouncilAssignmentForm {
  (from Presentation)
  --
  +assignCouncilMembers(dto : CouncilAssignmentDTO) : void
}

class ScheduleAndCouncilApiController {
  (from Application::Web API)
  --
  +getCandidates(type : CouncilTypeEnum) : ResponseEntity<CouncilCandidatesDTO>
  +postCouncilAssignments(dto : CouncilAssignmentDTO) : ResponseEntity<List<CouncilAssignmentDTO>>
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +getUnassignedTargetsAndMembers(assignmentType : CouncilTypeEnum) : CouncilCandidatesDTO
  +assignCouncil(deanId : String, dto : CouncilAssignmentDTO) : List<CouncilAssignment>
}

CouncilAssignmentForm ..> ScheduleAndCouncilApiController : HTTPS/JSON (Fetch API)
ScheduleAndCouncilApiController "1" --> "1" ScheduleAndCouncilManager
@enduml
```

### 2.14.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.14)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế:**
1. Trưởng khoa chọn loại hội đồng (`INITIAL_DEFENSE` hoặc `APPEAL`), gửi `POST /api/dean/councils/assignments` (Cookie + CSRF) qua `SecurityFilterChain` → `ScheduleAndCouncilApiController` → `ScheduleAndCouncilManager`.
2. Trong `@Transactional`, kiểm tra `@PreAuthorize("hasRole('DEAN')")`, **khóa điều phối lượt chấm `EvaluationDB.lockEvaluationRound(dto.topicId)`** (đồng bộ an toàn với UC 2.11 & UC 2.12), nạp `ResearchTopic` (và `GradeAppeal` + hội đồng sơ khảo nếu là phúc khảo), kiểm tra trạng thái hợp lệ, **chống phân công trùng (`UNIQUE(topicId, round, memberId)`)** và **2 ràng buộc chống xung đột lợi ích** (GVHD ≠ thành viên HĐ; HĐ phúc khảo ≠ HĐ sơ khảo — vi phạm trả `422`/`409`).
3. Trong `@Transactional`: lưu `CouncilAssignment` qua `EvaluationDB.saveAssignments`, phát thông báo tới các thành viên được phân công qua `INotificationSystem.broadcastNotification`, ghi `IAuditLogSystem.recordImmutableLog` (`R-05`) → trả `HTTP 201 Created`.

```plantuml
@startuml
title Hình 2.14.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.14: Phân công hội đồng (Integrated Final)
autonumber
skinparam shadowing false

actor "Dean" as D
participant ":CouncilAssignmentForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":ScheduleAndCouncilApiController" as Api
participant ":ScheduleAndCouncilManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":EvaluationDB" as EvalDB
participant ":UserDB" as UserDB
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

D -> Form : assignCouncilMembers(dto)
activate Form
Form -> SecFilter : POST /api/dean/councils/assignments (CouncilAssignmentDTO + Cookie + CSRF)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(deanId, DEAN)
deactivate TokenStore
SecFilter -> Api : postCouncilAssignments(dto)
activate Api
Api -> Mgr : assignCouncil(deanId, dto)
activate Mgr
note right of Mgr : @PreAuthorize("hasRole('DEAN')")\n@Transactional (REQUIRED)
Mgr -> EvalDB : lockEvaluationRound(dto.topicId)
activate EvalDB
note right of EvalDB : Coordinated lock with UC 2.11 & UC 2.12
EvalDB --> Mgr : roundState
deactivate EvalDB
Mgr -> TopicDB : findTopicById(dto.topicId)
activate TopicDB
TopicDB --> Mgr : topic
deactivate TopicDB
opt dto.councilType == APPEAL
  Mgr -> EvalDB : findAppealById(dto.appealId)
  activate EvalDB
  EvalDB --> Mgr : gradeAppeal
  deactivate EvalDB
  Mgr -> EvalDB : findAssignmentsByTopicAndRound(dto.topicId, INITIAL_DEFENSE)
  activate EvalDB
  EvalDB --> Mgr : initialAssignments
  deactivate EvalDB
end
Mgr -> UserDB : findAvailableCouncilMembers()
activate UserDB
UserDB --> Mgr : availableMembers
deactivate UserDB
alt Supervisor in council OR appeal council overlaps initial council
  Mgr --> Api : throw ConflictOfInterestException
  Api --> SecFilter : HTTP 422 Unprocessable Entity (ErrorDTO)
else All independence constraints satisfied
  Mgr -> EvalDB : saveAssignments(newAssignments)
  activate EvalDB
  EvalDB --> Mgr : savedAssignments
  deactivate EvalDB
  Mgr -> INotif : broadcastNotification(assignedAccounts, councilAssignmentNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(assignCouncilEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : savedAssignments
  deactivate Mgr
  Api --> SecFilter : HTTP 201 Created (List<CouncilAssignmentDTO>)
  deactivate Api
end
SecFilter --> Form : response
deactivate SecFilter
Form --> D : displayAssignmentOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.14.5b — VOPC Thiết kế cuối cùng UC 2.14: Phân công hội đồng (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class CouncilAssignmentForm {
  (from Presentation)
  --
  +assignCouncilMembers(dto : CouncilAssignmentDTO) : void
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

class ScheduleAndCouncilApiController {
  (from Application::Web API)
  --
  +getCandidates(type : CouncilTypeEnum) : ResponseEntity<CouncilCandidatesDTO>
  +postCouncilAssignments(dto : CouncilAssignmentDTO) : ResponseEntity<List<CouncilAssignmentDTO>>
}

class ScheduleAndCouncilManager {
  (from Application::Dean Activities)
  --
  +getUnassignedTargetsAndMembers(assignmentType : CouncilTypeEnum) : CouncilCandidatesDTO
  +assignCouncil(deanId : String, dto : CouncilAssignmentDTO) : List<CouncilAssignment>
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findTopicById(topicId : String) : ResearchTopic
}

class EvaluationDB {
  (from Business Services::Persistence)
  --
  +lockEvaluationRound(topicId : String) : EvaluationRoundState
  +findAppealById(appealId : String) : GradeAppeal
  +findAssignmentsByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<CouncilAssignment>
  +saveAssignments(assignments : List<CouncilAssignment>) : List<CouncilAssignment>
}

class UserDB {
  (from Business Services::Persistence)
  --
  +findAvailableCouncilMembers() : List<Account>
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -supervisorId : String
}

class GradeAppeal {
  (from Business Services::Domain::Evaluation)
  -appealId : String
  -topicId : String
  -status : AppealStatusEnum
}

class CouncilAssignment {
  (from Business Services::Domain::Evaluation)
  -assignmentId : String
  -topicId : String
  -appealId : String
  -memberId : String
  -round : EvaluationRoundEnum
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

CouncilAssignmentForm ..> ScheduleAndCouncilApiController : HTTPS/JSON
ScheduleAndCouncilApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
ScheduleAndCouncilApiController "1" --> "1" ScheduleAndCouncilManager
ScheduleAndCouncilManager "1" --> "1" ResearchTopicDB
ScheduleAndCouncilManager "1" --> "1" EvaluationDB
ScheduleAndCouncilManager "1" --> "1" UserDB
ScheduleAndCouncilManager ..> INotificationSystem
ScheduleAndCouncilManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchTopic
EvaluationDB "1" --> "0..*" GradeAppeal
EvaluationDB "1" --> "0..*" CouncilAssignment
ResearchTopic "1" -- "0..*" CouncilAssignment
GradeAppeal "0..1" -- "0..*" CouncilAssignment
@enduml
```

---

## 2.15. Quản lý ca đăng ký (UC 2.15) — *UC Trọng tâm Lập lịch & Đồng bộ Khoa bền vững (`R-12`)*

### Bảng 2.15 — Truy vết Phân tích → Thiết kế & Cơ chế áp dụng (UC 2.15)
| Thành phần Phân tích (`04`) | Phần tử Thiết kế (`DE/DM/DA`) | Quyết định / Cơ chế tích hợp |
| :--- | :--- | :--- |
| `AdminManagementView` | `RegistrationShiftManagementForm` (`Presentation`) | Tách riêng màn hình quản lý ca đăng ký & đồng bộ Khoa (`DE Bảng 3.1`). |
| `AdminAndShiftManager` | `RegistrationShiftManager` + `AdminShiftApiController` | Tách từ `AdminAndShiftManager`; hỗ trợ tạo ca, hủy ca, đóng ca thủ công và kích hoạt `retrySync(taskId)`. |
| `FacultySystemBoundary`, `Notification`, thiếu Scheduler & Audit | `IFacultyManagementSystem`, `IBackgroundJobSchedulerSystem`, `INotificationSystem`, `IAuditLogSystem` | Tạo/hủy ca gọi `scheduleShiftJobs(shift)` (tăng `scheduleVersion`); đóng ca chốt danh sách và gọi `exportApprovedTopicsAndGroups(shift, topics)` trong **cùng TX đóng ca** (gửi HTTP bất đồng bộ sau commit qua `FacultySyncWorker`, không giữ khóa DB); `retrySync(taskId)` re-queue với nguyên `approvedPayload` & `idempotencyKey`. |

### 2.15.1. Bước 1 — Tích hợp phần tử thiết kế & Giao diện hệ thống con (`with Subsystem Interfaces`)

```plantuml
@startuml
title Hình 2.15.1a — Biểu đồ tuần tự UC 2.15 Quản lý ca đăng ký (Bước 1: Giao diện hệ thống con)
autonumber
skinparam shadowing false

actor "Admin" as A
participant ":RegistrationShiftManagementForm" as Form
participant ":RegistrationShiftManager" as Mgr
participant ":RegistrationShift" as Shift
participant ":IBackgroundJobSchedulerSystem" as ISched
participant ":IFacultyManagementSystem" as IFac
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

alt Create or Cancel shift
  A -> Form : createOrCancelShift(shiftDto)
  activate Form
  Form -> Mgr : createRegistrationShift(adminId, shiftDto)
  activate Mgr
  Mgr -> Shift : createShift(shiftDto)
  activate Shift
  Shift --> Mgr : shift
  deactivate Shift
  Mgr -> ISched : scheduleShiftJobs(shift)
  activate ISched
  ISched --> Mgr : void
  deactivate ISched
  Mgr -> INotif : broadcastNotification(facultyAccounts, shiftChangeNotif)
  activate INotif
  INotif --> Mgr : void
  deactivate INotif
  Mgr -> IAudit : recordImmutableLog(shiftChangeEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : shift
  deactivate Mgr
else Close shift & enqueue Faculty sync
  A -> Form : closeShiftAndExport(shiftId)
  Form -> Mgr : closeShiftAndExportToFaculty(adminId, shiftId)
  activate Mgr
  Mgr -> Shift : markClosed()
  activate Shift
  Shift --> Mgr : closedShift
  deactivate Shift
  Mgr -> IFac : exportApprovedTopicsAndGroups(closedShift, approvedTopics)
  activate IFac
  IFac --> Mgr : syncTaskId
  deactivate IFac
  Mgr -> IAudit : recordImmutableLog(closeShiftEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : syncTaskId
  deactivate Mgr
else Retry failed Faculty sync task
  A -> Form : retrySyncTask(taskId)
  Form -> Mgr : retryFacultySync(adminId, taskId)
  activate Mgr
  Mgr -> IFac : retrySync(taskId)
  activate IFac
  IFac --> Mgr : void
  deactivate IFac
  Mgr -> IAudit : recordImmutableLog(retrySyncEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Form : retryAccepted
  deactivate Mgr
end
Form --> A : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.15.1b — VOPC UC 2.15 Quản lý ca đăng ký (Bước 1: Giao diện hệ thống con)
skinparam classAttributeIconSize 0
skinparam shadowing false

class RegistrationShiftManagementForm {
  (from Presentation)
  --
  +createShift(dto : ShiftCreateDTO) : void
  +cancelShift(shiftId : String, reason : String) : void
  +closeShiftAndExport(shiftId : String) : void
  +retrySyncTask(taskId : String) : void
}

class RegistrationShiftManager {
  (from Application::Admin Activities)
  --
  +createRegistrationShift(adminId : String, dto : ShiftCreateDTO) : RegistrationShift
  +cancelRegistrationShift(adminId : String, shiftId : String, reason : String) : RegistrationShift
  +closeShiftAndExportToFaculty(adminId : String, shiftId : String) : String
  +retryFacultySync(adminId : String, taskId : String) : void
}

class RegistrationShift {
  (from Business Services::Domain::ResearchTopic)
  -shiftId : String
  -startTime : DateTime
  -endTime : DateTime
  -status : ShiftStatusEnum
}

interface IBackgroundJobSchedulerSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +scheduleShiftJobs(shift : RegistrationShift) : void
}

interface IFacultyManagementSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String
  +retrySync(taskId : String) : void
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

RegistrationShiftManagementForm "1" --> "1" RegistrationShiftManager
RegistrationShiftManager "1" --> "0..*" RegistrationShift
RegistrationShiftManager ..> IBackgroundJobSchedulerSystem
RegistrationShiftManager ..> IFacultyManagementSystem
RegistrationShiftManager ..> INotificationSystem
RegistrationShiftManager ..> IAuditLogSystem
@enduml
```

### 2.15.2. Bước 2 — Tích hợp cơ chế Bảo mật (`with Security`)
- `SecurityFilterChain` + `SessionTokenStore.validate`; `@PreAuthorize("hasRole('ADMIN')")` (mọi hành động vượt quyền ghi `IAuditLogSystem [REQUIRES_NEW]` + trả `403`).

```plantuml
@startuml
title Hình 2.15.2a — Biểu đồ tuần tự UC 2.15 Quản lý ca đăng ký (Bước 2: Tích hợp Bảo mật)
autonumber
skinparam shadowing false

actor "Admin" as A
participant ":RegistrationShiftManagementForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":RegistrationShiftManager" as Mgr
participant ":IAuditLogSystem" as IAudit

A -> Form : closeShiftAndExport(shiftId)
activate Form
Form -> SecFilter : processRequest(cookieToken, csrfToken)
activate SecFilter
SecFilter -> TokenStore : validate(opaqueToken)
activate TokenStore
TokenStore --> SecFilter : sessionContext(actorId, roles)
deactivate TokenStore
alt Has role ADMIN
  SecFilter -> Mgr : closeShiftAndExportToFaculty(actorId, shiftId)
  activate Mgr
  note right of Mgr : @PreAuthorize("hasRole('ADMIN')")
  Mgr --> SecFilter : syncTaskId
  deactivate Mgr
  SecFilter --> Form : success
else Not ADMIN
  SecFilter -> IAudit : recordImmutableLog(forbiddenShiftOpEvent)
  activate IAudit
  note right of IAudit : REQUIRES_NEW
  IAudit --> SecFilter : auditLog
  deactivate IAudit
  SecFilter --> Form : error403Forbidden
end
deactivate SecFilter
Form --> A : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.15.2b — VOPC UC 2.15 Quản lý ca đăng ký (Bước 2: Tích hợp Bảo mật)
skinparam classAttributeIconSize 0
skinparam shadowing false

class RegistrationShiftManagementForm {
  (from Presentation)
  --
  +closeShiftAndExport(shiftId : String) : void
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

class RegistrationShiftManager {
  (from Application::Admin Activities)
  --
  +closeShiftAndExportToFaculty(adminId : String, shiftId : String) : String
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

RegistrationShiftManagementForm "1" --> "1" RegistrationShiftManager
RegistrationShiftManager ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
SecurityFilterChain ..> IAuditLogSystem
@enduml
```

### 2.15.3. Bước 3 — Tích hợp cơ chế Lưu trữ bền vững & Giao dịch (`with Persistence & Transaction`)
- Khi **tạo/hủy ca**: lưu `RegistrationShift` qua `ResearchTopicDB.saveShift`, gọi `IBackgroundJobSchedulerSystem.scheduleShiftJobs(shift)` (tăng `scheduleVersion` nếu cập nhật/hủy), lưu Outbox và Audit trong cùng `@Transactional`.
- Khi **đóng ca**: trong **cùng `@Transactional`**, cập nhật `RegistrationShift → CLOSED` qua `ResearchTopicDB.saveShift`, lấy danh sách đề tài đã duyệt và gọi `IFacultyManagementSystem.exportApprovedTopicsAndGroups(closedShift, approvedTopics)` (tạo `FacultySyncTask` bền vững trong cùng giao dịch đóng ca; nếu rollback sẽ không gửi gì sang Khoa; việc gửi HTTP thật diễn ra bất đồng bộ trên `AsyncWorkerThread` sau commit).

```plantuml
@startuml
title Hình 2.15.3a — Biểu đồ tuần tự UC 2.15 Quản lý ca đăng ký (Bước 3: Tích hợp Persistence & Transaction)
autonumber
skinparam shadowing false

actor "Admin" as A
participant ":RegistrationShiftManagementForm" as Form
participant ":RegistrationShiftManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IFacultyManagementSystem" as IFac
participant ":IAuditLogSystem" as IAudit

A -> Form : closeShiftAndExport(shiftId)
activate Form
Form -> Mgr : closeShiftAndExportToFaculty(adminId, shiftId)
activate Mgr
note right of Mgr : @Transactional (REQUIRED)\nClose shift + create FacultySyncTask atomically;\nHTTP POST runs asynchronously AFTER commit
Mgr -> TopicDB : findShiftById(shiftId)
activate TopicDB
TopicDB --> Mgr : shift
deactivate TopicDB
Mgr -> TopicDB : saveShift(closedShift)
activate TopicDB
TopicDB --> Mgr : savedShift
deactivate TopicDB
Mgr -> TopicDB : findApprovedTopicsAndGroupsForShift(shiftId)
activate TopicDB
TopicDB --> Mgr : approvedTopics
deactivate TopicDB
Mgr -> IFac : exportApprovedTopicsAndGroups(savedShift, approvedTopics)
activate IFac
note right of IFac : Persists FacultySyncTask + idempotencyKey\nin same DB transaction (no HTTP inside TX)
IFac --> Mgr : taskId
deactivate IFac
Mgr -> IAudit : recordImmutableLog(closeShiftEvent)
activate IAudit
IAudit --> Mgr : auditLog
deactivate IAudit
Mgr --> Form : taskId
deactivate Mgr
Form --> A : displaySyncQueued(taskId)
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.15.3b — VOPC UC 2.15 Quản lý ca đăng ký (Bước 3: Tích hợp Persistence)
skinparam classAttributeIconSize 0
skinparam shadowing false

class RegistrationShiftManagementForm {
  (from Presentation)
  --
  +closeShiftAndExport(shiftId : String) : void
}

class RegistrationShiftManager {
  (from Application::Admin Activities)
  --
  +closeShiftAndExportToFaculty(adminId : String, shiftId : String) : String
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findShiftById(shiftId : String) : RegistrationShift
  +saveShift(shift : RegistrationShift) : RegistrationShift
  +findOpenTopicsInShift(shiftId : String) : List<ResearchTopic>
}

interface IFacultyManagementSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String
}

interface IAuditLogSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +recordImmutableLog(event : AuditEvent) : AuditLog
}

RegistrationShiftManagementForm "1" --> "1" RegistrationShiftManager
RegistrationShiftManager "1" --> "1" ResearchTopicDB
RegistrationShiftManager ..> IFacultyManagementSystem
RegistrationShiftManager ..> IAuditLogSystem
@enduml
```

### 2.15.4. Bước 4 — Tích hợp cơ chế Phân tán (`with Distribution — Web API & DTO`)
- `RegistrationShiftManagementForm` gọi `POST /api/admin/shifts`, `POST /api/admin/shifts/{shiftId}/cancel`, `POST /api/admin/shifts/{shiftId}/close` và `POST /api/admin/faculty-sync/{taskId}/retry` (Cookie + CSRF) tới `AdminShiftApiController`; thao tác đồng bộ trả `HTTP 202 Accepted` kèm `taskId`.

```plantuml
@startuml
title Hình 2.15.4a — Biểu đồ tuần tự UC 2.15 Quản lý ca đăng ký (Bước 4: Tích hợp Phân tán Web API)
autonumber
skinparam shadowing false

actor "Admin" as A
participant ":RegistrationShiftManagementForm" as Form
participant ":AdminShiftApiController" as Api
participant ":RegistrationShiftManager" as Mgr

A -> Form : closeShiftAndExport(shiftId)
activate Form
Form -> Api : POST /api/admin/shifts/{shiftId}/close (Cookie + CSRF)
activate Api
Api -> Mgr : closeShiftAndExportToFaculty(adminId, shiftId)
activate Mgr
Mgr --> Api : taskId
deactivate Mgr
Api --> Form : HTTP 202 Accepted (SyncTaskStatusDTO)
deactivate Api
Form --> A : displaySyncQueued()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.15.4b — VOPC UC 2.15 Quản lý ca đăng ký (Bước 4: Tích hợp Phân tán Web API)
skinparam classAttributeIconSize 0
skinparam shadowing false

class RegistrationShiftManagementForm {
  (from Presentation)
  --
  +createShift(dto : ShiftCreateDTO) : void
  +cancelShift(shiftId : String, reason : String) : void
  +closeShiftAndExport(shiftId : String) : void
  +retrySyncTask(taskId : String) : void
}

class AdminShiftApiController {
  (from Application::Web API)
  --
  +postShift(dto : ShiftCreateDTO) : ResponseEntity<ShiftDTO>
  +postCancelShift(shiftId : String, req : CancelReasonDTO) : ResponseEntity<ShiftDTO>
  +postCloseShift(shiftId : String) : ResponseEntity<SyncTaskStatusDTO>
  +postRetrySync(taskId : String) : ResponseEntity<Void>
}

class RegistrationShiftManager {
  (from Application::Admin Activities)
  --
  +createRegistrationShift(adminId : String, dto : ShiftCreateDTO) : RegistrationShift
  +cancelRegistrationShift(adminId : String, shiftId : String, reason : String) : RegistrationShift
  +closeShiftAndExportToFaculty(adminId : String, shiftId : String) : String
  +retryFacultySync(adminId : String, taskId : String) : void
}

RegistrationShiftManagementForm ..> AdminShiftApiController : HTTPS/JSON (Fetch API)
AdminShiftApiController "1" --> "1" RegistrationShiftManager
@enduml
```

### 2.15.5. Bước 5 — Thiết kế cuối cùng tích hợp tất cả (`Final Integrated Design` — UC 2.15)

**Tinh chỉnh mô tả luồng sự kiện mức thiết kế (đủ cả 4 nhánh Create / Cancel / Close / Retry):**
1. **Tạo ca (`POST /api/admin/shifts`):** Qua mẫu `Protected HTTP Request` (`@PreAuthorize("hasRole('ADMIN')")`) → trong `@Transactional` kiểm tra đợt `ResearchPeriod` đã `PUBLISHED` (`findPeriodById`) và chưa có ca chồng lấn → lưu `RegistrationShift` qua `ResearchTopicDB.saveShift`, gọi `IBackgroundJobSchedulerSystem.scheduleShiftJobs(savedShift)` (lập lịch tự động mở/đóng ca), phát thông báo toàn Khoa (`INotificationSystem.broadcastNotification`) và ghi `IAuditLogSystem` → trả `HTTP 201 Created`.
2. **Hủy ca (`POST /api/admin/shifts/{shiftId}/cancel`):** Kiểm tra lý do hủy bắt buộc (trống trả `422`) → trong `@Transactional` khóa ca (`findShiftByIdForUpdate`), kiểm tra trạng thái cho phép hủy (`SCHEDULED`/`OPEN`, nếu đã `CLOSED`/`CANCELLED` trả `409 Conflict`), tăng `scheduleVersion`, lưu `CANCELLED` qua `ResearchTopicDB.saveShift`, gọi `IBackgroundJobSchedulerSystem.scheduleShiftJobs(savedShift)` để vô hiệu job mở/đóng cũ, phát thông báo & ghi Audit cùng commit → trả `HTTP 200 OK`.
3. **Đóng ca & Đồng bộ Khoa (`POST /api/admin/shifts/{shiftId}/close`):** Trong `@Transactional` khóa ca (`findShiftByIdForUpdate`) phối hợp cùng UC 2.4 & 2.8, kiểm tra trạng thái `OPEN`, chuyển ca sang `CLOSED`, truy vấn danh sách đề tài & nhóm đã duyệt cần chốt bằng **`ResearchTopicDB.findApprovedTopicsAndGroupsForShift(shiftId)`** (ngữ nghĩa rõ ràng, không dùng `findOpenTopicsInShift`), gọi `IFacultyManagementSystem.exportApprovedTopicsAndGroups(savedShift, approvedTopics)` cố định `approvedPayload` + `idempotencyKey` vào `FacultySyncTask` trong **cùng giao dịch đóng ca** và ghi Audit → trả `HTTP 202 Accepted (taskId)`. *(Luồng đóng ca tự động bằng `ScheduledJobHandler` và gửi HTTP POST trên `AsyncWorkerThread` sau commit được đặc tả trong `RT` và `Subsystem Design`, không vẽ mũi tên đi ra từ interface tại đây.)*
4. **Thử lại đồng bộ (`POST /api/admin/faculty-sync/{taskId}/retry`):** Gọi `IFacultyManagementSystem.retrySync(taskId)` để requeue tác vụ ở trạng thái `FAILED_INTERVENTION_REQUIRED` với nguyên `approvedPayload` & `idempotencyKey` ban đầu (không gửi HTTP trong TX) + ghi Audit → trả `HTTP 202 Accepted`.

```plantuml
@startuml
title Hình 2.15.5a — Biểu đồ tuần tự Thiết kế cuối cùng UC 2.15: Quản lý ca đăng ký (Integrated Final)
autonumber
skinparam shadowing false

actor "Admin" as A
participant ":RegistrationShiftManagementForm" as Form
participant ":SecurityFilterChain" as SecFilter
participant ":SessionTokenStore" as TokenStore
participant ":AdminShiftApiController" as Api
participant ":RegistrationShiftManager" as Mgr
participant ":ResearchTopicDB" as TopicDB
participant ":IBackgroundJobSchedulerSystem" as ISched
participant ":IFacultyManagementSystem" as IFac
participant ":INotificationSystem" as INotif
participant ":IAuditLogSystem" as IAudit

alt Create registration shift
  A -> Form : createShift(dto)
  activate Form
  Form -> SecFilter : POST /api/admin/shifts (ShiftCreateDTO + Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(adminId, ADMIN)
  deactivate TokenStore
  SecFilter -> Api : postShift(dto)
  activate Api
  Api -> Mgr : createRegistrationShift(adminId, dto)
  activate Mgr
  note right of Mgr : @PreAuthorize("hasRole('ADMIN')")\n@Transactional (REQUIRED)
  Mgr -> TopicDB : findPeriodById(dto.periodId)
  activate TopicDB
  TopicDB --> Mgr : period
  deactivate TopicDB
  alt Period not PUBLISHED or invalid shift window
    Mgr --> Api : throw ValidationException
    Api --> SecFilter : HTTP 422 Unprocessable Entity
  else Valid published period
    Mgr -> TopicDB : saveShift(newShift)
    activate TopicDB
    TopicDB --> Mgr : savedShift
    deactivate TopicDB
    Mgr -> ISched : scheduleShiftJobs(savedShift)
    activate ISched
    ISched --> Mgr : void
    deactivate ISched
    Mgr -> INotif : broadcastNotification(facultyAccounts, newShiftNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr -> IAudit : recordImmutableLog(createShiftEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : savedShift
    deactivate Mgr
    Api --> SecFilter : HTTP 201 Created (ShiftDTO)
    deactivate Api
  end
  SecFilter --> Form : response
  deactivate SecFilter
else Cancel registration shift
  A -> Form : cancelShift(shiftId, reason)
  Form -> SecFilter : POST /api/admin/shifts/{shiftId}/cancel (CancelReasonDTO + Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(adminId, ADMIN)
  deactivate TokenStore
  SecFilter -> Api : postCancelShift(shiftId, req)
  activate Api
  Api -> Mgr : cancelRegistrationShift(adminId, shiftId, req.reason)
  activate Mgr
  note right of Mgr : @Transactional (REQUIRED)\nLock shift + increment scheduleVersion
  Mgr -> TopicDB : findShiftByIdForUpdate(shiftId)
  activate TopicDB
  TopicDB --> Mgr : lockedShift
  deactivate TopicDB
  alt Reason blank
    Mgr --> Api : throw ValidationException
    Api --> SecFilter : HTTP 422 Unprocessable Entity
  else lockedShift already CLOSED or CANCELLED
    Mgr --> Api : throw IllegalStateConflictException
    Api --> SecFilter : HTTP 409 Conflict
  else Cancellable shift
    Mgr -> TopicDB : saveShift(cancelledShiftWithNewVersion)
    activate TopicDB
    TopicDB --> Mgr : savedShift
    deactivate TopicDB
    Mgr -> ISched : scheduleShiftJobs(savedShift)
    activate ISched
    note right of ISched : Invalidates obsolete auto-open/close jobs
    ISched --> Mgr : void
    deactivate ISched
    Mgr -> INotif : broadcastNotification(facultyAccounts, cancelShiftNotif)
    activate INotif
    INotif --> Mgr : void
    deactivate INotif
    Mgr -> IAudit : recordImmutableLog(cancelShiftEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : savedShift
    deactivate Mgr
    Api --> SecFilter : HTTP 200 OK (ShiftDTO)
    deactivate Api
  end
  SecFilter --> Form : response
  deactivate SecFilter
else Close shift & enqueue Faculty sync
  A -> Form : closeShiftAndExport(shiftId)
  Form -> SecFilter : POST /api/admin/shifts/{shiftId}/close (Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(adminId, ADMIN)
  deactivate TokenStore
  SecFilter -> Api : postCloseShift(shiftId)
  activate Api
  Api -> Mgr : closeShiftAndExportToFaculty(adminId, shiftId)
  activate Mgr
  note right of Mgr : @Transactional (REQUIRED)\nLock shift (coordinated with UC 2.4 & 2.8)
  Mgr -> TopicDB : findShiftByIdForUpdate(shiftId)
  activate TopicDB
  TopicDB --> Mgr : lockedShift
  deactivate TopicDB
  alt lockedShift.status != OPEN
    Mgr --> Api : throw IllegalStateConflictException
    Api --> SecFilter : HTTP 409 Conflict
  else Shift is OPEN
    Mgr -> TopicDB : findApprovedTopicsAndGroupsForShift(shiftId)
    activate TopicDB
    TopicDB --> Mgr : approvedTopicsAndGroups
    deactivate TopicDB
    Mgr -> TopicDB : saveShift(closedShift)
    activate TopicDB
    TopicDB --> Mgr : savedShift
    deactivate TopicDB
    Mgr -> IFac : exportApprovedTopicsAndGroups(savedShift, approvedTopicsAndGroups)
    activate IFac
    note right of IFac : Creates FacultySyncTask in same TX;\nHTTP POST runs asynchronously after commit
    IFac --> Mgr : taskId
    deactivate IFac
    Mgr -> IAudit : recordImmutableLog(closeShiftEvent)
    activate IAudit
    IAudit --> Mgr : auditLog
    deactivate IAudit
    Mgr --> Api : taskId
    deactivate Mgr
    Api --> SecFilter : HTTP 202 Accepted (SyncTaskStatusDTO)
    deactivate Api
  end
  SecFilter --> Form : response
  deactivate SecFilter
else Retry failed Faculty sync task
  A -> Form : retrySyncTask(taskId)
  Form -> SecFilter : POST /api/admin/faculty-sync/{taskId}/retry (Cookie + CSRF)
  activate SecFilter
  SecFilter -> TokenStore : validate(opaqueToken)
  activate TokenStore
  TokenStore --> SecFilter : sessionContext(adminId, ADMIN)
  deactivate TokenStore
  SecFilter -> Api : postRetrySync(taskId)
  activate Api
  Api -> Mgr : retryFacultySync(adminId, taskId)
  activate Mgr
  Mgr -> IFac : retrySync(taskId)
  activate IFac
  note right of IFac : Re-queues eligible failed task (no HTTP inside TX)
  IFac --> Mgr : void
  deactivate IFac
  Mgr -> IAudit : recordImmutableLog(retrySyncEvent)
  activate IAudit
  IAudit --> Mgr : auditLog
  deactivate IAudit
  Mgr --> Api : void
  deactivate Mgr
  Api --> SecFilter : HTTP 202 Accepted
  deactivate Api
  SecFilter --> Form : response
  deactivate SecFilter
end
Form --> A : displayOutcome()
deactivate Form
@enduml
```

```plantuml
@startuml
title Hình 2.15.5b — VOPC Thiết kế cuối cùng UC 2.15: Quản lý ca đăng ký (Integrated Final)
skinparam classAttributeIconSize 0
skinparam shadowing false

class RegistrationShiftManagementForm {
  (from Presentation)
  --
  +createShift(dto : ShiftCreateDTO) : void
  +cancelShift(shiftId : String, reason : String) : void
  +closeShiftAndExport(shiftId : String) : void
  +retrySyncTask(taskId : String) : void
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

class AdminShiftApiController {
  (from Application::Web API)
  --
  +postShift(dto : ShiftCreateDTO) : ResponseEntity<ShiftDTO>
  +postCancelShift(shiftId : String, req : CancelReasonDTO) : ResponseEntity<ShiftDTO>
  +postCloseShift(shiftId : String) : ResponseEntity<SyncTaskStatusDTO>
  +postRetrySync(taskId : String) : ResponseEntity<Void>
}

class RegistrationShiftManager {
  (from Application::Admin Activities)
  --
  +createRegistrationShift(adminId : String, dto : ShiftCreateDTO) : RegistrationShift
  +cancelRegistrationShift(adminId : String, shiftId : String, reason : String) : RegistrationShift
  +closeShiftAndExportToFaculty(adminId : String, shiftId : String) : String
  +retryFacultySync(adminId : String, taskId : String) : void
}

class ResearchTopicDB {
  (from Business Services::Persistence)
  --
  +findPeriodById(periodId : String) : ResearchPeriod
  +findShiftByIdForUpdate(shiftId : String) : RegistrationShift
  +saveShift(shift : RegistrationShift) : RegistrationShift
  +findApprovedTopicsAndGroupsForShift(shiftId : String) : List<ResearchTopic>
}

class ResearchPeriod {
  (from Business Services::Domain::ResearchTopic)
  -periodId : String
  -status : PeriodStatusEnum
}

class RegistrationShift {
  (from Business Services::Domain::ResearchTopic)
  -shiftId : String
  -periodId : String
  -startTime : DateTime
  -endTime : DateTime
  -scheduleVersion : int
  -status : ShiftStatusEnum
}

class ResearchTopic {
  (from Business Services::Domain::ResearchTopic)
  -topicId : String
  -status : TopicStatusEnum
}

interface IBackgroundJobSchedulerSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +scheduleShiftJobs(shift : RegistrationShift) : void
}

interface IFacultyManagementSystem <<Interface>> {
  (from Business Services::ExternalSystemInterfaces)
  --
  +exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String
  +retrySync(taskId : String) : void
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

RegistrationShiftManagementForm ..> AdminShiftApiController : HTTPS/JSON
AdminShiftApiController ..> SecurityFilterChain : protected by
SecurityFilterChain "1" --> "1" SessionTokenStore
AdminShiftApiController "1" --> "1" RegistrationShiftManager
RegistrationShiftManager "1" --> "1" ResearchTopicDB
RegistrationShiftManager ..> IBackgroundJobSchedulerSystem
RegistrationShiftManager ..> IFacultyManagementSystem
RegistrationShiftManager ..> INotificationSystem
RegistrationShiftManager ..> IAuditLogSystem
ResearchTopicDB "1" --> "0..*" ResearchPeriod
ResearchTopicDB "1" --> "0..*" RegistrationShift
ResearchTopicDB "1" --> "0..*" ResearchTopic
@enduml
```
