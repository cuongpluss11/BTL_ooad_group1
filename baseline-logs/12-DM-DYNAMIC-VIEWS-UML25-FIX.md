# Baseline Log 12 (v1.1): Chuẩn hóa UML 2.5 cho 08 Biểu đồ trong Tài liệu Xác định các Cơ chế Thiết kế (`DM`)

- **Tài liệu nguồn:** `Tài liệu về xác định các cơ chế thiết kế` (`1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA`)
- **Phiên bản:** `v1.1` (05/12/2026 — bỏ nhãn `Phase 1:` lẻ trên 3 hình `2.4.4b`, `2.4.5b`, `2.4.6b-B` và bổ sung kèm Khung nhìn tĩnh `2.4.4a` chuẩn UML để đồng bộ 100% cặp `2.4.4a ↔ 2.4.4b`)
- **Phạm vi:** 07/17 Khung nhìn động có dùng khung `group` chưa chuẩn UML + 01 Khung nhìn tĩnh `2.4.4a` chuẩn hóa tham số & stereotype. 10/17 Khung nhìn động còn lại đã chuẩn UML 2.5 nên giữ nguyên.

---

## 1. Bảng tổng hợp 08 hình cập nhật

| STT | Mục trong `DM` | Vấn đề gốc | Chuẩn hóa UML 2.5 |
| :-: | :--- | :--- | :--- |
| 1 | 2.4.1. Bảo mật — Bảo mật tệp đính kèm | 02 khung `group Upload...` & `group Retrieve...` | Thay 02 khung `group` bằng 01 mảnh ghép chuẩn UML 2.5 `alt` gồm hai nhánh thao tác thay thế (`Upload Secure Attachment` / `Retrieve Secure Attachment`). |
| 2 | 2.4.2. Lưu trữ bền vững — Sao lưu và phục hồi | 02 khung `group Scheduled Backup` & `group Disaster & Crash Recovery` | Thay bằng toán tử chuẩn UML 2.5 `loop [Scheduled Backup (Independent Schedule)]` và `opt [Disaster & Crash Recovery]`. |
| 3 | 2.4.4. Giao tiếp — Khung nhìn tĩnh (đồng bộ cùng 2.4.4b) | Dấu `...` trong `saveNotificationAndRecipients(...)`, thiếu tham số khóa ghép `(notificationId, accountId)`, stereotype `<<Persistence>>`/`<<entity>>` | Bỏ dấu `...`, khai báo đầy đủ tham số chuẩn UML khớp 100% với Hình 2.4.4b; chuyển vị trí gói sang `(from Persistence)` / `(from Domain::Interaction)` và `<<subsystem proxy>>`. |
| 4 | 2.4.4. Giao tiếp — Send Notification | Khung `group 1. Stage Notification & Outbox (in Business TX - see 2.4.3)` | Bỏ khung `group`, thay bằng ghi chú chuẩn UML `note over Client, Outbox : Stage Notification & Outbox (in Business TX - see 2.4.3)` (không đánh số Phase lẻ); đồng bộ tham số `(notificationId, accountId)` & `eventId` khớp Hình 2.4.4a. |
| 5 | 2.4.5. Tiến trình chạy ngầm — Scheduled Job Execution | Khung `group 1. Job Registration (HttpRequestThread, in Business TX - see 2.4.3)` | Bỏ khung `group`, thay bằng `note over Client, Job : Job Registration (HttpRequestThread, in Business TX - see 2.4.3)`. Giữ nguyên `opt` (`Application Restart`) và `loop` (`Periodic Due-Job Poll`). |
| 6 | 2.4.6. Giao tiếp hệ thống ngoài — Kịch bản A: Truy xuất dữ liệu học vụ sinh viên | Khung `group Student Academic Profile Synchronization` bọc ngoài toàn hình | Bỏ khung `group` thừa bọc ngoài, gộp nhãn kịch bản vào `note over Client` ở đầu sơ đồ và giữ nguyên `alt`. |
| 7 | 2.4.6. Giao tiếp hệ thống ngoài — Kịch bản B: Đồng bộ dữ liệu sang Khoa | Khung `group 1. Freeze Payload & Stage Sync Task on Shift Closing` | Bỏ khung `group`, thay bằng `note over Client, Task : Freeze Payload & Stage Sync Task on Shift Closing (in Closing TX - see 2.4.3)`; đồng bộ trạng thái `RUNNING` và mã lỗi `408/429`, `400/404/422` khớp văn bản Mục 2.4.6. |
| 8 | 2.4.7. Ghi nhật ký — Record Audit Log | 03 khung `group Scenario 1`, `Scenario 2`, `Scenario 3` | Gộp 03 khung `group` thành 01 mảnh ghép chuẩn UML 2.5 `alt` gồm 3 nhánh kịch bản (`REQUIRED` / `REQUIRES_NEW` / `Retrieve Audit Logs`). |

---

## 2. Mã nguồn PlantUML plaintext (08 sơ đồ)

### 2.1. Hình 2.4.1e: Khung nhìn động Bảo mật và lưu trữ tệp đính kèm (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.1. Bảo mật — Bảo mật tệp đính kèm
- **Vấn đề gốc:** 02 khung `group Upload...` & `group Retrieve...`
- **Chỉnh sửa chuẩn UML 2.5:** Thay 02 khung `group` bằng 01 mảnh ghép chuẩn UML 2.5 `alt` gồm hai nhánh thao tác thay thế (`Upload Secure Attachment` / `Retrieve Secure Attachment`).

```plantuml
@startuml
hide footbox
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam SequenceLifeLineBorderColor #37474F
skinparam ParticipantBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

participant ":FileClient" as Client #FFF5B8
participant ":FileSecurityAndStorageSystem" as Sys #81D4FA
participant ":SystemConfig" as Cfg #B3E5FC
participant ":ClamAV" as Clam #E0F2F1
participant ":FileStorage" as FS #CFD8DC
participant ":AttachmentDB" as AttDB #81D4FA
participant "audit : IAuditLogSystem" as Audit #B3E5FC
participant "notify : INotificationSystem" as Noti #B3E5FC

alt Upload Secure Attachment (Synchronous in HttpRequestThread)
  Client -> Sys : 1. uploadSecureAttachment(file, type) [via IFileSecurityAndStorageSystem]

  activate Client
  activate Sys
    Sys -> Cfg : 1.1. getValue(maxSizeKey) [5MB CV / 50MB others]
    activate Cfg
      Cfg --> Sys : maxAllowedSize : String
    deactivate Cfg

    Sys -> Sys : 1.2. verifyFileExtensionAndSize(file, type) [block .exe/.bat/.sh/.vbs/.cmd/.msi]

    alt Invalid extension or exceeds limit
      Sys --> Client : ValidationException (rejected)
    else Format & size valid
      Sys -> Clam : 1.3. scanStream(stream) [synchronous clamd]
      activate Clam
        Clam --> Sys : ScanResult (CLEAN / INFECTED / ERROR)
      deactivate Clam

      alt Malware detected or scanner unavailable
        Sys -> Audit : 1.3.1. recordImmutableLog(threatOrScanError) [REQUIRES_NEW]
        activate Audit
          Audit --> Sys : AuditLog
        deactivate Audit

        opt Alert Admin on threat or scanner failure
          Sys -> Noti : 1.3.2. broadcastNotification(admins, securityAlert)
          activate Noti
            Noti --> Sys : queued
          deactivate Noti
        end

        Sys --> Client : SecurityException (file not published)
      else Scan CLEAN
        Sys -> FS : 1.4. write(storageKey, data)
        activate FS
          FS --> Sys : stored
        deactivate FS

        Sys -> AttDB : 1.5. saveMetadata(meta) [in business TX - see 2.4.3]
        activate AttDB
          AttDB --> Sys : AttachmentMetadata
        deactivate AttDB

        Sys -> Audit : 1.6. recordImmutableLog(uploadEvent) [in business TX - see 2.4.3]
        activate Audit
          Audit --> Sys : AuditLog
        deactivate Audit

        Sys --> Client : AttachmentMetadata (confirmed after TX commit)
      end
    end
  deactivate Sys
  deactivate Client
else Retrieve Secure Attachment (No Public Storage URL)
  Client -> Sys : 2. retrieveAttachment(fileId) [via IFileSecurityAndStorageSystem]

  activate Client
  activate Sys
    Sys -> Sys : 2.1. verifyObjectLevelAuthorization(fileId)

    Sys -> AttDB : 2.2. findById(fileId)
    activate AttDB
      AttDB --> Sys : AttachmentMetadata
    deactivate AttDB

    alt Authorized & physical file available
      Sys -> FS : 2.3. read(storageKey)
      activate FS
        FS --> Sys : byte[]
      deactivate FS
      Sys --> Client : FileData
    else Physical file missing after restore
      Sys -> AttDB : 2.4. markUnavailable(fileId)
      activate AttDB
        AttDB --> Sys : updated
      deactivate AttDB
      Sys --> Client : FileUnavailableException
    end
  deactivate Sys
  deactivate Client
end
@enduml
```

### 2.2. Hình 2.4.2g: Khung nhìn động Sao lưu và phục hồi (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.2. Lưu trữ bền vững — Sao lưu và phục hồi
- **Vấn đề gốc:** 02 khung `group Scheduled Backup` & `group Disaster & Crash Recovery`
- **Chỉnh sửa chuẩn UML 2.5:** Thay bằng toán tử chuẩn UML 2.5 `loop [Scheduled Backup (Independent Schedule)]` và `opt [Disaster & Crash Recovery]`.

```plantuml
@startuml
hide footbox
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam SequenceLifeLineBorderColor #37474F
skinparam ParticipantBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

participant ":BackupProcess" as BP #E0F2F1
participant ":MySQL" as DB #CFD8DC
participant ":FileStorage" as FS #CFD8DC
participant ":BackupStorage" as BS #CFD8DC
participant ":RecoveryOperator" as RO #FFF5B8

loop Scheduled Backup (Independent Schedule)
  BP -> DB : 1. mysqldump --single-transaction [full backup 02:00 daily]

  activate BP
  activate DB
    DB --> BP : consistentSnapshot
  deactivate DB

  BP -> BS : 1.1. storeFullBackup(snapshot)
  activate BS
    BS --> BP : stored
  deactivate BS

  BP -> DB : 2. flush & archive binary logs [<= 15 min]
  activate DB
    DB --> BP : binaryLogs
  deactivate DB

  BP -> BS : 2.1. storeBinaryLogs(binaryLogs)
  activate BS
    BS --> BP : stored
  deactivate BS

  BP -> FS : 3. copyAttachmentFiles() [<= 24 h]
  activate FS
    FS --> BP : fileArchive
  deactivate FS

  BP -> BS : 3.1. storeFileBackup(fileArchive)
  activate BS
    BS --> BP : stored
  deactivate BS
  deactivate BP
end

opt Disaster & Crash Recovery
  alt Type 1 Incident: App / Process Failure (Primary Storage Intact, RPO = 0)
    RO -> DB : 4a. InnoDB crash recovery check

    activate RO
    activate DB
      DB --> RO : committedTransactionsIntact
    deactivate DB

    RO -> RO : 4a.1. restartAppAndTriggerFallbackRecovery()
    deactivate RO
  else Type 2 Incident: Primary Storage Lost (DB RPO <= 15m, File RPO <= 24h, RTO <= 2h)
    RO -> BS : 4b. fetchLatestFullBackupAndBinlogs()

    activate RO
    activate BS
      BS --> RO : Object (fullBackup + binlogs + fileArchive)
    deactivate BS

    RO -> DB : 4b.1. restore full backup & replay binary logs
    activate DB
      DB --> RO : databaseRestored
    deactivate DB

    RO -> FS : 4b.2. restoreFileStorage()
    activate FS
      FS --> RO : filesRestored
    deactivate FS
    deactivate RO
  end

  RO -> RO : 5. reconcileBusinessIntegrityAndAttachmentChecksums()
end
@enduml
```

### 2.3. Hình 2.4.4a: Khung nhìn tĩnh Cơ chế Giao tiếp — Static View: Communication (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.4. Giao tiếp — Khung nhìn tĩnh (đồng bộ cùng 2.4.4b)
- **Vấn đề gốc:** Dấu `...` trong `saveNotificationAndRecipients(...)`, thiếu tham số khóa ghép `(notificationId, accountId)`, stereotype `<<Persistence>>`/`<<entity>>`
- **Chỉnh sửa chuẩn UML 2.5:** Bỏ dấu `...`, khai báo đầy đủ tham số chuẩn UML khớp 100% với Hình 2.4.4b; chuyển vị trí gói sang `(from Persistence)` / `(from Domain::Interaction)` và `<<subsystem proxy>>`.

```plantuml
@startuml
hide circle
skinparam classAttributeIconSize 0
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam ClassBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

class NotificationClient <<role>> #FFF5B8 {
  +executeNotifiedAction() : void
}

class NotificationSystem <<subsystem proxy>> #81D4FA {
  +sendUserNotification(recipient : Account, notification : Notification) : void
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
  +revokeNotification(notification : Notification) : boolean
  +markAsRead(recipient : Account, notification : Notification) : void
}

class NotificationWorker #E0F2F1 {
  {field} (from NotificationSystem)
  ~pollAndDispatchOutbox() : void
}

interface INotificationSystem <<Interface>> #B3E5FC {
  {field} (from ExternalSystemInterfaces)
  +sendUserNotification(recipient : Account, notification : Notification) : void
  +broadcastNotification(recipients : List<Account>, notification : Notification) : void
  +revokeNotification(notification : Notification) : boolean
  +markAsRead(recipient : Account, notification : Notification) : void
}

class InteractionDB #81D4FA {
  {field} (from Persistence)
  +saveNotificationAndRecipients(notification : Notification, recipients : List<Account>) : void
  +checkRevokedAndRecipientStatus(notificationId : String, accountId : String) : boolean
  +recordDeliveryStatus(notificationId : String, accountId : String, status : String) : void
  +markRecipientRead(notificationId : String, accountId : String) : void
  +markRevoked(notificationId : String) : void
}

class OutboxEvent #B3E5FC {
  {field} (from Persistence)
  -eventId : String
  -notificationId : String
  -accountId : String
  -payload : String
  -status : String
  -retryCount : int
  -nextRetryAt : DateTime
  +stageOutboxEvent(notificationId : String, accountId : String, payload : String, status : String) : void
  +claimCommittedAtomically() : OutboxEvent
  +markCompleted(eventId : String) : void
  +updateRetryCountAndNextRetryAt(eventId : String, retryCount : int, nextRetryAt : DateTime) : void
  +markSkippedOrFinalized(eventId : String) : void
}

class NotificationDelivery <<role>> #FFF5B8 {
  +deliver(channel : String, event : OutboxEvent) : DeliveryResult
}

class Notification #B3E5FC {
  {field} (from Domain::Interaction)
  -notificationId : String
  -title : String
  -content : String
  -isRevoked : boolean
  -sentAt : DateTime
}

class NotificationRecipient #B3E5FC {
  {field} (from Domain::Interaction)
  -notificationId : String
  -accountId : String
  -readAt : DateTime
  -deliveryStatus : String
}

NotificationClient ..> INotificationSystem : uses
NotificationSystem ..|> INotificationSystem
NotificationSystem --> InteractionDB : persists in TX
NotificationSystem --> OutboxEvent : stages in TX

NotificationWorker --> InteractionDB : checks revoked / records status
NotificationWorker --> OutboxEvent : claims atomically
NotificationWorker ..> NotificationDelivery : SSE / Spring Mail

InteractionDB ..> Notification : manages
InteractionDB ..> NotificationRecipient : manages
Notification "1" *-- "0..*" NotificationRecipient : targets

note bottom of NotificationRecipient
  UNIQUE(notificationId, accountId)
end note
@enduml
```

### 2.4. Hình 2.4.4b: Khung nhìn động Cơ chế Giao tiếp — Send Notification (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.4. Giao tiếp — Send Notification
- **Vấn đề gốc:** Khung `group 1. Stage Notification & Outbox (in Business TX - see 2.4.3)`
- **Chỉnh sửa chuẩn UML 2.5:** Bỏ khung `group`, thay bằng ghi chú chuẩn UML `note over Client, Outbox : Stage Notification & Outbox (in Business TX - see 2.4.3)` (không đánh số Phase lẻ); đồng bộ tham số `(notificationId, accountId)` & `eventId` khớp Hình 2.4.4a.

```plantuml
@startuml
hide footbox
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam SequenceLifeLineBorderColor #37474F
skinparam ParticipantBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

participant ":NotificationClient" as Client #FFF5B8
participant ":NotificationSystem" as Sys #81D4FA
participant ":InteractionDB" as DB #81D4FA
participant ":OutboxEvent" as Outbox #B3E5FC
participant ":NotificationWorker" as Worker #E0F2F1
participant ":NotificationDelivery" as Delivery #FFF5B8

note over Client, Outbox : Stage Notification & Outbox (in Business TX - see 2.4.3)

Client -> Sys : 1. sendUserNotification(recipient, notification) [or broadcastNotification, via INotificationSystem]
activate Client
activate Sys
  Sys -> DB : 1.1. saveNotificationAndRecipients(notification, recipients)
  activate DB
    DB --> Sys : return
  deactivate DB

  Sys -> Outbox : 1.2. stageOutboxEvent(notificationId, accountId, payload, PENDING) [same business TX]
  activate Outbox
    Outbox --> Sys : return
  deactivate Outbox

  Sys --> Client : return (staged, not yet delivered)
deactivate Sys
deactivate Client

alt Business transaction commits (see 2.4.3)
  note over Worker : AsyncWorkerThread runs after commit (no business locks held)
  Worker -> Worker : 2. pollAndDispatchOutbox()
  activate Worker

  Worker -> Outbox : 2.1. claimCommittedAtomically()
  activate Outbox
    Outbox --> Worker : event : OutboxEvent
  deactivate Outbox

  Worker -> DB : 2.2. checkRevokedAndRecipientStatus(event.notificationId, event.accountId)
  activate DB
    DB --> Worker : isActive : boolean
  deactivate DB

  alt Not revoked and still pending
    Worker -> Delivery : 2.3. deliver(channel [SSE / Email], event)
    activate Delivery
      Delivery --> Worker : result : DeliveryResult
    deactivate Delivery

    alt Delivery successful
      Worker -> DB : 2.4a. recordDeliveryStatus(event.notificationId, event.accountId, DELIVERED)
      activate DB
        DB --> Worker : return
      deactivate DB

      Worker -> Outbox : 2.4b. markCompleted(event.eventId)
      activate Outbox
        Outbox --> Worker : return
      deactivate Outbox
    else Retryable failure (e.g., SMTP transient error)
      Worker -> Outbox : 2.4c. updateRetryCountAndNextRetryAt(event.eventId, retryCount + 1, nextRetryAt)
      activate Outbox
        Outbox --> Worker : return
      deactivate Outbox
    end
  else Revoked or already completed
    Worker -> Outbox : 2.5. markSkippedOrFinalized(event.eventId)
    activate Outbox
      Outbox --> Worker : return
    deactivate Outbox
  end
  deactivate Worker
else Business transaction rolls back (see 2.4.3)
  note over DB, Outbox : Staged Notification & OutboxEvent rolled back; nothing dispatched
end
@enduml
```

### 2.5. Hình 2.4.5b: Khung nhìn động Thực thi công việc theo lịch — Scheduled Job Execution (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.5. Tiến trình chạy ngầm — Scheduled Job Execution
- **Vấn đề gốc:** Khung `group 1. Job Registration (HttpRequestThread, in Business TX - see 2.4.3)`
- **Chỉnh sửa chuẩn UML 2.5:** Bỏ khung `group`, thay bằng `note over Client, Job : Job Registration (HttpRequestThread, in Business TX - see 2.4.3)`. Giữ nguyên `opt` (`Application Restart`) và `loop` (`Periodic Due-Job Poll`).

```plantuml
@startuml
hide footbox
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam SequenceLifeLineBorderColor #37474F
skinparam ParticipantBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

participant ":JobClient" as Client #FFF5B8
participant ":SpringBoot" as Boot #E3F2FD
participant ":BackgroundJobSchedulerSystem" as Sys #81D4FA
participant ":ScheduledJob" as Job #B3E5FC
participant ":TaskScheduler" as TS #E3F2FD
participant ":ScheduledJobHandler" as Handler #FFF5B8
participant "notify : INotificationSystem" as Noti #B3E5FC
participant "faculty : IFacultyManagementSystem" as Fac #B3E5FC
participant "audit : IAuditLogSystem" as Audit #B3E5FC

note over Client, Job : Job Registration (HttpRequestThread, in Business TX - see 2.4.3)

Client -> Sys : 1. scheduleShiftJobs(shift) [via IBackgroundJobSchedulerSystem]
activate Client
activate Sys
  Sys -> Job : 1.1. persist(jobType, targetId, scheduledAt, scheduleVersion) [via JPA]
  activate Job
    Job --> Sys : stagedInBusinessTx
  deactivate Job
  Sys --> Client : return (visible only after business TX commits)
deactivate Sys
deactivate Client
note over Client, Job : Job becomes eligible for polling only after business TX commits;\nif business TX rolls back, no ScheduledJob is staged

opt Application Restart (Fallback Recovery)
  Boot -> Sys : 2. executeFallbackRecovery() [via IBackgroundJobSchedulerSystem]
  activate Boot
  activate Sys
    Sys -> Job : 2.1. resetInterruptedOrMissedDueJobs() [via JPA]
    activate Job
      Job --> Sys : List<ScheduledJob> (reset to PENDING)
    deactivate Job
    Sys --> Boot : recoveryQueued
  deactivate Sys
  deactivate Boot
end

loop Periodic Due-Job Poll (TaskSchedulerThread)
  TS -> TS : 3. pollDueJobs()
  activate TS
  TS -> Job : 3.1. findDueJobs(now) [via JPA]
  activate Job
    Job --> TS : List<ScheduledJob>
  deactivate Job

  loop For each dueJob
    TS -> Handler : 3.2. execute(job) [dispatched to AsyncWorkerThread]
    activate Handler
      Handler -> Job : 3.2.1. atomicClaim(PENDING -> RUNNING)
      activate Job
        Job --> Handler : boolean (claimed / alreadyTaken)
      deactivate Job

      opt Claim successful
        Handler -> Handler : 3.2.2. verifyTargetStateAndVersion(job)\n[re-read target & compare scheduleVersion]

        alt Cancelled or scheduleVersion obsolete
          Handler -> Job : 3.2.3a. updateStatus(SKIPPED)
          activate Job
            Job --> Handler : skipped
          deactivate Job
        else Valid due job (new business TX - see 2.4.3)
          Handler -> Handler : 3.2.3b. applyBusinessStateChange(job)\n[update business entity with latest data]

          opt Job requires notification (reminder / phase / deadline)
            Handler -> Noti : 3.2.3c. broadcastNotification(recipients, n)\n[or sendUserNotification]
            activate Noti
              Noti --> Handler : staged
            deactivate Noti
          end

          opt Job closes registration shift
            Handler -> Fac : 3.2.3d. exportApprovedTopicsAndGroups(shift, topics)
            activate Fac
              Fac --> Handler : taskId : String (staged)
            deactivate Fac
          end

          Handler -> Audit : 3.2.3e. recordImmutableLog(bgStateChangeEvent)
          activate Audit
            Audit --> Handler : AuditLog
          deactivate Audit

          alt Execution succeeds
            Handler -> Job : 3.2.4a. updateStatus(DONE)\n[commit TX with changes, AuditLog & Outbox]
            activate Job
              Job --> Handler : committed
            deactivate Job
          else Execution fails
            note over Handler : Rollback business TX (see 2.4.3)
            Handler -> Job : 3.2.4b. saveRetryState(retryCount, nextRetryAt) [REQUIRES_NEW]
            activate Job
              Job --> Handler : retryScheduled
            deactivate Job
          end
        end
      end
    deactivate Handler
  end
  deactivate TS
end
@enduml
```

### 2.6. Hình 2.4.6b (Kịch bản A): Khung nhìn động Truy xuất dữ liệu học vụ sinh viên (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.6. Giao tiếp hệ thống ngoài — Kịch bản A: Truy xuất dữ liệu học vụ sinh viên
- **Vấn đề gốc:** Khung `group Student Academic Profile Synchronization` bọc ngoài toàn hình
- **Chỉnh sửa chuẩn UML 2.5:** Bỏ khung `group` thừa bọc ngoài, gộp nhãn kịch bản vào `note over Client` ở đầu sơ đồ và giữ nguyên `alt`.

```plantuml
@startuml
hide footbox
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam SequenceLifeLineBorderColor #37474F
skinparam ParticipantBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

participant "prof : UniversityClient" as Client #FFF5B8
participant ":UniversityDBSystem" as Sys #81D4FA
participant ":UniversityAPI" as Api #ECEFF1
participant ":UserDB" as UserDB #81D4FA

note over Client : prof = StudentProfileManager (UC 2.3)\nStudent Academic Profile Synchronization (Read-Only REST/HTTPS)

Client -> Sys : 1. syncStudentAcademicInfo(studentCode) [via IUniversityDBSystem]
activate Client
activate Sys
  Sys -> Api : 1.1. GET /students/{studentCode}/academic [Spring RestClient, read-only]
  activate Api
    Api --> Sys : academicJSON / timeout or 404
  deactivate Api

  Sys --> Client : StudentProfile(GPA, CPA, class) / error
deactivate Sys

alt Valid academic data returned
  Client -> UserDB : 1.2. updateReadOnlyAcademicFields(profile) [local TX - see 2.4.3]
  activate UserDB
    UserDB --> Client : return (committed)
  deactivate UserDB
else Timeout / not found / invalid payload
  note over Client : Keep existing local profile and report error
end
deactivate Client
@enduml
```

### 2.7. Hình 2.4.6b (Kịch bản B): Khung nhìn động Đồng bộ dữ liệu sang Khoa (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.6. Giao tiếp hệ thống ngoài — Kịch bản B: Đồng bộ dữ liệu sang Khoa
- **Vấn đề gốc:** Khung `group 1. Freeze Payload & Stage Sync Task on Shift Closing`
- **Chỉnh sửa chuẩn UML 2.5:** Bỏ khung `group`, thay bằng `note over Client, Task : Freeze Payload & Stage Sync Task on Shift Closing (in Closing TX - see 2.4.3)`; đồng bộ trạng thái `RUNNING` và mã lỗi `408/429`, `400/404/422` khớp văn bản Mục 2.4.6.

```plantuml
@startuml
hide footbox
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam SequenceLifeLineBorderColor #37474F
skinparam ParticipantBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

participant ":FacultyClient" as Client #FFF5B8
participant ":FacultyManagementSystem" as Sys #81D4FA
participant ":FacultySyncTask" as Task #B3E5FC
participant ":FacultySyncWorker" as Worker #E0F2F1
participant ":FacultyAPI" as Api #ECEFF1

note over Client, Task : Freeze Payload & Stage Sync Task on Shift Closing (in Closing TX - see 2.4.3)\nScheduledJobHandler (auto shift close) or RegistrationShiftManager

Client -> Sys : 1. exportApprovedTopicsAndGroups(shift, topics) [via IFacultyManagementSystem]
activate Client
activate Sys
  note right of Sys : Freeze approvedPayload\n& generate idempotencyKey
  Sys -> Task : 1.1. persist(shiftId, approvedPayload, idempotencyKey, PENDING) [via JPA]
  activate Task
    Task --> Sys : taskStagedInTx
  deactivate Task
  Sys --> Client : taskId : String (committed with closing TX)
deactivate Sys
deactivate Client

alt Closing transaction commits (see 2.4.3)
  note over Worker : AsyncWorkerThread sends outside business TX (no locks held)
  Worker -> Worker : 2. processPendingSyncTasks()
  activate Worker

  Worker -> Task : 2.1. atomicClaim(PENDING -> RUNNING)
  activate Task
    Task --> Worker : FacultySyncTask (approvedPayload, idempotencyKey)
  deactivate Task

  Worker -> Api : 2.2. POST /faculty/sync (approvedPayload, idempotencyKey) [Spring RestClient]
  activate Api
    Api --> Worker : 200 OK / transient or permanent error
  deactivate Api

  alt Sync successful
    Worker -> Task : 2.3a. updateStatus(COMPLETED)
    activate Task
      Task --> Worker : updated
    deactivate Task
  else Retryable failure (network / timeout / 5xx / 408 / 429 Retry-After)
    Worker -> Task : 2.3b. updateRetryCountAndNextRetryAt()
    activate Task
      Task --> Worker : retryScheduled
    deactivate Task
  else Non-retryable failure (400 / 404 / 422 contract error or max retries)
    Worker -> Task : 2.3c. updateStatus(FAILED_INTERVENTION_REQUIRED)
    activate Task
      Task --> Worker : markedFailed
    deactivate Task
  end
  deactivate Worker
else Closing transaction rolls back (see 2.4.3)
  note over Task, Worker : Staged FacultySyncTask rolled back; no task dispatched
end

opt Manual Retry by Admin (RegistrationShiftManager, later request)
  Client -> Sys : 3. retrySync(taskId) [via IFacultyManagementSystem]
  activate Client
  activate Sys
    Sys -> Task : 3.1. requeueWithOriginalPayloadAndKey(taskId) [via JPA]
    activate Task
      Task --> Sys : requeued
    deactivate Task
    Sys --> Client : return (accepted)
  deactivate Sys
  deactivate Client
end
@enduml
```

### 2.8. Hình 2.4.7b: Khung nhìn động Cơ chế Ghi nhật ký — Record Audit Log (chuẩn UML 2.5)

- **Vị trí trong `DM`:** 2.4.7. Ghi nhật ký — Record Audit Log
- **Vấn đề gốc:** 03 khung `group Scenario 1`, `Scenario 2`, `Scenario 3`
- **Chỉnh sửa chuẩn UML 2.5:** Gộp 03 khung `group` thành 01 mảnh ghép chuẩn UML 2.5 `alt` gồm 3 nhánh kịch bản (`REQUIRED` / `REQUIRES_NEW` / `Retrieve Audit Logs`).

```plantuml
@startuml
hide footbox
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11
skinparam ArrowColor #37474F
skinparam SequenceLifeLineBorderColor #37474F
skinparam ParticipantBorderColor #37474F
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358

participant ":AuditClient" as Client #FFF5B8
participant ":AuditLogSystem" as Sys #81D4FA
participant ":AdminDB" as DB #81D4FA
participant "notify : INotificationSystem" as Noti #B3E5FC

alt Scenario 1: Valid Business Change (Propagation.REQUIRED - same TX, see 2.4.3)
  note right of Client : Business update runs inside @Transactional\n(commit/rollback managed by 2.4.3)
  Client -> Sys : 1. recordImmutableLog(event) [via IAuditLogSystem]
  activate Client
  activate Sys
    Sys -> DB : 1.1. insertAuditLog(log) [INSERT only]
    activate DB
      DB --> Sys : AuditLog / exception
    deactivate DB
    Sys --> Client : AuditLog / exception (rolls back business TX if audit fails)
  deactivate Sys
  deactivate Client
else Scenario 2: Failed Auth / Authorization / Rejected Action (Propagation.REQUIRES_NEW - see 2.4.3)
  Client -> Sys : 2. recordImmutableLog(failedEvent) [via IAuditLogSystem, REQUIRES_NEW]
  activate Client
  activate Sys
    Sys -> DB : 2.1. insertAuditLog(log) [independent TX, INSERT only]
    activate DB
      DB --> Sys : AuditLog / exception
    deactivate DB

    opt Critical security event (e.g., brute-force lock / malware)
      Sys -> Noti : 2.2. broadcastNotification(admins, securityAlert)
      activate Noti
        Noti --> Sys : queued
      deactivate Noti
    end

    Sys --> Client : AuditLog (committed even if main request is denied)
  deactivate Sys
  deactivate Client
else Scenario 3: Retrieve Audit Logs (Admin Read-Only, NFR 2.4 & 2.5.3)
  Client -> Sys : 3. retrieveAuditLogs(filter) [via IAuditLogSystem]
  activate Client
  activate Sys
    Sys -> DB : 3.1. findAuditLogs(filter) [SELECT only]
    activate DB
      DB --> Sys : List<AuditLog>
    deactivate DB

    Sys -> Sys : 3.2. maskScoreForAdmin(logs)
    Sys --> Client : List<AuditLog> (score values masked for Admin)
  deactivate Sys
  deactivate Client
end
@enduml
```
