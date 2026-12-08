# 04 — Phân tích Ca sử dụng: 19 Use-Case Realizations & 40 Lớp Phân tích (`Phân tích ca sử dụng .pdf`)

> **Nguồn:** `Report _ Assignment 2\Phân tích ca sử dụng .pdf` (v2.0, 18/11/2026, 52 trang — 38/38 biểu đồ ảnh: 19 Sequence + 19 VOPC) & **cập nhật v2.1 (08/12/2026)** trên Google Docs (`1xmKi8Gwgpxb8NV5C4qhTUlr2jfWiH8mWhwCx4U8mVWo`): bổ sung ánh xạ cơ chế **Phân tán** cho 8 lớp điều khiển và 10 lớp ranh giới người dùng đồng bộ với Mục `2.4.8` của *Tài liệu về xác định các cơ chế thiết kế*.

---

## 1. Danh mục đầy đủ 40 Lớp Phân tích & Bảng ánh xạ Cơ chế Phân tích (Mục 3 — v2.1)

### 1.1. 8 Lớp Điều khiển (`<<control>>` — Application Package)
| Lớp phân tích | Cơ chế phân tích (v2.1, 08/12/2026) | Tách sang Design (As3) |
| :--- | :--- | :--- |
| `AuthenticationManager` | Bảo mật, Giao tiếp, Ghi nhật ký, **Phân tán** | `AuthenticationManager` |
| `TopicCatalogManager` | Tính nhất quán, Giao tiếp, Bảo mật, Ghi nhật ký, **Phân tán** | `TopicCatalogManager` |
| `RegistrationManager` | Tính nhất quán, Giao tiếp, Giao dịch & đồng thời, Tiến trình chạy ngầm, Ghi nhật ký, Giao tiếp ngoài (Read-only), **Phân tán** | `StudentProfileManager` + `TopicRegistrationManager` |
| `ReportTrackingManager` | Tính nhất quán, Giao tiếp, Bảo mật (Kiểm tra an toàn tệp), Tiến trình chạy ngầm, Ghi nhật ký, **Phân tán** | `ReportTrackingManager` |
| `AppointmentCoordinator` | Tính nhất quán, Giao tiếp, Bảo mật, Tiến trình chạy ngầm, **Phân tán** | `AppointmentCoordinator` |
| `EvaluationAndAppealManager` | Tính nhất quán, Giao tiếp, Bảo mật, Giao dịch & đồng thời, Ghi nhật ký, **Phân tán** | `CouncilEvaluationManager` + `GradeAppealManager` |
| `ScheduleAndCouncilManager` | Tính nhất quán, Giao tiếp, Giao dịch & đồng thời, Tiến trình chạy ngầm, **Phân tán** *(thiếu Ghi nhật ký ở R2 — xem `R-05`)* | `ScheduleAndCouncilManager` |
| `AdminAndShiftManager` | Tính nhất quán, Giao tiếp, Bảo mật, Giao tiếp hệ thống ngoài, Ghi nhật ký, **Phân tán** *(thiếu Tiến trình chạy ngầm ở R2 — xem `R-12`)* | `UserAccountManager` + `RegistrationShiftManager` |

### 1.2. 12 Lớp Ranh giới (`<<boundary>>` — 10 User UI + 2 External System)
| Lớp phân tích | Loại | Cơ chế phân tích (v2.1, 08/12/2026) |
| :--- | :--- | :--- |
| `SignInForm` | User Boundary | Bảo mật, **Phân tán** |
| `TopicSearchForm` | User Boundary | **Phân tán** *(trước v2.1: Không)* |
| `StudentProfileForm` | User Boundary | Bảo mật, **Phân tán** |
| `TopicRegistrationForm` | User Boundary | **Phân tán** *(trước v2.1: Không)* |
| `ReportSubmissionForm` | User Boundary | Bảo mật, **Phân tán** |
| `AppointmentForm` | User Boundary | **Phân tán** *(trước v2.1: Không)* |
| `TopicManagementForm` | User Boundary | Bảo mật, **Phân tán** |
| `CouncilEvaluationForm` | User Boundary | Bảo mật, **Phân tán** |
| `DeanManagementView` | User Boundary | **Phân tán** *(trước v2.1: Không)* |
| `AdminManagementView` | User Boundary | Bảo mật, **Phân tán** |
| `UniversityDBBoundary` | External Boundary | Giao tiếp hệ thống ngoài (Truy xuất chỉ đọc), Bảo mật |
| `FacultySystemBoundary` | External Boundary | Giao tiếp hệ thống ngoài (Đồng bộ có cấu trúc), Giao tiếp (Hàng đợi chịu lỗi) |

### 1.3. 20 Lớp Thực thể (`<<entity>>` — 5 gói Domain)
> Lưu ý v2.1: 20 lớp thực thể miền được quản lý tập trung phía máy chủ, chỉ truyền dữ liệu qua biên mạng dưới dạng DTO/JSON nên không gắn trực tiếp `Phân tán` ở bảng 40 lớp phân tích.
- **User (7):** `Account`, `StudentAccount`, `LecturerAccount`, `CouncilMemberAccount`, `DeanAccount`, `AdminAccount` *(Tính nhất quán, Bảo mật)*; `StudentProfile` *(Tính nhất quán, Bảo mật, Giao tiếp hệ thống ngoài)*.
- **ResearchTopic (5):** `ResearchPeriod`, `RegistrationShift` *(Tính nhất quán, Bảo mật, Tiến trình chạy ngầm)*; `ResearchTopic` *(Tính nhất quán, Bảo mật, Giao tiếp ngoài, Giao dịch & đồng thời)*; `TopicRegistration` *(Tính nhất quán, Bảo mật, Giao dịch & đồng thời, Tiến trình chạy ngầm)*; `ProgressReport` *(Tính nhất quán, Giao tiếp, Bảo mật, Tiến trình chạy ngầm)*.
- **Evaluation (3):** `CouncilAssignment`, `EvaluationRecord` *(Tính nhất quán, Bảo mật, Giao dịch & đồng thời)*; `GradeAppeal` *(Tính nhất quán, Bảo mật, Tiến trình chạy ngầm)*.
- **Interaction (2):** `Appointment` *(Tính nhất quán, Giao tiếp, Bảo mật, Tiến trình chạy ngầm)*; `Notification` *(Tính nhất quán, Giao tiếp, Tiến trình chạy ngầm)*.
- **Admin (3):** `SystemErrorReport`, `SystemConfig` *(Tính nhất quán, Bảo mật)*; `AuditLog` *(Tính nhất quán, Bảo mật, Ghi nhật ký)*.

---

## 2. Trích xuất chi tiết 19/19 Use-Case Realizations (từ 38 ảnh Sequence + VOPC)

> Mỗi UC dưới đây ghi chính xác **các lớp tham gia**, **trách nhiệm (`// responsibility()`) trên từng lớp VOPC**, và **luồng thông điệp (Sequence Diagram)** trích nguyên văn từ hình ảnh trong `Phân tích ca sử dụng .pdf`.

### UC 2.1 — Đăng nhập (`Hình 2.1.1` tr.8 & `Hình 2.1.2` tr.9)
- **Lớp tham gia:** `SignInForm`, `AuthenticationManager` (`-maxFailedAttempts : int`), `<<Abstract>> Account` + 5 lớp con (`StudentAccount`, `LecturerAccount`, `CouncilMemberAccount`, `DeanAccount`, `AdminAccount`). *(Lưu ý: KHÔNG có `UniversityDBBoundary` và KHÔNG có `AuditLog` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `SignInForm` (`-username, -password`): `// enterCredentials()`, `// submitSignIn()`, `// responseAuthError()`
  - `AuthenticationManager`: `// normalizeCredentials()`, `// checkFailedLoginAttempts()`, `// lockAccountTemporarily()`, `// checkRBACPermission()`, `// authenticate(username, password)`
  - `Account`: `// findByUsername()`, `// getAccountStatus()`
- **Luồng Sequence (`Hình 2.1.1`):**
  1. `Người dùng -> SignInForm`: `1: // enterCredentials()`, `2: // submitSignIn()`
  2. `SignInForm -> AuthenticationManager`: `3: // authenticate(username, password)`
  3. `AuthenticationManager -> Account`: `4: // findByUsername(username)` → `5: accountData`
  4. `AuthenticationManager` (self): `6: // verifyPassword(password, passwordHash)` *(xem xung đột `R-01`)*
  5. `alt [Thông tin hợp lệ và tài khoản đang hoạt động]`: `7: // getAccountStatus()` → `8: accountStatus` → `9: // createSession()` → `10: authSuccessToken` → `11: "Xác thực thành công"`
  6. `alt [Sai thông tin đăng nhập]`: `12: // checkFailedLoginAttempts(ipAddress, account)` → `13: authenticateError` → `14: // responseAuthError()` → `15: "Thông tin đăng nhập sai"`
  7. `alt [Tài khoản đang bị khóa]`: `16: accountLockedError` → `17: // responseAuthError()` → `18: "Tài khoản của bạn đã bị khóa"`

### UC 2.2 — Tra cứu đề tài (`Hình 2.2.1` tr.10 & `Hình 2.2.2` tr.11)
- **Lớp tham gia:** `TopicSearchForm`, `TopicCatalogManager`, `ResearchTopic`, `LecturerAccount`.
- **Trách nhiệm trên VOPC:**
  - `TopicSearchForm`: `// enterKeyword()`, `// selectFilterCriteria()`, `// requestSearchTopic()`, `// viewTopicDetail()`, `// responseError()`
  - `TopicCatalogManager`: `// normalizeSearchCriteria()`, `// getTopicDetail()`
  - `ResearchTopic`: `// queryTopics()`, `// getDetail()`
  - `LecturerAccount`: `// getSupervisorInfo()`
- **Luồng Sequence (`Hình 2.2.1`):**
  1. `1: // enterKeyword()`, `opt [Chọn bộ lọc] 2: // selectFilterCriteria()`, `3: // requestSearchTopic()` → `4: // normalizeSearchCriteria(keyword, filters)` → `5: // queryTopics(criteria)` → `6: topicList`.
  2. `alt [Tìm thấy đề tài phù hợp]`: hiển thị danh sách phân trang; `opt [Xem chi tiết]` `9: // viewTopicDetail()` → `10: // getTopicDetail(topicCode)` → `11: // getDetail()` (`ResearchTopic`) + `13: // getSupervisorInfo()` (`LecturerAccount`) → `16: hiển thị trang chi tiết đề tài & tài liệu`.
  3. `alt [Không tìm thấy]`: `17: emptyResult` → `18: // responseError()` → `19: "Không tìm thấy đề tài phù hợp"`.

### UC 2.3 — Quản lý hồ sơ cá nhân (`Hình 2.3.1` tr.13 & `Hình 2.3.2` tr.14)
- **Lớp tham gia:** `StudentProfileForm`, `RegistrationManager`, `UniversityDBBoundary`, `StudentAccount` (`1` ◆─ `0..1` `StudentProfile`), `StudentProfile`. *(Không có `AuditLog` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `StudentProfileForm`: `// getProfileForm()`, `// enterProfileData()`, `// uploadEvidenceFile()`, `// submitProfile()`, `// cancelUpdate()`, `// responseError()`
  - `RegistrationManager`: `// getExistingProfile()`, `// validateProfileAndFile()`, `// verifyBlockedExtensions()`, `// scanFileForMalware()`
  - `UniversityDBBoundary`: `// getStudentInfo(studentCode : String)`
  - `StudentAccount`: `// getStudentProfile()`
  - `StudentProfile`: `// getProfileData()`, `// updateProfile()`
- **Luồng Sequence (`Hình 2.3.1`):**
  1. `1: // getProfileForm()` → `2: // getExistingProfile()` → `3: // getStudentCodeFromSession()` → `4: // getStudentInfo(studentCode)` (`UniversityDBBoundary`) → `5: studentInfo(GPA, CPA, class,...)` + `6: // getProfileData()` (`StudentProfile`) → `8: profileFormWithData`. *(Lưu ý: chưa ghi DB ở bước này.)*
  2. `10: // enterProfileData()`, `opt [Đính kèm CV] 11: // uploadEvidenceFile()`.
  3. `alt [Lưu hồ sơ]`: `12: // submitProfile()` → `13: // validateProfileAndFile(profileData, file)` → `opt [Có tệp] 14: // verifyBlockedExtensions(fileName)` + `15: // scanFileForMalware(fileStream)`.
     - `alt [Hợp lệ & an toàn]`: `16: // updateProfile(informations)` → `19: "Cập nhật hồ sơ thành công"`.
     - `alt [Lỗi]`: `20: validationErrorDetails` → `21: // responseError()`.
  4. `alt [Hủy]`: `23: // cancelUpdate()` → `24: hủy thay đổi`.

### UC 2.4 — Đăng ký đề tài (`Hình 2.4.1` tr.15 & `Hình 2.4.2` tr.16)
- **Lớp tham gia:** `TopicRegistrationForm`, `RegistrationManager`, `RegistrationShift`, `ResearchTopic`, `StudentProfile`, `TopicRegistration`, `Notification`.
- **Trách nhiệm trên VOPC:**
  - `TopicRegistrationForm`: `// viewOpenTopicsInShift()`, `// selectTopicToRegister()`, `// confirmRegistration()`, `// displayQuotaWarning()`, `// responseError()`
  - `RegistrationManager`: `// getOpenTopics()`, `// isRegistrationAvailable()`, `// checkStudentEligibility()`, `// createPendingRegistration()`, `// verifyIdempotency()`
  - `RegistrationShift`: `// getTopicsInShift()` | `ResearchTopic`: `// checkQuotaStatus()` | `StudentProfile`: `// checkProfileExists()` | `TopicRegistration`: `// constructRegistration()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.4.1`):**
  1. `1: // viewOpenTopicsInShift()` → `2: // getOpenTopics(shiftName)` → `3: // getTopicsInShift()`.
  2. `7: // selectTopicToRegister()` → `8: // isRegistrationAvailable(shiftName, topicCode)` → `9: // checkQuotaStatus()` + `11: // checkProfileExists(studentCode)` + `13: // checkStudentEligibility(studentCode, periodName)`.
  3. `alt [Đủ điều kiện]`: `14: eligibilityConfirmed(profileSnapshot)` → `16: // confirmRegistration()` → `17: // createPendingRegistration(registration)` → `18: // verifyIdempotency(studentCode, topicCode)` → `19: // constructRegistration(student, topic, profile)` → `21: // constructNotification(lecturer, newRegMsg)` → `24: "Gửi đơn đăng ký thành công"`.
  4. `alt [Đủ chỉ tiêu = 0]`: `26: // displayQuotaWarning()`.
  5. `alt [Chưa có hồ sơ hoặc đã trúng tuyển]`: `29: // responseError()`.

### UC 2.5 — Nộp báo cáo (`Hình 2.5.1` tr.17 & `Hình 2.5.2` tr.18)
- **Lớp tham gia:** `ReportSubmissionForm`, `ReportTrackingManager`, `ResearchPeriod`, `ResearchTopic`, `ProgressReport`, `Notification`. *(Không có `AuditLog` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `ReportSubmissionForm`: `// getReportForm()`, `// enterProgressInfo()`, `// uploadReportFile()`, `// submitReport()`, `// responseError()`
  - `ReportTrackingManager`: `// checkSubmissionDeadline()`, `// validateFileFormatAndSize()`, `// verifyBlockedExtensions()`, `// scanFileForMalware()`, `// checkDeadlineAndTagStatus()`, `// recordProgressReport()`
  - `ResearchPeriod`: `// getReportDeadline()` | `ProgressReport`: `// constructReport()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.5.1`):**
  1. `1: // getReportForm()` → `2: // checkSubmissionDeadline(periodId)` → `3: // getReportDeadline()`.
  2. `7: // enterProgressInfo()`, `8: // uploadReportFile()`, `9: // submitReport()` → `10: // validateFileFormatAndSize(file, 50MB)` → `11: // verifyBlockedExtensions(fileName)` → `12: // scanFileForMalware(fileStream)`.
  3. `alt [Hợp lệ & an toàn]`: `13: // checkDeadlineAndTagStatus(periodId, submittedTime)` → `14: // constructReport(informations)` → `16: // recordProgressReport(report)` → `17: // constructNotification(lecturer, newReportMsg)` → `20: "Nộp báo cáo thành công"`.
  4. `alt [Tệp không hợp lệ]`: `21: invalidFileError` → `22: // responseError()`.

### UC 2.6 — Khiếu nại điểm (`Hình 2.6.1` tr.19 & `Hình 2.6.2` tr.20)
- **Lớp tham gia:** `CouncilEvaluationForm`, `EvaluationAndAppealManager`, `ResearchPeriod`, `ResearchTopic`, `GradeAppeal`, `Notification`. *(Lưu ý: KHÔNG có bước quét mã độc tệp minh chứng và KHÔNG có `AuditLog` trên ảnh — xem `R-03`, `R-05`!)*
- **Trách nhiệm trên VOPC:**
  - `CouncilEvaluationForm`: `// viewEvaluationResults()`, `// enterAppealDetailsAndEvidence()`, `// responseError()`
  - `EvaluationAndAppealManager`: `// checkResultPublishedTime()`, `// verifyAppealWindow7WorkingDays()`, `// saveGradeAppeal()`
  - `ResearchPeriod`: `// getResultPublishDate()` | `ResearchTopic`: `// changeStatus()` | `GradeAppeal`: `// constructGradeAppeal()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.6.1`):**
  1. `1: // viewEvaluationResults()` → `2: // checkResultPublishedTime(periodName)` → `3: // getResultPublishDate()` → `5: // verifyAppealWindow7WorkingDays(publishedDate)`.
  2. `alt [Còn hạn 07 ngày làm việc]`: `8: // enterAppealDetailsAndEvidence()` → `9: // saveGradeAppeal(appealData)`.
     - `alt [Đầy đủ lý do & minh chứng]`: `10: // constructGradeAppeal(informations)` → `12: // changeStatus(UNDER_APPEAL)` (`ResearchTopic`) → `14: // constructNotification(councilAndDean, appealMsg)` → `17: thông báo thành công kèm mã theo dõi`.
     - `alt [Thiếu thông tin]`: `18: missingInfoError`.
  3. `alt [Quá hạn 07 ngày]`: `21: appealExpiredError`.

### UC 2.7 — Đề xuất đề tài nghiên cứu (`Hình 2.7.1` tr.21 & `Hình 2.7.2` tr.22)
- **Lớp tham gia:** `TopicManagementForm`, `TopicCatalogManager`, `ResearchPeriod`, `ResearchTopic`, `LecturerAccount`, `Notification`. *(Không có `AuditLog` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `TopicManagementForm`: `// getProposalForm()`, `// enterTopicProposalInfo()`, `// submitTopicProposal()`, `// responseError()`
  - `TopicCatalogManager`: `// checkProposalPeriodOpen()`, `// validateTopicProposal()`, `// saveResearchTopic(topic)`
  - `ResearchPeriod`: `// getProposalTimeline()` | `ResearchTopic`: `// constructNewTopic()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.7.1`):**
  1. `1: // getProposalForm()` → `2: // checkProposalPeriodOpen()` → `3: // getProposalTimeline()`.
  2. `alt [Đợt mở]`: `7: // enterTopicProposalInfo()`, `8: // submitTopicProposal()` → `9: // validateTopicProposal(informations)` → `alt [Hợp lệ & chỉ tiêu 01–05 SV]` `10: // constructNewTopic(informations)` → `12: // saveTopicOnDatabase(topic)` → `13: // constructNotification(councilMembers, proposalMsg)` → `16: "Chờ phê duyệt"`.
  3. `alt [Đợt đóng/hết hạn]`: `20: periodClosedError`.

### UC 2.8 — Phê duyệt sinh viên (`Hình 2.8.1` tr.23 & `Hình 2.8.2` tr.24)
- **Lớp tham gia:** `TopicManagementForm`, `RegistrationManager`, `ResearchTopic`, `TopicRegistration`, `StudentProfile`, `Notification` *(trên VOPC 2.8.2 khung `Notification` bị quên gõ tên lớp, chỉ hiện `<<entity>>`)*. *(Lưu ý: KHÔNG có `AuditLog`, không khóa SV trước — xem `R-05`, `R-07`!)*
- **Trách nhiệm trên VOPC:**
  - `TopicManagementForm`: `// viewPendingRegistrations()`, `// approveOrRejectStudent()`, `// responseError()`
  - `RegistrationManager`: `// getPendingRegistrationsByLecturer()`, `// approveStudentAtomicTransaction()`, `// autoCancelOtherPendingRequests()`, `// closeTopicAndRejectRemainingOnFullQuota()`, `// rejectStudentRegistration()`
  - `ResearchTopic`: `// getApprovedTopicsWithPendingRequests()`, `// checkAndReserveQuota()`, `// incrementApprovedStudents()`, `// changeStatus()`
  - `TopicRegistration`: `// updateStatus()` | `StudentProfile`: `// getProfileData()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.8.1`):**
  1. `1: // viewPendingRegistrations()` → `2: // getPendingRegistrationsByLecturer()` → `3: // getApprovedTopicsWithPendingRequests()` + `5: // getProfileData()`.
  2. `alt [Phê duyệt]`: `10: // approveStudentAtomicTransaction(registration)` → `11: // checkQuotaAndLockRow()` (`ResearchTopic`) → `13: // updateStatus(APPROVED, null)` (`TopicRegistration`) → `15: // autoCancelOtherPendingRequests(student)` → `16: // incrementApprovedStudents()` → `opt [== maxQuota]` `18: // closeTopicAndRejectRemainingOnFullQuota(topic)` + `19: // changeStatus(FULL_QUOTA)` → `20: // constructNotification(student, approvalMsg)` *(lỗi nhỏ: vẽ xuất phát từ `ResearchTopic` thay vì `RegistrationManager`)*.
  3. `alt [Từ chối — bắt buộc lý do]`: `24: // rejectStudentRegistration(registration, reason)` → `25: // updateStatus(REJECTED, reason)` → `27: // constructNotification(student, rejectionReasonMsg)`.

### UC 2.9 — Theo dõi báo cáo (`Hình 2.9.1` tr.25 & `Hình 2.9.2` tr.26)
- **Lớp tham gia:** `ReportSubmissionForm`, `ReportTrackingManager`, `ResearchTopic`, `ProgressReport`, `AuditLog`, `Notification`.
- **Trách nhiệm trên VOPC:**
  - `ReportSubmissionForm`: `// viewStudentReports()`, `// enterProcessScoreAndComment()`, `// sendReminderToStudent()`, `// responseError()`
  - `ReportTrackingManager`: `// queryAssignedGroupReports()`, `// validateAndSaveProcessScore()`, `// triggerOverdueReminder()`
  - `ProgressReport`: `// getReportsBySupervisor()`, `// recordLecturerEvaluation()` | `AuditLog`: `// constructImmutableLog()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.9.1`):**
  1. `1: // viewStudentReports()` → `2: // queryAssignedGroupReports()` → `3: // getReportsBySupervisor()`.
  2. `alt [Nhóm đã nộp]`: `7: // enterProcessScoreAndComment()` → `8: // validateAndSaveProcessScore(score, comment)` → `alt [Điểm hợp lệ]` `9: // recordLecturerEvaluation(score, comment)` → `11: // constructImmutableLog(scoreChangeDetails)` → `13: // constructNotification(studentGroup, processGradeMsg)`.
  3. `alt [Nhóm chưa nộp đúng hạn]`: `20: // sendReminderToStudent()` → `21: // triggerOverdueReminder()` → `22: // constructNotification(studentGroup, reminderMsg)`.

### UC 2.10 — Phê duyệt đề tài (`Hình 2.10.1` tr.27 & `Hình 2.10.2` tr.28)
- **Lớp tham gia:** `CouncilEvaluationForm`, `EvaluationAndAppealManager`, `ResearchTopic`, `AuditLog`, `Notification`.
- **Trách nhiệm trên VOPC:**
  - `CouncilEvaluationForm`: `// viewPendingApprovalTopics()`, `// approveOrRejectTopic()`, `// responseError()`
  - `EvaluationAndAppealManager`: `// getPendingTopics()`, `// updateTopicApprovalStatus()`
  - `ResearchTopic`: `// queryByStatus()`, `// changeStatus()`, `// lockCoreFields()` | `AuditLog`: `// constructImmutableLog()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.10.1`):**
  1. `1: // viewPendingApprovalTopics()` → `2: // getPendingTopics()` → `3: // queryByStatus(PENDING_APPROVAL)`.
  2. `alt [Phê duyệt]`: `8: // updateTopicApprovalStatus(APPROVED, null)` → `9: // changeStatus(APPROVED)` → `10: // lockCoreFields()` → `12: // constructImmutableLog(approveTopicEvent)` → `14: // constructNotification(lecturer, approvedMsg)`.
  3. `alt [Từ chối]`: `18: // updateTopicApprovalStatus(REJECTED, reason)` → `alt [Có lý do]` `19: // changeStatus(REJECTED, reason)` + `20: // constructImmutableLog(rejectTopicEvent)` + `21: // constructNotification(lecturer, rejectReasonMsg)`; `alt [Trống lý do]` `24: missingReasonError`.

### UC 2.11 — Đánh giá đề tài (`Hình 2.11.1` tr.29 & `Hình 2.11.2` tr.30)
- **Lớp tham gia:** `CouncilEvaluationForm`, `EvaluationAndAppealManager`, `CouncilAssignment`, `ResearchTopic`, `ProgressReport`, `EvaluationRecord`, `AuditLog`. *(Lưu ý: KHÔNG có `Notification` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `CouncilEvaluationForm`: `// viewAssignedDefenseTopics()`, `// enterDefenseScoreAndComment()`, `// responseError()`
  - `EvaluationAndAppealManager`: `// getAssignedTopicsForMember()`, `// saveIndependentMemberScore()`, `// checkAllMembersCompleted()`, `// calculateAndFinalizeAverageScore()`
  - `CouncilAssignment`: `// getAssignmentsByMember()` | `ProgressReport`: `// getFinalReportAndProducts()` | `EvaluationRecord`: `// constructEvaluation()` | `ResearchTopic`: `// changeStatus()` | `AuditLog`: `// constructImmutableLog()`
- **Luồng Sequence (`Hình 2.11.1`):**
  1. `1: // viewAssignedDefenseTopics()` → `2: // getAssignedTopicsForMember()` → `3: // getAssignmentsByMember()` + `5: // getFinalReportAndProducts()`.
  2. `9: // enterDefenseScoreAndComment()` → `10: // saveIndependentMemberScore(score, comment)`.
  3. `alt [Điểm hợp lệ & có nhận xét]`: `11: // constructEvaluation(score, comment)` → `13: // constructImmutableLog(defenseScoreEvent)` → `15: // checkAllMembersCompleted()` → `opt [Đủ 100% TV HĐ]` `16: // calculateAndFinalizeAverageScore()` + `17: // changeStatus(EVALUATED)`.
  4. `alt [Lỗi]`: `21: invalidEvaluationError`.

### UC 2.12 — Phúc khảo (`Hình 2.12.1` tr.31 & `Hình 2.12.2` tr.32)
- **Lớp tham gia:** `CouncilEvaluationForm`, `EvaluationAndAppealManager`, `GradeAppeal`, `EvaluationRecord`, `AuditLog`, `Notification`.
- **Trách nhiệm trên VOPC:**
  - `CouncilEvaluationForm`: `// viewAssignedAppeals()`, `// enterAppealResolution()`, `// responseError()`
  - `EvaluationAndAppealManager`: `// getAssignedAppeals()`, `// resolveAppealAndKeepHistory()`
  - `GradeAppeal`: `// getPendingAppealsByCouncil()`, `// recordAppealResult()` | `EvaluationRecord`: `// constructEvaluation()` | `AuditLog`: `// constructImmutableLog()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.12.1`):**
  1. `1: // viewAssignedAppeals()` → `2: // getAssignedAppeals()` → `3: // getPendingAppealsByCouncil()`.
  2. `7: // enterAppealResolution()` → `8: // resolveAppealAndKeepHistory(newScore, comment)`.
  3. `alt [Hợp lệ & đủ nhận xét]`: `9: // recordAppealResult(newScore, comment)` (`GradeAppeal`) → `11: // constructEvaluation(newScore, comment)` (**tạo bản ghi `EvaluationRecord` mới để giữ nguyên điểm cũ**) → `13: // constructImmutableLog(appealResolutionEvent)` → `15: // constructNotification(student, finalAppealResultMsg)`.
  4. `alt [Thiếu nhận xét/điểm lỗi]`: `19: validationError`.

### UC 2.13 — Lên lịch trình các đợt NCKH (`Hình 2.13.1` tr.33 & `Hình 2.13.2` tr.34)
- **Lớp tham gia:** `DeanManagementView`, `ScheduleAndCouncilManager`, `ResearchPeriod`, `Notification`. *(Không có `AuditLog` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `DeanManagementView`: `// getScheduleForm()`, `// enterPeriodTimeline()`, `// publishPeriodSchedule()`, `// responseError()`
  - `ScheduleAndCouncilManager`: `// validatePeriodMilestones()`, `// registerAutomatedPhaseGates()`
  - `ResearchPeriod`: `// constructNewPeriod()`, `// publishSchedule()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.13.1`):**
  1. `1: // getScheduleForm()`, `3: // enterPeriodTimeline()`, `4: // publishPeriodSchedule()` → `5: // validatePeriodMilestones(scheduleInfo)`.
  2. `6: // constructNewPeriod(scheduleInfo)` → `alt [Hợp lệ & đầy đủ]` `7: // publishSchedule()` → `9: // registerAutomatedPhaseGates(publishedPeriod)` + `10: // constructNotification(allFacultyUsers, scheduleMsg)` → `13: "Công bố lịch trình thành công"`.
  3. `alt [Lỗi thời gian]`: `14: invalidTimelineError`.

### UC 2.14 — Phân công hội đồng (`Hình 2.14.1` tr.35 & `Hình 2.14.2` tr.36)
- **Lớp tham gia:** `DeanManagementView`, `ScheduleAndCouncilManager`, `ResearchTopic`, `CouncilMemberAccount`, `CouncilAssignment`, `Notification`. *(Lưu ý: lời văn tr.34 có nhắc `GradeAppeal` khi phân công HĐ phúc khảo, nhưng ảnh Sequence & VOPC không vẽ `:GradeAppeal` và không có `AuditLog`.)*
- **Trách nhiệm trên VOPC:**
  - `DeanManagementView`: `// selectCouncilAssignmentType()`, `// assignCouncilMembers()`, `// responseError()`
  - `ScheduleAndCouncilManager`: `// getUnassignedItemsAndLecturers()`, `// verifySupervisorNotInDefenseCouncil()`, `// verifyAppealCouncilNotOverlapInitial()`, `// saveCouncilAssignment()`
  - `ResearchTopic`: `// queryUnassignedTopicsOrAppeals()` | `CouncilMemberAccount`: `// getAvailableCouncilMembers()` | `CouncilAssignment`: `// constructAssignment()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.14.1`):**
  1. `1: // selectCouncilAssignmentType()` → `2: // getUnassignedItemsAndLecturers(type)` → `3: // queryUnassignedTopicsOrAppeals(type)` + `5: // getAvailableCouncilMembers()`.
  2. `9: // assignCouncilMembers()` → `10: // verifySupervisorNotInCouncil(topic, memberList)` + `opt [HĐ phúc khảo] 11: // verifyAppealCouncilNotOverlapInitial(topic, memberList)`.
  3. `alt [Thỏa mãn ràng buộc]`: `12: // constructAssignment(informations)` → `14: // saveCouncilAssignment(assignment)` → `15: // constructNotification(assignedMembers, assignmentMsg)`.
  4. `alt [Vi phạm xung đột lợi ích]`: `19: conflictRuleError`.

### UC 2.15 — Quản lý ca đăng ký (`Hình 2.15.1` tr.37 & `Hình 2.15.2` tr.38)
- **Lớp tham gia:** `AdminManagementView`, `AdminAndShiftManager`, `ResearchPeriod`, `RegistrationShift`, `Notification`, `FacultySystemBoundary`. *(Không có `AuditLog` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `AdminManagementView`: `// createOrCancelRegistrationShift()`, `// enterShiftInfoAndMinQuota()`, `// confirmCancelShift()`, `// responseError()`
  - `AdminAndShiftManager`: `// getPublishedPeriodsWithoutShift()`, `// createRegistrationShift()`, `// cancelRegistrationShift()`
  - `ResearchPeriod`: `// getPublishedSchedules()` | `RegistrationShift`: `// constructShift()`, `// cancelShift()` | `Notification`: `// constructNotification()` | `FacultySystemBoundary`: `// exportApprovedTopicsAndGroups()`
- **Luồng Sequence (`Hình 2.15.1`):**
  1. `1: // createOrCancelRegistrationShift()` → `2: // getPublishedPeriodsWithoutShift()` → `3: // getPublishedSchedules()`.
  2. `alt [Tạo ca mới]`: `6: // enterShiftInfoAndMinQuota()` → `7: // createRegistrationShift(shiftInfo)` → `8: // constructShift(shiftInfo)` → `10: // constructNotification(facultyUsers, newShiftMsg)`.
  3. `alt [Hủy ca đăng ký]`: `14: // confirmCancelShift()` → `15: // cancelRegistrationShift(reason)` → `16: // cancelShift()` → `17: // constructNotification(facultyUsers, cancelShiftMsg)`.
  4. `opt [Khi ca đăng ký đóng lại — đồng bộ Khoa trong ≤ 05 phút]`: `20: // exportApprovedTopicsAndGroups(syncPayload)` (`AdminAndShiftManager -> FacultySystemBoundary`) → `21: syncStatus` *(xem xung đột `R-12`: sang Design chuyển cho `ScheduledJobHandler`)*.

### UC 2.16 — Đặt lịch hẹn (`Hình 2.16.1` tr.39 & `Hình 2.16.2` tr.40)
- **Lớp tham gia:** `AppointmentForm`, `AppointmentCoordinator`, `StudentAccount`, `LecturerAccount`, `Appointment`, `Notification`.
- **Trách nhiệm trên VOPC:**
  - `AppointmentForm`: `// viewLecturerGeneralSchedule()`, `// enterAppointmentInfo()`, `// submitAppointmentRequest()`, `// responseError()`
  - `AppointmentCoordinator`: `// getLecturerSchedule()`, `// validateAppointmentRequest()`, `// saveAppointmentOnDatabase()`
  - `LecturerAccount`: `// getGeneralScheduleNote()` | `Appointment`: `// constructNewAppointment()`
- **Luồng Sequence (`Hình 2.16.1`):**
  1. `1: // viewLecturerGeneralSchedule()` → `2: // getLecturerSchedule()` → `3: // getGeneralScheduleNote()` (`LecturerAccount`).
  2. `7: // enterAppointmentInfo()`, `8: // submitAppointmentRequest()` → `9: // validateAppointmentRequest(informations)`.
  3. `alt [Đủ ngày, giờ, hình thức, nội dung]`: `10: // constructNewAppointment(informations)` → `12: // saveAppointmentOnDatabase(appointment)` → `13: // constructNotification(lecturer, appointmentRequestMsg)` → `16: "Chờ phản hồi"`.
  4. `alt [Thiếu thông tin]`: `17: missingFieldsError`.

### UC 2.17 — Quản lý đề tài hướng dẫn (`Hình 2.17.1` tr.41 & `Hình 2.17.2` tr.42)
- **Lớp tham gia:** `TopicManagementForm`, `TopicCatalogManager`, `LecturerAccount`, `ResearchTopic`, `AuditLog`. *(Lưu ý: KHÔNG có `Notification` trên ảnh!)*
- **Trách nhiệm trên VOPC:**
  - `TopicManagementForm`: `// viewAssignedTopics()`, `// updateTopicDetails()`, `// uploadGuidanceDocument()`, `// responseError()`
  - `TopicCatalogManager`: `// queryTopicsBySupervisor()`, `// validateGuidanceDoc()`, `// verifyBlockedExtensions()`, `// scanFileForMalware()`, `// checkCoreFieldsLocked()`, `// saveResearchTopic(topic)`
  - `ResearchTopic`: `// getTopicsByLecturer()`, `// updateTopicDetails()` | `AuditLog`: `// constructImmutableLog()`
- **Luồng Sequence (`Hình 2.17.1`):**
  1. `1: // viewAssignedTopics()` → `2: // queryTopicsBySupervisor()` → `3: // getTopicsByLecturer()`.
  2. `alt [Có đề tài phụ trách]`: `7: // updateTopicDetails()`, `opt [Tải tài liệu HD] 8: // uploadGuidanceDocument()` → `9: // validateGuidanceDoc(file)` → `10: // verifyBlockedExtensions(fileName)` + `11: // scanFileForMalware(fileStream)`.
     - `12: // checkCoreFieldsLocked(topicStatus)` → `alt [Hợp lệ & tuân thủ khóa cốt lõi & tệp an toàn]` `13: // updateTopicDetails(informations)` → `15: // saveTopicOnDatabase(topic)` → `16: // constructImmutableLog(updateTopicEvent)`.
     - `alt [Cố sửa trường cốt lõi hoặc tệp vi phạm]`: `20: validationOrLockError`.
  3. `alt [Chưa phụ trách đề tài nào]`: `24: "Hiện tại bạn chưa phụ trách nhóm sinh viên nào"`.

### UC 2.18 — Quản lý lịch hẹn (`Hình 2.18.1` tr.43 & `Hình 2.18.2` tr.44)
- **Lớp tham gia:** `AppointmentForm`, `AppointmentCoordinator`, `Appointment`, `Notification`.
- **Trách nhiệm trên VOPC:**
  - `AppointmentForm`: `// viewPendingAppointments()`, `// confirmAppointment()`, `// rejectAppointmentWithReason()`, `// responseError()`
  - `AppointmentCoordinator`: `// getPendingAppointments()`, `// confirmOrRejectAppointment()`, `// registerReminderJob30Min()`
  - `Appointment`: `// queryByLecturerAndStatus()`, `// updateAppointmentStatus()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.18.1`):**
  1. `1: // viewPendingAppointments()` → `2: // getPendingAppointments()` → `3: // queryByLecturerAndStatus(PENDING)`.
  2. `alt [Xác nhận chấp nhận]`: `8: // confirmOrRejectAppointment(CONFIRMED, null)` → `9: // updateAppointmentStatus(CONFIRMED, null)` → `11: // registerReminderJob30Min(confirmedAppointment)` → `12: // constructNotification(student, confirmedMsg)`.
  3. `alt [Từ chối — bắt buộc lý do]`: `17: // confirmOrRejectAppointment(REJECTED, reason)` → `alt [Có lý do]` `18: // updateAppointmentStatus(REJECTED, reason)` + `19: // constructNotification(student, rejectedReasonMsg)`; `alt [Trống lý do]` `22: missingReasonError`.

### UC 2.19 — Quản lý người dùng (`Hình 2.19.1` tr.45 & `Hình 2.19.2` tr.46)
- **Lớp tham gia:** `AdminManagementView`, `AdminAndShiftManager`, `Account`, `AuditLog`, `Notification`. *(Lưu ý: KHÔNG vẽ bước thu hồi Token khi khóa TK trên ảnh — xem `R-12`!)*
- **Trách nhiệm trên VOPC:**
  - `AdminManagementView`: `// viewUserAccounts()`, `// updateAccountPermissions()`, `// lockOrUnlockAccount()`, `// responseError()`
  - `AdminAndShiftManager`: `// queryAllUserAccounts()`, `// updateAccountRoleAndPermissions()`, `// lockOrUnlockUserAccount()`
  - `Account`: `// getAccountList()`, `// updateRole()`, `// updateAccountStatus()` | `AuditLog`: `// constructImmutableLog()` | `Notification`: `// constructNotification()`
- **Luồng Sequence (`Hình 2.19.1`):**
  1. `1: // viewUserAccounts()` → `2: // queryAllUserAccounts(filter)` → `3: // getAccountList(filter)`.
  2. `alt [Chỉnh sửa quyền RBAC]`: `8: // updateAccountRoleAndPermissions(roles)` → `9: // updateRole(roles)` → `11: // constructImmutableLog(roleChangeDetails)` → `13: // constructNotification(user, permissionUpdatedMsg)`.
  3. `alt [Khóa / Mở khóa tài khoản]`: `18: // lockOrUnlockUserAccount(reason)` → `alt [Xác nhận & đủ lý do]` `19: // updateAccountStatus(LOCKED_OR_ACTIVE, reason)` *(bảo toàn dữ liệu lịch sử)* → `21: // constructImmutableLog(lockUnlockEventDetails)` + `22: // constructNotification(user, accountStatusMsg)`; `alt [Thiếu lý do/hủy]` `25: actionCancelledOrInvalid`.
