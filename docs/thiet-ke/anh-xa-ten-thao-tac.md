# Ánh xạ tên thao tác giữa thiết kế và mã nguồn

Bảng này trước đây là Bảng 3.1 của Tài liệu Thiết kế ca sử dụng, được tách ra ngày 23/12/2026 để tài liệu thiết kế không chứa chi tiết cài đặt. Ngày 24/12/2026, nhóm bổ sung đủ các thao tác của 11 lớp điều phối trong Thiết kế lớp. Báo cáo demo trích phần chính tại Mục 5.5.

## 1. Lớp điều phối nghiệp vụ

11 lớp điều phối có 53 thao tác trong thiết kế. 07 thao tác giữ nguyên tên, các thao tác còn lại đổi tên hoặc được gộp.

| Lớp | Tên trong thiết kế | Tên trong mã nguồn |
| --- | --- | --- |
| `AuthenticationManager` | `login`, `logout` | `login`, `logout` |
| `TopicCatalogManager` | `searchTopics` | `search` |
| `TopicCatalogManager` | `detail` | `detail` |
| `TopicCatalogManager` | `downloadTopicAttachment` | `file` |
| `TopicCatalogManager` | `proposeTopic` | `propose` |
| `TopicCatalogManager` | `getSupervisedTopics` | `own` |
| `TopicCatalogManager` | `updateSupervisedTopic` | `edit` |
| `StudentProfileManager` | `getOwnProfile`, `syncAcademicInfo`, `updateStudentProfile` | `get`, `sync`, `update` |
| `TopicRegistrationManager` | `getOpenTopicsInShift` | `search` của `TopicCatalogManager` (kết quả có cờ đề tài đang mở đăng ký) |
| `TopicRegistrationManager` | `submitRegistration` | `register` |
| `TopicRegistrationManager` | `getPendingRegistrationsByLecturer` | `applicants` |
| `TopicRegistrationManager` | `approveStudentRegistration`, `rejectStudentRegistration` | `decide` |
| `ReportTrackingManager` | `getSubmissionContext` | `getSubmissionContext` |
| `ReportTrackingManager` | `submitProgressReport` | `submit` |
| `ReportTrackingManager` | `getReportsBySupervisor` | `list` |
| `ReportTrackingManager` | `downloadReportFile` | `download` |
| `ReportTrackingManager` | `evaluateProgressReport` | `scoreReport` |
| `ReportTrackingManager` | `sendOverdueReminder` | `remind` |
| `CouncilEvaluationManager` | `getPendingApprovalTopics` | `pending` |
| `CouncilEvaluationManager` | `approveTopic`, `rejectTopic` | `decide` |
| `CouncilEvaluationManager` | `getAssignedDefenseTopics` | `assigned` |
| `CouncilEvaluationManager` | `downloadDefenseReport` | `download` |
| `CouncilEvaluationManager` | `submitDefenseEvaluation` | `evaluate` |
| `GradeAppealManager` | `getAppealEligibility` | `window` |
| `GradeAppealManager` | `submitGradeAppeal` | `submit` |
| `GradeAppealManager` | `getAssignedAppeals` | `assigned` |
| `GradeAppealManager` | `downloadAppealEvidence` | `evidence` |
| `GradeAppealManager` | `resolveGradeAppeal` | `resolve` |
| `ScheduleAndCouncilManager` | `publishResearchPeriod` | `publish` |
| `ScheduleAndCouncilManager` | `getUnassignedTargetsAndMembers` | `candidates` |
| `ScheduleAndCouncilManager` | `assignCouncil` | `assign` |
| `ScheduleAndCouncilManager` | `summarize` | `summarize` |
| `RegistrationShiftManager` | `createRegistrationShift`, `cancelRegistrationShift` | `create`, `cancel` |
| `RegistrationShiftManager` | `addTopic` | `addTopic` |
| `RegistrationShiftManager` | `closeShiftAndExportToFaculty`, `retryFacultySync` | `close`, `retry` |
| `AppointmentCoordinator` | `getLecturerScheduleNote` | `scheduleNote` |
| `AppointmentCoordinator` | `bookAppointment` | `book` |
| `AppointmentCoordinator` | `getPendingAppointments` | `list` (trả nhiều trạng thái, xem bảng ánh xạ API) |
| `AppointmentCoordinator` | `confirmAppointment`, `rejectAppointment`, `cancelAppointment` | `decide` |
| `UserAccountManager` | `listAccounts`, `updateRoles` | `list`, `roles` |
| `UserAccountManager` | `lockAccount`, `unlockAccount` | `lock` |
| `UserAccountManager` | `audit` | `audit` |

## 2. Phiên đăng nhập

| Lớp | Tên trong thiết kế | Tên trong mã nguồn |
| --- | --- | --- |
| `SessionTokenStore` | `createToken` | `create` |
| `SessionTokenStore` | `validate` | `authenticate` |
| `SessionTokenStore` | `revoke` | `revoke` |
| `SessionTokenStore` | `revokeDbSessionsInTx`, `revokeByAccountId` | `revokeDbSessionsInTx` |
| `SessionTokenStore` | `notifyCloseSseConnections` | `closeAccount` của `INotificationSystem`, gọi sau khi giao dịch hoàn tất |

## 3. Thao tác nội bộ của hệ thống con

06 giao diện `I*System` giữ nguyên tên các thao tác công khai trong thiết kế.

| Lớp | Tên trong thiết kế | Tên trong mã nguồn |
| --- | --- | --- |
| `SsePublisherRegistry` | `closeEmittersByAccountId` | `close` |
| `NotificationWorker` | `pollAndDispatchOutbox` | `publishWeb` (250 ms), `publishMail` (750 ms) |
| `OutboxRecoveryHandler` | `recoverInterruptedOutboxEvents` | `recoverStuck`, chạy trong mỗi vòng quét |
| `FacultySyncWorker` | `processPendingSyncTasks` | `poll` |
| `FacultySyncRecoveryHandler` | `recoverInterruptedTasks` | `poll` của `FacultySyncWorker`, phục hồi trong mỗi vòng quét |
| `ScheduledJobHandler` | `executeAsync` | `runDue` |
| `AttachmentReconciliationService` | `reconcileChecksumsAndOrphans` | `reconcile` (gọi `cleanupOrphanFiles` và `verifyChecksums`) |
