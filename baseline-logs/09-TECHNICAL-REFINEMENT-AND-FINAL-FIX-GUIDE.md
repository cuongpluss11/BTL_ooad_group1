# 09 — Nhật ký Hướng dẫn Sửa đổi Chuyên sâu về Nội dung, Kỹ thuật & Ánh xạ cho Bộ 4 Tài liệu Kiến trúc (Assignment 3 — Nhóm 1)

> **Cơ sở lập log (ngày 04/12/2026):**
> - **Nguồn phản biện:** `Danh_gia_4_tai_lieu_kien_truc_sau_sua_doi.docx` (Ưu tiên `A1`–`A4`, `B1`–`B4`, hợp đồng Khoa, RUP/công nghệ) và các góp ý Nhóm A–B kèm theo (`image.png`, `image_2.png`, `image_3.png`).
> - **Đối chiếu thực tế trên 4 bản Google Docs mới nhất trong thư mục `Thiết kế kiến trúc` (`1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy`):**
>   - **DE (PT / TL1):** `Tài liệu về xác định các phần tử thiết kế` (`1gTrlX5qwtwRwCuwO_-DIl1jZknVmGQRhS5RjtAfS0rY`, cập nhật `15:15Z`)
>   - **DM (CC / TL2):** `Tài liệu về xác định các cơ chế thiết kế` (`1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA`, cập nhật `16:26Z`)
>   - **RT (TT / TL3):** `Tài liệu mô tả kiến trúc thực thi` (`1MCKFv0ur1OWIR7jy3gxs6TvHePnm9KyaylW68ByurA4`, cập nhật `16:34Z`)
>   - **DA (PP / TL4):** `Tài liệu mô tả kiến trúc phân tán` (`1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI`, cập nhật `16:43Z`)
> - **Phạm vi lọc theo yêu cầu:** **Chỉ giữ các lỗi nội dung, kỹ thuật và ánh xạ**. Loại bỏ hoàn toàn các lỗi mục lục, màu sắc hộp, cắt mép/viền ảnh, chính tả nhỏ.

---

## 1. Bảng Lọc & Kiểm chứng Thực tế (Tránh sửa nhầm mục đã đúng hoặc ngoài phạm vi)

| Hạng mục trong bản đánh giá | Kiểm chứng trên 4 bản Drive mới nhất (`16:43Z`) | Xử lý trong log này |
| :--- | :--- | :--- |
| **A1–A4** (Bảo mật đếm sai/cửa sổ 5p, Locking `REPEATABLE READ`, Hợp đồng Khoa `DE 2.2.2`, Phiên/Idle timeout/SSE) | **Còn tồn tại 100%** trên các bản mới nhất. | **Đưa vào Nhóm A (Sửa ngay)** |
| **B1–B4** (Lease vs `RUNNING`, `AuditLog` bản sao & proxy `REQUIRES_NEW`, nguyên tử `scheduleVersion`, phân loại `429` khi retry Khoa) | **Còn tồn tại 100%** trên các bản mới nhất. | **Đưa vào Nhóm B (Hoàn thiện kỹ thuật)** |
| `DA` Bảng `T11`: `AuditLoggingSystem` → `AuditLogSystem` & quyền sở hữu `SystemConfig` | **Đúng — còn tồn tại** tại dòng 4 & dòng 6 Bảng `T11` của `DA`. | **Đưa vào Nhóm A (`[FIX-A5]`)** |
| `RT` Mục `3.4` (cầu nối Frontend → `DA`), `RT` Hình `2.9` / `2.15` / `3.2` (`/ SSE`), `DM 2.3` (dẫn chiếu `DA`), `DM 5.1` ↔ `DA 2.1` (stereotype `Internal Database Node` & lồng nút), `DE 2.5.1` ↔ `DM 2.4.5a` (`-markOverdueReports`) | **Đúng — còn tồn tại** trên các bản mới nhất. | **Đưa vào Nhóm B (`[FIX-B5]`)** |
| `DA` Hình `2.3b`: *"thiếu `Web API → Web Transport & JSON` và viết sai `FileSecurtyAndStorageSystem`"* | **ĐÃ ĐÚNG SẴN trên bản Drive hiện tại** (`image2.png` mới nhất đã có đủ `Web API → Web Transport & JSON` và viết đúng `FileSecurityAndStorageSystem`). | **Không cần sửa lại (bỏ qua)** |
| Mục lục (`TL4` trang 1), đổi màu hộp `ClamAVProcess` (`TL3` Hình `2.17`), cắt mép ảnh (`Hình 2.3a`, `2.7`, `2.15`, `3.2`) | Thuộc nhóm mục lục / màu sắc / thẩm mỹ khung hình. | **Bỏ qua theo yêu cầu** |

---

## 2. Nhóm Ưu tiên A — BẮT BUỘC Sửa ngay (Hợp đồng Ánh xạ & Điều kiện Kỹ thuật Cốt lõi)

> Các mục dưới đây tác động trực tiếp đến tính đúng đắn khi bước sang **Thiết kế ca sử dụng (Use-Case Design)** và khi bảo vệ kỹ thuật trước giảng viên. Toàn bộ đều có **từ khóa `Ctrl+F`**, **nguyên văn TRƯỚC** và **nguyên văn SAU** để dán thẳng vào Google Docs.

---

### [FIX-A1] Bảo mật — Tách trường hợp `Account` không tồn tại, bổ sung mốc thời gian cửa sổ 5 phút & commit độc lập bộ đếm sai
- **Tài liệu tác động:** **DM** (`2.4.1`) và **DA** (`2.2.3.1`).
- **Bản chất lỗi kỹ thuật:**
  1. Khi `UserDB.findByUsername(username)` không tìm thấy tài khoản (`null`), hệ thống **không có thực thể `Account` nào để gọi `UserDB.saveLoginAttemptState(account)`**.
  2. Lớp `Account` hiện chỉ nêu `failedLoginAttempts` và `lockedUntil`, chưa nêu trường mốc thời gian cửa sổ (ví dụ `firstFailedAt` / `failedWindowStart`) hoặc bộ theo dõi theo `username/IP` để hiện thực quy tắc **05 lần trong cửa sổ 05 phút**.
  3. Cập nhật bộ đếm thất bại phải **commit độc lập** (không bị rollback khi phương thức `login()` ném `AuthException`) và phải trả về **thông báo lỗi chung** để chống dò tên tài khoản (username enumeration).

#### Vị trí 1 — DM Mục `2.4.1` (`Khung nhìn tĩnh`)
- **Từ khóa `Ctrl+F`:** `Lớp Account lưu thông tin xác thực và kiểm soát truy cập gồm`
- **TRƯỚC khi sửa:**
  > Lớp Account lưu thông tin xác thực và kiểm soát truy cập gồm passwordHash, status (kiểu AccountStatusEnum), failedLoginAttempts và lockedUntil.
- **SAU khi sửa:**
  > Lớp Account lưu thông tin xác thực và kiểm soát truy cập gồm passwordHash, status (kiểu AccountStatusEnum), failedLoginAttempts, failedWindowStart (mốc bắt đầu cửa sổ 05 phút) và lockedUntil. Đối với các lần đăng nhập thất bại theo địa chỉ IP hoặc tên tài khoản không tồn tại, hệ thống duy trì bộ đếm cửa sổ 05 phút theo cặp (username/IP, windowStart) tách biệt khỏi thực thể Account.

#### Vị trí 2 — DM Mục `2.4.1` (`Khung nhìn động: Xác thực người dùng`)
- **Từ khóa `Ctrl+F`:** `Nếu thông tin đăng nhập không hợp lệ hoặc không tìm thấy tài khoản`
- **TRƯỚC khi sửa:**
  > Nếu thông tin đăng nhập không hợp lệ hoặc không tìm thấy tài khoản, AuthenticationManager cập nhật bộ đếm thất bại qua UserDB.saveLoginAttemptState(account), ghi AuditEvent độc lập (Propagation.REQUIRES_NEW) và từ chối đăng nhập.
- **SAU khi sửa:**
  > Khi xác thực không thành công, hệ thống phân tách hai trường hợp: (1) nếu tài khoản tồn tại nhưng sai mật khẩu, AuthenticationManager cập nhật nguyên tử bộ đếm thất bại trong cửa sổ 05 phút (`failedLoginAttempts`, `failedWindowStart`, và đặt `lockedUntil = now + 30 phút` khi đạt ngưỡng 05 lần) qua `UserDB.saveLoginAttemptState(account)` trong giao dịch độc lập (`Propagation.REQUIRES_NEW`) để bảo đảm trạng thái được commit dù lời gọi đăng nhập ném ngoại lệ; (2) nếu không tìm thấy tài khoản, không gọi `saveLoginAttemptState(account)` mà chỉ tăng bộ đếm thất bại theo địa chỉ IP/username trong cửa sổ 05 phút để phòng brute-force và ghi `AuditEvent` với `actorType = UNAUTHENTICATED` (`Propagation.REQUIRES_NEW`). Cả hai trường hợp đều trả về thông báo lỗi xác thực chung, không tiết lộ tài khoản có tồn tại hay không.

#### Vị trí 3 — DA Mục `2.2.3.1` (`Xác thực đăng nhập qua Web API`)
- **Từ khóa `Ctrl+F`:** `Nếu sai thông tin đăng nhập, máy chủ cập nhật bộ đếm thất bại`
- **TRƯỚC khi sửa:**
  > Nếu sai thông tin đăng nhập, máy chủ cập nhật bộ đếm thất bại qua UserDB.saveLoginAttemptState(account) (khóa tạm 30 phút khi đạt 05 lần sai trong 05 phút) và ghi audit độc lập (REQUIRES_NEW).
- **SAU khi sửa:**
  > Khi xác thực thất bại, máy chủ phân tách rõ: nếu tài khoản tồn tại nhưng sai mật khẩu thì cập nhật nguyên tử bộ đếm cửa sổ 05 phút qua `UserDB.saveLoginAttemptState(account)` trong giao dịch độc lập (`REQUIRES_NEW`, khóa tạm 30 phút khi đủ 05 lần); nếu tài khoản không tồn tại thì chỉ ghi nhận bộ đếm thất bại theo IP/username và ghi `AuditEvent` (`actorType = UNAUTHENTICATED`, `REQUIRES_NEW`). Phản hồi HTTP 401 luôn dùng thông báo lỗi chung để tránh lộ sự tồn tại của tài khoản.

---

### [FIX-A2] Giao dịch & Đồng thời — Đọc trạng thái hiện hành dưới khóa (tránh snapshot `REPEATABLE READ` & JPA L1 cache cũ)
- **Tài liệu tác động:** **DM** (`2.4.3`), **RT** (`2.8.2`, `2.11.2`).
- **Bản chất lỗi kỹ thuật:**
  - MySQL InnoDB mặc định chạy ở mức cô lập `REPEATABLE READ`. Nếu giao dịch đã đọc `ResearchTopic` hoặc `EvaluationRecord` (hoặc thực thể đã nằm trong Persistence Context của Hibernate) **trước khi** thực thi `SELECT ... FOR UPDATE`, các câu đọc thường tiếp theo sẽ thấy snapshot cũ!
  - Cần chốt tường minh: **lấy khóa bi quan bằng locking read (`SELECT ... FOR UPDATE` / `LockModeType.PESSIMISTIC_WRITE`) trước khi kiểm tra điều kiện nghiệp vụ** (hoặc refresh thực thể dưới khóa), và **mọi đường ghi ảnh hưởng cùng ràng buộc** (phê duyệt SV, hủy phân công SV, đóng ca, sửa chỉ tiêu) phải dùng chung giao thức khóa.

#### Vị trí 1 — DM Mục `2.4.3` (Đoạn ngay dưới Bảng giải pháp thiết kế `T07`)
- **Từ khóa `Ctrl+F`:** `Mọi luồng xử lý cùng chia sẻ một ràng buộc nghiệp vụ phải tuân thủ`
- **TRƯỚC khi sửa:**
  > Mọi luồng xử lý cùng chia sẻ một ràng buộc nghiệp vụ phải tuân thủ cùng một giao thức khóa và thứ tự lấy khóa nhất quán nhằm phòng tránh deadlock; khi deadlock vẫn xảy ra ở tầng InnoDB, hệ thống rollback và thử lại có giới hạn trong giao dịch mới. Không gửi Email hoặc gọi API hệ thống ngoài trong giao dịch đang giữ khóa nghiệp vụ.
- **SAU khi sửa:**
  > Mọi luồng xử lý cùng chia sẻ một ràng buộc nghiệp vụ (bao gồm xét duyệt sinh viên, hủy phân công sinh viên, đóng ca đăng ký và điều chỉnh chỉ tiêu đề tài; hoặc nhập điểm nghiệm thu và tổng hợp điểm) phải tuân thủ cùng một giao thức khóa và thứ tự lấy khóa nhất quán nhằm phòng tránh deadlock. Vì MySQL InnoDB mặc định dùng mức cô lập `REPEATABLE READ` và Hibernate duy trì Persistence Context theo giao dịch, hệ thống phải thực hiện truy vấn có khóa (`SELECT ... FOR UPDATE` / `LockModeType.PESSIMISTIC_WRITE`) để đọc trạng thái hiện hành trực tiếp từ CSDL (không kiểm tra dựa trên bản sao snapshot cũ đã nạp trước khi khóa) rồi mới đánh giá chỉ tiêu, thời hạn hoặc tỷ lệ 100% đầu điểm. Khi deadlock vẫn xảy ra ở tầng InnoDB, hệ thống rollback và thử lại có giới hạn trong giao dịch mới. Không gửi Email hoặc gọi API hệ thống ngoài trong giao dịch đang giữ khóa nghiệp vụ.

#### Vị trí 2 — RT Mục `2.8.2` & `2.11.2`
- **Từ khóa `Ctrl+F` (Mục `2.8.2`):** `Mọi thao tác cùng ràng buộc phải tuân thủ giao thức khóa thống nhất.`
  - **Bổ sung thêm ngay sau câu này:** `Kiểm tra chỉ tiêu và trạng thái đề tài phải dựa trên dữ liệu hiện hành đọc trực tiếp dưới khóa bi quan (tránh đọc snapshot cũ theo REPEATABLE READ).`
- **Từ khóa `Ctrl+F` (Mục `2.11.2`):** `chỉ tổng hợp khi đủ đầu điểm theo quy định; ghi audit.`
  - **Sửa thành:** `đọc lại danh sách đầu điểm hiện hành dưới khóa điều phối (tránh snapshot cũ) và chỉ tổng hợp khi đủ 100% thành viên phân công đã chấm; ghi audit.`

---

### [FIX-A3] Hợp đồng `IFacultyManagementSystem` — Chốt ranh giới transaction đóng ca & cơ chế re-queue bất đồng bộ
- **Tài liệu tác động:** **DE** (`2.2.2`). *(Không đổi chữ ký, không cần vẽ lại Hình `2.2.1`.)*
- **Bản chất lỗi ánh xạ:** `DE 2.2.2` hiện chưa nêu rõ `FacultySyncTask` được lưu **trong cùng giao dịch đóng ca** (`taskId` chỉ có hiệu lực sau commit), và mô tả `retrySync(taskId)` theo kiểu *"Thực hiện gửi lại trực tiếp"* — lệch với cơ chế re-queue để `FacultySyncWorker` gửi bất đồng bộ ở `DM 2.4.6`, `RT 2.15`, `DA 2.2.3.2`.

- **Từ khóa `Ctrl+F`:** `exportApprovedTopicsAndGroups(shift: RegistrationShift`
- **TRƯỚC khi sửa:**
  > `exportApprovedTopicsAndGroups(shift: RegistrationShift, topics: List<ResearchTopic>): String` : cố định dữ liệu đề tài và các nhóm sinh viên đã phê duyệt của ca đăng ký, khởi tạo và lưu trữ bền vững bản ghi tác vụ FacultySyncTask (gồm taskId, shiftId, approvedPayload đã chốt, status, retryCount, nextRetryAt, idempotencyKey) xuống Persistence trước khi gửi sang Hệ thống Khoa; trả về taskId định danh lần đồng bộ.
  >
  > `retrySync(taskId: String): void`: Thực hiện gửi lại đúng tác vụ đồng bộ theo taskId bằng chính approvedPayload và idempotencyKey đã lưu trong FacultySyncTask khi kết nối phục hồi sau sự cố, bảo đảm không gửi nhầm phiên bản dữ liệu thay đổi về sau.
- **SAU khi sửa:**
  > `exportApprovedTopicsAndGroups(shift: RegistrationShift, topics: List<ResearchTopic>): String` : Cố định dữ liệu đề tài, giảng viên hướng dẫn và nhóm sinh viên đã phê duyệt thành `approvedPayload`, sinh `idempotencyKey` và lưu trữ bền vững bản ghi `FacultySyncTask` (`taskId, shiftId, approvedPayload, status, retryCount, nextRetryAt, idempotencyKey`) xuống Persistence **trong cùng giao dịch đóng ca đăng ký**; trả về `taskId` định danh tác vụ. Bản ghi tác vụ và `taskId` chỉ có hiệu lực để worker xử lý bất đồng bộ **sau khi giao dịch đóng ca commit** (nếu rollback thì không có tác vụ nào được phát đi).
  >
  > `retrySync(taskId: String): void`: Kiểm tra tác vụ `FacultySyncTask` theo `taskId` đủ điều kiện thử lại và **đưa tác vụ trở lại hàng đợi bền vững (chuyển trạng thái sẵn sàng)** với nguyên `approvedPayload` và `idempotencyKey` ban đầu để `FacultySyncWorker` gửi bất đồng bộ sang Hệ thống Khoa (không thực hiện lời gọi mạng đồng bộ bên trong luồng HTTP và không tạo lại payload từ dữ liệu thay đổi về sau).

---

### [FIX-A4] Quản lý phiên (`SessionTokenStore`), Idle Timeout 30 phút & Hiệu lực thu hồi phiên / đóng kết nối SSE
- **Tài liệu tác động:** **DM** (`2.4.1`), **RT** (`2.19.2`), **DA** (`2.2.4` Bảng `T14`).
- **Bản chất lỗi kỹ thuật:**
  1. Cần làm rõ `SessionTokenStore` là **thành phần quản lý phiên tùy chỉnh phía server** (không phải lớp có sẵn của Spring Security), lưu phiên tập trung (ví dụ bảng phiên trên MySQL hoặc kho bộ nhớ máy chủ cho cấu hình 1 JVM) và cập nhật `lastAccessedAt` để hiện thực **idle timeout 30 phút** (khác với TTL cố định từ lúc đăng nhập).
  2. Khi Admin khóa tài khoản / đổi vai trò, thu hồi phiên (`revokeByAccountId`) phải thực hiện **sau khi giao dịch cập nhật `UserDB` đã commit** (`afterCommit`), và làm rõ hiệu lực trên 3 kênh: (a) request HTTP mới → chặn ngay `401`, (b) request HTTP đang chạy dở → hoàn tất/kiểm tra lại tại điểm ủy quyền kế tiếp, (c) kết nối SSE đang mở → thông báo `SSE Publisher` chủ động đóng (`complete()`) các `SseEmitter` tương ứng `accountId`/`sessionId`.

#### Vị trí 1 — DM Mục `2.4.1` (`Khung nhìn tĩnh`)
- **Từ khóa `Ctrl+F`:** `SessionTokenStore quản lý opaque session token phía máy chủ`
- **TRƯỚC khi sửa:**
  > SessionTokenStore quản lý opaque session token phía máy chủ với các thao tác tạo phiên (createToken), kiểm tra (validate), đăng xuất (revoke) và thu hồi toàn bộ phiên theo tài khoản (revokeByAccountId). Khi Quản trị viên khóa tài khoản hoặc thay đổi vai trò, UserAccountManager cập nhật UserDB và gọi ngay SessionTokenStore.revokeByAccountId(accountId) để vô hiệu hóa tức thời mọi phiên đang hoạt động của tài khoản đó.
- **SAU khi sửa:**
  > SessionTokenStore là thành phần quản lý phiên phía máy chủ do hệ thống định nghĩa (lưu trữ trạng thái phiên tập trung cho cấu hình đơn tiến trình, kèm `lastAccessedAt` để hiện thực chính sách **hết hạn sau 30 phút không hoạt động — sliding idle timeout**, thay vì chỉ đặt TTL tuyệt đối) với các thao tác tạo phiên (`createToken`), kiểm tra và gia hạn phiên hoạt động (`validate`), đăng xuất (`revoke`) và thu hồi toàn bộ phiên theo tài khoản (`revokeByAccountId`). Khi Quản trị viên khóa tài khoản hoặc thay đổi vai trò, sau khi giao dịch cập nhật `UserDB` đã commit, `UserAccountManager` kích hoạt `SessionTokenStore.revokeByAccountId(accountId)` đồng thời thông báo `SSE Publisher` đóng ngay mọi kết nối `SseEmitter` đang mở của tài khoản đó: mọi yêu cầu HTTP mới sẽ bị từ chối tức thời (`401`), còn yêu cầu đang xử lý dở sẽ không thể mở rộng phiên hoặc tái kết nối SSE.

#### Vị trí 2 — RT Mục `2.19.2` & DA Mục `2.2.4` (Bảng `T14`, dòng `Phiên hết hạn / bị thu hồi`)
- **RT (`2.19.2`, `Ctrl+F`: `thu hồi phiên khi cần`):** Sửa cụm `thu hồi phiên khi cần` → `thu hồi toàn bộ phiên qua SessionTokenStore và đóng kết nối SSE đang mở ngay sau khi commit cập nhật tài khoản/vai trò`.
- **DA (`T14`, `Ctrl+F`: `dừng kết nối SSE không hợp lệ`):**
  - **TRƯỚC:** `HTTP 401; dừng kết nối SSE không hợp lệ, yêu cầu đăng nhập lại.`
  - **SAU:** `HTTP 401 cho mọi request mới; khi thu hồi phiên sau commit (khóa TK/đổi vai trò/đăng xuất), SessionTokenStore phát tín hiệu để SSE Publisher chủ động đóng (complete) các SseEmitter đang mở theo accountId/sessionId, yêu cầu đăng nhập lại.`

---

### [FIX-A5] Chuẩn hóa nốt tên gói `AuditLogSystem` & Làm rõ quyền sở hữu `SystemConfig` trên `DA`
- **Tài liệu tác động:** **DA** (`2.2.2.2` — Bảng `T11`, dòng 4 & dòng 6).
- **Từ khóa `Ctrl+F`:** `AuditLoggingSystem` và `FileSecurityAndStorageSystem; SystemConfig`
- **TRƯỚC khi sửa:**
  - Dòng 4 (`T11`): `FileSecurityAndStorageSystem` | `FileSecurityAndStorageSystem; **SystemConfig,** quét ClamAV, lưu tệp, metadata và đối soát`
  - Dòng 6 (`T11`): **`AuditLoggingSystem`** | `AuditLogSystem; nhật ký append-only, kiểm soát tra cứu, che điểm phía server`
- **SAU khi sửa:**
  - Dòng 4 (`T11`): `FileSecurityAndStorageSystem` | `FileSecurityAndStorageSystem; **đọc ngưỡng cấu hình từ SystemConfig (thuộc Domain::Admin),** quét ClamAV, lưu tệp, metadata và đối soát.`
  - Dòng 6 (`T11`): **`AuditLogSystem`** | `AuditLogSystem; nhật ký append-only, kiểm soát tra cứu, che điểm phía server.`
- **Lý do:** Tránh hiểu nhầm `SystemConfig` thuộc gói `FileSecurityAndStorageSystem` (thực tế thuộc `Business Services::Domain::Admin` ở `DE`/`DM`) và thống nhất 100% tên `AuditLogSystem` trên cả 4 tài liệu.

---

## 3. Nhóm Ưu tiên B — Hoàn thiện Kỹ thuật Chuyên sâu & Cầu nối Liên tài liệu

> Các mục này xử lý toàn bộ các điểm `B1`–`B4` từ báo cáo phản biện và các điểm liên kết kiến trúc giữa 4 tài liệu.

---

### [FIX-B1] Đồng bộ cơ chế phục hồi công việc trạng thái `RUNNING` giữa `RT 3.3.5` và `DM 2.4.4–2.4.6`
- **Bản chất lỗi kỹ thuật:** `RT 3.3.5` nhắc cụm *"chính sách nhận việc có thời hạn"* (hàm ý có lease `lockedUntil`), trong khi `DM 2.4.4–2.4.6` chỉ đặc tả `status`, `retryCount`, `nextRetryAt`, `scheduleVersion` (chưa có cột `leaseUntil`).
- **Giải pháp nhất quán cho cấu hình đơn tiến trình (`1 ApplicationServerProcess`):**
  - **Tại RT Mục `3.3.5` (`Ctrl+F`: `theo chính sách nhận việc có thời hạn`):**
    - **TRƯỚC:** `Khi khởi động lại, công việc chưa hoàn tất được khôi phục từ CSDL theo chính sách nhận việc có thời hạn và idempotency.`
    - **SAU:** `Khi khởi động lại sau khi tiến trình ứng dụng cũ đã dừng hẳn, executeFallbackRecovery() quét các bản ghi ScheduledJob, OutboxEvent và FacultySyncTask đang dở dang (RUNNING) hoặc quá hạn chưa chạy (PENDING) để đặt lại trạng thái sẵn sàng thực thi kết hợp kiểm soát idempotency. (Lưu ý: cơ chế lease có thời hạn chỉ cần bổ sung nếu mở rộng sang nhiều instance hoặc yêu cầu tự thu hồi worker bị treo khi JVM vẫn đang chạy.)`
  - **Tại DM Mục `2.4.5` (`Ctrl+F`: `quét các ScheduledJob đã đến hạn`):** Bổ sung rõ câu `executeFallbackRecovery() chạy khi khởi động lại sau khi tiến trình cũ đã chấm dứt, đặt lại các job bị gián đoạn ở trạng thái RUNNING về PENDING để thực thi bù.`

---

### [FIX-B2] `AuditLog` — Che điểm trên bản sao/DTO không managed & Ranh giới proxy cho `REQUIRES_NEW`
- **Tài liệu tác động:** **DM** (`2.4.7`).
- **Bản chất lỗi kỹ thuật:**
  1. Nếu `-maskScoreForAdmin(logs)` ghi đè trực tiếp thuộc tính trên các entity `AuditLog` đang được Hibernate quản lý (managed), cơ chế dirty checking có thể phát sinh lệnh `UPDATE` lên bảng append-only (gây lỗi quyền DB `INSERT/SELECT` hoặc làm hỏng dữ liệu gốc).
  2. Trong Spring Framework, `@Transactional(propagation = Propagation.REQUIRES_NEW)` **bị bỏ qua nếu gọi nội bộ trong cùng một bean (self-invocation)**; phải gọi qua ranh giới proxy (bean riêng) hoặc `TransactionTemplate`.
  3. Cảnh báo an ninh gửi Admin qua `INotificationSystem` khi từ chối thao tác vi phạm cũng phải lưu bền vững trong giao dịch độc lập (`REQUIRES_NEW`), không để cuốn trôi khi giao dịch nghiệp vụ rollback.
- **Từ khóa `Ctrl+F` (Vị trí 1 — DM `2.4.7`):** `thông qua thao tác nội bộ -maskScoreForAdmin`
  - **TRƯỚC:** `Các giá trị điểm số nhạy cảm được che phía máy chủ thông qua thao tác nội bộ -maskScoreForAdmin(logs : List<AuditLog>) : List<AuditLog> trước khi trả kết quả.`
  - **SAU:** `Các giá trị điểm số nhạy cảm được che phía máy chủ trên bản sao tách khỏi Persistence Context (detached copy / DTO) thông qua thao tác nội bộ -maskScoreForAdmin(logs : List<AuditLog>) : List<AuditLog> trước khi trả kết quả, bảo đảm Hibernate không phát sinh câu lệnh UPDATE làm thay đổi thực thể AuditLog gốc.`
- **Từ khóa `Ctrl+F` (Vị trí 2 — DM `2.4.7` Kịch bản 2):** `Trong Kịch bản 2, nhật ký được lưu trong một giao dịch độc lập theo Propagation.REQUIRES_NEW`
  - **Bổ sung ngay vào đoạn Kịch bản 2:** `Thao tác REQUIRES_NEW phải được gọi xuyên qua ranh giới Spring proxy (bean tách biệt giữa lớp nghiệp vụ và AuditLogSystem) hoặc sử dụng TransactionTemplate để tránh lỗi self-invocation; mọi cảnh báo an ninh phát sinh tới INotificationSystem trong kịch bản từ chối cũng phải được lưu OutboxEvent trong giao dịch độc lập để không bị rollback cùng giao dịch chính.`

---

### [FIX-B3] Tính nguyên tử của kiểm tra `scheduleVersion` trong `ScheduledJobHandler`
- **Tài liệu tác động:** **DM** (`2.4.5`).
- **Bản chất lỗi kỹ thuật:** Nếu worker đọc `scheduleVersion` rồi mới chạy cập nhật mà không khóa/kiểm tra điều kiện nguyên tử, thao tác hủy/đổi lịch của Admin hoặc GV xảy ra chen ngang có thể vẫn làm job cũ thực thi sai.
- **Từ khóa `Ctrl+F`:** `nếu công việc đã bị hủy hoặc scheduleVersion đã lỗi thời`
- **TRƯỚC khi sửa:**
  > Handler nhận việc nguyên tử, đọc lại trạng thái thực thể mục tiêu và so sánh scheduleVersion; nếu công việc đã bị hủy hoặc scheduleVersion đã lỗi thời thì đánh dấu bỏ qua (SKIPPED).
- **SAU khi sửa:**
  > Handler nhận việc nguyên tử, đồng thời việc đọc lại trạng thái thực thể mục tiêu, kiểm tra `scheduleVersion` và áp dụng chuyển trạng thái nghiệp vụ phải thực hiện trong cùng một giao thức khóa bi quan hoặc câu lệnh cập nhật có điều kiện (`WHERE id = ? AND schedule_version = ?`) nhằm loại trừ tranh chấp (race condition) với thao tác hủy hoặc đổi lịch diễn ra đồng thời; nếu công việc đã bị hủy hoặc `scheduleVersion` không khớp thì đánh dấu bỏ qua (`SKIPPED`).

---

### [FIX-B4] Phân loại mã lỗi `4xx` khi retry API Khoa (tách `429`/`408` retryable khỏi lỗi hợp đồng) + Timeout/Backoff
- **Tài liệu tác động:** **DM** (`2.4.6`).
- **Từ khóa `Ctrl+F`:** `nếu gặp lỗi hợp đồng không thể tự thử lại (4xx)`
- **TRƯỚC khi sửa:**
  > Nếu API Khoa trả 200 OK, worker đánh dấu hoàn tất; nếu gặp lỗi tạm thời, lưu retryCount và nextRetryAt để thử lại theo lịch; nếu gặp lỗi hợp đồng không thể tự thử lại (4xx), đánh dấu trạng thái cần quản trị viên can thiệp.
- **SAU khi sửa:**
  > Mọi lời gọi `Spring RestClient` tới `FacultyAPI` đều cấu hình connect/read timeout hữu hạn. Nếu API Khoa trả `200 OK`, worker đánh dấu hoàn tất (`COMPLETED`); nếu gặp lỗi tạm thời (lỗi mạng, timeout, `5xx`, hoặc `408 Request Timeout` / `429 Too Many Requests` tôn trọng header `Retry-After`), worker tăng `retryCount` và tính `nextRetryAt` theo chính sách exponential backoff có giới hạn số lần thử; chỉ với các lỗi hợp đồng/dữ liệu không thể tự phục hồi (như `400/404/422` hoặc vượt ngưỡng retry), worker mới chuyển trạng thái `FAILED_INTERVENTION_REQUIRED` để Quản trị viên kiểm tra và kích hoạt `retrySync(taskId)`.

---

### [FIX-B5] Cầu nối & Đồng bộ chi tiết Mô hình giữa 4 Tài liệu

| Vị trí | Điểm cần đồng bộ (Nội dung / Ánh xạ) | Hướng dẫn sửa ngắn gọn |
| :--- | :--- | :--- |
| **DM — Mục `2.3`** | Chưa dẫn chiếu sang `Tài liệu mô tả kiến trúc phân tán` (`DA`) cho nhóm cơ chế phân tán. | Thêm 1 câu cuối Mục `2.3`: *"Các cơ chế phân tán chi tiết (Web API, JSON/HTTP, SSE và phân bổ nút triển khai) được trình bày và cụ thể hóa tại Tài liệu mô tả kiến trúc phân tán."* (Không cần lặp lại biểu đồ của `DA`.) |
| **RT — Mục `3.4`, Bảng `T06` (dòng 1)** | Còn ghi *"Công nghệ frontend và cách đóng gói giao diện chưa chốt."* | Đổi thành: *"Ngữ cảnh Web Browser; công nghệ frontend (HTML5/CSS3/JavaScript) và cách đóng gói tài nguyên tĩnh trong NCKH-Backend.jar được cụ thể hóa tại Tài liệu mô tả kiến trúc phân tán."* |
| **RT — Mục `2.9.2` & Hình `2.9`** | Mục `2.9.2` mô tả kiểm tra quyền tải tệp qua `FileSecurityAndStorageSystem`, nhưng Hình `2.9` không vẽ subsystem này. | Thêm 1 câu cuối Mục `2.9.2`: *"Thành phần `FileSecurityAndStorageSystem` phục vụ kiểm tra quyền tải tệp đính kèm là dịch vụ dùng chung (tương tự Hình `2.5`) nên được lược bỏ trên Hình `2.9` theo quy ước đầu Mục 2."* (Hoặc bổ sung hộp `FileSecurityAndStorageSystem` vào Hình `2.9`.) |
| **RT — Hình `2.15`** | Chưa có mũi tên nét đứt từ `RegistrationShiftManager` sang `FacultyManagementSystem`. | Nếu giữ đúng vai trò gọi `retrySync(taskId)` từ `RegistrationShiftManager`, bổ sung mũi tên nét đứt `qua IFacultyManagementSystem` từ `RegistrationShiftManager` → `FacultyManagementSystem` (hoặc ghi chú rõ ở `2.15.2`: đóng ca tự động do `AsyncWorkerThread`/`ScheduledJobHandler` gọi `FacultyManagementSystem`, còn `RegistrationShiftManager` gọi khi retry thủ công). |
| **RT — Hình `3.2` (Mục `3.1.2`)** | Đường nối `AdminBrowserProcess → ApplicationServerProcess` chỉ ghi `HTTPS` (thiếu `/ SSE`). | Bổ sung thành `HTTPS / SSE` cho khớp Hình `3.1`, `DM Hình 4.1` và `DA Hình 2.1`. |
| **DM Hình `5.1` ↔ DA Mục `2.1.1` & Hình `2.1`** | `Internal Database Node` là `<<node>>` ở `DM 5.1` nhưng `<<device>>` ở `DA 2.1`; `DA 2.1` lồng `File Storage Node` & `Malware Scanner Node` trong `Application Server Node`. | Chọn thống nhất `<<device>>` (hoặc `<<node>>`) cho `Internal Database Node` giữa `DM 5.1` và `DA 2.1`; đồng thời thêm 1 câu ở `DA 2.1.1`: *"So với Khung nhìn triển khai mức tổng quan tại Mục 5.1 Tài liệu cơ chế thiết kế, Hình 2.1 tinh chỉnh phân bổ vật lý bằng việc đặt `Malware Scanner Node` (`clamd` container) và gắn volume `File Storage Node` trên cùng `Application Server Node` để tối ưu độ trễ quét tệp đồng bộ."* |
| **DE Hình `2.5.1` ↔ DM Hình `2.4.5a`** | `DM Hình 2.4.5a` có thao tác nội bộ `-markOverdueReports(periodId : String) : void` trên `BackgroundJobSchedulerSystem`, còn `DE Hình 2.5.1` không hiển thị. | Bổ sung `-markOverdueReports(periodId : String) : void` vào hộp `BackgroundJobSchedulerSystem` ở `DE Hình 2.5.1` (khớp đúng mô tả chữ đã có sẵn ở `DE 2.5.2`) — hoặc giữ nguyên và ghi chú `DE` chỉ hiện các thao tác công khai của interface. |
| **DE — Bảng `6.4` (dòng `Persistence`)** | Còn dính cặp dấu sao markdown `**AuditLogSystem**`. | Xóa 4 dấu `*` thành `AuditLogSystem`. |
| **Ghi chú bảo vệ kỹ thuật (không cần vẽ lại hình)** | 3 điểm dễ bị hỏi khi vấn đáp: (1) `Supplementary Spec 2.5.5` ghi *"khóa 20 phút / chờ 30 phút"* (`R-02`); (2) `SessionTokenStore` không phải lớp có sẵn của Spring; (3) `RT Hình 2.1` ghi nhãn `BCrypt` trên đường `AuthenticationProvider → UserDB`. | Ghi rõ 1–2 câu chú thích tại `DM 2.4.1`: thống nhất mốc khóa **30 phút** theo `R-02`; `SessionTokenStore` là thành phần tự định nghĩa; ở mức cài đặt Spring Security, `DaoAuthenticationProvider` dùng `UserDetailsService` để nạp tài khoản từ `UserDB` và dùng `BCryptPasswordEncoder` để đối chiếu `passwordHash`. |

---

## 4. Checklist Thứ tự Thực hiện Nhanh (Tối ưu công sức nhất)

1. **Bước 1 (15 phút — Sửa text 5 mục Nhóm A):**
   - `DE`: Sửa 2 đoạn `exportApprovedTopicsAndGroups` & `retrySync` ở Mục `2.2.2` (`[FIX-A3]`), xóa `**` ở Bảng `6.4`.
   - `DA`: Sửa dòng 4 (`SystemConfig`) & dòng 6 (`AuditLogSystem`) Bảng `T11` (`[FIX-A5]`); cập nhật `2.2.3.1` (`[FIX-A1]`) và Bảng `T14` (`[FIX-A4]`); thêm 1 câu giải trình lồng nút ở `2.1.1`.
   - `DM`: Cập nhật `2.4.1` (`[FIX-A1]`, `[FIX-A4]`) và `2.4.3` (`[FIX-A2]`).
   - `RT`: Cập nhật `2.8.2`, `2.11.2` (`[FIX-A2]`), `2.19.2` (`[FIX-A4]`), `3.3.5` (`[FIX-B1]`) và `3.4` (`[FIX-B5]`).
2. **Bước 2 (10 phút — Sửa text 4 mục Nhóm B trên `DM`):**
   - `DM 2.3` (dẫn chiếu `DA`), `2.4.5` (`[FIX-B1]` & `[FIX-B3]`), `2.4.6` (`[FIX-B4]`), `2.4.7` (`[FIX-B2]`).
3. **Bước 3 (Khi xuất PDF/DOCX nộp bài):**
   - Với `DE` và `DM`, nhớ **chỉ xuất Tab 1** (không kèm Tab ôn tập lý thuyết / ghi chú cũ phía sau).
