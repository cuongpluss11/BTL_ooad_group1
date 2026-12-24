# Baseline Log 20 — Rà soát và Chuẩn hóa Thiết kế Hệ thống con RUP v2.0

Ghi nhận ngày **11/12/2026 (UTC+7)** cho 06 hệ thống con của Assignment 03 theo **Phương án A** (khớp chặt Thiết kế Ca sử dụng RUP v2.2 và quy chuẩn Lecture 12, kèm đối chiếu mã nguồn `nckh-demo`). [Bản Word v2.0 trên Drive](https://docs.google.com/document/d/1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z/edit) · [Bộ 07 XML Visual Paradigm](https://drive.google.com/drive/folders/115Q-hwiTohQWVEFa8PCSqmT9ROk9AQAK)

## 1. Chuẩn hóa 07 tệp XML Visual Paradigm 16.1 (38 sơ đồ)

- **Biểu đồ tuần tự (25 sơ đồ: 19 thao tác giao diện + 06 luồng nền/phục hồi/bảo trì):**
  - Chuyển toàn bộ **174 lời gọi** sang đánh số phân cấp (`1`, `1.1`, `1.2`, `1.1.1`...); các nhánh loại trừ nhau trong cùng khối `alt` dùng chung số ở cấp tương ứng và phân biệt bằng điều kiện nhánh.
  - Bỏ số trên toàn bộ **117 thông điệp trả về** còn giữ (dữ liệu, trạng thái, mã HTTP/SMTP, `<<exception>>`) và lược bỏ **29 phản hồi `void`/xác nhận rỗng** kèm dọn sạch tham chiếu XML liên quan.
  - Gỡ dấu `:` đầu chuỗi trên `baseClassifier` của toàn bộ **123 lifeline**, khắc phục lỗi hiển thị hai dấu `::` trong Visual Paradigm.
- **Biểu đồ lớp nội bộ (06 sơ đồ) và phụ thuộc gói (07 sơ đồ):**
  - Đổi tầm nhìn cấp lớp của toàn bộ **25 lớp cài đặt nội bộ** từ `public` sang `package` theo Lecture 12 Slide 28 (khớp 100% mã nguồn Java `nckh-demo`).
  - Khắc phục **29 điểm lệch thao tác Sequence–Class** (bổ sung các thao tác nội bộ bị thiếu, đổi `onApplicationReady()` sang `recoverInterruptedTasks()` / `recoverInterruptedOutboxEvents()`, đổi `update(task)` sang `save(task)`, điền đủ thao tác tiêu thụ trên 03 giao diện bị rỗng tại `Hình 2.5.8`).
  - Tính lại `bounding box` cho toàn bộ **82 đường nối** trên 06 Class Diagrams (`pad = 50px`) và chuẩn hóa **37 cạnh phụ thuộc** trên 07 Package Diagrams sang stereotype UML 2.5 `<<realize>>` / `<<use>>`.

## 2. Điều chỉnh hợp đồng giao diện khớp UCD v2.2 và đóng gói Lecture 12

- **`IAuditLogSystem` (`2.6.xml`, `2.4.xml`):** Bổ sung thao tác `recordRejectedLog(event : AuditEvent) : void` (`Propagation.REQUIRES_NEW`, khớp `2.5.xml` & `2.16.xml` của UCD v2.2 và `IAuditLogSystem.java`), tách riêng `Hình 2.6.1` (`recordImmutableLog` – `REQUIRED`) và `Hình 2.6.2` (`recordRejectedLog` – `REQUIRES_NEW` kèm `SecurityAlertEvaluator` và cảnh báo Admin), thay thế toàn bộ lời gọi audit `REQUIRES_NEW` trong `FileSecurityAndStorageSystem` (`Hình 2.4.1`, `Hình 2.4.2`) sang `recordRejectedLog(...)` và bỏ `AdminDB.insertAuditLogInNewTx()`.
- **`INotificationSystem` (`2.3.xml`):** Bổ sung thao tác `closeAccount(accountId : String) : void` (kèm `Hình 2.3.5`) để việc đóng kênh SSE khi khóa tài khoản/đổi vai trò đi qua giao diện công khai thay vì gọi xuyên từ `SessionTokenStore` vào lớp nội bộ `SsePublisherRegistry`.
- **`IFileSecurityAndStorageSystem` (`2.4.xml`):** Thống nhất tên tham số thứ 2 của `uploadSecureAttachment` thành `type : AttachmentType` khớp DM 2.4.1, 05 VOPC của UCD v2.2 và `IFileSecurityAndStorageSystem.java`.

## 3. Cập nhật bản Word và kiểm chứng xuất bản

- Kết xuất lại toàn bộ **38 ảnh PNG độ phân giải 2x** trực tiếp từ 07 tệp XML Visual Paradigm sau chuẩn hóa và nhúng đồng bộ vào `Thiết kế hệ thống con (Bản mẫu hoàn chỉnh 6 Subsystems - 36 sơ đồ).docx` (39 tệp ảnh gồm 1 logo bìa + 38 sơ đồ, thay hoàn toàn 36 ảnh PlantUML cũ).
- Sửa vỡ cột ở Bảng 1.4 (Định nghĩa thuật ngữ) và Bảng 3.2 (Kiểm chuẩn Lecture 12), loại bỏ 100% cú pháp Markdown rò rỉ và tham chiếu tệp làm việc nội bộ (`baseline-logs`, `10–10d`, `11a`, `11b`, `PlantUML`).
- Bổ sung mục `1.2. Đối tượng và cách đọc`, cập nhật dẫn chiếu **08 cơ chế thiết kế** (gồm Mục 2.4.8 Phân tán) và **UCD RUP v2.2 (188 sơ đồ, 21 XML)**, bổ sung đoạn chú giải dẫn mã hình cho cả 38 sơ đồ và bảng **Mục 3.3 Đối chiếu thiết kế mức logic và cài đặt demo (`nckh-demo`)**.
- Kiểm chứng tự động đạt **0 lỗi** trên cả 07 XML và 0 token cấm trên `.docx`.

### Mã băm SHA-256 đã cập nhật in-place trên Google Drive

| Tệp | Drive ID | SHA-256 |
| :--- | :--- | :--- |
| `Thiết kế hệ thống con (...).docx` (v2.0) | `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z` | `fcfb5e8e33956bc160505598a5d665493be0beb31eb4353a4381d5871d845352` |
| `1.1.xml` | `1erBe_x9h7MPYo1QjOWJRNM2qgFhlS8Mq` | `420cd815a0dc1a14977e3a3f23a89e51383301b739c7993b98a569376c72a725` |
| `2.1.xml` | `1Ily2W1XHZ7Tb7IjEzgl2nBeXgNeP62Fu` | `38023cc6eb6e59bfbfde5e753a28bfced510243ba3abeb943f48266a38908fba` |
| `2.2.xml` | `1GmkA4fs7TSMpk5VPrpm_aX_5hKZ2cu2W` | `71ea5a46779826f99658abe3e0d67804eaf6090ecea2ce0c53926ec960c80395` |
| `2.3.xml` | `1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2` | `a3c9ff705e3bd0917de81173d2a14d26d3c27c0650d164e23dd0c049e7966065` |
| `2.4.xml` | `14m46VauM-zWDB6SB_-CyOccj9VdRYh4f` | `65c98b9d707cb373a3b4e69c675b2ce08a08b6ad6c311047c87d6214f82dfc67` |
| `2.5.xml` | `1yX7bM87LyiRKeeEdkY-GDveeTZc5el4T` | `549ad133fdb82a0af94e4106af2cbbb1649196ddaf376ff19ce0ee62ef554f04` |
| `2.6.xml` | `1RLDHSPGh33NAINn9LPilwgbdi4A3hGZJ` | `64846344618c355a436babb0dd2f3e9448e0b01ae6672855b9855a7a431f89f7` |

## 4. Đồng bộ thiết kế và mã v2.1 ngày 11/12/2026 (UTC+7)

- Rà chữ ký và thông điệp tại ranh giới của sáu hệ thống con. Cập nhật kiểu AcademicProfile, taskId, notificationId, fileId, Download, thời điểm và phiên bản lập lịch, cùng kiểu kết quả tra cứu nhật ký. Bỏ bốn phản hồi xác nhận thừa hoặc phản hồi void trong các biểu đồ tuần tự. Rà các lời gọi REST giữa demo và Nhà trường/Khoa, gồm đường dẫn, khóa chống gửi trùng và các nhánh lỗi.
- Thay sáu tệp XML 2.1–2.6 tại liên kết Drive hiện có và nhập lại bằng Visual Paradigm 18.1. Word v2.1 dùng 37 hình kết xuất từ sáu XML đó và giữ hình phụ thuộc tổng thể 1.1. Đã đối chiếu 38 hình, 25 biểu đồ tuần tự, 174 lời gọi phân cấp, 113 phản hồi giữ lại và bố cục 58 trang.
- Cập nhật chú giải, ma trận truy vết 19 thao tác và 6 luồng nền, và bảng ánh xạ phần tử thiết kế logic sang lớp Java thực thi. Các lớp lưu trữ hoặc luồng nền được trừu tượng hóa trong mô hình có phần ánh xạ ở Mục 3.3.
- Lâm phụ trách tệp, Lực phụ trách thông báo, Dũng phụ trách đồng bộ Khoa và Duy Anh phụ trách nhật ký. Cường phụ trách tích hợp Nhà trường, lập lịch, hình phụ thuộc chung và gộp Word. [Phân công và quy cách bàn giao](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-HE-THONG-CON.md) · [Thay đổi mã và kiểm thử](17-DEMO-IMPLEMENTATION-CHANGELOG.md#427-11122026-utc7--đồng-bộ-mã-với-thiết-kế-hệ-thống-con-21)

### Mã băm của phiên bản đã xác minh trên Drive

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| Word v2.1 | `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z` | `30ab9547d312e5c5e8f373243a88def32491c81dac46083c474669ff25eea170` |
| `1.1.xml` | `1erBe_x9h7MPYo1QjOWJRNM2qgFhlS8Mq` | `420cd815a0dc1a14977e3a3f23a89e51383301b739c7993b98a569376c72a725` |
| `2.1.xml` | `1Ily2W1XHZ7Tb7IjEzgl2nBeXgNeP62Fu` | `86d232a389a808db50fb1534ae5eef008b1ff31bd04759f6cfb82436af9363c0` |
| `2.2.xml` | `1GmkA4fs7TSMpk5VPrpm_aX_5hKZ2cu2W` | `6eafcd682fe9e820895f99bd5229fe74fe33d5f0de3cae3d75612502b1aa97dc` |
| `2.3.xml` | `1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2` | `182ee4511413cac30b6cb9f08fea29412d2dd7d85d74abcec24d9c1d4cdd7fe0` |
| `2.4.xml` | `14m46VauM-zWDB6SB_-CyOccj9VdRYh4f` | `472cf1b90cc6eec2f5051dd805197d628a41bb2f8416946b63b1fe7c18fccb10` |
| `2.5.xml` | `1yX7bM87LyiRKeeEdkY-GDveeTZc5el4T` | `5ba99add02daf3a673e1d199347309c2a00a28016060d6a1465bcda80b2527df` |
| `2.6.xml` | `1RLDHSPGh33NAINn9LPilwgbdi4A3hGZJ` | `bd1f644037432d1db13076ad88c0780a1b596d9763d06c49fd08e9524af4524a` |

## 5. Kiểm chứng và chuẩn hóa Phương án A v2.2 ngày 15/12/2026 (UTC+7)

- Kiểm chứng bản mẫu v2.1 theo lý thuyết RUP Lecture 12 (`slide_12_SubsystemDesign`, `Eg_12_SSDesignSolutionRpt`), bộ Thiết kế Kiến trúc (`DE`, `DM`, `RT`, `DA` và 50 XML), bộ Thiết kế Chi tiết (UCD RUP v2.2 21 XML, `cd.xml`/`sm.xml`, `erd.xml`) và mã nguồn `nckh-demo` tại commit `dc00116`.
- Chốt và áp dụng đồng bộ **Phương án A** trên bản Word và 07 tệp XML Visual Paradigm (`1.1.xml`, `2.1.xml`–`2.6.xml`): thống nhất chữ ký mức logic (Entity Domain) cho 19 thao tác trên 06 giao diện `I*System` khớp Thiết kế Kiến trúc và UCD v2.2 (giữ nguyên hai bổ sung đã chốt là `IAuditLogSystem.recordRejectedLog` và `INotificationSystem.closeAccount`).
- Chuẩn hóa đóng gói và cấu trúc XML theo Lecture 12 Slide 28: chuyển cả 06 lớp `<<subsystem proxy>>` và 25 lớp nội bộ sang tầm nhìn gói (`package` `~`), loại bỏ thẻ `<visibility>` trùng lặp trên 106 thao tác để chỉ giữ `+` cho thao tác hiện thực giao diện trên proxy, bổ sung thao tác của lớp cộng tác (`DBManager`, `InteractionDB`, `ResearchTopicDB`, `SessionTokenStore`, `SecurityContext`), đồng bộ số tham số và kiểu trả về giữa Sequence và Class Diagram (gồm `recordRejectedLog` ở nhánh lỗi `Hình 2.2.3`, mũi tên trả về `true`/`false` ở `Hình 2.3.3` và `savedLog : AuditLog` ở `Hình 2.6.1`), cập nhật đầy đủ thuộc tính `AttachmentMetadata` (13 trường), `OutboxEvent` (9 trường) và `ScheduledJob.scheduleVersion : long` khớp `cd.xml`.
- Xử lý lỗi kết xuất hình ảnh: hợp nhất các lớp trùng tên trong `SequenceParticipants` (loại bỏ hậu tố số rác như `NotificationSystem3`, `ScheduledJobRepository7`, `IAuditLogSystem2`), chuẩn hóa mã hóa thực thể HTML cho 66 `TextBox` khắc phục vỡ dấu tiếng Việt `?`, sửa màu đường sống `Hình 2.4.1`, hiển thị nhãn sở hữu gói `(from <Package>)` trên 06 Class Diagram và nắn lại kích thước hộp lớp cùng đường nối trực giao trên 38 ảnh PNG độ phân giải 2x.
- Cập nhật trực tiếp bản mẫu Word (trang bìa v2.2, Lịch sử sửa đổi, 42 đoạn văn bản Mục 1–3, Bảng 3.1, Bảng 3.2, Bảng 3.3 đối chiếu trung thực mã nguồn `nckh-demo` commit `dc00116`, nhúng 38 ảnh 2x đúng tỷ lệ) và tải đè tại liên kết gốc trên Drive. Kiểm tra tự động đạt 0 lỗi trùng visibility, 0 lớp nội bộ công khai, 0 trùng lặp `SequenceParticipants`, 19/19 chữ ký Mục 2 và Bảng 3.1 khớp Phương án A, và 8/8 mã SHA-256 khớp sau khi tải ngược từ Drive.

### Mã băm SHA-256 bản v2.2 đã xác minh trên Drive

| Tệp | Drive ID | SHA-256 |
| :--- | :--- | :--- |
| Bản mẫu Word (nội dung v2.2) | `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z` | `f83ce34db53da4649579d2a4c70868d5f8017bae2323d3fe1ba80fc2937d8fd6` |
| `1.1.xml` | `1erBe_x9h7MPYo1QjOWJRNM2qgFhlS8Mq` | `8c4ffab9df87b6dc449944305f5be230ef36d780c3fe059f49defc4b31cb813e` |
| `2.1.xml` | `1Ily2W1XHZ7Tb7IjEzgl2nBeXgNeP62Fu` | `8c5b5ed345b82c2bf0589df71c14b250f7a81853eb4853f0ac8204012f3c7301` |
| `2.2.xml` | `1GmkA4fs7TSMpk5VPrpm_aX_5hKZ2cu2W` | `ed5638462772a09946ff97c83fa39d080be3ef9098f6602a938786ce99b8a0c1` |
| `2.3.xml` | `1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2` | `bb2d209e3f44e22f0bbbedefbbf24797f8342f8d2c3ce298767d00f3a97f5ad3` |
| `2.4.xml` | `14m46VauM-zWDB6SB_-CyOccj9VdRYh4f` | `80e276142068a5d7be7108d6c331fb47b2c5ec4c81c5a5901eb96856874cd6dd` |
| `2.5.xml` | `1yX7bM87LyiRKeeEdkY-GDveeTZc5el4T` | `dbc295b5fc250e67acdd4d1e691e042bb1e76b69acb6911805663262c1fbd8e2` |
| `2.6.xml` | `1RLDHSPGh33NAINn9LPilwgbdi4A3hGZJ` | `ea2cc40761c09f5670e01ba7665a2a6f7ba2866fffee5b712f69cec50ecacd7d` |

## 6. Đối chiếu 38 sơ đồ với Java và xuất lại hình ngày 15/12/2026 (UTC+7)

**Kết luận.** Bản mẫu đáp ứng yêu cầu [mỗi thao tác có một sơ đồ tuần tự](https://docs.google.com/document/d/1kdHeuonYny029thFJu8fKOu0rUcKLQu6dsEsvYsL9rw/edit) trong phạm vi 19 thao tác đã chọn. Bảng 3.1 khớp 19/19 chữ ký trên giao diện và proxy trong XML. Java có đủ 19 tên phương thức, trong đó **8 phương thức khác kiểu trả về**. Khi bảo vệ, dùng Mục 2 để giải thích thiết kế logic và Bảng 3.3 để giải thích demo. Cần giới hạn nhận định “Đạt 100%” ở Bảng 3.2 theo đúng tiêu chí kiểm tra.

- [PDF tra cứu từng hình và dòng Java](https://drive.google.com/file/d/1NSMmPqNl7VIte1z92ifN-eOje8TmZrQ4/view?usp=drivesdk) có mục lục liên kết, chữ ký hai bên và ghi chú cho từng hình.
- [Gói hình, XML và bảng đối chiếu CSV](https://drive.google.com/file/d/1eXlciJfenFtL_4SyTwvjROntETUa7fkp/view?usp=drivesdk) chứa 38 PNG dàn lại để chèn báo cáo, 38 ảnh xuất từ VP CE 18.1 để đối chứng và 7 XML có thể nhập lại. Hình 1.1 được trình bày thành ma trận. Sáu hình lớp tách bảng quan hệ khỏi hộp lớp để tránh đường nối che chữ. Một số ảnh gốc do VP xuất vẫn có nhãn bị rút gọn hoặc đường nối chồng chữ.
- Mốc đối chiếu là [`d010565`](https://github.com/cuongpluss11/BTL_ooad_group1/commit/d01056509394d8ac2bcff883d3d3c727b7730b9a). Thư mục `nckh-demo` không đổi so với `dc00116`. Đợt này chỉ cập nhật tài liệu. Không sửa mã, cấu hình hay phụ thuộc của demo.

### 6.1. Những điểm cần làm rõ trong Word

| Hình | Đối chiếu với mã thực thi |
| --- | --- |
| 2.1.1 | [Học vụ](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/interfaces/IUniversityDBSystem.java#L5) trả `AcademicProfile` thay cho `StudentProfile`. |
| 2.2.1–2.2.4 | [Đồng bộ Khoa](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/faculty/FacultyManagementSystem.java#L23) nhận mã ca, phiên bản và danh sách dữ liệu đã duyệt. [Thử lại](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/AdminDB.java#L149) đặt `next_retry_at=NULL`. [Worker](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/faculty/FacultySyncWorker.java#L26) thu hồi tác vụ hết hạn ở đầu mỗi lượt. |
| 2.3.1–2.3.3, 2.3.7 | [Gửi đơn và gửi hàng loạt](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/interfaces/INotificationSystem.java#L9) trả `String` thay cho `void`. Thu hồi trả `void` thay cho `boolean`. [Outbox](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/notification/NotificationWorker.java#L42) phục hồi theo kênh ở mỗi lượt phát. |
| 2.4.1–2.4.3 | [Tải lên và tải xuống](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/FileSecurityAndStorageSystem.java#L42) trả `String` và `Download` thay cho `AttachmentMetadata` và `FileData`. [Đối soát](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/filesecurity/AttachmentReconciliationService.java#L35) dọn tệp mồ côi trước khi kiểm tra checksum. |
| 2.5.6–2.5.7 | Sửa câu “bù 100%” trong phần tổng quan. [Khi khởi động](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/scheduler/JobPollingScheduler.java#L16), handler gọi [AdminDB](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/persistence/AdminDB.java#L310) để đưa các dòng `IN_PROGRESS` của ba bảng job, Outbox và Khoa về `PENDING`. Mỗi lượt lấy tối đa 30 job đến hạn. Lượt sau xử lý tiếp. Khi ca đã đổi phiên bản, [handler](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/scheduler/ScheduledJobHandler.java#L66) có thể bỏ qua nghiệp vụ nhưng vẫn ghi `COMPLETED`. |
| 2.6.1–2.6.3 | [Ghi và tra cứu nhật ký](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/subsystem/audit/AuditLogSystem.java#L50) trả `void` và `List<Map<String, Object>>` thay cho `AuditLog` và `List<AuditLog>`. Chỉ `ACCESS_DENIED` phát sự kiện trong `recordRejectedLog`. Quyền ADMIN được kiểm tra tại [controller](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/UserAccountApiController.java#L22). |

**Cách đếm lớp.** Trong 76 ô lớp, đếm theo thuộc tính `visibility=package` của model được mỗi ô tham chiếu cho kết quả lần lượt 3, 7, 7, 6, 5 và 4, tổng cộng **32** gồm 6 proxy. Word nêu 6 proxy và 25 lớp nội bộ. Cần nêu rõ lớp được loại trừ nếu giữ số 31. Không thể kiểm chứng theo tên lớp Java một cách máy móc vì các vai trò như `OutboxRepository` và `ScheduledJobRepository` được gộp vào lớp lưu trữ.

### 6.2. Sửa hình trên bản sao và kiểm chứng

- **Hình 2.3.3** có phản hồi `true` trùng tọa độ với `existing`. Bản sao giãn đường đời và đặt `true` sau bước 1.4 ở nhánh hợp lệ.
- **Hình 2.6.1** có hai phản hồi `savedLog` dùng chung ID `CRTN000000000140` và tọa độ của `cleanAuditLog`. Bản sao tách ID, cập nhật tham chiếu và đặt hai phản hồi sau `insertAuditLog`, từ AdminDB về proxy rồi về bên gọi. Đã nhập lại cả hai XML và kiểm tra ảnh xuất bằng VP CE 18.1. Tên và hai đầu gửi nhận của thông điệp giữ nguyên.
- **Phạm vi kiểm tra** gồm 25 hình tuần tự (19 thao tác và 6 luồng nền), 6 hình lớp và 7 hình phụ thuộc. PDF có đủ nội dung 174 lời gọi, 116 phản hồi và 66 nhãn điều kiện dạng TextBox. Đã so khớp thuộc tính và thao tác lớp trong PDF với XML, kiểm tra toàn vẹn ZIP và đối chiếu SHA-256 của hai sản phẩm trên Drive.
- **Kiểm thử Java** bằng `mvn -o -B test` trong `nckh-demo` đạt 17/17, không lỗi và không bỏ qua. Chưa chạy kiểm thử đầu cuối cho toàn bộ 25 luồng.

### 6.3. Dấu vết phiên bản

[Word trên Drive](https://docs.google.com/document/d/1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z/edit) vẫn mang tên v2.1, bìa ghi v2.2. Hai bản Drive lúc 12:38 và 17:22 ngày 15/12 có cùng văn bản trích xuất, khác dung lượng. SHA-256 ở Mục 5 là mốc lịch sử. Cả [7 XML nguồn](https://drive.google.com/drive/folders/115Q-hwiTohQWVEFa8PCSqmT9ROk9AQAK) khớp Mục 5. Word và XML gốc được giữ nguyên.

| Tệp | SHA-256 |
| --- | --- |
| Word lúc 17:22 (UTC+7) | `2c7e15fe4d22b75264bad7b7147054de872e21f077991ee929d22fbc599da18d` |
| 2.3.xml trong ZIP | `be226fe790740353a11a998fe318454a0fbfec6a20651b322295f05519d4b7fb` |
| 2.6.xml trong ZIP | `0b950c8f298bc76819fc69337b6a8657957a69e9ffee67ded6ef50b0ed4d2122` |
| PDF | `3b0e31a4a8b477aca6778619b6a7dd0493f2d8f2f5a6950d661da5735b256ad8` |
| ZIP | `55cf6555359db64d693d5ff432a6774c1b27c517fc666de8685fe725d98f686a` |

## 7. Chuẩn hóa 07 XML theo RUP/UML 2.5 và hoàn thiện bản Word v2.4 chính thức (18/12/2026 08:42 UTC+7)

- **Phạm vi xử lý:** Rà soát và chuẩn hóa trực tiếp 07 tệp XML nguồn tại [`diagrams-ssd-36-xml`](https://drive.google.com/drive/folders/115Q-hwiTohQWVEFa8PCSqmT9ROk9AQAK), đồng bộ `3.1.xml` của UCD (xem [Log 19](19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md)) và cập nhật bản Word chính thức lên **v2.4** (`Thiết kế hệ thống con v2.4 (6 hệ thống con - 38 sơ đồ).docx`, gỡ bỏ hoàn toàn các đoạn/bảng đối chiếu mã nguồn demo khỏi tài liệu thiết kế chính thức).
- **Tổng hợp thay đổi trên 07 tệp XML (`1.1.xml`, `2.1.xml`–`2.6.xml`):**
  1. **Sửa lỗi P0 cấu trúc & tọa độ trên Drive:** Khắc phục trùng định danh `CRTN000000000140` trên `Hình 2.6.1` (`2.6.xml`, cấp ID riêng `CRTN000000000141` và đặt 2 mũi tên reply `savedLog : AuditLog` sau `1.2: insertAuditLog` tại `y=252` và `y=290`); đưa reply `true` (`CRTN000000000119`) trên `Hình 2.3.3` (`2.3.xml`) về đúng vị trí sau `1.4: pushRevokeSignalAfterCommit` (`y=548`).
  2. **Đồng bộ 1-1 Sequence ↔ Class (`sequence-reply-and-vopc-rules.md`):**
     - `2.3.xml` (`Hinh_2_3_8`): bổ sung lớp `SecurityContext` (`Middleware::Security Framework`, `+getCurrentAccountId() : String`), chuyển phụ thuộc `NotificationSystem --> SecurityContext` và gỡ `getCurrentAccountId()` nhầm khỏi `SessionTokenStore`.
     - `2.4.xml` (`Hinh_2_4_1`, `Hinh_2_4_4`): tách self-call gộp `1.3.1: generateStorageKey() & computeSha256(file)` thành `1.3.1: generateStorageKey()` và `1.3.2: computeSha256(file)` (dịch `writeFile` thành `1.3.3`), bổ sung `-computeSha256(file : FileData) : String` trên `LocalFileStorageAdapter`, xóa `-checkMagicBytes(file)` thừa trên `FileValidationPolicy`.
     - `2.5.xml` (`Hinh_2_5_3`, `Hinh_2_5_8`): chuẩn hóa biểu thức gán Java `reminderTime = appointment.scheduledAt.minusMinutes(30)` thành self-call `1.2: computeReminderTime(appointment.scheduledAt)` và bổ sung `-computeReminderTime(scheduledAt : LocalDateTime) : LocalDateTime` trên `BackgroundJobSchedulerSystem`.
  3. **Đồng bộ thuộc tính, gói thực thể kỹ thuật & chuẩn UML 2.5:** Đổi `event.recipientAccountId` → `event.accountId` (`2.3.xml`), `metadata.checksum` → `metadata.sha256Checksum` (`2.4.xml`), đồng bộ 5 thuộc tính `AuditLog` (`actionName`, `targetEntityName`, `previousDataValue`, `newDataValue`, `clientIpAddress`) khớp `cd.xml`/`erd.xml` và đổi nhãn `'creates'` → `<<create>>` (`2.6.xml`); thống nhất đặt `FacultySyncTask` (`2.2.xml`) và `ScheduledJob` (`2.5.xml`) ở gói `Business Services::Persistence` với tầm nhìn `public` khớp `OutboxEvent` (`2.3.xml`), `DM` và `cd.xml` (tổng lớp tầm nhìn gói `~` chuẩn hóa thành **30 lớp**: 06 proxy + 24 lớp nội bộ).
  4. **Làm sạch nhãn thông điệp & kho mô hình XML:** Chuẩn hóa 16 nhãn reply có ngoặc tròn `(...)` sang dạng dữ liệu không ngoặc tròn (`syncResult {SUCCESS}`, `deliveryResult {SENT}`, `scanResult {CLEAN}`, `storedFileInfo {storageKey, checksum, size}`...); gọn hóa 05 nhãn lời gọi chèn ghi chú dài; hợp nhất **49 bản `<Model>` lớp trùng lặp** trong `SequenceParticipants`/`ROOT` và đồng bộ tên của `277` `DiagramElementRef`.
- **Cập nhật bản Word chính thức `v2.4` (`1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z`):** Nâng bìa và lịch sử sửa đổi lên v2.4, xóa hoàn toàn Mục 3.3 (Bảng 3.3), tài liệu tham khảo `[7]`, mục lục cached `3.3` và toàn bộ các câu/ô đối chiếu `nckh-demo` / Java / commit / kiểm thử Maven trong tài liệu; cập nhật số liệu chuẩn `30 lớp ~`, `175 lời gọi`, `116 phản hồi` và giữ nguyên 39 tệp ảnh nhúng.
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng tự động đạt **`0` lỗi** trên cả 07 XML (`0` trùng ID, `0` broken ref, `0` trùng `visibility`, `0` trùng lớp trong `<Models>`, `0` chồng tọa độ `y`, `0` lỗi Sequence–Class, `0` reply gọi phương thức/ngoặc tròn), khớp **19/19** thao tác giao diện với UCD `3.1.xml`, đạt **`0` token đối chiếu demo** trên toàn bộ gói `.docx` và khớp **8/8 SHA-256** sau tải ngược từ Drive. Sau khi nhập lại XML đã sửa vào Visual Paradigm, nhóm xuất lại thủ công các hình đã thay đổi nội dung để thay thế ảnh nhúng cuối cùng trong bản Word.

### Bảng mã băm SHA-256 bản v2.4 đã xác minh trên Drive (18/12/2026 08:42 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Thiết kế hệ thống con v2.4 (6 hệ thống con - 38 sơ đồ).docx` | `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z` | `24de9d13e9b57411cbf7373e667c8c5a3ef4df3ffa8359f038660616f3eb0863` |
| `1.1.xml` | `1erBe_x9h7MPYo1QjOWJRNM2qgFhlS8Mq` | `b2bc8ba2994cd7e2dc9e1c0c6da70012b1d5a01c2c0228b1428b7dec7109a1d7` |
| `2.1.xml` | `1Ily2W1XHZ7Tb7IjEzgl2nBeXgNeP62Fu` | `0dfc025602e44d41c273ba3119d5191fd322b77065eb3d862c93b488baa399bc` |
| `2.2.xml` | `1GmkA4fs7TSMpk5VPrpm_aX_5hKZ2cu2W` | `457d244c03a9b66b4d0a77dfae445332ffe60a3259107b7e0e22ec331f59b39e` |
| `2.3.xml` | `1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2` | `7d9c1b542e6a77140aeff904e37eecf61daf31da09362c7a49aefcb761965c71` |
| `2.4.xml` | `14m46VauM-zWDB6SB_-CyOccj9VdRYh4f` | `f23268329d27a27fba01c92da7816651e3366c23e34c2180a7d984a81b69b955` |
| `2.5.xml` | `1yX7bM87LyiRKeeEdkY-GDveeTZc5el4T` | `2eec6618b25315c810d0af14dbb17f19d82dcc663e7c0a6d23607ae7672e590a` |
| `2.6.xml` | `1RLDHSPGh33NAINn9LPilwgbdi4A3hGZJ` | `127a0c2a3ad6f0d7e691692c9bb786abe072f816218caaa4db584f82fa41eef8` |

## 8. Đồng bộ SSD v2.5 và `2.3.xml` với `INotificationSystem::sendDirectEmail` (21/12/2026 15:43 UTC+7)

- **Phạm vi xử lý:** Hiệu chỉnh trực tiếp `2.3.xml` (`1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2`) và bản mẫu Word chính thức `Thiết kế hệ thống con v2.5 (6 hệ thống con - 39 sơ đồ).docx` (`1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z`, nâng từ v2.4) để tương thích hoàn chỉnh với thao tác `INotificationSystem::sendDirectEmail` vừa bổ sung trong đợt hoàn thiện 28 UC (`cda77e7`, phục vụ phản hồi báo cáo lỗi ẩn danh `UC 3.27`). Giữ nguyên 06 tệp XML còn lại (`1.1.xml`, `2.1.xml`, `2.2.xml`, `2.4.xml`, `2.5.xml`, `2.6.xml`) vì đã khớp 100%.
- **Thay đổi chi tiết trên `2.3.xml` (9 → 10 sơ đồ):**
  1. **Hợp đồng giao diện & lớp nội bộ (`Hinh_2_3_9`, đổi tên từ `Hinh_2_3_8`):** Bổ sung `+sendDirectEmail(toEmail : String, subject : String, content : String) : void` trên `INotificationSystem` và `NotificationSystem`; bổ sung thao tác quá tải `~sendEmail(toEmail : String, subject : String, content : String) : void` trên `EmailNotificationChannel`; bổ sung quan hệ liên kết có hướng `NotificationSystem --> EmailNotificationChannel` (`ASSCV25000000001` / `CCONV25000000002`); sửa tham chiếu `CDEP00000000009B` còn sót về đúng `SecurityContext` (`CCLSV240000000101`) và định tuyến lại toàn bộ 19 đường nối trực giao 90° kèm lề `pad >= 50px`.
  2. **Biểu đồ tuần tự mới `Hinh_2_3_6` (`INotificationSystem::sendDirectEmail`):** Bổ sung sơ đồ tuần tự gồm 04 đường đời (`NotificationClient (SystemErrorReportManager)`, `NotificationSystem`, `EmailNotificationChannel`, `MailServer (SMTP/TLS)`), 03 lời gọi phân cấp (`1`, `1.1`, `1.1.1`), 03 phản hồi chuẩn hóa (`250 OK`, `4xx / timeout`, `<<exception>> MailDeliveryException`), 02 khung kết hợp (`opt` cho điều kiện `toEmail` hợp lệ / chạy `afterCommit`, `alt` cho 2 nhánh SMTP) và 03 nhãn `TextBox` mã hóa thực thể HTML chuẩn VP 16.1.
  3. **Đánh số lại nối tiếp trong `2.3.xml`:** Chuyển `Hinh_2_3_6` → `Hinh_2_3_7` (`NotificationWorker`), `Hinh_2_3_7` → `Hinh_2_3_8` (`OutboxRecoveryHandler`), `Hinh_2_3_8` → `Hinh_2_3_9` (Biểu đồ lớp `NotificationSystem`), `Hinh_2_3_9` → `Hinh_2_3_10` (Biểu đồ phụ thuộc `NotificationSystem`).
- **Thay đổi trên bản Word `v2.5` (`1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z`):** Nâng trang bìa, mục lục và bảng lịch sử sửa đổi lên v2.5 (`21/12/2026`); cập nhật Mục 1 (`20 thao tác`, `39 biểu đồ`, `NotificationSystem: 6 (+2)`), Mục 2.3 (bổ sung đặc tả và nhúng ảnh 2x `Hình 2.3.6`, cập nhật ảnh 2x `Hình 2.3.9`, đánh số lại `Hình 2.3.7`–`2.3.10`), Bảng 3.1 (26 dòng: 20 thao tác + 06 luồng nền), Bảng 3.2 (20/20 chữ ký, 26/26 biểu đồ tuần tự, `178` lời gọi phân cấp, `119` phản hồi chuẩn hóa, `69` nhãn điều kiện) và Phụ lục Danh mục 39 hình ảnh. Giữ nguyên phong cách thuần RUP (`0` token đối chiếu demo/Java).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng tự động đạt **`0` lỗi** trên `2.3.xml` (`772` định danh, `10` sơ đồ, `0` trùng ID, `0` broken ref, `0` trùng `visibility`, `0` chồng hộp, `0` cạnh phi trực giao, `0` lỗi bbox `pad < 50px`), đạt **`0` lỗi** trên gói `.docx` v2.5 (`40` tệp ảnh gồm logo + 39 hình, `156` bookmark duy nhất, `40` `docPr` duy nhất, `0` token cũ/cấm) và khớp **2/2 SHA-256** sau tải ngược từ Google Drive.

### Bảng mã băm SHA-256 bản v2.5 đã xác minh trên Drive (21/12/2026 15:43 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Thiết kế hệ thống con v2.5 (6 hệ thống con - 39 sơ đồ).docx` | `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z` | `47cb09eb67fe40cae63c3c3f204d07660986675af9f429f134b2ae6a6e3e8447` |
| `2.3.xml` | `1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2` | `ae5df0854c835028169233885175bdc6af40936bc18ca578541f4e9bf52ff1da` |

## 9. Sửa triệt để lỗi liên kết mô hình XML Visual Paradigm trên `Hình 2.3.5` và các sơ đồ kế thừa (`2.3.xml`, `2.6.xml`, SSD v2.5) (22/12/2026 00:19 UTC+7)

- **Nguyên nhân gốc rễ phát hiện:** Khi kiểm tra thực tế `Hình 2.3.5` (`INotificationSystem::closeAccount`) trong bản Word v2.5 (`word/media/image40.png`) và tệp nguồn `2.3.xml`, phát hiện Visual Paradigm đã kết xuất sai hoàn toàn thành 3 đường đời trùng nhau (`:NotificationClient`) và 2 mũi tên trùng nhau (`1: sendUserNotification(recipient, notification)`). Nguyên nhân do khi nhân bản sơ đồ từ `Hinh_2_3_1` ở đợt v2.0, phần tử `<DiagramElementProperties>` của `Hinh_2_3_5` chỉ cập nhật thuộc tính `@model` nhưng vẫn giữ nguyên `<ModelRefProperty name="metaModelElement">` trỏ về mô hình của `Hinh_2_3_1` (`LIFE00000000000V`, `ACTM000000000004`, `MSGM000000000002`), đồng thời `_rootFrame` và `parentFrame` trên toàn bộ Shape/Connector vẫn trỏ về `FRAM00000000000S`, và các thông điệp có 2 thẻ `<ModelRefProperty>` thiếu thuộc tính `name="fromActivation"`/`name="toActivation"`. Rà soát toàn bộ 07 tệp SSD XML phát hiện lỗi cấu trúc kế thừa tương tự trên `Hinh_2_3_6` (`2.3.xml`) và trên `Hinh_2_6_1`, `Hinh_2_6_2` (`2.6.xml`); 05 tệp còn lại (`1.1.xml`, `2.1.xml`, `2.2.xml`, `2.4.xml`, `2.5.xml`) sạch 100% (`0` lỗi).
- **Thay đổi chi tiết:**
  1. **`2.3.xml` (`1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2`):** Đồng bộ `metaModelElement == @model` cho toàn bộ 8 Shape/Connector của `Hinh_2_3_5`; gán đúng `_rootFrame` và `parentFrame` cho toàn bộ phần tử của `Hinh_2_3_5` (`V200000000000080`) và `Hinh_2_3_6` (`FRMV250000000001`); chuẩn hóa tên `fromActivation`/`toActivation` và ID kích hoạt trên 05 thông điệp gọi của `Hinh_2_3_5` và `Hinh_2_3_6`; cập nhật tên Frame `FRAM00000000005a` (`Hinh 2.3.7`) và `FRAM00000000006k` (`Hinh 2.3.8`); nới khoảng cách lifeline `:SsePublisherRegistry` (`x=760, width=170`) để nhãn `1.1: closeEmittersByAccountId(accountId)` không sát cạnh.
  2. **`2.6.xml` (`1RLDHSPGh33NAINn9LPilwgbdi4A3hGZJ`):** Điền đủ `metaModelElement == @model` cho toàn bộ 35 Shape/Connector của `Hinh_2_6_1` và `Hinh_2_6_2`; gán đúng `_rootFrame` và `parentFrame` (`V200000000000010` cho `Hinh_2_6_1`, `V200000000000050` cho `Hinh_2_6_2`); chuẩn hóa `fromActivation`/`toActivation` trên 13 thông điệp và sửa đúng cặp kích hoạt phản hồi trên `MRTN000000000139` (`V200000000000029` → `V200000000000025`) và `MRTN000000000140` (`V200000000000025` → `V200000000000023`); cập nhật tên Frame `FRAM00000000001o` (`Hinh 2.6.3`).
  3. **`Thiết kế hệ thống con v2.5 (6 hệ thống con - 39 sơ đồ).docx` (`1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z`):** Thay thế ảnh nhúng lỗi `word/media/image40.png` (`Hình 2.3.5`) bằng ảnh 2x (`1832 × 514`) kết xuất sạch từ `2.3.xml` đã sửa (`:NotificationClient (UserAccountManager / SessionTokenStore)` → `:NotificationSystem` `1: closeAccount(accountId)` → `:SsePublisherRegistry` `1.1: closeEmittersByAccountId(accountId)`) và cập nhật tỷ lệ `<wp:extent>`/`<a:ext>` (`5850000 × 1641321` EMU). Xác nhận trực quan các ảnh `Hình 2.3.6`, `Hình 2.6.1`, `Hình 2.6.2` trong bản `.docx` đều hiển thị đúng.
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng toàn diện cả 07 tệp SSD XML đạt **`0` lỗi** (`0` trùng ID, `0` broken ref, `0` sai `metaModelElement`, `0` trùng/sai `_rootFrame`, `0` sai `parentFrame`, `0` `ModelRefProperty` thiếu `name`, `0` lỗi tham chiếu chéo Frame); gói `.docx` đạt **`0` lỗi** (`40` tệp ảnh, `40` `a:blip`, `0` thiếu liên kết); cả 3 tệp tải ngược từ Google Drive khớp byte-for-byte (`cmp -s`) và khớp 3/3 mã băm `SHA-256`.

### Bảng mã băm SHA-256 bản sửa lỗi `Hình 2.3.5` & XML VP đã xác minh trên Drive (22/12/2026 00:19 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Thiết kế hệ thống con v2.5 (6 hệ thống con - 39 sơ đồ).docx` | `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z` | `a93a1d6ee210208a265a35abeaf2a23b33efa6ba594d7c3d931cd37a4e544062` |
| `2.3.xml` | `1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2` | `80ae5baa20ec5e786f80dcd64bc2b1ada73fdc7b1fa302ab9d5f559066a01f23` |
| `2.6.xml` | `1RLDHSPGh33NAINn9LPilwgbdi4A3hGZJ` | `9f3be08fffadce67b4e851832164ee14e26073dfcadb2c3a4146a1da440285cb` |

## 10. Chuẩn hóa thanh kích hoạt (`Activation`) trên `2.4.xml` (`Hinh_2_4_1`, `Hinh_2_4_2`, `Hinh_2_4_3`) (22/12/2026 10:00 UTC+7)

- **Nguyên nhân gốc rễ phát hiện:** Khi kiểm tra trực tiếp `Hinh_2_4_2` (`IFileSecurityAndStorageSystem::retrieveAttachment`) trên Visual Paradigm CE (`SSD_2.4`) và đối chiếu `2.4.xml` (`14m46VauM-zWDB6SB_-CyOccj9VdRYh4f`), phát hiện 03 lỗi thanh kích hoạt:
  1. Thanh kích hoạt `ACTS00000000003L` (`:AttachmentAuthorizationGuard`) bị kéo thừa từ `y=334` tới `y=568` (sau khi đợt v2.0 bỏ reply `void` ở nhánh `[được phép truy cập]` mà không rút ngắn thanh kích hoạt), khiến mũi tên `1.3: recordRejectedLog(FILE_ACCESS_DENIED)` (`y=452`) đâm xuyên ngang thanh kích hoạt và đáy thanh thò lơ lửng trong nhánh `[được phép truy cập]`.
  2. Tại khối `alt` cuối của `Hinh_2_4_2`, thanh kích hoạt `ACTS00000000003d` (`:FileStorage`, `y=766..848`) và `ACTS00000000003Z` (`:LocalFileStorageAdapter`, `y=730..884`) kết thúc ở nhánh 1, khiến hai phản hồi lỗi `FileNotFoundError` (`y=1000`) và `<<exception>> PhysicalFileMissingException` (`y=1036`) ở nhánh 2 thiếu `fromActivation`/`toActivation`.
  3. Thiếu thanh kích hoạt trên `:FileClient (Application Managers)` và `:IAuditLogSystem` (`fromActivation`/`toActivation` trống), khiến Visual Paradigm tự sinh các ô vuông kích hoạt rời rạc trên từng mũi tên phản hồi. Rà soát toàn bộ `2.4.xml` cũng ghi nhận lỗi tương tự trên `Hinh_2_4_1` (`ACTS00000000000N` của `:FileValidationPolicy` kéo thừa đến `y=456`, thiếu `Activation` trên `:FileClient`/`:IAuditLogSystem`/`:INotificationSystem` và nhánh 2–3 của `:ClamAV`/`:ClamAvScanClient`, thiếu tham chiếu `MSGMV240000000104` trong `messageEnds` của `ACTM00000000001A`) và `Hinh_2_4_3` (thiếu `Activation` đích tại bước `1.3` và `1.4`).
- **Thay đổi chi tiết trên `2.4.xml` (`14m46VauM-zWDB6SB_-CyOccj9VdRYh4f`):**
  1. **`Hinh_2_4_2`:** Rút ngắn `ACTS00000000003L` (`:AttachmentAuthorizationGuard`) về `y=334..416` (`height=82`); kéo dài `ACTS00000000003d` (`:FileStorage`) tới `y=1000` (`height=234`) và `ACTS00000000003Z` (`:LocalFileStorageAdapter`) tới `y=1036` (`height=306`) kèm gắn đủ `fromActivation`/`toActivation`, `messageEnds` và khớp tọa độ `x` của `MCON00000000003l`/`MCON00000000003n`; bổ sung thanh kích hoạt liên tục cho `:FileClient` (`ACTMV260000000201`/`ACTSV260000000202`, `y=100..1360`) và 02 thanh kích hoạt cho `:IAuditLogSystem` tại `1.3` (`y=452`) và `1.5` (`y=1144`).
  2. **`Hinh_2_4_1`:** Rút ngắn `ACTS00000000000N` (`:FileValidationPolicy`) về `y=136..340` (`height=204`); bổ sung thanh kích hoạt cho `:FileClient` (`y=100..1638`), nhánh 2–3 của `:ClamAV` và `:ClamAvScanClient`, `:IAuditLogSystem` (`y=682, 906, 1494`) và `:INotificationSystem` (`y=718, 942`); bổ sung `MSGMV240000000104` (`1.3.2: computeSha256(file)`) vào `messageEnds` của `ACTM00000000001A`.
  3. **`Hinh_2_4_3`:** Bổ sung 02 thanh kích hoạt đích (`height=36`) cho `:AttachmentDB` tại `1.3: markUnavailable` (`y=450`) và `:IAuditLogSystem` tại `1.4: recordImmutableLog` (`y=486`).
- **Ảnh hưởng và kiểm chứng:** Không thay đổi tên lớp, chữ ký phương thức, đánh số phân cấp hay mã nguồn `nckh-demo`. Kiểm chứng tự động toàn tệp `2.4.xml` đạt **`0` lỗi** (`628` định danh duy nhất, `0` trùng ID, `0` broken ref, `0` thiếu `Activation`, `0` lỗi `messageEnds`, `0` mũi tên cắt xuyên ngang thanh kích hoạt trung gian, giữ nguyên 100% thực thể HTML tiếng Việt). Đã tải đè in-place lên Drive và xác nhận tải ngược khớp byte-for-byte (`cmp -s`).

### Bảng mã băm SHA-256 đợt chuẩn hóa `2.4.xml` đã xác minh trên Drive (22/12/2026 10:00 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `2.4.xml` | `14m46VauM-zWDB6SB_-CyOccj9VdRYh4f` | `def0689d8f87247377938a98673c0b5ceb50fa3c40099d655849f83c09b83dd3` |

## 11. Rà soát toàn diện bản chính thức Google Docs (38 ảnh), sửa 05 tệp XML (`2.2`–`2.6`) và bổ sung Phụ lục A & B (22/12/2026 12:04 UTC+7)

- **Phạm vi xử lý:** Kiểm tra trực quan từng ảnh (`38/38` sơ đồ Mục 2) trên bản chính thức Google Docs `Thiết kế hệ thống con` (`1y_h0qgCpfqhzdv-8QOUu_rOCV6CFlVI1gsAaqbkN24w`), sửa dứt điểm toàn bộ lỗi gốc trong 05 tệp XML (`2.2.xml`–`2.6.xml`) trên Drive, chỉnh sửa văn bản/định dạng/bảng Lịch sử sửa đổi và bổ sung **Phụ lục A (Danh mục hình ảnh)** cùng **Phụ lục B (Bảng thuật ngữ và từ viết tắt)** trực tiếp lên Google Docs, đồng thời đồng bộ 05 điểm ghi vết/bảo mật trong mã nguồn `nckh-demo` (xem [Log 17](17-DEMO-IMPLEMENTATION-CHANGELOG.md#66-22122026-1204-utc7--đồng-bộ-ghi-vết-và-kiểm-soát-quyền-hệ-thống-con-với-ssd-bản-chính-thức)).
- **Thay đổi trên 05 tệp XML Visual Paradigm (`2.2.xml`–`2.6.xml`):**
  1. **Xóa sạch 08 nhãn phụ thuộc sai ngữ nghĩa `alerts Admin <= 1 min` sót trong `<StringProperty name="name">`:**
     - `2.2.xml` (`Hinh_2_2_5`): đổi `CDEP00000000006h` (`FacultyPayloadSerializer -> RegistrationShift`) và `CDEP00000000006j` (`FacultyPayloadSerializer -> ResearchTopic`) thành `serializes`.
     - `2.3.xml` (`Hinh_2_3_9`): đổi `CDEP0000000000A9` (`InteractionDB -> Notification`) và `CDEP0000000000AB` (`InteractionDB -> NotificationRecipient`) thành `persists`.
     - `2.4.xml` (`Hinh_2_4_4`): đổi `CDEP00000000009H` (`AttachmentReconciliationService -> IAuditLogSystem`) thành `logs mismatch`.
     - `2.5.xml` (`Hinh_2_5_8`): đổi `CDEP00000000009m` (`BackgroundJobSchedulerSystem -> IAuditLogSystem`) thành `logs recovery`.
     - `2.6.xml` (`Hinh_2_6_4`): đổi `CDEP00000000004L` (`AuditEventSanitizer -> AuditEvent`) thành `sanitizes` và `CDEP00000000004T` (`AdminDB -> AuditLogFilter`) thành `filters by`.
  2. **Sửa lỗi hiển thị & thanh kích hoạt trên sơ đồ tuần tự/phụ thuộc:**
     - `2.2.xml`: di chuyển phần tử `SequenceParticipants` về gói gốc `Models` để bỏ tiền tố `: SequenceParticipants.FacultyClient` trên `Hinh_2_2_1`/`Hinh_2_2_2`; dịch 05 nhãn guard (`TBSH00000000003f`–`3j`) trên `Hinh_2_2_3` sang `x=370` tránh bị khung `alt` và thanh kích hoạt `:FacultySyncWorker` đè chữ.
     - `2.3.xml`: kéo dài `ACTS00000000005H` (`:MailServer`, `h=270`) và `ACTS00000000005D` (`:EmailNotificationChannel`, `h=342`) kèm gắn `fromActivation`/`toActivation`/`messageEnds` cho nhánh lỗi SMTP (`MSGM00000000005Q`/`5S`) trên `Hinh_2_3_7`; dịch nhãn `[phiên đã thu hồi / hết hạn]` (`TBSH000000000066`) sang `x=1150`.
     - `2.5.xml`: tách 04 thanh kích hoạt đích riêng (`height=36`) trên `:ResearchTopicDB` của `Hinh_2_5_7` (`MSGM00000000006Y`, `6a`, `6c`, `6m`); nới chiều rộng hộp gói `BackgroundJobSchedulerSystem` (`PSHP0000000000Aa`, `w=190 → 230`) trên `Hinh_2_5_9` để không ngắt giữa từ `BackgroundJobSchedulerSy/stem`.
- **Thay đổi trực tiếp trên bản chính thức Google Docs (`1y_h0qgCpfqhzdv-8QOUu_rOCV6CFlVI1gsAaqbkN24w`):**
  - Chuẩn hóa bảng `Lịch sử sửa đổi` (xóa 07 dòng trống thừa, sửa lỗi `RU`, `Hệ thống con UniversityDBSystem`, cập nhật mốc `1.0` → `Bản chính thức` ngày `22/12/2026`).
  - Sửa thống nhất `19 thao tác` → `20 thao tác` (Mục `1.1`, `1.3`), cập nhật dẫn chiếu `Mục 3` → `Phụ lục` (Mục `1.2`), bổ sung đoạn mô tả trước `Hình 2.1.3` ở Mục `2.1.4`, bổ sung `ERROR_ATTACHMENT, CHAT_ATTACHMENT <= 10 MB` ở Mục `2.4.1`, xóa rác `(B3)` tại caption `Hình 2.2.4` và `Hình 2.3.8`, xóa số bước sót `(1.1)` ở `Hình 2.4.3`, sửa dấu cách (`1. Giới thiệu`, `academic. Khi`, `Đặng Đức Hạnh, Kiều Văn Tuyên`, `UNAVAILABLE,`).
  - Áp dụng in nghiêng (`italic`) cho **101** vị trí tên lớp và phương thức trong văn bản thường (`NORMAL_TEXT`) theo quy chuẩn `gdocs-doc-formatting.md`.
  - Bổ sung `Heading 1: Phụ lục`, `Heading 2: Phụ lục A. Danh mục hình ảnh` (Bảng `A.1` gồm `38` sơ đồ, viền đen `0.5pt`, tiêu đề `#a4c2f4`, tên lớp/phương thức in nghiêng) và `Heading 2: Phụ lục B. Bảng thuật ngữ và từ viết tắt` (Bảng `B.1` gồm `21` thuật ngữ).
  - *(Ghi chú xuất hình thủ công trên Visual Paradigm: cần import lại 05 tệp XML mới nhất và xuất thay thế các ảnh lỗi trong Google Docs gồm `Hình 2.6.2` đang nhầm ảnh `2.6.1`, `Hình 2.4.1`, `2.2.1`–`2.2.3`, `2.2.5`, `2.3.7`, `2.3.9`, `2.4.4`, `2.5.7`–`2.5.9`, `2.6.4`.)*
- **Kiểm chứng:** Cả 05 tệp XML đạt `0` lỗi (`0` trùng ID, `0` broken ref, `0` nhãn `alerts Admin\n` sót) và tải ngược từ Drive khớp byte-for-byte; Google Docs sau chỉnh sửa kiểm tra AST đạt `4` bảng (`5×3`, `8×4`, `39×4`, `22×2`), `0` chuỗi lỗi tồn đọng.

### Bảng mã băm SHA-256 đợt chuẩn hóa 05 XML đã xác minh trên Drive (22/12/2026 12:04 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `2.2.xml` | `1GmkA4fs7TSMpk5VPrpm_aX_5hKZ2cu2W` | `f1d9ac9c73ac94e5eb4b3e7e1b63ab1afe02dbe456e28b9c33575460faa4e224` |
| `2.3.xml` | `1W0khkUF4byvZiylbq2xfpOUVcEkuZfW2` | `c5b4be047214c05453781c79e23c89f2e05414bc98dc0dc4dc06703786a581b5` |
| `2.4.xml` | `14m46VauM-zWDB6SB_-CyOccj9VdRYh4f` | `b5b714ea72e550dd5a859554602d671ec497d9698683a53cb7725c493de2d6a8` |
| `2.5.xml` | `1yX7bM87LyiRKeeEdkY-GDveeTZc5el4T` | `21dc81023304821ef623ee6b6c03ecf6e61f375b41de2eab4eaeec494063e265` |
| `2.6.xml` | `1RLDHSPGh33NAINn9LPilwgbdi4A3hGZJ` | `f8cfe2c8c04007f9d8d0a34635daa7bafe7e8ed07487980170aeb9027537063a` |

## Sửa nội dung bản chính thức và gom hình cần xuất lại (24/12/2026 UTC+7)

- **Chữ trên Google Docs `Thiết kế hệ thống con`:** ba Repository nội bộ ủy quyền cho *AdminDB* hoặc *InteractionDB*, bỏ *DBManager*; mỗi người nhận và mỗi kênh có một *OutboxEvent*; ánh xạ RUNNING/DONE sang IN_PROGRESS/COMPLETED; nhánh hết lượt thử ở Hình 2.5.7; nhật ký chỉ thêm và đọc nhờ hai trigger; không cảnh báo mã độc lần hai. Xóa 35 dấu cách thừa và in nghiêng tên lớp, phương thức trong văn xuôi Mục 2.
- **Hình cần thay trong bản chính thức:** nằm trong thư mục `docs/detail-design-fixes/`, gồm `fix_hinh_ssd.xml` (26 biểu đồ hệ thống con, 2.343 định danh) và `fix_hinh_cd_db.xml` (Hình 3.7 Thiết kế lớp, Hình 3.3 và 3.4 Thiết kế cơ sở dữ liệu, 375 định danh); hai tệp cũng đặt ở thư mục tổng trên Drive, không trùng định danh, không tham chiếu hỏng. Cả hai tệp **đã nhập và xuất đủ 29 ảnh PNG bằng Visual Paradigm Community Edition**, đã soát từng ảnh. Ngày 24/12/2026 đã chèn đủ 29 ảnh (bản PNG ở `docs/detail-design-fixes/images/`) vào ba Google Docs, thay đúng ảnh cũ theo số hình, rộng 468 pt; chữ giữ nguyên, đã xuất PDF soát từng trang có hình thay.
- **Hình trong tệp thuộc tài liệu này (26):** 2.2.1, 2.2.2, 2.2.3, 2.2.5, 2.2.6, 2.3.1, 2.3.4, 2.3.5, 2.3.7, 2.3.9, 2.3.10, 2.4.1, 2.4.2, 2.4.4, 2.4.5, 2.5.1 đến 2.5.5, 2.5.7, 2.5.8, 2.5.9, 2.6.2, 2.6.4, 2.6.5. Thay *DBManager* bằng *AdminDB* với thao tác `saveFacultySyncTask`, `findFacultySyncTaskForUpdate`, `saveScheduledJob(s)`, `cancelPendingJobs`; kiểm tra phiên SSE bằng `InteractionDB.isSessionActive`. `Hình 2.5.2` dùng `UPCOMING / OPEN` theo Mục 13.
- **Chữ sửa thêm để khớp hình và mã nguồn:** 22 đoạn, gồm *InteractionDB.isSessionActive*, *InteractionDB.findRecipient*, *AdminDB.cancelPendingJobs*, *FileValidationPolicy.verifyMagicBytes*; đã đọc lại, không còn tên cũ và không sót in nghiêng.

## 12. Xuất lại và thay ảnh `Hình 2.4.1` trên Google Docs (23/12/2026 UTC+7)

- **Lý do:** Ảnh cũ của `Hình 2.4.1` lẫn nội dung của biểu đồ khác: đường sống đầu tiên là `: OutboxRepository` thay cho `: FileClient (Application Managers)`, và có thông điệp `enqueueOutboxEvent(...)`, `outboxEvent`. Hai tên này không có trong `2.4.xml`, nên lỗi nằm ở ảnh xuất ra, nhiều khả năng do nhập nhiều tệp XML vào cùng một dự án Visual Paradigm.
- **Thay đổi:**
  - Nhập riêng `2.4.xml` vào một dự án trống và xuất lại `Hinh_2_4_1`.
  - Thu hẹp bề ngang từ 2.635 px còn 2.098 px, ngắt dòng các nhãn dài và điều kiện đầu tiên của khung `alt`, bỏ viền xám quanh nhãn. Không thêm, bớt hay đổi thông điệp, đường sống hoặc số thứ tự.
  - Thay ảnh tại `Hình 2.4.1` trên bản chính thức Google Docs; chữ và chú thích giữ nguyên.
- **Tệp:** `docs/ssd-2.4/xml/2.4.xml` (chỉ đổi `Hinh_2_4_1`), `docs/ssd-2.4/png-xml/Hinh_2_4_1.png`.
- **Ảnh hưởng:** Không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. `2.4.xml` trên Drive (`14m46VauM-zWDB6SB_-CyOccj9VdRYh4f`) **chưa** thay; cần tải bản mới lên.
- **Kiểm chứng:** Tên thông điệp và hai đầu nối của cả 05 biểu đồ khớp bản XML trước; `Hinh_2_4_2`–`Hinh_2_4_5` không đổi. Đọc lại Google Docs: vẫn 40 ảnh, phần nội dung ngoài ảnh này không đổi.

| Tệp | SHA-256 (bản mới, chưa tải lên Drive) |
| --- | --- |
| `2.4.xml` | `94f5355b64e263404214b52d510d4fbfd7ba097e1d42bac507e73297c80608ea` |

## 13. Đồng bộ tên trạng thái, thuộc tính và thao tác với Thiết kế lớp (23/12/2026 UTC+7)

- **Lý do:** Một số tên trong hình không có ở Thiết kế lớp và mã nguồn.
- **Thay đổi:**
  - `Hình 2.3.7`: `recipientRec.deliveryStatus` và `updateDeliveryStatus(...)` dùng `DELIVERED` thay `SENT` (`DeliveryStatusEnum`, Hình 3.4 Thiết kế lớp).
  - `Hình 2.3.7`, `Hình 2.3.9`: `validateActiveSession` thành `validate`, thống nhất với Thiết kế ca sử dụng.
  - `Hình 2.5.2`: `SCHEDULED / OPEN` thành `UPCOMING / OPEN`. `Hình 2.5.3`: `appointment.scheduledAt` thành `appointment.startTime`. `Hình 2.5.5`: `period.reportSubmissionEnd` thành `period.reportDeadline`.
  - Google Docs: thay 05 ảnh; sửa `SENT/DONE`, `startTime/endTime`, `period.reportSubmissionEnd` ở đoạn mô tả `Hình 2.3.7`, `2.5.2`, `2.5.5`.
  - Dàn lại bố cục 05 hình, không đổi thông điệp nào khác.
- **Tệp:** `docs/ssd-2.3/`, `docs/ssd-2.5/`.
- **Ảnh hưởng:** Không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. XML trên Drive **chưa** thay.
- **Kiểm chứng:** So XML trước và sau, chỉ các tên trên thay đổi; `0` ID trùng, `0` tham chiếu treo mới. Đọc lại Google Docs: số đoạn và số ảnh không đổi.

| Tệp | SHA-256 (bản mới, chưa tải lên Drive) |
| --- | --- |
| `2.3.xml` | `e1226b57d7104b5ff16c9077d4d4d444ae0cbac5ea56c267b50ea29aa7614b12` |
| `2.5.xml` | `af3cf86a2c7d5d11a3d1092617ccbb92cc16f3b9528373fa3c0c3ef47bd1b249` |

## 14. Bổ sung tiêu đề Mục 2.2.1 (24/12/2026 UTC+7)

- Thêm tiêu đề `2.2.1. Tổng quan và tích hợp cơ chế thiết kế`: Mục 2.2 bắt đầu từ `2.2.2`, trong khi năm hệ thống con còn lại đều có mục `x.1` này.
- **Ảnh hưởng:** chỉ sửa chữ trên Google Docs; cần cập nhật mục lục. Không đổi hình, XML hay `nckh-demo`.
- **Kiểm chứng:** đọc lại Google Docs, chỉ thêm một đoạn kiểu Heading 3, số ảnh giữ nguyên.

## 15. Đồng bộ định dạng 38 chú thích hình (24/12/2026 UTC+7)

- **Thay đổi trên Google Docs:** 38 chú thích hình về cỡ 13 (trước đó 23 chú thích cỡ 11), bỏ màu chữ xám, hình và chú thích căn giữa, bỏ thụt đầu dòng. Không sửa chữ, không sửa hình.
- **Kiểm chứng:** đọc lại Google Docs, 38/38 chú thích cỡ 13. Đã xem lại 38 hình, chỉ có Hình 2.1.3 bị dòng bản quyền của Visual Paradigm đè lên chữ.

## 16. Vẽ lại 12 hình và sửa lỗi trình bày (24/12/2026 UTC+7)

- **Thay đổi trên Google Docs:** vẽ lại `Hình 2.1.3`, `2.2.6`, `2.3.1`, `2.3.9`, `2.3.10`, `2.4.1`, `2.4.2`, `2.4.5`, `2.5.3`, `2.5.7`, `2.5.9`, `2.6.5` (hiện thực hóa dùng nét đứt và tam giác rỗng tới giao diện, tách đường nối và nhãn bị đè, bỏ dòng bản quyền của Visual Paradigm). Xóa tiêu đề rỗng lọt vào mục lục; bỏ 04 dấu cách thừa trước dấu câu.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Ảnh PNG sửa hoặc vẽ bằng script, chưa có bản tương ứng trong Visual Paradigm; XML trên Drive **chưa** thay. Số trang thay đổi nên cần cập nhật mục lục.
- **Kiểm chứng:** đọc lại Google Docs còn `40` ảnh, 12/12 ảnh đúng chú thích; đã xem bản PDF.

| Tệp trong `docs/hinh-hoan-thien/images/` | SHA-256 |
| --- | --- |
| `SSD_2.1.3.png` | `6a5f6679879cb912bdc2cdd582fb74cf7accd9bc1faf4ec5e4de81ca63cc8d09` |
| `SSD_2.2.6.png` | `ee23555048c67b39b72ec837c4e04852575c77300b24d56f32b2d1b6eac2db61` |
| `SSD_2.3.1.png` | `06c6a91d133801f0819308b84eefc9704197a804e0343ffafcb93c63576ab481` |
| `SSD_2.3.10.png` | `806cadc122455ec10788615928f817ee90b7dd65fe2e96a2d28e68e221439be5` |
| `SSD_2.3.9.png` | `2c3c39dedcfb45f368a1b3ebcf948bb795ca0af47cb81b007632fe2447adeab2` |
| `SSD_2.4.1.png` | `91e76a30acba3ca198f96a05f31ad5a84525391e160eac01595e1a5780389a9b` |
| `SSD_2.4.2.png` | `4ba189932b600a543aa7b2d3506a52af83641f746f80800fb18923f646fe956e` |
| `SSD_2.4.5.png` | `45103b31d3195218e726acbf63bb8f2b9f1db5ee6cb1b836e16bc0b5377b01a7` |
| `SSD_2.5.3.png` | `ae342149db23fbb65bcb5c410ef6858011f548399b74b9b8d45c378e3d957658` |
| `SSD_2.5.7.png` | `b923ab36b2998c4609862cabfdd367c3d896f8aee2129b962213507eacb4833d` |
| `SSD_2.5.9.png` | `58203e9f1f0e82ece862a36a22c64e6e6ab473eef953f6fa8a745de0a15ce378` |
| `SSD_2.6.5.png` | `af71d304afc5e824909a19c0b4da47edc82b4bea09bc94e132da8fa61ecdde4a` |

## 24/12/2026 (UTC+7) · Kiểm chứng lần cuối và sửa bảng

- Đối chiếu với Lecture 12: đủ biểu đồ tuần tự cho từng thao tác giao diện, lớp nội bộ và phụ thuộc của 06 hệ thống con. Không đổi nội dung hay hình.
- Bỏ thụt đầu dòng trong ô ở bảng lịch sử sửa đổi, Bảng A.1 và Bảng B.1 vì bản PDF bị vỡ chữ ở cột hẹp.
- Mục 1, Phụ lục và Phụ lục B bắt đầu ở trang mới để tiêu đề không bị tách khỏi nội dung.
- Mục lục cần bấm làm mới trong Google Docs.

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Thiết kế hệ thống con ` (`.pdf` xuất kiểm chứng) | `1y_h0qgCpfqhzdv-8QOUu_rOCV6CFlVI1gsAaqbkN24w` | `87e0b257786dc434b2dc1bec32d63b1c835bda11628efdadf776c08db9cbf793` |
