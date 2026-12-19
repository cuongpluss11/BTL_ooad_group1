# Lớp và thao tác trên VOPC của UC 2.5, 2.9, 2.16, 2.18

Trích từ các sơ đồ lớp trong `docs/ucd-<uc>/xml/` (dấu — là lớp không ghi thao tác). Dùng để rà Hình 3.1, 3.2 và Bảng 3.1–3.3.

## UC 2.5

| Lớp / giao diện | Thao tác |
| --- | --- |
| `ApiExceptionHandler` | `status(error, request)` |
| `AttachmentMetadata` | — |
| `IAuditLogSystem` | `recordImmutableLog(event)`<br>`recordRejectedLog(event)` |
| `IFileSecurityAndStorageSystem` | `uploadSecureAttachment(file, type)` |
| `INotificationSystem` | `sendUserNotification(recipient, notification)` |
| `ProgressReport` | `createWithDeadlineTag(dto, file, serverNow)` |
| `ProgressReportApiController` | `getSubmissionContext(topic)`<br>`submit(topic, data, file, key)` |
| `ReportSubmissionForm` | `getReportForm(topicId)`<br>`submitReport(topicId, reportType, summary, file)`<br>`displayReportForm()`<br>`displaySubmissionSuccess()`<br>`displaySubmissionOutcome()` |
| `ReportTrackingManager` | `getSubmissionContext(studentId, topicId)`<br>`submitProgressReport(studentId, topicId, dto, file)`<br>`verifyStudentMembershipInTopic(studentId, topicId)`<br>`verifySubmissionWindow(topic, period)`<br>`validateReportTypeAndMilestone(dto, previousReports)` |
| `ResearchPeriod` | — |
| `ResearchTopic` | — |
| `ResearchTopicDB` | `findTopicByIdForUpdate(topicId)`<br>`findReportByIdempotencyKey(studentId, key)`<br>`saveIdempotencyRecord(studentId, key, topicId, reportId)`<br>`findPeriodById(periodId)`<br>`existsMembershipInTopic(studentId, topicId)`<br>`findReportsByTopic(topicId)`<br>`saveProgressReport(report)` |
| `SecurityFilterChain` | `doFilterInternal(request, response, chain)` |
| `SecurityIntrusionRecorder` | `record(request, action, reason)` |
| `SessionTokenStore` | `validate(token)` |

## UC 2.9

| Lớp / giao diện | Thao tác |
| --- | --- |
| `IAuditLogSystem` | `recordImmutableLog(event)` |
| `IFileSecurityAndStorageSystem` | `retrieveAttachment(fileId)` |
| `INotificationSystem` | `broadcastNotification(recipients, notification)` |
| `ProgressReport` | `recordProcessEvaluation(score, comment)` |
| `ProgressReportApiController` | `tracking()`<br>`download(id, file)`<br>`evaluate(id, input)`<br>`remind(topic)` |
| `ReportTrackingForm` | `downloadReportFile(reportId, fileId)`<br>`submitProcessScore(reportId, score, comment)`<br>`sendOverdueReminder(topicId)`<br>`saveFile()`<br>`showEvaluationSaved()`<br>`showReminderSent()`<br>`downloadOrShowError()`<br>`displaySavedEvaluation()`<br>`updateReportRow()`<br>`saveOrShowError()`<br>`displayOutcome()` |
| `ReportTrackingManager` | `getReportsBySupervisor(lecturerId, topicId)`<br>`downloadReportFile(actorId, reportId, fileId)`<br>`evaluateProgressReport(lecturerId, reportId, score, comment)`<br>`sendOverdueReminder(lecturerId, topicId)`<br>`verifyLecturerSupervisesReport(lecturerId, reportId)` |
| `ResearchTopic` | — |
| `ResearchTopicDB` | `findReportById(reportId)`<br>`findReportsByTopic(topicId)`<br>`saveProgressReport(report)`<br>`findTopicById(topicId)` |
| `SecurityFilterChain` | `doFilterInternal(request, response, chain)` |
| `SessionTokenStore` | `validate(token)` |

## UC 2.16

| Lớp / giao diện | Thao tác |
| --- | --- |
| `Account` | — |
| `ApiExceptionHandler` | `status(error, request)` |
| `Appointment` | `createPendingAppointment(studentId, dto)` |
| `AppointmentApiController` | `note(lecturer)`<br>`book(input)` |
| `AppointmentBookingForm` | `viewLecturerSchedule(lecturerId)`<br>`displayLecturerSchedule()`<br>`submitAppointmentRequest(dto)`<br>`displayPendingConfirmation()`<br>`displayBookingOutcome()` |
| `AppointmentCoordinator` | `getLecturerScheduleNote(studentId, lecturerId)`<br>`bookAppointment(studentId, dto)`<br>`filterFutureSlots(availableSlotsJson)`<br>`validateAppointmentRequest(dto)`<br>`verifyStudentSupervision(studentId, topicId, lecturerId)` |
| `IAuditLogSystem` | `recordRejectedLog(event)` |
| `INotificationSystem` | `sendUserNotification(recipient, notification)` |
| `InteractionDB` | `existsConfirmedOverlap(studentId, lecturerId, startTime, endTime)`<br>`existsPendingOverlap(studentId, startTime, endTime)`<br>`saveAppointment(appointment)` |
| `ResearchTopic` | — |
| `ResearchTopicDB` | `existsMembershipWithSupervisor(studentId, lecturerId)`<br>`findTopicById(topicId)`<br>`existsActiveMembership(studentId, topicId)` |
| `SecurityFilterChain` | `doFilterInternal(request, response, chain)` |
| `SecurityIntrusionRecorder` | `record(request, action, reason)` |
| `SessionTokenStore` | `validate(token)` |
| `StaffProfile` | `getGeneralScheduleNote()`<br>`getAvailableSlotsJson()` |
| `UserDB` | `findStaffScheduleNote(lecturerId)`<br>`findByIdForUpdate(accountId)` |

## UC 2.18

| Lớp / giao diện | Thao tác |
| --- | --- |
| `Appointment` | `markConfirmed()`<br>`markRejectedOrCancelled(reason)` |
| `AppointmentApiController` | `supervision()`<br>`decide(id, action, reason)` |
| `AppointmentCoordinator` | `getPendingAppointments(lecturerId)`<br>`confirmAppointment(lecturerId, appointmentId)`<br>`rejectAppointment(lecturerId, appointmentId, reason)`<br>`cancelAppointment(actorId, appointmentId, reason)` |
| `AppointmentManagementForm` | `confirmAppointment(appointmentId)`<br>`rejectAppointment(appointmentId, reason)`<br>`cancelAppointment(appointmentId, reason)`<br>`rejectOrCancelAppointment(appointmentId, reason)`<br>`displayOutcome()`<br>`refreshAppointmentList()`<br>`decideAppointment(appointmentId, action, reason)` |
| `IBackgroundJobSchedulerSystem` | `scheduleAppointmentReminder(appointment)`<br>`cancelAppointmentReminder(appointment)` |
| `INotificationSystem` | `sendUserNotification(recipient, notification)` |
| `InteractionDB` | `findAppointmentById(appointmentId)`<br>`findAppointmentsByLecturerAndStatus(lecturerId, status)`<br>`saveAppointment(appointment)`<br>`findAppointmentByIdForUpdate(appointmentId)`<br>`existsConfirmedOverlap(lecturerId, scheduledAt)` |
| `SecurityFilterChain` | `doFilterInternal(request, response, chain)` |
| `SessionTokenStore` | `validate(token)` |

## Đối chiếu với Hình 3.1 (`3.1.xml` trên Drive)

So theo phần mô hình của `3.1.xml` (bản sửa ngày 18/12, 53 lớp và giao diện). Trình kết nối Drive cắt cụt phần toạ độ hình nên chưa kiểm được lớp nào thực sự được đặt lên hình.

- Năm giao diện hệ thống con mà bốn UC dùng (`IAuditLogSystem`, `IBackgroundJobSchedulerSystem`, `IFileSecurityAndStorageSystem`, `INotificationSystem` và các lớp lưu vết kèm theo) không thiếu thao tác nào.
- Lớp thường trên 3.1 không ghi thao tác. Mục 3.1 viết thao tác nằm ở VOPC từng ca, nên đây có vẻ là chủ ý và không cần sửa.
- Bảy lớp có ở bốn UC nhưng không có trong mô hình 3.1:

| Lớp | Loại | UC |
| --- | --- | --- |
| `StaffProfile` | thực thể | 2.16 |
| `ApiExceptionHandler` | xử lý lỗi ở biên API | 2.5, 2.16 |
| `SecurityIntrusionRecorder` | bảo mật | 2.5, 2.16 |
| `ReportSubmissionForm` | giao diện | 2.5 |
| `ReportTrackingForm` | giao diện | 2.9 |
| `AppointmentBookingForm` | giao diện | 2.16 |
| `AppointmentManagementForm` | giao diện | 2.18 |

Mô hình 3.1 không có lớp Form nào, trong khi đoạn chữ Mục 3.1 có nhắc "Lớp giao diện người dùng tiếp nhận thao tác". Cần Cường quyết định vẽ thêm Form hay sửa câu đó.

## Tin nhắn gửi Cường

> Cường ơi, Lực đã chèn xong UC 2.5, 2.9, 2.16, 2.18 vào Docs. Danh sách lớp và thao tác nằm ở file `docs/LOP-THAO-TAC-UC-2.5-2.9-2.16-2.18.md`. Đối chiếu với 3.1.xml thì giao diện hệ thống con khớp. Còn thiếu `StaffProfile`, `ApiExceptionHandler`, `SecurityIntrusionRecorder`. Bốn Form cũng chưa có, nhưng 3.1 hiện không vẽ Form nào dù đoạn chữ có nhắc lớp giao diện, nên Cường xem muốn thêm hay sửa câu. Mục 3.2 đang có hình nhưng chưa có chữ.
