# Bàn giao lớp/phương thức cho Phần 3 (UC 2.5, 2.9, 2.16, 2.18)

Người bàn giao: Hoàng Xuân Lực (24020214). Người nhận: Nguyễn Mạnh Cường. Phục vụ Hình 3.1, Hình 3.2, Bảng 3.1 đến 3.3.

Nguồn: mô hình dựng 40 hình trong `docs/ucd-{2.5,2.9,2.16,2.18}/vp-plugin/src/`. Danh sách là hợp của bốn UC; cột UC cho biết UC nào dùng.

Tổng: 27 lớp/giao diện, 102 chữ ký thao tác, 45 quan hệ.

## 1. Lưu ý khi hợp nhất

- `ReportSubmissionForm.submitReport` có hai chữ ký: `file:FileData` (bước 1 đến 3) và `file:File` (bước 4 và 5, phía trình duyệt). Chủ ý, không phải lỗi.
- Form có cả association tới Manager (bước 1 đến 3) và dependency tới ApiController (bước 4 và 5). Hình 3.1 là thiết kế sau phân tán nên đề nghị giữ đường Form gọi ApiController, ApiController gọi Manager.
- Hai cặp `ReportTrackingManager`, `ProgressReport` và `AppointmentCoordinator`, `Appointment` có cả association và dependency; trên Hình 3.1 giữ association là đủ.
- `ResearchTopicDB`, `UserDB`, `Account`, `ResearchTopic`, `INotificationSystem`, `IAuditLogSystem` còn dùng chung với UC của người khác: gộp thêm thao tác, chữ ký nào lệch thì báo lại.
- Endpoint, mã trạng thái và chữ ký giao diện hệ thống con trên hình theo tài liệu thiết kế, khác mã Java ở các điểm nêu tại mục 4 và 5.

## 2. Lớp theo gói

### Gói `Presentation`

#### ReportSubmissionForm, UC 2.5

```text
+getReportForm(topicId:String):void   [2.5]
+submitReport(topicId:String, reportType:ReportTypeEnum, summary:String, file:FileData):void   [2.5]
+submitReport(topicId:String, reportType:ReportTypeEnum, summary:String, file:File):void   [2.5]
+displayReportForm():void   [2.5]
+displaySubmissionSuccess():void   [2.5]
+displaySubmissionOutcome():void   [2.5]
```

#### ReportTrackingForm, UC 2.9

```text
+viewTopicReports(topicId:String):void   [2.9]
+displayReportList():void   [2.9]
+downloadReportFile(reportId:String, fileId:String):void   [2.9]
+saveFile():void   [2.9]
+submitProcessScore(reportId:String, score:float, comment:String):void   [2.9]
+showEvaluationSaved():void   [2.9]
+sendOverdueReminder(topicId:String):void   [2.9]
+showReminderSent():void   [2.9]
+displayOutcome():void   [2.9]
```

#### AppointmentBookingForm, UC 2.16

```text
+viewLecturerSchedule(lecturerId:String):void   [2.16]
+displayLecturerSchedule():void   [2.16]
+submitAppointmentRequest(dto:AppointmentRequestDTO):void   [2.16]
+displayPendingConfirmation():void   [2.16]
+displayBookingOutcome():void   [2.16]
```

#### AppointmentManagementForm, UC 2.18

```text
+viewPendingAppointments():void   [2.18]
+displayAppointmentList():void   [2.18]
+confirmAppointment(appointmentId:String):void   [2.18]
+rejectAppointment(appointmentId:String, reason:String):void   [2.18]
+cancelAppointment(appointmentId:String, reason:String):void   [2.18]
+decideAppointment(appointmentId:String, action:AppointmentActionEnum, reason:String):void   [2.18]
+displayOutcome():void   [2.18]
```

### Gói `Application::Web API`

#### ProgressReportApiController, UC 2.5, 2.9

```text
+getSubmissionContext(topicId:String):ResponseEntity<ReportContextDTO>   [2.5]
+postProgressReport(topicId:String, dto:ReportSubmitDTO, file:MultipartFile):ResponseEntity<ProgressReportDTO>   [2.5]
+getTopicReports(topicId:String):ResponseEntity<List<ProgressReportDTO>>   [2.9]
+getReportFile(reportId:String, fileId:String):ResponseEntity<Resource>   [2.9]
+putReportEvaluation(reportId:String, dto:ProcessEvaluationDTO):ResponseEntity<ProgressReportDTO>   [2.9]
+postOverdueReminder(topicId:String):ResponseEntity<Void>   [2.9]
```

#### ApiExceptionHandler, UC 2.5, 2.9, 2.16, 2.18

```text
+status(error:ResponseStatusException, request:HttpServletRequest):ResponseEntity<ErrorDTO>   [2.5, 2.9, 2.16, 2.18]
```

#### AppointmentApiController, UC 2.16, 2.18

```text
+getLecturerScheduleNote(lecturerId:String):ResponseEntity<ScheduleNoteDTO>   [2.16]
+postAppointment(dto:AppointmentRequestDTO):ResponseEntity<AppointmentDTO>   [2.16]
+getPendingAppointments():ResponseEntity<List<AppointmentDTO>>   [2.18]
+postConfirm(appointmentId:String):ResponseEntity<AppointmentDTO>   [2.18]
+postReject(appointmentId:String, req:RejectReasonDTO):ResponseEntity<AppointmentDTO>   [2.18]
+postCancel(appointmentId:String, req:CancelReasonDTO):ResponseEntity<AppointmentDTO>   [2.18]
```

### Gói `Application::Student & Lecturer Activities`

#### ReportTrackingManager, UC 2.5, 2.9

```text
+getSubmissionContext(studentId:String, topicId:String):ReportContextDTO   [2.5]
+submitProgressReport(studentId:String, topicId:String, dto:ReportSubmitDTO, file:FileData):ProgressReport   [2.5]
-verifyStudentMembershipInTopic(studentId:String, topicId:String):void   [2.5]
-verifySubmissionWindow(topic:ResearchTopic, period:ResearchPeriod):void   [2.5]
-validateReportTypeAndMilestone(dto:ReportSubmitDTO, previousReports:List<ProgressReport>):void   [2.5]
+getReportsBySupervisor(lecturerId:String, topicId:String):List<ProgressReport>   [2.9]
+downloadReportFile(actorId:String, reportId:String, fileId:String):FileData   [2.9]
+evaluateProgressReport(lecturerId:String, reportId:String, score:float, comment:String):ProgressReport   [2.9]
+sendOverdueReminder(lecturerId:String, topicId:String):void   [2.9]
-verifyLecturerSupervisesReport(lecturerId:String, reportId:String):void   [2.9]
-verifyLecturerSupervisesTopic(lecturerId:String, topic:ResearchTopic):void   [2.9]
-verifyEvaluationAllowed(topic:ResearchTopic, report:ProgressReport):void   [2.9]
-verifyReminderAllowed(period:ResearchPeriod, reports:List<ProgressReport>, recentReminders:int):void   [2.9]
```

#### AppointmentCoordinator, UC 2.16, 2.18

```text
+getLecturerScheduleNote(studentId:String, lecturerId:String):ScheduleNoteDTO   [2.16]
+bookAppointment(studentId:String, dto:AppointmentRequestDTO):Appointment   [2.16]
-filterFutureSlots(availableSlotsJson:String):List<ScheduleSlot>   [2.16]
-validateAppointmentRequest(dto:AppointmentRequestDTO):void   [2.16]
-verifyStudentSupervision(studentId:String, topicId:String, lecturerId:String):void   [2.16]
+getPendingAppointments(lecturerId:String):List<Appointment>   [2.18]
+confirmAppointment(lecturerId:String, appointmentId:String):Appointment   [2.18]
+rejectAppointment(lecturerId:String, appointmentId:String, reason:String):Appointment   [2.18]
+cancelAppointment(actorId:String, appointmentId:String, reason:String):Appointment   [2.18]
```

### Gói `Business Services::Domain`

#### ResearchPeriod (`ResearchTopic`), UC 2.5, 2.9

```text
- periodId : String   [2.5, 2.9]
- reportDeadline : DateTime   [2.5, 2.9]
- defenseDate : DateTime   [2.5]
```

#### ResearchTopic (`ResearchTopic`), UC 2.5, 2.9, 2.16

```text
- topicId : String   [2.5, 2.9, 2.16]
- periodId : String   [2.5, 2.9]
- supervisorId : String   [2.5, 2.9, 2.16]
- status : TopicStatusEnum   [2.5, 2.9]
```

#### ProgressReport (`ResearchTopic`), UC 2.5, 2.9

```text
- reportId : String   [2.5, 2.9]
- reportType : ReportTypeEnum   [2.5, 2.9]
- phaseNumber : int   [2.5]
- versionNo : int   [2.5]
- progressNote : String   [2.5]
- submittedBy : String   [2.5]
- submissionStatus : ReportStatusEnum   [2.5, 2.9]
- submittedAt : DateTime   [2.5]
- attachmentFileId : String   [2.5, 2.9]
- processScore : float   [2.9]
- lecturerComment : String   [2.9]
+createWithDeadlineTag(dto:ReportSubmitDTO, file:AttachmentMetadata, serverNow:DateTime):ProgressReport   [2.5]
+recordProcessEvaluation(score:float, comment:String):void   [2.9]
```

#### AttachmentMetadata (`Attachment`), UC 2.5

```text
- fileId : String   [2.5]
- storageKey : String   [2.5]
- scanStatus : ScanStatusEnum   [2.5]
```

#### Appointment (`Interaction`), UC 2.16, 2.18

```text
- appointmentId : String   [2.16, 2.18]
- topicId : String   [2.16, 2.18]
- studentId : String   [2.16, 2.18]
- lecturerId : String   [2.16, 2.18]
- startTime : DateTime   [2.16, 2.18]
- endTime : DateTime   [2.16, 2.18]
- meetingMode : MeetingModeEnum   [2.16]
- locationOrMeetingLink : String   [2.16]
- discussionContent : String   [2.16]
- status : AppointmentStatusEnum   [2.16, 2.18]
- rejectionReason : String   [2.18]
- scheduleVersion : long   [2.18]
+createPendingAppointment(studentId:String, dto:AppointmentRequestDTO):Appointment   [2.16]
+markConfirmed():Appointment   [2.18]
+markRejectedOrCancelled(reason:String):Appointment   [2.18]
```

#### StaffProfile (`User`), UC 2.16

```text
- accountId : String   [2.16]
- generalScheduleNote : String   [2.16]
- availableSlotsJson : String   [2.16]
+getGeneralScheduleNote():String   [2.16]
+getAvailableSlotsJson():String   [2.16]
```

#### Account (`User`), UC 2.16, 2.18

```text
- accountId : String   [2.16, 2.18]
- fullName : String   [2.16, 2.18]
- status : AccountStatusEnum   [2.16, 2.18]
```

### Gói `Business Services::Persistence`

#### ResearchTopicDB, UC 2.5, 2.9, 2.16

```text
+findTopicByIdForUpdate(topicId:String):ResearchTopic   [2.5, 2.9]
+findReportByIdempotencyKey(studentId:String, key:String):ProgressReport   [2.5]
+saveIdempotencyRecord(studentId:String, key:String, topicId:String, reportId:String):void   [2.5]
+findPeriodById(periodId:String):ResearchPeriod   [2.5, 2.9]
+existsMembershipInTopic(studentId:String, topicId:String):boolean   [2.5]
+findReportsByTopic(topicId:String):List<ProgressReport>   [2.5, 2.9]
+saveProgressReport(report:ProgressReport):ProgressReport   [2.5, 2.9]
+findTopicById(topicId:String):ResearchTopic   [2.9, 2.16]
+findReportById(reportId:String):ProgressReport   [2.9]
+findActiveMembers(topicId:String):List<Account>   [2.9]
+existsMembershipWithSupervisor(studentId:String, lecturerId:String):boolean   [2.16]
+existsActiveMembership(studentId:String, topicId:String):boolean   [2.16]
```

#### AdminDB, UC 2.9

```text
+getIntConfigValue(key:String, defaultValue:int):int   [2.9]
+countRecentReminders(topicId:String, since:DateTime):int   [2.9]
```

#### UserDB, UC 2.16, 2.18

```text
+findStaffScheduleNote(lecturerId:String):StaffProfile   [2.16]
+findByIdForUpdate(accountId:String):Account   [2.16, 2.18]
```

#### InteractionDB, UC 2.16, 2.18

```text
+existsConfirmedOverlap(studentId:String, lecturerId:String, startTime:DateTime, endTime:DateTime):boolean   [2.16, 2.18]
+existsPendingOverlap(studentId:String, startTime:DateTime, endTime:DateTime):boolean   [2.16]
+saveAppointment(appointment:Appointment):Appointment   [2.16, 2.18]
+findAppointmentsByLecturerAndStatus(lecturerId:String, status:AppointmentStatusEnum):List<Appointment>   [2.18]
+findAppointmentById(appointmentId:String):Appointment   [2.18]
+findAppointmentByIdForUpdate(appointmentId:String):Appointment   [2.18]
```

### Gói `Business Services::ExternalSystemInterfaces`

#### <<Interface>> IFileSecurityAndStorageSystem, UC 2.5, 2.9

```text
+uploadSecureAttachment(file:FileData, type:AttachmentType):AttachmentMetadata   [2.5]
+retrieveAttachment(fileId:String):FileData   [2.9]
```

#### <<Interface>> INotificationSystem, UC 2.5, 2.9, 2.16, 2.18

```text
+sendUserNotification(recipient:Account, notification:Notification):void   [2.5, 2.16, 2.18]
+broadcastNotification(recipients:List<Account>, notification:Notification):void   [2.9]
```

#### <<Interface>> IAuditLogSystem, UC 2.5, 2.9, 2.16, 2.18

```text
+recordImmutableLog(event:AuditEvent):AuditLog   [2.5, 2.9, 2.18]
+recordRejectedLog(event:AuditEvent):void   [2.5, 2.9, 2.16, 2.18]
```

#### <<Interface>> IBackgroundJobSchedulerSystem, UC 2.18

```text
+scheduleAppointmentReminder(appointment:Appointment):void   [2.18]
+cancelAppointmentReminder(appointment:Appointment):void   [2.18]
```

### Gói `Middleware::Security Framework`

#### SecurityFilterChain, UC 2.5, 2.9, 2.16, 2.18

```text
+doFilterInternal(request:HttpServletRequest, response:HttpServletResponse, chain:FilterChain):void   [2.5, 2.9, 2.16, 2.18]
```

#### SessionTokenStore, UC 2.5, 2.9, 2.16, 2.18

```text
+validate(token:String):SessionContext   [2.5, 2.9, 2.16, 2.18]
```

#### SecurityIntrusionRecorder, UC 2.5, 2.9, 2.16, 2.18

```text
+record(request:HttpServletRequest, action:String, reason:String):void   [2.5, 2.9, 2.16, 2.18]
```

## 3. Quan hệ

| Từ | Đến | Loại | Bội số | UC |
|---|---|---|---|---|
| ReportSubmissionForm | ReportTrackingManager | association | 1 - 1 | 2.5 |
| ReportTrackingManager | ProgressReport | association | 1 - 0..* | 2.5, 2.9 |
| ReportTrackingManager | IFileSecurityAndStorageSystem | dependency |  | 2.5, 2.9 |
| ReportTrackingManager | INotificationSystem | dependency |  | 2.5, 2.9 |
| ReportTrackingManager | IAuditLogSystem | dependency |  | 2.5, 2.9 |
| ReportTrackingManager | SecurityFilterChain | dependency |  | 2.5, 2.9 |
| SecurityFilterChain | SessionTokenStore | association | 1 - 1 | 2.5, 2.9, 2.16, 2.18 |
| ReportTrackingManager | ApiExceptionHandler | dependency |  | 2.5, 2.9 |
| ApiExceptionHandler | SecurityIntrusionRecorder | association | 1 - 1 | 2.5, 2.9, 2.16, 2.18 |
| SecurityIntrusionRecorder | IAuditLogSystem | dependency |  | 2.5, 2.9, 2.16, 2.18 |
| ReportTrackingManager | ResearchTopicDB | association | 1 - 1 | 2.5, 2.9 |
| ResearchTopicDB | ResearchTopic | association | 1 - 0..* | 2.5, 2.9, 2.16 |
| ResearchTopicDB | ResearchPeriod | association | 1 - 0..* | 2.5, 2.9 |
| ResearchTopicDB | ProgressReport | association | 1 - 0..* | 2.5, 2.9 |
| ReportTrackingManager | ProgressReport | dependency |  | 2.5, 2.9 |
| ReportSubmissionForm | ProgressReportApiController | dependency |  | 2.5 |
| ProgressReportApiController | ReportTrackingManager | association | 1 - 1 | 2.5, 2.9 |
| ProgressReportApiController | ApiExceptionHandler | dependency |  | 2.5, 2.9 |
| ProgressReportApiController | SecurityFilterChain | dependency |  | 2.5, 2.9 |
| ResearchTopic | ProgressReport | association | 1 - 0..* | 2.5, 2.9 |
| ProgressReport | AttachmentMetadata | association | 1 - 1 | 2.5 |
| ReportTrackingForm | ReportTrackingManager | association | 1 - 1 | 2.9 |
| ReportTrackingManager | AdminDB | association | 1 - 1 | 2.9 |
| ReportTrackingForm | ProgressReportApiController | dependency |  | 2.9 |
| AppointmentBookingForm | AppointmentCoordinator | association | 1 - 1 | 2.16 |
| AppointmentCoordinator | StaffProfile | association | 1 - 0..1 | 2.16 |
| AppointmentCoordinator | Appointment | association | 1 - 0..* | 2.16, 2.18 |
| AppointmentCoordinator | INotificationSystem | dependency |  | 2.16, 2.18 |
| AppointmentCoordinator | SecurityFilterChain | dependency |  | 2.16, 2.18 |
| AppointmentCoordinator | ApiExceptionHandler | dependency |  | 2.16, 2.18 |
| AppointmentCoordinator | UserDB | association | 1 - 1 | 2.16, 2.18 |
| AppointmentCoordinator | ResearchTopicDB | association | 1 - 1 | 2.16 |
| AppointmentCoordinator | InteractionDB | association | 1 - 1 | 2.16, 2.18 |
| UserDB | StaffProfile | association | 1 - 0..* | 2.16 |
| UserDB | Account | association | 1 - 0..* | 2.16, 2.18 |
| InteractionDB | Appointment | association | 1 - 0..* | 2.16, 2.18 |
| AppointmentCoordinator | Appointment | dependency |  | 2.16, 2.18 |
| AppointmentBookingForm | AppointmentApiController | dependency |  | 2.16 |
| AppointmentApiController | AppointmentCoordinator | association | 1 - 1 | 2.16, 2.18 |
| AppointmentApiController | SecurityFilterChain | dependency |  | 2.16, 2.18 |
| AppointmentApiController | ApiExceptionHandler | dependency |  | 2.16, 2.18 |
| AppointmentManagementForm | AppointmentCoordinator | association | 1 - 1 | 2.18 |
| AppointmentCoordinator | IBackgroundJobSchedulerSystem | dependency |  | 2.18 |
| AppointmentCoordinator | IAuditLogSystem | dependency |  | 2.18 |
| AppointmentManagementForm | AppointmentApiController | dependency |  | 2.18 |

## 4. Ánh xạ tên trên hình với mã nguồn (cho bảng kiểm chuẩn)

### 4.1. Tên trên hình không có trong lớp tương ứng của mã

| Lớp | Tên trên hình | Trong `nckh-demo` |
|---|---|---|
| ReportSubmissionForm | `getReportForm`, `displayReportForm` | `renderReportSubmissionAction()` (ReportSubmissionForm.js): nút mở hộp thoại biểu mẫu |
| ReportSubmissionForm | `submitReport`, `displaySubmissionSuccess`, `displaySubmissionOutcome` | hàm gửi biểu mẫu trong cùng tệp (`requestMultipart`, `done`); lỗi do hộp thoại chung hiển thị |
| ReportTrackingForm | `viewTopicReports`, `displayReportList` | `renderReportTracking()` + `components/ReportTable.js` |
| ReportTrackingForm | `downloadReportFile`, `saveFile` | liên kết tải tệp trong `ReportTable.js`; trình duyệt tự lưu tệp |
| ReportTrackingForm | `submitProcessScore`, `showEvaluationSaved` | hộp thoại "Chấm báo cáo" trong `renderReportTracking()` (`put`, `done`) |
| ReportTrackingForm | `sendOverdueReminder`, `showReminderSent`, `displayOutcome` | nút "Nhắc nộp" trong `renderReportTracking()` (`confirmAction`, `post`) |
| AppointmentBookingForm | `viewLecturerSchedule`, `displayLecturerSchedule`, `submitAppointmentRequest`, `displayPendingConfirmation`, `displayBookingOutcome` | `renderAppointmentBooking()` (AppointmentBookingForm.js) |
| AppointmentManagementForm | `viewPendingAppointments`, `displayAppointmentList`, `confirmAppointment`, `rejectAppointment`, `cancelAppointment`, `decideAppointment`, `displayOutcome` | `renderAppointmentManagement()` (AppointmentManagementForm.js) + `components/AppointmentTable.js` |
| SecurityFilterChain | `doFilterInternal` | `OpaqueSessionAuthFilter.doFilterInternal` (lớp trong mã tên `OpaqueSessionAuthFilter`, chuỗi lọc khai báo ở `SecurityConfig`) |
| SessionTokenStore | `validate` | `authenticate(raw, touch)`, trả `PrincipalAccount` |
| ProgressReportApiController | `getSubmissionContext` | không có endpoint riêng: màn hình đề tài đọc cờ `submissionsOpen` và danh sách báo cáo từ `ResearchWorkspaceManager` |
| ProgressReportApiController | `postProgressReport` | `submit` |
| ProgressReportApiController | `getTopicReports` | `tracking` (mọi đề tài đang hướng dẫn); theo từng đề tài thì đi qua màn hình đề tài |
| ProgressReportApiController | `getReportFile` | `download` |
| ProgressReportApiController | `putReportEvaluation` | `evaluate` |
| ProgressReportApiController | `postOverdueReminder` | `remind` |
| ReportTrackingManager | `getSubmissionContext` | `ResearchWorkspaceManager` gọi `ReportTrackingManager.submissionsOpen` và `list` |
| ReportTrackingManager | `submitProgressReport` | `submit` |
| ReportTrackingManager | `getReportsBySupervisor` | `list(actor, true, topicId)` |
| ReportTrackingManager | `downloadReportFile` | `download` |
| ReportTrackingManager | `evaluateProgressReport` | `scoreReport` |
| ReportTrackingManager | `sendOverdueReminder` | `remind` |
| ReportTrackingManager | `verifyStudentMembershipInTopic`, `validateReportTypeAndMilestone`, `verifySubmissionWindow` | các câu `require` trong `submit` (`verifySubmissionWindow` dùng `submissionsOpen`) |
| ReportTrackingManager | `verifyLecturerSupervisesTopic`, `verifyReminderAllowed` | các câu `require` trong `remind` |
| ReportTrackingManager | `verifyLecturerSupervisesReport`, `verifyEvaluationAllowed` | các câu `require` trong `scoreReport` (kiểm tra giảng viên hướng dẫn còn có ở `download`) |
| ResearchTopicDB | `findTopicByIdForUpdate` | `lockTopic` |
| ResearchTopicDB | `existsMembershipInTopic`, `existsActiveMembership` | `member` |
| ResearchTopicDB | `existsMembershipWithSupervisor` | `isStudentSupervisedBy` |
| ResearchTopicDB | `findReportByIdempotencyKey` | `findIdempotencyRecord` |
| ResearchTopicDB | `findReportsByTopic` | `findLatestReportForUpdate` (nộp), `findReportsByActor` (xem), `countSubmittedPeriodicReports` (nhắc hạn) |
| ResearchTopicDB | `findReportById` | `findReportTopicId` + `lockProgressReport`; khi tải tệp: `findReportDownloadMeta` |
| ResearchTopicDB | `saveProgressReport` | `insertProgressReport`, `updateProgressReportSubmission`, `updateProgressReportEvaluation` |
| ResearchTopicDB | `findActiveMembers` | `findActiveMemberIds` |
| ProgressReport | `createWithDeadlineTag` | `markSubmitted` (Thiết kế lớp, Log 14); `submit` tính nhãn `ON_TIME`/`LATE` tại chỗ theo cùng quy tắc |
| ProgressReport | `recordProcessEvaluation` | `ResearchTopicDB.updateProgressReportEvaluation` |
| AppointmentApiController | `getLecturerScheduleNote` | `note` |
| AppointmentApiController | `postAppointment` | `book` |
| AppointmentApiController | `getPendingAppointments` | `supervision` |
| AppointmentApiController | `postConfirm`, `postReject`, `postCancel` | `decide` |
| AppointmentCoordinator | `getLecturerScheduleNote` | `scheduleNote` |
| AppointmentCoordinator | `bookAppointment` | `book` |
| AppointmentCoordinator | `filterFutureSlots` | `parseFutureSlots` |
| AppointmentCoordinator | `validateAppointmentRequest`, `verifyStudentSupervision` | các câu `require` trong `book` |
| AppointmentCoordinator | `getPendingAppointments` | `list` |
| AppointmentCoordinator | `confirmAppointment`, `rejectAppointment`, `cancelAppointment` | `decide` |
| UserDB | `findByIdForUpdate` | `lock` |
| InteractionDB | `findAppointmentsByLecturerAndStatus` | `findAppointmentsByParticipant` |
| InteractionDB | `findAppointmentById` | `findAppointmentParticipants` |
| Appointment | `createPendingAppointment` | tạo bản ghi `PENDING` trong `book` |
| Appointment | `markConfirmed`, `markRejectedOrCancelled` | gán `newStatus` trong `decide` |
| StaffProfile | `getGeneralScheduleNote`, `getAvailableSlotsJson` | cột `general_schedule_note`, `available_slots_json` đọc qua `UserDB.findStaffScheduleNote` |

### 4.2. Có tên đó trong mã nhưng lời gọi thực tế hoặc chữ ký khác

| Lớp | Tên trên hình | UC | Trong `nckh-demo` |
|---|---|---|---|
| IFileSecurityAndStorageSystem | `uploadSecureAttachment` | 2.5 | gọi qua `store(...)`; chữ ký Java nhận thêm chủ sở hữu và đối tượng gắn tệp, trả `String fileId` |
| IFileSecurityAndStorageSystem | `retrieveAttachment` | 2.9 | gọi qua `load(...)`; chữ ký Java `(entityType, entityId, fileId)`, trả `Download` |
| INotificationSystem | `sendUserNotification` | 2.5, 2.16, 2.18 | `sendLinked(sender, recipients, title, content, channel, target)` |
| INotificationSystem | `broadcastNotification` | 2.9 | `sendLinked` (một lời gọi, nhiều người nhận) |
| IAuditLogSystem | `recordImmutableLog` | 2.5, 2.9, 2.18 | gọi qua `record` / `recordChange` |
| InteractionDB | `saveAppointment` | 2.18 | khi duyệt/từ chối/hủy dùng `updateAppointmentDecision` |
| ResearchTopicDB | `findTopicById` | 2.16 | dùng `findTopicSupervisor` |
| IBackgroundJobSchedulerSystem | `scheduleAppointmentReminder / cancelAppointmentReminder` | 2.18 | mã gọi `schedule` / `cancel` |

## 5. Endpoint và mã trả về: hình so với mã

| UC | Trong mã |
|---|---|
| 2.5 | `POST /api/v1/reports/topics/{topic}` (multipart, header `Idempotency-Key`), trả 200 kèm `id` |
| 2.9 | `GET /api/v1/reports/tracking`; `GET /api/v1/reports/{id}/files/{file}` (sinh viên trong nhóm cũng tải được); `PUT /api/v1/reports/{id}/evaluation`; `POST /api/v1/reports/topics/{topic}/remind`, trả 200 |
| 2.16 | `GET /api/v1/appointments/schedule-note/{lecturer}`; `POST /api/v1/appointments`, trả 200 kèm `id` (hình: 201 `AppointmentDTO`) |
| 2.18 | `GET /api/v1/appointments/supervision`; `POST /api/v1/appointments/{id}/{action}`, trả 200 không có nội dung (hình: 200 `AppointmentDTO`) |

Lỗi 403 ở cả bốn UC được ghi nhật ký qua `ApiExceptionHandler`, `SecurityIntrusionRecorder` rồi `IAuditLogSystem.recordRejectedLog` (`REQUIRES_NEW`).
