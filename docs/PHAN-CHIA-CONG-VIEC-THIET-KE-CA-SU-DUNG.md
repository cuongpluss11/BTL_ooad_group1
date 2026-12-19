# Phân chia công việc Thiết kế ca sử dụng (19 UC · 217 sơ đồ)

- **Dự án:** Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) - Nhóm 1 (UET - ĐHQGHN)
- **Thư mục làm việc chung** chứa các tệp [Thiết kế chi tiết trên Google Drive](https://drive.google.com/drive/folders/1WFOeE6V-tmpTmN2bVXh34I8cNimetNL-). Chèn hình đã rà vào [tài liệu Thiết kế ca sử dụng đang làm](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit).
- **Nguồn vẽ và bàn giao** là bản Word RUP **2.3** và bộ XML trên Drive (đã đồng bộ hợp đồng Web API `fbf4695`, chuẩn hóa Reply/Self-Call ngày 18/12/2026 và tách bước tích hợp đầy đủ bằng khung `ref` + VOPC hợp nhất duy nhất cho 12 UC phức tạp/đa chức năng ngày 19/12/2026). Trong lịch sử sửa đổi của Word, kiểm tra dòng phiên bản `2.3` (19/12/2026) để nhận đúng bản mới nhất. Khi bàn giao, đối chiếu lại với `main` hiện tại theo Mục 5.1. [Bản Word 2.3](https://drive.google.com/file/d/1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS/view) · [Bộ XML Visual Paradigm](https://drive.google.com/drive/folders/1DSHUnOBKddT4zFrD_WGCaUdXkB_mBpnL) · [Nhật ký đồng bộ](../baseline-logs/19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md#10-tách-bước-tích-hợp-đầy-đủ-bằng-khung-ref-và-hợp-nhất-vopc-duy-nhất--bản-23-19122026-utc7)
- Đọc [Baseline Log 19](../baseline-logs/19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md) để tra danh mục thay đổi, mã biểu đồ tổng quan/biểu đồ con và cặp hình của từng UC. Đối chiếu phần hiện thực với [mã nguồn `nckh-demo`](../nckh-demo/).
- Phạm vi sở hữu mã hệ thống con và quy trình bàn giao riêng được ghi tại [Phân công Thiết kế hệ thống con](PHAN-CHIA-CONG-VIEC-THIET-KE-HE-THONG-CON.md).
- **Hạn chót chung là 23:59 ngày 15/11 (UTC+7).**

---

## 1. Nguyên tắc Phân chia và Chống chồng lấn Mã nguồn

1. **Gom nhóm theo chuỗi nghiệp vụ và cặp tác nhân liên kết chặt:** Mỗi thành viên phụ trách trọn một mạch nghiệp vụ khép kín (ví dụ: Đăng nhập và Bảo mật, Hồ sơ -> Đăng ký -> Phê duyệt SV, Nộp/Theo dõi báo cáo và Lịch hẹn, Quản trị viên và Điều phối lịch/hội đồng, Đánh giá hội đồng và Phúc khảo).
2. **Độc quyền sở hữu Controller, Manager và Subsystem (0% trùng lặp file khi sửa code):** Toàn bộ 15 `*ApiController`, 15 `*Manager/Coordinator` và 06 gói `subsystem/*` trong `nckh-demo` được chia tách rời hoàn toàn giữa 05 thành viên.
3. **Cơ chế Gatekeeper cho tệp dùng chung:** Các tệp hạ tầng hoặc bảng dùng chung (`UserDB.java`, `ResearchTopicDB.java`, `SecurityConfig.java`, `app.js`, `ui.js`, `db/migration/*`) chỉ có duy nhất 01 người giữ quyền gộp thay đổi để tránh xung đột Git/PR.
4. **Sở hữu Form/View theo ca sử dụng:** Thành viên phụ trách UC sở hữu mô-đun Form mang tên tương ứng trong bảng Mục 4. Form của UC khác được dẫn kèm để truy vết điểm tích hợp. Hai phần mở rộng `PeriodReportStatisticalView` và `SystemConfigAndErrorForm` thuộc nhóm công việc của Vũ Việt Dũng.

---

## 2. Phân công cho 05 thành viên (hạn chót 15/11)

Từ bản **2.3 (19/12/2026)**, bước tích hợp đầy đủ của **12 UC phức tạp/đa chức năng** (`2.2`, `2.3`, `2.4`, `2.8`, `2.9`, `2.10`, `2.11`, `2.12`, `2.15`, `2.16`, `2.18`, `2.19`) được tách thành **01 biểu đồ tuần tự tổng quan có khung `ref`** (`Hình 2.X.ka`) + **29 biểu đồ tuần tự con** (`Hình 2.X.ka.1..m`), đồng thời giữ **01 VOPC hợp nhất duy nhất** (`Hình 2.X.kb`). **07 UC đơn kịch bản** (`2.1`, `2.5`, `2.6`, `2.7`, `2.13`, `2.14`, `2.17`) giữ nguyên 01 biểu đồ tuần tự bước cuối. Tổng số sơ đồ tăng từ `188` lên **`217`** (`215` sơ đồ trong 19 UC + `2` sơ đồ Phần 3).

| Thành viên (MSSV) | Phạm vi tài liệu phụ trách | Danh sách UC phụ trách | Số sơ đồ | Nhánh làm việc đề xuất |
| :--- | :--- | :--- | :---: | :--- |
| **Nguyễn Mạnh Cường** (`24020052`) | **03 UC** (Luồng Hồ sơ -> Đăng ký -> Phê duyệt SV; tách `ref` ở `2.3`, `2.4`, `2.8`) **+ Phần 3** (Hợp nhất Lớp, Hệ thống con, Phụ thuộc Gói & Kiểm chuẩn) | `UC 2.3` (+2 con), `UC 2.4` (+1 con, phương án 1A), `UC 2.8` (+2 con) + **Phần 3** (`Hình 3.1`, `Hình 3.2`, `Bảng 3.1` - `3.3`) | **37** (`35 + 2`) | `docs/ucd-cuong-part3` |
| **Nguyễn Tuấn Lâm** (`24020196`) | **04 UC** (Đăng nhập, Bảo mật xác thực, Ẩn điểm, Khóa trường cốt lõi `NS-05`, Quét mã độc tệp; tách `ref` ở `2.2`) | `UC 2.1`, `UC 2.2` (+3 con), `UC 2.7`, `UC 2.17` | **41** | `docs/ucd-lam-security` |
| **Hoàng Xuân Lực** (`24020214`) | **04 UC** (Chuỗi thực hiện NCKH của Sinh viên và tương tác trực tiếp GVHD: Báo cáo & Lịch hẹn; tách `ref` ở `2.9`, `2.16`, `2.18`) | `UC 2.5`, `UC 2.9` (+3 con), `UC 2.16` (+2 con), `UC 2.18` (+3 con) | **48** | `docs/ucd-luc-student` |
| **Vũ Việt Dũng** (`24020097`) | **04 UC** (Quản trị viên hệ thống, Ca đăng ký, Quản lý tài khoản RBAC, Điều phối Đợt & Phân công hội đồng; tách `ref` ở `2.15`, `2.19`) | `UC 2.13`, `UC 2.14`, `UC 2.15` (+4 con), `UC 2.19` (+3 con) | **45** | `docs/ucd-dung-admin` |
| **Tạ Duy Anh** (`24020025`) | **04 UC** (Vòng đời Đánh giá Hội đồng, Chấm nghiệm thu `@Version`, Khiếu nại điểm & Phúc khảo độc lập; tách `ref` ở `2.10`, `2.11`, `2.12`) | `UC 2.6`, `UC 2.10` (+2 con), `UC 2.11` (+2 con), `UC 2.12` (+2 con) | **46** | `docs/ucd-duyanh-eval` |
| **Tổng cộng** | **19 UC + Phần 3** | Đủ `UC 2.1` đến `UC 2.19` (12 UC tách `ref`, 07 UC đơn kịch bản) + Hợp nhất toàn hệ thống | **217** | Gộp vào `main` trước 23:59 ngày 15/11 |

### Lịch bàn giao

| Mốc thời gian | Công việc bắt buộc hoàn thành |
| :--- | :--- |
| **09/11–10/11** | Cấu hình Visual Paradigm theo Mục 3, xác định bước và mã hình trong Word 2.3 (gồm cả các biểu đồ con `Hinh_2_X_ka_i`), nhập XML đúng UC và đọc mã nguồn thuộc phần được giao. |
| **11/11–12/11** | Rà ít nhất 50% số hình được giao. Kiểm tra ký pháp UML 2.5, khung `ref`, ánh xạ và khả năng đọc hình ở kích thước chèn vào tài liệu. |
| **13/11 (23:59)** | Hoàn thiện 215 hình của 19 UC và chú giải từng bước. Bàn giao danh sách lớp và thao tác cho Cường làm Phần 3. |
| **14/11 (23:59)** | Cường hoàn thành Phần 3 (`Hình 3.1`, `Hình 3.2`, `Bảng 3.1`-`3.3`, Kiểm chuẩn); cả nhóm rà soát chéo lỗi đánh số hình, chữ ký phương thức và đồng bộ mã nguồn nếu phát sinh chỉnh sửa. |
| **15/11 (18:00–23:59)** | Ghép Word/Google Docs, cập nhật mục lục, rà soát cuối và nộp trước **23:59 ngày 15/11**. |

---

## 3. Quy chuẩn Vẽ UML 2.5 (Visual Paradigm) Bắt buộc cho Cả nhóm

Mọi sơ đồ vẽ mới hoặc chỉnh sửa trên Visual Paradigm tuân theo quy chuẩn ở Mục 3.1–3.3. Mục 3.4 chỉ cách chọn XML, nhập và bàn giao hình.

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
- **Thông điệp phải là phương thức thiết kế thực (`camelCase`):** tuyệt đối không giữ `// responsibility()` của Report 2. Mỗi thông điệp ghi đúng dạng `tenPhuongThuc(thamSo : Kieu) : KieuTraVe` hoặc khớp tên phương thức canonical trong `Bảng 3.1` - `3.2` trong bản Word 2.2.
- **Số lời gọi, mũi tên Reply và lời gọi phản thân.** Dùng số theo cấp `1`, `1.1`, `1.2`. Các lời gọi tương ứng trong nhánh `alt` loại trừ nhau dùng chung số và có guard riêng. Bỏ mũi tên trả về `void`. Phản hồi dữ liệu, trạng thái, ngoại lệ hoặc khung nhìn kết quả (`outcomeView`, `resultView`, `downloadedFile`, `sessionContext {...}`) dùng mũi tên trả về nét đứt (`ActionTypeReturn`) và để trống số — không ghi tên phương thức (`displayOutcome()`, `showResult()`, `saveFile()`...) lên mũi tên reply. Thao tác hiển thị hoặc xử lý nội bộ trước khi trả về phải vẽ bằng lời gọi phản thân nét liền (`ActionTypeCall`, `from == to`) trên lifeline tương ứng và khai báo thao tác đó trên VOPC.
- **Tách bước tích hợp đầy đủ bằng khung `ref` (Interaction Use) và hợp nhất VOPC duy nhất (bản 2.3):**
  1. **Với 12 UC phức tạp/đa chức năng** (`2.2`, `2.3`, `2.4`, `2.8`, `2.9`, `2.10`, `2.11`, `2.12`, `2.15`, `2.16`, `2.18`, `2.19`), không nhồi toàn bộ các nhánh chức năng hoặc nhánh giao dịch lồng nhau vào một biểu đồ tuần tự duy nhất. Biểu đồ `Hình 2.X.ka` đóng vai trò **biểu đồ tuần tự tổng quan (Overview)**, giữ luồng điều phối chính (`alt`/`opt`) và đặt các khung chữ nhật **`ref` (`InteractionOccurrence` / Interaction Use)** tại vị trí gọi từng chức năng hoặc nhánh xử lý con. Mỗi khung `ref` trỏ trực tiếp tới một **biểu đồ tuần tự chi tiết vẽ riêng** (`Hình 2.X.ka.1`, `Hình 2.X.ka.2`, ..., mã XML `Hinh_2_X_ka_1`, `Hinh_2_X_ka_2`, ...).
  2. **Hợp nhất một VOPC duy nhất (`Hình 2.X.kb`):** Dù UC tách thành 1, 2, 3 hay 4 biểu đồ tuần tự con, toàn bộ lớp tham gia (Form/View, Controller, SecurityFilterChain, SessionTokenStore, Manager/Coordinator, Entity, `*DB`, `I*System`), toàn bộ phương thức (kèm tham số, kiểu trả về và lời gọi phản thân) cùng toàn bộ chiều liên kết xuất hiện trên biểu đồ tổng quan và mọi biểu đồ con đều phải góp mặt đầy đủ trong **một VOPC duy nhất** `Hình 2.X.kb`.
  3. **Với 07 UC đơn kịch bản** (`2.1`, `2.5`, `2.6`, `2.7`, `2.13`, `2.14`, `2.17`), giữ nguyên một biểu đồ tuần tự `Hình 2.X.ka` và một VOPC `Hình 2.X.kb`.
- **Quy tắc dung sai tên phương thức giữa Mã nguồn và Sơ đồ (Chấp nhận alias nhưng bắt buộc đúng hành vi):** Cho phép chấp nhận một số tên phương thức lệnh khác nhau nhẹ về cách đặt tên giữa mã nguồn `nckh-demo` và sơ đồ thiết kế (ví dụ: `register` vs `registerForTopic`, `decide` vs `approveRegistration`/`rejectRegistration`, `edit` vs `updateTopic`, `store`/`load` vs `uploadSecureAttachment`/`retrieveAttachment`, `schedule` vs `scheduleShiftJobs`) **với điều kiện bắt buộc**:
  1. **Đúng hành vi thiết kế trong sơ đồ:** thứ tự gọi, cơ chế bảo mật/kiểm quyền (`@PreAuthorize`, ownership), cơ chế khóa bi quan/lạc quan (`Account -> Topic`, `@Version`), trạng thái chuyển đổi, thông báo và ghi `AuditLog` phải khớp 100% với diễn giải và Sequence trong tài liệu.
  2. **Nhất quán giữa Sequence và VOPC/Phần 3 trong cùng tài liệu:** tên phương thức xuất hiện trên Sequence (`Hình 2.x.ka` và các biểu đồ con `Hình 2.x.ka.i`) phải có mặt đúng tên đó trong ngăn thao tác của VOPC (`Hình 2.x.kb`) và `Hình 3.1`/`Bảng 3.1`–`3.2` (không viết một tên ở Sequence, tên khác ở VOPC).
  3. **Ghi chú ánh xạ nếu khác tên:** nếu tên phương thức trên sơ đồ là tên canonical trong bản Word 2.3 nhưng khác tên hàm thực thi trong `nckh-demo`, ghi chú rõ cặp ánh xạ (`tenSoDo -> tenMaNguon`) ở bảng kiểm chuẩn Phần 3 để người chấm đối chiếu được ngay.
- **Không đặt đồng thời giao diện và lớp cài đặt của Subsystem trên cùng một Sequence:** trong `Thiết kế ca sử dụng`, tầng Application chỉ gọi tới đường đời `:I*System` (ví dụ `:IFileSecurityAndStorageSystem`, `:INotificationSystem`, `:IAuditLogSystem`) và **không vẽ đường đời lớp nội bộ** (`:FileSecurityAndStorageSystem`, `:ClamAvScanClient`...) hay thông điệp đi ra từ `:I*System`.
- **Không đưa lớp `Database` vật lý vào Sequence của UC:** tầng `Application` gọi tới 05 lớp Persistence (`:UserDB`, `:ResearchTopicDB`, `:EvaluationDB`, `:InteractionDB`, `:AdminDB`); riêng `AttachmentDB` đóng gói trong `FileSecurityAndStorageSystem` nên không đưa vào VOPC của 19 UC.
- **Trình tự trình bày mỗi bước** gồm đoạn diễn giải cơ chế, biểu đồ tuần tự `Hình 2.X.ka` (với 12 UC tách `ref` ở bước tích hợp đầy đủ: tổng quan `Hình 2.X.ka` rồi lần lượt các biểu đồ con `Hình 2.X.ka.1..m`), rồi VOPC `Hình 2.X.kb`. Đặt chú thích dưới hình. Chọn số `k` theo bản Word 2.3 và nhật ký ở Mục 3.4.
- **Nhất quán ngôn ngữ:** Tên lớp, phương thức, tham số dùng tiếng Anh chuẩn (`camelCase`/`PascalCase`); ghi chú giải thích, nhãn nhánh `[guard]` và văn bản trình bày dùng tiếng Việt thống nhất, không pha trộn tùy tiện.

### 3.4. Nhập XML, rà sơ đồ và chèn hình vào tài liệu

Bộ XML **2.3** gồm **21 tệp** (`217` sơ đồ). Mỗi `2.X.xml` chứa các cặp Sequence/VOPC của UC tương ứng; riêng 12 UC phức tạp/đa chức năng có thêm **29 biểu đồ tuần tự con** (`Hinh_2_X_ka_1..m`) đi kèm biểu đồ tổng quan dùng khung `ref` (`Hinh_2_X_ka`) và một Unified VOPC (`Hinh_2_X_kb`). Hai tệp `3.1.xml` và `3.2.xml` dành cho Phần 3. [Danh mục các cặp hình và biểu đồ con](../baseline-logs/19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md#10-tách-bước-tích-hợp-đầy-đủ-bằng-khung-ref-và-hợp-nhất-vopc-duy-nhất--bản-23-19122026-utc7)

| Thành viên | Tệp XML theo phân công |
| --- | --- |
| Nguyễn Mạnh Cường | [2.3.xml](https://drive.google.com/file/d/1cNoO7Z2KiyDhYA6aSgrvZV8mw6Txzqy5/view) *(tách `ref` +2)*, [2.4.xml](https://drive.google.com/file/d/1qtaP1NIR7_PsORcHAFFDln_MSNVedW2J/view) *(tách `ref` +1, phương án 1A)*, [2.8.xml](https://drive.google.com/file/d/15jJ7oHk5uWZjzdd0HVm0OXeJp7sEVpAE/view) *(tách `ref` +2)*, [3.1.xml](https://drive.google.com/file/d/1VH3g5Q9sOS4RYklKkxylhPrHWD32QMEc/view), [3.2.xml](https://drive.google.com/file/d/15YniCq3s04VSjaHL0NPh_r_r1npbBJca/view) |
| Nguyễn Tuấn Lâm | [2.1.xml](https://drive.google.com/file/d/17b6MohxzH3Jg2bhv-GFf_qgSUxtlPCmQ/view), [2.2.xml](https://drive.google.com/file/d/1psL0f0qGOLvbaltP-_F2eyM_PaillMLN/view) *(tách `ref` +3)*, [2.7.xml](https://drive.google.com/file/d/16BrqrhU6XSCr4NAPJfVMKXwwgRWIWSrJ/view), [2.17.xml](https://drive.google.com/file/d/13xhOdG6Jcf7LIOxffVelKsy-WG6bu7U7/view) |
| Hoàng Xuân Lực | [2.5.xml](https://drive.google.com/file/d/1hvNQjTOrdQQ67Xo9sgc2h0e9OK3WER5X/view), [2.9.xml](https://drive.google.com/file/d/1FF6krZmqFYtpr3rj_MTWMmh37K1pWIO0/view) *(tách `ref` +3)*, [2.16.xml](https://drive.google.com/file/d/1hxDd1ZdW2ldHA2DCkispXomCab9PYE-p/view) *(tách `ref` +2)*, [2.18.xml](https://drive.google.com/file/d/1335TJUz-CphCXmnc1iSXlOR5EPUx5a1Y/view) *(tách `ref` +3)* |
| Vũ Việt Dũng | [2.13.xml](https://drive.google.com/file/d/1L8SC6t1Yea9zXqYmHnHIAdPqZgMBfu9Y/view), [2.14.xml](https://drive.google.com/file/d/1g4dhpu2Pa7Bl6WYUSBeLfaZJnADdV_fL/view), [2.15.xml](https://drive.google.com/file/d/1iD5AzAFC_eKyTxQHmeVbF052nM8KlrZM/view) *(tách `ref` +4)*, [2.19.xml](https://drive.google.com/file/d/1RFrScmMD8wnLmnuTb4_4epRQENZoyGAf/view) *(tách `ref` +3)* |
| Tạ Duy Anh | [2.6.xml](https://drive.google.com/file/d/1L2Vdyk6wxCRrPlm17rt8YYoGskduJ5gm/view), [2.10.xml](https://drive.google.com/file/d/1fjbfn36dbmevAeqgjKwbcfbhwNUfX8mr/view) *(tách `ref` +2)*, [2.11.xml](https://drive.google.com/file/d/1fb4HY0QbOt-V6LE461qcr7vvTSe_yaJJ/view) *(tách `ref` +2)*, [2.12.xml](https://drive.google.com/file/d/1MumMlO-clZOvP0roXc7nztADBlylMHYu/view) *(tách `ref` +2)* |

1. Mở Word 2.3 từ liên kết ở đầu tài liệu, tra mã hình (gồm cả hướng dẫn tách `ref` ở bước tích hợp đầy đủ) và tải lại XML mới nhất từ bảng trên. Dùng Mục 4 để tìm mã nguồn cần đối chiếu. Ví dụ UC 2.15 có bước tích hợp đầy đủ gồm `Hinh_2_15_6a` (Overview với 4 khung `ref`), bốn biểu đồ con `Hinh_2_15_6a_1` đến `Hinh_2_15_6a_4` và một Unified VOPC `Hinh_2_15_6b`.
2. Nếu bắt đầu từ XML, tạo project Visual Paradigm riêng hoặc lưu một bản sao `.vpp` để làm việc. Chọn **Project → Import → XML…**, chọn tệp `.xml` đã tải và lưu project sau khi nhập. Thao tác import có thể ghi đè phần tử đã sửa, vì vậy giữ bản đang làm trước khi nhập lại. [Hướng dẫn import XML của Visual Paradigm](https://s.visual-paradigm.com/support/documents/vpuserguide/124/218/6855_importingxml.html)
3. Nếu đã chỉnh UC trong `.vpp`, lưu bản sao và nhập bản XML vừa tải vào một project riêng để so sánh. Rà từng cặp Sequence/VOPC và các biểu đồ con với Word 2.3 rồi chuyển phần chỉnh sửa cần giữ sang bản bàn giao. Với khung `ref` trên biểu đồ tổng quan, nếu muốn bật điều hướng click đúp sang biểu đồ con ngay trong `.vpp`, chuột phải vào khung `ref` → **Refer to** → chọn biểu đồ `Hinh_2_X_ka_i` tương ứng.
4. Mở từng sơ đồ sau khi nhập hoặc chỉnh sửa. Đối chiếu Sequence (gồm cả tổng quan và mọi biểu đồ con ở bước cuối) với VOPC cùng bước, rà tên phương thức, lời gọi phản thân, nhãn reply, nhánh điều kiện, thứ tự lời gọi và cơ chế thiết kế theo Mục 3.1–3.3. Kiểm tra nhãn, mũi tên và các ngăn lớp ở kích thước sẽ chèn vào tài liệu.
5. Dùng **Project → Export → Diagrams as Image…** để xuất PNG ở tỷ lệ **`200%–300%`** (hoặc xuất **SVG** cho slide/tài liệu để tránh vỡ nét). Đặt tên theo mã `Hinh_2_X_ka.png`, `Hinh_2_X_ka_1.png`..`Hinh_2_X_ka_m.png` (nếu là UC tách `ref`) và `Hinh_2_X_kb.png` với `k` là số bước trong Word 2.3. Trong [tài liệu Thiết kế ca sử dụng](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit), đặt biểu đồ tổng quan `a` → lần lượt các biểu đồ con `a.1`..`a.m` → cuối cùng là Unified VOPC `b`, đặt chú thích dưới mỗi hình và đặt đoạn diễn giải trước nhóm hình như Mục 3.5. Bàn giao cho Cường đường dẫn `.vpp`, ảnh và danh sách lớp/phương thức hoặc ánh xạ cần đưa vào Bảng 3.1–3.3. [Hướng dẫn xuất ảnh của Visual Paradigm](https://circle.visual-paradigm.com/docs/export-and-import/export-as-images/exporting-multiple-diagrams-as-images/)

**Rà bước phân tán.** Đối chiếu riêng cặp Sequence/VOPC của bước này với kiến trúc. Kiểm tra đường gọi HTTPS từ Form/View tới Web API Controller, cách truyền query/JSON/multipart, DTO và mã phản hồi. Trên máy chủ, thể hiện lời gọi Java tới Manager hoặc giao diện hệ thống con. Kiểm tra cookie và CSRF khi áp dụng. Với UC 2.15, thể hiện tác vụ gửi sang Khoa sau commit và phân biệt với HTTP 202 trả về trình duyệt. [Kiến trúc phân tán, mục 2.2](https://docs.google.com/document/d/1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI/edit?tab=t.0#heading=h.6m7v6fl80p2)

### 3.5. Mẫu trình bày và yêu cầu bàn giao Google Docs

Mỗi thành viên gửi cho Cường **một link Google Docs có quyền chỉnh sửa**, chứa đầy đủ các UC được giao ở Mục 2 để ghép vào bản chung. Dùng bốn UC đã hoàn thiện trong file bàn giao để tham khảo bố cục. Lấy nội dung, mã hình (bao gồm khung `ref` và biểu đồ con bản 2.3) và hợp đồng API từ Word 2.3, XML mới nhất và mã trên `main`. [UC 2.5 Nộp báo cáo](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0#heading=h.fj462eye54r0), [UC 2.9 Theo dõi báo cáo](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0#heading=h.inmbyuuqy75), [UC 2.16 Đặt lịch hẹn](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0#heading=h.jjivzo2o79t2), [UC 2.18 Quản lý lịch hẹn](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0#heading=h.6j1svv2akl63).

1. **Mở đầu mỗi UC.** Dùng Heading 2 theo dạng `2.X. Tên ca sử dụng`, sau đó viết một đoạn ngắn nêu tác nhân, mục tiêu và kết quả chính. Đặt chú thích `Bảng 2.X. Ánh xạ phần tử phân tích sang phần tử thiết kế của ca sử dụng …` phía trên bảng ba cột **Phần tử phân tích**, **Phần tử thiết kế** và **Quyết định thiết kế**. Ghi lý do giữ, đổi hoặc tách lớp và cơ chế áp dụng. Với lớp hoặc giao diện mới, điền **Chưa có ở mức phân tích** ở cột đầu, ghi tên phần tử thiết kế và lý do bổ sung ở hai cột còn lại. Đối chiếu phần tử ban đầu với [tài liệu Phân tích ca sử dụng](https://docs.google.com/document/d/1xmKi8Gwgpxb8NV5C4qhTUlr2jfWiH8mWhwCx4U8mVWo/edit?tab=t.0#heading=h.bq7tugk636gs).
2. **Trình bày đủ các bước của UC bằng Heading 3.** Bắt đầu với giao diện hệ thống con, thêm từng cơ chế thiết kế áp dụng, rồi đến phân tán và tích hợp đầy đủ. UC 2.2, 2.13 và 2.14 có bước cuối `2.X.4`, UC 2.15 có bước cuối `2.15.6`, các UC còn lại có bước cuối `2.X.5`.
3. **Giữ cùng bố cục cho mỗi bước.** Sau tiêu đề, viết đoạn diễn giải cơ chế và dẫn mã hình. Với các bước trước tích hợp cuối (và 07 UC đơn kịch bản ở bước cuối), đặt **ảnh Sequence → chú thích `Hình 2.X.ka. Biểu đồ tuần tự …` → ảnh VOPC → chú thích `Hình 2.X.kb. VOPC …`**. Với bước tích hợp đầy đủ của 12 UC tách `ref`, đặt **ảnh Tổng quan `Hình 2.X.ka` (khung `ref`) → lần lượt các ảnh biểu đồ con `Hình 2.X.ka.1`, `Hình 2.X.ka.2`, … → cuối cùng là ảnh Unified VOPC `Hình 2.X.kb`**. Căn giữa ảnh, chú thích hình và chú thích bảng như mẫu. Rà chế độ in để chữ trong sơ đồ đọc được và chú thích ở cùng trang với hình.
4. **Viết rõ bước tích hợp cuối.** Trước nhóm hình tích hợp cuối của UC, trình bày luồng chính bằng danh sách theo thứ tự xử lý. Thêm mục *Các luồng ngoại lệ* ghi điều kiện và kết quả của từng nhánh. Ghi mã HTTP khi nhánh đi qua Web API và đối chiếu route, DTO, phản hồi theo Mục 5.1.
5. **Kiểm tra ánh xạ và chuẩn UML 2.5 trước khi chốt hình.** Với từng bước (và toàn bộ tổ hợp biểu đồ tổng quan + biểu đồ con đối chiếu Unified VOPC ở bước cuối), kiểm tra bảng ánh xạ từ phân tích sang thiết kế với tên lớp, chữ ký phương thức và hành vi trong `nckh-demo` ở Mục 4. Kiểm tra mọi lời gọi trên biểu đồ tổng quan và mọi biểu đồ con đều có thao tác tương ứng trên Unified VOPC. Nếu tên trong mã khác tên thiết kế mà hành vi tương đương, ghi rõ cặp tên để hợp nhất ở Phần 3. Rà Mục 3.1–3.3 trong Visual Paradigm trước khi xuất PNG, đặc biệt là lifeline dạng `:TenLop`, khung `ref`, lời gọi phản thân/reply, ba ngăn của lớp, cùng stereotype và quan hệ UML phù hợp.
6. **Bàn giao theo mốc Mục 2.** Gửi link Google Docs kèm mã UC, đường dẫn `.vpp` và PNG (đủ ảnh tổng quan, ảnh con và Unified VOPC), danh sách lớp/phương thức cần hợp nhất vào Bảng 3.1–3.3, ghi chú đối chiếu API theo Mục 5.1 và link PR nếu có sửa code. Kiểm tra Cường mở và chỉnh sửa được tài liệu trước khi báo đã bàn giao.

---

## 4. Chi tiết phân công, mã hình và ánh xạ mã nguồn `nckh-demo`

Tầng Presentation có 20 mô-đun trong `static/js/forms/` và `PeriodReportStatisticalView.js` trong `static/js/views/` theo tên Assignment 03. `research.js` và `oversight.js` ánh xạ route tới các mô-đun. Khi tra cứu sơ đồ, dùng tên Form và hàm export trong bảng dưới đây. Form đăng ký được gọi trên trang chi tiết đề tài, Form đề xuất được gọi trên trang đề tài hướng dẫn, còn Form nộp báo cáo được gọi ở tab Báo cáo của workspace. [Báo cáo kỹ thuật kiến trúc NCKH](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

**Phạm vi đối soát Assignment 03** gồm 19 UC và 217 sơ đồ trong bảng phân công (từ bản 2.3: 188 sơ đồ gốc + 29 biểu đồ tuần tự con tách bằng khung `ref` ở 12 UC phức tạp/đa chức năng). Trang khách, tên hiển thị theo ngôn ngữ, dữ liệu mẫu theo MSSV, đề tài mẫu mới, xem trước CV, chat, đính kèm và xem trước tệp chat, cùng thông báo tin nhắn được ghi dưới nhãn **Mở rộng demo ngoài Assignment 03**. Các Form, Controller hoặc subsystem dùng lại trong những luồng này là điểm tích hợp của bản demo. Danh mục mở rộng, sửa dữ liệu demo và chênh lệch schema được đối chiếu theo mục 4.10–4.13 của Baseline Log 17 và mục 2.5, 5.3–5.4 của báo cáo kỹ thuật. [Baseline Log 17](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md) · [Báo cáo kỹ thuật](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

Tra hình theo mã trong bảng dưới đây và lấy hình từ XML tương ứng ở Mục 3.4. Đường dẫn mã nguồn tính từ `nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/`, trừ khi có ghi `src/main/resources/` hoặc `src/test/`.

---

### 4.1. Nguyễn Mạnh Cường (`24020052`) — 03 UC (`2.3`, `2.4`, `2.8`) + Phần 3 (37 sơ đồ)

**Trọng tâm nghiệp vụ:** Chuỗi đầu vào của Sinh viên từ quản lý hồ sơ học vụ (`2.3`, đồng bộ Trường `IUniversityDBSystem`) -> chụp `profile_snapshot_json` và đăng ký đề tài chống nhấn đúp (`2.4`, `Idempotency-Key`) -> phê duyệt sinh viên xử lý tranh chấp đồng thời (`2.8`, khóa bi quan `Account -> RegistrationShift -> ResearchTopic`, `StudentPeriodMembership`, tự chuyển `FULL_QUOTA`), đồng thời phụ trách **Phần 3** hợp nhất toàn bộ 19 VOPC và kiểm chuẩn cuối.

| Mục / UC | Mã hình trong Word 2.3 | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- |
| **UC 2.3** Quản lý hồ sơ cá nhân *(Sinh viên — tách `ref` +2)* | Hình 2.3.1a/b đến 2.3.4a/b; bước cuối: **2.3.5a** (Overview `ref`), **2.3.5a.1** (`Hinh_2_3_5a_1`: mở hồ sơ & đồng bộ học vụ), **2.3.5a.2** (`Hinh_2_3_5a_2`: cập nhật hồ sơ & CV), **2.3.5b** (Unified VOPC) **(12 hình)** | `api/controller/StudentProfileApiController.java`, `api/dto/StudentProfileDTO.java`, `service/StudentProfileManager.java`, `domain/model/StudentProfile.java`, `subsystem/interfaces/IUniversityDBSystem.java`, `subsystem/university/{UniversityDBSystem,UniversityApiAdapter,AcademicProfileMapper}.java`, `mock-server/mappings/university.json`, [StudentProfileForm.js](../nckh-demo/src/main/resources/static/js/forms/StudentProfileForm.js) (`renderStudentProfile()`) |
| **UC 2.4** Đăng ký đề tài *(Sinh viên — tách `ref` +1, phương án 1A phục vụ bảo vệ)* | Hình 2.4.1a/b đến 2.4.4a/b; bước cuối: **2.4.5a** (Overview `ref`: xác thực & `Idempotency-Key`, 7 lifeline), **2.4.5a.1** (`Hinh_2_4_5a_1`: khóa giao dịch, chụp hồ sơ & lưu đăng ký mới, 7 lifeline), **2.4.5b** (Unified VOPC) **(11 hình)** | `api/controller/TopicRegistrationApiController.java`, `api/dto/RegistrationDTO.java`, `service/TopicRegistrationManager.java`, `domain/model/{TopicRegistration,IdempotencyRecord}.java`, `domain/enums/RegistrationStatusEnum.java`, `persistence/ResearchTopicDB.java`, [TopicRegistrationForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicRegistrationForm.js) (`renderRegistrationAction()`, `renderTopicRegistrations()`), [TopicSearchForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSearchForm.js) |
| **UC 2.8** Phê duyệt sinh viên *(Giảng viên - Trọng tâm đồng thời `R-07` — tách `ref` +2)* | Hình 2.8.1a/b đến 2.8.4a/b; bước cuối: **2.8.5a** (Overview `ref`), **2.8.5a.1** (`Hinh_2_8_5a_1`: Approve), **2.8.5a.2** (`Hinh_2_8_5a_2`: Reject), **2.8.5b** (Unified VOPC) **(12 hình)** | `api/controller/TopicRegistrationApiController.java`, `service/TopicRegistrationManager.java`, `domain/model/{TopicRegistration,StudentPeriodMembership,ResearchTopic}.java`, `persistence/ResearchTopicDB.java`, [ApplicantApprovalForm.js](../nckh-demo/src/main/resources/static/js/forms/ApplicantApprovalForm.js) (`renderApplicantApproval()`), `scripts/check-demo.py` (`DS-04`) |
| **Phần 3** Hợp nhất Lớp, Hệ thống con, Phụ thuộc Gói & Kiểm chuẩn | `Hình 3.1` và `Hình 3.2` **(2 hình)** | Toàn bộ cây `src/main/java/vn/edu/vnu/uet/nckh/` (`Bảng 3.1`-`3.3` đối chiếu với 15 Controllers, 15 Managers, 06 `*DB`, 06 `I*System`), `src/test/java/.../domain/model/DomainRulesAndStateTest.java` |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `StudentProfileApiController`, `StudentProfileManager`, `TopicRegistrationApiController`, `TopicRegistrationManager`, `subsystem/university/*`, `subsystem/scheduler/*`, `StudentProfileDTO`, `RegistrationDTO`, `DomainRulesAndStateTest`, và vai trò **Gatekeeper** cho `ResearchTopicDB.java`, `static/js/app.js`, `static/js/ui.js`.

---

### 4.2. Nguyễn Tuấn Lâm (`24020196`) — 04 UC (`2.1`, `2.2`, `2.7`, `2.17`) (41 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ tuyến bảo mật cốt lõi: đăng nhập BCrypt/Opaque Session/CSRF/khóa brute-force 30 phút/ghi log vượt quyền `403` (`2.1`), kiểm soát dữ liệu công khai và ẩn điểm `final_defense_score` trước `result_publish_date` (`2.2`), quét mã độc ClamAV đồng bộ fail-closed cho tài liệu đề xuất/hướng dẫn (`2.7`, `2.17`) và cơ chế khóa trường cốt lõi `isCoreLocked`/`NS-05` sau khi đề tài được duyệt (`2.17`).

| UC | Mã hình trong Word 2.3 | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- |
| **UC 2.1** Đăng nhập *(Người dùng - Bảo mật xác thực `R-01`, `R-02` — đơn kịch bản)* | Hình 2.1.1a/b đến Hình 2.1.5a/b **(10 hình)** | `api/controller/AuthApiController.java`, `api/dto/AuthResultDTO.java`, `service/AuthenticationManager.java`, `security/{SecurityConfig,OpaqueSessionAuthFilter,SessionTokenStore,LoginAttemptTracker,SecurityIntrusionRecorder,PrincipalAccount}.java`, `api/advice/ApiExceptionHandler.java`, `domain/model/{Account,UserSession}.java`, `persistence/UserDB.java`, `db/migration/V5__auth_lockout_configs.sql`, [SignInForm.js](../nckh-demo/src/main/resources/static/js/forms/SignInForm.js) (`openSignInForm()`), `scripts/check-demo.py` (`DS-01`) |
| **UC 2.2** Tra cứu đề tài *(Người dùng - Quyền riêng tư & ẩn điểm — tách `ref` +3)* | Hình 2.2.1a/b đến 2.2.3a/b; bước cuối: **2.2.4a** (Overview `ref`), **2.2.4a.1** (`Hinh_2_2_4a_1`: tìm kiếm & lọc), **2.2.4a.2** (`Hinh_2_2_4a_2`: xem chi tiết), **2.2.4a.3** (`Hinh_2_2_4a_3`: tải tệp đính kèm), **2.2.4b** (Unified VOPC) **(11 hình)** | `api/controller/TopicCatalogApiController.java`, `api/dto/{TopicSummaryDTO,TopicDetailDTO}.java`, `service/TopicCatalogManager.java`, `domain/model/ResearchTopic.java`, `domain/enums/TopicStatusEnum.java`, [TopicSearchForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSearchForm.js) (`renderTopicSearch()`, `renderTopicDetail()`), [topicDisplay.js](../nckh-demo/src/main/resources/static/js/components/topicDisplay.js) |
| **UC 2.7** Đề xuất đề tài nghiên cứu *(Giảng viên - Quét ClamAV — đơn kịch bản)* | Hình 2.7.1a/b đến Hình 2.7.5a/b **(10 hình)** | `api/controller/TopicCatalogApiController.java`, `service/TopicCatalogManager.java`, `subsystem/interfaces/{IFileSecurityAndStorageSystem,FileData,AttachmentType}.java`, `subsystem/filesecurity/{FileSecurityAndStorageSystem,FileValidationPolicy,ClamAvScanClient,LocalFileStorageAdapter,MalwareAlert}.java`, `persistence/AttachmentDB.java`, [TopicProposalForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicProposalForm.js) (`renderTopicProposalAction()`), [TopicSupervisionForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSupervisionForm.js) |
| **UC 2.17** Quản lý đề tài hướng dẫn *(Giảng viên - Khóa cốt lõi `NS-05` & ClamAV — đơn kịch bản)* | Hình 2.17.1a/b đến Hình 2.17.5a/b **(10 hình)** | `api/controller/{TopicCatalogApiController,ResearchWorkspaceApiController}.java`, `api/dto/WorkspaceDTO.java`, `service/{TopicCatalogManager,ResearchWorkspaceManager}.java`, `subsystem/filesecurity/AttachmentReconciliationService.java`, [TopicSupervisionForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicSupervisionForm.js) (`renderTopicSupervision()`, `renderWorkspaceMaterials()`, `renderWorkspaceAnnouncements()`), [ResearchWorkspaceView.js](../nckh-demo/src/main/resources/static/js/views/ResearchWorkspaceView.js), `src/test/java/.../subsystem/filesecurity/FileValidationAndScannerTest.java`, `scripts/check-demo.py` (`DS-02`, `DS-03`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `AuthApiController`, `AuthenticationManager`, `TopicCatalogApiController`, `TopicCatalogManager`, `ResearchWorkspaceApiController`, `ResearchWorkspaceManager`, toàn bộ `security/*`, `ApiExceptionHandler.java`, `subsystem/filesecurity/*`, `AttachmentDB.java`, `AuthResultDTO`, `TopicSummaryDTO`, `TopicDetailDTO`, `WorkspaceDTO`, `FileValidationAndScannerTest`, và vai trò **Gatekeeper** cho `UserDB.java`.  
*(Lưu ý kiểm chứng ánh xạ riêng cho Lâm: có thể dọn nốt việc `TopicCatalogManager` và `ResearchWorkspaceManager` đang gọi đọc `AttachmentDB.findGuidanceFilesByTopic` bằng cách đi qua `IFileSecurityAndStorageSystem` trong phạm vi tệp độc quyền của mình mà không ảnh hưởng ai khác.)*

---

### 4.3. Hoàng Xuân Lực (`24020214`) — 04 UC (`2.5`, `2.9`, `2.16`, `2.18`) (48 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ quá trình Sinh viên thực hiện nghiên cứu và tương tác trực tiếp hai chiều với Giảng viên hướng dẫn: nộp báo cáo định kỳ/tổng kết gắn nhãn `ON_TIME`/`LATE` kèm `Idempotency-Key` (`2.5`), theo dõi/chấm điểm quá trình và gửi nhắc nộp quá hạn có cooldown (`2.9`), xem lịch biểu chung GVHD và đặt lịch hẹn (`2.16`), xác nhận/từ chối/hủy lịch hẹn kèm nhắc tự động trước 30 phút (`2.18`).

| UC | Mã hình trong Word 2.3 | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- |
| **UC 2.5** Nộp báo cáo *(Sinh viên — đơn kịch bản)* | Hình 2.5.1a/b đến Hình 2.5.5a/b **(10 hình)** | `api/controller/ProgressReportApiController.java`, `api/dto/ProgressReportDTO.java`, `service/ReportTrackingManager.java`, `domain/model/ProgressReport.java`, `domain/enums/{ReportTypeEnum,ReportStatusEnum}.java`, [ReportSubmissionForm.js](../nckh-demo/src/main/resources/static/js/forms/ReportSubmissionForm.js) (`renderReportSubmissionAction()`), [ResearchWorkspaceView.js](../nckh-demo/src/main/resources/static/js/views/ResearchWorkspaceView.js), [ReportTable.js](../nckh-demo/src/main/resources/static/js/components/ReportTable.js) |
| **UC 2.9** Theo dõi báo cáo *(Giảng viên - đối ứng `2.5` — tách `ref` +3)* | Hình 2.9.1a/b đến 2.9.4a/b; bước cuối: **2.9.5a** (Overview `ref`), **2.9.5a.1** (`Hinh_2_9_5a_1`: tải tệp báo cáo), **2.9.5a.2** (`Hinh_2_9_5a_2`: chấm điểm quá trình), **2.9.5a.3** (`Hinh_2_9_5a_3`: gửi nhắc quá hạn), **2.9.5b** (Unified VOPC) **(13 hình)** | `api/controller/ProgressReportApiController.java`, `service/ReportTrackingManager.java`, [ReportTrackingForm.js](../nckh-demo/src/main/resources/static/js/forms/ReportTrackingForm.js) (`renderReportTracking()`), [ReportTable.js](../nckh-demo/src/main/resources/static/js/components/ReportTable.js), `scripts/check-demo.py` (mục `UC 2.5, 2.9`) |
| **UC 2.16** Đặt lịch hẹn *(Sinh viên — tách `ref` +2)* | Hình 2.16.1a/b đến 2.16.4a/b; bước cuối: **2.16.5a** (Overview `ref`), **2.16.5a.1** (`Hinh_2_16_5a_1`: xem lịch biểu GVHD), **2.16.5a.2** (`Hinh_2_16_5a_2`: gửi yêu cầu đặt lịch), **2.16.5b** (Unified VOPC) **(12 hình)** | `api/controller/AppointmentApiController.java`, `api/dto/AppointmentDTO.java`, `service/AppointmentCoordinator.java`, `domain/model/{Appointment,StaffProfile}.java`, `domain/enums/{MeetingModeEnum,AppointmentStatusEnum}.java`, `persistence/InteractionDB.java`, [AppointmentBookingForm.js](../nckh-demo/src/main/resources/static/js/forms/AppointmentBookingForm.js) (`renderAppointmentBooking()`), [AppointmentTable.js](../nckh-demo/src/main/resources/static/js/components/AppointmentTable.js) |
| **UC 2.18** Quản lý lịch hẹn *(Giảng viên - đối ứng `2.16`, nhắc trước 30p — tách `ref` +3)* | Hình 2.18.1a/b đến 2.18.4a/b; bước cuối: **2.18.5a** (Overview `ref`), **2.18.5a.1** (`Hinh_2_18_5a_1`: Confirm), **2.18.5a.2** (`Hinh_2_18_5a_2`: Reject), **2.18.5a.3** (`Hinh_2_18_5a_3`: Cancel), **2.18.5b** (Unified VOPC) **(13 hình)** | `api/controller/AppointmentApiController.java`, `service/AppointmentCoordinator.java`, `persistence/InteractionDB.java`, `subsystem/interfaces/INotificationSystem.java`, `subsystem/notification/{NotificationSystem,NotificationWorker,SsePublisherRegistry,EmailNotificationChannel,OutboxRecoveryHandler}.java`, `api/controller/NotificationApiController.java`, `service/NotificationManager.java`, [AppointmentManagementForm.js](../nckh-demo/src/main/resources/static/js/forms/AppointmentManagementForm.js) (`renderAppointmentManagement()`), [AppointmentTable.js](../nckh-demo/src/main/resources/static/js/components/AppointmentTable.js), [NotificationView.js](../nckh-demo/src/main/resources/static/js/views/NotificationView.js), `scripts/check-demo.py` (`DS-07`, `UC 2.16 & 2.18`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `ProgressReportApiController`, `ReportTrackingManager`, `AppointmentApiController`, `AppointmentCoordinator`, `NotificationApiController`, `NotificationManager`, `InteractionDB.java`, `subsystem/notification/*`, `ProgressReportDTO`, `AppointmentDTO`, `NotificationDTO`.

---

### 4.4. Vũ Việt Dũng (`24020097`) — 04 UC (`2.13`, `2.14`, `2.15`, `2.19`) (45 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ khối Quản trị viên và Điều phối hệ thống cấp Khoa: lập lịch 08 mốc đợt NCKH kích hoạt job nền (`2.13`), phân công hội đồng nghiệm thu/phúc khảo chống xung đột lợi ích (`2.14`), tạo/đóng/hủy ca đăng ký tự động và đồng bộ bền vững sang Hệ thống Khoa (`2.15`), quản lý tài khoản RBAC đa vai trò, khóa/mở tài khoản thu hồi phiên tức thời & đóng SSE, bảo vệ Admin cuối và tra cứu `AuditLog` che điểm (`2.19`).

| UC | Mã hình trong Word 2.3 | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- |
| **UC 2.13** Lên lịch trình các đợt NCKH *(Trưởng khoa — đơn kịch bản)* | Hình 2.13.1a/b đến Hình 2.13.4a/b **(8 hình)** | `api/controller/ScheduleAndCouncilApiController.java`, `api/dto/{ResearchPeriodDTO,PeriodSummaryDTO}.java`, `service/ScheduleAndCouncilManager.java`, `domain/model/{ResearchPeriod,ScheduledJob}.java`, `domain/enums/PeriodStatusEnum.java`, `subsystem/interfaces/IBackgroundJobSchedulerSystem.java`, `subsystem/scheduler/{BackgroundJobSchedulerSystem,JobPollingScheduler,ScheduledJobHandler}.java`, [PeriodScheduleForm.js](../nckh-demo/src/main/resources/static/js/forms/PeriodScheduleForm.js) (`renderPeriodSchedule()`), [PeriodReportStatisticalView.js](../nckh-demo/src/main/resources/static/js/views/PeriodReportStatisticalView.js) (`renderPeriodReport()`, UC 3.23) |
| **UC 2.14** Phân công hội đồng *(Trưởng khoa — đơn kịch bản)* | Hình 2.14.1a/b đến Hình 2.14.4a/b **(8 hình)** | `api/controller/ScheduleAndCouncilApiController.java`, `service/ScheduleAndCouncilManager.java`, `domain/model/CouncilAssignment.java`, `domain/enums/CouncilTypeEnum.java`, [CouncilAssignmentForm.js](../nckh-demo/src/main/resources/static/js/forms/CouncilAssignmentForm.js) (`renderCouncilAssignment()`) |
| **UC 2.15** Quản lý ca đăng ký *(Quản trị viên - Trọng tâm Lập lịch & Đồng bộ Khoa `R-12` — tách `ref` +4)* | Hình 2.15.1a/b đến 2.15.5a/b; bước cuối: **2.15.6a** (Overview `ref`), **2.15.6a.1** (`Hinh_2_15_6a_1`: createShift), **2.15.6a.2** (`Hinh_2_15_6a_2`: cancelShift), **2.15.6a.3** (`Hinh_2_15_6a_3`: closeShiftAndExport), **2.15.6a.4** (`Hinh_2_15_6a_4`: retrySyncTask), **2.15.6b** (Unified VOPC) **(16 hình)** | `api/controller/AdminShiftApiController.java`, `api/dto/{ShiftDTO,SyncTaskStatusDTO}.java`, `service/RegistrationShiftManager.java`, `domain/model/{RegistrationShift,FacultySyncTask}.java`, `domain/enums/ShiftStatusEnum.java`, `subsystem/interfaces/IFacultyManagementSystem.java`, `subsystem/faculty/{FacultyManagementSystem,FacultyApiClient,FacultyPayloadSerializer,FacultySyncWorker,FacultySyncRecoveryHandler}.java`, `mock-server/mappings/faculty.json`, [RegistrationShiftManagementForm.js](../nckh-demo/src/main/resources/static/js/forms/RegistrationShiftManagementForm.js) (`renderRegistrationShiftManagement()`), `src/test/java/.../subsystem/faculty/FacultyApiClientTest.java`, `scripts/check-demo.py` (`DS-08`, `Startup Recovery B3`) |
| **UC 2.19** Quản lý người dùng *(Quản trị viên - Trọng tâm RBAC, Thu hồi phiên/SSE & AuditLog `R-04`, `R-06` — tách `ref` +3)* | Hình 2.19.1a/b đến 2.19.4a/b; bước cuối: **2.19.5a** (Overview `ref`), **2.19.5a.1** (`Hinh_2_19_5a_1`: updateAccountRoles), **2.19.5a.2** (`Hinh_2_19_5a_2`: lockAccount), **2.19.5a.3** (`Hinh_2_19_5a_3`: unlockAccount), **2.19.5b** (Unified VOPC) **(13 hình)** | `api/controller/{UserAccountApiController,SystemConfigApiController,SystemErrorReportApiController}.java`, `api/dto/{AccountSummaryDTO,AuditLogDTO,SystemConfigDTO,SystemErrorReportDTO}.java`, `service/{UserAccountManager,SystemConfigManager,SystemErrorReportManager}.java`, `persistence/AdminDB.java`, `domain/model/{Role,AccountRole,AuditLog,SystemConfig,SystemErrorReport}.java`, `subsystem/interfaces/{IAuditLogSystem,AuditEvent,AuditLogFilter}.java`, `subsystem/audit/{AuditLogSystem,AuditEventSanitizer,ScoreMaskingFilter,SecurityAlertEvaluator}.java`, [UserAccountManagementForm.js](../nckh-demo/src/main/resources/static/js/forms/UserAccountManagementForm.js) (`renderUserAccounts()`, `renderAccountAudit()`), [SystemConfigAndErrorForm.js](../nckh-demo/src/main/resources/static/js/forms/SystemConfigAndErrorForm.js) (UC 3.4/3.27, NFR 6), `src/test/java/.../subsystem/audit/AuditLogSecurityTest.java`, `scripts/check-demo.py` (`DS-09`, `DS-10`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `ScheduleAndCouncilApiController`, `ScheduleAndCouncilManager`, `AdminShiftApiController`, `RegistrationShiftManager`, `UserAccountApiController`, `UserAccountManager`, `SystemConfig*`, `SystemErrorReport*`, `AdminDB.java`, `subsystem/faculty/*`, `FacultyApiClientTest`, và vai trò **Gatekeeper** cho `db/migration/*` & `docker-compose.yml`.

---

### 4.5. Tạ Duy Anh (`24020025`) — 04 UC (`2.6`, `2.10`, `2.11`, `2.12`) (46 sơ đồ)

**Trọng tâm nghiệp vụ:** Toàn bộ chu trình Thẩm định, Nghiệm thu và Phúc khảo của Hội đồng khoa: phê duyệt/từ chối đề tài và khóa trường cốt lõi (`2.10`), đánh giá nghiệm thu với khóa lạc quan `@Version` trên `EvaluationRecord` và chỉ tổng hợp `final_defense_score` khi đủ 100% hội đồng (`2.11`), sinh viên gửi đơn khiếu nại trong cửa sổ 07 ngày làm việc (`WorkingDayCalendar`) kèm minh chứng (`2.6`), và hội đồng phúc khảo độc lập xử lý đơn bảo toàn phiếu chấm ban đầu (`2.12`).

| UC | Mã hình trong Word 2.3 | Tệp mã nguồn đối chiếu trong `nckh-demo` |
| :--- | :--- | :--- |
| **UC 2.10** Phê duyệt đề tài *(Thành viên Hội đồng — tách `ref` +2)* | Hình 2.10.1a/b đến 2.10.4a/b; bước cuối: **2.10.5a** (Overview `ref`), **2.10.5a.1** (`Hinh_2_10_5a_1`: Approve), **2.10.5a.2** (`Hinh_2_10_5a_2`: Reject), **2.10.5b** (Unified VOPC) **(12 hình)** | `api/controller/EvaluationApiController.java`, `service/CouncilEvaluationManager.java`, `domain/model/ResearchTopic.java`, [TopicApprovalForm.js](../nckh-demo/src/main/resources/static/js/forms/TopicApprovalForm.js) (`renderTopicApproval()`), `scripts/check-demo.py` (`DS-03`) |
| **UC 2.11** Đánh giá đề tài *(Thành viên Hội đồng - Trọng tâm `@Version` & `R-08` — tách `ref` +2)* | Hình 2.11.1a/b đến 2.11.4a/b; bước cuối: **2.11.5a** (Overview `ref`), **2.11.5a.1** (`Hinh_2_11_5a_1`: tải báo cáo nghiệm thu), **2.11.5a.2** (`Hinh_2_11_5a_2`: chấm điểm nghiệm thu), **2.11.5b** (Unified VOPC) **(12 hình)** | `api/controller/EvaluationApiController.java`, `api/dto/EvaluationRecordDTO.java`, `service/CouncilEvaluationManager.java`, `domain/model/EvaluationRecord.java` (`@Entity`, `@Version`), `domain/enums/EvaluationRoundEnum.java`, `persistence/EvaluationDB.java`, `persistence/repo/EvaluationRecordRepository.java`, [DefenseEvaluationForm.js](../nckh-demo/src/main/resources/static/js/forms/DefenseEvaluationForm.js) (`renderDefenseEvaluation()`), [EvaluationScoreForm.js](../nckh-demo/src/main/resources/static/js/components/EvaluationScoreForm.js), `scripts/check-demo.py` (`DS-05`) |
| **UC 2.6** Khiếu nại điểm *(Sinh viên - Cửa sổ 07 ngày làm việc & ClamAV `R-03` — đơn kịch bản)* | Hình 2.6.1a/b đến Hình 2.6.5a/b **(10 hình)** | `api/controller/GradeAppealApiController.java`, `api/dto/{GradeAppealDTO,AppealWindowDTO}.java`, `service/{GradeAppealManager,WorkingDayCalendar}.java`, `domain/model/GradeAppeal.java`, `domain/enums/AppealStatusEnum.java`, `persistence/EvaluationDB.java`, [GradeAppealSubmissionForm.js](../nckh-demo/src/main/resources/static/js/forms/GradeAppealSubmissionForm.js) (`renderGradeAppealSubmission()`), `src/test/java/.../service/WorkingDayCalendarTest.java`, `scripts/check-demo.py` (`DS-06`) |
| **UC 2.12** Phúc khảo *(Thành viên Hội đồng - Độc lập với `2.11` — tách `ref` +2)* | Hình 2.12.1a/b đến 2.12.4a/b; bước cuối: **2.12.5a** (Overview `ref`), **2.12.5a.1** (`Hinh_2_12_5a_1`: tải minh chứng khiếu nại), **2.12.5a.2** (`Hinh_2_12_5a_2`: giải quyết phúc khảo), **2.12.5b** (Unified VOPC) **(12 hình)** | `api/controller/GradeAppealApiController.java`, `service/GradeAppealManager.java`, `domain/model/{GradeAppeal,EvaluationRecord}.java`, `persistence/EvaluationDB.java`, [AppealResolutionForm.js](../nckh-demo/src/main/resources/static/js/forms/AppealResolutionForm.js) (`renderAppealResolution()`), [EvaluationScoreForm.js](../nckh-demo/src/main/resources/static/js/components/EvaluationScoreForm.js), `scripts/check-demo.py` (`DS-06`) |

**Phạm vi độc quyền khi sửa mã nguồn (nếu có):** `EvaluationApiController`, `CouncilEvaluationManager`, `GradeAppealApiController`, `GradeAppealManager`, `WorkingDayCalendar.java`, `EvaluationDB.java`, `EvaluationRecord.java`, `EvaluationRecordRepository.java`, `EvaluationRecordDTO`, `GradeAppealDTO`, `AppealWindowDTO`, `WorkingDayCalendarTest`, `subsystem/audit/*` và `AuditLogSecurityTest`.

---

### 4.6. Căn cứ đối soát bổ sung ngày 07/12/2026

| Phạm vi rà soát | Phân loại để đối chiếu Assignment 03 |
| --- | --- |
| UC 2.3, UC 2.4 và UC 2.8 | Hồ sơ tại thời điểm gửi nằm trong luồng chính. `TopicRegistrationManager`, `UserDB` và `ApplicantApprovalForm` lấy và hiển thị đủ trường đã lưu. Giảng viên hướng dẫn đọc bản chụp của đúng đề tài. |
| UC 2.2, UC 2.4, UC 2.7 và UC 2.8 | `[Mở rộng Demo/UX]` Tiêu chí GPA/năm học, nhánh có lý do ngoại lệ, xem trước CV đã nộp và nhận xét duyệt. Ánh xạ bổ sung qua `TopicEligibility`, các form đề xuất, đăng ký, duyệt và migration `V13`. |
| Thông báo và không gian đề tài | `[Mở rộng Demo/UX]` Liên kết theo tác nhân và đối tượng, lối tắt mã đề tài, làm mới màn hình sau cập nhật từ phiên khác. Dùng `NotificationView`, `NotificationSystem`, `ResearchWorkspaceManager` và `app.js`. |

Khi rà sơ đồ, dùng 19 UC và 217 sơ đồ trong phân công bản 2.3 làm mốc. Các nhóm mở rộng ở bảng trên được truy vết qua nhật ký triển khai mục 4.14 và bảng migration báo cáo kỹ thuật. [Nhật ký triển khai](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md) · [Báo cáo kỹ thuật](BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md)

## 5. Ma trận Chống chồng lấn Tệp Dùng chung (Git / PR Rules)

Khi cần chỉnh sửa mã nguồn `nckh-demo` trong lúc đối chiếu ánh xạ, bắt buộc tuân thủ bảng phân quyền tệp dùng chung dưới đây:

| Tệp dùng chung | Người giữ chốt (Gatekeeper) | Quy tắc chỉnh sửa tránh xung đột |
| :--- | :---: | :--- |
| `persistence/ResearchTopicDB.java` | **Nguyễn Mạnh Cường** | Thành viên cần thêm phương thức query phải tạo nhánh từ `main` mới nhất, thêm vào cuối phần nhóm bảng của mình và gắn Cường review trước khi gộp. |
| `persistence/UserDB.java`, `security/SecurityConfig.java` | **Nguyễn Tuấn Lâm** | Chỉ Lâm sửa trực tiếp; thay đổi phân quyền endpoint hoặc truy vấn tài khoản từ thành viên khác phải gửi PR riêng qua Lâm. |
| `persistence/SqlStore.java`, `db/migration/*`, `docker-compose.yml` | **Vũ Việt Dũng** | Giữ mức truy cập `protected` của `SqlStore` và giữ nguyên các migration Flyway đã áp dụng. Dũng cấp số tiếp theo khi cần migration mới. |
| `static/js/{app,api,ui,research,oversight}.js`, `static/js/components/topicDisplay.js`, `static/js/views/{HomeView,ResearchWorkspaceView}.js` | **Nguyễn Mạnh Cường** | Điều hướng, helper và layout dùng chung đi qua Cường. Thành viên chỉnh phần nghiệp vụ giao diện trong Form của UC mình ở Mục 4. |
| `static/js/components/{ReportTable,AppointmentTable}.js`, `static/js/views/NotificationView.js` | **Hoàng Xuân Lực** | Đồng bộ phần hiển thị báo cáo và lịch hẹn giữa sinh viên và giảng viên, cùng giao diện thông báo dùng chung. |
| `static/js/components/EvaluationScoreForm.js` | **Tạ Duy Anh** | Đồng bộ biểu mẫu nhập điểm và dữ liệu phiên bản phiếu giữa nghiệm thu và phúc khảo. |
| `nckh-demo/README.md`, `nckh-demo/AGENTS.md`, `baseline-logs/17-*.md` | **Nguyễn Mạnh Cường** | Cập nhật nhật ký `baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md` ở cùng PR khi đổi code; kiểm chứng `mvn test` xanh 100% trước khi merge. |

### 5.1. Hiện thực hóa và làm gọn mã theo từng UC

1. **Chạy lại luồng trước khi sửa.** Từ dòng UC ở Mục 4, lần theo Form/View → API Controller → Manager/Coordinator → Persistence hoặc giao diện hệ thống con. Đối chiếu với cặp hình tích hợp cuối của UC theo Word 2.2 và chạy demo theo Mục 7 bằng đúng vai trò. Ghi lại dữ liệu vào, kết quả, trạng thái lưu và một nhánh lỗi hoặc từ chối phù hợp với UC.
2. **Sửa đúng phần sở hữu.** Ưu tiên tái sử dụng xử lý đã có, đặt tên theo nghiệp vụ, bỏ đoạn lặp và tách phần xử lý dài khi điều đó giúp đọc luồng. Giữ hành vi đã có khi refactor, gồm hợp đồng API/DTO, quyền theo vai trò và quyền trên đối tượng, thứ tự khóa/giao dịch, chuyển trạng thái và tác dụng phụ như thông báo hoặc audit, tùy UC. Nếu sửa lỗi làm đổi hành vi hoặc cần sửa tệp dùng chung, ghi rõ chênh lệch với thiết kế và phối hợp người giữ tệp ở bảng trên.
3. **Đối chiếu lại sơ đồ sau khi sửa.** Nếu tên hàm trên hình và trong code khác nhau nhưng cùng hành vi, ghi cặp tên theo Mục 3.3. Nếu luồng nghiệp vụ thực sự đổi theo thiết kế đã thống nhất, cập nhật các cặp Sequence/VOPC, đoạn diễn giải và bảng hợp nhất bị ảnh hưởng. Ghi riêng thay đổi Demo/UX theo Mục 4.6.
4. **Chạy kiểm thử và ghi nhật ký.** Chạy `mvn -B test`, kiểm tra cú pháp JS khi sửa giao diện và chạy `python scripts/check-demo.py --project nckh-qa` theo Mục 7.2. Đối với UC 2.4, chẳng hạn, kiểm tra cả đăng ký hợp lệ và gửi lại cùng `Idempotency-Key` để chắc chắn chỉ tạo một lượt đăng ký. Cập nhật [Baseline Log 17](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md) trong cùng PR, ghi ngày UTC+7, nội dung thay đổi, tệp chính, ảnh hưởng vận hành và kết quả kiểm chứng.

#### Đối chiếu hợp đồng API trên `main` trước khi bàn giao

1. **Chốt commit đối chiếu.** Mở [`nckh-demo` trên nhánh `main`](https://github.com/cuongpluss11/BTL_ooad_group1/tree/main/nckh-demo). Nếu đang làm ở nhánh riêng, chạy `git fetch origin main` rồi `git rev-parse --short origin/main` để lấy mã commit dùng đối chiếu.
2. **Rà route và dạng yêu cầu.** Từ lời gọi trong Form/View và hàm gửi API, ghép tiền tố `/api/v1` với đường dẫn khai báo ở Controller. So khớp phương thức HTTP, biến đường dẫn, query, header và kiểu body JSON/multipart với Word và Sequence. Với endpoint dùng chung biến `action`, kiểm tra đúng giá trị cho từng nhánh.
3. **Rà DTO hai chiều.** Đọc DTO đầu vào và dữ liệu Controller thực sự trả về. Kiểm tra tên trường JSON, các trường tương thích như `id`, và trường hợp phản hồi có thân rỗng. Với multipart, kiểm tra tên phần `data` và `file` ở đúng endpoint.
4. **Rà mã HTTP theo nhánh.** Kiểm tra `ResponseEntity`, `@ResponseStatus`, xử lý ngoại lệ và quyền truy cập. Khi chạy demo, dùng tab Network để đối chiếu ít nhất một luồng thành công và một nhánh thay thế hoặc lỗi của UC. Tra thêm các kịch bản trong `nckh-demo/scripts/check-demo.py`. [Xử lý lỗi API](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/advice/ApiExceptionHandler.java) · [Cấu hình bảo mật](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/security/SecurityConfig.java)
5. **Ghi kết quả bàn giao.** Với mỗi UC, ghi commit `main` đã rà, mã cặp hình, phương thức và route, DTO yêu cầu/phản hồi, mã HTTP theo nhánh và kết quả kiểm tra. Nếu phát hiện lệch, ghi chỗ lệch cùng cách xử lý hoặc link PR; đồng bộ đoạn diễn giải và cặp Sequence/VOPC bị ảnh hưởng trước khi chốt hình.

Một số hợp đồng dễ nhầm khi đối chiếu

| UC | Điểm vào trong demo | Phản hồi cần kiểm tra |
| --- | --- | --- |
| 2.1 | `POST /api/v1/auth/login` nhận `LoginRequestDTO`. | HTTP 200 với `AuthResultDTO` và cookie phiên qua `Set-Cookie`. Lỗi thông tin xác thực trả 401. |
| 2.4 | `POST /api/v1/registrations/topics/{topic}` nhận `RegistrationRequestDTO` và `Idempotency-Key`. | HTTP 201 khi tạo và 200 khi gửi lại cùng khóa. `RegistrationDTO.ReceiptDTO` giữ `registrationId` và `status`. Khóa dùng lại cho đề tài khác trả 409. |
| 2.5 | `GET /api/v1/reports/topics/{topic}/context` đọc ngữ cảnh. `POST /api/v1/reports/topics/{topic}` nhận multipart với phần `data` dạng JSON và phần `file` chứa tệp. | GET trả `ReportContextDTO` cho sinh viên thuộc đề tài. POST trả `{id}` với HTTP 201 khi nộp mới và 200 khi gửi lại cùng khóa. Đọc danh sách báo cáo để lấy `ProgressReportDTO`. |
| 2.15 | `POST /api/v1/admin/shifts/{id}/close` chốt ca và ghi tác vụ đồng bộ. | Đóng ca trả 202 với `CloseShiftResponse` có `id`, `task_id` và trạng thái xếp hàng. Tạo ca trả 200 với `id`. Hủy ca và thử lại trả 200 với thân rỗng. Tra tiến trình qua `GET /api/v1/admin/faculty-sync`. |

Tra hợp đồng Web API của đủ 19 UC, rồi đối chiếu với cặp hình và bảng phân công tương ứng. [Baseline Log 19, mục 5](../baseline-logs/19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md#5-đồng-bộ-hợp-đồng-web-api-với-mã-nguồn-main-11122026-utc7) · [Baseline Log 17, mục 4.26](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md#426-11122026-utc7--đối-chiếu-15-ca-sử-dụng-còn-lại-với-bản-22)

### 5.2. Commit, push nhánh và mở PR trên GitHub

Tạo nhánh từ `main` mới nhất. Ví dụ dưới đây dùng UC 2.4. Nếu đã có nhánh đang làm, chuyển sang nhánh đó và tích hợp `origin/main` theo quy ước của nhóm trước khi mở PR.

```powershell
git switch main
git pull --ff-only origin main
git switch -c refactor/uc-2.4-registration

# Sau khi sửa và chạy kiểm thử
git status --short
git diff --check
git add -p -- nckh-demo baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md
git diff --cached
git commit -m "refactor(uc-2.4): simplify topic registration"
git push -u origin HEAD
```

`git add -p` chọn phần sửa trong các tệp Git đã theo dõi. Nếu có tệp mới hoặc có sơ đồ/tài liệu cần cập nhật cùng đợt, thêm đúng đường dẫn của các tệp đó trước khi commit. Trên GitHub, mở PR từ nhánh vừa push vào `main`, ghi mã UC, thay đổi, ảnh hưởng tới luồng và hình, kết quả test và chỗ cần rà. Mời người giữ tệp dùng chung review nếu PR có chạm tệp của họ.

---

## 6. Checklist nghiệm thu trước hạn chót 15/11

Mỗi thành viên rà các mục sau cho toàn bộ UC phụ trách trước khi bàn giao cho Cường.

- [ ] **Đúng nguồn, đủ hình (217 sơ đồ bản 2.3).** Dùng Word 2.3 và bộ XML cập nhật ngày 19/12/2026 tại các liên kết đầu tài liệu. Mỗi UC có đủ các cặp bước trước và ở bước tích hợp đầy đủ có đủ tổng quan `a` (khung `ref`), các biểu đồ con `a.1..a.m` (đối với 12 UC tách `ref`, gồm 11 UC đa chức năng và UC 2.4 Phương án 1A) cùng đúng một Unified VOPC `b`. Cường bổ sung `Hình 3.1` và `Hình 3.2` ở Phần 3.
- [ ] **Đúng khung `ref` và hợp nhất một VOPC duy nhất:** Trên 12 UC tách `ref`, mọi khung `ref` (`InteractionOccurrence`) trên biểu đồ tổng quan trỏ đúng tên biểu đồ con `Hinh_2_X_ka_i`; toàn bộ lớp, phương thức (kể cả lời gọi phản thân) và liên kết của tổng quan + mọi biểu đồ con đều có mặt đầy đủ trên duy nhất một Unified VOPC `Hình 2.X.kb`.
- [ ] **Đúng chuẩn `Vẽ class có 2 phần trống.docx`:** Mọi Class trên VOPC và `Hình 3.1` hiển thị đủ 03 ngăn (`Show empty compartments` bật, `Receptions = Hide All`, tắt `Display as Robustness Analysis icon`).
- [ ] **Sạch stereotype phân tích:** Không còn bất kỳ `<<boundary>>`, `<<control>>`, `<<entity>>`, `<<Abstract>>` hay stereotype khung công nghệ tự chế nào trên cả 217 sơ đồ.
- [ ] **Chuẩn cú pháp Sequence UML 2.5 & Reply/Self-Call:** Đường đời đối tượng có dấu `:` ở đầu (`:TenLop`), lời gọi là phương thức thiết kế `camelCase` khớp `Bảng 3.1`-`3.2`, không vẽ cả `:I*System` và lớp cài đặt Subsystem trên cùng một hình; mũi tên reply nét đứt chỉ mang dữ liệu/trạng thái/khung nhìn (không ghi tên phương thức), thao tác trước khi trả về vẽ bằng lời gọi phản thân nét liền.
- [ ] **Đúng bước phân tán và hợp đồng API.** Rà vị trí chạy tác vụ theo Mục 3.4. Route, DTO và mã HTTP của từng nhánh đã khớp Word, XML và mã trên `main`. Ghi commit và kết quả kiểm tra trong hồ sơ bàn giao theo Mục 5.1.
- [ ] **Đủ văn bản diễn giải tích hợp cơ chế:** Mỗi bước có đoạn diễn giải rõ cơ chế thiết kế đã tích hợp (Bảo mật, Lưu trữ/Khóa giao dịch, Phân tán DTO, Outbox/Scheduler/Audit) khớp với hành vi chạy thật trong `nckh-demo`.
- [ ] **Khớp ánh xạ mã nguồn `nckh-demo` & đúng hành vi:** Đối chiếu tên Form/View, Controller, Manager, `*DB`, `I*System` và DTO trên sơ đồ với các tệp ở Mục 4; kiểm tra điểm gắn Form vào màn hình nếu UC dùng chung route. Nếu tên phương thức trên sơ đồ khác nhẹ so với mã nguồn (theo quy tắc dung sai tại Mục 3.3), bắt buộc phải đảm bảo **đúng 100% hành vi trong sơ đồ**, thống nhất giữa Sequence với VOPC và có ghi chú ánh xạ ở Phần 3.
- [ ] **Đủ bản Google Docs bàn giao.** Có tiêu đề UC, bảng ánh xạ, đủ các bước thiết kế với diễn giải, hình (gồm tổng quan `ref`, các biểu đồ con và Unified VOPC) cùng chú thích theo Mục 3.5. Cường có quyền chỉnh sửa và mở được các liên kết đính kèm.
- [ ] **Kiểm chứng và bàn giao nếu có sửa code:** Unit test và E2E đều đạt trên nhánh riêng. PR nêu rõ UC, kết quả kiểm thử, ảnh hưởng tới sơ đồ và liên kết cập nhật Baseline Log 17.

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
| **Health check** | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) | Kiểm tra trạng thái `{"status":"UP"}` sau khi Flyway áp dụng các migration của nhánh đang chạy |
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
Get-ChildItem src/main/resources/static/js -Filter '*.js' -File -Recurse | ForEach-Object {
    node --check $_.FullName
    if ($LASTEXITCODE -ne 0) { throw "Lỗi cú pháp JS trong $($_.FullName)" }
}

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
