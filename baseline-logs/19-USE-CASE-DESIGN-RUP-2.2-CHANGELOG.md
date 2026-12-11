# Baseline Log 19 — Rà soát Thiết kế ca sử dụng RUP v2.1–v2.2

Ghi nhận ngày **11/12/2026 (UTC+7)** cho 19 ca sử dụng của Assignment 03. [Bản Word 2.2 trên Drive](https://drive.google.com/file/d/1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS/view) · [Bộ XML Visual Paradigm](https://drive.google.com/drive/folders/1DSHUnOBKddT4zFrD_WGCaUdXkB_mBpnL) · [Phân công và bàn giao](../doc/PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md)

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
