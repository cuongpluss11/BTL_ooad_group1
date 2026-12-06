# 08 — Đánh giá Ánh xạ & Hướng dẫn Sửa lỗi Tài liệu Mô tả Kiến trúc Phân tán (Assignment 3 — Nhóm 1)

> **Phạm vi đối chiếu (ngày 04/12/2026):**
> - **Tài liệu được kiểm tra (DA):** `Tài liệu mô tả kiến trúc phân tán` (Drive ID: `1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI`, cập nhật `2026-12-03T14:42:42Z`, 125 đoạn văn, 15 bảng, 7 sơ đồ nội dung + 1 open comment của Hoàng Xuân Lực).
> - **Chuẩn đối chiếu:** Bộ 3 tài liệu Kiến trúc đã đồng bộ ánh xạ đợt 04/12/2026 — **DE v1.6** (`1w_HSgGAihrXe3-kKAS9PEBU9p8vka5YL`), **DM v1.6** (`1XXL0pp2myUpyETI9lQgiX6ZP8r7Er7N4`), **RT v1.2** (`1dEnp8xMPGRsATcJXcsGL-lKqHGMVmhze`), cùng bộ `baseline-logs/` (`00` → `07`).
> - **Nguyên tắc phạm vi (theo xác nhận của nhóm):** Việc `DA` mới đưa công nghệ giao diện **HTML5, CSS3, JavaScript** (đóng gói tĩnh trong `NCKH-Backend.jar`) cùng 2 gói hỗ trợ phân tán **`Application::Web API`** và **`Middleware::Web Transport & JSON`** vào ở bước *Describe Distribution* là tinh chỉnh tiến triển hợp lệ, **không yêu cầu sửa ngược lại `DE`/`DM`/`RT`**.

---

## 1. Tổng quan Kết quả Ánh xạ (`DA ↔ DE v1.6 / DM v1.6 / RT v1.2`)

### 1.1. Các phần đã ánh xạ tốt & hợp lệ
- **6 tiến trình & 3 nhóm luồng (`Bảng T06`):** Khớp 100% về tên, bội số (`HttpRequestThread 1..*`, `TaskSchedulerThread 0..*`, `AsyncWorkerThread 0..*`) và vai trò với `RT v1.2` và `DM v1.6`.
- **12 nút / tài nguyên triển khai (`Bảng T04`, `T05`):** Khớp tên 12/12 nút với `DM v1.6` Mục `5.1` (`Client Node`, `Administrator Workstation Node`, `Application Server Node`, `Internal Database Node`, `File Storage Node`, `Malware Scanner Node`, `Backup Execution Environment`, `Backup Storage Node`, 4 nút ngoài).
- **Danh mục 21 Form/View, 11 Manager/Coordinator, 20 Entity, 6 `*DB` + `DBManager`, 3 thực thể kỹ thuật (`OutboxEvent`, `ScheduledJob`, `FacultySyncTask`):** Khớp 100% với `DE v1.6`, `DM v1.6`, `RT v1.2`.
- **Các chỉ tiêu NFR & RPO/RTO (`Mục 2.2.4`, `Bảng T14`–`T15`):** Khớp 100% với `Supplementary Spec` v2.0, `DM v1.6` và `RT v1.2` (`RPO = 0` Loại 1; CSDL `≤ 15 phút` / Tệp `≤ 24 giờ` Loại 2; `RTO ≤ 2 giờ`; `5 MB` CV / `50 MB` tệp khác; `500 CCU`; `SSE < 1s`; `01 phút` cổng; `05 phút` Khoa; `30 phút` Docker).
- **Mở rộng HTML5/CSS3/JS + `Web API` + `Web Transport & JSON`:** Hợp lệ ở pha *Describe Distribution*, không phá vỡ trách nhiệm nghiệp vụ các tài liệu trước. *(Lưu ý khi bảo vệ: giải thích rõ `Web Transport & JSON` tách riêng phần Spring Web MVC/Jackson/SSE chiều server khỏi `HTTP & Mail Client` chiều client gọi ra ngoài so với 5 gói Middleware ở `DE`/`DM`.)*

### 1.2. Tổng hợp các Nhóm Lỗi cần sửa trên `DA` (`D-01` → `D-06`)

| Mã | Mức độ | Vị trí trong `DA` | Tóm tắt lỗi / mâu thuẫn | Ảnh hưởng nếu không sửa |
| :---: | :---: | :--- | :--- | :--- |
| **D-01** | **Nghiêm trọng** | **12 vị trí:** Mục `1.3`, `Bảng T04`, `T05`, `T07`, `T10`, `T11`, `T13`, `T14`, đoạn `2.2.2.1`, **Hình `2.3b`**, Mục `2.2.3.1` & **Hình `2.2.3.1`** | **Vi phạm quyết định `R-01`:** Toàn bộ tài liệu `DA` vẫn giữ thiết kế cũ trước `R-01` — gọi `UniversityAuthenticationService` / `University REST mock` để xác thực mật khẩu, gọi `IUniversityDBSystem.getAccountIdentity` lấy `AccountIdentityDTO` và `UserDB.createAccount`, thậm chí vẽ mũi tên sai `User Activities --auth adapter--> HTTP & Mail Client` trên Hình `2.3b` (khớp comment mở của Hoàng Xuân Lực). | Mâu thuẫn trực diện với `DE v1.6`, `DM v1.6`, `RT v1.2` khi giảng viên chấm chéo 4 tài liệu. |
| **D-02** | **Cao** | **Hình `2.3b`**, đoạn `2.2.2.1`, `Bảng T11`, `T12`, `T13` | **Lệch tên 6 gói subsystem:** Dùng tên rút gọn thiếu hậu tố `System` (`UniversityDB`, `FacultyManagement`, `Notification`, `FileSecurityAndStorage`, `BackgroundJobScheduler`) và ghi sai **`AuditLogging`** thay vì **`AuditLogSystem`** (so với `DE v1.6` Bảng `3.2`/`4.1`/`6.4`, Hình `6.1` và `DM v1.6` Mục `3.2.2`). | Lệch định danh phần tử kiến trúc giữa `DA` và `DE`/`DM`. |
| **D-03** | **Trung bình** | **Hình `2.1`**, **Hình `2.2`**, **Hình `2.3a`**, **Hình `2.3b`**, **Hình `2.2.3.1`–`2.2.3.3`** | **Lỗi trên 7 sơ đồ:** (1) Hình `2.1` nhãn `REST/HTTPS` bị dính sát `HTTPS / SSE` và hộp `Backup host` dễ gây nhầm miền sự cố; (2) Hình `2.2`, `2.3a`, `2.3b` hiện thừa mã alias PlantUML (`P, A, B, M, UA, AU...`) trên tai gói; (3) Hình `2.2.3.2` dùng tên lifeline tiếng Việt không dấu **`:Dich vu dong ca`** và trạng thái `SUCCESS`/`FAILED` lệch với `DM 2.4.6c` (`COMPLETED`/`FAILED_INTERVENTION_REQUIRED`); (4) thiếu dấu `:` trước tên hệ thống ngoài/CSDL trên 3 Sequence Diagram. | Dễ bị trừ điểm cú pháp UML và tính chuyên nghiệp của sơ đồ. |
| **D-04** | **Trung bình** | Mục `2.1.1`, `2.2.1.1`, `2.2.3.1`–`2.2.3.3`, toàn bộ `Bảng T03`–`T15` | **Thiếu đánh số & chú thích hình/bảng:** 5/7 hình thiếu dòng caption `Hình 2.x:` dưới ảnh (`2.1`, `2.2`, `2.2.3.1`–`2.2.3.3`); toàn bộ 13 bảng nội dung (`T03`–`T15`) chưa có tiêu đề đánh số `Bảng 2.1` → `Bảng 2.13` phía trên bảng. | Vi phạm lưu ý trình bày trong *Một số rút kinh nghiệm khóa trước*. |
| **D-05** | **Trung bình** | `Bảng T09`, `T12`, `T13` | **Còn sót câu ghi chú nháp / chưa chốt:** `T09` & `T12` còn ghi `(nếu được duyệt)`, `(đề xuất)` dù `P0064` đã chốt bổ sung; `T13 R11` dính nguyên câu ghi chú nội bộ *"(bảng đã có, cần đồng bộ vào hình)"* và ghi **`5 DTO/enum`** thay vì **`4 DTO/enum`**. | Gây cảm giác tài liệu còn dang dở, chưa hoàn thiện trước khi nộp. |
| **D-06** | **Thấp** | `Bảng T02`, Mục `1.4`, `Bảng T09`, `T11`, `T12` | **Lỗi nhập liệu & ngày tháng:** Mục `1.4 [9]` ghi ngày tương lai `05/12/2026`; Bảng `Lịch sử sửa đổi` dòng `03/12/2026` để trống cột Lý do & Phiên bản; viết thường đầu câu `sử dụng Spring MVC...` (`T09 R09`); gõ tách `idempotency Key` (`T11 R02`); dấu phẩy lẫn lộn công nghệ & gói gọi (`T12 R03`). | Lỗi trình bày nhỏ, sửa rất nhanh. |

---

## 2. Hướng dẫn Sửa Chi tiết Văn bản & Bảng (Nguyên văn TRƯỚC / SAU kèm `Ctrl+F`)

### Nhóm 1 — Sửa đồng bộ `R-01` (Bỏ xác thực qua Trường & `AccountIdentityDTO`)

#### [DA-01] Mục `1.3. Phạm vi dự án` (Mã `D-01`)
- **Từ khóa `Ctrl+F`:** `Dịch vụ xác thực và dữ liệu học vụ`
- **TRƯỚC khi sửa:**
  > **Dịch vụ xác thực và dữ liệu học vụ của Nhà trường được mô phỏng;** tích hợp Khoa và thư điện tử được kiểm thử qua dịch vụ giả lập/thử nghiệm theo hợp đồng đã xác định hoặc đề xuất.
- **SAU khi sửa:**
  > **Dịch vụ truy xuất dữ liệu học vụ chỉ đọc của Nhà trường được mô phỏng (còn xác thực đăng nhập thực hiện nội bộ trên UserDB theo R-01);** tích hợp Khoa và thư điện tử được kiểm thử qua dịch vụ giả lập/thử nghiệm theo hợp đồng đã xác định hoặc đề xuất.

#### [DA-02] Mục `2.1.2` — Bảng `Mô tả các nút` (`T04`, dòng `University DB System Node`, Mã `D-01`)
- **Từ khóa `Ctrl+F`:** `API xác thực và API chỉ đọc`
- **TRƯỚC khi sửa:**
  > `University DB System Node` | **Dịch vụ giả lập gồm API xác thực và API chỉ đọc dữ liệu định danh/học vụ. Hai API khác trách nhiệm; không cho ứng dụng ghi dữ liệu gốc.**
- **SAU khi sửa:**
  > `University DB System Node` | **Dịch vụ giả lập REST API chỉ đọc dữ liệu học vụ sinh viên (GPA/CPA, lớp, khóa học) phục vụ `StudentProfileManager` (`IUniversityDBSystem`). Không đảm nhận xác thực đăng nhập (thực hiện nội bộ trên `UserDB` theo R-01) và không cho ứng dụng ghi dữ liệu gốc.**

#### [DA-03] Mục `2.1.2` — Bảng `Các kết nối truyền thông` (`T05`, dòng `Application ↔ University DB System`, Mã `D-01`)
- **Từ khóa `Ctrl+F`:** `qua hai hợp đồng API`
- **TRƯỚC khi sửa:**
  > `Application ↔ University DB System` | `Mạng tích hợp; REST/JSON/HTTPS` | **Xác thực và đọc định danh/học vụ qua hai hợp đồng API; timeout hữu hạn.**
- **SAU khi sửa:**
  > `Application ↔ University DB System` | `Mạng tích hợp; REST/JSON/HTTPS` | **Chỉ đọc dữ liệu học vụ sinh viên (`syncStudentAcademicInfo`) qua `IUniversityDBSystem`; timeout hữu hạn; không ghi dữ liệu và không phục vụ xác thực đăng nhập.**

#### [DA-04] Mục `2.2` — Bảng ánh xạ cơ chế phân tán (`T07`, dòng `Tích hợp ngoài`, Mã `D-01`)
- **Từ khóa `Ctrl+F`:** `UniversityAuthenticationService giả lập`
- **TRƯỚC khi sửa:**
  > `Tích hợp ngoài` | `Subsystem Proxy, Adapter, API-based Integration` | **Spring RestClient; UniversityAuthenticationService giả lập; UniversityDBSystem; FacultyManagementSystem.**
- **SAU khi sửa:**
  > `Tích hợp ngoài` | `Subsystem Proxy, Adapter, API-based Integration` | **Spring RestClient; UniversityDBSystem; FacultyManagementSystem.**

#### [DA-05] Mục `2.2.2.1` — Đoạn diễn giải ngay dưới Hình `2.3b` (Mã `D-01` & `D-02`)
- **Từ khóa `Ctrl+F`:** `Việc gọi Spring RestClient trong quá trình xác thực`
- **TRƯỚC khi sửa:**
  > Web API sử dụng Web Transport & JSON để tiếp nhận yêu cầu, xử lý JSON, multipart và phản hồi HTTP. Các gói hoạt động sử dụng Security Framework và Transaction Management theo trách nhiệm thực tế. **UniversityDB, FacultyManagement và Notification** sử dụng HTTP & Mail Client; **Notification** còn sử dụng Web Transport & JSON để phân phối SSE. **BackgroundJobScheduler, Notification và FacultyManagement** sử dụng hạ tầng lập lịch/thực thi nền khi trực tiếp điều phối worker. Hình 2.3b chỉ thể hiện các phụ thuộc kỹ thuật tiêu biểu, không thay thế biểu đồ gói đầy đủ. **Việc gọi Spring RestClient trong quá trình xác thực thuộc implementation AuthenticationProvider của Security Framework, nên tầng Application không phụ thuộc trực tiếp vào HTTP & Mail Client.**
- **SAU khi sửa:**
  > Web API sử dụng Web Transport & JSON để tiếp nhận yêu cầu, xử lý JSON, multipart và phản hồi HTTP. Các gói hoạt động sử dụng Security Framework và Transaction Management theo trách nhiệm thực tế. **UniversityDBSystem, FacultyManagementSystem và NotificationSystem** sử dụng HTTP & Mail Client; **NotificationSystem** còn sử dụng Web Transport & JSON để phân phối SSE. **BackgroundJobSchedulerSystem, NotificationSystem và FacultyManagementSystem** sử dụng hạ tầng lập lịch/thực thi nền khi trực tiếp điều phối worker. Hình 2.3b chỉ thể hiện các phụ thuộc kỹ thuật tiêu biểu, không thay thế biểu đồ gói đầy đủ. **Quá trình xác thực đăng nhập do AuthenticationProvider (Spring Security + UserDetailsService + BCrypt) truy vấn trực tiếp UserDB nội bộ qua Persistence, không gọi Spring RestClient ra hệ thống ngoài; do đó tầng Application (User Activities) không phụ thuộc vào HTTP & Mail Client.**

#### [DA-06] Mục `2.2.2.2` — Bảng `Mô tả các gói` (`T10`, dòng `Business Services::ExternalSystemInterfaces`, Mã `D-01`)
- **Từ khóa `Ctrl+F`:** `AccountIdentityDTO`
- **TRƯỚC khi sửa:**
  > `Business Services::ExternalSystemInterfaces` | **6 interface hệ thống con; AccountIdentityDTO, FileData, AttachmentType, AuditEvent, AuditLogFilter. Hợp đồng nội bộ, không mặc định là endpoint HTTP.**
- **SAU khi sửa:**
  > `Business Services::ExternalSystemInterfaces` | **6 interface hệ thống con và 4 hợp đồng DTO/enum (FileData, AttachmentType, AuditEvent, AuditLogFilter). Hợp đồng nội bộ, không mặc định là endpoint HTTP.**

#### [DA-07] Mục `2.2.2.2` — Bảng `Các gói hệ thống con thuộc Business Services` (`T11`, cả 6 dòng, Mã `D-01`, `D-02`, `D-06`)
- **Từ khóa `Ctrl+F`:** `getAccountIdentity và syncStudentAcademicInfo`
- **TRƯỚC khi sửa:**
  - `UniversityDB` | `UniversityDBSystem: getAccountIdentity và syncStudentAcademicInfo; chỉ đọc dữ liệu Trường.`
  - `FacultyManagement` | `FacultyManagementSystem; FacultySyncTask. Chốt payload, lưu tác vụ, gửi lại theo idempotency Key.`
  - `Notification` | `NotificationSystem; tạo dữ liệu thông báo/outbox, phân phối SSE và Email sau commit.`
  - `FileSecurityAndStorage` | `FileSecurityAndStorageSystem; SystemConfig, quét ClamAV, lưu tệp, metadata và đối soát.`
  - `BackgroundJobScheduler` | `BackgroundJobSchedulerSystem; ScheduledJob, lập lịch, phục hồi; dùng các interface thông báo, đồng bộ và audit theo cơ chế đã thống nhất.`
  - `AuditLogging` | `AuditLogSystem; nhật ký append-only, kiểm soát tra cứu, che điểm phía server.`
- **SAU khi sửa:**
  - **`UniversityDBSystem`** | `UniversityDBSystem: syncStudentAcademicInfo(studentCode); chỉ đọc dữ liệu học vụ Trường.`
  - **`FacultyManagementSystem`** | `FacultyManagementSystem; FacultySyncTask. Chốt payload, lưu tác vụ, gửi lại theo idempotencyKey.`
  - **`NotificationSystem`** | `NotificationSystem; tạo dữ liệu thông báo/outbox, phân phối SSE và Email sau commit.`
  - **`FileSecurityAndStorageSystem`** | `FileSecurityAndStorageSystem; SystemConfig, quét ClamAV, lưu tệp, metadata và đối soát.`
  - **`BackgroundJobSchedulerSystem`** | `BackgroundJobSchedulerSystem; ScheduledJob, lập lịch, phục hồi; dùng các interface thông báo, đồng bộ và audit theo cơ chế đã thống nhất.`
  - **`AuditLogSystem`** | `AuditLogSystem; nhật ký append-only, kiểm soát tra cứu, che điểm phía server.`

#### [DA-08] Mục `2.2.2.2` — Bảng `Các phụ thuộc cần bổ sung hoặc làm rõ` (`T13`, các dòng `R03`, `R07`–`R11`, Mã `D-01`, `D-02`, `D-05`)
- **Từ khóa `Ctrl+F`:** `cần đồng bộ vào hình` và `việc gọi REST API giả lập của Trường`
- **TRƯỚC khi sửa:**
  - `R03`: `User Activities → Security Framework` | `AuthenticationProvider là thành phần của Security Framework; việc gọi REST API giả lập của Trường nằm trong implementation này.`
  - `R07`: `UniversityDB, FacultyManagement, Notification → HTTP & Mail Client` | `REST, SMTP.`
  - `R08`: `BackgroundJobScheduler, Notification, FacultyManagement → Scheduler & Async Execution Engine` | `Lập lịch và xử lý nền; không thêm broker.`
  - `R09`: `Persistence → ORM & RDBMS Driver; FileSecurityAndStorage → File Storage & Malware Scanner Engine` | `Lưu trữ, truy cập DB, quét tệp.`
  - `R10`: `FileSecurityAndStorage, AuditLogging → Security Framework` | `Kiểm soát quyền phù hợp nếu dùng trực tiếp.`
  - `R11`: `Notification → Web Transport & JSON` | `hỗ trợ SSE. Giữ FacultyManagement → Scheduler & Async Execution Engine nếu trực tiếp dùng worker (bảng đã có, cần đồng bộ vào hình). Làm rõ các worker thuộc Business Services: NotificationWorker trong Notification, FacultySyncWorker trong FacultyManagement, ScheduledJobHandler là vai trò xử lý nghiệp vụ dùng chung do BackgroundJobScheduler điều phối; không gọi ngược Manager. Giữ 5 DTO/enum nội bộ và 6 interface subsystem; DTO Web không đồng nhất với DTO nội bộ.`
- **SAU khi sửa:**
  - `R03`: `User Activities → Security Framework` | `AuthenticationProvider là thành phần của Security Framework, xác thực mật khẩu băm BCrypt trực tiếp trên UserDB nội bộ (không gọi REST API ngoài).`
  - `R07`: **`UniversityDBSystem, FacultyManagementSystem, NotificationSystem → HTTP & Mail Client`** | `REST/HTTPS, SMTP/TLS.`
  - `R08`: **`BackgroundJobSchedulerSystem, NotificationSystem, FacultyManagementSystem → Scheduler & Async Execution Engine`** | `Lập lịch và xử lý nền (ScheduledJobHandler, NotificationWorker, FacultySyncWorker); không thêm message broker.`
  - `R09`: `Persistence → ORM & RDBMS Driver; **FileSecurityAndStorageSystem** → File Storage & Malware Scanner Engine` | `Lưu trữ, truy cập DB, quét tệp.`
  - `R10`: **`FileSecurityAndStorageSystem, AuditLogSystem → Security Framework`** | `Kiểm soát quyền truy cập tệp và nhật ký kiểm toán.`
  - `R11`: **`NotificationSystem → Web Transport & JSON`** | `Hỗ trợ đẩy thông báo thời gian thực qua SSE. Các worker đều thuộc tầng Business Services (NotificationWorker trong NotificationSystem, FacultySyncWorker trong FacultyManagementSystem, ScheduledJobHandler do BackgroundJobSchedulerSystem điều phối), không gọi ngược Manager. Giữ 4 DTO/enum nội bộ và 6 interface subsystem; DTO Web tại biên không đồng nhất với DTO nội bộ.`

#### [DA-09] Mục `2.2.3.1` — Tiêu đề & Đoạn mô tả đăng nhập (Mã `D-01`)
- **Từ khóa `Ctrl+F`:** `2.2.3.1. Xác thực và truy xuất định danh`
- **TRƯỚC khi sửa:**
  - Tiêu đề: **`2.2.3.1. Xác thực và truy xuất định danh`**
  - Đoạn văn:
    > SignInForm sử dụng Fetch API gửi yêu cầu đăng nhập qua HTTPS. **Máy chủ kiểm tra trạng thái khóa, xác thực thông qua REST API giả lập, sau đó kiểm tra tài khoản nội bộ và chỉ truy xuất định danh ở lần đầu đăng nhập. Sai mật khẩu được tính theo chính sách thất bại; timeout không được tính là sai mật khẩu. Chỉ sau khi tài khoản và định danh hợp lệ,** SessionTokenStore tạo phiên. Cookie Secure, HttpOnly và SameSite phù hợp được trả bằng Set-Cookie; JavaScript không đọc hoặc lưu token trong localStorage. Các sự kiện được ghi qua IAuditLogSystem; không lưu mật khẩu/token. Phiên hết hạn sau 30 phút không hoạt động; yêu cầu thay đổi dữ liệu cần bảo vệ CSRF.
- **SAU khi sửa:**
  - Tiêu đề: **`2.2.3.1. Xác thực đăng nhập qua Web API`**
  - Đoạn văn:
    > SignInForm (HTML/JS) sử dụng Fetch API gửi yêu cầu đăng nhập dạng JSON qua HTTPS tới Web API Endpoint. **Máy chủ kiểm tra trạng thái khóa tạm thời theo tài khoản/IP, sau đó AuthenticationManager ủy quyền AuthenticationProvider (Spring Security + UserDetailsService + BCrypt) truy vấn trực tiếp các tài khoản đã khởi tạo sẵn trên UserDB (`findByUsername`) để đối chiếu `passwordHash` và trạng thái tài khoản (không gọi `IUniversityDBSystem` hay API Nhà trường theo R-01). Nếu sai thông tin đăng nhập, máy chủ cập nhật bộ đếm thất bại qua `UserDB.saveLoginAttemptState(account)` (khóa tạm 30 phút khi đạt 05 lần sai trong 05 phút) và ghi audit độc lập (`REQUIRES_NEW`). Khi hợp lệ,** SessionTokenStore tạo opaque token và trả cookie có thuộc tính Secure, HttpOnly, SameSite phù hợp qua Set-Cookie; JavaScript không đọc hoặc lưu token trong localStorage. Phiên hết hạn sau 30 phút không hoạt động; yêu cầu thay đổi dữ liệu cần bảo vệ CSRF. *(Lưu ý: việc truy xuất dữ liệu học vụ chỉ đọc từ `University REST mock` là kịch bản riêng ở UC 2.3 qua `StudentProfileManager → IUniversityDBSystem.syncStudentAcademicInfo`, đã đặc tả tại Mục 2.4.6 của Tài liệu cơ chế thiết kế.)*

#### [DA-10] Mục `2.2.4` — Bảng `Các chế độ lỗi` (`T14`, dòng `API Trường timeout hoặc lỗi`, Mã `D-01`)
- **Từ khóa `Ctrl+F`:** `Không cấp phiên mới khi xác thực không xác nhận`
- **TRƯỚC khi sửa:**
  > `API Trường timeout hoặc lỗi` | **Không cấp phiên mới khi xác thực không xác nhận; không ghi đè hồ sơ học vụ bằng dữ liệu sai.**
- **SAU khi sửa:**
  > `API Trường timeout hoặc lỗi` | **Khi đồng bộ học vụ (`syncStudentAcademicInfo`) gặp timeout/404/dữ liệu sai, giữ nguyên hồ sơ sinh viên cục bộ và báo lỗi cho người dùng; không ảnh hưởng luồng đăng nhập vì xác thực sử dụng `UserDB` nội bộ.**

---

### Nhóm 2 — Chuẩn hóa tên gói Middleware, dọn câu nháp và lỗi nhập liệu nhỏ

#### [DA-11] Bảng `Lịch sử sửa đổi` (`T02`) & Mục `1.4. Tài liệu tham khảo` (Mã `D-06`)
- **Từ khóa `Ctrl+F`:** `05/12/2026`
- **Mục `1.4 [9]`:**
  - **TRƯỚC:** `[9] Tài liệu "Mô tả kiến trúc thực thi (Describe the Run-time Architecture) cho Hệ thống quản lý sinh viên nghiên cứu khoa học", Nhóm 1, 05/12/2026.`
  - **SAU:** `[9] Tài liệu "Mô tả kiến trúc thực thi (Describe the Run-time Architecture) cho Hệ thống quản lý sinh viên nghiên cứu khoa học", Nhóm 1, 04/12/2026.`
- **Bảng `Lịch sử sửa đổi` (`T02`):** Điền Lý do sửa đổi & Phiên bản cho dòng `Hoàng Xuân Lực | 03/12/2026`, và thêm dòng mới:
  > `Nhóm 1 (Rà soát ánh xạ)` | `04/12/2026` | `Đồng bộ ánh xạ với DE v1.6, DM v1.6, RT v1.2 (R-01 ở Mục 1.3, 2.1.2, 2.2, 2.2.2, 2.2.3.1, 2.2.4; bỏ mũi tên UA→HTTP Hình 2.3b; chuẩn hóa tên 6 gói *System; đánh số hình/bảng và dọn câu nháp)` | `1.3`

#### [DA-12] Mục `2.2.1.2` — Bảng `T09` (Dòng `R02`, `R04`, `R09`, Mã `D-05` & `D-06`)
- **Từ khóa `Ctrl+F`:** `(nếu được duyệt)` và `sử dụng Spring MVC/Jackson`
- **TRƯỚC khi sửa:**
  - `R02`: `11 Manager/Coordinator thuộc sáu gói hoạt động. Gói kỹ thuật Web API **(nếu được duyệt)** tiếp nhận HTTP request...`
  - `R04`: `Năm gói kỹ thuật hiện có và Web Transport & JSON **(nếu được duyệt)**, cung cấp Spring Web MVC, Jackson...`
  - `R09`: `Application → Middleware` | **`sử dụng`** `Spring MVC/Jackson cho Web API...`
- **SAU khi sửa:**
  - `R02`: Bỏ `(nếu được duyệt)` → `...Gói kỹ thuật Web API tiếp nhận HTTP request...`
  - `R04`: Bỏ `(nếu được duyệt)` → `Năm gói kỹ thuật hiện có và gói bổ sung Web Transport & JSON, cung cấp Spring Web MVC, Jackson...`
  - `R09`: Viết hoa đầu câu → **`Sử dụng`** `Spring MVC/Jackson cho Web API...`

#### [DA-13] Mục `2.2.2.2` — Bảng `Các gói thuộc Middleware` (`T12`, dòng `R01`–`R06`, Mã `D-02`, `D-05`, `D-06`)
- **Từ khóa `Ctrl+F`:** `Web Transport & JSON (đề xuất)`
- **TRƯỚC khi sửa:**
  - `R01`: `Web Transport & JSON (đề xuất)` | `Spring MVC/HTTP endpoint và Jackson. Web API phụ thuộc vào gói này để xử lý request/response và JSON.`
  - `R02`: `...FileSecurityAndStorage, AuditLogging dùng kiểm soát quyền phù hợp.`
  - `R03`: `Spring RestClient, Spring Mail/JavaMailSender, UniversityDB, FacultyManagement, Notification sử dụng.`
  - `R04`: `...BackgroundJobScheduler điều phối lịch; Notification/FacultyManagement dùng worker cho xử lý nền.`
  - `R06`: `...FileSecurityAndStorage sử dụng phần hỗ trợ lưu trữ/quét...`
- **SAU khi sửa:**
  - `R01`: **`Web Transport & JSON`** | `Spring MVC/HTTP endpoint, Jackson và hỗ trợ SSE. Web API và NotificationSystem phụ thuộc vào gói này.`
  - `R02`: `...**FileSecurityAndStorageSystem, AuditLogSystem** dùng kiểm soát quyền phù hợp.`
  - `R03`: `Spring RestClient, Spring Mail/JavaMailSender**; được UniversityDBSystem, FacultyManagementSystem và NotificationSystem sử dụng.**`
  - `R04`: `...**BackgroundJobSchedulerSystem** điều phối lịch; **NotificationSystem và FacultyManagementSystem** dùng worker cho xử lý nền.`
  - `R06`: `...**FileSecurityAndStorageSystem** sử dụng phần hỗ trợ lưu trữ/quét...`

#### [DA-14] Bổ sung Đánh số Tiêu đề Hình & Bảng còn thiếu (Mã `D-04`)
- **Chèn dòng chú thích dưới 5 hình đang thiếu:**
  - Dưới ảnh Mục `2.1.1`: `Hình 2.1: Biểu đồ mô hình triển khai (Deployment Diagram)`
  - Dưới ảnh Mục `2.2.1.1`: `Hình 2.2: Biểu đồ quan hệ phụ thuộc giữa các tầng kiến trúc (sau áp dụng cơ chế phân tán)`
  - Dưới ảnh Mục `2.2.3.1`: `Hình 2.4: Biểu đồ tuần tự xác thực đăng nhập qua Web API`
  - Dưới ảnh Mục `2.2.3.2`: `Hình 2.5: Biểu đồ tuần tự đồng bộ dữ liệu sang Hệ thống Quản lý Khoa sau khi đóng ca`
  - Dưới ảnh Mục `2.2.3.3`: `Hình 2.6: Biểu đồ tuần tự phân phối thông báo qua SSE/Email và khôi phục kết nối`
- **Đánh số tiêu đề đặt TRÊN các bảng (`T03` → `T15`):** `Bảng 2.1: Phân vùng vật lý và đơn vị bố trí` → `Bảng 2.13: Kế hoạch kiểm chứng cấu hình và chỉ tiêu NFR` (tham chiếu tương ứng trong đoạn dẫn ngay phía trên từng bảng).

---

## 3. Hướng dẫn Sửa Chi tiết các Biểu đồ (PlantUML)

### 3.1. Sửa Hình `2.3b` (`image3.png` — Phụ thuộc gói hỗ trợ cơ chế phân tán) — **ƯU TIÊN SỐ 1**
1. **Xóa mũi tên sai:** Xóa hoàn toàn dòng `UA ..> HTTP : auth adapter` *(giải quyết triệt để comment mở của Hoàng Xuân Lực và khớp `R-01`!)*.
2. **Đổi tên 6 gói subsystem sang chuẩn đầy đủ:** `AuditLogSystem`, `FileSecurityAndStorageSystem`, `NotificationSystem`, `UniversityDBSystem`, `FacultyManagementSystem`, `BackgroundJobSchedulerSystem`.
3. **Bỏ chữ viết tắt thừa trên tai gói (`W`, `UA`, `AU`, `ORM`...):** Trong PlantUML không dùng chuỗi ngắn làm alias hiển thị — viết `package "AuditLogSystem" <<subsystem>> as AU` (hoặc đặt `skinparam packageStyle folder` / giữ tên đầy đủ không xuống dòng).

```plantuml
@startuml
skinparam shadowing false
skinparam packageBackgroundColor #FFFFEE
skinparam linetype ortho

package "Application" <<layer>> {
  package "Web API"
  package "User Activities"
}

package "Business Services" <<layer>> {
  package "Persistence"
  package "AuditLogSystem" <<subsystem>>
  package "FileSecurityAndStorageSystem" <<subsystem>>
  package "NotificationSystem" <<subsystem>>
  package "UniversityDBSystem" <<subsystem>>
  package "FacultyManagementSystem" <<subsystem>>
  package "BackgroundJobSchedulerSystem" <<subsystem>>
}

package "Middleware" <<layer>> {
  package "ORM & RDBMS Driver"
  package "Security Framework"
  package "Web Transport & JSON"
  package "File Storage & Malware Scanner Engine"
  package "HTTP & Mail Client"
  package "Scheduler & Async Execution Engine"
}

"Application" ..> "ORM & RDBMS Driver" : transaction support
"Web API" ..> "Security Framework"
"Web API" ..> "Web Transport & JSON"
"User Activities" ..> "Security Framework"

"Persistence" ..> "ORM & RDBMS Driver"
"AuditLogSystem" ..> "Security Framework"
"FileSecurityAndStorageSystem" ..> "Security Framework"
"FileSecurityAndStorageSystem" ..> "File Storage & Malware Scanner Engine"
"NotificationSystem" ..> "Web Transport & JSON" : SSE
"NotificationSystem" ..> "HTTP & Mail Client"
"NotificationSystem" ..> "Scheduler & Async Execution Engine"
"UniversityDBSystem" ..> "HTTP & Mail Client"
"FacultyManagementSystem" ..> "HTTP & Mail Client"
"FacultyManagementSystem" ..> "Scheduler & Async Execution Engine"
"BackgroundJobSchedulerSystem" ..> "Scheduler & Async Execution Engine"
@enduml
```

### 3.2. Vẽ lại Hình `2.4` (Mục `2.2.3.1` — `image6.png`: Xác thực đăng nhập qua Web API) — **ƯU TIÊN SỐ 1**
- **Gỡ bỏ hoàn toàn:** `:IUniversityDBSystem`, `University REST mock`, bước `1.1.2.1 Verify credentials (HTTPS)`, bước `1.1.4 getAccountIdentity`, bước `1.1.6 createAccount`.
- **Giữ nguyên phần phân tán ở biên (`Fetch API HTTPS/JSON` + `Set-Cookie`)** và đồng bộ luồng nội bộ 100% với `DM Hình 2.4.1b`:

```plantuml
@startuml
skinparam shadowing false
autonumber

participant ":SignInForm\n(HTML/JS)" as Form
box "Application Server" #FFFFEE
  participant ":HttpAuthEndpoint\n(Web API)" as Api
  participant ":AuthenticationManager" as AuthMgr
  participant ":AuthenticationProvider" as AuthProv
  participant ":UserDB" as UserDB
  participant ":SessionTokenStore" as TokenStore
  participant ":IAuditLogSystem" as Audit
end box
database ":MySQLServerProcess" as MySQL

Form -> Api : fetch POST /api/auth/login (HTTPS/JSON)
Api -> AuthMgr : login(username, password)
AuthMgr -> AuthMgr : checkTemporaryLock(username, ip)

alt Account temporarily locked
  AuthMgr -> Audit : recordImmutableLog(lockedEvent) [REQUIRES_NEW]
  Audit --> AuthMgr : AuditLog
  AuthMgr --> Api : AuthException (423 Locked)
  Api --> Form : HTTP 423 JSON error
else Account not locked
  AuthMgr -> AuthProv : authenticate(authentication)
  AuthProv -> UserDB : findByUsername(username)
  UserDB -> MySQL : SELECT Account + AccountRole + Role
  MySQL --> UserDB : Account (passwordHash, status, roles) / empty
  UserDB --> AuthProv : Account / not found
  note right of AuthProv : Verify BCrypt(password, passwordHash)\n& account status
  AuthProv --> AuthMgr : Authentication(accountId, roles) / invalid

  alt Authentication unsuccessful
    AuthMgr -> UserDB : saveLoginAttemptState(account) [increment / lock 30m if >=5 in 5m]
    AuthMgr -> Audit : recordImmutableLog(failedEvent) [REQUIRES_NEW]
    AuthMgr --> Api : AuthException (401 Unauthorized)
    Api --> Form : HTTP 401 JSON error
  else Authentication successful & eligible
    AuthMgr -> UserDB : saveLoginAttemptState(account) [reset failure counter]
    AuthMgr -> TokenStore : createToken(accountId, roles)
    TokenStore --> AuthMgr : opaqueToken (TTL 30m)
    AuthMgr -> Audit : recordImmutableLog(successEvent)
    AuthMgr --> Api : token
    Api --> Form : HTTP 200 JSON + Set-Cookie (Secure, HttpOnly, SameSite)
  end
end
@enduml
```

### 3.3. Mã PlantUML chi tiết cho 5 sơ đồ còn lại (`Hình 2.1`, `Hình 2.2`, `Hình 2.3a`, `Hình 2.5`, `Hình 2.6`)

#### 3.3.1. Hình `2.1` (Mục `2.1.1` — Deployment Diagram)
- Đổi nhãn kết nối `University DB System Node` thành `REST / HTTPS\n(Read-only academic data)` và tách hướng nối để không chồng chữ `HTTPS / SSE`.
- Đổi khung backup thành `Independent Backup Host (Separate Fault Domain)`.

```plantuml
@startuml
skinparam shadowing false
skinparam nodeBackgroundColor #FFFFEE
skinparam artifactBackgroundColor #FFFFFF
skinparam rectangleBackgroundColor #FFFFFF

node "Administrator Workstation Node" <<device>> as AdminNode {
  node "Web Browser\nAdminBrowserProcess" <<executionEnvironment>> as AdminBrowser
}

node "Client Node" <<device>> as ClientNode {
  node "Web Browser\nClientBrowserProcess" <<executionEnvironment>> as ClientBrowser
}

note top of AdminBrowser : HTML/CSS/JS loaded from server
note top of ClientBrowser : HTML/CSS/JS loaded from server

node "Application Server Node" <<device>> as AppNode {
  node "Java / Docker\nApplicationServerProcess" <<executionEnvironment>> as AppEnv {
    artifact "NCKH-Backend.jar\nJava + static HTML/CSS/JS" as Jar
  }
  node "File Storage Node\nAttachment volume" <<storage resource>> as FileStorage
  node "Malware Scanner Node\nClamAVProcess" <<executionEnvironment>> as ClamAV
}

node "Internal Database Node\nMySQLServerProcess" <<device>> as DBNode

rectangle "Independent Backup Host\n(Separate Fault Domain)" as BackupHost {
  node "Backup Execution Environment\nBackupProcess" <<executionEnvironment>> as BackupEnv
  node "Backup Storage Node" <<storage resource>> as BackupStorage
}

node "University DB System Node\nREST mock" <<external system>> as UnivNode
node "Faculty Management System Node\nREST mock (proposed)" <<external system>> as FacNode
node "Mail Server Node" <<external system>> as MailNode
node "Malware Signature Feed" <<external system>> as SigFeed

AdminBrowser -- AppEnv : HTTPS / SSE
ClientBrowser -- AppEnv : HTTPS / SSE

AppEnv -left- UnivNode : REST / HTTPS\n(Read-only academic data)
AppEnv -right- FacNode : REST / HTTPS
AppEnv -right- MailNode : SMTP / TLS

AppEnv -- DBNode : JDBC / TCP
AppEnv ..> FileStorage : File I/O
AppEnv -- ClamAV : clamd
ClamAV -- SigFeed : Signature update

BackupEnv ..> BackupStorage : Secure storage access
BackupEnv -- DBNode : DB backup / restore
BackupEnv -- FileStorage : Secure file backup / restore
@enduml
```

#### 3.3.2. Hình `2.2` (Mục `2.2.1.1` — Biểu đồ các tầng kiến trúc)
- Bỏ hoàn toàn các mã alias thừa (`P`, `A`, `B`, `M`) trên tai gói bằng cách khai báo trực tiếp không dùng alias ẩn.

```plantuml
@startuml
skinparam shadowing false
skinparam packageBackgroundColor #FFFFEE
top to bottom direction

package "Client Side" {
  package "Presentation (HTML / CSS / JavaScript)" <<layer>>
}

package "Server Side" {
  package "Application" <<layer>>
  package "Business Services" <<layer>>
  package "Middleware" <<layer>>
}

"Presentation (HTML / CSS / JavaScript)" ..> "Application" : HTTP API contract
"Application" ..> "Business Services"
"Business Services" ..> "Middleware"
"Application" ..> "Middleware" : Web / Security / Transaction
@enduml
```

#### 3.3.3. Hình `2.3a` (Mục `2.2.2.1` — Biểu đồ các gói kiến trúc chính)
- Bỏ hoàn toàn các chữ viết tắt alias thừa (`P`, `W`, `UA`, `SA`, `SL`, `CA`, `DA`, `AA`, `I`, `R`, `D`) trên tai gói.

```plantuml
@startuml
skinparam shadowing false
skinparam packageBackgroundColor #FFFFEE
top to bottom direction

package "Presentation (HTML / CSS / JS)" <<layer>>

package "Application" <<layer>> {
  package "Web API"
  package "User Activities"
  package "Student Activities"
  package "Student & Lecturer Activities"
  package "Council Activities"
  package "Dean Activities"
  package "Admin Activities"
}

package "Business Services" <<layer>> {
  package "ExternalSystemInterfaces"
  package "Persistence"
  package "Domain"
}

"Presentation (HTML / CSS / JS)" ..> "Web API" : HTTP API contract

"Web API" ..> "User Activities"
"Web API" ..> "Student Activities"
"Web API" ..> "Student & Lecturer Activities"
"Web API" ..> "Council Activities"
"Web API" ..> "Dean Activities"
"Web API" ..> "Admin Activities"

"Application" ..> "ExternalSystemInterfaces"
"Application" ..> "Persistence"
"Application" ..> "Domain"
"Persistence" ..> "Domain"
@enduml
```

#### 3.3.4. Hình `2.5` (Mục `2.2.3.2` — Đồng bộ dữ liệu sang Khoa sau khi đóng ca)
- Đổi `:Dich vu dong ca` → `:ScheduledJobHandler`, thêm dấu `:` cho `:MySQLServerProcess` và `:Faculty REST mock`, đồng bộ trạng thái `COMPLETED` và `FAILED_INTERVENTION_REQUIRED` với `DM Hình 2.4.6c`.

```plantuml
@startuml
skinparam shadowing false
skinparam participantBackgroundColor #FFFFEE
skinparam databaseBackgroundColor #E6E6F2

box "Application Server" #FFFFF5
  participant ":ScheduledJobHandler" as ShiftSvc
  participant "faculty : IFacultyManagementSystem" as FacSys
  participant ":FacultySyncWorker" as Worker
end box
database ":MySQLServerProcess" as DB
participant ":Faculty REST mock" as FacMock

note over ShiftSvc : Triggered automatically on shift close\n(or RegistrationShiftManager on manual close)

ShiftSvc -> DB : 1. Close shift / freeze approved snapshot (TX)
ShiftSvc -> FacSys : 1.1. exportApprovedTopicsAndGroups(shift, topics)
FacSys -> DB : 1.1.1. persist(FacultySyncTask + approvedPayload + idempotencyKey, PENDING)
DB --> FacSys : taskStaged / Error
FacSys --> ShiftSvc : taskId / Error

alt All changes committed
  ShiftSvc -> DB : 1.2. COMMIT (via Spring PlatformTransactionManager)
  DB --> ShiftSvc : Committed

  loop Due task / eligible retry
    Worker -> DB : 2. atomicClaim(PENDING -> IN_PROGRESS)
    DB --> Worker : FacultySyncTask(approvedPayload, idempotencyKey) / No task

    opt Task claimed
      Worker -> FacMock : 2.1. POST /faculty/sync (approvedPayload, idempotencyKey) [REST/HTTPS]
      FacMock --> Worker : 200 OK / transient or 4xx error

      alt Confirmed success (200 OK)
        Worker -> DB : 2.2a. updateStatus(COMPLETED)
      else Retryable failure (network / 5xx)
        Worker -> DB : 2.2b. updateRetryCountAndNextRetryAt()
      else Non-retryable failure (4xx contract error)
        Worker -> DB : 2.2c. updateStatus(FAILED_INTERVENTION_REQUIRED)
      end
    end
  end
else Transaction failed
  ShiftSvc -> DB : ROLLBACK (via Spring PlatformTransactionManager)
  DB --> ShiftSvc : No committed task (nothing dispatched)
end

note over Worker, FacMock : Network call runs outside business lock;\nretrySync(taskId) reuses original approvedPayload & idempotencyKey.
@enduml
```

#### 3.3.5. Hình `2.6` (Mục `2.2.3.3` — Phân phối thông báo qua SSE/Email và khôi phục kết nối)
- Thêm dấu `:` trước tên các lifeline ngoài (`:Browser (HTML/JS)`, `:MySQLServerProcess`, `:Mail Server`) cho đúng chuẩn cú pháp Sequence Diagram UML.

```plantuml
@startuml
skinparam shadowing false
skinparam participantBackgroundColor #FFFFEE
skinparam databaseBackgroundColor #E6E6F2

participant ":Browser\n(HTML/JS)" as Browser
box "Application Server" #FFFFF5
  participant ":HTTP Endpoint" as Endpoint
  participant ":NotificationClient" as Client
  participant "notify : INotificationSystem" as NotifSys
  participant ":NotificationWorker" as Worker
  participant ":SSE Publisher" as SSE
end box
database ":MySQLServerProcess" as DB
participant ":Mail Server" as Mail

Browser -> Endpoint : 1. EventSource GET /api/notifications/stream (HTTPS / cookie)
Endpoint -> Endpoint : Validate session & recipient

break Invalid session
  Endpoint --> Browser : HTTP 401 Reject connection
end

Endpoint -> SSE : 1.1. Register recipient connection
SSE --> Browser : SSE stream opened

Client -> NotifSys : 2. sendUserNotification(recipient, notification)
NotifSys -> DB : 2.1. Stage Notification / NotificationRecipient / OutboxEvent
NotifSys --> Client : Return (not delivered yet)

alt Business transaction committed
  Client -> DB : 2.2. COMMIT (via Spring)
  Worker -> DB : 3. Claim committed OutboxEvent atomically
  DB --> Worker : Event / Status

  alt Not revoked / eligible
    opt Web channel and valid session
      Worker -> SSE : 3.1. Publish notification
      SSE --> Browser : SSE event (notificationId)
    end
    opt Email channel
      Worker -> Mail : 3.2. Send email (SMTP/TLS)
      Mail --> Worker : Result / Error
    end
    Worker -> DB : 3.3. Save deliveryStatus / retryCount & nextRetryAt
  else Revoked or already handled
    Worker -> DB : Skip / mark closed
  end
else Business transaction failed
  Client -> DB : ROLLBACK (via Spring)
end

opt SSE disconnected; valid session
  Browser -> Endpoint : 4. Reconnect EventSource
  Endpoint -> SSE : Register valid connection
  Browser -> Endpoint : 4.1. fetch missed notifications (HTTPS)
  Endpoint -> DB : Read authorized notifications (via Persistence)
  DB --> Endpoint : Notification data
  Endpoint --> Browser : JSON response
  Browser -> Browser : Update HTML / deduplicate by notificationId
end
@enduml
```

