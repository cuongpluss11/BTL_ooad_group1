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
