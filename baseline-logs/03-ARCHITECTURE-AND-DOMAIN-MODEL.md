# 03 — Phân tích Kiến trúc & Mô hình Miền 20 Thực thể (`Phân tích kiến trúc.pdf`)

> **Nguồn:** `Report _ Assignment 2\Phân tích kiến trúc.pdf` (v2.0, 18/11/2026, 44 trang — đã đọc trực tiếp **100% văn bản và toàn bộ 13 ảnh sơ đồ**: `Hình 3.1.1`–`Hình 3.1.5`, `Hình 6.1.1`–`Hình 6.1.6`, `Hình 7.1`, `Hình 7.2.2`).

---

## 1. Kiến trúc lựa chọn & Khung nhìn Logic mức cao (`Hình 7.1` & `Hình 7.2.2`)

- **Kiến trúc nền tảng lựa chọn:** **Kiến trúc Phân tầng (Layered Architecture)** kết hợp nguyên lý **Boundary–Control–Entity (MVC/RUP)** ở tầng trên (được chọn sau khi so sánh với *Pipes and Filters*, *Blackboard* và *MVC thuần túy*).
- **5 gói logic ở pha Phân tích (`Hình 7.1` trang 39):**
  - `<<layer>> Presentation` (lớp `<<boundary>>`) `-->` `<<layer>> Application` (lớp `<<control>>`)
  - `<<layer>> Application` `-->` `<<layer>> Domain` (lớp `<<entity>>`), `<<layer>> Persistence`, `<<layer>> Services`
  - `<<layer>> Persistence` `-->` `<<layer>> Domain`
  - **Quy tắc bất biến:** Phụ thuộc một chiều từ trên xuống dưới, **tuyệt đối không phụ thuộc vòng tròn**. *(Sang pha Thiết kế kiến trúc As3: tách thêm tầng `Middleware` ở dưới cùng, gom `Domain`, `Persistence`, `ExternalSystemInterfaces` và 6 Subsystems vào tầng `Business Services`.)*
- **Phụ thuộc 5 gói con trong `Domain` (`Hình 7.2.2` trang 40):**
  - `User` là gói nền tảng (không phụ thuộc gói con nào).
  - `ResearchTopic` `-->` `User`
  - `Evaluation` `-->` `User`, `ResearchTopic`
  - `Interaction` `-->` `User`, `ResearchTopic`
  - `Admin` `-->` `User`

---

## 2. Toàn bộ 20 Lớp Thực thể, Thuộc tính, 15 Enum & Multiplicity (trích trực tiếp từ ảnh `Hình 3.1.1`–`Hình 3.1.5`)

> [!IMPORTANT]
> Toàn bộ kiểu dữ liệu, **15 Enum** và **multiplicity** dưới đây chỉ có bên trong 5 ảnh sơ đồ của `Phân tích kiến trúc.pdf` (trang 14–16), không được liệt kê đầy đủ trong phần text. Đây là căn cứ gốc cho Thiết kế Lớp và Thiết kế CSDL.

### 2.1. Gói `User` (`Hình 3.1.1` trang 14) — 7 lớp Entity

| Lớp | Stereotype | Thuộc tính & Kiểu dữ liệu (trích nguyên văn từ ảnh) |
| :--- | :--- | :--- |
| **`Account`** | `<<Abstract>>` | `-username : String`<br>`-email : String`<br>`-fullName : String`<br>`-department : String`<br>`-roles : AccountRoleEnum[1..*]`<br>`-status : AccountStatusEnum`<br>`-failedLoginAttempts : int`<br>`-lockedUntil : DateTime` |
| **`StudentAccount`** | `<<entity>>` | `-studentCode : String`<br>`-className : String`<br>`-academicYear : String` |
| **`LecturerAccount`** | `<<entity>>` | `-lecturerCode : String`<br>`-academicTitle : String`<br>`-specialization : String`<br>`-generalScheduleNote : String` |
| **`CouncilMemberAccount`** | `<<entity>>` | `-councilRole : String`<br>`-expertiseArea : String` |
| **`DeanAccount`** | `<<entity>>` | `-facultyName : String`<br>`-termPeriod : String` |
| **`AdminAccount`** | `<<entity>>` | `-adminLevel : String` |
| **`StudentProfile`** | `<<entity>>` | `-gpa : float`<br>`-cpa : float`<br>`-phoneNumber : String`<br>`-skills : String[]`<br>`-experiences : String`<br>`-researchInterests : String[]`<br>`-cvAttachmentUrl : String`<br>`-updatedAt : DateTime` |

- **Quan hệ trên ảnh `Hình 3.1.1`:**
  - `StudentAccount`, `LecturerAccount`, `CouncilMemberAccount`, `DeanAccount`, `AdminAccount` ──▷ `Account` (Generalization).
  - Note trên ảnh: **`Generalization Set: {overlapping}`** áp dụng cho `LecturerAccount`, `CouncilMemberAccount`, `DeanAccount` (1 tài khoản có thể đồng thời giữ nhiều vai trò nghiệp vụ với cùng 1 định danh `Account` duy nhất).
  - `StudentAccount` `1` ◆─── `0..1` `StudentProfile` (Composition).

---

### 2.2. Gói `ResearchTopic` (`Hình 3.1.2` trang 14) — 5 lớp Entity

| Lớp | Stereotype | Thuộc tính & Kiểu dữ liệu (trích nguyên văn từ ảnh) |
| :--- | :--- | :--- |
| **`ResearchPeriod`** | `<<entity>>` | `-periodName : String`<br>`-academicYear : String`<br>`-proposalStartDate : DateTime`<br>`-proposalEndDate : DateTime`<br>`-approvalEndDate : DateTime`<br>`-registrationStartDate : DateTime`<br>`-registrationEndDate : DateTime`<br>`-reportDeadline : DateTime`<br>`-defenseDate : DateTime`<br>`-resultPublishDate : DateTime`<br>`-status : PeriodStatusEnum` |
| **`RegistrationShift`** | `<<entity>>` | `-shiftName : String`<br>`-openTime : DateTime`<br>`-closeTime : DateTime`<br>`-minStudentQuota : int`<br>`-status : ShiftStatusEnum` |
| **`ResearchTopic`** | `<<entity>>` | `-topicCode : String`<br>`-title : String`<br>`-researchArea : String`<br>`-descriptionAndObjectives : String`<br>`-selectionCriteria : String`<br>`-expectedProducts : String`<br>`-maxQuota : int`<br>`-currentApprovedStudents : int`<br>`-guidanceDocumentUrls : String[]`<br>`-rejectionReason : String`<br>`-status : TopicStatusEnum` |
| **`TopicRegistration`** | `<<entity>>` | `-registeredAt : DateTime`<br>`-approvedOrRejectedAt : DateTime`<br>`-rejectionOrCancelReason : String`<br>`-status : RegistrationStatusEnum` |
| **`ProgressReport`** | `<<entity>>` | `-reportType : ReportTypeEnum`<br>`-phaseNumber : int`<br>`-progressNote : String`<br>`-attachmentFileUrl : String`<br>`-fileSizeMB : float`<br>`-submittedAt : DateTime`<br>`-lecturerComment : String`<br>`-processScore : float`<br>`-submissionStatus : ReportStatusEnum` |

- **Quan hệ & Bội số trên ảnh `Hình 3.1.2`:**
  - `ResearchPeriod` `1` ◆─── `0..*` `RegistrationShift` (Composition)
  - `ResearchPeriod` `1` ◆─── `0..*` `ResearchTopic` (Composition)
  - `RegistrationShift` `0..*` ◇─── `0..*` `ResearchTopic` (Aggregation)
  - `ResearchTopic` `1` ◆─── `0..*` `ProgressReport` (Composition)
  - `ResearchTopic` `1` ─── `0..*` `TopicRegistration` (Association)
  - `LecturerAccount` `1` ─── `0..*` `ResearchTopic` (Association)
  - `StudentAccount` `1` ─── `0..*` `TopicRegistration` (Association)
  - `StudentProfile` `1` ─── `0..*` `TopicRegistration` (Association — lưu ý văn bản trang 17 nói gắn bản sao chụp `StudentProfile` tại thời điểm nộp)

---

### 2.3. Gói `Evaluation` (`Hình 3.1.3` trang 15) — 3 lớp Entity

| Lớp | Stereotype | Thuộc tính & Kiểu dữ liệu (trích nguyên văn từ ảnh) |
| :--- | :--- | :--- |
| **`CouncilAssignment`** | `<<entity>>` | `-councilType : CouncilTypeEnum`<br>`-sessionOrder : int`<br>`-defenseRoomOrLink : String`<br>`-defenseTime : DateTime`<br>`-assignedAt : DateTime` |
| **`EvaluationRecord`** | `<<entity>>` | `-evaluationRound : EvaluationRoundEnum`<br>`-score : float`<br>`-comment : String`<br>`-evaluatedAt : DateTime`<br>`-isFinalized : boolean` |
| **`GradeAppeal`** | `<<entity>>` | `-targetScoreCategory : String`<br>`-appealReason : String`<br>`-evidenceFileUrl : String`<br>`-oldScore : float`<br>`-newAppealScore : float`<br>`-councilResolutionComment : String`<br>`-createdAt : DateTime`<br>`-resolvedAt : DateTime`<br>`-status : AppealStatusEnum` |

- **Quan hệ & Bội số trên ảnh `Hình 3.1.3`:**
  - `DeanAccount` `1` ─── `0..*` `CouncilAssignment`
  - `CouncilMemberAccount` `1..*` ─── `0..*` `CouncilAssignment`
  - `CouncilMemberAccount` `1` ─── `0..*` `EvaluationRecord`
  - `CouncilAssignment` `1` ─── `0..*` `EvaluationRecord`
  - `CouncilAssignment` `0..1` ─── `0..*` `GradeAppeal`
  - `ResearchTopic` `1` ─── `0..*` `EvaluationRecord`
  - `ResearchTopic` `1` ─── `0..*` `GradeAppeal`
  - `StudentAccount` `1` ─── `0..*` `GradeAppeal`

---

### 2.4. Gói `Interaction` (`Hình 3.1.4` trang 16) — 2 lớp Entity

| Lớp | Stereotype | Thuộc tính & Kiểu dữ liệu (trích nguyên văn từ ảnh) |
| :--- | :--- | :--- |
| **`Notification`** | `<<entity>>` | `-title : String`<br>`-content : String`<br>`-notificationType : NotificationTypeEnum`<br>`-sentAt : DateTime`<br>`-isRead : boolean` *(lưu ý `R-10`: sang Design tách sang `NotificationRecipient`)*<br>`-isRevoked : boolean` |
| **`Appointment`** | `<<entity>>` | `-startTime : DateTime`<br>`-endTime : DateTime`<br>`-meetingMode : MeetingModeEnum`<br>`-locationOrMeetingLink : String`<br>`-discussionContent : String`<br>`-rejectionReason : String`<br>`-isReminderSent : boolean`<br>`-createdAt : DateTime`<br>`-status : AppointmentStatusEnum` |

- **Quan hệ & Bội số trên ảnh `Hình 3.1.4`:**
  - `Account` `0..1` ─── `0..*` `Notification` (người gửi; `0..1` vì thông báo tự động từ hệ thống không có người gửi là người dùng)
  - `Account` `1` ─── `0..*` `Notification` (người nhận — sang Design chuyển thành `Notification` `1` ─── `0..*` `NotificationRecipient` `0..*` ─── `1` `Account`)
  - `StudentAccount` `1` ─── `0..*` `Appointment`
  - `LecturerAccount` `1` ─── `0..*` `Appointment`
  - `ResearchTopic` `1` ─── `0..*` `Appointment`

---

### 2.5. Gói `Admin` (`Hình 3.1.5` trang 16) — 3 lớp Entity

| Lớp | Stereotype | Thuộc tính & Kiểu dữ liệu (trích nguyên văn từ ảnh) |
| :--- | :--- | :--- |
| **`AuditLog`** | `<<entity>>` | `-timestamp : DateTime`<br>`-actorRole : String`<br>`-clientIpAddress : String`<br>`-actionName : String`<br>`-targetEntityName : String`<br>`-previousDataValue : String`<br>`-newDataValue : String` |
| **`SystemErrorReport`** | `<<entity>>` | `-senderEmail : String`<br>`-title : String`<br>`-errorDescription : String`<br>`-attachmentUrl : String`<br>`-adminResolution : String`<br>`-rejectionReason : String`<br>`-createdAt : DateTime`<br>`-resolvedAt : DateTime`<br>`-status : ErrorReportStatusEnum` |
| **`SystemConfig`** | `<<entity>>` | `-configKey : String`<br>`-configValue : String`<br>`-dataType : String`<br>`-description : String`<br>`-updatedAt : DateTime` |

- **Quan hệ & Bội số trên ảnh `Hình 3.1.5`:**
  - `Account` `1` ─── `0..*` `AuditLog` *(lưu ý: khi đăng nhập sai với username không tồn tại hoặc job hệ thống chạy nền, `actorId` ở `AuditEvent` thiết kế có thể nullable — `0..1`)*
  - `Account` `0..1` ─── `0..*` `SystemErrorReport` (`0..1` vì UC 3.4 cho phép gửi lỗi khi chưa đăng nhập)
  - `AdminAccount` `0..1` ─── `0..*` `SystemErrorReport` (Admin tiếp nhận/xử lý)
  - `AdminAccount` `1` ─── `0..*` `SystemConfig`

---

### 2.6. Danh mục đầy đủ 15 Enum trích từ 5 ảnh Domain Model

| # | Tên Enum | Lớp & Thuộc tính sử dụng |
| :---: | :--- | :--- |
| 1 | `AccountRoleEnum` | `Account.roles` (sang Design chuyển sang bảng `Role` / `AccountRole`) |
| 2 | `AccountStatusEnum` | `Account.status` (`ACTIVE`, `LOCKED`, ...) |
| 3 | `PeriodStatusEnum` | `ResearchPeriod.status` (`DRAFT`, `PUBLISHED`, `ASSIGNED`, `SUMMARIZED`, ...) |
| 4 | `ShiftStatusEnum` | `RegistrationShift.status` (`UPCOMING/NOT_OPEN`, `OPEN`, `CLOSED`, `CANCELLED`) |
| 5 | `TopicStatusEnum` | `ResearchTopic.status` (`PENDING_APPROVAL`, `APPROVED`, `FULL_QUOTA`, `IN_PROGRESS`, `UNDER_EVALUATION`, `EVALUATED`, `UNDER_APPEAL`, `REJECTED`) |
| 6 | `RegistrationStatusEnum` | `TopicRegistration.status` (`PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`, `UNASSIGNED`) |
| 7 | `ReportTypeEnum` | `ProgressReport.reportType` (`PERIODIC`, `FINAL`) |
| 8 | `ReportStatusEnum` | `ProgressReport.submissionStatus` (`NOT_SUBMITTED`, `ON_TIME`, `LATE`, `EVALUATED`) |
| 9 | `CouncilTypeEnum` | `CouncilAssignment.councilType` (`DEFENSE`, `APPEAL`) |
| 10 | `EvaluationRoundEnum` | `EvaluationRecord.evaluationRound` (`INITIAL_DEFENSE`, `APPEAL`) |
| 11 | `AppealStatusEnum` | `GradeAppeal.status` (`PENDING`, `RESOLVED`, `REJECTED`) |
| 12 | `NotificationTypeEnum` | `Notification.notificationType` (`WEB`, `EMAIL`, `BOTH` / loại sự kiện) |
| 13 | `MeetingModeEnum` | `Appointment.meetingMode` (`ONLINE`, `OFFLINE`) |
| 14 | `AppointmentStatusEnum` | `Appointment.status` (`PENDING`, `CONFIRMED`, `REJECTED`, `CANCELLED`) |
| 15 | `ErrorReportStatusEnum` | `SystemErrorReport.status` (`NEW`, `IN_PROGRESS`, `RESOLVED`, `REJECTED`) |

---

## 3. Các Cơ chế Phân tích & Bảng ánh xạ Thực thể (`Phân tích kiến trúc`, v2.1 — cập nhật 08/12/2026)

- **8 Cơ chế phân tích** *(cập nhật v2.1 ngày 08/12/2026 trên Google Docs `14gHckHvEVLUkNG62uZENUj0uCstfAZrpORHBUB2ZZBg`: bổ sung khía cạnh phân tán Client–Server và cột `Phân tán`, đồng thời đồng bộ `R-01`, `R-02`, `R-03`, `R-06` với Thiết kế kiến trúc)*:
  1. Tính nhất quán (`Persistence and Data Consistency`) — phân 3 tầng: Giao dịch cốt lõi, Danh mục/Cấu hình, Tệp dung lượng lớn.
  2. Giao tiếp (`Communication`) — đồng bộ HTTP/HTTPS (bao gồm tải lên và quét mã độc tệp đính kèm trước khi phát hành theo `R-03`) + bất đồng bộ Email/đồng bộ Khoa.
  3. Bảo mật (`Security`) — xác thực trực tiếp trên kho tài khoản nội bộ với mật khẩu băm một chiều (`R-01`), phiên hết hạn sau 30 phút không hoạt động, khóa tạm 30 phút khi sai 05 lần/05 phút (`R-02`), RBAC đa vai trò + quyền đối tượng + che điểm số phía máy chủ khi Admin tra cứu `AuditLog` (`R-06`).
  4. Giao tiếp hệ thống ngoài (`Legacy Interface / Information Exchange`) — Read-only dữ liệu học vụ sinh viên từ Nhà trường (không dùng cho đăng nhập, `R-01`) + xuất dữ liệu sang Khoa ≤ 05 phút.
  5. Quản lý giao dịch & kiểm soát đồng thời (`Transaction Management & Concurrency Control`) — chỉ tiêu 1–5 SV, tối đa 1 đề tài/SV/đợt, đồng bộ trạng thái đơn, chấm điểm đồng thời.
  6. Tiến trình chạy ngầm tự động (`Automated Background Process`) — đóng/mở cổng ≤ 01 phút, gắn nhãn trễ hạn, nhắc hẹn trước 30 phút, Fallback 100%.
  7. Ghi nhật ký bất biến (`Audit Logging`) — 100% sự kiện, ≥ 24 tháng, không ai sửa/xóa, che điểm phía máy chủ khi Admin đọc (`R-06`).
  8. Phân tán & sao lưu dự phòng (`Distribution & Redundancy`) — phân tách trình duyệt (`Client Side`) và máy chủ ứng dụng (`Server Side`) qua biên mạng Web API (JSON/DTO, multipart, SSE), đồng thời đóng gói độc lập nền tảng để nhân bản/di trú trong ≤ 30 phút (nối mạch Mục `2.4.8` của *Tài liệu về xác định các cơ chế thiết kế*).

### Bảng ánh xạ 15 Thực thể chính sang 8 Cơ chế phân tích (`Phân tích kiến trúc` v2.1, Mục 3.2)

| Thực thể | Tính nhất quán | Giao tiếp | Bảo mật | Giao tiếp ngoài | Giao dịch & đồng thời | Tiến trình ngầm | Ghi nhật ký | Phân tán |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `Account` | X | | X | | | | | X |
| `StudentProfile` | X | | X | X | | | | X |
| `ResearchPeriod` | X | | X | | | X | | X |
| `RegistrationShift` | X | | X | | | X | | X |
| `ResearchTopic` | X | | X | X | X | | | X |
| `TopicRegistration` | X | | X | | X | X | | X |
| `ProgressReport` | X | X | X | | | X | | X |
| `Appointment` | X | X | X | | | X | | X |
| `CouncilAssignment` | X | | X | | X | | | X |
| `EvaluationRecord` | X | | X | | X | | | X |
| `GradeAppeal` | X | | X | | | X | | X |
| `Notification` | X | X | | | | X | | X |
| `SystemErrorReport` | X | | X | | | | | X |
| `AuditLog` | X | | X | | | | X | X |
| `SystemConfig` | X | | X | | | | | X |

> **Ghi chú cột Phân tán:** 15 thực thể đánh dấu `X` có dữ liệu trao đổi qua biên mạng Client–Server thông qua Web API dạng DTO/JSON (`Notification` bổ sung kênh đẩy SSE một chiều; `AuditLog` chỉ đọc bởi Quản trị viên có che điểm số phía máy chủ); toàn bộ thực thể vẫn lưu trữ và xử lý tập trung tại máy chủ, không tuần tự hóa trực tiếp JPA Entity.
