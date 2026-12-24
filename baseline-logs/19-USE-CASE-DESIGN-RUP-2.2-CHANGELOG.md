# Baseline Log 19 — Rà soát Thiết kế ca sử dụng RUP v2.1–v2.2

Ghi nhận ngày **11/12/2026 (UTC+7)** cho 19 ca sử dụng của Assignment 03. [Bản Word 2.2 trên Drive](https://drive.google.com/file/d/1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS/view) · [Bộ XML Visual Paradigm](https://drive.google.com/drive/folders/1DSHUnOBKddT4zFrD_WGCaUdXkB_mBpnL) · [Phân công và bàn giao](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md)

## 1. Khôi phục các bước tích hợp trong v2.1

- Khôi phục chuỗi suy ra thiết kế cuối theo bài giảng Use-Case Design và cách trình bày của nhóm trước. Bắt đầu bằng tích hợp giao diện các hệ thống con. Thêm lần lượt các cơ chế thiết kế thực sự cần cho UC, sau đó tích hợp phân tán rồi mới tổng hợp luồng chính, luồng thay thế và ngoại lệ.
- Mỗi bước có một Sequence (hình `a`) và một VOPC (hình `b`). Giữ cùng mã bước cho hai hình. Trước cặp cuối, diễn giải thứ tự xử lý, điều kiện nhánh và kết quả.
- UC 2.2, 2.13 và 2.14 có bốn bước. UC 2.2 ghép yêu cầu quyền truy cập tệp vào luồng tương ứng. UC 2.13 và 2.14 thể hiện quyền Trưởng khoa ở điểm vào của bản tích hợp. UC 2.15 có sáu bước vì tách lập lịch đóng ca và đồng bộ Khoa thành một cặp riêng trước bước phân tán. Các UC còn lại có năm bước.
- Ở VOPC của từng bước, ghi các thao tác giao diện thực sự tham gia. Ví dụ, bước đầu UC 2.5 dùng `IFileSecurityAndStorageSystem.uploadSecureAttachment`. Chữ ký đầy đủ của hệ thống con vẫn tra ở tài liệu thiết kế hệ thống con, gồm cả thao tác lấy tệp.
- Xuất bộ XML theo từng UC. Phần 2 có **93 cặp Sequence/VOPC, tương ứng 186 hình**. Cộng hai sơ đồ hợp nhất ở Phần 3 thành **188 hình trong 21 XML**.

Căn cứ đối chiếu gồm Lecture 11 (`slide_11_UCDesign.pdf`, `Eg_11_UCDesignSolutionRpt.pdf`, `11. Use Case Design.docx.pdf`), ví dụ trình bày của nhóm trước, tài liệu phân tích và danh mục cơ chế thiết kế. [Phân tích ca sử dụng](https://docs.google.com/document/d/1xmKi8Gwgpxb8NV5C4qhTUlr2jfWiH8mWhwCx4U8mVWo/edit?tab=t.0) · [Cơ chế thiết kế](https://docs.google.com/document/d/1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA/edit?tab=t.0) · [Thiết kế hệ thống con](11-SUBSYSTEM-DESIGN-TEMPLATE-AND-GUIDE.md)

## 2. Chuẩn hóa Sequence, ánh xạ và chú giải trong v2.2

- Đánh số **890 lời gọi** trên toàn bộ **93 Sequence**, gồm 760 lời gọi lồng. Dùng `1`, `1.1`, `1.2` theo thứ tự phát sinh trong phạm vi lời gọi cha. Các lời gọi ở vị trí tương ứng trong các nhánh loại trừ nhau của `alt` dùng chung số và được phân biệt bằng guard. Kiểm tra 157 vị trí lặp số trong các nhánh.
- Bỏ **96 phản hồi `void`** và tham chiếu XML gắn với mũi tên đã xóa. Giữ **936 phản hồi có nội dung** như dữ liệu, trạng thái hoặc lỗi, dùng mũi tên trả về và bỏ số của các phản hồi.
- Bổ sung 19 bảng ánh xạ, tổng cộng 125 dòng. Các phần tử phát sinh trong thiết kế được đánh dấu **Chưa có ở mức phân tích** và ghi rõ lý do thêm, chẳng hạn Controller, DTO, lớp lưu trữ, giao diện hệ thống con hoặc thành phần cơ chế ở UC tương ứng.
- Bổ sung **93 đoạn chú giải** dẫn mã hình `a` và `b`, chỉ rõ đối tượng gọi, thao tác hoặc quan hệ vừa tích hợp. Tham khảo phong cách UC 2.5 và giữ bố cục bản Word hiện có. [Mẫu trình bày UC 2.5](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0#heading=h.fj462eye54r0)

## 3. Đối chiếu phân tán theo kiến trúc

Ở bước phân tán, tách lời gọi HTTPS từ Form/View đến Web API Controller với lời gọi Java bên trong máy chủ. Ghi đúng query string, JSON, multipart và DTO theo từng tương tác. Với yêu cầu có phiên, thể hiện cookie và CSRF ở các thao tác thay đổi trạng thái phù hợp. Tách DTO biên khỏi thực thể JPA. Ghi riêng phản hồi HTTP, tác vụ nội bộ và tác vụ ngoài tiến trình hoặc sau commit nếu UC có các thành phần đó. [Kiến trúc phân tán, mục 2.2](https://docs.google.com/document/d/1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI/edit?tab=t.0#heading=h.6m7v6fl80p2) · [Baseline Log 18](18-DISTRIBUTION-MECHANISM-2.4.8-CHANGELOG.md)

| UC | Cặp phân tán | Cặp tích hợp cuối | Điểm đã đối chiếu |
| --- | --- | --- | --- |
| 2.1 | 2.1.4a/b | 2.1.5a/b | `LoginRequestDTO` JSON, `LoginOutcome` nội bộ, `AuthResultDTO` và `Set-Cookie` ở biên HTTP, lỗi đăng nhập 401. |
| 2.2 | 2.2.3a/b | 2.2.4a/b | GET, query string cho bộ lọc và phân trang, `TopicSummaryDTO`. Tải tệp qua máy chủ và kiểm tra quyền. |
| 2.3 | 2.3.4a/b | 2.3.5a/b | Multipart cho hồ sơ và CV, tách `FileData`, trả `StudentProfileDTO`. Ngưỡng CV theo cấu hình (mức thiết kế 5 MB). |
| 2.4 | 2.4.4a/b | 2.4.5a/b | JSON, cookie phiên, CSRF và `Idempotency-Key`, trả `RegistrationDTO`. |
| 2.5 | 2.5.4a/b | 2.5.5a/b | GET/JSON đọc ngữ cảnh, HTTPS multipart nộp tệp, cookie, CSRF và `Idempotency-Key`. Ngưỡng tệp báo cáo theo cấu hình (mức thiết kế 50 MB). |
| 2.6 | 2.6.4a/b | 2.6.5a/b | Multipart cho lý do và minh chứng, trả mã theo dõi và trạng thái qua `GradeAppealDTO`. |
| 2.7 | 2.7.4a/b | 2.7.5a/b | Multipart cho đề xuất có tệp tùy chọn. Quét đồng bộ ở nhánh có tệp. |
| 2.8 | 2.8.4a/b | 2.8.5a/b | Biên HTTPS, cookie, CSRF, DTO có lý do ở nhánh từ chối. Cả hai nhánh trả `RegistrationDTO`. |
| 2.9 | 2.9.4a/b | 2.9.5a/b | PUT chấm điểm, trả `ProgressReportDTO` JSON. Tải tệp là tương tác có cấp quyền riêng. |
| 2.10 | 2.10.4a/b | 2.10.5a/b | Quyết định đi qua HTTPS với cookie và CSRF, trả `TopicDetailDTO`. Kiểm quyền theo đề tài ở máy chủ. |
| 2.11 | 2.11.4a/b | 2.11.5a/b | Dữ liệu chấm và phiên bản đi qua JSON, trả `EvaluationRecordDTO`. Có nhánh tranh chấp phiên bản và nhánh đọc tệp. |
| 2.12 | 2.12.4a/b | 2.12.5a/b | JSON chứa quyết định và lý do, trả `GradeAppealDTO`. Giao tác lưu phiếu phúc khảo ở tầng ứng dụng. |
| 2.13 | 2.13.3a/b | 2.13.4a/b | DTO cho các mốc và `ResearchPeriodDTO` phản hồi. Lập lịch bền vững xử lý phía máy chủ. |
| 2.14 | 2.14.3a/b | 2.14.4a/b | JSON chứa danh sách thành viên và loại hội đồng. Manager kiểm tra xung đột lợi ích. |
| 2.15 | 2.15.5a/b | 2.15.6a/b | HTTP 202 báo đã nhận tác vụ. Sau commit, worker gửi snapshot và khóa idempotency qua REST/HTTPS sang Khoa. Thử lại dùng payload và khóa đã lưu. Cặp 2.15.4a/b mô tả lập lịch và đồng bộ. |
| 2.16 | 2.16.4a/b | 2.16.5a/b | GET đọc lịch gợi ý, POST đặt lịch với cookie/CSRF, trả `AppointmentDTO` gồm trạng thái `PENDING`. |
| 2.17 | 2.17.4a/b | 2.17.5a/b | Multipart ở nhánh có tệp hướng dẫn, trả `TopicDetailDTO`. Kiểm tra trường cốt lõi và quét tệp ở máy chủ. |
| 2.18 | 2.18.4a/b | 2.18.5a/b | HTTPS với cookie/CSRF, trả trạng thái qua `AppointmentDTO`. Tạo/hủy tác vụ nhắc ở máy chủ. |
| 2.19 | 2.19.4a/b | 2.19.5a/b | DTO chứa thay đổi vai trò và lý do, trả `AccountSummaryDTO`. Thu hồi phiên ảnh hưởng luồng SSE. |

Các sửa đổi trực tiếp trên hình ở đợt đối chiếu gồm tên dữ liệu đăng nhập (2.1), nhãn cookie/CSRF/idempotency (2.4), nhãn HTTPS/JSON và multipart trên VOPC (2.5), và lời gọi worker sang Khoa (2.15).

## 4. Xuất bản, kiểm chứng và bàn giao

- Cập nhật 19 XML tại các liên kết Drive hiện có. Kiểm tra mã băm đủ 21 XML, gồm `3.1.xml` và `3.2.xml` giữ nguyên. Nhập thử 19 XML đã sửa vào Visual Paradigm 18.1.
- Cập nhật ảnh của 93 Sequence cùng VOPC 2.5.4b trong bản Word hiện có. Rà mục lục, đủ 188 chú thích đúng mã trên bản kết xuất 253 trang, không có trang trắng. Đối chiếu SHA-256 của bản Word trên Drive với bản đã kiểm.
- Dùng bản Word 2.2 và XML tương ứng làm nguồn vẽ và đối soát. Bàn giao Google Docs theo mẫu của nhóm, kèm liên kết dự án Visual Paradigm, PNG, danh sách thao tác cần hợp nhất và PR nếu có thay đổi mã.
- Cập nhật phân công theo số hình thực tế là 32, 38, 40, 38 và 40. Hạn chót chung chốt lúc **23:59 ngày 15/11**, với các mốc chuẩn bị và ghép bản đặt theo hạn chót này.

## 5. Đồng bộ hợp đồng Web API với mã nguồn main (11/12/2026 UTC+7)

Đối chiếu Word 2.2 và XML của 19 UC với Controller, DTO, xử lý ngoại lệ và luồng giao diện tại commit `fbf4695`. Phần diễn giải phân tán của mỗi UC ghi đường dẫn đầy đủ, dữ liệu gửi/nhận và mã phản hồi. Sequence dùng cùng đường dẫn và mã HTTP ở biên. VOPC dùng tên thao tác, tham số nghiệp vụ và kiểu trả về của Java, lược các đối tượng Spring tự cấp. Các route POST dùng biến `action` cùng trỏ về một thao tác trên VOPC. [Mã nguồn đối chiếu](https://github.com/cuongpluss11/BTL_ooad_group1/tree/fbf4695631d4891c0721fa2e11e29120b26e102e/nckh-demo) · [Đợt đồng bộ mã](17-DEMO-IMPLEMENTATION-CHANGELOG.md#426-11122026-utc7--đối-chiếu-15-ca-sử-dụng-còn-lại-với-bản-22)

| UC | Điểm đối chiếu trong Word và XML |
| --- | --- |
| 2.1 | `POST /api/v1/auth/login` nhận `LoginRequestDTO`. 200 trả `AuthResultDTO` và `Set-Cookie`, 401 dùng trường `message`. Tách `LoginOutcome` nội bộ khỏi dữ liệu trả về. |
| 2.2 | `GET /api/v1/topics` nhận query, trả `PageDTO` có `items` dạng `TopicSummaryDTO`. Tải qua `/api/v1/topics/{id}/files/{file}`. |
| 2.3 | `PUT /api/v1/profile` nhận multipart `ProfileInput` và CV. `POST /api/v1/profile/sync` trả 200 `ProfileSyncResponse`, có `warning` khi đồng bộ Nhà trường thất bại. |
| 2.4 | `POST /api/v1/registrations/topics/{topic}` trả `ReceiptDTO` với 201 khi tạo mới hoặc 200 khi phát lại. |
| 2.5 | `GET /api/v1/reports/topics/{topic}/context` trả `ReportContextDTO`. POST cùng nhánh topic dùng `ReportInput` và tệp, truyền khóa riêng qua header. Trả `Identifier {id}` với 201 hoặc 200. |
| 2.6 | `POST /api/v1/appeals/topics/{topic}` nhận multipart `AppealInput` và minh chứng, trả 201 với các trường `GradeAppealDTO` và `id`. |
| 2.7 | `POST /api/v1/topics` nhận `TopicInput` multipart, trả 201 với các trường `TopicDetailDTO` và `id`. |
| 2.8 | `POST /api/v1/registrations/{id}/approve` và `/reject` dùng `decide`, trả 200 `RegistrationDTO`. Lý do từ chối dùng `Reason`. |
| 2.9 | `PUT /api/v1/reports/{id}/evaluation` nhận `TrackingInput`, trả 200 `ProgressReportDTO`. `POST /api/v1/reports/topics/{topic}/remind` trả 204. |
| 2.10 | Duyệt và từ chối dùng `POST /api/v1/evaluations/topics/{topic}/{action}`, trả 200 `TopicDetailDTO`. |
| 2.11 | `PUT /api/v1/evaluations/topics/{topic}` nhận `EvaluationInput`, trả 200 `ReceiptDTO` với dữ liệu phiếu cùng `evaluationId` và `completed`. |
| 2.12 | Tải minh chứng qua `GET /api/v1/appeals/{id}/files/{file}`. Giải quyết qua `POST /api/v1/appeals/{id}/resolve`, nhận `EvaluationInput` và trả 200 `ResolutionDTO`. |
| 2.13 | `POST /api/v1/periods` nhận `PeriodInput`, trả 201 với các trường `ResearchPeriodDTO` và `id`. |
| 2.14 | `POST /api/v1/councils/assignments` nhận `AssignmentInput`, trả 201 danh sách `CouncilAssignmentDTO`. |
| 2.15 | Tạo ca, hủy ca và thử lại trả 200. Đóng ca qua `POST /api/v1/admin/shifts/{id}/close` trả 202 `CloseShiftResponse` gồm `id` và các trường `SyncTaskStatusDTO`. Giữ luồng gửi sang Khoa sau commit. |
| 2.16 | `GET /api/v1/appointments/schedule-note/{lecturer}` trả 200 `ScheduleNoteDTO`. `POST /api/v1/appointments` nhận `AppointmentInput`, trả 201 với các trường `AppointmentDTO` và `id`. |
| 2.17 | `PUT /api/v1/topics/{id}` nhận multipart `TopicInput` và tệp tùy chọn, trả 200 `TopicDetailDTO`. Vi phạm khóa trường cốt lõi trả 409. |
| 2.18 | `POST /api/v1/appointments/{id}/{action}` dùng `decide`, trả 200 `AppointmentDTO`. Từ chối hoặc hủy yêu cầu lý do hợp lệ. |
| 2.19 | Cập nhật vai trò dùng `Roles`, khóa/mở dùng `Reason`. Các endpoint quản trị trả 200 `AccountSummaryDTO`. Thu hồi phiên trong giao tác và đóng SSE sau commit. |

- **Kiểm chứng.** Đối chiếu 37 tổ hợp phương thức HTTP và route trên sơ đồ với annotation của Controller. Nhập 19 XML đã sửa vào Visual Paradigm 18.1. Kiểm tra 93 Sequence, 890 lời gọi và 936 phản hồi theo quy tắc đánh số hiện hành. Bản Word cập nhật 80 hình. Bản kết xuất có 254 trang, đủ 188 hình và chú thích cùng trang, không có trang trắng.
- **Tài liệu đích.** Đã cập nhật tại liên kết gốc và đối chiếu SHA-256 sau khi tải lên cho Word cùng cả 19 XML. SHA-256 của Word là `ee818a41cc005fad626929d3f094d0ebce685bd87cc15b65fec5fc87dfa7eca6`. [Bản Word 2.2](https://drive.google.com/file/d/1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS/view) · [Bộ XML Visual Paradigm](https://drive.google.com/drive/folders/1DSHUnOBKddT4zFrD_WGCaUdXkB_mBpnL)

## 6. Đồng bộ tương thích Sequence ↔ VOPC trên 93 bước tích hợp (18/12/2026 00:45 UTC+7)

- **Phạm vi kiểm chứng:** Quét tự động toàn bộ **93 cặp Biểu đồ tuần tự ↔ VOPC** trên cả 19 tệp XML (`2.1.xml`–`2.19.xml`) trong thư mục Drive [`diagrams-ucd-192-xml`](https://drive.google.com/drive/folders/1DSHUnOBKddT4zFrD_WGCaUdXkB_mBpnL) theo quy tắc `verify-diagrams-against-xml.md` (bắt đầu từ trường hợp `2.3.2` do thành viên phát hiện).
- **Tổng hợp 115 lượt sửa đã áp dụng lên 19 tệp XML:**
  1. **Đổi tên 14 thông điệp trên Sequence (`seq_msg_renamed: 14`):** Chuẩn hóa 13 lời gọi `SecurityFilterChain.processAuthenticatedRequest(...)` (`2.3.2a`) và `processRequest(...)` (`2.4.2a`, `2.6.2a`–`2.12.2a`, `2.15.2a`, `2.17.2a`–`2.19.2a`) sang **`doFilterInternal(...)`** khớp VOPC và `cd_06`; sửa `2.16.3a` từ `AppointmentCoordinator.note(...)` sang **`getLecturerScheduleNote(...)`**.
  2. **Đổi tên 4 thao tác trên VOPC (`vopc_op_renamed: 4`):** Chuẩn hóa `TopicCatalogManager.getTopicDetail` → **`detail`** trên 4 VOPC của `2.2.xml` khớp Sequence, `cd_06` và Java.
  3. **Bổ sung 29 thao tác còn thiếu trên VOPC (`vopc_op_added: 29`):** Thêm 23 thao tác Entity được gọi ở bước `2.x.1a`, 4 thao tác Form gộp (`2.8.4`, `2.15.1`, `2.18.1`, `2.19.1`), `AuthenticationManager.recordFailedAttemptIn5MinWindow` (`2.1.2b`) và `ResearchTopicDB.findApprovedTopicsAndGroupsForShift` (`2.15.3b`).
  4. **Đồng bộ chiều và đích liên kết `SecurityFilterChain` trên VOPC (`33` đảo chiều + `32` chuyển đích + `3` bổ sung mới):** Chuyển 32 liên kết `Form → Manager/ApiController` sang **`Form → SecurityFilterChain`**; đảo 33 phụ thuộc ngược `Manager/ApiController ..> SecurityFilterChain` (`protected by`) thành **`SecurityFilterChain ..> Manager/ApiController`** (`dispatches`); thêm `TopicSearchForm ..> SecurityFilterChain` ở `2.2.4b` (giữ song song nhánh công khai `TopicSearchForm ..> TopicCatalogApiController`) và thêm `SecurityFilterChain ..> ApiExceptionHandler` (`handles 401/403`) ở `2.5.2b` và `2.16.2b`.
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kết quả tái kiểm chứng trên cả 19 tệp XML (93/93 cặp Sequence ↔ VOPC): `0` ID định nghĩa trùng lặp, `0` tham chiếu lỗi, `0` lớp thiếu, `0` thao tác thiếu/lệch tên, `0` liên kết thiếu và `0` liên kết ngược chiều. Sau khi nhập lại 19 tệp XML vào Visual Paradigm, nhóm xuất lại thủ công các ảnh sơ đồ đã sửa để thay thế ảnh cũ trong bản Word.

### Bảng 19 tệp XML đã cập nhật trên Drive (18/12/2026 00:45 UTC+7)

| Tệp XML | Drive ID | SHA-256 |
| --- | --- | --- |
| `2.1.xml` | `17b6MohxzH3Jg2bhv-GFf_qgSUxtlPCmQ` | `32d7f6f0e77920f81610efc140444875caddbe40dbf24365da36455d3d36d562` |
| `2.2.xml` | `1psL0f0qGOLvbaltP-_F2eyM_PaillMLN` | `ed7d9be5a3afef9a4007c32c7e79504abd55afc5e470604fdb34a545e691b265` |
| `2.3.xml` | `1cNoO7Z2KiyDhYA6aSgrvZV8mw6Txzqy5` | `20af1263d621d97c9c25fc67c8432055ba926ee1ae94690a768bc398ea1b23bf` |
| `2.4.xml` | `1qtaP1NIR7_PsORcHAFFDln_MSNVedW2J` | `9f182481b95d01ba3d68b3ce52d330d9fcc9cca6d2f4844d108a1d2b48254053` |
| `2.5.xml` | `1hvNQjTOrdQQ67Xo9sgc2h0e9OK3WER5X` | `f856adc4037481004d3b39d379ad506f9d4bd71b956552f56c3c26ae4c7eaa50` |
| `2.6.xml` | `1L2Vdyk6wxCRrPlm17rt8YYoGskduJ5gm` | `818163eb8e7e65f11f15e737422c768ad82118a00ba76a2624f9f43a8d5258df` |
| `2.7.xml` | `16BrqrhU6XSCr4NAPJfVMKXwwgRWIWSrJ` | `29ec90e28ef6469d6c6bfe54bdba447d882e2ce892f3e8e871e440f361d9837a` |
| `2.8.xml` | `15jJ7oHk5uWZjzdd0HVm0OXeJp7sEVpAE` | `6fe6cfee67615e3b4440025ba24b9f507b23b22f67f5c1d9b0198fa04ac6bbdf` |
| `2.9.xml` | `1FF6krZmqFYtpr3rj_MTWMmh37K1pWIO0` | `11ca0a4b7242e85ccf1310aacbe32ea132d7dc56eef64a1d4f6f9adc55c8b388` |
| `2.10.xml` | `1fjbfn36dbmevAeqgjKwbcfbhwNUfX8mr` | `05ca815d016eb8ec3d7d55113cbd785dfe53e826e5782743d9838a48f4a8aa82` |
| `2.11.xml` | `1fb4HY0QbOt-V6LE461qcr7vvTSe_yaJJ` | `a03170d69b3a5f75ec4ed6a0da7be367c25c0a4e9e252ad112d9b619b93d74b8` |
| `2.12.xml` | `1MumMlO-clZOvP0roXc7nztADBlylMHYu` | `0a3b991b9ea77f00aea402f6327bfc4957d3fa70ade3a02657fbf2cc54fad848` |
| `2.13.xml` | `1L8SC6t1Yea9zXqYmHnHIAdPqZgMBfu9Y` | `cba177c78a66f2e90d48356553049b95ad3880b0cd6c3268ae7278b100c591eb` |
| `2.14.xml` | `1g4dhpu2Pa7Bl6WYUSBeLfaZJnADdV_fL` | `8de66e9a6aabde2cd373347c7daf78fdb72dacbe9cc2eceac58d6477893c2301` |
| `2.15.xml` | `1iD5AzAFC_eKyTxQHmeVbF052nM8KlrZM` | `ba560d020a8e7458dce91ac55c59518e5850d14d10bb693616650cca70407c87` |
| `2.16.xml` | `1hxDd1ZdW2ldHA2DCkispXomCab9PYE-p` | `ecfacbdfe693cf401ed0ceedfaf4123c023b1dcbf542b17365635671a6f0073e` |
| `2.17.xml` | `13xhOdG6Jcf7LIOxffVelKsy-WG6bu7U7` | `76902186ad9c65a56e16c29d175bd33078f6a9ace1b8f7800f11d4d9621143ed` |
| `2.18.xml` | `1335TJUz-CphCXmnc1iSXlOR5EPUx5a1Y` | `cffae5f2427ebf85c7f72d21ecff9af7bab725d50bed3e87b8198101733a05f7` |
| `2.19.xml` | `1RFrScmMD8wnLmnuTb4_4epRQENZoyGAf` | `cf438493813a5f25c5e7dbf26890fd960fbfe92b0b040b48e68490fb1f1a4621` |

## 7. Chuẩn hóa mũi tên Reply và Lời gọi Phản thân (Self-Call) trên 19 XML (18/12/2026 00:50 UTC+7)

- **Căn cứ quy tắc:** Áp dụng quy tắc mới [`sequence-reply-and-vopc-rules.md`](../.agents/rules/sequence-reply-and-vopc-rules.md) (Drive ID `1L0ygzPzV1Bx1BVWNDl0EPhIKDFC3Sr-L`): mũi tên reply (`ActionTypeReturn`) không được mang tên phương thức; mọi thao tác xử lý trước khi trả về phải vẽ bằng lời gọi phản thân (`ActionTypeCall`, `from == to`) và có thao tác tương ứng trên VOPC.
- **Tổng hợp thay đổi trên 19 tệp XML (`2.1.xml`–`2.19.xml`):**
  - Chuyển đổi **121 mũi tên reply mang tên phương thức** (119 mũi tên `Form --reply--> Actor` như `displayOutcome()`, `renderOutcome()`, `showResult()`, `saveFile()`... và 2 mũi tên nội bộ trên `2.3.xml` là `displayFileSecurityError()`, `keepExistingProfileWithWarning()`) thành **121 lời gọi phản thân nét liền (`ActionTypeCall`)** trên lifeline `*Form` + nhãn dữ liệu trả về không phải phương thức trên mũi tên reply (`resultView`, `outcomeView`, `downloadedFile`, `fileSecurityError`, `profileSyncWarning`...).
  - Bổ sung đồng bộ **83 thao tác `*Form`** còn thiếu lên các lớp biên tương ứng trong VOPC để đảm bảo 100% lời gọi phản thân đều có thao tác đích trên VOPC.
  - Làm sạch **54 mũi tên trả dữ liệu có dấu ngoặc tròn** (`sessionContext(...)`, `authentication(...)`, `authSuccess(...)`, `badCredentials(...)`, `userNotFound()`) sang dạng dữ liệu chuẩn (`sessionContext {...}`, `userNotFound`).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kiểm chứng toàn vẹn trên cả 19 tệp XML (93/93 cặp Sequence ↔ VOPC): `0` ID định nghĩa trùng lặp (đã cấp ID riêng cho mọi `MessageEnd` và `ActionTypeCall`), `0` tham chiếu lỗi, **`0` mũi tên reply mang tên phương thức**, và `0` sai lệch tương thích Sequence ↔ VOPC (`MISSING_CLASS = 0`, `MISSING_OP = 0`, `MISSING_LINK = 0`, `REVERSED_LINK = 0`).

### Bảng 19 tệp XML sau chuẩn hóa Reply & Self-Call trên Drive (18/12/2026 00:50 UTC+7)

| Tệp XML | Drive ID | SHA-256 |
| --- | --- | --- |
| `2.1.xml` | `17b6MohxzH3Jg2bhv-GFf_qgSUxtlPCmQ` | `512205c96659277e566dfde23cba51409ebc1dab878796a5b6b8e1630656f7b2` |
| `2.2.xml` | `1psL0f0qGOLvbaltP-_F2eyM_PaillMLN` | `ebd0e50f8d7f8cd4167f1f24e79e05dc41ac8b8b48f8aad10acd334699ddd682` |
| `2.3.xml` | `1cNoO7Z2KiyDhYA6aSgrvZV8mw6Txzqy5` | `34208901fd0ac0429c8a07c39c2ba0aee84fd03f85bf82645e82e58462f0c9ec` |
| `2.4.xml` | `1qtaP1NIR7_PsORcHAFFDln_MSNVedW2J` | `ab0d409ae8b9cefc90bf5e103f6b671208dd1ae271c1aa07cb4f866e055b8553` |
| `2.5.xml` | `1hvNQjTOrdQQ67Xo9sgc2h0e9OK3WER5X` | `3a2b8e8e915f754f1bf9786c01ffcd241ff78781ab0c2c10ddb0e499b679ef29` |
| `2.6.xml` | `1L2Vdyk6wxCRrPlm17rt8YYoGskduJ5gm` | `9e8116b5e3056e54382a196095cd056c226ed762d71242374f494056cc4942ad` |
| `2.7.xml` | `16BrqrhU6XSCr4NAPJfVMKXwwgRWIWSrJ` | `af61ce6f37329cb6c6bf8b999a853c6fd8f5f0b814b4595b7962899bffc0f800` |
| `2.8.xml` | `15jJ7oHk5uWZjzdd0HVm0OXeJp7sEVpAE` | `dd4eda72cc730ed86bdac9cd6382241f20d937202e815c4c908f700f0ec4e1d4` |
| `2.9.xml` | `1FF6krZmqFYtpr3rj_MTWMmh37K1pWIO0` | `191e1d2d0ee8830973c9f4282d45cf5960f3da79c954572b1811dba3f906e36c` |
| `2.10.xml` | `1fjbfn36dbmevAeqgjKwbcfbhwNUfX8mr` | `005c905eec52b20c7e4979f2883e4c81f5c750731923c08bcf7857f47c576fe7` |
| `2.11.xml` | `1fb4HY0QbOt-V6LE461qcr7vvTSe_yaJJ` | `455fcdb47a3dcdfe94afbea5e83cf720e5caacb898359507b92d855249fde9ce` |
| `2.12.xml` | `1MumMlO-clZOvP0roXc7nztADBlylMHYu` | `d634c88bd126912d33b5df9da6feb19e9a1201abcc1f1b80c400b6712ae09dff` |
| `2.13.xml` | `1L8SC6t1Yea9zXqYmHnHIAdPqZgMBfu9Y` | `b4e2f445a0d99919546e4a040fddf8250782e12d8d692daab53804fd0e2aab85` |
| `2.14.xml` | `1g4dhpu2Pa7Bl6WYUSBeLfaZJnADdV_fL` | `de275720c34d58aa2e9f3893571aaa22362a347760cab0351a957dc3824a2c9e` |
| `2.15.xml` | `1iD5AzAFC_eKyTxQHmeVbF052nM8KlrZM` | `b89bf5389d88604c9aa528723da8abb1cc217d76ad5e8436136aad2a775095ea` |
| `2.16.xml` | `1hxDd1ZdW2ldHA2DCkispXomCab9PYE-p` | `148afc873f10bbe44607f9083b99cab5341572b1523017fa42d44e4944049f02` |
| `2.17.xml` | `13xhOdG6Jcf7LIOxffVelKsy-WG6bu7U7` | `fa324b0a7cec97de27a574fc536421c0a5e82cf2290126cf3e5d7c77ac35b4e1` |
| `2.18.xml` | `1335TJUz-CphCXmnc1iSXlOR5EPUx5a1Y` | `89b0068cc1225c5978ae525e69095ca7704b1c24979ea61f4c505caea5ef2b24` |
| `2.19.xml` | `1RFrScmMD8wnLmnuTb4_4epRQENZoyGAf` | `beaf5722677af18c16ba43936c741cdead006a3f811a1c15cf9cef6f49e0928a` |

## 8. Đồng bộ giao diện hệ thống con trên `3.1.xml` khớp SSD v2.4 (18/12/2026 08:42 UTC+7)

- **Thay đổi trên `3.1.xml` (Drive ID `1VH3g5Q9sOS4RYklKkxylhPrHWD32QMEc`):** Bổ sung `INotificationSystem.closeAccount(accountId : String) : void`, bổ sung `IAuditLogSystem.recordRejectedLog(event : AuditEvent) : void` và chuẩn hóa tên tham số thứ 2 của `IFileSecurityAndStorageSystem.uploadSecureAttachment` từ `attachmentType` sang `type : AttachmentType` để khớp 19/19 thao tác với các tệp UC đơn lẻ (`2.1`–`2.19`) và bộ XML Thiết kế Hệ thống con v2.4 ([Log 20 Mục 7](20-SUBSYSTEM-DESIGN-RUP-2.0-CHANGELOG.md)).
- **Kiểm chứng:** `0` trùng định danh, `0` broken ref, khớp **19/19** chữ ký giao diện với SSD `2.1.xml`–`2.6.xml`. SHA-256 xác minh sau tải ngược từ Drive: `e7530aa6e4196ec1f9acfa93c80463cf7c6276299e73b13ccaf80f504912faff`.

## 9. Tối giản Hình 3.1 (`3.1.xml`) theo bố cục 4 tầng chuẩn RUP (19/12/2026 00:21 UTC+7)

- **Lý do và cơ sở RUP:** Bản `3.1.xml` trước đó hiển thị 72 lớp thành 7 cột nằm ngang (`2509 × 872 px`) cùng 109 liên kết chéo (`Oblique`) xuyên ngang qua nhiều gói, gây rối khi nhập và kết xuất lên trang A4. Đối chiếu IBM Lecture 11 (*Unify Classes and Subsystems*, Slide 22, 37–38) và Mục 3.1 tài liệu Thiết kế ca sử dụng (*Lớp và giao diện dùng chung*), sơ đồ hợp nhất cần tập trung vào các lớp/giao diện thực sự dùng chung giữa nhiều UC và sử dụng phụ thuộc mức gói thay cho mạng lưới mũi tên lặp lại giữa từng cặp lớp (chi tiết ánh xạ từng UC đã nằm đầy đủ trong 19 cặp Sequence/VOPC `2.1`–`2.19`).
- **Thay đổi cụ thể trên `3.1.xml` (Drive ID `1VH3g5Q9sOS4RYklKkxylhPrHWD32QMEc`):**
  1. **Gom tầng `Presentation`:** Loại 19 hộp `*Form` đặc thù theo từng UC đơn lẻ (không dùng chung giữa ≥ 2 UC) khỏi sơ đồ hợp nhất, thay bằng gói gọn `Presentation (19 Forms trong 19 UC)` (khớp tên gói với `3.2.xml`, kèm `documentation` liệt kê phạm vi 19 `*Form`). Tổng số lớp/giao diện hiển thị giảm từ **72 → 53** nhưng giữ đủ **100% thành phần dùng chung cốt lõi**: 11 Controllers (`Application::Web API`), 11 Managers (`Application`), 4 lớp `Middleware::Security Framework`, 6 `<<Interface>>` (`Business Services::ExternalSystemInterfaces`), 5 `*DB` (`Business Services::Persistence`) và 16 thực thể miền cốt lõi (`Business Services::Domain`).
  2. **Giữ nguyên 19/19 chữ ký thao tác `I*System`:** Toàn bộ 19 thao tác trên 6 giao diện hệ thống con đã đồng bộ ở Mục 8 được giữ nguyên 100% trong mô hình XML và sắp xếp gọn thành lưới 2 cột × 3 hàng (`width=545px`) không bị tràn chữ.
  3. **Tối giản 109 liên kết chéo → 9 liên kết trực giao (`Rectilinear`) không cắt nhau:** Thay 108 liên kết điểm-tới-điểm chằng chịt bằng 8 `Dependency` mức gói chuẩn UML 2.5 theo đúng chiều kiến trúc 4 tầng từ trên xuống (`Presentation ..> Web API`, `Web API ..> Managers`, `Web API ..> Security Framework`, `Managers ..> Security Framework`, `Managers ..> ExternalSystemInterfaces`, `Managers ..> Persistence`, `ExternalSystemInterfaces ..> Domain`, `Persistence ..> Domain`), giữ lại 1 `Association` nội bộ `SecurityFilterChain --> SessionTokenStore`.
  4. **Bố cục 4 tầng dọc cân đối (`1560 × 1160 px`):** Xếp dạng lưới gọn cho Controllers (2×6), Managers (2×6), Interfaces (2×3) và Domain Entities (4×4), dễ đọc khi xuất ảnh chèn vào bản Word khổ A4.
- **Ảnh hưởng và kiểm chứng:** Không thay đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Kết quả kiểm chứng tự động trên `3.1.xml`: `201` ID định nghĩa (`0` trùng lặp), `0` broken ref, khớp **19/19** thao tác giao diện với SSD v2.4, `7` gói, `53` lớp/giao diện, `9` liên kết, **`0` giao cắt đường nối** và **`0` chồng lấn hình học**. Nhóm cần nhập lại `3.1.xml` vào Visual Paradigm và xuất lại ảnh thủ công để thay thế Hình 3.1 trong bản Word. SHA-256 xác minh sau tải ngược từ Drive: `007089281e2bb854ebbc5b0f42dae58ee50703f81ef52f8e2017f6fc08f4b72c`.

## 10. Tách bước tích hợp đầy đủ bằng khung `ref` và hợp nhất VOPC duy nhất — Bản 2.3 (19/12/2026 08:38 UTC+7)

- **Lý do và phạm vi:** Ở bản 2.2, bước tích hợp đầy đủ của các ca sử dụng đa chức năng nhồi nhiều nhánh nghiệp vụ vào một biểu đồ tuần tự duy nhất (cao tới `2.376–3.954 px`, `39–74` thông điệp, `3–7` `CombinedFragment`), gây rối và khó đọc trên khổ trang in. Bản **2.3** áp dụng chuẩn UML 2.5 trên **11 ca đa chức năng** (`2.2`, `2.3`, `2.8`, `2.9`, `2.10`, `2.11`, `2.12`, `2.15`, `2.16`, `2.18`, `2.19`):
  1. **Tách biểu đồ tuần tự bằng khung `ref` (`InteractionOccurrence` / Interaction Use):** Biểu đồ `Hinh_2_X_ka` trở thành biểu đồ tuần tự tổng quan (Overview) chỉ giữ khung điều phối chính (`alt`/`opt`, lời gọi mở đầu/kết thúc nếu có) cùng các khung chữ nhật `ref` trỏ trực tiếp tới **28 biểu đồ tuần tự con** (`Hinh_2_X_ka_1`..`Hinh_2_X_ka_m`) vẽ riêng cho từng kịch bản/chức năng con.
  2. **Hợp nhất một VOPC duy nhất (`Hinh_2_X_kb`):** Giữ duy nhất một biểu đồ VOPC hợp nhất ở bước tích hợp đầy đủ cho mỗi UC, chứa 100% lớp tham gia, phương thức (gồm cả lời gọi phản thân trên lớp biên) và chiều liên kết của biểu đồ tổng quan cộng toàn bộ các biểu đồ tuần tự con.
  3. **Giữ nguyên 08 ca đơn kịch bản:** `2.1`, `2.4`, `2.5`, `2.6`, `2.7`, `2.13`, `2.14`, `2.17` giữ nguyên 01 biểu đồ tuần tự `Hinh_2_X_ka` và 01 VOPC `Hinh_2_X_kb`.
- **Tổng số sơ đồ toàn dự án:** Tăng từ `188` lên **`216` sơ đồ** (`186 + 28 = 214` sơ đồ trong 19 UC + `2` sơ đồ Phần 3), phân bổ lại cho 05 thành viên: Nguyễn Mạnh Cường `36` (`+4`), Nguyễn Tuấn Lâm `41` (`+3`), Hoàng Xuân Lực `48` (`+8`), Vũ Việt Dũng `45` (`+7`), Tạ Duy Anh `46` (`+6`).
- **Tệp tài liệu đã cập nhật cùng đợt:**
  - **Bản mẫu Word RUP 2.3:** `Thiết kế ca sử dụng (Bản mẫu RUP - 19 UC).docx` (Drive ID: `1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS`, SHA-256 xác minh sau tải ngược: `4d9e239e4f05c2d15b34ec6055be5e3508c39b6179b0ea8c5a03518b6cf54c50`) — bổ sung dòng lịch sử sửa đổi `2.3`, quy ước tách khung `ref` & hợp nhất VOPC tại Mục 1.3, 11 đoạn hướng dẫn chi tiết theo từng thành viên tại bước tích hợp đầy đủ, đổi tiêu đề `Hình 2.X.ka` (Tổng quan khung `ref`) & `Hình 2.X.kb` (Unified VOPC), và chèn đủ `28` vị trí chỗ giữ chỗ + chú thích `Hình 2.X.ka.1..m`.
  - **Hồ sơ phân công nhóm:** [`docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md`](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md) — cập nhật tổng số `216` sơ đồ, bảng phân công 05 thành viên, quy tắc khung `ref` + Reply/Self-Call + Unified VOPC ở Mục 3.3–3.5, danh sách mã hình con chi tiết của từng thành viên ở Mục 4.1–4.5 và Checklist nghiệm thu Mục 6.
- **Ảnh hưởng và kiểm chứng bảo toàn chức năng:** Không sửa đổi mã nguồn, cấu hình, migration hay phụ thuộc của `nckh-demo`; các bước tích hợp trước (`1..(k-1)`) của toàn bộ 19 UC được giữ nguyên 100%. Kiểm chứng tự động trên cả 11 tệp XML đã tách:
  - **Bảo toàn 100% chức năng thiết kế:** Tập đa phần tử `(nguồn, đích, loại hành động, số thứ tự, tên thông điệp)` hợp nhất của `Overview + tất cả biểu đồ con` khớp tuyệt đối **628/628 thông điệp** so với biểu đồ nguyên khối ban đầu (`miss_msg = 0`, `extra_msg = 0` trên cả 11 UC).
  - **Toàn vẹn XML Visual Paradigm:** `0` ID định nghĩa trùng lặp (`dups = 0`), `0` tham chiếu lỗi (`broken = 0`), `28/28` khung `ref` (`InteractionOccurrence`) trỏ đúng tên biểu đồ con tồn tại trong cùng tệp XML, `earlier_ok = True`.
  - **Tương thích 100% Sequence (Overview + mọi biểu đồ con) ↔ Unified VOPC và quy tắc Reply/Self-Call:** `bad_rep = 0`, `miss_cls = 0`, `miss_op = 0`, `miss_lnk = 0` trên cả 11 UC.

### Bảng 11 tệp XML đã tách khung `ref` và xác minh SHA-256 trên Drive (19/12/2026 08:38 UTC+7)

| Tệp XML | Phụ trách | Tổng quan (`ref`) & Biểu đồ con thêm mới | Thông điệp bảo toàn | Drive ID | SHA-256 (xác minh tải ngược) |
| --- | --- | --- | :---: | --- | --- |
| `2.2.xml` | Nguyễn Tuấn Lâm | `Hinh_2_2_4a` (`3 ref`) + `4a_1` (tìm kiếm), `4a_2` (chi tiết), `4a_3` (tải tệp) | `62/62` | `1psL0f0qGOLvbaltP-_F2eyM_PaillMLN` | `91b9950447bd8f762fac827b698dff4ba81aae36d0d9f372dba08a212be8a20a` |
| `2.3.xml` | Nguyễn Mạnh Cường | `Hinh_2_3_5a` (`2 ref`) + `5a_1` (mở & đồng bộ), `5a_2` (cập nhật & CV) | `39/39` | `1cNoO7Z2KiyDhYA6aSgrvZV8mw6Txzqy5` | `2952ff8d064bf99e92f56d64ea40b2fc005d4bfaff1c7fa8f50db860132835b8` |
| `2.8.xml` | Nguyễn Mạnh Cường | `Hinh_2_8_5a` (`2 ref`) + `5a_1` (Approve), `5a_2` (Reject) | `66/66` | `15jJ7oHk5uWZjzdd0HVm0OXeJp7sEVpAE` | `304959bab4ad84b3f6377cdd38b35b88b9b25abdfed7e680d2d4792a7dc63bfb` |
| `2.9.xml` | Hoàng Xuân Lực | `Hinh_2_9_5a` (`3 ref`) + `5a_1` (tải tệp), `5a_2` (chấm điểm), `5a_3` (nhắc hạn) | `49/49` | `1FF6krZmqFYtpr3rj_MTWMmh37K1pWIO0` | `1e7ecdc8ce23dcca391b27dace8637815c7bb8f48cc954feee294b9dc605e5c2` |
| `2.10.xml` | Tạ Duy Anh | `Hinh_2_10_5a` (`2 ref`) + `5a_1` (Approve), `5a_2` (Reject) | `47/47` | `1fjbfn36dbmevAeqgjKwbcfbhwNUfX8mr` | `a41ce4580e65b873c6ad6651e31f8336faab191073a6478125c1faa2dc66aafb` |
| `2.11.xml` | Tạ Duy Anh | `Hinh_2_11_5a` (`2 ref`) + `5a_1` (tải báo cáo), `5a_2` (chấm nghiệm thu) | `54/54` | `1fb4HY0QbOt-V6LE461qcr7vvTSe_yaJJ` | `6d503f00ae02162d0e60cb8b20d5d1f9748701902149ced1eb318234d2f61ce9` |
| `2.12.xml` | Tạ Duy Anh | `Hinh_2_12_5a` (`2 ref`) + `5a_1` (tải minh chứng), `5a_2` (giải quyết phúc khảo) | `54/54` | `1MumMlO-clZOvP0roXc7nztADBlylMHYu` | `92166e83a0f82e8075a5fc5f38513e6ef3d58ab06a7e677c93dcf9e62706d307` |
| `2.15.xml` | Vũ Việt Dũng | `Hinh_2_15_6a` (`4 ref`) + `6a_1` (tạo ca), `6a_2` (hủy ca), `6a_3` (đóng & đồng bộ), `6a_4` (thử lại đồng bộ) | `74/74` | `1iD5AzAFC_eKyTxQHmeVbF052nM8KlrZM` | `a71b00ff4c664dda3655d08e09acca8dd865fd413fc5619dee61c5bccdbefca6` |
| `2.16.xml` | Hoàng Xuân Lực | `Hinh_2_16_5a` (`2 ref`) + `5a_1` (xem lịch biểu), `5a_2` (đặt lịch) | `55/55` | `1hxDd1ZdW2ldHA2DCkispXomCab9PYE-p` | `760790bbd9e49ef56d6ad1d535c2fc5a1bceee7d4271655770e275c0ed72c2f1` |
| `2.18.xml` | Hoàng Xuân Lực | `Hinh_2_18_5a` (`3 ref`) + `5a_1` (Confirm), `5a_2` (Reject), `5a_3` (Cancel) | `62/62` | `1335TJUz-CphCXmnc1iSXlOR5EPUx5a1Y` | `08028af2ad9d8f55288e24f102e9edc51f840a5c82a5ad69553f76d76554904c` |
| `2.19.xml` | Vũ Việt Dũng | `Hinh_2_19_5a` (`3 ref`) + `5a_1` (đổi vai trò), `5a_2` (khóa TK), `5a_3` (mở khóa TK) | `66/66` | `1RFrScmMD8wnLmnuTb4_4epRQENZoyGAf` | `6d713aa0bd04e93586a09559c950ecd05ff6347f85f72024e34c932266e0a984` |

## 11. Tách bổ sung UC 2.4 (`2.4.xml`) theo phương án 1A và thu gọn bề ngang phục vụ bảo vệ (19/12/2026 08:52 UTC+7)

- **Lý do:** `UC 2.4` (*Đăng ký đề tài*) là ca sử dụng trọng tâm bảo vệ trước giảng viên; bản nguyên khối `Hinh_2_4_5a` trước đó rộng `3.398 × 1.700 px` (10 lifeline, khoảng trống giãn tới `796 px` và `485 px`, lồng 2 tầng `alt`), khiến ảnh xuất tay chèn vào Word/Slide bị rất nhỏ và vỡ chữ.
- **Thay đổi trên `2.4.xml` (Drive ID `1qtaP1NIR7_PsORcHAFFDln_MSNVedW2J`):**
  1. **Tách `Hinh_2_4_5a` theo phương án 1A:**
     - **`Hinh_2_4_5a` (Overview, `1.872 × 880 px`, 7 lifeline, 15 thông điệp):** Giữ trọn luồng vào từ `Student` đến `:ResearchTopicDB` cùng cơ chế xác thực phiên và chống gửi lặp `Idempotency-Key` (`200 replay` / `409 mismatch`), đặt 01 khung `ref` (`InteractionOccurrence`) trỏ tới **`Hinh_2_4_5a_1`** trong nhánh `[New registration]`, kết thúc bằng `displayRegistrationOutcome()` → `registrationOutcomeView`.
     - **`Hinh_2_4_5a_1` (Biểu đồ con, `1.824 × 1.060 px`, 7 lifeline, 19 thông điệp):** Bao trọn nhánh giao dịch đăng ký mới (khóa bi quan `lockedShift`/`lockedTopic`, kiểm tra `alreadyApproved`, chụp `profileSnapshot` từ `UserDB`, một khung `alt` đơn cấp cho `201 Created` + `INotificationSystem` + `IAuditLogSystem` / `409 Conflict` / `422 Unprocessable Entity`).
     - **`Hinh_2_4_5b` (Unified VOPC):** Giữ nguyên duy nhất một VOPC hợp nhất.
  2. **Thu gọn bề ngang & ngắt dòng nhãn:** Kéo gọn khoảng cách giữa các lifeline (loại khoảng trống `796 px` / `485 px`) và ngắt dòng 2 hàng cho 08 nhãn thông điệp dài, giảm bề ngang từ `3.398 px` xuống `~1.824–1.872 px`.
- **Cập nhật đồng bộ tài liệu (tổng `216 → 217` sơ đồ; 12 UC tách `ref` với 29 biểu đồ con; Nguyễn Mạnh Cường `37` sơ đồ):**
  - `2.4.xml` (Drive ID `1qtaP1NIR7_PsORcHAFFDln_MSNVedW2J`): SHA-256 xác minh tải ngược `14a01d2f29a37d1e71fa4a0237680389115ea8a7f343914857d51c982a0a3b1c`.
  - Bản mẫu Word RUP 2.3 (`Thiết kế ca sử dụng (Bản mẫu RUP - 19 UC).docx`, Drive ID `1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS`): bổ sung hướng dẫn & chỗ giữ chỗ `Hình 2.4.5a.1`, cập nhật Mục 1.3 (12 UC / 29 biểu đồ con, lưu ý xuất PNG 200%–300% hoặc SVG); SHA-256 xác minh tải ngược `546e1d6e9a308e7c36593b0954a3d363170da2113bc5dc0f5300202bec46384c`.
  - Hồ sơ phân công [`docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md`](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md): cập nhật `217` sơ đồ và mục `4.1` của Nguyễn Mạnh Cường.
- **Kết quả kiểm chứng `2.4.xml`:** `11` sơ đồ, `1/1` khung `ref` hợp lệ, bảo toàn tuyệt đối **`34/34` thông điệp** (`15` Overview + `19` biểu đồ con, `miss_msg = 0`, `extra_msg = 0`), `dups = 0`, `broken = 0`, `bad_rep = 0`, `miss_cls = 0`, `miss_op = 0`, `miss_lnk = 0`, `earlier_ok = True`; không ảnh hưởng mã nguồn `nckh-demo`.

## 12. Chỉnh bốn XML UC 2.5, 2.9, 2.16, 2.18 để xuất hình chèn Google Docs (19/12/2026 UTC+7, Hoàng Xuân Lực)

Phạm vi: bốn tệp XML do Visual Paradigm xuất, tải từ Drive về máy. Mọi kiểm tra dựa trên nội dung XML, không dựa trên ảnh. Bản đã chỉnh nằm ở `docs/ucd-{2.5,2.9,2.16,2.18}/xml/`, ảnh xuất từ chính các XML đó nằm ở `docs/ucd-{2.5,2.9,2.16,2.18}/png-xml/`. Mã nguồn `nckh-demo` giữ nguyên. Bản trên Drive chưa được thay: các tệp Drive chỉ đọc đối với công cụ của tôi, cần người có quyền tải bản mới lên.

### 12.1. Thay đổi nội dung (ghi vào XML)

| UC | Hình | Sửa | Lý do |
| --- | --- | --- | --- |
| 2.5 | 1a đến 5a | Nối lại 9 tên phương thức bị ngắt dòng giữa chừng, ví dụ `submitProgress` xuống dòng `Report` thành `submitProgressReport`; chỉ còn ngắt dòng trước dấu `(` hoặc giữa các tham số | Tên định danh bị tách đôi trong tên thông điệp, trái cách ngắt dòng "giữ nguyên cả tham số" đã chốt ở các hình 2.3, 2.4, 2.8 |
| 2.5 | 4a, 5a | Mũi tên trả về `SubmissionReceipt(id, created)` đổi thành `submissionReceipt {id, created}` | Quy tắc Reply: nhãn trả về chỉ mang dữ liệu, không có dạng gọi phương thức |
| 2.5 | 5a | `1.1.2: submit(topicId, dto, multipartFile)` thành `submit(topicId, dto, multipartFile, idempotencyKey)` | `submit` trên VOPC 5b có 4 tham số (`topic`, `data`, `file`, `key`), và `idempotencyKey` được truyền tiếp xuống `findReportByIdempotencyKey` ở `1.1.2.1.4` |
| 2.9 | 2a | `1.1: doFilterInternal(cookieToken)` thành `doFilterInternal(request, response, chain)` | Khớp chữ ký trên VOPC 2b và cách vẽ ở UC 2.16 |
| 2.18 | 2a | `1.1: doFilterInternal(cookieToken, csrfToken)` thành `doFilterInternal(request, response, chain)` | Như trên |
| 2.16 | 1a đến 5a_2 | Nối lại 16 tên phương thức bị ngắt dòng giữa chừng, ví dụ `getLecturerSchedule` xuống dòng `Note` | Như UC 2.5 |

### 12.2. Thay đổi bố cục (không đổi ngữ nghĩa)

- `Hinh_2_9_5a`, `Hinh_2_16_5a`, `Hinh_2_18_5a` (tổng quan có `ref`): kéo gọn khoảng cách đường đời bằng cách nhân khoảng cách với 0,6, nhưng không nhỏ hơn bề rộng khung tên. Khung `alt`, `opt`, `ref` và tọa độ thông điệp dịch theo cùng một phép ánh xạ.
- `Hinh_2_5_5b`, `Hinh_2_9_5b`, `Hinh_2_16_5b`, `Hinh_2_18_5b` (VOPC hợp nhất): xếp lại theo tầng (Form, SecurityFilterChain và SessionTokenStore, Controller, Manager/Coordinator, DB và giao diện hệ thống con, thực thể), nét nối đi thẳng giữa hai lớp. Tập lớp, thao tác và quan hệ giữ nguyên. Cách này bỏ nét vòng qua `SessionTokenStore` và nhãn `dispatches` lệch chỗ ở bản cũ.
- UC 2.5 và 2.16 (`Hinh_2_5_1a` đến `5a`, `Hinh_2_16_1a` đến `5a_2`): mở rộng khung tên đường đời, giữ nguyên tâm đường đời, để tên lớp dài ít bị ngắt dòng.

### 12.3. Kết quả kiểm chứng trên XML

| UC | Sơ đồ | Thông điệp trước và sau | Khung `ref` | Quy tắc Reply, tên phương thức, quan hệ gọi trên VOPC |
| --- | :---: | :---: | :---: | --- |
| 2.5 | 10 | 109 và 109 | 0 | không còn lỗi |
| 2.9 | 13 | 108 và 108 | 3 | không còn lỗi |
| 2.16 | 12 | 137 và 137 | 2 | không còn lỗi |
| 2.18 | 13 | 105 và 105 | 3 | không còn lỗi |

- Đối chiếu thông điệp bỏ qua khoảng trắng: chỉ các nhãn ở 12.1 khác. Số sơ đồ, số `ref` và tập ID không đổi.
- Kiểm tra tự viết: mọi đường đời không phải Actor có lớp trên VOPC cùng bước (bước 5: VOPC hợp nhất); mọi thao tác được gọi có trên lớp đích đúng số tham số; mọi chiều gọi giữa hai lớp có quan hệ trên VOPC; mũi tên trả về không mang tên phương thức (trừ nhãn `HTTP …`, đúng với hình 2.4). Lời gọi phản thân của Form ở nhiều hình không có số thứ tự, giống hình 2.4.5a; giữ nguyên.
- Nhập XML bằng `ImportXML` của Visual Paradigm CE 18.1 và xuất ảnh bằng `ExportDiagramImage`: 10, 13, 12 và 13 ảnh PNG, đủ số sơ đồ.

### 12.4. SHA-256

| Tệp | Bản gốc trên Drive | Bản đã chỉnh trong repo |
| --- | --- | --- |
| `2.5.xml` (Drive ID `1hvNQjTOrdQQ67Xo9sgc2h0e9OK3WER5X`) | `3a2b8e8e915f754f1bf9786c01ffcd241ff78781ab0c2c10ddb0e499b679ef29` | `ab32d54a8ffac540618c31d88116664a2c9ac2d9222b8d17a52d32fa55b9d32b` |
| `2.9.xml` (Drive ID `1FF6krZmqFYtpr3rj_MTWMmh37K1pWIO0`) | `1e7ecdc8ce23dcca391b27dace8637815c7bb8f48cc954feee294b9dc605e5c2` | `d0978fa0301bdd701491678fe6b9e1cf53ee72680aaea57ed7a15ed43ed974ca` |
| `2.16.xml` (Drive ID `1hxDd1ZdW2ldHA2DCkispXomCab9PYE-p`) | `760790bbd9e49ef56d6ad1d535c2fc5a1bceee7d4271655770e275c0ed72c2f1` | `735222edd5f6158c69638e696c41b5e7b9976a5e369601c7e9b0629baac8f841` |
| `2.18.xml` (Drive ID `1335TJUz-CphCXmnc1iSXlOR5EPUx5a1Y`) | `08028af2ad9d8f55288e24f102e9edc51f840a5c82a5ad69553f76d76554904c` | `dc1c44b27c567922464e5736ccb8abe6ebf673b49b42c23b231d39574934c472` |

### 12.5. Ảnh hưởng tới phần khác

- `SecurityFilterChain.doFilterInternal(request, response, chain)` dùng chung nhiều UC. Ở UC 2.9 và 2.18 nhãn thông điệp đã đổi theo chữ ký này; UC khác có lời gọi `doFilterInternal` với danh sách tham số khác cần rà lại.
- Tên thao tác trên VOPC hợp nhất của bốn UC này khác bảng bàn giao [`BAN-GIAO-LOP-PHUONG-THUC-UC-2.5-2.9-2.16-2.18.md`](../docs/BAN-GIAO-LOP-PHUONG-THUC-UC-2.5-2.9-2.16-2.18.md) (dựng từ bản plugin cũ), ví dụ controller UC 2.9 dùng `tracking`, `download`, `evaluate`, `remind`, UC 2.5 dùng `submit`. Phần 3 (Hình 3.1, 3.2, Bảng 3.1 đến 3.3) cần lấy từ XML mới.

### 12.6. Chèn bốn mục vào Google Docs (19/12/2026 UTC+7, Hoàng Xuân Lực)

- Chèn mục 2.5 (sau 2.4, trước 2.8) và các mục 2.9, 2.16, 2.18 (trước "3. Hợp nhất mô hình thiết kế") theo khuôn mục 2.4: tiêu đề, tác nhân chính, mục tiêu, Bảng 2.X (ánh xạ phần tử), bảng cơ chế áp dụng, năm mục con X.1 đến X.5, luồng chính, luồng thay thế và ngoại lệ.
- Ảnh lấy từ `docs/ucd-<uc>/png-xml/` (đã xuất từ XML ở 12.3): 10, 13, 12 và 13 ảnh, rộng 468 pt như hình 2.4. Hình tích hợp đầy đủ của 2.9, 2.16 và 2.18 kèm các hình chi tiết `5a.n` tách theo khung `ref`.
- Cột "Phần tử phân tích" lấy từ Log 04. Dòng "Chưa có ở mức phân tích" là phần tử thiết kế mới (bảo mật, lưu trữ tệp, lập lịch nền). Cột "Vai trò" của bảng cơ chế do người chèn tự đối chiếu, cần nhóm kiểm lại với tài liệu cơ chế thiết kế.
- Chỉ thêm nội dung vào Docs, không đổi XML nên SHA-256 ở 12.4 giữ nguyên. Bản XML đã chỉnh cần tải lên Drive thay bản gốc.

### 12.7. Sửa bảng trên Google Docs và trích danh sách lớp (19/12/2026 UTC+7, Hoàng Xuân Lực)

- Lịch sử sửa đổi: điền bốn dòng cho UC 2.5, 2.9, 2.16, 2.18 (phiên bản 1.5), xóa hai dòng trống.
- Bảng cơ chế của bốn mục: đổi tên cơ chế theo tài liệu cơ chế thiết kế (mục 2.1, 2.4), sửa cột "Vai trò trong ca sử dụng"; thêm dòng "Tiến trình chạy ngầm" cho UC 2.18. Dòng này thay ghi chú "cần nhóm kiểm lại" ở 12.6.
- Thêm `docs/LOP-THAO-TAC-UC-2.5-2.9-2.16-2.18.md` (kèm đối chiếu Hình 3.1) và `docs/VIEC-CAN-BAO-NHOM-UC-2.5-2.9-2.16-2.18.md`. Không sửa phần của người khác.
- Không đổi XML hay hình nên SHA-256 ở 12.4 giữ nguyên. Kiểm chứng: đọc lại Docs sau khi sửa; kích thước bốn XML trên Drive khớp bản trong repo (không so SHA-256).

### 12.8. Đồng bộ trình bày, sửa nhãn đè đường và khớp VOPC với tuần tự (19/12/2026 UTC+7, Hoàng Xuân Lực)

Thay đổi nội dung (ghi vào XML):

- UC 2.9 và 2.18: thêm luồng xem danh sách vào các hình 1a, 3a, 4a, 5a (`viewReportList`, `viewPendingAppointments`), vì VOPC có thao tác đọc danh sách mà tuần tự chưa gọi. UC 2.5 hình 5a thêm luồng tải ngữ cảnh trước khi nộp. Số thứ tự thông điệp phía sau tăng theo, kể cả hình chi tiết `5a.n`.
- VOPC từng bước chỉ còn thao tác được gọi trong tuần tự cùng cặp (`a`/`b`). Thao tác `viewReportList` ở VOPC 2.9_3b có đủ tham số `topicId`.
- Mỗi VOPC dùng bản lớp riêng để việc bỏ thao tác ở bước này không làm mất thao tác ở bước khác.

Thay đổi bố cục (không đổi ngữ nghĩa): VOPC xếp lại theo tầng Form, bảo mật, API, điều phối, lưu trữ, thực thể; Form tô vàng như hình mẫu; tên gói hiện đủ đường dẫn; cỡ chữ lớp và lifeline 14, nhãn thông điệp 11. Tuần tự: giãn lifeline theo độ dài nhãn, nhãn nằm trên mũi tên, viền khung không cắt ngang nhãn, khung `ref` có tên, ghi chú hiện đủ chữ. Nguyên nhân chữ to trên Docs là ảnh hẹp bị phóng ra 468 pt; khi chèn lại dùng rộng = min(468, px x 0,5) pt, cao tối đa 600 pt.

Kiểm chứng trên XML: mọi lifeline có lớp trên VOPC cùng cặp, mọi lời gọi có liên kết đúng chiều, mũi tên trả về không ghi tên hàm, thao tác trên VOPC đều được gọi (hàm của ApiController được gọi qua nhãn HTTP). Cả bốn XML nhập và xuất được bằng Visual Paradigm CE 18.1.

| Tệp | SHA-256 trước | SHA-256 sau |
| --- | --- | --- |
| `2.5.xml` | `ab32d54a8ffac540618c31d88116664a2c9ac2d9222b8d17a52d32fa55b9d32b` | `6991d878717a2e275f7a76d158e2e0963f68583e97aa1793ec4d3a54e8c45d53` |
| `2.9.xml` | `d0978fa0301bdd701491678fe6b9e1cf53ee72680aaea57ed7a15ed43ed974ca` | `9848a9cf0aa3bdaa8ed5e8959513a261a88dd18fc5886700a49f65db6e9731bb` |
| `2.16.xml` | `735222edd5f6158c69638e696c41b5e7b9976a5e369601c7e9b0629baac8f841` | `78a80947a3e554a6a63a98366433655368613edeb1e894b0b9ae7fad61cd28af` |
| `2.18.xml` | `dc1c44b27c567922464e5736ccb8abe6ebf673b49b42c23b231d39574934c472` | `f0081da236116ecc8390ddd2848c262b412cf36cdacbb343113b419416c912d2` |

Ảnh hưởng tới phần khác: danh sách thao tác ở `docs/LOP-THAO-TAC-UC-2.5-2.9-2.16-2.18.md` đã cập nhật (Phần 3 lấy theo bản này). Bốn XML trên Drive cần tải lại.

### 12.9. Thay hình trên Google Docs (19/12/2026 UTC+7, Hoàng Xuân Lực)

- Thay 48 hình của mục 2.5, 2.9, 2.16, 2.18 bằng bản xuất ở 12.8 (commit `76c7302`), kích thước theo quy tắc ở 12.8.
- Bổ sung luồng xem danh sách vào chữ: Luồng chính mục 2.9.5 và 2.18.5, đoạn mô tả 2.9.4 và 2.18.4.
- Kiểm chứng: đọc lại Docs thấy đủ 48 hình đúng tên tệp và bốn câu đã đổi; chưa xem trực quan trang đã dàn.

### 12.10. Chuyển chữ trong hình sang tiếng Anh, sửa nhãn lời gọi phản thân (19/12/2026 UTC+7, Hoàng Xuân Lực)

- Ghi chú, điều kiện khung `alt`/`opt` và tên khung `ref` trong bốn XML chuyển từ tiếng Việt sang tiếng Anh. Một số ghi chú rút gọn để không đè nhãn. Phần documentation không hiện trên hình giữ nguyên tiếng Việt.
- Nhãn dài của lời gọi phản thân được đặt đủ bề rộng để không đè lên mũi tên vòng.
- 23 hình xuất lại và thay trên Google Docs. Chữ trong Docs không đổi.
- Kiểm chứng: quét XML không còn chữ Việt ở ghi chú, điều kiện, tên khung; kiểm tra lại VOPC và tuần tự đạt; xem mẫu các hình xuất ra.

| Tệp | SHA-256 |
| --- | --- |
| `2.5.xml` | `a374e2101a842bd95645787e3f5febd4ae2d78655a14372fbe1c055ada0fe7a5` |
| `2.9.xml` | `064904f1dc45e0bd968e8e5b31e3a80735e64cfec78b017f72929fc3f08db945` |
| `2.16.xml` | `3cca15a9fc97f39b5d60fbee3e79cceeb2b80cd98ab24a8e276b14f6686a52b6` |
| `2.18.xml` | `9578722d978a0b7d2b0feeb654c5d4bfa68a7b4d51b01cba6f380668a645c34a` |

## 12.11. Bổ sung lớp còn thiếu vào Hình 3.1 (20/12/2026 UTC+7)

- **Lý do:** bình luận trên Mục 3.1 của tài liệu Thiết kế ca sử dụng (thiếu `StaffProfile`, `ApiExceptionHandler`, `SecurityIntrusionRecorder`, chưa có lớp Form); trưởng nhóm đồng ý sửa.
- **Thay đổi:** thêm 19 lớp `*Form` vào gói `Presentation`, `ApiExceptionHandler` vào `Application::Web API`, `SecurityIntrusionRecorder` vào `Middleware::Security Framework`, `StaffProfile` vào `Business Services::Domain`. Số lớp/giao diện 53 → 75. Mục này thay quyết định gom lớp Form ở Mục 9. 9 liên kết và các thao tác giao diện giữ nguyên; thao tác vẫn nằm trong mô hình, chỉ ẩn trên hình.
- **Tệp:** `docs/mo-hinh-3.1/3.1.xml`, `docs/mo-hinh-3.1/Hinh_3_1.png`; thay Hình 3.1 trên Google Docs. SHA-256 XML: `37936ec6ccda31b615bd8a92641027a3f7b9aed43964333f17e23cad67b779c6`. Tệp `3.1.xml` trên Drive chưa được thay.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. `SecurityIntrusionRecorder` dùng `IAuditLogSystem`, nhưng `3.2.xml` chưa có phụ thuộc từ `Security Framework` sang `ExternalSystemInterfaces`.
- **Kiểm chứng trên XML:** không mất lớp cũ, mọi lớp đều có hình, không có tham chiếu hỏng; xuất ảnh bằng Visual Paradigm CE 18.1 và xem lại, không có nhãn đè hộp.

## 12.12. Thu gọn bố cục Hình 2.5.1b (22/12/2026 UTC+7)

- **Lý do:** hình rộng khoảng 2.160 px nên chữ rất nhỏ khi đặt lên trang A4.
- **Thay đổi:** xếp `ProgressReport` ngay dưới `ReportTrackingManager`, chuyển ba giao diện hệ thống con xuống dưới; bề ngang còn khoảng 945 px. Lớp, thao tác, thuộc tính và quan hệ giữ nguyên.
- **Tệp:** `docs/ucd-2.5/xml/2.5.xml` (chỉ đổi tọa độ của biểu đồ `Hinh_2_5_1b`), `docs/ucd-2.5/png-xml/Hinh_2_5_1b.png`; thay hình trên Google Docs. Bản `2.5.xml` trên Drive cần tải lại.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.
- **Kiểm chứng:** xuất lại bằng Visual Paradigm CE 18.1 và xem ảnh, không có đường cắt nhau hay nhãn đè hộp.

## 12.13. Thu gọn bố cục Hình 2.5.2b (22/12/2026 UTC+7)

- **Lý do:** hình rộng khoảng 2.000 px nên chữ rất nhỏ khi đặt lên trang A4.
- **Thay đổi:** xếp luồng chính theo chiều dọc, đặt hai giao diện hệ thống con ở hàng cuối; bề ngang còn khoảng 990 px. Lớp, thao tác và quan hệ giữ nguyên.
- **Tệp:** `docs/ucd-2.5/xml/2.5.xml` (chỉ đổi tọa độ của biểu đồ `Hinh_2_5_2b`), `docs/ucd-2.5/png-xml/Hinh_2_5_2b.png`; thay hình trên Google Docs. Bản `2.5.xml` trên Drive cần tải lại.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.
- **Kiểm chứng:** xuất lại bằng Visual Paradigm CE 18.1 và xem ảnh, không có đường cắt nhau hay nhãn đè hộp.

## 12.14. Tách Hình 2.5.5a bằng khung `ref` (22/12/2026 UTC+7)

- **Lý do:** biểu đồ tuần tự tích hợp đầy đủ của UC 2.5 quá dày (53 thông điệp) nên khó đọc trên trang A4.
- **Thay đổi:** `Hinh_2_5_5a` thành biểu đồ tổng quan (12 thông điệp, giữ khung `alt`); thêm `Hinh_2_5_5a_1` mở biểu mẫu (11), `Hinh_2_5_5a_2` từ chối sinh viên không thuộc đề tài (5), `Hinh_2_5_5a_3` kiểm tra điều kiện nộp (10), `Hinh_2_5_5a_4` tải tệp và lưu báo cáo (15). Giữ nguyên số thứ tự thông điệp. VOPC `Hinh_2_5_5b` không đổi. Mục này thay quy ước ở Mục 10 rằng UC 2.5 giữ một biểu đồ tuần tự; số sơ đồ của UC 2.5 tăng 4.
- **Tệp:** `docs/ucd-2.5/xml/2.5.xml`, `docs/ucd-2.5/png-xml/Hinh_2_5_5a*.png`; thêm hình và chú thích trên Google Docs. Bản `2.5.xml` trên Drive cần tải lại.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.
- **Kiểm chứng:** tập tên thông điệp của 5 biểu đồ khớp 53/53 với biểu đồ cũ; không trùng ID, không có tham chiếu hỏng; xuất bằng Visual Paradigm CE 18.1 và xem cả 5 ảnh.

## 12.15. Tách riêng đường quan hệ ở Hình 2.5.3b (22/12/2026 UTC+7)

- **Lý do:** các quan hệ xuất phát chung một đoạn nên nhìn như một đường tách thành nhiều mũi tên.
- **Thay đổi:** mỗi quan hệ có điểm đi và đường riêng; bố cục thu gọn. Lớp, thao tác và quan hệ giữ nguyên.
- **Tệp:** `docs/ucd-2.5/xml/2.5.xml` (chỉ đổi tọa độ của `Hinh_2_5_3b`), `docs/ucd-2.5/png-xml/Hinh_2_5_3b.png`; thay hình trên Google Docs. Bản `2.5.xml` trên Drive cần tải lại.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.
- **Kiểm chứng:** xuất bằng Visual Paradigm CE 18.1 và xem ảnh; không còn đoạn đường chồng nhau.

## 12.16. Tách đường quan hệ ở Hình 2.5.5b, 2.16.2b, 2.16.5b (22/12/2026 UTC+7)

- **Lý do:** một số quan hệ đi chung một đoạn nên nhìn như một đường tách thành nhiều mũi tên; vài nhãn che đường quan hệ.
- **Thay đổi:** đổi tọa độ đường quan hệ để không còn đoạn chồng nhau; đưa nhãn `exception handled by` (2.5.5b, 2.16.5b) và `reportFile` (2.5.5b) lên trên đường. Lớp, thao tác và quan hệ giữ nguyên.
- **Tệp:** `docs/ucd-2.5/xml/2.5.xml`, `docs/ucd-2.16/xml/2.16.xml` và ba ảnh trong `png-xml/`; thay hình trên Google Docs. Hai XML trên Drive cần tải lại.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.
- **Kiểm chứng:** dò tọa độ trong XML của UC 2.5, 2.9, 2.16, 2.18 không còn đoạn đường chồng nhau; xuất bằng Visual Paradigm CE 18.1 và xem cả ba ảnh.

### 12.17. Sửa lỗi trình bày ở UC 2.5, 2.9, 2.16, 2.18 (22/12/2026 UTC+7)

- **Thay đổi:**
  - Chuyển thông điệp trả về `lecturerScheduleView` từ Hình 2.16.5a.2 sang cuối Hình 2.16.5a.1 (bị đặt nhầm khi tách hình). Số thông điệp của 2.16.5a.1 tăng 1, của 2.16.5a.2 giảm 1; tổng số thông điệp mỗi UC không đổi.
  - Khung `alt` lồng nhau ở 2.16.5a.2 và 2.18.5a.1–5a.3 được thụt vào so với khung ngoài.
  - Nhãn thông điệp được đặt vào giữa hai đường sống ở hai đầu mũi tên.
  - Hình 2.9.5b: giãn lớp `ResearchTopic` sang phải, đặt lại bản số để không đè viền.
- **Tệp:** `docs/ucd-{2.5,2.9,2.16,2.18}/xml/*.xml` và 25 ảnh trong `png-xml/` (2.9.4a, 2.18.5a đổi XML nhưng ảnh xuất ra y nguyên).
- **Ảnh hưởng vận hành:** không (chỉ sơ đồ).
- **Kiểm chứng:** so tên connector trước/sau theo từng UC, khớp 161/167/176/158; đã mở xem các ảnh xuất lại.

### 12.18. Sửa nội dung sai so với mã nguồn ở UC 2.5, 2.9, 2.18 (22/12/2026 UTC+7)

- **Thay đổi:**
  - 2.9.5a.1: kiểm quyền trước khi gọi `retrieveAttachment`; thêm khung `alt` ngoài (403 / được phép), khung trong (200 / 404). Thêm 2 thông điệp `error403Forbidden`, `HTTP 403 Forbidden`.
  - 2.18.5a.1: lịch quá giờ trả `HTTP 409 Conflict` (trước ghi 422).
  - 2.9.4a, 2.9.5a: `GET /tracking` không nhận `topicId`, nên truyền `null` vào `getReportsBySupervisor` (2.9.5a cả `findReportsByTopic`). Chữ ký hàm không đổi.
  - 2.5.5a.1: `ReportContextDTO` thay cho `SubmissionContextDTO`.
- **Tệp:** `docs/ucd-{2.5,2.9,2.18}/xml/*.xml` và 5 ảnh trong `png-xml/`.
- **Ảnh hưởng vận hành:** không (chỉ sơ đồ).
- **Kiểm chứng:** đối chiếu `ReportTrackingManager`, `AppointmentCoordinator`, `ProgressReportApiController`; kiểm thành viên khung trong XML, không trùng id; đã xem 5 ảnh.

### 12.19. Đánh số mũi tên phản thân, thu gọn hình và bổ sung nhánh còn thiếu ở UC 2.5, 2.9, 2.16, 2.18 (22/12/2026 UTC+7)

- **Thay đổi:**
  - Mọi mũi tên phản thân có số thứ tự; số các thông điệp đứng sau trong cùng nhánh dời theo.
  - Dàn lại sơ đồ tuần tự: rút khoảng cách dọc và ngang; đường sống và thanh kích hoạt kết thúc ngay sau thông điệp cuối; nhãn thông điệp nằm trong một khoảng giữa hai đường sống.
  - 2.5.3a: thêm `verifyStudentMembershipInTopic` (403). Lớp 2.5.3b thêm thao tác này.
  - 2.9.2a: từ chối tải tệp được ghi log qua `ApiExceptionHandler` → `SecurityIntrusionRecorder` → `recordRejectedLog`, thay cho `recordImmutableLog`. Lớp 2.9.2b thêm hai lớp và thao tác tương ứng.
  - 2.9.5a.2: thêm nhánh 409. 2.9.5a.3: thêm nhánh 403, 409 và ghi audit log.
  - 2.9.1b: kiểu điểm của `recordProcessEvaluation` đổi `BigDecimal` thành `float` cho khớp các hình khác (mã nguồn dùng `BigDecimal`).
  - 2.18.1a: tách nhánh hủy lịch, gọi `cancelAppointment`. Lớp 2.18.1b thêm thao tác này.
  - 2.18.5a.1–5a.3: thêm ghi audit log; 5a.2, 5a.3 thêm nhánh 403; `existsConfirmedOverlap` đủ bốn tham số. Lớp 2.18.5b thêm `IAuditLogSystem` và sửa chữ ký.
- **Tệp:** `docs/ucd-{2.5,2.9,2.16,2.18}/xml/*.xml` và 37 ảnh trong `png-xml/`; thay hình trên Google Docs. Bốn XML trên Drive cần tải lại.
- **Ảnh hưởng vận hành:** không (chỉ sơ đồ).
- **Kiểm chứng:** không trùng id, không thêm tham chiếu treo, mọi phản thân có số; xuất bằng Visual Paradigm CE 18.1 và xem ảnh.
- **Còn lại:** các nhánh 403 ở 2.9.5a.1, 2.9.5a.3, 2.18.5a.1–5a.3 chưa vẽ bước ghi log từ chối.

### 12.20. Sửa lỗi tìm thấy khi kiểm lại 52 hình ở UC 2.5, 2.9, 2.18 (22/12/2026 UTC+7)

- **Thay đổi:**
  - 2.5.5a, 2.5.5a.3: khóa đề tài (`findTopicByIdForUpdate`) trước khi kiểm tra thành viên, khớp mã nguồn và Hình 2.5.3a.
  - 2.9.5a.3: đặt lại ba điều kiện về đúng nhánh 403, 409 và thành công.
  - 2.9.1a: thêm ghi audit log khi gửi nhắc hạn. 2.18.1a: thêm ghi audit log cho xác nhận, từ chối, hủy; lớp 2.18.1b thêm `IAuditLogSystem`.
  - 2.9.3b thêm `getReportsBySupervisor`; 2.18.3b thêm `getPendingAppointments`.
  - 2.9.2b: bỏ `recordImmutableLog` và phụ thuộc `ReportTrackingManager` → `IAuditLogSystem`; `recordRejectedLog` trả về `void`; ghi đủ tên gói cho `ApiExceptionHandler`, `SecurityIntrusionRecorder`.
  - 2.18.5a: thêm đường sống `IAuditLogSystem`. 2.18.5a.1: nhãn không còn cắt ngang mũi tên. 2.18.5a.3: thêm điều kiện lịch đã quá giờ (409).
  - 2.18.1a, 2.18.1b, 2.18.5a.1, 2.18.5b: `scheduledAt` của `Appointment` đổi thành `startTime`, `endTime`, khớp UC 2.16 và mã nguồn. 2.18.5b: `existsConfirmedOverlap` dùng `DateTime`; ghi đủ tên gói cho `IAuditLogSystem`.
- **Tệp:** `docs/ucd-{2.5,2.9,2.18}/xml/*.xml` và 13 ảnh trong `png-xml/`; thay hình trên Google Docs. Ba XML trên Drive cần tải lại.
- **Ảnh hưởng vận hành:** không (chỉ sơ đồ).
- **Kiểm chứng:** không trùng id, không thêm tham chiếu treo, mọi thông điệp có thao tác tương ứng ở biểu đồ lớp; xuất bằng Visual Paradigm CE 18.1 và xem cả 13 ảnh.
- **Còn lại:** một số tài liệu (như baseline log 10, 10d) vẫn ghi `scheduledAt`.

### 12.21. Khóa tài khoản hai bên trước khi kiểm tra trùng lịch ở UC 2.18 (23/12/2026 UTC+7)

- **Lý do:** Mục 6.1(7) của Thiết kế lớp và `AppointmentCoordinator.lockParticipants` khóa tài khoản sinh viên và giảng viên theo thứ tự ID trước khi kiểm tra trùng lịch; `Hình 2.18.5a.1` còn thiếu bước này.
- **Thay đổi:**
  - `Hình 2.18.5a.1`: thêm `UserDB` với hai lời gọi `findByIdForUpdate(...)` trước `existsConfirmedOverlap(...)`, đánh lại số; đường sống không còn bị khung `alt` che.
  - `Hình 2.18.5b`: thêm lớp `UserDB` và phụ thuộc từ `AppointmentCoordinator`.
  - Google Docs: thay 02 ảnh; sửa dòng giao dịch của bảng cơ chế UC 2.18 và bước 3 của Mục `2.18.5`.
- **Tệp:** `docs/ucd-2.18/`. XML trên Drive **chưa** thay (SHA-256 bản mới `c3427acc85f07c0e25cfc26e6bc1ff1731343022350b0dd76105d85ecdb29b8c`).
- **Ảnh hưởng vận hành:** không (chỉ sơ đồ). Mã nguồn khóa tài khoản trước rồi mới khóa lịch hẹn; hình khóa lịch hẹn trước.
- **Kiểm chứng:** so XML trước và sau, `0` ID trùng, `0` tham chiếu treo mới; đọc lại Google Docs, số đoạn và số ảnh không đổi.

## 13. Bổ sung tệp Visual Paradigm, ảnh sơ đồ và XML UC 2.1, 2.2, 2.7, 2.17 (20/12/2026 22:50 UTC+7, Nguyễn Tuấn Lâm)

- **Phạm vi thay đổi:** Đưa bộ sản phẩm thiết kế ca sử dụng vào thư mục `docs/tuanlam/` và đẩy lên nhánh `lam` (tổng cộng 48 tệp hợp lệ; các tệp sao lưu tự động `*.vpp.bak_*` được `.gitignore` loại trừ):
  - **5 tệp dự án Visual Paradigm:** `docs/tuanlam/2_1.vpp`, `docs/tuanlam/2_2.vpp`, `docs/tuanlam/2_7.vpp`, `docs/tuanlam/2_17.vpp`, `docs/tuanlam/20-12.vpp`.
  - **41 ảnh sơ đồ `.jpg`:** UC 2.1 (`Hinh_2_1_1a.jpg`–`Hinh_2_1_5b.jpg`, 10 ảnh), UC 2.2 (`Hinh_2_2_1a.jpg`–`Hinh_2_2_4b.jpg` gồm `4a_1`–`4a_3`, 11 ảnh), UC 2.7 (`Hinh_2_7_1a.jpg`–`Hinh_2_7_5b.jpg`, 10 ảnh), UC 2.17 (`Hinh_2_17_1a.jpg`–`Hinh_2_17_5b.jpg`, 10 ảnh).
  - **2 tệp xuất/đóng gói bổ trợ:** `docs/tuanlam/project.xml`, `docs/tuanlam/data.zip`.
- **Ảnh hưởng kỹ thuật/vận hành:** Chỉ bổ sung tài liệu thiết kế và hình sơ đồ trong `docs/tuanlam/`; không thay đổi mã nguồn, cấu hình, thư viện hay migration của `nckh-demo`.
- **Kiểm chứng:** Kiểm tra `git status` xác nhận đủ 48 tệp hợp lệ trong `docs/tuanlam/` (0 tệp `*.vpp.bak_*`), đối chiếu `SHA-256` các tệp nguồn chính bên dưới, commit đúng tác giả `Nguyễn Tuấn Lâm <24020196@vnu.edu.vn>` và xác nhận nhánh `origin/lam` khớp commit local.

| Tệp | SHA-256 |
| --- | --- |
| `docs/tuanlam/2_1.vpp` | `e624c29a4b5d8ff3875c5591558be0b98156582c68f3543e669f448d50207e0b` |
| `docs/tuanlam/2_2.vpp` | `1ca147b083f950ee8390ca94d611b4f24a14f1e09890b3d75334cd3f1948ef3c` |
| `docs/tuanlam/2_7.vpp` | `b0c023eda2965587d0a0d835ec49ec6123a6f0076051fd08e79c83d8b71ae705` |
| `docs/tuanlam/2_17.vpp` | `e3efa9103f4095294511a2cc27a4306228c5a2b6ac537dc7cd0fdbfb380f2b9b` |
| `docs/tuanlam/20-12.vpp` | `262d8bcfddbb52537724476c20be2b0da5c80d41cdb846ae488f26c476288b1d` |
| `docs/tuanlam/project.xml` | `e6816f462a59d6407f4125e7373c3cd94e5e336bd2254bc83418f1428e998ccb` |
| `docs/tuanlam/data.zip` | `64680d6c8c20e39c83831dd047451eaf2411829c282a802ff7f861e7b0a4fbfb` |

## 14. Đánh giá bản chính thức Google Docs (`222` ảnh), đối chiếu XML/tài liệu/mã nguồn và chuẩn hóa định dạng (23/12/2026 00:50 UTC+7)

- **Phạm vi kiểm chứng:** Tải và rà soát toàn diện bản chính thức Google Docs [`Thiết kế ca sử dụng`](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0) (`222` ảnh nhúng, `40` bảng, `7` bình luận mở) đối chiếu trực tiếp với `21` tệp XML trên Drive (`diagrams-ucd-192-xml`, `217` sơ đồ), `4` tệp XML trong repo (`docs/ucd-{2.5,2.9,2.16,2.18}/xml/`), `Tài liệu về xác định các cơ chế thiết kế` (`1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA`), `Thiết kế hệ thống con` (`1y_h0qgCpfqhzdv-8QOUu_rOCV6CFlVI1gsAaqbkN24w`), `Thiết kế lớp` (`12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo`), `Thiết kế cơ sở dữ liệu` (`1TqlqReOlkPr-VcedfO4sBkV308Q-rm_H6sOfuNinxLs`), bộ `baseline-logs/` (`00`, `05`, `19`, `20`, `23`) và mã nguồn `nckh-demo` tại commit `c52e052`.
- **Thay đổi đã áp dụng trực tiếp lên Google Docs (`17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU`, chế độ an toàn theo vị trí, bảo toàn 100% ảnh và bình luận):**
  1. **Sửa chữ, chú thích và đồng bộ văn bản (`33` thao tác đợt 1):**
     - Sửa tiêu đề `1.Giới thiệu` → `1. Giới thiệu`, xóa dấu cách thừa trang bìa (`Đặng Đức Hạnh, Kiều Văn Tuyên`, `Thiết kế ca sử dụng - Nhóm 1`), bổ sung dấu chấm cuối `[4]`–`[5]` ở Mục `1.4` và 02 câu thiếu chấm ở UC `2.6.4` và `2.11.5`.
     - Sửa lỗi kép khoảng trắng tại UC `2.1.1`, `2.3.5`, `2.4.5`, `2.8.5`; bổ sung dấu hai chấm thống nhất `Tác nhân chính:` tại 05 UC (`2.3`, `2.6`, `2.10`, `2.11`, `2.12`); xóa dòng mẫu thừa `Phân tích ca sử dụng, Cơ chế thiết kế, XML 2.11` ở UC `2.11`.
     - Sửa tên phương thức cũ `processAuthenticatedRequest()` → `doFilterInternal()` tại UC `2.3.2` khớp `2.3.xml` và `cd_06`.
     - Xóa khoảng trắng căn giữa thủ công trước 04 chú thích (`Hình 2.6.1a`, `2.6.4a`, `2.11.4a`, `2.12.4a`); tách xuống dòng giữa ảnh và chú thích `Hình 2.18.5a.1`; bổ sung 02 chú thích bị thiếu (`Hình 2.11.5b`, `Hình 2.12.5a`).
     - Bổ sung đoạn mô tả đồng bộ 1-1 với `3.2.xml` và chú thích `Hình 3.2. Biểu đồ phụ thuộc gói và hệ thống con theo kiến trúc 4 tầng` tại Mục `3.2`.
  2. **Chuẩn hóa toàn bộ định dạng theo `gdocs-doc-formatting.md` (`3.717` yêu cầu API đợt 2):**
     - Gỡ kiểu `HEADING_1`/`HEADING_2` trên `8` đoạn rỗng/ngắt trang/chứa ảnh (`[23]`, `Hình 2.4.2a`, `[360]`, `[362]`, `[525]`, `Hình 2.10.3b`, `[708]`, `Hình 2.12.5b`); chuẩn hóa đồng nhất toàn bộ `123` Heading (`H1` Arial 20pt Bold `#0000FF`, `H2` Arial 16pt `#000000`, `H3` Arial 14pt `#434343`, bỏ override in nghiêng/in đậm lệch ở UC `2.6`/`2.10`/`2.11`/`2.12`).
     - Chuẩn hóa toàn bộ đoạn `NORMAL_TEXT` từ Mục 1 trở đi về Arial 13pt, căn đều `JUSTIFIED`, thụt đầu dòng `27 pt`, giãn dòng `1.15`, `avoidWidowAndOrphan`; sửa `Roboto Mono` ở `2.16.5` và cỡ `11 pt` sót.
     - Áp dụng in nghiêng (`italic`) cho **498** vị trí tên lớp/giao diện/DTO/DB và **86** vị trí lời gọi phương thức trong `NORMAL_TEXT`.
     - Chuẩn hóa toàn bộ `220` chú thích hình (`CENTER`, `italic`, `Arial 13pt`, thụt `0 pt`), `19` tiêu đề bảng `Bảng 2.X` (`keepWithNext`, `CENTER`, `italic`, thụt `0 pt`) và toàn bộ `39` bảng dữ liệu (`Lịch sử sửa đổi` + `38` bảng UC: tiêu đề `#a4c2f4` in đậm căn giữa, sửa `8` bảng màu cũ `#e9f0f8` của UC `2.6`/`2.10`/`2.11`/`2.12`, viền đen `0.5 pt`, nền thân trắng căn trái Arial).
- **Các tồn đọng cần thành viên xử lý bằng tay trên Visual Paradigm / bảng nội dung (không xóa ảnh tự động để tránh mất ngữ cảnh):**
  1. **UC 2.10 & 2.11 (Tạ Duy Anh):** `Hình 2.10.5a`, `2.10.5a.1`, `2.10.5a.2` đang dán nhầm sang Mục `2.11` (trước `2.11.1`); **thiếu hoàn toàn ảnh + chú thích `Hình 2.10.5b` (Unified VOPC)**.
  2. **Ảnh VOPC xuất bị lẫn lớp do dùng chung `.vpp` (Tạ Duy Anh):** `Hình 2.11.5b` (`EvaluationApiController` hiện phương thức `submitGradeAppeal`/`verifyAppealWindow7WorkingDays` của UC 2.6, `ResearchTopic` lặp 2 lần thay cho `ResearchTopicDB`) và `Hình 2.12.5b` (`IAuditLogSystem` dính `type: AttachmentType`, `INotificationSystem` dính thuộc tính `periodId`/`resultPublishDate` của `ResearchPeriod`, `ResearchTopic` dính `findTopicById`/`findReportsByTopic`); tệp `2.11.xml`/`2.12.xml` trên Drive không có lỗi này nên cần nhập mỗi XML vào dự án VP sạch riêng rồi xuất lại ảnh.
  3. **Đồng bộ XML ↔ Docs & quy chuẩn XML:** `2.5.xml` trên Drive/repo mới có `10` sơ đồ trong khi Docs đã tách `4` hình con `2.5.5a.1`–`2.5.5a.4` (và `2.5`/`2.9`/`2.16`/`2.18` trên Drive chưa khớp bản mới trong repo); `2.1.xml` còn 01 reply có dấu ngoặc `LoginOutcome(...)`; `2.4.xml` (`1`) và `2.15.xml` (`4`) còn nhãn tiếng Việt; `doFilterInternal` chưa thống nhất tham số giữa 2 nhóm XML (`cookieToken, csrfToken` vs `request, response, chain`).
  4. **Chuẩn hóa tên cơ chế & Lịch sử sửa đổi:** `18/19` bảng cơ chế chưa liệt kê `Phân tán` (`2.4.8`) và `15/19` UC còn dùng tên cơ chế tự đặt thay cho 8 tên chuẩn trong `Tài liệu về xác định các cơ chế thiết kế`; bảng `Lịch sử sửa đổi` còn 12 dòng trống của Lâm, Dũng, Duy Anh; UC `2.15` cần đổi `FacultyManagementAPI` về `IFacultyManagementSystem` / `FacultyApiClient`; `Hình 3.1` & `3.1.xml` hiện có 19/20 thao tác `I*System` (chưa phản ánh `INotificationSystem.sendDirectEmail` mới bổ sung ở SSD v2.5 cho UC 3.27 ngoài phạm vi 19 UC lõi).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay migration của `nckh-demo` (`56/56` tuyến API trong tài liệu khớp mã nguồn `c52e052`). Kiểm chứng lại AST bản chính thức Google Docs sau chỉnh sửa: bảo toàn đủ `222/222` ảnh và `7/7` bình luận mở; `0` font ngoài Arial, `0` cỡ chữ lệch trong `NORMAL_TEXT`, `0` Heading lỗi, `0` lỗi chú thích, `0` lỗi tiêu đề/màu bảng trên `39/39` bảng dữ liệu, `0` lỗi khoảng trắng kép/dấu câu/tên cũ `processAuthenticatedRequest()`, `498` lớp và `86/86` phương thức `()` trong văn bản thường đã in nghiêng.

## 15. Chuẩn hóa 19 bảng cơ chế, đổi `FacultyManagementAPI`, hoàn thiện `Lịch sử sửa đổi` và định vị chi tiết ảnh lỗi theo từng thành viên (23/12/2026 01:09 UTC+7)

- **Thay đổi đã áp dụng trực tiếp trên bản chính thức Google Docs (`17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU`, tab `t.0`):**
  1. **Chuẩn hóa toàn bộ 19 bảng `Cơ chế thiết kế áp dụng`:** Đưa toàn bộ cột `Cơ chế` của cả 19 UC (`2.1`–`2.19`) về đúng tập **08 tên cơ chế chuẩn** của *Tài liệu về xác định các cơ chế thiết kế* (`2.4.1`–`2.4.8`: `Bảo mật`, `Lưu trữ bền vững`, `Quản lý giao dịch và đồng thời`, `Giao tiếp`, `Tiến trình chạy ngầm`, `Giao tiếp hệ thống ngoài`, `Ghi nhật ký`, `Phân tán`) và bổ sung đầy đủ dòng **`Phân tán`** (`2.4.8`) ghi rõ hợp đồng biên HTTP/DTO cho cả 19/19 UC.
  2. **Chuẩn hóa `FacultyManagementAPI` (UC `2.15`):** Gỡ phần tử thừa `, FacultyManagementAPI` ở `Bảng 2.15` dòng `R6` (đã có `IFacultyManagementSystem` ở `R3` và `FacultyApiClient` ở `R6`) và đổi cụm `sang FacultyManagementAPI` ở đoạn mô tả `2.15.4` thành `tới hệ thống Quản lý Khoa`.
  3. **Hoàn thiện bảng `Lịch sử sửa đổi` (`30` hàng = tiêu đề + `29` mục):** Điền đủ `12` dòng trống của Nguyễn Tuấn Lâm (`R17`–`R20`: UC `2.1`, `2.2`, `2.7`, `2.17`), Vũ Việt Dũng (`R21`–`R24`: UC `2.13`, `2.14`, `2.15`, `2.19`), Tạ Duy Anh (`R25`–`R28`: UC `2.6`, `2.10`, `2.11`, `2.12`) và bổ sung dòng `R29` (`Nguyễn Mạnh Cường | 23/12/2026 | Rà soát toàn diện, chuẩn hóa định dạng, 19 bảng cơ chế, Mục 3.2 và đồng bộ tài liệu | 2.0`).
  4. **Định dạng đồng nhất 20 bảng vừa cập nhật (`796` yêu cầu API):** Tiêu đề `#a4c2f4` Arial 13pt in đậm căn giữa, thân nền trắng Arial 13pt không in đậm căn trái, thụt `0 pt`, viền đen `0.5 pt`.
- **Rà soát ảnh VOPC mở rộng cho cả 05 thành viên (phát hiện thêm 05 ảnh VOPC lẫn phương thức/tham số do xuất chung `.vpp`):**
  - **Tạ Duy Anh (`UC 2.10`, `2.11`, `2.12`):** `Hình 2.10.5a`/`5a.1`/`5a.2` dán nhầm sang Mục `2.11` và thiếu `Hình 2.10.5b`; các ảnh VOPC `Hình 2.11.1b`, `Hình 2.11.5b`, `Hình 2.12.1b`, `Hình 2.12.2b`, `Hình 2.12.5b` bị lẫn lớp/tham số giữa các UC.
  - **Nguyễn Tuấn Lâm (`UC 2.1`, `2.7`, `2.17`):** `Hình 2.7.5b` (`TopicCatalogApiController` dính `+updateSupervisedTopic` của UC `2.17`), `Hình 2.17.5b` (`TopicCatalogManager.getSupervisedTopics` dính tham số thừa `file : MultipartFile`), `Hình 2.1.4a` & `2.1.5a` (reply `LoginOutcome(...)`).
  - **Hoàng Xuân Lực (`UC 2.5`, `2.16`):** `Hình 2.5.5a` đè chữ `verifyStudentMembershipInTopic` và `2.5.xml` trên Drive/repo chưa đồng bộ 4 sơ đồ con `5a.1`–`5a.4` (cùng `2.9`/`2.16`/`2.18.xml` trên Drive chưa khớp repo); `Hình 2.16.5a` quá dẹt (`468 × 63.6 pt`).
  - **Vũ Việt Dũng (`UC 2.15`):** `Hình 2.15.4a` còn 4 nhãn tiếng Việt trong `2.15.xml` (`2.13.4b`, `2.14.4b`, `2.15.6b`, `2.19.5b` sạch).
  - **Nguyễn Mạnh Cường (`UC 2.4`):** `Hình 2.4.5a` còn 1 nhãn tiếng Việt `[Khóa Account trước]` trong `2.4.xml` (`2.3.5b`, `2.4.5b`, `2.8.5b` sạch).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn `nckh-demo`. Kiểm chứng lại AST bản chính thức Google Docs sau Pass 2: bảo toàn `222/222` ảnh và `7/7` bình luận mở; `0` chuỗi `FacultyManagementAPI` còn sót; `0` ô trống trên `30` hàng bảng `Lịch sử sửa đổi`; `19/19` bảng cơ chế dùng `100%` tên chuẩn (`0` tên ngoài bộ 8 cơ chế, `19/19` có dòng `Phân tán`).



## 16. Đánh giá bản cuối Google Docs (`223` ảnh, `25` bình luận) và đóng gói tệp XML sửa lỗi riêng `ucd_final_fixes.xml` (23/12/2026 20:58 UTC+7)

- **Phạm vi kiểm chứng:** Đọc lại toàn bộ bản mới nhất của Google Docs [`Thiết kế ca sử dụng`](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0) (`223` ảnh = `2` ảnh bìa + `221` biểu đồ có chú thích, `42` bảng gồm `Phụ lục A` `221` dòng và `Phụ lục B` `23` thuật ngữ, `25` luồng bình luận gồm `8` mở và `17` đã giải quyết), tải và đối chiếu trực tiếp toàn bộ `21` tệp XML trên Drive (`diagrams-ucd-192-xml`), `4` XML trong repo (`docs/ucd-{2.5,2.9,2.16,2.18}/xml/`), mã nguồn `nckh-demo` (`CouncilEvaluationManager.java`, `GradeAppealManager.java`) và kiểm tra trực quan các ảnh đã sửa/nghi ngờ.
- **Kết quả đánh giá bản cuối:**
  - **Văn bản & định dạng:** Đạt chuẩn `gdocs-doc-formatting.md` (`0` font ngoài Arial, `0` cỡ chữ lệch `13 pt` trong `NORMAL_TEXT`, `0` Heading lỗi, `0` khoảng trắng kép, `0` tên lớp/phương thức quên in nghiêng, `19/19` bảng cơ chế dùng đúng 8 tên chuẩn + đủ dòng `Phân tán`, `221/221` chú thích hình khớp tuyệt đối với `Bảng A.1` Phụ lục A). Chỉ còn `2` hàng trống cuối bảng `Lịch sử sửa đổi` (`R35` trống hoàn toàn, `R36` chỉ ghi `Bản chính thức`) và cần bổ sung 1 câu về quy tắc giảng viên hướng dẫn không tự chấm đề tài mình ở Mục `2.11.5`.
  - **Phát hiện nghiêm trọng trên ảnh & bình luận:**
    1. **`Hình 2.4.2b` dán trùng ảnh `Hình 2.4.1b` (MD5 `48b2f36d43`):** Thiếu hoàn toàn `SecurityFilterChain` và `SessionTokenStore`.
    2. **Comment mở `doco.56IPM8Z8Cd1_RDUtGHcM5Q` (Hoàng Xuân Lực — UC `2.11`):** `Hình 2.11.2a` và `Hình 2.11.5a.2` thiếu điều kiện `403` cấm giảng viên hướng dẫn tự chấm đề tài của mình (`memberId == freshTopic.supervisorId`, đã cài tại `CouncilEvaluationManager.java:107-110`); tương tự `Hình 2.12.5a.2` cần bổ sung điều kiện xung đột phúc khảo (`GradeAppealManager.java:134-141`).
    3. **`Hình 2.12.5a.1` chưa đổi thứ tự kiểm quyền trước `retrieveAttachment`:** Dù đã xử lý ở `2.11.5a.1` (`doco.igt7XxMpxL0WfmPcnt-WhQ`), `2.12.5a.1` vẫn gọi `retrieveAttachment(fileId)` trước khung `alt` kiểm quyền (trái `GradeAppealManager.java:116-122`); đồng thời cả `2.11.5a.1` và `2.12.5a.1` cần bỏ mũi tên ngoại lệ từ `IFileSecurityAndStorageSystem` ở nhánh chưa được cấp quyền.
    4. **`Hình 2.1.4a` và `2.1.5a` (đã resolve nhầm):** Vẫn giữ dấu ngoặc tròn `loginOutcome(opaqueToken, userSummary, roles)` (và `;;` ở `2.1.5a`, `authentication (accountId, roles)`), chưa đổi sang `loginOutcome {opaqueToken, userSummary, roles}` theo `sequence-reply-and-vopc-rules.md`.
    5. **Các lỗi hiển thị/cắt chữ khác cần xuất lại:** `Hình 2.6.5a` (cắt `1.1: POST ...`, ngắt dòng `GradeAppealApiControll/er`, thiếu `:` trên 4 lifeline, XML gốc còn `[Minh chứng bắt buộc]`); `Hình 2.10.4b` (cắt chữ `reason` bị watermark đè); `Hình 2.10.5b` (cắt chữ ký `cha...`, `Notific...`); `Hình 2.11.5a` (gõ thiếu số `2` ở `2.11.5a.: submitDefenseScore` và đường actor đè `[`); `Hình 2.11.5b` (`0..*` đè vào `-assignmentId : String` của `CouncilAssignment`); `Hình 2.12.5a` (đường actor đè `[`); `Hình 2.12.5a.2` (cắt ký tự đầu 6 guard bên trái); `Hình 2.12.5b` (cắt nửa dòng `+saveGradeAppeal` trong `EvaluationDB`); `Hình 2.16.5a` (tỷ lệ quá dẹt `2048×278 px`, `r = 7.35:1`).
    6. **Tồn đọng phụ của thành viên khác:** `Hình 2.5.5a` bị đè chữ giữa `2.1.2.1.2` và `2.1.2.1.3` (cần Hoàng Xuân Lực xuất lại từ `.vpp` nội bộ và đồng bộ `2.5.xml` có 4 sơ đồ con `5a.1`–`5a.4` lên Drive/repo); `Hình 2.15.4a`/`2.15.4b` còn nhãn `Faculty Management API`/`FacultyManagementAPI` (Vũ Việt Dũng); `doFilterInternal` còn khác tham số giữa 11 XML (`cookieToken, csrfToken`) và 2 XML (`request, response, chain`).
- **Tệp bàn giao mới:** Đóng gói 01 tệp XML Visual Paradigm riêng [`docs/ucd-final-fixes/ucd_final_fixes.xml`](../docs/ucd-final-fixes/ucd_final_fixes.xml) chứa trọn bộ **16 sơ đồ đã sửa** (`Hinh_2_1_4a`, `Hinh_2_1_5a`, `Hinh_2_4_2b`, `Hinh_2_6_5a`, `Hinh_2_10_4b`, `Hinh_2_10_5b`, `Hinh_2_11_2a`, `Hinh_2_11_5a`, `Hinh_2_11_5a_1`, `Hinh_2_11_5a_2`, `Hinh_2_11_5b`, `Hinh_2_12_5a`, `Hinh_2_12_5a_1`, `Hinh_2_12_5a_2`, `Hinh_2_12_5b`, `Hinh_2_16_5a`), mỗi UC gán tiền tố ID riêng (`U21_`..`U216_`) chống trộn lớp khi nhập vào Visual Paradigm:
  - **Drive ID (`Thiết kế ca sử dụng`):** `11wkUXLVZCW2ka23a7oKK1Vd3Z_msNLZx`
  - **SHA-256 (xác minh tải ngược):** `72138de7602b4202a07564edf01ad442f6439aa78e5953197cb76d251c937093`
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn, cấu hình hay migration của `nckh-demo`; không ghi đè trực tiếp lên Google Docs. Kiểm chứng tự động trên `ucd_final_fixes.xml`: `16` sơ đồ, `2.415` định danh, `0` ID trùng lặp, `0` tham chiếu lỗi (`broken = 0`), `0` nhãn tiếng Việt, `0` mũi tên reply vi phạm, `0` phản hồi `void`, tỷ lệ `Hinh_2_16_5a` cải thiện từ `7.35` xuống `3.30`.

## 17. Rà soát lần cuối sau cập nhật ảnh (`13/16` ảnh mới, `0` comment mở) và đồng bộ tên toàn bộ `221` hình + `Bảng A.1` (23/12/2026 22:46 UTC+7)

- **Phạm vi kiểm chứng:** Đọc lại bản mới nhất của Google Docs [`Thiết kế ca sử dụng`](https://docs.google.com/document/d/17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU/edit?tab=t.0) (`223` ảnh, `42` bảng, `38/38` bình luận đã giải quyết — `0` bình luận mở, `Lịch sử sửa đổi` đã hoàn thiện `35` dòng kèm nhãn `Bản chính thức`), tải và kiểm tra trực quan toàn bộ `13` ảnh vừa được thay mới (`2.1.4a`, `2.1.5a`, `2.4.2b`, `2.6.5a`, `2.10.4b`, `2.10.5b`, `2.11.2a`, `2.11.5a`, `2.11.5a.2`, `2.11.5b`, `2.12.5a.2`, `2.12.5b`, `2.16.5a`).
- **Thay đổi đã áp dụng trực tiếp lên Google Docs (`17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU`, tab `t.0`, chế độ an toàn theo vị trí, bảo toàn `223/223` ảnh):**
  1. **Đồng bộ cách đặt tên toàn bộ `221` chú thích hình (`218` lượt sửa `mutate sed`):**
     - Chuyển toàn bộ `214` dấu gạch ngang dài `–` và `1` lỗi khoảng trắng kép `-  ` (`Hình 2.10.5b`) về dấu gạch nối chuẩn ` - `.
     - Gỡ toàn bộ phần mở ngoặc ở chú thích (`(khung ref)`, `(Unified VOPC)`, `(requestSearchTopic)`, `(viewTopicDetail)`, `(requestDownloadAttachment)`, `(openProfileForm)`, `(submitProfileUpdate)`, `(Approve)`, `(Reject)`, `(downloadDefenseReport)`, `(submitDefenseScore)`, `(downloadEvidence)`, `(submitAppealResolution)`).
     - Thống nhất toàn bộ cụm `Biểu đồ tuần tự tổng quan - ` → `Biểu đồ tuần tự - ` và `Khung nhìn các lớp tham gia hợp nhất - ` → `Khung nhìn các lớp tham gia - ` (giữ nguyên `Hình 3.1` và `Hình 3.2`).
     - Sửa lỗi chính tả `Hình 2.17.5b`: `Tích hợp đầy đi` → `Tích hợp đầy đủ`.
  2. **Đồng bộ toàn bộ `221` dòng `Bảng A.1` (`Phụ lục A. Danh mục hình ảnh`):** Cập nhật trực tiếp bằng `mutate update-table --auto-fit-tables=false` để khớp `221/221` 1-1 với chú thích thân tài liệu (`0` dấu `–`, `0` dấu ngoặc tròn `()`).
  3. **Đồng bộ văn bản Mục `2.11.5`:** Bổ sung cụm *"giảng viên hướng dẫn tự chấm đề tài của mình"* vào mục *Luồng thay thế và ngoại lệ* để khớp 1-1 với `Hình 2.11.5a.2` và `CouncilEvaluationManager.java`.
- **Tồn đọng cuối trên ảnh (để người dùng chọn thay nốt từ `ucd_final_fixes.xml`):**
  - **Còn 3/16 ảnh từ `ucd_final_fixes.xml` chưa thay:** `Hình 2.12.5a.1` (**quan trọng**, vẫn gọi `retrieveAttachment(fileId)` trước khung `alt` kiểm quyền), `Hình 2.11.5a.1` (thanh kích hoạt `IFileSecurityAndStorageSystem` thò trên `alt` và có mũi tên exception ở nhánh chưa cấp quyền), `Hình 2.12.5a` (đường actor đè dấu `[`).
  - **`Hình 2.11.5a` mới thay bị lỗi hiển thị từ chỉnh tay:** hộp `: CouncilEvaluationManager` mất nền xanh/viền và ngắt chữ `r` xuống dòng, nhãn `ref` gõ lỗi chính tả `HInh 2.11.5a.1 - downloadDefenseRepor` (thiếu `t`) và `Hin h 2.11.5a.2` — nên thay lại đúng bản `Hinh_2_11_5a` sạch trong `ucd_final_fixes.xml`.
  - **`Hình 2.5.5a` (Hoàng Xuân Lực):** vẫn còn đè chữ giữa `2.1.2.1.2` và `2.1.2.1.3` (cần xuất lại từ `.vpp` của Lực).
- **Ảnh hưởng và kiểm chứng:** Không sửa đổi mã nguồn `nckh-demo`. Kiểm chứng lại AST bản chính thức Google Docs sau chỉnh sửa: bảo toàn `223/223` ảnh, `0` bình luận mở, `221/221` chú thích hình sạch (`0` dấu `–`, `0` dấu `()`, `0` khoảng trắng kép, `100%` Arial 13 pt in nghiêng căn giữa), `221/221` dòng `Bảng A.1` khớp tuyệt đối 1-1 với thân tài liệu (`0` sai lệch), `0` font ngoài Arial, `0` cỡ chữ lệch.

## 18. Đóng gói 8 biểu đồ hỏng hoặc vẽ nhầm vào `ucd_fix_hinh_hong.xml` (23/12/2026 23:55 UTC+7)

- **Tệp mới:** [`docs/ucd-final-fixes/ucd_fix_hinh_hong.xml`](../docs/ucd-final-fixes/ucd_fix_hinh_hong.xml), Drive ID `1M5pzxT2TBRSfdoxikR0bJk1PQowTLOf-` (thư mục `Thiết kế ca sử dụng`), SHA-256 `e39138ed50749a8e65b55d16d77f8f6a7d03c28a6d58fb785af1bd1bd3b6afb9`.
- **Sơ đồ đã sửa:**
  - `Hinh_2_2_4a`, `Hinh_2_11_5a`: khung `ref` có tên biểu đồ con, dựng lại hộp `CouncilEvaluationManager`.
  - `Hinh_2_8_1a`: `checkQuotaAndIncrement()` gửi tới `ResearchTopic`, đúng tên `IAuditLogSystem`.
  - `Hinh_2_6_3b`, `Hinh_2_2_1b`, `Hinh_2_2_2b`: bỏ thuộc tính và thao tác đặt nhầm lớp.
  - `Hinh_2_2_2a`: đủ bước `findTopicById()` và các mũi tên trả về.
  - `Hinh_3_2`: đảo chiều mũi tên hiện thực, đổi Domain thành `21 Entities`.
- **Nguyên nhân có thể:** các XML theo ca dùng chung ID (`1.585` ID trỏ tới phần tử khác tên), nên nhập nhiều tệp vào một project có thể ghi đè lẫn nhau. Các khung `ref` tô nền đặc đều mất nhãn khi xuất, khung nền trong suốt thì không. Tệp mới dùng tiền tố ID riêng và nền trong suốt.
- **Kiểm chứng:** `8` sơ đồ, `771` ID, `0` ID trùng, `0` tham chiếu lỗi, `0` ID trùng với các XML cũ. Chưa mở thử trong Visual Paradigm.
- **Ảnh hưởng:** không sửa mã nguồn `nckh-demo`; phần chữ trên Google Docs được sửa ở Mục 19. Các hình lệch hành vi so với mã được tạm bỏ qua theo yêu cầu.

## 19. Sửa trực tiếp sai lệch nội dung trên Google Docs bản cuối (24/12/2026 00:02 UTC+7)

- **Tài liệu:** Google Docs `17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU`, sửa trực tiếp, giữ nguyên liên kết.
- **Sửa chữ:**
  - UC 2.8 (bảng ánh xạ, 2.8.3, 2.8.5): chặn duyệt khi sinh viên còn đề tài đang tham gia ở đợt chưa tổng hợp, theo mã nguồn; sai quyền trả `403`, các xung đột trả `409`.
  - UC 2.10 (bảng cơ chế, 2.10.2): kiểm tra vai trò Hội đồng hoặc Trưởng khoa và không cho tự duyệt đề tài mình hướng dẫn.
  - 2.6.4: thiếu minh chứng trả `400`. 2.9.4: thêm mã trả về `200`, `204`, `409`. 2.15.6: ca chồng giờ trả `409`. 2.18.5: quá giờ hẹn trả `409`, riêng từ chối vẫn thực hiện được.
  - 3.2: Domain có `21 Entities`.
- **Thêm mới:** `IAuditLogSystem` ở bước 4 của 2.18.5 và ở Bảng 2.18; Bảng 3.1 ánh xạ `26` cặp tên thao tác giữa thiết kế và mã nguồn.
- **Kiểm chứng:** đọc lại Docs sau khi ghi, mọi chỗ thay đúng một lần, số ảnh giữ nguyên (`223`), Bảng 3.1 cùng kiểu với Bảng 2.18. Chưa xem bản in PDF.
- **Còn lại:** thay ảnh `8` hình xuất từ `ucd_fix_hinh_hong.xml` (Mục 18).

## 20. Sửa trạng thái đơn phúc khảo ở UC 2.12 và UC 2.14 (23/12/2026 UTC+7)

- **Lý do:** `Hình 4.6` của Thiết kế lớp và `GradeAppealManager` chỉ cho chấm phúc khảo khi đơn ở `UNDER_REVIEW`; đơn chuyển `PENDING → UNDER_REVIEW` khi phân công hội đồng phúc khảo.
- **Thay đổi:**
  - `Hình 2.12.3a`: điều kiện `lockedAppeal.status == PENDING` thành `UNDER_REVIEW`; đánh số `1.2` cho `displayOutcome()`.
  - `Hình 2.14.2a`, `Hình 2.14.4a`: thêm khung `opt [dto.councilType == APPEAL]` với `saveGradeAppeal(underReviewAppeal)` sau `saveAssignments`; tăng số hai thông điệp phía sau.
  - `Hình 2.14.2b`, `Hình 2.14.4b`: `EvaluationDB` thêm `saveGradeAppeal(appeal : GradeAppeal) : GradeAppeal`; dàn lại vị trí lớp.
  - Google Docs: thay 05 ảnh và sửa bước 4 của Mục `2.14.4`.
- **Tệp:** `docs/ucd-2.12/`, `docs/ucd-2.14/`. `2.14.xml` dựa trên bản của nhánh `docs/ucd-dung-admin`.
- **Ảnh hưởng:** Không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. XML trên Drive **chưa** thay.
- **Kiểm chứng:** So XML trước và sau, chỉ các phần tử trên thay đổi; `0` ID trùng, `0` tham chiếu treo mới. Đọc lại Google Docs: số đoạn và số ảnh không đổi.

| Tệp | SHA-256 (bản mới, chưa tải lên Drive) |
| --- | --- |
| `2.12.xml` | `2f091b33a83ec10ad3c4651b359d2fcf8da3596915e824a4d2111736665f2c88` |
| `2.14.xml` | `e60b130fdd1ed0a88d613fc945972a51ef09622a60dd459ec21daa042de46613` |

## 21. Sửa lỗi nhỏ ở phần chữ UC 2.13 và UC 2.16 (24/12/2026 UTC+7)

- **UC 2.13, bảng cơ chế, dòng Phân tán:** `GET /api/v1/periods` thành `GET /api/v1/periods/current`. Mục `2.13.3` và màn hình `periods` trong `app.js` đều dùng `/periods/current`.
- **UC 2.16, bảng cơ chế:** thêm dòng "Ghi nhật ký". Bảng 2.16 đã có `IAuditLogSystem` và sơ đồ đã gọi `recordRejectedLog`.
- **UC 2.16.5:** `Hình 2.16.5a_1`, `Hình 2.16.5a_2` thành `Hình 2.16.5a.1`, `Hình 2.16.5a.2` cho khớp chú thích hình.
- **Đã kiểm tra, không phải lỗi:** thiếu lý do trả `400` ở UC 2.15 và `422` ở UC 2.18 đều khớp mã nguồn trên `main` (`RegistrationShiftManager.cancel`, `AppointmentCoordinator.decide`).
- **Ảnh hưởng:** chỉ sửa chữ trên Google Docs, không đổi hình, XML hay `nckh-demo`.
- **Kiểm chứng:** đọc lại Google Docs, chỉ các chỗ trên thay đổi, số ảnh giữ nguyên.
- Số mục nối tiếp Mục `18` và `19` của nhánh `claude/project-thread-g2f0vw`.

## 22. Điền tên biểu đồ vào khung `ref` của Hình 2.2.4a và Hình 2.11.5a (24/12/2026 UTC+7)

- **Lý do:** ảnh xuất từ Visual Paradigm để trống chữ trong các khung `ref` (03 khung ở Hình 2.2.4a, 02 khung ở Hình 2.11.5a), dù `ucd_fix_hinh_hong.xml` đã có tên.
- **Thay đổi:** ghi tên biểu đồ tham chiếu, đúng theo XML, trực tiếp lên ảnh PNG và thay hai ảnh trên Google Docs (`17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU`). Không đổi XML, chữ hay hình khác. Nếu xuất lại từ Visual Paradigm thì cần kiểm tra chữ trong khung `ref`.
- **Rà soát chung:** đã xem 221 hình; 221/221 chú thích cỡ 13. Các lỗi hiển thị nhỏ còn lại sửa ở Mục 23.

| Tệp trong `docs/ucd-final-fixes/images/` | SHA-256 |
| --- | --- |
| `Hinh_2_2_4a.png` | `179fdd6ceb2055b5e0a259fb037dae7267ca3acb7d359f93659b1ce512e0294b` |
| `Hinh_2_11_5a.png` | `11bf46c5eaa696dfa3e3931544926ebb6e13c3f153c36d8d1daeb81fe7e31af7` |

## 23. Sửa lỗi hiển thị ở 19 hình còn lại (24/12/2026 UTC+7)

- **Chữ trong ô lớp bị cắt (10 hình):** 2.2.1b, 2.3.2b, 2.6.1b, 2.6.5b, 2.8.3b, 2.8.4b, 2.10.1b, 2.10.2b, 2.11.1b, 2.12.3b. Ghi đủ chữ ký theo XML, nới ô khi thiếu chỗ. Ở Hình 2.6.1b, bỏ hai thao tác của *AppealResolutionForm* nằm nhầm trong *GradeAppealSubmissionForm* (XML không có). Ở Hình 2.10.1b, *ResearchTopic* hiện thêm *rejectWithReason()* đã có trong XML.
- **Thông điệp 1.1 bị cắt (4 hình):** 2.6.4a, 2.10.4a, 2.11.4a, 2.12.4a.
- **Tên gói thừa số 2 (3 hình):** 2.7.2b, 2.17.1b, 2.17.2b.
- **Dính vạch con trỏ (2 hình):** 2.6.4b, 2.11.4b.
- **Cách làm:** sửa trực tiếp trên ảnh PNG và thay ảnh trên Google Docs, rộng giữ nguyên; XML không đổi. Xuất lại từ Visual Paradigm sẽ mất các chỗ sửa này.

| Tệp trong `docs/ucd-final-fixes/images/` | SHA-256 |
| --- | --- |
| `Hinh_2_10_1b.png` | `81c0837d604572484f57f14becaa13f506d751fd7563145ebc1a9c12e855c471` |
| `Hinh_2_10_2b.png` | `b9d6c5fbfd6635402f0ef3350ae96c9043269843b74d42d83564df21d7ff7df5` |
| `Hinh_2_10_4a.png` | `a107fd643466c7b74c4403f437cb689e5ce26a672ac0c7da0cfa3c18f87699ae` |
| `Hinh_2_11_1b.png` | `ed1ac0505b3ba2bcd6ee07795c0a7c04177a5e71ffa0266f98f0a3ae082692d9` |
| `Hinh_2_11_4a.png` | `06107141a35cbae5ab3b2cff96e515b71c628b00e963f7182ebc514e8a35287f` |
| `Hinh_2_11_4b.png` | `94b15ff13aff3a878ecad3f9267a925f34dbb901309f8830c0fc004e2eefd22c` |
| `Hinh_2_12_3b.png` | `5aaf84ba5e85032e731d38c34f0b2881ae82397434fa5e3afe10eca326c6dee0` |
| `Hinh_2_12_4a.png` | `35c403b04e353b22e84311720965aba98980f705e47ef1d63e9518f858be524f` |
| `Hinh_2_17_1b.png` | `142d087f0653223d85a24426de7aff613474abe5a0acdc611d1124709fc7fea6` |
| `Hinh_2_17_2b.png` | `eb628bcac0b7d96096fd14f59b1e86078b6f79c40c9fac90b3cf503889988593` |
| `Hinh_2_2_1b.png` | `4d2fb285de274e3f95f28a1b296a8aab85a7463cef41c15f907dcd764a318e54` |
| `Hinh_2_3_2b.png` | `de3655f7daa2e8f2c7dafaedc321e8ecafc0b99f074076fcd77a3bb9960683db` |
| `Hinh_2_6_1b.png` | `3bacacb3d9f0104604f6852d40e09d00541581b47e2670c437c4a9f4c4c1349e` |
| `Hinh_2_6_4a.png` | `1ea28f3b7f5684d9f959ff7b1a9eb69ec12236a8a7d3dec2ccde9215dbca189b` |
| `Hinh_2_6_4b.png` | `d8566cfc8f510d97a9c679ee798f53d90dcba4a0af2780576080a87c1d907f7a` |
| `Hinh_2_6_5b.png` | `6886b091dd343ac1794f6c9009c6dda42afb6e5132a21a78ef43dcd1c21cb93d` |
| `Hinh_2_7_2b.png` | `ad2d3d760f5b9b1940a405933bddeb84e4f3c9f4c537b28c14e50b5cc8d1c948` |
| `Hinh_2_8_3b.png` | `48f2707bc0c5a6ae93b8761ff67a47ed601cc964b6aa804f605fdaec9a00fb52` |
| `Hinh_2_8_4b.png` | `3039641dde4eec55bbd8d044a25d749ff91d12bf5ce038b926360f164970bb77` |

## 25. Tách bảng đối chiếu tên mã nguồn khỏi tài liệu (24/12/2026 UTC+7)

- **Lý do:** tài liệu thiết kế không chứa chi tiết cài đặt.
- **Thay đổi trên Google Docs:** gỡ `Bảng 3.1` (26 dòng) và câu dẫn ở Mục 3.1. Nội dung bảng chuyển sang `docs/anh-xa-ten-thao-tac-thiet-ke-ma-nguon.md`, chưa thêm vào báo cáo demo.
- **Kiểm chứng:** đọc lại Google Docs, `0` chỗ còn nhắc `Bảng 3.1`, vẫn `223` ảnh và `221` chú thích hình.

| Tệp | SHA-256 |
| --- | --- |
| `docs/anh-xa-ten-thao-tac-thiet-ke-ma-nguon.md` | `228253803f9e1fe3adb5c7d35bdbaae17f6658fb2506c60f3ebcd180daf7242c` |

## 26. Thống nhất tên thuộc tính ở VOPC với Thiết kế lớp (24/12/2026 UTC+7)

- **Lý do:** VOPC ghi `maxStudents`, `approvedCount`, `startTime` trong khi Thiết kế lớp và Thiết kế cơ sở dữ liệu dùng `maxQuota`, `currentApprovedStudents`, `openTime`.
- **Thay đổi trên Google Docs:** thay 32 hình (28 VOPC, 04 biểu đồ tuần tự `2.7.3a`, `2.7.5a`, `2.8.3a`, `2.8.5a.1`). Không sửa chữ, chú thích và kích thước hình giữ nguyên.
- **Tên đã đổi:** `ResearchTopic`, `StudentProfile`, `TopicRegistration`, `RegistrationShift`, `GradeAppeal`, `ResearchPeriod`, `CouncilAssignment`, `EvaluationRecord` theo `cd.xml`. Dòng không có trong Thiết kế lớp (`guidanceDocFileId`, `shiftId` của `ResearchTopic`, `idempotencyKey`) thay bằng thuộc tính có thật của cùng lớp.
- **Cách làm:** sửa chữ trực tiếp trên ảnh PNG, chưa xuất lại từ Visual Paradigm. Các XML có trong repo đã đổi tên tương ứng.
- **Kiểm chứng:** so 110 ô lớp thực thể của 95 VOPC với `cd.xml`; đọc lại Google Docs còn `223` ảnh, chữ và vị trí không đổi.

| Tệp | SHA-256 |
| --- | --- |
| `docs/ucd-final-fixes/images/Hinh_2_11_1b.png` | `d5ffc55b7f3daae6f9caeadcca8428a18ae18281c9ca50895494ffb3549270cd` |
| `docs/ucd-final-fixes/images/Hinh_2_11_3b.png` | `4fa3e45f62a308db6db79b4cb0408cec5598c5428183f85470b9a4ee3eed00db` |
| `docs/ucd-final-fixes/images/Hinh_2_11_5b.png` | `f8ed457d62ea3a51eec6ef636b90c2f8b3fb25803ae6cf44acc4a023cb338cd5` |
| `docs/ucd-final-fixes/images/Hinh_2_12_1b.png` | `500f9dd1900b4eb807ccd8bb53f3e894846302ecda9edd9919c09aa1a102bb78` |
| `docs/ucd-final-fixes/images/Hinh_2_12_5b.png` | `1006176e0e1f80a58c0f0900b1d8ab54a6516811c7a91d35fd50eb85897b8455` |
| `docs/ucd-final-fixes/images/Hinh_2_13_1b.png` | `49a6bfa37b31699637641dcf5cd75342a175bcab88c140f515e9b8ef5c131cd2` |
| `docs/ucd-final-fixes/images/Hinh_2_13_4b.png` | `3c46ff51731eef8aed3802c09696d3f6a67cba47dd35b56fd4a47953d9ce073e` |
| `docs/ucd-final-fixes/images/Hinh_2_14_1b.png` | `7a84d9634fea23b96301eeded476dd703e5fb9d92a898f5c506760d71bc27228` |
| `docs/ucd-final-fixes/images/Hinh_2_14_4b.png` | `40c99dc49c9fc7dbc1b62570859f0b7b5fe0b35390d845853355576148411283` |
| `docs/ucd-final-fixes/images/Hinh_2_15_1b.png` | `eb9f4115c79cb3219f769aa78759d6c092d70cd6238ad8d1d6156fd33ff68d2c` |
| `docs/ucd-final-fixes/images/Hinh_2_15_6b.png` | `3f7dfc3b6b2b791aef596019349a846ab8a609999aadc117cb4b39ba3e4e5ad6` |
| `docs/ucd-final-fixes/images/Hinh_2_17_1b.png` | `0635c6bb8c661c37cc1239c7fdac731dc4719608e30dd58a6109655628f3a35a` |
| `docs/ucd-final-fixes/images/Hinh_2_17_5b.png` | `d6b20c40d4b4c577f3a606a8f0188b5c2dc25a3c2d104f8fe4bfa071cc6f1baf` |
| `docs/ucd-final-fixes/images/Hinh_2_2_1b.png` | `bbb4325bbd0638b78d9a1958a9f6b9647414e316e04012f2222b5927c70cebd9` |
| `docs/ucd-final-fixes/images/Hinh_2_2_4b.png` | `aea0fd090a427bfe62ce2d87458b39fb567dc17af2640f64989b2937efffa2c0` |
| `docs/ucd-final-fixes/images/Hinh_2_3_1b.png` | `eef1fdeeb639dab36b8964fcea20014a211115409d80dcc076776e52f0bf6d48` |
| `docs/ucd-final-fixes/images/Hinh_2_3_3b.png` | `8240ac1c3ba5d2baad2b10812fa01f6fafa1584e65e21cc508c209d08f5ef9a8` |
| `docs/ucd-final-fixes/images/Hinh_2_3_5b.png` | `a4858844c697c17db86d3063e28dd39cbe4169cc264a6cb52c43fc68ec17b4df` |
| `docs/ucd-final-fixes/images/Hinh_2_4_1b.png` | `460e2e4514831bd90d1afa4babd82dd694f5ab8fa4b1d524ede7ad136e9b8f8d` |
| `docs/ucd-final-fixes/images/Hinh_2_4_3b.png` | `58f987c8b83ee22c54631c4a628656ff789aabb28d981c27a51b36bef42b90ab` |
| `docs/ucd-final-fixes/images/Hinh_2_4_5b.png` | `8c30a4b0380739fa4cc933660144cd49abb635ad471c54fcce1d02861afb46dc` |
| `docs/ucd-final-fixes/images/Hinh_2_6_1b.png` | `7e127c206d7c67e4a3fe592661eed825d63e86ff073a5953da43716ede26e0d8` |
| `docs/ucd-final-fixes/images/Hinh_2_6_5b.png` | `74f8404171e6eb1ed50dcf4c75f4749fdfbee2f60661560f5f327ae3aaeca65b` |
| `docs/ucd-final-fixes/images/Hinh_2_7_1b.png` | `09aa2a40865071a0a790d1e6c74be997ffd557040ad03a7052d318ed19f06a7a` |
| `docs/ucd-final-fixes/images/Hinh_2_7_3a.png` | `70e2f22a5340df1dd15bf008163676a900f02907fdb1b8c11a48c7d7c3a385ee` |
| `docs/ucd-final-fixes/images/Hinh_2_7_5a.png` | `365c4e4d5a9788c29c562362f066ee16805c3bfc2bda8c8ec8d9f4bb2d5fedf8` |
| `docs/ucd-final-fixes/images/Hinh_2_7_5b.png` | `991e5de435ce7539df4bac1d87c6ce7c0b9cefcf42ddb3629e538e102a5c133c` |
| `docs/ucd-final-fixes/images/Hinh_2_8_1b.png` | `cd628a3c0efba306e5d2a03afd7124f728014f09a186478584301398c15beda1` |
| `docs/ucd-final-fixes/images/Hinh_2_8_3a.png` | `ecbaf3f92cd6aea0f4c1ae609804dcdc154de82069490ede580cba4aa633a298` |
| `docs/ucd-final-fixes/images/Hinh_2_8_3b.png` | `583b931f123cf8c10a999f347d5abbbf7b5160dd38aff08877c5ee310ea90a0e` |
| `docs/ucd-final-fixes/images/Hinh_2_8_5a_1.png` | `c699b3d7d67b017e57c42bf457b7448b0d2f6eedbca25eb3c5a947be0f625aa0` |
| `docs/ucd-final-fixes/images/Hinh_2_8_5b.png` | `bf95cbee249d59042697b9f15bf206fb7f1248660e15cc16f42305513ba0ce6b` |
| `docs/ucd-2.12/xml/2.12.xml` | `2e59a040f7247b81985fde2c24523efdac3578f3e1484f22848430fec5c83a09` |
| `docs/ucd-2.14/xml/2.14.xml` | `f4f0a91b16adc0d1386396c99d29881c1722de9b11b20771ba3372883d50b787` |
| `docs/ucd-final-fixes/ucd_final_fixes.xml` | `979aa7a4342d046b3752352e37acf2c9ee7f007f966c39fd64e309530e85f9bb` |
| `docs/ucd-final-fixes/ucd_fix_hinh_hong.xml` | `abaeee4272151863aa2926971718c9b4d3a2aac7435eb1e81ce534a2ebc7846a` |

## 27. Bổ sung tên khung ref ở Hình 2.2.4a và Hình 2.11.5a (24/12/2026 UTC+7)

- **Số mục:** là Mục `22` khi gộp vào `main` ở PR #42; đổi thành `27` để không trùng.
- **Lý do:** hai ảnh xuất từ `ucd_fix_hinh_hong.xml` có khung `ref` trống. Visual Paradigm không tự vẽ tên `InteractionOccurrence`; hai biểu đồ thiếu `TextBox` ghi tên. Tọa độ của `Hinh_2_11_5a` chỉ được đổi ở thuộc tính `Shape`, chưa đổi ở `DiagramElementProperties`.
- **Thay đổi:** thêm 05 `TextBox` ghi tên khung (`Hinh_2_2_4a_1` đến `_3`, `Hinh_2_11_5a_1` và `_2`); đồng bộ tọa độ, thu gọn khoảng cách đường sống và đặt tên ở chỗ không bị nét đứt cắt qua. Không đổi đối tượng, thứ tự đường sống hay điều kiện khung.
- **Google Docs:** thay 02 ảnh, bỏ dòng trống giữa `Hình 2.11.5a` và chú thích.
- **Tệp:** `docs/ucd-final-fixes/ucd_fix_ref.xml` (dựa trên `ucd_fix_hinh_hong.xml` của nhánh `claude/project-thread-g2f0vw`; dùng bản này cho hai hình trên), `docs/ucd-2.2/png-xml/`, `docs/ucd-2.11/png-xml/`.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. XML trên Drive **chưa** thay.
- **Kiểm chứng:** so hai XML, chỉ hai biểu đồ trên khác, 06 biểu đồ còn lại giữ nguyên; `0` ID `Shape` trùng; tên khung khớp tên biểu đồ con trong `2.2.xml` và `2.11.xml`.

| Tệp | SHA-256 |
| --- | --- |
| `ucd_fix_ref.xml` | `ef2c5b927f9f138d4111e3892b15cf1350830ce5c8a5fa8ac3fee01ed7b3b1a7` |

## 28. Hoàn thiện 57 hình trước khi nộp (24/12/2026 UTC+7)

- **Lý do:** rà soát toàn bộ hình, còn kiểu số thực cho điểm số, khung `ref` không có tên biểu đồ con và các ghi chú gộp nhiều bước trên biểu đồ tuần tự.
- **Thay đổi trên Google Docs:** thay 57 hình.
  - 19 hình VOPC và lớp: điểm số dùng `BigDecimal`.
  - 13 hình tổng: khung `ref` ghi đúng số và tên của biểu đồ con.
  - 24 hình tuần tự: bỏ ghi chú gộp che thông điệp (có hình thuộc cả nhóm trên).
  - `Hình 2.15.4a`, `Hình 3.2`: vẽ lại; `Hình 3.2` ghi 21 Entities, khớp Mục 3.2.
  - Mục 2.15.4 và 2.16.5: bỏ chữ nghiêng và chữ xanh lá dùng nhầm.
- **Không sửa:** `Hình 2.2.2a`, `2.2.2b`, `2.6.3b`.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Ảnh PNG sửa hoặc vẽ bằng script, chưa có bản tương ứng trong Visual Paradigm; XML trên Drive **chưa** thay. Số trang thay đổi nên cần cập nhật mục lục.
- **Kiểm chứng:** đọc lại Google Docs còn `223` ảnh; 57/57 ảnh mới nằm đúng trên chú thích cùng số, đúng tỉ lệ. Chưa xem được bản PDF vì tệp vượt giới hạn xuất qua API.

| Tệp trong `docs/hinh-hoan-thien/images/` | SHA-256 |
| --- | --- |
| `UCD_2.1.5a.png` | `1ccc74a363d3ec5158653f332e09caa5368ce5ce9d552895ccfd4e527123f232` |
| `UCD_2.10.5a.1.png` | `a2d503156c992008f442b05aae85c6273efebbf82bd6c7f0e3702b0f53202ed5` |
| `UCD_2.10.5a.png` | `02b890bce9ea22f9083caa58cc3a11076365c5afa51c0ea76e59c9738e4c18cd` |
| `UCD_2.11.1b.png` | `57a2401eeb8e785759ed2fe66e0c1d76978764d42dc3949b8be40d9b927c516b` |
| `UCD_2.11.2b.png` | `9d1ef10feec4d102f11d6accb98159a023b55fa6f3e240b492c094c223c1bd81` |
| `UCD_2.11.3a.png` | `3825bc05d889a3ce943505db92f49ee2aa830d5403238e8ec056610047397ecc` |
| `UCD_2.11.3b.png` | `453248da5ab881ffe18f251e4a3a149bd6fee144248810824ae1265a0b342afa` |
| `UCD_2.11.4b.png` | `0f4477dbbc28b91949766bab1ad6049dcb82ac83b14c059b87d4b2051c64b1eb` |
| `UCD_2.11.5a.1.png` | `eefe75f52220907724a3d3022d19f6a36f3095f1b471815e219c9353146abf6a` |
| `UCD_2.11.5a.2.png` | `c880d5e0db54f80909196f209015256cf7efc2efbb78429f9f7936f0d4bf8bc0` |
| `UCD_2.11.5a.png` | `407ef32502df60d62c60892377371087771bf26c85feefc9ef8852f0f7b5f93b` |
| `UCD_2.11.5b.png` | `bf68bcc0575d70b1a62b0ac5f56ba5114e39e5b03a58a06c94db4fdaa8f5a696` |
| `UCD_2.12.1a.png` | `c2bea61a7b310e9441cb827d65dcaf86c98f021f2681023980fd606df340b735` |
| `UCD_2.12.1b.png` | `3cf1c3b7d3d03ddd88a819bcd3b6fd7d2a662bba1994586a45225b0bd3135a47` |
| `UCD_2.12.2b.png` | `43896b75586a90b617995d8318a54112b7287b7267c9702bf1a71d9f128a6897` |
| `UCD_2.12.3a.png` | `eb419612a2ea90799bf66aea7d95ddb571f4c14d21d205155f9a1f46f852d482` |
| `UCD_2.12.3b.png` | `1b750f4f819eeb31dedfb07168e88ad97a61f3bf99a5d0e362de06e682dff3f9` |
| `UCD_2.12.4b.png` | `889303a9e84a6e687bca45512af921ebc31b8817023fcfcbc14915c5eb3dad17` |
| `UCD_2.12.5a.1.png` | `6ff00cfdbee0cd898ae8f39ce669ffe4cf023a331022599a23a0d93c8ae7a62e` |
| `UCD_2.12.5a.2.png` | `c5cd596fa272cf2c6db28594ff17be2da928ca300f653a6d960f83443cd03298` |
| `UCD_2.12.5a.png` | `15dc41411a00499c28bd1dcf1148adf9478cbfa49f08a0fe35ff263a681a2c3a` |
| `UCD_2.12.5b.png` | `7da6b61273b97455649d6c20e50d2eb94b739c160a1df7d7ba2732f89bf5c2c7` |
| `UCD_2.14.4a.png` | `c4aabb5d78fc3ef53248501bfa789b0150eec991857c64e283df17f08af668ac` |
| `UCD_2.15.4a.png` | `a5e8bc5df69249be8d1bab7a10bab812a1abeefb711c2ef46b58337cac437087` |
| `UCD_2.15.6a.2.png` | `b01cf8a0cbbf845b624c995d914a13d54e0c5da0297331be3fa318f50e77331b` |
| `UCD_2.15.6a.png` | `fea37092c97276e41c7acab94139eea15a0788c5fe1e6bc9f9c00205d1cbf76d` |
| `UCD_2.16.5a.png` | `8e790e2c93e46434c7388500cf7ded4ed80c2d67f5c1771556b4723274a9d6a2` |
| `UCD_2.17.5a.png` | `32ff84c7cb77a15448e8b6737311e542eaf317c728993f071c53147950dafff8` |
| `UCD_2.18.1a.png` | `ac184ea2c7056bae7aa81494108ef5306f5d57243e1fc881626b1ee25f144e09` |
| `UCD_2.18.5a.1.png` | `5d81c065e483da1734cdde6ea46af3f927a957204a857ea02d3aa002c1462457` |
| `UCD_2.18.5a.png` | `541e19ce1b06da607e38d915474f99aec9adb1410e0e6b766d792ade576a8389` |
| `UCD_2.19.5a.1.png` | `ac5fc8d76e5245aa59b9f174994e7378ade103c0fb8858290e24a520808c49d8` |
| `UCD_2.19.5a.2.png` | `0863b97d6d0180fff618034b1ebecb6e4d8f936ce832a1a5ed1169b6b82d2947` |
| `UCD_2.19.5a.png` | `2e4ae988dda1068871dad5c2f9728126d2cdbc6f95a07c066ed66477e85dfd1a` |
| `UCD_2.2.4a.2.png` | `1b357d417d4dae0af6f765f5a73c5188ba7fc534f9b4d150683232576fc1ef71` |
| `UCD_2.2.4a.png` | `543c2331f7315295779427a7f6c4e94a6b647cf562598c716e5a38af734ad7f1` |
| `UCD_2.3.1b.png` | `d4624aea8c4941f1dba2848275c514542b4cd315cc971d6227e1133b8d52a4fb` |
| `UCD_2.3.3a.png` | `c052375fdf59e42fc691ab254613819b9a2139b8ff3080508db48470687d6840` |
| `UCD_2.3.3b.png` | `fb084d690d49922434545c813b10ad0b422d1c9c619605aac0346a2d517ecfe8` |
| `UCD_2.3.5a.png` | `0569def710e5a787b0b474bed0ac7b30ecf71b6a8d2bb347f243cdd54a042545` |
| `UCD_2.3.5b.png` | `c55bf9df846799b0f179c3ff0b23b4c07266f08e5442549169df1d29d56ab25c` |
| `UCD_2.4.3b.png` | `655cd6c1620eaae3822390e5a1ad9872e53ffd94527345c4c670a865ee2be3de` |
| `UCD_2.4.5a.png` | `65687c888758b669a0dbe7f0a06ed9fedf8842b9c1990af39cb97a8d381dcc4c` |
| `UCD_2.4.5b.png` | `c8ab2fd577bfe5117246459bf96e24b5d1c6ddba7e0214db7a3000d8c88e80b3` |
| `UCD_2.5.3a.png` | `0c414fe0846b173b82344694e43d989c77f029fe541b824e35e9acdb2e8eb5c9` |
| `UCD_2.5.5a.3.png` | `8d315070676266c176ada23e16b09fd712b175f7a51fee76e75ea784b0bd4b51` |
| `UCD_2.5.5a.png` | `5cec8d16936504b6810e7ca089ca281d60a55a22f828882be42657267251745a` |
| `UCD_2.6.5a.png` | `f69f1673681cb64197cd62223464fe5ac8e629732f3d02a5760bc07806b7403f` |
| `UCD_2.8.3a.png` | `e343f755a875b9866251ac2655c86b0526eda7ce61a57a9c8da6955f38aa4139` |
| `UCD_2.8.5a.1.png` | `5672614f852492eb0acad52e8cb55675999ed8ff22df519f1cfa1d8264626bb7` |
| `UCD_2.8.5a.png` | `0aa276c25b0eba3ae44221821524d50ba6ed63373f59ba705867b83d76775bda` |
| `UCD_2.9.1b.png` | `85e8f430d7cbd3afd73a06123fab0116b5d1f5aa65ce5bdca609f81834cde94f` |
| `UCD_2.9.3b.png` | `acde7910e0eff0222989d02878624305f11ddc97925c0bb94f0eb4f5aa9a3215` |
| `UCD_2.9.4b.png` | `e0e7b430678df3db56d59fefd04fda92f93f7c139c5da6944e58b0fe7e74c7c8` |
| `UCD_2.9.5a.png` | `785dc0e2178264bfa72de565af2bc2e945d7571919dc7fe6485d8b45eb49e5b4` |
| `UCD_2.9.5b.png` | `803ea0dd5591b4b51cf9a6fe50e7de651e7a921fd8a02bf8ecb3906ed57d3df6` |
| `UCD_3.2.png` | `e330206a8b4bea5ec097de9984b27e06f48c743d6f02663112744b4c33b00dc2` |

## 24/12/2026 (UTC+7) · Kiểm chứng lần cuối theo RUP

- **Yêu cầu của người dùng:** kiểm chứng toàn bộ tài liệu thiết kế chi tiết trước khi nộp, theo tài liệu RUP của môn học (Lecture 11 đến 14, ví dụ Payroll).
- **Phạm vi:** đã xem 221 hình và đọc lại Mục 2.2 đến 2.19, Mục 3. Mục lục khớp 126 tiêu đề; đủ 221 chú thích cho 221 hình.
- **Hình đã thay:** 2.2.4a.3 (lớp điều phối kiểm tra quyền trước khi gọi `IFileSecurityAndStorageSystem`), 2.11.5a.1 (nhãn ngoại lệ `AttachmentUnavailableException`), 2.17.2a (`attachmentMetadata` là thông điệp trả về, nét đứt).
- **Câu chữ:** Mục 2.2 thống nhất nơi kiểm tra quyền tải tệp; thêm câu dẫn tới hình con ở 2.3.5, 2.4.5, 2.8.5, 2.9.5, 2.10.5, 2.11.5, 2.12.5, 2.15.6, 2.18.5, 2.19.5.
- **Còn lại:** ba hình trên được sửa trên ảnh PNG, tệp `.vpp` và `.xml` chưa có thay đổi này. Mục lục cần bấm làm mới trong Google Docs.

| Tệp | Drive ID hoặc đường dẫn | SHA-256 |
| --- | --- | --- |
| `Thiết kế ca sử dụng` (Google Doc) | `17ODy79qojWRnjP3bBUn1PxpvN8N0qIOhVNzEf0ZT_UU` | Không xuất được PDF qua API do quá dung lượng |
| Hình 2.2.4a.3 | `docs/hinh-hoan-thien/images/UCD_2.2.4a.3.png` | `3bd5869667383188d7598dac5be6a8d0afef6a5b66941bc1041dbf1063a50b99` |
| Hình 2.11.5a.1 | `docs/hinh-hoan-thien/images/UCD_2.11.5a.1.png` | `fc765268f994bc6d32fa312b5ebcd60d360dedc9d0fc51343107dc18d5755550` |
| Hình 2.17.2a | `docs/hinh-hoan-thien/images/UCD_2.17.2a.png` | `28e03c349f84009359f81411a7b5048dd147ee2daa6eba5dc6fad26b0c1fea45` |
