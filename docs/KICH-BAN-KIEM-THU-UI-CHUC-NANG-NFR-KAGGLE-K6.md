# Kịch bản Kiểm thử Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH)

> **Dự án:** Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) — Nhóm 1 (ĐH Công nghệ – ĐHQGHN).  
> **Phạm vi:** Kiểm thử giao diện (UI/Usability), kiểm thử yêu cầu chức năng (28 Use Cases `3.1`–`3.28`), kiểm thử yêu cầu phi chức năng (NFR) và kiểm tải bằng **Grafana `k6` chạy trên Kaggle Notebook**.  
> **Nguồn đối chiếu:** `Supplementary Specification v2.0`, `Use Case Model v2.0` (28 UC), `Glossary v2.0`, bộ tài liệu Thiết kế Kiến trúc & Chi tiết (Assignment 03) và mã nguồn thực thi [`nckh-demo`](../nckh-demo/README.md).

---

## 1. Môi trường, Dữ liệu mẫu và Tiêu chí Đánh giá

### 1.1. Môi trường kiểm thử cục bộ / QA

Khởi chạy stack kiểm thử độc lập từ thư mục `nckh-demo/`:

```bash
# Khởi chạy stack QA tách biệt dữ liệu demo (cổng 8180)
NCKH_PORT=8180 NCKH_MAILPIT_PORT=8125 NCKH_UNIVERSITY_PORT=8191 NCKH_FACULTY_PORT=8192 \
  docker compose -p nckh-qa up -d --build
```

| Thành phần | Địa chỉ mặc định (Demo) | Địa chỉ QA độc lập | Mục đích kiểm chứng |
| :--- | :--- | :--- | :--- |
| **Web SPA + REST API** | `http://localhost:8080` | `http://localhost:8180` | Kiểm thử UI, 15 REST Controller, SSE `/api/v1/notifications/stream` |
| **Health Check** | `http://localhost:8080/actuator/health` | `http://localhost:8180/actuator/health` | Xác nhận `{"status":"UP"}` trước khi chạy test/k6 |
| **Mailpit (SMTP UI)** | `http://localhost:8025` | `http://localhost:8125` | Kiểm chứng gửi Email thông báo, nhắc hẹn, cảnh báo bảo mật |
| **Mock Nhà trường** | `http://localhost:8091` | `http://localhost:8191` | WireMock API học vụ chỉ đọc (`/university/students/{code}/academic`) |
| **Mock Khoa** | `http://localhost:8092` | `http://localhost:8192` | WireMock đồng bộ cuối ca (`/faculty/sync`), giả lập `503`/`422` |
| **ClamAV (`clamd`)** | Cổng nội bộ `3310` | Cổng nội bộ `3310` | Quét mã độc đồng bộ (`EICAR`), fail-closed khi dừng container |

### 1.2. Tài khoản mẫu kiểm thử (Migration `V2` + `V7`)

Mật khẩu chung cho toàn bộ tài khoản mẫu: **`Demo@123456`**.

| Vai trò (RBAC) | Tài khoản | Ghi chú kiêm nhiệm |
| :--- | :--- | :--- |
| **Khách (chưa đăng nhập)** | *(không đăng nhập)* | Xem trang khách, tra cứu đề tài đã duyệt, gửi báo cáo lỗi (`UC 3.4`) |
| **Sinh viên (`STUDENT`)** | `24020052`, `24020196`, `24020214`, `24020097`, `24020025` | Dùng luân phiên cho kiểm thử tranh chấp suất cuối và kiểm tải đa phiên |
| **Giảng viên (`LECTURER`)** | `gv01`, `gv02` | Kiêm nhiệm `COUNCIL_MEMBER` (kiểm thử xung đột lợi ích) |
| **Thành viên Hội đồng (`COUNCIL_MEMBER`)** | `hd01`, `hd02`, `hd03` | Chấm nghiệm thu & phúc khảo độc lập |
| **Trưởng khoa (`DEAN`)** | `dean01` | Kiêm nhiệm `LECTURER` & `COUNCIL_MEMBER` |
| **Quản trị viên (`ADMIN`)** | `admin01`, `admin02` | Kiểm thử khóa tài khoản và bảo vệ Admin hoạt động cuối cùng |

### 1.3. Tiêu chí Đạt / Không đạt (Pass/Fail Criteria)

- **UI / Chức năng:** `100%` ca kiểm thử mức ưu tiên cao (`P0`, `P1`) đạt đúng kết quả mong đợi, không lỗi JavaScript trên Console, không trả HTTP `500` ngoài dự kiến.
- **Phi chức năng (NFR):** Đáp ứng toàn bộ chỉ tiêu định lượng trong `Supplementary Specification`: không lọt vượt quyền (`403`), không vượt trần chỉ tiêu (`1–5 SV`), khóa tài khoản sau 5 lần sai/5 phút, che điểm `[MASKED]` với Admin, quét chặn mã độc `EICAR` (`422`), và đạt đủ ngưỡng độ trễ/thông lượng khi đo tải trên `k6`.

---

## 2. Kịch bản Kiểm thử Giao diện (UI & Usability Testing)

Phạm vi bám sát thanh điều hướng trong [`app.js`](../nckh-demo/src/main/resources/static/js/app.js), 21 mô-đun [`js/forms/*.js`](../nckh-demo/src/main/resources/static/js/forms), 06 màn hình [`js/views/*.js`](../nckh-demo/src/main/resources/static/js/views) và mục **Usability** của `Supplementary Specification`.

| Mã TC | Nhóm / Màn hình (`Form`/`View`) | Bước thực hiện trên trình duyệt | Kết quả mong đợi |
| :--- | :--- | :--- | :--- |
| **UI-01** | Trang khách & Modal đăng nhập (`GuestLandingView`, `SignInForm`) | 1. Mở trang chủ khi chưa đăng nhập.<br>2. Nhấn **Đăng nhập**, thử nút **Tài khoản trình diễn**.<br>3. Nhập sai mật khẩu và bấm gửi. | Trang khách hiển thị đầy đủ thông tin công khai và nút đăng nhập; nút điền nhanh điền đúng tên đăng nhập/mật khẩu; nhập sai hiển thị thông báo tiếng Việt chung (không tiết lộ tài khoản có tồn tại hay không). |
| **UI-02** | Phân tách menu theo vai trò (`app.js`) | Đăng nhập lần lượt bằng `24020052` (SV), `gv01` (GV), `hd01` (HĐ), `dean01` (Trưởng khoa), `admin01` (Admin). | Sidebar chỉ hiển thị đúng nhóm mục của vai trò hiện tại (`Sinh viên`, `Giảng viên`, `Hội đồng`, `Trưởng khoa`, `Quản trị`); mọi chức năng chính truy cập trong **≤ 03 cú nhấp chuột** từ trang Tổng quan. |
| **UI-03** | Chuyển ngôn ngữ VI/EN & Thu gọn Sidebar (`i18n.js`, `ui.js`) | 1. Bấm bộ chọn **Tiếng Việt / English** trên thanh đầu trang.<br>2. Bấm nút thu gọn sidebar.<br>3. Tải lại trang (`F5`). | Giao diện đổi nhãn tức thời (**Nghiên cứu khoa học** ↔ **Student Research Portal**), không vỡ cột bảng; trạng thái ngôn ngữ và thu gọn sidebar được lưu lại sau khi tải lại trang. |
| **UI-04** | Responsive đa kích thước màn hình | Mở DevTools kiểm tra tại 4 khung: Desktop (`1440×900`), Laptop (`1366×768`), Tablet (`768×1024`), Mobile (`390×844`). | Không có thanh cuộn ngang bất thường trên trang chính; bảng dữ liệu cuộn gọn trong khung chứa; form và modal căn giữa, nút hành động không bị khuất hoặc đè chữ. |
| **UI-05** | Tương thích đa trình duyệt | Mở cùng luồng tra cứu, đăng nhập, tải tệp, nhận SSE trên Chrome, Edge, Firefox và Safari. | Bố cục, font tiếng Việt có dấu, hộp thoại chọn tệp, `Fetch API` và `EventSource` SSE hoạt động đồng nhất, `0` lỗi đỏ trên Console. |
| **UI-06** | Tra cứu, lọc đa tiêu chí & phân trang (`TopicSearchForm`) | Vào **Tra cứu đề tài** → nhập từ khóa gần đúng, chọn lĩnh vực/trạng thái/GVHD → chuyển trang `Trang sau` / `Trang trước` → nhấn **Xem chi tiết**. | Kết quả lọc cập nhật mượt không cần tải lại cả trang; badge trạng thái phân biệt rõ bằng màu (`APPROVED`, `FULL_QUOTA`...); nút xem chi tiết mở đúng thông tin đề tài và tệp hướng dẫn. |
| **UI-07** | Hồ sơ SV, đồng bộ học vụ & xem trước CV (`StudentProfileForm`) | Đăng nhập `24020052` → **Hồ sơ cá nhân** → kiểm tra trường chỉ đọc (MSSV, Lớp, GPA/CPA) → bấm **Đồng bộ học vụ** → tải lên tệp CV `.pdf` ≤ 5 MB → bấm **Xem trước CV**. | Các trường học vụ ở trạng thái chỉ đọc (`readonly`/disabled); đồng bộ cập nhật đúng dữ liệu từ Mock Trường mà giữ nguyên kỹ năng/kinh nghiệm tự khai; khung xem trước hiển thị trực tiếp nội dung CV PDF/ảnh. |
| **UI-08** | Cảnh báo hết chỉ tiêu & chống nhấn đúp (`TopicRegistrationForm`) | 1. Mở đề tài có trạng thái `FULL_QUOTA` (chỉ tiêu còn `0`).<br>2. Mở đề tài còn chỗ, bấm nút **Đăng ký** liên tiếp 2 lần nhanh. | Đề tài hết chỉ tiêu hiển thị cảnh báo hết chỗ rõ ràng và khóa nút đăng ký; thao tác bấm đúp vô hiệu hóa nút trong lúc gửi kèm `Idempotency-Key`, chỉ sinh duy nhất 01 bản ghi tại **Đăng ký của tôi**. |
| **UI-09** | Không gian đề tài, nộp báo cáo & Chat (`ResearchWorkspaceView`, `ResearchChatView`, `ReportSubmissionForm`) | Đăng nhập `24020052` → **Đề tài của tôi** → mở đề tài đã trúng tuyển → nộp báo cáo `.pdf` → sang tab **Trao đổi đề tài**, gửi tin nhắn kèm tệp `.docx`/`.png`/`.pdf` → bấm **Xem trước**. | Hiển thị thanh tiến độ, lịch sử phiên bản báo cáo (`version_no`) và badge `Đúng hạn` / `Trễ hạn`; tab chat hiển thị tin nhắn mới tức thời, nút **Xem trước** mở đúng nội dung ảnh/PDF/chữ trong DOCX/PPTX/ZIP. |
| **UI-10** | Khóa trường cốt lõi khi đề tài đã duyệt (`TopicSupervisionForm`) | Đăng nhập `gv01` → **Đề tài hướng dẫn** → mở 01 đề tài `PENDING_APPROVAL` và 01 đề tài `APPROVED`. | Ở `PENDING_APPROVAL`: cho phép sửa mọi trường; ở `APPROVED`: ô Tên đề tài, Mục tiêu, Chỉ tiêu tối đa bị khóa/chặn sửa, chỉ mở phần ghi chú hướng dẫn và quản lý tài liệu đính kèm. |
| **UI-11** | Xác nhận & Bắt buộc nhập lý do trên các luồng từ chối/hủy | Thử bấm Từ chối/Hủy với ô lý do bỏ trống ở: duyệt đơn SV (`ApplicantApprovalForm`), duyệt đề tài (`TopicApprovalForm`), lịch hẹn (`AppointmentManagementForm`), khóa TK (`UserAccountManagementForm`), từ chối báo cáo lỗi (`SystemConfigAndErrorForm`). | Nút xác nhận bị chặn hoặc báo lỗi validation tiếng Việt rõ ràng ngay trên form; không gửi request lưu khi lý do rỗng; các thao tác hủy phân công SV, hủy ca, khóa TK, thu hồi thông báo đều bật hộp thoại xác nhận trước khi thực thi. |
| **UI-12** | Thông báo thời gian thực SSE & Thu hồi không cần F5 (`NotificationView`) | Mở 2 cửa sổ trình duyệt (`admin01` và `24020052`). Từ `admin01` vào **Thông báo chung** gửi thông báo mới → quan sát cửa sổ `24020052` → bấm **Thu hồi** ở `admin01`. | Cửa sổ `24020052` nhận toast và tăng badge chưa đọc trong **< 1 giây** mà không cần F5; khi bấm mở thông báo, trạng thái đổi sang **Đã đọc**; khi `admin01` bấm **Thu hồi**, thông báo tự ẩn khỏi hộp thư `24020052`. |
| **UI-13** | Thu hồi phiên tức thời trên UI khi tài khoản bị khóa | Mở 2 trình duyệt (`admin01` và `24020025`). `admin01` khóa tài khoản `24020025` kèm lý do → `24020025` thao tác tiếp trên giao diện đang mở. | Kênh SSE đóng ngay, giao diện `24020025` nhận phản hồi `401` / chuyển về trạng thái yêu cầu đăng nhập kèm thông báo rõ ràng, không cho thao tác tiếp trên dữ liệu cũ. |
| **UI-14** | Báo cáo lỗi hệ thống cho khách & người dùng (`SystemConfigAndErrorForm`) | 1. Ở trạng thái chưa đăng nhập, vào **Báo cáo lỗi**, để trống email rồi bấm gửi.<br>2. Nhập email hợp lệ + mô tả rồi gửi.<br>3. Đăng nhập rồi gửi báo cáo lỗi kèm ảnh chụp (`ERROR_ATTACHMENT`). | Bắt buộc nhập email khi chưa đăng nhập; khách gửi báo cáo dạng JSON thành công và nhận thông báo tiếp nhận; người dùng đã đăng nhập đính kèm được tệp minh họa lỗi. |
| **UI-15** | Kiểm soát định dạng & dung lượng tệp trên UI | Thử tải lên tệp `.exe` / `.sh` hoặc tệp vượt ngưỡng (CV > 5 MB, báo cáo > 50 MB) tại Hồ sơ SV, Nộp báo cáo, Khiếu nại điểm, Tài liệu hướng dẫn. | Hệ thống từ chối ngay và hiển thị thông báo lỗi tiếng Việt nêu rõ định dạng bị chặn hoặc giới hạn dung lượng hiện hành (không treo spinner). |
| **UI-16** | Hiển thị điểm nghiệm thu & trạng thái chưa công bố | Đăng nhập SV thuộc đề tài đã chấm nhưng chưa tới `resultPublishDate`, sau đó kiểm tra lại đề tài đã công bố. | Trước ngày công bố: ẩn điểm nghiệm thu cuối, hiển thị rõ *"Kết quả đánh giá chưa được công bố"*; sau ngày công bố: hiển thị đầy đủ điểm quá trình, điểm hội đồng và nút gửi khiếu nại (nếu còn hạn 07 ngày làm việc). |
| **UI-17** | Màn hình tổng hợp đợt & biểu đồ thống kê (`PeriodReportStatisticalView`) | Đăng nhập `dean01` → **Tổng hợp đợt NCKH** → chọn đợt và xem trước thống kê. | Bảng số liệu và thành phần trực quan hiển thị chính xác tỷ lệ duyệt/hoàn thành/phân bố điểm, nút chốt tổng kết cập nhật trạng thái đợt sang `SUMMARIZED`. |
| **UI-18** | Giao diện Nhật ký kiểm toán của Admin (`UserAccountManagementForm`) | Đăng nhập `admin01` → **Nhật ký kiểm toán** → lọc theo tài khoản/hành động liên quan đến chấm điểm. | Hiển thị đầy đủ bộ lọc và bảng nhật ký chỉ đọc (không có nút Sửa/Xóa); các trường chứa điểm số hiển thị nhãn **`[MASKED]`**. |

---

## 3. Kịch bản Kiểm thử Yêu cầu Chức năng (Functional Testing — 28 Use Cases)

Phủ **100% 28 Use Cases** (`3.1`–`3.28`) theo `Use Case Model v2.0`, gắn kèm mã kịch bản tự động `DS-01`–`DS-10` trong [`check-demo.py`](../nckh-demo/scripts/check-demo.py). Trong báo cáo và trình diễn demo, **28 UC được phân biệt rõ thành 02 nhóm phạm vi**:

- **Nhóm 1 — `[UC Chính · PT/TK 2.1–2.19]` (19 UC):** Nhóm ca sử dụng cốt lõi đã được phân tích đầy đủ ở Report 2 (`Phân tích ca sử dụng`, 38 sơ đồ Sequence/VOPC) và thiết kế chi tiết ở Assignment 3 (`Use-Case Design`, `Subsystem Design`, `Class Design`, `Database Design`).
- **Nhóm 2 — `[UC Phụ · R-11]` (09 UC):** Nhóm ca sử dụng còn lại có trong `Use Case Model` (`3.3, 3.4, 3.9, 3.14, 3.16, 3.23, 3.25, 3.26, 3.27`) chưa vẽ riêng biểu đồ UCD trong Report 2/As3, được cài đặt bổ sung đầy đủ trên bản demo `nckh-demo` để hoàn thiện 100% luồng chức năng đầu cuối.

### 3.1. Nhóm Chức năng Chung (`Người dùng` — `UC 3.1` đến `UC 3.4`)

| Mã TC | Phân loại | UC / Kịch bản | Tài khoản & API chính | Luồng kiểm thử (chính & nhánh biên) | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **FT-01** | `UC Chính (2.1)` | `UC 3.1` Đăng nhập (`DS-01`) | `24020052` / `POST /api/v1/auth/login`, `/logout`, `/me` | 1. Lấy CSRF (`/api/v1/auth/csrf`), đăng nhập đúng.<br>2. Gọi `/me`, sau đó `/logout` và gọi lại `/me`.<br>3. Nhập sai tên đăng nhập và sai mật khẩu. | Đăng nhập trả `200` + cookie `NCKH_SESSION` (`HttpOnly`, `SameSite`) và `AuthResultDTO`; đăng xuất thu hồi phiên, gọi lại `/me` trả `401`; sai tên hay sai mật khẩu đều trả `401` cùng thông điệp chung. |
| **FT-02** | `UC Chính (2.2)` | `UC 3.2` Tra cứu đề tài *(Extend: Lọc đề tài)* | Khách & `24020052` / `GET /api/v1/topics`, `/api/v1/topics/{id}` | 1. Tra cứu không đăng nhập, lọc theo từ khóa/lĩnh vực (`area`)/đợt/trạng thái, phân trang.<br>2. Thử truy cập đề tài ở trạng thái `PENDING_APPROVAL`/`REJECTED` bằng tài khoản khách/SV. | Chỉ trả danh sách đề tài đã duyệt công khai (`PageDTO`); phân trang đúng tổng bản ghi; không lộ đề tài chưa duyệt hoặc tệp nội bộ không được phép. |
| **FT-03** | `UC Phụ (R-11)` | `UC 3.3` Xem thông báo (`DS-07`) | `24020052` / `GET /api/v1/notifications`, `POST /{id}/read` | 1. Đọc danh sách thông báo sắp mới → cũ (phân biệt `Chưa đọc`/`Đã đọc`).<br>2. Click mở thông báo để tự đánh dấu đã đọc.<br>3. Thử đánh dấu đã đọc mã thông báo thuộc tài khoản khác. | Danh sách phân biệt `readAt` rỗng/có giá trị; mở hoặc bấm đánh dấu cập nhật sang `Đã đọc`; đánh dấu hộ tài khoản khác bị chặn (`403`/`404`). |
| **FT-04** | `UC Phụ (R-11)` | `UC 3.4` Báo cáo lỗi hệ thống | Khách & `24020052` / `POST /api/v1/error-reports` | 1. Khách chưa đăng nhập gửi báo cáo lỗi JSON kèm email.<br>2. Khách bỏ trống email.<br>3. Người dùng đã đăng nhập gửi báo cáo lỗi multipart kèm tệp `ERROR_ATTACHMENT`. | Cho phép gửi khi chưa đăng nhập (JSON) nếu có email hợp lệ; chặn nếu thiếu email (`400`); người dùng đăng nhập lưu kèm tệp vào `system_error_reports` để Admin xử lý ở `UC 3.27`. |

### 3.2. Nhóm Sinh viên (`UC 3.5` đến `UC 3.10`)

| Mã TC | Phân loại | UC / Kịch bản | Tài khoản & API chính | Luồng kiểm thử (chính & nhánh biên) | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **FT-05** | `UC Chính (2.3)` | `UC 3.5` Quản lý hồ sơ cá nhân (`DS-02`) | `24020052` / `PUT /api/v1/profile`, `POST /sync`, `GET /cv/{file}` | 1. Cập nhật SĐT, kỹ năng, kinh nghiệm và CV `.pdf` ≤ 5 MB.<br>2. Gọi `/sync` đồng bộ học vụ từ Nhà trường.<br>3. Tải CV vượt 5 MB hoặc tệp `EICAR`.<br>4. Ngắt Mock Nhà trường và bấm `/sync`. | Lưu hồ sơ thành công; `/sync` chỉ ghi đè trường học vụ chỉ đọc (`className`, `academicYear`, `gpa`, `cpa`) và giữ nguyên thông tin tự khai; chặn tệp vượt ngưỡng (`400`/`413`) và mã độc (`422`); lỗi Nhà trường trả `200` kèm hồ sơ cũ + trường `warning`. |
| **FT-06** | `UC Chính (2.4)` | `UC 3.6` Đăng ký đề tài *(Extend: Cảnh báo hết chỉ tiêu)* (`DS-04`) | `24020052`, `24020196` / `POST /api/v1/registrations/topics/{topic}` | 1. Đăng ký đề tài đang mở kèm `Idempotency-Key`.<br>2. Gửi lại cùng `Idempotency-Key`.<br>3. Đăng ký trùng 1 đề tài đang `PENDING` với key khác.<br>4. Mở/đăng ký đề tài đã `FULL_QUOTA` hoặc khi SV đã trúng tuyển đề tài khác trong đợt. | Lần đầu trả `201`, phát lại cùng key trả `200` đúng ID cũ; đề tài `FULL_QUOTA` hiện banner cảnh báo hết chỉ tiêu; đăng ký trùng, hết chỉ tiêu hoặc SV đã có đề tài trong đợt đều bị từ chối (`409`/`400`). |
| **FT-07** | `UC Chính (2.5)` | `UC 3.7` Nộp báo cáo | `24020052` / `GET /reports/topics/{topic}/context`, `POST /reports/topics/{topic}` | 1. Nộp báo cáo `.pdf` đúng hạn kèm `Idempotency-Key`.<br>2. Nộp lại phiên bản mới sau hạn nộp.<br>3. SV ngoài nhóm thử nộp hoặc tải báo cáo của nhóm khác. | Đúng hạn ghi `ON_TIME`, sau hạn vẫn cho nộp nhưng gắn `LATE` và tăng `version_no`; SV ngoài nhóm bị từ chối `403`; gửi thông báo tới GVHD. |
| **FT-08** | `UC Chính (2.16)` | `UC 3.8` Đặt lịch hẹn | `24020052` / `GET /appointments/schedule-note/{lecturer}`, `POST /api/v1/appointments` | 1. Xem lịch biểu chung của GVHD.<br>2. Đặt lịch Online/Offline hợp lệ.<br>3. Đặt trùng khung giờ đã có lịch hoặc đặt với GV không hướng dẫn mình. | Tạo lịch trạng thái `PENDING` (`201`) và báo GVHD; đặt trùng lịch hoặc sai GVHD bị từ chối (`409`/`403`). |
| **FT-09** | `UC Phụ (R-11)` | `UC 3.9` Xem kết quả (`DS-05`) | `24020052`, `24020025` / `GET /api/v1/evaluations/results`, `/evaluations/topics/{topic}/result` | 1. Xem điểm khi đề tài chưa đến `resultPublishDate`.<br>2. Xem điểm sau khi công bố.<br>3. SV ngoài nhóm hoặc Admin thử truy vấn điểm của nhóm khác. | Trước ngày công bố ẩn `final_defense_score` & nhận xét hội đồng, trả `"Kết quả đánh giá chưa được công bố."`; sau công bố hiển thị đủ điểm quá trình + điểm hội đồng + kết quả phúc khảo; SV ngoài nhóm và `ADMIN` bị chặn `403`. |
| **FT-10** | `UC Chính (2.6)` | `UC 3.10` Khiếu nại điểm (`DS-06`) | `24020052` / `GET /appeals/topics/{topic}/window`, `POST /appeals/topics/{topic}` | 1. Gửi đơn khiếu nại kèm lý do + tệp minh chứng `.pdf` trong vòng 07 ngày làm việc.<br>2. Thử gửi đơn thứ 2 khi đang có đơn mở.<br>3. Thử gửi khi quá hạn 07 ngày làm việc hoặc đính tệp `.exe`. | Đơn hợp lệ tạo mới (`201`), cấp mã theo dõi & liên kết tải minh chứng, đổi đề tài sang `UNDER_APPEAL` và quét ClamAV tệp minh chứng; quá hạn, trùng đơn mở hoặc tệp cấm bị chặn. |

### 3.3. Nhóm Giảng viên hướng dẫn (`UC 3.11` đến `UC 3.17`)

| Mã TC | Phân loại | UC / Kịch bản | Tài khoản & API chính | Luồng kiểm thử (chính & nhánh biên) | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **FT-11** | `UC Chính (2.7)` | `UC 3.11` Đề xuất đề tài (`DS-03`) | `gv01` / `POST /api/v1/topics` | 1. Đề xuất đề tài hợp lệ (chỉ tiêu 1–5, có tệp đính kèm tùy chọn).<br>2. Nhập chỉ tiêu `0` hoặc `6`. | Đề tài lưu trạng thái `PENDING_APPROVAL` (`201`), thông báo Hội đồng khoa; chỉ tiêu ngoài `[1..5]` bị từ chối `400`. |
| **FT-12** | `UC Chính (2.8)` | `UC 3.12` Phê duyệt sinh viên (`DS-04`) | `gv01` / `POST /api/v1/registrations/{id}/approve`, `/reject` | 1. Duyệt SV đến khi chạm `maxQuota`.<br>2. Kiểm tra đơn chờ khác của SV vừa trúng tuyển ở đề tài khác.<br>3. Từ chối 1 đơn bỏ trống lý do và 1 đơn có lý do. | Chạm trần tự chuyển đề tài sang `FULL_QUOTA`, tự `REJECTED` đơn chờ còn lại của đề tài và tự `CANCELLED` các đơn chờ khác của SV trong đợt; từ chối thiếu lý do trả `422`. |
| **FT-13** | `UC Chính (2.17)` | `UC 3.13` Quản lý đề tài hướng dẫn (`DS-03`) | `gv01`, `gv02` / `PUT /api/v1/topics/{id}`, `DELETE /{id}/files/{file}` | 1. Sửa toàn bộ trường khi `PENDING_APPROVAL`.<br>2. Khi `APPROVED`, thử sửa tên đề tài/mục tiêu/chỉ tiêu (`core fields`).<br>3. Khi `APPROVED`, cập nhật ghi chú hướng dẫn + tài liệu HD.<br>4. `gv02` thử sửa đề tài của `gv01`. | Chặn sửa trường cốt lõi khi đã duyệt (`409 Conflict`, chuẩn `NS-05`); cho sửa thông tin phụ trợ & tài liệu; `gv02` sửa đề tài không thuộc quyền trả `403`. |
| **FT-14** | `UC Phụ (R-11)` | `UC 3.14` Quản lý danh sách SV tham gia | `gv01` / `GET /workspaces/{id}`, `POST /api/v1/registrations/{id}/unassign` | 1. Xem hồ sơ thành viên trong tab **Thành viên** workspace và hủy phân công SV chưa nộp báo cáo/chưa có điểm quá trình.<br>2. Thử hủy phân công SV đã nộp báo cáo (định kỳ hoặc báo cáo giao riêng). | Trường hợp 1 chuyển `UNASSIGNED`, giảm `currentApprovedStudents` đi 1, giải phóng `StudentPeriodMembership`, ghi audit & báo SV; trường hợp 2 bị từ chối (`409`). |
| **FT-15** | `UC Chính (2.9)` | `UC 3.15` Theo dõi báo cáo *(Include: Chấm điểm)* | `gv01` / `PUT /api/v1/reports/{id}/evaluation`, `POST /reports/topics/{topic}/remind` | 1. Tải báo cáo, nhập điểm quá trình (0–10) + nhận xét.<br>2. Gửi nhắc nhở cho nhóm ở trạng thái `NOT_SUBMITTED`.<br>3. Nhập điểm âm hoặc > 10. | Cập nhật trạng thái `EVALUATED` (`200`), ghi audit; gửi nhắc nhở phát thông báo cho nhóm; điểm ngoài `[0..10]` trả `400`. |
| **FT-16** | `UC Phụ (R-11)` | `UC 3.16` Gửi thông báo (GVHD) | `gv01` / `POST /api/v1/workspaces/{id}/announcements` | 1. Gửi thông báo tới nhóm SV của đề tài mình hướng dẫn.<br>2. Thử gửi tới đề tài do `gv02` phụ trách. | Nhóm SV thuộc đề tài nhận thông báo real-time; gửi sang nhóm không phụ trách bị chặn `403`. |
| **FT-17** | `UC Chính (2.18)` | `UC 3.17` Quản lý lịch hẹn | `gv01` / `POST /api/v1/appointments/{id}/confirm`, `/reject`, `/cancel` | 1. Xác nhận lịch hẹn `PENDING`.<br>2. Từ chối lịch hẹn không nhập lý do, rồi nhập lý do hợp lệ.<br>3. Hủy lịch hẹn đã xác nhận. | Xác nhận chuyển `CONFIRMED` và đặt job nhắc trước 30 phút (`ScheduledJob`); từ chối thiếu lý do trả `422`; hủy lịch hẹn tự hủy job nhắc tương ứng. |

### 3.4. Nhóm Hội đồng khoa (`UC 3.18` đến `UC 3.20`)

| Mã TC | Phân loại | UC / Kịch bản | Tài khoản & API chính | Luồng kiểm thử (chính & nhánh biên) | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **FT-18** | `UC Chính (2.10)` | `UC 3.18` Phê duyệt đề tài *(Include: Xem chi tiết đề tài)* (`DS-03`) | `hd01`, `gv01` / `POST /api/v1/evaluations/topics/{topic}/approve`, `/reject` | 1. Xem đầy đủ chi tiết đề tài (mục tiêu, tiêu chí, sản phẩm) trước khi duyệt.<br>2. `gv01` (kiêm HĐ) thử tự duyệt đề tài mình đề xuất.<br>3. `hd01` phê duyệt và từ chối đề tài kèm lý do. | Chặn tự duyệt (`403`); duyệt hợp lệ chuyển đề tài sang `APPROVED` và báo GVHD; từ chối thiếu lý do trả `422`, có lý do chuyển `REJECTED`. |
| **FT-19** | `UC Chính (2.11)` | `UC 3.19` Đánh giá đề tài *(Include: Chấm điểm)* (`DS-05`) | `hd01`, `hd02`, `hd03` / `PUT /api/v1/evaluations/topics/{topic}` | 1. Từng thành viên được phân công chấm điểm (lưu kèm `version`).<br>2. Kiểm tra trước khi đủ 100% thành viên chấm và sau khi đủ 100%.<br>3. Thành viên không được phân công hoặc GVHD thử chấm. | Mỗi thành viên lưu bản ghi độc lập; chỉ tính trung bình `finalDefenseScore` và chuyển `EVALUATED` khi đủ 100% hội đồng; người không có thẩm quyền hoặc GVHD bị chặn `403`. |
| **FT-20** | `UC Chính (2.12)` | `UC 3.20` Phúc khảo *(Include: Chấm điểm)* (`DS-06`) | Thành viên HĐ phúc khảo độc lập / `GET /appeals/{id}/files/{file}`, `POST /appeals/{id}/resolve` | 1. Tải minh chứng khiếu nại.<br>2. Nhập điểm phúc khảo + giải trình bắt buộc.<br>3. Thử chấm phúc khảo bằng thành viên thuộc HĐ ban đầu hoặc GVHD. | Lưu `EvaluationRecord` vòng phúc khảo mới, bảo toàn nguyên vẹn điểm ban đầu để đối chiếu, chuyển đơn sang `RESOLVED`/`REJECTED` và báo toàn bộ nhóm SV; HĐ cũ hoặc GVHD bị chặn `403`. |

### 3.5. Nhóm Trưởng khoa (`UC 3.21` đến `UC 3.23`)

| Mã TC | Phân loại | UC / Kịch bản | Tài khoản & API chính | Luồng kiểm thử (chính & nhánh biên) | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **FT-21** | `UC Chính (2.13)` | `UC 3.21` Lên lịch trình đợt NCKH | `dean01` / `POST /api/v1/periods` | 1. Tạo đợt NCKH với đầy đủ mốc hợp lệ tăng dần theo thời gian.<br>2. Nhập mốc kết thúc trước mốc bắt đầu. | Lưu đợt trạng thái công bố (`201`), tự lập các `ScheduledJob` đóng/mở cổng & hạn nộp báo cáo, thông báo toàn khoa; mốc ngược thời gian trả `422`. |
| **FT-22** | `UC Chính (2.14)` | `UC 3.22` Phân công hội đồng (`DS-05`, `DS-06`) | `dean01` / `POST /api/v1/councils/assignments` | 1. Phân công HĐ nghiệm thu hợp lệ.<br>2. Thử đưa GVHD vào HĐ chấm đề tài của mình.<br>3. Thử đưa thành viên HĐ chấm ban đầu vào HĐ phúc khảo cùng đề tài. | Phân công hợp lệ trả `201` và gửi thông báo; mọi xung đột lợi ích (trùng GVHD, trùng HĐ cũ, tự phân công Trưởng khoa) bị chặn ngay (`422`). |
| **FT-23** | `UC Phụ (R-11)` | `UC 3.23` Tạo báo cáo đợt NCKH | `dean01` / `GET /api/v1/periods/{id}/summary`, `/report`, `POST /periods/{id}/summarize` | 1. Xem tổng hợp số liệu thống kê + biểu đồ trực quan của đợt.<br>2. Chọn chỉ tiêu thống kê & xuất file CSV/JSON.<br>3. Xác nhận tổng kết đợt. | Trả chính xác số liệu & biểu đồ SVG; xuất file CSV/JSON thành công và ghi `AuditLog` (`PERIOD_REPORT_EXPORTED`); chốt tổng kết chuyển đợt sang `SUMMARIZED`, ghi audit và gửi thông báo. |

### 3.6. Nhóm Quản trị viên (`UC 3.24` đến `UC 3.28`)

| Mã TC | Phân loại | UC / Kịch bản | Tài khoản & API chính | Luồng kiểm thử (chính & nhánh biên) | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **FT-24** | `UC Chính (2.19)` | `UC 3.24` Quản lý người dùng *(Extend: Khóa/Mở TK)* (`DS-09`, `DS-10`) | `admin01` / `PUT /admin/accounts/{id}/roles`, `POST /admin/accounts/{id}/lock`, `/unlock`, `GET /admin/audit` | 1. Cập nhật đa vai trò cho một tài khoản.<br>2. Khóa tài khoản kèm lý do → mở khóa lại.<br>3. Thử tự khóa Admin hoạt động cuối cùng.<br>4. Tra cứu nhật ký kiểm toán. | Phân quyền lưu `UNIQUE(account_id, role_id)`; khóa TK thu hồi phiên ngay, giữ nguyên dữ liệu lịch sử và báo người dùng (Web+Email); chặn khóa Admin cuối cùng (`409`); nhật ký có đủ dấu vết và che điểm `[MASKED]`. |
| **FT-25** | `UC Phụ (R-11)` | `UC 3.25` Quản lý danh sách đề tài (ca đăng ký) | `admin01` / `GET /admin/periods/{period}/eligible-topics`, `POST /admin/shifts/{id}/topics` | 1. Đưa đề tài đã duyệt vào ca đăng ký (xem rõ `đã duyệt/chỉ tiêu`).<br>2. Sửa chỉ tiêu đề tài ≥ số SV đã duyệt và thử sửa < số SV đã duyệt. | Đề tài gắn đúng vào ca; chặn hạ chỉ tiêu xuống thấp hơn số SV đã duyệt hoặc vượt khung `1–5` (`400`/`409`). |
| **FT-26** | `UC Phụ (R-11)` | `UC 3.26` Quản lý thông báo (`DS-07`) | `admin01` / `POST /api/v1/notifications`, `POST /{id}/revoke` | 1. Gửi thông báo chung theo nhóm vai trò (`targetRoles`) hoặc toàn hệ thống.<br>2. Thu hồi thông báo vừa gửi. | Tạo `Notification` + `NotificationRecipient` + `OutboxEvent` đúng nhóm vai trò, đẩy SSE & email; thu hồi đánh dấu `is_revoked=true`, hủy outbox chưa gửi và ẩn trên Web. |
| **FT-27** | `UC Phụ (R-11)` | `UC 3.27` Phản hồi báo cáo lỗi | `admin01` / `GET /admin/error-reports`, `POST /{id}/take`, `/resolve`, `/reject` | 1. Xem báo cáo lỗi kèm tệp từ `FT-04`.<br>2. Tiếp nhận (`IN_PROGRESS`) → Hoàn thành (`RESOLVED`).<br>3. Thử từ chối 1 báo cáo khác (có/không lý do). | Chuyển đúng vòng đời trạng thái, lưu người xử lý và thông báo người gửi (cả Web/Email tài khoản hoặc Email trực tiếp với khách ẩn danh ở cả 3 bước); từ chối thiếu lý do trả `400`. |
| **FT-28** | `UC Chính (2.15)` | `UC 3.28` Quản lý ca đăng ký & Đồng bộ Khoa (`DS-08`) | `admin01` / `POST /admin/shifts`, `/cancel`, `/close`, `/faculty-sync/{id}/retry` | 1. Tạo ca đăng ký theo đợt.<br>2. Đóng ca thủ công (`POST /close` → `202`) kiểm tra đồng bộ sang Mock Khoa.<br>3. Giả lập Mock Khoa trả `503` (retry), sau đó `422` (`FAILED_INTERVENTION_REQUIRED`) → bấm `retry`.<br>4. Hủy ca đang mở. | Tạo ca báo cả SV & GV; đóng ca trả `202` và tạo `FacultySyncTask` trong cùng TX; `503` thử lại theo backoff; `422` cảnh báo Admin; `retry` giữ nguyên `approvedPayload` & `idempotencyKey` gốc; hủy ca cập nhật `scheduleVersion` hủy job mở/đóng cũ. |

### 3.7. Lệnh chạy tự động bộ Unit Test & 19 kịch bản E2E có sẵn

```bash
# 1. Chạy 32 Unit Test Java (JUnit 5 / Mockito) và kiểm tra cú pháp 39 mô-đun JS
cd nckh-demo
mvn -B test
for f in $(find src/main/resources/static/js -name '*.js'); do node --check "$f"; done

# 2. Chạy toàn bộ 19 kịch bản E2E tự động (DS-01..DS-10 + 09 UC phụ & Mở rộng + Startup Recovery B3)
python3 scripts/check-demo.py --project nckh-qa
```

---

## 4. Kịch bản Kiểm thử Yêu cầu Phi chức năng (NFR Testing)

Bám sát toàn bộ chỉ tiêu định lượng tại `Supplementary Specification v2.0` (Mục 2–7).

| Mã NFR | Hạng mục & Chỉ tiêu gốc | Cách thức kiểm thử cụ thể | Tiêu chí Đạt |
| :--- | :--- | :--- | :--- |
| **NFR-01** | **Tương tranh duyệt suất cuối** (Trần `1–5 SV`, tối đa `1` đề tài/đợt) | Bắn đồng thời **20 luồng `POST /registrations/{id}/approve`** tranh suất cuối của cùng đề tài (và 2 GV cùng duyệt 1 SV ở 2 đề tài khác nhau) như trong `DS-04`. | Đúng **01** SV được duyệt (`200`), 19 luồng còn lại nhận `409`; `current_approved_students == max_quota`; bảng `student_period_memberships` không trùng `(student_id, period_id)`. |
| **NFR-02** | **Chống ghi đè điểm đồng thời** (`@Version` Optimistic Locking) | 02 yêu cầu `PUT /evaluations/topics/{topic}` gửi đồng thời cùng số `version` (như `DS-05`). | Yêu cầu đầu thành công (`200`), yêu cầu sau bị chặn **`409 Conflict`**, không ghi đè thầm lặng. |
| **NFR-03** | **Chống trùng giao dịch** (Idempotency) | Gửi lặp 5 yêu cầu `POST /registrations/topics/{topic}` và `POST /reports/topics/{topic}` với cùng header `Idempotency-Key`. | Chỉ tồn tại duy nhất **01 bản ghi** trong DB; các lần phát lại trả về cùng ID ban đầu. |
| **NFR-04** | **Tính bền vững & Không mất dữ liệu giao dịch** (Sự cố Loại 1: `RPO = 0`) | Ngay sau khi API đăng ký/chấm điểm trả `200`/`201`, thực hiện `docker kill nckh-qa-backend-1` rồi khởi động lại. | 100% giao dịch đã trả thành công vẫn nguyên vẹn trong MySQL InnoDB (`RPO = 0`). |
| **NFR-05** | **Phát hiện xâm nhập & Khóa tài khoản** (5 lần sai / 5 phút / IP → khóa 30p, cảnh báo `≤ 1p`) | Gửi 5 yêu cầu đăng nhập sai mật khẩu liên tiếp trong < 5 phút cho 1 tài khoản (kiểm tra `DS-01`). | Lần thứ 5 kích hoạt khóa **30 phút** (cấu hình động qua `system_configs`); lần thứ 6 dù nhập đúng mật khẩu vẫn bị từ chối; Admin nhận cảnh báo trong **≤ 01 phút**; lưu bản ghi `AuditLog` trong giao dịch độc lập `REQUIRES_NEW`. |
| **NFR-06** | **Phiên bảo mật & Hết hạn 30 phút** (`TLS 1.3`, không lưu mật khẩu thuần) | 1. Kiểm tra bảng `accounts` trong MySQL (`password_hash` dạng `$2a$`/`$2b$` BCrypt).<br>2. Giả lập/đợi phiên không hoạt động quá 30 phút.<br>3. Bật `compose.tls.yml` kiểm tra HTTPS/TLS 1.3 + cookie `Secure; HttpOnly; SameSite`. | 0 mật khẩu văn bản thuần; phiên hết hạn tự trả `401`; heartbeat SSE không tự gia hạn phiên; HTTPS dùng TLS 1.3. |
| **NFR-07** | **Phân quyền RBAC 7×5 & Cảnh báo vượt quyền** (`≥ 99.99%`, cảnh báo `≤ 1p`) | Dùng token SV gọi các endpoint Admin (`/api/v1/admin/**`), Trưởng khoa (`/periods`, `/councils/assignments`), GV (`/topics` POST, `/registrations/{id}/approve`); dùng Admin gọi endpoint xem điểm chi tiết. | 100% yêu cầu trái quyền trả **`403 Forbidden`**; ghi `AuditLog` loại `ACCESS_DENIED` và gửi cảnh báo Admin trong **≤ 01 phút**. |
| **NFR-08** | **Bảo vệ tệp & Quét mã độc fail-closed** (`100%` tệp, chặn đuôi thực thi) | 1. Tải tệp chứa chuỗi chuẩn `EICAR` lên cả 4 luồng (CV, Báo cáo, Tài liệu HD, Minh chứng khiếu nại).<br>2. Tải tệp `.exe`, `.bat`, `.sh`, `.vbs`, `.cmd`, `.msi` (kể cả đổi đuôi giả magic bytes).<br>3. Dừng container `clamav` và thử tải tệp `.pdf` sạch. | `EICAR` bị chặn **`422`** + cảnh báo Admin; đuôi cấm/sai magic bytes bị chặn **`400`/`422`**; khi `clamav` dừng phải từ chối **`503`** (fail-closed, không lưu tệp chưa quét). |
| **NFR-09** | **Bất biến nhật ký & Quyền riêng tư** (`24 tháng`, che điểm với Admin) | 1. Từ tài khoản `admin01`, gọi `GET /api/v1/admin/audit`.<br>2. Chạy trực tiếp câu lệnh SQL `UPDATE audit_logs ...` và `DELETE FROM audit_logs ...` trên MySQL. | Giá trị điểm số trả cho Admin bị che **`[MASKED]`**; trigger MySQL từ chối mọi lệnh `UPDATE`/`DELETE` trên `audit_logs`. |
| **NFR-10** | **Tiến trình nền & Phục hồi khởi động (B3)** | 1. Kiểm tra job mở/đóng cổng (`≤ 1p`), nhắc lịch hẹn (trước `30p`), đồng bộ Khoa (`≤ 5p`).<br>2. Đặt 1 bản ghi `scheduled_jobs` / `outbox_events` / `faculty_sync_tasks` về trạng thái đang dở dang, khởi động lại container `backend`. | Các job nền chạy đúng mốc đồng hồ máy chủ; khi khởi động lại, hệ thống tự đặt lại bản ghi dở dang về `PENDING` và xử lý bù **100%** không trùng lặp; job lệch `schedule_version` chuyển `SKIPPED`. |
| **NFR-11** | **Sao lưu, Khôi phục & Đối soát tệp** (`DB RPO ≤ 15p`, `File RPO ≤ 24h`, `RTO ≤ 2h`) | 1. Sao lưu DB bằng `mysqldump --single-transaction` và xóa thủ công 1 tệp vật lý trong volume lưu trữ.<br>2. Gọi tải xuống tệp đó hoặc chạy luồng đối soát checksum (`AttachmentReconciliationService`). | Khôi phục dịch vụ trong `< 30 phút` (`≤ 2 giờ`); bản ghi thiếu tệp vật lý hoặc sai SHA-256 bị đánh dấu **`UNAVAILABLE`** (trả `404`), không coi là hồ sơ hợp lệ. |
| **NFR-12** | **Độ trễ thông báo thời gian thực SSE** (`< 1.0s` ở tải chuẩn) | Mở kênh `GET /api/v1/notifications/stream`, kích hoạt gửi thông báo từ Admin/GVHD và đo thời gian nhận event trên client (tự động trong `DS-07`). | Độ trễ từ lúc commit đến khi client nhận SSE **`< 1.0 giây`**. |
| **NFR-13** | **Cấu hình động không sửa mã nguồn** (`Supportability`) | `admin01` gọi `PUT /api/v1/admin/configs/{key}` thay đổi giới hạn dung lượng tệp/số lần đăng nhập sai → kiểm chứng áp dụng ngay không cần khởi động lại server. | Giá trị mới có hiệu lực tức thời, ghi `AuditLog`, từ chối giá trị không hợp lệ (`400`). |
| **NFR-14** | **Triển khai đóng gói Docker** (`≤ 30 phút`) | Chạy `docker compose up -d --build` trên máy sạch và đo thời gian đến khi `/actuator/health` trả `UP`. | Toàn bộ stack (MySQL + Flyway + ClamAV + WireMock + Mailpit + Backend) sẵn sàng trong **≤ 30 phút**. |
| **NFR-15** | **Độ trễ & Thông lượng tải chuẩn / đỉnh** (`100–150 CCU` & `500 CCU`) | Chạy bộ kịch bản **`k6` trên Kaggle Notebook** ở **Phần 5** bên dưới (`LT-01` → `LT-05`). | Đạt 100% ngưỡng SLA: P95 xem danh sách/bảng điểm `< 1.5s`, P95 tìm kiếm/lọc `< 2.0s`, P95 tải tệp ≤ 50 MB `< 10s`, chịu đỉnh `≥ 500 CCU`, `≥ 250` tra cứu/phút, `≥ 100` đăng ký/phút, tỉ lệ lỗi `< 1%`. |

---

## 5. Kiểm tải NFR trên Kaggle Notebook bằng Grafana `k6`

### 5.1. Kiến trúc phát tải từ Kaggle vào hệ thống NCKH

Kaggle Notebook cung cấp miễn phí môi trường Linux 4 vCPU / 30 GB RAM có kết nối Internet đầu ra, rất phù hợp làm máy phát tải độc lập (không tranh CPU/RAM với Docker backend trên máy cá nhân):

```text
[Kaggle Notebook (k6 Load Generator)]
          │  HTTPS (TLS 1.3)
          ▼
[Cloudflare Quick Tunnel / Public Server URL]
          │  HTTP/HTTPS nội bộ
          ▼
[Docker Stack: Spring Boot (nckh-demo) + MySQL 8.0 + ClamAV + WireMock]
```

**Bước chuẩn bị trước khi mở Kaggle:**
1. Trên máy chạy hệ thống, khởi động stack QA (dùng `compose.mock-clamav.yml` nếu máy giới hạn RAM khi kéo tải 500 CCU, hoặc giữ ClamAV thật khi đo upload thực tế):
   ```bash
   cd nckh-demo
   docker compose -p nckh-load up -d --build
   ```
2. Mở đường hầm HTTPS công khai bằng Cloudflare Tunnel (miễn phí, không cần tài khoản) hoặc đường hầm SSH dự phòng nếu `trycloudflare.com` bị lỗi DNS (`NXDOMAIN`):
   ```bash
   # Cách 1: Cloudflare Quick Tunnel (cài 1 lần: winget install Cloudflare.cloudflared)
   cloudflared tunnel --url http://localhost:8080

   # Cách 2 (dự phòng khi trycloudflare.com trả NXDOMAIN, không cần cài thêm phần mềm):
   # Dùng serveo.net qua OpenSSH có sẵn trên Windows/macOS/Linux (chịu tải tốt >= 150 VUs).
   # Lưu ý: phiên ẩn danh hết hạn sau 10 phút; mở ngay trước khi chạy Cell 1 hoặc thêm SSH key miễn phí tại https://console.serveo.net/ssh/keys.
   ssh -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -R 80:127.0.0.1:8080 serveo.net

   # Cách 3 (khi mạng chặn cổng 22, hạn 60 phút, phù hợp smoke/upload; >= 150 VUs gói free có thể reset TCP):
   ssh -p 443 -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -R0:127.0.0.1:8080 a.pinggy.io
   ```
   Sao chép đường dẫn HTTPS nhận được (`https://<subdomain>.trycloudflare.com`, `https://<id>.serveousercontent.com` hoặc `https://<id>.free.pinggy.net`) để điền vào biến `BASE_URL` trên Kaggle. Trước khi chạy Kaggle, có thể kiểm nhanh `curl -sS <BASE_URL>/actuator/health` trả `{"status":"UP"}`.
3. Tạo Notebook mới trên [kaggle.com/code](https://www.kaggle.com/code) → mở bảng phải **Notebook Options** → bật **Internet: ON** (Accelerator để **None / CPU** là đủ).

### 5.2. Danh mục 05 Hồ sơ Kiểm tải (`LT-01` đến `LT-05`)

| Mã hồ sơ | Biến `PROFILE` | Mức tải (VUs / Thời lượng) | Chỉ tiêu NFR đối chiếu (`Supplementary Spec` Mục 5) |
| :--- | :--- | :--- | :--- |
| **LT-01** | `smoke` | `10 VUs` trong `30s` | Xác nhận kết nối tunnel, CSRF + cookie phiên 5 tài khoản SV, `http_req_failed == 0%`. |
| **LT-02** | `standard_150` | Ramp `0 → 50 → 120 → 150 → 0 VUs` (`3 phút`) | **Tải chuẩn 100–150 CCU:** `P95 xem danh sách/bảng điểm < 1500 ms`, `P95 tìm kiếm/lọc đa tiêu chí < 2000 ms`, `error < 1%`. |
| **LT-03** | `peak_500` | Ramp `0 → 150 → 350 → 500 → 0 VUs` (`4 phút`) | **Đỉnh cao điểm ≥ 500 CCU:** không sập dịch vụ (`5xx < 1%`), thông lượng đạt **`≥ 250 yêu cầu tra cứu/phút`** và **`≥ 100 giao dịch/phút`**. |
| **LT-04** | `spike_500` | Bùng nổ mở ca đăng ký: `20 → 500 VUs` trong `20s`, giữ `60s`, giảm `20s` | Kiểm chứng chống nghẽn cổ chai HikariCP/Tomcat và tự hồi phục độ trễ sau đột biến. |
| **LT-05** | `upload_50mb` | `10 VUs` tuần tự tải lên/tải xuống tệp mẫu (`5 MB` CV & `20–50 MB` báo cáo) | **SLA tệp ≤ 50 MB:** `P95 upload/download < 10000 ms` *(khuyến nghị đo trên mạng LAN/VPS tốc độ cao để tránh giới hạn băng thông upload gia đình/tunnel)*. |

---

### 5.3. Mã nguồn Kaggle Notebook (Copy-paste chạy tuần tự 05 Cell)

#### Cell 1 — Cài đặt `k6` trên Kaggle và kiểm tra `/actuator/health`

```python
import os, subprocess, urllib.request, json

# === CẤU HÌNH ĐỊA CHỈ HỆ THỐNG ĐÍCH (thay bằng URL Cloudflare Tunnel hoặc Server của bạn) ===
os.environ["BASE_URL"] = "https://YOUR-TUNNEL-SUBDOMAIN.trycloudflare.com"
os.environ["DEMO_PASSWORD"] = "Demo@123456"

# Tải và cài Grafana k6 vào /tmp/bin (không đóng gói tệp nhị phân 61 MB vào Kaggle output)
!mkdir -p /tmp/bin /kaggle/working/results
!curl -sSL https://github.com/grafana/k6/releases/download/v0.54.0/k6-v0.54.0-linux-amd64.tar.gz \
  | tar -xz -C /tmp/bin --strip-components=1 k6-v0.54.0-linux-amd64/k6
!chmod +x /tmp/bin/k6
!/tmp/bin/k6 version

# Kiểm tra hệ thống đích đang UP
health_url = os.environ["BASE_URL"].rstrip("/") + "/actuator/health"
req = urllib.request.Request(health_url, headers={"User-Agent": "nckh-kaggle-k6"})
with urllib.request.urlopen(req, timeout=15) as resp:
    body = json.loads(resp.read().decode())
    print("Health Check:", resp.status, body)
    assert resp.status == 200 and body.get("status") == "UP", "Backend chưa sẵn sàng!"
```

#### Cell 2 — Tạo kịch bản `k6` đa hồ sơ bám sát SLA & API thực tế của `nckh-demo`

```javascript
%%writefile /kaggle/working/nckh-sla-k6.js
import http from "k6/http";
import { check, group, sleep } from "k6";
import { Trend, Counter, Rate } from "k6/metrics";

/**
 * Kịch bản kiểm tải NFR cho Hệ thống Quản lý Sinh viên NCKH (UET - Nhóm 1)
 * Hỗ trợ các PROFILE: smoke | standard_150 | peak_500 | spike_500 | upload_50mb
 */
const BASE_URL = (__ENV.BASE_URL || "http://127.0.0.1:8080").replace(/\/$/, "");
const PASSWORD = __ENV.DEMO_PASSWORD || "Demo@123456";
const PROFILE = __ENV.PROFILE || "standard_150";
const UPLOAD_MB = Number(__ENV.UPLOAD_MB || 5); // Đặt 5 (CV) hoặc 50 (Báo cáo)

// Custom metrics ánh xạ trực tiếp sang SLA Mục 5.2 & 5.3 Supplementary Spec
const listDuration = new Trend("nckh_list_duration", true);        // SLA: P95 < 1500ms
const searchDuration = new Trend("nckh_search_duration", true);    // SLA: P95 < 2000ms
const authReadDuration = new Trend("nckh_auth_read_duration", true);
const uploadDuration = new Trend("nckh_upload_duration", true);    // SLA: P95 < 10000ms
const searchRequests = new Counter("nckh_search_requests");
const bizTxRequests = new Counter("nckh_biz_tx_requests");
const appErrorRate = new Rate("nckh_error_rate");

const PROFILES = {
  smoke: {
    stages: [{ duration: "30s", target: 10 }],
    thresholds: {
      http_req_failed: ["rate<0.01"],
      nckh_list_duration: ["p(95)<1500"],
      nckh_search_duration: ["p(95)<2000"],
      checks: ["rate>0.99"]
    }
  },
  standard_150: {
    stages: [
      { duration: "20s", target: 50 },
      { duration: "50s", target: 120 },
      { duration: "60s", target: 150 },
      { duration: "30s", target: 100 },
      { duration: "20s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.01"],
      nckh_error_rate: ["rate<0.01"],
      nckh_list_duration: ["p(95)<1500"],
      nckh_search_duration: ["p(95)<2000"],
      checks: ["rate>0.99"]
    }
  },
  peak_500: {
    stages: [
      { duration: "30s", target: 150 },
      { duration: "45s", target: 350 },
      { duration: "90s", target: 500 },
      { duration: "45s", target: 250 },
      { duration: "30s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.02"],
      nckh_list_duration: ["p(95)<3000"],
      nckh_search_duration: ["p(95)<4000"],
      checks: ["rate>0.98"]
    }
  },
  spike_500: {
    stages: [
      { duration: "15s", target: 20 },
      { duration: "20s", target: 500 },
      { duration: "60s", target: 500 },
      { duration: "25s", target: 20 },
      { duration: "15s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.03"],
      checks: ["rate>0.97"]
    }
  },
  upload_50mb: {
    stages: [
      { duration: "15s", target: 5 },
      { duration: "45s", target: 10 },
      { duration: "15s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.02"],
      nckh_upload_duration: ["p(95)<10000"],
      checks: ["rate>0.98"]
    }
  }
};

export const options = {
  ...(PROFILES[PROFILE] || PROFILES.standard_150),
  insecureSkipTLSVerify: true,
  summaryTrendStats: ["avg", "min", "med", "p(90)", "p(95)", "p(99)", "max"]
};

const STUDENTS = ["24020052", "24020196", "24020214", "24020097", "24020025"];
const KEYWORDS = ["LLM", "AI", "tối ưu", "mô hình", "hệ thống", "dữ liệu"];

// Tạo đệm PDF hợp lệ (%PDF-1.4 header) để vượt kiểm tra magic bytes khi đo upload
function makeDummyPdfBytes(sizeMb) {
  const header = "%PDF-1.4\n%NCKH-LOAD-TEST\n";
  const targetLen = Math.max(1024, Math.floor(sizeMb * 1024 * 1024));
  const chunk = "0123456789ABCDEF".repeat(64); // 1 KB
  let body = header;
  while (body.length < targetLen) {
    body += chunk;
  }
  return body.slice(0, targetLen);
}

const PDF_PAYLOAD = PROFILE === "upload_50mb" ? makeDummyPdfBytes(UPLOAD_MB) : null;

function loginAccount(username) {
  const jar = new http.CookieJar();
  const csrfRes = http.get(`${BASE_URL}/api/v1/auth/csrf`, { jar });
  const csrfToken = csrfRes.status === 200 ? csrfRes.json("token") : "";
  const cookies = jar.cookiesForURL(`${BASE_URL}/api/v1/auth/csrf`);
  const xsrf = cookies["XSRF-TOKEN"] ? cookies["XSRF-TOKEN"][0] : csrfToken;

  const loginRes = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    JSON.stringify({ username, password: PASSWORD }),
    {
      jar,
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-TOKEN": xsrf
      }
    }
  );
  const ok = check(loginRes, { [`setup login ${username} 200`]: (r) => r.status === 200 });
  const sessionCookies = jar.cookiesForURL(`${BASE_URL}/api/v1/auth/login`);
  const session = sessionCookies["NCKH_SESSION"] ? sessionCookies["NCKH_SESSION"][0] : "";
  const xsrfAfter = sessionCookies["XSRF-TOKEN"] ? sessionCookies["XSRF-TOKEN"][0] : xsrf;
  return ok ? { username, session, xsrf: xsrfAfter } : null;
}

export function setup() {
  const sessions = [];
  for (const u of STUDENTS) {
    const s = loginAccount(u);
    if (s && s.session) sessions.push(s);
  }
  // Lấy 01 topicId công khai để phục vụ kiểm thử xem chi tiết & giao dịch
  const tRes = http.get(`${BASE_URL}/api/v1/topics?page=0`);
  let sampleTopicId = "";
  if (tRes.status === 200) {
    const items = tRes.json("items") || [];
    if (items.length > 0) sampleTopicId = items[0].topic_id || items[0].topicId || items[0].id || "";
  }
  return { sessions, sampleTopicId };
}

export default function (data) {
  const sess = data.sessions.length > 0 ? data.sessions[(__VU - 1) % data.sessions.length] : null;
  const authHeaders = sess ? { Cookie: `NCKH_SESSION=${sess.session}; XSRF-TOKEN=${sess.xsrf}`, "X-CSRF-TOKEN": sess.xsrf } : {};

  if (PROFILE === "upload_50mb") {
    if (!sess) return;
    const formData = {
      data: http.file(
        JSON.stringify({
          phoneNumber: "0912345678",
          skills: ["Java", "k6"],
          experiences: "Load test",
          researchInterests: ["Software Engineering"]
        }),
        "data.json",
        "application/json"
      ),
      file: http.file(PDF_PAYLOAD, `cv_vu${__VU}_${__ITER}.pdf`, "application/pdf")
    };
    const upRes = http.put(`${BASE_URL}/api/v1/profile`, formData, { headers: authHeaders, timeout: "30s" });
    uploadDuration.add(upRes.timings.duration);
    bizTxRequests.add(1);
    const ok = check(upRes, { "PUT /profile multipart 200": (r) => r.status === 200 });
    appErrorRate.add(!ok);
    sleep(1);
    return;
  }

  // Nhóm 1: Xem danh sách đề tài & đợt NCKH hiện hành (SLA P95 < 1.5s)
  group("list_and_period", () => {
    const r1 = http.get(`${BASE_URL}/api/v1/topics?page=0`, { tags: { op: "list_topics" } });
    listDuration.add(r1.timings.duration);
    searchRequests.add(1);
    const ok1 = check(r1, { "GET /topics 200": (r) => r.status === 200 });
    appErrorRate.add(!ok1);

    const r2 = http.get(`${BASE_URL}/api/v1/periods/current`, { tags: { op: "current_period" } });
    listDuration.add(r2.timings.duration);
    const ok2 = check(r2, { "GET /periods/current 200": (r) => r.status === 200 });
    appErrorRate.add(!ok2);
  });

  // Nhóm 2: Tìm kiếm & lọc đa tiêu chí (SLA P95 < 2.0s)
  group("multi_criteria_search", () => {
    const kw = encodeURIComponent(KEYWORDS[(__VU + __ITER) % KEYWORDS.length]);
    const rSearch = http.get(`${BASE_URL}/api/v1/topics?keyword=${kw}&status=APPROVED&page=0`, {
      tags: { op: "search_topics" }
    });
    searchDuration.add(rSearch.timings.duration);
    searchRequests.add(1);
    const okS = check(rSearch, { "GET /topics?keyword 200": (r) => r.status === 200 });
    appErrorRate.add(!okS);

    if (data.sampleTopicId) {
      const rDet = http.get(`${BASE_URL}/api/v1/topics/${data.sampleTopicId}`, { tags: { op: "topic_detail" } });
      listDuration.add(rDet.timings.duration);
      searchRequests.add(1);
      const okD = check(rDet, { "GET /topics/{id} 200": (r) => r.status === 200 });
      appErrorRate.add(!okD);
    }
  });

  // Nhóm 3: Khối lượng công việc sau đăng nhập (Hồ sơ, Đăng ký, Thông báo, Kiểm tra điều kiện đăng ký)
  if (sess) {
    group("authenticated_student_flow", () => {
      const p = { headers: authHeaders, tags: { op: "auth_read" } };
      const rProf = http.get(`${BASE_URL}/api/v1/profile`, p);
      authReadDuration.add(rProf.timings.duration);
      const okP = check(rProf, { "GET /profile 200": (r) => r.status === 200 });
      appErrorRate.add(!okP);

      const rReg = http.get(`${BASE_URL}/api/v1/registrations`, p);
      listDuration.add(rReg.timings.duration);
      const okR = check(rReg, { "GET /registrations 200": (r) => r.status === 200 });
      appErrorRate.add(!okR);

      const rNoti = http.get(`${BASE_URL}/api/v1/notifications`, p);
      listDuration.add(rNoti.timings.duration);
      const okN = check(rNoti, { "GET /notifications 200": (r) => r.status === 200 });
      appErrorRate.add(!okN);

      if (data.sampleTopicId) {
        const rElig = http.get(`${BASE_URL}/api/v1/registrations/topics/${data.sampleTopicId}/eligibility`, p);
        bizTxRequests.add(1);
        const okE = check(rElig, { "GET /registrations/eligibility 200": (r) => r.status === 200 });
        appErrorRate.add(!okE);
      }
    });
  }

  sleep(0.5);
}
```

#### Cell 3 — Chạy tuần tự các hồ sơ kiểm tải và xuất báo cáo JSON/CSV

```python
import os, subprocess, gzip, shutil

K6 = "/tmp/bin/k6"
SCRIPT = "/kaggle/working/nckh-sla-k6.js"
OUT_DIR = "/kaggle/working/results"

def run_profile(profile_name, extra_env=None):
    env = os.environ.copy()
    env["PROFILE"] = profile_name
    if extra_env:
        env.update(extra_env)
    summary_file = f"{OUT_DIR}/{profile_name}_summary.json"
    csv_tmp = f"/tmp/{profile_name}_raw.csv"
    csv_gz = f"{OUT_DIR}/{profile_name}_raw.csv.gz"
    cmd = [
        K6, "run",
        "--summary-export", summary_file,
        "--out", f"csv={csv_tmp}",
        SCRIPT
    ]
    print(f"\n================ RUNNING PROFILE: {profile_name} ================")
    res = subprocess.run(cmd, env=env)
    print(f"Exit code ({profile_name}): {res.returncode} (0 = đạt toàn bộ threshold)")
    if os.path.exists(csv_tmp):
        with open(csv_tmp, "rb") as f_in, gzip.open(csv_gz, "wb", compresslevel=6) as f_out:
            shutil.copyfileobj(f_in, f_out)
        os.remove(csv_tmp)
        print(f"Saved {csv_gz} ({os.path.getsize(csv_gz)/1024/1024:.2f} MB)")

# 1. Smoke test xác nhận thông luồng
run_profile("smoke")

# 2. Tải chuẩn SLA (100 - 150 CCU)
run_profile("standard_150")

# 3. Tải đỉnh cao điểm (500 CCU)
run_profile("peak_500")

# 4. Kiểm thử tải lên tệp CV 4.5 MB (bật UPLOAD_MB="4.5" theo ngưỡng CV <= 5 MB)
run_profile("upload_50mb", {"UPLOAD_MB": "4.5"})
```

#### Cell 4 — Tự động tổng hợp bảng Đạt/Không đạt SLA và vẽ biểu đồ báo cáo trên Kaggle

```python
import json, glob, os
import pandas as pd
import matplotlib.pyplot as plt

OUT_DIR = "/kaggle/working/results"

def metric_val(summary, name, key):
    return summary.get("metrics", {}).get(name, {}).get(key, None)

rows = []
for path in sorted(glob.glob(f"{OUT_DIR}/*_summary.json")):
    prof = os.path.basename(path).replace("_summary.json", "")
    with open(path) as f:
        s = json.load(f)
    reqs = metric_val(s, "http_reqs", "count") or 0
    rps = metric_val(s, "http_reqs", "rate") or 0
    err_rate = (metric_val(s, "http_req_failed", "value") or 0) * 100
    p50 = metric_val(s, "http_req_duration", "med")
    p95 = metric_val(s, "http_req_duration", "p(95)")
    p99 = metric_val(s, "http_req_duration", "p(99)")
    p95_list = metric_val(s, "nckh_list_duration", "p(95)")
    p95_search = metric_val(s, "nckh_search_duration", "p(95)")
    p95_upload = metric_val(s, "nckh_upload_duration", "p(95)")
    search_rpm = (metric_val(s, "nckh_search_requests", "rate") or 0) * 60
    tx_rpm = (metric_val(s, "nckh_biz_tx_requests", "rate") or 0) * 60

    sla_pass = err_rate < 1.0
    if prof == "standard_150":
        sla_pass = sla_pass and (p95_list is not None and p95_list < 1500) and (p95_search is not None and p95_search < 2000)
    elif prof == "upload_50mb":
        sla_pass = sla_pass and (p95_upload is not None and p95_upload < 10000)

    rows.append({
        "Hồ sơ": prof,
        "Tổng Req": int(reqs),
        "RPS": round(rps, 1),
        "Tra cứu/phút": round(search_rpm, 1),
        "GD/phút": round(tx_rpm, 1),
        "Lỗi (%)": round(err_rate, 3),
        "P50 (ms)": round(p50, 1) if p50 else None,
        "P95 chung (ms)": round(p95, 1) if p95 else None,
        "P99 (ms)": round(p99, 1) if p99 else None,
        "P95 Danh sách (ms)": round(p95_list, 1) if p95_list else None,
        "P95 Tìm kiếm (ms)": round(p95_search, 1) if p95_search else None,
        "P95 Upload (ms)": round(p95_upload, 1) if p95_upload else None,
        "SLA": "ĐẠT" if sla_pass else "KHÔNG ĐẠT"
    })

df_summary = pd.DataFrame(rows)
display(df_summary)
df_summary.to_csv(f"{OUT_DIR}/nckh_sla_report.csv", index=False)

# Vẽ biểu đồ P95 Latency theo thời gian cho standard_150 và peak_500
fig, axes = plt.subplots(1, 2, figsize=(15, 5))
for ax, prof, sla_line in zip(axes, ["standard_150", "peak_500"], [1500, 2000]):
    csv_path = f"{OUT_DIR}/{prof}_raw.csv"
    if not os.path.exists(csv_path):
        csv_path = f"{OUT_DIR}/{prof}_raw.csv.gz"
    if not os.path.exists(csv_path):
        ax.set_title(f"{prof} (chưa có dữ liệu)")
        continue
    raw = pd.read_csv(csv_path, usecols=["metric_name", "timestamp", "metric_value"])
    dur = raw[raw["metric_name"] == "http_req_duration"].copy()
    dur["sec"] = (dur["timestamp"] - dur["timestamp"].min()) // 5 * 5
    agg = dur.groupby("sec")["metric_value"].agg(
        p50=lambda x: x.quantile(0.50),
        p95=lambda x: x.quantile(0.95)
    ).reset_index()
    ax.plot(agg["sec"], agg["p50"], label="P50 (ms)", color="#1f77b4")
    ax.plot(agg["sec"], agg["p95"], label="P95 (ms)", color="#d62728")
    ax.axhline(sla_line, linestyle="--", color="#2ca02c", label=f"Ngưỡng SLA ({sla_line} ms)")
    ax.set_title(f"Độ trễ HTTP — {prof}")
    ax.set_xlabel("Thời gian (giây)")
    ax.set_ylabel("Độ trễ (ms)")
    ax.grid(True, alpha=0.3)
    ax.legend()

plt.tight_layout()
plt.savefig(f"{OUT_DIR}/nckh_k6_latency_charts.png", dpi=180)
plt.show()
```

#### Cell 5 — Giám sát & tinh chỉnh phía máy chủ khi chạy `500 CCU`

Chạy song song trên máy chủ Docker trong lúc Kaggle phát tải để ghi nhận CPU, RAM và kết nối MySQL:

```bash
# Theo dõi tài nguyên container theo thời gian thực
docker stats --format "table {{.Name}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.NetIO}}"

# Kiểm tra không có lỗi 500 hoặc timeout kết nối HikariCP trong log backend
docker compose -p nckh-load logs --tail 200 backend | grep -E "ERROR|Hikari|Exception|500" || echo "Không có lỗi nghiêm trọng"
```

**Lưu ý kỹ thuật khi kiểm tải qua Kaggle:**
- **Phân biệt độ trễ mạng tunnel và độ trễ xử lý máy chủ:** Cloudflare Tunnel thêm khoảng `30–120 ms` RTT từ cụm Kaggle (US) về máy đặt tại Việt Nam; khi báo cáo nên ghi rõ cả kết quả đo từ Kaggle (mô phỏng người dùng qua Internet) và kết quả đo nội mạng Docker (`k6 run /scripts/load-test.js`) để thấy rõ độ trễ thuần của backend.
- **Tránh tự kích hoạt cơ chế khóa tài khoản (`NFR-05`):** Không dùng mật khẩu sai trong kịch bản `k6` vì 5 lần sai trong 5 phút từ cùng IP Kaggle sẽ khóa tài khoản trong 30 phút.
- **Đo tệp 50 MB (`LT-05`):** Với băng thông upload gia đình qua tunnel miễn phí, 10 luồng × 50 MB có thể nghẽn đường truyền Internet chứ không phải nghẽn Spring Boot; nên chạy thử với `UPLOAD_MB=4.5` qua tunnel trước, còn bài `50 MB` chạy trên VPS/LAN nội bộ cùng mạng Docker.
- **Tinh chỉnh khi kéo 500 CCU:** Nếu quan sát `HikariPool` chờ kết nối ở đỉnh 500 VUs, kiểm tra `spring.datasource.hikari.maximum-pool-size` (mặc định `30`) và `server.tomcat.threads.max` (mặc định `200`).

---

## 6. Biểu mẫu Tổng hợp Kết quả Kiểm thử (Test Execution Report)

| Nhóm kiểm thử | Tổng số TC | Số đạt | Số lỗi | Tỉ lệ đạt | Ghi chú / Bằng chứng đính kèm |
| :--- | :---: | :---: | :---: | :---: | :--- |
| Kiểm thử Giao diện (`UI-01`–`UI-18`) | 18 | … | … | …% | Ảnh chụp màn hình Desktop/Mobile & Console |
| Kiểm thử Chức năng (`FT-01`–`FT-28`) | 28 | … | … | …% | Log `mvn test` (21/21) & `check-demo.py` (17/17) |
| Kiểm thử Phi chức năng (`NFR-01`–`NFR-15`) | 15 | … | … | …% | Log SQL/Mailpit/ClamAV/Startup Recovery B3 |
| Kiểm tải Kaggle + `k6` (`LT-01`–`LT-05`) | 5 | … | … | …% | `nckh_sla_report.csv`, `nckh_k6_latency_charts.png` |
| **Tổng cộng** | **66** | **…** | **…** | **…%** | — |
