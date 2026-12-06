# Baseline Log 14 — Bản mẫu Tài liệu Thiết kế Lớp (Class Design — 16 Sơ đồ UML 2.5 Visual Paradigm)

- **Tài liệu DOCX đích:** `Thiết kế lớp (Bản mẫu hoàn chỉnh - Class Design).docx` (thư mục `Thiết kế chi tiết`)
- **Chuẩn tham chiếu:** IBM Rational `Lecture 13: Class Design` (`slide_13_ClassDesign.pdf`), `Eg_13_ClassDesignSolutionRpt.pdf`, UML 2.5.1, đồng bộ 100% với `DE v1.6`, `DM v1.6`, `RT v1.2`, `DA v1.1`, `UCD v1.2` (`10`–`10d`) và `SSD` (`11`–`11b`).
- **Phạm vi biểu đồ:** 08 Biểu đồ Lớp Thiết kế + 08 Biểu đồ Máy trạng thái (`Statecharts`) — tổng cộng **16 sơ đồ UML 2.5** phong cách Visual Paradigm.

## 1. Tóm tắt Quyết định Thiết kế Lớp Cốt lõi
1. **Tách biệt lớp phân tích vs lớp thiết kế:** Loại bỏ toàn bộ `<<boundary>>`, `<<control>>`, `<<entity>>` và không dùng stereotype phi chuẩn.
2. **Tái cấu trúc kế thừa chồng lấp (`R-04`):** Chuyển 5 lớp con `{overlapping}` của `Account` sang mô hình RBAC `Account (1) *-- (1..*) AccountRole (*) -- (1) Role` kết hợp `StudentProfile (0..1)` và `StaffProfile (0..1)`.
3. **Bổ sung đủ thuộc tính thiết kế còn thiếu ở Report 2:** `Account.passwordHash` (`R-01`), `Account.failedWindowStart` (`FIX-A1`), `ResearchTopic.isCoreLocked`, `ResearchTopic.finalDefenseScore` (`R-08`), `ResearchTopic.version`, `EvaluationRecord.version`, `ResearchPeriod/RegistrationShift/Appointment.scheduleVersion`, `AttachmentMetadata` (`R-09`), `NotificationRecipient` (`R-10`), `StudentPeriodMembership` (`R-07`).
4. **08 Biểu đồ Máy trạng thái (Statecharts):** `ResearchPeriod`, `RegistrationShift`, `ResearchTopic` (8 trạng thái), `TopicRegistration` (5 trạng thái), `ProgressReport` (4 trạng thái), `GradeAppeal`, `Appointment`, và `Account + Async Tasks (ScheduledJob/OutboxEvent/FacultySyncTask)`.
5. **07 Điểm xung đột UC & 08 Khía cạnh phi chuẩn (`NS-01`–`NS-08`):** Stateless Spring Beans, Spring AOP Proxy cho `REQUIRES_NEW`, detached copy cho `AuditLog.copyWithMaskedScores()`, cấm tuần tự hóa Entity JPA trực tiếp, whitelist bảo vệ `isCoreLocked`, dọn tệp mồ côi khi rollback TX, đồng hồ `Asia/Ho_Chi_Minh` + `WorkingDayCalendar`, kỷ luật stereotype UML 2.5.

## 2. Mã nguồn PlantUML chuẩn UML 2.5 (16 Sơ đồ)

### `cd_01_domain_user.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

package "Business Services::Domain::User" {
  class Account #B3E5FC {
    -accountId : String
    -username : String
    -passwordHash : String
    -email : String
    -fullName : String
    -department : String
    -status : AccountStatusEnum
    -failedLoginAttempts : int = 0
    -failedWindowStart : LocalDateTime
    -lockedUntil : LocalDateTime
    -createdAt : LocalDateTime
    -updatedAt : LocalDateTime
    +isActive() : boolean
    +isTemporarilyLocked(now : LocalDateTime) : boolean
    +recordFailedLogin(now : LocalDateTime, maxAttempts : int, windowMin : int, lockMin : int) : boolean
    +resetFailedAttempts() : void
    +lockByAdmin(reason : String) : void
    +unlockByAdmin() : void
    +hasRole(roleCode : RoleCodeEnum) : boolean
  }

  class Role #B3E5FC {
    -roleId : String
    -roleCode : RoleCodeEnum
    -roleName : String
    -description : String
    +getAuthorityName() : String
  }

  class AccountRole #B3E5FC {
    -accountRoleId : String
    -accountId : String
    -roleId : String
    -assignedAt : LocalDateTime
    -assignedBy : String
  }

  class StudentProfile #B3E5FC {
    -profileId : String
    -accountId : String
    -studentCode : String
    -className : String
    -academicYear : String
    -gpa : BigDecimal
    -cpa : BigDecimal
    -phoneNumber : String
    -skillsJson : String
    -experiences : String
    -researchInterestsJson : String
    -cvFileId : String
    -updatedAt : LocalDateTime
    +updateAcademicFields(gpa : BigDecimal, cpa : BigDecimal, className : String, year : String) : void
    +updateSelfDeclaredInfo(phone : String, skills : List<String>, exp : String, interests : List<String>) : void
    +attachCv(fileId : String) : void
  }

  class StaffProfile #B3E5FC {
    -staffProfileId : String
    -accountId : String
    -lecturerCode : String
    -academicTitle : String
    -specialization : String
    -generalScheduleNote : String
    -councilRole : String
    -expertiseArea : String
    -facultyName : String
    -termPeriod : String
    -adminLevel : String
    +updateGeneralScheduleNote(note : String) : void
  }

  enum AccountStatusEnum <<enumeration>> #E1F5FE {
    ACTIVE
    LOCKED
  }

  enum RoleCodeEnum <<enumeration>> #E1F5FE {
    STUDENT
    LECTURER
    COUNCIL_MEMBER
    DEAN
    ADMIN
  }
}

Account "1" *-- "1..*" AccountRole : +accountRoles
Role "1" -- "0..*" AccountRole : +role
Account "1" *-- "0..1" StudentProfile : +studentProfile
Account "1" *-- "0..1" StaffProfile : +staffProfile
Account ..> AccountStatusEnum
Role ..> RoleCodeEnum

note bottom of AccountRole
  UNIQUE(accountId, roleId)
  Thay the ke thua {overlapping} (R-04)
end note
@enduml
```

### `cd_02_domain_research.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

package "Business Services::Domain::ResearchTopic" {
  class ResearchPeriod #B3E5FC {
    -periodId : String
    -periodName : String
    -academicYear : String
    -proposalStartDate : LocalDateTime
    -proposalEndDate : LocalDateTime
    -approvalEndDate : LocalDateTime
    -registrationStartDate : LocalDateTime
    -registrationEndDate : LocalDateTime
    -reportDeadline : LocalDateTime
    -defenseDate : LocalDateTime
    -resultPublishDate : LocalDateTime
    -status : PeriodStatusEnum
    -scheduleVersion : long = 0
    +validateChronologicalMilestones() : void
    +isProposalOpen(now : LocalDateTime) : boolean
    +isResultsPublished(now : LocalDateTime) : boolean
    +isWithinAppealWindow(now : LocalDateTime, workingDays : int) : boolean
    +incrementScheduleVersion() : long
  }

  class RegistrationShift #B3E5FC {
    -shiftId : String
    -periodId : String
    -shiftName : String
    -openTime : LocalDateTime
    -closeTime : LocalDateTime
    -minStudentQuota : int = 1
    -status : ShiftStatusEnum
    -cancelReason : String
    -scheduleVersion : long = 0
    +isOpenAt(now : LocalDateTime) : boolean
    +openShift() : void
    +closeShift() : void
    +cancelShift(reason : String) : void
  }

  class ResearchTopic #B3E5FC {
    -topicId : String
    -periodId : String
    -supervisorId : String
    -topicCode : String
    -title : String
    -researchArea : String
    -descriptionAndObjectives : String
    -selectionCriteria : String
    -expectedProducts : String
    -maxQuota : int
    -currentApprovedStudents : int = 0
    -isCoreLocked : boolean = false
    -finalDefenseScore : BigDecimal
    -rejectionReason : String
    -status : TopicStatusEnum
    -version : long = 0
    +/remainingQuota() : int
    +approveAndLockCoreFields() : void
    +rejectWithReason(reason : String) : void
    +updateSupervisedInfo(dto : TopicUpdateDTO) : void
    +incrementApprovedStudents() : boolean
    +decrementApprovedStudents() : void
    +finalizeDefenseScore(avgScore : BigDecimal) : void
  }

  class TopicRegistration #B3E5FC {
    -registrationId : String
    -topicId : String
    -studentId : String
    -periodId : String
    -profileSnapshotJson : String
    -registeredAt : LocalDateTime
    -approvedOrRejectedAt : LocalDateTime
    -rejectionOrCancelReason : String
    -status : RegistrationStatusEnum
    +approve(now : LocalDateTime) : void
    +reject(reason : String, now : LocalDateTime) : void
    +cancelDueToOtherApproval(now : LocalDateTime) : void
    +unassign(reason : String, now : LocalDateTime) : void
  }

  class StudentPeriodMembership #B3E5FC {
    -membershipId : String
    -studentId : String
    -periodId : String
    -topicId : String
    -joinedAt : LocalDateTime
    -isActive : boolean = true
  }

  class ProgressReport #B3E5FC {
    -reportId : String
    -topicId : String
    -submittedBy : String
    -reportType : ReportTypeEnum
    -phaseNumber : int
    -progressNote : String
    -attachmentFileId : String
    -submittedAt : LocalDateTime
    -lecturerComment : String
    -processScore : BigDecimal
    -submissionStatus : ReportStatusEnum
    +markSubmitted(now : LocalDateTime, deadline : LocalDateTime) : void
    +evaluate(score : BigDecimal, comment : String) : void
    +markNotSubmitted() : void
  }
}

ResearchPeriod "1" *-- "0..*" RegistrationShift : +shifts
ResearchPeriod "1" *-- "0..*" ResearchTopic : +topics
RegistrationShift "0..*" o-- "0..*" ResearchTopic : +eligibleTopics
ResearchTopic "1" *-- "0..*" ProgressReport : +reports
ResearchTopic "1" -- "0..*" TopicRegistration : +registrations
ResearchTopic "1" *-- "0..*" StudentPeriodMembership : +memberships

note bottom of StudentPeriodMembership
  UNIQUE(studentId, periodId)
  Dam bao 1 SV <= 1 de tai / dot (R-07)
end note
@enduml
```

### `cd_03_domain_evaluation.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

package "Business Services::Domain::Evaluation" {
  class CouncilAssignment #B3E5FC {
    -assignmentId : String
    -topicId : String
    -councilMemberId : String
    -assignedByDeanId : String
    -councilType : CouncilTypeEnum
    -sessionOrder : int
    -defenseRoomOrLink : String
    -defenseTime : LocalDateTime
    -assignedAt : LocalDateTime
    +isDefenseCouncil() : boolean
    +isAppealCouncil() : boolean
  }

  class EvaluationRecord #B3E5FC {
    -evaluationId : String
    -topicId : String
    -assignmentId : String
    -evaluatorId : String
    -evaluationRound : EvaluationRoundEnum
    -score : BigDecimal
    -comment : String
    -evaluatedAt : LocalDateTime
    -isFinalized : boolean = false
    -version : long = 0
    +updateScore(newScore : BigDecimal, comment : String, now : LocalDateTime) : void
    +finalizeRecord() : void
  }

  class GradeAppeal #B3E5FC {
    -appealId : String
    -topicId : String
    -studentId : String
    -appealAssignmentId : String
    -targetScoreCategory : String
    -appealReason : String
    -evidenceFileId : String
    -oldScore : BigDecimal
    -newAppealScore : BigDecimal
    -councilResolutionComment : String
    -createdAt : LocalDateTime
    -resolvedAt : LocalDateTime
    -status : AppealStatusEnum
    +resolve(newScore : BigDecimal, comment : String, now : LocalDateTime) : void
    +reject(comment : String, now : LocalDateTime) : void
  }

  enum CouncilTypeEnum <<enumeration>> #E1F5FE {
    DEFENSE
    APPEAL
  }

  enum EvaluationRoundEnum <<enumeration>> #E1F5FE {
    INITIAL_DEFENSE
    APPEAL
  }

  enum AppealStatusEnum <<enumeration>> #E1F5FE {
    PENDING
    UNDER_REVIEW
    RESOLVED
    REJECTED
  }
}

CouncilAssignment "1" -- "0..*" EvaluationRecord : +records
CouncilAssignment "0..1" -- "0..*" GradeAppeal : +appealAssignments
CouncilAssignment ..> CouncilTypeEnum
EvaluationRecord ..> EvaluationRoundEnum
GradeAppeal ..> AppealStatusEnum

note bottom of EvaluationRecord
  @Version chong ghi de (UC 2.11)
  UNIQUE(topicId, evaluatorId, evaluationRound)
end note
@enduml
```

### `cd_04_domain_interaction.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

package "Business Services::Domain::Interaction" {
  class Appointment #B3E5FC {
    -appointmentId : String
    -topicId : String
    -studentId : String
    -lecturerId : String
    -startTime : LocalDateTime
    -endTime : LocalDateTime
    -meetingMode : MeetingModeEnum
    -locationOrMeetingLink : String
    -discussionContent : String
    -rejectionReason : String
    -isReminderSent : boolean = false
    -createdAt : LocalDateTime
    -status : AppointmentStatusEnum
    -scheduleVersion : long = 0
    +confirm() : void
    +reject(reason : String) : void
    +cancel(reason : String) : void
    +markReminderSent() : void
  }

  class Notification #B3E5FC {
    -notificationId : String
    -senderId : String
    -title : String
    -content : String
    -notificationType : NotificationTypeEnum
    -sentAt : LocalDateTime
    -isRevoked : boolean = false
    -revokedAt : LocalDateTime
    +revoke(now : LocalDateTime) : boolean
  }

  class NotificationRecipient #B3E5FC {
    -recipientId : String
    -notificationId : String
    -accountId : String
    -readAt : LocalDateTime
    -webDeliveryStatus : DeliveryStatusEnum
    -emailDeliveryStatus : DeliveryStatusEnum
    +markRead(now : LocalDateTime) : void
    +updateDeliveryStatus(channel : String, status : DeliveryStatusEnum) : void
  }

  enum MeetingModeEnum <<enumeration>> #E1F5FE {
    ONLINE
    OFFLINE
  }

  enum AppointmentStatusEnum <<enumeration>> #E1F5FE {
    PENDING
    CONFIRMED
    REJECTED
    CANCELLED
  }

  enum NotificationTypeEnum <<enumeration>> #E1F5FE {
    WEB
    EMAIL
    BOTH
  }

  enum DeliveryStatusEnum <<enumeration>> #E1F5FE {
    PENDING
    DELIVERED
    FAILED
    SKIPPED
  }
}

Notification "1" *-- "0..*" NotificationRecipient : +recipients
Appointment ..> MeetingModeEnum
Appointment ..> AppointmentStatusEnum
Notification ..> NotificationTypeEnum
NotificationRecipient ..> DeliveryStatusEnum

note bottom of NotificationRecipient
  UNIQUE(notificationId, accountId)
  Tach tu Notification.isRead (R-10)
end note
@enduml
```

### `cd_05_domain_admin_infra.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

package "Business Services::Domain::Admin & Attachment" {
  class AttachmentMetadata #B3E5FC {
    -fileId : String
    -ownerAccountId : String
    -linkedEntityType : String
    -linkedEntityId : String
    -attachmentType : AttachmentTypeEnum
    -originalFileName : String
    -storageKey : String
    -sizeBytes : long
    -contentType : String
    -sha256Checksum : String
    -scanStatus : ScanStatusEnum
    -storageStatus : StorageStatusEnum
    -uploadedAt : LocalDateTime
    +markUnavailable() : void
    +isDownloadable() : boolean
  }

  class AuditLog #B3E5FC {
    -logId : String
    -actorType : ActorTypeEnum
    -actorId : String
    -username : String
    -activeRole : String
    -clientIpAddress : String
    -actionName : String
    -targetEntityName : String
    -targetEntityId : String
    -previousDataValue : String
    -newDataValue : String
    -outcome : String
    -timestamp : LocalDateTime
    +copyWithMaskedScores() : AuditLog
  }

  class SystemErrorReport #B3E5FC {
    -reportId : String
    -reporterAccountId : String
    -handlerAdminId : String
    -senderEmail : String
    -title : String
    -errorDescription : String
    -attachmentFileId : String
    -adminResolution : String
    -rejectionReason : String
    -createdAt : LocalDateTime
    -resolvedAt : LocalDateTime
    -status : ErrorReportStatusEnum
  }

  class SystemConfig #B3E5FC {
    -configKey : String
    -configValue : String
    -dataType : String
    -description : String
    -updatedByAdminId : String
    -updatedAt : LocalDateTime
    +asInt() : int
    +asLong() : long
  }
}

package "Business Services::Persistence & Subsystems (Tech Entities)" {
  class UserSession #E1F5FE {
    -sessionTokenHash : String
    -accountId : String
    -activeRolesJson : String
    -createdAt : LocalDateTime
    -lastAccessedAt : LocalDateTime
    -revokedAt : LocalDateTime
    -status : String
    +isExpired(now : LocalDateTime, idleMin : int) : boolean
  }

  class OutboxEvent #E1F5FE {
    -eventId : String
    -notificationId : String
    -accountId : String
    -channel : String
    -payloadJson : String
    -status : String
    -retryCount : int
    -nextRetryAt : LocalDateTime
    -createdAt : LocalDateTime
  }

  class ScheduledJob #E1F5FE {
    -jobId : String
    -jobType : String
    -targetId : String
    -scheduledAt : LocalDateTime
    -status : String
    -retryCount : int
    -nextRetryAt : LocalDateTime
    -scheduleVersion : long
  }

  class FacultySyncTask #E1F5FE {
    -taskId : String
    -shiftId : String
    -approvedPayload : String
    -status : String
    -retryCount : int
    -nextRetryAt : LocalDateTime
    -idempotencyKey : String
  }

  class IdempotencyRecord #E1F5FE {
    -recordId : String
    -studentId : String
    -operation : String
    -idempotencyKey : String
    -targetResourceId : String
    -responseSnapshotJson : String
    -createdAt : LocalDateTime
  }
}

note bottom of AuditLog
  Append-only: DB grants chi INSERT & SELECT
  Luu tru >= 24 thang (R-05, R-06)
end note
@enduml
```

### `cd_06_application_layer.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

left to right direction
package "Application::Web API (11 Controllers)" {
  class AuthApiController #81D4FA {
    +postLogin(req : LoginRequestDTO, httpReq : HttpServletRequest) : ResponseEntity<AuthResultDTO>
    +postLogout(httpReq : HttpServletRequest) : ResponseEntity<Void>
  }
  class TopicCatalogApiController #81D4FA {
    +getTopics(criteria : TopicSearchQueryDTO, page : PageRequest) : ResponseEntity<Page<TopicSummaryDTO>>
    +getTopicDetail(topicId : String) : ResponseEntity<TopicDetailDTO>
    +postTopicProposal(dto : TopicProposalDTO, outline : MultipartFile) : ResponseEntity<TopicDetailDTO>
    +putSupervisedTopic(topicId : String, dto : TopicUpdateDTO, doc : MultipartFile) : ResponseEntity<TopicDetailDTO>
  }
  class StudentProfileApiController #81D4FA {
    +getMyProfile() : ResponseEntity<StudentProfileDTO>
    +postSyncAcademicInfo() : ResponseEntity<StudentProfileDTO>
    +putMyProfile(dto : StudentProfileUpdateDTO, cv : MultipartFile) : ResponseEntity<StudentProfileDTO>
  }
  class TopicRegistrationApiController #81D4FA {
    +postRegistration(req : RegistrationRequestDTO, idempotencyKey : String) : ResponseEntity<RegistrationDTO>
    +postApprove(registrationId : String) : ResponseEntity<RegistrationDTO>
    +postReject(registrationId : String, req : RejectReasonDTO) : ResponseEntity<RegistrationDTO>
  }
  class ProgressReportApiController #81D4FA {
    +postProgressReport(topicId : String, dto : ReportSubmitDTO, file : MultipartFile) : ResponseEntity<ProgressReportDTO>
    +putReportEvaluation(reportId : String, dto : ProcessEvaluationDTO) : ResponseEntity<ProgressReportDTO>
  }
  class EvaluationApiController #81D4FA {
    +postApproveTopic(topicId : String) : ResponseEntity<TopicDetailDTO>
    +putDefenseEvaluation(topicId : String, dto : EvaluationInputDTO) : ResponseEntity<EvaluationRecordDTO>
  }
  class GradeAppealApiController #81D4FA {
    +postGradeAppeal(topicId : String, dto : AppealSubmitDTO, evidence : MultipartFile) : ResponseEntity<GradeAppealDTO>
    +postResolveAppeal(appealId : String, dto : AppealResolutionDTO) : ResponseEntity<GradeAppealDTO>
  }
  class ScheduleAndCouncilApiController #81D4FA {
    +postResearchPeriod(dto : PeriodScheduleDTO) : ResponseEntity<ResearchPeriodDTO>
    +postCouncilAssignments(dto : CouncilAssignmentDTO) : ResponseEntity<List<CouncilAssignmentDTO>>
  }
  class AdminShiftApiController #81D4FA {
    +postShift(dto : ShiftCreateDTO) : ResponseEntity<ShiftDTO>
    +postCancelShift(shiftId : String, req : CancelReasonDTO) : ResponseEntity<ShiftDTO>
    +postCloseShift(shiftId : String) : ResponseEntity<SyncTaskStatusDTO>
    +postRetrySync(taskId : String) : ResponseEntity<Void>
  }
  class AppointmentApiController #81D4FA {
    +postAppointment(dto : AppointmentRequestDTO) : ResponseEntity<AppointmentDTO>
    +postConfirm(appointmentId : String) : ResponseEntity<AppointmentDTO>
    +postCancel(appointmentId : String, req : CancelReasonDTO) : ResponseEntity<AppointmentDTO>
  }
  class UserAccountApiController #81D4FA {
    +putAccountRoles(accountId : String, req : RoleUpdateDTO) : ResponseEntity<AccountSummaryDTO>
    +postLockAccount(accountId : String, req : LockReasonDTO) : ResponseEntity<AccountSummaryDTO>
    +postUnlockAccount(accountId : String, req : LockReasonDTO) : ResponseEntity<AccountSummaryDTO>
  }
}

package "Application (11 Service Managers)" {
  class AuthenticationManager #81D4FA
  class TopicCatalogManager #81D4FA
  class StudentProfileManager #81D4FA
  class TopicRegistrationManager #81D4FA
  class ReportTrackingManager #81D4FA
  class CouncilEvaluationManager #81D4FA
  class GradeAppealManager #81D4FA
  class ScheduleAndCouncilManager #81D4FA
  class RegistrationShiftManager #81D4FA
  class AppointmentCoordinator #81D4FA
  class UserAccountManager #81D4FA
}

package "Middleware::Security Framework" {
  class SecurityFilterChain #E1F5FE
  class AuthenticationProvider #E1F5FE
  class SessionTokenStore #E1F5FE
  class LoginAttemptTracker #E1F5FE
}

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
"Application::Web API (11 Controllers)" ..> SecurityFilterChain : protected by
SecurityFilterChain --> SessionTokenStore
AuthenticationManager --> AuthenticationProvider
AuthenticationManager --> SessionTokenStore
AuthenticationManager --> LoginAttemptTracker
@enduml
```

### `cd_07_persistence_layer.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

package "Business Services::Persistence" {
  class UserDB #81D4FA {
    +findByUsername(username : String) : Account
    +findByIdForUpdate(accountId : String) : Account
    +countActiveAdmins() : long
    +saveLoginAttemptState(account : Account) : void
    +findStudentProfileByAccountId(accountId : String) : StudentProfile
    +updateReadOnlyAcademicFields(profile : StudentProfile) : StudentProfile
    +saveAccountAndRoles(account : Account, roles : List<AccountRole>) : Account
  }

  class ResearchTopicDB #81D4FA {
    +searchTopics(criteria : TopicSearchCriteria, page : PageRequest) : Page<ResearchTopic>
    +findTopicByIdForUpdate(topicId : String) : ResearchTopic
    +lockStudentAndTopic(studentId : String, topicId : String) : ResearchTopic
    +saveMembership(m : StudentPeriodMembership) : StudentPeriodMembership
    +cancelOtherPendingRegistrations(studentId : String, periodId : String, excludeRegId : String) : int
    +rejectRemainingPendingForTopic(topicId : String, reason : String) : List<TopicRegistration>
    +saveProgressReport(report : ProgressReport) : ProgressReport
  }

  class EvaluationDB #81D4FA {
    +findAssignmentsByTopicAndRound(topicId : String, round : EvaluationRoundEnum) : List<CouncilAssignment>
    +lockEvaluationRound(topicId : String) : EvaluationRoundState
    +saveScoreWithVersionCheck(record : EvaluationRecord, expectedVersion : long) : EvaluationRecord
    +existsOpenAppealForTopic(topicId : String) : boolean
    +findAppealByIdForUpdate(appealId : String) : GradeAppeal
  }

  class InteractionDB #81D4FA {
    +saveAppointment(appointment : Appointment) : Appointment
    +findAppointmentByIdForUpdate(appointmentId : String) : Appointment
    +existsConfirmedOverlap(lecturerId : String, scheduledAt : LocalDateTime) : boolean
    +saveNotificationAndRecipients(n : Notification, recipients : List<Account>) : void
    +markRecipientRead(notificationId : String, accountId : String) : void
  }

  class AdminDB #81D4FA {
    +getConfigValue(key : String) : String
    +insertAuditLog(log : AuditLog) : AuditLog
    +findAuditLogs(filter : AuditLogFilter) : List<AuditLog>
    +saveErrorReport(report : SystemErrorReport) : SystemErrorReport
  }

  class AttachmentDB #81D4FA {
    ~saveMetadata(meta : AttachmentMetadata) : AttachmentMetadata
    ~findById(fileId : String) : AttachmentMetadata
    ~markUnavailable(fileId : String) : void
  }
}

package "Middleware::ORM & RDBMS Driver" {
  interface JpaRepository <<Interface>> #E1F5FE
  class EntityManager #E1F5FE
}

UserDB ..> JpaRepository
ResearchTopicDB ..> JpaRepository
ResearchTopicDB ..> EntityManager : SELECT FOR UPDATE
EvaluationDB ..> JpaRepository
EvaluationDB ..> EntityManager : @Version & lock
InteractionDB ..> JpaRepository
AdminDB ..> JpaRepository
AttachmentDB ..> JpaRepository

note bottom of AttachmentDB
  Dong goi noi bo trong
  FileSecurityAndStorageSystem
end note
@enduml
```

### `cd_08_analysis_to_design_refactor.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam classAttributeIconSize 0
skinparam hideEmptyMembers false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam ClassStereotypeFontColor #1E293B
skinparam InterfaceBorderColor #2C3E50
skinparam InterfaceBackgroundColor #B3E5FC
skinparam PackageBorderColor #2C3E50
skinparam PackageBackgroundColor #F5FAFE
skinparam PackageFontColor #1E293B
skinparam PackageStyle folder
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

package "Analysis Model (Report 2 - Generalization {overlapping})" {
  abstract class "Account (Analysis)" as A_Acc #FFF5B8
  class StudentAccount #FFF5B8
  class LecturerAccount #FFF5B8
  class CouncilMemberAccount #FFF5B8
  class DeanAccount #FFF5B8
  class AdminAccount #FFF5B8
  StudentAccount --|> A_Acc
  LecturerAccount --|> A_Acc
  CouncilMemberAccount --|> A_Acc
  DeanAccount --|> A_Acc
  AdminAccount --|> A_Acc
}

package "Design Model (As3 - RBAC Composition, R-04)" {
  class "Account (Design)" as D_Acc #81D4FA {
    -accountId : String
    -username : String
    -passwordHash : String
    -status : AccountStatusEnum
  }
  class Role #B3E5FC {
    -roleId : String
    -roleCode : RoleCodeEnum
  }
  class AccountRole #B3E5FC {
    -accountId : String
    -roleId : String
  }
  class StudentProfile #B3E5FC {
    -studentCode : String
    -className : String
    -academicYear : String
  }
  class StaffProfile #B3E5FC {
    -lecturerCode : String
    -academicTitle : String
    -generalScheduleNote : String
    -expertiseArea : String
    -termPeriod : String
    -adminLevel : String
  }
  D_Acc "1" *-- "1..*" AccountRole
  Role "1" -- "0..*" AccountRole
  D_Acc "1" *-- "0..1" StudentProfile
  D_Acc "1" *-- "0..1" StaffProfile
}

A_Acc ..> D_Acc : <<refine>> Refactor overlapping inheritance\nto RBAC + Extension Profiles
@enduml
```

### `sm_01_research_period.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

[*] --> DRAFT : createPeriod()
DRAFT --> PUBLISHED : publishResearchPeriod()\n[chronologicalMilestonesValid] /\nschedulePhaseGateJobs(), scheduleReportDeadlineJob()
PUBLISHED --> PROPOSAL_OPEN : onProposalStartReached()\n[serverNow >= proposalStartDate]
PROPOSAL_OPEN --> REGISTRATION_OPEN : onRegistrationStartReached()\n[serverNow >= registrationStartDate]
REGISTRATION_OPEN --> IN_EXECUTION : onRegistrationEndReached()\n[serverNow >= registrationEndDate] /\nclosePendingShifts()
IN_EXECUTION --> DEFENSE_PHASE : onReportDeadlineReached()\n[serverNow >= reportDeadline] /\nmarkOverdueReports()
DEFENSE_PHASE --> RESULTS_PUBLISHED : onResultPublishReached()\n[serverNow >= resultPublishDate] /\nopenAppealWindow(7 workingDays)
RESULTS_PUBLISHED --> SUMMARIZED : generatePeriodSummaryReport()\n[appealWindowClosed && allAppealsResolved]
SUMMARIZED --> [*]
@enduml
```

### `sm_02_registration_shift.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

[*] --> UPCOMING : createRegistrationShift()\n[periodPublished && openTime < closeTime] /\nscheduleShiftJobs(shift)
UPCOMING --> OPEN : onShiftOpenTime()\n[scheduleVersion == current] /\nbroadcastNotification(students)
UPCOMING --> CANCELLED : cancelRegistrationShift(reason)\n[reason != empty] /\nscheduleVersion++, cancelScheduledJobs()
OPEN --> CLOSED : onShiftCloseTime() / closeShiftAndExportToFaculty()\n[scheduleVersion == current] /\nexportApprovedTopicsAndGroups(shift, topics)
OPEN --> CANCELLED : cancelRegistrationShift(reason)\n[reason != empty && adminAuthorized] /\nscheduleVersion++, notifyAffectedUsers()
CLOSED --> [*]
CANCELLED --> [*]
@enduml
```

### `sm_03_research_topic.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

[*] --> PENDING_APPROVAL : proposeTopic()\n[periodOpen && 1 <= maxQuota <= 5]
PENDING_APPROVAL --> REJECTED : rejectTopic(reason)\n[councilMember != supervisor && reason != empty]
PENDING_APPROVAL --> APPROVED : approveTopic()\n[councilMember != supervisor] /\nisCoreLocked = true
APPROVED --> FULL_QUOTA : approveStudentRegistration()\n[currentApprovedStudents + 1 == maxQuota] /\nrejectRemainingPendingForTopic()
FULL_QUOTA --> APPROVED : unassignStudent()\n[shiftOpen && noReport && noProcessScore] /\ncurrentApprovedStudents--
APPROVED --> IN_PROGRESS : onRegistrationEnd()\n[currentApprovedStudents >= minQuota]
FULL_QUOTA --> IN_PROGRESS : onRegistrationEnd()
IN_PROGRESS --> UNDER_EVALUATION : assignDefenseCouncil()\n[councilAssigned && defensePhase]
UNDER_EVALUATION --> EVALUATED : submitDefenseEvaluation()\n[100% assignedMembersScored] /\nfinalDefenseScore = avg(scores)
EVALUATED --> UNDER_APPEAL : submitGradeAppeal()\n[within7WorkingDays && evidenceScanClean]
UNDER_APPEAL --> EVALUATED : resolveGradeAppeal()\n[100% appealCouncilScored] /\nupdateFinalDefenseScore()
REJECTED --> [*]
EVALUATED --> [*] : onPeriodSummarized()
@enduml
```

### `sm_04_topic_registration.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

[*] --> PENDING : submitRegistration(idempotencyKey)\n[shiftOpen && noExistingMembership]
PENDING --> APPROVED : approveStudentRegistration()\n[underLock(Account->Topic) && remainingQuota > 0] /\ncreateMembership(), cancelOtherPendingRegistrations()
PENDING --> REJECTED : rejectStudentRegistration(reason)\n[reason != empty]
PENDING --> REJECTED : onTopicFullQuota()\n[topic.status == FULL_QUOTA] /\nreason = "De tai da du chi tieu"
PENDING --> CANCELLED : onStudentApprovedElsewhere()\n[samePeriod && otherTopicApproved]
APPROVED --> UNASSIGNED : unassignStudent(reason)\n[noProgressReport && noProcessScore] /\ndeactivateMembership(), decrementTopicQuota()
REJECTED --> [*]
CANCELLED --> [*]
UNASSIGNED --> [*]
APPROVED --> [*] : onPeriodSummarized()
@enduml
```

### `sm_05_progress_report.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

[*] --> NOT_SUBMITTED : onReportDeadlinePassed()\n[noSubmissionForTopicPhase] /\nmarkOverdueReports()
[*] --> ON_TIME : submitProgressReport()\n[serverNow <= deadline && clamAvClean]
NOT_SUBMITTED --> LATE : submitProgressReport()\n[serverNow > deadline && clamAvClean]
ON_TIME --> EVALUATED : evaluateProgressReport(score, comment)\n[isSupervisor && 0 <= score <= 10]
LATE --> EVALUATED : evaluateProgressReport(score, comment)\n[isSupervisor && 0 <= score <= 10]
EVALUATED --> EVALUATED : evaluateProgressReport(newScore, comment)\n[beforeDefenseFinalization] /\nrecordAuditLog(oldScore, newScore)
EVALUATED --> [*]
@enduml
```

### `sm_06_grade_appeal.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

[*] --> PENDING : submitGradeAppeal()\n[resultsPublished && within7WorkingDays && !existsOpenAppeal && clamAvClean]
PENDING --> UNDER_REVIEW : assignAppealCouncil()\n[noConflictWithSupervisorOrDefenseCouncil]
UNDER_REVIEW --> RESOLVED : resolveGradeAppeal(newScore, comment)\n[100% appealCouncilEvaluated && scoreChanged] /\ncreateAppealEvaluationRecord(), updateTopicScore()
UNDER_REVIEW --> REJECTED : resolveGradeAppeal(keepOldScore, comment)\n[100% appealCouncilEvaluated && scoreUnchanged] /\nrecordAuditLog(), notifyStudent()
RESOLVED --> [*]
REJECTED --> [*]
@enduml
```

### `sm_07_appointment.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

[*] --> PENDING : bookAppointment()\n[existsMembershipWithSupervisor && startTime > serverNow && !overlap]
PENDING --> CONFIRMED : confirmAppointment()\n[isLecturer && !existsConfirmedOverlap] /\nscheduleAppointmentReminder(startTime - 30m)
PENDING --> REJECTED : rejectAppointment(reason)\n[isLecturer && reason != empty] /\nnotifyStudent()
CONFIRMED --> CANCELLED : cancelAppointment(reason)\n[reason != empty && startTime > serverNow] /\ncancelAppointmentReminder(), notifyCounterparty()
CONFIRMED --> [*] : onMeetingCompleted()
REJECTED --> [*]
CANCELLED --> [*]
@enduml
```

### `sm_08_async_job_outbox.puml`

```plantuml
@startuml
skinparam dpi 180
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10.5
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam StateBackgroundColor #B3E5FC
skinparam StateBorderColor #2C3E50
skinparam StateFontColor #1E293B
skinparam StateStartColor #2C3E50
skinparam StateEndColor #2C3E50
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

state "Account Lifecycle" as AccState {
  [*] --> ACTIVE
  ACTIVE --> TEMP_LOCKED : recordFailedLogin()\n[5 fails in 5 min] /\nlockedUntil = now + 30m, alertAdmin()
  TEMP_LOCKED --> ACTIVE : onLockExpired()\n[serverNow >= lockedUntil]
  ACTIVE --> ADMIN_LOCKED : lockAccount(reason)\n[countActiveAdmins > 1] /\nrevokeDbSessionsInTx(), afterCommit: closeSSE()
  TEMP_LOCKED --> ADMIN_LOCKED : lockAccount(reason)
  ADMIN_LOCKED --> ACTIVE : unlockAccount() /\nresetFailedAttempts()
}

state "Persistent Async Task (ScheduledJob / OutboxEvent / FacultySyncTask)" as JobState {
  [*] --> PENDING : stageInBusinessTx()
  PENDING --> RUNNING : atomicClaim()
  RUNNING --> DONE : executeSuccess() / HTTP 200
  RUNNING --> SKIPPED : versionMismatchOrRevoked()
  RUNNING --> PENDING : retryableFailure()\n[retryCount < maxRetries] /\nnextRetryAt = backoff()
  RUNNING --> PENDING : executeFallbackRecovery()\n[Startup Recovery B3]
  RUNNING --> FAILED_INTERVENTION_REQUIRED : nonRetryable4xxOrMaxRetries() /\nalertAdmin()
  FAILED_INTERVENTION_REQUIRED --> PENDING : retrySync(taskId)\n[adminManualRetry]
  DONE --> [*]
  SKIPPED --> [*]
}
@enduml
```

