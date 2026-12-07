# Báo cáo kỹ thuật kiến trúc và hiện thực hệ thống quản lý sinh viên NCKH

**Nhóm 1 · UET – ĐHQGHN · Đối chiếu Assignment 03 với `nckh-demo`**

Hệ thống sử dụng bốn tầng logic **Presentation → Application → Business Services → Middleware**. Trình duyệt thực thi giao diện, một ứng dụng Spring Boot tiếp nhận yêu cầu và thực thi nghiệp vụ, còn MySQL lưu dữ liệu bền vững. Báo cáo truy vết từ các Form/View, lớp điều phối và hệ thống con trong Assignment 03 đến mã nguồn, API và lược đồ dữ liệu của demo. Số hiệu **UC 2.1–2.19** theo mục 2 của tài liệu Thiết kế ca sử dụng Assignment 03. Hiện trạng được đối chiếu trên mã nguồn tại commit `ae64caa` và bản tách Form/View trong workspace. [Kiến trúc phân tán, mục 2.2](../../Reports/assignment%2003/Thiết%20kế%20kiến%20trúc/Tài%20liệu%20mô%20tả%20kiến%20trúc%20phân%20tán.docx) · [Thiết kế 19 ca sử dụng](../../Reports/assignment%2003/Thiết%20kế%20chi%20tiết/Thiết%20kế%20ca%20sử%20dụng%20%28Bản%20mẫu%20hoàn%20chỉnh%2019%20UC%20-%20192%20sơ%20đồ%29.docx)

## 1. Kiến trúc phân tầng

### 1.1. Bốn tầng logic và ba cấp triển khai

```mermaid
flowchart TB
    subgraph Client[Trình duyệt]
        P[Presentation — HTML CSS JavaScript]
    end
    subgraph Server[Ứng dụng Spring Boot]
        A[Application — Web API DTO Manager Coordinator]
        B[Business Services — Domain Persistence Subsystems]
        M[Middleware — Web Security JDBC JPA Scheduler I/O]
        A --> B
        A -->|Web Security Transaction| M
        B --> M
    end
    subgraph Data[Máy chủ dữ liệu]
        D[(MySQL InnoDB)]
    end
    P -->|Fetch JSON multipart SSE| A
    M -->|JDBC| D
    M -->|Tích hợp| E[WireMock Mailpit ClamAV và volume tệp]
```

Mũi tên giữa các tầng thể hiện chiều sử dụng. Trình duyệt gửi yêu cầu qua `/api/v1`, nhận DTO JSON, tải tệp qua HTTP và mở kết nối SSE để nhận sự kiện. Web API chuyển thao tác tới Manager/Coordinator. Lớp điều phối kiểm tra quyền trên đối tượng, áp dụng quy tắc nghiệp vụ và mở giao dịch cho các thao tác ghi. Persistence thực hiện truy vấn và các hệ thống con cung cấp dịch vụ dùng chung qua interface. Assignment 03 cho phép Application phụ thuộc trực tiếp vào Middleware để dùng Spring Web, Spring Security và quản lý giao dịch. [Xác định phần tử thiết kế, mục 4–6](../../Reports/assignment%2003/Thiết%20kế%20kiến%20trúc/Tài%20liệu%20về%20xác%20định%20các%20phần%20tử%20thiết%20kế.docx) · [Kiến trúc phân tán, bảng 2.7–2.11](../../Reports/assignment%2003/Thiết%20kế%20kiến%20trúc/Tài%20liệu%20mô%20tả%20kiến%20trúc%20phân%20tán.docx)

Docker Compose chạy chung Application, Domain, Persistence, sáu subsystem và mã tích hợp Middleware trong `backend`. MySQL và ClamAV chạy trong container riêng. Một WireMock phục vụ hai hợp đồng API Nhà trường và Khoa, còn Mailpit nhận email của demo. Dữ liệu MySQL và tệp đính kèm nằm trên hai volume riêng. Compose mặc định phục vụ HTTP trên máy cục bộ và cấu hình bổ sung bật TLS 1.3 cùng cookie `Secure`. Mô hình thực thi của Assignment 03 phân biệt luồng HTTP, luồng lập lịch và luồng worker. Demo chạy các vòng polling bằng Spring `@Scheduled` với pool lập lịch cấu hình 4 luồng. [Kiến trúc thực thi, mục 3](../../Reports/assignment%2003/Thiết%20kế%20kiến%20trúc/Tài%20liệu%20mô%20tả%20kiến%20trúc%20thực%20thi.docx) · [Docker Compose](../nckh-demo/docker-compose.yml) · [Cấu hình Spring](../nckh-demo/src/main/resources/application.yml) · [Cấu hình TLS](../nckh-demo/compose.tls.yml)

### 1.2. Ánh xạ package và lớp

Tên package Java dưới đây tính từ `vn.edu.vnu.uet.nckh`. Những tên như `User Activities`, `Domain::Evaluation` và `ExternalSystemInterfaces` là gói trong mô hình Assignment 03. Bảng chỉ ra vị trí tương ứng trong cấu trúc mã demo. [Mã Java](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh) · [Tài nguyên giao diện](../nckh-demo/src/main/resources/static)

| Tầng | Gói trong Assignment 03 | Package hoặc tệp hiện thực | Trách nhiệm |
| --- | --- | --- | --- |
| Presentation | 21 Form/View | `static/index.html`, `static/css/app.css`, `static/js/forms/`, `views/`, `components/`, `app.js`, `research.js`, `oversight.js`, `ui.js`, `api.js`, `i18n.js`, `messages-en.js` | Hai mươi Form và `PeriodReportStatisticalView` có mô-đun JavaScript trùng tên mô hình. `research.js` và `oversight.js` ánh xạ route sang mô-đun. `app.js` điều hướng, quản lý phiên và SSE. `api.js` đóng gói Fetch, multipart, CSRF và `Idempotency-Key`. |
| Application | Web API | `api.controller`, `api.dto`, `api.advice` | 15 lớp `*ApiController` theo nghiệp vụ. `HttpFiles` chuyển dữ liệu upload/download ở biên HTTP. DTO và các record đầu vào định nghĩa dữ liệu trao đổi. `ApiExceptionHandler` chuẩn hóa lỗi HTTP, kể cả xung đột cập nhật lạc quan. |
| Application | User Activities | `service.AuthenticationManager`, `service.TopicCatalogManager` | Đăng nhập, đăng xuất, tra cứu và nghiệp vụ danh mục đề tài. |
| Application | Student Activities | `service.StudentProfileManager` | Đọc, cập nhật và đồng bộ hồ sơ sinh viên. |
| Application | Student & Lecturer Activities | `service.TopicRegistrationManager`, `service.ReportTrackingManager`, `service.AppointmentCoordinator` | Đăng ký, duyệt sinh viên, nộp và theo dõi báo cáo, đặt và xử lý lịch hẹn. |
| Application | Council Activities | `service.CouncilEvaluationManager`, `service.GradeAppealManager`, `service.WorkingDayCalendar` | Thẩm định, nghiệm thu, phúc khảo và tính hạn 7 ngày làm việc. |
| Application | Dean Activities | `service.ScheduleAndCouncilManager` | Công bố lịch đợt, phân công hội đồng và tổng hợp đợt. |
| Application | Admin Activities | `service.UserAccountManager`, `service.RegistrationShiftManager` | Quản lý tài khoản, RBAC, ca đăng ký và thao tác hỗ trợ đồng bộ Khoa. |
| Application | Điều phối bổ sung của demo | `service.ResearchWorkspaceManager`, `service.NotificationManager`, `service.SystemConfigManager`, `service.SystemErrorReportManager` | Không gian đề tài, thông báo, cấu hình động và báo cáo lỗi. Tổng cộng có 15 Manager/Coordinator và lớp hỗ trợ `WorkingDayCalendar`. |
| Business Services | Domain | `domain.model`, `domain.enums` | Các lớp và kiểu trạng thái miền. Sáu nhóm logic User, ResearchTopic, Evaluation, Interaction, Admin và Attachment dùng chung `domain.model`. |
| Business Services | Persistence | `persistence`, `persistence.repo` | `UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`. `SqlStore` cung cấp thao tác JDBC/JSON dùng chung. `EvaluationRecordRepository` lưu phiếu điểm JPA. |
| Business Services | ExternalSystemInterfaces | `subsystem.interfaces` | Sáu `I*System` và bốn kiểu hợp đồng cấp package `FileData`, `AttachmentType`, `AuditEvent`, `AuditLogFilter`. Một số interface khai báo thêm record hoặc enum lồng nhau. |
| Business Services | Sáu subsystem | `subsystem.university`, `.faculty`, `.notification`, `.filesecurity`, `.scheduler`, `.audit` | Lớp thực thi interface, adapter, worker và luồng phục hồi. Tên lớp và bảng liên quan có ở mục 3. |
| Middleware | Security Framework | `security.SecurityConfig`, `OpaqueSessionAuthFilter`, `SessionTokenStore`, `PrincipalAccount`, `LoginAttemptTracker`, `SecurityIntrusionRecorder` | Cấu hình Spring Security, BCrypt, CSRF, nạp tài khoản theo cookie phiên, quản lý phiên và chuyển sự kiện truy cập bị từ chối tới audit. `SessionTokenStore` dùng `UserDB` để lưu, tra cứu và thu hồi phiên. |
| Middleware | Web Transport & JSON, ORM & RDBMS Driver, Scheduler & Async Execution Engine, HTTP & Mail Client, File Storage & Malware Scanner Engine | Spring MVC/Jackson, JDBC/Hibernate/Connector/J/Flyway, Spring Scheduling, HTTP client/JavaMailSender, Java NIO và giao thức clamd | Hạ tầng dùng chung. `NckhApplication`, `config.ClockConfig`, `application.yml` và `pom.xml` khởi tạo ứng dụng, nguồn thời gian và các phụ thuộc. Adapter nghiệp vụ sử dụng các công nghệ này vẫn thuộc subsystem tương ứng. |

Lớp `DBManager` của mô hình thiết kế tương ứng về trách nhiệm với `SqlStore` kết hợp `DataSource` và quản lý giao dịch của Spring. Một số liên kết trong mã cần thể hiện khi vẽ sơ đồ package của demo. `TopicCatalogManager` và `ResearchWorkspaceManager` đọc danh sách metadata hướng dẫn trực tiếp qua `AttachmentDB`, còn thao tác ghi và tải nội dung đi qua `IFileSecurityAndStorageSystem`. `SecurityConfig`, `SessionTokenStore` và `SecurityIntrusionRecorder` liên kết ngược tới Persistence hoặc giao diện audit để lấy trạng thái tài khoản và ghi sự kiện. `Rules` trong Domain dùng `HttpStatus` và `ResponseStatusException` của Spring khi kiểm tra dữ liệu. [Persistence](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence) · [Application](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service) · [Bảo mật](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security) · [Quy tắc miền](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/domain/model/Rules.java)

## 2. Hiện thực 19 ca sử dụng

Các đường dẫn API trong bảng dùng tiền tố `/api/v1`. Tên mô-đun Form/View bám theo Assignment 03. Các Form đăng ký, đề xuất và nộp báo cáo được gắn vào các màn hình chi tiết đề tài, đề tài hướng dẫn và workspace. Hai phần bổ sung có mô-đun tương ứng. [PeriodReportStatisticalView](../nckh-demo/src/main/resources/static/js/views/PeriodReportStatisticalView.js) · [SystemConfigAndErrorForm](../nckh-demo/src/main/resources/static/js/forms/SystemConfigAndErrorForm.js) · [Thiết kế 19 ca sử dụng, mục 2–3](../../Reports/assignment%2003/Thiết%20kế%20chi%20tiết/Thiết%20kế%20ca%20sử%20dụng%20%28Bản%20mẫu%20hoàn%20ch%E1%BB%89nh%2019%20UC%20-%20192%20s%C6%A1%20%C4%91%E1%BB%93%29.docx) · [Controller](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller) · [Mã giao diện](../nckh-demo/src/main/resources/static/js)

### 2.1. Người dùng và sinh viên

| Ca sử dụng và tác nhân | Form/View trong mã nguồn | API → xử lý chính | Giao dịch, dữ liệu và kết quả |
| --- | --- | --- | --- |
| **UC 2.1 Đăng nhập** · Người dùng | [SignInForm](../nckh-demo/src/main/resources/static/js/forms/SignInForm.js) | `POST /auth/login` → `AuthApiController` → `AuthenticationManager.login()` | Spring Security đối chiếu BCrypt với tài khoản nội bộ qua `UserDB`. Khi thành công, `SessionTokenStore` tạo phiên mờ, lưu mã băm token trong `user_sessions`, trả cookie `HttpOnly` và vai trò cho giao diện. Lần đăng nhập sai cập nhật trạng thái khóa tạm theo `system_configs`, ghi audit và có thể phát cảnh báo cho quản trị viên. |
| **UC 2.2 Tra cứu đề tài** · Người dùng, khách | [TopicSearchForm](../nckh-demo/src/main/resources/static/js/forms/TopicSearchForm.js) | `GET /topics`, `GET /topics/{id}` → `TopicCatalogApiController` → `TopicCatalogManager.search()`, `detail()` | `ResearchTopicDB` lọc các đề tài có thể hiển thị theo từ khóa, lĩnh vực, đợt, trạng thái và phân trang. Trường điểm chỉ được đưa vào DTO chi tiết theo vai trò và quyền trên đề tài. Sinh viên phải là thành viên nhóm và đã tới mốc công bố. |
| **UC 2.3 Quản lý hồ sơ cá nhân** · Sinh viên | [StudentProfileForm](../nckh-demo/src/main/resources/static/js/forms/StudentProfileForm.js) | `GET/PUT /profile`, `POST /profile/sync`, `GET /profile/cv/{file}` → `StudentProfileApiController` → `StudentProfileManager.get()`, `update()`, `sync()`, `cv()` | Sinh viên sửa thông tin liên hệ, kỹ năng, kinh nghiệm và tải CV qua dịch vụ quét tệp. Nhánh đồng bộ đọc dữ liệu học vụ từ `IUniversityDBSystem` trước khi mở giao dịch cập nhật lớp, khóa, GPA/CPA qua `UserDB`. |
| **UC 2.4 Đăng ký đề tài** · Sinh viên | [TopicRegistrationForm](../nckh-demo/src/main/resources/static/js/forms/TopicRegistrationForm.js) | `POST /registrations/topics/{topic}`, `GET /registrations` → `TopicRegistrationApiController` → `TopicRegistrationManager.register()`, `mine()` | Manager kiểm tra ca đang mở, đề tài còn chỗ, sinh viên chưa thuộc nhóm trong đợt và chưa có đơn đang hiệu lực cho đề tài. Một giao dịch tạo nguyện vọng `PENDING` kèm bản chụp hồ sơ và biên nhận theo `Idempotency-Key`, rồi ghi audit và lên thông báo cho giảng viên. |
| **UC 2.5 Nộp báo cáo** · Sinh viên | [ReportSubmissionForm](../nckh-demo/src/main/resources/static/js/forms/ReportSubmissionForm.js) | `POST /reports/topics/{topic}` → `ProgressReportApiController` → `ReportTrackingManager.submit()` | Thành viên nhóm nộp multipart khi đề tài còn nhận báo cáo. Demo nhận `PERIODIC` hoặc `FINAL` với `phaseNumber=1`. Tệp được quét, báo cáo gắn `ON_TIME` hoặc `LATE` theo hạn và có `version_no` để lưu lịch sử nộp lại. Khi client gửi `Idempotency-Key`, yêu cầu lặp trả lại ID đã lưu. |
| **UC 2.6 Khiếu nại điểm** · Sinh viên | [GradeAppealSubmissionForm](../nckh-demo/src/main/resources/static/js/forms/GradeAppealSubmissionForm.js) | `GET /appeals/topics/{topic}/window`, `POST /appeals/topics/{topic}` → `GradeAppealApiController` → `GradeAppealManager.window()`, `submit()` | `WorkingDayCalendar` tính hạn 7 ngày làm việc sau công bố, loại cuối tuần và ngày nghỉ cấu hình. Thành viên nhóm nộp minh chứng đã quét khi đề tài có điểm, còn hạn và chưa có đơn mở. Giao dịch lưu đơn `PENDING` kèm điểm gốc, chuyển đề tài sang `UNDER_APPEAL` và thông báo Trưởng khoa. |

### 2.2. Giảng viên và hội đồng

| Ca sử dụng và tác nhân | Form/View trong mã nguồn | API → xử lý chính | Giao dịch, dữ liệu và kết quả |
| --- | --- | --- | --- |
| **UC 2.7 Đề xuất đề tài nghiên cứu** · Giảng viên | [TopicProposalForm](../nckh-demo/src/main/resources/static/js/forms/TopicProposalForm.js) | `POST /topics` → `TopicCatalogApiController` → `TopicCatalogManager.propose()` | Kiểm tra mốc nhận đề xuất trong đợt và chỉ tiêu 1–5 sinh viên. Tạo đề tài `PENDING_APPROVAL`, quét và lưu tài liệu hướng dẫn nếu có, ghi audit và thông báo các tài khoản hội đồng. |
| **UC 2.8 Phê duyệt sinh viên** · Giảng viên | [ApplicantApprovalForm](../nckh-demo/src/main/resources/static/js/forms/ApplicantApprovalForm.js) | `GET /registrations/applicants`, `GET /registrations/{id}/files/{file}`, `POST /registrations/{id}/{action}` → `TopicRegistrationApiController` → `TopicRegistrationManager.applicants()`, `applicantCv()`, `decide()` | Khi xử lý `approve`, `reject` hoặc `unassign`, Manager kiểm tra đúng giảng viên phụ trách và khóa dữ liệu liên quan trong giao dịch. Duyệt tạo thành viên nhóm, tăng số đã duyệt và hủy các đơn chờ khác của sinh viên trong đợt. Đủ chỉ tiêu thì chuyển `FULL_QUOTA` và từ chối đơn còn chờ của đề tài. Hủy phân công kiểm tra đề tài chưa có báo cáo. |
| **UC 2.9 Theo dõi báo cáo** · Giảng viên | [ReportTrackingForm](../nckh-demo/src/main/resources/static/js/forms/ReportTrackingForm.js) | `GET /reports/tracking`, `PUT /reports/{id}/evaluation`, `POST /reports/topics/{topic}/remind` → `ProgressReportApiController` → `ReportTrackingManager.list()`, `scoreReport()`, `remind()` | Giảng viên đọc báo cáo của đề tài mình hướng dẫn, nhập điểm quá trình và nhận xét, rồi cập nhật `EVALUATED`. Nhắc nộp chỉ áp dụng khi đã quá hạn, nhóm chưa nộp báo cáo định kỳ và đã qua khoảng chờ giữa hai lần nhắc theo cấu hình. |
| **UC 2.10 Phê duyệt đề tài** · Thành viên hội đồng, API cũng cho Trưởng khoa | [TopicApprovalForm](../nckh-demo/src/main/resources/static/js/forms/TopicApprovalForm.js) | `GET /evaluations/pending`, `POST /evaluations/topics/{topic}/{action}` → `EvaluationApiController` → `CouncilEvaluationManager.pending()`, `decide()` | `ResearchTopicDB` khóa đề tài. Manager kiểm tra hạn duyệt, trạng thái `PENDING_APPROVAL` và người duyệt khác giảng viên hướng dẫn. `approve` đặt `APPROVED` và `is_core_locked`, `reject` lưu lý do. Kết quả được ghi audit và gửi cho giảng viên. |
| **UC 2.11 Đánh giá đề tài** · Hội đồng nghiệm thu | [DefenseEvaluationForm](../nckh-demo/src/main/resources/static/js/forms/DefenseEvaluationForm.js) | `GET /evaluations/assigned`, `GET /evaluations/topics/{topic}/reports`, `PUT /evaluations/topics/{topic}` → `EvaluationApiController` → `CouncilEvaluationManager.assigned()`, `defenseReports()`, `evaluate()` | Kiểm tra phân công, thời gian chấm và phiên bản phiếu client gửi. `EvaluationDB` lưu `EvaluationRecord` vòng `INITIAL_DEFENSE` bằng JPA `@Version`. Dưới khóa hàng đề tài, hệ thống chỉ ghi điểm nghiệm thu trung bình và chuyển `EVALUATED` khi đủ phiếu hợp lệ của hội đồng. |
| **UC 2.12 Phúc khảo** · Hội đồng phúc khảo | [AppealResolutionForm](../nckh-demo/src/main/resources/static/js/forms/AppealResolutionForm.js) | `GET /appeals/assigned`, `GET /appeals/{id}/files/{file}`, `POST /appeals/{id}/resolve` → `GradeAppealApiController` → `GradeAppealManager.assigned()`, `evidence()`, `resolve()` | Kiểm tra đúng thành viên được phân công cho đơn. Mỗi phiếu mới thuộc vòng `APPEAL`. Khi đủ phiếu, Manager ghi kết quả của đơn và cập nhật điểm hiện hành của đề tài. Phiếu `INITIAL_DEFENSE` và `grade_appeals.old_score` lưu căn cứ đối chiếu. |

### 2.3. Điều phối, lịch hẹn và quản trị

| Ca sử dụng và tác nhân | Form/View trong mã nguồn | API → xử lý chính | Giao dịch, dữ liệu và kết quả |
| --- | --- | --- | --- |
| **UC 2.13 Lên lịch trình các đợt NCKH** · Trưởng khoa | [PeriodScheduleForm](../nckh-demo/src/main/resources/static/js/forms/PeriodScheduleForm.js) | `POST /periods`, `GET /periods/current` → `ScheduleAndCouncilApiController` → `ScheduleAndCouncilManager.publish()`, `currentPeriod()`, `shiftSchedule()` | Kiểm tra 8 mốc tăng dần, lưu đợt và đặt `current_research_period`. Tạo bốn job `PERIOD_REFRESH` tại mốc bắt đầu đề xuất, mở đăng ký, hết đăng ký, công bố kết quả và một job `REPORT_DEADLINE` xử lý hạn báo cáo. Các mốc khác được kiểm tra trực tiếp ở các nghiệp vụ liên quan. |
| **UC 2.14 Phân công hội đồng** · Trưởng khoa | [CouncilAssignmentForm](../nckh-demo/src/main/resources/static/js/forms/CouncilAssignmentForm.js) | `GET /councils/candidates`, `POST /councils/assignments` → `ScheduleAndCouncilApiController` → `ScheduleAndCouncilManager.candidates()`, `assign()` | Kiểm tra giai đoạn, thành viên hợp lệ và xung đột lợi ích. Phúc khảo loại những người đã chấm nghiệm thu của đề tài. Ghi từng `CouncilAssignment` theo phạm vi đề tài hoặc đơn. Chuyển đề tài sang `UNDER_EVALUATION` hoặc đơn sang `UNDER_REVIEW` rồi gửi thông báo phân công. |
| **UC 2.15 Quản lý ca đăng ký** · Quản trị viên | [RegistrationShiftManagementForm](../nckh-demo/src/main/resources/static/js/forms/RegistrationShiftManagementForm.js) | `GET/POST /admin/shifts`, `POST /admin/shifts/{id}/topics`, `POST /admin/shifts/{id}/cancel`, `POST /admin/shifts/{id}/close`, `GET /admin/faculty-sync`, `POST /admin/faculty-sync/{id}/retry` → `AdminShiftApiController` → `RegistrationShiftManager` | Tạo ca `UPCOMING`, gắn đề tài/chỉ tiêu và lập job mở/đóng. Khi đóng thủ công hoặc tự động, giao dịch chốt nhóm đủ số lượng, xử lý đơn chờ và ghi `FacultySyncTask` với payload đã chốt. Worker gửi sang Khoa sau commit. Hủy ca làm mất hiệu lực job cũ qua trạng thái và `schedule_version`. |
| **UC 2.16 Đặt lịch hẹn** · Sinh viên | [AppointmentBookingForm](../nckh-demo/src/main/resources/static/js/forms/AppointmentBookingForm.js) | `GET /appointments/schedule-note/{lecturer}`, `POST /appointments` → `AppointmentApiController` → `AppointmentCoordinator.scheduleNote()`, `book()` | Sinh viên xem ghi chú lịch của giảng viên hướng dẫn, chọn thời gian tương lai và hình thức gặp. Manager kiểm tra thành viên nhóm và trùng lịch đã xác nhận, ghi `appointments` ở `PENDING` rồi thông báo giảng viên. |
| **UC 2.17 Quản lý đề tài hướng dẫn** · Giảng viên | [TopicSupervisionForm](../nckh-demo/src/main/resources/static/js/forms/TopicSupervisionForm.js) | `GET /topics/supervision`, `PUT /topics/{id}`, `GET /workspaces/{id}`, `POST /workspaces/{id}/files`, `POST /workspaces/{id}/announcements` → `TopicCatalogApiController`, `ResearchWorkspaceApiController` → `TopicCatalogManager`, `ResearchWorkspaceManager` | Giảng viên quản lý đề tài mình hướng dẫn. Sau khi khóa trường cốt lõi theo `NS-05`, nhóm dữ liệu được sửa gồm tiêu chí tuyển chọn, sản phẩm dự kiến và tài liệu. Workspace kiểm tra quyền theo thành viên/giảng viên của đề tài và chuyển thông báo nhóm qua `INotificationSystem`. |
| **UC 2.18 Quản lý lịch hẹn** · Giảng viên, sinh viên có thể hủy lịch của mình | [AppointmentManagementForm](../nckh-demo/src/main/resources/static/js/forms/AppointmentManagementForm.js) | `GET /appointments/supervision`, `PUT /appointments/schedule-note`, `POST /appointments/{id}/{action}` → `AppointmentApiController` → `AppointmentCoordinator.list()`, `updateNote()`, `decide()` | `confirm` kiểm tra trùng lịch lần nữa và lên job nhắc trước 30 phút. `reject` xử lý yêu cầu đang chờ, `cancel` hủy lịch đã xác nhận. Phiên bản lịch và trạng thái bảo vệ khỏi job cũ, còn thông báo được gửi cho phía còn lại. |
| **UC 2.19 Quản lý người dùng** · Quản trị viên | [UserAccountManagementForm](../nckh-demo/src/main/resources/static/js/forms/UserAccountManagementForm.js) | `GET /admin/accounts`, `PUT /admin/accounts/{id}/roles`, `POST /admin/accounts/{id}/{action}`, `GET /admin/audit` → `UserAccountApiController` → `UserAccountManager.list()`, `roles()`, `lock()`, `audit()` | Tra cứu, gán đa vai trò, khóa/mở khóa tài khoản và lọc audit. Manager bảo vệ quản trị viên đang hoạt động cuối cùng. Đổi vai trò hoặc khóa tài khoản thu hồi phiên trong giao dịch và đóng SSE của tài khoản sau commit. Kết quả truy vấn audit đã che điểm ở phía server. |

### 2.4. Luồng tiêu biểu có cập nhật đồng thời

UC 2.8 dùng khóa hàng để hai giảng viên xử lý nguyện vọng của cùng sinh viên theo thứ tự. Manager khóa tài khoản sinh viên, ca, đề tài và nguyện vọng trong luồng xét duyệt. Khi duyệt, việc thêm thành viên, đổi trạng thái nguyện vọng, tăng số sinh viên đã duyệt và ghi thông báo vào outbox cùng nằm trong giao dịch. `uq_active_student_period` bảo vệ ràng buộc một nhóm đang hoạt động mỗi sinh viên trong một đợt ngay tại MySQL. [TopicRegistrationManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicRegistrationManager.java) · [DDL V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql)

UC 2.11 và UC 2.12 khóa hàng đề tài để tuần tự hóa bước tổng hợp điểm. Mỗi phiếu dùng thêm `@Version` và đối chiếu phiên bản trong request để phát hiện form đã cũ. Nếu phát sinh xung đột, API trả `409`. Khi đủ phiếu trong đúng phạm vi vòng chấm, Manager cập nhật điểm và trạng thái trong cùng giao dịch. Phúc khảo dùng phạm vi theo `appeal_id`, nên hội đồng có thể chấm độc lập từng đơn. [CouncilEvaluationManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/CouncilEvaluationManager.java) · [GradeAppealManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/GradeAppealManager.java) · [EvaluationRecord](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/domain/model/EvaluationRecord.java) · [DDL V3](../nckh-demo/src/main/resources/db/migration/V3__scope_appeal_rounds_and_report_versions.sql)

### 2.5. Mở rộng demo ngoài Assignment 03

Các luồng ở mục này được đối chiếu bằng mã nguồn và Baseline Log 17. Bộ 19 UC, VOPC, biểu đồ tuần tự và thiết kế gốc của Assignment 03 giữ phạm vi trong các mục 2.1–2.4. Các điểm tích hợp dưới đây được ghi ở mức mô-đun và phương thức dùng chung. [Baseline Log 17](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md)

Trang khách `GuestLandingView` hiển thị biểu mẫu đăng nhập trực tiếp qua `SignInForm` và giữ các đường dẫn công khai tới tra cứu đề tài, lịch NCKH và báo cáo lỗi. `V7` dùng MSSV của năm thành viên nhóm làm tên đăng nhập, cập nhật sáu đề tài mẫu về LLM và giữ các ID đang được đăng ký, báo cáo và phân công tham chiếu. Mock Nhà trường nhận năm mã mới và trả thông tin học vụ giả lập. [GuestLandingView](../nckh-demo/src/main/resources/static/js/views/GuestLandingView.js) · [DDL V7](../nckh-demo/src/main/resources/db/migration/V7__group_demo_accounts_and_llm_topics.sql)

Hồ sơ cá nhân mở CV PDF, PNG và JPEG trong hộp xem trước. Endpoint `GET /api/v1/profile/cv/{file}/preview` dùng kiểm tra chủ sở hữu và định dạng do hệ thống lưu khi quét tệp. Tên hiển thị là **Nghiên cứu khoa học** trong tiếng Việt và **Student Research Portal** trong English. `V10` nạp ba đề tài mẫu về biểu đồ trạng thái UML, đối soát UML với LLM và chuyển BPMN sang mô hình miền. [StudentProfileApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/StudentProfileApiController.java) · [DDL V10](../nckh-demo/src/main/resources/db/migration/V10__software_modeling_demo_topics.sql)

| Hạng mục mở rộng demo | Luồng hiện thực |
| --- | --- |
| Tin nhắn và lịch sử | `ResearchChatView` gọi `GET/POST /api/v1/workspaces/{id}/messages`. API gọi `ResearchWorkspaceManager` để kiểm tra giảng viên hướng dẫn hoặc sinh viên đang là thành viên đề tài. `ResearchTopicDB` lưu tin nhắn và phân trang lịch sử theo `before`. |
| Tệp và ảnh trong chat | `POST` dùng JSON cho tin chữ và multipart cho tin đính kèm. Mỗi tin có tối đa một tệp 10 MB, có thể gửi riêng tệp. `CHAT_ATTACHMENT` dùng File Security và ClamAV để kiểm tra và lưu vào kho tệp. `GET /api/v1/workspaces/{id}/messages/{message}/file` kiểm tra quyền theo đề tài rồi tra tệp theo ID tin nhắn. PNG/JPEG hiển thị trong hội thoại. |
| Xem trước tệp chat | `GET /api/v1/workspaces/{id}/messages/{message}/file/preview` dùng cùng quyền với đường tải tệp. Nhánh ảnh và PDF trả nội dung inline. `ChatDocumentPreview` đọc có giới hạn phần chữ của DOCX/PPTX và danh sách mục ZIP, rồi trả JSON qua interface File Security. `ResearchChatView` hiển thị kết quả trong hộp xem trước. |
| Hộp thông báo và SSE | `ResearchWorkspaceManager` lấy giảng viên và thành viên đang hoạt động của đề tài, loại người gửi, rồi gọi `INotificationSystem.sendResearchChatNotification()`. Tin nhắn, thông báo, người nhận và outbox cùng một giao dịch. Worker phát SSE sau commit. Hộp thông báo cung cấp liên kết vào hội thoại. Trang chat nhận SSE và giữ polling 2,5 giây để cập nhật dự phòng. Tin báo chat có dấu nhận diện riêng trong `NotificationDTO` với liên kết tới bảng tin nhắn. |

[ResearchChatView](../nckh-demo/src/main/resources/static/js/views/ResearchChatView.js) · [ResearchWorkspaceApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/ResearchWorkspaceApiController.java) · [DDL V9](../nckh-demo/src/main/resources/db/migration/V9__chat_attachments_and_notifications.sql)

## 3. Thiết kế sáu hệ thống con

Sáu subsystem thuộc Business Services. Lớp điều phối dùng interface trong `subsystem.interfaces`. Các lớp hiện thực, adapter và worker được Spring cấp phát trong cùng backend. Đối với công việc chạy nền, bản ghi MySQL cho phép tiếp tục xử lý sau khi backend khởi động lại. [Thiết kế hệ thống con, mục 2–3](../../Reports/assignment%2003/Thiết%20kế%20chi%20tiết/Thiết%20kế%20hệ%20thống%20con%20%28Bản%20mẫu%20hoàn%20chỉnh%206%20Subsystems%20-%2036%20sơ%20đồ%29.docx) · [Mã interface](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/interfaces)

| Hệ thống con và interface | Lớp hiện thực và cộng tác | Cách thực thi và liên hệ ca sử dụng |
| --- | --- | --- |
| **UniversityDBSystem** · `IUniversityDBSystem` | `UniversityDBSystem`, `UniversityApiAdapter`, `AcademicProfileMapper` trong [university](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/university) | `syncStudentAcademicInfo()` gọi mock API Nhà trường bằng mã sinh viên và trả `AcademicProfile`. `StudentProfileManager.sync()` thực hiện bước ghi dữ liệu vào `student_profiles`. Dùng cho UC 2.3. |
| **FacultyManagementSystem** · `IFacultyManagementSystem` | `FacultyManagementSystem`, `FacultyPayloadSerializer`, `FacultyApiClient`, `FacultySyncWorker`, `FacultySyncRecoveryHandler` trong [faculty](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/faculty) | `exportApprovedTopicsAndGroups()` ghi snapshot JSON và khóa idempotency dựa trên ca và phiên bản vào `faculty_sync_tasks` qua `AdminDB`. Worker nhận việc, gửi HTTP với cùng khóa qua các lần thử lại và cập nhật trạng thái. Lỗi tạm có thời điểm thử lại, lỗi cần can thiệp được ghi để quản trị viên xử lý. Dùng cho UC 2.15. |
| **NotificationSystem** · `INotificationSystem` | `NotificationSystem`, `NotificationWorker`, `SsePublisherRegistry`, `EmailNotificationChannel`, `OutboxRecoveryHandler` trong [notification](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification) | Tạo `notifications`, `notification_recipients` và `outbox_events` qua `InteractionDB`. Worker đọc bản ghi đã commit để đẩy tín hiệu SSE hoặc gửi email. Registry giữ kết nối theo tài khoản và phiên, hỗ trợ đóng kết nối khi phiên bị thu hồi. Dùng chung cho các UC có thông báo, tiêu biểu là UC 2.8, 2.17, 2.18 và 2.19. |
| **FileSecurityAndStorageSystem** · `IFileSecurityAndStorageSystem` | `FileSecurityAndStorageSystem`, `FileValidationPolicy`, `ClamAvScanClient`, `LocalFileStorageAdapter`, `MalwareAlert`, `AttachmentReconciliationService` trong [filesecurity](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity) | Kiểm tra kích thước, đuôi tệp và chữ ký định dạng, sau đó quét đồng bộ. Chỉ khi đạt kiểm tra mới lưu tệp, SHA-256 và metadata qua `AttachmentDB`. Tệp mới được dọn khi giao dịch rollback, xóa tệp vật lý được thực thi sau commit khi có giao dịch, và job đối soát kiểm tra tệp với metadata. Các UC 2.3, 2.5, 2.6, 2.7 và 2.17 dùng luồng upload này. |
| **BackgroundJobSchedulerSystem** · `IBackgroundJobSchedulerSystem` | `BackgroundJobSchedulerSystem`, `JobPollingScheduler`, `ScheduledJobHandler` trong [scheduler](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/scheduler) | Lưu công việc theo loại, ID đối tượng, thời điểm và phiên bản vào `scheduled_jobs` qua `AdminDB`. Khi nhận việc, handler đọc lại trạng thái hiện tại và kiểm tra `schedule_version`. Phục hồi lúc khởi động đưa các job dở dang về hàng chờ rồi xử lý job đến hạn. Dùng cho đổi giai đoạn, hạn báo cáo, mở/đóng ca và nhắc lịch ở UC 2.13, 2.15, 2.18. |
| **AuditLogSystem** · `IAuditLogSystem` | `AuditLogSystem`, `AuditEventSanitizer`, `ScoreMaskingFilter`, `SecurityAlertEvaluator` trong [audit](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/audit) | Chuẩn hóa dữ liệu sự kiện, ghi append-only qua `AdminDB` và che điểm trước khi trả dữ liệu tra cứu. Các đường ghi sự kiện bị từ chối dùng `REQUIRES_NEW` để giữ dấu vết độc lập. UC 2.19 tra cứu audit, còn UC 2.1 và các luồng thay đổi dữ liệu phát sinh sự kiện. |

Ba luồng nền có trách nhiệm khác nhau. Scheduler cập nhật nghiệp vụ theo thời điểm và trạng thái hiện tại. Notification worker phân phối thông báo theo outbox. Faculty worker chuyển snapshot đã chốt tới API Khoa bằng khóa idempotency ổn định. Khi đóng ca tự động, `ScheduledJobHandler` gọi interface Faculty, Notification và Audit, đồng thời dùng Persistence để cập nhật nghiệp vụ. [ScheduledJobHandler](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/scheduler/ScheduledJobHandler.java) · [FacultySyncWorker](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/faculty/FacultySyncWorker.java) · [NotificationWorker](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/NotificationWorker.java)

## 4. Thiết kế lớp

Assignment 03 làm mịn các lớp phân tích thành Form/View ở Presentation, lớp điều phối ở Application, hợp đồng subsystem và mô hình miền ở Business Services. Trong demo, các Controller và DTO đảm nhiệm chuyển đổi HTTP. Ví dụ `TopicDetailDTO` biểu diễn đề tài ở biên API, còn `ResearchTopic` mô tả dữ liệu và quy tắc của đề tài. Các nhóm miền dưới đây giữ tên gói logic trong tài liệu, dù các lớp Java cùng ở `domain.model`. [Thiết kế lớp, mục 2–5](../../Reports/assignment%2003/Thiết%20kế%20chi%20tiết/Thiết%20kế%20lớp%20%28Bản%20mẫu%20hoàn%20chỉnh%20-%20Class%20Design%29.docx) · [Domain model](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/domain/model) · [DTO](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/dto)

| Gói miền trong thiết kế | Các lớp hiện thực | Quan hệ và trách nhiệm |
| --- | --- | --- |
| `Domain::User` | `Account`, `Role`, `AccountRole`, `StudentProfile`, `StaffProfile` | `Account` liên kết nhiều `Role` qua `AccountRole`. Mỗi tài khoản có tối đa một hồ sơ sinh viên và một hồ sơ nhân sự. Quan hệ nhiều vai trò thay cho mô hình kế thừa tài khoản chồng lấp của pha phân tích. `Account.LoginFailures` mô hình hóa khóa đăng nhập tạm theo chính sách. |
| `Domain::ResearchTopic` | `ResearchPeriod`, `RegistrationShift`, `ResearchTopic`, `TopicRegistration`, `StudentPeriodMembership`, `ProgressReport` | Một đợt có nhiều ca và đề tài. Nguyện vọng liên kết sinh viên với đề tài và đợt. `StudentPeriodMembership` biểu diễn việc đã được nhận vào nhóm. `ResearchTopic` giữ chỉ tiêu, trạng thái và cờ khóa nội dung. `ProgressReport` mô tả loại, hạn, trạng thái và dữ liệu lần nộp. |
| `Domain::Evaluation` | `CouncilAssignment`, `EvaluationRecord`, `GradeAppeal` | Mỗi `CouncilAssignment` gắn đề tài với một thành viên trong phạm vi một vòng. `EvaluationRecord` giữ điểm, nhận xét, vòng chấm và phiên bản. `GradeAppeal` giữ điểm gốc, kết quả xử lý và tham chiếu minh chứng. |
| `Domain::Interaction` | `Appointment`, `Notification`, `NotificationRecipient` | Lịch hẹn nối sinh viên, giảng viên và đề tài. Một thông báo có nhiều người nhận. Thời điểm đọc và trạng thái giao hàng được quản lý theo từng `NotificationRecipient`. |
| `Domain::Admin` | `AuditLog`, `SystemErrorReport`, `SystemConfig` | Dữ liệu kiểm toán, báo cáo lỗi và cấu hình động. `AuditLog.copyWithMaskedScores()` biểu diễn thao tác tạo bản chiếu đã che điểm. Luồng API tra cứu thực hiện che điểm qua `ScoreMaskingFilter` của subsystem. |
| `Domain::Attachment` | `AttachmentMetadata` | Lưu tên tệp, khóa lưu trữ, kích thước, checksum, chủ sở hữu và đối tượng liên kết. Nội dung tệp nằm trên volume. |
| Lớp kỹ thuật và quy tắc dùng chung | `UserSession`, `OutboxEvent`, `ScheduledJob`, `FacultySyncTask`, `IdempotencyRecord`, `Rules` | Năm kiểu dữ liệu kỹ thuật nằm trong `domain.model`. Vai trò sử dụng thuộc cơ chế phiên, Persistence và các subsystem tương ứng. `Rules` hỗ trợ kiểm tra điều kiện, chuẩn hóa giá trị và đọc dữ liệu từ truy vấn. |

`EvaluationRecord` là lớp miền được khai báo `@Entity` trong demo và dùng `@Version` để kiểm soát cập nhật. Các lớp miền khác chủ yếu là Java `record` hoặc lớp Java thường. Chẳng hạn, `ResearchTopic` có `remainingQuota()`, `approveAndLockCoreFields()` và `updateSupervisedInfo()` trong mô hình lớp. Luồng Web xử lý các chuyển trạng thái tương ứng bằng kiểm tra ở Manager và câu lệnh cập nhật của `ResearchTopicDB`. Cột `research_topics.version` được tăng trong SQL, còn `evaluation_records.version` được JPA quản lý. [ResearchTopic](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/domain/model/ResearchTopic.java) · [ResearchTopicDB](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/ResearchTopicDB.java) · [EvaluationRecord](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/domain/model/EvaluationRecord.java)

### 4.1. Các lớp tham gia nghiệm thu và phúc khảo

```mermaid
classDiagram
    direction LR
    EvaluationApiController --> CouncilEvaluationManager
    GradeAppealApiController --> GradeAppealManager
    CouncilEvaluationManager --> ResearchTopicDB
    GradeAppealManager --> ResearchTopicDB
    CouncilEvaluationManager --> EvaluationDB
    GradeAppealManager --> EvaluationDB
    GradeAppealManager ..> CouncilEvaluationManager : roundAverage
    EvaluationDB --> EvaluationRecordRepository
    EvaluationRecordRepository ..> EvaluationRecord
    class EvaluationRecord {
        -BigDecimal score
        -Long version
        +evaluate(score, comment, now)
        +version() Long
    }
    class EvaluationRecordRepository {
        <<interface>>
    }
```

Hai API điều phối hai nghiệp vụ riêng. `GradeAppealManager` dùng lại `CouncilEvaluationManager.roundAverage()` với phạm vi của đơn. Cả hai lưu phiếu qua `EvaluationDB` và repository chung. `ResearchTopicDB` chịu trách nhiệm khóa đề tài và ghi điểm tổng hợp. [CouncilEvaluationManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/CouncilEvaluationManager.java) · [GradeAppealManager](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/GradeAppealManager.java) · [EvaluationDB](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/EvaluationDB.java) · [EvaluationRecordRepository](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/repo/EvaluationRecordRepository.java)

### 4.2. Vòng đời và nơi thực thi chuyển trạng thái

| Lớp | Trạng thái và điểm thực thi trong demo |
| --- | --- |
| `ResearchPeriod` | `DRAFT`, `PUBLISHED`, `PROPOSAL_OPEN`, `REGISTRATION_OPEN`, `IN_EXECUTION`, `DEFENSE_PHASE`, `RESULTS_PUBLISHED`, `SUMMARIZED`. `ScheduleAndCouncilManager.publish()` thiết lập đợt đã công bố. `ScheduledJobHandler.refreshPeriod()` cập nhật giai đoạn theo đồng hồ. `summarize()` chốt đợt. |
| `RegistrationShift` | `UPCOMING → OPEN → CLOSED`. `CANCELLED` là nhánh từ ca chưa mở hoặc đang mở. `RegistrationShiftManager` và `ScheduledJobHandler` kiểm tra thời gian, trạng thái và `schedule_version`. |
| `ResearchTopic` | `PENDING_APPROVAL → APPROVED` hoặc `REJECTED`. `APPROVED ↔ FULL_QUOTA` theo số sinh viên. Khi đủ điều kiện, đề tài đi qua `IN_PROGRESS → UNDER_EVALUATION → EVALUATED`. Khi có đơn hợp lệ, `EVALUATED → UNDER_APPEAL → EVALUATED`. Các giao dịch đổi trạng thái nằm tại các Manager nghiệp vụ và handler đóng ca. |
| `TopicRegistration` | `PENDING → APPROVED`, `REJECTED` hoặc `CANCELLED`. `APPROVED → UNASSIGNED` khi đủ điều kiện hủy phân công. `TopicRegistrationManager.decide()` điều phối các thay đổi liên quan đến thành viên và chỉ tiêu. |
| `ProgressReport` | Job hạn báo cáo tạo bản ghi `NOT_SUBMITTED` khi thiếu. Khi nộp, `ReportTrackingManager.submit()` ghi `ON_TIME` hoặc `LATE`. `scoreReport()` chuyển bản báo cáo đã nộp sang `EVALUATED`. |
| `GradeAppeal` | `PENDING → UNDER_REVIEW → RESOLVED` hoặc `REJECTED`. `ScheduleAndCouncilManager.assign()` mở vòng chấm theo đơn. `GradeAppealManager.resolve()` chốt kết quả khi đủ phiếu và đánh dấu `REJECTED` khi điểm trung bình bằng điểm cũ. |
| `Appointment` | `PENDING → CONFIRMED` hoặc `REJECTED`, `CONFIRMED → CANCELLED`. `AppointmentCoordinator.decide()` thay đổi trạng thái và phiên bản, còn handler nhắc lịch kiểm tra trạng thái hiện hành trước khi gửi. |
| `Account`, `ScheduledJob`, `OutboxEvent`, `FacultySyncTask` | `Account` có trạng thái hành chính `ACTIVE`/`LOCKED` và trường `locked_until` cho khóa tạm. Các worker nhận bản ghi `PENDING` sang `IN_PROGRESS`, rồi cập nhật kết quả hoặc đưa lại về `PENDING` để phục hồi/thử lại. |

## 5. Thiết kế cơ sở dữ liệu

MySQL 8.0 dùng InnoDB, `utf8mb4` với `utf8mb4_unicode_ci`, thời gian nghiệp vụ UTC+7 và mức cô lập `REPEATABLE READ` ở datasource. Flyway quản lý schema, Hibernate đặt `ddl-auto: none`. `V1` tạo **27 bảng nghiệp vụ và kỹ thuật** của Assignment 03. Demo có **28 bảng** từ `V8` sau khi thêm bảng tin nhắn. Flyway duy trì thêm bảng lịch sử migration. [Thiết kế cơ sở dữ liệu, mục 2–5](../../Reports/assignment%2003/Thiết%20kế%20chi%20tiết/Thiết%20kế%20cơ%20sở%20dữ%20liệu%20%28Bản%20mẫu%20hoàn%20chỉnh%20-%20Database%20Design%29.docx) · [DDL V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql) · [DDL V8](../nckh-demo/src/main/resources/db/migration/V8__research_topic_messages.sql)

### 5.1. Ánh xạ lớp Persistence sang 27 bảng của Assignment 03

| Lớp truy cập chính trong demo | Bảng | Số bảng |
| --- | --- | ---: |
| `UserDB` | `accounts`, `roles`, `account_roles`, `student_profiles`, `staff_profiles`, `user_sessions` | 6 |
| `ResearchTopicDB` | `research_periods`, `registration_shifts`, `research_topics`, `shift_topics`, `topic_registrations`, `student_period_memberships`, `progress_reports`, `idempotency_records` | 8 |
| `EvaluationDB` | `council_assignments`, `evaluation_records`, `grade_appeals` | 3 |
| `InteractionDB` | `appointments`, `notifications`, `notification_recipients`, `outbox_events` | 4 |
| `AdminDB` | `audit_logs`, `system_error_reports`, `system_configs`, `scheduled_jobs`, `faculty_sync_tasks` | 5 |
| `AttachmentDB` | `attachment_metadata` | 1 |

Bảng trên phản ánh đường truy cập chính trong mã. Trong Assignment 03, `scheduled_jobs` và `faculty_sync_tasks` được xếp vào phần hạ tầng subsystem. Demo giữ trách nhiệm điều phối tại Scheduler và Faculty, đồng thời gom SQL của hai bảng vào `AdminDB`. Các truy vấn tổng hợp có thể đọc bảng liên quan qua phép nối. [AdminDB](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/AdminDB.java) · [Persistence](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence)

### 5.2. Quan hệ, khóa và ràng buộc

```mermaid
erDiagram
    ACCOUNTS ||--o{ ACCOUNT_ROLES : has
    ROLES ||--o{ ACCOUNT_ROLES : grants
    ACCOUNTS ||--o| STUDENT_PROFILES : identifies
    RESEARCH_PERIODS ||--o{ REGISTRATION_SHIFTS : contains
    RESEARCH_PERIODS ||--o{ RESEARCH_TOPICS : contains
    REGISTRATION_SHIFTS ||--o{ SHIFT_TOPICS : includes
    RESEARCH_TOPICS ||--o{ SHIFT_TOPICS : offered_in
    ACCOUNTS ||--o{ TOPIC_REGISTRATIONS : submits
    RESEARCH_TOPICS ||--o{ TOPIC_REGISTRATIONS : receives
    RESEARCH_PERIODS ||--o{ STUDENT_PERIOD_MEMBERSHIPS : scopes
    ACCOUNTS ||--o{ STUDENT_PERIOD_MEMBERSHIPS : joins
    RESEARCH_TOPICS ||--o{ STUDENT_PERIOD_MEMBERSHIPS : has
    RESEARCH_TOPICS ||--o{ PROGRESS_REPORTS : documents
    RESEARCH_TOPICS ||--o{ COUNCIL_ASSIGNMENTS : reviewed_by
    RESEARCH_TOPICS ||--o{ GRADE_APPEALS : disputed_by
    GRADE_APPEALS |o--o{ COUNCIL_ASSIGNMENTS : scopes
    COUNCIL_ASSIGNMENTS ||--o{ EVALUATION_RECORDS : authorizes
    NOTIFICATIONS ||--o{ NOTIFICATION_RECIPIENTS : targets
    NOTIFICATIONS ||--o{ OUTBOX_EVENTS : queues
```

Sơ đồ chọn các quan hệ chính phục vụ truy vết từ vai trò, đăng ký đến chấm điểm và thông báo. Assignment 03 cung cấp ERD tổng thể và bốn ERD chi tiết. DDL `V1` cùng các thay đổi quan hệ ở `V3` và `V4` xác định lược đồ vật lý của demo. [Bộ ERD và SQL Assignment 03](../../Reports/assignment%2003/Thiết%20kế%20chi%20tiết/diagrams-database-design-5-erd-and-sql.zip) · [Thư mục migration](../nckh-demo/src/main/resources/db/migration)

- **Định danh và quan hệ.** Phần lớn khóa chính là `CHAR(36)` cho ID kiểu UUID. `user_sessions` dùng `session_token_hash`, `system_configs` dùng `config_key`, và `shift_topics` dùng khóa ghép `(shift_id, topic_id)`. Quan hệ 1–N đưa khóa ngoại về bảng phía nhiều. Quan hệ N–N dùng bảng liên kết như `account_roles` và `shift_topics`. `ON DELETE RESTRICT` bảo vệ các tham chiếu nghiệp vụ, còn các hàng phụ thuộc như `notification_recipients` dùng `ON DELETE CASCADE` theo FK đến thông báo. [DDL V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql)
- **Chỉ tiêu và yêu cầu lặp.** `chk_topic_quota` giới hạn chỉ tiêu đề tài trong 1–5 và chặn số đã duyệt vượt chỉ tiêu. `uq_active_student_period` dùng cột sinh `active_student_period` để chỉ cho phép một thành viên đang hoạt động trong cùng đợt, đồng thời giữ được lịch sử đã hủy. `uq_idemp_scope` xác định phạm vi khóa lặp theo `(student_id, operation, idempotency_key)`. [DDL V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql)
- **Điểm, phúc khảo và lịch sử báo cáo.** Điểm dùng `DECIMAL` với kiểm tra miền giá trị theo loại. `uq_open_appeal_per_topic` dùng cột sinh `open_topic_guard` để mỗi đề tài chỉ có một đơn `PENDING` hoặc `UNDER_REVIEW`. Từ `V3`, phạm vi hội đồng dùng `round_scope = COALESCE(appeal_id, topic_id)`. Phiếu điểm duy nhất theo `(assignment_id, evaluation_round)`, lần nộp báo cáo duy nhất theo `(topic_id, report_type, phase_number, version_no)`. [DDL V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql) · [DDL V3](../nckh-demo/src/main/resources/db/migration/V3__scope_appeal_rounds_and_report_versions.sql)
- **Tệp và audit.** `attachment_metadata` giữ `storage_key`, SHA-256, chủ sở hữu và liên kết nghiệp vụ. Các liên kết như `student_profiles.cv_file_id` và `progress_reports.attachment_file_id` dùng FK. Cặp `linked_entity_type`/`linked_entity_id` cho phép liên kết theo nhiều loại đối tượng và được kiểm tra trong ứng dụng. Hai trigger `trg_audit_logs_no_update` và `trg_audit_logs_no_delete` bảo vệ audit ở mức MySQL. [DDL V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql)
- **Chỉ mục theo đường truy cập.** `idx_topic_search` hỗ trợ lọc theo đợt, trạng thái và lĩnh vực. `idx_reg_student_period` hỗ trợ tra cứu nguyện vọng theo sinh viên và đợt. `idx_jobs_due`, `idx_outbox_poll` và `idx_fsync_poll` hỗ trợ worker tìm bản ghi đến hạn. `idx_audit_time_action` phục vụ lọc audit theo thời gian và loại sự kiện. [DDL V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql)

### 5.3. Migration và vận hành dữ liệu

| Migration | Thay đổi |
| --- | --- |
| [V1](../nckh-demo/src/main/resources/db/migration/V1__init_nckh_schema.sql) | Tạo 27 bảng, khóa, ràng buộc, chỉ mục và trigger audit. |
| [V2](../nckh-demo/src/main/resources/db/migration/V2__seed_demo_data.sql) | Nạp tài khoản, đợt và tình huống nghiệp vụ mẫu. |
| [V3](../nckh-demo/src/main/resources/db/migration/V3__scope_appeal_rounds_and_report_versions.sql) | Bổ sung phạm vi hội đồng theo đơn phúc khảo và phiên bản nộp báo cáo. |
| [V4](../nckh-demo/src/main/resources/db/migration/V4__current_period_and_topic_announcements.sql) | Thiết lập `current_research_period` và thêm FK `notifications.research_topic_id` cho thông báo theo đề tài. |
| [V5](../nckh-demo/src/main/resources/db/migration/V5__auth_lockout_configs.sql) | Nạp tham số động về số lần sai, khoảng thời gian đếm và thời lượng khóa đăng nhập. |
| [V6](../nckh-demo/src/main/resources/db/migration/V6__rename_demo_registration_shift.sql) | Đổi tên ca mẫu thành `Ca đăng ký mẫu`. |
| [V7](../nckh-demo/src/main/resources/db/migration/V7__group_demo_accounts_and_llm_topics.sql) | Chuyển tên đăng nhập sinh viên demo sang MSSV và cập nhật sáu đề tài mẫu sang chủ đề LLM. |
| [V8](../nckh-demo/src/main/resources/db/migration/V8__research_topic_messages.sql) | Tạo `research_topic_messages` với FK tới đề tài và người gửi, cùng chỉ mục `(topic_id, message_id)` để đọc lịch sử theo đề tài. |
| [V9](../nckh-demo/src/main/resources/db/migration/V9__chat_attachments_and_notifications.sql) | Bổ sung loại tệp chat, FK từ tin nhắn tới metadata tệp và FK từ thông báo tới tin nhắn. |
| [V10](../nckh-demo/src/main/resources/db/migration/V10__software_modeling_demo_topics.sql) | Nạp ba đề tài mẫu mô hình hóa phần mềm. |
| [V11](../nckh-demo/src/main/resources/db/migration/V11__align_legacy_demo_registration_identity.sql) | Sửa tên và MSSV demo cũ trong `topic_registrations.profile_snapshot_json` cho các tài khoản được chuyển ở `V7`. Hai trường định danh được cập nhật, các dữ liệu khác của bản chụp được giữ. |
| [V12](../nckh-demo/src/main/resources/db/migration/V12__staff_availability_slots.sql) | Lưu khung giờ rảnh của giảng viên trong `staff_profiles.available_slots_json`. |
| [V13](../nckh-demo/src/main/resources/db/migration/V13__application_review_and_notification_links.sql) | Thêm `minimum_gpa` và `eligible_study_years` vào `research_topics`. Thêm `exception_reason` và `review_note` vào `topic_registrations`, và `target_path` vào `notifications`. Các cột mới cho phép `NULL` trên dữ liệu cũ. |

Compose cấu hình `innodb_flush_log_at_trx_commit=1` và `sync_binlog=1`, lưu MySQL và tệp trên volume bền vững. Tài liệu kiến trúc thực thi còn mô tả `BackupProcess` định kỳ và kho sao lưu độc lập. Phần sao lưu thuộc thiết kế vận hành, hiện chưa có dịch vụ sao lưu trong Compose demo. [Kiến trúc thực thi, mục 3.3.6](../../Reports/assignment%2003/Thiết%20kế%20kiến%20trúc/Tài%20liệu%20mô%20tả%20kiến%20trúc%20thực%20thi.docx) · [Docker Compose](../nckh-demo/docker-compose.yml)

### 5.4. Chênh lệch lược đồ của phần mở rộng demo

`ResearchTopicDB` truy cập bảng thứ 28 `research_topic_messages`. `V8` tạo FK tới `research_topics` và `accounts`. `V9` thêm `attachment_file_id` nullable tới `attachment_metadata` và mở rộng `chk_att_type` với `CHAT_ATTACHMENT`. `InteractionDB` dùng `notifications.research_chat_message_id` nullable và duy nhất để mỗi tin có một bản ghi thông báo, với nhiều `notification_recipients`. Các dòng tin nhắn và thông báo có trước `V9` nhận `NULL` ở cột mới. `V9` và `V10` giữ tổng số 28 bảng của demo. [DDL V8](../nckh-demo/src/main/resources/db/migration/V8__research_topic_messages.sql) · [DDL V9](../nckh-demo/src/main/resources/db/migration/V9__chat_attachments_and_notifications.sql)

## 6. Đối chiếu kiểm chứng

Các mục trên được đối chiếu tĩnh với tài liệu Assignment 03, mapping HTTP, lời gọi lớp điều phối và migration. Bộ kiểm chứng tích hợp trong kho mã có các kịch bản về đăng nhập, quét tệp, khóa trường cốt lõi, đăng ký đồng thời, phiên bản phiếu điểm, phúc khảo, SSE, đồng bộ Khoa, thu hồi phiên và audit. Các bài kiểm thử đơn vị phù hợp nằm ở `src/test/java`, gồm quy tắc miền, lịch ngày làm việc, tệp, audit và tích hợp Khoa. Kết quả chạy trước đây được ghi trong Baseline Log 17. Đợt biên soạn báo cáo này thực hiện rà soát tài liệu và mã nguồn. [Kịch bản tích hợp](../nckh-demo/scripts/check-demo.py) · [Kiểm thử đơn vị](../nckh-demo/src/test/java/vn/edu/vnu/uet/nckh) · [Baseline Log 17](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md)

UC 2.4 và UC 2.8 dùng bản chụp hồ sơ tại lúc đăng ký, do tầng Application lấy từ `UserDB` trong giao dịch và lưu qua `ResearchTopicDB`. Tiêu chí tự động GPA/năm học, lý do ngoại lệ, nhận xét khi duyệt, liên kết thông báo và lối tắt mã đề tài là mở rộng demo. Tầng Application xử lý đối chiếu bằng `TopicEligibility`. Web API trả bản chụp và đích điều hướng qua `RegistrationDTO` và `NotificationDTO`. Tầng Subsystem lưu đích qua `NotificationSystem`, rồi gửi sự kiện qua outbox sau khi thay đổi được ghi nhận. Ba bảng có thêm cột ở `V13` giữ tổng số 28 bảng của demo. [Migration V13](../nckh-demo/src/main/resources/db/migration/V13__application_review_and_notification_links.sql) · [Nhật ký triển khai](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md)
