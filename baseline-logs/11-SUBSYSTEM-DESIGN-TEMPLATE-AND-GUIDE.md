# Baseline Log 11: Tài liệu Thiết kế Hệ thống con — Khung chuẩn, Quy ước & Tổng hợp (6 Subsystems, 36 Sơ đồ PlantUML)

- **Dự án:** Hệ thống Quản lý Hoạt động Nghiên cứu Khoa học (NCKH) cấp Khoa — Nhóm 1 (UET)
- **Giai đoạn:** Thiết kế Chi tiết — Bước 2: Thiết kế Hệ thống con (*Subsystem Design*, sau *Use-Case Design* tại `10`–`10d`)
- **Phiên bản:** `v1.0` (05/12/2026)
- **Căn cứ học thuật & kiến trúc:**
  - `Lecture 12: Subsystem Design` (`slide_12_SubsystemDesign.pdf` — 4 bước thiết kế, nguyên tắc đóng gói Slide 6–7, 12, kiểm chuẩn Slide 28 & 33)
  - `Eg_12_SSDesignSolutionRpt.pdf` (IBM Rational Payroll System — Subsystem Design Solution Report)
  - Mẫu tài liệu UET (`12. Subsystem Design.docx`) và góp ý giảng viên (`rut_kinh_nghiem.md`)
  - Bộ 4 tài liệu Kiến trúc đã chốt của Nhóm 1 (`DE v1.6`, `DM v1.6`, `RT v1.2`, `DA v1.1`) và bộ `Use-Case Design v1.2` (`10`, `10a`–`10d`)
- **Bộ file liên kết trong `baseline-logs/`:**
  - `11-SUBSYSTEM-DESIGN-TEMPLATE-AND-GUIDE.md` (Tệp này: Phần 1 Giới thiệu, Quy ước UML, Tích hợp Cơ chế Thiết kế, Sơ đồ tổng thể, Phần 3 Kiểm chuẩn & Truy vết)
  - `11a-SSD-UNIVERSITY-FACULTY-NOTIFICATION.md` (Mục 2.1 `UniversityDBSystem`, Mục 2.2 `FacultyManagementSystem`, Mục 2.3 `NotificationSystem` — 17 sơ đồ)
  - `11b-SSD-FILESECURITY-SCHEDULER-AUDIT.md` (Mục 2.4 `FileSecurityAndStorageSystem`, Mục 2.5 `BackgroundJobSchedulerSystem`, Mục 2.6 `AuditLogSystem` — 18 sơ đồ)

---

# 1. Giới thiệu

## 1.1. Mục đích

Tài liệu **Thiết kế Hệ thống con (Subsystem Design)** đặc tả chi tiết cấu trúc nội bộ, cách phân bổ hành vi cho từng thao tác giao diện và các quan hệ phụ thuộc ra bên ngoài của **06 hệ thống con (Subsystems)** đã được định danh trong giai đoạn Thiết kế Kiến trúc (`Tài liệu Xác định các phần tử thiết kế`, `Tài liệu Xác định các cơ chế thiết kế`) và được triệu gọi gián tiếp qua tầng giao diện trong giai đoạn Thiết kế Ca sử dụng (`10`–`10d`).

Cụ thể, tài liệu này giải quyết trực tiếp ba mục tiêu cốt lõi theo chuẩn *Lecture 12: Subsystem Design* và góp ý chuyên môn của giảng viên:
1. **Hiện thực hóa 100% thao tác giao diện (`Interface Realizations`):** Mỗi thao tác (operation) khai báo trên 06 giao diện `<<Interface>>` thuộc gói `Business Services::ExternalSystemInterfaces` đều có biểu đồ tuần tự thiết kế (Interaction / Sequence Diagram) mô tả rõ cách `<<subsystem proxy>>` điều phối các phần tử nội bộ, hạ tầng Persistence/Middleware và tác nhân ngoài để hoàn thành cam kết giao diện.
2. **Làm rõ tích hợp 07 cơ chế thiết kế vào từng hệ thống con:** Chuyển hóa trọn vẹn các luồng chạy ngầm (*Transactional Outbox*, *Persistent Retry & Exponential Backoff*, *ScheduledJob Execution*, *Startup Recovery B3*, *Fail-closed ClamAV Scan*, *Append-only Audit & Score Masking*) từ mức kiến trúc thành thiết kế chi tiết sẵn sàng cho bước Thiết kế Lớp (*Class Design*) và Cài đặt (*Implementation*).
3. **Bảo đảm nguyên tắc đóng gói tuyệt đối (`Encapsulation`):** Xác lập ranh giới rõ ràng giữa giao diện công khai (`ExternalSystemInterfaces`) và các lớp cài đặt nội bộ (không có phần tử nội bộ nào mang tầm nhìn `public`), đồng thời xác minh chiều phụ thuộc một chiều, không phụ thuộc vòng và không gọi ngược lên tầng `Application`.

## 1.2. Phạm vi

Tài liệu bao phủ toàn bộ **06 hệ thống con** thuộc tầng `Business Services (Server Side)` của Hệ thống Quản lý Hoạt động NCKH cấp Khoa:
1. `UniversityDBSystem` (hiện thực `IUniversityDBSystem` — 01 thao tác giao diện)
2. `FacultyManagementSystem` (hiện thực `IFacultyManagementSystem` — 02 thao tác giao diện + 02 luồng worker & phục hồi)
3. `NotificationSystem` (hiện thực `INotificationSystem` — 04 thao tác giao diện + 02 luồng worker SSE/Email & phục hồi)
4. `FileSecurityAndStorageSystem` (hiện thực `IFileSecurityAndStorageSystem` — 02 thao tác giao diện + 01 luồng đối soát/dọn tệp mồ côi)
5. `BackgroundJobSchedulerSystem` (hiện thực `IBackgroundJobSchedulerSystem` — 06 thao tác giao diện + 01 luồng lập lịch & thực thi nền)
6. `AuditLogSystem` (hiện thực `IAuditLogSystem` — 02 thao tác giao diện)

Tổng cộng tài liệu cung cấp **36 biểu đồ UML thiết kế** (gồm **01** biểu đồ phụ thuộc tổng thể, **17** biểu đồ tuần tự hiện thực hóa 17 thao tác giao diện, **06** biểu đồ tuần tự cho các tiến trình nền/phục hồi/đối soát cốt lõi, **06** biểu đồ lớp cấu trúc nội bộ hệ thống con và **06** biểu đồ lớp phụ thuộc hệ thống con).

## 1.3. Định nghĩa, thuật ngữ và từ viết tắt

| Thuật ngữ / Viết tắt | Giải nghĩa |
| :--- | :--- |
| **Subsystem (`<<subsystem>>`)** | Hệ thống con đóng gói một nhóm trách nhiệm kỹ thuật/tích hợp độc lập trong tầng `Business Services`, chỉ giao tiếp ra ngoài qua `<<Interface>>`. |
| **Subsystem Proxy (`<<subsystem proxy>>`)** | Lớp đại diện nằm bên trong hệ thống con, trực tiếp hiện thực (`..|>`) giao diện `I*System` bên ngoài và điều phối các lớp nội bộ của hệ thống con. |
| **ExternalSystemInterfaces** | Gói thuộc `Business Services` chứa toàn bộ 06 giao diện `I*System` và 04 hợp đồng dữ liệu `DTO/Enum` (`FileData`, `AttachmentType`, `AuditEvent`, `AuditLogFilter`). |
| **Transactional Outbox** | Mẫu thiết kế lưu bản ghi sự kiện (`OutboxEvent`) trong cùng giao dịch CSDL nghiệp vụ rồi giao cho `AsyncWorkerThread` phân phối bất đồng bộ sau khi giao dịch `COMMIT`. |
| **Fail-closed** | Nguyên tắc bảo mật từ chối phát hành tệp ngay khi phát hiện mã độc hoặc khi dịch vụ quét (`ClamAV/clamd`) không khả dụng. |
| **Idempotency Key** | Khóa định danh duy nhất cho một tác vụ gửi dữ liệu ra ngoài (như `FacultySyncTask.idempotencyKey`) giúp đầu nhận loại bỏ xử lý trùng khi thử lại hoặc phục hồi. |
| **Startup Recovery (`B3`)** | Cơ chế phục hồi chạy khi ứng dụng Spring Boot khởi động lại sau sự cố (sau khi tiến trình JVM cũ đã dừng hẳn), đặt lại các tác vụ dở dang ở trạng thái `RUNNING` về `PENDING` và xử lý bù các tác vụ quá hạn. |
| **SSE (`Server-Sent Events`)** | Giao thức đẩy thông báo một chiều thời gian thực từ máy chủ Spring Web MVC (`SseEmitter`) xuống trình duyệt qua HTTPS mà không giữ khóa giao dịch CSDL. |
| **RPO / RTO** | *Recovery Point Objective* (mục tiêu điểm phục hồi dữ liệu) / *Recovery Time Objective* (mục tiêu thời gian khôi phục dịch vụ). |

## 1.4. Tài liệu tham khảo

- [1] IEEE Std 830-1998, *IEEE Recommended Practice for Software Requirements Specifications*.
- [2] Bài giảng môn *Phân tích và Thiết kế Hướng đối tượng* — **Lecture 12: Subsystem Design** (`slide_12_SubsystemDesign.pdf`).
- [3] IBM Rational Unified Process, *Payroll System — Subsystem Design Solution Report* (`Eg_12_SSDesignSolutionRpt.pdf`).
- [4] Tài liệu *Xác định các phần tử thiết kế (Identify Design Elements)* `v1.6` — Nhóm 1.
- [5] Tài liệu *Xác định các cơ chế thiết kế (Identify Design Mechanisms)* `v1.6` — Nhóm 1.
- [6] Tài liệu *Mô tả Kiến trúc Thực thi (Describe Run-time Architecture)* `v1.2` — Nhóm 1.
- [7] Tài liệu *Mô tả Kiến trúc Phân tán (Describe Distribution)* `v1.1` — Nhóm 1.
- [8] Tài liệu *Thiết kế Ca sử dụng (Use-Case Design — 19 UC, 192 sơ đồ)* `v1.2` — Nhóm 1 (`baseline-logs/10`, `10a`–`10d`).

## 1.5. Phương pháp luận, Quy ước UML và Tích hợp Cơ chế Thiết kế

### 1.5.1. Quy trình 04 bước thiết kế cho mỗi Hệ thống con

Áp dụng đúng quy trình của *Lecture 12: Subsystem Design (Slide 8)* kết hợp yêu cầu diễn giải tích hợp cơ chế thiết kế, mỗi hệ thống con trong Phần 2 được trình bày thống nhất theo 04 mục con:
1. **Tổng quan & Tích hợp các Cơ chế Thiết kế:** Tóm tắt trách nhiệm giao diện, ánh xạ các cơ chế thiết kế cụ thể (`Persistence/TX`, `Outbox`, `Retry/Backoff/Idempotency`, `Fail-closed`, `Append-only/Masking`, `Recovery B3`), và phân bổ luồng thực thi (`HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread`, `ClamAVProcess`).
2. **Hiện thực hóa giao diện (`Interface Realizations`):** Biểu đồ tuần tự thiết kế cho **từng operation** của giao diện `I*System` (và các biểu đồ tuần tự tiến trình nền/phục hồi liên kết trực tiếp để khép kín vòng đời bất đồng bộ).
3. **Biểu đồ các phần tử nội bộ hệ thống con (`Subsystem Elements`):** Biểu đồ lớp (Class Diagram) mô tả giao diện bên ngoài (`from ExternalSystemInterfaces`), lớp `<<subsystem proxy>>` hiện thực giao diện đó, toàn bộ các lớp/thực thể kỹ thuật nội bộ với thuộc tính, phương thức, tầm nhìn (`~`/`-`), bội số và quan hệ với `Domain`, `Persistence`, `Middleware`.
4. **Biểu đồ phụ thuộc hệ thống con (`Subsystem Dependencies`):** Biểu đồ phụ thuộc mức gói/hệ thống con thể hiện đầy đủ các gói và giao diện mà hệ thống con sử dụng.

### 1.5.2. Quy ước UML bắt buộc tuân thủ (Lecture 12 Slide 6, 7, 12, 28, 33)

1. **Không hiển thị Giao diện của chính hệ thống con trên Biểu đồ tuần tự nội bộ:** Theo *Lecture 12 Slide 12* và *IBM Payroll (`Eg_12`)*, khi đặc tả cách hệ thống con `XSystem` hiện thực thao tác `IXSystem::op()`, tác nhân gọi (ví dụ `:UniversityClient`, `:FacultyClient`, `:NotificationClient`) gửi trực tiếp thông điệp `op()` tới thực thể **`:XSystem`** (vai trò `<<subsystem proxy>>`), **không** đặt đường đời `:IXSystem` ở giữa. Ngược lại, khi `XSystem` cần gọi sang một **hệ thống con khác `YSystem`** (ví dụ `BackgroundJobSchedulerSystem` gọi `INotificationSystem`), đường đời đích là **`:IYSystem`** (chỉ phụ thuộc giao diện) và **tuyệt đối không** vẽ thông điệp đi ra từ `:IYSystem`.
2. **Đóng gói tuyệt đối (`Zero Public Internal Visibility`):** Theo *Lecture 12 Slide 6–7 & 28*, không có bất kỳ lớp cài đặt nội bộ nào bên trong hệ thống con mang tầm nhìn công khai (`+`). Tất cả các lớp trợ giúp, adapter, worker, mapper, repository nội bộ sử dụng tầm nhìn gói (`~` package-private) hoặc riêng tư (`-` private). Duy nhất các thao tác hiện thực hợp đồng giao diện trên `<<subsystem proxy>>` mang tầm nhìn công khai (`+`).
3. **Tách biệt ranh giới tầng (`No Upward Call`):** Mọi luồng worker nền (`FacultySyncWorker`, `NotificationWorker`, `ScheduledJobHandler`, `AttachmentReconciliationService`) chỉ gọi các lớp trong `Business Services` (`Persistence`, `Domain`, `ExternalSystemInterfaces`) và `Middleware`, **tuyệt đối không gọi ngược lên các `*Manager` thuộc tầng `Application`**.
4. **Hợp đồng đồng bộ với `DE`/`DM`/`UCD`:**
   - `FacultySyncTask` (07 thuộc tính) nằm trong `Business Services::FacultyManagementSystem`; `ScheduledJob` (08 thuộc tính) nằm trong `Business Services::BackgroundJobSchedulerSystem`.
   - `OutboxEvent` và `AttachmentDB` thuộc gói `Business Services::Persistence` (theo `DE` Bảng 4.1); trong đó `AttachmentDB` chỉ được `FileSecurityAndStorageSystem` truy cập nội bộ, không lộ ra tầng `Application` (khớp `UCD 10 v1.2`).
   - Toàn bộ 5 gói `Middleware` chuẩn (`Security Framework`, `ORM & RDBMS Driver`, `Scheduler & Async Execution Engine`, `HTTP & Mail Client`, `File Storage & Malware Scanner Engine`) cộng `Web Transport & JSON` (Spring Web MVC `SseEmitter` cho `NotificationSystem`) tuân thủ đúng chiều phụ thuộc một chiều của `DM Hình 3.2` và `DA`: chỉ `Persistence` (và ngoại lệ có chủ ý `Application`) phụ thuộc trực tiếp `ORM & RDBMS Driver`.

### 1.5.3. Ma trận tổng hợp 06 Hệ thống con và Tích hợp Cơ chế Thiết kế

| STT | Hệ thống con (`<<subsystem>>`) | Giao diện (`ExternalSystemInterfaces`) | Số thao tác | Cơ chế Thiết kế tích hợp cốt lõi | Luồng thực thi (`DM 4.1`) |
| :---: | :--- | :--- | :---: | :--- | :--- |
| 2.1 | `UniversityDBSystem` | `IUniversityDBSystem` | 1 | Read-only REST Proxy/Adapter, Spring `RestClient` với connect/read timeout hữu hạn, ánh xạ chọn lọc không ghi đè trường tự khai báo | `HttpRequestThread` |
| 2.2 | `FacultyManagementSystem` | `IFacultyManagementSystem` | 2 (+2 nền) | Transactional Task Creation cùng TX đóng ca, `approvedPayload` bất biến, `idempotencyKey`, `AsyncWorkerThread` ngoài khóa DB, Exponential Backoff + `Retry-After`, `FAILED_INTERVENTION_REQUIRED`, Startup Recovery `B3` | `HttpRequestThread`, `AsyncWorkerThread` |
| 2.3 | `NotificationSystem` | `INotificationSystem` | 4 (+2 nền) | Transactional Outbox (`OutboxEvent`), tách `NotificationRecipient` với `UNIQUE(notificationId, accountId)`, SSE `< 1,0s` + kiểm tra `SessionTokenStore.validate` + reconnect catch-up, SMTP/TLS retry backoff, thu hồi Web + hủy Outbox chờ, Startup Recovery `B3` | `HttpRequestThread`, `AsyncWorkerThread` |
| 2.4 | `FileSecurityAndStorageSystem` | `IFileSecurityAndStorageSystem` | 2 (+1 bảo trì) | Chuỗi khép kín `verify → scan → store`, hạn mức động từ `SystemConfig` (CV ≤ 5MB, khác ≤ 50MB), chặn đuôi nguy hiểm, `ClamAV/clamd` **fail-closed** + Audit `REQUIRES_NEW` + cảnh báo Admin, SHA-256 + `FileStorage` độc lập + `AttachmentDB`, phân quyền đối tượng không lộ URL trực tiếp, đối soát checksum & dọn tệp mồ côi | `HttpRequestThread`, `ClamAVProcess`, đối soát nền |
| 2.5 | `BackgroundJobSchedulerSystem` | `IBackgroundJobSchedulerSystem` | 6 (+1 nền) | `ScheduledJob` bền vững (8 thuộc tính), lưu `targetId` không giữ danh sách cũ, khóa bi quan / kiểm tra `scheduleVersion` chống race condition, không gọi ngược `Application`, đồng hồ máy chủ, retry ở `REQUIRES_NEW`, `executeFallbackRecovery()` bù 100% job lỡ | `HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread` |
| 2.6 | `AuditLogSystem` | `IAuditLogSystem` | 2 | Append-only (`INSERT`/`SELECT` DB grants), lưu trữ ≥ 24 tháng, `AuditEventSanitizer` lọc tuyệt đối mật khẩu & session token, `Propagation.REQUIRED` vs `REQUIRES_NEW` qua ranh giới proxy, cảnh báo an ninh ≤ 1 phút, `@PreAuthorize("hasRole('ADMIN')")` & `-maskScoreForAdmin(logs)` trên bản sao tách Persistence Context | `HttpRequestThread`, `AsyncWorkerThread` |

### 1.5.4. Biểu đồ Phụ thuộc Tổng thể của 06 Hệ thống con

**Hình 1.1: Biểu đồ phụ thuộc tổng thể giữa 06 Hệ thống con, ExternalSystemInterfaces, Domain, Persistence và Middleware**

```plantuml
@startuml
left to right direction
title Hình 1.1: Tổng quan Quan hệ Phụ thuộc của 06 Hệ thống con (Business Services -> Middleware)
skinparam packageStyle folder
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 11

package "Business Services" {
  package "ExternalSystemInterfaces" as ExtIf {
    interface IUniversityDBSystem <<Interface>>
    interface IFacultyManagementSystem <<Interface>>
    interface INotificationSystem <<Interface>>
    interface IFileSecurityAndStorageSystem <<Interface>>
    interface IBackgroundJobSchedulerSystem <<Interface>>
    interface IAuditLogSystem <<Interface>>
  }

  package "UniversityDBSystem" <<subsystem>> as S_Uni
  package "FacultyManagementSystem" <<subsystem>> as S_Fac
  package "NotificationSystem" <<subsystem>> as S_Noti
  package "FileSecurityAndStorageSystem" <<subsystem>> as S_File
  package "BackgroundJobSchedulerSystem" <<subsystem>> as S_Job
  package "AuditLogSystem" <<subsystem>> as S_Aud

  package "Domain" as P_Dom
  package "Persistence" as P_Per
}

package "Middleware" {
  package "Security Framework" as M_Sec
  package "ORM & RDBMS Driver" as M_Orm
  package "Scheduler & Async Execution Engine" as M_Async
  package "HTTP & Mail Client" as M_Http
  package "File Storage & Malware Scanner Engine" as M_File
  package "Web Transport & JSON" as M_Web
}

' Realizations / Dependencies to ExternalSystemInterfaces
S_Uni ..> ExtIf : <<realizes>> IUniversityDBSystem
S_Fac ..> ExtIf : <<realizes>> IFacultyManagementSystem\n<<uses>> INotificationSystem, IAuditLogSystem
S_Noti ..> ExtIf : <<realizes>> INotificationSystem
S_File ..> ExtIf : <<realizes>> IFileSecurityAndStorageSystem\n<<uses>> IAuditLogSystem, INotificationSystem
S_Job ..> ExtIf : <<realizes>> IBackgroundJobSchedulerSystem\n<<uses>> INotificationSystem,\nIFacultyManagementSystem, IAuditLogSystem
S_Aud ..> ExtIf : <<realizes>> IAuditLogSystem\n<<uses>> INotificationSystem

' Domain & Persistence
S_Uni ..> P_Dom
S_Fac ..> P_Dom
S_Fac ..> P_Per
S_Noti ..> P_Dom
S_Noti ..> P_Per
S_File ..> P_Dom
S_File ..> P_Per
S_Job ..> P_Dom
S_Job ..> P_Per
S_Aud ..> P_Dom
S_Aud ..> P_Per

P_Per ..> P_Dom
P_Per ..> M_Orm

' Middleware Dependencies
S_Uni ..> M_Http
S_Fac ..> M_Http
S_Fac ..> M_Async
S_Noti ..> M_Http
S_Noti ..> M_Async
S_Noti ..> M_Sec
S_Noti ..> M_Web : SSE (SseEmitter)
S_File ..> M_File
S_File ..> M_Sec
S_Job ..> M_Async
S_Aud ..> M_Sec
@enduml
```

---

# 2. Thiết kế chi tiết 06 Hệ thống con

> Nội dung chi tiết của từng hệ thống con (gồm diễn giải tích hợp cơ chế thiết kế, toàn bộ biểu đồ tuần tự hiện thực hóa giao diện & luồng nền/phục hồi, biểu đồ lớp nội bộ và biểu đồ phụ thuộc) được tách thành hai tệp log chuyên biệt để thuận tiện rà soát, chỉnh sửa mã PlantUML và sinh tài liệu Word:
> - **Mục 2.1 – 2.3:** Xem [`11a-SSD-UNIVERSITY-FACULTY-NOTIFICATION.md`](./11a-SSD-UNIVERSITY-FACULTY-NOTIFICATION.md) (`UniversityDBSystem`, `FacultyManagementSystem`, `NotificationSystem` — **17 sơ đồ**).
> - **Mục 2.4 – 2.6:** Xem [`11b-SSD-FILESECURITY-SCHEDULER-AUDIT.md`](./11b-SSD-FILESECURITY-SCHEDULER-AUDIT.md) (`FileSecurityAndStorageSystem`, `BackgroundJobSchedulerSystem`, `AuditLogSystem` — **18 sơ đồ**).

---

# 3. Kiểm chuẩn Thiết kế Hệ thống con và Ma trận Truy vết

## 3.1. Ma trận Truy vết 17 Thao tác Giao diện & 06 Luồng Nền sang Sơ đồ Tuần tự

| Mã | Giao diện / Thành phần | Thao tác (Operation / Background Flow) | Sơ đồ Tuần tự | Tệp Log | Cơ chế Thiết kế kiểm chứng |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | `IUniversityDBSystem` | `syncStudentAcademicInfo(studentCode : String) : StudentProfile` | Hình 2.1.1 | `11a` | Read-only REST Proxy, Timeout, Selective Mapping |
| 2 | `IFacultyManagementSystem` | `exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String` | Hình 2.2.1 | `11a` | Same-TX Task Creation, Immutable Payload, Idempotency Key |
| 3 | `IFacultyManagementSystem` | `retrySync(taskId : String) : void` | Hình 2.2.2 | `11a` | State Guard (`FAILED_INTERVENTION_REQUIRED`), Re-queue No-HTTP |
| 4 | *(Nền)* `FacultySyncWorker` | `processPendingSyncTasks()` | Hình 2.2.3 | `11a` | Atomic Claim, Out-of-TX HTTPS, Backoff + `429 Retry-After`, Alert |
| 5 | *(Phục hồi)* `FacultySyncRecoveryHandler` | `recoverInterruptedTasks()` | Hình 2.2.4 | `11a` | Startup Recovery `B3` (`RUNNING → PENDING`), Idempotency |
| 6 | `INotificationSystem` | `sendUserNotification(recipient : Account, notification : Notification) : void` | Hình 2.3.1 | `11a` | Transactional Outbox, `UNIQUE(notificationId, accountId)` |
| 7 | `INotificationSystem` | `broadcastNotification(recipients : List<Account>, notification : Notification) : void` | Hình 2.3.2 | `11a` | Batch `NotificationRecipient` + `OutboxEvent` trong cùng TX |
| 8 | `INotificationSystem` | `revokeNotification(notification : Notification) : boolean` | Hình 2.3.3 | `11a` | Soft Revoke Web + Cancel Pending Outbox (SMTP non-revocable) |
| 9 | `INotificationSystem` | `markAsRead(recipient : Account, notification : Notification) : void` | Hình 2.3.4 | `11a` | Active Session Ownership Check + Per-recipient `readAt` |
| 10 | *(Nền)* `NotificationWorker` | `pollAndDispatchOutbox()` | Hình 2.3.5 | `11a` | Atomic Claim, Revoke Check, SSE Session Check & Catch-up, SMTP Retry |
| 11 | *(Phục hồi)* `OutboxRecoveryHandler` | `recoverInterruptedOutboxEvents()` | Hình 2.3.6 | `11a` | Startup Recovery `B3` + Dedup Check |
| 12 | `IFileSecurityAndStorageSystem` | `uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata` | Hình 2.4.1 | `11b` | Dynamic Config Limit, Blocklist, Fail-closed ClamAV, `REQUIRES_NEW` Audit, SHA-256, `AttachmentDB` |
| 13 | `IFileSecurityAndStorageSystem` | `retrieveAttachment(fileId : String) : FileData` | Hình 2.4.2 | `11b` | Object-level Auth Guard, No Direct URL, `UNAVAILABLE` Self-heal |
| 14 | *(Bảo trì)* `AttachmentReconciliationService` | `reconcileChecksumsAndOrphans()` | Hình 2.4.3 | `11b` | Post-restore Checksum Verification & Orphan File Cleanup |
| 15 | `IBackgroundJobSchedulerSystem` | `schedulePhaseGateJobs(period : ResearchPeriod) : void` | Hình 2.5.1 | `11b` | Persistent `ScheduledJob` (8 attrs), `scheduleVersion` Bump, 7 Working Days |
| 16 | `IBackgroundJobSchedulerSystem` | `scheduleShiftJobs(shift : RegistrationShift) : void` | Hình 2.5.2 | `11b` | `scheduleVersion` Invalidation, Cancel-safe (`CANCELLED` creates no jobs) |
| 17 | `IBackgroundJobSchedulerSystem` | `scheduleAppointmentReminder(appointment : Appointment) : void` | Hình 2.5.3 | `11b` | `scheduledAt - 30 min`, Target-ID Only |
| 18 | `IBackgroundJobSchedulerSystem` | `cancelAppointmentReminder(appointment : Appointment) : void` | Hình 2.5.4 | `11b` | Mark `CANCELLED` + Version Invalidation |
| 19 | `IBackgroundJobSchedulerSystem` | `scheduleReportDeadlineJob(period : ResearchPeriod) : void` | Hình 2.5.5 | `11b` | Server Clock Deadline + Internal `-markOverdueReports(periodId)` |
| 20 | `IBackgroundJobSchedulerSystem` | `executeFallbackRecovery() : void` | Hình 2.5.6 | `11b` | SpringBoot Startup Recovery (`RUNNING → PENDING` + Overdue Catch-up) |
| 21 | *(Nền)* `ScheduledJobHandler` | `pollDueJobs()` → `execute(job)` | Hình 2.5.7 | `11b` | Atomic Claim, Pessimistic Lock/`scheduleVersion`, No Upward Call, `REQUIRES_NEW` Retry |
| 22 | `IAuditLogSystem` | `recordImmutableLog(event : AuditEvent) : AuditLog` | Hình 2.6.1 | `11b` | Sanitizer (No Secrets), `REQUIRED` vs `REQUIRES_NEW` Proxy Boundary, Critical Alert ≤ 1 min |
| 23 | `IAuditLogSystem` | `retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>` | Hình 2.6.2 | `11b` | `@PreAuthorize("hasRole('ADMIN')")`, Read-only `SELECT`, Detached `-maskScoreForAdmin(logs)` |

## 3.2. Bảng Kiểm chuẩn Thiết kế Hệ thống con (Checkpoints — Lecture 12 Slide 28 & 33)

| STT | Hạng mục Kiểm chuẩn (*Lecture 12 Slide 28 & 33*) | Trạng thái | Bằng chứng xác minh trong tài liệu |
| :-: | :--- | :---: | :--- |
| 1 | Mỗi `<<Interface>>` mà hệ thống con cung cấp có quan hệ **Realization (`..|>`)** từ lớp `<<subsystem proxy>>` tương ứng? | **Đạt (6/6)** | Toàn bộ 6 biểu đồ lớp nội bộ (Hình 2.1.2, 2.2.5, 2.3.7, 2.4.4, 2.5.8, 2.6.3) đều vẽ rõ `Proxy ..|> I*System`. |
| 2 | Mỗi `<<Interface>>` mà hệ thống con tiêu thụ từ hệ thống con khác đều được biểu diễn bằng quan hệ **Dependency (`..>`)** chỉ tới giao diện (không trỏ vào lớp nội bộ)? | **Đạt (100%)** | `FacultyManagementSystem`, `FileSecurityAndStorageSystem`, `BackgroundJobSchedulerSystem` và `AuditLogSystem` chỉ phụ thuộc `INotificationSystem`, `IFacultyManagementSystem`, `IAuditLogSystem` thuộc `ExternalSystemInterfaces`. |
| 3 | **Không có bất kỳ phần tử nội bộ nào** của hệ thống con mang tầm nhìn công khai (`public` / `+`)? | **Đạt (100%)** | Mọi lớp trợ giúp nội bộ (`Adapter`, `Mapper`, `Worker`, `Repository`, `Serializer`, `Policy`, `Guard`, `Handler`, `Sanitizer`, `Filter`) đều dùng tầm nhìn `~` (package-private) hoặc `-` (private). |
| 4 | **100% thao tác giao diện** (17/17 operations) có Biểu đồ tuần tự thiết kế hiện thực hóa hành vi? | **Đạt (17/17)** | Bao phủ đầy đủ từ Hình 2.1.1 đến Hình 2.6.2; kèm 06 biểu đồ tuần tự luồng nền/phục hồi/đối soát khép kín vòng đời bất đồng bộ. |
| 5 | Không có thông điệp đi ra từ `<<Interface>>` và không vẽ `I*System` của chính hệ thống con trên Sequence Diagram nội bộ? | **Đạt (100%)** | Đã kiểm chứng tự động trên toàn bộ 23 Sequence Diagrams: Client gọi thẳng `:SubsystemProxy`; các giao diện hệ thống con khác (`:INotificationSystem`, `:IFacultyManagementSystem`, `:IAuditLogSystem`) chỉ là đích nhận lời gọi. |
| 6 | Tích hợp đầy đủ 07 cơ chế thiết kế và tôn trọng tuyệt đối kiến trúc phân tầng (`DE`/`DM`/`RT`/`DA`)? | **Đạt (100%)** | Không có lời gọi ngược `Worker → Application Manager`; chỉ `Persistence` phụ thuộc `ORM & RDBMS Driver` trên biểu đồ phụ thuộc gói; mọi thuộc tính thực thể kỹ thuật (`FacultySyncTask` 7 thuộc tính, `ScheduledJob` 8 thuộc tính) khớp 100% `DE v1.6` và `DM v1.6`. |
