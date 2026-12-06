# Baseline Log 11a: Thiết kế Hệ thống con — Mục 2.1 đến 2.3 (`UniversityDBSystem`, `FacultyManagementSystem`, `NotificationSystem`)

- **Phạm vi:** 03 hệ thống con đầu tiên (07 thao tác giao diện + 04 luồng nền/phục hồi + 03 biểu đồ lớp nội bộ + 03 biểu đồ phụ thuộc = **17 sơ đồ PlantUML**).
- **Liên kết:** Thuộc bộ Thiết kế Hệ thống con [`11-SUBSYSTEM-DESIGN-TEMPLATE-AND-GUIDE.md`](./11-SUBSYSTEM-DESIGN-TEMPLATE-AND-GUIDE.md) (`v1.0`).

---

## 2.1. Hệ thống con `UniversityDBSystem`

### 2.1.1. Tổng quan & Tích hợp các Cơ chế Thiết kế

Hệ thống con **`UniversityDBSystem`** (thuộc gói `Business Services::UniversityDBSystem`) hiện thực giao diện **`IUniversityDBSystem`** (`Business Services::ExternalSystemInterfaces`), đóng gói toàn bộ giao tiếp tích hợp **chỉ đọc (Read-only)** qua giao thức REST/HTTPS với Hệ thống Quản lý Đào tạo của Nhà trường (`UniversityAPI`).

**Tích hợp các cơ chế thiết kế kiến trúc (`DM 2.4.6`, `DM 4.1`):**
- **Cơ chế Giao tiếp Hệ thống ngoài (`Subsystem Proxy` & `Adapter`):** Lớp `<<subsystem proxy>> UniversityDBSystem` tách biệt hoàn toàn `StudentProfileManager` khỏi URL đầu cuối, mã xác thực API, cấu trúc JSON phía Nhà trường và thư viện `Spring RestClient`.
- **An toàn kết nối & Chống treo luồng (`HttpRequestThread`):** `UniversityApiAdapter` cấu hình `connectTimeout` và `readTimeout` hữu hạn trên `RestClient`, chỉ phát yêu cầu `GET /students/{studentCode}/academic` (tuyệt đối không thực hiện `POST`/`PUT`/`DELETE` vào CSDL Nhà trường và không đảm nhận xác thực đăng nhập).
- **Bảo toàn dữ liệu tự khai báo (`Selective Mapping`):** `AcademicProfileMapper` xác thực hợp lệ payload phản hồi (kiểm tra định dạng `gpa`/`cpa` trong miền `[0.0, 4.0]`, không rỗng `studentCode`, `className`, `academicYear`) và chỉ điền các trường học vụ chính thức vào đối tượng `StudentProfile` trả về để `StudentProfileManager` cập nhật qua `UserDB` trong giao dịch cục bộ mà không ghi đè các trường tự khai báo (`skills`, `researchInterests`, `cvAttachmentId`).
- **Xử lý lỗi an toàn:** Khi `UniversityAPI` gặp timeout, trả `404 Not Found`, lỗi `5xx` hoặc payload sai hợp đồng, hệ thống con ném ngoại lệ định kiểu (`StudentNotFoundExternalException` / `UniversityApiException`) để tầng `Application` giữ nguyên hồ sơ hiện có và thông báo lỗi thân thiện.

### 2.1.2. Hiện thực hóa giao diện (`Interface Realizations`)

#### `IUniversityDBSystem::syncStudentAcademicInfo(studentCode : String) : StudentProfile`

**Hình 2.1.1: Biểu đồ tuần tự hiện thực hóa `IUniversityDBSystem::syncStudentAcademicInfo`**

```plantuml
@startuml
title Hình 2.1.1: Biểu đồ tuần tự hiện thực hóa IUniversityDBSystem::syncStudentAcademicInfo
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":UniversityClient\n(StudentProfileManager)" as Client
participant ":UniversityDBSystem" as Proxy
participant ":UniversityApiAdapter" as Adapter
participant ":RestClient\n(HTTP & Mail Client)" as Http
participant ":AcademicProfileMapper" as Mapper
actor ":UniversityAPI" as UniApi

Client -> Proxy : syncStudentAcademicInfo(studentCode)
activate Proxy
  Proxy -> Proxy : validateStudentCodeFormat(studentCode)
  alt studentCode không hợp lệ / rỗng
    Proxy --> Client : throw InvalidStudentCodeException
  else studentCode hợp lệ
    Proxy -> Adapter : fetchAcademicRecord(studentCode)
    activate Adapter
      Adapter -> Http : get("/students/{code}/academic",\nconnectTimeout, readTimeout)
      activate Http
        Http -> UniApi : HTTPS GET /students/{studentCode}/academic
        activate UniApi
        alt HTTP 200 OK (trả JSON học vụ)
          UniApi --> Http : 200 OK (academicJson)
          deactivate UniApi
          Http --> Adapter : academicJson
          deactivate Http
          Adapter --> Proxy : academicJson
          deactivate Adapter

          Proxy -> Mapper : mapReadOnlyAcademicFields(academicJson)
          activate Mapper
            alt payload hợp lệ (GPA/CPA trong [0.0..4.0])
              Mapper --> Proxy : academicProfile : StudentProfile
              deactivate Mapper
              Proxy --> Client : academicProfile
            else payload thiếu trường / sai kiểu dữ liệu
              Mapper --> Proxy : throw InvalidExternalPayloadException
              deactivate Mapper
              Proxy --> Client : throw UniversityApiException("Dữ liệu học vụ không hợp lệ")
            end
        else HTTP 404 Not Found
          UniApi --> Http : 404 Not Found
          Http --> Adapter : 404
          Adapter --> Proxy : throw StudentNotFoundExternalException
          Proxy --> Client : throw StudentNotFoundExternalException
        else Timeout / HTTP 5xx / Lỗi kết nối mạng
          UniApi --> Http : timeout / 5xx
          Http --> Adapter : ResourceAccessException / 5xx
          Adapter --> Proxy : throw UniversityApiException
          Proxy --> Client : throw UniversityApiException("Không thể kết nối Hệ thống Nhà trường")
        end
  end
deactivate Proxy

note right of Proxy
  Chỉ đọc (Read-only GET), chạy trên HttpRequestThread.
  Không ghi đè trường tự khai báo của StudentProfile;
  nếu lỗi hoặc timeout giữ nguyên hồ sơ hiện có.
end note
@enduml
```

### 2.1.3. Biểu đồ các phần tử nội bộ hệ thống con (`Subsystem Elements`)

**Hình 2.1.2: Biểu đồ lớp cấu trúc nội bộ hệ thống con `UniversityDBSystem`**

```plantuml
@startuml
title Hình 2.1.2: Biểu đồ lớp nội bộ hệ thống con UniversityDBSystem
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "ExternalSystemInterfaces" {
  interface IUniversityDBSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +syncStudentAcademicInfo(studentCode : String) : StudentProfile
  }
}

package "UniversityDBSystem" <<subsystem>> {
  class UniversityDBSystem <<subsystem proxy>> {
    -connectTimeoutMs : int
    -readTimeoutMs : int
    +syncStudentAcademicInfo(studentCode : String) : StudentProfile
    -validateStudentCodeFormat(studentCode : String) : void
  }

  class UniversityApiAdapter {
    -baseUrl : String
    -apiKeyHeader : String
    ~fetchAcademicRecord(studentCode : String) : String
  }

  class AcademicProfileMapper {
    ~mapReadOnlyAcademicFields(rawJson : String) : StudentProfile
    -validateGpaRange(gpa : BigDecimal, cpa : BigDecimal) : void
  }
}

package "Domain::User" {
  class StudentProfile {
    {field} (from Domain::User)
    -studentCode : String
    -className : String
    -academicYear : String
    -gpa : BigDecimal
    -cpa : BigDecimal
  }
}

package "Middleware::HTTP & Mail Client" {
  class RestClient {
    {field} (from HTTP & Mail Client)
    +get(uri : String, timeoutMs : int) : String
  }
}

UniversityDBSystem ..|> IUniversityDBSystem
UniversityDBSystem "1" --> "1" UniversityApiAdapter : delegates HTTP
UniversityDBSystem "1" --> "1" AcademicProfileMapper : maps payload
UniversityApiAdapter --> RestClient : uses
AcademicProfileMapper ..> StudentProfile : <<creates/populates>>
UniversityDBSystem ..> StudentProfile : returns

note bottom of UniversityApiAdapter
  Nguyên tắc đóng gói (Lecture 12 Slide 28):
  UniversityApiAdapter và AcademicProfileMapper
  chỉ có tầm nhìn nội bộ (~ package-private),
  không công khai ra ngoài subsystem.
end note
@enduml
```

### 2.1.4. Biểu đồ phụ thuộc hệ thống con (`Subsystem Dependencies`)

**Hình 2.1.3: Biểu đồ phụ thuộc hệ thống con `UniversityDBSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.1.3: Biểu đồ phụ thuộc hệ thống con UniversityDBSystem
skinparam packageStyle folder
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "UniversityDBSystem\n(from Business Services)" <<subsystem>> as S_Uni
package "ExternalSystemInterfaces\n(from Business Services)" as P_Ext
package "Domain::User\n(from Business Services)" as P_Dom
package "HTTP & Mail Client\n(from Middleware)" as M_Http

S_Uni ..> P_Ext : <<realizes>>\nIUniversityDBSystem
S_Uni ..> P_Dom : <<uses>>\nStudentProfile
S_Uni ..> M_Http : <<uses>>\nSpring RestClient (HTTPS GET)
@enduml
```

---

## 2.2. Hệ thống con `FacultyManagementSystem`

### 2.2.1. Tổng quan & Tích hợp các Cơ chế Thiết kế

Hệ thống con **`FacultyManagementSystem`** (thuộc gói `Business Services::FacultyManagementSystem`) hiện thực giao diện **`IFacultyManagementSystem`**, chịu trách nhiệm đóng gói, lưu trữ bền vững và đồng bộ bất đồng bộ danh sách đề tài, giảng viên hướng dẫn và nhóm sinh viên đã phê duyệt sang Hệ thống Quản lý Khoa (`FacultyAPI`) sau khi đóng ca đăng ký (mục tiêu đồng bộ `≤ 05 phút` khi kết nối khả dụng).

**Tích hợp các cơ chế thiết kế kiến trúc (`DM 2.4.2`, `DM 2.4.3`, `DM 2.4.6`, `DM 4.1`):**
- **Tạo tác vụ trong cùng giao dịch đóng ca (`Transactional Task Creation`):** Khi `RegistrationShiftManager` hoặc `ScheduledJobHandler` đóng ca, `exportApprovedTopicsAndGroups(shift, topics)` đóng băng danh sách đã duyệt thành `approvedPayload` bất biến (JSON chuẩn theo hợp đồng Khoa), sinh `idempotencyKey` duy nhất và lưu bản ghi kỹ thuật **`FacultySyncTask`** (`taskId, shiftId, approvedPayload, status, retryCount, nextRetryAt, idempotencyKey`) xuống CSDL qua `Persistence` trong **cùng giao dịch đóng ca**. Tuyệt đối không thực hiện lời gọi HTTP trong giao dịch giữ khóa; nếu giao dịch đóng ca rollback thì không tồn tại tác vụ nào được phát đi.
- **Xử lý bất đồng bộ & Chống trùng (`AsyncWorkerThread` + `Idempotency-Key`):** `FacultySyncWorker` chạy trên `AsyncWorkerThread`, nhận việc nguyên tử (`PENDING → RUNNING`) bằng giao dịch ngắn rồi giải phóng khóa DB trước khi gọi `POST /faculty/sync` HTTPS kèm header `Idempotency-Key` và connect/read timeout hữu hạn.
- **Chính sách Thử lại Bền vững (`Persistent Retry & Exponential Backoff`):**
  - `HTTP 200 OK`: đánh dấu `COMPLETED` và ghi `IAuditLogSystem`.
  - Lỗi tạm thời (`timeout`, lỗi mạng, `5xx`, `408 Request Timeout`, `429 Too Many Requests` có tôn trọng header `Retry-After`): tăng `retryCount`, tính `nextRetryAt` theo hàm mũ có giới hạn `maxRetries` (ví dụ `1m → 2m → 4m → 8m → 16m`), giữ trạng thái `PENDING`.
  - Lỗi hợp đồng/dữ liệu không thể tự phục hồi (`400`, `404`, `422`) hoặc vượt `maxRetries`: chuyển trạng thái `FAILED_INTERVENTION_REQUIRED`, ghi `IAuditLogSystem` và gửi cảnh báo cho Quản trị viên qua `INotificationSystem`.
- **Thử lại thủ công không gọi mạng đồng bộ (`retrySync`):** Quản trị viên kích hoạt `retrySync(taskId)` chỉ kiểm tra điều kiện `FAILED_INTERVENTION_REQUIRED` và đưa tác vụ về `PENDING` với **nguyên `approvedPayload` và `idempotencyKey` ban đầu** (không tạo lại payload từ dữ liệu biến đổi sau thời điểm đóng ca).
- **Phục hồi khởi động (`Startup Recovery B3`):** Khi ứng dụng khởi động lại sau sự cố (tiến trình JVM cũ đã dừng hẳn), `FacultySyncRecoveryHandler` đặt lại mọi bản ghi `FacultySyncTask` đang dở dang ở trạng thái `RUNNING` về `PENDING` với cùng `idempotencyKey` ban đầu.

### 2.2.2. Hiện thực hóa giao diện & Luồng thực thi bất đồng bộ

#### `IFacultyManagementSystem::exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String`

**Hình 2.2.1: Biểu đồ tuần tự hiện thực hóa `IFacultyManagementSystem::exportApprovedTopicsAndGroups`**

```plantuml
@startuml
title Hình 2.2.1: Biểu đồ tuần tự hiện thực hóa IFacultyManagementSystem::exportApprovedTopicsAndGroups
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":FacultyClient\n(ShiftManager / JobHandler)" as Client
participant ":FacultyManagementSystem" as Proxy
participant ":FacultyPayloadSerializer" as Ser
participant ":FacultySyncTaskRepository" as Repo
participant ":DBManager\n(Persistence)" as DB

Client -> Proxy : exportApprovedTopicsAndGroups(shift, topics)
activate Proxy
  Proxy -> Ser : serializeImmutablePayload(shift, topics)
  activate Ser
    Ser --> Proxy : approvedPayload : String
  deactivate Ser

  Proxy -> Proxy : generateIdempotencyKey(shift.shiftId)
  Proxy -> Proxy : createTask(shift.shiftId, approvedPayload,\nstatus=PENDING, retryCount=0, idempotencyKey)

  Proxy -> Repo : save(facultySyncTask)
  activate Repo
    Repo -> DB : persistInCurrentTx(facultySyncTask)
    activate DB
      DB --> Repo : savedTask (taskId)
    deactivate DB
    Repo --> Proxy : savedTask
  deactivate Repo

  Proxy --> Client : taskId : String
deactivate Proxy

note right of Proxy
  Chạy trong CÙNG giao dịch @Transactional đóng ca đăng ký.
  KHÔNG gọi HTTP tới FacultyAPI trong luồng này.
  taskId chỉ khả dụng cho FacultySyncWorker sau khi giao dịch COMMIT;
  nếu giao dịch đóng ca ROLLBACK thì bản ghi bị hủy hoàn toàn.
end note
@enduml
```

#### `IFacultyManagementSystem::retrySync(taskId : String) : void`

**Hình 2.2.2: Biểu đồ tuần tự hiện thực hóa `IFacultyManagementSystem::retrySync`**

```plantuml
@startuml
title Hình 2.2.2: Biểu đồ tuần tự hiện thực hóa IFacultyManagementSystem::retrySync
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":FacultyClient\n(RegistrationShiftManager)" as Client
participant ":FacultyManagementSystem" as Proxy
participant ":FacultySyncTaskRepository" as Repo
participant ":DBManager\n(Persistence)" as DB

Client -> Proxy : retrySync(taskId)
activate Proxy
  Proxy -> Repo : findByIdForUpdate(taskId)
  activate Repo
    Repo -> DB : selectForUpdate(FacultySyncTask, taskId)
    activate DB
      DB --> Repo : task : FacultySyncTask
    deactivate DB
    Repo --> Proxy : task
  deactivate Repo

  alt task không tồn tại
    Proxy --> Client : throw SyncTaskNotFoundException
  else task.status != FAILED_INTERVENTION_REQUIRED
    Proxy --> Client : throw InvalidSyncStateException("Tác vụ không ở trạng thái cần can thiệp")
  else task.status == FAILED_INTERVENTION_REQUIRED
    Proxy -> Proxy : resetForRetry(task)\n(status=PENDING, retryCount=0, nextRetryAt=serverNow,\ngiữ nguyên approvedPayload & idempotencyKey gốc)
    Proxy -> Repo : update(task)
    activate Repo
      Repo -> DB : updateInCurrentTx(task)
      activate DB
        DB --> Repo : updated
      deactivate DB
      Repo --> Proxy : updated
    deactivate Repo
    Proxy --> Client : return
  end
deactivate Proxy

note right of Proxy
  Chạy trên HttpRequestThread.
  KHÔNG tạo lại payload từ dữ liệu hiện hành và
  KHÔNG gọi HTTP đồng bộ trong luồng yêu cầu.
end note
@enduml
```

#### Luồng nền: `FacultySyncWorker::processPendingSyncTasks()` (`AsyncWorkerThread`)

**Hình 2.2.3: Biểu đồ tuần tự tiến trình nền `FacultySyncWorker::processPendingSyncTasks` (Out-of-TX HTTP & Backoff)**

```plantuml
@startuml
title Hình 2.2.3: Biểu đồ tuần tự tiến trình nền FacultySyncWorker::processPendingSyncTasks
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":TaskScheduler\n(Async Engine)" as Sched
participant ":FacultySyncWorker" as Worker
participant ":FacultySyncTaskRepository" as Repo
participant ":FacultyApiClient" as ApiCli
actor ":FacultyAPI" as FacApi
participant ":IAuditLogSystem" as Audit
participant ":INotificationSystem" as Noti

Sched -> Worker : processPendingSyncTasks()
activate Worker
  Worker -> Repo : claimDueTasksAtomically(serverNow, batchSize)
  activate Repo
    note right of Repo
      Giao dịch ngắn (TX 1):
      UPDATE FacultySyncTask SET status='RUNNING'
      WHERE status='PENDING' AND nextRetryAt <= :now
      và COMMIT ngay để giải phóng khóa DB trước khi gọi mạng.
    end note
    Repo --> Worker : claimedTasks : List<FacultySyncTask>
  deactivate Repo

  loop mỗi task trong claimedTasks
    Worker -> ApiCli : postApprovedPayload(task.approvedPayload, task.idempotencyKey)
    activate ApiCli
      ApiCli -> FacApi : HTTPS POST /faculty/sync\n[Header: Idempotency-Key, connect/read timeout]
      activate FacApi
      alt HTTP 200 OK
        FacApi --> ApiCli : 200 OK
        deactivate FacApi
        ApiCli --> Worker : SyncResult(SUCCESS)
        deactivate ApiCli

        Worker -> Repo : markCompleted(task.taskId)
        activate Repo
          Repo --> Worker : ok
        deactivate Repo
        Worker -> Audit : recordImmutableLog(SYSTEM_FACULTY_SYNC_SUCCESS)
      else Lỗi tạm thời (Timeout / Mạng / 5xx / 408 / 429 Retry-After)
        FacApi --> ApiCli : timeout / 5xx / 408 / 429(Retry-After)
        ApiCli --> Worker : SyncResult(TRANSIENT_ERROR, retryAfterHeader)

        alt task.retryCount + 1 < maxRetries
          Worker -> Worker : computeNextRetryAt(retryCount, retryAfterHeader)\n(Exponential Backoff / tôn trọng Retry-After)
          Worker -> Repo : scheduleRetry(task.taskId, retryCount + 1, nextRetryAt)
        else vượt ngưỡng maxRetries
          Worker -> Repo : markFailedIntervention(task.taskId, reason)
          Worker -> Audit : recordImmutableLog(SYSTEM_FACULTY_SYNC_FAILED)
          Worker -> Noti : broadcastNotification(admins, syncAlertNotification)
        end
      else Lỗi hợp đồng / dữ liệu không tự phục hồi (400 / 404 / 422)
        FacApi --> ApiCli : 400 / 404 / 422
        ApiCli --> Worker : SyncResult(NON_RECOVERABLE_ERROR, detail)

        Worker -> Repo : markFailedIntervention(task.taskId, detail)
        Worker -> Audit : recordImmutableLog(SYSTEM_FACULTY_SYNC_FAILED)
        Worker -> Noti : broadcastNotification(admins, syncAlertNotification)
      end
  end
deactivate Worker
@enduml
```

#### Luồng phục hồi khởi động (`B3`): `FacultySyncRecoveryHandler::recoverInterruptedTasks()`

**Hình 2.2.4: Biểu đồ tuần tự phục hồi khởi động `FacultySyncRecoveryHandler::recoverInterruptedTasks` (`B3`)**

```plantuml
@startuml
title Hình 2.2.4: Biểu đồ tuần tự phục hồi khởi động FacultySyncRecoveryHandler (B3)
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":SpringBoot\n(Startup Lifecycle)" as Boot
participant ":FacultySyncRecoveryHandler" as Recov
participant ":FacultySyncTaskRepository" as Repo
participant ":IAuditLogSystem" as Audit

Boot -> Recov : onApplicationReady()
activate Recov
  Recov -> Repo : resetInterruptedRunningTasksToPending(serverNow)
  activate Repo
    note right of Repo
      Chỉ chạy khi khởi động lại sau khi tiến trình JVM cũ đã dừng hẳn:
      UPDATE FacultySyncTask
      SET status='PENDING', nextRetryAt=:serverNow
      WHERE status='RUNNING'
      (giữ nguyên approvedPayload & idempotencyKey gốc)
    end note
    Repo --> Recov : recoveredCount : int
  deactivate Repo

  opt recoveredCount > 0
    Recov -> Audit : recordImmutableLog(SYSTEM_FACULTY_SYNC_RECOVERED)
  end
  Recov --> Boot : return
deactivate Recov
@enduml
```

### 2.2.3. Biểu đồ các phần tử nội bộ hệ thống con (`Subsystem Elements`)

**Hình 2.2.5: Biểu đồ lớp cấu trúc nội bộ hệ thống con `FacultyManagementSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.2.5: Biểu đồ lớp nội bộ hệ thống con FacultyManagementSystem
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "ExternalSystemInterfaces" {
  interface IFacultyManagementSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String
    +retrySync(taskId : String) : void
  }
  interface INotificationSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +broadcastNotification(recipients : List<Account>, notification : Notification) : void
  }
  interface IAuditLogSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +recordImmutableLog(event : AuditEvent) : AuditLog
  }
}

package "FacultyManagementSystem" <<subsystem>> {
  class FacultyManagementSystem <<subsystem proxy>> {
    +exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String
    +retrySync(taskId : String) : void
    -generateIdempotencyKey(shiftId : String) : String
  }

  class FacultySyncTask {
    -taskId : String
    -shiftId : String
    -approvedPayload : String
    -status : String
    -retryCount : int
    -nextRetryAt : LocalDateTime
    -idempotencyKey : String
  }

  class FacultyPayloadSerializer {
    ~serializeImmutablePayload(shift : RegistrationShift, topics : List<ResearchTopic>) : String
  }

  class FacultySyncTaskRepository {
    ~save(task : FacultySyncTask) : FacultySyncTask
    ~findByIdForUpdate(taskId : String) : FacultySyncTask
    ~claimDueTasksAtomically(now : LocalDateTime, limit : int) : List<FacultySyncTask>
    ~markCompleted(taskId : String) : void
    ~scheduleRetry(taskId : String, retryCount : int, nextRetryAt : LocalDateTime) : void
    ~markFailedIntervention(taskId : String, reason : String) : void
    ~resetInterruptedRunningTasksToPending(now : LocalDateTime) : int
  }

  class FacultySyncWorker {
    -maxRetries : int
    ~processPendingSyncTasks() : void
    -computeNextRetryAt(retryCount : int, retryAfterSec : Integer) : LocalDateTime
  }

  class FacultyApiClient {
    -endpointUrl : String
    -connectTimeoutMs : int
    -readTimeoutMs : int
    ~postApprovedPayload(payload : String, idempotencyKey : String) : SyncResult
  }

  class FacultySyncRecoveryHandler {
    ~recoverInterruptedTasks() : void
  }
}

package "Persistence" {
  class DBManager {
    {field} (from Persistence)
  }
}

package "Domain::ResearchTopic" {
  class RegistrationShift {
    {field} (from Domain::ResearchTopic)
  }
  class ResearchTopic {
    {field} (from Domain::ResearchTopic)
  }
}

package "Middleware::HTTP & Mail Client" {
  class RestClient {
    {field} (from HTTP & Mail Client)
  }
}

package "Middleware::Scheduler & Async Execution Engine" {
  class TaskScheduler {
    {field} (from Scheduler & Async Engine)
  }
}

FacultyManagementSystem ..|> IFacultyManagementSystem
FacultyManagementSystem --> FacultyPayloadSerializer
FacultyManagementSystem --> FacultySyncTaskRepository
FacultySyncTaskRepository --> DBManager
FacultySyncTaskRepository ..> FacultySyncTask : manages
FacultyPayloadSerializer ..> RegistrationShift
FacultyPayloadSerializer ..> ResearchTopic

TaskScheduler ..> FacultySyncWorker : triggers
FacultySyncWorker --> FacultySyncTaskRepository
FacultySyncWorker --> FacultyApiClient
FacultySyncWorker ..> INotificationSystem : alerts Admin
FacultySyncWorker ..> IAuditLogSystem : logs outcome
FacultyApiClient --> RestClient
FacultySyncRecoveryHandler --> FacultySyncTaskRepository
FacultySyncRecoveryHandler ..> IAuditLogSystem : logs recovery
@enduml
```

### 2.2.4. Biểu đồ phụ thuộc hệ thống con (`Subsystem Dependencies`)

**Hình 2.2.6: Biểu đồ phụ thuộc hệ thống con `FacultyManagementSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.2.6: Biểu đồ phụ thuộc hệ thống con FacultyManagementSystem
skinparam packageStyle folder
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "FacultyManagementSystem\n(from Business Services)" <<subsystem>> as S_Fac
package "ExternalSystemInterfaces\n(from Business Services)" as P_Ext
package "Domain::ResearchTopic\n(from Business Services)" as P_Dom
package "Persistence\n(from Business Services)" as P_Per
package "Scheduler & Async Execution Engine\n(from Middleware)" as M_Async
package "HTTP & Mail Client\n(from Middleware)" as M_Http

S_Fac ..> P_Ext : <<realizes>> IFacultyManagementSystem\n<<uses>> INotificationSystem, IAuditLogSystem
S_Fac ..> P_Dom : <<uses>> RegistrationShift, ResearchTopic
S_Fac ..> P_Per : <<uses>> DBManager (FacultySyncTask)
S_Fac ..> M_Async : <<uses>> AsyncWorkerThread
S_Fac ..> M_Http : <<uses>> Spring RestClient (HTTPS POST)
@enduml
```

---

## 2.3. Hệ thống con `NotificationSystem`

### 2.3.1. Tổng quan & Tích hợp các Cơ chế Thiết kế

Hệ thống con **`NotificationSystem`** (thuộc gói `Business Services::NotificationSystem`) hiện thực giao diện **`INotificationSystem`**, đóng gói cơ chế định tuyến và phân phối thông báo đa kênh gồm đẩy thông báo thời gian thực trên Web (`SSE < 1,0 giây` ở tải chuẩn) và gửi Email bất đồng bộ (`SMTP/TLS`).

**Tích hợp các cơ chế thiết kế kiến trúc (`DM 2.4.4`, `DM 2.4.1`, `DM 4.1`):**
- **Transactional Outbox (`OutboxEvent` tại `Persistence`):** Cả `sendUserNotification` và `broadcastNotification` lưu bền vững thực thể `Notification`, từng bản ghi `NotificationRecipient` độc lập với ràng buộc duy nhất `UNIQUE(notificationId, accountId)` qua `InteractionDB`, đồng thời ghi `OutboxEvent (PENDING)` trong **cùng giao dịch nghiệp vụ** với lớp gọi. Nếu giao dịch nghiệp vụ rollback thì không phát sinh thông báo ma.
- **Tách kênh Web SSE & Email ngoài giao dịch (`AsyncWorkerThread`):**
  - `NotificationWorker` nhận `OutboxEvent` nguyên tử (`PENDING → RUNNING`), kiểm tra lại trạng thái thu hồi (`Notification.isRevoked`) trước khi phát.
  - **Kênh Web SSE (`SseNotificationChannel` + `SsePublisherRegistry`):** Dùng `SseEmitter` của Spring Web MVC; trước khi phát sự kiện hoặc chấp nhận đăng ký kết nối phải xác minh phiên còn hiệu lực qua `SessionTokenStore.validate(token)`. Heartbeat giữ kết nối **không** gia hạn `lastAccessedAt` của phiên 30 phút. Khi kết nối bị rớt rồi khôi phục (reconnect), trình duyệt truy vấn bù các thông báo chưa nhận từ dữ liệu bền vững (`InteractionDB`). Khi tài khoản bị khóa/đổi vai trò, `SessionTokenStore.notifyCloseSseConnections(accountId)` đóng ngay toàn bộ emitter mở.
  - **Kênh Email (`EmailNotificationChannel`):** Gửi qua `JavaMailSender` (SMTP/TLS) ngoài khóa DB; lỗi tạm thời tăng `retryCount`/`nextRetryAt` backoff và ghi `NotificationRecipient.deliveryStatus`.
- **Thu hồi có giới hạn rõ ràng (`revokeNotification`):** Cập nhật `Notification.isRevoked = true`, hủy toàn bộ `OutboxEvent` đang `PENDING` (`CANCELLED`) và gửi tín hiệu ẩn trên Web SSE; cam kết rõ không thu hồi được Email đã rời máy chủ SMTP.
- **Bảo mật trạng thái đọc (`markAsRead`):** Xác minh `recipient.accountId` trùng khớp tuyệt đối với tài khoản đang đăng nhập trong `SecurityContext` (`Security Framework`) để ngăn người dùng A đánh dấu đọc hộ người dùng B.
- **Phục hồi khởi động (`Startup Recovery B3`):** `OutboxRecoveryHandler` đặt lại các `OutboxEvent` đang `RUNNING` sau khi JVM cũ dừng về `PENDING` kèm kiểm tra `deliveryStatus` chống gửi trùng.

### 2.3.2. Hiện thực hóa giao diện & Luồng thực thi bất đồng bộ

#### `INotificationSystem::sendUserNotification(recipient : Account, notification : Notification) : void`

**Hình 2.3.1: Biểu đồ tuần tự hiện thực hóa `INotificationSystem::sendUserNotification`**

```plantuml
@startuml
title Hình 2.3.1: Biểu đồ tuần tự hiện thực hóa INotificationSystem::sendUserNotification
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":NotificationClient" as Client
participant ":NotificationSystem" as Proxy
participant ":InteractionDB\n(Persistence)" as InterDB
participant ":OutboxRepository" as OutboxRepo

Client -> Proxy : sendUserNotification(recipient, notification)
activate Proxy
  Proxy -> InterDB : saveNotification(notification)
  activate InterDB
    InterDB --> Proxy : savedNoti : Notification
  deactivate InterDB

  Proxy -> Proxy : createRecipient(savedNoti.notificationId,\nrecipient.accountId, deliveryStatus=PENDING)
  Proxy -> InterDB : saveNotificationRecipient(recipientRecord)
  activate InterDB
    note right of InterDB
      Ràng buộc UNIQUE(notificationId, accountId)
      bảo đảm mỗi người nhận có trạng thái đọc/gửi độc lập.
    end note
    InterDB --> Proxy : savedRecipient
  deactivate InterDB

  Proxy -> OutboxRepo : enqueueOutboxEvent(savedNoti.notificationId,\nrecipient.accountId, channels=[SSE, EMAIL], status=PENDING)
  activate OutboxRepo
    OutboxRepo --> Proxy : outboxEvent
  deactivate OutboxRepo

  Proxy --> Client : return
deactivate Proxy

note right of Proxy
  Tham gia CÙNG giao dịch @Transactional của caller (Propagation.REQUIRED).
  Nếu giao dịch nghiệp vụ ROLLBACK thì OutboxEvent không được commit.
end note
@enduml
```

#### `INotificationSystem::broadcastNotification(recipients : List<Account>, notification : Notification) : void`

**Hình 2.3.2: Biểu đồ tuần tự hiện thực hóa `INotificationSystem::broadcastNotification`**

```plantuml
@startuml
title Hình 2.3.2: Biểu đồ tuần tự hiện thực hóa INotificationSystem::broadcastNotification
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":NotificationClient" as Client
participant ":NotificationSystem" as Proxy
participant ":InteractionDB\n(Persistence)" as InterDB
participant ":OutboxRepository" as OutboxRepo

Client -> Proxy : broadcastNotification(recipients, notification)
activate Proxy
  alt recipients rỗng
    Proxy --> Client : return
  else recipients có phần tử
    Proxy -> Proxy : deduplicateByAccountId(recipients)
    Proxy -> InterDB : saveNotification(notification)
    activate InterDB
      InterDB --> Proxy : savedNoti : Notification
    deactivate InterDB

    Proxy -> Proxy : buildRecipientList(savedNoti, uniqueRecipients)
    Proxy -> InterDB : saveAllRecipients(recipientList)
    activate InterDB
      InterDB --> Proxy : savedRecipients
    deactivate InterDB

    Proxy -> OutboxRepo : enqueueBatchOutboxEvents(savedNoti, uniqueRecipients)
    activate OutboxRepo
      OutboxRepo --> Proxy : outboxEvents
    deactivate OutboxRepo

    Proxy --> Client : return
  end
deactivate Proxy

note right of Proxy
  Khi được gọi từ AuditLogSystem/FileSecurityAndStorageSystem
  trong kịch bản từ chối/mã độc, caller chạy trong TX độc lập (REQUIRES_NEW)
  để cảnh báo Admin không bị cuốn trôi khi giao dịch chính ROLLBACK.
end note
@enduml
```

#### `INotificationSystem::revokeNotification(notification : Notification) : boolean`

**Hình 2.3.3: Biểu đồ tuần tự hiện thực hóa `INotificationSystem::revokeNotification`**

```plantuml
@startuml
title Hình 2.3.3: Biểu đồ tuần tự hiện thực hóa INotificationSystem::revokeNotification
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":NotificationClient\n(UserAccountManager / Admin)" as Client
participant ":NotificationSystem" as Proxy
participant ":InteractionDB\n(Persistence)" as InterDB
participant ":OutboxRepository" as OutboxRepo
participant ":SsePublisherRegistry" as SseReg

Client -> Proxy : revokeNotification(notification)
activate Proxy
  Proxy -> InterDB : findNotificationById(notification.notificationId)
  activate InterDB
    InterDB --> Proxy : existing : Notification
  deactivate InterDB

  alt không tìm thấy hoặc đã bị thu hồi trước đó
    Proxy --> Client : false
  else tồn tại và đang hiệu lực
    Proxy -> InterDB : markRevoked(existing.notificationId, true)
    activate InterDB
      InterDB --> Proxy : updated
    deactivate InterDB

    Proxy -> OutboxRepo : cancelPendingEventsByNotificationId(existing.notificationId)
    activate OutboxRepo
      OutboxRepo --> Proxy : cancelledCount
    deactivate OutboxRepo

    Proxy -> SseReg : pushRevokeSignalAfterCommit(existing.notificationId)
    activate SseReg
      SseReg --> Proxy : scheduled
    deactivate SseReg

    Proxy --> Client : true
  end
deactivate Proxy

note right of Proxy
  Ẩn ngay trên giao diện Web và hủy mọi OutboxEvent đang PENDING.
  KHÔNG cam kết thu hồi Email đã được MailServer (SMTP) gửi đi trước đó.
end note
@enduml
```

#### `INotificationSystem::markAsRead(recipient : Account, notification : Notification) : void`

**Hình 2.3.4: Biểu đồ tuần tự hiện thực hóa `INotificationSystem::markAsRead`**

```plantuml
@startuml
title Hình 2.3.4: Biểu đồ tuần tự hiện thực hóa INotificationSystem::markAsRead
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":NotificationClient" as Client
participant ":NotificationSystem" as Proxy
participant ":SecurityContext\n(Security Framework)" as SecCtx
participant ":InteractionDB\n(Persistence)" as InterDB

Client -> Proxy : markAsRead(recipient, notification)
activate Proxy
  Proxy -> SecCtx : getCurrentAccountId()
  activate SecCtx
    SecCtx --> Proxy : activeAccountId : String
  deactivate SecCtx

  alt recipient.accountId != activeAccountId
    Proxy --> Client : throw AccessDeniedException("Không thể đánh dấu thông báo của tài khoản khác")
  else recipient khớp tài khoản đang đăng nhập
    Proxy -> InterDB : findRecipient(notification.notificationId, activeAccountId)
    activate InterDB
      InterDB --> Proxy : nr : NotificationRecipient
    deactivate InterDB

    alt không tìm thấy hoặc notification.isRevoked == true
      Proxy --> Client : throw NotificationNotFoundException
    else hợp lệ
      Proxy -> InterDB : updateReadAt(nr.id, serverNow)
      activate InterDB
        InterDB --> Proxy : updated
      deactivate InterDB
      Proxy --> Client : return
    end
  end
deactivate Proxy
@enduml
```

#### Luồng nền: `NotificationWorker::pollAndDispatchOutbox()` (`AsyncWorkerThread`)

**Hình 2.3.5: Biểu đồ tuần tự tiến trình nền `NotificationWorker::pollAndDispatchOutbox` (SSE & SMTP)**

```plantuml
@startuml
title Hình 2.3.5: Biểu đồ tuần tự tiến trình nền NotificationWorker::pollAndDispatchOutbox
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":TaskScheduler\n(Async Engine)" as Sched
participant ":NotificationWorker" as Worker
participant ":OutboxRepository" as OutboxRepo
participant ":InteractionDB\n(Persistence)" as InterDB
participant ":SseNotificationChannel" as SseCh
participant ":SessionTokenStore\n(Security Framework)" as Sess
participant ":EmailNotificationChannel" as MailCh
actor ":MailServer\n(SMTP/TLS)" as Smtp

Sched -> Worker : pollAndDispatchOutbox()
activate Worker
  Worker -> OutboxRepo : claimDueEventsAtomically(serverNow, batchSize)
  activate OutboxRepo
    OutboxRepo --> Worker : events : List<OutboxEvent>
  deactivate OutboxRepo

  loop mỗi event trong events
    Worker -> InterDB : findNotificationAndRecipient(event.notificationId, event.recipientAccountId)
    activate InterDB
      InterDB --> Worker : (noti, recipientRec)
    deactivate InterDB

    alt noti.isRevoked == true hoặc recipientRec.deliveryStatus == SENT
      Worker -> OutboxRepo : markCancelledOrDone(event.eventId)
    else thông báo còn hiệu lực
      opt event có kênh SSE
        Worker -> SseCh : dispatchRealtime(event.recipientAccountId, noti)
        activate SseCh
          SseCh -> Sess : validateActiveSession(sessionToken)
          activate Sess
            Sess --> SseCh : valid : boolean
          deactivate Sess
          alt phiên hợp lệ và có SseEmitter đang mở
            SseCh -> SseCh : emitSseEvent(noti)
          else phiên đã thu hồi / hết hạn
            SseCh -> SseCh : closeEmitter(accountId)
          end
          SseCh --> Worker : sseDone
        deactivate SseCh
      end

      opt event có kênh EMAIL
        Worker -> MailCh : sendEmail(recipientEmail, noti)
        activate MailCh
          MailCh -> Smtp : SMTP/TLS SEND
          activate Smtp
          alt gửi thành công
            Smtp --> MailCh : 250 OK
            deactivate Smtp
            MailCh --> Worker : DeliveryResult(SENT)
            deactivate MailCh
            Worker -> InterDB : updateDeliveryStatus(recipientRec.id, SENT)
            Worker -> OutboxRepo : markDone(event.eventId)
          else lỗi SMTP tạm thời / timeout
            Smtp --> MailCh : 4xx / timeout
            MailCh --> Worker : DeliveryResult(RETRYABLE_ERROR)
            alt event.retryCount + 1 < maxRetries
              Worker -> OutboxRepo : scheduleRetry(event.eventId, retryCount + 1, nextRetryAt)
            else vượt ngưỡng retry
              Worker -> InterDB : updateDeliveryStatus(recipientRec.id, FAILED)
              Worker -> OutboxRepo : markFailed(event.eventId)
            end
          end
      end
    end
  end
deactivate Worker

note right of SseCh
  SSE mục tiêu < 1,0s ở tải chuẩn.
  Heartbeat SSE KHÔNG gia hạn lastAccessedAt phiên 30 phút.
  Khi trình duyệt reconnect sẽ tự đọc bù từ InteractionDB.
end note
@enduml
```

#### Luồng phục hồi khởi động (`B3`): `OutboxRecoveryHandler::recoverInterruptedOutboxEvents()`

**Hình 2.3.6: Biểu đồ tuần tự phục hồi khởi động `OutboxRecoveryHandler::recoverInterruptedOutboxEvents` (`B3`)**

```plantuml
@startuml
title Hình 2.3.6: Biểu đồ tuần tự phục hồi khởi động OutboxRecoveryHandler (B3)
autonumber
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

participant ":SpringBoot\n(Startup Lifecycle)" as Boot
participant ":OutboxRecoveryHandler" as Recov
participant ":OutboxRepository" as OutboxRepo

Boot -> Recov : onApplicationReady()
activate Recov
  Recov -> OutboxRepo : resetInterruptedRunningEventsToPending(serverNow)
  activate OutboxRepo
    note right of OutboxRepo
      Chạy sau khi tiến trình JVM cũ đã dừng hẳn:
      Đặt các OutboxEvent đang RUNNING về PENDING;
      NotificationWorker kiểm tra deliveryStatus trước khi gửi
      nhằm giảm thiểu trùng lặp trên kênh SMTP.
    end note
    OutboxRepo --> Recov : recoveredCount : int
  deactivate OutboxRepo
  Recov --> Boot : return
deactivate Recov
@enduml
```

### 2.3.3. Biểu đồ các phần tử nội bộ hệ thống con (`Subsystem Elements`)

**Hình 2.3.7: Biểu đồ lớp cấu trúc nội bộ hệ thống con `NotificationSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.3.7: Biểu đồ lớp nội bộ hệ thống con NotificationSystem
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "ExternalSystemInterfaces" {
  interface INotificationSystem <<Interface>> {
    {field} (from ExternalSystemInterfaces)
    +sendUserNotification(recipient : Account, notification : Notification) : void
    +broadcastNotification(recipients : List<Account>, notification : Notification) : void
    +revokeNotification(notification : Notification) : boolean
    +markAsRead(recipient : Account, notification : Notification) : void
  }
}

package "NotificationSystem" <<subsystem>> {
  class NotificationSystem <<subsystem proxy>> {
    +sendUserNotification(recipient : Account, notification : Notification) : void
    +broadcastNotification(recipients : List<Account>, notification : Notification) : void
    +revokeNotification(notification : Notification) : boolean
    +markAsRead(recipient : Account, notification : Notification) : void
    -deduplicateByAccountId(recipients : List<Account>) : List<Account>
  }

  class OutboxRepository {
    ~enqueueOutboxEvent(notiId : String, accountId : String, channels : String) : OutboxEvent
    ~enqueueBatchOutboxEvents(noti : Notification, recipients : List<Account>) : List<OutboxEvent>
    ~claimDueEventsAtomically(now : LocalDateTime, limit : int) : List<OutboxEvent>
    ~cancelPendingEventsByNotificationId(notiId : String) : int
    ~markDone(eventId : String) : void
    ~scheduleRetry(eventId : String, retryCount : int, nextRetryAt : LocalDateTime) : void
    ~resetInterruptedRunningEventsToPending(now : LocalDateTime) : int
  }

  class NotificationWorker {
    -maxRetries : int
    ~pollAndDispatchOutbox() : void
  }

  class SsePublisherRegistry {
    -activeEmitters : Map<String, List<SseEmitter>>
    ~registerEmitter(accountId : String, token : String) : SseEmitter
    ~closeEmittersByAccountId(accountId : String) : void
    ~pushRevokeSignalAfterCommit(notiId : String) : void
  }

  class SseNotificationChannel {
    ~dispatchRealtime(accountId : String, notification : Notification) : void
  }

  class EmailNotificationChannel {
    -fromAddress : String
    ~sendEmail(toEmail : String, notification : Notification) : DeliveryResult
  }

  class OutboxRecoveryHandler {
    ~recoverInterruptedOutboxEvents() : void
  }
}

package "Persistence" {
  class InteractionDB {
    {field} (from Persistence)
  }
  class OutboxEvent {
    {field} (from Persistence)
    -eventId : String
    -notificationId : String
    -recipientAccountId : String
    -status : String
    -retryCount : int
    -nextRetryAt : LocalDateTime
  }
}

package "Domain::Interaction" {
  class Notification {
    {field} (from Domain::Interaction)
  }
  class NotificationRecipient {
    {field} (from Domain::Interaction)
  }
}

package "Middleware::Security Framework" {
  class SessionTokenStore {
    {field} (from Security Framework)
  }
}

package "Middleware::HTTP & Mail Client" {
  class JavaMailSender {
    {field} (from HTTP & Mail Client)
  }
}

package "Middleware::Web Transport & JSON" {
  class SseEmitter {
    {field} (from Web Transport & JSON)
  }
}

package "Middleware::Scheduler & Async Execution Engine" {
  class TaskScheduler {
    {field} (from Scheduler & Async Engine)
  }
}

NotificationSystem ..|> INotificationSystem
NotificationSystem --> InteractionDB
NotificationSystem --> OutboxRepository
NotificationSystem --> SsePublisherRegistry
NotificationSystem ..> SessionTokenStore : validates active account

OutboxRepository ..> OutboxEvent : manages
TaskScheduler ..> NotificationWorker : triggers
NotificationWorker --> OutboxRepository
NotificationWorker --> InteractionDB
NotificationWorker --> SseNotificationChannel
NotificationWorker --> EmailNotificationChannel

SseNotificationChannel --> SsePublisherRegistry
SseNotificationChannel --> SessionTokenStore : validates session
SsePublisherRegistry --> SseEmitter : manages
EmailNotificationChannel --> JavaMailSender : SMTP/TLS
OutboxRecoveryHandler --> OutboxRepository

InteractionDB ..> Notification
InteractionDB ..> NotificationRecipient
@enduml
```

### 2.3.4. Biểu đồ phụ thuộc hệ thống con (`Subsystem Dependencies`)

**Hình 2.3.8: Biểu đồ phụ thuộc hệ thống con `NotificationSystem`**

```plantuml
@startuml
left to right direction
title Hình 2.3.8: Biểu đồ phụ thuộc hệ thống con NotificationSystem
skinparam packageStyle folder
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "NotificationSystem\n(from Business Services)" <<subsystem>> as S_Noti
package "ExternalSystemInterfaces\n(from Business Services)" as P_Ext
package "Domain::Interaction\n(from Business Services)" as P_DomI
package "Domain::User\n(from Business Services)" as P_DomU
package "Persistence\n(from Business Services)" as P_Per
package "Security Framework\n(from Middleware)" as M_Sec
package "Scheduler & Async Execution Engine\n(from Middleware)" as M_Async
package "HTTP & Mail Client\n(from Middleware)" as M_Http
package "Web Transport & JSON\n(from Middleware)" as M_Web

S_Noti ..> P_Ext : <<realizes>> INotificationSystem
S_Noti ..> P_DomI : <<uses>> Notification, NotificationRecipient
S_Noti ..> P_DomU : <<uses>> Account
S_Noti ..> P_Per : <<uses>> InteractionDB, OutboxEvent
S_Noti ..> M_Sec : <<uses>> SessionTokenStore, SecurityContext
S_Noti ..> M_Async : <<uses>> AsyncWorkerThread
S_Noti ..> M_Http : <<uses>> JavaMailSender (SMTP/TLS)
S_Noti ..> M_Web : <<uses>> Spring Web MVC (SseEmitter)
@enduml
```
