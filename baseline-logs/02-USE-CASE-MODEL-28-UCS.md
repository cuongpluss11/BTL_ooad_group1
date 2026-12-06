# 02 — Mô hình Ca sử dụng: Toàn bộ 28 Use Case (`Use Case Model.pdf`)

> **Nguồn:** `Report _ Assignment 1\Use Case Model.pdf` & `Report _ Assignment 2\Use Case Model.pdf` (2 file giống nhau 100%, MD5 `101c7b496fd87d7bffd964718f9fb075`, v2.0, 92 trang, gồm ảnh sơ đồ tổng quan `Hình 1` trang 13 và 28 đặc tả `3.1`–`3.28`).

---

## 1. Cấu trúc Tác nhân & Quan hệ Ca sử dụng (trích từ ảnh `Hình 1` trang 13)

### 1.1. Hệ thống 6 Tác nhân & Kế thừa (Generalization)
- **Tác nhân cha:** `Người dùng` (4 UC chung: `Đăng nhập`, `Tra cứu đề tài`, `Xem thông báo`, `Báo cáo lỗi hệ thống`).
- **4 Tác nhân kế thừa từ `Người dùng`:**
  1. `Sinh viên` ──▷ `Người dùng` (+6 UC)
  2. `Giảng viên` ──▷ `Người dùng` (+7 UC)
  3. `Thành viên hội đồng khoa` ──▷ `Người dùng` (+3 UC)
  4. `Trưởng khoa` ──▷ `Người dùng` (+3 UC)
- **Tác nhân độc lập (KHÔNG kế thừa từ `Người dùng` trên sơ đồ `Hình 1`):**
  5. `Quản trị viên` (5 UC quản trị; lưu ý vẫn dùng `SignInForm` để đăng nhập).

### 1.2. Toàn bộ 7 quan hệ `<<Include>>` và `<<Extend>>` trên ảnh `Hình 1`

| Loại | Ca sử dụng nguồn | Quan hệ | Ca sử dụng đích | Extension Point (nếu có) |
| :--- | :--- | :---: | :--- | :--- |
| Include | `Đăng ký đề tài` | `--<<Include>>-->` | `Hiển thị danh sách đề tài` | — |
| Extend | `Cảnh báo hết chỉ tiêu` | `--<<Extend>>-->` | `Đăng ký đề tài` | `Số chỉ tiêu = 0` |
| Extend | `Lọc đề tài` | `--<<Extend>>-->` | `Tra cứu đề tài` | `Chọn "Lọc đề tài"` |
| Include | `Phê duyệt đề tài` | `--<<Include>>-->` | `Xem chi tiết đề tài` | — |
| Include | `Theo dõi báo cáo` | `--<<Include>>-->` | `Chấm điểm` | — |
| Include | `Đánh giá đề tài` | `--<<Include>>-->` | `Chấm điểm` | — |
| Include | `Phúc khảo` | `--<<Include>>-->` | `Chấm điểm` | — |
| Extend | `Khóa/Mở khóa tài khoản` | `--<<Extend>>-->` | `Quản lý người dùng` | `Khóa/Mở tài khoản` |

*(Ghi chú: 5 UC phụ trợ `Hiển thị danh sách đề tài`, `Cảnh báo hết chỉ tiêu`, `Lọc đề tài`, `Xem chi tiết đề tài`, `Chấm điểm`, `Khóa/Mở khóa tài khoản` được gộp mô tả bên trong các UC chính tương ứng — tổng số UC chính được đặc tả là **28 UC** `3.1`–`3.28`.)*

---

## 2. Bảng tổng hợp 28 Use Case & Trạng thái Phân tích ở Report 2

- **19 UC ĐÃ phân tích** trong `Phân tích ca sử dụng .pdf` (`2.1`–`2.19`) được ghi rõ mã ánh xạ (`PT 2.x`).
- **9 UC CHƯA phân tích** trong `Phân tích ca sử dụng .pdf` được đánh dấu **`CHƯA PHÂN TÍCH R2`** — các pha sau bắt buộc xem kỹ phần chi tiết bên dưới để không bỏ sót!

| Mã UC | Tên Use Case | Tác nhân | Trạng thái ở `Phân tích ca sử dụng` (R2) | Ràng buộc / Điểm đặc biệt nổi bật |
| :--- | :--- | :--- | :--- | :--- |
| **3.1** | Đăng nhập | Người dùng | Đã phân tích (`PT 2.1`) | Ghi dùng `passwordHash`, Token 30p, khóa tạm khi sai nhiều lần *(xem xung đột `R-01`)* |
| **3.2** | Tra cứu đề tài | Người dùng | Đã phân tích (`PT 2.2`) | Tìm kiếm gần đúng, lọc đa tiêu chí (`Extend: Lọc đề tài`), phân trang, không sửa dữ liệu |
| **3.3** | **Xem thông báo** | Người dùng | **`CHƯA PHÂN TÍCH R2`** | Sắp mới → cũ, phân biệt chưa đọc/đã đọc, click mở chuyển sang `"Đã đọc"`, real-time không cần F5 |
| **3.4** | **Báo cáo lỗi hệ thống** | Người dùng | **`CHƯA PHÂN TÍCH R2`** | **Cho phép truy cập dù CHƯA đăng nhập** (nhập email nhận phản hồi); lưu DB chuyển Admin |
| **3.5** | Quản lý hồ sơ cá nhân | Sinh viên | Đã phân tích (`PT 2.3`) | CV `.pdf/.png/.jpg` **≤ 5MB**; chỉ SV và GVHD đề tài SV đăng ký được xem |
| **3.6** | Đăng ký đề tài | Sinh viên | Đã phân tích (`PT 2.4`) | `Include` Hiển thị DS, `Extend` Cảnh báo hết chỉ tiêu; Idempotency 1 đơn/lần; tự khóa khi hết ca; chặn nếu đã trúng tuyển hoặc trùng đơn chờ |
| **3.7** | Nộp báo cáo | Sinh viên | Đã phân tích (`PT 2.5`) | `.pdf/.docx/.rar/.zip` **≤ 50MB**; quá hạn vẫn cho nộp nhưng gắn `"Nộp trễ hạn"`; báo GVHD |
| **3.8** | Đặt lịch hẹn | Sinh viên | Đã phân tích (`PT 2.16`) | Xem lịch biểu chung GVHD; Online/Offline; trạng thái `"Chờ phản hồi"`; nhắc trước 30p |
| **3.9** | **Xem kết quả** | Sinh viên | **`CHƯA PHÂN TÍCH R2`** | Xem điểm quá trình, hướng dẫn, nghiệm thu; **chặn nếu chưa đến thời điểm công bố**; chỉ nhóm SV đề tài đó được xem |
| **3.10** | Khiếu nại điểm | Sinh viên | Đã phân tích (`PT 2.6`) | Chỉ mở **07 ngày làm việc** sau công bố; đính minh chứng `.pdf/.docx/.zip`; đổi trạng thái đề tài sang `"Đang khiếu nại"`; cấp mã theo dõi |
| **3.11** | Đề xuất đề tài nghiên cứu | Giảng viên | Đã phân tích (`PT 2.7`) | Chỉ tiêu **01–05 SV**, lịch biểu chung, hỗ trợ định dạng LaTeX/Beamer; lưu `"Chờ phê duyệt"`; báo HĐ khoa |
| **3.12** | Phê duyệt sinh viên | Giảng viên | Đã phân tích (`PT 2.8`) | Kiểm tra chỉ tiêu + duyệt trong cùng 1 transaction; hủy đơn chờ khác của SV; nếu chạm trần → `"Đã đủ chỉ tiêu"` + tự từ chối đơn chờ còn lại của đề tài; từ chối bắt buộc nhập lý do |
| **3.13** | Quản lý đề tài hướng dẫn | Giảng viên | Đã phân tích (`PT 2.17`) | Nếu `Chờ phê duyệt` sửa toàn bộ; nếu `Đã phê duyệt` khóa trường cốt lõi, chỉ sửa phụ trợ + tải/xóa tài liệu HD (`.pdf/.docx/.pptx/.zip/.rar` **≤ 50MB**) |
| **3.14** | **Quản lý danh sách SV tham gia** | Giảng viên | **`CHƯA PHÂN TÍCH R2`** | Xem hồ sơ SV trong nhóm; **Xóa/Hủy phân công SV** (bắt buộc Popup xác nhận; chỉ cho phép khi SV **chưa phát sinh báo cáo tiến độ hoặc điểm quá trình**; báo SV) |
| **3.15** | Theo dõi báo cáo | Giảng viên | Đã phân tích (`PT 2.9`) | `Include: Chấm điểm`; xem/tải báo cáo, nhập điểm quá trình + nhận xét → `"Đã đánh giá"`; nếu `"Chưa nộp"` có nút `"Gửi nhắc nhở"` |
| **3.16** | **Gửi thông báo** | Giảng viên | **`CHƯA PHÂN TÍCH R2`** | Soạn & gửi thông báo real-time tới nhóm SV mình trực tiếp hướng dẫn (tiêu đề, nội dung, nhóm nhận bắt buộc) |
| **3.17** | Quản lý lịch hẹn | Giảng viên | Đã phân tích (`PT 2.18`) | Xác nhận (`"Đã xác nhận"`, đặt nhắc trước 30p) hoặc Từ chối (nhập lý do, `"Đã từ chối"`); báo SV |
| **3.18** | Phê duyệt đề tài | TV HĐ khoa | Đã phân tích (`PT 2.10`) | `Include: Xem chi tiết đề tài`; duyệt → `"Đã phê duyệt"` chuẩn bị công khai; từ chối bắt buộc nhập lý do |
| **3.19** | Đánh giá đề tài | TV HĐ khoa | Đã phân tích (`PT 2.11`) | `Include: Chấm điểm`; kiểm tra phân công + GVHD không được chấm đề tài mình HD; lưu điểm độc lập; đủ 100% TV HĐ → tính trung bình & chuyển `"Đã đánh giá"` |
| **3.20** | Phúc khảo | TV HĐ khoa | Đã phân tích (`PT 2.12`) | Kiểm tra độc lập (không trùng HĐ ban đầu, không phải GVHD); bắt buộc có nhận xét giải trình; **lưu lại điểm cũ đối chiếu**; đơn → `"Đã xử lý"`; báo SV |
| **3.21** | Lên lịch trình các đợt NCKH | Trưởng khoa | Đã phân tích (`PT 2.13`) | Nhập đầy đủ mốc thời gian đợt; lưu `"Đã công bố"`; tự động đóng/mở cổng các UC khác; gửi thông báo toàn khoa; Admin dựa vào lịch để tạo ca |
| **3.22** | Phân công hội đồng | Trưởng khoa | Đã phân tích (`PT 2.14`) | Phân công HĐ nghiệm thu (đề tài) hoặc HĐ phúc khảo (đơn khiếu nại) + thứ tự buổi làm việc; kiểm tra xung đột lợi ích theo **định danh thực tế** (không trùng GVHD, không trùng HĐ cũ, số TV đạt tối thiểu, **Trưởng khoa không tự phân công mình nếu thiếu xác nhận độc lập**); kiểm tra cả lúc phân công lẫn lúc chấm |
| **3.23** | **Tạo báo cáo đợt NCKH** | Trưởng khoa | **`CHƯA PHÂN TÍCH R2`** | Chọn đợt + chỉ tiêu thống kê + định dạng xuất file; xem trước kèm biểu đồ trực quan; xuất file, ghi nhật ký báo cáo, chuyển đợt sang `"Đã tổng kết báo cáo"`, gửi thông báo tới Admin/Cấp trên |
| **3.24** | Quản lý người dùng | Quản trị viên | Đã phân tích (`PT 2.19`) | `Extend: Khóa/Mở khóa tài khoản`; sửa quyền RBAC; mở báo cáo vi phạm để xác minh rồi khóa (bắt buộc lý do + xác nhận); mở khóa; **giữ nguyên dữ liệu lịch sử** của TK bị khóa; ghi nhật ký & báo người dùng |
| **3.25** | **Quản lý danh sách đề tài** | Quản trị viên | **`CHƯA PHÂN TÍCH R2`** | Đưa đề tài đã được HĐ duyệt vào danh sách đăng ký của ca; **sửa chỉ tiêu đề tài** (số nguyên dương và **≥ số SV đã đăng ký**) |
| **3.26** | **Quản lý thông báo** | Quản trị viên | **`CHƯA PHÂN TÍCH R2`** | Tạo & gửi thông báo tới các nhóm người dùng; **Thu hồi thông báo** (bắt buộc xác nhận, ẩn thông báo khỏi người nhận) |
| **3.27** | **Phản hồi báo cáo yêu cầu** | Quản trị viên | **`CHƯA PHÂN TÍCH R2`** | Xem báo cáo lỗi (kèm tệp đính kèm) → Tiếp nhận (`"Đang xử lý"`, báo người gửi) → nhập kết quả hoàn thành (`"Đã xử lý"`) hoặc Từ chối kèm lý do (`"Từ chối"`) |
| **3.28** | Quản lý ca đăng ký | Quản trị viên | Đã phân tích (`PT 2.15`) | Tạo ca theo lịch đợt chưa có ca + thiết lập số SV tối thiểu duy trì đề tài (`"Chưa mở"`); **Hủy ca đang mở** (`"Đã hủy"`, có xác nhận); báo GV & SV; khi ca đóng tự động đồng bộ DS đề tài & nhóm SV đã duyệt sang Khoa |

---

## 3. Chi tiết Luồng thay thế & Quy tắc quan trọng của 9 UC CHƯA phân tích ở Report 2

*(Các agent thiết kế pha sau cần đặc biệt lưu ý 9 UC này vì `Phân tích ca sử dụng .pdf` không vẽ Sequence/VOPC cho chúng)*:

1. **UC 3.3 — Xem thông báo:** Danh sách sắp mới → cũ, phân biệt chưa đọc/đã đọc; rỗng hiển thị `"Bạn chưa có thông báo mới nào"`; click thông báo chuyển trạng thái sang `"Đã đọc"`; cập nhật thời gian thực không cần reload (khớp `INotificationSystem.markAsRead` + SSE).
2. **UC 3.4 — Báo cáo lỗi hệ thống:** **Tiền điều kiện đặc biệt: truy cập được kể cả khi CHƯA đăng nhập** (nếu chưa đăng nhập phải nhập `senderEmail` để nhận phản hồi); lưu `SystemErrorReport` vào DB cho Admin xử lý. *(Lưu ý bảo mật: endpoint này thuộc ngoại lệ public trong `SecurityFilterChain`, cần chống spam/validate tệp nếu có đính kèm!)*
3. **UC 3.9 — Xem kết quả:** Nếu chưa chấm hoặc chưa tới thời điểm công bố (`resultPublishDate`), hiển thị `"Kết quả đánh giá chưa được công bố"`. Chỉ SV thuộc nhóm nghiên cứu đó mới được xem (object-level authorization).
4. **UC 3.14 — Quản lý danh sách sinh viên tham gia:** GVHD xem hồ sơ SV trong nhóm; nếu chọn Xóa/Hủy phân công → hiển thị Popup xác nhận → kiểm tra SV chưa có `ProgressReport` hay `processScore` → chuyển trạng thái `TopicRegistration` sang `"Đã hủy phân công"`, trừ `currentApprovedStudents` đi 1 (nếu trong thời gian mở đợt), giải phóng `StudentPeriodMembership`, ghi `AuditLog` và gửi thông báo cho SV.
5. **UC 3.16 — Gửi thông báo (GVHD):** GVHD chỉ được chọn nhóm SV do chính mình phụ trách; bắt buộc tiêu đề, nội dung, nhóm nhận; gửi real-time qua `INotificationSystem.broadcastNotification`.
6. **UC 3.23 — Tạo báo cáo đợt NCKH (Trưởng khoa):** Chọn đợt + tiêu chí thống kê + định dạng file; hệ thống tổng hợp số liệu & vẽ biểu đồ xem trước; xuất file, ghi nhật ký xuất báo cáo, cập nhật trạng thái đợt `"Đã tổng kết báo cáo"`, gửi thông báo Admin/Cấp trên.
7. **UC 3.25 — Quản lý danh sách đề tài (Admin):** Đưa đề tài `"Đã phê duyệt"` vào ca đăng ký; cho phép sửa `maxQuota` với ràng buộc **nguyên dương và `≥ số SV đã đăng ký`** (vẫn nằm trong phạm vi 1–5 SV cấu hình hệ thống).
8. **UC 3.26 — Quản lý thông báo (Admin):** Soạn & gửi thông báo theo nhóm người dùng; nhánh **Thu hồi thông báo** yêu cầu hộp thoại xác nhận → gọi `INotificationSystem.revokeNotification`, ghi `AuditLog`, ẩn trên Web và hủy lượt gửi Email chưa gửi.
9. **UC 3.27 — Phản hồi báo cáo yêu cầu (Admin):** Vòng đời `SystemErrorReport`: Mới → Admin chọn Tiếp nhận (`"Đang xử lý"`, lưu người xử lý & thời gian, báo người gửi) → nhập kết quả (`"Đã xử lý"`, báo người gửi); hoặc Từ chối kèm lý do (`"Từ chối"`, báo người gửi). Lưu ý báo cáo lỗi có thể có tệp đính kèm (`attachmentUrl`).
