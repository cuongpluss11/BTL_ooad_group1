# Phân chia Công việc Hiện thực hóa Tài liệu Thiết kế Ca sử dụng (19 UC - 192 Sơ đồ)

- **Dự án:** Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) - Nhóm 1 (UET - ĐHQGHN)
- **Tài liệu bản mẫu gốc:** `Thiết kế ca sử dụng (Bản mẫu hoàn chỉnh 19 UC - 192 sơ đồ).docx` và gói mã nguồn biểu đồ `diagrams-ucd-192-png-and-puml.zip` (thư mục Google Drive `assignment 03/Thiết kế chi tiết`)
- **Kho lưu trữ bản mẫu PlantUML & Mã nguồn thực thi:**
  - Mã PlantUML mẫu (Markdown): `../baseline-logs/10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md`, `10a` đến `10d`
  - Mã nguồn thực thi: `https://github.com/cuongpluss11/BTL_ooad_group1/tree/main/nckh-demo`
- **Hạn chót chung (Deadline):** **23:59 ngày 12/12/2026**

---

## 1. Nguyên tắc Phân chia và Chống chồng lấn Mã nguồn

1. **Gom nhóm theo chuỗi nghiệp vụ và cặp tác nhân liên kết chặt:** Mỗi thành viên phụ trách trọn một mạch nghiệp vụ khép kín (ví dụ: Đăng nhập và Bảo mật, Hồ sơ -> Đăng ký -> Phê duyệt SV, Nộp/Theo dõi báo cáo và Lịch hẹn, Quản trị viên và Điều phối lịch/hội đồng, Đánh giá hội đồng và Phúc khảo).
2. **Độc quyền sở hữu Controller, Manager và Subsystem (0% trùng lặp file khi sửa code):** Toàn bộ 15 `*ApiController`, 15 `*Manager/Coordinator` và 06 gói `subsystem/*` trong `nckh-demo` được chia tách rời hoàn toàn giữa 05 thành viên.
3. **Cơ chế Gatekeeper cho tệp dùng chung:** Các tệp hạ tầng hoặc bảng dùng chung (`UserDB.java`, `ResearchTopicDB.java`, `SecurityConfig.java`, `app.js`, `ui.js`, `db/migration/*`) chỉ có duy nhất 01 người giữ quyền gộp thay đổi để tránh xung đột Git/PR.
4. **Sở hữu Form/View theo ca sử dụng:** Thành viên phụ trách UC sở hữu mô-đun Form mang tên tương ứng trong bảng Mục 4. Form của UC khác được dẫn kèm để truy vết điểm tích hợp. Hai phần mở rộng `PeriodReportStatisticalView` và `SystemConfigAndErrorForm` thuộc nhóm công việc của Vũ Việt Dũng.

---

## 2. Bảng Phân công Tổng thể cho 05 Thành viên (Deadline: 12/12/2026)

| Thành viên (MSSV) | Phạm vi tài liệu phụ trách | Danh sách UC phụ trách | Số sơ đồ | Nhánh làm việc đề xuất |
| :--- | :--- | :--- | :---: | :--- |
| **Nguyễn Mạnh Cường** (`24020052`) | **03 UC** (Luồng Hồ sơ -> Đăng ký -> Phê duyệt SV) **+ Phần 3** (Hợp nhất Lớp, Hệ thống con, Phụ thuộc Gói & Kiểm chuẩn) | `UC 2.3`, `UC 2.4`, `UC 2.8` + **Phần 3** (`Hình 3.1`, `Hình 3.2`, `Bảng 3.1` - `3.3`) | **32** (`30 + 2`) | `docs/ucd-cuong-part3` |
| **Nguyễn Tuấn Lâm** (`24020196`) | **04 UC** (Đăng nhập, Bảo mật xác thực, Ẩn điểm, Khóa trường cốt lõi `NS-05`, Quét mã độc tệp) | `UC 2.1`, `UC 2.2`, `UC 2.7`, `UC 2.17` | **40** | `docs/ucd-lam-security` |
| **Hoàng Xuân Lực** (`24020214`) | **04 UC** (Chuỗi thực hiện NCKH của Sinh viên và tương tác trực tiếp GVHD: Báo cáo & Lịch hẹn) | `UC 2.5`, `UC 2.9`, `UC 2.16`, `UC 2.18` | **40** | `docs/ucd-luc-student` |
| **Vũ Việt Dũng** (`24020097`) | **04 UC** (Quản trị viên hệ thống, Ca đăng ký, Quản lý tài khoản RBAC, Điều phối Đợt & Phân công hội đồng) | `UC 2.13`, `UC 2.14`, `UC 2.15`, `UC 2.19` | **40** | `docs/ucd-dung-admin` |
| **Tạ Duy Anh** (`24020025`) | **04 UC** (Vòng đời Đánh giá Hội đồng, Chấm nghiệm thu `@Version`, Khiếu nại điểm & Phúc khảo độc lập) | `UC 2.6`, `UC 2.10`, `UC 2.11`, `UC 2.12` | **40** | `docs/ucd-duyanh-eval` |
| **Tổng cộng** | **19 UC + Phần 3** | Đủ `UC 2.1` đến `UC 2.19` + Hợp nhất toàn hệ thống | **192** | Gộp vào `main` trước 12/12 |

### Lịch mốc tiến độ chung (06/12/2026 - 12/12/2026)

| Mốc thời gian | Công việc bắt buộc hoàn thành |
| :--- | :--- |
| **06/12 - 07/12** | Cả 5 thành viên cấu hình xong Visual Paradigm theo Mục 3, đọc mã PlantUML mẫu và đối chiếu mã nguồn `nckh-demo` thuộc phần mình phụ trách. |
| **08/12 - 09/12** | Hoàn tất vẽ ít nhất 50% số sơ đồ (02 UC đầu của mỗi người) và kiểm tra chéo quy tắc bỏ stereotype phân tích + 2 ngăn trống của Class. |
| **10/12 (23:59)** | Hoàn thiện 100% 190 sơ đồ của 19 UC (mỗi UC đủ 05 bước x 02 hình Sequence/VOPC + văn bản diễn giải tích hợp cơ chế), bàn giao danh sách lớp/phương thức cho Cường làm Phần 3. |
| **11/12 (23:59)** | Cường hoàn thành Phần 3 (`Hình 3.1`, `Hình 3.2`, `Bảng 3.1`-`3.3`, Kiểm chuẩn); cả nhóm rà soát chéo lỗi đánh số hình, chữ ký phương thức và đồng bộ mã nguồn nếu phát sinh chỉnh sửa. |
| **12/12 (18:00 - 23:59)** | Ghép bản Word/Google Docs hoàn chỉnh, cập nhật Mục lục tự động, rà soát cuối và chốt nộp trước **23:59 ngày 12/12/2026**. |

---

## 3. Quy chuẩn Vẽ UML 2.5 (Visual Paradigm) Bắt buộc cho Cả nhóm

Mọi sơ đồ vẽ mới hoặc chỉnh sửa trên Visual Paradigm bắt buộc tuân thủ đầy đủ 03 nhóm quy tắc dưới đây để không bị trừ điểm các lỗi phổ biến đã ghi nhận ở tài liệu rút kinh nghiệm khóa trước.

### 3.1. Cài đặt "Vẽ class có 2 phần trống" trong Visual Paradigm (theo `Vẽ class có 2 phần trống.docx`)

Tạo **01 Project / Package chung** trước khi vẽ sơ đồ đầu tiên để tái sử dụng lớp giữa các VOPC và Phần 3. Thực hiện cài đặt chung ngay từ đầu (nếu bỏ qua sẽ phải chỉnh tay từng sơ đồ):

1. Mở menu **`Window` -> `Project Options` -> `Diagramming` -> `Class` -> tab `Presentation`**.
2. Thiết lập các mục thả xuống:
   - `Show attribute option`: **`Show all`**
   - `Show operation option`: **`Show all`**
   - `Show enumeration literal option`: **`Show all`**
   - `Show reception option`: **`Hide all`**
   - `Show type option`: **`Name only`**
   - `Visibility style`: **`UML`** (hiển thị `+`, `-`, `#`, `~`)
3. **Tích chọn (Checked):**
   - `Show empty compartments` *(bắt buộc để mọi Class luôn hiển thị đủ 03 ngăn: Tên lớp, Ngăn thuộc tính, Ngăn thao tác kể cả khi 1 hoặc 2 ngăn đang trống)*
   - `Show operation signature`
   - `Show operation parameter name`
   - `Show attribute initial value`
   - `Show template parameter`
   - `Show class member stereotype`
   - `Skip Model in fully-qualified owner signature`
4. **Bỏ tích (Unchecked):**
   - `Display as Robustness Analysis icon` *(bắt buộc tắt để không hiện biểu tượng tròn phân tích)*
   - `Show attribute multiplicity`, `Wrap class member`, `Show interface as ball`, `Show owner of class/package`, `Show attribute getter/setter`
5. Nhấn **`Apply`** -> **`OK`** và lưu Project.
6. **Cách chỉnh tay nếu đã lỡ vẽ Class trước khi cấu hình:** Chọn toàn bộ các Class trên sơ đồ -> Chuột phải -> **`Presentation Options`**:
   - Vào **`Receptions`** -> chọn **`Hide All`**.
   - Vào **`Class Members`** -> chọn **`Show All Class Members`**, tích **`Show Empty Compartments`**, **`Show Stereotypes`**, **`Show Constraints`**, và đảm bảo tắt **`Display as Robustness Analysis Icon`**.

### 3.2. Quy tắc Bỏ Stereotype Phân tích và Chuẩn hóa Stereotype UML 2.5

- **Cấm dùng tuyệt đối** các stereotype của pha Phân tích: `<<boundary>>`, `<<control>>`, `<<entity>>`, `<<Abstract>>`.
- **Cấm tự chế** các stereotype khung công nghệ không thuộc chuẩn UML 2.5 như `<<RestController>>`, `<<Express Controller>>`, `<<Service>>`, `<<Repository>>`, `<<DAO>>`, `<<DTO>>`.
- **Chỉ giữ lại** các stereotype chuẩn UML 2.5 khi đúng bản chất phần tử:
  - `<<Interface>>` cho 06 giao diện hệ thống con (`IUniversityDBSystem`, `IFacultyManagementSystem`, `INotificationSystem`, `IFileSecurityAndStorageSystem`, `IBackgroundJobSchedulerSystem`, `IAuditLogSystem`).
  - `<<enumeration>>` cho 20 kiểu liệt kê trong `domain/enums/` (nếu xuất hiện trên VOPC/Phần 3).
  - `<<exception>>` cho ngoại lệ miền/bảo mật (nếu có trên VOPC).
  - `<<subsystem>>` / `<<subsystem proxy>>` chỉ dùng khi vẽ ranh giới hệ thống con ở Phần 3.

### 3.3. Quy tắc Biểu đồ Tuần tự (Sequence) và VOPC chuẩn UML 2.5

- **Tên đối tượng trên Sequence Diagram bắt buộc có dấu hai chấm (`:`):** ví dụ `:AuthApiController`, `:AuthenticationManager`, `:UserDB`, `:IAuditLogSystem` (không viết trần `AuthenticationManager` thiếu dấu `:`).
- **Thông điệp phải là phương thức thiết kế thực (`camelCase`):** tuyệt đối không giữ `// responsibility()` của Report 2. Mỗi thông điệp ghi đúng dạng `tenPhuongThuc(thamSo : Kieu) : KieuTraVe` hoặc khớp tên phương thức canonical trong `Bảng 3.1` - `3.2` của `10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md`.
- **Quy tắc dung sai tên phương thức giữa Mã nguồn và Sơ đồ (Chấp nhận alias nhưng bắt buộc đúng hành vi):** Cho phép chấp nhận một số tên phương thức lệnh khác nhau nhẹ về cách đặt tên giữa mã nguồn `nckh-demo` và sơ đồ thiết kế (ví dụ: `register` vs `registerForTopic`, `decide` vs `approveRegistration`/`rejectRegistration`, `edit` vs `updateTopic`, `store`/`load` vs `uploadSecureAttachment`/`retrieveAttachment`, `schedule` vs `scheduleShiftJobs`) **với điều kiện bắt buộc**:
  1. **Đúng hành vi thiết kế trong sơ đồ:** thứ tự gọi, cơ chế bảo mật/kiểm quyền (`@PreAuthorize`, ownership), cơ chế khóa bi quan/lạc quan (`Account -> Topic`, `@Version`), trạng thái chuyển đổi, thông báo và ghi `AuditLog` phải khớp 100% với diễn giải và Sequence trong tài liệu.
  2. **Nhất quán giữa Sequence và VOPC/Phần 3 trong cùng tài liệu:** tên phương thức xuất hiện trên Sequence (`Hình 2.x.ka`) phải có mặt đúng tên đó trong ngăn thao tác của VOPC (`Hình 2.x.kb`) và `Hình 3.1`/`Bảng 3.1`–`3.2` (không viết một tên ở Sequence, tên khác ở VOPC).
  3. **Ghi chú ánh xạ nếu khác tên:** nếu tên phương thức trên sơ đồ là tên canonical từ `10a–10d` nhưng khác tên hàm thực thi trong `nckh-demo`, ghi chú rõ cặp ánh xạ (`tenSoDo -> tenMaNguon`) ở bảng kiểm chuẩn Phần 3 để người chấm đối chiếu được ngay.
- **Không đặt đồng thời giao diện và lớp cài đặt của Subsystem trên cùng một Sequence:** trong `Thiết kế ca sử dụng`, tầng Application chỉ gọi tới đường đời `:I*System` (ví dụ `:IFileSecurityAndStorageSystem`, `:INotificationSystem`, `:IAuditLogSystem`) và **không vẽ đường đời lớp nội bộ** (`:FileSecurityAndStorageSystem`, `:ClamAvScanClient`...) hay thông điệp đi ra từ `:I*System`.
- **Không đưa lớp `Database` vật lý vào Sequence của UC:** tầng `Application` gọi tới 06 lớp Persistence (`:UserDB`, `:ResearchTopicDB`, `:EvaluationDB`, `:InteractionDB`, `:AdminDB`); riêng `AttachmentDB` đóng gói trong `FileSecurityAndStorageSystem` nên không đưa vào VOPC của 19 UC.
- **Trình tự bắt buộc cho mỗi bước (1 đến 5) trong từng UC:** Biểu đồ Tuần tự (`Hình 2.x.ka`) -> Biểu đồ Lớp tham gia VOPC (`Hình 2.x.kb`) đặt ngay liền sau -> Đoạn văn diễn giải rõ cơ chế thiết kế vừa tích hợp.
- **Nhất quán ngôn ngữ:** Tên lớp, phương thức, tham số dùng tiếng Anh chuẩn (`camelCase`/`PascalCase`); ghi chú giải thích, nhãn nhánh `[guard]` và văn bản trình bày dùng tiếng Việt thống nhất, không pha trộn tùy tiện.

---

## 4. Chi tiết Phân công, Mã PlantUML Mẫu và Ánh xạ Mã nguồn `nckh-demo`

Tầng Presentation có 20 mô-đun trong `static/js/forms/` và `PeriodReportStatisticalView.js` trong `static/js/views/` theo tên Assignment 03. `research.js` và `oversight.js` ánh xạ route tới các mô-đun. Khi tra cứu sơ đồ, dùng tên Form và hàm export trong bảng dưới đây. Form đăng ký được gọi trên trang chi tiết đề tài, Form đề xuất được gọi trên trang đề tài hướng dẫn, còn Form nộp báo cáo được gọi ở tab Báo cáo của workspace. [Báo cáo kỹ thuật kiến trúc NCKH](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

**Phạm vi đối soát Assignment 03** gồm 19 UC và 192 sơ đồ trong bảng phân công. Trang khách, tên hiển thị theo ngôn ngữ, dữ liệu mẫu theo MSSV, đề tài mẫu mới, xem trước CV, chat, đính kèm và xem trước tệp chat, cùng thông báo tin nhắn được ghi dưới nhãn **Mở rộng demo ngoài Assignment 03**. Các Form, Controller hoặc subsystem dùng lại trong những luồng này là điểm tích hợp của bản demo. Danh mục mở rộng, sửa dữ liệu demo và chênh lệch schema được đối chiếu theo mục 4.10–4.13 của Baseline Log 17 và mục 2.5, 5.3–5.4 của báo cáo kỹ thuật. [Baseline Log 17](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md) · [Báo cáo kỹ thuật](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

> **Quy ước tra cứu mã PlantUML mẫu cho từng hình:**
> - Trong gói nén `diagrams-ucd-192-png-and-puml.zip` (Google Drive `assignment 03/Thiết kế chi tiết`), mỗi UC `2.X` có đúng **10 tệp** đặt trong thư mục `puml/`:
>   - `puml/Hinh_2_X_1a.puml` (Seq Bước 1: Subsystem Interfaces) và `puml/Hinh_2_X_1b.puml` (VOPC Bước 1)
>   - `puml/Hinh_2_X_2a.puml` (Seq Bước 2: Security) và `puml/Hinh_2_X_2b.puml` (VOPC Bước 2)
>   - `puml/Hinh_2_X_3a.puml` (Seq Bước 3: Persistence & Transaction) và `puml/Hinh_2_X_3b.puml` (VOPC Bước 3)
>   - `puml/Hinh_2_X_4a.puml` (Seq Bước 4: Distribution Web API & DTO) và `puml/Hinh_2_X_4b.puml` (VOPC Bước 4)
>   - `puml/Hinh_2_X_5a.puml` (Seq Bước 5: Final Integrated Design) và `puml/Hinh_2_X_5b.puml` (VOPC Bước 5)
> - Ngoài ra, toàn bộ mã PlantUML plaintext của từng hình cũng nằm sẵn trong thư mục `baseline-logs/` ở gốc repository `BTL_ooad_group1` (chỉ rõ số dòng bên dưới).
> - Đường dẫn mã nguồn viết gọn tương đối từ `nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/` (trừ khi ghi rõ `src/main/resources/` hoặc `src/test/`).

---

### 4.1. Nguyễn Mạnh Cường (`24020052`) — 03 UC (`2.3`, `2.4`, `2.8`) + Phần 3 (32 sơ đồ)

**Trọng tâm nghiệp vụ:** Chuỗi đầu vào của Sinh viên từ quản lý hồ sơ học vụ (`2.3`, đồng bộ Trường `IUniversityDBSystem`) -> chụp `profile_snapshot_json` và đăng ký đề tài chống nhấn đúp (`2.4`, `Idempotency-Key`) -> phê duyệt sinh viên xử lý tranh chấp đồng thời (`2.8`, khóa bi quan `Account -> RegistrationShift -> ResearchTopic`, `StudentPeriodMembership`, tự chuyển `FULL_QUOTA`), đồng thời phụ trách **Phần 3** hợp nhất toàn bộ 19 VOPC và kiểm chuẩn cuối.

| Mục / UC | Mã hình & Tệp PlantUML mẫu (`diagrams-ucd-192-png-and-puml.zip`) | Vị trí Plaintext trong `baseline-logs/` | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- | :--- |
| **UC 2.3** Quản lý hồ sơ cá nhân *(Sinh viên)* | `Hinh_2_3_1a.puml` .. `Hinh_2_3_5b.puml` (10 hình) | `baseline-logs/10a-UCD-UC2.1-TO-UC2.5.md` (`L1289` - `L1920`) | `api/controller/StudentProfileApiController.java`, `api/dto/StudentProfileDTO.java`, `service/StudentProfileManager.java`, `domain/model/StudentProfile.java`, `subsystem/interfaces/IUniversityDBSystem.java`, `subsystem/university/{UniversityDBSystem,UniversityApiAdapter,AcademicProfileMapper}.java`, `mock-server/mappings/university.json`, [StudentProfileForm.js](../nckh-demo/src/main/resources/static/js/forms/StudentProfileForm.js) (`renderStudentProfile()`) |
| **UC 2.4** Đăng ký đề tài *(Sinh viên)* | `Hinh_2_4_1a.puml` .. `Hinh_2_4_5b.puml` (10 hình) | `baseline-logs/10a-UCD-UC2.1-TO-UC2.5.md` (`L1921` - `L2535`) | `api/controller/TopicRegistrationApiController.java`, `api/dto/RegistrationDTO.java`, `service/TopicRegistrationManager.java`, `domain/model/{TopicRegistration,IdempotencyRecord}.java`, `domain/enums/RegistrationStatusEnum.java`, `persistence/ResearchTopicDB.java`, [TopicRegistrationForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicRegistrationForm.js) (`renderRegistrationAction()`, `renderTopicRegistrations()`), [TopicSearchForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSearchForm.js) |
| **UC 2.8** Phê duyệt sinh viên *(Giảng viên - Trọng tâm đồng thời `R-07`)* | `Hinh_2_8_1a.puml` .. `Hinh_2_8_5b.puml` (10 hình) | `baseline-logs/10b-UCD-UC2.6-TO-UC2.10.md` (`L1168` - `L1910`) | `api/controller/TopicRegistrationApiController.java`, `service/TopicRegistrationManager.java`, `domain/model/{TopicRegistration,StudentPeriodMembership,ResearchTopic}.java`, `persistence/ResearchTopicDB.java`, [ApplicantApprovalForm.js](../nckh-demo/src/main/resources/static/js/forms/ApplicantApprovalForm.js) (`renderApplicantApproval()`), `scripts/check-demo.py` (`DS-04`) |
| **Phần 3** Hợp nhất Lớp, Hệ thống con, Phụ thuộc Gói & Kiểm chuẩn | `puml/Hinh_3_1.puml` (Consolidated Design Class Diagram), `puml/Hinh_3_2.puml` (Package Dependency Diagram) (2 hình) | `baseline-logs/10-USE-CASE-DESIGN-TEMPLATE-AND-UNIFICATION.md` (`L87` - `L451`) | Toàn bộ cây `src/main/java/vn/edu/vnu/uet/nckh/` (`Bảng 3.1`-`3.3` đối chiếu với 15 Controllers, 15 Managers, 06 `*DB`, 06 `I*System`), `src/test/java/.../domain/model/DomainRulesAndStateTest.java` |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `StudentProfileApiController`, `StudentProfileManager`, `TopicRegistrationApiController`, `TopicRegistrationManager`, `subsystem/university/*`, `StudentProfileDTO`, `RegistrationDTO`, `DomainRulesAndStateTest`, và vai trò **Gatekeeper** cho `ResearchTopicDB.java`, `static/js/app.js`, `static/js/ui.js`.

---

### 4.2. Nguyễn Tuấn Lâm (`24020196`) — 04 UC (`2.1`, `2.2`, `2.7`, `2.17`) (40 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ tuyến bảo mật cốt lõi: đăng nhập BCrypt/Opaque Session/CSRF/khóa brute-force 30 phút/ghi log vượt quyền `403` (`2.1`), kiểm soát dữ liệu công khai và ẩn điểm `final_defense_score` trước `result_publish_date` (`2.2`), quét mã độc ClamAV đồng bộ fail-closed cho tài liệu đề xuất/hướng dẫn (`2.7`, `2.17`) và cơ chế khóa trường cốt lõi `isCoreLocked`/`NS-05` sau khi đề tài được duyệt (`2.17`).

| UC | Mã hình & Tệp PlantUML mẫu (`diagrams-ucd-192-png-and-puml.zip`) | Vị trí Plaintext trong `baseline-logs/` | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- | :--- |
| **UC 2.1** Đăng nhập *(Người dùng - Bảo mật xác thực `R-01`, `R-02`)* | `Hinh_2_1_1a.puml` .. `Hinh_2_1_5b.puml` (10 hình) | `baseline-logs/10a-UCD-UC2.1-TO-UC2.5.md` (`L8` - `L679`) | `api/controller/AuthApiController.java`, `api/dto/AuthResultDTO.java`, `service/AuthenticationManager.java`, `security/{SecurityConfig,OpaqueSessionAuthFilter,SessionTokenStore,LoginAttemptTracker,SecurityIntrusionRecorder,PrincipalAccount}.java`, `api/advice/ApiExceptionHandler.java`, `domain/model/{Account,UserSession}.java`, `persistence/UserDB.java`, `db/migration/V5__auth_lockout_configs.sql`, [SignInForm.js](../nckh-demo/src/main/resources/static/js/forms/SignInForm.js) (`openSignInForm()`), `scripts/check-demo.py` (`DS-01`) |
| **UC 2.2** Tra cứu đề tài *(Người dùng - Quyền riêng tư & ẩn điểm)* | `Hinh_2_2_1a.puml` .. `Hinh_2_2_5b.puml` (10 hình) | `baseline-logs/10a-UCD-UC2.1-TO-UC2.5.md` (`L680` - `L1288`) | `api/controller/TopicCatalogApiController.java`, `api/dto/{TopicSummaryDTO,TopicDetailDTO}.java`, `service/TopicCatalogManager.java`, `domain/model/ResearchTopic.java`, `domain/enums/TopicStatusEnum.java`, [TopicSearchForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSearchForm.js) (`renderTopicSearch()`, `renderTopicDetail()`), [topicDisplay.js](../nckh-demo/src/main/resources/static/js/components/topicDisplay.js) |
| **UC 2.7** Đề xuất đề tài nghiên cứu *(Giảng viên - Quét ClamAV)* | `Hinh_2_7_1a.puml` .. `Hinh_2_7_5b.puml` (10 hình) | `baseline-logs/10b-UCD-UC2.6-TO-UC2.10.md` (`L632` - `L1167`) | `api/controller/TopicCatalogApiController.java`, `service/TopicCatalogManager.java`, `subsystem/interfaces/{IFileSecurityAndStorageSystem,FileData,AttachmentType}.java`, `subsystem/filesecurity/{FileSecurityAndStorageSystem,FileValidationPolicy,ClamAvScanClient,LocalFileStorageAdapter,MalwareAlert}.java`, `persistence/AttachmentDB.java`, [TopicProposalForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicProposalForm.js) (`renderTopicProposalAction()`), [TopicSupervisionForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSupervisionForm.js) |
| **UC 2.17** Quản lý đề tài hướng dẫn *(Giảng viên - Khóa cốt lõi `NS-05` & ClamAV)* | `Hinh_2_17_1a.puml` .. `Hinh_2_17_5b.puml` (10 hình) | `baseline-logs/10d-UCD-UC2.16-TO-UC2.19.md` (`L511` - `L1008`) | `api/controller/{TopicCatalogApiController,ResearchWorkspaceApiController}.java`, `api/dto/WorkspaceDTO.java`, `service/{TopicCatalogManager,ResearchWorkspaceManager}.java`, `subsystem/filesecurity/AttachmentReconciliationService.java`, [TopicSupervisionForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSupervisionForm.js) (`renderTopicSupervision()`, `renderWorkspaceMaterials()`, `renderWorkspaceAnnouncements()`), [ResearchWorkspaceView.js](../nckh-demo/src/main/resources/static/js/views/ResearchWorkspaceView.js), `src/test/java/.../subsystem/filesecurity/FileValidationAndScannerTest.java`, `scripts/check-demo.py` (`DS-02`, `DS-03`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `AuthApiController`, `AuthenticationManager`, `TopicCatalogApiController`, `TopicCatalogManager`, `ResearchWorkspaceApiController`, `ResearchWorkspaceManager`, toàn bộ `security/*`, `ApiExceptionHandler.java`, `subsystem/filesecurity/*`, `AttachmentDB.java`, `AuthResultDTO`, `TopicSummaryDTO`, `TopicDetailDTO`, `WorkspaceDTO`, `FileValidationAndScannerTest`, và vai trò **Gatekeeper** cho `UserDB.java`.  
*(Lưu ý kiểm chứng ánh xạ riêng cho Lâm: có thể dọn nốt việc `TopicCatalogManager` và `ResearchWorkspaceManager` đang gọi đọc `AttachmentDB.findGuidanceFilesByTopic` bằng cách đi qua `IFileSecurityAndStorageSystem` trong phạm vi tệp độc quyền của mình mà không ảnh hưởng ai khác.)*

---

### 4.3. Hoàng Xuân Lực (`24020214`) — 04 UC (`2.5`, `2.9`, `2.16`, `2.18`) (40 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ quá trình Sinh viên thực hiện nghiên cứu và tương tác trực tiếp hai chiều với Giảng viên hướng dẫn: nộp báo cáo định kỳ/tổng kết gắn nhãn `ON_TIME`/`LATE` kèm `Idempotency-Key` (`2.5`), theo dõi/chấm điểm quá trình và gửi nhắc nộp quá hạn có cooldown (`2.9`), xem lịch biểu chung GVHD và đặt lịch hẹn (`2.16`), xác nhận/từ chối/hủy lịch hẹn kèm nhắc tự động trước 30 phút (`2.18`).

| UC | Mã hình & Tệp PlantUML mẫu (`diagrams-ucd-192-png-and-puml.zip`) | Vị trí Plaintext trong `baseline-logs/` | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- | :--- |
| **UC 2.5** Nộp báo cáo *(Sinh viên)* | `Hinh_2_5_1a.puml` .. `Hinh_2_5_5b.puml` (10 hình) | `baseline-logs/10a-UCD-UC2.1-TO-UC2.5.md` (`L2536` - `L3136`) | `api/controller/ProgressReportApiController.java`, `api/dto/ProgressReportDTO.java`, `service/ReportTrackingManager.java`, `domain/model/ProgressReport.java`, `domain/enums/{ReportTypeEnum,ReportStatusEnum}.java`, [ReportSubmissionForm.js](../nckh-demo/src/main/resources/static/js/forms/ReportSubmissionForm.js) (`renderReportSubmissionAction()`), [ResearchWorkspaceView.js](../nckh-demo/src/main/resources/static/js/views/ResearchWorkspaceView.js), [ReportTable.js](../nckh-demo/src/main/resources/static/js/components/ReportTable.js) |
| **UC 2.9** Theo dõi báo cáo *(Giảng viên - đối ứng `2.5`)* | `Hinh_2_9_1a.puml` .. `Hinh_2_9_5b.puml` (10 hình) | `baseline-logs/10b-UCD-UC2.6-TO-UC2.10.md` (`L1911` - `L2534`) | `api/controller/ProgressReportApiController.java`, `service/ReportTrackingManager.java`, [ReportTrackingForm.js](../nckh-demo/src/main/resources/static/js/forms/ReportTrackingForm.js) (`renderReportTracking()`), [ReportTable.js](../nckh-demo/src/main/resources/static/js/components/ReportTable.js), `scripts/check-demo.py` (mục `UC 2.5, 2.9`) |
| **UC 2.16** Đặt lịch hẹn *(Sinh viên)* | `Hinh_2_16_1a.puml` .. `Hinh_2_16_5b.puml` (10 hình) | `baseline-logs/10d-UCD-UC2.16-TO-UC2.19.md` (`L8` - `L510`) | `api/controller/AppointmentApiController.java`, `api/dto/AppointmentDTO.java`, `service/AppointmentCoordinator.java`, `domain/model/{Appointment,StaffProfile}.java`, `domain/enums/{MeetingModeEnum,AppointmentStatusEnum}.java`, `persistence/InteractionDB.java`, [AppointmentBookingForm.js](../nckh-demo/src/main/resources/static/js/forms/AppointmentBookingForm.js) (`renderAppointmentBooking()`), [AppointmentTable.js](../nckh-demo/src/main/resources/static/js/components/AppointmentTable.js) |
| **UC 2.18** Quản lý lịch hẹn *(Giảng viên - đối ứng `2.16`, nhắc trước 30p)* | `Hinh_2_18_1a.puml` .. `Hinh_2_18_5b.puml` (10 hình) | `baseline-logs/10d-UCD-UC2.16-TO-UC2.19.md` (`L1009` - `L1615`) | `api/controller/AppointmentApiController.java`, `service/AppointmentCoordinator.java`, `persistence/InteractionDB.java`, `subsystem/interfaces/INotificationSystem.java`, `subsystem/notification/{NotificationSystem,NotificationWorker,SsePublisherRegistry,EmailNotificationChannel,OutboxRecoveryHandler}.java`, `api/controller/NotificationApiController.java`, `service/NotificationManager.java`, [AppointmentManagementForm.js](../nckh-demo/src/main/resources/static/js/forms/AppointmentManagementForm.js) (`renderAppointmentManagement()`), [AppointmentTable.js](../nckh-demo/src/main/resources/static/js/components/AppointmentTable.js), [NotificationView.js](../nckh-demo/src/main/resources/static/js/views/NotificationView.js), `scripts/check-demo.py` (`DS-07`, `UC 2.16 & 2.18`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `ProgressReportApiController`, `ReportTrackingManager`, `AppointmentApiController`, `AppointmentCoordinator`, `NotificationApiController`, `NotificationManager`, `InteractionDB.java`, `subsystem/notification/*`, `ProgressReportDTO`, `AppointmentDTO`, `NotificationDTO`.

---

### 4.4. Vũ Việt Dũng (`24020097`) — 04 UC (`2.13`, `2.14`, `2.15`, `2.19`) (40 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ khối Quản trị viên và Điều phối hệ thống cấp Khoa: lập lịch 08 mốc đợt NCKH kích hoạt job nền (`2.13`), phân công hội đồng nghiệm thu/phúc khảo chống xung đột lợi ích (`2.14`), tạo/đóng/hủy ca đăng ký tự động và đồng bộ bền vững sang Hệ thống Khoa (`2.15`), quản lý tài khoản RBAC đa vai trò, khóa/mở tài khoản thu hồi phiên tức thời & đóng SSE, bảo vệ Admin cuối và tra cứu `AuditLog` che điểm (`2.19`).

| UC | Mã hình & Tệp PlantUML mẫu (`diagrams-ucd-192-png-and-puml.zip`) | Vị trí Plaintext trong `baseline-logs/` | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- | :--- |
| **UC 2.13** Lên lịch trình các đợt NCKH *(Trưởng khoa)* | `Hinh_2_13_1a.puml` .. `Hinh_2_13_5b.puml` (10 hình) | `baseline-logs/10c-UCD-UC2.11-TO-UC2.15.md` (`L1335` - `L1857`) | `api/controller/ScheduleAndCouncilApiController.java`, `api/dto/{ResearchPeriodDTO,PeriodSummaryDTO}.java`, `service/ScheduleAndCouncilManager.java`, `domain/model/{ResearchPeriod,ScheduledJob}.java`, `domain/enums/PeriodStatusEnum.java`, `subsystem/interfaces/IBackgroundJobSchedulerSystem.java`, `subsystem/scheduler/{BackgroundJobSchedulerSystem,JobPollingScheduler,ScheduledJobHandler}.java`, [PeriodScheduleForm.js](../nckh-demo/src/main/resources/static/js/forms/PeriodScheduleForm.js) (`renderPeriodSchedule()`), [PeriodReportStatisticalView.js](../nckh-demo/src/main/resources/static/js/views/PeriodReportStatisticalView.js) (`renderPeriodReport()`, UC 3.23) |
| **UC 2.14** Phân công hội đồng *(Trưởng khoa)* | `Hinh_2_14_1a.puml` .. `Hinh_2_14_5b.puml` (10 hình) | `baseline-logs/10c-UCD-UC2.11-TO-UC2.15.md` (`L1858` - `L2409`) | `api/controller/ScheduleAndCouncilApiController.java`, `service/ScheduleAndCouncilManager.java`, `domain/model/CouncilAssignment.java`, `domain/enums/CouncilTypeEnum.java`, [CouncilAssignmentForm.js](../nckh-demo/src/main/resources/static/js/forms/CouncilAssignmentForm.js) (`renderCouncilAssignment()`) |
| **UC 2.15** Quản lý ca đăng ký *(Quản trị viên - Trọng tâm Lập lịch & Đồng bộ Khoa `R-12`)* | `Hinh_2_15_1a.puml` .. `Hinh_2_15_5b.puml` (10 hình) | `baseline-logs/10c-UCD-UC2.11-TO-UC2.15.md` (`L2410` - `L3125`) | `api/controller/AdminShiftApiController.java`, `api/dto/{ShiftDTO,SyncTaskStatusDTO}.java`, `service/RegistrationShiftManager.java`, `domain/model/{RegistrationShift,FacultySyncTask}.java`, `domain/enums/ShiftStatusEnum.java`, `subsystem/interfaces/IFacultyManagementSystem.java`, `subsystem/faculty/{FacultyManagementSystem,FacultyApiClient,FacultyPayloadSerializer,FacultySyncWorker,FacultySyncRecoveryHandler}.java`, `mock-server/mappings/faculty.json`, [RegistrationShiftManagementForm.js](../nckh-demo/src/main/resources/static/js/forms/RegistrationShiftManagementForm.js) (`renderRegistrationShiftManagement()`), `src/test/java/.../subsystem/faculty/FacultyApiClientTest.java`, `scripts/check-demo.py` (`DS-08`, `Startup Recovery B3`) |
| **UC 2.19** Quản lý người dùng *(Quản trị viên - Trọng tâm RBAC, Thu hồi phiên/SSE & AuditLog `R-04`, `R-06`)* | `Hinh_2_19_1a.puml` .. `Hinh_2_19_5b.puml` (10 hình) | `baseline-logs/10d-UCD-UC2.16-TO-UC2.19.md` (`L1616` - `L2300`) | `api/controller/{UserAccountApiController,SystemConfigApiController,SystemErrorReportApiController}.java`, `api/dto/{AccountSummaryDTO,AuditLogDTO,SystemConfigDTO,SystemErrorReportDTO}.java`, `service/{UserAccountManager,SystemConfigManager,SystemErrorReportManager}.java`, `persistence/AdminDB.java`, `domain/model/{Role,AccountRole,AuditLog,SystemConfig,SystemErrorReport}.java`, `subsystem/interfaces/{IAuditLogSystem,AuditEvent,AuditLogFilter}.java`, `subsystem/audit/{AuditLogSystem,AuditEventSanitizer,ScoreMaskingFilter,SecurityAlertEvaluator}.java`, [UserAccountManagementForm.js](../nckh-demo/src/main/resources/static/js/forms/UserAccountManagementForm.js) (`renderUserAccounts()`, `renderAccountAudit()`), [SystemConfigAndErrorForm.js](../nckh-demo/src/main/resources/static/js/forms/SystemConfigAndErrorForm.js) (UC 3.4/3.27, NFR 6), `src/test/java/.../subsystem/audit/AuditLogSecurityTest.java`, `scripts/check-demo.py` (`DS-09`, `DS-10`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `ScheduleAndCouncilApiController`, `ScheduleAndCouncilManager`, `AdminShiftApiController`, `RegistrationShiftManager`, `UserAccountApiController`, `UserAccountManager`, `SystemConfig*`, `SystemErrorReport*`, `AdminDB.java`, `subsystem/faculty/*`, `subsystem/scheduler/*`, `subsystem/audit/*`, `FacultyApiClientTest`, `AuditLogSecurityTest`, và vai trò **Gatekeeper** cho `db/migration/*` & `docker-compose.yml`.

---

### 4.5. Tạ Duy Anh (`24020025`) — 04 UC (`2.6`, `2.10`, `2.11`, `2.12`) (40 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ chu trình Thẩm định, Nghiệm thu và Phúc khảo của Hội đồng khoa: phê duyệt/từ chối đề tài và khóa trường cốt lõi (`2.10`), đánh giá nghiệm thu với khóa lạc quan `@Version` trên `EvaluationRecord` và chỉ tổng hợp `final_defense_score` khi đủ 100% hội đồng (`2.11`), sinh viên gửi đơn khiếu nại trong cửa sổ 07 ngày làm việc (`WorkingDayCalendar`) kèm minh chứng (`2.6`), và hội đồng phúc khảo độc lập xử lý đơn bảo toàn phiếu chấm ban đầu (`2.12`).

| UC | Mã hình & Tệp PlantUML mẫu (`diagrams-ucd-192-png-and-puml.zip`) | Vị trí Plaintext trong `baseline-logs/` | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- | :--- |
| **UC 2.10** Phê duyệt đề tài *(Thành viên Hội đồng)* | `Hinh_2_10_1a.puml` .. `Hinh_2_10_5b.puml` (10 hình) | `baseline-logs/10b-UCD-UC2.6-TO-UC2.10.md` (`L2535` - `L3111`) | `api/controller/EvaluationApiController.java`, `service/CouncilEvaluationManager.java`, `domain/model/ResearchTopic.java`, [TopicApprovalForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicApprovalForm.js) (`renderTopicApproval()`), `scripts/check-demo.py` (`DS-03`) |
| **UC 2.11** Đánh giá đề tài *(Thành viên Hội đồng - Trọng tâm `@Version` & `R-08`)* | `Hinh_2_11_1a.puml` .. `Hinh_2_11_5b.puml` (10 hình) | `baseline-logs/10c-UCD-UC2.11-TO-UC2.15.md` (`L8` - `L673`) | `api/controller/EvaluationApiController.java`, `api/dto/EvaluationRecordDTO.java`, `service/CouncilEvaluationManager.java`, `domain/model/EvaluationRecord.java` (`@Entity`, `@Version`), `domain/enums/EvaluationRoundEnum.java`, `persistence/EvaluationDB.java`, `persistence/repo/EvaluationRecordRepository.java`, [DefenseEvaluationForm.js](../nckh-demo/src/main/resources/static/js/forms/DefenseEvaluationForm.js) (`renderDefenseEvaluation()`), [EvaluationScoreForm.js](../nckh-demo/src/main/resources/static/js/components/EvaluationScoreForm.js), `scripts/check-demo.py` (`DS-05`) |
| **UC 2.6** Khiếu nại điểm *(Sinh viên - Cửa sổ 07 ngày làm việc & ClamAV `R-03`)* | `Hinh_2_6_1a.puml` .. `Hinh_2_6_5b.puml` (10 hình) | `baseline-logs/10b-UCD-UC2.6-TO-UC2.10.md` (`L8` - `L631`) | `api/controller/GradeAppealApiController.java`, `api/dto/{GradeAppealDTO,AppealWindowDTO}.java`, `service/{GradeAppealManager,WorkingDayCalendar}.java`, `domain/model/GradeAppeal.java`, `domain/enums/AppealStatusEnum.java`, `persistence/EvaluationDB.java`, [GradeAppealSubmissionForm.js](../nckh-demo/src/main/resources/static/js/forms/GradeAppealSubmissionForm.js) (`renderGradeAppealSubmission()`), `src/test/java/.../service/WorkingDayCalendarTest.java`, `scripts/check-demo.py` (`DS-06`) |
| **UC 2.12** Phúc khảo *(Thành viên Hội đồng - Độc lập với `2.11`)* | `Hinh_2_12_1a.puml` .. `Hinh_2_12_5b.puml` (10 hình) | `baseline-logs/10c-UCD-UC2.11-TO-UC2.15.md` (`L674` - `L1334`) | `api/controller/GradeAppealApiController.java`, `service/GradeAppealManager.java`, `domain/model/{GradeAppeal,EvaluationRecord}.java`, `persistence/EvaluationDB.java`, [AppealResolutionForm.js](../nckh-demo/src/main/resources/static/js/forms/AppealResolutionForm.js) (`renderAppealResolution()`), [EvaluationScoreForm.js](../nckh-demo/src/main/resources/static/js/components/EvaluationScoreForm.js), `scripts/check-demo.py` (`DS-06`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `EvaluationApiController`, `CouncilEvaluationManager`, `GradeAppealApiController`, `GradeAppealManager`, `WorkingDayCalendar.java`, `EvaluationDB.java`, `EvaluationRecord.java`, `EvaluationRecordRepository.java`, `EvaluationRecordDTO`, `GradeAppealDTO`, `AppealWindowDTO`, `WorkingDayCalendarTest`.

---

### 4.6. Căn cứ đối soát bổ sung ngày 07/12/2026

| Phạm vi rà soát | Phân loại để đối chiếu Assignment 03 |
| --- | --- |
| UC 2.3, UC 2.4 và UC 2.8 | Hồ sơ tại thời điểm gửi nằm trong luồng chính. `TopicRegistrationManager`, `UserDB` và `ApplicantApprovalForm` lấy và hiển thị đủ trường đã lưu. Giảng viên hướng dẫn đọc bản chụp của đúng đề tài. |
| UC 2.2, UC 2.4, UC 2.7 và UC 2.8 | `[Mở rộng Demo/UX]` Tiêu chí GPA/năm học, nhánh có lý do ngoại lệ, xem trước CV đã nộp và nhận xét duyệt. Ánh xạ bổ sung qua `TopicEligibility`, các form đề xuất, đăng ký, duyệt và migration `V13`. |
| Thông báo và không gian đề tài | `[Mở rộng Demo/UX]` Liên kết theo tác nhân và đối tượng, lối tắt mã đề tài, làm mới màn hình sau cập nhật từ phiên khác. Dùng `NotificationView`, `NotificationSystem`, `ResearchWorkspaceManager` và `app.js`. |

Khi rà sơ đồ, dùng 19 UC và 192 sơ đồ trong phân công làm mốc. Các nhóm mở rộng ở bảng trên được truy vết qua nhật ký triển khai mục 4.14 và bảng migration báo cáo kỹ thuật. [Nhật ký triển khai](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md) · [Báo cáo kỹ thuật](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

## 5. Ma trận Chống chồng lấn Tệp Dùng chung (Git / PR Rules)

Khi cần chỉnh sửa mã nguồn `nckh-demo` trong lúc đối chiếu ánh xạ, bắt buộc tuân thủ bảng phân quyền tệp dùng chung dưới đây:

| Tệp dùng chung | Người giữ chốt (Gatekeeper) | Quy tắc chỉnh sửa tránh xung đột |
| :--- | :---: | :--- |
| `persistence/ResearchTopicDB.java` | **Nguyễn Mạnh Cường** | Thành viên cần thêm phương thức query phải tạo nhánh từ `main` mới nhất, thêm vào cuối phần nhóm bảng của mình và gắn Cường review trước khi gộp. |
| `persistence/UserDB.java`, `security/SecurityConfig.java` | **Nguyễn Tuấn Lâm** | Chỉ Lâm sửa trực tiếp; thay đổi phân quyền endpoint hoặc truy vấn tài khoản từ thành viên khác phải gửi PR riêng qua Lâm. |
| `persistence/SqlStore.java`, `db/migration/*`, `docker-compose.yml` | **Vũ Việt Dũng** | Không tự ý đổi tầm nhìn `protected` của `SqlStore` hay sửa `V1`-`V5` đã chạy; nếu phát sinh migration mới (`V6+`) phải do Dũng đánh số. |
| `static/js/{app,api,ui,research,oversight}.js`, `static/js/components/topicDisplay.js`, `static/js/views/{HomeView,ResearchWorkspaceView}.js` | **Nguyễn Mạnh Cường** | Điều hướng, helper và layout dùng chung đi qua Cường. Thành viên chỉnh phần nghiệp vụ giao diện trong Form của UC mình ở Mục 4. |
| `static/js/components/{ReportTable,AppointmentTable}.js`, `static/js/views/NotificationView.js` | **Hoàng Xuân Lực** | Đồng bộ phần hiển thị báo cáo và lịch hẹn giữa sinh viên và giảng viên, cùng giao diện thông báo dùng chung. |
| `static/js/components/EvaluationScoreForm.js` | **Tạ Duy Anh** | Đồng bộ biểu mẫu nhập điểm và dữ liệu phiên bản phiếu giữa nghiệm thu và phúc khảo. |
| `nckh-demo/README.md`, `nckh-demo/AGENTS.md`, `baseline-logs/17-*.md` | **Nguyễn Mạnh Cường** | Cập nhật nhật ký `baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md` ở cùng PR khi đổi code; kiểm chứng `mvn test` xanh 100% trước khi merge. |

---

## 6. Checklist Nghiệm thu Trước khi Nộp (Hạn chót: 12/12/2026)

Mỗi thành viên tự rà soát đủ 07 mục sau cho toàn bộ UC mình phụ trách trước khi bàn giao cho Cường ghép bản cuối:

- [ ] **Đủ số lượng hình:** Mỗi UC đủ 10 hình (5 bước x 02 hình: Sequence `a` rồi VOPC `b` liền sau); riêng Cường có thêm `Hình 3.1` và `Hình 3.2` ở Phần 3.
- [ ] **Đúng chuẩn `Vẽ class có 2 phần trống.docx`:** Mọi Class trên VOPC và `Hình 3.1` hiển thị đủ 03 ngăn (`Show empty compartments` bật, `Receptions = Hide All`, tắt `Display as Robustness Analysis icon`).
- [ ] **Sạch stereotype phân tích:** Không còn bất kỳ `<<boundary>>`, `<<control>>`, `<<entity>>`, `<<Abstract>>` hay stereotype khung công nghệ tự chế nào trên cả 192 sơ đồ.
- [ ] **Chuẩn cú pháp Sequence UML 2.5:** Đường đời đối tượng có dấu `:` ở đầu (`:TenLop`), lời gọi là phương thức thiết kế `camelCase` khớp `Bảng 3.1`-`3.2`, không vẽ cả `:I*System` và lớp cài đặt Subsystem trên cùng một hình.
- [ ] **Đủ văn bản diễn giải tích hợp cơ chế:** Mỗi bước có đoạn diễn giải rõ cơ chế thiết kế đã tích hợp (Bảo mật, Lưu trữ/Khóa giao dịch, Phân tán DTO, Outbox/Scheduler/Audit) khớp với hành vi chạy thật trong `nckh-demo`.
- [ ] **Khớp ánh xạ mã nguồn `nckh-demo` & đúng hành vi:** Đối chiếu tên Form/View, Controller, Manager, `*DB`, `I*System` và DTO trên sơ đồ với các tệp ở Mục 4; kiểm tra điểm gắn Form vào màn hình nếu UC dùng chung route. Nếu tên phương thức trên sơ đồ khác nhẹ so với mã nguồn (theo quy tắc dung sai tại Mục 3.3), bắt buộc phải đảm bảo **đúng 100% hành vi trong sơ đồ**, thống nhất giữa Sequence với VOPC và có ghi chú ánh xạ ở Phần 3.
- [ ] **Kiểm chứng xanh nếu có sửa code:** Chạy `mvn test` đạt 100% PASS và `python scripts/check-demo.py` không lỗi hồi quy trên nhánh riêng trước khi mở PR.

---

## 7. Hướng dẫn Chạy Dự án `nckh-demo` bằng Docker để Đối chiếu & Kiểm thử

Các thành viên dùng môi trường Docker cục bộ để chạy thử luồng giao diện, kiểm tra hành vi từng UC và đối chiếu log/database trước khi vẽ hoặc rà soát chéo sơ đồ.

### 7.1. Khởi chạy nhanh toàn hệ thống (1 lệnh)

Yêu cầu **Docker Desktop** (hoặc Docker Engine + Docker Compose v2) đang hoạt động. Mở PowerShell tại thư mục `BTL_ooad_group1/nckh-demo`:

```powershell
Set-Location BTL_ooad_group1\nckh-demo
docker compose up -d --build
docker compose ps
```

| Dịch vụ / Giao diện | Địa chỉ truy cập | Mục đích đối chiếu |
| :--- | :--- | :--- |
| **Cổng NCKH (Web + API)** | [http://localhost:8080](http://localhost:8080) | Đăng nhập các vai trò để đối chiếu luồng `UC 2.1`–`UC 2.19` |
| **Health check** | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) | Kiểm tra trạng thái `{"status":"UP"}` sau khi Flyway áp dụng migration đến `V13` |
| **Mailpit (Email giả lập)** | [http://localhost:8025](http://localhost:8025) | Kiểm tra email gửi ra từ `NotificationWorker` (`UC 2.18`, `DS-07`) |
| **Mock Nhà trường (`UniversityAPI`)** | `http://localhost:8091/university/students/24020001/academic` | Kiểm tra JSON phản hồi học vụ cho `UC 2.3` |
| **Mock Khoa (`FacultyAPI`)** | `http://localhost:8092/faculty/sync` | Kiểm tra endpoint nhận đồng bộ cuối ca cho `UC 2.15` |

- **Tài khoản demo nhanh:** Bấm **Đăng nhập → Tài khoản trình diễn**, mật khẩu chung `Demo@123456` (`sv01`–`sv03`, `gv01`–`gv02`, `hd01`–`hd03`, `dean01`, `admin01`–`admin02`).
- **Tùy chọn cho máy ít RAM (bỏ container ClamAV thật):**
  ```powershell
  docker compose -f docker-compose.yml -f compose.mock-clamav.yml up -d --build
  ```
- **Xem log hoặc reset lại dữ liệu sạch từ đầu:**
  ```powershell
  docker compose logs -f --tail 80 backend
  # Reset toàn bộ volume MySQL/File về seed ban đầu:
  docker compose down -v
  docker compose up -d --build
  ```

### 7.2. Chạy kiểm thử tự động trước khi mở PR

```powershell
# 1. Unit tests & kiểm tra cú pháp JS
mvn -B test
Get-ChildItem src/main/resources/static/js/*.js | ForEach-Object { node --check $_.FullName }

# 2. Chạy stack QA độc lập (cổng 8180) và kịch bản E2E check-demo.py
$env:NCKH_PORT='8180'
$env:NCKH_MAILPIT_PORT='8125'
$env:NCKH_UNIVERSITY_PORT='8191'
$env:NCKH_FACULTY_PORT='8192'
docker compose -p nckh-qa up -d --build
# Đợi http://localhost:8180/actuator/health trả UP
python scripts/check-demo.py --project nckh-qa
docker compose -p nckh-qa down -v
```
