# Baseline Log 21 — Thiết kế lớp RUP 1.1

Ngày 12/12/2026 (UTC+7). Phạm vi gồm 8 biểu đồ lớp và 8 biểu đồ máy trạng thái theo Lecture 13. [Thiết kế lớp](https://docs.google.com/document/d/1nMF9c9P6HuRT_wlqMry4BsGTxAyikTak/edit) · [XML Visual Paradigm](https://drive.google.com/drive/folders/1J0ptdOpc14NGtA5R3HodsW1v2DDHaaC1)

## XML Visual Paradigm

- `cd.xml` biểu diễn `ResearchTopic.remainingQuota` bằng thuộc tính UML dẫn xuất, kiểu `int`, chỉ đọc. Làm trong suốt nền gói ở Hình 3.6 và Hình 5.1 để các lớp bên trong hiện rõ khi xuất ảnh.
- `sm.xml` chuẩn hóa cạnh từ nút khởi tạo. Ở Hình 4.5, `NOT_SUBMITTED` là trạng thái logic ban đầu. Hai nhánh nộp đúng và trễ hạn cùng xuất phát từ trạng thái này, đều cần tệp quét đạt và còn trước giờ bảo vệ. Tác vụ đến hạn có thể lưu dấu chưa nộp.
- Hình 4.2 ghi hợp đồng xếp hàng đồng bộ Khoa theo `shiftId`, `nextVersion` và danh sách nhóm. Hình 4.7 ghi chữ ký đặt và hủy nhắc hẹn, cùng sự kiện thời gian kết thúc cuộc hẹn. Hình 4.8 trình bày hai vòng đời độc lập và dùng nền trong suốt để hiển thị các trạng thái bên trong.

## Tài liệu và mã triển khai

- Bản Word có trang bìa, mục lục tự động, lịch sử sửa đổi, chú giải ảnh và danh mục hình. Cập nhật viện dẫn Thiết kế ca sử dụng 2.2 (19 ca, 188 sơ đồ) và Thiết kế hệ thống con 2.1 (6 hệ thống con, 38 sơ đồ). Bảng 7.2 đối chiếu các phần tử logic với Java và nguồn thiết kế.
- Mục 4.5 của Word và Hình 4.5 áp dụng cùng quy tắc với `ReportTrackingManager.submit`. Nếu quá trình quét tệp đi qua mốc đóng nhận, giao dịch nộp báo cáo bị từ chối. [Baseline Log 17](17-DEMO-IMPLEMENTATION-CHANGELOG.md#428-12122026-utc7--kiểm-tra-mốc-đóng-nhận-báo-cáo-sau-khi-quét-tệp)

## Kiểm chứng

- Nhập lại bằng Visual Paradigm 18.1 và kết xuất 16 ảnh dùng trong Word. Kiểm tra 56 cạnh ở 8 biểu đồ lớp, 75 chuyển trạng thái ở 8 biểu đồ máy trạng thái, cùng các tham chiếu từ cạnh đến mô hình và các đầu mút. Mỗi nút khởi tạo có đúng một cạnh đi ra.
- Rà bố cục Word 29 trang, mục lục, 16 chú thích hình và 12 bảng. Maven chạy 17 kiểm thử Java, 0 lỗi.

### Phiên bản đã xác minh trên Drive

| Tệp | SHA-256 |
| --- | --- |
| `cd.xml` | `074ae9b132746ba14187886fc671741b8bd2b7d036a6ae05433c11560de7bc20` |
| `sm.xml` | `757fb04bcee4f5dc4fc8a32c5929e4a7a9a97f104e3c7d2f822469b85f63be2a` |
| Word 1.1 | `c0cf110a385db61852d81cc285a82887c630f8da2b41366e95f973503847205f` |

## Kiểm chứng độc lập ngày 17/12/2026 (UTC+7)

- Kiểm chứng toàn diện bản mẫu Word 1.1 (`c0cf110a...`), `cd.xml`, `sm.xml` và 16 ảnh nhúng theo `slide_13_ClassDesign.pdf`, `Eg_13_ClassDesignSolutionRpt.pdf`, `13. Class design.docx.pdf`, `Một số rút kinh nghiệm khóa trước`, bộ `Thiết kế chi tiết` (UCD RUP v2.2, SSD v2.3, CSDL v1.1) và mã nguồn `nckh-demo` tại commit `5b08bce`.
- Xuất báo cáo độc lập không sửa bản mẫu gốc: [Báo cáo kiểm chứng trên Drive](https://docs.google.com/document/d/1ApsgzNtq06-npBL1d7g_BqNBYeNqjJBR/edit) · [Bản sao cục bộ](../docs/Bao-cao-kiem-chung-Thiet-ke-lop-v1.1.docx).
- Phát hiện chính cần xử lý ở bản v1.2:
  - `cd.xml`: 15/19 `Dependency` mang nhãn rác `alerts Admin\n<= 1 min` (vẽ thành `..`); 114 thao tác trùng thẻ `<visibility>` (3 xung đột `package`/`public` ở `AttachmentDB`); 13 tên vai trò đặt sai ở `Association.name`; 17 liên kết thiếu `navigable`; 11 Manager và 4 lớp Security ở Hình 3.6 rỗng thao tác; thiếu 11 Enum ở Hình 3.2/3.5 và `DeliveryStatusEnum.CANCELLED` ở Hình 3.4.
  - 14/16 hình nhúng có lỗi cắt cụt nhãn (`...`), xén lề trái (Hình 4.3), chập tuyến ngang (Hình 4.2, 4.4, 4.6, 4.7, 4.8) hoặc đường cắt xuyên hộp lớp.
  - Word v1.1: mất 8 dấu `*` trong bội số ở Mục 5.1 và Bảng 5.1; lệch chữ ký `InteractionDB.existsConfirmedOverlap`; mâu thuẫn 7 vs 8 cơ chế thiết kế; viện dẫn cũ `Thiết kế hệ thống con 2.1` thay vì `2.3`.
  - Đồng bộ thiết kế và mã `nckh-demo`: lệch hợp đồng 9/11 Controller với UCD v2.2; trộn chữ ký Java và Phương án A trên Hình 4.2/4.7; chưa công bố ở Mục 7.1 việc demo dùng `SqlStore` (`JdbcTemplate`) + 24 Java `record` (chỉ `EvaluationRecord` dùng JPA), 15 Controllers/15 Managers, `NS-02` không có `LoginAttemptPersistenceHelper`, `NS-05` trả `409 Conflict`, trạng thái tác vụ nền thực tế (`IN_PROGRESS`, `COMPLETED`, `DELIVERED`, `FAILED`) và mở rộng `V3`–`V15`.
- Bổ sung quy tắc bắt buộc ghi nhận mọi thay đổi vào `baseline-logs/` và đẩy lên GitHub tại [AGENTS.md](../AGENTS.md) và [.agents/rules/log-changes-to-github.md](../.agents/rules/log-changes-to-github.md). Không thay đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.

## Cập nhật báo cáo kiểm chứng theo quy tắc đối chiếu XML ngày 17/12/2026 19:24 (UTC+7)

- Cập nhật tại chỗ [Báo cáo kiểm chứng trên Drive](https://docs.google.com/document/d/1ApsgzNtq06-npBL1d7g_BqNBYeNqjJBR/edit) và bản sao cục bộ [Bao-cao-kiem-chung-Thiet-ke-lop-v1.1.docx](../docs/Bao-cao-kiem-chung-Thiet-ke-lop-v1.1.docx) theo quy tắc mới [`verify-diagrams-against-xml.md`](../.agents/rules/verify-diagrams-against-xml.md) (Drive ID `1oWhNFb_LwUh0ckWrQHmc30pIbBZwjn7z`).
- **Tóm tắt thay đổi chính:**
  - Bổ sung dòng tham chiếu quy tắc `verify-diagrams-against-xml.md` vào Bảng 0.1 và nêu rõ phạm vi đối chiếu tại Mục 1 và Mục 3.3 (16 ảnh nhúng chỉ dùng để ánh xạ vị trí hình sang sơ đồ XML tương ứng, không ghi nhận lỗi hiển thị của ảnh mẫu tạm).
  - Loại bỏ toàn bộ nhận xét trực quan trên ảnh mẫu tạm (cắt cụt nhãn `...`, xén lề, chập tuyến, đường cắt xuyên hộp, watermark, lỗi hiển thị `14/16` hình) khỏi Mục 1, Bảng 1.1 (`G3`), Bảng 2.1 (Bước 4), Bảng 3.2 (`X-01`, `X-05`), Bảng 3.3, Bảng 5.3 (`Khớp (trừ lỗi hình)` → `Khớp`) và Bảng 6.1.
  - Rà lại toàn bộ 16 sơ đồ trực tiếp từ `cd.xml` (`cd_01`–`cd_08`) và `sm.xml` (`sm_01`–`sm_08`) ở Bảng 3.3: kết quả theo mô hình XML gồm **8/16 Không đạt** (`cd_01`–`cd_07`, `sm_08`), **5/16 Cần làm rõ** (`sm_02`, `sm_03`, `sm_04`, `sm_07`, `cd_08`) và **3/16 Đạt** (`sm_01`, `sm_05`, `sm_06`, có lưu ý chung `X-05`).
  - Đổi hạng mục dàn trang ảnh ở Bảng 6.1 thành bước `P1` xuất lại thủ công toàn bộ 16 ảnh bản cuối từ Visual Paradigm sau khi hoàn tất sửa mô hình XML.
- **Ảnh hưởng và kiểm chứng:** Không làm thay đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Xác minh cấu trúc XML trong `.docx` hợp lệ (không lỗi namespace), đối chiếu 100% số liệu với `cd.xml` / `sm.xml`, không còn nhận xét trực quan ảnh mẫu tạm, và đã cập nhật tệp trên Google Drive giữ nguyên Drive ID.

### Tệp kiểm chứng đã xác minh trên Drive

| Tệp | Drive ID | SHA-256 | Ghi chú |
| --- | --- | --- | --- |
| `Báo cáo kiểm chứng Thiết kế lớp v1.1 (Class Design).docx` | `1ApsgzNtq06-npBL1d7g_BqNBYeNqjJBR` | `f1093bcc7748cf95f8dd4e240aabc0d8409af1a2e30ebda86c1241c7a3a73568` | Bản cập nhật 17/12/2026 19:24 UTC+7 theo `verify-diagrams-against-xml.md` (bản trước: `dff58b84...`) |

## Hoàn thiện Thiết kế lớp v1.2 (Word, `cd.xml`, `sm.xml`) ngày 17/12/2026 21:03 (UTC+7)

- Cập nhật đồng bộ bản mẫu [Thiết kế lớp (Bản mẫu hoàn chỉnh - Class Design).docx](https://docs.google.com/document/d/1nMF9c9P6HuRT_wlqMry4BsGTxAyikTak/edit) lên **v1.2** cùng hai tệp nguồn Visual Paradigm (`cd.xml`, `sm.xml`) trong thư mục [diagrams-class-design-16-xml](https://drive.google.com/drive/folders/1J0ptdOpc14NGtA5R3HodsW1v2DDHaaC1) theo toàn bộ các mục khắc phục trong Báo cáo kiểm chứng v1.1.
- **Thay đổi trên `cd.xml` (8 biểu đồ lớp, 91 lớp/Enum, 96 shape, 68 connector):**
  - `X-01`: xóa sạch chuỗi rác `alerts Admin\n<= 1 min` trên cả 15 `Dependency` (`cd_01`, `cd_03`, `cd_04`, `cd_07`).
  - `X-02`: loại bỏ toàn bộ thẻ `<visibility>` trùng lặp trên 114 thao tác và chốt `public` cho 3 thao tác của `AttachmentDB`.
  - `X-03`: chuyển toàn bộ 13 tên vai trò từ `Association.name` sang `AssociationEnd.name`, thiết lập `navigable="true"` cho cả 17 liên kết miền/tái cấu trúc (`cd_01`–`cd_04`, `cd_08`) và đặt `multiplicity="1"` cho 15 liên kết tầng Application (`cd_06`).
  - `X-04` & đồng bộ UCD v2.2 / SSD v2.3 / CSDL v1.1: bổ sung đủ 11 Enum còn thiếu (`cd_02` 6 Enum, `cd_05` 5 Enum) và giá trị `DeliveryStatusEnum.CANCELLED` (`cd_04`); bổ sung `Account.hasStudentProfile()`, `hasStaffProfile()`, `GradeAppeal.hasAppealCouncil()`, `ProgressReport.versionNo`, `CouncilAssignment.appealId`; đảo chiều và sửa bội số `GradeAppeal (1) --> (0..*) CouncilAssignment` (`ASSC000000000061`); thêm liên kết `SystemErrorReport (0..*) --> AttachmentMetadata (0..1)` (`cd_05`); đồng bộ chữ ký 11 Controllers theo UCD v2.2 và điền đầy đủ thao tác cho 11 Service Managers + 4 lớp Security (`cd_06`, 0 lớp rỗng); sửa `InteractionDB.existsConfirmedOverlap(studentId, lecturerId, startTime, endTime)` và bổ sung 10 thao tác quản lý 5 thực thể kỹ thuật trên `UserDB`, `ResearchTopicDB`, `InteractionDB`, `AdminDB` (`cd_07`); gắn `{overlapping}` cho cụm `Generalization` phần Analysis (`cd_08`).
- **Thay đổi trên `sm.xml` (8 máy trạng thái, 76 chuyển tiếp, giữ quy chuẩn `Transition2@name` theo `visual-paradigm-xml-diagrams.md` Mục 7.3):**
  - `sm_02`: chuẩn hóa `OPEN -> CLOSED` theo Phương án A (`exportApprovedTopicsAndGroups(shift, approvedTopics)`) kèm nhánh đóng thủ công, và bổ sung chuyển tiếp `UPCOMING -> CLOSED` khi bỏ lỡ lượt mở ca.
  - `sm_04`: sửa chuỗi có dấu `"Đề tài đã đủ chỉ tiêu"` và mở rộng guard `[otherTopicApprovedInOpenPeriod]` khớp Flyway V14.
  - `sm_07`: đồng bộ Phương án A SSD v2.3 (`scheduleAppointmentReminder(appointment)` và `cancelAppointmentReminder(appointment)`).
  - `sm_08`: đổi `afterCommit: closeSSE()` sang `afterCommit: closeAccount(accountId)` (SSD v2.3) và đổi `executeSuccess() / HTTP 200` sang `executeSuccess() / markCompleted()`.
- **Thay đổi trên Word v1.2:**
  - Nâng trang bìa và Bảng 0.1 lên `v1.2 (17/12/2026)`; sửa toàn bộ `W-01`–`W-06` (khôi phục 8 dấu `*` bội số ở Mục 5.1 và Bảng 5.1; thống nhất `InteractionDB.existsConfirmedOverlap`; thống nhất 8 cơ chế thiết kế; cập nhật viện dẫn sang `Thiết kế hệ thống con 2.3`; sửa style `Caption1` thừa trước Bảng 2.1 và Bảng 6.2; đồng bộ tên hình Bảng P.1).
  - Bổ sung **Bảng 3.3** đặc tả tiền/hậu điều kiện 5 phương thức cốt lõi của Mục 3.3–3.5 (`EvaluationRecord`, `GradeAppeal`, `Notification`, `AuditLog`, `UserSession`); cập nhật Bảng 3.2 và `NS-03`/`NS-05` khớp hành vi HTTP `409 Conflict` và che nhận xét điểm; mở rộng **Bảng 7.2** công bố minh bạch đầy đủ kiến trúc cài đặt và mở rộng V3–V15 của `nckh-demo` tại commit `b366c5b` (`21/21` kiểm thử, đã bổ sung `LoginAttemptPersistenceHelper`, trạng thái `SKIPPED`, hợp nhất `RoleCodeEnum`).
- **Ảnh hưởng và kiểm chứng:** Không làm thay đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng tự động đạt 100%: `cd.xml` (1.339 ID định nghĩa, 0 trùng lặp, 0 tham chiếu lỗi, 20/20 Enum, 0 lớp rỗng ở `cd_06`), `sm.xml` (322 ID định nghĩa, 0 trùng lặp, 0 tham chiếu lỗi, 76 chuyển tiếp, 1 cạnh khởi tạo/InitialPseudoState), Word v1.2 (giữ nguyên 18 tệp media, 13 bảng, 0 lỗi `W-01`–`W-06`). Các ảnh sơ đồ nhúng giữ nguyên vị trí để nhóm xuất lại thủ công từ Visual Paradigm bản cuối theo `verify-diagrams-against-xml.md`.

### Phiên bản v1.2 đã xác minh trên Drive (17/12/2026 21:03 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Thiết kế lớp (Bản mẫu hoàn chỉnh - Class Design).docx` (v1.2) | `1nMF9c9P6HuRT_wlqMry4BsGTxAyikTak` | `2424773621742c5399cfd6cab9ecc92bd4befee2824f30244c3708940f5c8ef5` |
| `cd.xml` (v1.2) | `1e4RLVDoHggoP0WWnrcNZS-zm7GtPN7us` | `0b5ade19ba8c3d35ecc5601c4e6d171240128a3d5e5e8b98a58d61a49b2cf66d` |
| `sm.xml` (v1.2) | `1dgvRdwpAlK8lnCqs0SuTHzaE4atlhUAo` | `87a8ba5459c9cf6ad6257e26d33d3519616144d1c1603a242c3bdf805f717c4e` |

## Nâng cấp Thiết kế lớp v1.3 thuần RUP (Word, `cd.xml`, `sm.xml`) ngày 21/12/2026 13:18 (UTC+7)

- Rà soát toàn diện bản mẫu v1.2, `cd.xml` và `sm.xml` với bộ tài liệu IBM Lecture 13 (`slide_13_ClassDesign.pdf`, `Eg_13_ClassDesignSolutionRpt.pdf`, `13. Class design.docx.pdf`, `Một số rút kinh nghiệm khóa trước`), các tài liệu liên quan mới nhất (UCD RUP 2.2, SSD v2.4, CSDL v1.2), mã nguồn `nckh-demo` và đối chiếu tham khảo báo cáo `Class Design.pdf` (Nhóm 5). Cập nhật tại chỗ lên **v1.3** trên Google Drive.
- **Thay đổi trên `cd.xml` (8 biểu đồ lớp, 1.343 ID định nghĩa, 32 Dependency, 70 Connector):**
  - Gắn stereotype `<<Interface>>` (`STER000000000001`) cho `EntityManager` (`CCLS0000000000Eh`, nâng chiều cao shape `CSHP0000000000Ei` từ `67` lên `84px` đồng bộ với `JpaRepository`) trên `cd_07_persistence_layer`.
  - Bổ sung 02 cạnh phụ thuộc `SELECT FOR UPDATE` từ `UserDB` (`CDEPV13000000001`) và `InteractionDB` (`CDEPV13000000002`) sang `EntityManager` cho khớp với các thao tác khóa bi quan `findByIdForUpdate` và `findAppointmentByIdForUpdate` trên `cd_07`.
  - Giữ nguyên hợp đồng `cd_06_application_layer` đồng bộ UCD RUP v2.2 hiện hành.
- **Thay đổi trên `sm.xml` (8 máy trạng thái, 324 ID định nghĩa, 77 chuyển tiếp):**
  - Bổ sung cạnh tự chuyển `TRNSV13000000001` (`NOT_SUBMITTED -> NOT_SUBMITTED : onReportDeadlineReached() [serverNow >= reportDeadline] / markNotSubmitted()`) trên `sm_05_progress_report` để khớp tuyệt đối với `ProgressReport.markNotSubmitted()` trong `cd.xml` và mô tả Mục 4.5.
- **Thay đổi trên Word v1.3 (`Thiết kế lớp (Bản mẫu hoàn chỉnh - Class Design).docx`):**
  - Nâng trang bìa và Bảng 0.1 lên `v1.3 (21/12/2026)`.
  - Sửa lỗi thuộc tính ảo ở **Bảng 3.3**: loại bỏ trường `absoluteExpiresAt` không tồn tại khỏi `UserSession.isExpired(now, idleMin) : boolean`, thay bằng điều kiện đúng `status != ACTIVE || revokedAt != null || lastAccessedAt == null || now > lastAccessedAt + idleMin` khớp `cd.xml`, bảng `user_sessions` (`V1__init_nckh_schema.sql`) và `UserSession.java`.
  - Cập nhật toàn bộ viện dẫn sang **Thiết kế hệ thống con 2.4** và **Thiết kế cơ sở dữ liệu 1.2** (Mục 1.1, 1.4 `[6]`, 3.4, 3.6, 4.7, 4.8, Bảng 7.1).
  - Bổ sung 03 cải tiến cô đọng theo IBM Lecture 13: giải trình ranh giới với tài liệu UCD và tóm tắt vai trò lớp biên `*Form`/DTO biên (Mục 1.3 và Mục 3.6); làm rõ phân loại *Visibility* (`Attribute/Field` vs `Parameter/Local/Global`, Slide 48–51) và tập hợp tham số hóa (`Set<T>`, `List<T>`, `Page<T>`, Slide 69–71) cùng dòng tầng Persistence trên **Bảng 5.1**; giải trình quyết định ủy quyền qua giao diện `<<Interface>> JpaRepository<T, ID>` / `EntityManager` thay vì tạo lớp cha trừu tượng `DB` kế thừa bằng `Generalization` (Mục 3.6 và Mục 5.1, Slide 85–89).
  - **Gỡ hoàn toàn Mục 7.1 (`Bảng 7.2`)**, mục lục `7.1` và các câu đối chiếu `nckh-demo` / `commit b366c5b` / `Flyway` khỏi tài liệu để đồng nhất chuẩn thuần thiết kế RUP với Thiết kế hệ thống con v2.4 (ánh xạ trạng thái tác vụ nền mức thiết kế/CSDL được giữ trực tiếp trong Mục 4.8).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng tự động đạt `0` lỗi: `cd.xml` (`1.343` ID định nghĩa, `0` trùng ID, `0` broken ref, `0` trùng `visibility`), `sm.xml` (`324` ID định nghĩa, `0` trùng ID, `0` broken ref, `77` chuyển tiếp, `9/9` nút khởi tạo có đúng `1` cạnh ra), Word v1.3 (`12` bảng, `18` tệp media, `0` lỗi namespace `ns0:`, `0` token `demo`/`nckh-demo`/`b366c5b`/`Flyway`), khớp `3/3` SHA-256 sau tải ngược từ Google Drive. Lưu ý xuất lại thủ công các ảnh sơ đồ bản cuối từ Visual Paradigm (`cd.xml` và `sm.xml` v1.3) theo `verify-diagrams-against-xml.md`.

### Phiên bản v1.3 đã xác minh trên Drive (21/12/2026 13:18 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Thiết kế lớp (Bản mẫu hoàn chỉnh - Class Design).docx` (v1.3) | `1nMF9c9P6HuRT_wlqMry4BsGTxAyikTak` | `2f682dd8b31466f766ba39f173519c446282284e41d928dff050d3090c299b62` |
| `cd.xml` (v1.3) | `1e4RLVDoHggoP0WWnrcNZS-zm7GtPN7us` | `a093ea4a62745d3c2fa9d7c6d7ed18e9245e27746c2d9c129e9036f35ce7b91c` |
| `sm.xml` (v1.3) | `1dgvRdwpAlK8lnCqs0SuTHzaE4atlhUAo` | `6fb8aa53603dbb9d543aca7df74112f7462cfdfba0f32af303c2ce40cbbf2d58` |

## Khởi tạo Bản chính thức v1.0 của Tài liệu Thiết kế lớp trên Google Docs (21/12/2026 16:19 UTC+7)

- **Phạm vi xử lý:** Hoàn thiện phiên bản đầu tiên (`v1.0`) của bản chính thức [`Thiết kế lớp `](https://docs.google.com/document/d/12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo/edit) (Google Docs, Drive ID `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo`) giữ nguyên trang bìa chuẩn Nhóm 1, áp dụng đúng kiến trúc mở đầu của bộ tài liệu chính thức (`Bìa` → `Mục lục` → `Lịch sử sửa đổi` → `1. Giới thiệu` gồm `1.1`–`1.4`), bám sát quy trình IBM Rational Unified Process Lecture 13 và áp dụng đầy đủ bộ quy cách trình bày mới (`gdocs-doc-formatting.md` ngày 21/12/2026).
- **Nội dung và đồng bộ 1-1 với XML (`cd.xml`, `sm.xml`):**
  - Toàn bộ 16 vị trí hình (`Hình 3.1`–`3.7`, `Hình 4.1`–`4.8`, `Hình 5.1`) được đặt khung chờ rõ tên tệp `.xml` và tên sơ đồ trong Visual Paradigm để thành viên tự xuất hình chèn vào; mọi đoạn mô tả phía trên được đối chiếu trực tiếp 1-1 với `cd.xml` v1.3 và `sm.xml` v1.3 (khớp chính xác số lớp/Enum, thuộc tính, thao tác, bội số và 77 chuyển trạng thái).
  - Bổ sung 02 bảng từ điển thao tác kỹ thuật trích trực tiếp từ `cd.xml`: **Bảng 3.4** (26 lớp tầng Application & Security trên `cd_06_application_layer`) và **Bảng 3.5** (06 lớp `*DB` trên `cd_07_persistence_layer`), đồng bộ viện dẫn sang Thiết kế hệ thống con **v2.5 (`39` sơ đồ)** và Thiết kế cơ sở dữ liệu **v1.2**.
  - Toàn bộ 13 bảng dữ liệu áp dụng viền đen `#000000`, hàng tiêu đề nền **Light Cornflower Blue 2 (`#a4c2f4`)** in đậm căn giữa, hàng dữ liệu căn trái; văn bản thường dùng **Arial 13 pt**, căn đều hai bên và thụt đầu dòng `27 pt`; hệ thống `Heading 1`–`Heading 2` chuẩn Google Docs.
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm tra tự động trên gói nguồn trước khi tải lên đạt `0` lỗi (`8.732` chữ, `10` `Heading 1`, `22` `Heading 2`, `13` bảng nội dung, `16` khung chờ hình, `0` gạch ngang dài `—`, `0` token đối chiếu demo/cũ). Xuất ngược từ Google Docs (`--format docx` và `--format pdf`) và kiểm tra trực quan trang bìa cùng bảng biểu xác nhận giữ nguyên định dạng Google Docs gốc (`35` trang Letter, toàn bộ trang bìa gọn trên trang 1, bảo toàn logo bìa, `10` `H1`, `22` `H2`, màu nền tiêu đề `#a4c2f4`).

| Tệp | Drive ID | SHA-256 (tệp `.docx` nguồn nạp lên Google Docs) |
| --- | --- | --- |
| `Thiết kế lớp ` (Bản chính thức v1.0 — Google Docs, cập nhật 16:30 UTC+7) | `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo` | `adbf01102d35114fda18db1efc7047e6eadfb8748252a9ee8142f7939d5785c3` |

- **Bổ sung tinh chỉnh 21/12/2026 16:30 (UTC+7):** Rút gọn cột cuối **Bảng 2.1** thành đúng **`Gói sở hữu`** và áp dụng quy tắc **in nghiêng toàn bộ tên lớp, giao diện, kiểu liệt kê và phương thức (`115` định danh duy nhất)** trong mọi đoạn văn bản thường (`NORMAL_TEXT`) của tài liệu (`34` trang Letter sau xuất ngược PDF từ Google Docs).

## Tinh gọn Bản chính thức v1.1 của Tài liệu Thiết kế lớp trên Google Docs (22/12/2026 00:57 UTC+7)

- **Phạm vi xử lý:** Biên tập và tinh gọn toàn diện Bản chính thức [`Thiết kế lớp `](https://docs.google.com/document/d/12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo/edit) (Google Docs, Drive ID `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo`) từ `v1.0` (`34` trang, `27` bảng/khung bảng) xuống `v1.1` (`23` trang Letter cô đọng, chỉ còn `02` bảng nội dung cốt lõi là `Bảng 0.1` và `Bảng 2.1` kèm bảng thành viên trang bìa) theo đúng trình tự các bước Thiết kế lớp (Khởi tạo lớp thiết kế → Định nghĩa thuộc tính, thao tác và phương thức → Định nghĩa trạng thái → Định nghĩa phụ thuộc, liên kết và tổng quát hóa → Xử lý xung đột ca sử dụng và yêu cầu phi chức năng ở mức lớp), không lặp lại bước Thiết kế ca sử dụng.
- **Thay đổi chi tiết:**
  1. **Loại bỏ toàn bộ bảng biểu dàn trải và lặp lại sơ đồ:** Gỡ bỏ `Bảng 1.1`, `Bảng 3.1`–`3.5` (chuyển đặc tả tiền điều kiện/hậu điều kiện sang văn xuôi trực diện ngay dưới từng biểu đồ lớp; loại bỏ 02 bảng từ điển lặp chữ ký vốn đã có trên `Hình 3.6` và `Hình 3.7`), `Bảng 5.1`, `Bảng 6.1`, `Bảng 6.2`, `Bảng 7.1` (Mục 7 tự chấm kiểm chuẩn) và `Bảng P.1` (Phụ lục lặp danh mục hình); thay 16 khung bảng 1×1 chờ hình bằng 16 dòng chờ căn giữa in nghiêng gọn gàng có đủ tên tệp `.xml` và tên sơ đồ nguồn.
  2. **Loại bỏ hoàn toàn văn phong viện dẫn bài giảng và mã nội bộ:** Gỡ `100%` các câu viện dẫn `IBM`, `IBM Rational Unified Process`, `Lecture 13`, `Slide ...`, `Eg_13_ClassDesignSolutionRpt.pdf`, cùng toàn bộ mã nội bộ báo cáo (`R-01`–`R-13`, `NS-01`–`NS-08`, `Startup Recovery B3`, số phiên bản nháp `v2.2/2.3`, `2.5`, `1.2` trong văn xuôi) và dấu gạch ngang dài (`—`, `–`) theo `humanizer.md`.
  3. **Bảo toàn 100% quy chuẩn `gdocs-doc-formatting.md` và đồng bộ 1-1 với XML:** Giữ nguyên trang bìa chuẩn Nhóm 1, hệ thống `Heading 1`–`Heading 2`, `NORMAL_TEXT` Arial 13 pt căn đều thụt đầu dòng `27 pt`, in nghiêng toàn bộ `169` tên lớp/phương thức duy nhất trong văn bản thường, `Bảng 0.1` và `Bảng 2.1` (cột cuối `Gói sở hữu`) viền đen với hàng tiêu đề nền `#a4c2f4` căn giữa; bảo toàn đầy đủ 16 vị trí hình đồng bộ 1-1 với `cd.xml` và `sm.xml`.
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng tự động trước khi tải lên đạt `0` lỗi (`0` hit `IBM`/`Lecture`/`Slide`/`Rational`/`RUP`/`R-XX`/`NS-XX`/`B3`/`—`/`–`/mẫu câu AI; đúng `3` bảng trên toàn tài liệu; `169` định danh lớp/phương thức in nghiêng); xuất ngược PDF/DOCX từ Google Docs và rà soát trực quan các trang đại diện (`p-01`, `p-06`, `p-08`, `p-19`, `p-21`) xác nhận `23` trang Letter cân đối, sắc nét và đúng chuẩn trình bày.

| Tệp | Drive ID | SHA-256 (tệp `.docx` nguồn nạp lên Google Docs) |
| --- | --- | --- |
| `Thiết kế lớp ` (Bản chính thức v1.1 — Google Docs, cập nhật 22/12/2026 00:57 UTC+7) | `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo` | `ba216e600979337a6ca246164128e8e1c464ba4989880fdbe19b6f371eac2562` |

## Đồng bộ toàn diện trước khi xuất ảnh: `cd.xml`, `sm.xml` và Bản chính thức v1.2 (22/12/2026 13:37 UTC+7)

- **Phạm vi xử lý:** Rà soát toàn diện trước khi xuất 16 ảnh thủ công từ Visual Paradigm theo IBM RUP Lecture 13, tài liệu khóa trước, bộ UCD/SSD v2.5/DB v1.2 và mã nguồn `nckh-demo` (`ebb11a1`); cập nhật đồng bộ tại chỗ trên Google Drive cho [`cd.xml`](https://drive.google.com/file/d/1e4RLVDoHggoP0WWnrcNZS-zm7GtPN7us/view), [`sm.xml`](https://drive.google.com/file/d/1dgvRdwpAlK8lnCqs0SuTHzaE4atlhUAo/view) và bản chính thức Google Docs [`Thiết kế lớp `](https://docs.google.com/document/d/12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo/edit) (nâng lên `v1.2`).
- **Thay đổi trên `cd.xml` (`1.457` ID định nghĩa, `8` sơ đồ lớp, `0` chồng hộp, `0` hộp thiếu chiều cao, `0` lỗi tham chiếu):**
  - `cd_01_domain_user`: sửa chữ ký `StudentProfile.updateAcademicFields(className: String, academicYear: String, gpa: BigDecimal, cpa: BigDecimal, now: LocalDateTime): void` khớp `StudentProfile.java`; nới rộng hộp lên `390 px` và căn lại cạnh.
  - `cd_05_domain_admin_infra`: khắc phục lỗi P0 chồng hộp bằng cách dời hàng `05` Enum (`AttachmentTypeEnum`, `ScanStatusEnum`, `StorageStatusEnum`, `ActorTypeEnum`, `ErrorReportStatusEnum`) từ `y=920` xuống `y=1060` và nối lại `05` cạnh `Dependency`.
  - `cd_06_application_layer`: khắc phục lỗi P0 `height=56` cắt cụt thao tác trên toàn bộ cột Service Manager và Security; đồng thời bổ sung `03` cặp lớp nghiệp vụ chuẩn từ phạm vi 28 UC và mã nguồn `nckh-demo` (`NotificationApiController` ↔ `NotificationManager`, `SystemConfigApiController` ↔ `SystemConfigManager`, `SystemErrorReportApiController` ↔ `SystemErrorReportManager`), nâng tổng quy mô lên **`32` lớp (`14` Controller, `14` Service Manager, `4` Security) và `19` quan hệ**, nới hộp `380–420 px` và giãn khoảng cách sạch không chồng lấn.
  - `cd_07_persistence_layer`: nới rộng `06` hộp `*DB` lên `390 px` để chữ ký truy vấn dài hiển thị rõ ràng khi xuất ảnh.
  - `cd_08_analysis_to_design_refactor`: xóa ký hiệu nháp nội bộ (`Report 2 -`, `As3 -`, `, R-04`) khỏi tên `02` gói, chuẩn hóa thành `Analysis Model (Generalization {overlapping})` và `Design Model (RBAC Composition)`.
- **Thay đổi trên `sm.xml` (`324` ID định nghĩa, `8` máy trạng thái, `77` chuyển tiếp, `9/9` `InitialPseudoState` có đúng `1` cạnh ra):**
  - `sm_02_registration_shift`: sửa cú pháp đa sự kiện `OPEN -> CLOSED` từ `onShiftCloseTime() / closeShift()` sang `onShiftCloseTime(), closeShift()` đúng chuẩn UML 2.5.
  - `sm_08_async_job_outbox`: đổi guard nội bộ `[Startup Recovery B3]` thành `[onStartupRecovery]`.
- **Thay đổi trên Bản chính thức Google Docs `Thiết kế lớp ` (`v1.2`, `27` trang Letter):**
  - Xóa `02` đoạn `Heading1` trống sau `Lịch sử sửa đổi`; sửa lỗi gõ `Nguyễn Tuấn  Lâm`, cắt `10` hàng trống thừa và bổ sung dòng lịch sử `1.1`, `1.2` (`22/12/2026`).
  - Khôi phục khung chờ `Hình 3.1` (`[Vị trí chèn Hình 3.1 (xuất từ Visual Paradigm: tệp cd.xml, sơ đồ cd_01_domain_user)]`) và thống nhất ký tự đầu dòng `• ` cho Mục `3.1`.
  - Đồng bộ 1-1 `04` chữ ký và tên thuộc tính với `cd.xml` và mã nguồn: `StudentProfile.updateAcademicFields(..., now)` + `updatedAt` (bỏ `lastAcademicSyncAt`), `ProgressReport.submissionStatus`, `EvaluationRecord.updateScore(newScore, comment, now)` + `EvaluationDB.saveScoreWithVersionCheck(record, expectedVersion)`, tách riêng `GradeAppeal.resolve(newScore, comment, now)` và `GradeAppeal.reject(comment, now)`.
  - Đồng bộ `Bảng 2.1`, Mục `3`, Mục `3.6`, Mục `5.1`, Mục `6.2` sang `14` Controller / `14` Service Manager (`32` lớp, `19` quan hệ trên `Hình 3.6`), bổ sung giải trình ngắn phạm vi `19` lớp biên `*Form` và bổ sung `AttachmentDB.markUnavailable()` trong quy chuẩn giao dịch độc lập `REQUIRES_NEW` khớp SSD v2.5.
  - Bổ sung **`Phụ lục`** đồng nhất cấu trúc với tài liệu Thiết kế hệ thống con gồm **`Phụ lục A. Danh mục hình ảnh`** (`Bảng A.1`, `16` hình kèm tên tệp & sơ đồ XML) và **`Phụ lục B. Bảng thuật ngữ và từ viết tắt`** (`Bảng B.1`, `18` mục).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng tự động đạt `0` lỗi trên cả hai XML (`0` ID trùng, `0` broken ref, `0` chồng hộp, `0` hộp thiếu chiều cao, `0` thẻ rác) và khớp `2/2` SHA-256 khi tải ngược từ Google Drive; xuất ngược Google Docs sang DOCX/PDF xác nhận `27` trang Letter, bảo toàn `2/2` ảnh trang bìa, `9` `H1`, `26` `H2`, `0` Heading trống, `16/16` khung chờ hình, `0` lỗi thiếu in nghiêng lớp/phương thức và `4/4` bảng nội dung nền tiêu đề `#a4c2f4`.

### Phiên bản đã xác minh trên Drive (22/12/2026 13:37 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `cd.xml` (đồng bộ trước xuất ảnh) | `1e4RLVDoHggoP0WWnrcNZS-zm7GtPN7us` | `e619044d8bad30c7fdba01c7213365a749c608ff76498e3d0a3975de5e2ee6d7` |
| `sm.xml` (đồng bộ trước xuất ảnh) | `1dgvRdwpAlK8lnCqs0SuTHzaE4atlhUAo` | `8448aa3394eeccdfaaa3b669923a8f42a0bc265507e8d2156d6831696e2674bb` |
| `Thiết kế lớp ` (Bản chính thức v1.2 — Google Docs, `.docx` nguồn nạp lên Drive) | `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo` | `d6639fcfff4a2589cd718c16d48055bc8abe6072b204d8caa5ac83c47231b92d` |

## Chốt phạm vi đồng bộ chuẩn bộ tài liệu Thiết kế chi tiết (`11` Controller + `11` Manager) (22/12/2026 13:43 UTC+7)

- **Phạm vi xử lý:** Theo yêu cầu giữ `Thiết kế lớp` đồng bộ 1-1 với phạm vi `19` ca sử dụng lõi của bộ tài liệu Thiết kế chi tiết (UCD RUP v2.2, SSD v2.5, CSDL v1.2) và tách phần mở rộng đủ `28` UC sang tài liệu demo, cập nhật lại `cd.xml` và bản chính thức Google Docs `Thiết kế lớp ` (`v1.2`), giữ nguyên `sm.xml` (`8448aa33...`), toàn bộ bản sửa lỗi XML/văn bản và `Phụ lục A`, `Phụ lục B`.
- **Thay đổi cụ thể:**
  - `cd.xml` (`1.344` ID định nghĩa, `0` ID trùng, `0` broken ref, `0` chồng hộp, `0` hộp thiếu chiều cao): giữ `cd_06_application_layer` ở đúng **`26` lớp (`11` Controller, `11` Service Manager, `4` Security) và `16` quan hệ** khớp 1-1 với UCD RUP v2.2, bảo toàn toàn bộ bản sửa chiều cao/chiều rộng (`height >= 84 px`, `width 380–420 px`), bản sửa `cd_01` (`StudentProfile.updateAcademicFields` 5 tham số), bản sửa hết chồng hộp `cd_05` (`y=1060`), nới rộng `cd_07` và dọn nhãn nháp `cd_08`.
  - Bản chính thức Google Docs `Thiết kế lớp ` (`v1.2`, `27` trang Letter): chốt lại `Bảng 2.1`, Mục `3`, `3.6`, `5.1`, `6.2` về `11` Controller / `11` Service Manager (`26` lớp, `16` quan hệ trên `Hình 3.6`), ghi rõ đại diện đồng bộ `19` ca sử dụng lõi của Thiết kế ca sử dụng; bảo toàn toàn bộ sửa lỗi đồng bộ chữ ký/thuộc tính (`updatedAt`, `submissionStatus`, `updateScore`, `resolve`/`reject`), `AttachmentDB.markUnavailable()` (`REQUIRES_NEW`), `16/16` khung chờ hình, `Bảng 0.1` và `Phụ lục A`, `Phụ lục B`.
- **Kiểm chứng:** Tải ngược `cd.xml` khớp SHA-256 100%; xuất ngược Google Docs sang DOCX/PDF xác nhận `27` trang Letter, `2/2` ảnh bìa, `16/16` khung chờ hình, `5` bảng (`0` vết `14 Controller` / `32 lớp`). Không thay đổi mã nguồn `nckh-demo`.

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `cd.xml` (chốt phạm vi `11+11` khớp UCD v2.2) | `1e4RLVDoHggoP0WWnrcNZS-zm7GtPN7us` | `513aab3595aaf9d790516a0129421b1ede8fa01c06f1edc60da6984812c3bc18` |
| `sm.xml` (giữ nguyên bản đã xác minh `13:37`) | `1dgvRdwpAlK8lnCqs0SuTHzaE4atlhUAo` | `8448aa3394eeccdfaaa3b669923a8f42a0bc265507e8d2156d6831696e2674bb` |
| `Thiết kế lớp ` (Bản chính thức v1.2 — chốt phạm vi Thiết kế chi tiết, `.docx` nguồn) | `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo` | `a12c5f5cdae4ec7eb63f0798c6ac392b03ffcf6ef27bd99774fdab05779dd870` |

## Khắc phục lỗi `metaModelElement`, cắt nhãn sơ đồ trên `cd.xml`/`sm.xml` và hoàn thiện văn bản Google Docs (22/12/2026 18:30 UTC+7)

- **Phạm vi xử lý:** Sau khi kiểm chứng trực quan toàn bộ `16/16` ảnh bản cuối trên Google Docs [`Thiết kế lớp `](https://docs.google.com/document/d/12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo/edit) (tab `ver1.5`), khắc phục triệt để nguyên nhân gốc gây xuất sai Enum/Association/Transition trong Visual Paradigm trên [`cd.xml`](https://drive.google.com/file/d/1e4RLVDoHggoP0WWnrcNZS-zm7GtPN7us/view) và [`sm.xml`](https://drive.google.com/file/d/1dgvRdwpAlK8lnCqs0SuTHzaE4atlhUAo/view), đồng thời chỉnh tại chỗ các điểm biên tập văn bản và bảng Lịch sử sửa đổi trên Google Docs mà vẫn bảo toàn toàn bộ `18` hình nhúng (`2` ảnh bìa + `16` sơ đồ).
- **Thay đổi trên `cd.xml` (`1.336` ID duy nhất, `0` lỗi `metaModelElement`, `0` lỗi `DiagramElementRef`):**
  - Sửa `23/23` phần tử `metaModelElement` và `23/23` `DiagramElementRef` bị trỏ nhầm sang mẫu gốc (`CCLS00000000007D` `DeliveryStatusEnum` và `ASSC00000000004Y` `+registrations`), gồm `06` Enum + `06` Dependency ở `cd_02_domain_research` (`Hình 3.2`), `05` Enum + `05` Dependency ở `cd_05_domain_admin_infra` (`Hình 3.5`) và liên kết `SystemErrorReport (0..*) --> (0..1) AttachmentMetadata` (`ASSCV12000000101` / `CCONV12000000102`, vai trò `attachment`).
  - Nới rộng `EvaluationDB` (`390 -> 440 px`) trên `cd_07_persistence_layer` (`Hình 3.7`) để chữ ký `lockEvaluationRound(...) : EvaluationRoundState` không chạm mép phải; dịch `NotificationRecipient` (`x=751 -> 810`) trên `cd_04_domain_interaction` (`Hình 3.4`) để bội số `0..*` không chạm `+updateDeliveryStatus(...)`.
- **Thay đổi trên `sm.xml` (`316` ID duy nhất, `0` lỗi `metaModelElement`, `0` lỗi `DiagramElementRef`, `0` tọa độ `Caption` âm):**
  - `sm_02_registration_shift` (`Hình 4.2`): sửa `metaModelElement` và `DiagramElementRef` của cạnh `UPCOMING -> CLOSED` (`TCONV12000000002`) về đúng `TRNSV12000000001`; tách rời `03` tuyến ngang phía trên (`UPCOMING -> CANCELLED`, `OPEN -> CLOSED`, `CANCELLED -> Final` đưa xuống dưới ở `y=315`) và mở rộng khung `Caption` (`450x60`) để hết cắt cụt `...`.
  - `sm_03_research_topic` (`Hình 4.3`): dịch toàn bộ sơ đồ sang phải `+140 px` để nhãn `submitGradeAppeal() [within7WorkingDays && evidenceScanClean]` không còn tọa độ `x` âm (`x=-73 -> +20`), hết xén chữ mép trái.
  - `sm_05_progress_report` (`Hình 4.5`): nới khung `Caption` (`340x58`) cho hai chuyển tiếp `submitProgressReport()` để hiển thị đủ 03 dòng điều kiện không còn `deadlin...`.
  - `sm_06_grade_appeal` (`Hình 4.6`): tách cạnh `RESOLVED -> Final` xuống dưới (`y=225`) để không trùng đoạn ngang với `UNDER_REVIEW -> REJECTED`.
- **Thay đổi tại chỗ trên Google Docs `Thiết kế lớp ` (`12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo`, tab `t.0`):**
  - Điền đầy đủ lý do sửa đổi cho dòng phiên bản `1.2` trong bảng `Lịch sử sửa đổi`.
  - Sửa mô tả Mục `5.3` cho khớp bố cục thực tế `Hình 5.1` (`bên trái / bên phải` → `phía trên / phía dưới`).
  - Sửa `02` lỗi khoảng trắng ở Mục `1.1` (`Thiết kế lớp  cho` → `Thiết kế lớp cho`) và Mục `2` (`Middleware.Quá trình` → `Middleware. Quá trình`).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng tải ngược từ Google Drive khớp `2/2` SHA-256 trên `cd.xml` và `sm.xml`; kiểm chứng gói `.docx` xuất ngược từ Google Docs xác nhận giữ nguyên `18/18` ảnh nhúng, `5` bảng và `4/4` điểm sửa văn bản/bảng đã áp dụng đúng. Nhóm chỉ cần nhập lại `cd.xml` và `sm.xml` mới vào Visual Paradigm để xuất lại `5` ảnh bị ảnh hưởng (`Hình 3.2`, `3.5`, `4.2`, `4.3`, `4.5`, tùy chọn thêm `3.4`, `3.7`, `4.6`) và thay vào Google Docs.

### Phiên bản đã xác minh trên Drive (22/12/2026 18:30 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `cd.xml` (sửa `23` `metaModelElement` & `cd_04`/`cd_07`) | `1e4RLVDoHggoP0WWnrcNZS-zm7GtPN7us` | `bd093473931a41c612eb007b35715ad42af5815cbc1566a94fb29242b20a90a6` |
| `sm.xml` (sửa `metaModelElement` `sm_02` & bố cục `sm_02`/`03`/`05`/`06`) | `1dgvRdwpAlK8lnCqs0SuTHzaE4atlhUAo` | `f113ffd1de2aa1e4799569866853c23f53af96c411f51330e879bfbc2ed20c60` |
| `Thiết kế lớp ` (Google Docs — bản `.docx` xuất kiểm chứng sau sửa tại chỗ) | `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo` | `f19f1bd71c680827d69f5cf499c8c84762a3b1f09062c028e6ef84193a47c756` |

## Áp dụng 06 nhóm chỉnh sửa biên tập cuối và bổ sung `Bảng 5.1` Visibility trên Google Docs (23/12/2026 02:07 UTC+7)

- **Phạm vi xử lý:** Chỉnh sửa trực tiếp theo chế độ an toàn tại chỗ trên bản chính thức Google Docs [`Thiết kế lớp `](https://docs.google.com/document/d/12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo/edit?tab=t.0) (tab `t.0` / `ver1.5`), giữ nguyên `18/18` ảnh nhúng (`2` ảnh bìa + `16` sơ đồ) và không thay đổi tệp XML hay mã nguồn `nckh-demo`.
- **Chi tiết thay đổi đã áp dụng (`36` thao tác cấu trúc/văn bản + `20` ô `Bảng 5.1` + `64` thao tác định dạng):**
  1. **Bảng `Lịch sử sửa đổi` (dòng phiên bản `1.2`):** Sửa lỗi gõ thừa `Hoàn thiện 16 biểu đồ i, đồng bộ...` → `Hoàn thiện 16 biểu đồ, đồng bộ chữ ký và bổ sung Phụ lục A, B`.
  2. **Mục `1.4. Tài liệu tham khảo`:** Bổ sung trích dẫn chuẩn phương pháp luận `[3] IBM Rational Software (2003), Lecture 13: Class Design & Payroll System Class Design Solution, Rational Unified Process (RUP).` và đánh số nối tiếp `[4]`–`[7]` cho các tài liệu nội bộ Nhóm 1.
  3. **Mục `3.1` & `3.6` & `Phụ lục A (Bảng A.1)`:**
     - Mục `3.1`: thống nhất quy chuẩn hai chữ số `05 lớp thực thể`, `09 thao tác`, `05 mã vai trò` khớp `02`, `06`, `03`, `01` trong cùng đoạn và toàn bài.
     - Mục `3.6`: xóa dấu cách thừa đầu đoạn `[87]` (`Nhóm biên Web API...`) và `[89]` (`Nhóm Middleware::Security Framework gồm 04 lớp`) để giữ nguyên định dạng in đậm đồng nhất cho cả 03 nhóm.
     - `Bảng A.1` (dòng `STT 2`): bỏ in nghiêng chữ `ResearchTopic` trong tên gói `Business Services::Domain::ResearchTopic` khớp `User`, `Evaluation`, `Interaction`.
  4. **Mục `5.1. Phụ thuộc và tầm nhìn`:** Bổ sung tiêu đề `Bảng 5.1. Phân loại tầm nhìn (Visibility) giữa các lớp thiết kế` (`CENTER`, in đậm, `keepWithNext`) và bảng `5×4` (`#a4c2f4` tiêu đề in đậm căn giữa, viền đen `0.5 pt`, nền thân trắng Arial căn trái) tóm tắt 04 loại tầm nhìn `Field`, `Parameter`, `Local`, `Global`.
  5. **Mục `5.3. Tổng quát hóa và tái cấu trúc kế thừa`:** Bổ sung 01 câu khẳng định toàn bộ biểu đồ VOPC trong *Tài liệu Thiết kế ca sử dụng* và lược đồ 27 bảng trong *Tài liệu Thiết kế cơ sở dữ liệu* đều dùng thống nhất mô hình RBAC sau tái cấu trúc, không còn tồn dư kế thừa chồng lấp.
  6. **Mục `6.1` & `6.2`:** Đánh số rõ `1.`–`7.` cho 07 xung đột ở Mục `6.1` và `1.`–`8.` cho 08 quy chuẩn ở Mục `6.2`, in đậm tiêu đề trước dấu `:` (giữ nguyên in nghiêng tên lớp/phương thức bên trong), xóa dấu cách thừa đầu dòng, và bổ sung quy chuẩn thứ **`8. Đóng gói tệp nhị phân ngoài cơ sở dữ liệu và ủy quyền theo đối tượng`** (*AttachmentMetadata*, *IFileSecurityAndStorageSystem*) để khớp 100% câu mở đầu `"Tám quy chuẩn thiết kế mức lớp dưới đây..."`.
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay migration của `nckh-demo`. Kiểm chứng lại AST Google Docs sau khi sửa: bảo toàn `18/18` ảnh, tổng `6` bảng dữ liệu/bìa, `8/8` hạng mục kiểm tra đạt 100% (`0` lỗi chữ `biểu đồ i`, `7` tài liệu tham khảo, `05`/`09`/`05` đồng bộ ở `3.1`, `0` dấu cách thừa đầu dòng `3.6`, `Bảng 5.1` đủ `5×4`, đủ `7` mục đánh số in đậm ở `6.1` và `8` mục ở `6.2`, `0` chữ in nghiêng lỗi ở `Bảng A.1` dòng 2).

## Sửa nội dung bản chính thức và gom hình cần xuất lại (24/12/2026 UTC+7)

- **Chữ trên Google Docs `Thiết kế lớp`:** Mục 2 (05 thành phần Security Framework); Mục 3.2 (*TopicRegistration* là liên kết 1 --> 0..*, không phải Composition); Mục 3.3 và 6.1 (khóa duy nhất `(assignmentId, evaluationRound)`); Mục 3.7 (11 cạnh phụ thuộc, *AdminDB* dùng *EntityManager*); Bảng 5.1 (*ScoreMaskingFilter* gọi *copyWithMaskedScores()*); Mục 5.2, 6.1 (ràng buộc thành viên chỉ áp dụng bản ghi còn hiệu lực); Mục 6.2 (*recordRejectedLog()*, *LoginAttemptTracker*).
- **Hình cần thay trong bản chính thức:** nằm trong thư mục `docs/detail-design-fixes/`, gồm `fix_hinh_ssd.xml` (26 biểu đồ hệ thống con, 2.343 định danh) và `fix_hinh_cd_db.xml` (Hình 3.7 Thiết kế lớp, Hình 3.3 và 3.4 Thiết kế cơ sở dữ liệu, 375 định danh); hai tệp cũng đặt ở thư mục tổng trên Drive, không trùng định danh, không tham chiếu hỏng. Cả hai tệp **đã nhập và xuất đủ 29 ảnh PNG bằng Visual Paradigm Community Edition**, đã soát từng ảnh. Ngày 24/12/2026 đã chèn đủ 29 ảnh (bản PNG ở `docs/detail-design-fixes/images/`) vào ba Google Docs, thay đúng ảnh cũ theo số hình, rộng 468 pt; chữ giữ nguyên, đã xuất PDF soát từng trang có hình thay.
- **Hình trong tệp thuộc tài liệu này:** `cd_07_persistence_layer` (Hình 3.7): thêm phụ thuộc *AdminDB* tới *EntityManager* và 19 thao tác mà các biểu đồ hệ thống con đang gọi; `saveScheduledJob`, `saveFacultySyncTask` trả về đối tượng đã lưu.

## Bổ sung hai lớp vào `Hình 3.6` và sửa tên lớp phân tích ở `Bảng 2.1` (23/12/2026 UTC+7)

- **Lý do:** `ApiExceptionHandler` và `SecurityIntrusionRecorder` có trong mã nguồn và `Hình 3.1` của Thiết kế ca sử dụng nhưng thiếu ở `Hình 3.6`. `Bảng 2.1` dùng tên lớp điều khiển khác tài liệu phân tích.
- **Thay đổi:**
  - `cd_06_application_layer`: thêm hai lớp trên và phụ thuộc `ApiExceptionHandler` → `SecurityIntrusionRecorder`; `SessionTokenStore.authenticate(...)` thành `validate(...)` (mã nguồn `nckh-demo` vẫn dùng `authenticate`); dàn lại bố cục.
  - Google Docs: thay ảnh `Hình 3.6`; `26 lớp`/`16 quan hệ` thành `28`/`17`; nhóm Security Framework `04` thành `05` lớp; thêm mô tả ngắn cho hai lớp mới; sửa 05 tên lớp phân tích ở `Bảng 2.1`.
- **Tệp:** `docs/class-design/xml/cd.xml`, `docs/class-design/png-xml/Hinh_3_6.png`.
- **Ảnh hưởng:** Không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. `cd.xml` trên Drive **chưa** thay.
- **Kiểm chứng:** So XML trước và sau, chỉ các phần tử trên thay đổi; `0` ID trùng, `0` tham chiếu treo mới. Đọc lại Google Docs: vẫn `18` ảnh, số đoạn không đổi.

| Tệp | SHA-256 (bản mới, chưa tải lên Drive) |
| --- | --- |
| `cd.xml` | `cec440618eaf87d4e21f7e5ead7e81bc77f407cbea13d3d7b37f85406986289d` |

## Sửa tên thuộc tính `sha256Checksum` ở Mục 6.2 (24/12/2026 UTC+7)

- Mục 6.2, điểm 8: `checksumSha256` thành `sha256Checksum`, đúng tên trong `cd.xml` và lớp `AttachmentMetadata` của mã nguồn.
- **Đã kiểm tra, không phải lỗi:** `LoginAttemptPersistenceHelper` ở Mục 6.2, điểm 2 có trong mã nguồn trên `main` (`security/LoginAttemptPersistenceHelper.java`).
- **Ảnh hưởng:** chỉ sửa chữ trên Google Docs. Không đổi hình, XML hay `nckh-demo`.
- **Kiểm chứng:** đọc lại Google Docs, chỉ một đoạn thay đổi, số ảnh giữ nguyên.

## Đồng bộ định dạng 16 chú thích hình (24/12/2026 UTC+7)

- **Thay đổi trên Google Docs:** 16 chú thích hình từ cỡ 12 về cỡ 13, hình và chú thích căn giữa, bỏ thụt đầu dòng. Không sửa chữ, không sửa hình.
- **Kiểm chứng:** đọc lại Google Docs, 16/16 chú thích cỡ 13; đã xem lại 16 hình.

## Đồng bộ Hình 3.6 với VOPC và sửa lớp biên ở Bảng 2.1 (24/12/2026 UTC+7)

- **Hình 3.6 (`cd_06_application_layer`):** tên và chữ ký thao tác công khai của 28 lớp lấy theo khung nhìn các lớp tham gia trong Thiết kế ca sử dụng; vẫn 28 lớp, 17 quan hệ. Ảnh PNG vẽ bằng script theo đúng tọa độ trong XML, chưa xuất lại từ Visual Paradigm.
- **Chữ trên Google Docs:** `Bảng 2.1` dùng 10 lớp biên giao diện và 02 lớp biên hệ thống ngoài của tài liệu phân tích; Mục 3.6 đổi `TopicSearchQueryDTO` thành `TopicInput` và nói rõ hình thể hiện thao tác công khai; bỏ tên tệp `cd.xml`, `sm.xml`.
- **Định dạng:** bỏ thụt đầu dòng trong 03 bảng và 16 hình vì bản PDF xuất ra bị lệch lề (đặt 0,1 pt do giá trị 0 không có tác dụng khi xuất).
- **Ảnh hưởng:** không đổi `nckh-demo`. `cd.xml` trên Drive chưa thay.
- **Kiểm chứng:** `0` định danh trùng trong XML; đọc lại Google Docs còn `18` ảnh, `16` chú thích hình; đã xem bản PDF 37 trang.

| Tệp | SHA-256 |
| --- | --- |
| `docs/class-design/png-xml/Hinh_3_6.png` | `0a4f951538203f8e4d44b0d50eb9695acbd0ddcc00bc94583b671f6a0bd29df6` |
| `docs/class-design/xml/cd.xml` | `8070df5e749cab1214d014335c523b90dc7b8223cb18a2ad4ac0f10fc6556f70` |

## Bổ sung `availableSlotsJson` cho `StaffProfile` (24/12/2026 UTC+7)

- **Lý do:** ca Đặt lịch hẹn ở Thiết kế ca sử dụng dùng thuộc tính này nhưng Thiết kế lớp chưa có.
- **Thay đổi trên Google Docs:** thay Hình 3.1; Mục 3.1 đổi `StaffProfile` từ 11 thành 12 thuộc tính. `cd.xml` trong repo sửa theo, bản trên Drive chưa thay.
- **Kiểm chứng:** `0` định danh trùng trong XML; đọc lại Google Docs còn `18` ảnh, `16` chú thích.

| Tệp | SHA-256 |
| --- | --- |
| `docs/detail-design-fixes/images/Hinh_CD_3_1.png` | `75d280b0e499206bb4122662b60f84d71a249a311c346adf2d56a85cbe4cff33` |
| `docs/class-design/xml/cd.xml` | `19bb1d2e1b3a3e6193c3f42ff36fe4aec8f7cf0187e3a1252024b9db225486d8` |

## Vẽ lại 6 hình và sửa Mục 3.5 (24/12/2026 UTC+7)

- **Thay đổi trên Google Docs:** thay `Hình 3.2` (xóa dòng bản quyền), vẽ lại `Hình 3.5` và máy trạng thái `4.2`, `4.3`, `4.5`, `4.6`. Mục 3.5 đổi `06 quan hệ` thành `13 quan hệ` (05 phụ thuộc, 08 liên kết) và liệt kê từng liên kết. Phiên bản cuối ghi `Bản chính thức` như ba tài liệu còn lại; bỏ dấu cách thừa ở trang bìa và `Bảng 5.1`.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Ảnh PNG sửa hoặc vẽ bằng script, chưa có bản tương ứng trong Visual Paradigm; XML trên Drive **chưa** thay. Số trang thay đổi nên cần cập nhật mục lục.
- **Kiểm chứng:** đọc lại Google Docs còn `18` ảnh, 6/6 ảnh đúng chú thích; đã xem bản PDF.

| Tệp trong `docs/hinh-hoan-thien/images/` | SHA-256 |
| --- | --- |
| `CD_3.2.png` | `c49b7a89852c9dbcd25cb05e8a718cc132254906a942734f6a19268cc8955cc1` |
| `CD_3.5.png` | `4eaae6723401435caa83735c02ce14836498438221334a000dc458f2b239857b` |
| `CD_4.2.png` | `c004f6f4d2bb31c2b65599231bd05bdb0c012502c2b13318bd8afe74c252d1c2` |
| `CD_4.3.png` | `34d5cc019ad0ce040baaad8b8b3f5b9da94340042a52e6f08803b98d9801afa1` |
| `CD_4.5.png` | `1ae983ce9f5189b2a4d8cb5b437026020340c88d560d2b3a900f379cdf4a6aab` |
| `CD_4.6.png` | `3653603910578932fc0bd750fe2bfa737b69ce99e63b3751ebfe1f2b5232e84a` |

## 24/12/2026 (UTC+7) · Kiểm chứng lần cuối và thu gọn Bảng 2.1

- Đối chiếu với Lecture 13: đủ thuộc tính, thao tác, trạng thái, phụ thuộc theo bốn loại tầm nhìn, liên kết và tổng quát hóa. Không đổi nội dung hay hình.
- Bảng 2.1 thu từ 577 pt về 510 pt để không sát mép giấy khi in.
- Mục lục lệch số trang từ Mục 5, cần bấm làm mới trong Google Docs.

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Thiết kế lớp ` (`.pdf` xuất kiểm chứng) | `12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo` | `f01b9bde8617a8a6b56f7ba20610c7e3e11b3cb125d23cdc647c8a8968e16002` |
