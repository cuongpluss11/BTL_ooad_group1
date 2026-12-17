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
- Xuất báo cáo độc lập không sửa bản mẫu gốc: [Báo cáo kiểm chứng trên Drive](https://docs.google.com/document/d/1ApsgzNtq06-npBL1d7g_BqNBYeNqjJBR/edit) · [Bản sao cục bộ](../doc/Bao-cao-kiem-chung-Thiet-ke-lop-v1.1.docx).
- Phát hiện chính cần xử lý ở bản v1.2:
  - `cd.xml`: 15/19 `Dependency` mang nhãn rác `alerts Admin\n<= 1 min` (vẽ thành `..`); 114 thao tác trùng thẻ `<visibility>` (3 xung đột `package`/`public` ở `AttachmentDB`); 13 tên vai trò đặt sai ở `Association.name`; 17 liên kết thiếu `navigable`; 11 Manager và 4 lớp Security ở Hình 3.6 rỗng thao tác; thiếu 11 Enum ở Hình 3.2/3.5 và `DeliveryStatusEnum.CANCELLED` ở Hình 3.4.
  - 14/16 hình nhúng có lỗi cắt cụt nhãn (`...`), xén lề trái (Hình 4.3), chập tuyến ngang (Hình 4.2, 4.4, 4.6, 4.7, 4.8) hoặc đường cắt xuyên hộp lớp.
  - Word v1.1: mất 8 dấu `*` trong bội số ở Mục 5.1 và Bảng 5.1; lệch chữ ký `InteractionDB.existsConfirmedOverlap`; mâu thuẫn 7 vs 8 cơ chế thiết kế; viện dẫn cũ `Thiết kế hệ thống con 2.1` thay vì `2.3`.
  - Đồng bộ thiết kế và mã `nckh-demo`: lệch hợp đồng 9/11 Controller với UCD v2.2; trộn chữ ký Java và Phương án A trên Hình 4.2/4.7; chưa công bố ở Mục 7.1 việc demo dùng `SqlStore` (`JdbcTemplate`) + 24 Java `record` (chỉ `EvaluationRecord` dùng JPA), 15 Controllers/15 Managers, `NS-02` không có `LoginAttemptPersistenceHelper`, `NS-05` trả `409 Conflict`, trạng thái tác vụ nền thực tế (`IN_PROGRESS`, `COMPLETED`, `DELIVERED`, `FAILED`) và mở rộng `V3`–`V15`.
- Bổ sung quy tắc bắt buộc ghi nhận mọi thay đổi vào `baseline-logs/` và đẩy lên GitHub tại [AGENTS.md](../AGENTS.md) và [.agents/rules/log-changes-to-github.md](../.agents/rules/log-changes-to-github.md). Không thay đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.

## Cập nhật báo cáo kiểm chứng theo quy tắc đối chiếu XML ngày 17/12/2026 19:24 (UTC+7)

- Cập nhật tại chỗ [Báo cáo kiểm chứng trên Drive](https://docs.google.com/document/d/1ApsgzNtq06-npBL1d7g_BqNBYeNqjJBR/edit) và bản sao cục bộ [Bao-cao-kiem-chung-Thiet-ke-lop-v1.1.docx](../doc/Bao-cao-kiem-chung-Thiet-ke-lop-v1.1.docx) theo quy tắc mới [`verify-diagrams-against-xml.md`](../.agents/rules/verify-diagrams-against-xml.md) (Drive ID `1oWhNFb_LwUh0ckWrQHmc30pIbBZwjn7z`).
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


