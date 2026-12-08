# Baseline Log 18 — Bổ sung Cơ chế Phân tán (Mục 2.4.8) & Nhật ký thay đổi

- **Dự án:** Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH), Nhóm 1, Trường Đại học Công nghệ, ĐHQGHN.
- **Ngày ghi nhận:** 08/12/2026 (quyết định áp dụng Phương án 2 theo chuẩn IBM/RUP Lecture 8 và Lecture 10).
- **Tài liệu liên quan:**
  - `Tài liệu về xác định các cơ chế thiết kế` (`1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA`)
  - `Tài liệu mô tả kiến trúc phân tán` (`1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI`)
  - `Baseline Log 05` (`05-DESIGN-MECHANISMS-AND-VIEWS.md`) và `Baseline Log 08` (`08-DISTRIBUTED-ARCHITECTURE-MAPPING-AUDIT.md`)

---

## 1. Lý do và quyết định kiến trúc

1. **Vấn đề phát hiện khi rà soát chéo:**
   - Theo chuẩn mẫu IBM/RUP (`Eg_08_DesignMechanismSolutionRpt.pdf`, tr. 40 và tr. 61-63), hoạt động *Identify Design Mechanisms* cần khai báo cơ chế `Distribution` trong bảng ánh xạ 3 mức và đặc tả cấu trúc, hành vi ở mức mẫu thiết kế tái sử dụng (`<<role>>`).
   - Theo mẫu `Eg_10_DescrDisSolutionRpt.pdf` (tr. 5-9) và nhận xét khóa trước (`Một số rút kinh nghiệm khóa trước_.docx`), hoạt động *Describe Distribution* chịu trách nhiệm vẽ mô hình triển khai và **áp dụng** cơ chế phân tán đã chọn vào kiến trúc gói (`Web API`, `Web Transport & JSON`), phân bổ nút và kịch bản lỗi.
   - Trước đợt cập nhật này, `Tài liệu về xác định các cơ chế thiết kế` chỉ liệt kê 07 cơ chế theo bảng ánh xạ của Report 2, còn phần phân tán Client-Server Web API (`HTML5/CSS3/JS`, `Fetch API`, `Spring Web MVC`, `Jackson`, `DTO`, `SSE`) mới xuất hiện tại `Tài liệu mô tả kiến trúc phân tán`.
2. **Quyết định chốt (Phương án 2):**
   - **Giữ nguyên** toàn bộ nội dung triển khai và áp dụng phân tán trong `Tài liệu mô tả kiến trúc phân tán` (`Deployment Model`, gói `Application::Web API`, gói `Middleware::Web Transport & JSON`, 3 kịch bản động `2.2.3.1`-`2.2.3.3` và `Bảng 2.12` chế độ lỗi).
   - **Bổ sung cơ chế thứ 8: Phân tán (Distribution)** vào `Tài liệu về xác định các cơ chế thiết kế` ở đúng cấp độ mẫu thiết kế (`<<role>>`): thêm vào Mục `2.1`, `Bảng 2.2`, `Bảng 2.3`, bổ sung Mục `2.4.8` kèm 02 sơ đồ `Hình 2.4.8a` và `Hình 2.4.8b`, bổ sung 05 vai trò vào bảng Pattern Binding.
   - Thêm 01 câu nối mạch tại cuối Mục `3.2.2` của `Tài liệu về xác định các cơ chế thiết kế` (ghi nhận gói `Web API` và `Web Transport & JSON` được bổ sung khi áp dụng phân tán ở bước *Describe Distribution*, không cần vẽ lại `Hình 3.1`/`3.2`) và 01 câu nối mạch tại đầu Mục `2.2` của `Tài liệu mô tả kiến trúc phân tán` dẫn chiếu ngược về Mục `2.4.8`.

---

## 2. Đặc tả cơ chế cài đặt mới: Mục 2.4.8 Phân tán

- **Cơ chế phân tích:** Phân tán (Distribution).
- **Cơ chế thiết kế:** Thin Client; Web API (RESTful Request/Response); DTO Boundary; Server-Push Event Stream.
- **Cơ chế cài đặt:** HTML5/CSS3/JavaScript, Fetch API, EventSource, Spring Web MVC, Jackson (JSON), HTTPS/TLS 1.3 và SseEmitter.
- **Ranh giới với các cơ chế đã có:** Tích hợp hệ thống ngoài (`UniversityDBSystem`, `FacultyManagementSystem` qua `Spring RestClient`), phân phối bất đồng bộ (`OutboxEvent`, `NotificationWorker`, `Spring Mail`) và lập lịch nền (`ScheduledJob`) giữ nguyên đặc tả tại Mục `2.4.4`, `2.4.5` và `2.4.6`.

### 2.1. Hợp đồng lớp và vai trò (`Hình 2.4.8a: Static View: Distribution`)

| Phần tử | Stereotype | Operations chính | Vai trò và ánh xạ trong dự án NCKH |
| :--- | :--- | :--- | :--- |
| `WebClient` | `<<role>>` | `+invokeEndpoint(url : String, request : RequestDTO) : ResponseDTO`<br>`+subscribeEvents(streamUrl : String) : void` | 21 lớp Form/View (HTML5/CSS3/JS) trên trình duyệt (same-origin). |
| `FetchAPI` | `<<framework>>` | `+fetch(url : String, payload : String) : HttpResponse` | Hạ tầng trình duyệt gửi yêu cầu đồng bộ JSON / multipart qua HTTPS/TLS 1.3. |
| `EventSource` | `<<framework>>` | `+connect(streamUrl : String) : void`<br>`+reconnect() : void` | Hạ tầng trình duyệt duy trì kênh SSE một chiều từ máy chủ. |
| `WebSecurity` | `<<role>>` | `+processRequest(request : HttpRequest) : HttpResponse` | `SecurityFilterChain` + `SessionTokenStore` (kế thừa Mục `2.4.1`, kiểm tra phiên và CSRF). |
| `SpringWebMVC` | `<<framework>>` | `+routeRequest(request : HttpRequest) : HttpResponse`<br>`+registerEmitter(accountId : String, emitter : SseEmitter) : void`<br>`+handleError(ex : Exception) : HttpResponse` | Hạ tầng định tuyến HTTP, quản lý `SseEmitter` và chuẩn hóa lỗi (`Middleware::Web Transport & JSON`). |
| `JacksonSerializer` | `<<framework>>` | `+deserialize(json : String, type : Class) : RequestDTO`<br>`+serialize(dto : ResponseDTO) : String` | Tuần tự hóa và giải mã JSON tại biên Web API (`Middleware::Web Transport & JSON`). |
| `WebApiEndpoint` | `<<role>>` | `+handleRequest(request : RequestDTO) : ResponseDTO`<br>`+openEventStream(context : SessionContext) : SseEmitter`<br>`-mapToResponseDTO(result : Object) : ResponseDTO` | Các Controller trong gói `Application::Web API`; ánh xạ DTO tại biên, không tuần tự hóa trực tiếp JPA Entity. |
| `RequestDTO` | `<<role>>` | `+validateStructure() : boolean` | Hợp đồng dữ liệu đầu vào tại biên Web API. |
| `ResponseDTO` | `<<role>>` | *(hợp đồng dữ liệu phản hồi)* | Hợp đồng dữ liệu phản hồi JSON và thông báo lỗi chuẩn hóa. |
| `ApplicationManager` | `<<role>>` | `+executeUseCase(input : Object) : Object` | 11 lớp Manager/Coordinator thuộc 6 gói hoạt động của tầng Application. |

### 2.2. Kịch bản động (`Hình 2.4.8b: Dynamic View: Distributed Request/Response & SSE`)

1. **Kịch bản 1 (Request/Response đồng bộ qua HTTPS/JSON):** `:WebClient` gọi `:FetchAPI.fetch(url, jsonBody)` kèm cookie phiên; `:WebSecurity.processRequest(httpRequest)` xác thực phiên và CSRF (từ chối `401` nếu không hợp lệ); `:SpringWebMVC.routeRequest(httpRequest)` giải mã `RequestDTO` qua `:JacksonSerializer.deserialize(...)`, điều phối tới `:WebApiEndpoint.handleRequest(requestDto)` và `:ApplicationManager.executeUseCase(input)` (bảo vệ `@PreAuthorize` và `@Transactional`). Khi thành công, `:WebApiEndpoint.mapToResponseDTO(domainResult)` chuyển đổi kết quả và `:JacksonSerializer.serialize(responseDto)` trả HTTP `200 OK`; khi có ngoại lệ (`400 / 403 / 409 / 500`), `:SpringWebMVC.handleError(ex)` trả lỗi JSON chuẩn hóa.
2. **Kịch bản 2 (Đẩy sự kiện SSE và khôi phục kết nối):** `:WebClient` gọi `:EventSource.connect(streamUrl)` qua `:WebSecurity` và `:SpringWebMVC`; `:WebApiEndpoint.openEventStream(sessionContext)` trả về `SseEmitter` để `:SpringWebMVC.registerEmitter(accountId, emitter)` kích hoạt luồng `text/event-stream`. Khi rớt kết nối nhưng phiên còn hiệu lực, `:EventSource.reconnect()` mở lại luồng và `:WebClient` gọi `:FetchAPI.fetch(missedNotificationsUrl)` truy vấn bù thông báo bền vững (loại trùng theo ID).

### 2.3. Kiểm chứng nhất quán 4 cấp độ

- **Class & Role:** 10/10 phần tử trên `Hình 2.4.8a` khớp tuyệt đối với lifelines trên `Hình 2.4.8b`; mọi lifeline dùng cú pháp UML chuẩn có dấu `:` phía trước.
- **Dependency:** Không có phụ thuộc vòng giữa `SpringWebMVC` và `WebApiEndpoint` (`openEventStream` trả `SseEmitter` về cho `SpringWebMVC` đăng ký).
- **Operation & Reply:** Mọi thông điệp và giá trị trả về trên `Hình 2.4.8b` khớp chữ ký trong `Hình 2.4.8a` và nhất quán với Mục `2.4.1`, `2.4.3`, `2.4.4`.

---

## 3. Tài nguyên đã tải lên Google Drive (`Thiết kế kiến trúc`)

Thư mục đích trên Google Drive: `Thiết kế kiến trúc` (`1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy`) → thư mục con **`Bổ sung 2.4.8 - Cơ chế Phân tán`** (`1FYboIdk5cLlI9NQZeKcqD7sq0F3119Cn`).

| Tệp trên Google Drive | Loại | Drive ID | Đường dẫn |
| :--- | :--- | :--- | :--- |
| Thư mục `Bổ sung 2.4.8 - Cơ chế Phân tán` | Folder | `1FYboIdk5cLlI9NQZeKcqD7sq0F3119Cn` | https://drive.google.com/drive/folders/1FYboIdk5cLlI9NQZeKcqD7sq0F3119Cn |
| `Nội dung bổ sung Mục 2.4.8 - Cơ chế Phân tán` | Google Doc (kèm 2 ảnh PNG) | `1t22iFCXXeU_t8NITv12eKVOZBQD5jSbFX1RYpfm1uLs` | https://docs.google.com/document/d/1t22iFCXXeU_t8NITv12eKVOZBQD5jSbFX1RYpfm1uLs/edit |
| `2.4.8a-distribution-static.png` | PNG (Static View) | `1Q6858lWM_qqA9hLHQnx-5ZsPbcRmR4O9` | https://drive.google.com/file/d/1Q6858lWM_qqA9hLHQnx-5ZsPbcRmR4O9/view |
| `2.4.8b-distribution-dynamic.png` | PNG (Dynamic View) | `16eawttIjS4YCVk4PLDu1lQzRannEfW6z` | https://drive.google.com/file/d/16eawttIjS4YCVk4PLDu1lQzRannEfW6z/view |
| `2.4.8a-distribution-static.puml` | PlantUML | `1A_m5w0UQVJpaNeoMAGgZjceS1EhsGelB` | https://drive.google.com/file/d/1A_m5w0UQVJpaNeoMAGgZjceS1EhsGelB/view |
| `2.4.8b-distribution-dynamic.puml` | PlantUML | `1WY00Wk8Z12z3SL8082l3vgi4igtdmxil` | https://drive.google.com/file/d/1WY00Wk8Z12z3SL8082l3vgi4igtdmxil/view |

---

## 4. Đồng bộ ngược tài liệu Pha Phân tích (AS2 v2.1) và tinh gọn TL4 (08/12/2026)

1. **`Phân tích ca sử dụng` (`1xmKi8Gwgpxb8NV5C4qhTUlr2jfWiH8mWhwCx4U8mVWo`, v2.1):** Bổ sung cơ chế `Phân tán` cho 08 lớp điều khiển và 10 lớp ranh giới người dùng tại bảng ánh xạ Mục `3` (kèm ghi chú ranh giới với 20 Entity và 02 External Boundary; bảo toàn 40/40 ảnh). Đồng bộ tại `04-USE-CASE-ANALYSIS-19-REALIZATIONS.md`.
2. **`Phân tích kiến trúc` (`14gHckHvEVLUkNG62uZENUj0uCstfAZrpORHBUB2ZZBg`, v2.1):** Bổ sung phân tách Client–Server Web API/DTO/SSE vào Mục `2.4`, thêm cột thứ 8 `Phân tán` vào bảng ánh xạ 15 thực thể Mục `3.2` (`16 × 9`), đồng bộ các chốt `R-01` (xác thực nội bộ `UserDB` / `BCrypt`, API Trường chỉ đọc học vụ), `R-02` (khóa tạm thời 30 phút), `R-03` (quét mã độc đồng bộ trước khi phát hành) và `R-06` (che điểm số phía máy chủ khi Admin xem `AuditLog`; bảo toàn 15/15 ảnh). Đồng bộ tại `03-ARCHITECTURE-AND-DOMAIN-MODEL.md`.
3. **`Tài liệu mô tả kiến trúc phân tán` (`1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI`, v2.0):** Tinh gọn từ 12 bảng nội dung xuống 03 bảng cốt lõi (`Bảng 2.1` kết nối mạng, `Bảng 2.2` ánh xạ cơ chế phân tán, `Bảng 2.3` chế độ lỗi), chuyển 09 bảng liệt kê sang văn xuôi/danh sách chuẩn `Eg_10` và bổ sung chú thích cho các hình còn thiếu.
