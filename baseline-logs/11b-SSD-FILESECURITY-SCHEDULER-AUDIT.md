# Baseline Log 11b: Thiết kế Hệ thống con — Mục 2.4 đến 2.6 (`FileSecurityAndStorageSystem`, `BackgroundJobSchedulerSystem`, `AuditLogSystem`)

- **Phạm vi:** 03 hệ thống con còn lại (10 thao tác giao diện + 02 luồng bảo trì/thực thi nền + 03 biểu đồ lớp nội bộ + 03 biểu đồ phụ thuộc = **18 sơ đồ PlantUML**).
- **Liên kết:** Thuộc bộ Thiết kế Hệ thống con [`11-SUBSYSTEM-DESIGN-TEMPLATE-AND-GUIDE.md`](./11-SUBSYSTEM-DESIGN-TEMPLATE-AND-GUIDE.md) (`v1.0`).

---

## 2.4. Hệ thống con `FileSecurityAndStorageSystem`

### 2.4.1. Tổng quan & Tích hợp các Cơ chế Thiết kế

Hệ thống con **`FileSecurityAndStorageSystem`** (thuộc gói `Business Services::FileSecurityAndStorageSystem`) hiện thực giao diện **`IFileSecurityAndStorageSystem`**, đóng gói khép kín toàn bộ quy trình kiểm tra định dạng/dung lượng, quét mã độc, lưu trữ tệp vật lý tại kho tệp học vụ độc lập (`FileStorage`) và quản lý siêu dữ liệu `AttachmentMetadata` qua `AttachmentDB`.

**Tích hợp các cơ chế thiết kế kiến trúc (`DM 2.4.1`, `DM 2.4.2`, `DE 2.4`, `DM 4.1`):**
- **Chuỗi bảo vệ khép kín không thể bỏ qua (`verifyFileExtensionAndSize → scanMalware → storeAttachment`):** Cả ba bước đều đóng gói nội bộ bên trong hệ thống con; không có đường gọi nào từ tầng `Application` (`TopicCatalogManager`, `StudentProfileManager`, `ReportTrackingManager`, `GradeAppealManager`) được phép ghi tệp thẳng vào `FileStorage` hay gọi trực tiếp `AttachmentDB`.
- **Cấu hình ngưỡng động & Chặn tệp thực thi (`FileValidationPolicy`):** Đọc giới hạn dung lượng theo từng `AttachmentType` từ `AdminDB` (`SystemConfig`: mặc định `CV ≤ 5 MB`; `PROGRESS_REPORT`, `GUIDANCE_DOC`, `APPEAL_EVIDENCE ≤ 50 MB`), kiểm tra định dạng/magic bytes thực và chặn 100% định dạng thực thi nguy hiểm (`.exe`, `.bat`, `.sh`, `.vbs`, `.cmd`, `.msi`).
- **Quét mã độc đồng bộ nguyên tắc `Fail-closed` (`ClamAvScanClient` → `ClamAVProcess`):** Luồng `HttpRequestThread` truyền dòng byte trực tiếp qua socket `clamd` (cơ sở định nghĩa cập nhật hằng ngày). Nếu phát hiện mã độc **hoặc** dịch vụ `clamd` gặp lỗi/timeout, hệ thống **từ chối tuyệt đối không lưu và không phát hành tệp**, ghi `AuditEvent` qua `IAuditLogSystem` trong giao dịch độc lập (`Propagation.REQUIRES_NEW`) và phát cảnh báo an ninh cho Quản trị viên qua `INotificationSystem`.
- **Tách siêu dữ liệu & Kho tệp vật lý + Phân quyền mức đối tượng (`retrieveAttachment`):** Tệp sạch được băm `SHA-256`, lưu vào `FileStorage` bằng mã định danh nội bộ `storageKey` (tuyệt đối không lộ đường dẫn tĩnh công khai) và lưu `AttachmentMetadata` qua `AttachmentDB` trong cùng giao dịch nghiệp vụ. Khi tải xuống, `AttachmentAuthorizationGuard` xác minh quyền truy cập ở mức đối tượng trước khi đọc tệp; nếu phát hiện tệp vật lý bị thiếu sau khôi phục Sự cố Loại 2, hệ thống tự cập nhật `storageStatus = UNAVAILABLE` (`REQUIRES_NEW`) và từ chối tải (`404`).
- **Đối soát sau khôi phục & Dọn tệp mồ côi (`AttachmentReconciliationService`):** Tác vụ bảo trì định kỳ/sau khôi phục kiểm tra khớp nối `AttachmentMetadata ↔ FileStorage` theo checksum `SHA-256` (đánh dấu `UNAVAILABLE` nếu sai lệch) và thu gom các tệp vật lý mồ côi phát sinh khi giao dịch nghiệp vụ `ROLLBACK`.

### 2.4.2. Hiện thực hóa giao diện & Luồng đối soát bảo trì

#### `IFileSecurityAndStorageSystem::uploadSecureAttachment(file : FileData, attachmentType : AttachmentType) : AttachmentMetadata`

**Hình 2.4.1: Biểu đồ tuần tự hiện thực hóa `IFileSecurityAndStorageSystem::uploadSecureAttachment`**

```plantuml
@startuml
title Hình 2.4.1: Biểu đồ tuần tự hiện thực hóa IFileSecurityAndStorageSystem::uploadSecureAttachment
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":FileClient\n(Application Managers)" as Client
participant ":FileSecurityAndStorageSystem" as Proxy
participant ":FileValidationPolicy" as Policy
participant ":AdminDB\n(Persistence)" as AdminDB
participant ":ClamAvScanClient" as ClamCli
actor ":ClamAV\n(clamd)" as ClamAV
participant ":LocalFileStorageAdapter" as Storage
actor ":FileStorage" as FS
participant ":AttachmentDB\n(Persistence)" as AttDB
participant ":IAuditLogSystem" as Audit
participant ":INotificationSystem" as Noti

Client -> Proxy : uploadSecureAttachment(file, attachmentType)
activate Proxy
  Proxy -> Policy : verifyFileExtensionAndSize(file, attachmentType)
  activate Policy
    Policy -> AdminDB : getConfigValue(maxSizeKey(attachmentType))
    activate AdminDB
      AdminDB --> Policy : maxBytes (CV<=5MB, khác<=50MB)
    deactivate AdminDB
    Policy -> Policy : checkBlockedExtensionsAndMagicBytes(file)
    alt vi phạm định dạng nguy hiểm (.exe/.bat/.sh/.vbs/.cmd/.msi) hoặc vượt dung lượng
      Policy --> Proxy : throw InvalidFileException
      deactivate Policy
      Proxy --> Client : throw InvalidFileException
    else tệp hợp lệ định dạng & dung lượng
      Policy --> Proxy : valid
      deactivate Policy

      Proxy -> ClamCli : scanMalware(file.contentStream)
      activate ClamCli
        ClamCli -> ClamAV : INSTREAM scan(contentStream)
        activate ClamAV
        alt kết quả INFECTED (phát hiện mã độc)
          ClamAV --> ClamCli : FOUND (signatureName)
          deactivate ClamAV
          ClamCli --> Proxy : ScanResult(INFECTED, signatureName)
          deactivate ClamCli
          Proxy -> Audit : recordImmutableLog(MALWARE_DETECTED) [REQUIRES_NEW]
          Proxy -> Noti : broadcastNotification(admins, malwareAlert) [REQUIRES_NEW]
          Proxy --> Client : throw MalwareDetectedException
        else dịch vụ clamd lỗi / timeout (Fail-closed)
          ClamAV --> ClamCli : IOException / timeout
          ClamCli --> Proxy : ScanResult(SCAN_ERROR)
          Proxy -> Audit : recordImmutableLog(SCANNER_UNAVAILABLE) [REQUIRES_NEW]
          Proxy -> Noti : broadcastNotification(admins, scannerAlert) [REQUIRES_NEW]
          Proxy --> Client : throw ScanServiceUnavailableException
        else kết quả CLEAN (tệp sạch)
          ClamAV --> ClamCli : OK (CLEAN)
          ClamCli --> Proxy : ScanResult(CLEAN)

          Proxy -> Storage : storeAttachment(file)
          activate Storage
            Storage -> Storage : generateStorageKey() & computeSha256(file)
            Storage -> FS : writeFile(storageKey, file.bytes)
            activate FS
              FS --> Storage : writtenOk
            deactivate FS
            Storage --> Proxy : StoredFileInfo(storageKey, checksum, size)
          deactivate Storage

          Proxy -> Proxy : buildMetadata(storageKey, checksum,\nscanStatus=CLEAN, storageStatus=AVAILABLE)
          Proxy -> AttDB : saveMetadata(metadata)
          activate AttDB
            AttDB --> Proxy : savedMetadata : AttachmentMetadata
          deactivate AttDB

          Proxy -> Audit : recordImmutableLog(FILE_UPLOADED) [REQUIRED]
          Proxy --> Client : savedMetadata
        end
    end
deactivate Proxy

note right of Proxy
  Trình tự bắt buộc 3 bước nội bộ:
  1. verifyFileExtensionAndSize -> 2. scanMalware (Fail-closed) -> 3. storeAttachment.
  Nếu TX nghiệp vụ cha ROLLBACK sau bước lưu tệp,
  AttachmentReconciliationService dọn tệp mồ côi định kỳ.
end note
@enduml
```

#### `IFileSecurityAndStorageSystem::retrieveAttachment(fileId : String) : FileData`

**Hình 2.4.2: Biểu đồ tuần tự hiện thực hóa `IFileSecurityAndStorageSystem::retrieveAttachment`**

```plantuml
@startuml
title Hình 2.4.2: Biểu đồ tuần tự hiện thực hóa IFileSecurityAndStorageSystem::retrieveAttachment
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":FileClient\n(Application Managers)" as Client
participant ":FileSecurityAndStorageSystem" as Proxy
participant ":AttachmentDB\n(Persistence)" as AttDB
participant ":AttachmentAuthorizationGuard" as Guard
participant ":LocalFileStorageAdapter" as Storage
actor ":FileStorage" as FS
participant ":IAuditLogSystem" as Audit

Client -> Proxy : retrieveAttachment(fileId)
activate Proxy
  Proxy -> AttDB : findById(fileId)
  activate AttDB
    AttDB --> Proxy : metadata : AttachmentMetadata
  deactivate AttDB

  alt không tìm thấy metadata
    Proxy --> Client : throw FileNotFoundException (404)
  else tìm thấy metadata
    Proxy -> Guard : verifyObjectAccess(currentSecurityContext, metadata)
    activate Guard
      alt không đủ quyền truy cập đối tượng sở hữu tệp
        Guard --> Proxy : throw AccessDeniedException
        deactivate Guard
        Proxy -> Audit : recordImmutableLog(FILE_ACCESS_DENIED) [REQUIRES_NEW]
        Proxy --> Client : throw AccessDeniedException (403)
      else được phép truy cập
        Guard --> Proxy : authorized
        deactivate Guard

        alt metadata.scanStatus != CLEAN hoặc metadata.storageStatus != AVAILABLE
          Proxy --> Client : throw FileUnavailableException (404)
        else trạng thái CLEAN và AVAILABLE
          Proxy -> Storage : readAttachment(metadata.storageKey)
          activate Storage
            Storage -> FS : readBytes(metadata.storageKey)
            activate FS
            alt tệp vật lý tồn tại trên FileStorage
              FS --> Storage : rawBytes
              deactivate FS
              Storage --> Proxy : fileData : FileData
              deactivate Storage
              Proxy --> Client : fileData
            else tệp vật lý bị thiếu (sau sự cố / khôi phục)
              FS --> Storage : FileNotFoundError
              Storage --> Proxy : throw PhysicalFileMissingException
              Proxy -> AttDB : markUnavailable(fileId) [REQUIRES_NEW]
              activate AttDB
                AttDB --> Proxy : updated
              deactivate AttDB
              Proxy -> Audit : recordImmutableLog(FILE_MISSING_AFTER_RESTORE) [REQUIRES_NEW]
              Proxy --> Client : throw FileUnavailableException (404)
            end
        end
      end
  end
deactivate Proxy
@enduml
```

#### Luồng bảo trì/đối soát: `AttachmentReconciliationService::reconcileChecksumsAndOrphans()`

**Hình 2.4.3: Biểu đồ tuần tự đối soát checksum sau khôi phục và dọn tệp mồ côi `AttachmentReconciliationService`**

```plantuml
@startuml
title Hình 2.4.3: Biểu đồ tuần tự đối soát checksum & dọn tệp mồ côi AttachmentReconciliationService
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":MaintenanceTrigger\n(Recovery / Cleanup)" as Maint
participant ":AttachmentReconciliationService" as Recon
participant ":AttachmentDB\n(Persistence)" as AttDB
participant ":LocalFileStorageAdapter" as Storage
actor ":FileStorage" as FS
participant ":IAuditLogSystem" as Audit

Maint -> Recon : reconcileChecksumsAndOrphans()
activate Recon
  Recon -> AttDB : findAvailableMetadataBatch()
  activate AttDB
    AttDB --> Recon : metadataList
  deactivate AttDB

  loop mỗi metadata trong metadataList
    Recon -> Storage : verifyExistsAndSha256(metadata.storageKey, metadata.checksum)
    activate Storage
      Storage -> FS : statAndReadHash(metadata.storageKey)
      activate FS
        FS --> Storage : actualChecksum / missing
      deactivate FS
      Storage --> Recon : matchResult : boolean
    deactivate Storage

    opt thiếu tệp hoặc sai lệch SHA-256
      Recon -> AttDB : markUnavailable(metadata.fileId)
      Recon -> Audit : recordImmutableLog(ATTACHMENT_INTEGRITY_MISMATCH)
    end
  end

  Recon -> Storage : listStorageKeysOlderThanGracePeriod()
  activate Storage
    Storage -> FS : listKeys()
    activate FS
      FS --> Storage : physicalKeys
    deactivate FS
    Storage --> Recon : physicalKeys
  deactivate Storage

  loop mỗi key không có AttachmentMetadata đã commit
    Recon -> Storage : deleteOrphanFile(key)
    activate Storage
      Storage -> FS : delete(key)
      activate FS
        FS --> Storage : deleted
      deactivate FS
      Storage --> Recon : ok
    deactivate Storage
  end

  Recon --> Maint : return
deactivate Recon
@enduml
```

### 2.4.3. Biểu đồ các phần tử nội bộ hệ thống con (`Subsystem Elements`)

**Hình 2.4.4: Biểu đồ lớp cấu trúc nội bộ hệ thống con `FileSecurityAndStorageSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.4.4: Biểu đồ lớp nội bộ hệ thống con FileSecurityAndStorageSystem
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "ExternalSystemInterfaces" {
  interface IFileSecurityAndStorageSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +uploadSecureAttachment(file : FileData, attachmentType : AttachmentType) : AttachmentMetadata
    +retrieveAttachment(fileId : String) : FileData
  }
  interface IAuditLogSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +recordImmutableLog(event : AuditEvent) : AuditLog
  }
  interface INotificationSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +broadcastNotification(recipients : List<Account>, notification : Notification) : void
  }
}

package "FileSecurityAndStorageSystem" <<subsystem>> {
  class FileSecurityAndStorageSystem <<subsystem proxy>> {
    +uploadSecureAttachment(file : FileData, attachmentType : AttachmentType) : AttachmentMetadata
    +retrieveAttachment(fileId : String) : FileData
  }

  class FileValidationPolicy {
    -blockedExtensions : Set<String>
    ~verifyFileExtensionAndSize(file : FileData, type : AttachmentType) : void
    -checkMagicBytes(file : FileData) : boolean
  }

  class ClamAvScanClient {
    -clamdHost : String
    -clamdPort : int
    -scanTimeoutMs : int
    ~scanMalware(stream : InputStream) : ScanResult
  }

  class LocalFileStorageAdapter {
    -baseStoragePath : String
    ~storeAttachment(file : FileData) : StoredFileInfo
    ~readAttachment(storageKey : String) : FileData
    ~verifyExistsAndSha256(storageKey : String, expectedHash : String) : boolean
    ~deleteOrphanFile(storageKey : String) : void
  }

  class AttachmentAuthorizationGuard {
    ~verifyObjectAccess(ctx : SecurityContext, metadata : AttachmentMetadata) : void
  }

  class AttachmentReconciliationService {
    ~reconcileChecksumsAndOrphans() : void
  }
}

package "Persistence" {
  class AttachmentDB {
    {field} (from Persistence)
    +saveMetadata(metadata : AttachmentMetadata) : AttachmentMetadata
    +findById(fileId : String) : AttachmentMetadata
    +markUnavailable(fileId : String) : void
  }
  class AdminDB {
    {field} (from Persistence)
    +getConfigValue(key : String) : String
  }
}

package "Domain::Attachment" {
  class AttachmentMetadata {
    {field} (from Domain::Attachment)
    -fileId : String
    -storageKey : String
    -size : long
    -contentType : String
    -checksum : String
    -scanStatus : String
    -storageStatus : String
    -uploadedAt : LocalDateTime
  }
}

package "Middleware::Security Framework" {
  class SecurityContext {
    {field} (from Security Framework)
  }
}

package "Middleware::File Storage & Malware Scanner Engine" {
  class ClamAvClientDriver {
    {field} (from File Storage & Malware Scanner)
  }
  class FileStorageDriver {
    {field} (from File Storage & Malware Scanner)
  }
}

FileSecurityAndStorageSystem ..|> IFileSecurityAndStorageSystem
FileSecurityAndStorageSystem --> FileValidationPolicy
FileSecurityAndStorageSystem --> ClamAvScanClient
FileSecurityAndStorageSystem --> LocalFileStorageAdapter
FileSecurityAndStorageSystem --> AttachmentAuthorizationGuard
FileSecurityAndStorageSystem --> AttachmentDB
FileSecurityAndStorageSystem ..> IAuditLogSystem : logs upload/malware/deny
FileSecurityAndStorageSystem ..> INotificationSystem : alerts Admin

FileValidationPolicy --> AdminDB : reads SystemConfig limits
ClamAvScanClient --> ClamAvClientDriver : clamd socket
LocalFileStorageAdapter --> FileStorageDriver : file I/O
AttachmentAuthorizationGuard --> SecurityContext
AttachmentReconciliationService --> AttachmentDB
AttachmentReconciliationService --> LocalFileStorageAdapter
AttachmentReconciliationService ..> IAuditLogSystem
AttachmentDB ..> AttachmentMetadata : persists
@enduml
```

### 2.4.4. Biểu đồ phụ thuộc hệ thống con (`Subsystem Dependencies`)

**Hình 2.4.5: Biểu đồ phụ thuộc hệ thống con `FileSecurityAndStorageSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.4.5: Biểu đồ phụ thuộc hệ thống con FileSecurityAndStorageSystem
skinparam packageStyle folder
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "FileSecurityAndStorageSystem\n(from Business Services)" <<subsystem>> as S_File
package "ExternalSystemInterfaces\n(from Business Services)" as P_Ext
package "Domain::Attachment\n(from Business Services)" as P_DomA
package "Domain::Admin\n(from Business Services)" as P_DomAdm
package "Persistence\n(from Business Services)" as P_Per
package "Security Framework\n(from Middleware)" as M_Sec
package "File Storage & Malware Scanner Engine\n(from Middleware)" as M_File

S_File ..> P_Ext : <<realizes>> IFileSecurityAndStorageSystem\n<<uses>> IAuditLogSystem, INotificationSystem
S_File ..> P_DomA : <<uses>> AttachmentMetadata
S_File ..> P_DomAdm : <<uses>> SystemConfig
S_File ..> P_Per : <<uses>> AttachmentDB, AdminDB
S_File ..> M_Sec : <<uses>> SecurityContext (object-level auth)
S_File ..> M_File : <<uses>> ClamAV (clamd), FileStorage
@enduml
```

---

## 2.5. Hệ thống con `BackgroundJobSchedulerSystem`

### 2.5.1. Tổng quan & Tích hợp các Cơ chế Thiết kế

Hệ thống con **`BackgroundJobSchedulerSystem`** (thuộc gói `Business Services::BackgroundJobSchedulerSystem`) hiện thực giao diện **`IBackgroundJobSchedulerSystem`**, quản lý vòng đời lập lịch, điều phối thực thi và phục hồi sau sự cố cho mọi tác vụ chạy ngầm định kỳ hoặc theo mốc thời gian của hệ thống NCKH.

**Tích hợp các cơ chế thiết kế kiến trúc (`DM 2.4.5`, `DM 2.4.3`, `DE 2.5`, `DM 4.1`):**
- **Lưu trữ bền vững chỉ giữ `targetId` (`ScheduledJob` đủ 08 thuộc tính):** Mọi thao tác đặt lịch lưu thực thể kỹ thuật `ScheduledJob (jobId, jobType, targetId, scheduledAt, status, retryCount, nextRetryAt, scheduleVersion)` vào MySQL trong cùng giao dịch nghiệp vụ. Hệ thống **không** chụp sẵn danh sách đối tượng lỗi thời; khi đến hạn, worker luôn truy vấn lại dữ liệu hiện hành.
- **Chống Race Condition bằng `scheduleVersion` & Khóa bi quan:** Khi chỉnh sửa hoặc hủy lịch (`schedulePhaseGateJobs`, `scheduleShiftJobs`, `cancelAppointmentReminder`, `scheduleReportDeadlineJob`), hệ thống tăng `scheduleVersion` và đánh dấu `CANCELLED` các bản ghi cũ. Khi thực thi, `ScheduledJobHandler` đọc lại thực thể đích và kiểm tra `scheduleVersion` trong cùng giao thức khóa bi quan / cập nhật có điều kiện (`WHERE id = ? AND schedule_version = ?`); nếu lệch phiên bản hoặc đã bị hủy thì bỏ qua (`SKIPPED`).
- **Phân tách luồng `TaskSchedulerThread` và `AsyncWorkerThread` & Không gọi ngược tầng `Application`:** `JobPollingScheduler` (`TaskSchedulerThread`) chỉ định kỳ quét các `ScheduledJob` đến hạn (độ trễ kích hoạt mục tiêu `≤ 01 phút`) và bàn giao cho `ScheduledJobHandler` (`AsyncWorkerThread`). `ScheduledJobHandler` thao tác trực tiếp qua `Persistence` (`ResearchTopicDB`, `InteractionDB`) và các giao diện hệ thống con (`INotificationSystem`, `IFacultyManagementSystem`, `IAuditLogSystem`) — **tuyệt đối không gọi ngược lên bất kỳ `*Manager` nào của tầng `Application`**.
- **Đồng hồ máy chủ & Chính sách lỗi (`REQUIRES_NEW`):** Việc xác định quá hạn nộp báo cáo (`-markOverdueReports(periodId)`) và hạn phúc khảo `07 ngày làm việc` luôn dựa trên đồng hồ máy chủ (`serverNow`), độc lập với thời điểm job chạy. Khi thực thi lỗi, giao dịch nghiệp vụ `ROLLBACK` hoàn toàn, còn thông tin thử lại (`retryCount`, `nextRetryAt`) được lưu bền vững trong giao dịch độc lập (`Propagation.REQUIRES_NEW`).
- **Phục hồi khởi động (`executeFallbackRecovery`):** Được `SpringBoot` triệu gọi khi ứng dụng khởi động lại sau khi tiến trình JVM cũ đã dừng hẳn để đặt lại các job đang `RUNNING` về `PENDING` và đưa 100% job đến hạn bị lỡ vào xử lý bù có kiểm soát idempotency.

### 2.5.2. Hiện thực hóa giao diện & Luồng thực thi nền

#### `IBackgroundJobSchedulerSystem::schedulePhaseGateJobs(period : ResearchPeriod) : void`

**Hình 2.5.1: Biểu đồ tuần tự hiện thực hóa `IBackgroundJobSchedulerSystem::schedulePhaseGateJobs`**

```plantuml
@startuml
title Hình 2.5.1: Biểu đồ tuần tự hiện thực hóa IBackgroundJobSchedulerSystem::schedulePhaseGateJobs
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":JobClient\n(ScheduleAndCouncilManager)" as Client
participant ":BackgroundJobSchedulerSystem" as Proxy
participant ":ScheduledJobRepository" as Repo
participant ":DBManager\n(Persistence)" as DB

Client -> Proxy : schedulePhaseGateJobs(period)
activate Proxy
  Proxy -> Repo : cancelActiveJobsByTargetAndType(period.periodId, PHASE_GATE)
  activate Repo
    Repo -> DB : updateStatusCancelledAndGetNextVersion(period.periodId)
    activate DB
      DB --> Repo : nextVersion : int
    deactivate DB
    Repo --> Proxy : nextVersion
  deactivate Repo

  Proxy -> Proxy : buildPhaseGateJobs(period.periodId, nextVersion)\n[PROPOSAL_OPEN/CLOSE, REG_OPEN/CLOSE,\nREPORT_OPEN/CLOSE, APPEAL_DEADLINE (+7 ngày làm việc)]

  Proxy -> Repo : saveAll(phaseGateJobs)
  activate Repo
    Repo -> DB : persistBatchInCurrentTx(phaseGateJobs)
    activate DB
      DB --> Repo : savedJobs
    deactivate DB
    Repo --> Proxy : savedJobs
  deactivate Repo

  Proxy --> Client : return
deactivate Proxy

note right of Proxy
  Lưu ScheduledJob bền vững trong cùng giao dịch lưu ResearchPeriod.
  Mục tiêu kích hoạt đóng/mở cổng trong vòng <= 01 phút khi chạm mốc.
end note
@enduml
```

#### `IBackgroundJobSchedulerSystem::scheduleShiftJobs(shift : RegistrationShift) : void`

**Hình 2.5.2: Biểu đồ tuần tự hiện thực hóa `IBackgroundJobSchedulerSystem::scheduleShiftJobs`**

```plantuml
@startuml
title Hình 2.5.2: Biểu đồ tuần tự hiện thực hóa IBackgroundJobSchedulerSystem::scheduleShiftJobs
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":JobClient\n(RegistrationShiftManager)" as Client
participant ":BackgroundJobSchedulerSystem" as Proxy
participant ":ScheduledJobRepository" as Repo
participant ":DBManager\n(Persistence)" as DB

Client -> Proxy : scheduleShiftJobs(shift)
activate Proxy
  Proxy -> Repo : cancelActiveJobsByTargetAndType(shift.shiftId, SHIFT_OPEN_CLOSE)
  activate Repo
    Repo -> DB : updateStatusCancelledAndGetNextVersion(shift.shiftId)
    activate DB
      DB --> Repo : nextVersion : int
    deactivate DB
    Repo --> Proxy : nextVersion
  deactivate Repo

  alt shift.status == CANCELLED
    note right of Proxy
      Khi ca đăng ký bị hủy: chỉ vô hiệu hóa toàn bộ
      job mở/đóng ca cũ, KHÔNG tạo job mới.
    end note
    Proxy --> Client : return
  else shift đang hoạt động (SCHEDULED / OPEN)
    Proxy -> Proxy : buildShiftJobs(shift.shiftId, shift.startTime,\nshift.endTime, nextVersion)\n[SHIFT_OPEN, SHIFT_CLOSE]
    Proxy -> Repo : saveAll(shiftJobs)
    activate Repo
      Repo -> DB : persistBatchInCurrentTx(shiftJobs)
      activate DB
        DB --> Repo : savedJobs
      deactivate DB
      Repo --> Proxy : savedJobs
    deactivate Repo
    Proxy --> Client : return
  end
deactivate Proxy
@enduml
```

#### `IBackgroundJobSchedulerSystem::scheduleAppointmentReminder(appointment : Appointment) : void`

**Hình 2.5.3: Biểu đồ tuần tự hiện thực hóa `IBackgroundJobSchedulerSystem::scheduleAppointmentReminder`**

```plantuml
@startuml
title Hình 2.5.3: Biểu đồ tuần tự hiện thực hóa IBackgroundJobSchedulerSystem::scheduleAppointmentReminder
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":JobClient\n(AppointmentCoordinator)" as Client
participant ":BackgroundJobSchedulerSystem" as Proxy
participant ":ScheduledJobRepository" as Repo
participant ":DBManager\n(Persistence)" as DB

Client -> Proxy : scheduleAppointmentReminder(appointment)
activate Proxy
  Proxy -> Repo : cancelActiveJobsByTargetAndType(appointment.appointmentId, APPOINTMENT_REMINDER)
  activate Repo
    Repo -> DB : updateStatusCancelledAndGetNextVersion(appointment.appointmentId)
    activate DB
      DB --> Repo : nextVersion : int
    deactivate DB
    Repo --> Proxy : nextVersion
  deactivate Repo

  Proxy -> Proxy : reminderTime = appointment.scheduledAt.minusMinutes(30)
  alt reminderTime > serverNow
    Proxy -> Proxy : createJob(APPOINTMENT_REMINDER, appointment.appointmentId,\nreminderTime, status=PENDING, version=nextVersion)
    Proxy -> Repo : save(reminderJob)
    activate Repo
      Repo -> DB : persistInCurrentTx(reminderJob)
      activate DB
        DB --> Repo : savedJob
      deactivate DB
      Repo --> Proxy : savedJob
    deactivate Repo
  else cuộc hẹn diễn ra trong vòng < 30 phút
    Proxy -> Proxy : createJob(APPOINTMENT_REMINDER, appointment.appointmentId,\nserverNow, status=PENDING, version=nextVersion)
    Proxy -> Repo : save(immediateReminderJob)
  end

  Proxy --> Client : return
deactivate Proxy
@enduml
```

#### `IBackgroundJobSchedulerSystem::cancelAppointmentReminder(appointment : Appointment) : void`

**Hình 2.5.4: Biểu đồ tuần tự hiện thực hóa `IBackgroundJobSchedulerSystem::cancelAppointmentReminder`**

```plantuml
@startuml
title Hình 2.5.4: Biểu đồ tuần tự hiện thực hóa IBackgroundJobSchedulerSystem::cancelAppointmentReminder
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":JobClient\n(AppointmentCoordinator)" as Client
participant ":BackgroundJobSchedulerSystem" as Proxy
participant ":ScheduledJobRepository" as Repo
participant ":DBManager\n(Persistence)" as DB

Client -> Proxy : cancelAppointmentReminder(appointment)
activate Proxy
  Proxy -> Repo : cancelActiveJobsByTargetAndType(appointment.appointmentId, APPOINTMENT_REMINDER)
  activate Repo
    Repo -> DB : markCancelledAndIncrementVersion(appointment.appointmentId)
    activate DB
      DB --> Repo : cancelledCount
    deactivate DB
    Repo --> Proxy : cancelledCount
  deactivate Repo

  Proxy --> Client : return
deactivate Proxy

note right of Proxy
  Chạy trong cùng giao dịch hủy/từ chối/đổi lịch hẹn.
  Tăng scheduleVersion để bảo đảm worker đang xử lý song song
  sẽ phát hiện phiên bản cũ và bỏ qua (SKIPPED).
end note
@enduml
```

#### `IBackgroundJobSchedulerSystem::scheduleReportDeadlineJob(period : ResearchPeriod) : void`

**Hình 2.5.5: Biểu đồ tuần tự hiện thực hóa `IBackgroundJobSchedulerSystem::scheduleReportDeadlineJob`**

```plantuml
@startuml
title Hình 2.5.5: Biểu đồ tuần tự hiện thực hóa IBackgroundJobSchedulerSystem::scheduleReportDeadlineJob
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":JobClient\n(ScheduleAndCouncilManager)" as Client
participant ":BackgroundJobSchedulerSystem" as Proxy
participant ":ScheduledJobRepository" as Repo
participant ":DBManager\n(Persistence)" as DB

Client -> Proxy : scheduleReportDeadlineJob(period)
activate Proxy
  Proxy -> Repo : cancelActiveJobsByTargetAndType(period.periodId, REPORT_DEADLINE)
  activate Repo
    Repo -> DB : updateStatusCancelledAndGetNextVersion(period.periodId)
    activate DB
      DB --> Repo : nextVersion : int
    deactivate DB
    Repo --> Proxy : nextVersion
  deactivate Repo

  Proxy -> Proxy : createJob(REPORT_DEADLINE, period.periodId,\nperiod.reportSubmissionEnd, status=PENDING, version=nextVersion)

  Proxy -> Repo : save(deadlineJob)
  activate Repo
    Repo -> DB : persistInCurrentTx(deadlineJob)
    activate DB
      DB --> Repo : savedJob
    deactivate DB
    Repo --> Proxy : savedJob
  deactivate Repo

  Proxy --> Client : return
deactivate Proxy

note right of Proxy
  Chỉ lưu periodId. Khi đến hạn, ScheduledJobHandler gọi
  thao tác nội bộ -markOverdueReports(periodId) để đối chiếu
  dữ liệu hiện hành và đồng hồ máy chủ.
end note
@enduml
```

#### `IBackgroundJobSchedulerSystem::executeFallbackRecovery() : void`

**Hình 2.5.6: Biểu đồ tuần tự hiện thực hóa `IBackgroundJobSchedulerSystem::executeFallbackRecovery`**

```plantuml
@startuml
title Hình 2.5.6: Biểu đồ tuần tự hiện thực hóa IBackgroundJobSchedulerSystem::executeFallbackRecovery
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":SpringBoot\n(Startup Lifecycle)" as Boot
participant ":BackgroundJobSchedulerSystem" as Proxy
participant ":ScheduledJobRepository" as Repo
participant ":JobPollingScheduler" as Poller
participant ":IAuditLogSystem" as Audit

Boot -> Proxy : executeFallbackRecovery()
activate Proxy
  Proxy -> Repo : resetInterruptedRunningJobsToPending(serverNow)
  activate Repo
    note right of Repo
      Chỉ chạy khi khởi động lại sau khi tiến trình JVM cũ đã dừng hẳn:
      1. Reset mọi job đang RUNNING về PENDING.
      2. Tìm tất cả job PENDING có scheduledAt <= serverNow (bị lỡ).
    end note
    Repo --> Proxy : resetCount : int
  deactivate Repo

  Proxy -> Repo : countOverduePendingJobs(serverNow)
  activate Repo
    Repo --> Proxy : overdueCount : int
  deactivate Repo

  opt resetCount > 0 hoặc overdueCount > 0
    Proxy -> Audit : recordImmutableLog(SYSTEM_JOB_FALLBACK_RECOVERY)
    Proxy -> Poller : triggerImmediatePoll()
  end

  Proxy --> Boot : return
deactivate Proxy
@enduml
```

#### Luồng thực thi nền: `JobPollingScheduler → ScheduledJobHandler::execute(job)` (`TaskSchedulerThread → AsyncWorkerThread`)

**Hình 2.5.7: Biểu đồ tuần tự luồng thực thi nền `JobPollingScheduler` & `ScheduledJobHandler`**

```plantuml
@startuml
title Hình 2.5.7: Biểu đồ tuần tự thực thi nền JobPollingScheduler -> ScheduledJobHandler
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":TaskScheduler\n(TaskSchedulerThread)" as TS
participant ":JobPollingScheduler" as Poller
participant ":ScheduledJobRepository" as Repo
participant ":ScheduledJobHandler\n(AsyncWorkerThread)" as Handler
participant ":ResearchTopicDB\n(Persistence)" as TopicDB
participant ":InteractionDB\n(Persistence)" as InterDB
participant ":IFacultyManagementSystem" as FacSys
participant ":INotificationSystem" as NotiSys
participant ":IAuditLogSystem" as AuditSys

TS -> Poller : pollDueJobs()
activate Poller
  Poller -> Repo : findDuePendingJobs(serverNow, batchSize)
  activate Repo
    Repo --> Poller : dueJobs : List<ScheduledJob>
  deactivate Repo

  loop mỗi job trong dueJobs
    Poller -> Handler : executeAsync(job.jobId)
    activate Handler
      Handler -> Repo : claimAtomically(job.jobId, job.scheduleVersion)
      activate Repo
        Repo --> Handler : claimedJob (status=RUNNING) hoặc empty
      deactivate Repo

      opt nhận việc thành công
        Handler -> Handler : verifyTargetStateAndVersionUnderLock(claimedJob)
        alt target đã hủy hoặc lệch scheduleVersion
          Handler -> Repo : markSkipped(claimedJob.jobId)
        else hợp lệ (thực thi trong @Transactional nghiệp vụ)
          alt jobType == PHASE_GATE
            Handler -> TopicDB : updatePeriodGateStateForUpdate(targetId, serverNow)
          else jobType == SHIFT_OPEN / SHIFT_CLOSE
            Handler -> TopicDB : updateShiftStatusForUpdate(targetId, serverNow)
            opt jobType == SHIFT_CLOSE và chốt ca hợp lệ
              Handler -> TopicDB : findApprovedTopicsByShift(targetId)
              Handler -> FacSys : exportApprovedTopicsAndGroups(shift, topics)
            end
          else jobType == APPOINTMENT_REMINDER
            Handler -> InterDB : findConfirmedAppointment(targetId)
            Handler -> NotiSys : broadcastNotification(participants, reminderNoti)
          else jobType == REPORT_DEADLINE
            Handler -> Handler : markOverdueReports(claimedJob.targetId)
            Handler -> TopicDB : markUnsubmittedReportsOverdue(periodId, serverNow)
            Handler -> NotiSys : broadcastNotification(overdueGroups, overdueNoti)
          end

          alt thực thi thành công
            Handler -> AuditSys : recordImmutableLog(SYSTEM_JOB_EXECUTED)
            Handler -> Repo : markDone(claimedJob.jobId)
          else phát sinh ngoại lệ kỹ thuật / deadlock
            Handler -> Handler : rollbackBusinessTransaction()
            Handler -> Repo : recordRetryInNewTx(jobId, retryCount + 1, nextRetryAt) [REQUIRES_NEW]
          end
        end
      end
    deactivate Handler
  end
deactivate Poller

note right of Handler
  ScheduledJobHandler thuộc Business Services:
  KHÔNG bao giờ gọi ngược lên Application Managers.
  Mọi lời gọi mạng ra ngoài đều đã tách qua Outbox / FacultySyncTask.
end note
@enduml
```

### 2.5.3. Biểu đồ các phần tử nội bộ hệ thống con (`Subsystem Elements`)

**Hình 2.5.8: Biểu đồ lớp cấu trúc nội bộ hệ thống con `BackgroundJobSchedulerSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.5.8: Biểu đồ lớp nội bộ hệ thống con BackgroundJobSchedulerSystem
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "ExternalSystemInterfaces" {
  interface IBackgroundJobSchedulerSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +schedulePhaseGateJobs(period : ResearchPeriod) : void
    +scheduleShiftJobs(shift : RegistrationShift) : void
    +scheduleAppointmentReminder(appointment : Appointment) : void
    +cancelAppointmentReminder(appointment : Appointment) : void
    +scheduleReportDeadlineJob(period : ResearchPeriod) : void
    +executeFallbackRecovery() : void
  }
  interface INotificationSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
  }
  interface IFacultyManagementSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
  }
  interface IAuditLogSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
  }
}

package "BackgroundJobSchedulerSystem" <<subsystem>> {
  class BackgroundJobSchedulerSystem <<subsystem proxy>> {
    +schedulePhaseGateJobs(period : ResearchPeriod) : void
    +scheduleShiftJobs(shift : RegistrationShift) : void
    +scheduleAppointmentReminder(appointment : Appointment) : void
    +cancelAppointmentReminder(appointment : Appointment) : void
    +scheduleReportDeadlineJob(period : ResearchPeriod) : void
    +executeFallbackRecovery() : void
  }

  class ScheduledJob {
    -jobId : String
    -jobType : String
    -targetId : String
    -scheduledAt : LocalDateTime
    -status : String
    -retryCount : int
    -nextRetryAt : LocalDateTime
    -scheduleVersion : int
  }

  class ScheduledJobRepository {
    ~save(job : ScheduledJob) : ScheduledJob
    ~saveAll(jobs : List<ScheduledJob>) : List<ScheduledJob>
    ~cancelActiveJobsByTargetAndType(targetId : String, jobType : String) : int
    ~findDuePendingJobs(now : LocalDateTime, limit : int) : List<ScheduledJob>
    ~claimAtomically(jobId : String, expectedVersion : int) : ScheduledJob
    ~markDone(jobId : String) : void
    ~markSkipped(jobId : String) : void
    ~recordRetryInNewTx(jobId : String, retryCount : int, nextRetryAt : LocalDateTime) : void
    ~resetInterruptedRunningJobsToPending(now : LocalDateTime) : int
  }

  class JobPollingScheduler {
    ~pollDueJobs() : void
    ~triggerImmediatePoll() : void
  }

  class ScheduledJobHandler {
    ~executeAsync(jobId : String) : void
    -verifyTargetStateAndVersionUnderLock(job : ScheduledJob) : boolean
    -markOverdueReports(periodId : String) : void
  }
}

package "Persistence" {
  class DBManager {
    {field} (from Persistence)
  }
  class ResearchTopicDB {
    {field} (from Persistence)
  }
  class InteractionDB {
    {field} (from Persistence)
  }
}

package "Middleware::Scheduler & Async Execution Engine" {
  class TaskScheduler {
    {field} (from Scheduler & Async Engine)
  }
}

BackgroundJobSchedulerSystem ..|> IBackgroundJobSchedulerSystem
BackgroundJobSchedulerSystem --> ScheduledJobRepository
BackgroundJobSchedulerSystem --> JobPollingScheduler
BackgroundJobSchedulerSystem ..> IAuditLogSystem

ScheduledJobRepository --> DBManager
ScheduledJobRepository ..> ScheduledJob : manages
TaskScheduler ..> JobPollingScheduler : schedules
JobPollingScheduler --> ScheduledJobRepository
JobPollingScheduler --> ScheduledJobHandler : dispatches async

ScheduledJobHandler --> ScheduledJobRepository
ScheduledJobHandler --> ResearchTopicDB
ScheduledJobHandler --> InteractionDB
ScheduledJobHandler ..> INotificationSystem : sends reminders/alerts
ScheduledJobHandler ..> IFacultyManagementSystem : triggers shift sync
ScheduledJobHandler ..> IAuditLogSystem : logs job outcome
@enduml
```

### 2.5.4. Biểu đồ phụ thuộc hệ thống con (`Subsystem Dependencies`)

**Hình 2.5.9: Biểu đồ phụ thuộc hệ thống con `BackgroundJobSchedulerSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.5.9: Biểu đồ phụ thuộc hệ thống con BackgroundJobSchedulerSystem
skinparam packageStyle folder
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "BackgroundJobSchedulerSystem\n(from Business Services)" <<subsystem>> as S_Job
package "ExternalSystemInterfaces\n(from Business Services)" as P_Ext
package "Domain::ResearchTopic\n(from Business Services)" as P_DomR
package "Domain::Interaction\n(from Business Services)" as P_DomI
package "Persistence\n(from Business Services)" as P_Per
package "Scheduler & Async Execution Engine\n(from Middleware)" as M_Async

S_Job ..> P_Ext : <<realizes>> IBackgroundJobSchedulerSystem\n<<uses>> INotificationSystem, IFacultyManagementSystem, IAuditLogSystem
S_Job ..> P_DomR : <<uses>> ResearchPeriod, RegistrationShift,\nResearchTopic, ProgressReport
S_Job ..> P_DomI : <<uses>> Appointment
S_Job ..> P_Per : <<uses>> DBManager, ResearchTopicDB, InteractionDB
S_Job ..> M_Async : <<uses>> TaskSchedulerThread, AsyncWorkerThread
@enduml
```

---

## 2.6. Hệ thống con `AuditLogSystem`

### 2.6.1. Tổng quan & Tích hợp các Cơ chế Thiết kế

Hệ thống con **`AuditLogSystem`** (thuộc gói `Business Services::AuditLogSystem`) hiện thực giao diện **`IAuditLogSystem`**, cung cấp cơ chế ghi vết bất biến (`Append-only`) và tra cứu kiểm soát nhật ký an ninh cho toàn bộ sự kiện nghiệp vụ và bảo mật trọng yếu của hệ thống NCKH với thời gian lưu trữ tối thiểu `24 tháng`.

**Tích hợp các cơ chế thiết kế kiến trúc (`DM 2.4.7`, `DM 2.4.1`, `DE 2.6`, `DM 4.1`):**
- **Bất biến ở cả tầng Ứng dụng và tầng CSDL (`Append-only`):** Giao diện `IAuditLogSystem` chỉ định nghĩa thao tác ghi mới (`recordImmutableLog`) và tra cứu chỉ đọc (`retrieveAuditLogs`), tuyệt đối không cung cấp thao tác cập nhật hay xóa. Ở tầng CSDL, tài khoản ứng dụng chỉ được cấp quyền `INSERT` và `SELECT` (DB grants) trên bảng `AuditLog`.
- **Làm sạch dữ liệu nhạy cảm trước khi ghi (`AuditEventSanitizer`):** Đảm bảo mọi trường `oldValue`/`newValue` tuyệt đối không chứa mật khẩu, `passwordHash`, hay `opaqueSessionToken`; đồng thời xác thực đầy đủ các trường chuẩn của `AuditEvent` (`actorType ∈ {USER, SYSTEM, UNAUTHENTICATED}`, `actorId`, `username`, `activeRole`, `action`, `targetType`, `targetId`, `oldValue`, `newValue`, `outcome`, `ipAddress`, `timestamp`).
- **Hai ngữ cảnh giao dịch `Propagation.REQUIRED` vs `Propagation.REQUIRES_NEW`:**
  - *Kịch bản 1 (Thay đổi nghiệp vụ thành công):* Ghi `AuditLog` tham gia cùng giao dịch nghiệp vụ (`REQUIRED`) để không tồn tại thay đổi dữ liệu thiếu dấu vết; nếu ghi nhật ký thất bại thì toàn bộ giao dịch `ROLLBACK`.
  - *Kịch bản 2 (Đăng nhập thất bại, khóa brute-force, từ chối quyền 403, phát hiện mã độc):* Thực thi xuyên qua ranh giới Spring proxy (bean tách biệt hoặc `TransactionTemplate`, tránh lỗi self-invocation) với `Propagation.REQUIRES_NEW` để dấu vết vi phạm được `COMMIT` độc lập kể cả khi giao dịch chính `ROLLBACK`.
- **Cảnh báo an ninh thời gian thực (`SecurityAlertEvaluator`):** Khi phát hiện sự kiện an ninh nghiêm trọng (khóa tài khoản do 5 lần đăng nhập sai trong 5 phút, brute-force IP, vượt quyền trọng yếu, phát hiện mã độc), `AuditLogSystem` gọi `INotificationSystem.broadcastNotification` tới Quản trị viên trong vòng `≤ 01 phút` (lưu `OutboxEvent` trong giao dịch độc lập để không bị rollback cùng giao dịch bị từ chối).
- **Tra cứu chỉ đọc & Che điểm số phía máy chủ (`retrieveAuditLogs` & `-maskScoreForAdmin`):** Kiểm soát quyền `@PreAuthorize("hasRole('ADMIN')")` qua `Security Framework`. Trước khi trả kết quả, `ScoreMaskingFilter` sao chép dữ liệu ra bản sao tách khỏi Hibernate Persistence Context (detached copy / DTO) rồi thực thi thao tác nội bộ `-maskScoreForAdmin(logs)` nhằm che mọi giá trị điểm số nhạy cảm (giữ nguyên điểm gốc trong bảng `AuditLog` và đảm bảo Hibernate tuyệt đối không phát sinh câu lệnh `UPDATE`).

### 2.6.2. Hiện thực hóa giao diện (`Interface Realizations`)

#### `IAuditLogSystem::recordImmutableLog(event : AuditEvent) : AuditLog`

**Hình 2.6.1: Biểu đồ tuần tự hiện thực hóa `IAuditLogSystem::recordImmutableLog`**

```plantuml
@startuml
title Hình 2.6.1: Biểu đồ tuần tự hiện thực hóa IAuditLogSystem::recordImmutableLog
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":AuditClient\n(Managers / Subsystems)" as Client
participant ":AuditLogSystem" as Proxy
participant ":AuditEventSanitizer" as Sanitizer
participant ":AdminDB\n(Persistence)" as AdminDB
participant ":SecurityAlertEvaluator" as AlertEval
participant ":INotificationSystem" as Noti

Client -> Proxy : recordImmutableLog(event)
activate Proxy
  Proxy -> Sanitizer : sanitizeAndValidate(event)
  activate Sanitizer
    note right of Sanitizer
      Kiểm tra actorType (USER / SYSTEM / UNAUTHENTICATED),
      loại bỏ tuyệt đối password, passwordHash, opaqueToken
      khỏi oldValue/newValue.
    end note
    Sanitizer --> Proxy : cleanAuditLog : AuditLog
  deactivate Sanitizer

  alt Kịch bản 1: Sự kiện thay đổi nghiệp vụ (Propagation.REQUIRED)
    Proxy -> AdminDB : insertAuditLog(cleanAuditLog)
    activate AdminDB
      note right of AdminDB
        DB grants: chỉ INSERT & SELECT (Append-only).
        Cùng giao dịch với nghiệp vụ; nếu lỗi -> ROLLBACK cả hai.
      end note
      AdminDB --> Proxy : savedLog : AuditLog
    deactivate AdminDB
  else Kịch bản 2: Sự kiện từ chối / lỗi xác thực / mã độc (Propagation.REQUIRES_NEW)
    Proxy -> AdminDB : insertAuditLogInNewTx(cleanAuditLog)
    activate AdminDB
      AdminDB --> Proxy : savedLog : AuditLog
    deactivate AdminDB
  end

  Proxy -> AlertEval : isCriticalSecurityEvent(event)
  activate AlertEval
    AlertEval --> Proxy : isCritical : boolean
  deactivate AlertEval

  opt isCritical == true (ví dụ 5 lần sai đăng nhập, brute-force, mã độc, vượt quyền)
    Proxy -> Noti : broadcastNotification(admins, securityAlert)
    note right of Noti
      Lưu OutboxEvent trong giao dịch độc lập (REQUIRES_NEW)
      khi Kịch bản 2 xảy ra -> cảnh báo Admin <= 01 phút.
    end note
  end

  Proxy --> Client : savedLog
deactivate Proxy
@enduml
```

#### `IAuditLogSystem::retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>`

**Hình 2.6.2: Biểu đồ tuần tự hiện thực hóa `IAuditLogSystem::retrieveAuditLogs`**

```plantuml
@startuml
title Hình 2.6.2: Biểu đồ tuần tự hiện thực hóa IAuditLogSystem::retrieveAuditLogs
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":AuditClient\n(UserAccountManager / Admin)" as Client
participant ":AuditLogSystem" as Proxy
participant ":SecurityContext\n(Security Framework)" as SecCtx
participant ":AdminDB\n(Persistence)" as AdminDB
participant ":ScoreMaskingFilter" as Masker

Client -> Proxy : retrieveAuditLogs(filter)
activate Proxy
  Proxy -> SecCtx : verifyHasRole("ADMIN")
  activate SecCtx
    alt không phải vai trò ADMIN
      SecCtx --> Proxy : throw AccessDeniedException
      deactivate SecCtx
      Proxy --> Client : throw AccessDeniedException (403)
    else đúng vai trò ADMIN
      SecCtx --> Proxy : authorized
      deactivate SecCtx

      Proxy -> AdminDB : findAuditLogs(filter)
      activate AdminDB
        note right of AdminDB
          Truy vấn chỉ đọc (SELECT, @Transactional(readOnly=true)).
          Hỗ trợ lọc theo thời gian, tác nhân, hành động, đối tượng, kết quả.
        end note
        AdminDB --> Proxy : rawLogs : List<AuditLog>
      deactivate AdminDB

      Proxy -> Masker : maskScoreForAdmin(rawLogs)
      activate Masker
        note right of Masker
          Tạo bản sao tách khỏi Hibernate Persistence Context (detached copy)
          và che mọi giá trị điểm số nhạy cảm bằng "***MASKED***".
          Bảo toàn 100% giá trị điểm gốc trong CSDL (không sinh SQL UPDATE).
        end note
        Masker --> Proxy : maskedLogs : List<AuditLog>
      deactivate Masker

      Proxy --> Client : maskedLogs
    end
deactivate Proxy
@enduml
```

### 2.6.3. Biểu đồ các phần tử nội bộ hệ thống con (`Subsystem Elements`)

**Hình 2.6.3: Biểu đồ lớp cấu trúc nội bộ hệ thống con `AuditLogSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.6.3: Biểu đồ lớp nội bộ hệ thống con AuditLogSystem
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "ExternalSystemInterfaces" {
  interface IAuditLogSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +recordImmutableLog(event : AuditEvent) : AuditLog
    +retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>
  }
  interface INotificationSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +broadcastNotification(recipients : List<Account>, notification : Notification) : void
  }
  class AuditEvent {
    {field} (from ExternalSystemInterfaces)
    -actorType : String
    -actorId : String
    -username : String
    -activeRole : String
    -action : String
    -targetType : String
    -targetId : String
    -oldValue : String
    -newValue : String
    -outcome : String
    -ipAddress : String
    -timestamp : LocalDateTime
  }
  class AuditLogFilter {
    {field} (from ExternalSystemInterfaces)
    -fromDate : LocalDateTime
    -toDate : LocalDateTime
    -actorId : String
    -action : String
    -targetType : String
    -outcome : String
  }
}

package "AuditLogSystem" <<subsystem>> {
  class AuditLogSystem <<subsystem proxy>> {
    +recordImmutableLog(event : AuditEvent) : AuditLog
    +retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>
  }

  class AuditEventSanitizer {
    -forbiddenKeys : Set<String>
    ~sanitizeAndValidate(event : AuditEvent) : AuditLog
    -stripSensitiveFields(jsonPayload : String) : String
  }

  class SecurityAlertEvaluator {
    -criticalActions : Set<String>
    ~isCriticalSecurityEvent(event : AuditEvent) : boolean
  }

  class ScoreMaskingFilter {
    -sensitiveScoreFields : Set<String>
    ~maskScoreForAdmin(logs : List<AuditLog>) : List<AuditLog>
    -copyDetachedAndMask(log : AuditLog) : AuditLog
  }
}

package "Persistence" {
  class AdminDB {
    {field} (from Persistence)
    +insertAuditLog(log : AuditLog) : AuditLog
    +findAuditLogs(filter : AuditLogFilter) : List<AuditLog>
  }
}

package "Domain::Admin" {
  class AuditLog {
    {field} (from Domain::Admin)
    -logId : String
    -actorType : String
    -actorId : String
    -username : String
    -activeRole : String
    -action : String
    -targetType : String
    -targetId : String
    -oldValue : String
    -newValue : String
    -outcome : String
    -ipAddress : String
    -timestamp : LocalDateTime
  }
}

package "Middleware::Security Framework" {
  class SecurityContext {
    {field} (from Security Framework)
  }
}

AuditLogSystem ..|> IAuditLogSystem
AuditLogSystem --> AuditEventSanitizer
AuditLogSystem --> SecurityAlertEvaluator
AuditLogSystem --> ScoreMaskingFilter
AuditLogSystem --> AdminDB
AuditLogSystem --> SecurityContext : @PreAuthorize ADMIN
AuditLogSystem ..> INotificationSystem : alerts Admin <= 1 min

AuditEventSanitizer ..> AuditEvent
AuditEventSanitizer ..> AuditLog : creates
ScoreMaskingFilter ..> AuditLog : detached copy
AdminDB ..> AuditLog : INSERT / SELECT only
AdminDB ..> AuditLogFilter
@enduml
```

### 2.6.4. Biểu đồ phụ thuộc hệ thống con (`Subsystem Dependencies`)

**Hình 2.6.4: Biểu đồ phụ thuộc hệ thống con `AuditLogSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.6.4: Biểu đồ phụ thuộc hệ thống con AuditLogSystem
skinparam packageStyle folder
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "AuditLogSystem\n(from Business Services)" <<subsystem>> as S_Aud
package "ExternalSystemInterfaces\n(from Business Services)" as P_Ext
package "Domain::Admin\n(from Business Services)" as P_Dom
package "Persistence\n(from Business Services)" as P_Per
package "Security Framework\n(from Middleware)" as M_Sec

S_Aud ..> P_Ext : <<realizes>> IAuditLogSystem\n<<uses>> INotificationSystem, AuditEvent, AuditLogFilter
S_Aud ..> P_Dom : <<uses>> AuditLog
S_Aud ..> P_Per : <<uses>> AdminDB (INSERT/SELECT grants)
S_Aud ..> M_Sec : <<uses>> @PreAuthorize("hasRole('ADMIN')")
@enduml
```
