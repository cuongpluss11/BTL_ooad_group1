# 07 — Đánh giá Tính nhất quán, Ánh xạ & Nhật ký Sửa đổi Bộ 3 Tài liệu Thiết kế Kiến trúc (Assignment 3 — Nhóm 1)

> **Phạm vi đánh giá & đồng bộ (ngày 04/12/2026):**
> - **Bản gốc RT (Kiến trúc thực thi):** `Tài liệu mô tả kiến trúc thực thi` (Drive ID: `1MCKFv0ur1OWIR7jy3gxs6TvHePnm9KyaylW68ByurA4`, cập nhật `2026-12-04T01:05:54Z`)
>   - **Bản sao RT đã đồng bộ (v1.2):** [Tài liệu mô tả kiến trúc thực thi (v1.2 - Đồng bộ ánh xạ).docx](https://docs.google.com/document/d/1dEnp8xMPGRsATcJXcsGL-lKqHGMVmhze/edit) (Drive ID: `1dEnp8xMPGRsATcJXcsGL-lKqHGMVmhze`, thư mục `Thiết kế kiến trúc` `1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy`)
> - **Bản gốc DE (Phần tử thiết kế):** `Tài liệu về xác định các phần tử thiết kế` (Drive ID: `1gTrlX5qwtwRwCuwO_-DIl1jZknVmGQRhS5RjtAfS0rY`, cập nhật `2026-12-04T09:22:03Z`)
>   - **Bản sao DE đã đồng bộ (v1.6):** [Tài liệu về xác định các phần tử thiết kế (v1.6 - Đồng bộ ánh xạ).docx](https://docs.google.com/document/d/1w_HSgGAihrXe3-kKAS9PEBU9p8vka5YL/edit) (Drive ID: `1w_HSgGAihrXe3-kKAS9PEBU9p8vka5YL`, thư mục `Thiết kế kiến trúc` `1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy`)
> - **Bản gốc DM (Cơ chế thiết kế):** `Tài liệu về xác định các cơ chế thiết kế` (Drive ID: `1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA`, cập nhật `2026-12-04T08:33:13Z`)
>   - **Bản sao DM đã đồng bộ (v1.6):** [Tài liệu về xác định các cơ chế thiết kế (v1.6 - Đồng bộ ánh xạ).docx](https://docs.google.com/document/d/1XXL0pp2myUpyETI9lQgiX6ZP8r7Er7N4/edit) (Drive ID: `1XXL0pp2myUpyETI9lQgiX6ZP8r7Er7N4`, thư mục `Thiết kế kiến trúc` `1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy`)
> - **Chuẩn đối chiếu:** Bộ `baseline-logs/` (`00-INDEX-AND-KNOWN-CONFLICTS.md` → `06-MAPPING-AUDIT-AND-CHANGELOG.md`) trên repo `24020196/assignment-03-nckh`, toàn bộ **68 hình ảnh sơ đồ** (27 ảnh RT, 10 ảnh DE, 31 ảnh DM) và toàn bộ **30 open comments** còn mở trên 3 tài liệu Drive.

---

## 1. Tổng quan Kết quả Đánh giá Ánh xạ 3 chiều (`RT ↔ DE ↔ DM ↔ Baseline Logs`)

### 1.1. Các phần tử đã khớp 100% giữa 3 tài liệu
Kiểm kê đối chiếu tự động và rà soát thủ công xác nhận danh mục phần tử cốt lõi đã đồng nhất đầy đủ trên cả 3 tài liệu (không thiếu hoặc sai tên lớp):
- **40 lớp phân tích → Mô hình thiết kế:** 21 lớp giao diện (`*Form`, `*View` thuộc `Presentation`), 11 lớp điều khiển (`*Manager`, `*Coordinator` thuộc 6 gói hoạt động của `Application`), 20 lớp thực thể miền (thuộc 6 gói con của `Business Services::Domain`).
- **6 Hệ thống con & 6 Giao diện chuẩn tắc:** `UniversityDBSystem`, `FacultyManagementSystem`, `NotificationSystem`, `FileSecurityAndStorageSystem`, `BackgroundJobSchedulerSystem`, `AuditLogSystem` cùng 6 `I*System` và 4 hợp đồng DTO/enum (`FileData`, `AttachmentType`, `AuditEvent`, `AuditLogFilter`).
- **Tầng Lưu trữ & Thực thể kỹ thuật bền vững:** `DBManager`, 6 lớp `*DB` (`UserDB`, `ResearchTopicDB`, `EvaluationDB`, `InteractionDB`, `AdminDB`, `AttachmentDB`), cùng 3 thực thể kỹ thuật trên MySQL (`OutboxEvent`, `ScheduledJob`, `FacultySyncTask`).
- **Kiến trúc 4 tầng & 5 gói Middleware:** `Presentation` → `Application` → `Business Services` → `Middleware` (kèm phụ thuộc có chủ ý `Application → Security Framework` & `ORM & RDBMS Driver`); Hình `DE 5.1` ≡ `DM 3.1` và `DE 6.1` ≡ `DM 3.2` (trùng khớp MD5 100%, đã có đủ 3 mũi tên vào `Scheduler & Async Execution Engine`).
- **6 Tiến trình & 3 Nhóm luồng:** `ClientBrowserProcess`, `AdminBrowserProcess`, `ApplicationServerProcess` (`HttpRequestThread` `1..*`, `TaskSchedulerThread` `0..*`, `AsyncWorkerThread` `0..*`), `MySQLServerProcess`, `ClamAVProcess`, `BackupProcess`.
- **Chỉ tiêu NFR & Chính sách Sao lưu / Phục hồi:** Thống nhất mốc khóa tài khoản `30 phút` (`R-02`), hạn phúc khảo `07 ngày làm việc`, nhắc hẹn `30 phút`, đóng/mở cổng `≤ 01 phút`, đồng bộ Khoa `≤ 05 phút`, dung lượng tệp `5 MB` (CV) / `50 MB` (loại khác) theo `Supplementary Spec` v2.0, lưu `AuditLog ≥ 24 tháng`, `RPO = 0` (Loại 1), CSDL `RPO ≤ 15 phút` & Tệp `RPO ≤ 24 giờ` (Loại 2), `RTO ≤ 02 giờ`.

### 1.2. Tổng hợp 14 Nhóm Sai sót & Mâu thuẫn phát hiện (`C-01` → `C-14`)

| Mã | Mức độ | Tài liệu bị ảnh hưởng | Mô tả sai sót / mâu thuẫn ánh xạ | Trạng thái |
| :---: | :---: | :--- | :--- | :---: |
| **C-01** | **Nghiêm trọng** | **RT** (Mục `2.1.1` Hình `2.1` & Mục `2.1.2`) | Vi phạm quyết định `R-01`: Mục 2.1 văn bản và Hình 2.1 vẫn mô tả đăng nhập gọi `AuthenticationProvider → University REST mock` và `AuthenticationManager → IUniversityDBSystem` để lấy định danh & khởi tạo tài khoản lần đầu. | **Đã sửa (Text + Ảnh)** |
| **C-02** | **Nghiêm trọng** | **DM** (Mục `2.4.1`, Hình `2.4.1a`) | Hình `2.4.1a` vẫn là sơ đồ Visual Paradigm cũ trước `R-01` (còn `IUniversityDBSystem.getAccountIdentity`, `AccountIdentityDTO`, `UserDB.createAccount`, thiếu `passwordHash`, `AccountStatusEnum`, `saveLoginAttemptState`). | **Đã sửa (Thay ảnh chuẩn 4 cấp độ)** |
| **C-03** | **Cao** | **DM** (Bảng `2.3`, Mục `2.4.2`, `2.4.6`, `4.1`, `5.1`) | Còn 5 vị trí tàn dư trước `R-01`: `AccountIdentityDTO` ở Bảng `2.3` và Mục `2.4.2`; cụm *"và định danh"* / *"định danh/học vụ"* ở `2.4.6` & `4.1`; mô tả `University DB System Node` ở `5.1` vẫn ghi *"cung cấp dịch vụ xác thực, thông tin định danh"*. | **Đã sửa** |
| **C-04** | **Cao** | **RT** (Hình `2.15` & Hình `2.19`) | Hình `2.15` (`RegistrationShiftManagementForm`) và Hình `2.19` (`UserAccountManagementForm`) vẽ nhầm tiến trình `ClientBrowserProcess` thay vì `AdminBrowserProcess`. | **Đã sửa (Ảnh)** |
| **C-05** | **Cao** | **RT** (Hình `3.1`) | Hình `3.1` thiếu mũi tên `TaskSchedulerThread --dispatches--> AsyncWorkerThread` so với `DM Hình 4.1` (khớp comment mở của Hoàng Xuân Lực). | **Đã sửa (Thay ảnh đồng bộ DM 4.1)** |
| **C-06** | **Cao** | **RT** (Mục `1.2` & `1.3`) | Mục `1.2` còn nhắc `hàng đợi bất đồng bộ (Message Queue), cơ chế bộ đệm truy vấn`. Mục `1.3` bị đứt chữ/nhảy vị trí 3 mốc NFR (`trong vòng )`, `tối đa ), đặt 50MB và`, `trong vòng  sau`). | **Đã sửa** |
| **C-07** | **Trung bình** | **RT** (17/19 hình lát cắt UC `2.2`, `2.4`–`2.19`) | 17 biểu đồ tiến trình Mục 2 ghi sai chính tả nhãn kết nối CSDL thành **`JDBC (qua JBA)`** thay vì **`JDBC (qua JPA)`**. | **Đã sửa (17 ảnh)** |
| **C-08** | **Trung bình** | **DE** (Bảng `3.2` & Bảng `6.4`) | Bảng `3.2` ghi `Business Services::FacultyManagement` và `Business Services::BackgroundJobScheduler` (thiếu `System`). Bảng `6.4` ghi `Audit Log System` (dư khoảng trắng). | **Đã sửa** |
| **C-09** | **Trung bình** | **DM** (Mục `4.2` — Bảng Thành phần hỗ trợ cơ chế `T14`) | Bảng `T14` bị **trùng 2 dòng** ở cuối (`AuthenticationProvider` và `FacultySyncWorker`); tên `TaskScheduler` chưa đồng nhất `Spring TaskScheduler`; dấu `:` ở `ApplicationServerProcess:`. | **Đã sửa** |
| **C-10** | **Trung bình** | **DM** (Mục `1.1`, Bảng `2.3`, Mục `2.4.1`–`2.4.6`) | Dư `)` ở `Khung nhìn Logic)`; Bảng `2.3` sót `Secure File Storage` & `Transaction Isolation`; Mục `2.4.2` sót *"minh chứng khiếu nại điểm"* (`R-03`); còn 5 cụm `(Chèn Hình 2.4.5a/b, 2.4.6a/b)`; 2 tiêu đề phụ `2.4.3` bằng tiếng Anh; thiếu 12 dòng chú thích `Hình 2.4.x:`; ảnh `2.4.6a` dính liền văn bản. | **Đã sửa** |
| **C-11** | **Trung bình** | **RT** (Mục `3.1.2`, `3.3.2`–`3.3.6`) | Thiếu chú thích văn bản `Hình 3.2`–`3.6` dưới các hình Mục 3; ảnh `3.3.6` đánh nhảy số thành `Hình 3.7. Vòng đời BackupProcess` ngay sau `Hình 3.5`. | **Đã sửa (Ảnh + Caption)** |
| **C-12** | **Thấp** | **DE** (Mục `1.4`, `2.3.2`, `2.4.1`, `6.4`) | Mục `2.3.2` còn sót mã review nội bộ `"Theo E08,"`; Mục `1.4` thiếu TLTK `[8]`; lỗi gõ `2.4.1.Biểu đồ` và `theo vai trò..`. | **Đã sửa** |
| **C-13** | **Trung bình** | **DE** & **DM** (Cấu trúc nhiều Tab Google Docs) | Khi xuất `.docx`, DE dính thêm Tab 2 ôn tập lý thuyết và DM dính thêm Tab 2–3 ghi chú ôn tập lỗi thời (`5 *DB`, `4 gói Middleware`, `REST API giả lập của Trường`). | **Đã sửa (Chỉ giữ Tab 1)** |
| **C-14** | **Thấp** | **DE** (`2.6.1`, `2.2.1`, `2.3.1`) & **RT** (`2.5`, `3.1.2`) | Điểm thẩm mỹ/ký pháp nhẹ trên nguồn `.vpp` (xem Mục 4). | **Ghi nhận cho nguồn `.vpp`** |

---

## 2. Chi tiết Nguyên văn Lỗi TRƯỚC & SAU khi Sửa (Kèm từ khóa tìm `Ctrl+F`)

> **Cách dùng:** Mở từng tài liệu gốc trên Google Docs, nhấn `Ctrl+F` với **Từ khóa tìm nhanh**, đối chiếu đúng đoạn **TRƯỚC khi sửa** và thay bằng đoạn **SAU khi sửa** (hoặc dùng trực tiếp 3 bản sao `.docx` đã chỉnh sẵn trong thư mục `Thiết kế kiến trúc`).

---

### 2.1. Tài liệu mô tả kiến trúc thực thi (RT — `1MCKFv0ur1OWIR7jy3gxs6TvHePnm9KyaylW68ByurA4`)

#### [RT-01] Bảng Lịch sử sửa đổi (Mục `Lịch sử sửa đổi`, dòng 6)
- **Thao tác:** Bổ sung dòng phiên bản mới vào bảng lịch sử.
- **SAU khi sửa:**
  > `Nhóm 1 (Rà soát ánh xạ)` | `04/12/2026` | `Đồng bộ ánh xạ với Tài liệu Phần tử & Cơ chế thiết kế (R-01 Mục 2.1 & Hình 2.1; sửa 17 hình JBA→JPA; sửa Hình 2.15/2.19 sang AdminBrowserProcess; bổ sung mũi tên dispatches Hình 3.1; sửa số liệu NFR Mục 1.3, Mục 1.2 & đánh số Hình 3.2–3.6)` | `1.2`

#### [RT-02] Mục `1.2. Đối tượng dự kiến và đề xuất cách đọc` (Mã `C-06`)
- **Từ khóa `Ctrl+F`:** `Message Queue`
- **TRƯỚC khi sửa:**
  > Phần nội dung kỹ thuật tiếp theo của tài liệu miêu tả sự phân phối hệ thống thành các luồng điều khiển nhẹ (`<<thread>>`) và các tiến trình độc lập (`<<process>>`). Tổ chức Mục 2 theo từng ca sử dụng trọng tâm kiến trúc và Mục 3 theo bức tranh tương tranh tổng thể, làm rõ các chế độ giao tiếp giữa các tiến trình như lời gọi đồng bộ qua RESTful API, **chuyển tiếp tin nhắn qua hàng đợi bất đồng bộ (Message Queue), cơ chế bộ đệm truy vấn** và đồng bộ hóa giao dịch nguyên tử.
- **SAU khi sửa:**
  > Phần nội dung kỹ thuật tiếp theo của tài liệu miêu tả sự phân phối hệ thống thành các luồng điều khiển nhẹ (`<<thread>>`) và các tiến trình độc lập (`<<process>>`). Tổ chức Mục 2 theo từng ca sử dụng trọng tâm kiến trúc và Mục 3 theo bức tranh tương tranh tổng thể, làm rõ các chế độ giao tiếp giữa các tiến trình như lời gọi đồng bộ qua RESTful API, **xử lý công việc bất đồng bộ lưu bền vững trên CSDL (OutboxEvent, FacultySyncTask, ScheduledJob), kênh đẩy thời gian thực SSE** và đồng bộ hóa giao dịch nguyên tử.
- **Lý do:** Hệ thống không dùng Message Queue rời và không dùng `TopicCache` (khớp RT `2.2.2`, `2.7.2`, DE `2.2.2`/`2.3.2`, DM `2.4.4`–`2.4.6`).

#### [RT-03] Mục `1.3. Phạm vi dự án` (Mã `C-06`)
- **Từ khóa `Ctrl+F`:** `đặt 50MB` hoặc `trong vòng )`
- **TRƯỚC khi sửa:**
  > Hệ thống được phát triển dưới dạng một ứng dụng Web phân tán theo mô hình Client–Server. Người dùng cuối tương tác với hệ thống qua mạng Internet/Intranet thông qua các thiết bị thông minh (PC, Laptop, Máy tính bảng, Điện thoại thông minh) bằng trình duyệt Web qua kết nối mã hóa HTTPS (TLS 1.3). Hệ thống số hóa toàn diện vòng đời hoạt động NCKH tại trường đại học: từ công bố lịch trình đợt NCKH (tự động đóng/mở cổng nghiệp vụ **trong vòng ),** đề xuất và thẩm định phê duyệt đề tài, mở ca đăng ký nguyện vọng, xét duyệt hồ sơ năng lực sinh viên (kiểm soát giao dịch nguyên tử trần chỉ tiêu 01 - 05 sinh viên/đề tài), nộp và theo dõi báo cáo tiến độ/tổng kết (kèm quét mã độc tệp tải lên **tối đa ), đặt 50MB và** nhắc lịch hẹn trao đổi trước 30 phút, cho đến phân công hội đồng độc lập, chấm điểm nghiệm thu đồng thời, xử lý phúc khảo và tự động đồng bộ dữ liệu sang Hệ thống Quản lý của Khoa **trong vòng  sau** khi đóng ca đăng ký.
- **SAU khi sửa:**
  > Hệ thống được phát triển dưới dạng một ứng dụng Web phân tán theo mô hình Client–Server. Người dùng cuối tương tác với hệ thống qua mạng Internet/Intranet thông qua các thiết bị thông minh (PC, Laptop, Máy tính bảng, Điện thoại thông minh) bằng trình duyệt Web qua kết nối mã hóa HTTPS (TLS 1.3). Hệ thống số hóa toàn diện vòng đời hoạt động NCKH tại trường đại học: từ công bố lịch trình đợt NCKH (tự động đóng/mở cổng nghiệp vụ **trong vòng 01 phút),** đề xuất và thẩm định phê duyệt đề tài, mở ca đăng ký nguyện vọng, xét duyệt hồ sơ năng lực sinh viên (kiểm soát giao dịch nguyên tử trần chỉ tiêu 01 - 05 sinh viên/đề tài), nộp và theo dõi báo cáo tiến độ/tổng kết (kèm quét mã độc tệp tải lên **tối đa 50MB), đặt và** nhắc lịch hẹn trao đổi trước 30 phút, cho đến phân công hội đồng độc lập, chấm điểm nghiệm thu đồng thời, xử lý phúc khảo và tự động đồng bộ dữ liệu sang Hệ thống Quản lý của Khoa **trong vòng 05 phút sau** khi đóng ca đăng ký.
- **Lý do:** Khôi phục 3 chỉ số NFR (`01 phút`, `50MB`, `05 phút`) bị rớt/nhảy chữ khi biên tập.

#### [RT-04] Mục `2.1.2. Mô tả các phần tử tiến trình` — Đoạn `Luồng HttpRequestThread` (Mã `C-01`)
- **Từ khóa `Ctrl+F`:** `REST API giả lập Nhà trường`
- **TRƯỚC khi sửa:**
  > Luồng HttpRequestThread: **Điều phối xác thực qua AuthenticationProvider với REST API giả lập Nhà trường; kiểm tra Account, khởi tạo tài khoản và AccountRole lần đầu nếu hợp lệ, cấp opaque token và ghi audit.** Có nhiều thể hiện trong HTTP pool, được tái sử dụng.
- **SAU khi sửa:**
  > Luồng HttpRequestThread: **Điều phối xác thực qua AuthenticationProvider (Spring Security + UserDetailsService + BCrypt) truy vấn trực tiếp các tài khoản đã khởi tạo sẵn trên UserDB; kiểm tra trạng thái khóa tạm thời, cập nhật bộ đếm thất bại qua UserDB, cấp opaque token và ghi audit.** Có nhiều thể hiện trong HTTP pool, được tái sử dụng.
- **Lý do:** Tuân thủ quyết định `R-01`, đồng bộ 100% với DE Mục `2.1.2` và DM Mục `2.4.1`.

#### [RT-05] Mục `2.1.2. Mô tả các phần tử tiến trình` — Đoạn `Thành phần hỗ trợ` (Mã `C-01`)
- **Từ khóa `Ctrl+F`:** `UniversityDBSystem cung cấp dữ liệu định danh`
- **TRƯỚC khi sửa:**
  > Thành phần hỗ trợ: **UniversityDBSystem cung cấp dữ liệu định danh chỉ đọc qua IUniversityDBSystem; dịch vụ xác thực REST giả lập là bên ngoài, không phải một process nội bộ**
- **SAU khi sửa:**
  > Thành phần hỗ trợ: **Xác thực đăng nhập được thực hiện hoàn toàn nội bộ trên UserDB (MySQLServerProcess) thông qua AuthenticationProvider và SessionTokenStore; không gọi IUniversityDBSystem hay dịch vụ REST Nhà trường trong luồng đăng nhập (tuân thủ R-01, đồng bộ DE Mục 2.1.2 và DM Mục 2.4.1).**
- **Lý do:** Loại bỏ tàn dư trước `R-01`; `IUniversityDBSystem` chỉ dùng cho `StudentProfileManager` (UC 2.3).

#### [RT-06] Các hình ảnh đã sửa trên RT (Mã `C-01`, `C-04`, `C-05`, `C-07`, `C-11`)
| Vị trí hình | Nội dung lỗi trên ảnh TRƯỚC khi sửa | Nội dung SAU khi sửa |
| :--- | :--- | :--- |
| **Hình 2.1** (Mục `2.1.1`) | Vẽ `AuthenticationManager → UniversityDBSystem → University REST mock` và `AuthenticationProvider → University REST mock`. | Gỡ `UniversityDBSystem` & `University REST mock`, thay bằng `<<Persistence>> UserDB` với `AuthenticationProvider --BCrypt--> UserDB` và `AuthenticationManager --trạng thái khóa--> UserDB`. |
| **17 hình UC:** `2.2`, `2.4`, `2.5`, `2.6`, `2.7`, `2.8`, `2.9`, `2.10`, `2.11`, `2.12`, `2.13`, `2.14`, `2.15`, `2.16`, `2.17`, `2.18`, `2.19` | Nhãn mũi tên giữa `ApplicationServerProcess` → `MySQLServerProcess` ghi sai chính tả: **`JDBC (qua JBA)`**. | Đổi toàn bộ 17 hình thành **`JDBC (qua JPA)`**. |
| **Hình 2.15** (Mục `2.15.1`) & **Hình 2.19** (Mục `2.19.1`) | Hộp tiến trình bên trái vẽ nhầm **`ClientBrowserProcess`** (trong khi text `2.15.2`/`2.19.2` và Bảng `T03` ghi `AdminBrowserProcess`). | Đổi hộp tiến trình sang **`AdminBrowserProcess`**. |
| **Hình 3.1** (Mục `3.1.1`) | Thiếu mũi tên `dispatches` giữa `TaskSchedulerThread` và `AsyncWorkerThread`. | Thay bằng ảnh đồng bộ với `DM Hình 4.1` đã có mũi tên `TaskSchedulerThread --dispatches--> AsyncWorkerThread`. |
| **Hình 3.6** (Mục `3.3.6`) | Tiêu đề trong ảnh ghi nhảy số **`Hình 3.7. Vòng đời BackupProcess`** (sau `Hình 3.5`). | Đổi tiêu đề trong ảnh thành **`Hình 3.6. Vòng đời BackupProcess`**. |

#### [RT-07] Bổ sung 5 dòng chú thích hình bị thiếu ở Mục `3` (Mã `C-11`)
- **TRƯỚC khi sửa:** Dưới các ảnh tại Mục `3.1.2`, `3.3.2`, `3.3.3`, `3.3.4`, `3.3.6` không có dòng văn bản chú thích `Hình 3.x:`.
- **SAU khi sửa (chèn ngay dưới mỗi ảnh tương ứng):**
  - Mục `3.1.2`: `Hình 3.2: Phân bổ các phần tử thiết kế vào tiến trình`
  - Mục `3.3.2`: `Hình 3.3: Trình tự khởi tạo kiến trúc`
  - Mục `3.3.3`: `Hình 3.4: Vòng đời ngữ cảnh web và xử lý request`
  - Mục `3.3.4`: `Hình 3.5: Vòng đời công việc nền và luồng xử lý`
  - Mục `3.3.6`: `Hình 3.6: Vòng đời tác vụ sao lưu (BackupProcess)`

---

### 2.2. Tài liệu về xác định các phần tử thiết kế (DE — `1gTrlX5qwtwRwCuwO_-DIl1jZknVmGQRhS5RjtAfS0rY`)

#### [DE-01] Cấu trúc Tab Google Docs (Mã `C-13`)
- **Từ khóa `Ctrl+F`:** `XÁC ĐỊNH CÁC PHẦN TỬ THIẾT KẾ` (cuối tài liệu, sau `Phụ lục I. Từ điển thuật ngữ`)
- **TRƯỚC khi sửa:** File xuất `.docx` dính thêm toàn bộ Tab 2 (*"XÁC ĐỊNH CÁC PHẦN TỬ THIẾT KẾ — TỔNG HỢP CƠ SỞ LÝ THUYẾT VÀ LƯU Ý QUAN TRỌNG"*, 10 mục ôn tập lý thuyết).
- **SAU khi sửa:** Tách sạch, chỉ giữ duy nhất **Tab 1** (kết thúc tại hết `Phụ lục I. Từ điển thuật ngữ`).

#### [DE-02] Bảng Lịch sử sửa đổi (Mục `Lịch sử sửa đổi`, dòng 10)
- **Thao tác:** Bổ sung dòng phiên bản mới.
- **SAU khi sửa:**
  > `Nhóm 1 (Rà soát ánh xạ)` | `04/12/2026` | `Đồng bộ ánh xạ với Tài liệu Cơ chế thiết kế & Kiến trúc thực thi (chuẩn hóa tên gói sở hữu Bảng 3.2 & Bảng 6.4, gỡ mã nội bộ E08, bổ sung TLTK [8], dọn lỗi trình bày và loại bỏ Tab ghi chú ôn tập)` | `1.6`

#### [DE-03] Mục `1.4. Tài liệu tham khảo` (Mã `C-12`)
- **Từ khóa `Ctrl+F`:** `[7] Tài liệu phân tích ca sử dụng`
- **TRƯỚC khi sửa:** Danh sách dừng ở `[7]`, thiếu tham chiếu đến `Tài liệu xác định các cơ chế thiết kế` dù Mục `2.1.2` và `6.4` trích dẫn trực tiếp.
- **SAU khi sửa (bổ sung ngay dưới mục `[7]`):**
  > `[8] Tài liệu xác định các cơ chế thiết kế (Identify Design Mechanisms) của Hệ thống quản lý sinh viên nghiên cứu khoa học (Nhóm 1, 17/11/2026).`

#### [DE-04] Mục `2.3.2. Mô tả giao diện hệ thống con` (`INotificationSystem`, Mã `C-12`)
- **Từ khóa `Ctrl+F`:** `Theo E08`
- **TRƯỚC khi sửa:**
  > ...Trạng thái gửi và trạng thái đọc của từng người nhận được tách riêng qua thực thể NotificationRecipient với ràng buộc duy nhất (notificationId, accountId). **Theo E08,** TopicCatalogManager chỉ sử dụng giao diện này cho nghiệp vụ đề xuất/cập nhật đề tài, không phát sinh thông báo khi tra cứu danh mục thuần túy.
- **SAU khi sửa:**
  > ...Trạng thái gửi và trạng thái đọc của từng người nhận được tách riêng qua thực thể NotificationRecipient với ràng buộc duy nhất (notificationId, accountId). **TopicCatalogManager** chỉ sử dụng giao diện này cho nghiệp vụ đề xuất/cập nhật đề tài, không phát sinh thông báo khi tra cứu danh mục thuần túy.
- **Lý do:** Gỡ mã review nội bộ `E08` còn sót trong bản nộp chính thức.

#### [DE-05] Mục `2.4.1` — Tiêu đề mục (Mã `C-12`)
- **Từ khóa `Ctrl+F`:** `2.4.1.Biểu đồ`
- **TRƯỚC khi sửa:** `2.4.1.Biểu đồ`
- **SAU khi sửa:** `2.4.1. Biểu đồ`

#### [DE-06] Mục `3` — Bảng `3.2 — Các phần tử thiết kế phát sinh từ cơ chế phân tích` (Dòng 6 & Dòng 7, Mã `C-08`)
- **Từ khóa `Ctrl+F`:** `Business Services::FacultyManagement` và `Business Services::BackgroundJobScheduler`
- **TRƯỚC khi sửa:**
  - Dòng 6: `FacultySyncTask` | `Hệ thống ngoài (đồng bộ bền vững sang Khoa)` | **`Business Services::FacultyManagement`**
  - Dòng 7: `ScheduledJob` | `Tiến trình nền (lập lịch bền vững và phục hồi)` | **`Business Services::BackgroundJobScheduler`**
- **SAU khi sửa:**
  - Dòng 6: `FacultySyncTask` | `Hệ thống ngoài (đồng bộ bền vững sang Khoa)` | **`Business Services::FacultyManagementSystem`**
  - Dòng 7: `ScheduledJob` | `Tiến trình nền (lập lịch bền vững và phục hồi)` | **`Business Services::BackgroundJobSchedulerSystem`**
- **Lý do:** Đồng nhất 100% tên gói sở hữu subsystem với Bảng `4.1`, Mục `6.2`, Hình `6.1` và DM Mục `3.2.2`.

#### [DE-07] Mục `6.4. Cơ hội tái sử dụng` — Bảng tái sử dụng (Dòng `Persistence`, Mã `C-08`)
- **Từ khóa `Ctrl+F`:** `Audit Log System`
- **TRƯỚC khi sửa:**
  > `Persistence` | `Các lớp điều khiển tầng Application và 5 hệ thống con (NotificationSystem, FileSecurityAndStorageSystem, BackgroundJobSchedulerSystem, FacultyManagementSystem, **Audit Log System**) để lưu trữ và truy xuất toàn bộ 20 thực thể thuộc gói Domain`
- **SAU khi sửa:**
  > `Persistence` | `Các lớp điều khiển tầng Application và 5 hệ thống con (NotificationSystem, FileSecurityAndStorageSystem, BackgroundJobSchedulerSystem, FacultyManagementSystem, **AuditLogSystem**) để lưu trữ và truy xuất toàn bộ 20 thực thể thuộc gói Domain`

#### [DE-08] Mục `6.4. Cơ hội tái sử dụng` — Đoạn văn dưới bảng (Mã `C-12`)
- **Từ khóa `Ctrl+F`:** `vai trò..`
- **TRƯỚC khi sửa:** `...và tầng Application sử dụng để khai báo phân quyền theo vai trò.. ORM & RDBMS Driver...`
- **SAU khi sửa:** `...và tầng Application sử dụng để khai báo phân quyền theo vai trò. ORM & RDBMS Driver...`

---

### 2.3. Tài liệu về xác định các cơ chế thiết kế (DM — `1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA`)

#### [DM-01] Cấu trúc Tab Google Docs (Mã `C-13`)
- **Từ khóa `Ctrl+F`:** `Xử lý yêu cầu nghiệp vụ:` và `Nền tảng cần nhớ` (cuối tài liệu, sau Mục `5.2`)
- **TRƯỚC khi sửa:** File xuất `.docx` dính thêm Tab 2 & Tab 3 chứa ghi chú ôn tập cũ (còn thông tin sai/lỗi thời: `5 *DB`, `4 gói Middleware`, `AuthenticationProvider xác thực qua REST API giả lập của Trường`, `IUniversityDBSystem chỉ lấy định danh`).
- **SAU khi sửa:** Tách sạch, chỉ giữ duy nhất **Tab 1** (kết thúc tại hết Mục `5.2. Ánh xạ tiến trình – nút`).

#### [DM-02] Bảng Lịch sử sửa đổi (Mục `Lịch sử sửa đổi`, dòng 16)
- **SAU khi sửa:**
  > `Nhóm 1 (Rà soát ánh xạ)` | `04/12/2026` | `Đồng bộ ánh xạ với Tài liệu Phần tử thiết kế & Kiến trúc thực thi (thay Hình 2.4.1a chuẩn R-01, gỡ tàn dư AccountIdentityDTO/xác thực Trường ở Bảng 2.3/2.4.2/2.4.6/4.1/5.1, xóa 2 dòng trùng Bảng 4.2, bổ sung đầy đủ chú thích Hình 2.4.x và bỏ Tab ghi chú cũ)` | `1.6`

#### [DM-03] Mục `1.1. Mục đích` (Mã `C-10`)
- **Từ khóa `Ctrl+F`:** `Khung nhìn Logic)`
- **TRƯỚC khi sửa:**
  > Tài liệu đồng thời mô tả cấu trúc và hành vi của các cơ chế được lựa chọn, đồng thời cập nhật những khung nhìn kiến trúc liên quan, bao gồm **Khung nhìn Logic),** Khung nhìn Tiến trình và Khung nhìn Triển khai.
- **SAU khi sửa:**
  > Tài liệu đồng thời mô tả cấu trúc và hành vi của các cơ chế được lựa chọn, đồng thời cập nhật những khung nhìn kiến trúc liên quan, bao gồm **Khung nhìn Logic,** Khung nhìn Tiến trình và Khung nhìn Triển khai.

#### [DM-04] Mục `2.3. Bảng ánh xạ giữa Cơ chế phân tích, Cơ chế thiết kế và Cơ chế cài đặt` (Dòng `Bảo mật`, `Giao dịch & đồng thời`, `Giao tiếp hệ thống ngoài`, Mã `C-03` & `C-10`)
- **Từ khóa `Ctrl+F`:** `AccountIdentityDTO` và `Malware Scanning`
- **TRƯỚC khi sửa:**
  - Dòng `Bảo mật` (cột *Cơ chế thiết kế*): `Authentication; Session Management; RBAC; Object-level Authorization; Intrusion Detection; File Validation; Malware Scanning`
  - Dòng `Giao dịch & đồng thời` (cột *Cơ chế thiết kế*): `Declarative Transaction Management; Pessimistic/Optimistic Locking; Unique Constraint; Idempotency`
  - Dòng `Giao tiếp hệ thống ngoài` (cột *Cơ chế cài đặt*): `UniversityDBSystem, FacultyManagementSystem, **AccountIdentityDTO,** Spring RestClient, JSON/HTTPS, FacultySyncTask.`
- **SAU khi sửa:**
  - Dòng `Bảo mật` (cột *Cơ chế thiết kế*): `Authentication; Session Management; RBAC; Object-level Authorization; Intrusion Detection; File Validation; Malware Scanning**; Secure File Storage**`
  - Dòng `Giao dịch & đồng thời` (cột *Cơ chế thiết kế*): `Declarative Transaction Management; Pessimistic/Optimistic Locking; Unique Constraint; Idempotency**; Transaction Isolation**`
  - Dòng `Giao tiếp hệ thống ngoài` (cột *Cơ chế cài đặt*): `UniversityDBSystem, FacultyManagementSystem, Spring RestClient, JSON/HTTPS, FacultySyncTask.`

#### [DM-05] Mục `2.4.1. Bảo mật` — Hình `2.4.1a` & Chú thích Hình `2.4.1e` (Mã `C-02` & `C-10`)
- **Từ khóa `Ctrl+F`:** `Hình 2.4.1a` và `Hình 2.4.1d`
- **Hình `2.4.1a`:**
  - **TRƯỚC khi sửa:** Sơ đồ Visual Paradigm cũ vẽ `AuthenticationManager --uses--> IUniversityDBSystem (+getAccountIdentity : AccountIdentityDTO)` và `UserDB (+createAccount(identity : AccountIdentityDTO))`, thiếu `passwordHash`, `saveLoginAttemptState`, `AccountStatusEnum`.
  - **SAU khi sửa:** Thay bằng sơ đồ chuẩn 4 cấp độ `2.4.1a-security-static.png` (`AuthenticationProvider → UserDB.findByUsername`, `AuthenticationManager → UserDB.saveLoginAttemptState`, `Account.passwordHash`, `AccountStatusEnum`, bỏ `IUniversityDBSystem`).
- **Hình `2.4.1e`:**
  - **TRƯỚC khi sửa:** Ảnh sơ đồ tuần tự bảo mật tệp ngay dưới `Hình 2.4.1d` chưa có dòng chú thích bên dưới.
  - **SAU khi sửa (bổ sung ngay dưới ảnh):** `Hình 2.4.1e: Khung nhìn động bảo mật và lưu trữ tệp đính kèm`

#### [DM-06] Mục `2.4.2. Lưu trữ bền vững` — Đoạn văn ngay dưới Bảng ánh xạ `*DB` (Mã `C-03` & `C-10`)
- **Từ khóa `Ctrl+F`:** `Các kiểu AccountIdentityDTO`
- **TRƯỚC khi sửa:**
  > Các thực thể kỹ thuật ScheduledJob, FacultySyncTask và OutboxEvent cũng được lưu bền vững trên MySQL bằng JPA/Hibernate để bảo đảm khả năng phục hồi công việc nền và chống mất thông điệp. Các kiểu **AccountIdentityDTO,** FileData, AttachmentType, AuditEvent và AuditLogFilter là hợp đồng dữ liệu (DTO/enum), không ánh xạ thành bảng riêng. Tệp đính kèm của **hồ sơ sinh viên, báo cáo tiến độ và tài liệu đề tài** được tham chiếu tới thực thể AttachmentMetadata (fileId, storageKey) quản lý qua AttachmentDB, bảo đảm kiểm soát phân quyền tải xuống và không để lộ URL trực tiếp của kho tệp.
- **SAU khi sửa:**
  > Các thực thể kỹ thuật ScheduledJob, FacultySyncTask và OutboxEvent cũng được lưu bền vững trên MySQL bằng JPA/Hibernate để bảo đảm khả năng phục hồi công việc nền và chống mất thông điệp. Các kiểu **FileData, AttachmentType, AuditEvent và AuditLogFilter** là hợp đồng dữ liệu (DTO/enum), không ánh xạ thành bảng riêng. Tệp đính kèm của **hồ sơ sinh viên, báo cáo tiến độ, tài liệu đề tài và minh chứng khiếu nại điểm** được tham chiếu tới thực thể AttachmentMetadata (fileId, storageKey) quản lý qua AttachmentDB, bảo đảm kiểm soát phân quyền tải xuống và không để lộ URL trực tiếp của kho tệp.

#### [DM-07] Mục `2.4.3. Quản lý giao dịch và đồng thời` — Tiêu đề phụ tiếng Anh & 4 chú thích hình (Mã `C-10`)
- **Từ khóa `Ctrl+F`:** `Dynamic View: Transaction Execution` và `Dynamic View: Concurrent Student Approval`
- **TRƯỚC khi sửa:**
  - Dưới ảnh tĩnh `2.4.3a`: chưa có chú thích hình.
  - Tiêu đề phụ 2: **`Dynamic View: Transaction Execution`** (và chưa có chú thích hình dưới ảnh).
  - Tiêu đề phụ 3: **`Dynamic View: Concurrent Student Approval`** (và chưa có chú thích hình dưới ảnh).
  - Dưới ảnh `2.4.3d`: chưa có chú thích hình.
- **SAU khi sửa:**
  - Dưới ảnh `2.4.3a`: chèn `Hình 2.4.3a: Khung nhìn tĩnh cơ chế quản lý giao dịch và đồng thời`
  - Tiêu đề phụ 2: **`Khung nhìn động: Thực thi giao dịch (Transaction Execution)`** + dưới ảnh chèn `Hình 2.4.3b: Khung nhìn động thực thi giao dịch`
  - Tiêu đề phụ 3: **`Khung nhìn động: Phê duyệt sinh viên đồng thời (Concurrent Student Approval)`** + dưới ảnh chèn `Hình 2.4.3c: Khung nhìn động phê duyệt sinh viên đồng thời`
  - Dưới ảnh `2.4.3d`: chèn `Hình 2.4.3d: Khung nhìn động nhập điểm nghiệm thu đồng thời`

#### [DM-08] Mục `2.4.4. Giao tiếp` — 2 chú thích hình (Mã `C-10`)
- **Từ khóa `Ctrl+F`:** `Static View: Communication` và `Dynamic View: Send Notification`
- **TRƯỚC khi sửa:** Chưa có dòng chú thích hình dưới 2 ảnh `2.4.4a` và `2.4.4b`.
- **SAU khi sửa:**
  - Dưới ảnh tĩnh: `Hình 2.4.4a: Khung nhìn tĩnh cơ chế giao tiếp và thông báo`
  - Dưới ảnh động: `Hình 2.4.4b: Khung nhìn động gửi thông báo qua Transactional Outbox`

#### [DM-09] Mục `2.4.5. Tiến trình chạy ngầm` — Xóa placeholder `(Chèn Hình ...)` & thêm 2 chú thích (Mã `C-10`)
- **Từ khóa `Ctrl+F`:** `(Chèn Hình 2.4.5a)` và `(Chèn Hình 2.4.5b)`
- **TRƯỚC khi sửa:**
  - `Khung nhìn tĩnh (Static View: Background Processing) **(Chèn Hình 2.4.5a)**` (thiếu caption dưới ảnh)
  - `Khung nhìn động (Dynamic View: Scheduled Job Execution) **(Chèn Hình 2.4.5b)**` (thiếu caption dưới ảnh)
- **SAU khi sửa:**
  - `Khung nhìn tĩnh (Static View: Background Processing)` + dưới ảnh chèn `Hình 2.4.5a: Khung nhìn tĩnh cơ chế tiến trình chạy ngầm`
  - `Khung nhìn động (Dynamic View: Scheduled Job Execution)` + dưới ảnh chèn `Hình 2.4.5b: Khung nhìn động lập lịch, phục hồi và thực thi công việc nền`

#### [DM-10] Mục `2.4.6. Giao tiếp hệ thống ngoài` — Xóa placeholder, bỏ `"và định danh"`, sửa trùng số `2.4.6b`, tách paragraph ảnh (Mã `C-03` & `C-10`)
- **Từ khóa `Ctrl+F`:** `(Chèn Hình 2.4.6a)`, `Truy xuất dữ liệu học vụ và định danh`, `(Chèn Hình 2.4.6b — Kịch bản B)`
- **TRƯỚC khi sửa:**
  - Tiêu đề tĩnh: `Khung nhìn tĩnh (Static View: External System Communication) **(Chèn Hình 2.4.6a)**` (và ảnh `2.4.6a` dính liền trên cùng paragraph với đoạn `Cụm tích hợp chỉ đọc với Hệ thống Nhà trường...`)
  - Tiêu đề động 1: **`Khung nhìn động: Truy xuất dữ liệu học vụ và định danh (Chèn Hình 2.4.6b — Kịch bản A)`**
  - Tiêu đề động 2: **`Khung nhìn động: Đồng bộ dữ liệu sang Khoa (Chèn Hình 2.4.6b — Kịch bản B)`**
- **SAU khi sửa:**
  - Tiêu đề tĩnh: `Khung nhìn tĩnh (Static View: External System Communication)` → ảnh `2.4.6a` tách riêng đoạn → dưới ảnh chèn `Hình 2.4.6a: Khung nhìn tĩnh cơ chế giao tiếp hệ thống ngoài` → sau đó là đoạn `Cụm tích hợp chỉ đọc...`
  - Tiêu đề động 1: **`Khung nhìn động: Truy xuất dữ liệu học vụ sinh viên`** + dưới ảnh chèn `Hình 2.4.6b: Khung nhìn động truy xuất dữ liệu học vụ sinh viên`
  - Tiêu đề động 2: **`Khung nhìn động: Đồng bộ dữ liệu sang Khoa`** + dưới ảnh chèn `Hình 2.4.6c: Khung nhìn động đồng bộ dữ liệu sang Hệ thống Quản lý Khoa`

#### [DM-11] Mục `4.1. Các tiến trình` — Bullet `HttpRequestThread` (Mã `C-03`)
- **Từ khóa `Ctrl+F`:** `truy xuất định danh/học vụ`
- **TRƯỚC khi sửa:**
  > • HttpRequestThread: Tiếp nhận và xử lý yêu cầu HTTP, xác thực, phân quyền, **truy xuất định danh/học vụ,** điều phối nghiệp vụ, kiểm tra tệp, ghi audit và tạo bản ghi công việc bền vững...
- **SAU khi sửa:**
  > • HttpRequestThread: Tiếp nhận và xử lý yêu cầu HTTP, xác thực, phân quyền, **truy xuất dữ liệu học vụ,** điều phối nghiệp vụ, kiểm tra tệp, ghi audit và tạo bản ghi công việc bền vững...

#### [DM-12] Mục `4.2. Ánh xạ phần tử thiết kế vào các nhóm xử lý` — Bảng `Thành phần hỗ trợ cơ chế` (`T14`, Mã `C-09`)
- **Từ khóa `Ctrl+F`:** `Công cụ sao lưu` (xem 2 dòng ngay bên dưới) và `SSE Publisher`
- **TRƯỚC khi sửa:**
  - Dòng 4: **`TaskScheduler`** | `TaskSchedulerThread`
  - Dòng 8: `SSE Publisher` | **`ApplicationServerProcess: quản lý kết nối và phát sự kiện`**
  - Dòng 14 (dư/trùng dòng 1): **`AuthenticationProvider | HttpRequestThread`**
  - Dòng 15 (dư/trùng dòng 7): **`FacultySyncWorker | AsyncWorkerThread`**
- **SAU khi sửa:**
  - Dòng 4: **`Spring TaskScheduler`** | `TaskSchedulerThread`
  - Dòng 8: `SSE Publisher` | **`ApplicationServerProcess; quản lý kết nối và phát sự kiện`**
  - **Xóa bỏ hoàn toàn dòng 14 và dòng 15** (vì `AuthenticationProvider` đã có ở dòng 1 và `FacultySyncWorker` đã có ở dòng 7).

#### [DM-13] Mục `5.1. Các nút và đầu nối` — Đoạn `University DB System Node` (Mã `C-03`)
- **Từ khóa `Ctrl+F`:** `University DB System Node:`
- **TRƯỚC khi sửa:**
  > University DB System Node: **Đại diện cho hệ thống cung cấp dịch vụ xác thực, thông tin định danh và dữ liệu học vụ của Nhà trường. Trong phạm vi bài tập lớn, các dịch vụ được mô phỏng thông qua REST API sử dụng JSON và HTTPS. Việc truy xuất thông tin định danh và học vụ được thực hiện theo cơ chế chỉ đọc.**
- **SAU khi sửa:**
  > University DB System Node: **Đại diện cho hệ thống cung cấp dữ liệu học vụ sinh viên của Nhà trường (GPA/CPA, lớp, khóa học). Trong phạm vi bài tập lớn, dịch vụ được mô phỏng thông qua REST API chỉ đọc sử dụng JSON và HTTPS; việc xác thực đăng nhập được thực hiện nội bộ trên UserDB (Mục 2.4.1), không gọi sang nút này.**
- **Lý do:** Khớp 100% với Hình `5.1` ngay bên dưới (chỉ ghi `REST / HTTPS / Read-only data`), `R-01`, DM Mục `2.4.1`/`2.4.6` và DE Mục `2.1.2`.

---

## 3. Rà soát & Kết luận đối với các Open Comments trên Google Drive

| Tài liệu | Comment đang mở trên Drive | Đánh giá & Kết luận xử lý |
| :--- | :--- | :--- |
| **RT** | Hoàng Xuân Lực: *"thiếu mũi tên dispatches từ TaskSchedulerThread tới AsyncWorkerThread"* | **Đã xử lý xong** trên bản copy v1.2 (thay Hình `3.1` khớp DM Hình `4.1`). Có thể Resolve comment trên bản gốc sau khi gộp. |
| **DE** | Nguyễn Mạnh Cường & Hoàng Xuân Lực (các comment về `exportApprovedTopicsAndGroups : String`, `FacultySyncTask`, `NotificationRecipient`, `markAsRead`, `revokeNotification`, `uploadSecureAttachment`, `AttachmentMetadata`, `scheduleReportDeadlineJob`, `RBAC`, `sửa hình này`) | **Đã được thực hiện đầy đủ** trong văn bản & 6 sơ đồ ngữ cảnh hiện tại của DE (chỉ chưa nhấn Resolve trên Google Docs). |
| **DE** | Nguyễn Mạnh Cường: *"lưu ý giới hạn 5MB cho CV hiện chỉ ghi trong E mà chưa có trong Đặc tả bổ sung (50MB chung)..."* | **Đã kiểm chứng nguồn:** `Supplementary Specification.pdf` v2.0 (18/11/2026, Mục 6 *Supportability* — xem `01-REQUIREMENTS-NFR-GLOSSARY.md`) **đã quy định chính thức** *"dung lượng tệp tối đa 50MB / CV 5MB"*. Giữ nguyên quy định này là hoàn toàn hợp lệ. |
| **DE** | Nguyễn Mạnh Cường: *"Cập nhật biểu đồ Hình 2.1.1: Thêm AuthenticationManager nối IUniversityDBSystem và AccountIdentityDTO"* | **Comment cũ trước khi chốt `R-01` — KHÔNG áp dụng.** Hình `2.1.1` và Mục `2.1.2` hiện tại đã đúng chuẩn `R-01` (xác thực nội bộ qua `UserDB`, không gọi `IUniversityDBSystem`). Đề xuất Resolve và ghi chú *"Đã thay bằng R-01"*. |
| **DM** | Nguyễn Tuấn Lâm: *"bỏ RestClient nếu hệ thống mình ko gửi request đến hệ thống khác"* | **Phải GIỮ `Spring RestClient`:** Hệ thống có 2 luồng gửi HTTP request ra ngoài (`UniversityDBSystem` gửi `GET` read-only sang `UniversityAPI`, và `FacultyManagementSystem` gửi `POST` bất đồng bộ sang `FacultyAPI`), nhất quán ở DE `6.4`, DM `2.3`/`2.4.6`/`3.2.1`/`4.2` và RT Bảng `T04`. |
| **DM** | Nguyễn Mạnh Cường: *"vẽ lại User, SignInForm, ... University Authentication Service, IUniversityDBSystem..."* | **Comment cũ trước khi chốt `R-01` — KHÔNG áp dụng.** Hình `2.4.1b` hiện tại và Hình `2.4.1a` mới thay trên v1.6 đã tuân thủ chuẩn `R-01`. |
| **DM** | Nguyễn Mạnh Cường: *"xem xét đồng bộ lại giữa các tài liệu (RPO 24 giờ khi có sự cố hạ tầng)"* | **Đã kiểm chứng đồng bộ 100%** giữa `Supplementary Spec` v2.0, `DM` (Bảng `2.2`, Mục `2.4.2` Bảng `T06`) và `RT` (Mục `3.3.6`): Sự cố Loại 1 `RPO = 0`; Sự cố Loại 2 CSDL `RPO ≤ 15 phút` & Tệp `RPO ≤ 24 giờ`; `RTO ≤ 02 giờ`. |
| **DM** | Nguyễn Mạnh Cường: *"Đổi bội số TaskSchedulerThread và AsyncWorkerThread từ 1..* thành 0..*"* & *"thay đoạn UserDB... AdminDB"* | **Đã được thực hiện** trên Hình `4.1` (`0..*`) và Mục `2.4.2` (đủ 6 `*DB` gồm `AttachmentDB`). Có thể Resolve. |

---

## 4. Hạng mục nhỏ tùy chọn trên File nguồn Visual Paradigm (`.vpp`) & Tài liệu liên quan

1. **DE — Hình `2.6.1` (`AuditLogSystem`):** Đổi stereotype của `AuditLogSystem` từ `<<subsystem>>` sang `<<subsystem proxy>>` cho đồng nhất với 5 biểu đồ ngữ cảnh `2.1.1`–`2.5.1`.
2. **DE — Hình `2.2.1` & Hình `2.3.1`:** Có thể bổ sung mũi tên phụ thuộc liên hệ thống con (`BackgroundJobSchedulerSystem → IFacultyManagementSystem` và `BackgroundJobSchedulerSystem / AuditLogSystem / FileSecurityAndStorageSystem → INotificationSystem`) để phản chiếu 1-1 với Bảng `6.4` và Hình `2.4.1`/`2.5.1`/`2.6.1`.
3. **RT — Hình `2.5` (`ReportSubmissionForm`, `ReportTrackingManager`):** Bổ sung nhãn gói `(from Presentation)` và `(from Student & Lecturer Activities)` cho đồng nhất với các hình `2.2`–`2.4`, `2.6`–`2.19`.
4. **RT — Hình `3.2` (Mục `3.1.2`):** Đổi nhãn đường nối `AdminBrowserProcess → ApplicationServerProcess` từ `HTTPS` thành `HTTPS / SSE` để khớp Hình `3.1`, `DM Hình 4.1` và `DM Hình 5.1`.
5. **RT — Hình `3.3`–`3.6` (Mục `3.3`):** Nếu xuất lại từ PlantUML, thêm dấu `:` trước tên tiến trình (`:ApplicationServerProcess`, `:MySQLServerProcess`, `:ClamAVProcess`, `:BackupProcess`) cho đúng chuẩn ký pháp đối tượng Sequence Diagram; chốt rõ phương án frontend ở Bảng `T06` Mục `3.4`.
6. **Tài liệu mô tả kiến trúc phân tán (`1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI`):** Rà soát lại Mục `2.2.3.1` (*Xác thực và truy xuất định danh*) để đồng bộ theo `R-01`.
7. **Cập nhật `baseline-logs/05-DESIGN-MECHANISMS-AND-VIEWS.md` trên GitHub:** Tách `ScheduledJob` (`BackgroundJobSchedulerSystem`) và `FacultySyncTask` (`FacultyManagementSystem`) khỏi gói `Persistence` ở dòng 143 và bổ sung `FacultyManagementSystem` vào danh sách dùng `Scheduler & Async Execution Engine` ở dòng 149.
