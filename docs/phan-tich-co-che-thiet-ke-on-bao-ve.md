# Phân tích chi tiết các cơ chế thiết kế phục vụ buổi bảo vệ

- **Dự án:** Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH), Nhóm 1, Trường ĐH Công nghệ, ĐHQGHN.
- **Tài liệu nguồn đối chiếu trực tiếp:** [Tài liệu về xác định các cơ chế thiết kế](https://docs.google.com/document/d/1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA/edit?usp=drivesdk) (Tab 1, bản cập nhật ngày 07/12/2026 gồm 25 biểu đồ Mục 2.4 và 4 biểu đồ khung nhìn Mục 3 đến Mục 5).
- **Tài liệu đối chiếu chéo:** `baseline-logs/00-INDEX-AND-KNOWN-CONFLICTS.md`, `01-REQUIREMENTS-NFR-GLOSSARY.md`, `03-ARCHITECTURE-AND-DOMAIN-MODEL.md`, `05-DESIGN-MECHANISMS-AND-VIEWS.md`, `12-DM-DYNAMIC-VIEWS-UML25-FIX.md`, cùng `Một số rút kinh nghiệm khóa trước_.docx` và `Chú ý as3.docx`.

---

## 1. Vị trí tài liệu trong RUP và tư duy ánh xạ 3 mức

### 1.1. Tài liệu này giải quyết việc gì trong quy trình RUP

Trong hoạt động **Tinh chỉnh kiến trúc (Refine the Architecture)** của RUP (Lecture 8), hai đầu việc kề nhau có ranh giới rất rõ:

1. **Xác định các phần tử thiết kế (Identify Design Elements):** Trả lời câu hỏi hệ thống gồm những gói (package), lớp giao diện, lớp điều khiển, lớp thực thể, hệ thống con (subsystem) và giao diện (interface) nào.
2. **Xác định các cơ chế thiết kế (Identify Design Mechanisms):** Trả lời câu hỏi những phần tử đó dùng chung cách thức kỹ thuật nào để giải quyết các yêu cầu phi chức năng xuyên suốt hệ thống, rồi cập nhật lại ba khung nhìn kiến trúc là Khung nhìn Logic (Logical View), Khung nhìn Tiến trình (Process View) và Khung nhìn Triển khai (Deployment View).

Đầu vào của hoạt động này gồm `Use Case Model`, `Supplementary Specification`, `Phân tích kiến trúc`, `Phân tích ca sử dụng` (đặc biệt bảng ánh xạ 40 lớp phân tích sang 7 cơ chế phân tích) và `Xác định các phần tử thiết kế`. Đầu ra là mô hình thiết kế đã được chuẩn hóa về hợp đồng kỹ thuật, làm cơ sở bắt buộc cho các bước tiếp theo: `Mô tả kiến trúc thực thi`, `Mô tả kiến trúc phân tán`, `Thiết kế ca sử dụng (Use-Case Design)`, `Thiết kế hệ thống con (Subsystem Design)`, `Thiết kế lớp (Class Design)` và `Thiết kế CSDL (Database Design)`.

### 1.2. Chuỗi ánh xạ 3 mức và phân loại client

| Mức ánh xạ | Câu hỏi trọng tâm | Bản chất | Ví dụ trong dự án NCKH |
| :--- | :--- | :--- | :--- |
| **Analysis Mechanism** (Cơ chế phân tích) | Hệ thống cần giải quyết vấn đề kỹ thuật chung nào? | Độc lập hoàn toàn với công nghệ, suy ra từ NFR và yêu cầu kiến trúc. | Tính nhất quán (Persistence and Data Consistency). |
| **Design Mechanism** (Cơ chế thiết kế) | Giải pháp kiến trúc hoặc mẫu thiết kế nào giải quyết vấn đề đó? | Chọn hướng giải quyết theo đặc tính sử dụng của từng nhóm client, vẫn tách khỏi vendor cụ thể. | Relational Persistence, ORM, Data Access Layer, File Storage, Backup & Recovery. |
| **Implementation Mechanism** (Cơ chế cài đặt) | Công nghệ, framework và thành phần cụ thể nào hiện thực hóa? | Gắn với nền tảng cài đặt đã chốt (Java/Spring Boot/MySQL/ClamAV). | MySQL 8.x InnoDB, Spring Data JPA, Hibernate, Connector/J, HikariCP, `AttachmentDB`, kho tệp độc lập, `mysqldump` + binary log. |

Trong RUP, **client của cơ chế phân tích** là bất kỳ phần tử thiết kế nào cần dùng cơ chế đó (lớp điều khiển, lớp thực thể, lớp giao diện hay worker), không đồng nghĩa với trình duyệt web. Nhóm phân tách các client theo dung lượng, tần suất đọc/ghi, yêu cầu toàn vẹn, thời gian lưu trữ và mức độ nhạy cảm để chọn giải pháp phù hợp:

- **Tính nhất quán** tách thành 3 nhóm client: nhóm giao dịch (điểm số, đơn đăng ký, báo cáo, `AuditLog` yêu cầu RPO = 0 ở sự cố loại 1), nhóm danh mục (10.000 SV, 500 GV, 300 đề tài/năm, đọc nhiều khi tra cứu và ghi mạnh khi mở ca), và nhóm tệp (tối thiểu 100 GB/năm, tách tệp vật lý khỏi CSDL và lưu siêu dữ liệu riêng).
- **Bảo mật** tách thành 3 nhóm: xác thực/phiên (`SignInForm`, `AuthenticationManager`, `Account`), phân quyền đa vai trò và mức đối tượng (`ResearchTopic`, `StudentProfile`, `EvaluationRecord`, `GradeAppeal`), và bảo mật tệp (quét 100% tệp báo cáo, CV, tài liệu hướng dẫn và minh chứng phúc khảo).
- **Giao dịch và đồng thời** tách thành 2 nhóm tranh chấp chính: đăng ký/xét duyệt (chỉ tiêu 1 đến 5 SV/đề tài, tối đa 1 đề tài/SV/đợt) và đánh giá (không ghi đè đầu điểm, chỉ tổng hợp khi đủ 100% thành viên hội đồng, kiểm tra xung đột lợi ích).
- **Giao tiếp hệ thống ngoài** tách làm 2 cụm trái ngược về chiều dữ liệu và độ đồng bộ: cụm Nhà trường (đồng bộ, chỉ đọc) và cụm Khoa (bất đồng bộ, ghi bền vững kèm retry).

### 1.3. Tổng hợp ánh xạ 7 cơ chế sang 6 subsystem và vai trò lớp `<<role>>`

| # | Cơ chế phân tích | Cơ chế thiết kế | Cơ chế cài đặt chính | Thành phần/Subsystem hiện thực |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Bảo mật** (`2.4.1`) | Authentication, Session Management, RBAC, Object-level Authorization, Intrusion Detection, File Validation, Malware Scanning, Secure File Storage | Spring Security, `BCrypt`, opaque token trên MySQL (`SessionTokenStore`), HTTPS/TLS 1.3, `@PreAuthorize`, `MultipartFile`, ClamAV (`clamd`) | Hạ tầng Spring Security + `FileSecurityAndStorageSystem` (`IFileSecurityAndStorageSystem`) |
| 2 | **Tính nhất quán** (`2.4.2`) | Relational Persistence, ORM, Data Access Layer, File Storage, Backup & Recovery | MySQL 8.x InnoDB, Spring Data JPA, Hibernate, Connector/J, HikariCP, 6 lớp `*DB`, `AttachmentMetadata`, `FileStorage`, full backup + binary log | Lớp tầng `Persistence` (`DBManager`, 6 `*DB`) + `BackupProcess` |
| 3 | **Giao dịch & đồng thời** (`2.4.3`) | Declarative Transaction Management, Pessimistic/Optimistic Locking, Unique Constraint, Idempotency, Transaction Isolation | `@Transactional`, `TransactionInterceptor`, `PlatformTransactionManager`, `SELECT ... FOR UPDATE`, `UNIQUE`, `StudentPeriodMembership`, `@Version` | Hạ tầng Spring Transaction + `ResearchTopicDB` + `EvaluationDB` + MySQL InnoDB |
| 4 | **Giao tiếp** (`2.4.4`) | Notification Service, Event-driven Processing, Transactional Outbox, Asynchronous Messaging | `NotificationSystem`, `NotificationRecipient`, `OutboxEvent` trên MySQL, `NotificationWorker`, SSE, Spring Mail | `NotificationSystem` (`INotificationSystem`) |
| 5 | **Tiến trình chạy ngầm** (`2.4.5`) | Scheduled Jobs, Persistent Task Execution, Recovery Mechanism | `BackgroundJobSchedulerSystem`, `ScheduledJob` (8 thuộc tính), Spring `TaskScheduler`, `@Scheduled`, `ScheduledJobHandler` | `BackgroundJobSchedulerSystem` (`IBackgroundJobSchedulerSystem`) |
| 6 | **Giao tiếp hệ thống ngoài** (`2.4.6`) | Subsystem Proxy, Adapter, RESTful API Integration, Persistent Retry | `UniversityDBSystem`, `FacultyManagementSystem`, Spring `RestClient`, JSON/HTTPS, `FacultySyncTask`, `FacultySyncWorker` | `UniversityDBSystem` (`IUniversityDBSystem`) + `FacultyManagementSystem` (`IFacultyManagementSystem`) |
| 7 | **Ghi nhật ký** (`2.4.7`) | Audit Logging, Append-only Records, Controlled Read Access | `AuditLogSystem`, `AuditEvent`, `AuditLogFilter`, JPA `INSERT`, DB grants (`INSERT`/`SELECT`), che điểm phía máy chủ | `AuditLogSystem` (`IAuditLogSystem`) + `AdminDB` |

**Hai câu hỏi nền tảng hay bị hỏi ngay từ bảng này:**

1. *Tại sao có 7 cơ chế phân tích nhưng chỉ có 6 subsystem?* Cơ chế phân tích là bài toán kỹ thuật xuyên suốt, còn subsystem là đơn vị đóng gói hành vi cụ thể; quan hệ giữa hai bên không bắt buộc 1-1. Hai cơ chế `Tính nhất quán` và `Giao dịch & đồng thời` được giải quyết bởi tầng `Persistence` và framework Spring/Hibernate/MySQL nên không cần tách subsystem riêng. Ngược lại, `Giao tiếp hệ thống ngoài` tách thành 2 subsystem (`UniversityDBSystem` và `FacultyManagementSystem`) vì khác hướng dữ liệu và chính sách lỗi; `Bảo mật` vừa dùng Spring Security vừa tách riêng `FileSecurityAndStorageSystem` cho tệp.
2. *Tại sao các khung nhìn tĩnh và động dùng 16 phần tử `<<role>>` màu vàng (`SecureClient`, `WebSecurity`, `SecuredOperation`, `FileClient`, `PersistencyClient`, `DBClass`, `PersistentClass`, `RecoveryOperator`, `TransactionClient`, `NotificationClient`, `NotificationDelivery`, `JobClient`, `ScheduledJobHandler`, `UniversityClient`, `FacultyClient`, `AuditClient`)?* Theo đúng tinh thần RUP và góp ý chấm bài khóa trước ("Cơ chế thiết kế cần được đặc tả như design patterns"), mỗi cơ chế được mô tả như một mẫu cộng tác tái sử dụng. Các ô `<<role>>` là vai trò tham số của mẫu; khi sang bước Use-Case Design, từng ca sử dụng sẽ gắn (bind) lớp thiết kế cụ thể vào các vai trò này.

### 1.4. Truy vết 10 quyết định tinh chỉnh đã chốt so với Report 1 và Report 2

| Mã | Mâu thuẫn/Thiếu sót ở Report 1 & 2 | Quyết định đã chốt trong tài liệu Cơ chế thiết kế |
| :-: | :--- | :--- |
| **R-01** | Report 1 nêu xác thực tập trung/API Trường; Report 2 UC 2.1 lại xác thực nội bộ bằng `passwordHash`. | Chốt xác thực trực tiếp trên `UserDB` (`BCrypt` `passwordHash`, toàn bộ tài khoản đã khởi tạo sẵn trong `UserDB`). `AuthenticationProvider` chỉ đọc `UserDB`, không gọi `IUniversityDBSystem`. `IUniversityDBSystem` chỉ còn 1 operation là `syncStudentAcademicInfo(studentCode)`. |
| **R-02** | Đặc tả ghi "khóa 20 phút (chờ 30 phút để thử lại)" sau 5 lần sai trong 5 phút. | Thống nhất 1 mốc duy nhất: khóa tạm thời **30 phút** (cấu hình động qua `SystemConfig`) khi sai 05 lần trong cửa sổ 05 phút. |
| **R-03** | `Phân tích kiến trúc` xếp quét tệp là bất đồng bộ; UC 2.6 quên quét tệp minh chứng phúc khảo. | Đổi sang quét mã độc **đồng bộ** trong `HttpRequestThread` qua `IFileSecurityAndStorageSystem` (`ClamAV/clamd`) để không phát hành tệp chưa quét; bắt buộc áp dụng cho đủ 4 client gồm cả `GradeAppealManager` (UC 2.6); ngưỡng dung lượng đọc động từ `SystemConfig` (5 MB CV, 50 MB loại khác). |
| **R-04** | Domain Model có 5 lớp con `{overlapping}` dưới `<<Abstract>> Account`, khó ánh xạ thẳng xuống RDBMS. | Chuẩn hóa thành mô hình RBAC đa vai trò `Account` - `AccountRole` (`UNIQUE(accountId, roleId)`) - `Role`. Thuộc tính học vụ SV nằm ở `StudentProfile`; thuộc tính nhân sự GV/Hội đồng/Trưởng khoa/Admin nằm ở hồ sơ mở rộng gắn theo `accountId`. |
| **R-05** | NFR 2.4 đòi ghi log 100% sự kiện trọng yếu nhưng Report 2 chỉ vẽ `AuditLog` ở 6/19 UC. | Gắn `IAuditLogSystem` phủ toàn bộ sự kiện nghiệp vụ và bảo mật trọng yếu (10/11 Manager và worker nền). |
| **R-06** | NFR 2.4 cho Admin xem `AuditLog` (có điểm trước/sau), nhưng RBAC 2.5.3 cấm Admin xem điểm. | Lưu điểm gốc nguyên vẹn trong `AuditLog` phục vụ thanh tra, nhưng `AuditLogSystem.retrieveAuditLogs()` gọi `-maskScoreForAdmin(logs)` che điểm trên bản sao detached/DTO trước khi trả cho Admin. |
| **R-07** | Report 2 UC 2.8 chỉ khóa `ResearchTopic`, để lọt race condition 2 đề tài cùng duyệt 1 SV và để entity gọi thẳng `Notification`. | Khóa theo thứ tự cố định `Account (SV) -> ResearchTopic` kết hợp `UNIQUE(studentId, periodId)` trên `StudentPeriodMembership`; chỉ Control/Service gọi `INotificationSystem`. |
| **R-08** | UC 2.11 nhắc cập nhật `finalDefenseScore` nhưng Domain Model gốc chưa có thuộc tính này. | Chính thức bổ sung `-finalDefenseScore : float` trên `ResearchTopic` (thể hiện ở Hình `2.4.3a` và Mục `2.4.3`), chỉ tính khi đủ 100% thành viên hội đồng đã chấm. |
| **R-09** | Domain Model dùng chuỗi `*Url` trực tiếp, dễ lộ URL công khai tới kho tệp. | Tách thực thể `AttachmentMetadata` (`fileId, storageKey, size, contentType, checksum, scanStatus, storageStatus, uploadedAt`) quản lý qua `AttachmentDB`, tải xuống qua máy chủ có kiểm tra quyền mức đối tượng. |
| **R-10 / R-12** | `Notification.isRead` nằm trên `Notification` lỗi khi broadcast; `AdminAndShiftManager` tự đóng ca gọi thẳng Khoa; UC 2.19 thiếu thu hồi token khi khóa TK. | Tách `NotificationRecipient` (`UNIQUE(notificationId, accountId)`, lưu `readAt`, `deliveryStatus`) + `OutboxEvent`; tách `ScheduledJobHandler` ở Business Services gọi `IFacultyManagementSystem` (không gọi ngược tầng Application); `UserAccountManager` thu hồi phiên qua `SessionTokenStore.revokeByAccountId()` và đóng SSE sau khi commit. |

---

## 2. Phân tích chi tiết 7 cơ chế thiết kế (Mục 2.4)

### 2.1. Cơ chế 1: Bảo mật (`2.4.1`, Hình `2.4.1a` đến `2.4.1e`)

#### a) Bài toán và NFR dẫn dắt
- Định danh đúng danh tính và vai trò đạt tối thiểu 99.99% trước khi cho phép thực hiện ca sử dụng (NFR 2.5.1).
- Không lưu mật khẩu văn bản thuần; toàn bộ lưu lượng qua HTTPS/TLS 1.3; phiên dùng token an toàn và tự hết hạn sau **30 phút không hoạt động** (NFR 2.5.2).
- Kiểm soát phân quyền 2 tầng: Ma trận RBAC 7 nhóm dữ liệu x 5 vai trò (NFR 2.5.3) và quyền sở hữu đối tượng cùng quyền riêng tư 99.999% (NFR 2.5.6: ẩn điểm nghiệm thu với SV trước `resultPublishDate`, ẩn GPA/SĐT với người không liên quan).
- Chống brute-force: sai **05 lần liên tiếp trong 05 phút** từ cùng IP/tài khoản thì khóa tạm **30 phút** và cảnh báo Admin trong vòng **01 phút**; chặn vượt quyền đạt 99.99% và cảnh báo trong 01 phút (NFR 2.5.5, R-02).
- Bảo vệ tệp: quét mã độc 100% tệp báo cáo, CV, tài liệu hướng dẫn và minh chứng khiếu nại; cập nhật chữ ký mã độc hằng ngày; chặn cứng `.exe, .bat, .sh, .vbs, .cmd, .msi`; giới hạn dung lượng động qua `SystemConfig` (5 MB CV, 50 MB loại khác); không lộ URL công khai (NFR 2.5.4, R-03, R-09).

#### b) Ánh xạ 3 mức và mẫu thiết kế liên hệ
- **Thiết kế:** Authentication, Session Management, RBAC, Object-level Authorization, Intrusion Detection, File Validation, Malware Scanning, Secure File Storage.
- **Cài đặt:** Spring Security (`SecurityFilterChain`, `AuthenticationProvider`, `UserDetailsService`, `BCryptPasswordEncoder`, `@PreAuthorize`), `SessionTokenStore` (opaque token lưu bảng phiên trên MySQL), cookie `Secure/HttpOnly/SameSite`, `Spring MultipartFile`, `ClamAV (clamd)`.
- **Liên hệ mẫu thiết kế:** `SecurityFilterChain` vận hành theo chuỗi bộ lọc (*Chain of Responsibility*); `@PreAuthorize` và lớp kiểm tra trước khi gọi nghiệp vụ áp dụng ý tưởng *Protection Proxy*; phân quyền theo mô hình *RBAC* kết hợp kiểm tra mức đối tượng.

#### c) Giải phẫu Khung nhìn Tĩnh (`Hình 2.4.1a` và `Hình 2.4.1d`)

**Cụm 1: Xác thực, Phiên và Phân quyền (`Hình 2.4.1a`)**

| Thành phần | Stereotype | Thuộc tính / Operation chính | Trách nhiệm |
| :--- | :--- | :--- | :--- |
| `SignInForm` | `<<boundary>>` | `+login() : void` | Nhận thông tin đăng nhập từ người dùng, gửi qua HTTPS đến `AuthenticationManager`. |
| `AuthenticationManager` | `<<control>>` | `+login(username, password) : String`<br>`+logout(token) : void`<br>`-checkTemporaryLock(username, ip) : boolean`<br>`-validateAccessEligibility() : boolean` | Điều phối đăng nhập/đăng xuất, kiểm tra khóa tạm theo tài khoản/IP, ủy quyền xác thực, tạo/thu hồi phiên và gọi ghi audit. |
| `AuthenticationProvider` | `<<Interface>>` | `+authenticate(authentication : Authentication) : Authentication` | Thành phần Spring Security dùng `UserDetailsService` và `BCrypt` tải `Account` từ `UserDB.findByUsername(username)` để đối chiếu `passwordHash` và trạng thái tài khoản. |
| `UserAccountManager` | `<<control>>` | `+lockAccount(accountId, reason) : void`<br>`+updateRoles(accountId, roles : List<Role>) : void` | Cập nhật trạng thái khóa hoặc danh sách vai trò vào `UserDB`; sau khi giao dịch commit, gọi ngay `SessionTokenStore.revokeByAccountId(accountId)` và báo `SSE Publisher` đóng các `SseEmitter` của tài khoản đó. |
| `SessionTokenStore` | `<<service>>` | `+createToken(accountId, roles) : String`<br>`+validate(token) : SessionContext`<br>`+revoke(token) : void`<br>`+revokeByAccountId(accountId) : void` | Thành phần tự thiết kế lưu phiên trên bảng MySQL kèm `lastAccessedAt` để giữ phiên qua lần khởi động lại ứng dụng và hiện thực *sliding idle timeout* 30 phút. |
| `UserDB` | `<<Persistence>>` | `+findByUsername(username) : Account`<br>`+saveLoginAttemptState(account) : void` | Truy vấn tài khoản kèm vai trò và lưu nguyên tử số lần sai/mốc khóa. |
| `Account` / `AccountRole` / `Role` | `<<entity>>` | `Account`: `accountId, username, passwordHash, status, failedLoginAttempts, failedWindowStart, lockedUntil`<br>`AccountRole`: `accountId, roleId` (`UNIQUE`)<br>`Role`: `roleId, roleName` | Quan hệ `Account 1 -- 0..* AccountRole 0..* -- 1 Role`. Cho phép 1 giảng viên đồng thời kiêm thành viên Hội đồng hoặc Trưởng khoa trên cùng 1 `accountId`. |
| `SecureClient` / `WebSecurity` / `SecuredOperation` | `<<role>>` | `WebSecurity`: `processRequest`, `establishSecurityContext`, `clearSecurityContext`<br>`SecuredOperation`: `execute`, `authorize`, `performBusinessOperation` | Mô hình hóa chuỗi xử lý mọi request đã đăng nhập qua `SecurityFilterChain` và phương thức nghiệp vụ có bảo vệ. |
| `IAuditLogSystem` | `<<Interface>>` | `+recordImmutableLog(event : AuditEvent) : AuditLog` | Ghi nhận toàn bộ sự kiện đăng nhập, khóa tạm, 401 và 403. |

**Cụm 2: Bảo mật và lưu trữ tệp đính kèm (`Hình 2.4.1d`)**
- `FileClient <<role>>` (`+submitAttachment`, `+downloadAttachment`) ánh xạ vào đúng 4 lớp điều khiển: `StudentProfileManager`, `ReportTrackingManager`, `TopicCatalogManager`, `GradeAppealManager`.
- `IFileSecurityAndStorageSystem <<Interface>>` và `FileSecurityAndStorageSystem <<subsystem>>`:
  - Công khai: `+uploadSecureAttachment(file : FileData, type : AttachmentType) : AttachmentMetadata` và `+retrieveAttachment(fileId : String) : FileData`.
  - Nội bộ: `-verifyFileExtensionAndSize(file, type)`, `-verifyObjectLevelAuthorization(fileId)`, `-scanMalware(stream) : boolean`, `-storeAttachment(file) : String`.
- Phụ thuộc: đọc ngưỡng dung lượng từ `SystemConfig.getValue(key)`, quét đồng bộ qua `ClamAV.scanStream(stream)`, lưu byte sạch vào `FileStorage.write(storageKey, data)` / `read(storageKey)`, lưu siêu dữ liệu `AttachmentMetadata` (`fileId, storageKey, size, contentType, checksum, scanStatus, storageStatus, uploadedAt`) qua `AttachmentDB` (`saveMetadata`, `findById`, `markUnavailable`), ghi nhật ký qua `IAuditLogSystem` và báo động mã độc cho Admin qua `INotificationSystem`.

#### d) Giải phẫu Khung nhìn Động (`Hình 2.4.1b`, `2.4.1c`, `2.4.1e`)

1. **Xác thực người dùng (`Hình 2.4.1b`):**
   - `User -> :SignInForm` (`1. login()`) -> `:AuthenticationManager` (`2. login(username, password) [HTTPS]`).
   - Bước `2.1`: `checkTemporaryLock(username, ip)` kiểm tra trạng thái khóa tạm theo cả tài khoản lẫn bộ đếm cửa sổ 5 phút theo IP/username. Nếu đang khóa, ghi `AuditEvent` bằng `REQUIRES_NEW` (`2.1.1`) và trả `AuthException` chung.
   - Bước `2.2`: Nếu không khóa, gọi `:AuthenticationProvider.authenticate(authentication)` -> `:UserDB.findByUsername(username)` nạp `Account` kèm `passwordHash`, `status`, `roles` để đối chiếu bằng `BCryptPasswordEncoder`.
   - **Nhánh xác thực thất bại** tách đôi rất rõ để chống lỗi kỹ thuật và chống lộ tài khoản (*account enumeration*):
     - *Tài khoản tồn tại nhưng sai mật khẩu:* gọi `2.2.2a saveLoginAttemptState(account)` cập nhật nguyên tử `failedLoginAttempts`, `failedWindowStart` và đặt `lockedUntil = now + 30 phút` nếu đạt 5 lần trong 5 phút, chạy trong **`Propagation.REQUIRES_NEW`** để chắc chắn commit kể cả khi `login()` ném ngoại lệ; sau đó ghi `2.2.3a recordImmutableLog(failedEvent) [REQUIRES_NEW]`.
     - *Tài khoản không tồn tại:* không gọi `saveLoginAttemptState(account)` vì không có bản ghi `Account`; chỉ gọi `2.2.2b incrementIpUsernameWindowCounter(username, ip)` (cửa sổ 5 phút, giới hạn IP khi đạt 5 lần) và ghi `2.2.3b recordImmutableLog(unauthenticatedEvent)` với `actorType = UNAUTHENTICATED` trong `REQUIRES_NEW`.
     - Cả hai nhánh đều trả thông báo lỗi xác thực chung, không tiết lộ username có tồn tại hay không.
   - **Nhánh xác thực thành công:** kiểm tra `2.3 validateAccessEligibility()`. Nếu tài khoản đang bị Admin khóa hoặc vô hiệu hóa thì ghi `deniedEvent [REQUIRES_NEW]` và từ chối. Nếu hợp lệ thì đặt lại bộ đếm thất bại (`2.4 saveLoginAttemptState(account)`), tạo phiên qua `2.5 SessionTokenStore.createToken(accountId, roles)` (trả `opaqueToken`, thiết lập cookie `Secure/HttpOnly/SameSite`, idle timeout 30 phút), ghi `2.6 recordImmutableLog(successEvent)` và trả về trình duyệt.

2. **Truy cập dữ liệu an toàn (`Hình 2.4.1c`):**
   - `:SecureClient -> :WebSecurity` (`1. processRequest(request) [HTTPS]`) -> `1.1 SessionTokenStore.validate(token)`.
   - Nếu phiên không hợp lệ hoặc hết hạn: ghi `1.4 recordImmutableLog(unauthEvent) [REQUIRES_NEW]` và trả `401 Unauthorized`.
   - Nếu phiên hợp lệ: gọi `1.2 establishSecurityContext(context)` -> `1.3 :SecuredOperation.execute(resourceId)` -> `1.3.1 authorize(context, resourceId)` kiểm tra cả `@PreAuthorize` (vai trò) và quyền mức đối tượng + trạng thái nghiệp vụ.
   - Nếu đủ quyền: chạy `1.3.2 performBusinessOperation()` và trả `200 OK`. Nếu thiếu quyền: ghi `1.3.3 recordImmutableLog(deniedEvent) [REQUIRES_NEW]` và ném `AccessDeniedException (403 Forbidden)`.
   - Bước `1.5 clearSecurityContext() [finally]` luôn chạy ở cuối yêu cầu để tránh rò rỉ ngữ cảnh bảo mật sang request sau trên cùng `HttpRequestThread` tái sử dụng trong pool.

3. **Bảo mật và lưu trữ tệp (`Hình 2.4.1e`, mảnh ghép `alt` chuẩn UML 2.5):**
   - **Nhánh 1 (Upload đồng bộ trên `HttpRequestThread`):** `1. uploadSecureAttachment(file, type)` -> `1.1 SystemConfig.getValue(maxSizeKey)` (5 MB CV / 50 MB loại khác) -> `1.2 verifyFileExtensionAndSize` (chặn `.exe/.bat/.sh/.vbs/.cmd/.msi`). Nếu sai định dạng/dung lượng trả `ValidationException`. Nếu hợp lệ, gọi `1.3 ClamAV.scanStream(stream)` đồng bộ:
     - Nếu `INFECTED` hoặc `ERROR` (scanner lỗi): ghi `1.3.1 recordImmutableLog(threatOrScanError) [REQUIRES_NEW]`, gửi cảnh báo Admin qua `1.3.2 INotificationSystem.broadcastNotification(...)`, ném `SecurityException` và tuyệt đối không lưu hay phát hành tệp.
     - Nếu `CLEAN`: ghi tệp vào `1.4 FileStorage.write(storageKey, data)`, lưu `1.5 AttachmentDB.saveMetadata(meta)` và `1.6 IAuditLogSystem.recordImmutableLog(uploadEvent)` trong cùng business TX; chỉ xác nhận thành công sau khi TX commit.
   - **Nhánh 2 (Retrieve, không lộ URL công khai):** `2. retrieveAttachment(fileId)` -> `2.1 verifyObjectLevelAuthorization(fileId)` -> `2.2 AttachmentDB.findById(fileId)`. Nếu đủ quyền và tệp vật lý tồn tại, đọc `2.3 FileStorage.read(storageKey)` trả `FileData`. Nếu tệp vật lý bị mất sau khi restore sự cố loại 2, gọi `2.4 AttachmentDB.markUnavailable(fileId)` và ném `FileUnavailableException`.

#### e) Lý do lựa chọn, đánh đổi và giới hạn cần nắm
- **Tại sao chọn opaque token lưu MySQL thay vì JWT stateless?** Hệ thống yêu cầu thu hồi phiên ngay lập tức khi đăng xuất, khi Admin khóa tài khoản hoặc đổi vai trò, và quản lý *sliding idle timeout* 30 phút. Opaque token phía máy chủ cho phép thu hồi tập trung bằng 1 lệnh cập nhật bảng phiên, không lộ thông tin vai trò trên trình duyệt và không cần thêm Redis trong phạm vi kiến trúc đơn tiến trình. Không khẳng định "JWT không thể thu hồi", mà giải thích rằng thu hồi JWT đòi hỏi thêm blacklist/token version phía máy chủ nên đánh mất lợi thế stateless ban đầu.
- **Tại sao tách heartbeat SSE khỏi `lastAccessedAt`?** Nếu gói tin giữ kết nối SSE (heartbeat) tự động gia hạn `lastAccessedAt`, tab trình duyệt mở để đó cả ngày sẽ không bao giờ hết phiên 30 phút, vi phạm NFR 2.5.2. Trước mỗi lần đẩy sự kiện SSE, máy chủ cũng kiểm tra phiên còn hiệu lực.
- **Tại sao quét mã độc đồng bộ thay vì bất đồng bộ như Report 2?** Quét bất đồng bộ tạo ra khoảng hở cho phép người khác tải tệp về trước khi quét xong hoặc làm phức tạp thêm trạng thái "đang cách ly" trên toàn bộ UI. NFR 5.2 cho phép độ trễ tải tệp tối đa 10 giây ở tải chuẩn nên quét đồng bộ qua `clamd` là an toàn hơn và đơn giản hóa vòng đời nghiệp vụ.
- **Giới hạn cần nhận thẳng thắn:**
  1. Tồn tại khoảng đua rất nhỏ giữa thời điểm commit khóa tài khoản/đổi vai trò và thời điểm thu hồi phiên/đóng SSE; các request đang dở trước đó sẽ không được gia hạn thêm hoặc bị chặn ở bước kiểm tra quyền kế tiếp.
  2. Nếu `FileStorage.write()` thành công nhưng giao dịch DB sau đó rollback, sẽ phát sinh tệp mồ côi trên ổ đĩa; cần tác vụ nền đối soát và dọn dẹp.

---

### 2.2. Cơ chế 2: Lưu trữ bền vững (`2.4.2`, Hình `2.4.2a` đến `2.4.2g`)

#### a) Bài toán và NFR dẫn dắt
- Quy mô dữ liệu: tối thiểu 10.000 SV, 500 GV, 300 đề tài/năm học, 100 GB tệp/năm học; `AuditLog` giữ tối thiểu 24 tháng; điểm và lịch sử nghiên cứu lưu lâu dài không xóa vật lý (NFR 2.4, 5.1).
- Độ bền và phục hồi (NFR 2.1.6, 2.1.7, 4):
  - Full backup DB lúc **02:00 hằng ngày**, sao lưu binary log chu kỳ **<= 15 phút**, sao lưu tệp **<= 24 giờ** tại kho độc lập miền sự cố.
  - **Sự cố loại 1** (lỗi ứng dụng/tiến trình, lưu trữ chính còn nguyên): **RPO = 0** cho mọi giao dịch đã xác nhận.
  - **Sự cố loại 2** (mất lưu trữ chính): **CSDL RPO <= 15 phút**, **Tệp RPO <= 24 giờ**, **RTO <= 02 giờ** cho dịch vụ cốt lõi.
  - Sau khôi phục phải đối soát toàn vẹn nghiệp vụ và checksum tệp; tệp thiếu đánh dấu `unavailable`.

#### b) Ánh xạ 3 mức và mẫu thiết kế liên hệ
- **Thiết kế:** Relational Persistence, Object-Relational Mapping (ORM), Data Access Layer, File Storage, Backup & Recovery.
- **Cài đặt:** MySQL 8.x InnoDB (`innodb_flush_log_at_trx_commit = 1`, `sync_binlog = 1`), Spring Data JPA, Hibernate ORM, MySQL Connector/J, HikariCP, `TransactionInterceptor` / `PlatformTransactionManager`, 6 lớp `*DB`, `AttachmentMetadata` + `FileStorage`, `mysqldump --single-transaction` + binary log.
- **Liên hệ mẫu thiết kế:** *Repository* (`JpaRepository` / các lớp `*DB`), *Data Mapper* (Hibernate ánh xạ object sang bảng quan hệ), *Unit of Work* (Persistence Context theo dõi thực thể và gom SQL khi flush).

#### c) Giải phẫu Khung nhìn Tĩnh (`Hình 2.4.2a`) và phân vùng 6 lớp Persistence

| Nhóm trong Hình `2.4.2a` | Thành phần & Operation chính | Ý nghĩa thiết kế |
| :--- | :--- | :--- |
| **Vai trò mẫu** | `PersistencyClient` (`accessData`), `DBClass` (`read`, `create`, `update`, `delete`), `PersistentClass` (`getId`), `RecoveryOperator` (`restartAppAndTriggerFallbackRecovery`, `reconcileBusinessIntegrityAndAttachmentChecksums`) | Mẫu cộng tác chung mà mọi lớp điều khiển và lớp Persistence bám theo. |
| **Lớp Persistence dự án** | `DBManager` (`supportDataAccess`), `AttachmentDB` (`<<bind>>` vào `DBClass`, tham chiếu `FileStorage` qua `storageKey`), đại diện cùng 5 lớp `*DB` còn lại | Phân vùng logic theo 6 gói con của Domain (bảng dưới). |
| **Hạ tầng ORM & TX** | `TransactionInterceptor` (`interceptTransactional`), `PlatformTransactionManager` (`getTransaction`, `commit`, `rollback`), `JpaRepository` (`findById`, `save`, `delete`, `bindRepositoryProxies`), `EntityManager` (`find`, `persist`, `remove`, `flush`), `DataSource` (`initializeConnectionPool`, `getConnection`) | Tách logic truy xuất khỏi mở/đóng kết nối JDBC; `EntityManager` gắn riêng theo giao dịch, tuyệt đối không dùng chung giữa nhiều luồng. |
| **Cụm khởi tạo & sao lưu** | `SpringBoot` (`initializePersistence`), `EntityManagerFactory` (`initializeJpaAndHibernate`, `createEntityManager`), `BackupProcess` (`runFullBackup`, `exportBinaryLogs`, `copyAttachmentFiles`), `BackupStorage` (`storeFullBackup`, `storeBinaryLogs`, `storeFileBackup`, `fetchLatestFullBackupAndBinlogs`), `FileStorage`, `MySQL` | Tách lịch sao lưu thành tiến trình độc lập khỏi vòng đời xử lý HTTP. |

**Bảng phân vùng 6 lớp `*DB` + 3 bảng kỹ thuật + 4 hợp đồng DTO/enum (không tạo bảng):**

| Thành phần | Các thực thể quản lý |
| :--- | :--- |
| `UserDB` | `Account`, `Role`, `AccountRole`, `StudentProfile` |
| `ResearchTopicDB` | `ResearchPeriod`, `RegistrationShift`, `ResearchTopic`, `TopicRegistration`, `ProgressReport`, `StudentPeriodMembership` |
| `EvaluationDB` | `CouncilAssignment`, `EvaluationRecord`, `GradeAppeal` |
| `InteractionDB` | `Appointment`, `Notification`, `NotificationRecipient` |
| `AdminDB` | `SystemErrorReport`, `AuditLog`, `SystemConfig` |
| `AttachmentDB` | `AttachmentMetadata` (tham chiếu nội dung vật lý trên `FileStorage` qua `storageKey`) |
| Bảng kỹ thuật MySQL | `ScheduledJob`, `FacultySyncTask`, `OutboxEvent` (bền vững bằng JPA/Hibernate) |
| Hợp đồng DTO/Enum | `FileData`, `AttachmentType`, `AuditEvent`, `AuditLogFilter` (không ánh xạ thành bảng) |

#### d) Giải phẫu 6 Khung nhìn Động (`Hình 2.4.2b` đến `2.4.2g`)
1. **Đọc dữ liệu (`2.4.2b`):** `:PersistencyClient -> :DBClass.read(id) -> :JpaRepository.findById(id) -> :EntityManager.find(type, id) -> :DataSource.getConnection() [HikariCP] -> :MySQL (SELECT)`. Nếu thực thể đã nằm trong Persistence Context của giao dịch hiện tại, Hibernate trả luôn bản đang quản lý mà không gửi lại `SELECT`.
2. **Tạo dữ liệu (`2.4.2c`):** `1. interceptTransactional() [@Transactional create(entity)]` -> `1.1 getTransaction(def)` (`BEGIN`) -> `1.2 DBClass.create(entity)` -> `JpaRepository.save()` -> `EntityManager.persist(entity)` (đưa vào Persistence Context). Khi nghiệp vụ xong, `1.3 commit(status)` gọi `1.3.1 EntityManager.flush()` để Hibernate sinh `INSERT` qua HikariCP xuống MySQL. Nếu flush thành công mới gọi `1.3.2 COMMIT`; nếu flush lỗi (vi phạm ràng buộc) hoặc nghiệp vụ ném ngoại lệ thì `ROLLBACK`.
3. **Cập nhật dữ liệu (`2.4.2d`):** Mở TX (`BEGIN`) -> `1.2 update(entity)` -> `findById(id)` nạp thực thể managed -> kiểm tra điều kiện nghiệp vụ và sửa thuộc tính trên thực thể managed -> `1.3 commit(status)` gọi `1.3.1 flush()` để Hibernate thực hiện **dirty checking** sinh câu lệnh `UPDATE` (kèm kiểm tra `@Version` nếu có) -> flush đạt mới `COMMIT`, xung đột phiên bản hoặc lỗi ràng buộc thì `ROLLBACK`.
4. **Xóa dữ liệu (`2.4.2e`):** Mở đầu bằng mảnh ghép `alt` kiểm tra chính sách lưu giữ:
   - Nhánh dữ liệu không cần bảo toàn lịch sử: mở TX -> `DBClass.delete()` -> `JpaRepository.delete()` -> `EntityManager.remove()` -> `flush()` sinh `DELETE` -> `COMMIT` (hoặc `ROLLBACK` nếu lỗi khóa ngoại).
   - Nhánh dữ liệu học thuật/điểm lịch sử/`AuditLog`: từ chối xóa vật lý hoặc chuyển trạng thái mềm.
5. **Khởi tạo hạ tầng (`2.4.2f`):** `SpringBoot` khởi động theo đúng 4 bước: `1. DataSource.initializeConnectionPool(config) [HikariCP]` -> `2. EntityManagerFactory.initializeJpaAndHibernate(dataSource)` (kèm `2.1 getConnection()` kiểm tra pool) -> `3. JpaRepository.bindRepositoryProxies(emf)` (liên kết `createEntityManager`) -> `4. initializePersistence() complete`.
6. **Sao lưu và phục hồi (`2.4.2g`, chuẩn UML 2.5 `loop` + `opt` + `alt`):**
   - `loop [Scheduled Backup (Independent Schedule)]`: `BackupProcess` chạy `1. mysqldump --single-transaction [02:00 daily]` lưu vào `BackupStorage`, `2. flush & archive binary logs [<= 15 min]` lưu vào `BackupStorage`, và `3. copyAttachmentFiles() [<= 24 h]` từ `FileStorage` sang `BackupStorage`.
   - `opt [Disaster & Crash Recovery]`:
     - Nhánh *Sự cố loại 1 (lưu trữ nguyên vẹn, RPO = 0)*: `RecoveryOperator` kiểm tra `4a. InnoDB crash recovery check` xác nhận các giao dịch đã commit còn nguyên, sau đó chạy `4a.1 restartAppAndTriggerFallbackRecovery()`.
     - Nhánh *Sự cố loại 2 (mất lưu trữ chính, DB RPO <= 15m, File RPO <= 24h, RTO <= 2h)*: `4b. fetchLatestFullBackupAndBinlogs()` -> `4b.1 restore full backup & replay binary logs` lên MySQL -> `4b.2 restoreFileStorage()`.
   - Cuối cả hai nhánh phục hồi đều bắt buộc chạy `5. reconcileBusinessIntegrityAndAttachmentChecksums()` kiểm tra lại chỉ tiêu đề tài, `StudentPeriodMembership`, đầu điểm, công việc nền dở dang và checksum tệp (đánh dấu `unavailable` nếu tệp bị thiếu).

#### e) Lý do lựa chọn, đánh đổi và điểm dễ bị hỏi sâu
- **Tại sao dùng MySQL InnoDB + ORM thay vì NoSQL hay JDBC thuần?** Dữ liệu NCKH mang cấu trúc quan hệ chặt (20 thực thể, khóa ngoại nhiều tầng, `UNIQUE`, giao dịch ACID, tìm kiếm lọc đa tiêu chí). InnoDB đáp ứng giao dịch, khóa mức dòng và khôi phục crash recovery; Spring Data JPA/Hibernate giảm mã lặp CRUD nhưng bên dưới vẫn chạy JDBC (`Connector/J`) và HikariCP.
- **Tại sao tách 6 lớp `*DB` nhưng chỉ triển khai 1 máy chủ MySQL?** Sáu lớp `*DB` là phân vùng truy xuất logic theo miền nghiệp vụ để giảm phụ thuộc chéo và dễ bảo trì, không đồng nghĩa 6 cơ sở dữ liệu vật lý.
- **Phân biệt `flush()` và `commit()`:** `flush()` đồng bộ thay đổi từ Persistence Context thành câu lệnh SQL (`INSERT`/`UPDATE`/`DELETE`) gửi xuống MySQL trong phạm vi giao dịch đang mở, nhưng dữ liệu vẫn chưa chốt và hoàn toàn rollback được. `commit()` mới xác nhận bền vững giao dịch. Lưu ý thêm: Hibernate có thể tự động flush sớm trước khi chạy truy vấn JPQL/SQL để bảo đảm kết quả nhất quán, không phải lúc nào cũng đợi đến cuối giao dịch.
- **Tại sao không lưu tệp vào cột BLOB trong MySQL?** Với tốc độ tăng tối thiểu 100 GB/năm học, lưu BLOB làm phình dung lượng DB, làm chậm `mysqldump --single-transaction`, tăng tải bộ nhớ đệm InnoDB và kéo dài RTO. Tách tệp ra `FileStorage` và chỉ lưu `AttachmentMetadata` trong MySQL giúp DB gọn nhẹ, sao lưu nhanh và vẫn kiểm soát chặt quyền truy cập.

---

### 2.3. Cơ chế 3: Quản lý giao dịch và đồng thời (`2.4.3`, Hình `2.4.3a` đến `2.4.3d`)

#### a) Bài toán và NFR dẫn dắt
- Trần chỉ tiêu 01 đến 05 SV/đề tài tuyệt đối không được vượt ngay cả khi nhiều yêu cầu duyệt chạy song song (NFR 2.1.1).
- Khi đủ trần, tự động chuyển đề tài sang `FULL_QUOTA` và từ chối mọi đơn chờ còn lại của đề tài (NFR 2.1.2).
- Mỗi SV chỉ được tham gia tối đa 01 đề tài/đợt; khi trúng tuyển 1 đề tài, tự động hủy mọi đơn chờ khác của SV đó trong cùng đợt (NFR 2.1.3).
- Chống nhấn đúp khi đăng ký hoặc nộp báo cáo (NFR 2.1.4).
- Nhiều thành viên hội đồng chấm điểm đồng thời không ghi đè nhau; chỉ tính điểm trung bình `finalDefenseScore` khi đủ 100% thành viên phân công đã chấm; ẩn điểm với SV trước `resultPublishDate` (NFR 2.1.5, 2.5.6).
- Tải cao điểm đạt tối thiểu 500 CCU và 100 giao dịch đăng ký/xét duyệt mỗi phút (NFR 5.1, 5.3).

#### b) Ánh xạ 3 mức và bộ 6 kỹ thuật phối hợp

| Kỹ thuật | Vai trò cụ thể |
| :--- | :--- |
| `@Transactional` (`TransactionInterceptor` + `PlatformTransactionManager`) | Định nghĩa ranh giới nguyên tử (ACID): mọi bước nghiệp vụ, `AuditLog` và `OutboxEvent` cùng commit hoặc cùng rollback. |
| **Pessimistic Locking** (`SELECT ... FOR UPDATE` / `LockModeType.PESSIMISTIC_WRITE`) | Tuần tự hóa các giao dịch tranh chấp trực tiếp trên cùng tài nguyên nóng (duyệt chỉ tiêu cuối, tổng hợp điểm khi đạt 100%, hủy phân công/đóng ca). |
| **Optimistic Locking** (`@Version` trên `EvaluationRecord`) | Chống ghi đè lỗi thời (*lost update*) khi cập nhật điểm quá trình hoặc phiếu điểm chưa chốt (`isFinalized = false`) vốn ít tranh chấp hơn. |
| **Unique Constraint** (`UNIQUE`) | Hàng rào độc lập ở tầng CSDL: `UNIQUE(studentId, periodId)` trên `StudentPeriodMembership`, `UNIQUE(round, topicId, evaluatorId)` trên `EvaluationRecord`. |
| **Idempotency key** | Chống xử lý lặp do nhấn đúp hoặc mạng gửi lại khi đăng ký/nộp báo cáo (trả kết quả cũ thay vì tạo bản ghi trùng, nhưng không chặn lần nộp hợp lệ mới). |
| **Locking Read dưới mức cô lập `REPEATABLE READ`** | Bắt buộc đọc lại trạng thái hiện hành trực tiếp từ CSDL bằng truy vấn có khóa thay vì dựa vào snapshot cũ hay thực thể đã nạp sẵn trong Hibernate Persistence Context. |

#### c) Giải phẫu Khung nhìn Tĩnh (`Hình 2.4.3a`)
- `TransactionClient <<role>>` (`+executeOperation() : void`, `-retryInNewTransaction(boundedAttempts : int) : void`) gọi qua `@Transactional` tới `TransactionInterceptor <<framework>>` (`+intercept() : Object`), ủy quyền cho `PlatformTransactionManager <<Interface>>` (`getTransaction`, `commit`, `rollback`) và gọi xuống `DBClass <<role>>` (`+executeProtectedWork() : Object`).
- Hai lớp Persistence trọng điểm gắn (`<<bind>>`) vào `DBClass`:
  - `ResearchTopicDB`: `+lockStudentAndTopic(studentId, topicId) : ResearchTopic` (thực thi `SELECT ... FOR UPDATE` theo thứ tự cố định `Account (SV) -> ResearchTopic`) và `+saveMembership(m : StudentPeriodMembership) : void` (cưỡng chế `UNIQUE(studentId, periodId)`). Quản lý `ResearchTopic` (`topicCode, maxQuota, currentApprovedStudents, finalDefenseScore, status`) và `StudentPeriodMembership` (`studentId, periodId, topicId`).
  - `EvaluationDB`: `+lockEvaluationRound(topicId) : EvaluationState` và `+saveScoreWithVersionCheck(r : EvaluationRecord) : void`. Quản lý `EvaluationRecord` (`recordId, score, isFinalized, version`) kèm ràng buộc `@Version` và `UNIQUE(round, topicId, evaluatorId)`.

#### d) Giải phẫu 3 Khung nhìn Động (`Hình 2.4.3b`, `2.4.3c`, `2.4.3d`)

1. **Kích hoạt giao dịch chuẩn (`Hình 2.4.3b`):**
   - `TransactionClient` gọi `intercept() [@Transactional executeOperation()]` -> `1.1 PlatformTransactionManager.getTransaction(definition)` -> `1.1.1 MySQL BEGIN`.
   - `1.2 DBClass.executeProtectedWork()` -> `1.2.1 MySQL read / SELECT ... FOR UPDATE / write`.
   - `alt`: nếu kiểm tra và ghi thành công -> `1.3 commit(txStatus)` -> `1.3.1 COMMIT`; nếu có lỗi nghiệp vụ, vi phạm ràng buộc hoặc deadlock -> `1.3 rollback(txStatus)` -> `1.3.1 ROLLBACK`.
   - `opt [Retryable error (e.g., InnoDB deadlock)]`: `TransactionClient` thực hiện `2. retryInNewTransaction(boundedAttempts)` bên ngoài giao dịch đã rollback (chỉ retry có giới hạn trong giao dịch mới).

2. **Xét duyệt đồng thời hai sinh viên tranh vị trí cuối (`Hình 2.4.3c`):**
   - Hai yêu cầu `reqA` và `reqB` (`TopicRegistrationManager`) cùng duyệt `studentA` và `studentB` vào vị trí cuối (`4/5`) của một `ResearchTopic`.
   - `reqA` gọi `1. lockStudentAndTopic(studentA, topicId)` -> MySQL khóa `Account(A)` rồi khóa `ResearchTopic` (`locksAcquired TX A`), đọc hiện trạng `remainingQuota = 1`.
   - `reqB` gọi `2. lockStudentAndTopic(studentB, topicId)` -> khóa `Account(B)` xong phải **chờ khóa dòng `ResearchTopic`** đang do TX A giữ.
   - TX A thực hiện `1.2 saveMembership(membershipA)` trong cùng TX: `INSERT StudentPeriodMembership` (kiểm tra `UNIQUE`), cập nhật `currentApprovedStudents = maxQuota`, chuyển `ResearchTopic` sang `FULL_QUOTA`, hủy các đơn chờ khác của `studentA` trong đợt, từ chối các đơn chờ còn lại của đề tài, ghi `AuditLog` và `OutboxEvent` rồi `COMMIT TX A`.
   - Ngay khi TX A commit và nhả khóa, TX B nhận khóa dòng `ResearchTopic`, đọc trạng thái mới nhất thấy `status = FULL_QUOTA, remainingQuota = 0` -> ném `QuotaExceededException` -> `ROLLBACK TX B`.

3. **Nhập điểm nghiệm thu đồng thời (`Hình 2.4.3d`):**
   - Hai thành viên hội đồng cuối cùng (`reqA`, `reqB` qua `CouncilEvaluationManager`) nộp điểm song song cho cùng đề tài.
   - `reqA` gọi `1. EvaluationDB.lockEvaluationRound(topicId)` -> khóa bản ghi điều phối lượt đánh giá -> `1.2 saveScoreWithVersionCheck(recordA)` (`INSERT/UPDATE EvaluationRecord(A)` kèm `UNIQUE` + `@Version`, ghi `AuditLog`) -> `1.2.2` đếm số thành viên đã chấm thấy `< 100%` nên chưa tổng hợp -> `COMMIT TX A`.
   - `reqB` nhận khóa sau khi TX A commit -> đọc `latest EvaluationState` -> `2.2 saveScoreWithVersionCheck(recordB)` -> `2.2.2` đếm thấy đủ **100%** thành viên được phân công -> `2.2.3 UPDATE finalDefenseScore & Topic(EVALUATED)` (có thể ghi thêm `OutboxEvent` nội bộ báo cho Trưởng khoa) -> `COMMIT TX B`.
   - Ghi chú quan trọng trên biểu đồ: điểm vẫn **ẩn với sinh viên cho tới `resultPublishDate`** (NFR 2.5.6); nếu sau này có phúc khảo thì tạo `EvaluationRecord` mới chứ không sửa đè bản ghi cũ.

#### e) Lý do lựa chọn, bẫy kỹ thuật và câu trả lời phản biện
- **Tại sao có `SELECT ... FOR UPDATE` rồi vẫn cần `UNIQUE` và phải khóa theo thứ tự `Account (SV) -> ResearchTopic`?**
  - Khóa `ResearchTopic` chỉ chặn 2 người cùng duyệt vào 1 đề tài; nó không chặn được tình huống GVHD 1 duyệt SV X vào Đề tài 1 cùng lúc GVHD 2 duyệt chính SV X vào Đề tài 2. Vì thế phải khóa bản ghi ổn định `Account(SV)` trước rồi mới khóa `ResearchTopic`, cộng thêm `UNIQUE(studentId, periodId)` làm lớp bảo vệ cuối ở tầng CSDL.
  - Thứ tự khóa nhất quán (`Account -> ResearchTopic`) và yêu cầu các luồng liên quan (hủy phân công, đóng ca, đổi chỉ tiêu) dùng cùng giao thức khóa giúp **giảm mạnh nguy cơ deadlock**, chứ không loại bỏ 100% deadlock ở tầng InnoDB (ví dụ gap lock/index lock). Vì vậy vẫn phải có cơ chế rollback và retry có giới hạn trong giao dịch mới.
- **Tại sao không dùng `@Version` cho bài toán tranh vị trí cuối lúc mở ca đăng ký?** Lúc cao điểm (500 CCU), tranh chấp cao trên cùng 1 đề tài hot nếu dùng Optimistic Locking sẽ gây tỷ lệ rollback/retry hàng loạt (thundering herd). Pessimistic Locking (`SELECT ... FOR UPDATE`) tuần tự hóa gọn hơn cho tài nguyên tranh chấp cao, còn `@Version` hợp với bài toán sửa điểm chưa chốt vốn ít tranh chấp.
- **Cẩn trọng khi bảo vệ về `@Transactional`:**
  1. Mặc định Spring `@Transactional` chỉ tự rollback với `RuntimeException`/`Error`, không rollback với checked exception nếu không cấu hình `rollbackFor`.
  2. Gọi nội bộ giữa hai phương thức trong cùng một bean (*self-invocation*) sẽ bỏ qua Spring AOP proxy nên `@Transactional` không có tác dụng.
  3. Tuyệt đối không gửi Email hay gọi REST API bên ngoài trong khi đang giữ khóa nghiệp vụ, vì độ trễ mạng kéo dài thời gian giữ khóa và gây nghẽn connection pool.

---

### 2.4. Cơ chế 4: Giao tiếp (`2.4.4`, Hình `2.4.4a` và `2.4.4b`)

#### a) Bài toán và NFR dẫn dắt
- Thông báo thời gian thực trên giao diện Web đạt độ trễ **< 1.0 giây** ở tải chuẩn 100 đến 150 CCU (NFR 5.2).
- Gửi Email bất đồng bộ qua hệ thống Email (NFR 2.2.3, 2.3.3).
- Hỗ trợ gửi 1 người, gửi hàng loạt (broadcast) cho tối đa hàng trăm người mà vẫn theo dõi trạng thái đọc (`readAt`) và trạng thái gửi riêng cho từng người nhận (`R-10`).
- Hỗ trợ Admin thu hồi thông báo chung (UC 3.26), không mất thông báo khi ứng dụng gặp sự cố giữa chừng và không phát thông báo ma nếu giao dịch nghiệp vụ rollback.

#### b) Ánh xạ 3 mức và mẫu thiết kế liên hệ
- **Thiết kế:** Notification Service, Event-driven Processing, Transactional Outbox, Asynchronous Messaging.
- **Cài đặt:** `NotificationSystem`, `NotificationRecipient`, `OutboxEvent` trên MySQL, `NotificationWorker` (chạy trên `AsyncWorkerThread`), SSE (`SseEmitter` trên Spring Web MVC), Spring Mail (`JavaMailSender`).
- **Liên hệ mẫu thiết kế:** *Transactional Outbox* (giải quyết bài toán Dual-Write giữa DB và kênh thông báo) kết hợp *Producer-Consumer* (nghiệp vụ tạo `OutboxEvent`, `NotificationWorker` lấy và phân phối).

#### c) Giải phẫu Khung nhìn Tĩnh (`Hình 2.4.4a`)
- `NotificationClient <<role>>` (`+executeNotifiedAction()`) đại diện cho các lớp Manager/Service phát thông báo (ví dụ `TopicCatalogManager` báo Hội đồng khi có đề tài mới, `CouncilEvaluationManager` báo kết quả duyệt đề tài, `TopicRegistrationManager`, `ReportTrackingManager`, `AppointmentCoordinator`, `AuditLogSystem`, `ScheduledJobHandler`).
- `INotificationSystem <<Interface>>` do `NotificationSystem <<subsystem proxy>>` hiện thực, gồm 4 operation:
  - `+sendUserNotification(recipient : Account, notification : Notification) : void`
  - `+broadcastNotification(recipients : List<Account>, notification : Notification) : void` *(lưu ý độ lệch nhỏ trên Hình 2.4.4a ghi `: boolean`, xem Mục 5)*
  - `+revokeNotification(notification : Notification) : boolean`
  - `+markAsRead(recipient : Account, notification : Notification) : void`
- `InteractionDB <<Persistence>>` quản lý `Notification` (`notificationId, title, content, isRevoked, sentAt`) `1 ◆-- 0..*` `NotificationRecipient` (`notificationId, accountId, readAt, deliveryStatus`, kèm `UNIQUE(notificationId, accountId)`):
  - `saveNotificationAndRecipients(notification, recipients)`
  - `checkRevokedAndRecipientStatus(notificationId, accountId) : boolean`
  - `recordDeliveryStatus(notificationId, accountId, status)`
  - `markRecipientRead(notificationId, accountId)`
  - `markRevoked(notificationId)`
- `OutboxEvent <<entity>>` (`eventId, notificationId, accountId, payload, status, retryCount, nextRetryAt`) với các thao tác `stageOutboxEvent`, `claimCommittedAtomically`, `markCompleted`, `updateRetryCountAndNextRetryAt`, `markSkippedOrFinalized`.
- `NotificationWorker <<worker>>` (`+pollAndDispatchOutbox()`) nhận việc nguyên tử từ `OutboxEvent`, kiểm tra trạng thái thu hồi qua `InteractionDB`, và phân phối qua `NotificationDelivery <<role>>` (`+deliver(channel, event) : DeliveryResult`) bằng SSE hoặc Spring Mail.

#### d) Giải phẫu Khung nhìn Động (`Hình 2.4.4b`, chuẩn UML 2.5)
- **Giai đoạn 1 (Trong giao dịch nghiệp vụ trên `HttpRequestThread` hoặc `AsyncWorkerThread`):**
  - `1. NotificationClient -> NotificationSystem`: gọi `sendUserNotification` hoặc `broadcastNotification`.
  - `2. InteractionDB.saveNotificationAndRecipients(notification, recipients)` lưu nội dung và danh sách người nhận.
  - `4. OutboxEvent.stageOutboxEvent(notificationId, accountId, payload, PENDING)` ghi bản ghi chờ gửi **trong cùng giao dịch nghiệp vụ** rồi trả về (`6. staged, not yet delivered`).
- **Giai đoạn 2 (`alt`: kết quả giao dịch nghiệp vụ):**
  - *Nếu giao dịch nghiệp vụ ROLLBACK:* cả `Notification`, `NotificationRecipient` và `OutboxEvent` đều bị hủy theo, tuyệt đối không có thông báo nào bị gửi nhầm.
  - *Nếu giao dịch nghiệp vụ COMMIT:* `NotificationWorker` trên `AsyncWorkerThread` (không giữ khóa nghiệp vụ) chạy `7. pollAndDispatchOutbox()` -> `8. claimCommittedAtomically()` -> `10. InteractionDB.checkRevokedAndRecipientStatus(notificationId, accountId)`.
    - Nếu chưa thu hồi và đang chờ: gọi `12. NotificationDelivery.deliver(channel [SSE / Email], event)`. Thành công -> `14. recordDeliveryStatus(..., DELIVERED)` và `16. markCompleted(eventId)`. Lỗi tạm thời (ví dụ lỗi SMTP) -> `18. updateRetryCountAndNextRetryAt(eventId, retryCount + 1, nextRetryAt)`.
    - Nếu đã thu hồi (`isRevoked = true`) hoặc đã hoàn tất -> `20. markSkippedOrFinalized(eventId)`.
- **Phục hồi khi khởi động lại:** Khi ứng dụng khởi động lại sau sự cố (JVM cũ đã dừng hẳn), cơ chế phục hồi khởi động của `NotificationSystem` đặt lại các bản ghi `OutboxEvent` đang dở dang ở trạng thái `RUNNING` về trạng thái sẵn sàng để tiếp tục phân phối kèm kiểm soát chống trùng.
- **Thu hồi và đánh dấu đã đọc:** `markAsRead()` xác minh `recipient` khớp tài khoản đang đăng nhập rồi cập nhật `readAt` của đúng `NotificationRecipient`. `revokeNotification()` đặt `isRevoked = true` để ẩn ngay trên Web và bỏ qua các `OutboxEvent` chưa gửi, nhưng **không cam kết thu hồi Email đã rời máy chủ SMTP**.

#### e) Lý do lựa chọn, đánh đổi và giới hạn thực tế
- **Tại sao phải dùng Transactional Outbox?** Nếu gửi Email/SSE *trước khi commit*, người dùng có thể nhận thông báo "Đã duyệt" dù giao dịch DB sau đó bị rollback. Nếu *commit xong mới gửi trực tiếp*, tiến trình sập giữa hai bước sẽ làm mất vĩnh viễn thông báo. Transactional Outbox dùng chung 1 giao dịch ACID trên MySQL cho cả nghiệp vụ lẫn `OutboxEvent`, loại bỏ bài toán Dual-Write.
- **Tại sao chọn SSE thay vì WebSocket, và Outbox trên MySQL thay vì Kafka/RabbitMQ?** Thông báo Web chỉ cần đẩy một chiều từ máy chủ xuống trình duyệt (mọi thao tác gửi lệnh từ trình duyệt vẫn là HTTP/HTTPS chuẩn); SSE chạy ngay trên HTTPS và Spring Web MVC, gọn nhẹ hơn WebSocket và không cần hạ tầng broker riêng. Với quy mô 500 CCU và triển khai đơn tiến trình Docker trong phạm vi đồ án, bảng `OutboxEvent` trên MySQL đủ đáp ứng mà không tăng độ phức tạp vận hành của Kafka/RabbitMQ.
- **Giới hạn cần nêu rõ khi phản biện:**
  1. Outbox **không bảo đảm gửi Email đúng một lần (exactly-once)** mà theo ngữ nghĩa **ít nhất một lần (at-least-once)**: nếu máy chủ SMTP đã nhận thư nhưng worker gặp sự cố trước khi kịp cập nhật `COMPLETED`, lần retry có thể gửi trùng.
  2. SSE không phải hàng đợi bền vững; khi trình duyệt mất kết nối và kết nối lại (reconnect), client phải truy vấn bù các thông báo chưa đọc từ dữ liệu bền vững trong MySQL.

---

### 2.5. Cơ chế 5: Tiến trình chạy ngầm (`2.4.5`, Hình `2.4.5a` và `2.4.5b`)

#### a) Bài toán và NFR dẫn dắt
- Tự động đóng/mở cổng các giai đoạn của đợt NCKH (đề xuất, đăng ký, nộp báo cáo, phúc khảo 07 ngày làm việc tính từ `resultPublishDate`) trong vòng **<= 01 phút** (NFR 2.3.1, 2.2.4).
- Tự động gắn nhãn `Chưa nộp` / `Nộp trễ hạn` ngay sau hạn nộp báo cáo định kỳ (NFR 2.3.2).
- Tự động nhắc lịch hẹn đã xác nhận **trước 30 phút** qua Web và Email cho SV và GVHD (NFR 2.3.3).
- Tự động kích hoạt đóng ca đăng ký và đẩy danh sách sang Khoa trong vòng **<= 05 phút** (NFR 2.3.4).
- Khi hệ thống khởi động lại sau sự cố hạ tầng, phải tự động quét và xử lý bù **100%** tác vụ đến hạn bị lỡ (NFR 2.3.5).

#### b) Ánh xạ 3 mức và mẫu thiết kế liên hệ
- **Thiết kế:** Scheduled Jobs, Persistent Task Execution, Recovery Mechanism.
- **Cài đặt:** `BackgroundJobSchedulerSystem`, bảng thực thể kỹ thuật `ScheduledJob` trên MySQL, Spring `TaskScheduler` (`@Scheduled`), `ScheduledJobHandler` chạy trên `AsyncWorkerThread`.
- **Liên hệ mẫu thiết kế:** *Scheduler-Worker* kết hợp lập lịch bền vững (Persistent Scheduled Job) và phiên bản hóa lịch (`scheduleVersion`).

#### c) Giải phẫu Khung nhìn Tĩnh (`Hình 2.4.5a`) và bảng 6 operation công khai

| Operation công khai trên `IBackgroundJobSchedulerSystem` | Lớp gọi chính (`JobClient`) | Trách nhiệm & quy tắc xử lý |
| :--- | :--- | :--- |
| `schedulePhaseGateJobs(period : ResearchPeriod) : void` | `ScheduleAndCouncilManager` | Lập lịch mở/đóng cổng các giai đoạn trong <= 01 phút, gồm cả hạn phúc khảo 07 ngày làm việc tính từ `resultPublishDate`. |
| `scheduleShiftJobs(shift : RegistrationShift) : void` | `RegistrationShiftManager` | Lập lịch mở/đóng ca đăng ký. Khi chỉnh sửa giờ hoặc hủy ca, tăng `scheduleVersion` để vô hiệu hóa job cũ (hủy ca thì không tạo job mới). |
| `scheduleAppointmentReminder(appointment : Appointment) : void` | `AppointmentCoordinator` | Lập lịch nhắc hẹn trước 30 phút cho SV và GVHD. |
| `cancelAppointmentReminder(appointment : Appointment) : void` | `AppointmentCoordinator` | Hủy hoặc vô hiệu hóa job nhắc hẹn cũ qua `scheduleVersion` khi lịch hẹn bị hủy/đổi giờ. |
| `scheduleReportDeadlineJob(period : ResearchPeriod) : void` | `ScheduleAndCouncilManager` | Lập lịch kiểm tra hạn nộp báo cáo tiến độ của đợt; khi đến hạn chạy thao tác nội bộ `-markOverdueReports(periodId)`. |
| `executeFallbackRecovery() : void` | `SpringBoot` (`onStartup`) | Quét và phục hồi 100% công việc đến hạn bị lỡ hoặc bị gián đoạn ở trạng thái `RUNNING` khi ứng dụng khởi động lại. |

**Cấu trúc 8 thuộc tính của `ScheduledJob`:** `jobId`, `jobType`, `targetId`, `scheduledAt`, `status`, `retryCount`, `nextRetryAt`, `scheduleVersion`. Các thao tác trên thực thể gồm `persist`, `resetInterruptedOrMissedDueJobs`, `findDueJobs`, `atomicClaim`, `updateStatus`, `saveRetryState`.

**Nguyên tắc phân tầng bất biến trên Hình `2.4.5a`:** `ScheduledJobHandler <<role>>` (`execute`, `-verifyTargetStateAndVersion`, `-applyBusinessStateChange`) là dịch vụ nghiệp vụ dùng chung nằm ở tầng **Business Services**, truy cập thẳng Persistence và gọi `INotificationSystem`, `IFacultyManagementSystem`, `IAuditLogSystem`. Nó **tuyệt đối không gọi ngược lên các Manager ở tầng Application**, tránh phá vỡ kiến trúc phân tầng một chiều và tránh phụ thuộc ngữ cảnh HTTP/SecurityContext của người dùng.

#### d) Giải phẫu Khung nhìn Động (`Hình 2.4.5b`, ví dụ đại diện `scheduleShiftJobs(shift)`)
1. **Đăng ký / cập nhật lịch (trên `HttpRequestThread`, trong Business TX):**
   - `1. JobClient -> BackgroundJobSchedulerSystem.scheduleShiftJobs(shift)` -> `1.1 ScheduledJob.persist(jobType, targetId, scheduledAt, scheduleVersion) [via JPA]`. Công việc chỉ được `TaskScheduler` nhìn thấy sau khi giao dịch nghiệp vụ commit; nếu rollback thì không có job nào được lập lịch.
2. **Phục hồi khi khởi động lại (`opt [Application Restart]`):**
   - `2. SpringBoot -> BackgroundJobSchedulerSystem.executeFallbackRecovery()` -> `2.1 ScheduledJob.resetInterruptedOrMissedDueJobs()` đặt lại các job bị gián đoạn ở trạng thái `RUNNING` (khi tiến trình JVM cũ đã dừng hẳn) về `PENDING` và đưa các job quá hạn chưa chạy vào hàng đợi thực thi bù.
3. **Vòng lặp quét và thực thi định kỳ (`loop [Periodic Due-Job Poll]` trên `TaskSchedulerThread` -> `AsyncWorkerThread`):**
   - `3. TaskScheduler.pollDueJobs()` -> `3.1 ScheduledJob.findDueJobs(now)`.
   - Với mỗi `dueJob`, điều phối `3.2 ScheduledJobHandler.execute(job)` sang `AsyncWorkerThread`.
   - `3.2.1 atomicClaim(PENDING -> RUNNING)`: giành quyền xử lý nguyên tử (nếu worker khác đã nhận thì bỏ qua).
   - `3.2.2 verifyTargetStateAndVersion(job)`: đọc lại thực thể mục tiêu từ CSDL và đối chiếu `scheduleVersion` **trong cùng giao thức khóa bi quan hoặc câu lệnh cập nhật có điều kiện (`WHERE id = ? AND schedule_version = ?`)** để loại trừ race condition với thao tác hủy/đổi lịch đồng thời.
     - Nếu đối tượng đã hủy hoặc `scheduleVersion` lỗi thời: `3.2.3a updateStatus(SKIPPED)`.
     - Nếu hợp lệ (trong business TX mới): `3.2.3b applyBusinessStateChange(job)` cập nhật trạng thái nghiệp vụ theo dữ liệu mới nhất -> `opt` gọi `3.2.3c INotificationSystem` (nhắc lịch/đóng mở cổng/quá hạn) -> `opt` gọi `3.2.3d IFacultyManagementSystem.exportApprovedTopicsAndGroups(shift, topics)` (nếu là job đóng ca) -> `3.2.3e IAuditLogSystem.recordImmutableLog(bgStateChangeEvent)`.
   - **Kết thúc giao dịch:**
     - Thành công: `3.2.4a updateStatus(DONE)` và commit toàn bộ thay đổi nghiệp vụ, `AuditLog`, `OutboxEvent` / `FacultySyncTask` trong cùng giao dịch.
     - Thất bại: rollback business TX và lưu `3.2.4b saveRetryState(retryCount, nextRetryAt)` trong **`Propagation.REQUIRES_NEW`** để thử lại có kiểm soát.

#### e) Lý do lựa chọn, đánh đổi và giới hạn kỹ thuật
- **Tại sao không dùng `@Scheduled` thuần lưu lịch trong bộ nhớ?** Nếu ứng dụng khởi động lại đúng lúc chạm mốc đóng ca hoặc đóng cổng, lịch trong RAM bị mất và không biết tác vụ nào đã chạy dở, không thể đạt NFR 2.3.5 (phục hồi 100%). Lưu bảng `ScheduledJob` trong MySQL biến lịch thành dữ liệu bền vững.
- **Tại sao `scheduleReportDeadlineJob` do `ScheduleAndCouncilManager` gọi mà không phải `ReportTrackingManager`?** `ScheduleAndCouncilManager` là nơi Trưởng khoa thiết lập và thay đổi hạn nộp báo cáo của đợt (`ResearchPeriod`), nên đăng ký/cập nhật job ngay tại đó bảo đảm mọi thay đổi hạn đều đồng bộ vào `ScheduledJob`. Khi SV nộp báo cáo qua `ReportTrackingManager`, hệ thống chỉ đối chiếu thời điểm nộp với hạn theo đồng hồ máy chủ, không cần tạo job cho từng sinh viên.
- **Tại sao mọi hạn nghiệp vụ phải kiểm tra lại theo đồng hồ máy chủ?** Ngay cả khi `TaskScheduler` chạy trễ vài giây hoặc hệ thống vừa khởi động lại sau bảo trì, điều kiện cho phép nộp bài, đăng ký hay khiếu nại vẫn căn cứ đồng hồ máy chủ để không cho người dùng lách hạn.
- **Giới hạn cần nói thẳng:** Cơ chế `executeFallbackRecovery()` xử lý tình huống ứng dụng restart sau khi JVM cũ đã chấm dứt. Nếu một worker bị treo vô hạn trong lúc JVM vẫn đang sống, cần bổ sung cơ chế lease timeout/heartbeat nếu mở rộng cho môi trường vận hành dài hạn.

---

### 2.6. Cơ chế 6: Giao tiếp hệ thống ngoài (`2.4.6`, Hình `2.4.6a`, `2.4.6b`, `2.4.6c`)

#### a) Bài toán và NFR dẫn dắt
- Tích hợp 2 hệ thống ngoài hoàn toàn khác tính chất (Problem Statement 2.2.3, NFR 2.3.4, 7):
  1. **CSDL Sinh viên/Giảng viên Nhà trường (`UniversityAPI`):** REST/HTTPS **chỉ đọc**, lấy GPA, CPA, lớp, khóa học cho hồ sơ SV; tuyệt đối không ghi ngược, không ghi đè dữ liệu tự khai báo và không xóa dữ liệu cũ khi API lỗi/timeout. Không dùng để xác thực đăng nhập (`R-01`).
  2. **Hệ thống Quản lý Khoa (`FacultyAPI`):** Xuất danh sách đề tài, GVHD và nhóm SV đã chốt trong vòng **<= 05 phút** sau khi đóng ca (JSON/HTTPS hoặc xuất định dạng theo hợp đồng), chịu được tình trạng hệ thống Khoa tạm gián đoạn mà không làm treo thao tác đóng ca.

#### b) Ánh xạ 3 mức và so sánh đối xứng 2 subsystem

| Tiêu chí | `UniversityDBSystem` (`IUniversityDBSystem`) | `FacultyManagementSystem` (`IFacultyManagementSystem`) |
| :--- | :--- | :--- |
| **Chiều dữ liệu** | Đọc vào (Read-only `GET /students/{studentCode}/academic`). | Đẩy ra (Write/Sync `POST /faculty/sync`). |
| **Kiểu giao tiếp** | Đồng bộ trên `HttpRequestThread` (cần phản hồi để cập nhật/hiển thị hồ sơ). | Bất đồng bộ: ghi `FacultySyncTask` trong TX đóng ca, `FacultySyncWorker` gửi trên `AsyncWorkerThread` sau commit. |
| **Client gọi** | `StudentProfileManager` (UC 2.3). | `ScheduledJobHandler` (đóng ca tự động) hoặc `RegistrationShiftManager` (đóng ca thủ công / bấm `retrySync`). |
| **Chính sách lỗi** | Timeout/404/payload sai -> giữ nguyên hồ sơ cục bộ hiện có và báo lỗi. | Lỗi tạm thời (mạng/timeout/`5xx`/`408`/`429` tôn trọng `Retry-After`) -> retry exponential backoff; lỗi hợp đồng (`400`/`404`/`422`) hoặc quá ngưỡng retry -> `FAILED_INTERVENTION_REQUIRED` để Admin can thiệp và gọi `retrySync`. |
| **Mẫu thiết kế** | Subsystem Proxy + Adapter (`Spring RestClient`). | Subsystem Proxy + Adapter + Persistent Retry + Idempotency Key. |

#### c) Giải phẫu Khung nhìn Tĩnh (`Hình 2.4.6a`)
- **Cụm 1 (University Read-Only Integration):** `UniversityClient <<role>>` (`fetchAcademicInfo`) phụ thuộc `IUniversityDBSystem` (`+syncStudentAcademicInfo(studentCode : String) : StudentProfile`) và `UserDB` (`+updateReadOnlyAcademicFields(profile : StudentProfile) : void`). `UniversityDBSystem <<subsystem>>` hiện thực `IUniversityDBSystem` và gọi `UniversityAPI <<external system>>` qua Spring `RestClient`.
- **Cụm 2 (Faculty Asynchronous Sync Integration):** `FacultyClient <<role>>` (`triggerShiftExportOrRetry`) phụ thuộc `IFacultyManagementSystem` (`+exportApprovedTopicsAndGroups(shift : RegistrationShift, topics : List<ResearchTopic>) : String`, `+retrySync(taskId : String) : void`). `FacultyManagementSystem <<subsystem>>` hiện thực giao diện này và lưu bền vững `FacultySyncTask <<entity>>` gồm 7 thuộc tính (`taskId, shiftId, approvedPayload, status, retryCount, nextRetryAt, idempotencyKey`) cùng các thao tác `persist`, `atomicClaim`, `updateStatus`, `updateRetryCountAndNextRetryAt`, `requeueWithOriginalPayloadAndKey`. `FacultySyncWorker <<worker>>` (`processPendingSyncTasks`) lấy tác vụ nguyên tử và gửi sang `FacultyAPI <<external system>>` qua Spring `RestClient`.

#### d) Giải phẫu 2 Khung nhìn Động (`Hình 2.4.6b` và `2.4.6c`)

1. **Truy xuất dữ liệu học vụ sinh viên (`Hình 2.4.6b`):**
   - `prof : UniversityClient` (`StudentProfileManager`, UC 2.3) gọi `1. syncStudentAcademicInfo(studentCode)` -> `1.1 GET /students/{studentCode}/academic [Spring RestClient, read-only]` tới `:UniversityAPI`.
   - `alt`:
     - *Dữ liệu hợp lệ:* `prof` gọi `1.2 UserDB.updateReadOnlyAcademicFields(profile)` trong local TX để chỉ cập nhật các trường học vụ chỉ đọc (GPA, CPA, lớp, khóa học), giữ nguyên kỹ năng/kinh nghiệm/CV do SV tự khai báo.
     - *Timeout / 404 / payload lỗi:* giữ nguyên hồ sơ cục bộ đang có và báo lỗi rõ ràng.

2. **Đồng bộ dữ liệu sang Khoa (`Hình 2.4.6c`, chuẩn UML 2.5):**
   - **Giai đoạn 1 (Trong giao dịch đóng ca):** `1. FacultyClient -> FacultyManagementSystem.exportApprovedTopicsAndGroups(shift, topics)`. Subsystem đóng băng danh sách đã duyệt thành `approvedPayload`, sinh `idempotencyKey` duy nhất và gọi `1.1 FacultySyncTask.persist(shiftId, approvedPayload, idempotencyKey, PENDING)`. Trả về `taskId` (chỉ có hiệu lực khi TX đóng ca commit).
   - **Giai đoạn 2 (`alt`: kết quả TX đóng ca):**
     - *Nếu TX đóng ca ROLLBACK:* `FacultySyncTask` rollback theo, không có dữ liệu nào bị đẩy nhầm sang Khoa.
     - *Nếu TX đóng ca COMMIT:* `FacultySyncWorker` trên `AsyncWorkerThread` (ngoài mọi khóa nghiệp vụ) gọi `2. processPendingSyncTasks()` -> `2.1 atomicClaim(PENDING -> RUNNING)` -> `2.2 POST /faculty/sync (approvedPayload, idempotencyKey)` qua `Spring RestClient` với connect/read timeout hữu hạn.
       - `200 OK`: `2.3a updateStatus(COMPLETED)`.
       - Lỗi tạm thời (`network / timeout / 5xx / 408 / 429 Retry-After`): `2.3b updateRetryCountAndNextRetryAt()` theo exponential backoff có giới hạn.
       - Lỗi không tự phục hồi (`400 / 404 / 422` hoặc vượt ngưỡng retry): `2.3c updateStatus(FAILED_INTERVENTION_REQUIRED)`.
   - **Giai đoạn 3 (`opt [Manual Retry by Admin]`):** Admin gọi `3. retrySync(taskId)` qua `RegistrationShiftManager` -> `3.1 requeueWithOriginalPayloadAndKey(taskId)` đưa tác vụ lại hàng đợi với **nguyên vẹn `approvedPayload` và `idempotencyKey` ban đầu**, không gửi trực tiếp trong HTTP request. Khi ứng dụng restart sau sự cố, cơ chế khởi động của `FacultyManagementSystem` cũng đặt lại các `FacultySyncTask` đang `RUNNING` về sẵn sàng gửi lại với cùng `idempotencyKey`.

#### e) Lý do lựa chọn và điểm cần thận trọng khi trả lời
- **Tại sao không gộp `UniversityDBSystem` và `FacultyManagementSystem` làm một?** Hai hệ thống khác nhau hoàn toàn về hướng dữ liệu, thời điểm cần kết quả, hợp đồng API và cơ chế chịu lỗi. Tách riêng giữ tính kết dính cao (high cohesion) và cô lập ảnh hưởng khi một bên thay đổi định dạng API.
- **Tại sao phải đóng băng `approvedPayload` ngay trong giao dịch đóng ca?** Nếu để worker sau đó mới truy vấn lại CSDL để dựng payload, dữ liệu có thể đã thay đổi bởi thao tác khác sau đóng ca, dẫn tới bản gửi sang Khoa sai lệch với ảnh chụp tại thời điểm chốt ca.
- **Nếu API Khoa đã xử lý thành công nhưng đứt mạng trước khi trả `200 OK` thì sao?** Worker sẽ gửi lại đúng `approvedPayload` kèm `idempotencyKey` cũ. Tuy nhiên khi bảo vệ cần nói chính xác: chống trùng chỉ đạt hiệu quả thực tế nếu phía `FacultyAPI` hỗ trợ kiểm tra `idempotencyKey` (trong đồ án, nhóm mô phỏng hợp đồng REST này bằng mock service).

---

### 2.7. Cơ chế 7: Ghi nhật ký kiểm toán (`2.4.7`, Hình `2.4.7a` và `2.4.7b`)

#### a) Bài toán và NFR dẫn dắt
- Ghi nhận **100%** sự kiện bảo mật và thay đổi nghiệp vụ trọng yếu: đăng nhập thành công/thất bại, đề xuất/sửa/duyệt/từ chối đề tài, duyệt/hủy phân công SV, tải tệp/cảnh báo mã độc, nộp/đánh giá báo cáo, nhập/sửa điểm/phúc khảo, thay đổi do job nền, tạo/sửa/hủy ca, thu hồi thông báo, cấu hình hệ thống, khóa/mở khóa tài khoản (NFR 2.4, R-05).
- Lưu đầy đủ dấu vết: timestamp, tác nhân, vai trò, IP, hành động, đối tượng, giá trị trước/sau (đặc biệt với điểm số và trạng thái), kết quả.
- Lưu tối thiểu **24 tháng**, bất biến (không ai kể cả Admin được sửa/xóa qua ứng dụng).
- Giải quyết xung đột `R-06`: chỉ Admin được tra cứu nhật ký (NFR 2.4), nhưng Admin bị cấm xem điểm số (RBAC 2.5.3).
- Không bao giờ ghi mật khẩu, `passwordHash` hay `opaqueToken` vào nhật ký.

#### b) Ánh xạ 3 mức và phân biệt với Application Log
- **Thiết kế:** Audit Logging, Append-only Audit Records, Controlled Read Access.
- **Cài đặt:** `AuditLogSystem`, `AuditEvent`, `AuditLogFilter`, `AdminDB` (Spring Data JPA `INSERT`/`SELECT`), giới hạn DB grants MySQL chỉ gồm `INSERT` và `SELECT` trên bảng `AuditLog`.
- **Khác biệt với Application Log (SLF4J/Logback):** Application Log phục vụ lập trình viên gỡ lỗi (stack trace, trạng thái kỹ thuật, quay vòng file ngắn hạn). `AuditLog` là dữ liệu nghiệp vụ có cấu trúc lưu bền vững 24 tháng trong CSDL để truy vấn theo bộ lọc và phục vụ thanh tra/kiểm toán.

#### c) Giải phẫu Khung nhìn Tĩnh (`Hình 2.4.7a`)
- `AuditClient <<role>>` (`+executeAuditedAction()`) đại diện cho các lớp Manager, thành phần bảo mật và worker nền.
- `IAuditLogSystem <<Interface>>` do `AuditLogSystem <<subsystem proxy>>` hiện thực:
  - `+recordImmutableLog(event : AuditEvent) : AuditLog`
  - `+retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>`
  - Nội bộ trên `AuditLogSystem`: `-maskScoreForAdmin(logs : List<AuditLog>) : List<AuditLog>`.
- Hợp đồng DTO (không tạo bảng):
  - `AuditEvent <<DTO>>` (12 trường): `actorType (USER, SYSTEM, UNAUTHENTICATED), actorId, username, activeRole, action, targetType, targetId, oldValue, newValue, outcome, ipAddress, timestamp`.
  - `AuditLogFilter <<DTO>>` (6 trường): `fromTime, toTime, username, action, targetType, outcome`.
- Thực thể `AuditLog <<entity>>` (13 trường = `logId` + 12 trường từ `AuditEvent`), quản lý bởi `AdminDB <<Persistence>>` (`+insertAuditLog(log) : AuditLog`, `+findAuditLogs(filter) : List<AuditLog>`). Ghi chú tường minh: `DB grants: INSERT & SELECT only (No UPDATE / DELETE for app user)`.
- `AuditLogSystem` phụ thuộc `INotificationSystem` (`broadcastNotification`) để đẩy cảnh báo an ninh nghiêm trọng cho Admin trong vòng 01 phút.

#### d) Giải phẫu Khung nhìn Động (`Hình 2.4.7b`, 3 kịch bản trong mảnh ghép `alt` chuẩn UML 2.5)

| Kịch bản | Mức lan truyền giao dịch | Luồng xử lý & Lý do |
| :--- | :--- | :--- |
| **Kịch bản 1:** Thay đổi nghiệp vụ hợp lệ (sửa điểm, duyệt SV, đóng ca...) | `Propagation.REQUIRED` | Chạy chung giao dịch với dữ liệu nghiệp vụ (`1. recordImmutableLog(event)` -> `2. AdminDB.insertAuditLog(log)`). Nếu nghiệp vụ hoặc ghi audit bắt buộc thất bại thì toàn bộ giao dịch rollback, bảo đảm không có thay đổi dữ liệu nào thiếu dấu vết. |
| **Kịch bản 2:** Xác thực sai, vượt quyền (401/403), phát hiện mã độc, thao tác bị từ chối | `Propagation.REQUIRES_NEW` | Mở giao dịch độc lập (`5. recordImmutableLog(failedEvent)` -> `6. insertAuditLog(log)`) để dấu vết vi phạm vẫn commit ngay cả khi giao dịch chính bị hủy. Với sự kiện an ninh nghiêm trọng (`opt`), gọi `8. INotificationSystem.broadcastNotification(admins, securityAlert)` và lưu `OutboxEvent` trong giao dịch độc lập để cảnh báo không bị rollback theo yêu cầu bị từ chối. |
| **Kịch bản 3:** Admin tra cứu nhật ký chỉ đọc | Read-only `SELECT` | `11. retrieveAuditLogs(filter)` -> `12. AdminDB.findAuditLogs(filter)` -> `14. maskScoreForAdmin(logs)` che giá trị điểm số nhạy cảm trên bản sao detached/DTO trước khi trả kết quả. |

#### e) Hai chi tiết cài đặt cực đắt giá dễ ghi điểm cao khi phản biện
1. **Tránh bẫy Hibernate Dirty Checking khi che điểm cho Admin:** Nếu `-maskScoreForAdmin(logs)` sửa trực tiếp thuộc tính `oldValue`/`newValue` trên các entity `AuditLog` đang ở trạng thái *managed* trong Persistence Context, Hibernate sẽ phát hiện thay đổi và phát sinh câu lệnh `UPDATE` xuống MySQL (gây lỗi quyền DB grant hoặc làm hỏng điểm gốc). Vì vậy thao tác che điểm bắt buộc chạy trên **bản sao tách khỏi Persistence Context (detached copy / DTO)**.
2. **Tránh bẫy Spring AOP Self-Invocation với `REQUIRES_NEW`:** `Propagation.REQUIRES_NEW` chỉ mở được giao dịch mới khi gọi xuyên qua ranh giới Spring proxy (từ bean Manager/Security gọi sang bean tách biệt `AuditLogSystem`) hoặc dùng `TransactionTemplate`.
3. **Không khẳng định "bất biến tuyệt đối":** Thiết kế bảo đảm bất biến ở tầng ứng dụng và tài khoản DB của ứng dụng (không có API sửa/xóa, DB grants chỉ `INSERT`/`SELECT`). Quản trị viên hạ tầng có quyền DBA đặc quyền (root MySQL) là ranh giới bảo mật ở tầng vận hành hệ thống và sao lưu.

---

## 3. Phân tích 3 khung nhìn kiến trúc cập nhật (Mục 3, 4, 5)

### 3.1. Khung nhìn Logic (Mục 3, Hình `3.1` và `3.2`)

Từ 3 tầng phân tích ban đầu (`Presentation` -> `Application` -> `Business Services`), ở bước Thiết kế kiến trúc nhóm bổ sung tầng thứ 4 ở dưới cùng là **`Middleware`** để cô lập thư viện hạ tầng khỏi nghiệp vụ.

| Tầng (`<<layer>>`) | Phía chạy | Thành phần chứa bên trong | Quy tắc phụ thuộc |
| :--- | :--- | :--- | :--- |
| **1. Presentation** | Client Side | 21 lớp `Form/View` (18 của SV/GV/HĐ/Trưởng khoa + 3 của Admin, dùng chung `SignInForm`). | Chỉ phụ thuộc 6 gói hoạt động của `Application` (qua HTTPS/TLS 1.3 và nhận SSE). |
| **2. Application** | Server Side | 6 gói hoạt động (`User`, `Council`, `Student`, `Student & Lecturer`, `Admin`, `Dean Activities`) chứa 11 lớp Manager/Coordinator. | Phụ thuộc `Domain`, `Persistence`, `ExternalSystemInterfaces` thuộc `Business Services`, **VÀ phụ thuộc có chủ ý** trực tiếp vào 2 gói của `Middleware` là `Security Framework` (`@PreAuthorize`) và `ORM & RDBMS Driver` (`@Transactional`). **Không** phụ thuộc trực tiếp vào 6 `<<subsystem>>`. |
| **3. Business Services** | Server Side | - `Domain`: 6 gói con (`User`, `ResearchTopic`, `Interaction`, `Evaluation`, `Admin`, `Attachment`) với 20 lớp Entity thiết kế.<br>- `ExternalSystemInterfaces`: 6 interface + 4 DTO/enum.<br>- `Persistence`: `DBManager`, 6 lớp `*DB`, 3 thực thể kỹ thuật (`OutboxEvent`, `ScheduledJob`, `FacultySyncTask`).<br>- 6 `<<subsystem>>` hiện thực `ExternalSystemInterfaces`. | Phụ thuộc `Middleware` theo đúng trách nhiệm từng gói (`Persistence` -> `ORM & RDBMS Driver`; `FileSecurityAndStorageSystem` -> `Security Framework` + `File Storage & Malware Scanner Engine`; `AuditLogSystem` -> `Security Framework`; `BackgroundJobSchedulerSystem`, `NotificationSystem`, `FacultyManagementSystem` -> `Scheduler & Async Execution Engine`; `UniversityDBSystem`, `FacultyManagementSystem`, `NotificationSystem` -> `HTTP & Mail Client`). Các subsystem cần lưu DB truy cập qua `Persistence`. Không gọi ngược lên `Application`. |
| **4. Middleware** | Server Side | 5 gói hạ tầng: `Security Framework`, `HTTP & Mail Client`, `File Storage & Malware Scanner Engine`, `Scheduler & Async Execution Engine`, `ORM & RDBMS Driver`. | Tầng đáy, không phụ thuộc ngược lên các tầng nghiệp vụ phía trên. |

**Điểm cốt lõi trên `Hình 3.1` và `Hình 3.2` khi giải thích với hội đồng:**
- Mũi tên phụ thuộc nhảy cóc từ `Application` xuống `Middleware` trên Hình `3.1` không phải lỗi thiết kế, mà là **phụ thuộc có chủ ý (relaxed layering có kiểm soát)** chỉ giới hạn cho 2 gói `Security Framework` và `ORM & RDBMS Driver` nhằm khai báo annotation `@PreAuthorize` và `@Transactional` trên lớp điều khiển; toàn bộ truy cập dữ liệu và tích hợp ngoài vẫn đi qua `Business Services`.
- Các gói con bên trong `Domain` giữ phụ thuộc một chiều không vòng tròn: `User` ở đáy; `ResearchTopic -> User`; `Interaction -> User, ResearchTopic`; `Evaluation -> User, ResearchTopic`; `Admin -> User`.

### 3.2. Khung nhìn Tiến trình (Mục 4, Hình `4.1` và Bảng ánh xạ `4.2`)

Hệ thống sử dụng kiến trúc **Modular Monolith** (một tiến trình ứng dụng Spring Boot kết hợp các tiến trình hạ tầng độc lập), gồm **6 `<<process>>`** và **3 nhóm `<<thread>>`**:

| Tiến trình (`<<process>>`) | Vai trò & Ánh xạ thành phần | Giao tiếp với tiến trình khác |
| :--- | :--- | :--- |
| `ClientBrowserProcess` | Ngữ cảnh trình duyệt của SV, GVHD, Hội đồng, Trưởng khoa (18 Form/View gồm `SignInForm`). | HTTPS / SSE -> `ApplicationServerProcess`. |
| `AdminBrowserProcess` | Ngữ cảnh trình duyệt của Quản trị viên (`SignInForm`, `UserAccountManagementForm`, `RegistrationShiftManagementForm`, `SystemConfigAndErrorForm`). Hai tên tiến trình trình duyệt mang tính logic theo nhóm tác nhân, không bắt buộc 2 process hệ điều hành cho người dùng đa vai trò. | HTTPS / SSE -> `ApplicationServerProcess`. |
| `ApplicationServerProcess` | Tiến trình JVM chạy `NCKH-Backend.jar`, chứa toàn bộ Application (11 Manager), Domain (20 Entity), Persistence (`DBManager` + 6 `*DB` + 3 bảng kỹ thuật), 6 Subsystem, `SessionTokenStore` và `SSE Publisher`. | Kết nối `MySQLServerProcess` (JDBC), `ClamAVProcess` (`clamd`), `FileStorage`, và các hệ thống ngoài. |
| `MySQLServerProcess` | Dịch vụ MySQL 8.x InnoDB quản lý lưu trữ, giao dịch, khóa dòng và ràng buộc. | Nhận JDBC từ App Server; nhận Backup/Restore từ `BackupProcess`. |
| `ClamAVProcess` | Dịch vụ `clamd` quét mã độc đồng bộ, cập nhật cơ sở chữ ký hằng ngày. | Nhận stream quét từ `FileSecurityAndStorageSystem`. |
| `BackupProcess` | Tiến trình thực thi công cụ sao lưu CSDL, binary log và tệp theo lịch độc lập. | Đọc từ `MySQLServerProcess` & `FileStorage`, ghi sang `BackupStorage`. |

**Ba nhóm luồng (`<<thread>>`) thuộc `ApplicationServerProcess` (quan hệ composition `1 ◆--`):**
1. **`HttpRequestThread` (`1..*`):** Xử lý toàn bộ yêu cầu HTTP/HTTPS, `SecurityFilterChain`, 11 Manager/Coordinator, `UniversityDBSystem`, `FileSecurityAndStorageSystem` (quét mã độc đồng bộ), tạo bản ghi `OutboxEvent`/`ScheduledJob`/`FacultySyncTask` và ghi `AuditLog`. Kết nối SSE (`SseEmitter`) hoạt động bất đồng bộ, không chiếm giữ `HttpRequestThread` hay giao dịch DB suốt vòng đời kết nối.
2. **`TaskSchedulerThread` (`0..*`):** Chạy `Spring TaskScheduler` định kỳ dò `ScheduledJob` đến hạn và điều phối (`dispatches`) sang `AsyncWorkerThread`; không trực tiếp ôm tác vụ chạy dài.
3. **`AsyncWorkerThread` (`0..*`):** Thực thi `ScheduledJobHandler`, `NotificationWorker` (đẩy SSE/`JavaMailSender`) và `FacultySyncWorker` (gọi `FacultyAPI` qua `Spring RestClient`); sử dụng dịch vụ dùng chung ở tầng Business Services, không gọi ngược lên tầng Application.

**Quy tắc an toàn đa luồng bắt buộc nắm chắc:**
- Các lớp Manager/Service là singleton stateless, không lưu dữ liệu từng phiên request vào biến thành viên dùng chung.
- Không truyền JPA managed entity, giao dịch (`Transaction`) hay `SecurityContext` giữa `HttpRequestThread` và `AsyncWorkerThread`. Mọi bàn giao công việc giữa luồng đều đi qua định danh hoặc bản ghi bền vững trong MySQL (`ScheduledJob`, `OutboxEvent`, `FacultySyncTask`).

### 3.3. Khung nhìn Triển khai (Mục 5, Hình `5.1` và Mục `5.2`)

| Nhóm nút | Nút & Stereotype trên `Hình 5.1` | Môi trường / Artifact & Tiến trình | Giao thức kết nối |
| :--- | :--- | :--- | :--- |
| **Phía người dùng** | `Client Node <<device>>`<br>`Administrator Workstation Node <<device>>` | `Web Browser <<executionEnvironment>>` (`ClientBrowserProcess`, `AdminBrowserProcess`) | `HTTPS / TLS 1.3` và `SSE` -> `Application Server Node`. |
| **Ứng dụng chính** | `Application Server Node <<device>>` | `Docker / Java JVM <<executionEnvironment>>` -> `NCKH-Backend.jar <<artifact>>` (`ApplicationServerProcess` + 3 nhóm luồng) | `JDBC / TCP` -> DB; `File I/O` -> File Storage; `clamd` -> Malware Scanner; `REST / HTTPS` -> Trường & Khoa; `SMTP / TLS` -> Mail Server. |
| **Dữ liệu & Bảo vệ nội bộ** | `Internal Database Node <<node>>`<br>`File Storage Node <<storage resource>>`<br>`Malware Scanner Node <<executionEnvironment>>` | `MySQL 8.x InnoDB` (`MySQLServerProcess`)<br>`Persistent Volume`<br>`ClamAV / clamd <<artifact>>` (`ClamAVProcess`) | DB và File Storage đều kết nối với `Backup Execution Environment` (`Backup / Restore`); `Malware Scanner Node` nhận `Daily update` từ `Malware Signature Feed`. |
| **Sao lưu độc lập** | `Backup Execution Environment <<executionEnvironment>>`<br>`Backup Storage Node <<storage resource>>` | `Backup Tools / Scripts <<artifact>>` (`BackupProcess`)<br>`Independent Storage` (miền sự cố độc lập) | `Secure storage access` giữa `Backup Execution Environment` và `Backup Storage Node`. |
| **4 Hệ thống ngoài** | `University DB System Node <<external system>>` *(REST API mock: Read-only data)*<br>`Faculty Management System Node <<external system>>` *(Integration API)*<br>`Mail Server Node <<external system>>` *(SMTP Service)*<br>`Malware Signature Feed <<external system>>` | Dịch vụ ngoài (tiến trình nội bộ nằm ngoài phạm vi thiết kế) | Tích hợp từ `Application Server Node` (hoặc `Malware Scanner Node` với `Malware Signature Feed`). |

**Lưu ý khi trình bày:** Các node trên `Hình 5.1` là đơn vị phân bổ kiến trúc logic, không bắt buộc mỗi node là một máy chủ vật lý riêng biệt; nhiều container (App, MySQL, ClamAV) có thể chạy trên cùng máy chủ nếu đáp ứng cô lập tài nguyên, bảo mật và đặc biệt **kho `Backup Storage Node` phải nằm ở miền sự cố độc lập** với dữ liệu chính. Đóng gói Docker cho phép triển khai/di trú Cloud hoặc On-Premise trong <= 30 phút (NFR 6, 7).

---

## 4. Ba kịch bản liên kết xuyên suốt 7 cơ chế và bảng phân biệt 3 thực thể bất đồng bộ

Khi giảng viên hỏi *"Hãy minh họa 7 cơ chế phối hợp với nhau thế nào trong một luồng nghiệp vụ thực tế?"*, có thể trình bày một trong ba kịch bản sau.

### 4.1. Kịch bản A: Tự động đóng ca đăng ký và đồng bộ sang Khoa (dùng đủ 7 cơ chế)

| Bước | Diễn biến nghiệp vụ | Cơ chế và thành phần tham gia |
| :-: | :--- | :--- |
| 1 | Admin tạo/chỉnh sửa ca đăng ký qua `RegistrationShiftManagementForm`. | **Bảo mật (`2.4.1`):** `WebSecurity` xác thực phiên, `RegistrationShiftManager` kiểm tra `@PreAuthorize` vai trò Admin. |
| 2 | Lưu `RegistrationShift` và lập lịch mở/đóng ca (`scheduleShiftJobs`). | **Persistence (`2.4.2`) + Transaction (`2.4.3`) + Background (`2.4.5`):** Lưu `RegistrationShift` qua `ResearchTopicDB` và `ScheduledJob` (kèm `scheduleVersion`) cùng `AuditLog` (`REQUIRED`) trong **1 giao dịch `@Transactional`**; job chỉ khả dụng sau `COMMIT`. |
| 3 | Chạm mốc `closeTime` của ca đăng ký (<= 01 phút). | **Background (`2.4.5`):** `TaskSchedulerThread` quét `findDueJobs(now)` và điều phối `ScheduledJobHandler.execute(job)` sang `AsyncWorkerThread`. |
| 4 | Đóng ca an toàn trước cạnh tranh (nếu GVHD đang duyệt SV hoặc Admin đang hủy ca). | **Transaction & Concurrency (`2.4.3`) + Background (`2.4.5`):** `atomicClaim(PENDING -> RUNNING)` -> khóa bi quan/cập nhật có điều kiện kiểm tra lại trạng thái `RegistrationShift` và `scheduleVersion` theo đồng hồ máy chủ; chốt trạng thái ca `CLOSED`. |
| 5 | Ghi dấu vết, đóng băng dữ liệu gửi Khoa và xếp thông báo. | **External (`2.4.6`) + Audit (`2.4.7`) + Communication (`2.4.4`):** Trong **cùng giao dịch đóng ca**, gọi `IFacultyManagementSystem.exportApprovedTopicsAndGroups(shift, topics)` để cố định `approvedPayload` + `idempotencyKey` vào `FacultySyncTask`, ghi `AuditLog` (`REQUIRED`), ghi `OutboxEvent` (nếu thông báo kết quả) và đặt `ScheduledJob = DONE` -> `COMMIT`. |
| 6 | Đẩy dữ liệu sang Khoa và gửi thông báo ngoài giao dịch. | **External (`2.4.6`) + Communication (`2.4.4`):** Sau commit, `FacultySyncWorker` gửi `POST /faculty/sync` (HTTPS, retry backoff khi lỗi tạm thời); `NotificationWorker` đẩy SSE/Email; không giữ bất kỳ khóa DB nào trong lúc gọi mạng. |

### 4.2. Kịch bản B: GVHD xem CV và phê duyệt SV vào vị trí chỉ tiêu cuối (4/5 -> 5/5)

1. **Bảo mật (`2.4.1`):** GVHD mở hồ sơ SV -> `WebSecurity` kiểm tra phiên và gia hạn `lastAccessedAt` -> `StudentProfileManager` kiểm tra quyền mức đối tượng (chỉ GVHD của đề tài mà SV đã đăng ký mới xem được GPA/SĐT/CV) -> tải CV qua `IFileSecurityAndStorageSystem.retrieveAttachment(fileId)` (không lộ URL công khai).
2. **Giao dịch & đồng thời (`2.4.3`) + Lưu trữ (`2.4.2`):** Khi GVHD bấm phê duyệt qua `TopicRegistrationManager`, mở `@Transactional`, gọi `ResearchTopicDB.lockStudentAndTopic(studentId, topicId)` khóa `Account(SV)` trước rồi `ResearchTopic` (`SELECT ... FOR UPDATE`), đọc lại trạng thái hiện hành từ MySQL. Tạo `StudentPeriodMembership` (`UNIQUE(studentId, periodId)`), cập nhật sĩ số `5/5`, chuyển đề tài sang `FULL_QUOTA`, hủy các đơn chờ khác của SV trong đợt và từ chối đơn chờ còn lại của đề tài.
3. **Ghi nhật ký (`2.4.7`) + Giao tiếp (`2.4.4`):** Ghi `AuditLog` (`REQUIRED`) và tạo `Notification` + `NotificationRecipient` + `OutboxEvent` trong cùng TX -> `COMMIT`. Sau commit, `NotificationWorker` đẩy thông báo trúng tuyển/từ chối qua SSE (< 1 giây) và Email bất đồng bộ.

### 4.3. Kịch bản C: SV nộp đơn khiếu nại điểm kèm tệp minh chứng có mã độc

1. **Bảo mật phiên & phân quyền (`2.4.1`) + Thời hạn (`2.4.5`):** `GradeAppealManager` xác thực SV thuộc nhóm đề tài và kiểm tra thời điểm gửi nằm trong hạn **07 ngày làm việc** tính từ `resultPublishDate` theo đồng hồ máy chủ.
2. **Bảo mật tệp đồng bộ (`2.4.1d-e`):** Gọi `IFileSecurityAndStorageSystem.uploadSecureAttachment(file, EVIDENCE)` -> đọc giới hạn 50 MB từ `SystemConfig`, kiểm tra phần mở rộng, rồi quét đồng bộ qua `ClamAV.scanStream(stream)` trên `HttpRequestThread`.
3. **Phản ứng khi phát hiện `INFECTED` (`2.4.7` + `2.4.4`):** Không ghi tệp vào `FileStorage`, không tạo bản ghi `GradeAppeal`. Mở giao dịch độc lập **`Propagation.REQUIRES_NEW`** để ghi `AuditEvent` cảnh báo mã độc qua `IAuditLogSystem` và lưu `OutboxEvent` cảnh báo an ninh cho Admin qua `INotificationSystem` (cũng trong giao dịch độc lập để không bị cuốn trôi), sau đó ném `SecurityException` từ chối yêu cầu.

### 4.4. Bảng phân biệt 3 thực thể kỹ thuật bất đồng bộ trên MySQL

| Tiêu chí | `ScheduledJob` (`2.4.5`) | `OutboxEvent` (`2.4.4`) | `FacultySyncTask` (`2.4.6`) |
| :--- | :--- | :--- | :--- |
| **Mục đích** | Kích hoạt nghiệp vụ theo mốc thời gian trong tương lai. | Phân phối thông báo nội bộ (SSE/Email) sau khi TX commit. | Đẩy danh sách đã chốt ca sang API Khoa ngoài hệ thống. |
| **Nơi tạo bản ghi** | `BackgroundJobSchedulerSystem` (trong TX tạo/sửa đợt, ca, lịch hẹn). | `NotificationSystem` (trong TX nghiệp vụ hoặc `REQUIRES_NEW` cho cảnh báo an ninh). | `FacultyManagementSystem` (trong TX đóng ca đăng ký). |
| **Worker xử lý** | `TaskScheduler` -> `ScheduledJobHandler`. | `NotificationWorker` -> `NotificationDelivery` (SSE / Mail). | `FacultySyncWorker` -> `FacultyAPI` (`Spring RestClient`). |
| **Trường đặc thù** | `scheduledAt`, `scheduleVersion`, `jobType`, `targetId`. | `notificationId`, `accountId`, `payload`. | `shiftId`, `approvedPayload` (đóng băng), `idempotencyKey`. |
| **Chống lỗi thời / trùng** | `atomicClaim` + kiểm tra `scheduleVersion` dưới khóa/cập nhật có điều kiện (`SKIPPED` nếu cũ). | `atomicClaim` + kiểm tra `isRevoked` và trạng thái `NotificationRecipient`. | `atomicClaim` + gửi nguyên `approvedPayload` và `idempotencyKey`. |
| **Xử lý lỗi** | Rollback TX nghiệp vụ; lưu `retryCount`/`nextRetryAt` bằng `REQUIRES_NEW`. | Lưu `retryCount`/`nextRetryAt` khi lỗi tạm thời (SMTP). | Backoff khi `5xx/408/429`/mạng; `FAILED_INTERVENTION_REQUIRED` khi `400/404/422` hoặc quá ngưỡng; Admin bấm `retrySync`. |
| **Phục hồi sau restart** | `executeFallbackRecovery()` đưa job `RUNNING` bị gián đoạn và job quá hạn về `PENDING`. | Startup recovery của `NotificationSystem` đặt lại `RUNNING` về sẵn sàng. | Startup recovery của `FacultyManagementSystem` đặt lại `RUNNING` với nguyên `idempotencyKey`. |

---

## 5. Danh mục 9 điểm lệch nhỏ trong bản tài liệu 07/12/2026 cần biết trước khi bảo vệ

Trong quá trình kiểm tra trực tiếp bản Google Docs ngày 07/12/2026 và toàn bộ 29 hình vẽ đính kèm, có 9 chi tiết nhỏ còn lệch giữa chữ và hình hoặc còn sót từ bản nháp. Nếu còn thời gian trước khi nộp bản cuối thì nên sửa dứt điểm; nếu đã khóa bản nộp thì cần nắm sẵn cách giải trình trung thực khi hội đồng chỉ vào hình:

| # | Vị trí phát hiện | Vấn đề cụ thể | Cách xử lý trước nộp / Cách giải trình khi bảo vệ |
| :-: | :--- | :--- | :--- |
| 1 | **Hình `2.4.1d`** (`INotificationSystem` & mũi tên kế thừa) | Hộp `INotificationSystem` ở góc dưới phải ghi nhầm `+broadcastNotification(recipients : List<Account>, roles : List<Role>) : String` (dán nhầm tham số từ `createToken`) thay vì `(recipients : List<Account>, notification : Notification) : void`. Mũi tên từ `FileSecurityAndStorageSystem` đến `IFileSecurityAndStorageSystem` đang là nét liền (Generalization) thay vì nét đứt (Realization). | Sửa lại trong Visual Paradigm nếu kịp. Nếu thầy chỉ ra tại buổi bảo vệ: thừa nhận ngay đây là lỗi vẽ/chép nhầm trong biểu đồ phụ `2.4.1d`, khẳng định hợp đồng chuẩn của `INotificationSystem` là ở Mục `2.4.4` (`broadcastNotification(recipients, notification) : void`) và quan hệ đúng là Realization (`..|>`). |
| 2 | **Hình `2.4.1a`** (`Account`) | Lớp `Account` trên hình mới vẽ 6 thuộc tính (`accountId, username, passwordHash, status, failedLoginAttempts, lockedUntil`), thiếu `-failedWindowStart : DateTime` dù văn bản Mục `2.4.1` có mô tả. | Bổ sung `-failedWindowStart : DateTime` vào lớp `Account` trên `2.4.1a`, hoặc giải thích đây là thuộc tính chi tiết được bổ sung ở văn bản đặc tả để tính cửa sổ 05 phút chính xác và đã đồng bộ sang Class Design/DB Design. |
| 3 | **Hình `2.4.1e`** (Thiếu tên hình & thứ tự nhánh Retrieve) | Dưới ảnh `2.4.1e` chưa có dòng chú thích `"Hình 2.4.1e: ..."`. Ở nhánh `Retrieve`, bước `2.1 verifyObjectLevelAuthorization(fileId)` đặt trước `2.2 findById(fileId)` và không vẽ nhánh `403` tường minh. | Bổ sung chú thích tên hình. Khi giải thích nhánh `Retrieve`, nói rõ bước kiểm tra quyền đối tượng truy xuất thông tin sở hữu gắn với `fileId` (từ metadata/quan hệ nghiệp vụ); nếu không đủ quyền thì trả `403 Forbidden` và ghi `AuditEvent` (`REQUIRES_NEW`) trước khi đọc `FileStorage`. |
| 4 | **Hình `2.4.3c` & `2.4.3d`** (Sót chữ khi vẽ VP & AOP lược giản) | Trên `2.4.3c`, nhãn bước `1.1` và `2.1` bị dính chữ thừa `activate MySQL`. Trên `2.4.3d`, có một ô text trắng lửng `saveScoreWithVersionCheck (recordB)` dưới bước `1.2`. Cả hai hình vẽ `1.3: intercept() [complete @Transactional]` ở cuối luồng. | Làm sạch 2 lỗi hiển thị này nếu kịp xuất lại ảnh. Về `TransactionInterceptor`: chủ động giải thích rằng để hai luồng đồng thời `reqA`/`reqB` dễ đọc, nhóm lược giản việc gọi `TransactionInterceptor` tại điểm commit/rollback, còn mô hình Spring AOP bọc đầy đủ từ `BEGIN` đến `COMMIT/ROLLBACK` đã thể hiện chuẩn tại Hình `2.4.3b`. |
| 5 | **Hình `2.4.4a`** (Kiểu trả về `broadcastNotification`) | Trên hình ghi `+broadcastNotification(...) : boolean`, còn văn bản Mục `2.4.4` (và Hình `2.4.5a`, `2.4.7a`) ghi `: void`. | Thống nhất về `: void` (vì thao tác chỉ stage vào `OutboxEvent` trong TX; nếu lỗi DB thì ném ngoại lệ rollback TX, không cần trả boolean). |
| 6 | **Mục `2.4.5` & `2.4.6`** (Sót nhãn nháp & gộp trạng thái `CANCELLED`) | Còn sót chuỗi nháp `(Chèn Hình 2.4.5b)`, `(Chèn Hình 2.4.6a)`, `(Chèn Hình 2.4.6b — Kịch bản B)` (đúng ra là Hình `2.4.6c`). Trong bảng Mục `2.4.5`, dòng `scheduleShiftJobs` viết gộp "chỉnh sửa hoặc hủy ca... với trạng thái shift mới (`CANCELLED`)". | Xóa các nhãn `(Chèn Hình ...)` và đánh số lại `2.4.5a/b`, `2.4.6a/b/c`. Khi giải thích `scheduleShiftJobs`, phân biệt rõ: chỉnh sửa giờ ca thì tăng `scheduleVersion` và lập job mới theo giờ mới; hủy ca thì đặt trạng thái `CANCELLED`, tăng `scheduleVersion` để job cũ tự `SKIPPED` và không tạo job mới. |
| 7 | **Stereotype Subsystem & cắt chữ `2.4.7b`** | Hình `2.4.4a` và `2.4.7a` dùng `<<subsystem proxy>>`, trong khi `2.4.1d`, `2.4.5a`, `2.4.6a` dùng `<<subsystem>>`. Thông điệp `4` trên `2.4.7b` bị cắt nhẹ từ `fails)` ở mép phải. | Giải thích thống nhất: cả 6 đều là design subsystem hiện thực giao diện trong `ExternalSystemInterfaces` (và đóng vai trò proxy cho tài nguyên/dịch vụ nền hoặc hệ thống ngoài). |
| 8 | **Cấu trúc 3 Tab trên Google Docs & Lịch sử sửa đổi** | File Google Docs hiện có 3 tab (Tab 1 bản 07/12, Tab 2 bản cũ 04/12 có đoạn ghi nhầm `5 *DB` và `4 gói Middleware` ở cuối, Tab 3 bản ôn bảo vệ). Bảng lịch sử sửa đổi các ngày 04/12 và 07/12 đang để trống cột Lý do và Phiên bản; Mục lục chưa cập nhật số trang. | Khi xuất file nộp chấm, **chỉ xuất Tab 1**, điền đủ cột Lý do/Phiên bản và cập nhật Mục lục. |
| 9 | **Comment chưa resolve về `RestClient`** | Có comment hỏi có nên bỏ `Spring RestClient` nếu hệ thống không gửi request ra ngoài không. | **Giữ nguyên `Spring RestClient`**, vì Mục `2.4.6` và Mục `5.1` tích hợp với 2 hệ thống ngoài qua REST/HTTPS (`UniversityAPI` đọc học vụ và `FacultyAPI` đẩy danh sách chốt ca, được mô phỏng bằng REST API mock trong phạm vi đồ án). |

---

## 6. Bộ câu hỏi phản biện bảo vệ và chiến lược trả lời

**Công thức trả lời 5 bước cho mọi câu hỏi bảo vệ:**
1. Nêu đúng **vấn đề kỹ thuật / NFR** cần giải quyết.
2. Giải thích **vì sao chọn giải pháp này** (có đối chiếu ngắn với phương án thay thế).
3. Chỉ rõ **thành phần, interface, operation và luồng thực thi** đảm nhận trong tài liệu.
4. Đưa **1 ví dụ nghiệp vụ NCKH cụ thể** (kèm trạng thái hoặc con số).
5. Nêu **giới hạn thực tế / điều kiện để giải pháp đúng** (không khẳng định tuyệt đối).

### 6.1. Nhóm A: Phương pháp luận IBM/RUP và Kiến trúc (trọng tâm chấm điểm khóa trước)

1. **Hỏi: Cơ chế thiết kế khác gì với Design Pattern (GoF) và Framework?**
   - *Đáp:* Cơ chế kiến trúc (Architectural/Design Mechanism) là giải pháp chuẩn hóa cho một vấn đề kỹ thuật xuyên suốt toàn hệ thống (như bảo mật, lưu trữ, giao dịch, kiểm toán). Một cơ chế có thể vận dụng nhiều mẫu thiết kế (ví dụ Persistence dùng Repository, Data Mapper, Unit of Work) và được hiện thực bằng một hoặc nhiều framework (Spring Data JPA, Hibernate, HikariCP). Không đánh đồng mọi kỹ thuật framework là GoF pattern.
2. **Hỏi: Làm sao nhóm tích hợp các cơ chế thiết kế này vào bước Thiết kế ca sử dụng (Use-Case Design) và Thiết kế hệ thống con (Subsystem Design)?**
   - *Đáp:* Mỗi cơ chế ở Mục `2.4` được mô tả theo kiểu mẫu cộng tác với các ô `<<role>>` màu vàng. Khi thiết kế ca sử dụng (ví dụ UC 2.8 Phê duyệt SV), ta ánh xạ `TransactionClient -> TopicRegistrationManager`, `DBClass -> ResearchTopicDB`, `NotificationClient -> TopicRegistrationManager`, `AuditClient -> TopicRegistrationManager`, rồi gọi đúng tên phương thức đã chốt (`lockStudentAndTopic`, `saveMembership`, `recordImmutableLog`, `sendUserNotification`). Ở Subsystem Design, từng operation trên 6 interface (như `uploadSecureAttachment`, `exportApprovedTopicsAndGroups`) được hiện thực bằng biểu đồ tuần tự chi tiết tương ứng.
3. **Hỏi: Vì sao Hình 3.1 có mũi tên từ `Application` xuống thẳng `Middleware`, như vậy có vi phạm kiến trúc phân tầng chặt không?**
   - *Đáp:* Đây là kiến trúc phân tầng nới lỏng có kiểm soát (relaxed layered architecture). Mục `3.2.1` và `3.2.2` giới hạn chặt phụ thuộc này chỉ vào đúng 2 gói là `Security Framework` (để gắn annotation `@PreAuthorize`) và `ORM & RDBMS Driver` (để gắn `@Transactional` định nghĩa ranh giới giao dịch ở tầng điều phối ca sử dụng). `Application` không gọi thẳng JDBC, không gọi thẳng `ClamAV`/`JavaMailSender`, và không phụ thuộc trực tiếp vào 6 `<<subsystem>>` (chỉ gọi qua `ExternalSystemInterfaces`).
4. **Hỏi: Khung nhìn tĩnh và khung nhìn động trong Mục 2.4 có bắt buộc chứa tập lớp giống hệt nhau 1-1 không?**
   - *Đáp:* Không. Khung nhìn tĩnh tập trung mô tả cấu trúc, thuộc tính, chữ ký operation và phụ thuộc tổng thể (ví dụ `2.4.2a` gộp cả ORM, khởi tạo và sao lưu). Mỗi khung nhìn động tập trung một kịch bản tương tác cụ thể (như chỉ Đọc, chỉ Khởi tạo, chỉ Sao lưu/Phục hồi) nên chỉ đưa vào những participant tham gia trực tiếp, nhưng tuyệt đối không được mâu thuẫn về tên operation, tham số hay chiều phụ thuộc với khung nhìn tĩnh.
5. **Hỏi: Tại sao mẫu RUP của IBM dùng JDBC, RMI còn nhóm lại dùng JPA/Hibernate và HTTPS/REST?**
   - *Đáp:* RUP chuẩn hóa quy trình phân tích, ánh xạ 3 mức và cách mô hình hóa khung nhìn, không ép công nghệ của bài toán Payroll cũ. Hệ thống NCKH là ứng dụng Web đa thiết bị nên giao tiếp trình duyệt dùng HTTPS/TLS 1.3 + SSE và tích hợp hệ thống ngoài dùng REST/JSON qua `Spring RestClient`; tầng ORM Hibernate bên dưới vẫn giao tiếp MySQL qua JDBC (`Connector/J`).
6. **Hỏi: Vì sao 6 subsystem nằm chung trong 1 tiến trình `ApplicationServerProcess` chứ không tách thành 6 tiến trình/microservice?**
   - *Đáp:* Subsystem là đơn vị đóng gói logic để tách trách nhiệm và che giấu cài đặt qua interface; tiến trình là đơn vị thực thi của hệ điều hành. Với tải mục tiêu 500 CCU, mô hình Modular Monolith chạy trong 1 JVM giúp tái sử dụng chung 1 giao dịch cục bộ ACID trên MySQL (cực quan trọng cho Transactional Outbox, `ScheduledJob`, `FacultySyncTask` và `AuditLog REQUIRED`), giảm độ trễ mạng nội bộ và đơn giản hóa triển khai Docker <= 30 phút.

### 6.2. Nhóm B: Câu hỏi kỹ thuật xoáy sâu từng cơ chế

7. **Hỏi (`2.4.1`): `BCrypt` có giải mã lại mật khẩu gốc được không? Tại sao đăng nhập sai username không tồn tại lại không cập nhật bảng `Account`?**
   - *Đáp:* `BCrypt` là hàm băm một chiều có salt, không giải mã ngược được; khi đăng nhập hệ thống băm mật khẩu người dùng nhập rồi đối chiếu với `passwordHash`. Khi username không tồn tại, không có bản ghi `Account` nào để cập nhật `failedLoginAttempts`, nên hệ thống dùng bộ đếm cửa sổ 05 phút theo cặp `(username/IP)` tách biệt để chống brute-force/credential stuffing và ghi `AuditEvent` với `actorType = UNAUTHENTICATED`, đồng thời trả lỗi chung để không lộ danh sách tài khoản hợp lệ.
8. **Hỏi (`2.4.1`): Nếu chỉ dùng RBAC (`@PreAuthorize("hasRole('LECTURER')")`) thì đã đủ bảo vệ dữ liệu chưa?**
   - *Đáp:* Chưa đủ. RBAC chỉ chặn sai nhóm vai trò ở mức chức năng. Một giảng viên có vai trò `LECTURER` vẫn không được sửa đề tài của giảng viên khác, không được sửa tên/mục tiêu/chỉ tiêu của đề tài mình sau khi đã `APPROVED`, không được xem hồ sơ GPA/SĐT của SV không đăng ký đề tài mình, và không được tham gia hội đồng chấm đề tài mình hướng dẫn. Tất cả ràng buộc đó phải do tầng **Object-level Authorization** và kiểm tra trạng thái nghiệp vụ xử lý.
9. **Hỏi (`2.4.1`): Phân biệt fixed TTL 30 phút và sliding idle timeout 30 phút? Điều gì xảy ra với kết nối SSE khi hết 30 phút hoặc khi Admin khóa tài khoản?**
   - *Đáp:* Fixed TTL buộc người dùng đăng xuất sau đúng 30 phút kể từ lúc đăng nhập dù đang thao tác liên tục. Sliding idle timeout (dùng `lastAccessedAt` trong `SessionTokenStore`) chỉ hết hạn sau 30 phút không có yêu cầu nghiệp vụ hợp lệ. Gói heartbeat của SSE không được làm mới `lastAccessedAt`. Trước mỗi lần đẩy sự kiện SSE máy chủ kiểm tra lại phiên; khi Admin khóa tài khoản hoặc đổi vai trò, sau khi commit `UserDB`, `UserAccountManager` gọi `revokeByAccountId` và yêu cầu `SSE Publisher` đóng ngay các `SseEmitter` của tài khoản đó.
10. **Hỏi (`2.4.2`): Tại sao `BackupStorage` bắt buộc độc lập miền sự cố với `Internal Database Node` và `File Storage Node`?**
    - *Đáp:* Nếu lưu bản sao dự phòng ngay trên cùng ổ đĩa hoặc cùng máy chủ với MySQL và `FileStorage`, sự cố loại 2 (hỏng phần cứng, mất phân vùng lưu trữ chính hoặc mã độc mã hóa ổ đĩa) sẽ xóa sạch cả dữ liệu gốc lẫn bản sao lưu, khiến mục tiêu RPO <= 15 phút và RTO <= 02 giờ vô nghĩa.
11. **Hỏi (`2.4.2`): Tại sao phải cấu hình `innodb_flush_log_at_trx_commit = 1` và `sync_binlog = 1`?**
    - *Đáp:* Hai tham số này bảo đảm InnoDB redo log và MySQL binary log được đồng bộ xuống đĩa cứng trước khi xác nhận `COMMIT` cho ứng dụng. Nhờ đó ở sự cố loại 1 (sập tiến trình hoặc mất nguồn nhưng lưu trữ nguyên vẹn), InnoDB crash recovery giữ được RPO = 0 cho mọi giao dịch đã báo thành công, và binary log không bị hụt giao dịch khi sao lưu định kỳ <= 15 phút.
12. **Hỏi (`2.4.3`): Tại sao trong MySQL InnoDB (`REPEATABLE READ`), chỉ mở `@Transactional` rồi gọi `findById()` kiểm tra `currentApprovedStudents < maxQuota` vẫn bị vượt chỉ tiêu?**
    - *Đáp:* Ở mức `REPEATABLE READ`, câu lệnh `SELECT` thường đọc theo ảnh chụp (consistent snapshot) của thời điểm bắt đầu giao dịch, và Hibernate còn cache thực thể trong Persistence Context. Hai giao dịch song song có thể cùng đọc thấy `4/5`, cùng tăng lên `5/5` và cùng ghi đè nhau. Phải dùng **locking read** (`SELECT ... FOR UPDATE` / `LockModeType.PESSIMISTIC_WRITE`) để chặn giao dịch thứ hai chờ giao dịch thứ nhất commit rồi đọc lại trạng thái mới nhất từ CSDL.
13. **Hỏi (`2.4.3`): Trong bài toán chấm điểm nghiệm thu, tại sao vừa dùng Pessimistic Lock trên bản ghi điều phối lượt chấm, vừa dùng `@Version` trên `EvaluationRecord`?**
    - *Đáp:* Hai khóa giải quyết hai bài toán khác nhau. Khóa bi quan trên bản ghi điều phối lượt chấm bảo đảm khi hai thành viên cuối cùng nộp điểm song song, chỉ đúng một giao dịch đếm thấy đủ 100% và thực hiện tổng hợp `finalDefenseScore` (tránh cả hai đều đếm `< 100%` hoặc cả hai cùng tổng hợp). Còn `@Version` trên `EvaluationRecord` chặn ghi đè lỗi thời khi hai tab/phiên cùng sửa một phiếu điểm chưa chốt (`isFinalized = false`).
14. **Hỏi (`2.4.4`): Tại sao tách `NotificationRecipient` khỏi `Notification` thay vì giữ `isRead` ngay trên `Notification` như Domain Model ban đầu?**
    - *Đáp:* Nếu Admin gửi 1 thông báo chung tới 500 sinh viên mà `isRead` nằm trên `Notification`, một sinh viên bấm đọc sẽ làm biến mất trạng thái chưa đọc của 499 người còn lại (hoặc buộc phải nhân bản 500 bản ghi nội dung giống hệt nhau). Tách `NotificationRecipient` với `UNIQUE(notificationId, accountId)` lưu riêng `readAt` và `deliveryStatus` cho từng người nhận trong khi chỉ lưu nội dung 1 lần.
15. **Hỏi (`2.4.5`): Giả sử lịch đóng ca 10:00 (version 1) vừa được `TaskScheduler` lấy ra nhưng cùng mili-giây đó Admin đổi sang 12:00 (version 2) hoặc hủy ca. Điều gì ngăn job version 1 đóng nhầm ca?**
    - *Đáp:* `ScheduledJobHandler` không tin dữ liệu đã đọc trước lúc nhận việc. Sau `atomicClaim`, nó đọc lại `RegistrationShift` và đối chiếu `scheduleVersion` bên trong cùng giao thức khóa bi quan hoặc câu lệnh cập nhật có điều kiện (`WHERE id = ? AND schedule_version = ?`). Vì bản ghi đã lên version 2 hoặc chuyển `CANCELLED`, job version 1 phát hiện không khớp và chuyển sang `SKIPPED` mà không làm thay đổi trạng thái ca.
16. **Hỏi (`2.4.6`): Khi Admin bấm `retrySync(taskId)`, vì sao `FacultyManagementSystem` chỉ đưa tác vụ lại hàng đợi chứ không gọi thẳng `POST /faculty/sync` ngay trong HTTP request?**
    - *Đáp:* API Khoa là hệ thống ngoài có thể phản hồi chậm hoặc timeout. Nếu gọi trực tiếp trong `HttpRequestThread`, luồng phục vụ Web bị chặn lâu, dễ cạn thread pool và bỏ qua cơ chế retry/backoff chuẩn của `FacultySyncWorker`. Đưa lại vào hàng đợi với nguyên `approvedPayload` và `idempotencyKey` giúp HTTP phản hồi tức thì và giữ nhất quán một đường gửi duy nhất qua worker.
17. **Hỏi (`2.4.7`): Tại sao phải chạy `-maskScoreForAdmin(logs)` trên detached copy/DTO thay vì sửa trực tiếp trường `oldValue`/`newValue` trên danh sách `AuditLog` vừa truy vấn từ Hibernate?**
    - *Đáp:* Các thực thể do `AdminDB.findAuditLogs()` trả về nếu còn nằm trong Persistence Context là *managed entities*. Thay đổi trực tiếp giá trị thuộc tính trên chúng sẽ kích hoạt cơ chế Hibernate dirty checking sinh câu lệnh `UPDATE` khi flush, vừa vi phạm nguyên tắc append-only vừa vấp lỗi phân quyền DB grants (chỉ cho `INSERT`/`SELECT`). Chuyển sang bản sao tách rời (detached copy hoặc DTO) trước khi che điểm loại bỏ hoàn toàn rủi ro này.

### 6.3. Nhóm C: Tình huống biên và câu hỏi bẫy (Edge Cases)

18. **Hỏi: Nếu `FileStorage.write()` đã ghi tệp sạch xong nhưng bước `AttachmentDB.saveMetadata()` hoặc TX nghiệp vụ sau đó bị rollback thì sao?**
    - *Đáp:* Tệp trên `FileStorage` trở thành tệp mồ côi (không có `AttachmentMetadata` trỏ tới). Người dùng không thể truy cập tệp này vì mọi lượt tải đều qua `AttachmentDB.findById(fileId)`. Hệ thống xử lý bằng tác vụ nền định kỳ đối soát các `storageKey` không có metadata tương ứng để dọn dẹp ổ đĩa.
19. **Hỏi: Điều gì xảy ra nếu `Propagation.REQUIRES_NEW` trong `AuditLogSystem` được gọi từ một phương thức private trong cùng lớp?**
    - *Đáp:* Spring tạo transaction bằng cơ chế AOP proxy bao ngoài bean. Gọi nội bộ cùng bean (*self-invocation*) không đi qua proxy nên `REQUIRES_NEW` bị bỏ qua và vẫn chạy chung giao dịch cũ, làm mất log khi giao dịch chính rollback. Vì vậy thiết kế tách rõ `AuditLogSystem` thành bean độc lập được gọi qua `IAuditLogSystem` (hoặc dùng `TransactionTemplate`), và lệnh tạo `OutboxEvent` cảnh báo an ninh trong kịch bản từ chối cũng phải chạy trong giao dịch độc lập này.
20. **Hỏi: Sau sự cố loại 2, CSDL được khôi phục về mốc 10 phút trước, khi đó một số `OutboxEvent` hoặc `FacultySyncTask` thực tế đã gửi trước khi sập lại quay về trạng thái `PENDING`. Hệ thống xử lý thế nào?**
    - *Đáp:* Ở quy trình sau phục hồi (`reconcileBusinessIntegrityAndAttachmentChecksums`), hệ thống bắt buộc rà soát các tác vụ nền chưa hoàn tất. Với `FacultySyncTask`, việc gửi lại mang cùng `idempotencyKey` giúp phía Khoa nhận diện nếu hỗ trợ idempotency; với Email/SMTP không có bảo đảm exactly-once, cần kiểm soát trạng thái và chấp nhận nguy cơ gửi lại ở sự cố loại 2 thay vì bỏ sót thông báo quan trọng.
21. **Hỏi: Có thể khẳng định chắc chắn hệ thống đạt 500 CCU, độ trễ SSE < 1 giây, RPO <= 15 phút và RTO <= 2 giờ ngay từ bản thiết kế này không?**
    - *Đáp:* Không. Tài liệu thiết kế đưa ra kiến trúc và cơ chế hướng đến các chỉ tiêu NFR đó (HikariCP, tách thread pool, khóa mức dòng, Transactional Outbox, SSE, binary log, Docker). Việc đạt hay không chỉ được chứng minh qua kiểm thử tải (load/stress test), đo độ trễ thực tế và diễn tập khôi phục sau sự cố (DR drill) ở giai đoạn cài đặt và kiểm thử.

### 6.4. Danh sách 7 điều không được khẳng định quá mức khi bảo vệ

1. Không nói thứ tự khóa loại bỏ 100% deadlock (chỉ giảm mạnh deadlock; vẫn cần rollback và retry có giới hạn trong TX mới).
2. Không nói Transactional Outbox bảo đảm gửi Email *exactly-once* (chỉ bảo đảm đồng bộ ghi nhận với TX và phân phối *at-least-once* có kiểm soát chống trùng).
3. Không nói `revokeNotification()` thu hồi được Email đã rời máy chủ SMTP (chỉ ẩn trên Web và hủy các `OutboxEvent` chưa gửi).
4. Không nói `executeFallbackRecovery()` tự phục hồi được mọi worker bị treo khi JVM vẫn sống (nó phục hồi job `RUNNING` bị gián đoạn và job lỡ hạn khi ứng dụng khởi động lại).
5. Không nói `AuditLog` bất biến tuyệt đối trước mọi quản trị viên hạ tầng (chỉ bất biến qua ứng dụng và tài khoản DB ứng dụng; DBA đặc quyền thuộc ranh giới vận hành).
6. Không nói API Nhà trường/Khoa đã tích hợp hệ thống sản xuất thật (trong phạm vi đồ án, dịch vụ ngoài được mô phỏng qua REST API mock theo hợp đồng giả lập).
7. Không nói các chỉ tiêu 500 CCU, < 1s, 99.5% uptime, RPO/RTO đã được kiểm chứng xong (đây là mục tiêu thiết kế cần xác nhận bằng kiểm thử và diễn tập).

---

## 7. Bảng phản xạ nhanh 60 giây cho buổi bảo vệ

| Cơ chế | 1 câu chốt bản chất | 3 từ khóa phải bật ra ngay | 1 bẫy kỹ thuật cần nhớ |
| :--- | :--- | :--- | :--- |
| **1. Bảo mật (`2.4.1`)** | Đúng người, đúng phiên, đúng quyền đối tượng và tệp sạch trước khi lưu. | `BCrypt` + `SessionTokenStore` (MySQL idle 30p); `@PreAuthorize` + Object-level; `ClamAV` đồng bộ + `AttachmentMetadata`. | Heartbeat SSE không gia hạn 30p; sai tài khoản không tồn tại không ghi bảng `Account`. |
| **2. Lưu trữ (`2.4.2`)** | Dữ liệu quan hệ bền vững qua 6 `*DB`, tách tệp lớn và có đường phục hồi theo RPO/RTO. | `MySQL InnoDB` + `JPA/Hibernate` + `HikariCP`; `FileStorage` + `storageKey`; `02:00 full` + `binlog <= 15p`. | `flush()` chưa phải `commit()`; không dùng chung `EntityManager` giữa các luồng. |
| **3. Giao dịch (`2.4.3`)** | Giữ dữ liệu đúng dưới tranh chấp đồng thời bằng khóa + ràng buộc đa lớp. | `@Transactional`; `SELECT ... FOR UPDATE` (`Account -> ResearchTopic`); `UNIQUE` + `@Version`. | Phải locking read dưới `REPEATABLE READ`; cấm gọi Email/API ngoài trong TX giữ khóa. |
| **4. Giao tiếp (`2.4.4`)** | Gắn chặt phát thông báo với giao dịch nghiệp vụ và phân phối bất đồng bộ sau commit. | `Transactional Outbox` (`OutboxEvent`); `NotificationRecipient` (`UNIQUE`); `NotificationWorker` -> `SSE` / `Spring Mail`. | SMTP chỉ đạt *at-least-once*; không thu hồi được Email đã gửi rời SMTP. |
| **5. Tiến trình nền (`2.4.5`)** | Lập lịch bền vững, chạy đúng phiên bản lịch và phục hồi đủ 100% job lỡ khi restart. | `ScheduledJob` (8 thuộc tính, `scheduleVersion`); `TaskSchedulerThread` -> `ScheduledJobHandler`; `executeFallbackRecovery`. | Worker ở Business Services không gọi ngược Application Manager; hạn luôn theo đồng hồ máy chủ. |
| **6. Hệ thống ngoài (`2.4.6`)** | Cô lập hợp đồng ngoài qua Proxy/Adapter, tách biệt đọc đồng bộ (Trường) và đẩy bền vững (Khoa). | `IUniversityDBSystem` (read-only); `IFacultyManagementSystem` + `FacultySyncTask` (`approvedPayload` + `idempotencyKey`); `Spring RestClient`. | Đóng băng payload ngay trong TX đóng ca; phân tách lỗi retryable (`5xx/408/429`) với `400/404/422`. |
| **7. Ghi nhật ký (`2.4.7`)** | Lưu dấu vết kiểm toán 24 tháng bất biến và tuân thủ tách bạch quyền xem điểm của Admin. | `IAuditLogSystem` + `AdminDB` (DB grants `INSERT/SELECT`); `REQUIRED` vs `REQUIRES_NEW`; `-maskScoreForAdmin`. | `REQUIRES_NEW` tránh self-invocation; che điểm trên detached copy/DTO tránh Hibernate dirty checking `UPDATE`. |
