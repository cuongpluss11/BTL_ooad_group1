# Tài liệu chuẩn bị bảo vệ phần Thiết kế kiến trúc (Assignment 3)

**Dự án** · Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH), Nhóm 1, Đại học Công nghệ – ĐHQGHN

**Bốn tài liệu nguồn**

1. Xác định các phần tử thiết kế (Identify Design Elements, IDE).
2. Xác định các cơ chế thiết kế (Identify Design Mechanisms, DM).
3. Mô tả kiến trúc thực thi (Describe the Run-time Architecture, RA).
4. Mô tả kiến trúc phân tán (Describe Distribution, DA).

Bấm vào sơ đồ để mở ảnh gốc. [Bộ tài liệu kiến trúc](https://drive.google.com/drive/folders/1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy)

[0. Mạch liên kết](#rup) · [1. Phần tử thiết kế](#ide) · [2. Cơ chế thiết kế](#dm) · [3. Kiến trúc thực thi](#ra) · [4. Kiến trúc phân tán](#da) · [5. Câu hỏi bảo vệ](#bao-ve)

<a id="rup"></a>

## 0. Mạch liên kết 4 tài liệu theo quy trình RUP

Bốn tài liệu trong thư mục `Thiết kế kiến trúc` tương ứng với 4 hoạt động kế tiếp trong pha tinh chỉnh kiến trúc (Refine the Architecture) của RUP:

| **Thứ tự** | **Tài liệu (Hoạt động RUP)** | **Câu hỏi kiến trúc cần trả lời** | **Đầu ra bàn giao cho bước sau** |
| --- | --- | --- | --- |
| 1 | **Xác định các phần tử thiết kế** (Identify Design Elements) | Hệ thống gồm những lớp thiết kế, hệ thống con, giao diện, gói và tầng kiến trúc nào? | 21 Form/View, 11 Manager/Coordinator, 20 Entity, 6 Subsystem + 6 Interface, 4 tầng logic, cấu trúc gói |
| 2 | **Xác định các cơ chế thiết kế** (Identify Design Mechanisms) | Các vấn đề kỹ thuật xuyên suốt (bảo mật, lưu trữ, giao dịch, giao tiếp, tiến trình nền, tích hợp ngoài, audit, phân tán) được giải quyết bằng mẫu thiết kế và công nghệ nào? | 8 cơ chế cài đặt chuẩn hóa (`2.4.1` đến `2.4.8`, 28 sơ đồ tĩnh/động + Bảng Pattern Binding 21 vai trò `<<role>>`) + khung nhìn Logical, Process và Deployment |
| 3 | **Mô tả kiến trúc thực thi** (Describe the Run-time Architecture) | Các phần tử thiết kế chạy trong tiến trình và luồng nào? Vòng đời, tương tranh và phục hồi diễn ra ra sao? | 6 tiến trình (`<<process>>`), 3 nhóm luồng (`<<thread>>`), 19 lát cắt tiến trình theo UC, vòng đời khởi tạo/request/job/backup |
| 4 | **Mô tả kiến trúc phân tán** (Describe Distribution) | Các tiến trình đặt trên nút vật lý/logic nào? Giao tiếp qua mạng bằng giao thức gì và chịu lỗi ra sao? | Mô hình triển khai 3 cấp thống nhất với DM Hình 5.1, 12 nút/tài nguyên, áp dụng cơ chế `2.4.8` qua gói `Application::Web API` và `Middleware::Web Transport & JSON`, 3 bảng cốt lõi (`Bảng 2.1` kết nối, `Bảng 2.2` ánh xạ cơ chế phân tán, `Bảng 2.3` chế độ lỗi) |

Mỗi tài liệu làm mịn phần việc của mình và kế thừa nguyên trạng hợp đồng của tài liệu trước

- **Liên kết Lecture 8 (DM) và Lecture 10 (DA):** DM Mục `2.4.8` đặc tả cơ chế Phân tán ở mức mẫu cộng tác tái sử dụng (dùng các vai trò `<<role>>` và thành phần `<<framework>>`). Khi sang DA Mục `2.2`, nhóm áp dụng mẫu này vào cấu trúc gói thực tế bằng cách bổ sung gói kỹ thuật `Application::Web API` và `Middleware::Web Transport & JSON`, không làm thay đổi trách nhiệm nghiệp vụ của 11 lớp Manager, 20 thực thể miền và 6 hệ thống con.
- **Đồng bộ ngược với Pha Phân tích (Assignment 2 v2.1):** Để giữ truy vết liền mạch từ phân tích sang thiết kế, nhóm đã cập nhật đồng bộ cơ chế `Phân tán` vào bảng ánh xạ của `Phân tích ca sử dụng` (v2.1, bổ sung cho 8 lớp điều khiển và 10 lớp ranh giới người dùng) và `Phân tích kiến trúc` (v2.1, bổ sung phân tách Client/Server Web API ở Mục `2.4` và cột `Phân tán` trong bảng 15 thực thể Mục `3.2`).
- **Quy ước stereotype hệ thống con theo chuẩn IBM RUP:** Trên 6 biểu đồ bối cảnh hệ thống con (IDE `2.1.1` đến `2.6.1`) và các biểu đồ mô hình tiến trình (RA), hộp lớp biểu diễn giao diện/đại diện gọi của hệ thống con giữ stereotype `<<subsystem proxy>>` (theo `Eg_07` và `Eg_09`). Trên các biểu đồ phụ thuộc gói (IDE Hình `6.1`, DM Hình `3.2`, DA Hình `2.3b`), gói đóng gói hệ thống con dùng stereotype `<<subsystem>>`.

<a id="ide"></a>

## Phần 1. Tài liệu về xác định các phần tử thiết kế (IDE)

### 1.1. Vì sao hệ thống đưa ra đúng 6 hệ thống con (`<<subsystem>>`)?

Theo phương pháp luận RUP (Lecture 7: Identify Design Elements), một phần tử được đóng gói thành `<<subsystem>>` khi thỏa mãn một trong hai tiêu chí: đóng gói giao tiếp với hệ thống bên ngoài để cách ly sự thay đổi của API/giao thức, hoặc đóng gói một dịch vụ hạ tầng/nghiệp vụ phức tạp được tái sử dụng bởi nhiều lớp điều khiển. Nhóm chia 6 hệ thống con theo đúng 2 nhóm này:

#### Nhóm 1 · Đóng gói hệ thống bên ngoài (2 hệ thống con)

1. **`UniversityDBSystem` (`IUniversityDBSystem`)**: Tách từ lớp biên phân tích `UniversityDBBoundary`. Nhiệm vụ duy nhất là gọi REST API chỉ đọc của Nhà trường để lấy học vụ sinh viên (GPA, CPA, lớp, khóa học) qua `syncStudentAcademicInfo(studentCode)`.
    - *Vì sao không để `StudentProfileManager` gọi trực tiếp API Nhà trường?* Nếu URL, định dạng JSON, cách xác thực API hoặc cơ chế xử lý timeout của Nhà trường thay đổi, logic nghiệp vụ hồ sơ sinh viên sẽ phải sửa theo. `UniversityDBSystem` đóng vai trò lớp thích nghi (Adapter/Proxy), giữ `StudentProfileManager` chỉ phụ thuộc vào chữ ký `IUniversityDBSystem`.
    - *Vì sao `UniversityDBSystem` không đảm nhận xác thực đăng nhập?* Theo quyết định `R-01`, toàn bộ tài khoản (`Account`, `AccountRole`, `Role`) đã được cấp phát và khởi tạo sẵn trong `UserDB` với mật khẩu băm `BCrypt` (`passwordHash`). Luồng đăng nhập dùng `AuthenticationProvider` của Spring Security truy vấn trực tiếp `UserDB`, tách biệt hoàn toàn khỏi API Nhà trường. Nhờ đó, khi API Nhà trường gặp sự cố hoặc timeout, người dùng vẫn đăng nhập làm việc bình thường.
2. **`FacultyManagementSystem` (`IFacultyManagementSystem`)**: Tách từ lớp biên phân tích `FacultySystemBoundary`. Nhiệm vụ là chốt snapshot danh sách đề tài, GVHD, nhóm sinh viên đã duyệt sau khi đóng ca đăng ký (`approvedPayload`), sinh `idempotencyKey`, lưu bền vững bản ghi `FacultySyncTask` trong cùng giao dịch đóng ca, và đẩy bất đồng bộ sang Hệ thống Quản lý Khoa (mục tiêu `<= 5 phút` khi kết nối khả dụng).
    - *Vì sao không gộp chung `UniversityDBSystem` và `FacultyManagementSystem` thành một hệ thống con tích hợp ngoài?* Hai hệ thống này ngược nhau hoàn toàn về bản chất: `UniversityDBSystem` đọc đồng bộ (`GET`), không lưu bảng trạng thái, lỗi thì giữ nguyên hồ sơ cũ; `FacultyManagementSystem` đẩy dữ liệu bất đồng bộ (`POST`), phải chốt snapshot bền vững vào `FacultySyncTask`, có worker chạy nền và cơ chế retry kèm `idempotencyKey`. Gộp lại sẽ phá vỡ tính gắn kết cao (High Cohesion).

#### Nhóm 2 · Đóng gói dịch vụ nghiệp vụ/hạ tầng phức tạp dùng chung (4 hệ thống con)

1. **`NotificationSystem` (`INotificationSystem`)**: Phục vụ 9/11 lớp điều khiển và 3 hệ thống con khác (`BackgroundJobSchedulerSystem`, `AuditLogSystem`, `FileSecurityAndStorageSystem`).
    - *Vì sao đã có thực thể `Notification` mà vẫn cần `NotificationSystem`?* `Notification` chỉ là thực thể dữ liệu lưu nội dung thông báo. `NotificationSystem` đóng gói toàn bộ quy trình phức tạp: tách bản ghi `NotificationRecipient` riêng cho từng người nhận (giải quyết mâu thuẫn `R-10` khi broadcast cho hàng trăm người), ghi `OutboxEvent` trong cùng giao dịch nghiệp vụ, đẩy Web thời gian thực qua SSE (`< 1.0 giây` ở tải chuẩn), gửi Email bất đồng bộ qua SMTP, xử lý retry và thu hồi thông báo (`revokeNotification`). Nếu không đóng gói, 9 Manager sẽ phải tự lặp lại toàn bộ logic này.
2. **`FileSecurityAndStorageSystem` (`IFileSecurityAndStorageSystem`)**: Phục vụ 4 lớp điều khiển có nghiệp vụ tệp đính kèm (`StudentProfileManager` cho CV, `ReportTrackingManager` cho báo cáo, `TopicCatalogManager` cho tài liệu hướng dẫn, `GradeAppealManager` cho minh chứng khiếu nại).
    - *Vì sao phải đóng gói khép kín thành subsystem?* Đặc tả bổ sung (NFR 2.5.4) yêu cầu quét mã độc 100% tệp và chặn tuyệt đối định dạng thực thi nguy hiểm (`.exe`, `.bat`, `.sh`, `.vbs`, `.cmd`, `.msi`). Ở pha phân tích (Report 2), `GradeAppealManager` từng bỏ sót bước quét tệp (`R-03`). Khi đóng gói vào `FileSecurityAndStorageSystem`, bốn thao tác nội bộ `-verifyFileExtensionAndSize`, `-scanMalware`, `-storeAttachment`, `-verifyObjectLevelAuthorization` được đặt ở mức `private`, chỉ mở 2 cổng `uploadSecureAttachment` và `retrieveAttachment`. Không một lớp điều khiển nào ở tầng `Application` có thể lách qua bước quét ClamAV hay tự ghi thẳng xuống ổ đĩa.
3. **`BackgroundJobSchedulerSystem` (`IBackgroundJobSchedulerSystem`)**: Phục vụ `ScheduleAndCouncilManager`, `RegistrationShiftManager`, `AppointmentCoordinator` và quá trình khởi động của `SpringBoot`.
    - *Vì sao cần tách subsystem riêng thay vì dùng trực tiếp `@Scheduled` trong các Manager?* Hệ thống NCKH có nhiều sự kiện tự động diễn ra khi không có yêu cầu HTTP: đóng/mở cổng giai đoạn (`<= 1 phút`), mở/đóng ca đăng ký, kiểm tra quá hạn nộp báo cáo, nhắc lịch hẹn trước 30 phút, và chạy bù 100% tác vụ bị lỡ sau sự cố hạ tầng (NFR 2.3). Subsystem này tách biệt trách nhiệm: Manager chỉ khai báo việc gì cần làm vào lúc nào (lưu bản ghi `ScheduledJob` kèm `targetId` và `scheduleVersion`), còn việc quét lịch, chống chạy lại bản lịch cũ và phục hồi sau crash do subsystem đảm nhận.
4. **`AuditLogSystem` (`IAuditLogSystem`)**: Phục vụ 10/11 lớp điều khiển (toàn bộ trừ `AppointmentCoordinator`), cùng `BackgroundJobSchedulerSystem` và `FileSecurityAndStorageSystem`.
    - *Vì sao đã có thực thể `AuditLog` mà vẫn cần `AuditLogSystem`?* NFR 2.4 và 2.5.3 đặt ra hai yêu cầu nghiêm ngặt: ghi nhật ký bất biến lưu tối thiểu 24 tháng (chỉ cho `INSERT`/`SELECT`, chặn tuyệt đối sửa/xóa), và giải quyết xung đột `R-06` (Admin là người duy nhất được xem `AuditLog`, nhưng Ma trận RBAC cấm Admin xem điểm số). `AuditLogSystem` tập trung hóa định dạng `AuditEvent`, tách giao dịch `REQUIRED` (thao tác hợp lệ) với `REQUIRES_NEW` (thao tác bị từ chối/đăng nhập sai), kích hoạt cảnh báo an ninh qua `INotificationSystem`, và che giá trị điểm số phía máy chủ (`-maskScoreForAdmin`) trên bản sao dữ liệu trước khi trả cho Admin.

**Hai câu hỏi thường gặp về 6 subsystem**

- *Vì sao không tách Xác thực/Bảo mật thành subsystem thứ 7?* Xác thực và phân quyền trong Spring Boot được hiện thực bằng bộ lọc hạ tầng (`SecurityFilterChain`), `AuthenticationProvider` chuẩn của Spring Security kết hợp `UserDB` nội bộ và `SessionTokenStore`. Các thao tác đăng nhập/đăng xuất do `AuthenticationManager` (tầng `Application`) điều phối trực tiếp, không có hệ thống xác thực ngoài nào cần đóng gói proxy.
- *6 subsystem có phải là 6 microservice hay 6 tiến trình độc lập không?* Không. Subsystem là đơn vị đóng gói ở khung nhìn logic (Logical View). Cả 6 subsystem đều triển khai cùng nhau trong một `ApplicationServerProcess` (Modular Monolith trên Spring Boot) để tránh độ trễ RPC và giữ chung ranh giới giao dịch MySQL.

### 1.2. Giải thích từng hình, từng liên kết và lực lượng trong IDE

#### Quy tắc chung về liên kết và lực lượng trên 6 biểu đồ bối cảnh hệ thống con (Hình 2.1.1 đến Hình 2.6.1)

Trước khi đi vào từng hình, cần nắm 4 quy ước UML mà nhóm áp dụng nhất quán theo mẫu chuẩn IBM RUP (Lecture 7):

1. **Quan hệ Association (nét liền) kèm lực lượng `0..1` ở cả hai đầu giữa `<<control>>` và `<<Interface>>`**:
    - **Đầu phía giao diện mang 0..1.** Với một đối tượng điều khiển, hình cho phép tối đa một liên kết tới đối tượng thực hiện giao diện tương ứng. Chẳng hạn khi chỉ đọc hồ sơ cục bộ, StudentProfileManager không cần đồng bộ học vụ.
    - **Đầu phía lớp điều khiển mang 0..1.** Đọc theo chiều ngược lại với một đối tượng phía giao diện. Hình muốn thể hiện liên kết tùy chọn trong phạm vi bối cảnh.
    - **Phạm vi diễn giải.** Bội số đo số liên kết đối tượng. Để đánh giá số lời gọi đồng thời, cần xét riêng cách chia sẻ đối tượng và nhóm luồng trong RA.
2. **Quan hệ Interface Realization (nét đứt, mũi tên tam giác rỗng) từ `<<subsystem proxy>>` tới `<<Interface>>`**: khẳng định hệ thống con cam kết cài đặt đầy đủ mọi operation khai báo trong giao diện, đồng thời ẩn toàn bộ lớp nội bộ và phương thức `private` sau giao diện đó.
3. **Quan hệ Dependency (nét đứt, mũi tên mở) tới `<<entity>>`, `<<DTO>>`, `<<enumeration>>` và `<<Interface>>` khác**: dùng Dependency thay cho Association vì giao diện và subsystem không giữ tham chiếu sở hữu dài hạn tới các đối tượng dữ liệu này, mà chỉ nhận làm tham số đầu vào, trả về làm kết quả hoặc tạo/lưu tạm thời trong phạm vi lời gọi phương thức.
4. **Ranh giới ẩn thông tin giữa `<<Interface>>` và `<<subsystem proxy>>`**: `<<Interface>>` chỉ phụ thuộc vào các kiểu xuất hiện trên chữ ký phương thức công khai. Các thực thể kỹ thuật nội bộ (`FacultySyncTask`, `NotificationRecipient`, `SystemConfig`, `ScheduledJob`) và các giao diện phụ trợ (`IAuditLogSystem`, `INotificationSystem`, `IFacultyManagementSystem`) chỉ nối từ `<<subsystem proxy>>`, không nối từ `<<Interface>>`. Thiết kế này ngăn chi tiết cài đặt bị rò rỉ ra tầng `Application`.

<a id="ide-1"></a>

#### Hình 2.1.1: Hệ thống con `UniversityDBSystem`

[![Hình 2.1.1 · Hệ thống con UniversityDBSystem](hinh-kien-truc/ide-1.png)](hinh-kien-truc/ide-1.png)

| **Nguồn** | **Loại liên kết &amp; Nhãn** | **Lực lượng** | **Đích** | **Lý do thiết kế** |
| --- | --- | --- | --- | --- |
| `StudentProfileManager` (`<<control>>`) | Association (`queries`) | `0..1` — `0..1` | `IUniversityDBSystem` (`<<Interface>>`) | Duy nhất `StudentProfileManager` cần đồng bộ GPA/CPA/lớp/khóa học (UC 2.3). Dùng `0..1` vì các thao tác đọc/sửa kỹ năng tự khai báo không cần gọi sang Nhà trường. |
| `UniversityDBSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IUniversityDBSystem` | Hiện thực `+syncStudentAcademicInfo(studentCode : String) : StudentProfile`. |
| `IUniversityDBSystem` | Dependency | (không có) | `StudentProfile` (`<<entity>>`) | Kiểu trả về của operation trong chữ ký giao diện là `StudentProfile`. |
| `UniversityDBSystem` | Dependency | (không có) | `StudentProfile` (`<<entity>>`) | Subsystem tạo và ánh xạ dữ liệu JSON học vụ từ API Nhà trường thành đối tượng `StudentProfile` để trả về. |

*Điểm lưu ý khi bảo vệ:* Hình 2.1.1 không có `AuthenticationManager` nối vào `IUniversityDBSystem` và không có `getAccountIdentity` do đã chốt `R-01` (xác thực hoàn toàn nội bộ trên `UserDB`).

<a id="ide-2"></a>

#### Hình 2.2.1: Hệ thống con `FacultyManagementSystem`

[![Hình 2.2.1 · Hệ thống con FacultyManagementSystem](hinh-kien-truc/ide-2.png)](hinh-kien-truc/ide-2.png)

| **Nguồn** | **Loại liên kết &amp; Nhãn** | **Lực lượng** | **Đích** | **Lý do thiết kế** |
| --- | --- | --- | --- | --- |
| `RegistrationShiftManager` (`<<control>>`) | Association (`exports`) | `0..1` — `0..1` | `IFacultyManagementSystem` (`<<Interface>>`) | Quản trị viên có thể đóng ca thủ công hoặc kích hoạt `retrySync(taskId)` qua `RegistrationShiftManager`. Dùng `0..1` vì thao tác tạo/hủy ca không gọi xuất dữ liệu. |
| `FacultyManagementSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IFacultyManagementSystem` | Hiện thực `+exportApprovedTopicsAndGroups(shift, topics) : String` và `+retrySync(taskId) : void`. |
| `IFacultyManagementSystem` | Dependency | (không có) | `RegistrationShift`, `ResearchTopic` | Hai thực thể xuất hiện trực tiếp trong danh sách tham số của `exportApprovedTopicsAndGroups`. |
| `FacultyManagementSystem` | Dependency | (không có) | `RegistrationShift`, `ResearchTopic` | Subsystem đọc thông tin ca và danh sách đề tài đã duyệt để đóng gói `approvedPayload`. |
| `FacultyManagementSystem` | Dependency (`persists`) | (không có) | `FacultySyncTask` (`<<entity>>`) | Subsystem lưu bền vững tác vụ đồng bộ (7 thuộc tính: `taskId`, `shiftId`, `approvedPayload`, `status`, `retryCount`, `nextRetryAt`, `idempotencyKey`) trong cùng TX đóng ca. `IFacultyManagementSystem` không phụ thuộc `FacultySyncTask` để ẩn chi tiết hàng đợi retry khỏi client. |

*Điểm lưu ý khi bảo vệ:* Khi ca đóng tự động theo lịch, đối tượng gọi `IFacultyManagementSystem` là `BackgroundJobSchedulerSystem` (qua `ScheduledJobHandler` ở tầng `Business Services`), được thể hiện ở Hình 2.5.1 thay vì để `BackgroundJobSchedulerSystem` gọi ngược lên `RegistrationShiftManager`.

<a id="ide-3"></a>

#### Hình 2.3.1: Hệ thống con `NotificationSystem`

[![Hình 2.3.1 · Biểu đồ hệ thống con NotificationSystem](hinh-kien-truc/ide-3.png)](hinh-kien-truc/ide-3.png)

| **Nguồn** | **Loại liên kết &amp; Nhãn** | **Lực lượng** | **Đích** | **Lý do thiết kế** |
| --- | --- | --- | --- | --- |
| 9 lớp `<<control>>` (`ReportTrackingManager`, `TopicRegistrationManager`, `TopicCatalogManager`, `ScheduleAndCouncilManager`, `CouncilEvaluationManager`, `AppointmentCoordinator`, `UserAccountManager`, `GradeAppealManager`, `RegistrationShiftManager`) | Association (`notifies`) | `0..1` — `0..1` | `INotificationSystem` (`<<Interface>>`) | 9 lớp điều khiển phát sinh sự kiện nghiệp vụ cần báo cho người dùng qua Web/Email. Dùng `0..1` vì không phải mọi thao tác trên Manager đều gửi thông báo (ví dụ `TopicCatalogManager` tra cứu đề tài không gửi thông báo, chỉ gửi khi đề xuất/cập nhật). |
| `NotificationSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `INotificationSystem` | Hiện thực 4 operation: `sendUserNotification`, `broadcastNotification`, `revokeNotification`, `markAsRead`. |
| `INotificationSystem` | Dependency | (không có) | `Account`, `Notification` | Hai kiểu tham số xuất hiện trong chữ ký 4 phương thức công khai. |
| `NotificationSystem` | Dependency | (không có) | `Account`, `Notification` | Subsystem sử dụng thông tin người nhận (`Account`) và nội dung (`Notification`) để lưu và định tuyến. |
| `NotificationSystem` | Dependency (`manages`) | (không có) | `NotificationRecipient` (`<<entity>>`) | Subsystem quản lý bảng trung gian 4 thuộc tính (`notificationId`, `accountId`, `readAt`, `deliveryStatus`) để tách trạng thái đọc/gửi cho từng người nhận (`R-10`). Giao diện `INotificationSystem` không lộ thực thể này ra ngoài. |

*Vì sao thiếu 2 lớp điều khiển trong 11 Manager?* `AuthenticationManager` không gọi trực tiếp `INotificationSystem` vì cảnh báo đăng nhập sai vượt ngưỡng do `AuditLogSystem` kích hoạt qua `INotificationSystem` (Hình 2.6.1). `StudentProfileManager` chỉ cập nhật hồ sơ cá nhân của chính sinh viên, không có yêu cầu gửi thông báo cho tác nhân khác.

<a id="ide-4"></a>

#### Hình 2.4.1: Hệ thống con `FileSecurityAndStorageSystem`

[![Hình 2.4.1 · Hệ thống con FileSecurityAndStorageSystem](hinh-kien-truc/ide-4.png)](hinh-kien-truc/ide-4.png)

| **Nguồn** | **Loại liên kết &amp; Nhãn** | **Lực lượng** | **Đích** | **Lý do thiết kế** |
| --- | --- | --- | --- | --- |
| 4 lớp `<<control>>` (`TopicCatalogManager`, `StudentProfileManager`, `ReportTrackingManager`, `GradeAppealManager`) | Association (`uses`) | `0..1` — `0..1` | `IFileSecurityAndStorageSystem` (`<<Interface>>`) | Đúng 4 Manager có nghiệp vụ tải lên/tải xuống tệp (tài liệu hướng dẫn, CV, báo cáo tiến độ/tổng kết, minh chứng khiếu nại). Dùng `0..1` vì các thao tác chỉ sửa text (không đính kèm tệp) không gọi interface này. |
| `FileSecurityAndStorageSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IFileSecurityAndStorageSystem` | Hiện thực 2 operation công khai (`uploadSecureAttachment`, `retrieveAttachment`) và đóng gói 4 operation `private` (`-verifyFileExtensionAndSize`, `-scanMalware`, `-storeAttachment`, `-verifyObjectLevelAuthorization`). |
| `IFileSecurityAndStorageSystem` | Dependency | (không có) | `FileData` (`<<DTO>>`), `AttachmentMetadata` (`<<entity>>`), `AttachmentType` (`<<enumeration>>`) | Ba kiểu tham số/trả về trong chữ ký giao diện (`AttachmentType` gồm 4 hằng: `CV`, `PROGRESS_REPORT`, `GUIDANCE_DOC`, `APPEAL_EVIDENCE`). |
| `FileSecurityAndStorageSystem` | Dependency | (không có) | `FileData`, `AttachmentMetadata`, `SystemConfig`, `AttachmentType` | Ngoài 3 kiểu của hợp đồng, subsystem đọc `SystemConfig` để lấy ngưỡng dung lượng động (`5 MB` CV, `50 MB` loại khác) mà không cần client truyền vào. |
| `FileSecurityAndStorageSystem` | Dependency | (không có) | `IAuditLogSystem`, `INotificationSystem` | Khi phát hiện mã độc hoặc lỗi quét ClamAV, subsystem tự ghi `AuditEvent` độc lập (`REQUIRES_NEW`) và gửi cảnh báo cho Admin qua interface, không phụ thuộc cài đặt cụ thể của hai subsystem kia. |

<a id="ide-5"></a>

#### Hình 2.5.1: Hệ thống con `BackgroundJobSchedulerSystem`

[![Hình 2.5.1 · Hệ thống con BackgroundJobSchedulerSystem](hinh-kien-truc/ide-5.png)](hinh-kien-truc/ide-5.png)

| **Nguồn** | **Loại liên kết &amp; Nhãn** | **Lực lượng** | **Đích** | **Lý do thiết kế** |
| --- | --- | --- | --- | --- |
| 3 lớp `<<control>>` (`AppointmentCoordinator`, `ScheduleAndCouncilManager`, `RegistrationShiftManager`) | Association (`schedules`) | `0..1` — `0..1` | `IBackgroundJobSchedulerSystem` (`<<Interface>>`) | Ba lớp điều khiển tạo/thay đổi các mốc thời gian tự động (nhắc lịch hẹn trước 30 phút, cổng giai đoạn &amp; hạn báo cáo đợt NCKH, mở/đóng ca đăng ký). Dùng `0..1` vì các thao tác truy vấn hoặc từ chối không đặt lịch. |
| `BackgroundJobSchedulerSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IBackgroundJobSchedulerSystem` | Hiện thực 6 operation công khai (`schedulePhaseGateJobs`, `scheduleShiftJobs`, `scheduleAppointmentReminder`, `cancelAppointmentReminder`, `scheduleReportDeadlineJob`, `executeFallbackRecovery`). |
| `IBackgroundJobSchedulerSystem` | Dependency | (không có) | `ResearchPeriod`, `RegistrationShift`, `Appointment` | Ba thực thể làm tham số đầu vào cho các phương thức lập lịch. |
| `BackgroundJobSchedulerSystem` | Dependency | (không có) | `ResearchPeriod`, `RegistrationShift`, `Appointment` | Subsystem trích xuất mã định danh (`targetId`) và mốc thời gian từ các thực thể này. |
| `BackgroundJobSchedulerSystem` | Dependency (`persists`) | (không có) | `ScheduledJob` (`<<entity>>`) | Lưu bền vững 8 thuộc tính (`jobId`, `jobType`, `targetId`, `scheduledAt`, `status`, `retryCount`, `nextRetryAt`, `scheduleVersion`) để phục hồi sau crash và chống chạy job lỗi thời. |
| `BackgroundJobSchedulerSystem` | Dependency (`uses`) | (không có) | `IFacultyManagementSystem`, `INotificationSystem`, `IAuditLogSystem` | Khi job đến hạn, worker bên trong tầng `Business Services` (`ScheduledJobHandler`) gọi trực tiếp các giao diện này để chốt đồng bộ Khoa, phát thông báo nhắc hẹn/đóng mở cổng và ghi nhật ký thay đổi tự động, tuyệt đối không gọi ngược lên tầng `Application`. |

*Vì sao `ReportTrackingManager` không nằm trong Hình 2.5.1?* Theo chỉnh sửa thống nhất giữa IDE và DM, hạn nộp báo cáo được Trưởng khoa cấu hình khi lập lịch đợt NCKH tại `ScheduleAndCouncilManager` (`scheduleReportDeadlineJob`). Khi sinh viên nộp báo cáo, `ReportTrackingManager` đối chiếu trực tiếp với đồng hồ máy chủ, không phải nơi đăng ký job định kỳ.

<a id="ide-6"></a>

#### Hình 2.6.1: Hệ thống con `AuditLogSystem`

[![Hình 2.6.1 · Hệ thống con AuditLogSystem](hinh-kien-truc/ide-6.png)](hinh-kien-truc/ide-6.png)

| **Nguồn** | **Loại liên kết &amp; Nhãn** | **Lực lượng** | **Đích** | **Lý do thiết kế** |
| --- | --- | --- | --- | --- |
| 10 lớp `<<control>>` (tất cả 11 Manager trừ `AppointmentCoordinator`) | Association (`logs to`) | `0..1` — `0..1` | `IAuditLogSystem` (`<<Interface>>`) | Đáp ứng độ phủ 100% sự kiện trọng yếu của NFR 2.4 (`R-05`). Dùng `0..1` vì thao tác đọc/tra cứu thông thường trên một số Manager không ghi audit, còn `UserAccountManager` dùng thêm `retrieveAuditLogs(filter)`. |
| `AuditLogSystem` (`<<subsystem proxy>>`) | Interface Realization | (không có) | `IAuditLogSystem` | Hiện thực `+recordImmutableLog(event : AuditEvent) : AuditLog`, `+retrieveAuditLogs(filter : AuditLogFilter) : List<AuditLog>`, và đóng gói phương thức riêng `-maskScoreForAdmin(logs) : List<AuditLog>`. |
| `IAuditLogSystem` | Dependency | (không có) | `AuditEvent` (`<<DTO>>`), `AuditLogFilter` (`<<DTO>>`), `AuditLog` (`<<entity>>`) | Các kiểu tham số và giá trị trả về của 2 operation công khai. |
| `AuditLogSystem` | Dependency | (không có) | `AuditEvent`, `AuditLogFilter`, `AuditLog` | Chuyển đổi `AuditEvent` sang thực thể `AuditLog` append-only, lọc theo `AuditLogFilter` và che điểm trước khi trả về. |
| `AuditLogSystem` | Dependency (`alerts`) | (không có) | `INotificationSystem` | Khi nhận sự kiện an ninh nghiêm trọng (đăng nhập sai vượt ngưỡng 5 lần/5 phút, vượt quyền 403), `AuditLogSystem` chủ động phát cảnh báo Admin qua `INotificationSystem` trong vòng `<= 1 phút`. |

*Vì sao `AppointmentCoordinator` không nối vào `IAuditLogSystem`?* NFR 2.4 liệt kê danh mục sự kiện bắt buộc ghi nhật ký gồm đăng nhập, đề tài, phê duyệt/hủy SV, tệp, báo cáo, điểm số, job nền, ca đăng ký, thu hồi thông báo và khóa/mở tài khoản; lịch hẹn trao đổi thông thường giữa SV và GVHD không thuộc nhóm sự kiện an ninh hay thay đổi kết quả học thuật bắt buộc ghi `AuditLog`.

<a id="ide-7"></a>

#### Hình 5.1: Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc (4 tầng)

[![Hình 5.1 · Biểu đồ quan hệ phụ thuộc giữa các lớp kiến trúc](hinh-kien-truc/ide-7.png)](hinh-kien-truc/ide-7.png)

Biểu đồ gồm 4 gói mang stereotype `<<layer>>` xếp từ trên xuống: `Presentation` -&gt; `Application` -&gt; `Business Services` -&gt; `Middleware`.

- **Ba mũi tên phụ thuộc nét đứt chuẩn (`Presentation ..> Application`, `Application ..> Business Services`, `Business Services ..> Middleware`)**: bảo đảm kiến trúc phân tầng một chiều, không có phụ thuộc ngược từ tầng dưới lên tầng trên.
- **Một mũi tên phụ thuộc trực tiếp có chủ ý (`Application ..> Middleware`)**: thể hiện kiến trúc phân tầng linh hoạt (Relaxed Layered Architecture). Tầng `Application` chỉ được phép sử dụng trực tiếp đúng 2 gói hạ tầng của `Middleware`: 1. `Security Framework`: dùng annotation `@PreAuthorize` và cơ chế xác thực/quản lý phiên của Spring Security. 2. `ORM & RDBMS Driver`: dùng annotation `@Transactional` khai báo ranh giới giao dịch ở mức điều phối ca sử dụng.
- Mọi thao tác đọc/ghi CSDL thực tế của `Application` vẫn đi qua `Business Services::Persistence`, không gọi JDBC trực tiếp.

<a id="ide-8"></a>

#### Hình 6.1: Biểu đồ quan hệ phụ thuộc giữa các gói

[![Hình 6.1 · Biểu đồ quan hệ phụ thuộc giữa các gói](hinh-kien-truc/ide-8.png)](hinh-kien-truc/ide-8.png)

Hình 6.1 mở rộng Hình 5.1 xuống cấp gói (package) với hệ thống mũi tên màu phân nhóm rõ ràng:

1. **`Presentation` -&gt; 6 gói hoạt động của `Application`** (6 mũi tên nét đứt đen): 21 Form/View chỉ gọi vào 6 gói hoạt động (`User Activities`, `Council Activities`, `Student Activities`, `Student & Lecturer Activities`, `Admin Activities`, `Dean Activities`), không nhảy cóc xuống `Domain`, `Persistence` hay `Middleware`.
2. **6 gói hoạt động của `Application` -&gt; 3 gói của `Business Services`**:
    - 6 mũi tên **vàng** vào `Domain`: các Manager thao tác trên các thực thể miền.
    - 6 mũi tên **đen** vào `ExternalSystemInterfaces`: các Manager chỉ gọi giao diện hệ thống con, **không có bất kỳ mũi tên nào nối trực tiếp từ `Application` xuống 6 `<<subsystem>>`** (nguyên lý Dependency Inversion).
    - 6 mũi tên **xanh lá** vào `Persistence`: các Manager truy xuất dữ liệu qua `UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`.
3. **`Application` -&gt; 2 gói `Middleware`** (2 mũi tên đen từ khung `<<layer>> Application`): nối vào `Security Framework` và `ORM & RDBMS Driver` đúng theo ngoại lệ của Hình 5.1.
4. **Phụ thuộc nội bộ bên trong `Domain`** (mũi tên **cam** nét đứt, tạo thành đồ thị không chu trình DAG):
    - `ResearchTopic ..> User` (đề tài gắn GVHD, đăng ký gắn SV).
    - `Interaction ..> User` và `Interaction ..> ResearchTopic` (lịch hẹn gắn SV/GV và đề tài; thông báo gắn tài khoản nhận).
    - `Evaluation ..> User` và `Evaluation ..> ResearchTopic` (phân công hội đồng/chấm điểm gắn thành viên hội đồng và đề tài).
    - `Admin ..> User` (`AuditLog`, `SystemErrorReport` gắn tài khoản tác nhân).
    - `User` không phụ thuộc ngược vào 5 gói còn lại, đóng vai trò gói nền tảng của `Domain`. `Attachment` (`AttachmentMetadata`) đứng độc lập để tránh phụ thuộc vòng.
5. **Tương tác nội bộ trong `Business Services`**:
    - `ExternalSystemInterfaces ..> Domain` (mũi tên đen): chữ ký 6 interface sử dụng các thực thể miền.
    - `Persistence ..> Domain` (mũi tên đen) và `Persistence ..> ORM & RDBMS Driver` (mũi tên đen): lớp `*DB` ánh xạ thực thể miền xuống MySQL qua JPA/Hibernate.
    - **6 `<<subsystem>>` --|&gt; `ExternalSystemInterfaces`** (6 mũi tên **tím/hồng** Interface Realization): toàn bộ 6 hệ thống con hiện thực giao diện của mình.
    - **5 `<<subsystem>>` ..&gt; `Persistence`** (5 mũi tên **đỏ**): `BackgroundJobSchedulerSystem`, `NotificationSystem`, `AuditLogSystem`, `FacultyManagementSystem`, `FileSecurityAndStorageSystem` đều cần lưu bảng dữ liệu/bảng kỹ thuật xuống MySQL. **Riêng `UniversityDBSystem` không có mũi tên đỏ tới `Persistence`** vì nó chỉ đọc API Nhà trường trả về `StudentProfile`, còn bước lưu cập nhật vào `UserDB` do `StudentProfileManager` điều phối trong giao dịch cục bộ.
    - **6 `<<subsystem>>` ..&gt; các gói con của `Domain`**:
        - `UniversityDBSystem`, `NotificationSystem`, `AuditLogSystem` -&gt; `Domain::User` (mũi tên xanh lá).
        - `BackgroundJobSchedulerSystem`, `FacultyManagementSystem` -&gt; `Domain::ResearchTopic` (mũi tên đen).
        - `BackgroundJobSchedulerSystem`, `NotificationSystem` -&gt; `Domain::Interaction` (mũi tên hồng nhạt).
        - `AuditLogSystem` -&gt; `Domain::Admin` (mũi tên vàng).
        - `FileSecurityAndStorageSystem` -&gt; `Domain::Admin` (đọc `SystemConfig`) và `Domain::Attachment` (tạo `AttachmentMetadata`) (mũi tên đen).
6. **6 `<<subsystem>>` -&gt; 4 gói của `Middleware`** (không subsystem nào nối thẳng `ORM & RDBMS Driver` vì mọi thao tác DB đi qua `Persistence`):
    - Mũi tên **vàng** tới `Security Framework`: `FileSecurityAndStorageSystem` (kiểm soát quyền tải tệp mức đối tượng), `AuditLogSystem` (kiểm soát quyền tra cứu nhật ký).
    - Mũi tên **đen** tới `HTTP & Mail Client`: `UniversityDBSystem`, `NotificationSystem`, `FacultyManagementSystem`.
    - Mũi tên **xanh dương đậm** tới `File Storage & Malware Scanner Engine`: `FileSecurityAndStorageSystem`.
    - Mũi tên **xanh ngọc** tới `Scheduler & Async Execution Engine`: `BackgroundJobSchedulerSystem`, `NotificationSystem`, `FacultyManagementSystem`.

### 1.3. Giải thích các bảng ánh xạ trong IDE

#### Bảng 3.1: Ánh xạ 40 lớp phân tích sang phần tử thiết kế

Nhóm áp dụng 4 mẫu ánh xạ chuẩn RUP dựa trên nguyên lý Single Responsibility (SRP), High Cohesion và Low Coupling:

1. **Ánh xạ 1:1 (giữ nguyên khi trách nhiệm đã đơn nhất):**
    - Boundary: `SignInForm`, `TopicSearchForm`, `StudentProfileForm`, `TopicRegistrationForm`.
    - Control: `AuthenticationManager`, `TopicCatalogManager`, `ReportTrackingManager`, `AppointmentCoordinator`, `ScheduleAndCouncilManager`.
    - Entity: 15 thực thể lõi giữ nguyên 1:1 (`Account`, `StudentProfile`, `ResearchPeriod`, `RegistrationShift`, `ResearchTopic`, `TopicRegistration`, `ProgressReport`, `CouncilAssignment`, `EvaluationRecord`, `GradeAppeal`, `Appointment`, `Notification`, `SystemErrorReport`, `AuditLog`, `SystemConfig`).
2. **Ánh xạ 1:N (tách các lớp phân tích ôm đồm nhiều vai trò/luồng nghiệp vụ):**
    - **6 lớp Boundary được tách thành 17 Form/View chuyên biệt** (tổng tầng Presentation = `4 + 17 = 21` lớp):
        - `ReportSubmissionForm` -&gt; `ReportSubmissionForm` (SV nộp) + `ReportTrackingForm` (GVHD theo dõi/chấm quá trình). Tách theo 2 tác nhân và quyền thao tác khác nhau.
        - `AppointmentForm` -&gt; `AppointmentBookingForm` (SV đặt) + `AppointmentManagementForm` (GVHD xác nhận/từ chối và cấu hình lịch rảnh).
        - `TopicManagementForm` -&gt; `TopicProposalForm` (đề xuất đề tài) + `ApplicantApprovalForm` (xét duyệt đơn SV) + `TopicSupervisionForm` (quản lý đề tài hướng dẫn và tài liệu). Tách 3 giai đoạn vòng đời khác nhau của GVHD.
        - `CouncilEvaluationForm` -&gt; `TopicApprovalForm` (HĐ duyệt đề tài) + `DefenseEvaluationForm` (HĐ chấm nghiệm thu) + `GradeAppealSubmissionForm` (SV gửi khiếu nại) + `AppealResolutionForm` (HĐ phúc khảo xử lý). Tách rõ giao diện của SV và HĐ khoa ở 3 giai đoạn khác nhau.
        - `DeanManagementView` -&gt; `PeriodScheduleForm` + `CouncilAssignmentForm` + `PeriodReportStatisticalView`. Tách theo 3 UC độc lập của Trưởng khoa.
        - `AdminManagementView` -&gt; `UserAccountManagementForm` + `RegistrationShiftManagementForm` + `SystemConfigAndErrorForm`. Tách theo 3 mảng quản trị độc lập.
    - **3 lớp Control được tách thành 6 Manager chuyên biệt** (tổng tầng Application = `5 + 6 = 11` lớp):
        - `RegistrationManager` -&gt; `StudentProfileManager` (quản lý hồ sơ SV, gọi `IUniversityDBSystem` và upload CV) + `TopicRegistrationManager` (đăng ký đề tài, khóa bi quan xét duyệt chỉ tiêu 1-5 SV). Tách để hồ sơ học vụ không trộn lẫn với giao dịch tranh chấp chỉ tiêu.
        - `EvaluationAndAppealManager` -&gt; `CouncilEvaluationManager` (duyệt đề tài, chấm nghiệm thu đồng thời 100%) + `GradeAppealManager` (nộp và xử lý khiếu nại hạn 7 ngày làm việc, quét tệp minh chứng). Tách để kiểm soát ranh giới độc lập giữa hội đồng chấm ban đầu và hội đồng phúc khảo.
        - `AdminAndShiftManager` -&gt; `UserAccountManager` (RBAC, khóa/mở tài khoản, thu hồi phiên, tra cứu audit) + `RegistrationShiftManager` (tạo/hủy ca đăng ký, lập lịch mở/đóng ca, kích hoạt đồng bộ Khoa). Tách hoàn toàn quản trị bảo mật với vận hành ca đăng ký.
3. **Ánh xạ N:M tái cấu trúc kế thừa chồng lấp (`R-04`):**
    - Ở Report 2, `Account` có 5 lớp con `{overlapping}` (`StudentAccount`, `LecturerAccount`, `CouncilMemberAccount`, `DeanAccount`, `AdminAccount`). Trong thực tế, một giảng viên có thể đồng thời là GVHD, Thành viên Hội đồng và Trưởng khoa. Ngôn ngữ Java không hỗ trợ đa kế thừa lớp và RDBMS khó ánh xạ kế thừa chồng lấp động.
    - Nhóm tái cấu trúc thành 3 thực thể `Account` - `AccountRole` (`UNIQUE(accountId, roleId)`) - `Role`. Các thuộc tính học vụ riêng của sinh viên (`studentCode`, `className`, `academicYear`) đặt trong `StudentProfile`; các thuộc tính nhân sự mở rộng (`lecturerCode`, `academicTitle`, `specialization`, `generalScheduleNote`, `expertiseArea`, `facultyName`, `termPeriod`, `adminLevel`) gắn theo `accountId` ở hồ sơ mở rộng.
4. **Ánh xạ Boundary hệ thống ngoài -&gt; Subsystem + Interface:**
    - `UniversityDBBoundary` -&gt; `UniversityDBSystem` + `IUniversityDBSystem`.
    - `FacultySystemBoundary` -&gt; `FacultyManagementSystem` + `IFacultyManagementSystem`.

*Lưu ý phạm vi (`R-11`):* Report 2 mới phân tích 19 UC (`2.1` đến `2.19`); 9 UC còn lại trong Use Case Model (như Báo cáo lỗi hệ thống `3.4`, Tạo báo cáo đợt NCKH `3.23`, Phản hồi báo cáo yêu cầu `3.27`) chưa tách lớp Control riêng, nên `SystemConfigAndErrorForm`, `PeriodReportStatisticalView`, `SystemErrorReport` và `SystemConfig` được giữ sẵn để gán Control khi mở rộng phân tích.

#### Bảng 3.2: Các phần tử thiết kế phát sinh từ cơ chế phân tích

| **Phần tử phát sinh** | **Vì sao ở pha phân tích chưa có mà sang thiết kế phải thêm?** | **Gói sở hữu** |
| --- | --- | --- |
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
    - Cần dữ liệu học vụ Trường -&gt; `IUniversityDBSystem` (chỉ `StudentProfileManager`).
    - Cần đẩy chốt ca sang Khoa -&gt; `IFacultyManagementSystem` (`RegistrationShiftManager`, và `ScheduledJobHandler` ở tầng dưới).
    - Cần tải tệp -&gt; `IFileSecurityAndStorageSystem` (4 Manager: `TopicCatalogManager`, `StudentProfileManager`, `ReportTrackingManager`, `GradeAppealManager`).
    - Cần đặt lịch tự động -&gt; `IBackgroundJobSchedulerSystem` (3 Manager: `AppointmentCoordinator`, `ScheduleAndCouncilManager`, `RegistrationShiftManager`).
    - Cần phát thông báo -&gt; `INotificationSystem` (9 Manager, trừ `AuthenticationManager` và `StudentProfileManager`).
    - Cần ghi/xem nhật ký -&gt; `IAuditLogSystem` (10 Manager, trừ `AppointmentCoordinator`).
- **Bảng 4.1 (Đóng gói vào gói sở hữu):** gom 11 Manager vào 6 gói hoạt động theo nhóm tác nhân/luồng nghiệp vụ để dễ chia nhóm lập trình độc lập; gom 20 thực thể thiết kế (15 thực thể gốc sau khi bỏ 5 lớp con của `Account` + 5 thực thể mới gồm `Role`, `AccountRole`, `StudentPeriodMembership`, `NotificationRecipient`, `AttachmentMetadata`, cộng lại đúng 20 lớp) vào 6 gói con `Domain` tương ứng 1-1 với 6 lớp truy cập dữ liệu (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`) trong `Persistence`.
- **Bảng 6.4 (Cơ hội tái sử dụng):** chứng minh thiết kế không phát minh lại bánh xe: tầng `Business Services` chia sẻ 6 subsystem và `Persistence` cho toàn bộ 11 Manager; toàn bộ hệ thống tái sử dụng 5 nhóm thư viện chuẩn tại tầng `Middleware` (Spring Security, Spring Data JPA/Hibernate/HikariCP, Spring TaskScheduler/TaskExecutor, Spring RestClient/JavaMailSender, File I/O &amp; ClamAV client).

#### Vì sao tầng `Application` tách riêng `Student Activities` và `Student & Lecturer Activities`?

| **Tiêu chí** | **`Student Activities`** | **`Student & Lecturer Activities`** |
| --- | --- | --- |
| **Lớp điều khiển** | `StudentProfileManager` (1 lớp) | `TopicRegistrationManager`, `ReportTrackingManager`, `AppointmentCoordinator` (3 lớp) |
| **Bản chất nghiệp vụ** | Tương tác một chiều (cá nhân): chỉ Sinh viên tự tạo/sửa hồ sơ năng lực, tải CV và đồng bộ học vụ (UC 2.3), độc lập với từng đề tài. | Tương tác hai chiều (cộng tác): Sinh viên gửi yêu cầu/nộp bài và Giảng viên hướng dẫn xét duyệt/chấm/phản hồi (đăng ký &amp; xét duyệt SV UC 2.4/2.8, nộp &amp; chấm báo cáo UC 2.5/2.9, đặt &amp; quản lý lịch hẹn UC 2.16/2.18). |
| **Interface sử dụng** | `IUniversityDBSystem`, `IFileSecurityAndStorageSystem`, `IAuditLogSystem` (không dùng `INotificationSystem` và `IBackgroundJobSchedulerSystem`). | `INotificationSystem` (cả 3 lớp đều gửi thông báo hai chiều), `IFileSecurityAndStorageSystem`, `IBackgroundJobSchedulerSystem`, `IAuditLogSystem` (không dùng `IUniversityDBSystem`). |
| **Tương tranh dữ liệu** | Không có tranh chấp ghi giữa nhiều vai trò (chỉ chủ sở hữu sửa hồ sơ của mình). | Có tranh chấp ghi đồng thời giữa hai vai trò (khóa bi quan chỉ tiêu 1-5 SV, `StudentPeriodMembership`, trạng thái báo cáo và lịch hẹn). |

Ba lý do kỹ thuật dẫn đến quyết định tách gói: 1. **Cô lập phụ thuộc vào hệ thống Nhà trường (`IUniversityDBSystem`):** `StudentProfileManager` là lớp duy nhất trong 11 Manager gọi API đọc học vụ từ Nhà trường. Nếu gộp vào `Student & Lecturer Activities`, cả gói 4 Manager sẽ mang phụ thuộc vào `IUniversityDBSystem` dù 3 lớp kia không sử dụng (vi phạm nguyên lý tái sử dụng chung Common Reuse Principle). 2. **Giữ tính gắn kết cao (High Cohesion):** Ba lớp trong `Student & Lecturer Activities` đều theo chung mô hình "Sinh viên khởi tạo -&gt; Giảng viên phản hồi -&gt; phát thông báo qua `INotificationSystem`", còn quản lý hồ sơ cá nhân chỉ xoay quanh thực thể `StudentProfile` (`Domain::User`). 3. **Thuận tiện phân công phát triển:** Thành viên phụ trách hồ sơ sinh viên và tích hợp mock API Nhà trường (`Student Activities`) có thể lập trình và kiểm thử độc lập với phần đăng ký, báo cáo và lịch hẹn (`Student & Lecturer Activities`).

*Lý do không tách gói `Lecturer Activities` riêng:* nghiệp vụ của Giảng viên hướng dẫn gồm hai phần. Phần quản lý vòng đời đề tài (`TopicCatalogManager`) dùng chung ngữ cảnh với chức năng tra cứu danh mục đề tài của mọi người dùng nên đặt trong `User Activities`. Ba nghiệp vụ còn lại (xét duyệt SV, theo dõi/chấm báo cáo, quản lý lịch hẹn) là nửa sau của cùng một quy trình tương tác trực tiếp với Sinh viên, nên gom vào `Student & Lecturer Activities` để tránh xé lẻ một quy trình sang hai gói gây phụ thuộc chéo.



<details>
<summary>Tra nhanh trách nhiệm của từng lớp</summary>

**Hai mươi Form và một View**

- **SignInForm** · Tạo phiên khi người dùng còn chưa xác thực. Khác các màn hình cần phiên có sẵn.
- **TopicSearchForm** · Lọc và đọc danh mục. Người tra cứu có thể chưa đủ tư cách đăng ký.
- **StudentProfileForm** · Phân biệt thông tin tự khai, tệp CV và dữ liệu học vụ có nguồn chính thức.
- **TopicRegistrationForm** · Xác nhận ý định gửi đơn cho một đề tài cụ thể khi điều kiện có thể vừa thay đổi.
- **ReportSubmissionForm** · Sinh viên chọn lần nộp và tệp. Cần phản hồi tiếp nhận và thời điểm nộp.
- **ReportTrackingForm** · Giảng viên so sánh tiến độ, đọc bài và nhận xét. Phạm vi dữ liệu theo đề tài hướng dẫn.
- **AppointmentBookingForm** · Đề nghị khoảng giờ và nội dung trao đổi. Kết quả ban đầu là yêu cầu chờ.
- **AppointmentManagementForm** · Xử lý yêu cầu đã có danh tính. Quyết định phụ thuộc người phản hồi và trạng thái hiện hành.
- **TopicProposalForm** · Soạn nội dung đề xuất, xác định người hướng dẫn và dữ liệu cần xét.
- **ApplicantApprovalForm** · Xét sinh viên cho một đề tài, chịu ràng buộc chỉ tiêu. Đối tượng quyết định là đơn.
- **TopicSupervisionForm** · Theo dõi đề tài thuộc trách nhiệm hướng dẫn, có quy tắc sửa sau duyệt.
- **TopicApprovalForm** · Xét chính đề xuất nghiên cứu. Quyết định này có thể mở đường cho nhiều đơn sinh viên.
- **DefenseEvaluationForm** · Ghi phiếu cá nhân theo phân công và vòng chấm.
- **GradeAppealSubmissionForm** · Sinh viên nêu căn cứ xét lại trong thời hạn cho phép.
- **AppealResolutionForm** · Người có thẩm quyền xử lý đơn đã tiếp nhận, đối chiếu vòng gốc và vòng mới.
- **PeriodScheduleForm** · Điều phối các mốc của cả đợt. Một thay đổi có thể ảnh hưởng nhiều công việc tương lai.
- **CouncilAssignmentForm** · Gắn thành viên với đề tài và loại hội đồng để xác lập phạm vi chấm.
- **PeriodReportStatisticalView** · Tổng hợp số liệu theo đợt để đọc. Tách góc nhìn tổng hợp giúp tránh trao quyền sửa bản ghi chi tiết.
- **UserAccountManagementForm** · Quản lý danh tính, vai trò và khóa tài khoản. Đây là thao tác có ảnh hưởng tới phiên.
- **RegistrationShiftManagementForm** · Quản lý cửa sổ đăng ký cụ thể và thay đổi lịch mở, đóng.
- **SystemConfigAndErrorForm** · Tập trung công việc vận hành. Thay đổi chính sách và xem sự cố vẫn cần quyền và dấu vết tương ứng.

**Mười một lớp điều phối**

- **AuthenticationManager** · Kết hợp xác thực, trạng thái khóa và cấp phiên. Tách khỏi quản trị tài khoản vì đăng nhập có tác nhân và đường thất bại riêng.
- **TopicCatalogManager** · Điều phối danh mục và thông tin đề tài. Thay đổi cách tìm kiếm có thể diễn ra độc lập với quy tắc nhận sinh viên.
- **StudentProfileManager** · Hợp nhất nguồn học vụ với phần tự khai, quản lý cập nhật hồ sơ. Hồ sơ tồn tại qua nhiều lần đăng ký.
- **TopicRegistrationManager** · Hai phía nộp và xét cùng tác động vòng đời đơn. Dùng chung đầu mối để nhất quán về tư cách, chỉ tiêu và thành viên.
- **ReportTrackingManager** · Nộp và nhận xét cùng dựa trên một lịch sử tiến độ. Tách hai màn hình, dùng chung điều phối để thống nhất cách nhận diện bài.
- **AppointmentCoordinator** · Phối hợp hai người, khoảng thời gian, trạng thái và việc nhắc. Tên Coordinator nhấn mạnh phối hợp. Nó vẫn thuộc nhóm Control như Manager.
- **CouncilEvaluationManager** · Điều phối quyết định học thuật và phiếu nghiệm thu theo phân công. Phân quyền trên đề tài khác quyền quản lý hội đồng.
- **GradeAppealManager** · Giữ điều kiện tiếp nhận, thời hạn và phạm vi xét lại theo đơn. Gộp vào chấm thường dễ trộn phiếu hai vòng.
- **ScheduleAndCouncilManager** · Lập kế hoạch đợt và phân công để các mốc, đề tài và hội đồng phù hợp nhau. Cơ chế đánh thức đúng giờ được ủy quyền cho dịch vụ lập lịch.
- **UserAccountManager** · Thay đổi danh tính, quyền và hiệu lực tài khoản theo thẩm quyền quản trị. Hệ quả có thể lan tới nhiều phiên.
- **RegistrationShiftManager** · Mở, đổi, hủy hoặc đóng ca theo lịch đợt. Biên hẹp này giữ quy tắc phiên bản ca tách khỏi quản trị người dùng.

**Hai mươi thực thể miền**

- **Account** · Danh tính và trạng thái truy cập. Một tài khoản có thể có nhiều vai trò.
- **Role** · Định nghĩa vai trò dùng chung, như thành viên hội đồng.
- **AccountRole** · Một lần gán vai trò cho tài khoản. Có thể thu hồi liên kết này trong khi giữ danh tính.
- **StudentProfile** · Học vụ và năng lực của sinh viên. Dữ liệu học vụ khác dữ liệu quyền truy cập.
- **ResearchPeriod** · Đợt nghiên cứu với các giai đoạn từ đề xuất đến công bố.
- **RegistrationShift** · Cửa sổ đăng ký thuộc đợt, có thể đổi hoặc hủy riêng.
- **ResearchTopic** · Đề tài, người hướng dẫn, chỉ tiêu và trạng thái. Đây là tài nguyên dùng chung khi xét nhiều đơn.
- **TopicRegistration** · Đơn của một sinh viên vào một đề tài, gồm trạng thái chờ hoặc quyết định.
- **StudentPeriodMembership** · Tư cách tham gia sau khi được nhận, có ràng buộc theo sinh viên và đợt.
- **ProgressReport** · Bài tiến độ hoặc tổng kết, mốc, thời gian nộp và đánh giá.
- **CouncilAssignment** · Ai được phân công chấm đề tài và vòng nào. Có thể tồn tại khi người đó chưa nộp phiếu.
- **EvaluationRecord** · Phiếu thực tế của thành viên. Dựa vào phân công để xác định có hợp lệ và đã đủ số phiếu chưa.
- **GradeAppeal** · Đơn đề nghị xét lại cùng căn cứ và kết quả xử lý. Điểm gốc và điểm xét lại có phạm vi riêng.
- **Appointment** · Khoảng thời gian và trạng thái hẹn. Có thể còn chờ hoặc đã xác nhận.
- **Notification** · Nội dung chung của thông báo. Nhiều người có thể cùng nhận.
- **NotificationRecipient** · Liên kết người nhận với thông báo, giữ trạng thái đọc và chuyển riêng.
- **AttachmentMetadata** · Mô tả tệp, mã tra nội dung và kết quả kiểm tra. Nội dung nhị phân được giữ ở kho tệp.
- **SystemConfig** · Chính sách có thể cấu hình, ví dụ giới hạn tệp.
- **SystemErrorReport** · Sự cố cần theo dõi và xử lý.
- **AuditLog** · Bằng chứng về hành động và thay đổi. Một thay đổi thành công vẫn có thể cần lưu vết.

**Sáu lớp truy xuất và DBManager**

- **UserDB** · Account, Role, AccountRole, StudentProfile
- **ResearchTopicDB** · ResearchPeriod, RegistrationShift, ResearchTopic, TopicRegistration, ProgressReport, StudentPeriodMembership
- **EvaluationDB** · CouncilAssignment, EvaluationRecord, GradeAppeal
- **InteractionDB** · Appointment, Notification, NotificationRecipient
- **AdminDB** · SystemErrorReport, AuditLog, SystemConfig
- **AttachmentDB** · AttachmentMetadata
- **DBManager** · Hỗ trợ truy cập dữ liệu thông qua các abstraction Persistence

</details>

<a id="dm"></a>

## Phần 2. Tài liệu về xác định các cơ chế thiết kế (DM)

### 2.1. Ánh xạ 3 mức (Bảng 2.2 &amp; Bảng 2.3) và câu hỏi nền tảng

**Vì sao phải ánh xạ qua 3 mức (Analysis -&gt; Design -&gt; Implementation Mechanism)?** Mức phân tích (Analysis Mechanism) trả lời *vấn đề kỹ thuật cần giải quyết là gì* (độc lập công nghệ). Mức thiết kế (Design Mechanism) chọn *mẫu/chiến lược kiến trúc* phù hợp với đặc tính của các client ở Bảng 2.2 (tần suất đọc/ghi, RPO/RTO, độ trễ, quy mô 10.000 SV / 500 CCU / 100 GB tệp mỗi năm). Mức cài đặt (Implementation Mechanism) chốt *công nghệ cụ thể* (Spring Boot, MySQL 8.x InnoDB, Spring Security, JPA/Hibernate, HikariCP, SSE, Spring Mail, ClamAV, Spring Web MVC, Jackson, Fetch API, EventSource). Việc đi qua 3 tầng giúp truy vết ngược lý do chọn từng công nghệ về đúng yêu cầu trong Supplementary Specification.

**Vì sao Bảng 2.2 tách 8 cơ chế phân tích thành 14 nhóm đặc tính client?** Cùng một cơ chế phân tích nhưng các lớp sử dụng có đặc tính rất khác nhau nên không thể áp dụng một giải pháp duy nhất

- *Tính nhất quán* chia 3 nhóm: dữ liệu giao dịch (`EvaluationRecord`, `TopicRegistration`, `AuditLog` cần ACID, RPO = 0 sự cố Loại 1), dữ liệu danh mục (`Account`, `ResearchTopic` đọc nhiều khi tra cứu, cần chỉ mục và lọc đa tiêu chí), và tệp đính kèm (`>= 100 GB/năm` không thể lưu BLOB trong MySQL nên phải tách ra `FileStorage` + `AttachmentMetadata`).
- *Bảo mật* chia 3 nhóm: xác thực/phiên, phân quyền RBAC + mức đối tượng, và bảo mật tệp.
- *Giao dịch &amp; đồng thời* chia 2 nhóm: tranh chấp chỉ tiêu đăng ký (cần khóa bi quan + `UNIQUE`) và chấm điểm đồng thời (cần khóa điều phối lượt chấm + `@Version`).
- *Giao tiếp hệ thống ngoài* chia 2 nhóm: Trường (chỉ đọc đồng bộ) và Khoa (ghi bất đồng bộ có retry).
- *Phân tán (Client-Server Web API)* là nhóm thứ 14 phục vụ 21 Form/View trên trình duyệt và 11 lớp Manager/Coordinator phía máy chủ, tách hợp đồng truyền tải JSON/multipart và kênh SSE khỏi thực thể JPA nội bộ.

**Vì sao có 8 cơ chế nhưng chỉ có 6 subsystem?** Cơ chế giải quyết bài toán kỹ thuật xuyên suốt, còn subsystem đóng gói cụm hành vi ở tầng `Business Services`. Hai khái niệm này không ánh xạ 1-1

- *Lưu trữ bền vững* và *Giao dịch &amp; đồng thời* được giải quyết bằng tầng `Persistence` (6 `*DB` + `DBManager`) và framework Spring/Hibernate/MySQL, không cần subsystem riêng.
- *Phân tán* được hiện thực bằng gói biên `Application::Web API` và hạ tầng `Middleware::Web Transport & JSON` (Fetch API, EventSource, Spring Web MVC, Jackson, `SseEmitter`), không phải một subsystem nghiệp vụ.
- *Bảo mật* được hiện thực kép bởi Spring Security (`SecurityFilterChain`, `AuthenticationProvider`, `SessionTokenStore`) và subsystem `FileSecurityAndStorageSystem`.
- *Giao tiếp hệ thống ngoài* lại sinh ra 2 subsystem độc lập (`UniversityDBSystem` và `FacultyManagementSystem`).

**Vì sao trên các hình mục 2.4 xuất hiện các lớp màu vàng mang stereotype `<<role>>`?** Theo chuẩn IBM RUP (Lecture 8), 21 lớp `<<role>>` trải đều trên 8 cơ chế (`SecureClient`, `WebSecurity`, `SecuredOperation`, `FileClient`, `PersistencyClient`, `DBClass`, `PersistentClass`, `RecoveryOperator`, `TransactionClient`, `NotificationClient`, `NotificationDelivery`, `JobClient`, `ScheduledJobHandler`, `UniversityClient`, `FacultyClient`, `AuditClient`, `WebClient`, `WebApiEndpoint`, `RequestDTO`, `ResponseDTO`, `ApplicationManager`) không phải là tên class Java cụ thể, mà là *vai trò trừu tượng* trong mẫu cộng tác tái sử dụng. Bảng `Pattern Binding` (cuối Mục `2.4` trong DM) ánh xạ (`<<bind>>`) từng vai trò này vào các lớp thật của dự án NCKH khi sang pha Thiết kế ca sử dụng (ví dụ: `PersistencyClient` -&gt; `StudentProfileManager`, `DBClass` -&gt; `UserDB`, `PersistentClass` -&gt; `StudentProfile`, `WebApiEndpoint` -&gt; các Controller thuộc `Application::Web API`).

### 2.2. Giải thích chi tiết 8 cơ chế và toàn bộ 28 hình (Mục 2.4.1 đến 2.4.8)

Bộ hình gốc đang dùng có 28 sơ đồ ở mục 2.4. Cụm tích hợp Trường và Khoa gồm hai hình tĩnh và hai hình động, từ 2.4.6a đến 2.4.6d.

#### Cơ chế 1: Bảo mật (`2.4.1` - 5 hình: `2.4.1a` đến `2.4.1e`)

**Lý do chọn công nghệ:** Spring Security cung cấp bộ lọc bảo mật tập trung (`SecurityFilterChain`) và phân quyền khai báo (`@PreAuthorize`); `BCrypt` băm mật khẩu một chiều có salt chống dò bảng cầu vồng; **opaque session token** lưu trên bảng phiên trong MySQL (có `lastAccessedAt` để hiện thực sliding idle timeout 30 phút) cho phép thu hồi phiên tức thời phía máy chủ khi Admin khóa tài khoản hoặc đổi vai trò (`revokeByAccountId`) và không mất phiên khi khởi động lại JVM; cookie đặt `Secure`, `HttpOnly`, `SameSite` ngăn JS đọc trộm token; ClamAV (`clamd`) quét mã độc trên stream tệp trước khi lưu.

<a id="dm-1"></a>

##### Hình 2.4.1a (Khung nhìn tĩnh Bảo mật)

[![Hình 2.4.1a · Khung nhìn tĩnh cơ chế bảo mật](hinh-kien-truc/dm-1.png)](hinh-kien-truc/dm-1.png)

- *Quan hệ và lực lượng:*
    - `Account` **`1` — `has` — `0..*`** `AccountRole` **`0..*` — `assigns` — `1`** `Role` (kèm ràng buộc `UNIQUE(accountId, roleId)`): một tài khoản có thể giữ nhiều vai trò cùng lúc (0 khi mới khởi tạo chưa gán hoặc nhiều vai trò với giảng viên kiêm nhiệm); một vai trò được gán cho nhiều tài khoản; bảng trung gian `AccountRole` loại bỏ quan hệ nhiều-nhiều trực tiếp.
    - Các liên kết còn lại là **Dependency** nét đứt thể hiện luồng ủy quyền thời điểm chạy: `SignInForm ..> AuthenticationManager` (`HTTPS`), `AuthenticationManager ..> AuthenticationProvider` (`uses`), `AuthenticationProvider ..> UserDB` (`loads Account & roles via UserDetailsService`, đối chiếu `BCryptPasswordEncoder`), `AuthenticationManager ..> UserDB` (`updates lock state`), `AuthenticationManager ..> SessionTokenStore` (`creates / revokes`), `UserAccountManager ..> UserDB` (`updates`) và `..> SessionTokenStore` (`revokeByAccountId (after commit)`), `SecureClient ..> WebSecurity` (`HTTPS`), `WebSecurity ..> SessionTokenStore` (`validate`) và `..> SecuredOperation` (`invokes`), cả 3 thành phần `AuthenticationManager`, `WebSecurity`, `SecuredOperation` đều `..> IAuditLogSystem` (`logs`).
- *Chi tiết kỹ thuật quan trọng:* `Account` gồm 7 thuộc tính, trong đó có `-failedWindowStart : DateTime` để tính cửa sổ trượt 5 phút; các lần thử bằng username không tồn tại hoặc theo IP lưu bộ đếm riêng ngoài thực thể `Account`. Khi `SessionTokenStore.revokeByAccountId` chạy sau commit, nó đồng thời thông báo `SSE Publisher` đóng ngay mọi `SseEmitter` của tài khoản đó. Gói tin giữ kết nối (heartbeat) của SSE không làm mới `lastAccessedAt` để không vô hiệu hóa mốc hết hạn 30 phút không hoạt động.

<a id="dm-2"></a>

##### Hình 2.4.1b (Khung nhìn động Xác thực người dùng)

[![Hình 2.4.1b · Khung nhìn động xác thực người dùng](hinh-kien-truc/dm-2.jpg)](hinh-kien-truc/dm-2.jpg)

- Luồng tuần tự 3 tầng `alt`:
    1. `SignInForm` gửi `login(username, password)` qua HTTPS tới `AuthenticationManager`. `AuthenticationManager` tự kiểm tra `checkTemporaryLock(username, ip)`.
    2. Nhánh 1 (`Account or IP temporarily locked`): ghi `recordImmutableLog(lockedEvent) [REQUIRES_NEW]` qua `IAuditLogSystem` và trả thông báo lỗi xác thực chung.
    3. Nhánh 2 (`Not locked`): ủy quyền `AuthenticationProvider.authenticate()` -&gt; `UserDB.findByUsername(username)` -&gt; đối chiếu `BCrypt`.
        - Nếu thất bại (`Authentication unsuccessful`), tách 2 nhánh con: (a) tài khoản tồn tại nhưng sai mật khẩu -&gt; gọi `UserDB.saveLoginAttemptState(account)` trong giao dịch độc lập `REQUIRES_NEW` (đạt 5 lần trong 5 phút thì khóa 30 phút theo `R-02`, không mất trạng thái khóa nếu request ném ngoại lệ) + ghi `AuditEvent [REQUIRES_NEW]`; (b) tài khoản không tồn tại -&gt; chỉ tăng bộ đếm theo IP/username (`incrementIpUsernameWindowCounter`), **không** gọi `saveLoginAttemptState`, ghi `AuditEvent` với `actorType = UNAUTHENTICATED [REQUIRES_NEW]`. Cả hai nhánh đều trả cùng thông báo lỗi chung để chống lộ danh sách tài khoản (user enumeration).
        - Nếu thành công (`Authentication successful`): kiểm tra `validateAccessEligibility()` (chặn nếu tài khoản đang bị Admin khóa/vô hiệu hóa); nếu hợp lệ thì reset bộ đếm lỗi trên `UserDB`, gọi `SessionTokenStore.createToken(accountId, roles)` cấp opaque token qua cookie `Secure/HttpOnly/SameSite` và ghi `AuditEvent` thành công.

<a id="dm-3"></a>

##### Hình 2.4.1c (Khung nhìn động Truy cập dữ liệu an toàn)

[![Hình 2.4.1c · Khung nhìn động truy cập dữ liệu an toàn](hinh-kien-truc/dm-3.jpg)](hinh-kien-truc/dm-3.jpg)

- `SecureClient` -&gt; `WebSecurity.processRequest(request)` -&gt; `SessionTokenStore.validate(token)`.
- Nếu phiên không hợp lệ/hết hạn: ghi `AuditEvent [REQUIRES_NEW]` và chuẩn bị `401 Unauthorized`.
- Nếu phiên hợp lệ: `establishSecurityContext(context)` -&gt; `SecuredOperation.execute(resourceId)` -&gt; `authorize(context, resourceId)` (kết hợp `@PreAuthorize` theo vai trò và kiểm tra quyền mức đối tượng, ví dụ GVHD chỉ sửa đề tài của mình). Nếu bị từ chối: ghi `AuditEvent [REQUIRES_NEW]` và trả `403 Forbidden`. Nếu hợp lệ: chạy `performBusinessOperation()` trả `200 OK`.
- Cuối cùng luôn gọi `clearSecurityContext()` trong khối `finally` để luồng `HttpRequestThread` khi trả về pool không mang sót thông tin người dùng cũ sang request kế tiếp.

<a id="dm-4"></a>

##### Hình 2.4.1d (Khung nhìn tĩnh Bảo mật và lưu trữ tệp đính kèm)

[![Hình 2.4.1d · Khung nhìn tĩnh bảo mật và lưu trữ tệp đính kèm](hinh-kien-truc/dm-4.png)](hinh-kien-truc/dm-4.png)

- *Quan hệ:* `FileClient <<role>> ..> IFileSecurityAndStorageSystem` (`uses`, chữ ký `uploadSecureAttachment(file, attachmentType)` và `retrieveAttachment(fileId)`), `FileSecurityAndStorageSystem ..|> IFileSecurityAndStorageSystem` (Realization), `FileSecurityAndStorageSystem` nối Dependency tới 6 đích: `AttachmentDB` (`persists metadata`, quản lý `AttachmentMetadata`), `SystemConfig` (`reads limits`), `ClamAV <<external service>>` (`sync scan (clamd)`), `FileStorage <<storage>>` (`File I/O (storageKey)`), `IAuditLogSystem` (`logs upload / threat`), `INotificationSystem` (`malware alert to Admin`). Không có lực lượng trên hình vì mọi quan hệ đều là lời gọi phụ thuộc dịch vụ.

<a id="dm-5"></a>

##### Hình 2.4.1e (Khung nhìn động Bảo mật tệp đính kèm - chuẩn UML 2.5)

[![Hình 2.4.1e · Khung nhìn động bảo mật và lưu trữ tệp đính kèm](hinh-kien-truc/dm-5.jpg)](hinh-kien-truc/dm-5.jpg)

- Sử dụng 1 mảnh ghép `alt` lớn cho 2 nhánh thay thế:
    1. **Upload Secure Attachment (đồng bộ trong `HttpRequestThread`):** nhận `uploadSecureAttachment(file, attachmentType)`, đọc giới hạn từ `SystemConfig.getValue(maxSizeKey)` (5 MB CV, 50 MB loại khác) -&gt; `verifyFileExtensionAndSize` (chặn `.exe, .bat, .sh, .vbs, .cmd, .msi`). Nếu sai -&gt; ném `ValidationException`. Nếu đúng -&gt; gọi đồng bộ `ClamAV.scanStream(stream)`. Nếu `INFECTED` hoặc `ERROR` (fail closed, không phát hành tệp chưa quét được): ghi `AuditEvent [REQUIRES_NEW]` và tùy chọn (`opt`) cảnh báo Admin qua `INotificationSystem`, ném `SecurityException`. Nếu `CLEAN`: ghi `FileStorage.write(storageKey, data)` -&gt; `AttachmentDB.saveMetadata(meta)` và `IAuditLogSystem.recordImmutableLog(uploadEvent)` trong cùng business TX. (Nếu DB rollback sau khi đã ghi tệp, tệp mồ côi sẽ được tác vụ nền dọn dẹp.)
    2. **Retrieve Secure Attachment (không lộ URL công khai):** gọi `2.1 AttachmentDB.findById(fileId)` trước để nạp `AttachmentMetadata` (xác định chủ sở hữu và đề tài gắn kèm), rồi gọi `2.2 verifyObjectLevelAuthorization(fileId)` trên siêu dữ liệu vừa nạp. Tách nhánh `alt`: nếu không có quyền (`Unauthorized`) -&gt; ghi `AuditEvent [REQUIRES_NEW]` và ném `AccessDeniedException (403 Forbidden)`; nếu có quyền (`Authorized`) -&gt; kiểm tra tệp vật lý, nếu còn thì `FileStorage.read(storageKey)` trả `FileData`, còn nếu thiếu tệp sau khôi phục sự cố (NFR 2.1) thì gọi `AttachmentDB.markUnavailable(fileId)` và ném `FileUnavailableException`.

#### Cơ chế 2: Lưu trữ bền vững (`2.4.2` - 7 hình: `2.4.2a` đến `2.4.2g`)

**Lý do chọn công nghệ:** Dữ liệu NCKH mang cấu trúc quan hệ chặt chẽ (khóa ngoại, `UNIQUE`, giao dịch ACID, truy vấn lọc đa tiêu chí), nên MySQL 8.x InnoDB kết hợp Spring Data JPA / Hibernate ORM / MySQL Connector/J và connection pool HikariCP đáp ứng trực tiếp cả tính nhất quán và hiệu năng (500 CCU). Tệp lớn (`>= 100 GB/năm`) tách ra `FileStorage` độc lập, chỉ giữ `AttachmentMetadata` trong MySQL để không làm phình kích thước CSDL và làm chậm backup. 6 lớp `*DB` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`) phân vùng truy cập logic theo 6 gói con của `Domain`, cùng kết nối tới một dịch vụ MySQL InnoDB.

<a id="dm-6"></a>

##### Hình 2.4.2a (Khung nhìn tĩnh Lưu trữ bền vững)

[![Hình 2.4.2a · Khung nhìn tĩnh cơ chế lưu trữ bền vững](hinh-kien-truc/dm-6.png)](hinh-kien-truc/dm-6.png)

- *Quan hệ đặc biệt cần biết khi bảo vệ:*
    - `AttachmentDB ..|> <<bind>> DBClass`: quan hệ Realization gắn stereotype `<<bind>>`, cho thấy lớp `Persistence` cụ thể (`AttachmentDB`, tương tự cho 5 `*DB` còn lại) gắn kết vào vai trò trừu tượng `DBClass <<role>>`, riêng `AttachmentDB` có thêm Dependency `storageKey reference` tới `FileStorage <<storage>>`.
    - Chuỗi gọi tầng ORM: `PersistencyClient ..> TransactionInterceptor` (`@Transactional`) và `..> DBClass` (`uses`); `TransactionInterceptor ..> PlatformTransactionManager` (`manages TX`) và `..> DBClass` (`invokes`); `DBManager ..> DBClass` (`supports`); `DBClass ..> PersistentClass` (`manages`) và `..> JpaRepository` (`delegates`); `JpaRepository ..> EntityManager` (`uses`) và `..> EntityManagerFactory` (`binds`); `PlatformTransactionManager ..> EntityManager` (`flushes & commits`) và `..> DataSource` (`BEGIN / COMMIT / ROLLBACK`); `EntityManager ..> DataSource` (`Hibernate / JDBC (HikariCP)`); `DataSource ..> MySQL` (`connections`).
    - Cụm khởi tạo: `SpringBoot` khởi tạo `DataSource`, `EntityManagerFactory` và gắn proxy cho `JpaRepository`.
    - Cụm sao lưu và phục hồi: `BackupProcess <<worker>>` đọc `MySQL` (`snapshot / binlogs`) và `FileStorage` (`copies files`) rồi ghi vào `BackupStorage`; `RecoveryOperator <<role>>` lấy bản sao từ `BackupStorage` để phục hồi `MySQL` và `FileStorage`.

<a id="dm-7"></a>

##### Hình 2.4.2b (Khung nhìn động Đọc dữ liệu)

[![Hình 2.4.2b · Khung nhìn động đọc dữ liệu](hinh-kien-truc/dm-7.png)](hinh-kien-truc/dm-7.png)

`PersistencyClient -> DBClass.read(id) -> JpaRepository.findById(id) -> EntityManager.find(type, id) -> DataSource.getConnection() -> SELECT` trên MySQL. Nếu thực thể đã có sẵn trong Persistence Context (Level-1 cache) của giao dịch hiện hành, Hibernate trả về ngay bản sao đang quản lý mà không phát sinh thêm câu `SELECT`.

<a id="dm-8"></a>

##### Hình 2.4.2c (Khung nhìn động Tạo dữ liệu)

[![Hình 2.4.2c · Khung nhìn động tạo dữ liệu](hinh-kien-truc/dm-8.png)](hinh-kien-truc/dm-8.png)

`TransactionInterceptor` mở giao dịch (`BEGIN`) qua `PlatformTransactionManager` -&gt; `DBClass.create(entity) -> JpaRepository.save() -> EntityManager.persist()` (đưa vào Persistence Context). Khi chuẩn bị commit, `PlatformTransactionManager` gọi `EntityManager.flush()` để Hibernate phát lệnh `INSERT`, sau đó mới gọi `COMMIT`. Lỗi ở nghiệp vụ hoặc lỗi ràng buộc khi `flush` đều kích hoạt `ROLLBACK`.

<a id="dm-9"></a>

##### Hình 2.4.2d (Khung nhìn động Cập nhật dữ liệu)

[![Hình 2.4.2d · Khung nhìn động cập nhật dữ liệu](hinh-kien-truc/dm-9.png)](hinh-kien-truc/dm-9.png)

Tương tự luồng giao dịch 2.4.2c, nhưng `DBClass.update(entity)` nạp thực thể đang quản lý qua `findById`, áp dụng thay đổi, rồi tại `EntityManager.flush()` Hibernate thực hiện **dirty checking** để tự phát sinh `UPDATE` (kèm kiểm tra `@Version` nếu có). Nếu xung đột phiên bản hoặc lỗi ràng buộc -&gt; `ROLLBACK`. (*Cần nhớ khi bảo vệ:* `flush` chỉ đẩy SQL xuống MySQL trong phạm vi giao dịch và vẫn rollback được; chỉ sau `COMMIT` dữ liệu mới bền vững.)

<a id="dm-10"></a>

##### Hình 2.4.2e (Khung nhìn động Xóa dữ liệu)

[![Hình 2.4.2e · Khung nhìn động xóa dữ liệu](hinh-kien-truc/dm-10.png)](hinh-kien-truc/dm-10.png)

Dùng nhánh `alt` tách rõ 2 chính sách: dữ liệu không thuộc diện bảo toàn lịch sử mới cho phép xóa vật lý (`JpaRepository.delete() -> EntityManager.remove() -> flush DELETE -> COMMIT`); dữ liệu nghiên cứu, điểm số lịch sử và `AuditLog` bị từ chối xóa vật lý hoặc chỉ chuyển trạng thái mềm.

<a id="dm-11"></a>

##### Hình 2.4.2f (Khung nhìn động Khởi tạo hạ tầng lưu trữ)

[![Hình 2.4.2f · Khung nhìn động khởi tạo hạ tầng lưu trữ](hinh-kien-truc/dm-11.png)](hinh-kien-truc/dm-11.png)

`SpringBoot` lần lượt: (1) `DataSource.initializeConnectionPool(config)` (HikariCP), (2) `EntityManagerFactory.initializeJpaAndHibernate(dataSource)` (kèm `getConnection()` kiểm tra pool), (3) `JpaRepository.bindRepositoryProxies(emf)` -&gt; `createEntityManager()`. Nhờ đó lớp nghiệp vụ không tự mở/đóng kết nối JDBC và không dùng chung một `EntityManager` vật lý giữa nhiều luồng.

<a id="dm-12"></a>

##### Hình 2.4.2g (Khung nhìn động Sao lưu và phục hồi - chuẩn UML 2.5)

[![Hình 2.4.2g · Khung nhìn động sao lưu và phục hồi](hinh-kien-truc/dm-12.png)](hinh-kien-truc/dm-12.png)

- Mảnh `loop [Scheduled Backup (Independent Schedule)]`: `BackupProcess` thực hiện 3 lịch độc lập tới `BackupStorage` (miền sự cố riêng): `mysqldump --single-transaction` full backup lúc 02:00 hằng ngày, lưu trữ binary log `<= 15 phút`, sao lưu tệp đính kèm `<= 24 giờ`. Cấu hình độ bền InnoDB khuyến nghị: `innodb_flush_log_at_trx_commit = 1` và `sync_binlog = 1`.
- Mảnh `opt [Disaster & Crash Recovery]` với `alt` 2 loại sự cố:
    - Sự cố Loại 1 (lỗi app/tiến trình, lưu trữ nguyên vẹn): **RPO = 0**, kiểm tra InnoDB crash recovery rồi `restartAppAndTriggerFallbackRecovery()`.
    - Sự cố Loại 2 (mất lưu trữ chính): **CSDL RPO &lt;= 15 phút**, **Tệp RPO &lt;= 24 giờ**, **RTO &lt;= 2 giờ**; khôi phục full backup + phát lại binary log + khôi phục `FileStorage`, sau đó bắt buộc chạy `reconcileBusinessIntegrityAndAttachmentChecksums()` để đối soát chỉ tiêu, điểm số và đánh dấu `unavailable` các tệp bị thiếu/sai checksum.

#### Cơ chế 3: Quản lý giao dịch và đồng thời (`2.4.3` - 4 hình: `2.4.3a` đến `2.4.3d`)

**Vì sao có cơ chế Lưu trữ bền vững rồi vẫn cần Giao dịch và đồng thời?** Persistence chỉ đảm bảo lưu và đọc từng bản ghi. Khi nhiều người dùng cùng thao tác trên dữ liệu tranh chấp (hai GVHD cùng duyệt sinh viên vào chỗ cuối 4/5, hoặc hai GVHD của hai đề tài khác nhau cùng duyệt 1 sinh viên, hoặc hai thành viên hội đồng cùng nộp điểm cuối), một giao dịch dù có `@Transactional` vẫn có thể vi phạm chỉ tiêu nếu hai luồng cùng đọc trạng thái snapshot cũ (`REPEATABLE READ` mặc định của InnoDB) rồi cùng ghi đè.

<a id="dm-13"></a>

##### Hình 2.4.3a (Khung nhìn tĩnh Giao dịch và đồng thời)

[![Hình 2.4.3a · Khung nhìn tĩnh giao dịch và đồng thời](hinh-kien-truc/dm-13.png)](hinh-kien-truc/dm-13.png)

- `TransactionClient <<role>>` gọi `TransactionInterceptor` (`@Transactional`) và dùng `ResearchTopicDB`, `EvaluationDB`.
- Cả `ResearchTopicDB` và `EvaluationDB` đều có quan hệ Realization `..|> <<bind>>` với `DBClass <<role>>`.
- `ResearchTopicDB` thực hiện `SELECT ... FOR UPDATE` trên `ResearchTopic` (`lockStudentAndTopic`) và áp đặt `UNIQUE(studentId, periodId)` trên `StudentPeriodMembership`.
- `EvaluationDB` thực hiện khóa lượt chấm (`lockEvaluationRound`) và kiểm tra khóa lạc quan `@Version` + `UNIQUE(round, topicId, evaluatorId)` trên `EvaluationRecord`.
- `TransactionInterceptor` ủy quyền `PlatformTransactionManager` điều phối `BEGIN`/`COMMIT`/`ROLLBACK` trên `MySQL`.

<a id="dm-14"></a>

##### Hình 2.4.3b (Khung nhìn động Kích hoạt giao dịch)

[![Hình 2.4.3b · Khung nhìn động kích hoạt giao dịch](hinh-kien-truc/dm-14.png)](hinh-kien-truc/dm-14.png)

- `TransactionClient -> TransactionInterceptor.intercept() -> PlatformTransactionManager.getTransaction() -> BEGIN -> DBClass.executeProtectedWork()`.
- Nhánh `alt`: thành công -&gt; `COMMIT`; lỗi nghiệp vụ / vi phạm ràng buộc / deadlock -&gt; `ROLLBACK`.
- Mảnh `opt [Retryable error (e.g., InnoDB deadlock)]`: `TransactionClient` gọi `retryInNewTransaction(boundedAttempts)` trong một giao dịch mới hoàn toàn có giới hạn số lần thử.

<a id="dm-15"></a>

##### Hình 2.4.3c (Khung nhìn động Xét duyệt hai sinh viên cho vị trí cuối - UC 2.8)

[![Hình 2.4.3c · Khung nhìn động xét duyệt hai sinh viên cho vị trí cuối](hinh-kien-truc/dm-15.png)](hinh-kien-truc/dm-15.png)

- Minh họa giải pháp cho mâu thuẫn `R-07`:
- Giao dịch A và B cùng gọi `ResearchTopicDB.lockStudentAndTopic(student, topicId)`. Hệ thống áp đặt **thứ tự lấy khóa cố định: `Account (SV)` trước -&gt; `ResearchTopic` sau** (`SELECT ... FOR UPDATE`). Việc khóa theo thứ tự cố định giảm thiểu nguy cơ deadlock, đồng thời đọc hiện hành (current read) bỏ qua snapshot cũ của `REPEATABLE READ`.
- TX A giành khóa `ResearchTopic` trước, thấy `remainingQuota = 1`, thực hiện trong cùng 1 TX: `INSERT StudentPeriodMembership` (ràng buộc `UNIQUE(studentId, periodId)` chặn SV trúng 2 đề tài), chuyển `ResearchTopic` sang `FULL_QUOTA`, từ chối mọi đơn chờ còn lại của đề tài, hủy mọi đơn chờ khác của SV A trong cùng đợt, ghi `AuditLog` và `OutboxEvent`, rồi `COMMIT` và nhả khóa.
- TX B chờ khóa đến khi A commit xong, nhận khóa và đọc lại trạng thái mới thấy `status = FULL_QUOTA`, `remainingQuota = 0` -&gt; ném `QuotaExceededException` và `ROLLBACK` hoàn toàn.
- Mọi thao tác chia sẻ cùng ràng buộc (xét duyệt SV, hủy phân công, đóng ca, đổi chỉ tiêu) đều tuân thủ giao thức khóa tương thích này.

<a id="dm-16"></a>

##### Hình 2.4.3d (Khung nhìn động Nhập điểm nghiệm thu đồng thời - UC 2.11)

[![Hình 2.4.3d · Nhập điểm nghiệm thu đồng thời](hinh-kien-truc/dm-16.png)](hinh-kien-truc/dm-16.png)

- Hai thành viên hội đồng cuối cùng cùng nộp điểm. Cả TX A và TX B gọi `EvaluationDB.lockEvaluationRound(topicId)` để lấy khóa bi quan trên bản ghi điều phối lượt chấm.
- TX A nhận khóa trước, lưu `EvaluationRecord(A)` (kiểm tra `UNIQUE(round, topicId, evaluatorId)` và `@Version` nếu sửa điểm chưa chốt) + ghi `AuditLog`, đếm số thành viên đã chấm thấy `< 100%` nên chưa tổng hợp điểm, `COMMIT` và nhả khóa.
- TX B nhận khóa sau, đọc trạng thái mới nhất (đã gồm điểm của A), lưu `EvaluationRecord(B)` + `AuditLog`, đếm lại thấy đủ `100%` thành viên phân công -&gt; tính điểm trung bình lưu vào `ResearchTopic.finalDefenseScore` (`R-08`), chuyển trạng thái đề tài sang `EVALUATED` (và tùy chọn tạo `OutboxEvent` nội bộ báo Trưởng khoa), rồi `COMMIT`.
- Điểm vẫn được ẩn với sinh viên trước mốc `resultPublishDate`. Khi phúc khảo, hệ thống tạo `EvaluationRecord` mới để bảo toàn lịch sử điểm gốc.

#### Cơ chế 4: Giao tiếp (`2.4.4` - 2 hình: `2.4.4a` và `2.4.4b`)

**Lý do chọn Transactional Outbox + SSE + Spring Mail**

- Nếu gửi Email/SSE *trước* khi commit DB, người dùng có thể nhận thông báo "Đã trúng tuyển" dù giao dịch DB sau đó bị rollback. Nếu commit DB xong rồi mới gửi trực tiếp mà JVM gặp sự cố ở giữa, thông báo sẽ bị mất vĩnh viễn. Mẫu **Transactional Outbox** ghi `Notification`, `NotificationRecipient` và `OutboxEvent` trong cùng giao dịch nghiệp vụ; `NotificationWorker` chỉ đọc các `OutboxEvent` đã commit.
- Chọn **SSE** thay vì WebSocket vì thông báo là luồng một chiều từ máy chủ xuống trình duyệt, chạy thẳng trên HTTPS tiêu chuẩn qua Spring MVC. Chọn bảng `OutboxEvent` trên MySQL thay vì dựng thêm cụm Kafka/RabbitMQ vì quy mô hệ thống đơn tiến trình Spring Boot không cần gánh thêm hạ tầng message broker.

<a id="dm-17"></a>

##### Hình 2.4.4a (Khung nhìn tĩnh Cơ chế Giao tiếp - chuẩn UML 2.5)

[![Hình 2.4.4a · Khung nhìn tĩnh cơ chế giao tiếp](hinh-kien-truc/dm-17.png)](hinh-kien-truc/dm-17.png)

- *Quan hệ và lực lượng:*
    - `Notification` **`1` ◆—— `targets` —— `0..*`** `NotificationRecipient` (Composition, kèm ghi chú `UNIQUE(notificationId, accountId)`): dùng **Composition** (hình thoi đen đặc ở phía `Notification`) vì mỗi bản ghi `NotificationRecipient` gắn chặt vòng đời vào đúng `1` thông báo cha `Notification`, không có ý nghĩa tồn tại độc lập nếu thông báo cha không tồn tại; lực lượng `0..*` vì 1 thông báo có thể gửi tới nhiều người nhận (hoặc danh sách rỗng khi chưa gán/hủy).
    - Các quan hệ còn lại là Dependency/Realization: `NotificationClient ..> INotificationSystem` (`uses`), `NotificationSystem ..|> INotificationSystem`, `NotificationSystem ..> InteractionDB` (`persists in TX`) và `..> OutboxEvent` (`stages in TX`), `InteractionDB ..> Notification` &amp; `..> NotificationRecipient` (`manages`), `NotificationWorker ..> OutboxEvent` (`claims atomically`), `..> InteractionDB` (`checks revoked / records status`), và `..> NotificationDelivery <<role>>` (`SSE / Spring Mail`).

<a id="dm-18"></a>

##### Hình 2.4.4b (Khung nhìn động Gửi thông báo - chuẩn UML 2.5)

[![Hình 2.4.4b · Khung nhìn động gửi thông báo](hinh-kien-truc/dm-18.png)](hinh-kien-truc/dm-18.png)

- Giai đoạn 1 (`Stage Notification & Outbox in Business TX`): `NotificationClient` gọi `sendUserNotification` (hoặc `broadcastNotification`) -&gt; `InteractionDB.saveNotificationAndRecipients(...)` -&gt; `OutboxEvent.stageOutboxEvent(notificationId, accountId, payload, PENDING)` rồi trả về ngay (chưa gửi mạng trong TX).
- Mảnh `alt`: nếu business TX rollback -&gt; không có `OutboxEvent` nào được commit. Nếu commit -&gt; `NotificationWorker.pollAndDispatchOutbox()` trên `AsyncWorkerThread` nhận việc nguyên tử (`claimCommittedAtomically()`), gọi `InteractionDB.checkRevokedAndRecipientStatus(notificationId, accountId)`.
    - Nếu chưa thu hồi và còn chờ: gọi `NotificationDelivery.deliver(channel, event)`. Thành công -&gt; ghi `recordDeliveryStatus(..., DELIVERED)` và `OutboxEvent.markCompleted(eventId)`. Lỗi tạm thời (như lỗi SMTP) -&gt; lưu `retryCount` và `nextRetryAt` để thử lại có giới hạn.
    - Nếu đã thu hồi (`isRevoked = true`) hoặc đã xử lý -&gt; gọi `markSkippedOrFinalized(eventId)`.
- *Giới hạn cần nêu rõ khi bảo vệ:* Transactional Outbox bảo đảm không mất sự kiện khi commit (at-least-once), không đảm bảo gửi Email đúng một lần tuyệt đối (exactly-once) vì SMTP có thể đã nhận thư nhưng mất phản hồi trước khi worker kịp ghi DB; và `revokeNotification` không thể thu hồi Email đã rời khỏi máy chủ SMTP.

#### Cơ chế 5: Tiến trình chạy ngầm (`2.4.5` - 2 hình: `2.4.5a` và `2.4.5b`)

**Lý do chọn `ScheduledJob` bền vững trên MySQL + `TaskScheduler` + `ScheduledJobHandler`:** NFR 2.3 bắt buộc xử lý bù 100% các mốc đóng/mở cổng, kiểm tra quá hạn và nhắc lịch bị lỡ sau sự cố hạ tầng. Nếu chỉ giữ lịch trong bộ nhớ (in-memory timer), khi JVM khởi động lại toàn bộ lịch sẽ mất. Lưu `ScheduledJob` gồm đúng 8 thuộc tính (`jobId`, `jobType`, `targetId`, `scheduledAt`, `status`, `retryCount`, `nextRetryAt`, `scheduleVersion`) trên MySQL giải quyết đồng thời cả khả năng phục hồi lẫn bài toán đổi/hủy lịch.

<a id="dm-19"></a>

##### Hình 2.4.5a (Khung nhìn tĩnh Tiến trình chạy ngầm)

[![Hình 2.4.5a · Khung nhìn tĩnh tiến trình chạy ngầm](hinh-kien-truc/dm-19.png)](hinh-kien-truc/dm-19.png)

- `JobClient <<role>> ..> IBackgroundJobSchedulerSystem` (`uses`); `SpringBoot <<framework>> ..> IBackgroundJobSchedulerSystem` (`executeFallbackRecovery()`).
- `BackgroundJobSchedulerSystem ..|> IBackgroundJobSchedulerSystem` và `..> ScheduledJob` (`persists via JPA`).
- `TaskScheduler <<framework>>` (`TaskSchedulerThread`) truy vấn `ScheduledJob` (`queries due jobs`) và đẩy sang `ScheduledJobHandler <<role>>` (`dispatches to AsyncWorkerThread`).
- `ScheduledJobHandler` nhận việc nguyên tử trên `ScheduledJob`, và gọi 3 giao diện `INotificationSystem`, `IFacultyManagementSystem`, `IAuditLogSystem` tùy loại công việc. Ghi chú trực tiếp trên sơ đồ: *Shared services in Business Services layer; never calls back up to Application Managers* (giữ chặt nguyên tắc phân tầng một chiều, xử lý `R-12`).

<a id="dm-20"></a>

##### Hình 2.4.5b (Khung nhìn động Thực thi công việc theo lịch - chuẩn UML 2.5)

[![Hình 2.4.5b · Khung nhìn động thực thi công việc theo lịch](hinh-kien-truc/dm-20.png)](hinh-kien-truc/dm-20.png)

- Dùng `scheduleShiftJobs(shift)` làm kịch bản đại diện với 3 phần:
    1. **Job Registration (trong Business TX của `HttpRequestThread`):** `JobClient -> BackgroundJobSchedulerSystem.scheduleShiftJobs(shift) -> ScheduledJob.persist(jobType, targetId, scheduledAt, scheduleVersion)`. Công việc chỉ hiển thị cho scheduler sau khi business TX commit.
    2. **Mảnh `opt [Application Restart (Fallback Recovery)]`:** khi JVM khởi động lại sau khi tiến trình cũ đã dừng hẳn, `SpringBoot` gọi `executeFallbackRecovery()` -&gt; `ScheduledJob.resetInterruptedOrMissedDueJobs()` đặt lại các job `RUNNING` bị ngắt giữa chừng hoặc đến hạn bị lỡ về `PENDING`.
    3. **Mảnh `loop [Periodic Due-Job Poll (TaskSchedulerThread)]`:** `TaskScheduler.pollDueJobs()` gọi `findDueJobs(now)`, với mỗi job đến hạn điều phối sang `ScheduledJobHandler.execute(job)` trên `AsyncWorkerThread`. Worker thực hiện `atomicClaim(PENDING -> RUNNING)` -&gt; đọc lại trạng thái thực thể mục tiêu và đối chiếu `scheduleVersion` trong cùng giao thức khóa/cập nhật có điều kiện (`WHERE id = ? AND schedule_version = ?`) để loại race condition với thao tác hủy/đổi lịch đồng thời.
        - Nếu lịch đã hủy hoặc `scheduleVersion` lỗi thời -&gt; `updateStatus(SKIPPED)`.
        - Nếu hợp lệ -&gt; mở business TX mới, thực thi `applyBusinessStateChange(job)`, gọi có điều kiện (`opt`) `INotificationSystem`, `IFacultyManagementSystem`, bắt buộc ghi `IAuditLogSystem`, rồi commit cùng `updateStatus(DONE)`.
        - Nếu thất bại -&gt; rollback business TX và lưu `saveRetryState(retryCount, nextRetryAt)` trong giao dịch độc lập `REQUIRES_NEW`. Mọi thời hạn nghiệp vụ luôn đối chiếu đồng hồ máy chủ, không bị sai lệch dù scheduler chạy trễ vài giây.

#### Cơ chế 6. Giao tiếp hệ thống ngoài (2.4.6, bốn hình từ 2.4.6a đến 2.4.6d)

##### Hai khung nhìn tĩnh giao tiếp hệ thống ngoài

<a id="dm-21"></a>

###### Hình 2.4.6a · Khung nhìn tĩnh giao tiếp với hệ thống của trường

[![Hình 2.4.6a · Khung nhìn tĩnh giao tiếp với hệ thống của trường](hinh-kien-truc/dm-21.png)](hinh-kien-truc/dm-21.png)

<a id="dm-22"></a>

###### Hình 2.4.6b · Khung nhìn tĩnh giao tiếp với hệ thống của khoa

[![Hình 2.4.6b · Khung nhìn tĩnh giao tiếp với hệ thống của khoa](hinh-kien-truc/dm-22.png)](hinh-kien-truc/dm-22.png)

- Gồm 2 cụm tách biệt hoàn toàn:
    1. *University Read-Only Integration:* `UniversityClient <<role>>` (`StudentProfileManager`) gọi `IUniversityDBSystem` (`uses`) và cập nhật `UserDB` (`updates local DB`). `UniversityDBSystem ..|> IUniversityDBSystem` và gọi `UniversityAPI <<external system>>` qua `Spring RestClient (read-only)`.
    2. *Faculty Asynchronous Sync Integration:* `FacultyClient <<role>>` (`ScheduledJobHandler` hoặc `RegistrationShiftManager`) gọi `IFacultyManagementSystem`. `FacultyManagementSystem ..|> IFacultyManagementSystem` và lưu `FacultySyncTask` (`persists via JPA`). `FacultySyncWorker <<worker>>` nhận tác vụ nguyên tử từ `FacultySyncTask` và gọi `FacultyAPI <<external system>>` qua `Spring RestClient (REST/HTTPS)`.

<a id="dm-23"></a>

##### Hình 2.4.6c - Kịch bản A (Khung nhìn động Truy xuất dữ liệu học vụ sinh viên - chuẩn UML 2.5)

[![Hình 2.4.6c · Khung nhìn động truy xuất dữ liệu sinh viên](hinh-kien-truc/dm-23.png)](hinh-kien-truc/dm-23.png)

- `prof : UniversityClient` (`StudentProfileManager`, UC 2.3) -&gt; `UniversityDBSystem.syncStudentAcademicInfo(studentCode)` -&gt; `UniversityAPI` (`GET /students/{studentCode}/academic`, chỉ đọc, timeout hữu hạn).
- Nhánh `alt`: nếu dữ liệu hợp lệ -&gt; `StudentProfileManager` gọi `UserDB.updateReadOnlyAcademicFields(profile)` trong local TX (chỉ cập nhật GPA/CPA/lớp/khóa, không ghi đè kỹ năng/CV sinh viên tự khai báo); nếu timeout/404/payload sai -&gt; giữ nguyên hồ sơ cục bộ và báo lỗi.

<a id="dm-24"></a>

##### Hình 2.4.6d - Kịch bản B (Khung nhìn động Đồng bộ dữ liệu sang Khoa - chuẩn UML 2.5)

[![Hình 2.4.6d · Khung nhìn động đồng bộ dữ liệu sang khoa](hinh-kien-truc/dm-24.png)](hinh-kien-truc/dm-24.png)

- **Bước 1 (trong TX đóng ca):** `FacultyClient -> FacultyManagementSystem.exportApprovedTopicsAndGroups(shift, topics)` -&gt; chốt `approvedPayload`, sinh `idempotencyKey`, lưu `FacultySyncTask (PENDING)` trong cùng TX đóng ca. Nếu TX đóng ca rollback thì không có tác vụ nào được gửi đi.
- **Bước 2 (sau khi TX đóng ca commit):** `FacultySyncWorker` trên `AsyncWorkerThread` thực hiện ngoài mọi khóa nghiệp vụ: `atomicClaim(PENDING -> RUNNING)` -&gt; gửi `POST /faculty/sync (approvedPayload, idempotencyKey)` có connect/read timeout hữu hạn.
    - `200 OK` -&gt; `COMPLETED`.
    - Lỗi tạm thời (mạng, timeout, `5xx`, `408`, `429` tôn trọng `Retry-After`) -&gt; tăng `retryCount`, tính `nextRetryAt` theo exponential backoff có giới hạn.
    - Lỗi hợp đồng/dữ liệu (`400`, `404`, `422`) hoặc vượt ngưỡng retry -&gt; `FAILED_INTERVENTION_REQUIRED`.
- **Bước 3 (`opt Manual Retry by Admin`):** Quản trị viên gọi `retrySync(taskId)` qua `RegistrationShiftManager` để xếp hàng lại tác vụ với **nguyên `approvedPayload` và `idempotencyKey` ban đầu** (không dựng lại payload mới tránh sai lệch so với thời điểm đóng ca).

#### Cơ chế 7: Ghi nhật ký (`2.4.7` - 2 hình: `2.4.7a` và `2.4.7b`)

**Vì sao log ứng dụng thông thường (SLF4J/Logback ra file) chưa đủ?** Log ứng dụng phục vụ kỹ sư debug lỗi và stack trace. NFR 2.4 đòi hỏi nhật ký kiểm toán (`AuditLog`) có cấu trúc chuẩn 13 trường (ai làm, vai trò gì, đối tượng nào, `oldValue`/`newValue`, kết quả, IP, thời gian), truy vấn lọc được bởi Admin, lưu tối thiểu 24 tháng và bất biến (append-only).

<a id="dm-25"></a>

##### Hình 2.4.7a (Khung nhìn tĩnh Ghi nhật ký)

[![Hình 2.4.7a · Khung nhìn tĩnh cơ chế ghi nhật ký](hinh-kien-truc/dm-25.png)](hinh-kien-truc/dm-25.png)

- `AuditClient <<role>> ..> IAuditLogSystem` (`uses`); `AuditLogSystem ..|> IAuditLogSystem`.
- `IAuditLogSystem` nhận `AuditEvent <<DTO>>`, `AuditLogFilter <<DTO>>` (6 thuộc tính lọc đồng bộ với IDE Hình `2.6.1`: `fromTime`, `toTime`, `actorId`, `action`, `targetType`, `outcome`) và trả về `AuditLog <<entity>>`.
- `AuditLogSystem ..> AdminDB` (`INSERT / SELECT only`) và `..> INotificationSystem` (`security alerts`).
- `AdminDB ..> AuditLog` (`persists (append-only)`), kèm ghi chú ràng buộc DB grants của tài khoản ứng dụng chỉ có `INSERT` và `SELECT` (không cấp `UPDATE`/`DELETE`).

<a id="dm-26"></a>

##### Hình 2.4.7b (Khung nhìn động Ghi nhật ký - chuẩn UML 2.5)

[![Hình 2.4.7b · Khung nhìn động cơ chế ghi nhật ký](hinh-kien-truc/dm-26.png)](hinh-kien-truc/dm-26.png)

- Gồm 1 mảnh ghép `alt` lớn chia đúng 3 kịch bản:
    1. **Kịch bản 1 - Thay đổi nghiệp vụ hợp lệ (`Propagation.REQUIRED`):** `recordImmutableLog(event)` chạy trong cùng giao dịch nghiệp vụ. Nếu ghi nhật ký bắt buộc bị lỗi, toàn bộ giao dịch nghiệp vụ phải rollback để không tồn tại dữ liệu thay đổi mà thiếu dấu vết kiểm toán.
    2. **Kịch bản 2 - Đăng nhập sai / vượt quyền / thao tác từ chối (`Propagation.REQUIRES_NEW`):** mở giao dịch độc lập xuyên qua Spring proxy (hoặc `TransactionTemplate`, tránh self-invocation) để dấu vết vi phạm vẫn commit bền vững kể cả khi yêu cầu chính bị hủy. Với sự kiện an ninh nghiêm trọng (`opt`), gọi `INotificationSystem.broadcastNotification` trong giao dịch độc lập để cảnh báo Admin không bị rollback theo request chính.
    3. **Kịch bản 3 - Admin tra cứu chỉ đọc (`retrieveAuditLogs(filter)`):** `AdminDB.findAuditLogs(filter)` (`SELECT` only) -&gt; gọi nội bộ `-maskScoreForAdmin(logs)` **trên bản sao tách khỏi Persistence Context (detached copy / DTO)** để Hibernate dirty checking không vô tình phát sinh câu lệnh `UPDATE` lên bảng `AuditLog` gốc.

#### Cơ chế 8: Phân tán (`2.4.8` - 2 hình: `2.4.8a` và `2.4.8b`)

**Vì sao bổ sung Mục `2.4.8` trong DM và ranh giới với DA là gì?** Theo mẫu IBM RUP (Lecture 8 `Eg_08` và Lecture 10 `Eg_10`), cơ chế `Distribution` phải được khai báo ở DM tại mức mẫu cộng tác tái sử dụng (`<<role>>`), rồi sang DA mới áp dụng vào kiến trúc gói (`Application::Web API`, `Middleware::Web Transport & JSON`), phân bổ nút triển khai và kịch bản chịu lỗi. Vì hệ thống NCKH chạy trên trình duyệt Web thay vì ứng dụng desktop Java-to-Java như mẫu IBM Payroll, nhóm chọn **Thin Client (HTML5/CSS3/JS same-origin) + Web API (RESTful Request/Response, JSON/multipart) + DTO Boundary + Server-Push Event Stream (SSE)** thay cho Java RMI và `ServiceRegistry`. Các phần phân tán liên quan đến gửi thông báo Outbox/SMTP (`2.4.4`), tác vụ nền (`2.4.5`) và tích hợp API Nhà trường/Khoa (`2.4.6`) giữ nguyên tại các mục trước, tránh trùng lặp đặc tả.

<a id="dm-27"></a>

##### Hình 2.4.8a (Khung nhìn tĩnh Phân tán)

[![Hình 2.4.8a · Khung nhìn tĩnh cơ chế phân tán](hinh-kien-truc/dm-27.png)](hinh-kien-truc/dm-27.png)

- Gồm 10 phần tử chia rõ 2 phía Client Side và Server Side:
    - *6 vai trò trừu tượng (`<<role>>`, hộp vàng):* `WebClient` (đại diện 21 Form/View), `WebSecurity` (kế thừa Mục `2.4.1`), `WebApiEndpoint` (các Controller trong `Application::Web API`), `RequestDTO`, `ResponseDTO`, `ApplicationManager` (11 lớp Manager/Coordinator).
    - *4 thành phần hạ tầng (`<<framework>>`, hộp xanh nhạt):* `FetchAPI`, `EventSource` (trình duyệt), `SpringWebMVC`, `JacksonSerializer` (phía server).
- *Toàn bộ quan hệ phụ thuộc (Dependency):*
    - Phía trình duyệt: `WebClient ..> FetchAPI` (`invokes`), `WebClient ..> EventSource` (`subscribes`), `WebClient ..> RequestDTO` (`builds`), `WebClient ..> ResponseDTO` (`parses`).
    - Qua biên mạng: `FetchAPI ..> WebSecurity` (`HTTPS/TLS 1.3 (JSON / multipart)`), `EventSource ..> WebSecurity` (`HTTPS/TLS 1.3 (SSE)`).
    - Phía máy chủ: `WebSecurity ..> SpringWebMVC` (`forwards authenticated request`), `SpringWebMVC ..> JacksonSerializer` (`JSON bind`), `SpringWebMVC ..> WebApiEndpoint` (`dispatches`), `JacksonSerializer ..> RequestDTO` (`deserializes`) và `..> ResponseDTO` (`serializes`), `WebApiEndpoint ..> RequestDTO` (`accepts`), `..> ResponseDTO` (`returns`) và `..> ApplicationManager` (`delegates`).
- *Điểm thiết kế quan trọng cần nêu khi bảo vệ:*
    - **Không có phụ thuộc vòng giữa `SpringWebMVC` và `WebApiEndpoint`:** phương thức `WebApiEndpoint.openEventStream(context) : SseEmitter` trả về `SseEmitter` cho `SpringWebMVC.registerEmitter(accountId, emitter)` đăng ký, nên mũi tên phụ thuộc giữ một chiều duy nhất (`SpringWebMVC ..> WebApiEndpoint`).
    - **Biên DTO tuyệt đối:** `WebApiEndpoint` chỉ nhận `RequestDTO` và trả `ResponseDTO` qua `-mapToResponseDTO(result)`, không tuần tự hóa trực tiếp thực thể JPA của tầng `Domain` ra JSON (tránh lộ `passwordHash`, điểm chưa công bố và lỗi lazy-loading vòng tròn).

<a id="dm-28"></a>

##### Hình 2.4.8b (Khung nhìn động Phân tán)

[![Hình 2.4.8b · Khung nhìn động cơ chế phân tán](hinh-kien-truc/dm-28.png)](hinh-kien-truc/dm-28.png)

- Sử dụng đủ 8 lifeline đại diện (mọi lifeline dùng cú pháp chuẩn UML có dấu `:` phía trước) chia thành 2 kịch bản qua biên mạng:
    1. **Kịch bản 1 (Synchronous Client-Server Request/Response - HTTPS/JSON):** `:WebClient` gọi `:FetchAPI.fetch(url, jsonBody)` kèm cookie phiên -&gt; `:WebSecurity.processRequest(httpRequest)` kiểm tra phiên và CSRF (từ chối ngay `401` nếu phiên không hợp lệ, kế thừa `2.4.1c`) -&gt; `:SpringWebMVC.routeRequest(httpRequest)` -&gt; `:JacksonSerializer.deserialize(jsonBody, RequestDTO)` -&gt; `:WebApiEndpoint.handleRequest(requestDto)` -&gt; `:ApplicationManager.executeUseCase(input)` (bảo vệ bằng `@PreAuthorize` và `@Transactional`).
        - Nhánh `alt [Business operation succeeds]`: trả `domainResult` -&gt; `:WebApiEndpoint.mapToResponseDTO(domainResult)` -&gt; `:JacksonSerializer.serialize(responseDto)` -&gt; trả `200 OK` JSON.
        - Nhánh `alt [Error (400 / 403 / 409 / 500)]`: ngoại lệ lan ra `:SpringWebMVC.handleError(ex)` để chuẩn hóa phản hồi lỗi JSON mà không lộ stack trace hay cấu trúc nội bộ. (Với thao tác đính kèm tệp, trình duyệt gửi `multipart/form-data` tới `WebApiEndpoint` để chuyển sang `FileData` và gọi `IFileSecurityAndStorageSystem` theo `2.4.1e`.)
    2. **Kịch bản 2 (Real-Time Server Push SSE &amp; Reconnection):** `:WebClient` gọi `:EventSource.connect(streamUrl)` kèm cookie phiên qua `:WebSecurity` và `:SpringWebMVC` -&gt; `:WebApiEndpoint.openEventStream(sessionContext)` trả về `SseEmitter` -&gt; `:SpringWebMVC.registerEmitter(accountId, emitter)` trả `200 OK (text/event-stream)`. Khi có thông báo đã commit, `NotificationWorker` đẩy sự kiện qua `SseEmitter` đang mở (theo `2.4.4b`).
        - Mảnh `opt [Connection dropped while session is still valid]`: `:EventSource.reconnect()` tự nối lại luồng SSE, đồng thời `:WebClient` gọi `:FetchAPI.fetch(missedNotificationsUrl)` truy vấn bù danh sách `NotificationDTO` bền vững từ máy chủ và khử trùng theo ID. Nếu phiên đã hết hạn hoặc bị Admin thu hồi, luồng SSE bị đóng và yêu cầu nối lại nhận mã `401`.

### 2.3. Tổng hợp các Mẫu thiết kế (Design &amp; Architectural Patterns) và Pattern Binding trong 8 cơ chế

Một câu hỏi phản biện rất phổ biến trong buổi bảo vệ là *"Các cơ chế thiết kế trong DM đang áp dụng những mẫu thiết kế nào (GoF, Enterprise/PoEAA, Architectural Patterns) và các vai trò `<<role>>` ánh xạ vào lớp thật ra sao?"*. Cần phân biệt rõ: một **Design Mechanism** theo IBM RUP là mẫu cộng tác kỹ thuật tái sử dụng ở mức kiến trúc, có thể kết hợp nhiều mẫu thiết kế GoF, mẫu doanh nghiệp (PoEAA / Enterprise Integration Patterns) và cơ chế khung ứng dụng Spring thay vì ép gượng 1-1 mỗi cơ chế là đúng 1 GoF pattern.

| **Cơ chế (Mục DM)** | **Mẫu thiết kế &amp; kiến trúc áp dụng** | **Phân loại mẫu** | **Thành phần / Vai trò hiện thực trong thiết kế** | **Bài toán giải quyết &amp; điểm lưu ý khi bảo vệ** |
| --- | --- | --- | --- | --- |
| **1. Bảo mật (`2.4.1`)** | **Intercepting Filter / Chain of Responsibility** | GoF Behavioral / J2EE | `WebSecurity` (`SecurityFilterChain`, `OpaqueSessionAuthFilter`) | Chặn tập trung mọi HTTP request để xác thực cookie phiên, kiểm tra CSRF và dọn `SecurityContext` trong khối `finally`. |
|  | **Protection Proxy** | GoF Structural | `WebSecurity`, `@PreAuthorize` AOP proxy bao quanh `SecuredOperation` | Tách kiểm soát quyền truy cập khỏi thân logic nghiệp vụ của 11 Manager. |
|  | **RBAC + Object-Level Access Control** | Security Pattern | `Account` - `AccountRole` - `Role`, `authorize(context, resourceId)` | Hỗ trợ giảng viên kiêm nhiều vai trò (`R-04`) đồng thời chặn truy cập ngang quyền trên từng đề tài/tệp. |
|  | **Facade / Gatekeeper (Fail-Closed)** | GoF Structural / Security | `IFileSecurityAndStorageSystem` / `FileSecurityAndStorageSystem` | Ẩn 4 bước `private` (kiểm tra định dạng, quét ClamAV đồng bộ, lưu tệp, kiểm tra quyền đối tượng) sau 2 cổng công khai, chặn lách bước quét (`R-03`). |
| **2. Lưu trữ bền vững (`2.4.2`)** | **Repository &amp; Data Mapper** | PoEAA | `DBClass` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`), `JpaRepository`, Hibernate | Tách mô hình đối tượng miền (20 Entity) khỏi câu lệnh SQL/cấu trúc bảng MySQL. |
|  | **Unit of Work &amp; Identity Map** | PoEAA | `EntityManager` (Persistence Context L1 cache), `PlatformTransactionManager` | Theo dõi thực thể đã nạp trong giao dịch, tự phát sinh `UPDATE` qua dirty checking khi `flush` và đồng bộ commit/rollback. |
|  | **Object Pool** | Creational / Resource | `DataSource` (HikariCP) | Tái sử dụng kết nối TCP/JDBC tới MySQL thay vì mở/đóng mới ở mỗi request HTTP. |
|  | **Claim-Check / Metadata Separation** | Enterprise Integration | `AttachmentMetadata` (MySQL) + `storageKey` -&gt; `FileStorage` | Giữ tệp nhị phân lớn (`>= 100 GB/năm`) ngoài MySQL, chỉ lưu siêu dữ liệu và checksum trong CSDL để bảo đảm hiệu năng backup và truy vấn. |
| **3. Giao dịch &amp; đồng thời (`2.4.3`)** | **Proxy / Interceptor (AOP)** | GoF Structural | `TransactionInterceptor` (`@Transactional`) + `PlatformTransactionManager` | Khai báo ranh giới `BEGIN / COMMIT / ROLLBACK` tách khỏi code nghiệp vụ. |
|  | **Pessimistic Row Lock + Canonical Lock Ordering** | PoEAA / Concurrency | `SELECT ... FOR UPDATE` thứ tự cố định `Account (SV) -> ResearchTopic` (`ResearchTopicDB`), `lockEvaluationRound` (`EvaluationDB`) | Tuần tự hóa tranh chấp chỉ tiêu 1-5 SV (`R-07`) và tổng hợp điểm 100% hội đồng (`R-08`), giảm nguy cơ deadlock. |
|  | **Optimistic Offline Lock** | PoEAA | `@Version` trên `EvaluationRecord` | Phát hiện ghi đè đồng thời khi sửa bản ghi chấm điểm chưa chốt mà không cần giữ khóa dài. |
|  | **Database Invariant Guard &amp; Bounded Retry** | Data Integrity / Resilience | `UNIQUE(studentId, periodId)` (`StudentPeriodMembership`), `UNIQUE(round, topicId, evaluatorId)`, `retryInNewTransaction` | Chốt chặn cuối ở tầng CSDL và thử lại có giới hạn trong giao dịch mới nếu gặp deadlock InnoDB. |
| **4. Giao tiếp (`2.4.4`)** | **Transactional Outbox** | Enterprise / Microservices | `OutboxEvent` ghi cùng TX với `Notification` và `NotificationRecipient` | Đảm bảo thông báo chỉ được phát sau khi giao dịch nghiệp vụ commit và không mất sự kiện khi JVM khởi động lại (at-least-once). |
|  | **Producer-Consumer (Polling Publisher)** | Concurrency / EIP | `NotificationSystem` (ghi) -&gt; `NotificationWorker` (đọc &amp; nhận việc nguyên tử) | Tách hoàn toàn thao tác gửi mạng chậm (SMTP/SSE) ra khỏi `HttpRequestThread`. |
|  | **Strategy / Channel Abstraction &amp; Server-Push Observer** | GoF Behavioral | `NotificationDelivery <<role>>` (kênh SSE `SseEmitter` và kênh Email `JavaMailSender`) | Chuẩn hóa việc phát thông báo đa kênh và cho phép đẩy thời gian thực một chiều xuống trình duyệt đang mở. |
| **5. Tiến trình chạy ngầm (`2.4.5`)** | **Persistent Scheduler-Worker** | Concurrency / Batch | `ScheduledJob` (MySQL), `TaskScheduler` (`TaskSchedulerThread`), `ScheduledJobHandler` (`AsyncWorkerThread`) | Bảo toàn lịch đóng/mở cổng, mở/đóng ca và nhắc hẹn qua các lần khởi động lại JVM. |
|  | **Optimistic Version Guard (Idempotent Consumer)** | Concurrency / EIP | `scheduleVersion` (`WHERE id = ? AND schedule_version = ?`) | Ngăn job cũ chạy đè khi Admin/GVHD vừa đổi giờ hoặc hủy ca/lịch hẹn đồng thời. |
|  | **Startup Recovery / Reconciliation** | Resilience | `executeFallbackRecovery()` (`resetInterruptedOrMissedDueJobs`) | Đặt lại job `RUNNING` bị ngắt hoặc `PENDING` bị lỡ khi ứng dụng khởi động lại (NFR 2.3). |
| **6. Giao tiếp hệ thống ngoài (`2.4.6`)** | **Adapter** | GoF Structural | `UniversityDBSystem` chuyển JSON REST chỉ đọc sang `StudentProfile` | Cô lập `StudentProfileManager` khỏi thay đổi URL, cấu trúc JSON và mã lỗi của hệ thống Nhà trường. |
|  | **Subsystem Proxy / Facade** | GoF Structural / RUP | `IUniversityDBSystem`, `IFacultyManagementSystem` | Ẩn toàn bộ chi tiết HTTP client, timeout, snapshot và hàng đợi retry sau giao diện chuẩn. |
|  | **Persistent Retry + Exponential Backoff + Idempotency Key** | Enterprise Resilience | `FacultySyncTask` (`approvedPayload`, `idempotencyKey`, `retryCount`, `nextRetryAt`) + `FacultySyncWorker` | Đẩy dữ liệu sang Khoa ngoài khóa nghiệp vụ, thử lại lỗi tạm thời (`5xx`, `408`, `429`) với đúng payload chốt ban đầu và chống tạo trùng ở phía Khoa. |
| **7. Ghi nhật ký (`2.4.7`)** | **Data Transfer Object (DTO)** | PoEAA | `AuditEvent`, `AuditLogFilter` | Định hình hợp đồng dữ liệu vào/ra tại biên `IAuditLogSystem`, không tạo bảng thừa. |
|  | **Append-Only Immutable Log** | Security / Audit | `AdminDB` (`INSERT`/`SELECT` grants + trigger chặn `UPDATE`/`DELETE`) | Bảo toàn dấu vết kiểm toán 24 tháng trong phạm vi tài khoản ứng dụng (NFR 2.4). |
|  | **Detached Copy / Projection Masking** | ORM / Security | `-maskScoreForAdmin(logs)` trên bản sao tách Persistence Context | Giải quyết xung đột `R-06` (che điểm với Admin) mà không kích hoạt Hibernate dirty checking sinh lệnh `UPDATE`. |
|  | **Split Transaction Policy (`REQUIRED` vs `REQUIRES_NEW`)** | Transaction Pattern | `AuditLogSystem` qua Spring proxy / `TransactionTemplate` | Gắn audit nghiệp vụ vào cùng TX chính, đồng thời bảo tồn audit vi phạm an ninh ngay cả khi request chính rollback. |
| **8. Phân tán (`2.4.8`)** | **Thin Client - Fat Server (Web App Architecture)** | Architectural Style | 21 Form/View (HTML5/CSS3/JS same-origin) gọi backend Spring Boot | Tập trung toàn bộ nghiệp vụ, RBAC và giao dịch ACID ở máy chủ; bỏ cấu hình CORS phức tạp và không cần RMI/`ServiceRegistry`. |
|  | **Front Controller** | PoEAA | `SpringWebMVC` (`DispatcherServlet`) | Một điểm tiếp nhận, định tuyến HTTP request, gọi giải mã JSON và điều phối tới đúng `WebApiEndpoint`. |
|  | **DTO Boundary / Anti-Corruption Layer** | PoEAA / DDD | `WebApiEndpoint`, `RequestDTO`, `ResponseDTO`, `JacksonSerializer` | Ngăn rò rỉ cấu trúc thực thể JPA (`Domain`) ra hợp đồng mạng JSON. |
|  | **Centralized Exception Handler** | Web / Spring Idiom | `SpringWebMVC.handleError(ex)` (`@RestControllerAdvice`) | Ánh xạ thống nhất ngoại lệ miền sang mã HTTP `400/403/409/500` và thân JSON chuẩn hóa. |
|  | **Server-Push + Pull Catch-Up** | Distributed Comm | `EventSource` (`SseEmitter`) kết hợp `FetchAPI` truy vấn bù theo ID | Giữ thông báo thời gian thực dưới 1 giây ở tải chuẩn và không rơi thông báo khi rớt mạng tạm thời. |

**Bảng tóm tắt Pattern Binding (`Bảng 2.1` cuối Mục 2.4 trong DM - 21 vai trò `<<role>>`):** Khi giảng viên chỉ vào bất kỳ hộp màu vàng `<<role>>` nào trong 28 sơ đồ Mục `2.4` và hỏi *"Vai trò này ứng với lớp nào trong dự án?"*, đối chiếu nhanh theo 10 dòng ánh xạ chuẩn sau

1. `SecureClient`, `WebSecurity`, `SecuredOperation` (Bảo mật) -&gt; 21 Form/View; `SecurityFilterChain`; 11 Manager/Coordinator có `@PreAuthorize` và kiểm tra quyền đối tượng.
2. `FileClient` (Bảo mật tệp) -&gt; `StudentProfileManager`, `ReportTrackingManager`, `TopicCatalogManager`, `GradeAppealManager`.
3. `PersistencyClient`, `DBClass`, `PersistentClass` (Lưu trữ bền vững) -&gt; 11 Manager và worker; 6 lớp `*DB`; 20 Entity + 3 bảng kỹ thuật (`OutboxEvent`, `ScheduledJob`, `FacultySyncTask`).
4. `RecoveryOperator` (Sao lưu &amp; phục hồi) -&gt; Quy trình vận hành khôi phục và tác vụ đối soát toàn vẹn sau restore.
5. `TransactionClient` (Giao dịch &amp; đồng thời) -&gt; `TopicRegistrationManager`, `CouncilEvaluationManager`, `GradeAppealManager`, `RegistrationShiftManager`, `ScheduledJobHandler`.
6. `NotificationClient`, `NotificationDelivery` (Giao tiếp) -&gt; 9 Manager, `ScheduledJobHandler`, `AuditLogSystem`, `FileSecurityAndStorageSystem`; `SSE Publisher` (`SseEmitter`) và `JavaMailSender`.
7. `JobClient`, `ScheduledJobHandler` (Tiến trình chạy ngầm) -&gt; `ScheduleAndCouncilManager`, `RegistrationShiftManager`, `AppointmentCoordinator`; dịch vụ nghiệp vụ dùng chung trong `Business Services`.
8. `UniversityClient`, `FacultyClient` (Hệ thống ngoài) -&gt; `StudentProfileManager` (UC 2.3); `ScheduledJobHandler` và `RegistrationShiftManager`.
9. `AuditClient` (Ghi nhật ký) -&gt; 10/11 Manager (trừ `AppointmentCoordinator`), thành phần bảo mật và worker nền.
10. `WebClient`, `WebApiEndpoint`, `RequestDTO`, `ResponseDTO`, `ApplicationManager` (Phân tán) -&gt; 21 Form/View (HTML5/CSS3/JS); các Controller thuộc `Application::Web API`; DTO đầu vào/phản hồi JSON tại biên; 11 Manager/Coordinator.

### 2.4. Giải thích 3 khung nhìn kiến trúc trong DM (Mục 3, 4, 5)

#### Khung nhìn Logic (Mục 3 - Hình 3.1 và Hình 3.2)

<a id="dm-29"></a>

##### Hình 3.1 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc

[![Hình 3.1 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](hinh-kien-truc/dm-29.png)](hinh-kien-truc/dm-29.png)

<a id="dm-30"></a>

##### Hình 3.2 · Biểu đồ phụ thuộc giữa các gói (Package Dependencies Diagram)

[![Hình 3.2 · Biểu đồ phụ thuộc giữa các gói (Package Dependencies Diagram)](hinh-kien-truc/dm-30.png)](hinh-kien-truc/dm-30.png)

- Kế thừa trực tiếp cấu trúc 4 tầng và 6 gói hoạt động + 6 gói Domain + 6 subsystem + 5 gói Middleware từ IDE (Hình `5.1` và `6.1`), nhưng lúc này mỗi gói `Middleware` đã được ánh xạ rõ sang công nghệ cài đặt (Spring Security, Spring Data JPA/Hibernate/HikariCP, Spring TaskScheduler/TaskExecutor, Spring RestClient/JavaMailSender, FileStorage/ClamAV).
- Mục `3.1` ghi nhận trạng thái gốc 3 tầng ở pha Phân tích kiến trúc (Report 2), Mục `3.2` giải thích bước làm mịn thêm tầng `Middleware` ở pha Thiết kế.
- Cuối Mục `3.2.2` có câu nối mạch sang DA: khi áp dụng cơ chế phân tán ở bước *Describe Distribution*, mô hình gói bổ sung gói kỹ thuật `Application::Web API` và `Middleware::Web Transport & JSON` mà không làm thay đổi trách nhiệm của 11 Manager, 20 Entity và 6 Subsystem.

#### Khung nhìn Tiến trình (Mục 4 - Hình 4.1 và Bảng ánh xạ Mục 4.2)

<a id="dm-31"></a>

##### Hình 4.1 · Khung nhìn tiến trình

[![Hình 4.1 · Khung nhìn tiến trình](hinh-kien-truc/dm-31.png)](hinh-kien-truc/dm-31.png)

- Hình `4.1` chốt mô hình 6 tiến trình (`ClientBrowserProcess`, `AdminBrowserProcess`, `ApplicationServerProcess`, `MySQLServerProcess`, `ClamAVProcess`, `BackupProcess`) và 3 nhóm luồng bên trong `ApplicationServerProcess` (`HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread`) với quan hệ Composition và lực lượng `1 -> 1..*` / `1 -> 0..*`.
- Mục `4.2` ánh xạ đầy đủ 5 nhóm phần tử (21 Form/View, 11 Manager, 6 Subsystem, 20 Entity, lớp Persistence/kỹ thuật và các thành phần hạ tầng) vào đúng tiến trình/luồng. Hai nguyên tắc bắt buộc ở Mục `4.2`: không chia sẻ thực thể JPA đang quản lý (`EntityManager`) hoặc `SecurityContext` giữa các luồng; mọi dữ liệu truyền từ `HttpRequestThread` sang `AsyncWorkerThread` phải qua bản ghi bền vững trên MySQL (`OutboxEvent`, `ScheduledJob`, `FacultySyncTask`).

#### Khung nhìn Triển khai (Mục 5 - Hình 5.1 và Mục 5.2, thống nhất với DA Hình 2.1)

<a id="dm-32"></a>

##### Hình 5.1 · Khung nhìn triển khai

[![Hình 5.1 · Khung nhìn triển khai](hinh-kien-truc/dm-32.png)](hinh-kien-truc/dm-32.png)

- Hình `5.1` trong DM và Hình `2.1` trong DA đã được đồng bộ thống nhất cùng 1 bố cục vật lý gồm 12 nút/tài nguyên kiến trúc:
    - 2 nút thiết bị người dùng: `<<device>> Client Node` (`ClientBrowserProcess`) và `<<device>> Administrator Workstation Node` (`AdminBrowserProcess`), kết nối qua `HTTPS / TLS 1.3 + SSE`.
    - `<<device>> Application Server Node` lồng 3 thành phần cùng phân vùng máy chủ ứng dụng: `<<executionEnvironment>> Java / Docker (ApplicationServerProcess)` chứa `<<artifact>> NCKH-Backend.jar (Java + static HTML/CSS/JS)`, `<<storage resource>> File Storage Node` (kết nối `File I/O`), và `<<executionEnvironment>> Malware Scanner Node (ClamAVProcess)` (kết nối `clamd` qua mạng container nội bộ).
    - `<<device>> Internal Database Node` chứa hộp con `<<executionEnvironment>> MySQL 8.x InnoDB (MySQLServerProcess)`, nhận `JDBC / TCP` từ máy chủ ứng dụng và `DB backup / restore` từ máy sao lưu.
    - Cụm `Independent Backup Host (Separate Fault Domain)` bọc `<<executionEnvironment>> Backup Execution Environment (BackupProcess)` và `<<storage resource>> Backup Storage Node`.
    - 4 `<<external system>>` ngoài biên kiểm soát: `University DB System Node` (`REST / HTTPS` chỉ đọc học vụ), `Faculty Management System Node` (`REST / HTTPS`), `Mail Server Node` (`SMTP / TLS`), và `Malware Signature Feed` (`Daily update` nối trực tiếp tới `Malware Scanner Node`).
- *Phân biệt đường nét liền và đường nét đứt trên Hình 5.1:* Đường nét liền là liên kết truyền thông/mạng (`HTTPS / TLS 1.3 + SSE`, `JDBC / TCP`, `clamd`, `REST / HTTPS`, `SMTP / TLS`, `Daily update`, `DB backup / restore`). Đường mũi tên nét đứt là quan hệ phụ thuộc truy cập tài nguyên lưu trữ (`File I/O` tới `File Storage Node`, `Secure storage access` tới `Backup Storage Node`, `File backup / restore` tới `File Storage Node`).

<a id="ra"></a>

## Phần 3. Tài liệu mô tả kiến trúc thực thi (RA)

*Nguồn bổ sung từ Cẩm nang bảo vệ kiến trúc thực thi, dựa trên bản RA v2.0 ngày 09/12/2026. Các tình huống và câu trả lời dưới đây phục vụ diễn giải thiết kế khi bảo vệ.*

[Tiến trình và luồng](#ra-quan-he) · [Tra 19 ca sử dụng](#ra-tra-uc) · [Vòng đời và ánh xạ](#ra-vong-doi) · [Tương tranh](#ra-tuong-tranh) · [Việc nền](#ra-bat-dong-bo) · [25 câu hỏi](#ra-phan-bien)

### 3.1. Vì sao chia đúng 6 tiến trình và 3 nhóm luồng như vậy?

Nhóm áp dụng đúng phương pháp **Describe the Run-time Architecture** của IBM RUP (Lecture 9): kết hợp chiến lược **Inside-Out** (từ bên trong gom các lớp cộng tác chặt) và **Outside-In** (từ bên ngoài tách theo nguồn kích thích và tiến trình hạ tầng độc lập), sau đó hợp nhất về số lượng đơn vị thực thi tối thiểu để tránh chi phí chuyển ngữ cảnh (context switch) và giao tiếp liên tiến trình (IPC).

<a id="ra-quan-he"></a>

#### Đọc RA trước khi đi vào từng hình

RA mô tả hệ thống **khi đang chạy**. Lấy ca đăng ký đề tài. TopicRegistrationForm chạy trong trình duyệt. TopicRegistrationManager điều phối trong ứng dụng. TopicRegistration là dữ liệu được truy xuất qua Persistence. MySQL giữ bản ghi sau khi yêu cầu kết thúc. Nếu cần thông báo, một worker xử lý sau khi giao dịch đăng ký đã xác nhận. Trên sơ đồ tiến trình, lần theo đường này để biết phần tử nào chạy trong ngữ cảnh nào và phần việc nào có thể diễn ra sau.

| Khái niệm | Nghĩa trong tài liệu | Ví dụ |
| --- | --- | --- |
| **Process** | Tiến trình hoặc ngữ cảnh thực thi được mô hình hóa. Tiến trình hệ điều hành thông thường có không gian địa chỉ riêng. | ApplicationServerProcess là một JVM trong phương án cơ sở. ClientBrowserProcess và AdminBrowserProcess biểu diễn hai ngữ cảnh Web theo trách nhiệm. |
| **Thread** | Luồng điều khiển bên trong tiến trình. Các luồng chia sẻ tài nguyên của tiến trình. | Nhiều HttpRequestThread có thể xử lý các yêu cầu đồng thời trong cùng ứng dụng. |
| **Subsystem** | Đơn vị đóng gói trách nhiệm, cung cấp dịch vụ qua giao diện. | NotificationSystem và FacultyManagementSystem cùng đặt trong ApplicationServerProcess. |
| **Class và object** | Class định nghĩa dữ liệu và hành vi. Object là một thể hiện cụ thể. | TopicRegistration là lớp. Đơn của một sinh viên vào một đề tài là một đối tượng của lớp đó. |
| **Artifact và node** | Artifact là sản phẩm đóng gói. Node là tài nguyên hoặc môi trường triển khai. | Gói ứng dụng được chạy trên máy chủ ứng dụng ở khung nhìn DA. |

**Inside-Out** bắt đầu từ các phần tử có liên quan. TopicRegistrationManager, ResearchTopicDB, ResearchTopic và StudentPeriodMembership cùng tham gia quyết định xét duyệt nên được đặt chung để phối hợp truy xuất và giao dịch. **Outside-In** bắt đầu từ tác nhân kích hoạt. Yêu cầu Web, mốc đến hạn, việc cần gửi và lịch sao lưu dẫn đến các ngữ cảnh thực thi khác nhau. Hai cách nhìn được đối chiếu trong quá trình tinh chỉnh thiết kế.

#### Lý do xác định đúng 6 tiến trình (`<<process>>`)

1. **Tách 2 tiến trình phía client (`ClientBrowserProcess` và `AdminBrowserProcess`) thay vì 1 hoặc 5 tiến trình:**
    - Phía người dùng là trình duyệt Web chạy trên thiết bị từ xa, bắt buộc là tiến trình tách biệt với máy chủ qua mạng HTTPS/SSE.
    - Tách 2 tên `ClientBrowserProcess` (các Form/View của SV, GVHD, Hội đồng, Trưởng khoa và màn hình đăng nhập) và `AdminBrowserProcess` (`SignInForm`, `UserAccountManagementForm`, `RegistrationShiftManagementForm`, `SystemConfigAndErrorForm`) nhằm phân tách rõ luồng nghiệp vụ học thuật với luồng quản trị/cảnh báo an ninh.
    - *Không tách 5 tiến trình cho 5 vai trò* vì ứng dụng là Web dùng chung, một giảng viên kiêm nhiều vai trò (GVHD + Hội đồng + Trưởng khoa) thao tác trên cùng trình duyệt, quyền truy cập do RBAC phía máy chủ kiểm soát chứ không phụ thuộc vào loại tiến trình trình duyệt.
2. **Gom toàn bộ backend vào 1 tiến trình `ApplicationServerProcess` (Modular Monolith trên 1 JVM Spring Boot):**
    - Áp dụng **Inside-Out**: 11 Manager, 20 Entity, 6 `*DB` và 6 Subsystem cộng tác rất dày đặc (ví dụ một thao tác phê duyệt SV đi qua `TopicRegistrationManager` -&gt; `ResearchTopicDB` -&gt; `ResearchTopic` -&gt; `StudentPeriodMembership` -&gt; `AuditLogSystem` -&gt; `NotificationSystem`).
    - Đặt chung trong 1 JVM cho phép gọi phương thức nội bộ và giảm việc trao đổi qua mạng giữa các lớp cộng tác, dùng chung 1 `DataSource` (HikariCP) và duy trì **1 ranh giới giao dịch cục bộ ACID duy nhất trên MySQL** (ghi nghiệp vụ + `AuditLog` + `OutboxEvent` / `FacultySyncTask` / `ScheduledJob` cùng commit hoặc cùng rollback).
    - Nếu tách 19 UC thành 19 process hoặc 6 subsystem thành 6 process riêng sẽ tăng chi phí triển khai, xử lý lỗi từng phần và phối hợp thay đổi giữa các tiến trình.
3. **Tách 3 tiến trình dịch vụ hỗ trợ (`MySQLServerProcess`, `ClamAVProcess`, `BackupProcess`):**
    - **`MySQLServerProcess`**: Hệ quản trị CSDL chạy bằng tiến trình độc lập, quản lý bộ nhớ đệm trang dữ liệu, khóa dòng InnoDB, redo/binary log và phục vụ dữ liệu bền vững kể cả khi JVM khởi động lại.
    - **`ClamAVProcess` (`clamd`)**: Bộ máy quét mã độc chuyên dụng viết bằng C/C++ cần nạp cơ sở dữ liệu chữ ký virus vào RAM riêng và cập nhật hằng ngày từ `Malware Signature Feed`. Tách riêng giúp cập nhật chữ ký hoặc sự cố bộ nhớ của scanner không làm sập tiến trình JVM của ứng dụng NCKH.
    - **`BackupProcess`**: Tác vụ hệ thống có vòng đời hữu hạn (chạy theo lịch ngoài 02:00 / `<= 15 phút` / `<= 24 giờ` rồi tự kết thúc). Phải tách độc lập với `ApplicationServerProcess` để khi ứng dụng bị dừng hoặc gặp lỗi, tiến trình sao lưu CSDL/tệp vẫn vận hành bình thường.

#### Lý do chia đúng 3 nhóm luồng (`<<thread>>`) bên trong `ApplicationServerProcess`

Áp dụng **Outside-In**, mọi công việc trong JVM được tách theo 3 nguồn kích thích và đặc tính thời gian khác nhau:

| **Nhóm luồng** | **Lực lượng** | **Nguồn kích thích &amp; Nhiệm vụ** | **Điều gì xảy ra nếu gộp sai nhóm luồng?** |
| --- | --- | --- | --- |
| **`HttpRequestThread`** | `1..*` | Yêu cầu HTTP từ trình duyệt (Servlet container pool, ví dụ embedded Tomcat). Xác thực, RBAC, điều phối 11 Manager, truy xuất DB, **quét tệp ClamAV đồng bộ**, tạo bản ghi `OutboxEvent`/`ScheduledJob`/`FacultySyncTask`. | Nếu đẩy gửi Email hay gọi API Khoa vào đây, độ trễ mạng/SMTP chậm sẽ chiếm giữ luồng HTTP và khóa DB, làm cạn pool khi đạt 500 CCU. Ngược lại, **quét ClamAV phải giữ đồng bộ trong luồng này** vì NFR 2.5.4 cấm phát hành hoặc xác nhận thành công tệp chưa quét sạch (`R-03`). |
| **`TaskSchedulerThread`** | `0..*` | Đồng hồ hệ thống (Spring `TaskScheduler` pool giới hạn). Định kỳ quét `ScheduledJob` đến hạn và đẩy (`dispatches`) sang `AsyncWorkerThread`, phối hợp phục hồi khi khởi động. | Nếu để `TaskSchedulerThread` tự chạy luôn nghiệp vụ nặng hoặc chờ mạng I/O (như chốt ca + đẩy Khoa), luồng lập lịch sẽ bị nghẽn và bỏ lỡ mốc đóng/mở cổng `<= 1 phút` của các đợt khác. |
| **`AsyncWorkerThread`** | `0..*` | Hàng đợi công việc bền vững trên MySQL (`ThreadPoolTaskExecutor`). Thực thi `ScheduledJobHandler`, `NotificationWorker` (SSE/Email), `FacultySyncWorker` (REST sang Khoa) sau khi TX gốc đã commit. | Tách rời hoàn toàn công việc I/O kéo dài khỏi `HttpRequestThread` và `TaskSchedulerThread`. Nếu không có nhóm luồng này, người dùng sẽ phải chờ gửi 500 email broadcast xong mới nhận được phản hồi HTTP. |

#### Vòng đời sáu loại tiến trình

| Loại process | Số thể hiện cơ sở | Thời gian tồn tại |
| --- | --- | --- |
| ClientBrowserProcess | Nhiều ngữ cảnh | Trong thời gian ngữ cảnh Web tồn tại |
| AdminBrowserProcess | Nhiều ngữ cảnh | Trong thời gian ngữ cảnh quản trị tồn tại |
| ApplicationServerProcess | 1 | Suốt thời gian JVM chạy |
| MySQLServerProcess | 1 dịch vụ | Suốt thời gian MySQL chạy |
| ClamAVProcess | 1 dịch vụ | Suốt thời gian clamd chạy |
| BackupProcess | Theo lượt | Bắt đầu sao lưu đến khi hoàn thành hoặc lỗi |

Hai BrowserProcess phân biệt ngữ cảnh và phạm vi giao diện. Số loại tiến trình trong mô hình vẫn là sáu khi có nhiều trình duyệt đang kết nối. MySQL và bộ quét là dịch vụ có vòng đời độc lập. BackupProcess đại diện từng lượt sao lưu khi lịch kích hoạt.

#### Thread pool và pool kết nối giữ tài nguyên gì?

Thread pool tái sử dụng luồng và giới hạn số lượt xử lý đồng thời. Luồng có thể được tạo trước hoặc khi cần. Sau mỗi yêu cầu, luồng được trả về pool để làm lượt tiếp theo. HikariCP quản lý tài nguyên khác là kết nối CSDL. Nếu tất cả kết nối đang bận, một luồng HTTP có thể phải chờ được cấp kết nối.

| Bước | Thread 1 | Thread 2 | Thread 3 | Chờ |
| --- | --- | --- | --- | --- |
| 1 | Rảnh | Rảnh | Rảnh | R1–R5 |
| 2 | R1 | R2 | R3 | R4, R5 |
| 3 | R4 | R2 | R5 | Không |
| 4 | Rảnh | Rảnh | Rảnh | Không |

Bảng minh họa ba luồng phục vụ năm yêu cầu. Khi R1 và R3 xong, hai luồng vừa rảnh nhận R4 và R5. Kích thước pool trong triển khai phải dựa trên tải, thời gian chờ và số kết nối CSDL. Scheduler cần thời gian để quét việc đến hạn. Worker cần giới hạn tải để những cuộc gọi chậm tới Khoa hoặc máy thư không trì hoãn các việc nhạy về thời gian. [Tài liệu lập lịch và thực thi của Spring Framework](https://docs.spring.io/spring-framework/reference/integration/scheduling.html)

### 3.2. Quy ước quan hệ, lực lượng và phân loại 19 lát cắt UC (Hình 2.1 đến 2.19)

#### Ý nghĩa ký hiệu Composition và các lực lượng trên biểu đồ tiến trình

- **Composition (`<<process>>` ◆—— phần tử thiết kế):** theo chuẩn mô hình hóa tiến trình của IBM RUP, hình thoi đen ở đây biểu diễn **sự phân bổ các thể hiện (instances) của phần tử vào ngữ cảnh thực thi của tiến trình**, không biểu diễn quyền sở hữu định nghĩa lớp. Vì vậy `SignInForm` xuất hiện với Composition ở cả `ClientBrowserProcess` và `AdminBrowserProcess` (mỗi trình duyệt có thể hiện riêng).
- **Lực lượng `1` ◆—— `0..*` (Browser -&gt; `*Form`):** một ngữ cảnh trình duyệt tại thời điểm bất kỳ có thể chưa mở màn hình đó (`0`, đang xem màn hình khác) hoặc mở một/nhiều tab của màn hình đó (`*`).
- **Lực lượng `1` ◆—— `1` (`ApplicationServerProcess` -&gt; `*Manager`):** trong Spring Boot, các lớp điều khiển mặc định là bean singleton (1 thể hiện chia sẻ, stateless, không lưu trạng thái request vào biến thành viên) dùng chung cho nhiều `HttpRequestThread`.
- **Lực lượng `1` ◆—— `1..*` (`HttpRequestThread`) so với `1` ◆—— `0..*` (`TaskSchedulerThread`, `AsyncWorkerThread`):** đây là bội số trong mô hình. Nhóm HTTP có ít nhất một thể hiện trong ngữ cảnh đang phục vụ. Nhóm nền có thể chưa có hoặc có nhiều thể hiện. Số luồng đang rảnh và kích thước pool phụ thuộc trạng thái và cấu hình.
- **Mũi tên nét đứt `invokes` (`*Form ..> *Manager`):** lời gọi logic từ giao diện xuống lớp điều phối (vật lý đi qua kênh HTTPS/Web API).
- **Mũi tên nét đứt giữa các tiến trình (`HTTPS`, `HTTPS / SSE`, `JDBC (qua JPA)`, `clamd`, `REST/HTTPS`, `Backup / Restore`) và `dispatches` (`TaskSchedulerThread ..> AsyncWorkerThread`):** giao tiếp liên tiến trình và điều phối luồng.

#### Bảng tổng hợp 5 mẫu lát cắt cho 19 hình Mục 2 (Hình 2.1 đến Hình 2.19)

Mỗi hình trong Mục 2 là một lát cắt của cùng 1 mô hình tiến trình tổng thể, không tạo thêm tiến trình mới cho từng UC:

| **Nhóm mẫu lát cắt** | **Các hình (UC tương ứng)** | **Tiến trình &amp; luồng tham gia trong lát cắt** | **Điểm kỹ thuật cần nhấn mạnh khi thầy hỏi** |
| --- | --- | --- | --- |
| **Mẫu 1: Đọc thuần túy đồng bộ** | `2.2` (Tra cứu đề tài) | `ClientBrowserProcess` -&gt; `ApplicationServerProcess` (`HttpRequestThread`) -&gt; `MySQLServerProcess` | Không dùng `TopicCache` hay luồng nền; truy vấn trực tiếp qua JPA/MySQL tối ưu chỉ mục cho mục tiêu `< 1.5s` / `< 2.0s`. |
| **Mẫu 2: Ghi nghiệp vụ + Thông báo bất đồng bộ** | `2.1` (Đăng nhập), `2.4` (Đăng ký), `2.8` (Phê duyệt SV), `2.9` (Theo dõi báo cáo), `2.10` (Phê duyệt đề tài), `2.11` (Đánh giá đề tài), `2.12` (Phúc khảo), `2.14` (Phân công HĐ), `2.16` (Đặt lịch hẹn) | `ClientBrowserProcess` -&gt; `ApplicationServerProcess` (`HttpRequestThread` + `AsyncWorkerThread`) -&gt; `MySQLServerProcess` | `HttpRequestThread` chốt giao dịch ACID + ghi `OutboxEvent` + `AuditLog`; `AsyncWorkerThread` phát thông báo sau commit. Riêng `2.1` xác thực nội bộ qua `AuthenticationProvider` + `UserDB` (`BCrypt`), không gọi API Trường; `2.8` khóa bi quan thứ tự cố định; `2.11` nhiều HTTP thread chấm đồng thời, `AsyncWorkerThread` chỉ tùy chọn khi đủ 100%; `2.16` chưa đặt job nhắc vì lịch còn `PENDING`. |
| **Mẫu 3: Có quét mã độc đồng bộ (`ClamAVProcess`)** | `2.3` (Hồ sơ cá nhân + `UniversityDBSystem`), `2.5` (Nộp báo cáo), `2.6` (Khiếu nại điểm), `2.7` (Đề xuất đề tài), `2.17` (Quản lý đề tài hướng dẫn) | `ClientBrowserProcess` -&gt; `ApplicationServerProcess` (`HttpRequestThread`, kèm `AsyncWorkerThread` ở `2.5`, `2.6`, `2.7`) -&gt; `MySQLServerProcess` + **`ClamAVProcess`** (+ `University REST API` ở `2.3`) | `FileSecurityAndStorageSystem` gọi `ClamAVProcess` **đồng bộ** ngay trong `HttpRequestThread` (CV `<= 5 MB`, tệp khác `<= 50 MB`), không tạo `FileScanProcess` hay `ScanQueueThread` riêng. Riêng `2.3` có thêm nhánh gọi `UniversityDBSystem` đọc học vụ. |
| **Mẫu 4: Có lập lịch tự động (`TaskSchedulerThread` + `AsyncWorkerThread`)** | `2.13` (Lên lịch trình đợt NCKH), `2.18` (Quản lý lịch hẹn) | `ClientBrowserProcess` -&gt; `ApplicationServerProcess` (`HttpRequestThread` + **`TaskSchedulerThread`** + `AsyncWorkerThread`) -&gt; `MySQLServerProcess` | `HttpRequestThread` lưu thực thể + `ScheduledJob` trong cùng TX; `TaskSchedulerThread` dò job đến hạn và đẩy sang `AsyncWorkerThread` (`<= 1 phút` với cổng giai đoạn, trước 30 phút với lịch hẹn đã xác nhận). Không tạo thread riêng cho từng cuộc hẹn. |
| **Mẫu 5: Quản trị (`AdminBrowserProcess`)** | `2.15` (Quản lý ca đăng ký), `2.19` (Quản lý người dùng) | **`AdminBrowserProcess`** -&gt; `ApplicationServerProcess` (`HttpRequestThread` + `AsyncWorkerThread`, thêm **`TaskSchedulerThread`** &amp; `FacultyManagementSystem -> Faculty REST API` ở `2.15`) -&gt; `MySQLServerProcess` | `2.15`: đóng ca theo lịch do `AsyncWorkerThread` chốt snapshot + lưu `FacultySyncTask` trong cùng TX, rồi đẩy sang Khoa sau commit. `2.19`: sau khi commit khóa TK/đổi vai trò, `HttpRequestThread` thu hồi phiên qua `SessionTokenStore` và đóng ngay kết nối SSE đang mở. Không tạo `AdminManagementProcess` hay `AuditLogProcess` riêng. |

<a id="ra-tra-uc"></a>

#### Tra từng ca sử dụng theo Manager và nhóm luồng

H là HttpRequestThread. A là AsyncWorkerThread. S là TaskSchedulerThread. Cột ClamAV cho biết bộ quét tham gia khi có tải tệp theo lát cắt. Các giá trị mô tả thành phần tham gia nghiệp vụ theo thiết kế.

| Mục | Ca sử dụng | Manager | Luồng | ClamAV |
| --- | --- | --- | --- | --- |
| [2.1](#ra-1) | Đăng nhập | AuthenticationManager | H, A (tùy trường hợp) | — |
| [2.2](#ra-2) | Tra cứu đề tài | TopicCatalogManager | H | — |
| [2.3](#ra-3) | Quản lý hồ sơ cá nhân | StudentProfileManager | H | Có |
| [2.4](#ra-4) | Đăng ký đề tài | TopicRegistrationManager | H, A | — |
| [2.5](#ra-5) | Nộp báo cáo | ReportTrackingManager | H, A | Có |
| [2.6](#ra-6) | Khiếu nại điểm | GradeAppealManager | H, A | Có |
| [2.7](#ra-7) | Đề xuất đề tài | TopicCatalogManager | H, A | Có |
| [2.8](#ra-8) | Phê duyệt sinh viên | TopicRegistrationManager | H, A | — |
| [2.9](#ra-9) | Theo dõi báo cáo | ReportTrackingManager | H, A | — |
| [2.10](#ra-10) | Phê duyệt đề tài | CouncilEvaluationManager | H, A | — |
| [2.11](#ra-11) | Đánh giá đề tài | CouncilEvaluationManager | H, A (tùy trường hợp) | — |
| [2.12](#ra-12) | Phúc khảo | GradeAppealManager | H, A | — |
| [2.13](#ra-13) | Lên lịch trình đợt NCKH | ScheduleAndCouncilManager | H, A, S | — |
| [2.14](#ra-14) | Phân công hội đồng | ScheduleAndCouncilManager | H, A | — |
| [2.15](#ra-15) | Quản lý ca đăng ký | RegistrationShiftManager | H, A, S | — |
| [2.16](#ra-16) | Đặt lịch hẹn | AppointmentCoordinator | H, A | — |
| [2.17](#ra-17) | Quản lý đề tài hướng dẫn | TopicCatalogManager | H | Có |
| [2.18](#ra-18) | Quản lý lịch hẹn | AppointmentCoordinator | H, A, S | — |
| [2.19](#ra-19) | Quản lý người dùng | UserAccountManager | H, A | — |

##### Mở từng lát cắt để đối chiếu hình gốc

<a id="ra-1"></a>

<details>
<summary>Hình 2.1 · Đăng nhập</summary>

[![Hình 2.1 · Đăng nhập](hinh-kien-truc/ra-1.png)](hinh-kien-truc/ra-1.png)

**Phân bổ.** SignInForm có thể mở trong ngữ cảnh người dùng hoặc quản trị. Trong ứng dụng, AuthenticationManager điều phối, AuthenticationProvider xác thực qua UserDB, còn SessionTokenStore quản lý phiên.

**Chỗ phải chờ.** Luồng HTTP cần kết quả kiểm tra mật khẩu, trạng thái khóa và cấp phiên. Khi có nhiều lần đăng nhập sai đồng thời, bộ đếm và trạng thái khóa phải được cập nhật nhất quán. Worker chỉ xử lý cảnh báo bảo mật nếu phát sinh. Mã phiên là tham chiếu để máy chủ tra cứu và thu hồi. API Nhà trường chỉ tham gia đồng bộ học vụ ở UC 2.3.

</details>

<a id="ra-2"></a>

<details>
<summary>Hình 2.2 · Tra cứu đề tài</summary>

[![Hình 2.2 · Tra cứu đề tài](hinh-kien-truc/ra-2.png)](hinh-kien-truc/ra-2.png)

**Đọc theo mũi tên.** TopicSearchForm gửi từ khóa và bộ lọc, TopicCatalogManager truy xuất qua Persistence rồi trả danh sách. Luồng HTTP phục vụ truy vấn. Chỉ tiêu hiển thị là giá trị tại thời điểm đọc.

**Vì sao chưa dùng cache?** Phương án cơ sở đọc trực tiếp từ CSDL, nhờ đó giảm việc đồng bộ cache khi đề tài vừa đổi trạng thái. Cần số liệu tải và độ trễ trước khi quyết định thêm cache. Khi gửi đơn, máy chủ kiểm tra lại điều kiện thay vì tin vào số chỗ trên màn hình.

</details>

<a id="ra-3"></a>

<details>
<summary>Hình 2.3 · Quản lý hồ sơ cá nhân</summary>

[![Hình 2.3 · Quản lý hồ sơ cá nhân](hinh-kien-truc/ra-3.png)](hinh-kien-truc/ra-3.png)

**Ba đường trong một hình.** StudentProfileManager truy xuất hồ sơ cục bộ qua Persistence, đồng bộ trường học vụ chính thức qua IUniversityDBSystem và xử lý CV qua dịch vụ tệp. Với tải CV, nội dung phải qua kiểm tra định dạng, ngưỡng 5 MB theo thiết kế và kết quả quét trước khi phát hành.

**Chỗ phải chờ.** Luồng HTTP cần kết quả cho thao tác người dùng vừa chọn. Gọi học vụ và quét tệp đều cần giới hạn thời gian chờ. Lỗi nguồn học vụ ảnh hưởng bước đồng bộ, còn dữ liệu hồ sơ cục bộ vẫn có thể được sử dụng theo chính sách.

</details>

<a id="ra-4"></a>

<details>
<summary>Hình 2.4 · Đăng ký đề tài</summary>

[![Hình 2.4 · Đăng ký đề tài](hinh-kien-truc/ra-4.png)](hinh-kien-truc/ra-4.png)

**Phân bổ.** TopicRegistrationForm chuyển yêu cầu vào TopicRegistrationManager. Luồng HTTP kiểm tra ca, hồ sơ, tư cách và điều kiện chống gửi trùng rồi lưu đơn ở trạng thái chờ. Sau xác nhận giao dịch, worker có thể phát thông báo từ OutboxEvent.

**Chỗ hay nhầm.** Đơn chờ lưu ý định của sinh viên. Đến UC 2.8 mới quyết định tư cách tham gia và tiêu thụ chỉ tiêu. Số chỗ đã nhìn thấy khi gửi đơn có thể thay đổi trước lúc giảng viên duyệt.

</details>

<a id="ra-5"></a>

<details>
<summary>Hình 2.5 · Nộp báo cáo</summary>

[![Hình 2.5 · Nộp báo cáo](hinh-kien-truc/ra-5.png)](hinh-kien-truc/ra-5.png)

**Chỗ phải chờ.** ReportTrackingManager dùng đồng hồ máy chủ để phân biệt đúng hạn và trễ hạn. Tệp báo cáo tối đa 50 MB theo thiết kế đi qua FileSecurityAndStorageSystem và ClamAV. Chỉ xác nhận nộp sau khi đủ căn cứ về tệp và dữ liệu nghiệp vụ đã được xác nhận. Worker báo cho người hướng dẫn sau đó.

**Nếu một kho ghi thành công còn kho kia lỗi.** MySQL và kho tệp có vòng đời riêng. Nếu tệp đã ghi mà dữ liệu nghiệp vụ hoàn tác, cơ chế tệp tạm, dọn hoặc đối soát giúp xử lý nội dung mồ côi. [Bảo mật và lưu trữ tệp](#dm-5)

</details>

<a id="ra-6"></a>

<details>
<summary>Hình 2.6 · Khiếu nại điểm</summary>

[![Hình 2.6 · Khiếu nại điểm](hinh-kien-truc/ra-6.png)](hinh-kien-truc/ra-6.png)

**Tiếp nhận đơn.** GradeAppealSubmissionForm gọi GradeAppealManager. Luồng HTTP kiểm tra tư cách và cửa sổ 7 ngày làm việc theo quy định của thiết kế. Minh chứng, nếu có, phải qua quét. Khi lưu đơn và dấu vết xong, worker có thể thông báo tiếp nhận.

**Tách hai thời điểm.** Sinh viên nhận biên nhận khi đơn được tiếp nhận. Người có thẩm quyền xem xét ở UC 2.12. Cách tính ngày làm việc cần dùng lịch nghỉ và mốc công bố thống nhất.

</details>

<a id="ra-7"></a>

<details>
<summary>Hình 2.7 · Đề xuất đề tài nghiên cứu</summary>

[![Hình 2.7 · Đề xuất đề tài nghiên cứu](hinh-kien-truc/ra-7.png)](hinh-kien-truc/ra-7.png)

**Đi từ đề xuất đến thẩm định.** TopicCatalogManager kiểm tra cổng đề xuất, thông tin và chỉ tiêu từ 1 đến 5 sinh viên. Tài liệu hướng dẫn, nếu có, đi qua quét đồng bộ. Đề xuất đã lưu ở trạng thái chờ mới phát sinh thông báo cần thẩm định.

**Vì sao dùng lại TopicCatalogManager?** Tra cứu, đề xuất và cập nhật thông tin đề tài cùng truy cập ngữ cảnh danh mục và vòng đời đề tài. Quyết định xét duyệt thuộc CouncilEvaluationManager ở UC 2.10.

</details>

<a id="ra-8"></a>

<details>
<summary>Hình 2.8 · Phê duyệt sinh viên</summary>

[![Hình 2.8 · Phê duyệt sinh viên](hinh-kien-truc/ra-8.png)](hinh-kien-truc/ra-8.png)

**Tài nguyên tranh chấp.** ApplicantApprovalForm gửi quyết định đến TopicRegistrationManager. Luồng HTTP đọc chỉ tiêu hiện hành dưới khóa, cập nhật đơn, ghi StudentPeriodMembership và xử lý các đơn liên quan theo quy tắc. Worker chuyển kết quả sau xác nhận giao dịch.

**Ví dụ 4/5.** Hai lượt duyệt đều muốn dùng suất thứ năm. Người vào sau đọc lại 5/5 dưới khóa và dừng. Với hai đề tài cùng nhận một sinh viên, ràng buộc duy nhất theo sinh viên–đợt bảo vệ một điều kiện khác. [Hình giao dịch xét duyệt](#dm-15)

</details>

<a id="ra-9"></a>

<details>
<summary>Hình 2.9 · Theo dõi báo cáo</summary>

[![Hình 2.9 · Theo dõi báo cáo](hinh-kien-truc/ra-9.png)](hinh-kien-truc/ra-9.png)

**Ba thao tác của ReportTrackingManager.** Xem danh sách cần bản ghi và siêu dữ liệu. Tải tệp cần kiểm tra quyền trên báo cáo và liên kết với tệp. Ghi nhận xét, điểm quá trình cần kiểm tra thời điểm và trạng thái, rồi ghi dấu vết khi cập nhật theo thiết kế.

**Chỗ cần chỉ trên hình.** FileSecurityAndStorageSystem cung cấp tệp qua đường có kiểm soát. ClamAV tham gia lúc tệp được tải lên. Worker có thể chuyển thông báo nhắc nộp hoặc kết quả khi nghiệp vụ phát sinh.

</details>

<a id="ra-10"></a>

<details>
<summary>Hình 2.10 · Phê duyệt đề tài</summary>

[![Hình 2.10 · Phê duyệt đề tài](hinh-kien-truc/ra-10.png)](hinh-kien-truc/ra-10.png)

**Đối tượng được xét là đề tài.** TopicApprovalForm đưa quyết định qua CouncilEvaluationManager. Luồng HTTP xác minh người duyệt và trạng thái đang chờ, cập nhật trạng thái và bảo vệ trường cốt lõi sau khi duyệt. Worker báo kết quả sau commit.

**Tình huống bảo vệ.** Hai người đang mở cùng đề xuất. Để xử lý quyết định đến sau, thiết kế cần kiểm tra lại chuyển trạng thái hợp lệ trong giao dịch. Màn hình mở từ trước có thể còn thấy thao tác duyệt.

</details>

<a id="ra-11"></a>

<details>
<summary>Hình 2.11 · Đánh giá đề tài</summary>

[![Hình 2.11 · Đánh giá đề tài](hinh-kien-truc/ra-11.png)](hinh-kien-truc/ra-11.png)

**Đối tượng tranh chấp là lượt chấm.** DefenseEvaluationForm gửi phiếu qua CouncilEvaluationManager. Thành viên có phiếu riêng theo phân công. Luồng HTTP lưu phiếu, kiểm tra phiên bản khi sửa, rồi đọc tập phiếu của đúng lượt dưới giao thức khóa. Hệ thống chỉ tổng hợp khi đủ tất cả thành viên được phân công đã chấm.

**Ví dụ A, B, C.** A đã nộp. B và C nộp gần như đồng thời. Người lấy khóa lượt chấm sau thấy phiếu vừa được xác nhận, đếm đủ và tổng hợp. Worker chỉ tham gia nếu có thông báo nên không quyết định việc tổng hợp. [Hình giao dịch chấm nghiệm thu](#dm-16)

</details>

<a id="ra-12"></a>

<details>
<summary>Hình 2.12 · Phúc khảo</summary>

[![Hình 2.12 · Phúc khảo](hinh-kien-truc/ra-12.png)](hinh-kien-truc/ra-12.png)

**Giữ phạm vi xét lại.** AppealResolutionForm gọi GradeAppealManager. Luồng HTTP kiểm tra quyền, căn cứ và dữ liệu của đúng đơn rồi lưu kết quả và dấu vết cùng giao dịch. Worker thông báo cho sinh viên sau commit.

**Chỗ hay nhầm.** Cùng một đề tài có thể có phiếu gốc và phiếu xét lại. Mô hình cần bảo toàn căn cứ của từng vòng. Admin tra cứu nhật ký qua bản trả về đã che giá trị điểm theo chính sách.

</details>

<a id="ra-13"></a>

<details>
<summary>Hình 2.13 · Lên lịch trình các đợt NCKH</summary>

[![Hình 2.13 · Lên lịch trình các đợt NCKH](hinh-kien-truc/ra-13.png)](hinh-kien-truc/ra-13.png)

**Hai thời điểm.** ScheduleAndCouncilManager kiểm tra thứ tự các mốc rồi lưu ResearchPeriod và các ScheduledJob cần thiết. Lúc đến hạn, scheduler phát hiện công việc và worker áp dụng chuyển trạng thái còn hợp lệ.

**Ví dụ cổng đóng lúc 17:00.** Nếu worker chưa kịp đổi OPEN thành CLOSED tới 17:00:30, yêu cầu đến lúc 17:00:10 vẫn phải được kiểm tra theo đồng hồ máy chủ và bị từ chối nếu đã quá hạn. Job cập nhật trạng thái kết hợp với kiểm tra thời hạn tại bước nghiệp vụ.

</details>

<a id="ra-14"></a>

<details>
<summary>Hình 2.14 · Phân công hội đồng</summary>

[![Hình 2.14 · Phân công hội đồng](hinh-kien-truc/ra-14.png)](hinh-kien-truc/ra-14.png)

**Vai trò và phân công.** CouncilAssignmentForm gửi người được đề nghị, đề tài và loại hội đồng. ScheduleAndCouncilManager kiểm tra quyền và xung đột lợi ích theo quy tắc của vòng trước khi lưu CouncilAssignment. Worker có thể gửi lời mời sau commit.

**Chỗ hay nhầm.** Vai trò cho biết nhóm chức năng có thể dùng. Phân công giới hạn đề tài và vòng chấm của từng người. Vai trò trưởng khoa được kiểm tra trong ApplicationServerProcess.

</details>

<a id="ra-15"></a>

<details>
<summary>Hình 2.15 · Quản lý ca đăng ký</summary>

[![Hình 2.15 · Quản lý ca đăng ký](hinh-kien-truc/ra-15.png)](hinh-kien-truc/ra-15.png)

**Đường từ thao tác đến lịch.** RegistrationShiftManagementForm chạy ở ngữ cảnh quản trị. RegistrationShiftManager quản lý tạo, đổi hoặc hủy ca và việc theo lịch. Đến hạn, scheduler kích hoạt worker. Worker kiểm tra lại hiệu lực rồi đóng ca, chốt danh sách và lưu FacultySyncTask trong cùng giao dịch.

**Đường ra hệ thống Khoa.** Khi đóng ca, lời gọi qua IFacultyManagementSystem ghi tác vụ chuyển dữ liệu. Sau commit, FacultySyncWorker nhận tác vụ và gửi bản chụp. Cuộc gọi REST diễn ra ngoài khóa nghiệp vụ. Nếu phía Khoa đã xử lý và phản hồi mất, lần thử lại dùng nguyên payload và khóa nhận diện. Mục tiêu 5 phút cần được kiểm thử theo điều kiện kết nối của thiết kế. [Minh họa biên mạng](#da-6)

</details>

<a id="ra-16"></a>

<details>
<summary>Hình 2.16 · Đặt lịch hẹn</summary>

[![Hình 2.16 · Đặt lịch hẹn](hinh-kien-truc/ra-16.png)](hinh-kien-truc/ra-16.png)

**Yêu cầu chờ.** AppointmentBookingForm chuyển đề nghị đến AppointmentCoordinator. Luồng HTTP kiểm tra quan hệ hướng dẫn, thời gian và dữ liệu rồi lưu Appointment ở trạng thái PENDING. Worker chuyển lời mời để giảng viên phản hồi.

**Chỗ hay nhầm.** Xem giờ rảnh và gửi đề nghị chưa xác nhận giữ chỗ. Lịch nhắc chỉ được lập khi có trạng thái thích hợp ở UC 2.18.

</details>

<a id="ra-17"></a>

<details>
<summary>Hình 2.17 · Quản lý đề tài hướng dẫn</summary>

[![Hình 2.17 · Quản lý đề tài hướng dẫn](hinh-kien-truc/ra-17.png)](hinh-kien-truc/ra-17.png)

**Kiểm tra khi lưu.** TopicSupervisionForm chuyển cập nhật đến TopicCatalogManager. Luồng HTTP đọc lại quyền hướng dẫn và trạng thái đề tài trước khi chấp nhận thay đổi. Trường cốt lõi đã khóa cần được bảo vệ dù trang sửa được mở từ trước.

**Nếu thay tài liệu.** Dịch vụ tệp quét nội dung đồng bộ trước khi công nhận. Việc đối soát tệp mồ côi là khả năng kỹ thuật dùng chung khi cần, có thể nằm ngoài lát cắt quản lý đề tài.

</details>

<a id="ra-18"></a>

<details>
<summary>Hình 2.18 · Quản lý lịch hẹn</summary>

[![Hình 2.18 · Quản lý lịch hẹn](hinh-kien-truc/ra-18.png)](hinh-kien-truc/ra-18.png)

**Từ phản hồi đến việc nhắc.** AppointmentManagementForm gọi AppointmentCoordinator để xác nhận, từ chối hoặc quản lý lịch. Khi xác nhận hẹn 14:00, thiết kế có thể lập nhắc 13:30. Scheduler phát hiện đến hạn và worker kiểm tra trạng thái cùng phiên bản hiện hành.

**Khi hẹn bị hủy hoặc đổi giờ.** Job cũ có thể đã được nhận. Phải kiểm tra lại sát thời điểm áp dụng để bỏ việc sai phiên bản. Thông báo đã rời hệ thống có thể cần đính chính bằng một thông báo mới.

</details>

<a id="ra-19"></a>

<details>
<summary>Hình 2.19 · Quản lý người dùng</summary>

[![Hình 2.19 · Quản lý người dùng](hinh-kien-truc/ra-19.png)](hinh-kien-truc/ra-19.png)

**Từ tài khoản đến phiên.** UserAccountManagementForm chạy ở ngữ cảnh quản trị. UserAccountManager xác minh quyền, cập nhật Account, Role hoặc AccountRole và ghi dấu vết. Khi thay đổi đã xác nhận, phải thu hồi phiên liên quan và đóng kênh SSE không còn hiệu lực. Worker xử lý thông báo khi nghiệp vụ yêu cầu.

**Tình huống bảo vệ.** Phiên của thành viên hội đồng vừa bị thu hồi. Yêu cầu tiếp theo phải dựa trên quyền hiện hành. Với thao tác nhạy cảm đang xử lý, cần xác định ranh giới hiệu lực của lần kiểm tra quyền và lần ghi để tránh tiếp tục dựa vào quyền cũ.

</details>

<a id="ra-vong-doi"></a>

### 3.3. Giải thích các biểu đồ tổng hợp, vòng đời và bảng ánh xạ trong RA

<a id="ra-20"></a>

#### Hình 3.1.1 · Tổng quan tiến trình và luồng

[![Hình 3.1.1 · Tổng quan tiến trình và luồng](hinh-kien-truc/ra-20.png)](hinh-kien-truc/ra-20.png)

Hình tổng hợp sáu loại tiến trình và ba nhóm luồng. Đọc từ ApplicationServerProcess đến HttpRequestThread, TaskSchedulerThread và AsyncWorkerThread. Cạnh dispatches cho biết scheduler giao việc cho worker. Khi tổng hợp các lát cắt, những ca dùng cùng một đơn vị thực thi được quy về cùng vai trò trên hình. [Khung nhìn tiến trình trong DM](#dm-31)

<a id="ra-21"></a>

#### Hình 3.1.2 · Phân bổ các phần tử thiết kế tiêu biểu

[![Hình 3.1.2 · Phân bổ các phần tử thiết kế tiêu biểu](hinh-kien-truc/ra-21.png)](hinh-kien-truc/ra-21.png)

Hình minh họa cách phân bổ thể hiện bằng Composition. `ClientBrowserProcess` (`1 ◆-- 0..*` `TopicSearchForm`), `AdminBrowserProcess` (`1 ◆-- 0..*` `UserAccountManagementForm`), `ApplicationServerProcess` chứa cả Manager (`TopicCatalogManager`, `UserAccountManager`) lẫn Subsystem (`NotificationSystem`, `BackgroundJobSchedulerSystem`).

#### Ánh xạ các phần tử vào nhóm luồng

Mười một lớp điều phối chạy trong tiến trình ứng dụng, được luồng HTTP gọi cho thao tác trực tiếp. Nếu lớp dùng thể hiện chia sẻ, dữ liệu riêng từng yêu cầu cần nằm trong ngữ cảnh phù hợp. Luồng nền gọi dịch vụ nghiệp vụ theo loại việc đã nhận.

<details>
<summary>Phân bổ sáu hệ thống con, thành phần kỹ thuật và thực thể miền</summary>

**Hệ thống con**

| Subsystem | Luồng tham gia | Giải thích |
| --- | --- | --- |
| UniversityDBSystem | HTTP | Truy xuất học vụ chính thức |
| FileSecurityAndStorageSystem | HTTP; đối soát nền khi cần | Quét/lưu tệp; xử lý tệp mồ côi |
| NotificationSystem | HTTP, Worker | Tạo sự kiện, gửi thông báo |
| FacultyManagementSystem | HTTP, Worker | Quản lý và thực thi đồng bộ |
| AuditLogSystem | HTTP, Worker | Ghi audit từ request và tác vụ nền |
| BackgroundJobSchedulerSystem | HTTP, Scheduler, Worker | Đăng ký, phát hiện, thực thi/phục hồi job |

**Thành phần kỹ thuật**

| Phần tử kỹ thuật | Ngữ cảnh sử dụng |
| --- | --- |
| DBManager và các lớp DB; JPA, Hibernate, JDBC | Các nhóm luồng truy cập Persistence; context phù hợp từng transaction |
| SecurityFilterChain, AuthenticationProvider, UserDetailsService, Method Security, SecurityContextHolder | HTTP thread, theo request |
| SessionTokenStore | Quản lý phiên dùng chung trong ứng dụng |
| OutboxEvent, FacultySyncTask | HTTP/Worker; bản ghi MySQL bền vững |
| ScheduledJob | HTTP/Scheduler/Worker; bản ghi MySQL bền vững |
| Spring TaskScheduler | Scheduler |
| ScheduledJobHandler, NotificationWorker, FacultySyncWorker | Worker |
| SSE Publisher; JavaMailSender; RestClient | SSE bất đồng bộ; Email ở Worker; RestClient ở HTTP/Worker |

**Thực thể miền**

| Nhóm entity | Luồng sử dụng |
| --- | --- |
| Role, AccountRole, StudentProfile, CouncilAssignment, EvaluationRecord | HTTP |
| Account, ResearchPeriod, RegistrationShift, ResearchTopic, TopicRegistration, ProgressReport, Appointment, Notification, NotificationRecipient, AuditLog | HTTP, Worker |
| StudentPeriodMembership, GradeAppeal, AttachmentMetadata | HTTP; Worker khi nghiệp vụ/đối soát cần |
| SystemConfig, SystemErrorReport | HTTP, Scheduler, Worker theo trách nhiệm |

Một thực thể thuộc mô hình ứng dụng. Bản ghi bền vững nằm ở MySQL. Các giao dịch có thể nạp những thể hiện khác nhau của cùng một bản ghi. Persistence Context đang hoạt động phải gắn với ngữ cảnh làm việc phù hợp của từng giao dịch.

</details>

#### Khi nào các đơn vị được tạo, khi nào kết thúc?

| Đơn vị | Tạo/kích hoạt | Kết thúc |
| --- | --- | --- |
| Browser context | Mở ngữ cảnh Web | Đóng ngữ cảnh; logout chỉ thu hồi phiên |
| MySQLServerProcess | Runtime khởi động, kiểm tra ready | Dừng dịch vụ/sự cố |
| ClamAVProcess | Runtime khởi động clamd, kiểm tra ready | Dừng dịch vụ/sự cố |
| ApplicationServerProcess | Runtime khởi chạy JVM/Spring Boot | Shutdown hoặc crash |
| HttpRequestThread | Pool khởi tạo/theo nhu cầu | Pool thu hồi hoặc shutdown |
| TaskSchedulerThread | Scheduler khởi tạo/theo nhu cầu | Dừng scheduler |
| AsyncWorkerThread | Worker pool khởi tạo/theo nhu cầu | Pool thu hồi hoặc shutdown |
| BackupProcess | Lịch độc lập kích hoạt script | Hoàn thành hoặc lỗi |

Phiên đăng nhập, trang đang mở, lượt xử lý HTTP, công việc nền và tiến trình có tuổi thọ khác nhau. Một người có thể đăng xuất trong khi trang còn mở. Luồng HTTP phục vụ xong yêu cầu có thể tiếp tục xử lý yêu cầu của người khác. Ứng dụng có thể dừng trong khi một bản ghi công việc vẫn tồn tại.

<a id="ra-22"></a>

#### Hình 3.3.2 · Trình tự khởi tạo kiến trúc

[![Hình 3.3.2 · Trình tự khởi tạo kiến trúc](hinh-kien-truc/ra-22.png)](hinh-kien-truc/ra-22.png)

Runtime khởi chạy và kiểm tra sẵn sàng lần lượt `MySQLServerProcess`, `ClamAVProcess`, rồi mới khởi chạy `ApplicationServerProcess` (JVM/Spring Boot). Spring Boot kiểm tra kết nối Persistence, khởi tạo beans và cấu hình pool, tạo luồng lập lịch đầu tiên (`TaskSchedulerThread`) để quét job đến hạn/cần phục hồi, sau đó công bố `application ready` (không bắt buộc chờ mọi job chạy bù hoàn tất mới nhận request). `HttpRequestThread` và `AsyncWorkerThread` minh họa lần tạo đầu tiên trong nhánh `opt` khi pool cần luồng hoặc có công việc.

<a id="ra-23"></a>

#### Hình 3.3.3 · Biểu đồ vòng đời ngữ cảnh web và xử lý request

[![Hình 3.3.3 · Biểu đồ vòng đời ngữ cảnh web và xử lý request](hinh-kien-truc/ra-23.png)](hinh-kien-truc/ra-23.png)

Khi người dùng mở Web -&gt; tạo ngữ cảnh trình duyệt -&gt; gửi HTTP request -&gt; `ApplicationServerProcess` giao cho `HttpRequestThread` rảnh -&gt; xác thực/phân quyền -&gt; nhánh `alt` (cập nhật hợp lệ + COMMIT / truy vấn hợp lệ / lỗi từ chối hoặc rollback) -&gt; luôn `clear SecurityContext` -&gt; trả response và **trả `HttpRequestThread` về pool chứ không hủy luồng**. Nhánh `opt [Đăng xuất hoặc hết hạn phiên]` làm rõ: thu hồi phiên không đóng ngữ cảnh trình duyệt, và đóng trình duyệt không làm dừng `ApplicationServerProcess`.

<a id="ra-24"></a>

#### Hình 3.3.4 · Vòng đời công việc nền

[![Hình 3.3.4 · Vòng đời công việc nền](hinh-kien-truc/ra-24.png)](hinh-kien-truc/ra-24.png)

`loop` tuần hoàn gồm `opt [ScheduledJob đến hạn]` (`TaskSchedulerThread` tìm job -&gt; đẩy qua executor sang `AsyncWorkerThread`), sau đó `AsyncWorkerThread` nhận việc nguyên tử trên MySQL (`OutboxEvent`/`FacultySyncTask`/`ScheduledJob`). Nếu có task hợp lệ -&gt; gọi dịch vụ trong `Business Services`, kiểm tra trạng thái/`scheduleVersion` -&gt; nhánh `alt` 3 kết quả (Thành công -&gt; commit hoàn tất; Lỗi tạm thời -&gt; lưu retry và `nextRetryAt`; Hủy/lỗi thời/lỗi vĩnh viễn -&gt; ghi trạng thái cuối). Xong việc worker quay về pool.

- **Mục 3.3.5 (Dừng có kiểm soát và phục hồi sau sự cố):** Graceful shutdown ngừng nhận request/job mới, đợi tác vụ đang chạy trong giới hạn cấu hình rồi mới đóng pool và JVM. Khi crash đột ngột rồi khởi động lại (sau khi tiến trình JVM cũ đã dừng hẳn), cơ chế phục hồi khởi động đồng bộ đặt lại các bản ghi `RUNNING` dở dang hoặc `PENDING` quá hạn của cả 3 bảng kỹ thuật (`ScheduledJob` qua `executeFallbackRecovery()`, `OutboxEvent` của `NotificationSystem`, `FacultySyncTask` của `FacultyManagementSystem`). *Lưu ý phản biện:* cơ chế lease có thời hạn chỉ cần bổ sung nếu mở rộng sang nhiều instance JVM hoặc muốn tự thu hồi worker bị treo trong lúc JVM vẫn sống.

##### Ba đầu mối phục hồi sau khi khởi động lại

| Công việc | Phục hồi bởi |
| --- | --- |
| ScheduledJob | BackgroundJobSchedulerSystem.executeFallbackRecovery() |
| OutboxEvent | NotificationSystem |
| FacultySyncTask | FacultyManagementSystem |

**Tình huống hai worker cùng nhìn thấy job.** Cả hai có thể đọc thấy trạng thái PENDING. Chỉ worker đổi trạng thái sang RUNNING thành công theo điều kiện của lần nhận mới được xử lý. Nhận việc và xác nhận lịch còn hiệu lực là hai bước. Ví dụ khi đóng ca, worker cần đọc lại trạng thái và phiên bản lịch dưới khóa của ca trong cùng giao dịch cập nhật. Nếu ca đã đổi giờ, worker bỏ qua công việc cũ. [Cơ chế chạy ngầm](#dm-20)

**Tình huống worker bị gián đoạn.** Khi chỉ có một JVM và JVM cũ đã dừng hẳn, ứng dụng mới có thể phục hồi bản ghi dở. Nếu nhiều JVM chạy cùng lúc, một phiên bản mới khởi động có thể nhầm công việc của phiên bản còn sống là việc dở. Khi đó cần cơ chế quyền giữ việc có thời hạn, tín hiệu duy trì hoặc cơ chế điều phối tương đương. Trường hợp worker treo trong JVM còn sống cũng cần cách phát hiện và thu hồi.

<a id="ra-25"></a>

#### Hình 3.3.6 · Vòng đời tác vụ sao lưu

[![Hình 3.3.6 · Vòng đời tác vụ sao lưu](hinh-kien-truc/ra-25.png)](hinh-kien-truc/ra-25.png)

Lịch sao lưu độc lập kích hoạt `startBackup(type)` tạo một lượt `BackupProcess` hữu hạn -&gt; nhánh `alt` đọc MySQL/binlog hoặc đọc `File Storage` -&gt; ghi vào `Backup Storage` -&gt; nhánh `alt` báo hoàn thành hoặc báo lỗi rồi kết thúc tiến trình. Một công cụ sao lưu nhất quán có thể chạy khi ứng dụng đang phục vụ. Mục tiêu theo lịch thiết kế gồm sao lưu toàn phần CSDL lúc 02:00 mỗi ngày, chuyển binary log với chu kỳ tối đa 15 phút và sao lưu tệp với chu kỳ tối đa 24 giờ. Cần kiểm tra khả năng đọc bản sao, đo thời gian đưa nghiệp vụ trở lại hoạt động và đối soát các tham chiếu từ CSDL tới tệp. [Mục tiêu phục hồi của kiến trúc phân tán](#da)

- **Bảng 3.2.1, 3.2.2, 3.3 và 3.4:** chốt ánh xạ đầy đủ từ phần tử thiết kế và phần tử kỹ thuật sang tiến trình/luồng và cấu trúc cài đặt (`NCKH-Backend.jar`, embedded Tomcat cho `HttpRequestThread`, Spring `TaskScheduler`, `ThreadPoolTaskExecutor`, MySQL InnoDB, `clamd`, script sao lưu).

<a id="ra-cai-dat"></a>

### 3.4. Ánh xạ sang cấu trúc cài đặt

Bảng 3.4 của tài liệu RA v2.0 chỉ ra một phương án hiện thực cho mỗi vai trò. Khi trình bày, lần theo chuỗi từ đơn vị thực thi đến tài nguyên mà đơn vị đó sử dụng.

| Đơn vị thực thi | Hiện thực dự kiến |
| --- | --- |
| ClientBrowserProcess / AdminBrowserProcess | Ngữ cảnh Web Browser, HTML5/CSS3/JavaScript; tài nguyên tĩnh đóng gói trong NCKH-Backend.jar |
| ApplicationServerProcess | Một JVM Spring Boot, NCKH-Backend.jar |
| HttpRequestThread | Servlet thread pool, ví dụ embedded Tomcat nếu dùng Spring MVC |
| TaskSchedulerThread | Spring TaskScheduler, pool giới hạn |
| AsyncWorkerThread | TaskExecutor / ThreadPoolTaskExecutor; công việc bền vững tại MySQL |
| MySQLServerProcess | MySQL InnoDB; JPA/Hibernate/JDBC |
| ClamAVProcess | Dịch vụ clamd được FileSecurityAndStorageSystem gọi |
| BackupProcess | Công cụ/script độc lập được kích hoạt theo lịch |

**Cách đọc nhãn JDBC.** JDBC là API truy cập CSDL. Trên sơ đồ, nhãn này rút gọn đường gọi từ lớp Persistence qua Hibernate, DataSource và driver đến MySQL. Connector/J dùng giao thức MySQL trên kết nối mạng. Vị trí các tiến trình và đường truyền vật lý được trình bày ở [Phần 4. Kiến trúc phân tán](#da).

<a id="ra-tuong-tranh"></a>

### 3.5. Tương tranh, khóa và bảo vệ dữ liệu

**Tương tranh** xảy ra khi nhiều yêu cầu cùng tiến triển trong một khoảng thời gian và có thể xen kẽ. **Song song** xảy ra khi các yêu cầu thực sự chạy cùng lúc trên các đơn vị xử lý khác nhau. Hai lượt duyệt vẫn có thể tranh chỗ ngay cả khi CPU luân phiên chạy từng luồng.

| Cơ chế | Câu hỏi cần trả lời | Ví dụ |
| --- | --- | --- |
| **Giao dịch** | Các thay đổi nào cùng xác nhận hoặc cùng hoàn tác? | Khi duyệt, cập nhật đơn và tư cách thành viên cùng với audit và bản ghi công việc nếu nghiệp vụ yêu cầu. |
| **Khóa bi quan** | Hai quyết định xung đột phải chờ nhau ở đâu? | Hai lượt duyệt vào cùng một đề tài phải phối hợp trên tài nguyên đại diện cho chỉ tiêu. |
| **Đọc hiện hành** | Sau khi chờ khóa, quyết định dùng dữ liệu nào? | Đọc lại số thành viên đã được nhận hoặc các phiếu của đúng lượt chấm ở thời điểm ra quyết định. |
| **Ràng buộc duy nhất** | Dữ liệu nào phải bị CSDL từ chối nếu bị ghi trùng? | Một sinh viên chỉ có một tư cách thành viên trong cùng đợt qua ràng buộc trên StudentPeriodMembership. |
| **Kiểm tra phiên bản** | Bản sửa hoặc công việc còn dựa trên phiên bản hợp lệ không? | Sửa phiếu dựa trên phiên bản cũ gây xung đột. Job có phiên bản lịch cũ được bỏ qua. |

#### Ví dụ hai lượt duyệt tranh suất cuối

| Bước | Không khóa | Có khóa điều phối |
| --- | --- | --- |
| 1 | A đọc 4/5 | A khóa dòng, đọc 4/5 |
| 2 | B đọc 4/5 | B chờ khóa |
| 3 | A nhận sinh viên A, commit | A nhận sinh viên A, commit |
| 4 | B nhận sinh viên B, commit | B đọc hiện hành 5/5, từ chối |
| Kết quả | Có thể thành 6/5 | Duy trì 5/5 |

Hai đề tài khác nhau vẫn có thể duyệt cùng sinh viên, nên cần bảo vệ cả cặp **sinh viên–đợt**. Với các thao tác lấy nhiều khóa, dùng chung thứ tự được chốt trong DM, theo tài khoản sinh viên rồi tới đề tài đối với luồng xét duyệt. Thứ tự nhất quán giúp giảm nguy cơ chờ vòng. Nếu bế tắc xảy ra, việc thử lại cần một giao dịch mới với số lần giới hạn. [Hình DM 2.4.3c](#dm-15)

#### Vì sao cần đọc hiện hành trong InnoDB?

Ở mức cô lập REPEATABLE READ, các lần đọc nhất quán thông thường có thể tiếp tục dùng ảnh chụp do lần đọc nhất quán đầu tiên thiết lập. Giả sử B đã đọc 4/5. A phê duyệt một người và xác nhận. Nếu B tiếp tục lấy số thành viên từ ảnh chụp cũ sau khi chờ, quyết định vẫn có thể dựa trên 4/5. Thiết kế cần bảo đảm phép đọc dùng để xét điều kiện quan sát được trạng thái hiện hành dưới khóa phù hợp. Lấy khóa trên một bản ghi điều phối vẫn cần đi kèm việc đọc đúng dữ liệu, vì thực thể đã nạp trong Persistence Context có thể mang giá trị cũ. [Mức cô lập giao dịch của MySQL InnoDB](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html)

**Liên hệ UC 2.11.** Hội đồng có A, B, C và A đã chấm. Nếu cả B và C đều đếm từ dữ liệu còn thiếu phiếu của người kia, cả hai có thể bỏ qua tổng hợp. Khóa theo lượt chấm và đọc lại tập phiếu giúp người vào sau thấy đủ ba thành viên và chốt kết quả. Kiểm tra phiên bản phiếu giải quyết trường hợp khác là hai tab sửa cùng một phiếu. [Hình DM 2.4.3d](#dm-16)

<a id="ra-bat-dong-bo"></a>

### 3.6. Công việc bất đồng bộ bền vững và khôi phục

| Bản ghi | Mục đích | Nguồn kích hoạt |
| --- | --- | --- |
| OutboxEvent | Phân phối thông báo/sự kiện sau commit | Giao dịch nghiệp vụ |
| ScheduledJob | Mở/đóng cổng, đóng ca, nhắc hẹn | Mốc thời gian đã lưu |
| FacultySyncTask | Đồng bộ payload đã chốt với Khoa | Giao dịch đóng ca |

**Transactional Outbox.** Giả sử hệ thống gửi email “đã trúng tuyển” trước khi giao dịch duyệt được xác nhận. Nếu giao dịch hoàn tác, người nhận đã thấy kết quả sai. Nếu giao dịch xác nhận trước rồi mới ghi việc cần gửi, sự cố giữa hai bước có thể làm mất thông báo. Thiết kế ghi kết quả và OutboxEvent trong cùng giao dịch. Worker lấy sự kiện đã xác nhận, gửi và ghi kết quả hoặc lịch thử lại. [Khung nhìn động gửi thông báo](#dm-18)

**Executor và độ bền giải quyết hai việc khác nhau.** Executor cấp luồng để chạy công việc. Bản ghi trong MySQL giữ ý định qua lần dừng ứng dụng. Chuyển thao tác sang luồng khác bằng cơ chế bất đồng bộ chỉ giải quyết việc thực thi. Khi khởi động lại, worker cần bản ghi đang chờ hoặc bị gián đoạn để biết còn việc nào phải làm. [Tài liệu lập lịch và thực thi của Spring Framework](https://docs.spring.io/spring-framework/reference/integration/scheduling.html)

**Thử lại sau kết quả chưa rõ.** Khoa đã nhận và áp dụng dữ liệu cho một ca nhưng kết nối hết thời gian chờ trước khi worker nhận phản hồi. Lần thử lại dùng cùng payload và cùng mã chống trùng. Để có một tác động nghiệp vụ ở đích, hai phía cần cùng thực thi quy ước chống lặp. Nếu một worker dừng sau khi gửi và trước khi ghi kết quả, lần phục hồi vẫn có thể gửi lại. [Đồng bộ sang Khoa sau khi đóng ca](#da-6)

**SSE và phiên.** SSE đẩy thông báo từ máy chủ đến trình duyệt qua kết nối kéo dài. Các thao tác từ người dùng vẫn dùng HTTP request. Với cơ chế phục vụ bất đồng bộ phù hợp, mỗi kết nối SSE có thể được duy trì mà không giữ riêng một luồng yêu cầu cho toàn bộ tuổi thọ kết nối. Máy chủ vẫn phải quản lý kết nối, phát sự kiện và dọn khi hết hạn. Khi phiên bị thu hồi, cần vô hiệu hóa hoặc đóng kết nối đang mở. Sau gián đoạn, đường truy vấn bù giúp trình duyệt lấy các thông báo đã lưu. [Phân phối thông báo và phục hồi kết nối](#da-7)

<a id="ra-on-tap"></a>

### 3.7. Ôn tập và phản biện kiến trúc thực thi

#### Trọng tâm cần chỉ trên sơ đồ

| Trọng tâm | Mức ưu tiên | Điểm phải nói được |
| --- | --- | --- |
| Hình 3.1.1, process/thread/subsystem | Rất cao | 6 loại process, 3 loại thread, một JVM |
| Inside-Out và Outside-In | Cao | Lý do nhóm phần tử và phân luồng |
| UC 2.8, 2.11 | Rất cao | Locking, current read, unique, version, tổng hợp điểm |
| UC 2.13, 2.18 | Cao | Scheduler, kiểm tra thời gian, nhắc trước 30 phút |
| UC 2.15 | Rất cao | Đóng ca/chốt dữ liệu/tạo task cùng transaction, API Khoa sau commit |
| Outbox, idempotency | Rất cao | Durability, retry, giới hạn exactly-once |
| Mục 3.3 | Rất cao | Khởi tạo, request, job, shutdown, recovery, backup |
| Mục 3.4 | Cao | Ánh xạ Spring Boot, Tomcat, TaskScheduler, TaskExecutor, MySQL, clamd |
| CRUD thông thường | Trung bình | Giải thích lát cắt và trách nhiệm Manager |

**Trình bày khoảng một phút.**

> Nhóm dùng Inside-Out để đặt các phần tử cộng tác chặt chẽ vào cùng tiến trình ứng dụng. Từ Outside-In, nhóm nhận diện ba nguồn kích hoạt gồm yêu cầu HTTP, thời điểm đến hạn và công việc nền sẵn sàng. Vì vậy trong ứng dụng có nhóm luồng xử lý yêu cầu, nhóm lập lịch và nhóm worker.
>
> Lấy ví dụ ca đăng ký. Lúc quản trị viên đặt lịch, yêu cầu HTTP ghi ca và công việc theo lịch. Khi đến hạn, scheduler phát hiện và giao cho worker. Worker kiểm tra lại phiên bản, chốt ca và ghi tác vụ chuyển kết quả trong cùng giao dịch. Sau khi xác nhận, worker tích hợp mới gọi Khoa. Nếu mất mạng, hệ thống còn bản chụp và thông tin để thử lại.
>
> Khi xem hình tổng thể, em chỉ ra được lớp nào chạy trong ngữ cảnh nào. Khi xem hình động, em chỉ ra được mốc chốt dữ liệu, thời điểm luồng quay về pool và cách xử lý công việc còn dở khi khởi động lại.

#### Các điểm cần giải thích khi hội đồng hỏi thêm

| Vấn đề | Hướng giải thích / cải thiện |
| --- | --- |
| JDBC là “giao thức” | JDBC là API truy cập CSDL. Connector/J sử dụng giao thức MySQL. |
| Hai BrowserProcess | Hai ngữ cảnh Web có trách nhiệm khác nhau. Quyền được kiểm tra ở máy chủ. |
| Quét tệp đồng bộ 50 MB | Cần timeout, giới hạn tải đồng thời và kiểm thử. |
| Transaction với kho tệp | DB rollback không tự rollback tệp ngoài DB; cần đối soát/tệp tạm. |
| Đồng bộ trong 5 phút | Mục tiêu phải kiểm thử; API Khoa lỗi kéo dài có thể không đạt. |
| IdempotencyKey | API Khoa cần hỗ trợ nhận diện lặp hoặc giải pháp tương đương. |
| Exactly-once | Nếu worker gửi xong và dừng trước khi lưu kết quả, lần thử lại có thể gửi lặp. Cần phối hợp chống trùng với bên nhận. |
| Khôi phục RUNNING | Chỉ đặt lại theo giả định JVM cũ đã dừng; mở rộng cần cơ chế phối hợp. |
| Dùng chung Worker Pool | Email/API chậm có thể trì hoãn job; cân nhắc ưu tiên, timeout, tách pool khi cần. |
| Shutdown/recovery | Có đặc tả bằng văn bản. Nếu cần minh họa thêm, tách thời điểm ngừng nhận yêu cầu, ngừng nhận việc và hoàn tất lượt đang xử lý. |
| Backup/RPO/RTO | Đo bằng diễn tập phục hồi và kiểm tra lại sự nhất quán giữa bản ghi và tệp. |
| Thông số pool | Xác định từ kiểm thử tải, đo thời gian chờ trong hàng đợi và chờ kết nối. |

<a id="ra-phan-bien"></a>

#### 25 câu hỏi phản biện theo cẩm nang

Tự trả lời mỗi câu trong khoảng 30–60 giây. Nêu lý do thiết kế, chỉ vào một hình và đưa một ví dụ trước khi mở phần trả lời.

<details>
<summary>Câu 01. Tài liệu kiến trúc thực thi giải quyết vấn đề gì?</summary>

Xác định process/thread, phân bổ phần tử thiết kế, sự cộng tác, tương tranh, vòng đời và ánh xạ cài đặt. Nó chuyển thiết kế logic thành góc nhìn hệ thống khi chạy.

</details>

<details>
<summary>Câu 02. Tại sao nhóm chọn sáu loại process?</summary>

Hai ngữ cảnh trình duyệt, một tiến trình ứng dụng, ba loại tiến trình hỗ trợ MySQL, ClamAV và Backup. Đây là số loại trong mô hình, không phải số OS process tại mọi thời điểm.

</details>

<details>
<summary>Câu 03. Tại sao không tạo process cho từng ca sử dụng?</summary>

Các UC dùng chung thành phần, dữ liệu và transaction. Tách process làm tăng giao tiếp qua mạng và quản lý lỗi/tài nguyên. Một JVM đa luồng đủ cho phương án cơ sở. Cần kiểm thử để xác minh.

</details>

<details>
<summary>Câu 04. Tại sao sáu subsystem không tương ứng sáu process?</summary>

Subsystem phân chia trách nhiệm logic. Process phân chia ngữ cảnh thực thi. Nhiều subsystem có thể cùng chạy trong một JVM.

</details>

<details>
<summary>Câu 05. Tại sao tách ClientBrowserProcess và AdminBrowserProcess?</summary>

Hai tên biểu diễn hai ngữ cảnh Web và phạm vi giao diện. Kiểm tra quyền theo vai trò và đối tượng thực hiện ở backend.

</details>

<details>
<summary>Câu 06. Tại sao cần ba loại thread?</summary>

HTTP xử lý request, Scheduler phát hiện công việc đến hạn, Worker xử lý nền. Phân chia theo nguồn kích thích và tính chất công việc, tránh tạo luồng riêng cho mỗi UC.

</details>

<details>
<summary>Câu 07. Scheduler khác Worker thế nào?</summary>

Scheduler xác định khi nào chạy và kích hoạt; Worker thực hiện nghiệp vụ hoặc I/O. Tách hai trách nhiệm để scheduler không bị giữ bởi công việc dài.

</details>

<details>
<summary>Câu 08. Một HTTP request có tạo một thread mới không?</summary>

Không nhất thiết. Pool cấp luồng đang rảnh hoặc tạo thêm theo cấu hình. Khi xong, thread thường trở về pool để dùng lại.

</details>

<details>
<summary>Câu 09. Vì sao quét ClamAV đồng bộ nhưng gửi email bất đồng bộ?</summary>

Kết quả quét quyết định tệp có được chấp nhận. Email là hậu xử lý. Chỉ xác nhận tệp khi an toàn và transaction commit. Không cần đợi email.

</details>

<details>
<summary>Câu 10. Vì sao gửi thông báo bất đồng bộ vẫn cần OutboxEvent?</summary>

Cơ chế thực thi bất đồng bộ cấp luồng khác cho tác vụ. OutboxEvent đã xác nhận trong MySQL giữ việc cần gửi qua sự cố để ứng dụng có thể phục hồi và thử lại.

</details>

<details>
<summary>Câu 11. Tại sao phải commit trước khi gửi thông báo?</summary>

Để thông báo phản ánh trạng thái nghiệp vụ đã được xác nhận. Nếu transaction rollback thì event tương ứng không được phát hành.

</details>

<details>
<summary>Câu 12. Transaction có đủ để tránh vượt chỉ tiêu không?</summary>

Cần khóa điều phối hoặc thao tác cập nhật nguyên tử kèm phép đọc hiện hành. Mọi đường thay đổi chỉ tiêu phải giữ cùng giao thức để hai giao dịch không cùng dùng một suất.

</details>

<details>
<summary>Câu 13. Tại sao khóa theo thứ tự cố định?</summary>

Giảm nguy cơ deadlock do các transaction giữ nhiều khóa theo thứ tự khác nhau. Không loại bỏ mọi deadlock, vẫn cần chính sách xử lý khi xảy ra.

</details>

<details>
<summary>Câu 14. Tại sao phải đọc hiện hành dưới khóa?</summary>

REPEATABLE READ có thể duy trì snapshot cũ. Sau khi chờ khóa, cần dữ liệu mới nhất để ra quyết định. Phải tránh sử dụng entity cũ trong Persistence Context.

</details>

<details>
<summary>Câu 15. StudentPeriodMembership giải quyết vấn đề gì?</summary>

Ràng buộc unique theo sinh viên và đợt NCKH ngăn sinh viên được chính thức nhận vào nhiều đề tài trong cùng một đợt. Khác với kiểm soát tổng chỉ tiêu từng đề tài.

</details>

<details>
<summary>Câu 16. Hệ thống tổng hợp điểm đồng thời như thế nào?</summary>

Mỗi thành viên lưu đầu điểm độc lập, kiểm tra phân công, khóa điều phối, kiểm tra version và đọc đầu điểm hiện hành. Chỉ tổng hợp khi đủ 100% thành viên được phân công đã chấm.

</details>

<details>
<summary>Câu 17. Tại sao không chỉ dựa vào OPEN do Scheduler cập nhật?</summary>

Scheduler có thể chạy trễ. HTTP thread vẫn kiểm tra hạn theo đồng hồ máy chủ, nên không chấp nhận request quá hạn dù trạng thái chưa cập nhật.

</details>

<details>
<summary>Câu 18. Tại sao tạo FacultySyncTask cùng transaction đóng ca?</summary>

Để ca đóng và danh sách chốt không bị tách khỏi công việc đồng bộ. Nếu commit thì cả dữ liệu lẫn task tồn tại. Sau commit mới gọi API Khoa.

</details>

<details>
<summary>Câu 19. IdempotencyKey dùng để làm gì?</summary>

Mã nhận diện cùng một ý định gửi. Khi thử lại, dùng cùng mã và bản chụp. Phía nhận cần dùng mã để nhận diện và xử lý yêu cầu lặp theo hợp đồng.

</details>

<details>
<summary>Câu 20. Nếu worker crash lúc đang gửi dữ liệu thì sao?</summary>

Công việc vẫn nằm trong MySQL. Khi JVM cũ đã dừng hẳn và ứng dụng khởi động lại, recovery phục hồi việc chưa xong, kết hợp idempotency vì không chắc phía nhận đã xử lý hay chưa.

</details>

<details>
<summary>Câu 21. Tại sao chưa cần lease ở phương án cơ sở?</summary>

Một JVM, khi JVM cũ thực sự dừng thì worker cũ không còn chạy. Nếu mở rộng nhiều instance hoặc cần thu hồi worker treo trong JVM đang chạy, cần lease/heartbeat hoặc giải pháp tương đương.

</details>

<details>
<summary>Câu 22. Tại sao BackupProcess độc lập với JVM?</summary>

Sao lưu không phụ thuộc vòng đời ứng dụng nghiệp vụ. Có thể thực hiện khi backend dừng nếu nguồn dữ liệu còn truy cập được. Mỗi lần chạy có điểm đầu và cuối.

</details>

<details>
<summary>Câu 23. Tại sao không chia sẻ EntityManager giữa các thread?</summary>

Persistence Context đang hoạt động chứa trạng thái gắn với transaction, không thiết kế để nhiều thread tùy ý dùng đồng thời. Mỗi transaction cần context phù hợp.

</details>

<details>
<summary>Câu 24. Khi Admin khóa tài khoản, tại sao phải đóng SSE?</summary>

Thu hồi token ngăn request tiếp theo nhưng SSE đã mở có thể vẫn tồn tại. Cần đóng/vô hiệu hóa kết nối đang mở để không tiếp tục phát dữ liệu trái quyền.

</details>

<details>
<summary>Câu 25. Kiến trúc thực thi khác kiến trúc phân tán thế nào?</summary>

RA giải thích phần tử chạy trong ngữ cảnh nào, ai kích hoạt và công việc có vòng đời ra sao. DA phân bổ các đơn vị đó lên nút, môi trường triển khai và xác định đường truyền.

</details>

#### Tự kiểm tra trước khi bảo vệ

- Vẽ sáu loại tiến trình và ba nhóm luồng. Chỉ vào đường giao việc từ scheduler sang worker.
- Diễn lại hai yêu cầu tranh suất cuối hoặc hai phiếu chấm cuối. Chỉ ra khóa nào được giữ và lần đọc nào thấy dữ liệu đã thay đổi.
- Nêu rõ các thay đổi cùng commit khi đóng ca, việc gì chạy sau commit và cách xử lý nếu Khoa đã ghi dữ liệu nhưng bên gửi mất phản hồi.
- Giải thích điều xảy ra khi ứng dụng khởi động lại với một việc đang RUNNING. Với mục tiêu phục hồi, nêu phép đo cần thực hiện trước khi kết luận.

<a id="da"></a>

## Phần 4. Tài liệu mô tả kiến trúc phân tán (DA)

### 4.1. Vì sao phân bổ các tiến trình lên các nút như vậy? (Hình 2.1 và Bảng 2.1)

<a id="da-1"></a>

#### Hình 2.1 · Biểu đồ mô hình triển khai

[![Hình 2.1 · Biểu đồ mô hình triển khai](hinh-kien-truc/da-1.png)](hinh-kien-truc/da-1.png)

Hệ thống chọn mẫu **Web Application Architecture (Thin Client - Fat Server)** với **3 cấp triển khai vật lý/logic** (Trình duyệt - Máy chủ ứng dụng - Máy chủ dữ liệu/sao lưu) trong khi vẫn bảo toàn nguyên vẹn **4 tầng logic** (`Presentation`, `Application`, `Business Services`, `Middleware`). Tài liệu DA bản mới nhất (v2.0) trình bày cấu hình nút và phân bổ tiến trình bằng danh sách ngắn gọn theo mẫu `Eg_10` (Mục `2.1.2`, `2.1.3`) kết hợp `Bảng 2.1` (đặc tả 11 kết nối truyền thông giữa các nút). Hình `2.1` của DA đã được thống nhất hoàn toàn với Hình `5.1` của DM. Bảy quyết định phân bổ cốt lõi và lý do:

1. **Đóng gói HTML5/CSS3/JS tĩnh trong `NCKH-Backend.jar`, không bố trí máy chủ Frontend riêng:**
    - Trình duyệt (`Client Node` và `Administrator Workstation Node`) tải trực tiếp tài nguyên tĩnh từ `Application Server Node` qua HTTPS và gọi HTTP API trên **cùng origin**.
    - Lợi ích: bỏ được cấu hình CORS phức tạp, cookie phiên `SameSite` an toàn hơn, chỉ cần đóng gói và triển khai một artifact duy nhất (`NCKH-Backend.jar` trong Docker) giúp đạt mục tiêu triển khai Docker `<= 30 phút` (NFR 6) và giảm chi phí vận hành. Toàn bộ logic nghiệp vụ, RBAC và giao dịch vẫn tập trung ở server (Thin Client).
2. **Tập trung 1 `ApplicationServerProcess` (chứa đủ 11 Manager, 6 Subsystem, Domain, Persistence) trên `Application Server Node`:**
    - Giữ tất cả lớp cộng tác trong 1 JVM loại bỏ lời gọi mạng nội bộ giữa các tầng nghiệp vụ và giữ được giao dịch cục bộ ACID trên MySQL. Không ánh xạ Repository hay Entity thành tiến trình trên máy chủ CSDL, và không phân bổ các nhóm luồng (`HttpRequestThread`, `TaskSchedulerThread`, `AsyncWorkerThread`) sang nút độc lập vì luồng thuộc không gian địa chỉ của tiến trình cha.
3. **Đặt `Malware Scanner Node (ClamAVProcess)` và `File Storage Node (Attachment volume)` cùng phân vùng `Application Server Node`:**
    - Quét mã độc chạy đồng bộ trong `HttpRequestThread` cho tệp tới `50 MB`. Đặt `clamd` trong mạng container riêng ngay cạnh ứng dụng giúp giảm độ trễ truyền stream tệp qua mạng, hỗ trợ hướng tới mục tiêu P95 tải tệp `50 MB < 10 giây`.
    - `File Storage Node` là persistent volume gắn cục bộ (truy cập bằng `File I/O`, không mở ra Internet, không cấp URL công khai), đáp ứng dung lượng `>= 100 GB/năm học` và bảo mật quyền đối tượng.
4. **Tách `Internal Database Node` (lồng hộp con `<<executionEnvironment>> MySQL 8.x InnoDB` chứa `MySQLServerProcess`) ra nút riêng trong mạng nội bộ (LAN riêng):**
    - Tách tài nguyên CPU/RAM/Disk I/O của MySQL InnoDB khỏi JVM ứng dụng và `clamd`, ngăn tranh chấp bộ nhớ và bảo vệ CSDL không phơi bày ra Internet (chỉ nhận `JDBC / TCP` từ `Application Server Node` và `DB backup / restore` từ máy sao lưu). Volume dữ liệu và binary log độc lập với vòng đời container.
5. **Tách `Independent Backup Host (Separate Fault Domain)` gồm `Backup Execution Environment` và `Backup Storage Node`:**
    - Nếu lưu bản sao ngay trên cùng máy/ổ đĩa của MySQL hoặc `File Storage Node`, khi cháy ổ đĩa hoặc hỏng máy chủ chính (Sự cố Loại 2) sẽ mất luôn bản sao.
    - Tách thành miền sự cố độc lập là điều kiện tiên quyết để đáp ứng cam kết NFR 4: Sự cố Loại 2 đạt DB `RPO <= 15 phút`, Tệp `RPO <= 24 giờ`, `RTO <= 2 giờ`.
6. **Đặt 4 dịch vụ bên ngoài thành 4 `<<external system>>` ngoài biên kiểm soát:**
    - `University DB System Node` (REST API mock chỉ đọc học vụ, không xác thực đăng nhập), `Faculty Management System Node` (REST mock đề xuất có kiểm tra `idempotencyKey`), `Mail Server Node` (SMTP/TLS), và `Malware Signature Feed` (chỉ nối với `Malware Scanner Node` để cập nhật chữ ký hằng ngày).
    - Giao tiếp chậm hoặc dễ gián đoạn (Khoa, Mail) đẩy sang `AsyncWorkerThread` để không kéo chậm thời gian đáp ứng HTTP của người dùng.
7. **Phân biệt nút kiến trúc với môi trường Docker khi chạy bài tập lớn:**
    - Trên môi trường phát triển/demo bài tập lớn, các container Docker (App, MySQL, ClamAV, mock services) có thể chạy chung trên một máy tính để kiểm thử chức năng. Nhóm ghi rõ trong tài liệu: cấu hình chạy chung trên 1 máy chỉ phục vụ kiểm thử chức năng, không dùng để chứng minh khả năng chịu lỗi mất máy/ổ đĩa của miền sự cố độc lập.

### 4.2. Áp dụng cơ chế phân tán và giải thích Hình 2.2, 2.3a, 2.3b (Bảng 2.2)

Mục `2.2` của DA dẫn chiếu trực tiếp về đặc tả mẫu thiết kế cơ chế Phân tán tại Mục `2.4.8` của DM, rồi ánh xạ 5 nhóm cơ chế liên quan đến phân tán trong `Bảng 2.2` (Phân tán client/server, Tích hợp ngoài, Dữ liệu phân tán, Giao tiếp bất đồng bộ, Thực thi theo lịch) sang cấu trúc tầng và gói cụ thể.

**Vì sao chọn HTTP/JSON + Fetch API + SSE thay vì Java RMI hay Service Registry?**

- Mẫu IBM Payroll dùng `java.rmi` (`RemoteService`, `UnicastRemoteObject`, `java.io.Serializable`) vì là ứng dụng desktop Java-to-Java. Hệ thống NCKH là ứng dụng Web chạy trên trình duyệt (HTML5/CSS3/JS trên Chrome, Edge, Firefox, Safari), nên sử dụng giao thức chuẩn Web: **HTTPS/TLS 1.3 + JSON (Spring Web MVC + Jackson) + `multipart/form-data` + SSE (`EventSource`)**.
- Các giao tiếp bên trong `ApplicationServerProcess` là lời gọi phương thức Java trực tiếp, không cần RMI. Chỉ có một ứng dụng backend nên địa chỉ dịch vụ lấy từ cấu hình triển khai, không cần `ServiceRegistry`.
- Ánh xạ DTO tại biên (`Web API`), không tuần tự hóa trực tiếp mọi JPA Entity ra JSON để tránh rò rỉ dữ liệu nhạy cảm (`passwordHash`, điểm chưa công bố) và tránh lỗi lazy-loading vòng tròn của Hibernate.

**Lý do bổ sung 2 gói mới ở DA (Hình 2.2, 2.3a, 2.3b)**

1. **`Application::Web API`**: tiếp nhận HTTP request, ánh xạ DTO Web, kiểm tra đầu vào/CSRF ở biên và chuyển tiếp tới đúng 1 trong 6 gói hoạt động. Không chứa logic nghiệp vụ cốt lõi, không phải subsystem hay process mới.
2. **`Middleware::Web Transport & JSON`**: đóng gói Spring Web MVC, Jackson (JSON), xử lý `multipart/form-data` và SSE (`SseEmitter`).

Giải thích từng hình cấu trúc trong DA

<a id="da-2"></a>

#### Hình 2.2 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc

[![Hình 2.2 · Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc](hinh-kien-truc/da-2.png)](hinh-kien-truc/da-2.png)

tách rõ 2 hộp `Client Side` (`Presentation: HTML/CSS/JavaScript`) và `Server Side` (`Application`, `Business Services`, `Middleware`). Mũi tên `Presentation ..> Application` nay mang nhãn **`HTTP API contract`** (trình duyệt gọi qua mạng, không import class Java). Mũi tên `Application ..> Middleware` mở rộng nhãn thành **`Web / Security / Transaction`** (thêm phần Web Transport &amp; JSON cho gói `Web API`).

<a id="da-3"></a>

#### Hình 2.3a · Các gói chính và điểm giao tiếp Web API

[![Hình 2.3a · Các gói chính và điểm giao tiếp Web API](hinh-kien-truc/da-3.png)](hinh-kien-truc/da-3.png)

`Presentation (HTML/CSS/JS)` chỉ nối vào `Application::Web API` (`HTTP API contract`); `Web API` phân phối xuống đúng 6 gói hoạt động (`User Activities` đến `Admin Activities`); khung `Application` nối vào `ExternalSystemInterfaces`, `Persistence`, `Domain` trong `Business Services`, và `Persistence` nối vào `Domain`.

<a id="da-4"></a>

#### Hình 2.3b · Phụ thuộc gói hỗ trợ cơ chế phân tán

[![Hình 2.3b · Phụ thuộc gói hỗ trợ cơ chế phân tán](hinh-kien-truc/da-4.png)](hinh-kien-truc/da-4.png)

- `Application` (khung tầng) -&gt; `ORM & RDBMS Driver` (`transaction support` cho `@Transactional`).
- `User Activities` -&gt; `Security Framework` (chỉ xác thực nội bộ bằng `AuthenticationProvider` + `BCrypt`, **không nối vào `HTTP & Mail Client`** theo `R-01`).
- `Web API` -&gt; `Security Framework` và `Web Transport & JSON`.
- `Persistence` -&gt; `ORM & RDBMS Driver`.
- `AuditLogSystem` -&gt; `Security Framework`.
- `FileSecurityAndStorageSystem` -&gt; `Security Framework` và `File Storage & Malware Scanner Engine`.
- `NotificationSystem` -&gt; `Web Transport & JSON` (nhãn `SSE`), `Scheduler & Async Execution Engine`, và `HTTP & Mail Client`.
- `BackgroundJobSchedulerSystem` -&gt; `Scheduler & Async Execution Engine`.
- `FacultyManagementSystem` -&gt; `Scheduler & Async Execution Engine` và `HTTP & Mail Client`.
- `UniversityDBSystem` -&gt; `HTTP & Mail Client`.

### 4.3. Giải thích 3 biểu đồ động cơ chế phân tán (Mục 2.2.3)

<a id="da-5"></a>

#### Hình 2.2.3.1 · Xác thực đăng nhập qua Web API

[![Hình 2.2.3.1 · Xác thực đăng nhập qua Web API](hinh-kien-truc/da-5.png)](hinh-kien-truc/da-5.png)

- Khác với DM 2.4.1b ở chỗ làm rõ biên mạng và lớp biên `HttpAuthEndpoint (Web API)`: `:SignInForm (HTML/JS)` gọi `fetch POST /api/auth/login (HTTPS/JSON)` qua mạng tới `:HttpAuthEndpoint`, rồi mới gọi nội bộ `:AuthenticationManager.login(username, password)`.
- Khung `Application Server` bọc toàn bộ các thành phần chạy trong JVM (`HttpAuthEndpoint`, `AuthenticationManager`, `AuthenticationProvider`, `UserDB`, `SessionTokenStore`, `IAuditLogSystem`), còn `:SignInForm` và `:MySQLServerProcess` nằm ngoài khung để thấy rõ ranh giới tiến trình và đường truyền mạng.
- Ba nhánh `alt` lồng nhau kiểm soát chặt: (1) đang khóa tạm -&gt; ghi audit `REQUIRES_NEW`, trả `HTTP 401 JSON generic error`; (2) xác thực thất bại -&gt; tách nhánh tài khoản tồn tại (`saveLoginAttemptState` trong `REQUIRES_NEW`, khóa 30 phút nếu đủ 5 lần/5 phút) vs tài khoản không tồn tại (`incrementIpUsernameWindowCounter` + `UNAUTHENTICATED`), cả hai trả cùng `HTTP 401 JSON generic error`; (3) thành công -&gt; kiểm tra trạng thái tài khoản, reset bộ đếm, cấp `opaqueToken` qua `HTTP 200 JSON + Set-Cookie (Secure, HttpOnly, SameSite)` (JS không lưu token trong `localStorage`, các request thay đổi dữ liệu bảo vệ bằng CSRF).

<a id="da-6"></a>

#### Hình 2.2.3.2 · Đồng bộ dữ liệu sang Khoa sau khi đóng ca

[![Hình 2.2.3.2 · Đồng bộ dữ liệu sang Khoa sau khi đóng ca](hinh-kien-truc/da-6.png)](hinh-kien-truc/da-6.png)

- Tách rõ 3 vùng triển khai: hộp `Application Server` (`:ScheduledJobHandler`, `faculty : IFacultyManagementSystem`, `:FacultySyncWorker`), cơ sở dữ liệu `:MySQLServerProcess`, và dịch vụ ngoài `:Faculty REST mock`.
- Giai đoạn đóng ca (`1` -&gt; `1.2`) chốt snapshot và lưu `FacultySyncTask` trong cùng giao dịch MySQL. Nhánh `alt` đảm bảo nếu giao dịch đóng ca rollback thì không phát sinh tác vụ nào.
- Nếu commit thành công, mảnh `loop [Due task / eligible retry]` cho thấy `:FacultySyncWorker` nhận việc nguyên tử (`atomicClaim` chuyển trạng thái `PENDING -> RUNNING`), gọi `POST /faculty/sync (approvedPayload, idempotencyKey)` ra ngoài mạng **không giữ khóa nghiệp vụ**, và xử lý 3 nhánh phản hồi (`200 OK` -&gt; `COMPLETED`; lỗi mạng, timeout, `5xx`, `408`, `429` có tôn trọng `Retry-After` -&gt; cập nhật `retryCount`/`nextRetryAt`; lỗi hợp đồng/dữ liệu `400`, `404`, `422` hoặc vượt ngưỡng retry -&gt; `FAILED_INTERVENTION_REQUIRED`).

<a id="da-7"></a>

#### Hình 2.2.3.3 · Phân phối thông báo và khôi phục kết nối SSE

[![Hình 2.2.3.3 · Phân phối thông báo và khôi phục kết nối SSE](hinh-kien-truc/da-7.png)](hinh-kien-truc/da-7.png)

- Gồm 3 phần rõ rệt:
    - *Thiết lập kênh SSE:* `:Browser (HTML/JS)` gọi `EventSource GET /api/notifications/stream (HTTPS / cookie)`. `:HTTP Endpoint` kiểm tra phiên; dùng mảnh **`break [Invalid session]`** trả `HTTP 401 Reject connection` và kết thúc ngay nếu phiên không hợp lệ; nếu hợp lệ thì đăng ký kết nối trên `:SSE Publisher`.
    - *Phát thông báo qua Outbox:* `:NotificationClient` gọi `sendUserNotification` -&gt; stage `Notification`/`NotificationRecipient`/`OutboxEvent` trong TX. Chỉ khi commit, `:NotificationWorker` mới nhận việc nguyên tử, kiểm tra chưa thu hồi -&gt; đẩy qua `:SSE Publisher` (`opt [Web channel and valid session]`) và/hoặc `:Mail Server` (`opt [Email channel]`, SMTP/TLS) -&gt; ghi `deliveryStatus` / retry.
    - *Khôi phục khi rớt mạng (`opt [SSE disconnected; valid session]`):* trình duyệt tự `Reconnect EventSource`, đồng thời gọi `Fetch API` truy xuất các thông báo bị lỡ từ CSDL bền vững và khử trùng trên giao diện theo `notificationId`.

### 4.4. Đồng bộ dữ liệu, chế độ lỗi, mục tiêu phục hồi và giới hạn mở rộng (Mục 2.2.4 và Bảng 2.3)

- **Chế độ lỗi (Bảng 2.3 trong DA v2.0):** Thiết kế ứng xử tường minh với 9 tình huống lỗi (mất mạng trình duyệt -&gt; tra cứu lại + idempotency + SSE reconnect đọc bù; lỗi MySQL/App -&gt; không xác nhận khi chưa commit, phục hồi khi restart; lỗi API Trường -&gt; giữ nguyên hồ sơ cục bộ, không ảnh hưởng đăng nhập; lỗi API Khoa/SMTP -&gt; lưu trạng thái và retry ngoài khóa nghiệp vụ; lỗi ClamAV -&gt; **fail closed** không phát hành tệp; mất dữ liệu chính -&gt; khôi phục từ `Backup Storage Node` độc lập và đối soát; thu hồi/hết phiên -&gt; HTTP 401 + chủ động đóng `SseEmitter`; thiếu quyền -&gt; HTTP 403; sai dữ liệu/CSRF -&gt; từ chối phía server, không tin validation JS).
- **Khả năng sẵn sàng, phục hồi và yêu cầu kiểm chứng (Mục 2.2.4):** Các chỉ tiêu như uptime `>= 99,5%/tháng` (xét đồng thời ngân sách bảo trì `<= 4 giờ/tháng`), 500 CCU, P95 `< 1.5s` / `< 2.0s` / `< 10s`, SSE `< 1s`, 100 giao dịch đăng ký/phút, RPO/RTO (Loại 1 `RPO = 0`; Loại 2 DB `RPO <= 15 phút`, tệp `RPO <= 24 giờ`, `RTO <= 2 giờ`) và triển khai Docker 30 phút là *mục tiêu cần đo đạc bằng kiểm thử tải và diễn tập restore*, không suy diễn rằng chọn Spring Boot + Docker là tự động đạt. Ví dụ: tải tệp `50 MB` trong `< 10 giây` đòi hỏi tối thiểu `40 Mbit/s` băng thông payload chưa tính overhead HTTPS và thời gian quét ClamAV.
- **Giới hạn cấu hình cơ sở khi mở rộng ngang (Scale-out, Mục 2.1.3 &amp; 2.2.4):** Phương án cơ sở là 1 JVM + 1 MySQL (dự phòng bằng backup/restore, chưa phải High Availability chủ động). Nếu tương lai cần chạy nhiều instance `ApplicationServerProcess` sau Load Balancer, cần thiết kế lại 4 điểm: lưu phiên tập trung dùng chung giữa các node, cơ chế fan-out SSE (như Redis Pub/Sub), khóa phân tán/lease có thời hạn cho scheduler và worker để tránh 2 node chạy trùng job, và chia sẻ kho tệp (NFS/Object Storage thay cho volume gắn cục bộ 1 máy).

<a id="bao-ve"></a>

## Phần 5. Kịch bản liên thông 4 tài liệu, Câu hỏi phản biện và Lưu ý trước giờ bảo vệ

### 5.1. Kịch bản minh họa liên thông 4 tài liệu: Tự động đóng ca đăng ký và đồng bộ Khoa

Phần trình bày 15 phút dành cho một người, tập trung vào kết quả đã hoàn thành trong từng tài liệu và các bảng, hình minh họa. [Kịch bản bảo vệ 15 phút](KICH-BAN-BAO-VE-KIEN-TRUC-15-PHUT.md)

Khi giảng viên yêu cầu chứng minh 4 tài liệu khớp nhau, có thể trình bày một kịch bản xuyên suốt:

1. **Ở IDE (Phần tử thiết kế):** Quản trị viên thao tác trên `RegistrationShiftManagementForm` (`Presentation`) -&gt; `RegistrationShiftManager` (`Application::Admin Activities`) gọi `IBackgroundJobSchedulerSystem.scheduleShiftJobs(shift)` (`ExternalSystemInterfaces`) và `IAuditLogSystem.recordImmutableLog(event)`. Khi ca kết thúc, `BackgroundJobSchedulerSystem` gọi `IFacultyManagementSystem.exportApprovedTopicsAndGroups(shift, topics)` để lưu `FacultySyncTask`.
2. **Ở DM (Cơ chế thiết kế):** Áp dụng đồng thời 6 cơ chế: Phân tán (`2.4.8`, request HTTPS/JSON qua `WebApiEndpoint` + `RequestDTO`/`ResponseDTO`), Bảo mật (`2.4.1`, `@PreAuthorize` quyền Admin + phiên MySQL), Lưu trữ &amp; Giao dịch (`2.4.2` &amp; `2.4.3`, lưu ca + `ScheduledJob` trong cùng TX), Tiến trình chạy ngầm (`2.4.5`, kiểm tra `scheduleVersion` dưới khóa tránh race condition với thao tác hủy ca), Ghi nhật ký (`2.4.7`, `REQUIRED` cùng TX đóng ca), và Giao tiếp hệ thống ngoài (`2.4.6`, chốt `approvedPayload` + `idempotencyKey`, đẩy bất đồng bộ kèm backoff retry).
3. **Ở RA (Kiến trúc thực thi):** Admin thao tác trên `AdminBrowserProcess` -&gt; `HttpRequestThread` lưu ca và `ScheduledJob`. Đến giờ đóng ca, `TaskSchedulerThread` quét `ScheduledJob` đến hạn và `dispatches` sang `AsyncWorkerThread`. `AsyncWorkerThread` thực thi `ScheduledJobHandler` (chốt danh sách + lưu `FacultySyncTask` trong 1 TX MySQL), sau commit `FacultySyncWorker` gọi API Khoa ngoài khóa nghiệp vụ.
4. **Ở DA (Kiến trúc phân tán):** `Administrator Workstation Node` gửi `HTTPS/JSON` tới `Application Server Node` (`NCKH-Backend.jar`), ứng dụng ghi `MySQLServerProcess` trên `Internal Database Node` qua mạng riêng `JDBC/TCP`, sau đó worker gửi `REST/HTTPS` tới `Faculty Management System Node` và đẩy thông báo qua `SSE` / `Mail Server Node (SMTP/TLS)`.

### 5.2. Bộ câu hỏi phản biện trọng tâm và hướng trả lời

Công thức trả lời ngắn gọn khi bảo vệ: **Nêu vấn đề cần giải quyết -&gt; Lý do chọn thiết kế -&gt; Thành phần đảm nhận -&gt; Ví dụ cụ thể -&gt; Thừa nhận rõ giới hạn kỹ thuật.**

**Hỏi (IDE): Tại sao trên 6 biểu đồ bối cảnh hệ thống con đều để lực lượng `0..1` ở cả hai đầu nối giữa `<<control>>` và `<<Interface>>`?**

**Trả lời.** Mô hình bối cảnh ghi 0..1 ở hai đầu để mô tả liên kết tùy chọn. Ví dụ, TopicCatalogManager có thể tra cứu đề tài mà không cần yêu cầu gửi thông báo. Nếu được hỏi về nhiều lời gọi cùng lúc, giải thích bằng nhóm luồng HTTP và các thể hiện dùng chung trong Hình 3.1.1 của RA.

**Hỏi (IDE/RA/DA): Vì sao trên biểu đồ bối cảnh hệ thống con (IDE `2.1.1` đến `2.6.1`) và mô hình tiến trình (RA) ghi `<<subsystem proxy>>`, còn trên biểu đồ gói (IDE `6.1`, DM `3.2`, DA `2.3b`) ghi `<<subsystem>>`?**

**Trả lời.** Nhóm tuân theo đúng chuẩn ký hiệu của IBM RUP (`Eg_07` và `Eg_09`). Khi biểu diễn hệ thống con như một **lớp đại diện nhận lời gọi** bên trong biểu đồ lớp bối cảnh hoặc được phân bổ vào tiến trình (`ApplicationServerProcess`), dùng stereotype `<<subsystem proxy>>`. Khi biểu diễn hệ thống con như một **gói đóng gói kiến trúc** trong biểu đồ phụ thuộc gói, dùng stereotype `<<subsystem>>`.

**Hỏi (IDE): Tại sao `UniversityDBSystem` không nối vào `Persistence` trên Hình 6.1, trong khi 5 subsystem còn lại đều nối?**

**Trả lời.** `UniversityDBSystem` chỉ làm adapter gọi REST API chỉ đọc của Nhà trường và trả về đối tượng `StudentProfile`. Quyền quyết định cập nhật trường học vụ nào vào `UserDB` thuộc về `StudentProfileManager` trong giao dịch cục bộ của UC 2.3. 5 subsystem còn lại đều phải tự quản lý dữ liệu bền vững hoặc bảng kỹ thuật (`ScheduledJob`, `OutboxEvent`/`NotificationRecipient`, `AuditLog`, `FacultySyncTask`, `AttachmentMetadata`).

**Hỏi (IDE/DM): Tại sao tầng `Application` lại có mũi tên nhảy cóc xuống `Middleware` (Hình 5.1 IDE, Hình 3.1 DM, Hình 2.2 DA)? Như vậy có phá vỡ kiến trúc phân tầng không?**

**Trả lời.** Đây là mô hình phân tầng linh hoạt có kiểm soát (Relaxed Layered Architecture). Phụ thuộc trực tiếp này bị giới hạn đúng ở các cơ chế kỹ thuật khai báo mức khung ứng dụng: `@PreAuthorize` (`Security Framework`), `@Transactional` (`ORM & RDBMS Driver`) và endpoint HTTP/JSON (`Web API` -&gt; `Web Transport & JSON`). Toàn bộ truy xuất CSDL thực tế vẫn đi qua `Business Services::Persistence`, và tuyệt đối không có phụ thuộc ngược từ tầng dưới lên tầng trên.

**Hỏi (DM/DA): Cơ chế thiết kế (`Design Mechanism`) khác gì mẫu thiết kế GoF? Tại sao phải bổ sung Mục `2.4.8 Phân tán` trong DM khi đã có tài liệu DA?**

**Trả lời.** Một cơ chế thiết kế trong IBM RUP là mẫu cộng tác tái sử dụng ở mức kiến trúc (dùng vai trò `<<role>>` và bảng `Pattern Binding` để gắn vào lớp thật), thường kết hợp nhiều mẫu thiết kế GoF (như Adapter, Facade, Proxy, Chain of Responsibility, Strategy) với các mẫu PoEAA/Enterprise (như Repository, Unit of Work, Front Controller, DTO Boundary, Transactional Outbox, Persistent Scheduler-Worker). Về phân vai tài liệu: theo `Eg_08` và `Eg_10`, DM Mục `2.4.8` chuẩn hóa mẫu cộng tác Client-Server Web API ở mức trừu tượng, còn DA Mục `2.2` áp dụng mẫu đó vào mô hình triển khai, gói `Web API`/`Web Transport & JSON`, 3 kịch bản động mạng và bảng chế độ lỗi.

**Hỏi (Truy vết AS2 và AS3): Khi bổ sung cơ chế `2.4.8 Phân tán`, các tài liệu Pha Phân tích (Assignment 2) có được đồng bộ ngược không?**

**Trả lời.** Có. Nhóm đã cập nhật đồng bộ ngược cả hai tài liệu Assignment 2 lên phiên bản `v2.1`: bổ sung cơ chế `Phân tán` cho 8 lớp điều khiển và 10 lớp ranh giới người dùng trong `Phân tích ca sử dụng`, đồng thời bổ sung phân tách Client/Server Web API/DTO/SSE (Mục `2.4`), cột thứ 8 `Phân tán` trong bảng ánh xạ 15 thực thể (Mục `3.2`) và đồng bộ `R-01`, `R-02`, `R-03`, `R-06` trong `Phân tích kiến trúc`.

**Hỏi (DM): Vì sao chọn opaque session token lưu trên MySQL thay vì JWT stateless?**

**Trả lời.** Đặc tả yêu cầu phiên hết hạn sau 30 phút không hoạt động (sliding idle timeout) và thu hồi tức thời khi Admin khóa tài khoản hoặc thay đổi vai trò. Opaque token lưu phía server (`SessionTokenStore`) cho phép `revokeByAccountId` có hiệu lực ngay lập tức và dễ cập nhật `lastAccessedAt` mà không cần thêm danh sách đen (blacklist) như JWT. (Không khẳng định JWT hoàn toàn không thu hồi được, chỉ nêu opaque token phù hợp hơn với cấu hình đơn tiến trình + MySQL của bài toán.)

**Hỏi (DM): Đã có khóa bi quan `SELECT ... FOR UPDATE` trong UC 2.8 rồi, tại sao vẫn phải tạo thêm thực thể `StudentPeriodMembership` với `UNIQUE(studentId, periodId)` và phải đọc lại dưới khóa?**

**Trả lời.** Hai lớp bảo vệ này phục vụ hai mục tiêu khác nhau. Khóa `Account (SV) -> ResearchTopic` tuần tự hóa các giao dịch tranh chấp và bắt MySQL đọc dữ liệu hiện hành (tránh đọc snapshot cũ của mức `REPEATABLE READ` và Level-1 cache của Hibernate). Ràng buộc `UNIQUE(studentId, periodId)` là chốt chặn toàn vẹn cuối cùng ở tầng CSDL phòng mọi trường hợp luồng khác bỏ sót giao thức khóa. Thứ tự khóa cố định giúp giảm mạnh deadlock nhưng không loại trừ 100%, nên vẫn có `retryInNewTransaction` giới hạn số lần thử.

**Hỏi (DM): Vì sao không dùng chung 1 bảng hàng đợi thay vì tách 3 thực thể `ScheduledJob`, `OutboxEvent` và `FacultySyncTask`?**

**Trả lời.** Ba thực thể phục vụ 3 vòng đời và ngữ nghĩa khác nhau: `ScheduledJob` gắn với thời điểm kích hoạt tương lai (`scheduledAt`) và kiểm soát hủy/đổi lịch qua `scheduleVersion`; `OutboxEvent` gắn với phát sự kiện thông báo ngay sau commit và kiểm tra `isRevoked`; `FacultySyncTask` lưu snapshot bất biến `approvedPayload` cùng `idempotencyKey` để đảm bảo retry gửi lại đúng dữ liệu tại thời điểm đóng ca.

**Hỏi (DM): Nếu Admin xem `AuditLog` mà `maskScoreForAdmin` sửa thẳng trên đối tượng `AuditLog` lấy từ JPA thì chuyện gì xảy ra?**

**Trả lời.** Do cơ chế dirty checking của Hibernate, khi kết thúc giao dịch Hibernate sẽ tự phát sinh câu lệnh `UPDATE` ghi đè giá trị che lên bản ghi gốc (hoặc gây lỗi từ chối quyền vì tài khoản DB ứng dụng chỉ có `INSERT`/`SELECT`). Vì vậy thiết kế bắt buộc thực hiện che điểm trên bản sao tách khỏi Persistence Context (detached copy hoặc DTO).

**Hỏi (RA): Tại sao quét mã độc ClamAV lại chạy đồng bộ trong `HttpRequestThread` thay vì đẩy sang `AsyncWorkerThread` như gửi Email?**

**Trả lời.** Nghiệp vụ tệp yêu cầu fail closed: hệ thống không được xác nhận nộp báo cáo/CV/minh chứng thành công hoặc cho phép người khác tải xuống khi tệp chưa được xác minh sạch mã độc (`R-03`). Nếu đẩy sang worker bất đồng bộ, người dùng nhận phản hồi thành công giả trong khi tệp sau đó có thể bị xóa vì nhiễm mã độc, gây sai lệch trạng thái hồ sơ và báo cáo.

**Hỏi (RA): Có 500 CCU đồng nghĩa phải cấu hình đúng 500 `HttpRequestThread` không?**

**Trả lời.** Không. CCU (Concurrent Users) là số người dùng có phiên hoạt động trong cùng khoảng thời gian, phần lớn thời gian họ đang đọc màn hình (think time), chỉ một tỷ lệ nhỏ gửi request tại cùng một mili giây. Số lượng `HttpRequestThread` và kích thước HikariCP connection pool phải thấp hơn CCU rất nhiều và được tinh chỉnh qua kiểm thử tải thực tế để tránh nghẽn CPU và cạn kết nối MySQL.

**Hỏi (DA): Ba cấp triển khai (Trình duyệt - App Server - DB Server) có mâu thuẫn với 4 tầng logic không?**

**Trả lời.** Không. Tầng logic (Layer) phân tách mã nguồn theo mức độ trừu tượng và quy tắc phụ thuộc (`Presentation`, `Application`, `Business Services`, `Middleware`). Cấp triển khai (Tier) phân bố các tiến trình lên hạ tầng vật lý/mạng. Trong kiến trúc này, 3 tầng `Application`, `Business Services` và `Middleware` cùng chạy trong một cấp triển khai `Application Server Node`.

**Hỏi (DA): Nếu mở rộng lên 2 máy chủ `Application Server Node` chạy song song thì kiến trúc hiện tại có lỗi gì?**

**Trả lời.** Sẽ phát sinh 4 vấn đề cần thiết kế lại: (1) `SseEmitter` nằm trong RAM của từng JVM nên worker ở node A không đẩy được SSE cho client đang kết nối vào node B; (2) `TaskSchedulerThread` trên cả 2 node cùng quét bảng `ScheduledJob` cần khóa phân tán/atomic claim kết hợp lease timeout; (3) `File Storage Node` đang là volume gắn cục bộ 1 máy nên node B không đọc được tệp do node A lưu; (4) `SessionTokenStore` tuy đã lưu MySQL nhưng cần kiểm tra tải truy vấn phiên và chính sách sticky session/cache. Tài liệu DA Mục `2.1.3` và `2.2.4` đã ghi nhận rõ mở rộng đa instance nằm ngoài cấu hình cơ sở.

1. **Những khẳng định quá mức cần tránh khi trả lời hội đồng:**
    - Không khẳng định khóa bi quan theo thứ tự cố định loại bỏ 100% deadlock (chỉ giảm tối đa và vẫn cần retry trong TX mới).
    - Không khẳng định Transactional Outbox đảm bảo gửi Email đúng 1 lần tuyệt đối (chỉ đảm bảo at-least-once và giảm mất thông báo).
    - Không khẳng định bảng `AuditLog` bất biến tuyệt đối trước cả quản trị viên hạ tầng đặc quyền OS/DBA (DB grants chỉ chặn trong phạm vi tài khoản ứng dụng).
    - Không khẳng định cấu hình Docker trên 1 máy laptop chứng minh được mục tiêu 500 CCU hay RPO/RTO (phải xác nhận qua load test và diễn tập restore).
    - Không khẳng định đã tích hợp thật với hệ thống Trường/Khoa (hiện sử dụng hợp đồng giả lập/mock).
    - Không gán gượng mọi cơ chế thiết kế là một GoF pattern đơn lẻ (phân biệt rõ GoF patterns, PoEAA/Enterprise patterns và cơ chế Spring).

### 5.3. Checklist đồng bộ trước giờ bảo vệ

Trước khi trình chiếu và trả lời phản biện, rà nhanh 4 điểm sau để toàn nhóm giải thích khớp nhau:

1. **Mũi tên `AdminBrowserProcess -> ApplicationServerProcess` trong RA:** trên sơ đồ tổng quan RA Hình `3.1.1`, `3.1.2` (và DM `4.1`, DA `2.1`) ghi đầy đủ `HTTPS / SSE` cùng mũi tên `dispatches` từ `TaskSchedulerThread` sang `AsyncWorkerThread`. Ở các lát cắt UC lẻ (như Hình `2.15`, `2.19`), mũi tên ghi `HTTPS` vì lát cắt chỉ tập trung luồng gửi lệnh quản trị của UC đó; kênh SSE cảnh báo an ninh cho Admin nằm ở mô hình tổng quan.
2. **Mô hình triển khai thống nhất (DM Hình `5.1` và DA Hình `2.1`):** cả hai hình đều lồng `File Storage Node` và `Malware Scanner Node` trong `Application Server Node`, lồng `<<executionEnvironment>> MySQL 8.x InnoDB` trong `Internal Database Node`, tách `Independent Backup Host` thành miền sự cố độc lập và ghi nhãn `HTTPS / TLS 1.3 + SSE` cho trình duyệt.
3. **Số lượng cơ chế, hình vẽ và bảng biểu đã cập nhật:** DM hiện có **8 cơ chế (`2.4.1` đến `2.4.8`), 14 nhóm client (`Bảng 2.2`), 28 sơ đồ Mục `2.4` chuẩn UML 2.5 và bảng Pattern Binding 21 vai trò `<<role>>`**; DA v2.0 đã tinh gọn còn **3 bảng cốt lõi** (`Bảng 2.1` kết nối, `Bảng 2.2` ánh xạ cơ chế phân tán, `Bảng 2.3` chế độ lỗi).
4. **Quy ước stereotype hệ thống con:** `<<subsystem proxy>>` cho hộp lớp trong biểu đồ bối cảnh IDE (`2.1.1` đến `2.6.1`) và lát cắt tiến trình RA; `<<subsystem>>` cho gói trong biểu đồ phụ thuộc gói (`IDE 6.1`, `DM 3.2`, `DA 2.3b`).

### 5.4. Câu hỏi phản biện bổ sung – các điểm dễ bị bắt bẻ

**1. Lực lượng 0..1 ở hai đầu Association có chứng minh hệ thống chỉ xử lý một lời gọi tại một thời điểm không?**

Không. Multiplicity mô tả số liên kết giữa các đối tượng trong mô hình, không phải số request đồng thời. Nếu Manager là singleton dùng chung, không nên diễn giải 0..1 như giới hạn tương tranh. Cần phân biệt quy ước của sơ đồ bối cảnh IBM với ngữ nghĩa UML; khả năng phục vụ đồng thời nằm ở RA và cơ chế giao dịch.

**2. Tại sao có 6 tiến trình trong RA nhưng không có 6 tiến trình tương ứng với 6 subsystem?**

Subsystem là đơn vị đóng gói logic; process là đơn vị thực thi có không gian địa chỉ riêng. Sáu subsystem cùng chạy trong JVM. Việc tách ClientBrowserProcess và AdminBrowserProcess thể hiện hai nhóm ngữ cảnh sử dụng, không khẳng định mỗi vai trò luôn có một tiến trình hệ điều hành riêng.

**3. Job đã được scheduler đưa vào executor, nhưng Admin vừa đổi lịch thì sao?**

Worker phải đọc lại ScheduledJob, kiểm tra scheduleVersion và trạng thái đối tượng đích dưới khóa trước khi thực hiện. Nếu phiên bản không còn khớp thì bỏ qua job cũ. Hủy lịch ở bộ lập lịch trong RAM không đủ để xử lý race condition này.

**4. Trình duyệt bị mất mạng ngay sau khi backend COMMIT, người dùng gửi lại yêu cầu thì sao?**

Client không thể suy ra giao dịch thất bại chỉ vì không nhận response. Phải tra cứu lại trạng thái; với thao tác hỗ trợ idempotency, gửi lại cùng khóa và kiểm tra kết quả đã lưu. Không mặc định mọi POST đều an toàn khi retry.

**5. Khoa đã nhận dữ liệu nhưng worker bị timeout, liệu retry có tạo bản ghi trùng?**

FacultySyncTask lưu snapshot và idempotencyKey cố định. Worker gửi lại đúng payload và khóa đó, không tạo snapshot mới. Chống trùng đầu cuối còn phụ thuộc API Khoa thực sự hỗ trợ idempotency; demo mock chưa chứng minh hợp đồng của hệ thống thật.

**6. Tại sao kết nối SSE đã xác thực vẫn cần kiểm tra phiên về sau?**

SSE là kết nối dài; phiên có thể bị thu hồi hoặc hết hạn sau khi mở stream. Phải đóng emitter khi phiên mất hiệu lực, kiểm tra trước khi phân phối sự kiện và xác thực lại khi reconnect. HttpOnly không thay thế kiểm soát phiên phía server.

**7. Giao dịch MySQL rollback có tự hoàn tác tệp đã ghi vào ổ đĩa không?**

Không. File Storage và MySQL không cùng một giao dịch ACID. Thiết kế cần xử lý tệp tạm, dọn tệp mồ côi khi lỗi và đối soát metadata với nội dung thực tế. Đây là điểm cần kiểm chứng trong cài đặt, không được khẳng định @Transactional tự giải quyết.

**8. RPO = 0, RTO ≤ 2 giờ và uptime 99,5% có tự đạt nhờ sao lưu độc lập không?**

Không. RPO = 0 chỉ áp dụng phạm vi lỗi được đặc tả, không suy rộng sang mất toàn bộ máy chủ. Backup định kỳ không đồng nghĩa HA. Nếu tính mọi downtime, 99,5% trong tháng 30 ngày chỉ cho phép 3,6 giờ gián đoạn; cần làm rõ cách tính bảo trì và đo bằng diễn tập phục hồi.
