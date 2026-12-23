# Ánh xạ tên thao tác giữa thiết kế và mã nguồn

Bảng này trước đây là Bảng 3.1 của Tài liệu Thiết kế ca sử dụng. Bảng được tách ra ngày 23/12/2026 để tài liệu thiết kế không chứa chi tiết cài đặt.

| Lớp | Tên trong thiết kế | Tên trong mã nguồn |
| --- | --- | --- |
| TopicCatalogManager | searchTopics | search |
| TopicCatalogManager | proposeTopic | propose |
| TopicCatalogManager | updateSupervisedTopic | edit |
| TopicCatalogManager | downloadTopicAttachment | file |
| StudentProfileManager | getOwnProfile, syncAcademicInfo, updateStudentProfile | get, sync, update |
| TopicRegistrationManager | submitRegistration | register |
| TopicRegistrationManager | approveStudentRegistration, rejectStudentRegistration | decide |
| ReportTrackingManager | submitProgressReport | submit |
| ReportTrackingManager | evaluateProgressReport | scoreReport |
| ReportTrackingManager | sendOverdueReminder | remind |
| ReportTrackingManager | downloadReportFile | download |
| CouncilEvaluationManager | approveTopic, rejectTopic | decide |
| CouncilEvaluationManager | submitDefenseEvaluation | evaluate |
| CouncilEvaluationManager | downloadDefenseReport | download |
| GradeAppealManager | submitGradeAppeal | submit |
| GradeAppealManager | resolveGradeAppeal | resolve |
| GradeAppealManager | downloadAppealEvidence | evidence |
| ScheduleAndCouncilManager | publishResearchPeriod | publish |
| ScheduleAndCouncilManager | assignCouncil | assign |
| RegistrationShiftManager | createRegistrationShift, cancelRegistrationShift | create, cancel |
| RegistrationShiftManager | closeShiftAndExportToFaculty, retryFacultySync | close, retry |
| AppointmentCoordinator | bookAppointment | book |
| AppointmentCoordinator | confirmAppointment, rejectAppointment, cancelAppointment | decide |
| UserAccountManager | listAccounts, updateRoles | list, roles |
| UserAccountManager | lockAccount, unlockAccount | lock |
| SessionTokenStore | revokeByAccountId | revokeDbSessionsInTx |
