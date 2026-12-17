# Tài liệu chuẩn bị bảo vệ phần Thiết kế kiến trúc (Assignment 3)

**Dự án:** Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) - Nhóm 1 (ĐH Công nghệ - ĐHQGHN)
**Phạm vi tài liệu nguồn (đã đối chiếu bản mới nhất trên Google Drive):**
1. `Tài liệu về xác định các phần tử thiết kế` (Identify Design Elements - IDE)
2. `Tài liệu về xác định các cơ chế thiết kế` (Identify Design Mechanisms - DM, kèm bộ 8 hình chuẩn hóa UML 2.5)
3. `Tài liệu mô tả kiến trúc thực thi` (Describe the Run-time Architecture - RA)
4. `Tài liệu mô tả kiến trúc phân tán` (Describe Distribution - DA)

---

## 0. Mạch liên kết 4 tài liệu theo quy trình RUP

Bốn tài liệu trong thư mục `Thiết kế kiến trúc` tương ứng với 4 hoạt động kế tiếp trong pha tinh chỉnh kiến trúc (Refine the Architecture) của RUP:

| Thứ tự | Tài liệu (Hoạt động RUP) | Câu hỏi kiến trúc cần trả lời | Đầu ra bàn giao cho bước sau |
| :---: | :--- | :--- | :--- |
| 1 | **Xác định các phần tử thiết kế** (Identify Design Elements) | Hệ thống gồm những lớp thiết kế, hệ thống con, giao diện, gói và tầng kiến trúc nào? | 21 Form/View, 11 Manager/Coordinator, 20 Entity, 6 Subsystem + 6 Interface, 4 tầng logic, cấu trúc gói |
| 2 | **Xác định các cơ chế thiết kế** (Identify Design Mechanisms) | Các vấn đề kỹ thuật xuyên suốt (bảo mật, lưu trữ, giao dịch, giao tiếp, tiến trình nền, tích hợp ngoài, audit) được giải quyết bằng mẫu thiết kế và công nghệ nào? | 7 cơ chế cài đặt chuẩn hóa (25 sơ đồ tĩnh/động) + bản phác thảo ban đầu của Logical View, Process View, Deployment View |
| 3 | **Mô tả kiến trúc thực thi** (Describe the Run-time Architecture) | Các phần tử thiết kế chạy trong tiến trình và luồng nào? Vòng đời, tương tranh và phục hồi diễn ra ra sao? | 6 tiến trình (`<<process>>`), 3 nhóm luồng (`<<thread>>`), 19 lát cắt tiến trình theo UC, vòng đời khởi tạo/request/job/backup |
| 4 | **Mô tả kiến trúc phân tán** (Describe Distribution) | Các tiến trình đặt trên nút vật lý/logic nào? Giao tiếp qua mạng bằng giao thức gì và chịu lỗi ra sao? | Mô hình triển khai 3 cấp, 12 nút/tài nguyên, bổ sung gói `Application::Web API` và `Middleware::Web Transport & JSON`, chế độ lỗi và kế hoạch kiểm chứng NFR |

Mỗi tài liệu chỉ làm mịn phần việc của mình, kế thừa nguyên trạng hợp đồng của tài liệu trước. Ví dụ: gói `Web API` và `Web Transport & JSON` chỉ xuất hiện ở tài liệu phân tán (DA) khi chốt công nghệ giao tiếp HTTP/JSON/SSE, không làm thay đổi trách nhiệm nghiệp vụ của 11 lớp điều khiển hay 6 hệ thống con đã chốt ở IDE và DM.

---

## Phần 1. Tài liệu về xác định các phần tử thiết kế (IDE)

### 1.1. Vì sao hệ thống đưa ra đúng 6 hệ thống con (`<<subsystem>>`)?

Theo phương pháp luận RUP (Lecture 7: Identify Design Elements), một phần tử được đóng gói thành `<<subsystem>>` khi thỏa mãn một trong hai tiêu chí: đóng gói giao tiếp với hệ thống bên ngoài để cách ly sự thay đổi của API/giao thức, hoặc đóng gói một dịch vụ hạ tầng/nghiệp vụ phức tạp được tái sử dụng bởi nhiều lớp điều khiển. Nhóm chia 6 hệ thống con theo đúng 2 nhóm này:

**Nhóm 1: Đóng gói hệ thống bên ngoài (2 hệ thống con)**

1. **`UniversityDBSystem` (`IUniversityDBSystem`)**: Tách từ lớp biên phân tích `UniversityDBBoundary`. Nhiệm vụ duy nhất là gọi REST API chỉ đọc của Nhà trường để lấy học vụ sinh viên (GPA, CPA, lớp, khóa học) qua `syncStudentAcademicInfo(studentCode)`.
   - *Vì sao không để `StudentProfileManager` gọi trực tiếp API Nhà trường?* Nếu URL, định dạng JSON, cách xác thực API hoặc cơ chế xử lý timeout của Nhà trường thay đổi, logic nghiệp vụ hồ sơ sinh viên sẽ phải sửa theo. `UniversityDBSystem` đóng vai trò lớp thích nghi (Adapter/Proxy), giữ `StudentProfileManager` chỉ phụ thuộc vào chữ ký `IUniversityDBSystem`.
   - *Vì sao `UniversityDBSystem` không đảm nhận xác thực đăng nhập?* Theo quyết định `R-01`, toàn bộ tài khoản (`Account`, `AccountRole`, `Role`) đã được cấp phát và khởi tạo sẵn trong `UserDB` với mật khẩu băm `BCrypt` (`passwordHash`). Luồng đăng nhập dùng `AuthenticationProvider` của Spring Security truy vấn trực tiếp `UserDB`, tách biệt hoàn toàn khỏi API Nhà trường. Nhờ đó, khi API Nhà trường gặp sự cố hoặc timeout, người dùng vẫn đăng nhập làm việc bình thường.

2. **`FacultyManagementSystem` (`IFacultyManagementSystem`)**: Tách từ lớp biên phân tích `FacultySystemBoundary`. Nhiệm vụ là chốt snapshot danh sách đề tài, GVHD, nhóm sinh viên đã duyệt sau khi đóng ca đăng ký (`approvedPayload`), sinh `idempotencyKey`, lưu bền vững bản ghi `FacultySyncTask` trong cùng giao dịch đóng ca, và đẩy bất đồng bộ sang Hệ thống Quản lý Khoa (mục tiêu `<= 5 phút` khi kết nối khả dụng).
   - *Vì sao không gộp chung `UniversityDBSystem` và `FacultyManagementSystem` thành một hệ thống con tích hợp ngoài?* Hai hệ thống này ngược nhau hoàn toàn về bản chất: `UniversityDBSystem` đọc đồng bộ (`GET`), không lưu bảng trạng thái, lỗi thì giữ nguyên hồ sơ cũ; `FacultyManagementSystem` đẩy dữ liệu bất đồng bộ (`POST`), phải chốt snapshot bền vững vào `FacultySyncTask`, có worker chạy nền và cơ chế retry kèm `idempotencyKey`. Gộp lại sẽ phá vỡ tính gắn kết cao (High Cohesion).

**Nhóm 2: Đóng gói dịch vụ nghiệp vụ/hạ tầng phức tạp dùng chung (4 hệ thống con)**

3. **`NotificationSystem` (`INotificationSystem`)**: Phục vụ 9/11 lớp điều khiển và 3 hệ thống con khác (`BackgroundJobSchedulerSystem`, `AuditLogSystem`, `FileSecurityAndStorageSystem`).
   - *Vì sao đã có thực thể `Notification` mà vẫn cần `NotificationSystem`?* `Notification` chỉ là thực thể dữ liệu lưu nội dung thông báo. `NotificationSystem` đóng gói toàn bộ quy trình phức tạp: tách bản ghi `NotificationRecipient` riêng cho từng người nhận (giải quyết mâu thuẫn `R-10` khi broadcast cho hàng trăm người), ghi `OutboxEvent` trong cùng giao dịch nghiệp vụ, đẩy Web thời gian thực qua SSE (`< 1.0 giây` ở tải chuẩn), gửi Email bất đồng bộ qua SMTP, xử lý retry và thu hồi thông báo (`revokeNotification`). Nếu không đóng gói, 9 Manager sẽ phải tự lặp lại toàn bộ logic này.

4. **`FileSecurityAndStorageSystem` (`IFileSecurityAndStorageSystem`)**: Phục vụ 4 lớp điều khiển có nghiệp vụ tệp đính kèm (`StudentProfileManager` cho CV, `ReportTrackingManager` cho báo cáo, `TopicCatalogManager` cho tài liệu hướng dẫn, `GradeAppealManager` cho minh chứng khiếu nại).
   - *Vì sao phải đóng gói khép kín thành subsystem?* Đặc tả bổ sung (NFR 2.5.4) yêu cầu quét mã độc 100% tệp và chặn tuyệt đối định dạng thực thi nguy hiểm (`.exe`, `.bat`, `.sh`, `.vbs`, `.cmd`, `.msi`). Ở pha phân tích (Report 2), `GradeAppealManager` từng bỏ sót bước quét tệp (`R-03`). Khi đóng gói vào `FileSecurityAndStorageSystem`, bốn thao tác nội bộ `-verifyFileExtensionAndSize`, `-scanMalware`, `-storeAttachment`, `-verifyObjectLevelAuthorization` được đặt ở mức `private`, chỉ mở 2 cổng `uploadSecureAttachment` và `retrieveAttachment`. Không một lớp điều khiển nào ở tầng `Application` có thể lách qua bước quét ClamAV hay tự ghi thẳng xuống ổ đĩa.

5. **`BackgroundJobSchedulerSystem` (`IBackgroundJobSchedulerSystem`)**: Phục vụ `ScheduleAndCouncilManager`, `RegistrationShiftManager`, `AppointmentCoordinator` và quá trình khởi động của `SpringBoot`.
   - *Vì sao cần tách subsystem riêng thay vì dùng trực tiếp `@Scheduled` trong các Manager?* Hệ thống NCKH có nhiều sự kiện tự động diễn ra khi không có yêu cầu HTTP: đóng/mở cổng giai đoạn (`<= 1 phút`), mở/đóng ca đăng ký, kiểm tra quá hạn nộp báo cáo, nhắc lịch hẹn trước 30 phút, và chạy bù 100% tác vụ bị lỡ sau sự cố hạ tầng (NFR 2.3). Subsystem này tách biệt trách nhiệm: Manager chỉ khai báo việc gì cần làm vào lúc nào (lưu bản ghi `ScheduledJob` kèm `targetId` và `scheduleVersion`), còn việc quét lịch, chống chạy lại bản lịch cũ và phục hồi sau crash do subsystem đảm nhận.

6. **`AuditLogSystem` (`IAuditLogSystem`)**: Phục vụ 10/11 lớp điều khiển (toàn bộ trừ `AppointmentCoordinator`), cùng `BackgroundJobSchedulerSystem` và `FileSecurityAndStorageSystem`.
   - *Vì sao đã có thực thể `AuditLog` mà vẫn cần `AuditLogSystem`?* NFR 2.4 và 2.5.3 đặt ra hai yêu cầu nghiêm ngặt: ghi nhật ký bất biến lưu tối thiểu 24 tháng (chỉ cho `INSERT`/`SELECT`, chặn tuyệt đối sửa/xóa), và giải quyết xung đột `R-06` (Admin là người duy nhất được xem `AuditLog`, nhưng Ma trận RBAC cấm Admin xem điểm số). `AuditLogSystem` tập trung hóa định dạng `AuditEvent`, tách giao dịch `REQUIRED` (thao tác hợp lệ) với `REQUIRES_NEW` (thao tác bị từ chối/đăng nhập sai), kích hoạt cảnh báo an ninh qua `INotificationSystem`, và che giá trị điểm số phía máy chủ (`-maskScoreForAdmin`) trên bản sao dữ liệu trước khi trả cho Admin.

**Hai câu hỏi thường gặp về 6 subsystem:**
- *Vì sao không tách Xác thực/Bảo mật thành subsystem thứ 7?* Xác thực và phân quyền trong Spring Boot được hiện thực bằng bộ lọc hạ tầng (`SecurityFilterChain`), `AuthenticationProvider` chuẩn của Spring Security kết hợp `UserDB` nội bộ và `SessionTokenStore`. Các thao tác đăng nhập/đăng xuất do `AuthenticationManager` (tầng `Application`) điều phối trực tiếp, không có hệ thống xác thực ngoài nào cần đóng gói proxy.
- *6 subsystem có phải là 6 microservice hay 6 tiến trình độc lập không?* Không. Subsystem là đơn vị đóng gói ở khung nhìn logic (Logical View). Cả 6 subsystem đều triển khai cùng nhau trong một `ApplicationServerProcess` (Modular Monolith trên Spring Boot) để tránh độ trễ RPC và giữ chung ranh giới giao dịch MySQL.

---

### 1.2. Giải thích từng hình, từng liên kết và lực lượng trong IDE

#### Quy tắc chung về liên kết và lực lượng trên 6 biểu đồ bối cảnh hệ thống con (Hình 2.1.1 đến Hình 2.6.1)

Trước khi đi vào từng hình, cần nắm 4 quy ước UML mà nhóm áp dụng nhất quán theo mẫu chuẩn IBM RUP (Lecture 7):

1. **Quan hệ Association (nét liền) kèm lực lượng `0..1` ở cả hai đầu giữa `<<control>>` và `<<Interface>>`**:
   - Đầu phía `<<Interface>>` là `0..1`: tại một thời điểm tức thời khi đối tượng Manager thực thi một yêu cầu, nó có thể không gọi tới interface (ví dụ `StudentProfileManager.getExistingProfile()` chỉ đọc hồ sơ từ CSDL nội bộ, không gọi `IUniversityDBSystem`, tương ứng `0`), hoặc gọi tới đúng 1 giao diện dịch vụ (tương ứng `1`).
   - Đầu phía `<<control>>` là `0..1`: tại một thời điểm xét trong phiên tương tác, giao diện có thể chưa có thể hiện Manager cụ thể nào đang gọi nó (`0`) hoặc đang phục vụ 1 thể hiện Manager (`1`).
   - Cách ghi `0..1 — 0..1` bám sát mẫu Subsystem Context Diagram của IBM Payroll System để biểu thị liên kết sử dụng có điều kiện theo từng lời gọi, tránh hiểu nhầm thành quan hệ sở hữu lâu dài `1 — 1` hoặc `1 — *`.
2. **Quan hệ Interface Realization (nét đứt, mũi tên tam giác rỗng) từ `<<subsystem proxy>>` tới `<<Interface>>`**: khẳng định hệ thống con cam kết cài đặt đầy đủ mọi operation khai báo trong giao diện, đồng thời ẩn toàn bộ lớp nội bộ và phương thức `private` sau giao diện đó.
3. **Quan hệ Dependency (nét đứt, mũi tên mở) tới `<<entity>>`, `<<DTO>>`, `<<enumeration>>` và `<<Interface>>` khác**: dùng Dependency thay cho Association vì giao diện và subsystem không giữ tham chiếu sở hữu dài hạn tới các đối tượng dữ liệu này, mà chỉ nhận làm tham số đầu vào, trả về làm kết quả hoặc tạo/lưu tạm thời trong phạm vi lời gọi phương thức.
4. **Ranh giới ẩn thông tin giữa `<<Interface>>` và `<<subsystem proxy>>`**: `<<Interface>>` chỉ phụ thuộc vào các kiểu xuất hiện trên chữ ký phương thức công khai. Các thực thể kỹ thuật nội bộ (`FacultySyncTask`, `NotificationRecipient`, `SystemConfig`, `ScheduledJob`) và các giao diện phụ trợ (`IAuditLogSystem`, `INotificationSystem`, `IFacultyManagementSystem`) chỉ nối từ `<<subsystem proxy>>`, không nối từ `<<Interface>>`. Thiết kế này ngăn chi tiết cài đặt bị rò rỉ ra tầng `Application`.

---

#### Hình 2.1.1: Hệ thống con `UniversityDBSystem`

| Nguồn | Loại liên kết & Nhãn | Lực lượng | Đích | Lý do thiết kế |
| :--- | :--- | :---: | :--- | :--- |
| `StudentProfileManager` (`<<control>>`) | Association (`queries`) | `0..1` — `0..1` | `IUniversityDBSystem` (`<<Interface>>`) | Duy nhất `StudentProfileManager` cần đồng bộ GPA/CPA/lớp/khóa học (UC 2.3). Dùng `0..1` vì các thao tác đọc/sửa kỹ năng tự khai báo không cần gọi sang Nhà trường. |
| `UniversityDBSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IUniversityDBSystem` | Hiện thực `+syncStudentAcademicInfo(studentCode : String) : StudentProfile`. |
| `IUniversityDBSystem` | Dependency | (không có) | `StudentProfile` (`<<entity>>`) | Kiểu trả về của operation trong chữ ký giao diện là `StudentProfile`. |
| `UniversityDBSystem` | Dependency | (không có) | `StudentProfile` (`<<entity>>`) | Subsystem tạo và ánh xạ dữ liệu JSON học vụ từ API Nhà trường thành đối tượng `StudentProfile` để trả về. |

*Điểm lưu ý khi bảo vệ:* Hình 2.1.1 không có `AuthenticationManager` nối vào `IUniversityDBSystem` và không có `getAccountIdentity` do đã chốt `R-01` (xác thực hoàn toàn nội bộ trên `UserDB`).

---

#### Hình 2.2.1: Hệ thống con `FacultyManagementSystem`

| Nguồn | Loại liên kết & Nhãn | Lực lượng | Đích | Lý do thiết kế |
| :--- | :--- | :---: | :--- | :--- |
| `RegistrationShiftManager` (`<<control>>`) | Association (`exports`) | `0..1` — `0..1` | `IFacultyManagementSystem` (`<<Interface>>`) | Quản trị viên có thể đóng ca thủ công hoặc kích hoạt `retrySync(taskId)` qua `RegistrationShiftManager`. Dùng `0..1` vì thao tác tạo/hủy ca không gọi xuất dữ liệu. |
| `FacultyManagementSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IFacultyManagementSystem` | Hiện thực `+exportApprovedTopicsAndGroups(shift, topics) : String` và `+retrySync(taskId) : void`. |
| `IFacultyManagementSystem` | Dependency | (không có) | `RegistrationShift`, `ResearchTopic` | Hai thực thể xuất hiện trực tiếp trong danh sách tham số của `exportApprovedTopicsAndGroups`. |
| `FacultyManagementSystem` | Dependency | (không có) | `RegistrationShift`, `ResearchTopic` | Subsystem đọc thông tin ca và danh sách đề tài đã duyệt để đóng gói `approvedPayload`. |
| `FacultyManagementSystem` | Dependency (`persists`) | (không có) | `FacultySyncTask` (`<<entity>>`) | Subsystem lưu bền vững tác vụ đồng bộ (7 thuộc tính: `taskId`, `shiftId`, `approvedPayload`, `status`, `retryCount`, `nextRetryAt`, `idempotencyKey`) trong cùng TX đóng ca. `IFacultyManagementSystem` không phụ thuộc `FacultySyncTask` để ẩn chi tiết hàng đợi retry khỏi client. |

*Điểm lưu ý khi bảo vệ:* Khi ca đóng tự động theo lịch, đối tượng gọi `IFacultyManagementSystem` là `BackgroundJobSchedulerSystem` (qua `ScheduledJobHandler` ở tầng `Business Services`), được thể hiện ở Hình 2.5.1 thay vì để `BackgroundJobSchedulerSystem` gọi ngược lên `RegistrationShiftManager`.

---

#### Hình 2.3.1: Hệ thống con `NotificationSystem`

| Nguồn | Loại liên kết & Nhãn | Lực lượng | Đích | Lý do thiết kế |
| :--- | :--- | :---: | :--- | :--- |
| 9 lớp `<<control>>` (`ReportTrackingManager`, `TopicRegistrationManager`, `TopicCatalogManager`, `ScheduleAndCouncilManager`, `CouncilEvaluationManager`, `AppointmentCoordinator`, `UserAccountManager`, `GradeAppealManager`, `RegistrationShiftManager`) | Association (`notifies`) | `0..1` — `0..1` | `INotificationSystem` (`<<Interface>>`) | 9 lớp điều khiển phát sinh sự kiện nghiệp vụ cần báo cho người dùng qua Web/Email. Dùng `0..1` vì không phải mọi thao tác trên Manager đều gửi thông báo (ví dụ `TopicCatalogManager` tra cứu đề tài không gửi thông báo, chỉ gửi khi đề xuất/cập nhật). |
| `NotificationSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `INotificationSystem` | Hiện thực 4 operation: `sendUserNotification`, `broadcastNotification`, `revokeNotification`, `markAsRead`. |
| `INotificationSystem` | Dependency | (không có) | `Account`, `Notification` | Hai kiểu tham số xuất hiện trong chữ ký 4 phương thức công khai. |
| `NotificationSystem` | Dependency | (không có) | `Account`, `Notification` | Subsystem sử dụng thông tin người nhận (`Account`) và nội dung (`Notification`) để lưu và định tuyến. |
| `NotificationSystem` | Dependency (`manages`) | (không có) | `NotificationRecipient` (`<<entity>>`) | Subsystem quản lý bảng trung gian 4 thuộc tính (`notificationId`, `accountId`, `readAt`, `deliveryStatus`) để tách trạng thái đọc/gửi cho từng người nhận (`R-10`). Giao diện `INotificationSystem` không lộ thực thể này ra ngoài. |

*Vì sao thiếu 2 lớp điều khiển trong 11 Manager?* `AuthenticationManager` không gọi trực tiếp `INotificationSystem` vì cảnh báo đăng nhập sai vượt ngưỡng do `AuditLogSystem` kích hoạt qua `INotificationSystem` (Hình 2.6.1). `StudentProfileManager` chỉ cập nhật hồ sơ cá nhân của chính sinh viên, không có yêu cầu gửi thông báo cho tác nhân khác.

---

#### Hình 2.4.1: Hệ thống con `FileSecurityAndStorageSystem`

| Nguồn | Loại liên kết & Nhãn | Lực lượng | Đích | Lý do thiết kế |
| :--- | :--- | :---: | :--- | :--- |
| 4 lớp `<<control>>` (`TopicCatalogManager`, `StudentProfileManager`, `ReportTrackingManager`, `GradeAppealManager`) | Association (`uses`) | `0..1` — `0..1` | `IFileSecurityAndStorageSystem` (`<<Interface>>`) | Đúng 4 Manager có nghiệp vụ tải lên/tải xuống tệp (tài liệu hướng dẫn, CV, báo cáo tiến độ/tổng kết, minh chứng khiếu nại). Dùng `0..1` vì các thao tác chỉ sửa text (không đính kèm tệp) không gọi interface này. |
| `FileSecurityAndStorageSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IFileSecurityAndStorageSystem` | Hiện thực 2 operation công khai (`uploadSecureAttachment`, `retrieveAttachment`) và đóng gói 4 operation `private` (`-verifyFileExtensionAndSize`, `-scanMalware`, `-storeAttachment`, `-verifyObjectLevelAuthorization`). |
| `IFileSecurityAndStorageSystem` | Dependency | (không có) | `FileData` (`<<DTO>>`), `AttachmentMetadata` (`<<entity>>`), `AttachmentType` (`<<enumeration>>`) | Ba kiểu tham số/trả về trong chữ ký giao diện (`AttachmentType` gồm 4 hằng: `CV`, `PROGRESS_REPORT`, `GUIDANCE_DOC`, `APPEAL_EVIDENCE`). |
| `FileSecurityAndStorageSystem` | Dependency | (không có) | `FileData`, `AttachmentMetadata`, `SystemConfig`, `AttachmentType` | Ngoài 3 kiểu của hợp đồng, subsystem đọc `SystemConfig` để lấy ngưỡng dung lượng động (`5 MB` CV, `50 MB` loại khác) mà không cần client truyền vào. |
| `FileSecurityAndStorageSystem` | Dependency | (không có) | `IAuditLogSystem`, `INotificationSystem` | Khi phát hiện mã độc hoặc lỗi quét ClamAV, subsystem tự ghi `AuditEvent` độc lập (`REQUIRES_NEW`) và gửi cảnh báo cho Admin qua interface, không phụ thuộc cài đặt cụ thể của hai subsystem kia. |

---

#### Hình 2.5.1: Hệ thống con `BackgroundJobSchedulerSystem`

| Nguồn | Loại liên kết & Nhãn | Lực lượng | Đích | Lý do thiết kế |
| :--- | :--- | :---: | :--- | :--- |
| 3 lớp `<<control>>` (`AppointmentCoordinator`, `ScheduleAndCouncilManager`, `RegistrationShiftManager`) | Association (`schedules`) | `0..1` — `0..1` | `IBackgroundJobSchedulerSystem` (`<<Interface>>`) | Ba lớp điều khiển tạo/thay đổi các mốc thời gian tự động (nhắc lịch hẹn trước 30 phút, cổng giai đoạn & hạn báo cáo đợt NCKH, mở/đóng ca đăng ký). Dùng `0..1` vì các thao tác truy vấn hoặc từ chối không đặt lịch. |
| `BackgroundJobSchedulerSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IBackgroundJobSchedulerSystem` | Hiện thực 6 operation công khai (`schedulePhaseGateJobs`, `scheduleShiftJobs`, `scheduleAppointmentReminder`, `cancelAppointmentReminder`, `scheduleReportDeadlineJob`, `executeFallbackRecovery`). |
| `IBackgroundJobSchedulerSystem` | Dependency | (không có) | `ResearchPeriod`, `RegistrationShift`, `Appointment` | Ba thực thể làm tham số đầu vào cho các phương thức lập lịch. |
| `BackgroundJobSchedulerSystem` | Dependency | (không có) | `ResearchPeriod`, `RegistrationShift`, `Appointment` | Subsystem trích xuất mã định danh (`targetId`) và mốc thời gian từ các thực thể này. |
| `BackgroundJobSchedulerSystem` | Dependency (`persists`) | (không có) | `ScheduledJob` (`<<entity>>`) | Lưu bền vững 8 thuộc tính (`jobId`, `jobType`, `targetId`, `scheduledAt`, `status`, `retryCount`, `nextRetryAt`, `scheduleVersion`) để phục hồi sau crash và chống chạy job lỗi thời. |
| `BackgroundJobSchedulerSystem` | Dependency (`uses`) | (không có) | `IFacultyManagementSystem`, `INotificationSystem`, `IAuditLogSystem` | Khi job đến hạn, worker bên trong tầng `Business Services` (`ScheduledJobHandler`) gọi trực tiếp các giao diện này để chốt đồng bộ Khoa, phát thông báo nhắc hẹn/đóng mở cổng và ghi nhật ký thay đổi tự động, tuyệt đối không gọi ngược lên tầng `Application`. |

*Vì sao `ReportTrackingManager` không nằm trong Hình 2.5.1?* Theo chỉnh sửa thống nhất giữa IDE và DM, hạn nộp báo cáo được Trưởng khoa cấu hình khi lập lịch đợt NCKH tại `ScheduleAndCouncilManager` (`scheduleReportDeadlineJob`). Khi sinh viên nộp báo cáo, `ReportTrackingManager` đối chiếu trực tiếp với đồng hồ máy chủ, không phải nơi đăng ký job định kỳ.

---

#### Hình 2.6.1: Hệ thống con `AuditLogSystem`

| Nguồn | Loại liên kết & Nhãn | Lực lượng | Đích | Lý do thiết kế |
| :--- | :--- | :---: | :--- | :--- |
| 10 lớp `<<control>>` (tất cả 11 Manager trừ `AppointmentCoordinator`) | Association (`logs to`) | `0..1` — `0..1` | `IAuditLogSystem` (`<<Interface>>`) | Đáp ứng độ phủ 100% sự kiện trọng yếu của NFR 2.4 (`R-05`). Dùng `0..1` vì thao tác đọc/tra cứu thông thường trên một số Manager không ghi audit, còn `UserAccountManager` dùng thêm `retrieveAuditLogs(filter)`. |
| `AuditLogSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IAuditLogSystem` | Hiện thực `+recordImmutableLog(event : AuditEvent) : AuditLog`, `+retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>`, và đóng gói phương thức riêng `-maskScoreForAdmin(logs) : List<AuditLog>`. |
| `IAuditLogSystem` | Dependency | (không có) | `AuditEvent` (`<<DTO>>`), `AuditLogFilter` (`<<DTO>>`), `AuditLog` (`<<entity>>`) | Các kiểu tham số và giá trị trả về của 2 operation công khai. |
| `AuditLogSystem` | Dependency | (không có) | `AuditEvent`, `AuditLogFilter`, `AuditLog` | Chuyển đổi `AuditEvent` sang thực thể `AuditLog` append-only, lọc theo `AuditLogFilter` và che điểm trước khi trả về. |
| `AuditLogSystem` | Dependency (`alerts`) | (không có) | `INotificationSystem` | Khi nhận sự kiện an ninh nghiêm trọng (đăng nhập sai vượt ngưỡng 5 lần/5 phút, vượt quyền 403), `AuditLogSystem` chủ động phát cảnh báo Admin qua `INotificationSystem` trong vòng `<= 1 phút`. |

*Vì sao `AppointmentCoordinator` không nối vào `IAuditLogSystem`?* NFR 2.4 liệt kê danh mục sự kiện bắt buộc ghi nhật ký gồm đăng nhập, đề tài, phê duyệt/hủy SV, tệp, báo cáo, điểm số, job nền, ca đăng ký, thu hồi thông báo và khóa/mở tài khoản; lịch hẹn trao đổi thông thường giữa SV và GVHD không thuộc nhóm sự kiện an ninh hay thay đổi kết quả học thuật bắt buộc ghi `AuditLog`.

---

#### Hình 5.1: Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc (4 tầng)

Biểu đồ gồm 4 gói mang stereotype `<<layer>>` xếp từ trên xuống: `Presentation` -> `Application` -> `Business Services` -> `Middleware`.
- **Ba mũi tên phụ thuộc nét đứt chuẩn (`Presentation ..> Application`, `Application ..> Business Services`, `Business Services ..> Middleware`)**: bảo đảm kiến trúc phân tầng một chiều, không có phụ thuộc ngược từ tầng dưới lên tầng trên.
- **Một mũi tên phụ thuộc trực tiếp có chủ ý (`Application ..> Middleware`)**: thể hiện kiến trúc phân tầng linh hoạt (Relaxed Layered Architecture). Tầng `Application` chỉ được phép sử dụng trực tiếp đúng 2 gói hạ tầng của `Middleware`:
  1. `Security Framework`: dùng annotation `@PreAuthorize` và cơ chế xác thực/quản lý phiên của Spring Security.
  2. `ORM & RDBMS Driver`: dùng annotation `@Transactional` khai báo ranh giới giao dịch ở mức điều phối ca sử dụng.
- Mọi thao tác đọc/ghi CSDL thực tế của `Application` vẫn đi qua `Business Services::Persistence`, không gọi JDBC trực tiếp.

---

#### Hình 6.1: Biểu đồ quan hệ phụ thuộc giữa các gói

Hình 6.1 mở rộng Hình 5.1 xuống cấp gói (package) với hệ thống mũi tên màu phân nhóm rõ ràng:

1. **`Presentation` -> 6 gói hoạt động của `Application`** (6 mũi tên nét đứt đen): 21 Form/View chỉ gọi vào 6 gói hoạt động (`User Activities`, `Council Activities`, `Student Activities`, `Student & Lecturer Activities`, `Admin Activities`, `Dean Activities`), không nhảy cóc xuống `Domain`, `Persistence` hay `Middleware`.
2. **6 gói hoạt động của `Application` -> 3 gói của `Business Services`**:
   - 6 mũi tên **vàng** vào `Domain`: các Manager thao tác trên các thực thể miền.
   - 6 mũi tên **đen** vào `ExternalSystemInterfaces`: các Manager chỉ gọi giao diện hệ thống con, **không có bất kỳ mũi tên nào nối trực tiếp từ `Application` xuống 6 `<<subsystem>>`** (nguyên lý Dependency Inversion).
   - 6 mũi tên **xanh lá** vào `Persistence`: các Manager truy xuất dữ liệu qua `UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`.
3. **`Application` -> 2 gói `Middleware`** (2 mũi tên đen từ khung `<<layer>> Application`): nối vào `Security Framework` và `ORM & RDBMS Driver` đúng theo ngoại lệ của Hình 5.1.
4. **Phụ thuộc nội bộ bên trong `Domain`** (mũi tên **cam** nét đứt, tạo thành đồ thị không chu trình DAG):
   - `ResearchTopic ..> User` (đề tài gắn GVHD, đăng ký gắn SV).
   - `Interaction ..> User` và `Interaction ..> ResearchTopic` (lịch hẹn gắn SV/GV và đề tài; thông báo gắn tài khoản nhận).
   - `Evaluation ..> User` và `Evaluation ..> ResearchTopic` (phân công hội đồng/chấm điểm gắn thành viên hội đồng và đề tài).
   - `Admin ..> User` (`AuditLog`, `SystemErrorReport` gắn tài khoản tác nhân).
   - `User` không phụ thuộc ngược vào 5 gói còn lại, đóng vai trò gói nền tảng của `Domain`. `Attachment` (`AttachmentMetadata`) đứng độc lập để tránh phụ thuộc vòng.
5. **Tương tác nội bộ trong `Business Services`**:
   - `ExternalSystemInterfaces ..> Domain` (mũi tên đen): chữ ký 6 interface sử dụng các thực thể miền.
   - `Persistence ..> Domain` (mũi tên đen) và `Persistence ..> ORM & RDBMS Driver` (mũi tên đen): lớp `*DB` ánh xạ thực thể miền xuống MySQL qua JPA/Hibernate.
   - **6 `<<subsystem>>` --|> `ExternalSystemInterfaces`** (6 mũi tên **tím/hồng** Interface Realization): toàn bộ 6 hệ thống con hiện thực giao diện của mình.
   - **5 `<<subsystem>>` ..> `Persistence`** (5 mũi tên **đỏ**): `BackgroundJobSchedulerSystem`, `NotificationSystem`, `AuditLogSystem`, `FacultyManagementSystem`, `FileSecurityAndStorageSystem` đều cần lưu bảng dữ liệu/bảng kỹ thuật xuống MySQL. **Riêng `UniversityDBSystem` không có mũi tên đỏ tới `Persistence`** vì nó chỉ đọc API Nhà trường trả về `StudentProfile`, còn bước lưu cập nhật vào `UserDB` do `StudentProfileManager` điều phối trong giao dịch cục bộ.
   - **6 `<<subsystem>>` ..> các gói con của `Domain`**:
     - `UniversityDBSystem`, `NotificationSystem`, `AuditLogSystem` -> `Domain::User` (mũi tên xanh lá).
     - `BackgroundJobSchedulerSystem`, `FacultyManagementSystem` -> `Domain::ResearchTopic` (mũi tên đen).
     - `BackgroundJobSchedulerSystem`, `NotificationSystem` -> `Domain::Interaction` (mũi tên hồng nhạt).
     - `AuditLogSystem` -> `Domain::Admin` (mũi tên vàng).
     - `FileSecurityAndStorageSystem` -> `Domain::Admin` (đọc `SystemConfig`) và `Domain::Attachment` (tạo `AttachmentMetadata`) (mũi tên đen).
6. **6 `<<subsystem>>` -> 4 gói của `Middleware`** (không subsystem nào nối thẳng `ORM & RDBMS Driver` vì mọi thao tác DB đi qua `Persistence`):
   - Mũi tên **vàng** tới `Security Framework`: `FileSecurityAndStorageSystem` (kiểm soát quyền tải tệp mức đối tượng), `AuditLogSystem` (kiểm soát quyền tra cứu nhật ký).
   - Mũi tên **đen** tới `HTTP & Mail Client`: `UniversityDBSystem`, `NotificationSystem`, `FacultyManagementSystem`.
   - Mũi tên **xanh dương đậm** tới `File Storage & Malware Scanner Engine`: `FileSecurityAndStorageSystem`.
   - Mũi tên **xanh ngọc** tới `Scheduler & Async Execution Engine`: `BackgroundJobSchedulerSystem`, `NotificationSystem`, `FacultyManagementSystem`.

---

### 1.3. Giải thích các bảng ánh xạ trong IDE

#### Bảng 3.1: Ánh xạ 40 lớp phân tích sang phần tử thiết kế

Nhóm áp dụng 4 mẫu ánh xạ chuẩn RUP dựa trên nguyên lý Single Responsibility (SRP), High Cohesion và Low Coupling:

1. **Ánh xạ 1:1 (giữ nguyên khi trách nhiệm đã đơn nhất):**
   - Boundary: `SignInForm`, `TopicSearchForm`, `StudentProfileForm`, `TopicRegistrationForm`.
   - Control: `AuthenticationManager`, `TopicCatalogManager`, `ReportTrackingManager`, `AppointmentCoordinator`, `ScheduleAndCouncilManager`.
   - Entity: 15 thực thể lõi giữ nguyên 1:1 (`Account`, `StudentProfile`, `ResearchPeriod`, `RegistrationShift`, `ResearchTopic`, `TopicRegistration`, `ProgressReport`, `CouncilAssignment`, `EvaluationRecord`, `GradeAppeal`, `Appointment`, `Notification`, `SystemErrorReport`, `AuditLog`, `SystemConfig`).

2. **Ánh xạ 1:N (tách các lớp phân tích ôm đồm nhiều vai trò/luồng nghiệp vụ):**
   - **6 lớp Boundary được tách thành 17 Form/View chuyên biệt** (tổng tầng Presentation = `4 + 17 = 21` lớp):
     - `ReportSubmissionForm` -> `ReportSubmissionForm` (SV nộp) + `ReportTrackingForm` (GVHD theo dõi/chấm quá trình). Tách theo 2 tác nhân và quyền thao tác khác nhau.
     - `AppointmentForm` -> `AppointmentBookingForm` (SV đặt) + `AppointmentManagementForm` (GVHD xác nhận/từ chối và cấu hình lịch rảnh).
     - `TopicManagementForm` -> `TopicProposalForm` (đề xuất đề tài) + `ApplicantApprovalForm` (xét duyệt đơn SV) + `TopicSupervisionForm` (quản lý đề tài hướng dẫn và tài liệu). Tách 3 giai đoạn vòng đời khác nhau của GVHD.
     - `CouncilEvaluationForm` -> `TopicApprovalForm` (HĐ duyệt đề tài) + `DefenseEvaluationForm` (HĐ chấm nghiệm thu) + `GradeAppealSubmissionForm` (SV gửi khiếu nại) + `AppealResolutionForm` (HĐ phúc khảo xử lý). Tách rõ giao diện của SV và HĐ khoa ở 3 giai đoạn khác nhau.
     - `DeanManagementView` -> `PeriodScheduleForm` + `CouncilAssignmentForm` + `PeriodReportStatisticalView`. Tách theo 3 UC độc lập của Trưởng khoa.
     - `AdminManagementView` -> `UserAccountManagementForm` + `RegistrationShiftManagementForm` + `SystemConfigAndErrorForm`. Tách theo 3 mảng quản trị độc lập.
   - **3 lớp Control được tách thành 6 Manager chuyên biệt** (tổng tầng Application = `5 + 6 = 11` lớp):
     - `RegistrationManager` -> `StudentProfileManager` (quản lý hồ sơ SV, gọi `IUniversityDBSystem` và upload CV) + `TopicRegistrationManager` (đăng ký đề tài, khóa bi quan xét duyệt chỉ tiêu 1-5 SV). Tách để hồ sơ học vụ không trộn lẫn với giao dịch tranh chấp chỉ tiêu.
     - `EvaluationAndAppealManager` -> `CouncilEvaluationManager` (duyệt đề tài, chấm nghiệm thu đồng thời 100%) + `GradeAppealManager` (nộp và xử lý khiếu nại hạn 7 ngày làm việc, quét tệp minh chứng). Tách để kiểm soát ranh giới độc lập giữa hội đồng chấm ban đầu và hội đồng phúc khảo.
     - `AdminAndShiftManager` -> `UserAccountManager` (RBAC, khóa/mở tài khoản, thu hồi phiên, tra cứu audit) + `RegistrationShiftManager` (tạo/hủy ca đăng ký, lập lịch mở/đóng ca, kích hoạt đồng bộ Khoa). Tách hoàn toàn quản trị bảo mật với vận hành ca đăng ký.

3. **Ánh xạ N:M tái cấu trúc kế thừa chồng lấp (`R-04`):**
   - Ở Report 2, `Account` có 5 lớp con `{overlapping}` (`StudentAccount`, `LecturerAccount`, `CouncilMemberAccount`, `DeanAccount`, `AdminAccount`). Trong thực tế, một giảng viên có thể đồng thời là GVHD, Thành viên Hội đồng và Trưởng khoa. Ngôn ngữ Java không hỗ trợ đa kế thừa lớp và RDBMS khó ánh xạ kế thừa chồng lấp động.
   - Nhóm tái cấu trúc thành 3 thực thể `Account` - `AccountRole` (`UNIQUE(accountId, roleId)`) - `Role`. Các thuộc tính học vụ riêng của sinh viên (`studentCode`, `className`, `academicYear`) đặt trong `StudentProfile`; các thuộc tính nhân sự mở rộng (`lecturerCode`, `academicTitle`, `specialization`, `generalScheduleNote`, `expertiseArea`, `facultyName`, `termPeriod`, `adminLevel`) gắn theo `accountId` ở hồ sơ mở rộng.

4. **Ánh xạ Boundary hệ thống ngoài -> Subsystem + Interface:**
   - `UniversityDBBoundary` -> `UniversityDBSystem` + `IUniversityDBSystem`.
   - `FacultySystemBoundary` -> `FacultyManagementSystem` + `IFacultyManagementSystem`.

*Lưu ý phạm vi (`R-11`):* Report 2 mới phân tích 19 UC (`2.1` đến `2.19`); 9 UC còn lại trong Use Case Model (như Báo cáo lỗi hệ thống `3.4`, Tạo báo cáo đợt NCKH `3.23`, Phản hồi báo cáo yêu cầu `3.27`) chưa tách lớp Control riêng, nên `SystemConfigAndErrorForm`, `PeriodReportStatisticalView`, `SystemErrorReport` và `SystemConfig` được giữ sẵn để gán Control khi mở rộng phân tích.

#### Bảng 3.2: Các phần tử thiết kế phát sinh từ cơ chế phân tích

| Phần tử phát sinh | Vì sao ở pha phân tích chưa có mà sang thiết kế phải thêm? | Gói sở hữu |
| :--- | :--- | :--- |
| `Role`, `AccountRole` | Giải quyết RBAC đa vai trò thay 5 lớp tài khoản con chồng lấp (`R-04`). | `Domain::User` |
| `StudentPeriodMembership` | Tạo ràng buộc `UNIQUE(studentId, periodId)` ở mức CSDL để chặn tuyệt đối 1 SV trúng tuyển 2 đề tài trong cùng đợt khi có 2 GVHD duyệt đồng thời (`R-07`). | `Domain::ResearchTopic` |
| `NotificationRecipient` | Tách `readAt` và `deliveryStatus` khỏi `Notification` để theo dõi trạng thái đọc/gửi riêng cho từng người khi broadcast (`R-10`). | `Domain::Interaction` |
| `AttachmentMetadata` | Thay thế các chuỗi `*Url` công khai ở Report 2 (`R-09`); lưu `fileId`, `storageKey`, `checksum`, `scanStatus`, `storageStatus` để tải qua máy chủ có kiểm tra quyền đối tượng và phát hiện tệp thiếu sau restore. | `Domain::Attachment` |
| `FileData`, `AttachmentType`, `AuditEvent`, `AuditLogFilter` | Hợp đồng dữ liệu (DTO/enum) tại biên giao diện subsystem, giúp tầng `Application` không phụ thuộc cấu trúc lưu trữ nội bộ. Không tạo bảng trong MySQL. | `ExternalSystemInterfaces` |
| `FacultySyncTask` | Lưu bền vững `approvedPayload`, `idempotencyKey`, `retryCount`, `nextRetryAt` để gửi sang Khoa bất đồng bộ sau commit và retry khi mạng lỗi. | `FacultyManagementSystem` |
| `ScheduledJob` | Lưu bền vững lịch trình đóng/mở cổng, mở/đóng ca, nhắc lịch kèm `scheduleVersion` để phục hồi 100% job bị lỡ khi khởi động lại và vô hiệu hóa lịch cũ. | `BackgroundJobSchedulerSystem` |
| `OutboxEvent` | Hiện thực mẫu Transactional Outbox trên MySQL: ghi sự kiện thông báo trong cùng giao dịch nghiệp vụ, worker chỉ phát sau khi commit. | `Persistence` |

#### Bảng 3.3, Bảng 4.1 và Bảng 6.4

- **Bảng 3.3 (Quan hệ sử dụng Interface của 11 Manager):** là bản đối chiếu 1-1 với 6 hình bối cảnh `2.1.1` đến `2.6.1`. Khi thầy hỏi bất kỳ Manager nào gọi interface nào, chỉ cần nhớ quy tắc nghiệp vụ:
  - Cần dữ liệu học vụ Trường -> `IUniversityDBSystem` (chỉ `StudentProfileManager`).
  - Cần đẩy chốt ca sang Khoa -> `IFacultyManagementSystem` (`RegistrationShiftManager`, và `ScheduledJobHandler` ở tầng dưới).
  - Cần tải tệp -> `IFileSecurityAndStorageSystem` (4 Manager: `TopicCatalogManager`, `StudentProfileManager`, `ReportTrackingManager`, `GradeAppealManager`).
  - Cần đặt lịch tự động -> `IBackgroundJobSchedulerSystem` (3 Manager: `AppointmentCoordinator`, `ScheduleAndCouncilManager`, `RegistrationShiftManager`).
  - Cần phát thông báo -> `INotificationSystem` (9 Manager, trừ `AuthenticationManager` và `StudentProfileManager`).
  - Cần ghi/xem nhật ký -> `IAuditLogSystem` (10 Manager, trừ `AppointmentCoordinator`).
- **Bảng 4.1 (Đóng gói vào gói sở hữu):** gom 11 Manager vào 6 gói hoạt động theo nhóm tác nhân/luồng nghiệp vụ để dễ chia nhóm lập trình độc lập; gom 20 thực thể thiết kế (15 thực thể gốc sau khi bỏ 5 lớp con của `Account` + 5 thực thể mới gồm `Role`, `AccountRole`, `StudentPeriodMembership`, `NotificationRecipient`, `AttachmentMetadata`, cộng lại đúng 20 lớp) vào 6 gói con `Domain` tương ứng 1-1 với 6 lớp truy cập dữ liệu (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`) trong `Persistence`.
- **Bảng 6.4 (Cơ hội tái sử dụng):** chứng minh thiết kế không phát minh lại bánh xe: tầng `Business Services` chia sẻ 6 subsystem và `Persistence` cho toàn bộ 11 Manager; toàn bộ hệ thống tái sử dụng 5 nhóm thư viện chuẩn tại tầng `Middleware` (Spring Security, Spring Data JPA/Hibernate/HikariCP, Spring TaskScheduler/TaskExecutor, Spring RestClient/JavaMailSender, File I/O & ClamAV client).

#### Vì sao tầng `Application` tách riêng `Student Activities` và `Student & Lecturer Activities`?

| Tiêu chí | `Student Activities` | `Student & Lecturer Activities` |
| :--- | :--- | :--- |
| **Lớp điều khiển** | `StudentProfileManager` (1 lớp) | `TopicRegistrationManager`, `ReportTrackingManager`, `AppointmentCoordinator` (3 lớp) |
| **Bản chất nghiệp vụ** | Tương tác một chiều (cá nhân): chỉ Sinh viên tự tạo/sửa hồ sơ năng lực, tải CV và đồng bộ học vụ (UC 2.3), độc lập với từng đề tài. | Tương tác hai chiều (cộng tác): Sinh viên gửi yêu cầu/nộp bài và Giảng viên hướng dẫn xét duyệt/chấm/phản hồi (đăng ký & xét duyệt SV UC 2.4/2.8, nộp & chấm báo cáo UC 2.5/2.9, đặt & quản lý lịch hẹn UC 2.16/2.18). |
| **Interface sử dụng** | `IUniversityDBSystem`, `IFileSecurityAndStorageSystem`, `IAuditLogSystem` (không dùng `INotificationSystem` và `IBackgroundJobSchedulerSystem`). | `INotificationSystem` (cả 3 lớp đều gửi thông báo hai chiều), `IFileSecurityAndStorageSystem`, `IBackgroundJobSchedulerSystem`, `IAuditLogSystem` (không dùng `IUniversityDBSystem`). |
| **Tương tranh dữ liệu** | Không có tranh chấp ghi giữa nhiều vai trò (chỉ chủ sở hữu sửa hồ sơ của mình). | Có tranh chấp ghi đồng thời giữa hai vai trò (khóa bi quan chỉ tiêu 1-5 SV, `StudentPeriodMembership`, trạng thái báo cáo và lịch hẹn). |

Ba lý do kỹ thuật dẫn đến quyết định tách gói:
1. **Cô lập phụ thuộc vào hệ thống Nhà trường (`IUniversityDBSystem`):** `StudentProfileManager` là lớp duy nhất trong 11 Manager gọi API đọc học vụ từ Nhà trường. Nếu gộp vào `Student & Lecturer Activities`, cả gói 4 Manager sẽ mang phụ thuộc vào `IUniversityDBSystem` dù 3 lớp kia không sử dụng (vi phạm nguyên lý tái sử dụng chung Common Reuse Principle).
2. **Giữ tính gắn kết cao (High Cohesion):** Ba lớp trong `Student & Lecturer Activities` đều theo chung mô hình "Sinh viên khởi tạo -> Giảng viên phản hồi -> phát thông báo qua `INotificationSystem`", còn quản lý hồ sơ cá nhân chỉ xoay quanh thực thể `StudentProfile` (`Domain::User`).
3. **Thuận tiện phân công phát triển:** Thành viên phụ trách hồ sơ sinh viên và tích hợp mock API Nhà trường (`Student Activities`) có thể lập trình và kiểm thử độc lập với phần đăng ký, báo cáo và lịch hẹn (`Student & Lecturer Activities`).

*Lý do không tách gói `Lecturer Activities` riêng:* nghiệp vụ của Giảng viên hướng dẫn gồm hai phần. Phần quản lý vòng đời đề tài (`TopicCatalogManager`) dùng chung ngữ cảnh với chức năng tra cứu danh mục đề tài của mọi người dùng nên đặt trong `User Activities`. Ba nghiệp vụ còn lại (xét duyệt SV, theo dõi/chấm báo cáo, quản lý lịch hẹn) là nửa sau của cùng một quy trình tương tác trực tiếp với Sinh viên, nên gom vào `Student & Lecturer Activities` để tránh xé lẻ một quy trình sang hai gói gây phụ thuộc chéo.

---

## Phần 2. Tài liệu về xác định các cơ chế thiết kế (DM)

### 2.1. Ánh xạ 3 mức (Bảng 2.2 & Bảng 2.3) và câu hỏi nền tảng

**Vì sao phải ánh xạ qua 3 mức (Analysis -> Design -> Implementation Mechanism)?**
Mức phân tích (Analysis Mechanism) trả lời *vấn đề kỹ thuật cần giải quyết là gì* (độc lập công nghệ). Mức thiết kế (Design Mechanism) chọn *mẫu/chiến lược kiến trúc* phù hợp với đặc tính của các client ở Bảng 2.2 (tần suất đọc/ghi, RPO/RTO, độ trễ, quy mô 10.000 SV / 500 CCU / 100 GB tệp mỗi năm). Mức cài đặt (Implementation Mechanism) chốt *công nghệ cụ thể* (Spring Boot, MySQL 8.x InnoDB, Spring Security, JPA/Hibernate, HikariCP, SSE, Spring Mail, ClamAV). Việc đi qua 3 tầng giúp truy vết ngược lý do chọn từng công nghệ về đúng yêu cầu trong Supplementary Specification.

**Vì sao Bảng 2.2 tách 7 cơ chế thành 13 nhóm đặc tính client?**
Cùng một cơ chế phân tích nhưng các lớp sử dụng có đặc tính rất khác nhau nên không thể áp dụng một giải pháp duy nhất:
- *Tính nhất quán* chia 3 nhóm: dữ liệu giao dịch (`EvaluationRecord`, `TopicRegistration`, `AuditLog` cần ACID, RPO = 0 sự cố Loại 1), dữ liệu danh mục (`Account`, `ResearchTopic` đọc nhiều khi tra cứu, cần chỉ mục và lọc đa tiêu chí), và tệp đính kèm (`>= 100 GB/năm` không thể lưu BLOB trong MySQL nên phải tách ra `FileStorage` + `AttachmentMetadata`).
- *Bảo mật* chia 3 nhóm: xác thực/phiên, phân quyền RBAC + mức đối tượng, và bảo mật tệp.
- *Giao dịch & đồng thời* chia 2 nhóm: tranh chấp chỉ tiêu đăng ký (cần khóa bi quan + `UNIQUE`) và chấm điểm đồng thời (cần khóa điều phối lượt chấm + `@Version`).
- *Giao tiếp hệ thống ngoài* chia 2 nhóm: Trường (chỉ đọc đồng bộ) và Khoa (ghi bất đồng bộ có retry).

**Vì sao có 7 cơ chế nhưng chỉ có 6 subsystem?**
Cơ chế giải quyết bài toán kỹ thuật xuyên suốt, còn subsystem đóng gói cụm hành vi. Hai khái niệm này không ánh xạ 1-1:
- *Lưu trữ bền vững* và *Giao dịch & đồng thời* được giải quyết bằng tầng `Persistence` (6 `*DB` + `DBManager`) và framework Spring/Hibernate/MySQL, không cần subsystem riêng.
- *Bảo mật* được hiện thực kép bởi Spring Security (`SecurityFilterChain`, `AuthenticationProvider`, `SessionTokenStore`) và subsystem `FileSecurityAndStorageSystem`.
- *Giao tiếp hệ thống ngoài* lại sinh ra 2 subsystem độc lập (`UniversityDBSystem` và `FacultyManagementSystem`).

**Vì sao trên các hình mục 2.4 xuất hiện các lớp màu vàng mang stereotype `<<role>>`?**
Theo chuẩn IBM RUP (Lecture 8), các lớp `<<role>>` (`SecureClient`, `WebSecurity`, `SecuredOperation`, `FileClient`, `PersistencyClient`, `DBClass`, `PersistentClass`, `RecoveryOperator`, `TransactionClient`, `NotificationClient`, `NotificationDelivery`, `JobClient`, `ScheduledJobHandler`, `UniversityClient`, `FacultyClient`, `AuditClient`) không phải là tên class Java cụ thể, mà là *vai trò trừu tượng* trong mẫu cộng tác tái sử dụng. Khi sang pha Thiết kế ca sử dụng (Use-Case Design), từng vai trò được ánh xạ (`<<bind>>`) vào lớp thật (ví dụ: `PersistencyClient` -> `StudentProfileManager`, `DBClass` -> `UserDB`, `PersistentClass` -> `StudentProfile`).

---

### 2.2. Giải thích chi tiết 7 cơ chế và toàn bộ 25 hình (Mục 2.4.1 đến 2.4.7)

#### Cơ chế 1: Bảo mật (`2.4.1` - 5 hình: `2.4.1a` đến `2.4.1e`)

**Lý do chọn công nghệ:**
Spring Security cung cấp bộ lọc bảo mật tập trung (`SecurityFilterChain`) và phân quyền khai báo (`@PreAuthorize`); `BCrypt` băm mật khẩu một chiều có salt chống dò bảng cầu vồng; **opaque session token** lưu trên bảng phiên trong MySQL (có `lastAccessedAt` để hiện thực sliding idle timeout 30 phút) cho phép thu hồi phiên tức thời phía máy chủ khi Admin khóa tài khoản hoặc đổi vai trò (`revokeByAccountId`) và không mất phiên khi khởi động lại JVM; cookie đặt `Secure`, `HttpOnly`, `SameSite` ngăn JS đọc trộm token; ClamAV (`clamd`) quét mã độc trên stream tệp trước khi lưu.

- **Hình 2.4.1a (Khung nhìn tĩnh Bảo mật):**
  - *Quan hệ và lực lượng:*
    - `Account` **`1` — `has` — `0..*`** `AccountRole` **`0..*` — `assigns` — `1`** `Role` (kèm ràng buộc `UNIQUE(accountId, roleId)`): một tài khoản có thể giữ nhiều vai trò cùng lúc (0 khi mới khởi tạo chưa gán hoặc nhiều vai trò với giảng viên kiêm nhiệm); một vai trò được gán cho nhiều tài khoản; bảng trung gian `AccountRole` loại bỏ quan hệ nhiều-nhiều trực tiếp.
    - Các liên kết còn lại là **Dependency** nét đứt thể hiện luồng ủy quyền thời điểm chạy: `SignInForm ..> AuthenticationManager` (`HTTPS`), `AuthenticationManager ..> AuthenticationProvider` (`uses`), `AuthenticationProvider ..> UserDB` (`loads Account & roles via UserDetailsService`, đối chiếu `BCryptPasswordEncoder`), `AuthenticationManager ..> UserDB` (`updates lock state`), `AuthenticationManager ..> SessionTokenStore` (`creates / revokes`), `UserAccountManager ..> UserDB` (`updates`) và `..> SessionTokenStore` (`revokeByAccountId (after commit)`), `SecureClient ..> WebSecurity` (`HTTPS`), `WebSecurity ..> SessionTokenStore` (`validate`) và `..> SecuredOperation` (`invokes`), cả 3 thành phần `AuthenticationManager`, `WebSecurity`, `SecuredOperation` đều `..> IAuditLogSystem` (`logs`).
  - *Chi tiết kỹ thuật quan trọng:* `Account` lưu thêm `failedWindowStart` để tính cửa sổ trượt 5 phút; các lần thử bằng username không tồn tại hoặc theo IP lưu bộ đếm riêng ngoài thực thể `Account`. Khi `SessionTokenStore.revokeByAccountId` chạy sau commit, nó đồng thời thông báo `SSE Publisher` đóng ngay mọi `SseEmitter` của tài khoản đó. Gói tin giữ kết nối (heartbeat) của SSE không làm mới `lastAccessedAt` để không vô hiệu hóa mốc hết hạn 30 phút không hoạt động.

- **Hình 2.4.1b (Khung nhìn động Xác thực người dùng):**
  - Luồng tuần tự 3 tầng `alt`:
    1. `SignInForm` gửi `login(username, password)` qua HTTPS tới `AuthenticationManager`. `AuthenticationManager` tự kiểm tra `checkTemporaryLock(username, ip)`.
    2. Nhánh 1 (`Account or IP temporarily locked`): ghi `recordImmutableLog(lockedEvent) [REQUIRES_NEW]` qua `IAuditLogSystem` và trả thông báo lỗi xác thực chung.
    3. Nhánh 2 (`Not locked`): ủy quyền `AuthenticationProvider.authenticate()` -> `UserDB.findByUsername(username)` -> đối chiếu `BCrypt`.
       - Nếu thất bại (`Authentication unsuccessful`), tách 2 nhánh con: (a) tài khoản tồn tại nhưng sai mật khẩu -> gọi `UserDB.saveLoginAttemptState(account)` trong giao dịch độc lập `REQUIRES_NEW` (đạt 5 lần trong 5 phút thì khóa 30 phút theo `R-02`, không mất trạng thái khóa nếu request ném ngoại lệ) + ghi `AuditEvent [REQUIRES_NEW]`; (b) tài khoản không tồn tại -> chỉ tăng bộ đếm theo IP/username (`incrementIpUsernameWindowCounter`), **không** gọi `saveLoginAttemptState`, ghi `AuditEvent` với `actorType = UNAUTHENTICATED [REQUIRES_NEW]`. Cả hai nhánh đều trả cùng thông báo lỗi chung để chống lộ danh sách tài khoản (user enumeration).
       - Nếu thành công (`Authentication successful`): kiểm tra `validateAccessEligibility()` (chặn nếu tài khoản đang bị Admin khóa/vô hiệu hóa); nếu hợp lệ thì reset bộ đếm lỗi trên `UserDB`, gọi `SessionTokenStore.createToken(accountId, roles)` cấp opaque token qua cookie `Secure/HttpOnly/SameSite` và ghi `AuditEvent` thành công.

- **Hình 2.4.1c (Khung nhìn động Truy cập dữ liệu an toàn):**
  - `SecureClient` -> `WebSecurity.processRequest(request)` -> `SessionTokenStore.validate(token)`.
  - Nếu phiên không hợp lệ/hết hạn: ghi `AuditEvent [REQUIRES_NEW]` và chuẩn bị `401 Unauthorized`.
  - Nếu phiên hợp lệ: `establishSecurityContext(context)` -> `SecuredOperation.execute(resourceId)` -> `authorize(context, resourceId)` (kết hợp `@PreAuthorize` theo vai trò và kiểm tra quyền mức đối tượng, ví dụ GVHD chỉ sửa đề tài của mình). Nếu bị từ chối: ghi `AuditEvent [REQUIRES_NEW]` và trả `403 Forbidden`. Nếu hợp lệ: chạy `performBusinessOperation()` trả `200 OK`.
  - Cuối cùng luôn gọi `clearSecurityContext()` trong khối `finally` để luồng `HttpRequestThread` khi trả về pool không mang sót thông tin người dùng cũ sang request kế tiếp.

- **Hình 2.4.1d (Khung nhìn tĩnh Bảo mật và lưu trữ tệp đính kèm):**
  - *Quan hệ:* `FileClient <<role>> ..> IFileSecurityAndStorageSystem` (`uses`), `FileSecurityAndStorageSystem ..|> IFileSecurityAndStorageSystem` (Realization), `FileSecurityAndStorageSystem` nối Dependency tới 6 đích: `AttachmentDB` (`persists metadata`, quản lý `AttachmentMetadata`), `SystemConfig` (`reads limits`), `ClamAV <<external service>>` (`sync scan (clamd)`), `FileStorage <<storage>>` (`File I/O (storageKey)`), `IAuditLogSystem` (`logs upload / threat`), `INotificationSystem` (`malware alert to Admin`). Không có lực lượng trên hình vì mọi quan hệ đều là lời gọi phụ thuộc dịch vụ.

- **Hình 2.4.1e (Khung nhìn động Bảo mật tệp đính kèm - chuẩn UML 2.5):**
  - Sử dụng 1 mảnh ghép `alt` lớn cho 2 nhánh thay thế:
    1. **Upload Secure Attachment (đồng bộ trong `HttpRequestThread`):** đọc giới hạn từ `SystemConfig.getValue(maxSizeKey)` (5 MB CV, 50 MB loại khác) -> `verifyFileExtensionAndSize` (chặn `.exe, .bat, .sh, .vbs, .cmd, .msi`). Nếu sai -> ném `ValidationException`. Nếu đúng -> gọi đồng bộ `ClamAV.scanStream(stream)`. Nếu `INFECTED` hoặc `ERROR` (fail closed, không phát hành tệp chưa quét được): ghi `AuditEvent [REQUIRES_NEW]` và tùy chọn (`opt`) cảnh báo Admin qua `INotificationSystem`, ném `SecurityException`. Nếu `CLEAN`: ghi `FileStorage.write(storageKey, data)` -> `AttachmentDB.saveMetadata(meta)` và `IAuditLogSystem.recordImmutableLog(uploadEvent)` trong cùng business TX. (Nếu DB rollback sau khi đã ghi tệp, tệp mồ côi sẽ được tác vụ nền dọn dẹp.)
    2. **Retrieve Secure Attachment (không lộ URL công khai):** `verifyObjectLevelAuthorization(fileId)` -> `AttachmentDB.findById(fileId)` -> nếu tệp vật lý tồn tại thì `FileStorage.read(storageKey)` trả `FileData`; nếu thiếu tệp vật lý sau khi khôi phục sự cố (NFR 2.1) thì gọi `AttachmentDB.markUnavailable(fileId)` và ném `FileUnavailableException`.

---

#### Cơ chế 2: Lưu trữ bền vững (`2.4.2` - 7 hình: `2.4.2a` đến `2.4.2g`)

**Lý do chọn công nghệ:**
Dữ liệu NCKH mang cấu trúc quan hệ chặt chẽ (khóa ngoại, `UNIQUE`, giao dịch ACID, truy vấn lọc đa tiêu chí), nên MySQL 8.x InnoDB kết hợp Spring Data JPA / Hibernate ORM / MySQL Connector/J và connection pool HikariCP đáp ứng trực tiếp cả tính nhất quán và hiệu năng (500 CCU). Tệp lớn (`>= 100 GB/năm`) tách ra `FileStorage` độc lập, chỉ giữ `AttachmentMetadata` trong MySQL để không làm phình kích thước CSDL và làm chậm backup. 6 lớp `*DB` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`) phân vùng truy cập logic theo 6 gói con của `Domain`, cùng kết nối tới một dịch vụ MySQL InnoDB.

- **Hình 2.4.2a (Khung nhìn tĩnh Lưu trữ bền vững):**
  - *Quan hệ đặc biệt cần biết khi bảo vệ:*
    - `AttachmentDB ..|> <<bind>> DBClass`: quan hệ Realization gắn stereotype `<<bind>>`, cho thấy lớp `Persistence` cụ thể (`AttachmentDB`, tương tự cho 5 `*DB` còn lại) gắn kết vào vai trò trừu tượng `DBClass <<role>>`, riêng `AttachmentDB` có thêm Dependency `storageKey reference` tới `FileStorage <<storage>>`.
    - Chuỗi gọi tầng ORM: `PersistencyClient ..> TransactionInterceptor` (`@Transactional`) và `..> DBClass` (`uses`); `TransactionInterceptor ..> PlatformTransactionManager` (`manages TX`) và `..> DBClass` (`invokes`); `DBManager ..> DBClass` (`supports`); `DBClass ..> PersistentClass` (`manages`) và `..> JpaRepository` (`delegates`); `JpaRepository ..> EntityManager` (`uses`) và `..> EntityManagerFactory` (`binds`); `PlatformTransactionManager ..> EntityManager` (`flushes & commits`) và `..> DataSource` (`BEGIN / COMMIT / ROLLBACK`); `EntityManager ..> DataSource` (`Hibernate / JDBC (HikariCP)`); `DataSource ..> MySQL` (`connections`).
    - Cụm khởi tạo: `SpringBoot` khởi tạo `DataSource`, `EntityManagerFactory` và gắn proxy cho `JpaRepository`.
    - Cụm sao lưu và phục hồi: `BackupProcess <<worker>>` đọc `MySQL` (`snapshot / binlogs`) và `FileStorage` (`copies files`) rồi ghi vào `BackupStorage`; `RecoveryOperator <<role>>` lấy bản sao từ `BackupStorage` để phục hồi `MySQL` và `FileStorage`.

- **Hình 2.4.2b (Khung nhìn động Đọc dữ liệu):** `PersistencyClient -> DBClass.read(id) -> JpaRepository.findById(id) -> EntityManager.find(type, id) -> DataSource.getConnection() -> SELECT` trên MySQL. Nếu thực thể đã có sẵn trong Persistence Context (Level-1 cache) của giao dịch hiện hành, Hibernate trả về ngay bản sao đang quản lý mà không phát sinh thêm câu `SELECT`.

- **Hình 2.4.2c (Khung nhìn động Tạo dữ liệu):** `TransactionInterceptor` mở giao dịch (`BEGIN`) qua `PlatformTransactionManager` -> `DBClass.create(entity) -> JpaRepository.save() -> EntityManager.persist()` (đưa vào Persistence Context). Khi chuẩn bị commit, `PlatformTransactionManager` gọi `EntityManager.flush()` để Hibernate phát lệnh `INSERT`, sau đó mới gọi `COMMIT`. Lỗi ở nghiệp vụ hoặc lỗi ràng buộc khi `flush` đều kích hoạt `ROLLBACK`.

- **Hình 2.4.2d (Khung nhìn động Cập nhật dữ liệu):** Tương tự luồng giao dịch 2.4.2c, nhưng `DBClass.update(entity)` nạp thực thể đang quản lý qua `findById`, áp dụng thay đổi, rồi tại `EntityManager.flush()` Hibernate thực hiện **dirty checking** để tự phát sinh `UPDATE` (kèm kiểm tra `@Version` nếu có). Nếu xung đột phiên bản hoặc lỗi ràng buộc -> `ROLLBACK`. (*Cần nhớ khi bảo vệ:* `flush` chỉ đẩy SQL xuống MySQL trong phạm vi giao dịch và vẫn rollback được; chỉ sau `COMMIT` dữ liệu mới bền vững.)

- **Hình 2.4.2e (Khung nhìn động Xóa dữ liệu):** Dùng nhánh `alt` tách rõ 2 chính sách: dữ liệu không thuộc diện bảo toàn lịch sử mới cho phép xóa vật lý (`JpaRepository.delete() -> EntityManager.remove() -> flush DELETE -> COMMIT`); dữ liệu nghiên cứu, điểm số lịch sử và `AuditLog` bị từ chối xóa vật lý hoặc chỉ chuyển trạng thái mềm.

- **Hình 2.4.2f (Khung nhìn động Khởi tạo hạ tầng lưu trữ):** `SpringBoot` lần lượt: (1) `DataSource.initializeConnectionPool(config)` (HikariCP), (2) `EntityManagerFactory.initializeJpaAndHibernate(dataSource)` (kèm `getConnection()` kiểm tra pool), (3) `JpaRepository.bindRepositoryProxies(emf)` -> `createEntityManager()`. Nhờ đó lớp nghiệp vụ không tự mở/đóng kết nối JDBC và không dùng chung một `EntityManager` vật lý giữa nhiều luồng.

- **Hình 2.4.2g (Khung nhìn động Sao lưu và phục hồi - chuẩn UML 2.5):**
  - Mảnh `loop [Scheduled Backup (Independent Schedule)]`: `BackupProcess` thực hiện 3 lịch độc lập tới `BackupStorage` (miền sự cố riêng): `mysqldump --single-transaction` full backup lúc 02:00 hằng ngày, lưu trữ binary log `<= 15 phút`, sao lưu tệp đính kèm `<= 24 giờ`. Cấu hình độ bền InnoDB khuyến nghị: `innodb_flush_log_at_trx_commit = 1` và `sync_binlog = 1`.
  - Mảnh `opt [Disaster & Crash Recovery]` với `alt` 2 loại sự cố:
    - Sự cố Loại 1 (lỗi app/tiến trình, lưu trữ nguyên vẹn): **RPO = 0**, kiểm tra InnoDB crash recovery rồi `restartAppAndTriggerFallbackRecovery()`.
    - Sự cố Loại 2 (mất lưu trữ chính): **CSDL RPO <= 15 phút**, **Tệp RPO <= 24 giờ**, **RTO <= 2 giờ**; khôi phục full backup + phát lại binary log + khôi phục `FileStorage`, sau đó bắt buộc chạy `reconcileBusinessIntegrityAndAttachmentChecksums()` để đối soát chỉ tiêu, điểm số và đánh dấu `unavailable` các tệp bị thiếu/sai checksum.

---

#### Cơ chế 3: Quản lý giao dịch và đồng thời (`2.4.3` - 4 hình: `2.4.3a` đến `2.4.3d`)

**Vì sao có cơ chế Lưu trữ bền vững rồi vẫn cần Giao dịch và đồng thời?**
Persistence chỉ đảm bảo lưu và đọc từng bản ghi. Khi nhiều người dùng cùng thao tác trên dữ liệu tranh chấp (hai GVHD cùng duyệt sinh viên vào chỗ cuối 4/5, hoặc hai GVHD của hai đề tài khác nhau cùng duyệt 1 sinh viên, hoặc hai thành viên hội đồng cùng nộp điểm cuối), một giao dịch dù có `@Transactional` vẫn có thể vi phạm chỉ tiêu nếu hai luồng cùng đọc trạng thái snapshot cũ (`REPEATABLE READ` mặc định của InnoDB) rồi cùng ghi đè.

- **Hình 2.4.3a (Khung nhìn tĩnh Giao dịch và đồng thời):**
  - `TransactionClient <<role>>` gọi `TransactionInterceptor` (`@Transactional`) và dùng `ResearchTopicDB`, `EvaluationDB`.
  - Cả `ResearchTopicDB` và `EvaluationDB` đều có quan hệ Realization `..|> <<bind>>` với `DBClass <<role>>`.
  - `ResearchTopicDB` thực hiện `SELECT ... FOR UPDATE` trên `ResearchTopic` (`lockStudentAndTopic`) và áp đặt `UNIQUE(studentId, periodId)` trên `StudentPeriodMembership`.
  - `EvaluationDB` thực hiện khóa lượt chấm (`lockEvaluationRound`) và kiểm tra khóa lạc quan `@Version` + `UNIQUE(round, topicId, evaluatorId)` trên `EvaluationRecord`.
  - `TransactionInterceptor` ủy quyền `PlatformTransactionManager` điều phối `BEGIN`/`COMMIT`/`ROLLBACK` trên `MySQL`.

- **Hình 2.4.3b (Khung nhìn động Kích hoạt giao dịch):**
  - `TransactionClient -> TransactionInterceptor.intercept() -> PlatformTransactionManager.getTransaction() -> BEGIN -> DBClass.executeProtectedWork()`.
  - Nhánh `alt`: thành công -> `COMMIT`; lỗi nghiệp vụ / vi phạm ràng buộc / deadlock -> `ROLLBACK`.
  - Mảnh `opt [Retryable error (e.g., InnoDB deadlock)]`: `TransactionClient` gọi `retryInNewTransaction(boundedAttempts)` trong một giao dịch mới hoàn toàn có giới hạn số lần thử.

- **Hình 2.4.3c (Khung nhìn động Xét duyệt hai sinh viên cho vị trí cuối - UC 2.8):**
  - Minh họa giải pháp cho mâu thuẫn `R-07`:
  - Giao dịch A và B cùng gọi `ResearchTopicDB.lockStudentAndTopic(student, topicId)`. Hệ thống áp đặt **thứ tự lấy khóa cố định: `Account (SV)` trước -> `ResearchTopic` sau** (`SELECT ... FOR UPDATE`). Việc khóa theo thứ tự cố định giảm thiểu nguy cơ deadlock, đồng thời đọc hiện hành (current read) bỏ qua snapshot cũ của `REPEATABLE READ`.
  - TX A giành khóa `ResearchTopic` trước, thấy `remainingQuota = 1`, thực hiện trong cùng 1 TX: `INSERT StudentPeriodMembership` (ràng buộc `UNIQUE(studentId, periodId)` chặn SV trúng 2 đề tài), chuyển `ResearchTopic` sang `FULL_QUOTA`, từ chối mọi đơn chờ còn lại của đề tài, hủy mọi đơn chờ khác của SV A trong cùng đợt, ghi `AuditLog` và `OutboxEvent`, rồi `COMMIT` và nhả khóa.
  - TX B chờ khóa đến khi A commit xong, nhận khóa và đọc lại trạng thái mới thấy `status = FULL_QUOTA`, `remainingQuota = 0` -> ném `QuotaExceededException` và `ROLLBACK` hoàn toàn.
  - Mọi thao tác chia sẻ cùng ràng buộc (xét duyệt SV, hủy phân công, đóng ca, đổi chỉ tiêu) đều tuân thủ giao thức khóa tương thích này.

- **Hình 2.4.3d (Khung nhìn động Nhập điểm nghiệm thu đồng thời - UC 2.11):**
  - Hai thành viên hội đồng cuối cùng cùng nộp điểm. Cả TX A và TX B gọi `EvaluationDB.lockEvaluationRound(topicId)` để lấy khóa bi quan trên bản ghi điều phối lượt chấm.
  - TX A nhận khóa trước, lưu `EvaluationRecord(A)` (kiểm tra `UNIQUE(round, topicId, evaluatorId)` và `@Version` nếu sửa điểm chưa chốt) + ghi `AuditLog`, đếm số thành viên đã chấm thấy `< 100%` nên chưa tổng hợp điểm, `COMMIT` và nhả khóa.
  - TX B nhận khóa sau, đọc trạng thái mới nhất (đã gồm điểm của A), lưu `EvaluationRecord(B)` + `AuditLog`, đếm lại thấy đủ `100%` thành viên phân công -> tính điểm trung bình lưu vào `ResearchTopic.finalDefenseScore` (`R-08`), chuyển trạng thái đề tài sang `EVALUATED` (và tùy chọn tạo `OutboxEvent` nội bộ báo Trưởng khoa), rồi `COMMIT`.
  - Điểm vẫn được ẩn với sinh viên trước mốc `resultPublishDate`. Khi phúc khảo, hệ thống tạo `EvaluationRecord` mới để bảo toàn lịch sử điểm gốc.

---

#### Cơ chế 4: Giao tiếp (`2.4.4` - 2 hình: `2.4.4a` và `2.4.4b`)

**Lý do chọn Transactional Outbox + SSE + Spring Mail:**
- Nếu gửi Email/SSE *trước* khi commit DB, người dùng có thể nhận thông báo "Đã trúng tuyển" dù giao dịch DB sau đó bị rollback. Nếu commit DB xong rồi mới gửi trực tiếp mà JVM gặp sự cố ở giữa, thông báo sẽ bị mất vĩnh viễn. Mẫu **Transactional Outbox** ghi `Notification`, `NotificationRecipient` và `OutboxEvent` trong cùng giao dịch nghiệp vụ; `NotificationWorker` chỉ đọc các `OutboxEvent` đã commit.
- Chọn **SSE** thay vì WebSocket vì thông báo là luồng một chiều từ máy chủ xuống trình duyệt, chạy thẳng trên HTTPS tiêu chuẩn qua Spring MVC. Chọn bảng `OutboxEvent` trên MySQL thay vì dựng thêm cụm Kafka/RabbitMQ vì quy mô hệ thống đơn tiến trình Spring Boot không cần gánh thêm hạ tầng message broker.

- **Hình 2.4.4a (Khung nhìn tĩnh Cơ chế Giao tiếp - chuẩn UML 2.5):**
  - *Quan hệ và lực lượng:*
    - `Notification` **`1` ◆—— `targets` —— `0..*`** `NotificationRecipient` (Composition, kèm ghi chú `UNIQUE(notificationId, accountId)`): dùng **Composition** (hình thoi đen đặc ở phía `Notification`) vì mỗi bản ghi `NotificationRecipient` gắn chặt vòng đời vào đúng `1` thông báo cha `Notification`, không có ý nghĩa tồn tại độc lập nếu thông báo cha không tồn tại; lực lượng `0..*` vì 1 thông báo có thể gửi tới nhiều người nhận (hoặc danh sách rỗng khi chưa gán/hủy).
    - Các quan hệ còn lại là Dependency/Realization: `NotificationClient ..> INotificationSystem` (`uses`), `NotificationSystem ..|> INotificationSystem`, `NotificationSystem ..> InteractionDB` (`persists in TX`) và `..> OutboxEvent` (`stages in TX`), `InteractionDB ..> Notification` & `..> NotificationRecipient` (`manages`), `NotificationWorker ..> OutboxEvent` (`claims atomically`), `..> InteractionDB` (`checks revoked / records status`), và `..> NotificationDelivery <<role>>` (`SSE / Spring Mail`).

- **Hình 2.4.4b (Khung nhìn động Gửi thông báo - chuẩn UML 2.5):**
  - Giai đoạn 1 (`Stage Notification & Outbox in Business TX`): `NotificationClient` gọi `sendUserNotification` (hoặc `broadcastNotification`) -> `InteractionDB.saveNotificationAndRecipients(...)` -> `OutboxEvent.stageOutboxEvent(notificationId, accountId, payload, PENDING)` rồi trả về ngay (chưa gửi mạng trong TX).
  - Mảnh `alt`: nếu business TX rollback -> không có `OutboxEvent` nào được commit. Nếu commit -> `NotificationWorker.pollAndDispatchOutbox()` trên `AsyncWorkerThread` nhận việc nguyên tử (`claimCommittedAtomically()`), gọi `InteractionDB.checkRevokedAndRecipientStatus(notificationId, accountId)`.
    - Nếu chưa thu hồi và còn chờ: gọi `NotificationDelivery.deliver(channel, event)`. Thành công -> ghi `recordDeliveryStatus(..., DELIVERED)` và `OutboxEvent.markCompleted(eventId)`. Lỗi tạm thời (như lỗi SMTP) -> lưu `retryCount` và `nextRetryAt` để thử lại có giới hạn.
    - Nếu đã thu hồi (`isRevoked = true`) hoặc đã xử lý -> gọi `markSkippedOrFinalized(eventId)`.
  - *Giới hạn cần nêu rõ khi bảo vệ:* Transactional Outbox bảo đảm không mất sự kiện khi commit (at-least-once), không đảm bảo gửi Email đúng một lần tuyệt đối (exactly-once) vì SMTP có thể đã nhận thư nhưng mất phản hồi trước khi worker kịp ghi DB; và `revokeNotification` không thể thu hồi Email đã rời khỏi máy chủ SMTP.

---

#### Cơ chế 5: Tiến trình chạy ngầm (`2.4.5` - 2 hình: `2.4.5a` và `2.4.5b`)

**Lý do chọn `ScheduledJob` bền vững trên MySQL + `TaskScheduler` + `ScheduledJobHandler`:**
NFR 2.3 bắt buộc xử lý bù 100% các mốc đóng/mở cổng, kiểm tra quá hạn và nhắc lịch bị lỡ sau sự cố hạ tầng. Nếu chỉ giữ lịch trong bộ nhớ (in-memory timer), khi JVM khởi động lại toàn bộ lịch sẽ mất. Lưu `ScheduledJob` gồm đúng 8 thuộc tính (`jobId`, `jobType`, `targetId`, `scheduledAt`, `status`, `retryCount`, `nextRetryAt`, `scheduleVersion`) trên MySQL giải quyết đồng thời cả khả năng phục hồi lẫn bài toán đổi/hủy lịch.

- **Hình 2.4.5a (Khung nhìn tĩnh Tiến trình chạy ngầm):**
  - `JobClient <<role>> ..> IBackgroundJobSchedulerSystem` (`uses`); `SpringBoot <<framework>> ..> IBackgroundJobSchedulerSystem` (`executeFallbackRecovery()`).
  - `BackgroundJobSchedulerSystem ..|> IBackgroundJobSchedulerSystem` và `..> ScheduledJob` (`persists via JPA`).
  - `TaskScheduler <<framework>>` (`TaskSchedulerThread`) truy vấn `ScheduledJob` (`queries due jobs`) và đẩy sang `ScheduledJobHandler <<role>>` (`dispatches to AsyncWorkerThread`).
  - `ScheduledJobHandler` nhận việc nguyên tử trên `ScheduledJob`, và gọi 3 giao diện `INotificationSystem`, `IFacultyManagementSystem`, `IAuditLogSystem` tùy loại công việc. Ghi chú trực tiếp trên sơ đồ: *Shared services in Business Services layer; never calls back up to Application Managers* (giữ chặt nguyên tắc phân tầng một chiều, xử lý `R-12`).

- **Hình 2.4.5b (Khung nhìn động Thực thi công việc theo lịch - chuẩn UML 2.5):**
  - Dùng `scheduleShiftJobs(shift)` làm kịch bản đại diện với 3 phần:
    1. **Job Registration (trong Business TX của `HttpRequestThread`):** `JobClient -> BackgroundJobSchedulerSystem.scheduleShiftJobs(shift) -> ScheduledJob.persist(jobType, targetId, scheduledAt, scheduleVersion)`. Công việc chỉ hiển thị cho scheduler sau khi business TX commit.
    2. **Mảnh `opt [Application Restart (Fallback Recovery)]`:** khi JVM khởi động lại sau khi tiến trình cũ đã dừng hẳn, `SpringBoot` gọi `executeFallbackRecovery()` -> `ScheduledJob.resetInterruptedOrMissedDueJobs()` đặt lại các job `RUNNING` bị ngắt giữa chừng hoặc đến hạn bị lỡ về `PENDING`.
    3. **Mảnh `loop [Periodic Due-Job Poll (TaskSchedulerThread)]`:** `TaskScheduler.pollDueJobs()` gọi `findDueJobs(now)`, với mỗi job đến hạn điều phối sang `ScheduledJobHandler.execute(job)` trên `AsyncWorkerThread`. Worker thực hiện `atomicClaim(PENDING -> RUNNING)` -> đọc lại trạng thái thực thể mục tiêu và đối chiếu `scheduleVersion` trong cùng giao thức khóa/cập nhật có điều kiện (`WHERE id = ? AND schedule_version = ?`) để loại race condition với thao tác hủy/đổi lịch đồng thời.
       - Nếu lịch đã hủy hoặc `scheduleVersion` lỗi thời -> `updateStatus(SKIPPED)`.
       - Nếu hợp lệ -> mở business TX mới, thực thi `applyBusinessStateChange(job)`, gọi có điều kiện (`opt`) `INotificationSystem`, `IFacultyManagementSystem`, bắt buộc ghi `IAuditLogSystem`, rồi commit cùng `updateStatus(DONE)`.
       - Nếu thất bại -> rollback business TX và lưu `saveRetryState(retryCount, nextRetryAt)` trong giao dịch độc lập `REQUIRES_NEW`. Mọi thời hạn nghiệp vụ luôn đối chiếu đồng hồ máy chủ, không bị sai lệch dù scheduler chạy trễ vài giây.

---

#### Cơ chế 6: Giao tiếp hệ thống ngoài (`2.4.6` - 3 hình: `2.4.6a`, `2.4.6b` Kịch bản A, `2.4.6b` Kịch bản B)

- **Hình 2.4.6a (Khung nhìn tĩnh Giao tiếp hệ thống ngoài):**
  - Gồm 2 cụm tách biệt hoàn toàn:
    1. *University Read-Only Integration:* `UniversityClient <<role>>` (`StudentProfileManager`) gọi `IUniversityDBSystem` (`uses`) và cập nhật `UserDB` (`updates local DB`). `UniversityDBSystem ..|> IUniversityDBSystem` và gọi `UniversityAPI <<external system>>` qua `Spring RestClient (read-only)`.
    2. *Faculty Asynchronous Sync Integration:* `FacultyClient <<role>>` (`ScheduledJobHandler` hoặc `RegistrationShiftManager`) gọi `IFacultyManagementSystem`. `FacultyManagementSystem ..|> IFacultyManagementSystem` và lưu `FacultySyncTask` (`persists via JPA`). `FacultySyncWorker <<worker>>` nhận tác vụ nguyên tử từ `FacultySyncTask` và gọi `FacultyAPI <<external system>>` qua `Spring RestClient (REST/HTTPS)`.

- **Hình 2.4.6b - Kịch bản A (Khung nhìn động Truy xuất dữ liệu học vụ sinh viên - chuẩn UML 2.5):**
  - `prof : UniversityClient` (`StudentProfileManager`, UC 2.3) -> `UniversityDBSystem.syncStudentAcademicInfo(studentCode)` -> `UniversityAPI` (`GET /students/{studentCode}/academic`, chỉ đọc, timeout hữu hạn).
  - Nhánh `alt`: nếu dữ liệu hợp lệ -> `StudentProfileManager` gọi `UserDB.updateReadOnlyAcademicFields(profile)` trong local TX (chỉ cập nhật GPA/CPA/lớp/khóa, không ghi đè kỹ năng/CV sinh viên tự khai báo); nếu timeout/404/payload sai -> giữ nguyên hồ sơ cục bộ và báo lỗi.

- **Hình 2.4.6b - Kịch bản B (Khung nhìn động Đồng bộ dữ liệu sang Khoa - chuẩn UML 2.5):**
  - **Bước 1 (trong TX đóng ca):** `FacultyClient -> FacultyManagementSystem.exportApprovedTopicsAndGroups(shift, topics)` -> chốt `approvedPayload`, sinh `idempotencyKey`, lưu `FacultySyncTask (PENDING)` trong cùng TX đóng ca. Nếu TX đóng ca rollback thì không có tác vụ nào được gửi đi.
  - **Bước 2 (sau khi TX đóng ca commit):** `FacultySyncWorker` trên `AsyncWorkerThread` thực hiện ngoài mọi khóa nghiệp vụ: `atomicClaim(PENDING -> RUNNING)` -> gửi `POST /faculty/sync (approvedPayload, idempotencyKey)` có connect/read timeout hữu hạn.
    - `200 OK` -> `COMPLETED`.
    - Lỗi tạm thời (mạng, timeout, `5xx`, `408`, `429` tôn trọng `Retry-After`) -> tăng `retryCount`, tính `nextRetryAt` theo exponential backoff có giới hạn.
    - Lỗi hợp đồng/dữ liệu (`400`, `404`, `422`) hoặc vượt ngưỡng retry -> `FAILED_INTERVENTION_REQUIRED`.
  - **Bước 3 (`opt Manual Retry by Admin`):** Quản trị viên gọi `retrySync(taskId)` qua `RegistrationShiftManager` để xếp hàng lại tác vụ với **nguyên `approvedPayload` và `idempotencyKey` ban đầu** (không dựng lại payload mới tránh sai lệch so với thời điểm đóng ca).

---

#### Cơ chế 7: Ghi nhật ký (`2.4.7` - 2 hình: `2.4.7a` và `2.4.7b`)

**Vì sao log ứng dụng thông thường (SLF4J/Logback ra file) chưa đủ?**
Log ứng dụng phục vụ kỹ sư debug lỗi và stack trace. NFR 2.4 đòi hỏi nhật ký kiểm toán (`AuditLog`) có cấu trúc chuẩn 13 trường (ai làm, vai trò gì, đối tượng nào, `oldValue`/`newValue`, kết quả, IP, thời gian), truy vấn lọc được bởi Admin, lưu tối thiểu 24 tháng và bất biến (append-only).

- **Hình 2.4.7a (Khung nhìn tĩnh Ghi nhật ký):**
  - `AuditClient <<role>> ..> IAuditLogSystem` (`uses`); `AuditLogSystem ..|> IAuditLogSystem`.
  - `IAuditLogSystem` nhận `AuditEvent <<DTO>>`, `AuditLogFilter <<DTO>>` và trả về `AuditLog <<entity>>`.
  - `AuditLogSystem ..> AdminDB` (`INSERT / SELECT only`) và `..> INotificationSystem` (`security alerts`).
  - `AdminDB ..> AuditLog` (`persists (append-only)`), kèm ghi chú ràng buộc DB grants của tài khoản ứng dụng chỉ có `INSERT` và `SELECT` (không cấp `UPDATE`/`DELETE`).

- **Hình 2.4.7b (Khung nhìn động Ghi nhật ký - chuẩn UML 2.5):**
  - Gồm 1 mảnh ghép `alt` lớn chia đúng 3 kịch bản:
    1. **Kịch bản 1 - Thay đổi nghiệp vụ hợp lệ (`Propagation.REQUIRED`):** `recordImmutableLog(event)` chạy trong cùng giao dịch nghiệp vụ. Nếu ghi nhật ký bắt buộc bị lỗi, toàn bộ giao dịch nghiệp vụ phải rollback để không tồn tại dữ liệu thay đổi mà thiếu dấu vết kiểm toán.
    2. **Kịch bản 2 - Đăng nhập sai / vượt quyền / thao tác từ chối (`Propagation.REQUIRES_NEW`):** mở giao dịch độc lập xuyên qua Spring proxy (hoặc `TransactionTemplate`, tránh self-invocation) để dấu vết vi phạm vẫn commit bền vững kể cả khi yêu cầu chính bị hủy. Với sự kiện an ninh nghiêm trọng (`opt`), gọi `INotificationSystem.broadcastNotification` trong giao dịch độc lập để cảnh báo Admin không bị rollback theo request chính.
    3. **Kịch bản 3 - Admin tra cứu chỉ đọc (`retrieveAuditLogs(filter)`):** `AdminDB.findAuditLogs(filter)` (`SELECT` only) -> gọi nội bộ `-maskScoreForAdmin(logs)` **trên bản sao tách khỏi Persistence Context (detached copy / DTO)** để Hibernate dirty checking không vô tình phát sinh câu lệnh `UPDATE` lên bảng `AuditLog` gốc.

---

### 2.3. Giải thích 3 khung nhìn kiến trúc trong DM (Mục 3, 4, 5)

1. **Khung nhìn Logic (Mục 3 - Hình 3.1 và Hình 3.2):**
   - Kế thừa trực tiếp cấu trúc 4 tầng và 6 gói hoạt động + 6 gói Domain + 6 subsystem + 5 gói Middleware từ IDE (Hình 5.1 và 6.1), nhưng lúc này mỗi gói `Middleware` đã được ánh xạ rõ sang công nghệ cài đặt (Spring Security, Spring Data JPA/Hibernate/HikariCP, Spring TaskScheduler/TaskExecutor, Spring RestClient/JavaMailSender, FileStorage/ClamAV).
   - Mục 3.1 ghi nhận trạng thái gốc 3 tầng ở pha Phân tích kiến trúc (Report 2), Mục 3.2 giải thích bước làm mịn thêm tầng `Middleware` ở pha Thiết kế.
2. **Khung nhìn Tiến trình (Mục 4 - Hình 4.1 và Bảng ánh xạ Mục 4.2):**
   - Hình 4.1 chốt mô hình 6 tiến trình (`ClientBrowserProcess`, `AdminBrowserProcess`, `ApplicationServerProcess`, `MySQLServerProcess`, `ClamAVProcess`, `BackupProcess`) và 3 nhóm luồng bên trong `ApplicationServerProcess` (`HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread`) với quan hệ Composition và lực lượng `1 -> 1..*` / `1 -> 0..*`.
   - Mục 4.2 ánh xạ đầy đủ 5 nhóm phần tử (21 Form/View, 11 Manager, 6 Subsystem, 20 Entity, 10 lớp Persistence/kỹ thuật và 13 thành phần hạ tầng) vào đúng tiến trình/luồng. Hai nguyên tắc bắt buộc ở Mục 4.2: không chia sẻ thực thể JPA đang quản lý (`EntityManager`) hoặc `SecurityContext` giữa các luồng; mọi dữ liệu truyền từ `HttpRequestThread` sang `AsyncWorkerThread` phải qua bản ghi bền vững trên MySQL (`OutboxEvent`, `ScheduledJob`, `FacultySyncTask`).
3. **Khung nhìn Triển khai (Mục 5 - Hình 5.1 và Mục 5.2):**
   - Biểu diễn 12 nút/tài nguyên kiến trúc: 2 nút thiết bị người dùng (`<<device>> Client Node`, `Administrator Workstation Node`), `<<device>> Application Server Node` chứa `<<executionEnvironment>> Docker / Java JVM` và `<<artifact>> NCKH-Backend.jar`, `<<node>> Internal Database Node` (`MySQL 8.x InnoDB`), `<<storage resource>> File Storage Node`, `<<executionEnvironment>> Malware Scanner Node` (`ClamAV / clamd`), `<<executionEnvironment>> Backup Execution Environment`, `<<storage resource>> Backup Storage Node`, cùng 4 `<<external system>>`.
   - *Phân biệt đường nét liền và đường nét đứt trên Hình 5.1:* Đường nét liền là liên kết truyền thông/mạng (`HTTPS / TLS 1.3 + SSE`, `JDBC / TCP`, `clamd`, `REST / HTTPS`, `SMTP / TLS`, `Daily update`, `Backup / Restore` tới DB). Đường mũi tên nét đứt là quan hệ phụ thuộc truy cập tài nguyên lưu trữ (`File I/O` từ App Server tới `File Storage Node`, `Secure storage access` từ Backup Environment tới `Backup Storage Node`, `Backup / Restore` tới `File Storage Node`).

---

## Phần 3. Tài liệu mô tả kiến trúc thực thi (RA)

### 3.1. Vì sao chia đúng 6 tiến trình và 3 nhóm luồng như vậy?

Nhóm áp dụng đúng phương pháp **Describe the Run-time Architecture** của IBM RUP (Lecture 9): kết hợp chiến lược **Inside-Out** (từ bên trong gom các lớp cộng tác chặt) và **Outside-In** (từ bên ngoài tách theo nguồn kích thích và tiến trình hạ tầng độc lập), sau đó hợp nhất về số lượng đơn vị thực thi tối thiểu để tránh chi phí chuyển ngữ cảnh (context switch) và giao tiếp liên tiến trình (IPC).

#### Lý do xác định đúng 6 tiến trình (`<<process>>`)

1. **Tách 2 tiến trình phía client (`ClientBrowserProcess` và `AdminBrowserProcess`) thay vì 1 hoặc 5 tiến trình:**
   - Phía người dùng là trình duyệt Web chạy trên thiết bị từ xa, bắt buộc là tiến trình tách biệt với máy chủ qua mạng HTTPS/SSE.
   - Tách 2 tên `ClientBrowserProcess` (18 Form/View của SV, GVHD, Hội đồng, Trưởng khoa + `SignInForm`) và `AdminBrowserProcess` (`SignInForm`, `UserAccountManagementForm`, `RegistrationShiftManagementForm`, `SystemConfigAndErrorForm`) nhằm phân tách rõ luồng nghiệp vụ học thuật với luồng quản trị/cảnh báo an ninh.
   - *Không tách 5 tiến trình cho 5 vai trò* vì ứng dụng là Web dùng chung, một giảng viên kiêm nhiều vai trò (GVHD + Hội đồng + Trưởng khoa) thao tác trên cùng trình duyệt, quyền truy cập do RBAC phía máy chủ kiểm soát chứ không phụ thuộc vào loại tiến trình trình duyệt.

2. **Gom toàn bộ backend vào 1 tiến trình `ApplicationServerProcess` (Modular Monolith trên 1 JVM Spring Boot):**
   - Áp dụng **Inside-Out**: 11 Manager, 20 Entity, 6 `*DB` và 6 Subsystem cộng tác rất dày đặc (ví dụ một thao tác phê duyệt SV đi qua `TopicRegistrationManager` -> `ResearchTopicDB` -> `ResearchTopic` -> `StudentPeriodMembership` -> `AuditLogSystem` -> `NotificationSystem`).
   - Đặt chung trong 1 JVM cho phép gọi phương thức trực tiếp trong bộ nhớ (micro giây thay vì mili giây qua mạng), dùng chung 1 `DataSource` (HikariCP) và duy trì **1 ranh giới giao dịch cục bộ ACID duy nhất trên MySQL** (ghi nghiệp vụ + `AuditLog` + `OutboxEvent` / `FacultySyncTask` / `ScheduledJob` cùng commit hoặc cùng rollback).
   - Nếu tách 19 UC thành 19 process hoặc 6 subsystem thành 6 process riêng sẽ phát sinh giao dịch phân tán (2PC/Saga), đội chi phí triển khai và khó đảm bảo độ trễ `< 1.5s` ở cấu hình bài tập lớn.

3. **Tách 3 tiến trình dịch vụ hỗ trợ (`MySQLServerProcess`, `ClamAVProcess`, `BackupProcess`):**
   - **`MySQLServerProcess`**: Hệ quản trị CSDL chạy bằng tiến trình độc lập, quản lý bộ nhớ đệm trang dữ liệu, khóa dòng InnoDB, redo/binary log và phục vụ dữ liệu bền vững kể cả khi JVM khởi động lại.
   - **`ClamAVProcess` (`clamd`)**: Bộ máy quét mã độc chuyên dụng viết bằng C/C++ cần nạp cơ sở dữ liệu chữ ký virus vào RAM riêng và cập nhật hằng ngày từ `Malware Signature Feed`. Tách riêng giúp cập nhật chữ ký hoặc sự cố bộ nhớ của scanner không làm sập tiến trình JVM của ứng dụng NCKH.
   - **`BackupProcess`**: Tác vụ hệ thống có vòng đời hữu hạn (chạy theo lịch ngoài 02:00 / `<= 15 phút` / `<= 24 giờ` rồi tự kết thúc). Phải tách độc lập với `ApplicationServerProcess` để khi ứng dụng bị dừng hoặc gặp lỗi, tiến trình sao lưu CSDL/tệp vẫn vận hành bình thường.

#### Lý do chia đúng 3 nhóm luồng (`<<thread>>`) bên trong `ApplicationServerProcess`

Áp dụng **Outside-In**, mọi công việc trong JVM được tách theo 3 nguồn kích thích và đặc tính thời gian khác nhau:

| Nhóm luồng | Lực lượng | Nguồn kích thích & Nhiệm vụ | Điều gì xảy ra nếu gộp sai nhóm luồng? |
| :--- | :---: | :--- | :--- |
| **`HttpRequestThread`** | `1..*` | Yêu cầu HTTP từ trình duyệt (Servlet container pool, ví dụ embedded Tomcat). Xác thực, RBAC, điều phối 11 Manager, truy xuất DB, **quét tệp ClamAV đồng bộ**, tạo bản ghi `OutboxEvent`/`ScheduledJob`/`FacultySyncTask`. | Nếu đẩy gửi Email hay gọi API Khoa vào đây, độ trễ mạng/SMTP chậm sẽ chiếm giữ luồng HTTP và khóa DB, làm cạn pool khi đạt 500 CCU. Ngược lại, **quét ClamAV phải giữ đồng bộ trong luồng này** vì NFR 2.5.4 cấm phát hành hoặc xác nhận thành công tệp chưa quét sạch (`R-03`). |
| **`TaskSchedulerThread`** | `0..*` | Đồng hồ hệ thống (Spring `TaskScheduler` pool giới hạn). Định kỳ quét `ScheduledJob` đến hạn và đẩy (`dispatches`) sang `AsyncWorkerThread`, phối hợp phục hồi khi khởi động. | Nếu để `TaskSchedulerThread` tự chạy luôn nghiệp vụ nặng hoặc chờ mạng I/O (như chốt ca + đẩy Khoa), luồng lập lịch sẽ bị nghẽn và bỏ lỡ mốc đóng/mở cổng `<= 1 phút` của các đợt khác. |
| **`AsyncWorkerThread`** | `0..*` | Hàng đợi công việc bền vững trên MySQL (`ThreadPoolTaskExecutor`). Thực thi `ScheduledJobHandler`, `NotificationWorker` (SSE/Email), `FacultySyncWorker` (REST sang Khoa) sau khi TX gốc đã commit. | Tách rời hoàn toàn công việc I/O kéo dài khỏi `HttpRequestThread` và `TaskSchedulerThread`. Nếu không có nhóm luồng này, người dùng sẽ phải chờ gửi 500 email broadcast xong mới nhận được phản hồi HTTP. |

---

### 3.2. Quy ước quan hệ, lực lượng và phân loại 19 lát cắt UC (Hình 2.1 đến 2.19)

#### Ý nghĩa ký hiệu Composition và các lực lượng trên biểu đồ tiến trình

- **Composition (`<<process>>` ◆—— phần tử thiết kế):** theo chuẩn mô hình hóa tiến trình của IBM RUP, hình thoi đen ở đây biểu diễn **sự phân bổ các thể hiện (instances) của phần tử vào ngữ cảnh thực thi của tiến trình**, không biểu diễn quyền sở hữu định nghĩa lớp. Vì vậy `SignInForm` xuất hiện với Composition ở cả `ClientBrowserProcess` và `AdminBrowserProcess` (mỗi trình duyệt có thể hiện riêng).
- **Lực lượng `1` ◆—— `0..*` (Browser -> `*Form`):** một ngữ cảnh trình duyệt tại thời điểm bất kỳ có thể chưa mở màn hình đó (`0`, đang xem màn hình khác) hoặc mở một/nhiều tab của màn hình đó (`*`).
- **Lực lượng `1` ◆—— `1` (`ApplicationServerProcess` -> `*Manager`):** trong Spring Boot, các lớp điều khiển mặc định là bean singleton (1 thể hiện chia sẻ, stateless, không lưu trạng thái request vào biến thành viên) dùng chung cho nhiều `HttpRequestThread`.
- **Lực lượng `1` ◆—— `1..*` (`HttpRequestThread`) so với `1` ◆—— `0..*` (`TaskSchedulerThread`, `AsyncWorkerThread`):** ở trạng thái phục vụ, máy chủ HTTP luôn duy trì tối thiểu 1 luồng sẵn sàng đón yêu cầu (`1..*`), còn luồng lập lịch và worker được cấp phát/thu hồi theo nhu cầu thực thi công việc nền (`0..*`).
- **Mũi tên nét đứt `invokes` (`*Form ..> *Manager`):** lời gọi logic từ giao diện xuống lớp điều phối (vật lý đi qua kênh HTTPS/Web API).
- **Mũi tên nét đứt giữa các tiến trình (`HTTPS`, `HTTPS / SSE`, `JDBC (qua JPA)`, `clamd`, `REST/HTTPS`, `Backup / Restore`) và `dispatches` (`TaskSchedulerThread ..> AsyncWorkerThread`):** giao tiếp liên tiến trình và điều phối luồng.

#### Bảng tổng hợp 5 mẫu lát cắt cho 19 hình Mục 2 (Hình 2.1 đến Hình 2.19)

Mỗi hình trong Mục 2 là một lát cắt của cùng 1 mô hình tiến trình tổng thể, không tạo thêm tiến trình mới cho từng UC:

| Nhóm mẫu lát cắt | Các hình (UC tương ứng) | Tiến trình & luồng tham gia trong lát cắt | Điểm kỹ thuật cần nhấn mạnh khi thầy hỏi |
| :--- | :--- | :--- | :--- |
| **Mẫu 1: Đọc thuần túy đồng bộ** | `2.2` (Tra cứu đề tài) | `ClientBrowserProcess` -> `ApplicationServerProcess` (`HttpRequestThread`) -> `MySQLServerProcess` | Không dùng `TopicCache` hay luồng nền; truy vấn trực tiếp qua JPA/MySQL tối ưu chỉ mục cho mục tiêu `< 1.5s` / `< 2.0s`. |
| **Mẫu 2: Ghi nghiệp vụ + Thông báo bất đồng bộ** | `2.1` (Đăng nhập), `2.4` (Đăng ký), `2.8` (Phê duyệt SV), `2.9` (Theo dõi báo cáo), `2.10` (Phê duyệt đề tài), `2.11` (Đánh giá đề tài), `2.12` (Phúc khảo), `2.14` (Phân công HĐ), `2.16` (Đặt lịch hẹn) | `ClientBrowserProcess` -> `ApplicationServerProcess` (`HttpRequestThread` + `AsyncWorkerThread`) -> `MySQLServerProcess` | `HttpRequestThread` chốt giao dịch ACID + ghi `OutboxEvent` + `AuditLog`; `AsyncWorkerThread` phát thông báo sau commit. Riêng `2.1` xác thực nội bộ qua `AuthenticationProvider` + `UserDB` (`BCrypt`), không gọi API Trường; `2.8` khóa bi quan thứ tự cố định; `2.11` nhiều HTTP thread chấm đồng thời, `AsyncWorkerThread` chỉ tùy chọn khi đủ 100%; `2.16` chưa đặt job nhắc vì lịch còn `PENDING`. |
| **Mẫu 3: Có quét mã độc đồng bộ (`ClamAVProcess`)** | `2.3` (Hồ sơ cá nhân + `UniversityDBSystem`), `2.5` (Nộp báo cáo), `2.6` (Khiếu nại điểm), `2.7` (Đề xuất đề tài), `2.17` (Quản lý đề tài hướng dẫn) | `ClientBrowserProcess` -> `ApplicationServerProcess` (`HttpRequestThread`, kèm `AsyncWorkerThread` ở `2.5`, `2.6`, `2.7`) -> `MySQLServerProcess` + **`ClamAVProcess`** (+ `University REST API` ở `2.3`) | `FileSecurityAndStorageSystem` gọi `ClamAVProcess` **đồng bộ** ngay trong `HttpRequestThread` (CV `<= 5 MB`, tệp khác `<= 50 MB`), không tạo `FileScanProcess` hay `ScanQueueThread` riêng. Riêng `2.3` có thêm nhánh gọi `UniversityDBSystem` đọc học vụ. |
| **Mẫu 4: Có lập lịch tự động (`TaskSchedulerThread` + `AsyncWorkerThread`)** | `2.13` (Lên lịch trình đợt NCKH), `2.18` (Quản lý lịch hẹn) | `ClientBrowserProcess` -> `ApplicationServerProcess` (`HttpRequestThread` + **`TaskSchedulerThread`** + `AsyncWorkerThread`) -> `MySQLServerProcess` | `HttpRequestThread` lưu thực thể + `ScheduledJob` trong cùng TX; `TaskSchedulerThread` dò job đến hạn và đẩy sang `AsyncWorkerThread` (`<= 1 phút` với cổng giai đoạn, trước 30 phút với lịch hẹn đã xác nhận). Không tạo thread riêng cho từng cuộc hẹn. |
| **Mẫu 5: Quản trị (`AdminBrowserProcess`)** | `2.15` (Quản lý ca đăng ký), `2.19` (Quản lý người dùng) | **`AdminBrowserProcess`** -> `ApplicationServerProcess` (`HttpRequestThread` + `AsyncWorkerThread`, thêm **`TaskSchedulerThread`** & `FacultyManagementSystem -> Faculty REST API` ở `2.15`) -> `MySQLServerProcess` | `2.15`: đóng ca theo lịch do `AsyncWorkerThread` chốt snapshot + lưu `FacultySyncTask` trong cùng TX, rồi đẩy sang Khoa sau commit. `2.19`: sau khi commit khóa TK/đổi vai trò, `HttpRequestThread` thu hồi phiên qua `SessionTokenStore` và đóng ngay kết nối SSE đang mở. Không tạo `AdminManagementProcess` hay `AuditLogProcess` riêng. |

---

### 3.3. Giải thích các biểu đồ tổng hợp, vòng đời và bảng ánh xạ trong RA

- **Hình 3.1.1 (Tổng quan tiến trình và luồng):** giống hệt DM Hình 4.1, tổng hợp 6 tiến trình, 3 nhóm luồng, lực lượng `1 -> 1..*` / `1 -> 0..*` và mũi tên `TaskSchedulerThread --dispatches--> AsyncWorkerThread`.
- **Hình 3.1.2 (Phân bổ các phần tử thiết kế):** minh họa đại diện cách phân bổ bằng Composition: `ClientBrowserProcess` (`1 ◆-- 0..*` `TopicSearchForm`), `AdminBrowserProcess` (`1 ◆-- 0..*` `UserAccountManagementForm`), `ApplicationServerProcess` chứa cả Manager (`TopicCatalogManager`, `UserAccountManager`) lẫn Subsystem (`NotificationSystem`, `BackgroundJobSchedulerSystem`).
- **Hình 3.3.2 (Trình tự khởi tạo kiến trúc):** Runtime khởi chạy và kiểm tra sẵn sàng lần lượt `MySQLServerProcess`, `ClamAVProcess`, rồi mới khởi chạy `ApplicationServerProcess` (JVM/Spring Boot). Spring Boot kiểm tra kết nối Persistence, khởi tạo beans và cấu hình pool, tạo luồng lập lịch đầu tiên (`TaskSchedulerThread`) để quét job đến hạn/cần phục hồi, sau đó công bố `application ready` (không bắt buộc chờ mọi job chạy bù hoàn tất mới nhận request). `HttpRequestThread` và `AsyncWorkerThread` minh họa lần tạo đầu tiên trong nhánh `opt` khi pool cần luồng hoặc có công việc.
- **Hình 3.3.3 (Vòng đời ngữ cảnh Web và xử lý request):** Khi người dùng mở Web -> tạo ngữ cảnh trình duyệt -> gửi HTTP request -> `ApplicationServerProcess` giao cho `HttpRequestThread` rảnh -> xác thực/phân quyền -> nhánh `alt` (cập nhật hợp lệ + COMMIT / truy vấn hợp lệ / lỗi từ chối hoặc rollback) -> luôn `clear SecurityContext` -> trả response và **trả `HttpRequestThread` về pool chứ không hủy luồng**. Nhánh `opt [Đăng xuất hoặc hết hạn phiên]` làm rõ: thu hồi phiên không đóng ngữ cảnh trình duyệt, và đóng trình duyệt không làm dừng `ApplicationServerProcess`.
- **Hình 3.3.4 (Vòng đời công việc nền):** `loop` tuần hoàn gồm `opt [ScheduledJob đến hạn]` (`TaskSchedulerThread` tìm job -> đẩy qua executor sang `AsyncWorkerThread`), sau đó `AsyncWorkerThread` nhận việc nguyên tử trên MySQL (`OutboxEvent`/`FacultySyncTask`/`ScheduledJob`). Nếu có task hợp lệ -> gọi dịch vụ trong `Business Services`, kiểm tra trạng thái/`scheduleVersion` -> nhánh `alt` 3 kết quả (Thành công -> commit hoàn tất; Lỗi tạm thời -> lưu retry và `nextRetryAt`; Hủy/lỗi thời/lỗi vĩnh viễn -> ghi trạng thái cuối). Xong việc worker quay về pool.
- **Mục 3.3.5 (Dừng có kiểm soát và phục hồi sau sự cố):** Graceful shutdown ngừng nhận request/job mới, đợi tác vụ đang chạy trong giới hạn cấu hình rồi mới đóng pool và JVM. Khi crash đột ngột rồi khởi động lại (sau khi tiến trình JVM cũ đã dừng hẳn), cơ chế phục hồi khởi động đồng bộ đặt lại các bản ghi `RUNNING` dở dang hoặc `PENDING` quá hạn của cả 3 bảng kỹ thuật (`ScheduledJob` qua `executeFallbackRecovery()`, `OutboxEvent` của `NotificationSystem`, `FacultySyncTask` của `FacultyManagementSystem`). *Lưu ý phản biện:* cơ chế lease có thời hạn chỉ cần bổ sung nếu mở rộng sang nhiều instance JVM hoặc muốn tự thu hồi worker bị treo trong lúc JVM vẫn sống.
- **Hình 3.3.6 (Vòng đời tác vụ sao lưu):** Lịch sao lưu độc lập kích hoạt `startBackup(type)` tạo một lượt `BackupProcess` hữu hạn -> nhánh `alt` đọc MySQL/binlog hoặc đọc `File Storage` -> ghi vào `Backup Storage` -> nhánh `alt` báo hoàn thành hoặc báo lỗi rồi kết thúc tiến trình. Không cần dừng `ApplicationServerProcess` vì dùng sao lưu nhất quán (`--single-transaction`).
- **Bảng 3.2.1, 3.2.2, 3.3 và 3.4:** chốt ánh xạ đầy đủ từ phần tử thiết kế và phần tử kỹ thuật sang tiến trình/luồng và cấu trúc cài đặt (`NCKH-Backend.jar`, embedded Tomcat cho `HttpRequestThread`, Spring `TaskScheduler`, `ThreadPoolTaskExecutor`, MySQL InnoDB, `clamd`, script sao lưu).

---

## Phần 4. Tài liệu mô tả kiến trúc phân tán (DA)

### 4.1. Vì sao phân bổ các tiến trình lên các nút như vậy? (Hình 2.1 và Bảng 2.1 - 2.4)

Hệ thống chọn mẫu **Web Application Architecture (Thin Client - Fat Server)** với **3 cấp triển khai vật lý/logic** (Trình duyệt - Máy chủ ứng dụng - Máy chủ dữ liệu/sao lưu) trong khi vẫn bảo toàn nguyên vẹn **4 tầng logic** (`Presentation`, `Application`, `Business Services`, `Middleware`). Bảy quyết định phân bổ cốt lõi và lý do:

1. **Đóng gói HTML5/CSS3/JS tĩnh trong `NCKH-Backend.jar`, không bố trí máy chủ Frontend riêng:**
   - Trình duyệt (`Client Node` và `Administrator Workstation Node`) tải trực tiếp tài nguyên tĩnh từ `Application Server Node` qua HTTPS và gọi HTTP API trên **cùng origin**.
   - Lợi ích: bỏ được cấu hình CORS phức tạp, cookie phiên `SameSite` an toàn hơn, chỉ cần đóng gói và triển khai một artifact duy nhất (`NCKH-Backend.jar` trong Docker) giúp đạt mục tiêu triển khai Docker `<= 30 phút` (NFR 6) và giảm chi phí vận hành. Toàn bộ logic nghiệp vụ, RBAC và giao dịch vẫn tập trung ở server (Thin Client).

2. **Tập trung 1 `ApplicationServerProcess` (chứa đủ 11 Manager, 6 Subsystem, Domain, Persistence) trên `Application Server Node`:**
   - Giữ tất cả lớp cộng tác trong 1 JVM loại bỏ lời gọi mạng nội bộ giữa các tầng nghiệp vụ và giữ được giao dịch cục bộ ACID trên MySQL. Không ánh xạ Repository hay Entity thành tiến trình trên máy chủ CSDL, và không phân bổ các nhóm luồng (`HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread`) sang nút độc lập vì luồng thuộc không gian địa chỉ của tiến trình cha.

3. **Đặt `Malware Scanner Node (ClamAVProcess)` và `File Storage Node (Attachment volume)` cùng phân vùng `Application Server Node`:**
   - Quét mã độc chạy đồng bộ trong `HttpRequestThread` cho tệp tới `50 MB`. Đặt `clamd` trong mạng container riêng ngay cạnh ứng dụng giúp giảm độ trễ truyền stream tệp qua mạng, hỗ trợ hướng tới mục tiêu P95 tải tệp `50 MB < 10 giây`.
   - `File Storage Node` là persistent volume gắn cục bộ (truy cập bằng `File I/O`, không mở ra Internet, không cấp URL công khai), đáp ứng dung lượng `>= 100 GB/năm học` và bảo mật quyền đối tượng.

4. **Tách `Internal Database Node (MySQLServerProcess)` ra nút riêng trong mạng nội bộ (LAN riêng):**
   - Tách tài nguyên CPU/RAM/Disk I/O của MySQL InnoDB khỏi JVM ứng dụng và `clamd`, ngăn tranh chấp bộ nhớ và bảo vệ CSDL không phơi bày ra Internet (chỉ nhận `JDBC / TCP` từ `Application Server Node` và `DB backup / restore` từ máy sao lưu). Volume dữ liệu và binary log độc lập với vòng đời container.

5. **Tách `Independent Backup Host (Separate Fault Domain)` gồm `Backup Execution Environment` và `Backup Storage Node`:**
   - Nếu lưu bản sao ngay trên cùng máy/ổ đĩa của MySQL hoặc `File Storage Node`, khi cháy ổ đĩa hoặc hỏng máy chủ chính (Sự cố Loại 2) sẽ mất luôn bản sao.
   - Tách thành miền sự cố độc lập là điều kiện tiên quyết để đáp ứng cam kết NFR 4: Sự cố Loại 2 đạt DB `RPO <= 15 phút`, Tệp `RPO <= 24 giờ`, `RTO <= 2 giờ`.

6. **Đặt 4 dịch vụ bên ngoài thành 4 `<<external system>>` ngoài biên kiểm soát:**
   - `University DB System Node` (REST API mock chỉ đọc học vụ, không xác thực đăng nhập), `Faculty Management System Node` (REST mock đề xuất có kiểm tra `idempotencyKey`), `Mail Server Node` (SMTP/TLS), và `Malware Signature Feed` (chỉ nối với `Malware Scanner Node` để cập nhật chữ ký hằng ngày).
   - Giao tiếp chậm hoặc dễ gián đoạn (Khoa, Mail) đẩy sang `AsyncWorkerThread` để không kéo chậm thời gian đáp ứng HTTP của người dùng.

7. **Phân biệt nút kiến trúc với môi trường Docker khi chạy bài tập lớn:**
   - Trên môi trường phát triển/demo bài tập lớn, các container Docker (App, MySQL, ClamAV, mock services) có thể chạy chung trên một máy tính để kiểm thử chức năng. Nhóm ghi rõ trong tài liệu: cấu hình chạy chung trên 1 máy chỉ phục vụ kiểm thử chức năng, không dùng để chứng minh khả năng chịu lỗi mất máy/ổ đĩa của miền sự cố độc lập.

---

### 4.2. Áp dụng cơ chế phân tán và giải thích Hình 2.2, 2.3a, 2.3b (Bảng 2.5 - 2.11)

**Vì sao chọn HTTP/JSON + Fetch API + SSE thay vì Java RMI hay Service Registry?**
- Mẫu IBM Payroll dùng `java.rmi` (`RemoteService`, `UnicastRemoteObject`, `java.io.Serializable`) vì là ứng dụng desktop Java-to-Java. Hệ thống NCKH là ứng dụng Web chạy trên trình duyệt (HTML5/CSS3/JS trên Chrome, Edge, Firefox, Safari), nên sử dụng giao thức chuẩn Web: **HTTPS/TLS 1.3 + JSON (Spring Web MVC + Jackson) + `multipart/form-data` + SSE (`EventSource`)**.
- Các giao tiếp bên trong `ApplicationServerProcess` là lời gọi phương thức Java trực tiếp, không cần RMI. Chỉ có một ứng dụng backend nên địa chỉ dịch vụ lấy từ cấu hình triển khai, không cần `ServiceRegistry`.
- Ánh xạ DTO tại biên (`Web API`), không tuần tự hóa trực tiếp mọi JPA Entity ra JSON để tránh rò rỉ dữ liệu nhạy cảm (`passwordHash`, điểm chưa công bố) và tránh lỗi lazy-loading vòng tròn của Hibernate.

**Lý do bổ sung 2 gói mới ở DA (Hình 2.2, 2.3a, 2.3b):**
1. **`Application::Web API`**: tiếp nhận HTTP request, ánh xạ DTO Web, kiểm tra đầu vào/CSRF ở biên và chuyển tiếp tới đúng 1 trong 6 gói hoạt động. Không chứa logic nghiệp vụ cốt lõi, không phải subsystem hay process mới.
2. **`Middleware::Web Transport & JSON`**: đóng gói Spring Web MVC, Jackson (JSON), xử lý `multipart/form-data` và SSE (`SseEmitter`).

**Giải thích từng hình cấu trúc trong DA:**
- **Hình 2.2 (Các tầng kiến trúc sau khi áp dụng phân tán):** tách rõ 2 hộp `Client Side` (`Presentation: HTML/CSS/JavaScript`) và `Server Side` (`Application`, `Business Services`, `Middleware`). Mũi tên `Presentation ..> Application` nay mang nhãn **`HTTP API contract`** (trình duyệt gọi qua mạng, không import class Java). Mũi tên `Application ..> Middleware` mở rộng nhãn thành **`Web / Security / Transaction`** (thêm phần Web Transport & JSON cho gói `Web API`).
- **Hình 2.3a (Biểu đồ các gói kiến trúc chính):** `Presentation (HTML/CSS/JS)` chỉ nối vào `Application::Web API` (`HTTP API contract`); `Web API` phân phối xuống đúng 6 gói hoạt động (`User Activities` đến `Admin Activities`); khung `Application` nối vào `ExternalSystemInterfaces`, `Persistence`, `Domain` trong `Business Services`, và `Persistence` nối vào `Domain`.
- **Hình 2.3b (Phụ thuộc gói hỗ trợ cơ chế phân tán xuống 6 gói Middleware):**
  - `Application` (khung tầng) -> `ORM & RDBMS Driver` (`transaction support` cho `@Transactional`).
  - `User Activities` -> `Security Framework` (chỉ xác thực nội bộ bằng `AuthenticationProvider` + `BCrypt`, **không nối vào `HTTP & Mail Client`** theo `R-01`).
  - `Web API` -> `Security Framework` và `Web Transport & JSON`.
  - `Persistence` -> `ORM & RDBMS Driver`.
  - `AuditLogSystem` -> `Security Framework`.
  - `FileSecurityAndStorageSystem` -> `Security Framework` và `File Storage & Malware Scanner Engine`.
  - `NotificationSystem` -> `Web Transport & JSON` (nhãn `SSE`), `Scheduler & Async Execution Engine`, và `HTTP & Mail Client`.
  - `BackgroundJobSchedulerSystem` -> `Scheduler & Async Execution Engine`.
  - `FacultyManagementSystem` -> `Scheduler & Async Execution Engine` và `HTTP & Mail Client`.
  - `UniversityDBSystem` -> `HTTP & Mail Client`.

---

### 4.3. Giải thích 3 biểu đồ động cơ chế phân tán (Mục 2.2.3)

1. **Mục 2.2.3.1 - Xác thực đăng nhập qua Web API (29 bước):**
   - Khác với DM 2.4.1b ở chỗ làm rõ biên mạng và lớp biên `HttpAuthEndpoint (Web API)`: `:SignInForm (HTML/JS)` gọi `fetch POST /api/auth/login (HTTPS/JSON)` qua mạng tới `:HttpAuthEndpoint`, rồi mới gọi nội bộ `:AuthenticationManager.login(username, password)`.
   - Khung `Application Server` bọc toàn bộ các thành phần chạy trong JVM (`HttpAuthEndpoint`, `AuthenticationManager`, `AuthenticationProvider`, `UserDB`, `SessionTokenStore`, `IAuditLogSystem`), còn `:SignInForm` và `:MySQLServerProcess` nằm ngoài khung để thấy rõ ranh giới tiến trình và đường truyền mạng.
   - Ba nhánh `alt` lồng nhau kiểm soát chặt: (1) đang khóa tạm -> ghi audit `REQUIRES_NEW`, trả `HTTP 401 JSON generic error`; (2) xác thực thất bại -> tách nhánh tài khoản tồn tại (`saveLoginAttemptState` trong `REQUIRES_NEW`, khóa 30 phút nếu đủ 5 lần/5 phút) vs tài khoản không tồn tại (`incrementIpUsernameWindowCounter` + `UNAUTHENTICATED`), cả hai trả cùng `HTTP 401 JSON generic error`; (3) thành công -> kiểm tra trạng thái tài khoản, reset bộ đếm, cấp `opaqueToken` qua `HTTP 200 JSON + Set-Cookie (Secure, HttpOnly, SameSite)` (JS không lưu token trong `localStorage`, các request thay đổi dữ liệu bảo vệ bằng CSRF).

2. **Mục 2.2.3.2 - Đồng bộ dữ liệu sang Khoa sau khi đóng ca:**
   - Tách rõ 3 vùng triển khai: hộp `Application Server` (`:ScheduledJobHandler`, `faculty : IFacultyManagementSystem`, `:FacultySyncWorker`), cơ sở dữ liệu `:MySQLServerProcess`, và dịch vụ ngoài `:Faculty REST mock`.
   - Giai đoạn đóng ca (`1` -> `1.2`) chốt snapshot và lưu `FacultySyncTask` trong cùng giao dịch MySQL. Nhánh `alt` đảm bảo nếu giao dịch đóng ca rollback thì không phát sinh tác vụ nào.
   - Nếu commit thành công, mảnh `loop [Due task / eligible retry]` cho thấy `:FacultySyncWorker` nhận việc nguyên tử (`atomicClaim`), gọi `POST /faculty/sync (approvedPayload, idempotencyKey)` ra ngoài mạng **không giữ khóa nghiệp vụ**, và xử lý 3 nhánh phản hồi (`200 OK` -> `COMPLETED`; lỗi mạng/`5xx` -> cập nhật `retryCount`/`nextRetryAt`; lỗi hợp đồng `4xx` -> `FAILED_INTERVENTION_REQUIRED`).

3. **Mục 2.2.3.3 - Phân phối thông báo và khôi phục kết nối SSE:**
   - Gồm 3 phần rõ rệt:
     - *Thiết lập kênh SSE:* `:Browser (HTML/JS)` gọi `EventSource GET /api/notifications/stream (HTTPS / cookie)`. `:HTTP Endpoint` kiểm tra phiên; dùng mảnh **`break [Invalid session]`** trả `HTTP 401 Reject connection` và kết thúc ngay nếu phiên không hợp lệ; nếu hợp lệ thì đăng ký kết nối trên `:SSE Publisher`.
     - *Phát thông báo qua Outbox:* `:NotificationClient` gọi `sendUserNotification` -> stage `Notification`/`NotificationRecipient`/`OutboxEvent` trong TX. Chỉ khi commit, `:NotificationWorker` mới nhận việc nguyên tử, kiểm tra chưa thu hồi -> đẩy qua `:SSE Publisher` (`opt [Web channel and valid session]`) và/hoặc `:Mail Server` (`opt [Email channel]`, SMTP/TLS) -> ghi `deliveryStatus` / retry.
     - *Khôi phục khi rớt mạng (`opt [SSE disconnected; valid session]`):* trình duyệt tự `Reconnect EventSource`, đồng thời gọi `Fetch API` truy xuất các thông báo bị lỡ từ CSDL bền vững và khử trùng trên giao diện theo `notificationId`.

---

### 4.4. Đồng bộ dữ liệu, chế độ lỗi, kiểm chứng NFR và giới hạn mở rộng (Bảng 2.12 & 2.13)

- **Chế độ lỗi (Bảng 2.12):** Thiết kế ứng xử tường minh với 9 tình huống lỗi (mất mạng trình duyệt -> tra cứu lại + idempotency + SSE reconnect đọc bù; lỗi MySQL/App -> không xác nhận khi chưa commit, phục hồi khi restart; lỗi API Trường -> giữ nguyên hồ sơ cục bộ, không ảnh hưởng đăng nhập; lỗi API Khoa/SMTP -> lưu trạng thái và retry ngoài khóa nghiệp vụ; lỗi ClamAV -> **fail closed** không phát hành tệp; mất dữ liệu chính -> khôi phục từ `Backup Storage Node` độc lập và đối soát; thu hồi/hết phiên -> HTTP 401 + chủ động đóng `SseEmitter`; thiếu quyền -> HTTP 403; sai dữ liệu/CSRF -> từ chối phía server, không tin validation JS).
- **Kế hoạch kiểm chứng NFR (Bảng 2.13):** Các chỉ tiêu như 500 CCU, P95 `< 1.5s` / `< 2.0s` / `< 10s`, SSE `< 1s`, 100 giao dịch đăng ký/phút, RPO/RTO và triển khai Docker 30 phút là *mục tiêu cần đo đạc bằng kiểm thử tải và diễn tập restore*, không suy diễn rằng chọn Spring Boot + Docker là tự động đạt. Ví dụ: tải tệp `50 MB` trong `< 10 giây` đòi hỏi tối thiểu `40 Mbit/s` băng thông payload chưa tính overhead HTTPS và thời gian quét ClamAV.
- **Giới hạn cấu hình cơ sở khi mở rộng ngang (Scale-out):** Phương án cơ sở là 1 JVM + 1 MySQL (dự phòng bằng backup/restore, chưa phải High Availability chủ động). Nếu tương lai cần chạy nhiều instance `ApplicationServerProcess` sau Load Balancer, cần thiết kế lại 4 điểm: lưu phiên tập trung dùng chung giữa các node, cơ chế fan-out SSE (như Redis Pub/Sub), khóa phân tán/lease có thời hạn cho scheduler và worker để tránh 2 node chạy trùng job, và chia sẻ kho tệp (NFS/Object Storage thay cho volume gắn cục bộ 1 máy).

---

## Phần 5. Kịch bản liên thông 4 tài liệu, Câu hỏi phản biện và Lưu ý trước giờ bảo vệ

### 5.1. Kịch bản minh họa liên thông 4 tài liệu: Tự động đóng ca đăng ký và đồng bộ Khoa

Khi giảng viên yêu cầu chứng minh 4 tài liệu khớp nhau, có thể trình bày một kịch bản xuyên suốt:

1. **Ở IDE (Phần tử thiết kế):** Quản trị viên thao tác trên `RegistrationShiftManagementForm` (`Presentation`) -> `RegistrationShiftManager` (`Application::Admin Activities`) gọi `IBackgroundJobSchedulerSystem.scheduleShiftJobs(shift)` (`ExternalSystemInterfaces`) và `IAuditLogSystem.recordImmutableLog(event)`. Khi ca kết thúc, `BackgroundJobSchedulerSystem` gọi `IFacultyManagementSystem.exportApprovedTopicsAndGroups(shift, topics)` để lưu `FacultySyncTask`.
2. **Ở DM (Cơ chế thiết kế):** Áp dụng đồng thời 5 cơ chế: Bảo mật (`2.4.1`, `@PreAuthorize` quyền Admin + phiên MySQL), Lưu trữ & Giao dịch (`2.4.2` & `2.4.3`, lưu ca + `ScheduledJob` trong cùng TX), Tiến trình chạy ngầm (`2.4.5`, kiểm tra `scheduleVersion` dưới khóa tránh race condition với thao tác hủy ca), Ghi nhật ký (`2.4.7`, `REQUIRED` cùng TX đóng ca), và Giao tiếp hệ thống ngoài (`2.4.6`, chốt `approvedPayload` + `idempotencyKey`, đẩy bất đồng bộ kèm backoff retry).
3. **Ở RA (Kiến trúc thực thi):** Admin thao tác trên `AdminBrowserProcess` -> `HttpRequestThread` lưu ca và `ScheduledJob`. Đến giờ đóng ca, `TaskSchedulerThread` quét `ScheduledJob` đến hạn và `dispatches` sang `AsyncWorkerThread`. `AsyncWorkerThread` thực thi `ScheduledJobHandler` (chốt danh sách + lưu `FacultySyncTask` trong 1 TX MySQL), sau commit `FacultySyncWorker` gọi API Khoa ngoài khóa nghiệp vụ.
4. **Ở DA (Kiến trúc phân tán):** `Administrator Workstation Node` gửi `HTTPS/JSON` tới `Application Server Node` (`NCKH-Backend.jar`), ứng dụng ghi `MySQLServerProcess` trên `Internal Database Node` qua mạng riêng `JDBC/TCP`, sau đó worker gửi `REST/HTTPS` tới `Faculty Management System Node` và đẩy thông báo qua `SSE` / `Mail Server Node (SMTP/TLS)`.

---

### 5.2. Bộ câu hỏi phản biện trọng tâm và hướng trả lời

Công thức trả lời ngắn gọn khi bảo vệ: **Nêu vấn đề cần giải quyết -> Lý do chọn thiết kế -> Thành phần đảm nhận -> Ví dụ cụ thể -> Thừa nhận rõ giới hạn kỹ thuật.**

1. **Hỏi (IDE): Tại sao trên 6 biểu đồ bối cảnh hệ thống con đều để lực lượng `0..1` ở cả hai đầu nối giữa `<<control>>` và `<<Interface>>`?**
   - *Trả lời:* Theo mẫu Subsystem Context Diagram của IBM RUP, mỗi đối tượng điều khiển không nhất thiết gọi tới giao diện hệ thống con trong mọi thao tác của nó (ví dụ `TopicCatalogManager` tra cứu đề tài không gọi `INotificationSystem` hay `IFileSecurityAndStorageSystem`, nên đầu phía Interface là `0..1`). Ngược lại, ở trạng thái tĩnh/tức thời, một giao diện không bắt buộc luôn đang được một thể hiện Manager cụ thể gọi tới (đầu phía Manager cũng là `0..1`).

2. **Hỏi (IDE): Tại sao `UniversityDBSystem` không nối vào `Persistence` trên Hình 6.1, trong khi 5 subsystem còn lại đều nối?**
   - *Trả lời:* `UniversityDBSystem` chỉ làm adapter gọi REST API chỉ đọc của Nhà trường và trả về đối tượng `StudentProfile`. Quyền quyết định cập nhật trường học vụ nào vào `UserDB` thuộc về `StudentProfileManager` trong giao dịch cục bộ của UC 2.3. 5 subsystem còn lại đều phải tự quản lý dữ liệu bền vững hoặc bảng kỹ thuật (`ScheduledJob`, `OutboxEvent`/`NotificationRecipient`, `AuditLog`, `FacultySyncTask`, `AttachmentMetadata`).

3. **Hỏi (IDE/DM): Tại sao tầng `Application` lại có mũi tên nhảy cóc xuống `Middleware` (Hình 5.1 IDE, Hình 3.1 DM, Hình 2.2 DA)? Như vậy có phá vỡ kiến trúc phân tầng không?**
   - *Trả lời:* Đây là mô hình phân tầng linh hoạt có kiểm soát (Relaxed Layered Architecture). Phụ thuộc trực tiếp này bị giới hạn đúng ở các cơ chế kỹ thuật khai báo mức khung ứng dụng: `@PreAuthorize` (`Security Framework`), `@Transactional` (`ORM & RDBMS Driver`) và endpoint HTTP/JSON (`Web API` -> `Web Transport & JSON`). Toàn bộ truy xuất CSDL thực tế vẫn đi qua `Business Services::Persistence`, và tuyệt đối không có phụ thuộc ngược từ tầng dưới lên tầng trên.

4. **Hỏi (DM): Vì sao chọn opaque session token lưu trên MySQL thay vì JWT stateless?**
   - *Trả lời:* Đặc tả yêu cầu phiên hết hạn sau 30 phút không hoạt động (sliding idle timeout) và thu hồi tức thời khi Admin khóa tài khoản hoặc thay đổi vai trò. Opaque token lưu phía server (`SessionTokenStore`) cho phép `revokeByAccountId` có hiệu lực ngay lập tức và dễ cập nhật `lastAccessedAt` mà không cần thêm danh sách đen (blacklist) như JWT. (Không khẳng định JWT hoàn toàn không thu hồi được, chỉ nêu opaque token phù hợp hơn với cấu hình đơn tiến trình + MySQL của bài toán.)

5. **Hỏi (DM): Đã có khóa bi quan `SELECT ... FOR UPDATE` trong UC 2.8 rồi, tại sao vẫn phải tạo thêm thực thể `StudentPeriodMembership` với `UNIQUE(studentId, periodId)` và phải đọc lại dưới khóa?**
   - *Trả lời:* Hai lớp bảo vệ này phục vụ hai mục tiêu khác nhau. Khóa `Account (SV) -> ResearchTopic` tuần tự hóa các giao dịch tranh chấp và bắt MySQL đọc dữ liệu hiện hành (tránh đọc snapshot cũ của mức `REPEATABLE READ` và Level-1 cache của Hibernate). Ràng buộc `UNIQUE(studentId, periodId)` là chốt chặn toàn vẹn cuối cùng ở tầng CSDL phòng mọi trường hợp luồng khác bỏ sót giao thức khóa. Thứ tự khóa cố định giúp giảm mạnh deadlock nhưng không loại trừ 100%, nên vẫn có `retryInNewTransaction` giới hạn số lần thử.

6. **Hỏi (DM): Vì sao không dùng chung 1 bảng hàng đợi thay vì tách 3 thực thể `ScheduledJob`, `OutboxEvent` và `FacultySyncTask`?**
   - *Trả lời:* Ba thực thể phục vụ 3 vòng đời và ngữ nghĩa khác nhau: `ScheduledJob` gắn với thời điểm kích hoạt tương lai (`scheduledAt`) và kiểm soát hủy/đổi lịch qua `scheduleVersion`; `OutboxEvent` gắn với phát sự kiện thông báo ngay sau commit và kiểm tra `isRevoked`; `FacultySyncTask` lưu snapshot bất biến `approvedPayload` cùng `idempotencyKey` để đảm bảo retry gửi lại đúng dữ liệu tại thời điểm đóng ca.

7. **Hỏi (DM): Nếu Admin xem `AuditLog` mà `maskScoreForAdmin` sửa thẳng trên đối tượng `AuditLog` lấy từ JPA thì chuyện gì xảy ra?**
   - *Trả lời:* Do cơ chế dirty checking của Hibernate, khi kết thúc giao dịch Hibernate sẽ tự phát sinh câu lệnh `UPDATE` ghi đè giá trị che lên bản ghi gốc (hoặc gây lỗi từ chối quyền vì tài khoản DB ứng dụng chỉ có `INSERT`/`SELECT`). Vì vậy thiết kế bắt buộc thực hiện che điểm trên bản sao tách khỏi Persistence Context (detached copy hoặc DTO).

8. **Hỏi (RA): Tại sao quét mã độc ClamAV lại chạy đồng bộ trong `HttpRequestThread` thay vì đẩy sang `AsyncWorkerThread` như gửi Email?**
   - *Trả lời:* Nghiệp vụ tệp yêu cầu fail closed: hệ thống không được xác nhận nộp báo cáo/CV/minh chứng thành công hoặc cho phép người khác tải xuống khi tệp chưa được xác minh sạch mã độc (`R-03`). Nếu đẩy sang worker bất đồng bộ, người dùng nhận phản hồi thành công giả trong khi tệp sau đó có thể bị xóa vì nhiễm mã độc, gây sai lệch trạng thái hồ sơ và báo cáo.

9. **Hỏi (RA): Có 500 CCU đồng nghĩa phải cấu hình đúng 500 `HttpRequestThread` không?**
   - *Trả lời:* Không. CCU (Concurrent Users) là số người dùng có phiên hoạt động trong cùng khoảng thời gian, phần lớn thời gian họ đang đọc màn hình (think time), chỉ một tỷ lệ nhỏ gửi request tại cùng một mili giây. Số lượng `HttpRequestThread` và kích thước HikariCP connection pool phải thấp hơn CCU rất nhiều và được tinh chỉnh qua kiểm thử tải thực tế để tránh nghẽn CPU và cạn kết nối MySQL.

10. **Hỏi (DA): Ba cấp triển khai (Trình duyệt - App Server - DB Server) có mâu thuẫn với 4 tầng logic không?**
    - *Trả lời:* Không. Tầng logic (Layer) phân tách mã nguồn theo mức độ trừu tượng và quy tắc phụ thuộc (`Presentation`, `Application`, `Business Services`, `Middleware`). Cấp triển khai (Tier) phân bố các tiến trình lên hạ tầng vật lý/mạng. Trong kiến trúc này, 3 tầng `Application`, `Business Services` và `Middleware` cùng chạy trong một cấp triển khai `Application Server Node`.

11. **Hỏi (DA): Nếu mở rộng lên 2 máy chủ `Application Server Node` chạy song song thì kiến trúc hiện tại có lỗi gì?**
    - *Trả lời:* Sẽ phát sinh 4 vấn đề cần thiết kế lại: (1) `SseEmitter` nằm trong RAM của từng JVM nên worker ở node A không đẩy được SSE cho client đang kết nối vào node B; (2) `TaskSchedulerThread` trên cả 2 node cùng quét bảng `ScheduledJob` cần khóa phân tán/atomic claim kết hợp lease timeout; (3) `File Storage Node` đang là volume gắn cục bộ 1 máy nên node B không đọc được tệp do node A lưu; (4) `SessionTokenStore` tuy đã lưu MySQL nhưng cần kiểm tra tải truy vấn phiên và chính sách sticky session/cache. Tài liệu DA Mục 2.1.3 đã ghi nhận rõ mở rộng đa instance nằm ngoài cấu hình cơ sở.

12. **Những khẳng định quá mức cần tránh khi trả lời hội đồng:**
    - Không khẳng định khóa bi quan theo thứ tự cố định loại bỏ 100% deadlock (chỉ giảm tối đa và vẫn cần retry trong TX mới).
    - Không khẳng định Transactional Outbox đảm bảo gửi Email đúng 1 lần tuyệt đối (chỉ đảm bảo at-least-once và giảm mất thông báo).
    - Không khẳng định bảng `AuditLog` bất biến tuyệt đối trước cả quản trị viên hạ tầng đặc quyền OS/DBA (DB grants chỉ chặn trong phạm vi tài khoản ứng dụng).
    - Không khẳng định cấu hình Docker trên 1 máy laptop chứng minh được mục tiêu 500 CCU hay RPO/RTO (phải xác nhận qua load test và diễn tập restore).
    - Không khẳng định đã tích hợp thật với hệ thống Trường/Khoa (hiện sử dụng hợp đồng giả lập/mock).

---

### 5.3. Checklist đồng bộ nhỏ từ nhận xét trên Google Drive cần nắm trước giờ bảo vệ

Trong quá trình rà soát 4 tài liệu mới nhất trên Google Drive, có 3 chi tiết nhỏ từng được thành viên ghi chú comment mà nhóm cần chủ động giải thích thống nhất nếu giảng viên hỏi tới:

1. **Mũi tên `AdminBrowserProcess -> ApplicationServerProcess` trong RA:** trên sơ đồ tổng quan RA Hình 3.1.1, 3.1.2 (và DM 4.1, DA 2.1) đã ghi đầy đủ `HTTPS / SSE` cùng mũi tên `dispatches` từ `TaskSchedulerThread` sang `AsyncWorkerThread`. Riêng ở các lát cắt UC lẻ (như Hình 2.15, 2.19) mũi tên ghi `HTTPS` vì lát cắt chỉ tập trung vào luồng gửi lệnh quản trị của UC đó; thực tế kết nối SSE cảnh báo an ninh của Admin được thể hiện ở mô hình tổng quan.
2. **Cách diễn đạt `scheduleShiftJobs` ở DM Mục 2.4.5:** bảng operation ghi gộp thao tác chỉnh sửa và hủy ca cùng làm tăng `scheduleVersion`. Khi trình bày miệng, cần tách rõ hai tình huống đúng như mô tả ở IDE Mục 2.5.2: *chỉnh sửa ca* tăng `scheduleVersion`, vô hiệu hóa job cũ và tạo job mới; *hủy ca* (`CANCELLED`) chỉ vô hiệu hóa job cũ và **không** tạo job mở/đóng ca mới.
3. **Đồng bộ giữa 2 tab trong file DM trên Drive và file UML 2.5 bổ sung:** file Google Docs DM hiện có bản cập nhật các hình UML 2.5 (đã thay khung `group` bằng `alt`/`opt`/`loop`/`note` chuẩn UML 2.5 cho 7 khung nhìn động và đồng bộ `2.4.4a` với Composition `Notification 1 ◆-- 0..* NotificationRecipient`). Khi chiếu bảo vệ, sử dụng đúng bộ hình chuẩn UML 2.5 để tránh bị hỏi về cú pháp `group` của PlantUML.

### 5.4. Ánh xạ API trên biểu đồ thiết kế với API của demo

[Ánh xạ API](anh-xa-api-thiet-ke-va-demo.md).
