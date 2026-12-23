# Quy chuẩn vẽ UML 2.5 trong Visual Paradigm

Áp dụng cho sơ đồ ca sử dụng, hệ thống con và lớp của Nhóm 1.

## 1. Cài đặt "Vẽ class có 2 phần trống" trong Visual Paradigm (theo `Vẽ class có 2 phần trống.docx`)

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

## 2. Quy tắc Bỏ Stereotype Phân tích và Chuẩn hóa Stereotype UML 2.5

- **Cấm dùng tuyệt đối** các stereotype của pha Phân tích: `<<boundary>>`, `<<control>>`, `<<entity>>`, `<<Abstract>>`.
- **Cấm tự chế** các stereotype khung công nghệ không thuộc chuẩn UML 2.5 như `<<RestController>>`, `<<Express Controller>>`, `<<Service>>`, `<<Repository>>`, `<<DAO>>`, `<<DTO>>`.
- **Chỉ giữ lại** các stereotype chuẩn UML 2.5 khi đúng bản chất phần tử:
  - `<<Interface>>` cho 06 giao diện hệ thống con (`IUniversityDBSystem`, `IFacultyManagementSystem`, `INotificationSystem`, `IFileSecurityAndStorageSystem`, `IBackgroundJobSchedulerSystem`, `IAuditLogSystem`).
  - `<<enumeration>>` cho 20 kiểu liệt kê trong `domain/enums/` (nếu xuất hiện trên VOPC/Phần 3).
  - `<<exception>>` cho ngoại lệ miền/bảo mật (nếu có trên VOPC).
  - `<<subsystem>>` / `<<subsystem proxy>>` chỉ dùng khi vẽ ranh giới hệ thống con ở Phần 3.

## 3. Quy tắc Biểu đồ Tuần tự (Sequence) và VOPC chuẩn UML 2.5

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
- **Trình tự trình bày mỗi bước** gồm đoạn diễn giải cơ chế, biểu đồ tuần tự `Hình 2.X.ka` (với 12 UC tách `ref` ở bước tích hợp đầy đủ: tổng quan `Hình 2.X.ka` rồi lần lượt các biểu đồ con `Hình 2.X.ka.1..m`), rồi VOPC `Hình 2.X.kb`. Đặt chú thích dưới hình. Chọn số `k` theo bản Word 2.3 và nhật ký ở Mục 4.
- **Nhất quán ngôn ngữ:** Tên lớp, phương thức, tham số dùng tiếng Anh chuẩn (`camelCase`/`PascalCase`); ghi chú giải thích, nhãn nhánh `[guard]` và văn bản trình bày dùng tiếng Việt thống nhất, không pha trộn tùy tiện.

## 4. Nhập XML, rà sơ đồ và chèn hình vào tài liệu

Bộ XML **2.3** gồm **21 tệp** (`217` sơ đồ). Mỗi `2.X.xml` chứa các cặp Sequence/VOPC của UC tương ứng; riêng 12 UC phức tạp/đa chức năng có thêm **29 biểu đồ tuần tự con** (`Hinh_2_X_ka_1..m`) đi kèm biểu đồ tổng quan dùng khung `ref` (`Hinh_2_X_ka`) và một Unified VOPC (`Hinh_2_X_kb`). Hai tệp `3.1.xml` và `3.2.xml` dành cho Phần 3. [Danh mục các cặp hình và biểu đồ con](../baseline-logs/19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md#10-tách-bước-tích-hợp-đầy-đủ-bằng-khung-ref-và-hợp-nhất-vopc-duy-nhất--bản-23-19122026-utc7)

| Tệp XML |
| --- |
| [2.3.xml](https://drive.google.com/file/d/1cNoO7Z2KiyDhYA6aSgrvZV8mw6Txzqy5/view) *(tách `ref` +2)*, [2.4.xml](https://drive.google.com/file/d/1qtaP1NIR7_PsORcHAFFDln_MSNVedW2J/view) *(tách `ref` +1, phương án 1A)*, [2.8.xml](https://drive.google.com/file/d/15jJ7oHk5uWZjzdd0HVm0OXeJp7sEVpAE/view) *(tách `ref` +2)*, [3.1.xml](https://drive.google.com/file/d/1VH3g5Q9sOS4RYklKkxylhPrHWD32QMEc/view), [3.2.xml](https://drive.google.com/file/d/15YniCq3s04VSjaHL0NPh_r_r1npbBJca/view) |
| [2.1.xml](https://drive.google.com/file/d/17b6MohxzH3Jg2bhv-GFf_qgSUxtlPCmQ/view), [2.2.xml](https://drive.google.com/file/d/1psL0f0qGOLvbaltP-_F2eyM_PaillMLN/view) *(tách `ref` +3)*, [2.7.xml](https://drive.google.com/file/d/16BrqrhU6XSCr4NAPJfVMKXwwgRWIWSrJ/view), [2.17.xml](https://drive.google.com/file/d/13xhOdG6Jcf7LIOxffVelKsy-WG6bu7U7/view) |
| [2.5.xml](https://drive.google.com/file/d/1hvNQjTOrdQQ67Xo9sgc2h0e9OK3WER5X/view), [2.9.xml](https://drive.google.com/file/d/1FF6krZmqFYtpr3rj_MTWMmh37K1pWIO0/view) *(tách `ref` +3)*, [2.16.xml](https://drive.google.com/file/d/1hxDd1ZdW2ldHA2DCkispXomCab9PYE-p/view) *(tách `ref` +2)*, [2.18.xml](https://drive.google.com/file/d/1335TJUz-CphCXmnc1iSXlOR5EPUx5a1Y/view) *(tách `ref` +3)* |
| [2.13.xml](https://drive.google.com/file/d/1L8SC6t1Yea9zXqYmHnHIAdPqZgMBfu9Y/view), [2.14.xml](https://drive.google.com/file/d/1g4dhpu2Pa7Bl6WYUSBeLfaZJnADdV_fL/view), [2.15.xml](https://drive.google.com/file/d/1iD5AzAFC_eKyTxQHmeVbF052nM8KlrZM/view) *(tách `ref` +4)*, [2.19.xml](https://drive.google.com/file/d/1RFrScmMD8wnLmnuTb4_4epRQENZoyGAf/view) *(tách `ref` +3)* |
| [2.6.xml](https://drive.google.com/file/d/1L2Vdyk6wxCRrPlm17rt8YYoGskduJ5gm/view), [2.10.xml](https://drive.google.com/file/d/1fjbfn36dbmevAeqgjKwbcfbhwNUfX8mr/view) *(tách `ref` +2)*, [2.11.xml](https://drive.google.com/file/d/1fb4HY0QbOt-V6LE461qcr7vvTSe_yaJJ/view) *(tách `ref` +2)*, [2.12.xml](https://drive.google.com/file/d/1MumMlO-clZOvP0roXc7nztADBlylMHYu/view) *(tách `ref` +2)* |

1. Mở Word 2.3 từ [Log 19](../baseline-logs/19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md), tra mã hình (gồm cả hướng dẫn tách `ref` ở bước tích hợp đầy đủ) và tải lại XML mới nhất từ bảng trên. Mã nguồn cần đối chiếu nằm ở [báo cáo từng ca sử dụng](bao-cao-ca-su-dung/README.md). Ví dụ UC 2.15 có bước tích hợp đầy đủ gồm `Hinh_2_15_6a` (Overview với 4 khung `ref`), bốn biểu đồ con `Hinh_2_15_6a_1` đến `Hinh_2_15_6a_4` và một Unified VOPC `Hinh_2_15_6b`.
2. Nếu bắt đầu từ XML, tạo project Visual Paradigm riêng hoặc lưu một bản sao `.vpp` để làm việc. Chọn **Project → Import → XML…**, chọn tệp `.xml` đã tải và lưu project sau khi nhập. Thao tác import có thể ghi đè phần tử đã sửa, vì vậy giữ bản đang làm trước khi nhập lại. [Hướng dẫn import XML của Visual Paradigm](https://s.visual-paradigm.com/support/documents/vpuserguide/124/218/6855_importingxml.html)
3. Nếu đã chỉnh UC trong `.vpp`, lưu bản sao và nhập bản XML vừa tải vào một project riêng để so sánh. Rà từng cặp Sequence/VOPC và các biểu đồ con với Word 2.3 rồi chuyển phần chỉnh sửa cần giữ sang bản bàn giao. Với khung `ref` trên biểu đồ tổng quan, nếu muốn bật điều hướng click đúp sang biểu đồ con ngay trong `.vpp`, chuột phải vào khung `ref` → **Refer to** → chọn biểu đồ `Hinh_2_X_ka_i` tương ứng.
4. Mở từng sơ đồ sau khi nhập hoặc chỉnh sửa. Đối chiếu Sequence (gồm cả tổng quan và mọi biểu đồ con ở bước cuối) với VOPC cùng bước, rà tên phương thức, lời gọi phản thân, nhãn reply, nhánh điều kiện, thứ tự lời gọi và cơ chế thiết kế theo Mục 1–3. Kiểm tra nhãn, mũi tên và các ngăn lớp ở kích thước sẽ chèn vào tài liệu.
5. Dùng **Project → Export → Diagrams as Image…** để xuất PNG ở tỷ lệ **`200%–300%`** (hoặc xuất **SVG** cho slide/tài liệu để tránh vỡ nét). Đặt tên theo mã `Hinh_2_X_ka.png`, `Hinh_2_X_ka_1.png`..`Hinh_2_X_ka_m.png` (nếu là UC tách `ref`) và `Hinh_2_X_kb.png` với `k` là số bước trong Word 2.3. Trong [tài liệu Thiết kế ca sử dụng](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit), đặt biểu đồ tổng quan `a` → lần lượt các biểu đồ con `a.1`..`a.m` → cuối cùng là Unified VOPC `b`, đặt chú thích dưới mỗi hình và đặt đoạn diễn giải trước nhóm hình như Mục 5. Bàn giao cho Cường đường dẫn `.vpp`, ảnh và danh sách lớp/phương thức hoặc ánh xạ cần đưa vào Bảng 3.1–3.3. [Hướng dẫn xuất ảnh của Visual Paradigm](https://circle.visual-paradigm.com/docs/export-and-import/export-as-images/exporting-multiple-diagrams-as-images/)

**Rà bước phân tán.** Đối chiếu riêng cặp Sequence/VOPC của bước này với kiến trúc. Kiểm tra đường gọi HTTPS từ Form/View tới Web API Controller, cách truyền query/JSON/multipart, DTO và mã phản hồi. Trên máy chủ, thể hiện lời gọi Java tới Manager hoặc giao diện hệ thống con. Kiểm tra cookie và CSRF khi áp dụng. Với UC 2.15, thể hiện tác vụ gửi sang Khoa sau commit và phân biệt với HTTP 202 trả về trình duyệt. [Kiến trúc phân tán, mục 2.2](https://docs.google.com/document/d/1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI/edit?tab=t.0#heading=h.6m7v6fl80p2)

XML hình phụ thuộc tổng thể của các hệ thống con: [1.1.xml](https://drive.google.com/file/d/1erBe_x9h7MPYo1QjOWJRNM2nBeXgNeP62Fu/view). Các XML hệ thống con khác nằm trong [Log 20](../baseline-logs/20-SUBSYSTEM-DESIGN-RUP-2.0-CHANGELOG.md).
