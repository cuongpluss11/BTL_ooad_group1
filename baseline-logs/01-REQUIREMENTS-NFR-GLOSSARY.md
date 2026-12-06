# 01 — Problem Statement, Glossary & Supplementary Specification (Report 1 Baseline)

> **Nguồn:** `Report _ Assignment 1\Problem Statement.pdf` (v2.0, 14/10/2026), `Glossary.pdf` (v2.0, 14/10/2026), `Supplementary Specification.pdf` (v2.0, 18/11/2026).

---

## 1. Phạm vi, Tác nhân & 4 Hệ thống ngoài (`Problem Statement.pdf`)

- **Loại ứng dụng:** Ứng dụng Web (Thin Client – Web Application), hỗ trợ PC, Laptop, Tablet, Smartphone trên Chrome, Edge, Firefox, Safari; 100% tiếng Việt chuẩn mực.
- **5 nhóm người dùng cuối (cộng tác nhân cha `Người dùng` = 6 tác nhân trong mô hình UC):**
  1. **Sinh viên:** Quản lý hồ sơ cá nhân, tra cứu/đăng ký đề tài, nộp báo cáo tiến độ/tổng kết, đặt lịch hẹn, xem điểm nghiệm thu, khiếu nại điểm.
  2. **Giảng viên hướng dẫn (GVHD):** Đề xuất đề tài + tiêu chí tuyển chọn, quản lý đề tài hướng dẫn, quản lý/phê duyệt/hủy phân công SV, theo dõi báo cáo + nhập điểm quá trình, gửi thông báo & tài liệu, quản lý lịch hẹn.
  3. **Thành viên Hội đồng khoa:** Phê duyệt đề tài đề xuất, xem báo cáo tổng kết & sản phẩm, chấm điểm nghiệm thu, xử lý phúc khảo.
  4. **Trưởng khoa (Chủ nhiệm khoa):** Lên lịch trình tổng thể đợt NCKH, phân công hội đồng nghiệm thu & phúc khảo, tạo báo cáo tổng kết đợt NCKH.
  5. **Quản trị viên / Trung tâm Đại học số (Admin):** Tạo/hủy ca đăng ký, đưa đề tài đã duyệt vào danh sách đăng ký & điều chỉnh chỉ tiêu, quản lý tài khoản/phân quyền RBAC 5 vai trò & khóa/mở khóa TK, soạn/gửi/thu hồi thông báo chung, xử lý/từ chối báo cáo lỗi & cấu hình tham số động.

### Bảng 4 Hệ thống ngoài (`Problem Statement.pdf` — Mục 2.2.3 trang 7)

| STT | Hệ thống ngoài | Vai trò & Ràng buộc |
| :---: | :--- | :--- |
| 1 | **CSDL Sinh viên & Giảng viên hiện có** | Truy xuất **Chỉ đọc (Read-only)** qua REST API: Họ tên, Khoa, Lớp, Khóa, GPA/CPA, Email. Không có quyền chỉnh sửa dữ liệu gốc. |
| 2 | **Hệ thống Quản lý của Khoa** | Nhận dữ liệu đề tài, GVHD và nhóm SV đã chốt ngay sau khi đóng ca đăng ký (JSON/RESTful API hoặc Excel/CSV) để Văn phòng Khoa xác nhận chính thức. |
| 3 | **Hệ thống Xác thực tập trung** | Quản lý đăng nhập an toàn qua tài khoản định danh do Nhà trường cấp. |
| 4 | **Hệ thống Email thông báo** | Tự động gửi thông báo kết quả duyệt, cảnh báo hạn nộp báo cáo, lịch hẹn/bảo vệ. |

---

## 2. Từ điển thuật ngữ & Vòng đời trạng thái chuẩn (`Glossary.pdf`)

### 2.1. Các khái niệm miền cốt lõi
- **Đợt NCKH:** Chu kỳ theo học kỳ/năm học do Trưởng khoa thiết lập lịch trình (các mốc: Đề xuất, Phê duyệt, Đăng ký, Nộp báo cáo định kỳ, Dự kiến bảo vệ/nghiệm thu, Phúc khảo) và Quản trị viên khởi tạo ca đăng ký.
- **Sĩ số nhóm / Chỉ tiêu đề tài:** Tối thiểu **01 SV**, tối đa **05 SV** / đề tài, dưới sự hướng dẫn của **01 GVHD**.
- **Nguyện vọng đăng ký:** SV được nộp nguyện vọng vào nhiều đề tài đang mở, nhưng chỉ được phê duyệt tham gia chính thức **tối đa 01 đề tài / đợt NCKH**.
- **Hồ sơ cá nhân:** Gồm thông tin học vụ gốc (chỉ đọc từ Trường: Họ tên, Khoa, Lớp, GPA/CPA) + thông tin SV tự cập nhật (kỹ năng, kinh nghiệm, lĩnh vực quan tâm, tệp CV đính kèm).
- **Lịch biểu chung:** Khung giờ dự kiến / lịch làm việc định kỳ do GVHD thiết lập làm căn cứ để SV đặt lịch hẹn.
- **Bảng điểm chi tiết / Kết quả đánh giá NCKH:** Gồm Điểm quá trình/hướng dẫn (GVHD chấm), Điểm phản biện và Điểm Hội đồng (Hội đồng khoa chấm).

### 2.2. Ba bộ vòng đời trạng thái chuẩn (`Glossary.pdf` Mục 2.5 & `Supplementary Spec` Mục 2.1)

| Thực thể | Danh sách trạng thái hợp lệ (tại mọi thời điểm chỉ có đúng 1 trạng thái) |
| :--- | :--- |
| **`ResearchTopic` (8 trạng thái)** | 1. Chờ phê duyệt (`PENDING_APPROVAL`)<br>2. Đã phê duyệt / Mở đăng ký (`APPROVED`)<br>3. Đã đủ chỉ tiêu (`FULL_QUOTA`)<br>4. Đang thực hiện (`IN_PROGRESS`)<br>5. Đang đánh giá (`UNDER_EVALUATION`)<br>6. Đã đánh giá (`EVALUATED`)<br>7. Đang khiếu nại (`UNDER_APPEAL`)<br>8. Từ chối (`REJECTED`) |
| **`TopicRegistration` (5 trạng thái)** | 1. Chờ phê duyệt (`PENDING`)<br>2. Đã phê duyệt / Tham gia (`APPROVED`)<br>3. Từ chối (`REJECTED` — gồm từ chối chủ động hoặc tự động do đề tài đủ chỉ tiêu)<br>4. Đã hủy (`CANCELLED` — hệ thống tự động hủy các đơn chờ khác khi SV trúng tuyển 1 đề tài)<br>5. Đã hủy phân công (`UNASSIGNED` — GVHD loại SV khi chưa có báo cáo/điểm quá trình) |
| **`ProgressReport` (4 trạng thái)** | 1. Chưa nộp (`NOT_SUBMITTED`)<br>2. Đúng hạn (`ON_TIME`)<br>3. Trễ hạn (`LATE`)<br>4. Đã đánh giá (`EVALUATED`) |

---

## 3. Đặc tả bổ sung — Toàn bộ NFR & Quy tắc hệ thống (`Supplementary Specification.pdf`)

### 3.1. Tính toàn vẹn dữ liệu (Mục 2.1)
1. **Trần chỉ tiêu 01–05 SV/đề tài:** Kiểm tra 100% thao tác xét duyệt; tuyệt đối không cho số SV `"Đã duyệt"` vượt `maxQuota`.
2. **Tự động đóng đề tài & từ chối đơn chờ khi đủ chỉ tiêu:** Khi đạt trần, chuyển đề tài sang `"Đã đủ chỉ tiêu"`, phát cảnh báo hết chỉ tiêu trên giao diện tra cứu, tự động chuyển mọi đơn `"Chờ phê duyệt"` còn lại của đề tài sang `"Từ chối (Đề tài đã đủ chỉ tiêu)"`.
3. **Đồng bộ nguyện vọng SV (tối đa 01 đề tài/đợt):** Khi SV được duyệt chính thức vào 1 đề tài, tự động hủy (`Đã hủy`) mọi đơn `"Chờ phê duyệt"` khác của SV đó trong cùng đợt.
4. **Chống trùng lặp giao dịch (Idempotency):** Nhấn đúp khi đăng ký đề tài hoặc nộp báo cáo chỉ tạo đúng **01 bản ghi duy nhất**.
5. **Chấm điểm nghiệm thu đồng thời:** Lưu độc lập từng đầu điểm của từng thành viên Hội đồng (không ghi đè nhau); **chỉ tự động tính điểm trung bình khi 100% thành viên phân công đã hoàn tất chấm điểm**.
6. **Tính bền vững giao dịch (Transaction Durability):** Mọi giao dịch xác nhận thành công (đăng ký, phê duyệt SV, nhập điểm) phải ghi bền vững trước khi trả kết quả; **Sự cố loại 1: `RPO = 0`**.
7. **Tính toàn vẹn sau khôi phục (Post-Recovery Data Integrity):** Sau restore phải kiểm tra chỉ tiêu đề tài, không trùng SV nhiều đề tài/đợt, không sai lệch điểm; bản ghi tham chiếu tệp bị thiếu phải bị đánh dấu không khả dụng, không coi là hồ sơ hoàn chỉnh.

### 3.2. Quy tắc nghiệp vụ xuyên suốt (Mục 2.2)
1. **Khóa trường cốt lõi theo trạng thái đề tài:** Khi `Chờ phê duyệt`, GVHD sửa được toàn bộ; khi `Đã phê duyệt`, khóa cứng trường cốt lõi (**Tên đề tài, mục tiêu nghiên cứu, chỉ tiêu tối đa**), chỉ cho cập nhật thông tin phụ trợ (tài liệu tham khảo, ghi chú hướng dẫn).
2. **Xóa/hủy phân công SV:** Chỉ cho phép nếu SV **chưa phát sinh báo cáo định kỳ hoặc điểm quá trình**; khi hủy thành công trong thời gian mở đợt thì tự động trừ `currentApprovedStudents` đi `01`.
3. **Bắt buộc nhập lý do:** Mọi thao tác từ chối/hủy bỏ (HĐ từ chối đề tài, GV từ chối lịch hẹn, Admin khóa TK hoặc từ chối báo cáo lỗi; GV từ chối đơn SV) bắt buộc nhập lý do; chặn lưu nếu để trống.
4. **Phúc khảo độc lập:** Cổng gửi khiếu nại chỉ mở trong **07 ngày làm việc** kể từ ngày công bố kết quả; **thành viên Hội đồng phúc khảo không được trùng với thành viên Hội đồng chấm ban đầu** (và GVHD không được tham gia cả 2 hội đồng của đề tài mình hướng dẫn).

### 3.3. Tiến trình chạy ngầm tự động (Mục 2.3)
1. **Đóng/mở cổng nghiệp vụ tự động** (Đề xuất đề tài, Đăng ký đề tài, Nộp báo cáo, Khiếu nại điểm): trong vòng **≤ 01 phút** khi chạm mốc lịch trình đợt.
2. **Kiểm tra & gắn nhãn báo cáo trễ hạn:** Ngay sau hạn nộp báo cáo định kỳ, tự động chuyển nhóm chưa nộp sang `"Chưa nộp"`; gắn nhãn `"Nộp trễ hạn"` cho **100%** tệp tải lên sau hạn.
3. **Nhắc lịch hẹn trao đổi:** Tự động gửi thông báo Web + Email **trước 30 phút** cho cả SV và GVHD đối với lịch hẹn đã xác nhận.
4. **Đồng bộ sang Hệ thống Quản lý Khoa:** Trong vòng **≤ 05 phút** sau khi ca đăng ký đóng, tự động kết xuất & đẩy danh sách đề tài, GVHD, nhóm SV đã chốt.
5. **Xử lý bù khi gián đoạn (Fallback):** Khi hệ thống khởi động lại sau sự cố hạ tầng, tự động quét và xử lý bù **100%** các mốc đóng/mở ca, cập nhật hạn nộp và thông báo bị lỡ.

### 3.4. Ghi nhật ký — Logging (Mục 2.4)
- **Phạm vi 100% bắt buộc:** Đăng nhập thành công & thất bại; đề xuất, sửa, phê duyệt/từ chối đề tài; phê duyệt hoặc xóa/hủy phân công SV; tải lên báo cáo và tài liệu; nhập/sửa điểm quá trình, nghiệm thu, phúc khảo; thay đổi trạng thái do tiến trình tự động; tạo/hủy ca đăng ký, thu hồi thông báo và khóa/mở khóa tài khoản của Admin.
- **Trường bắt buộc mỗi bản ghi:** Timestamp chính xác, định danh tài khoản hoặc tiến trình thực hiện, địa chỉ IP, vai trò, hành động thực hiện, dữ liệu trước và sau thay đổi (đối với điểm số và trạng thái).
- **Lưu trữ & Bất biến:** Lưu tối thiểu **24 tháng**; **chỉ Quản trị viên** có quyền tra cứu; **tuyệt đối không ai (kể cả Admin)** được sửa/xóa bản ghi.

### 3.5. Bảo mật — Security (Mục 2.5)
- **2.5.1 Định danh:** ≥ **99.99%** thời gian xác định đúng danh tính và vai trò trước khi cho phép thực hiện UC.
- **2.5.2 Xác thực & Phiên:** Tài khoản định danh Nhà trường; phiên dùng **Token bảo mật**; tuyệt đối **không lưu mật khẩu văn bản thuần** tại CSDL nội bộ; phiên tự động hết hạn sau **30 phút** không hoạt động; **100% HTTPS (TLS 1.3)**.
- **2.5.3 Ma trận phân quyền RBAC (7 nhóm dữ liệu × 5 vai trò):**

| Chức năng / Dữ liệu | Sinh viên | Giảng viên | Thành viên HĐ Khoa | Trưởng khoa | Quản trị viên |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Thông tin đề tài NCKH** | Xem, Tra cứu | Đề xuất mới, Sửa đề tài của mình (theo trạng thái) | Xem chi tiết, Phê duyệt / Từ chối | Xem toàn khoa, Phê duyệt | Đưa vào ca đăng ký, Sửa chỉ tiêu |
| **Hồ sơ cá nhân** | Xem, tạo, sửa hồ sơ của mình | Xem hồ sơ SV đăng ký vào đề tài của mình | Không truy cập | Không truy cập | Không truy cập |
| **Đăng ký & Nhóm SV** | Đăng ký, Xem nhóm của mình | Xem DS đăng ký, Phê duyệt, Xóa/Hủy phân công SV | Xem theo đề tài được phân công | Xem thống kê toàn khoa | Xem toàn hệ thống |
| **Báo cáo & Tài liệu** | Nộp báo cáo, Tải tài liệu của nhóm | Đăng tải tài liệu, Xem/Nhận xét báo cáo của nhóm | Xem hồ sơ, báo cáo tổng kết và sản phẩm | Xem báo cáo tổng hợp đợt | Không truy cập nội dung chuyên môn |
| **Điểm số & Phúc khảo** | Xem điểm nhóm mình, Gửi đơn khiếu nại | Nhập điểm quá trình / hướng dẫn | Nhập điểm nghiệm thu, Xử lý phúc khảo | Phân công hội đồng, Xem thống kê điểm, Tạo báo cáo đợt | **Không có quyền xem/sửa điểm** |
| **Lịch trình & Lịch hẹn** | Xem lịch đợt, Đặt lịch hẹn với GVHD | Cấu hình lịch rảnh, Phản hồi lịch hẹn | Xem lịch bảo vệ | Lên lịch trình đợt NCKH | Tạo / Hủy ca đăng ký theo lịch |
| **Thông báo & Quản trị** | Xem thông báo, Báo cáo lỗi | Gửi thông báo cho nhóm SV hướng dẫn | Xem thông báo, Báo cáo lỗi | Xem thông báo, Báo cáo lỗi | Gửi/Thu hồi thông báo chung, Xử lý lỗi, Phân quyền, Khóa/Mở TK |

- **2.5.4 Bảo vệ tệp (Immunity):** Tự động quét **100%** tệp báo cáo tiến độ, báo cáo tổng kết, minh chứng khiếu nại và tài liệu (cập nhật định nghĩa virus/worms/Trojan **hằng ngày**); chặn và xóa ngay tệp thực thi nguy hiểm (`.exe, .bat, .sh, .vbs, .cmd, .msi`); cảnh báo Admin nếu phát hiện mã độc.
- **2.5.5 Phát hiện xâm nhập (Intrusion Detection):**
  - *Lỗi xác thực lặp lại:* Sai **05 lần liên tiếp trong 05 phút** từ cùng 1 IP → khóa tạm *(ghi gốc: 20 phút, chờ 30 phút thử lại — xem `R-02`)* và gửi cảnh báo cho Admin trong **≤ 01 phút**.
  - *Lỗi ủy quyền:* ≥ **99.99%** thời gian chặn thao tác vượt quyền và cảnh báo Admin trong **≤ 01 phút**.
- **2.5.6 Quyền riêng tư (≥ 99.999%):**
  - Điểm & nhận xét nghiệm thu chỉ hiển thị cho nhóm SV đề tài đó, GVHD trực tiếp, HĐ chấm và Trưởng khoa; **tuyệt đối ẩn với SV trước thời điểm công bố chính thức**.
  - GPA/CPA & SĐT sinh viên chỉ hiển thị cho chính SV và GVHD đề tài SV đã nộp đơn.
- **2.5.7 Bảo trì:** Nâng cấp không làm thay đổi ma trận phân quyền; thực hiện giờ thấp điểm, thông báo trước **≥ 24 giờ**.

### 3.6. Khả dụng, Độ tin cậy, Hiệu suất, Hỗ trợ & Ràng buộc (Mục 3–7)

| Nhóm | Chỉ tiêu định lượng bắt buộc |
| :--- | :--- |
| **Usability (Mục 3)** | 100% tiếng Việt; ≥ 90% người mới làm quen ≤ 10 phút; tra cứu ≤ 1 phút; đăng ký/nộp báo cáo ≤ 2 phút; duyệt 1 SV ≤ 30 giây; ≤ 03 cú nhấp chuột từ trang chính; thanh tiến độ & Badge màu; thông báo lỗi tiếng Việt rõ nguyên nhân & hướng khắc phục. |
| **Reliability (Mục 4)** | Uptime **≥ 99.5%/tháng**; bảo trì định kỳ **≤ 04 giờ/tháng**.<br>Sao lưu: Full backup DB lúc **02:00 AM hằng ngày** + Transaction/Binary log **≤ 15 phút** + File backup **≤ 24 giờ** tại kho độc lập.<br>**Sự cố loại 1** (lỗi app/process, lưu trữ còn nguyên): **`RPO = 0`**.<br>**Sự cố loại 2** (mất lưu trữ chính): **DB `RPO ≤ 15 phút`**, **Tệp `RPO ≤ 24 giờ`**.<br>**`RTO ≤ 02 giờ`** cho dịch vụ cốt lõi. |
| **Capacity (Mục 5.1)** | **≥ 500 CCU** giờ cao điểm; **≥ 10.000 SV**, **≥ 500 GV**, **≥ 300 đề tài/năm học**; kho tệp **≥ 100 GB/năm học**. |
| **Latency (Mục 5.2)** | Ở tải chuẩn (**100–150 CCU**): 95% xem danh sách/bảng điểm **< 1.5s**; 95% tìm kiếm/lọc đa tiêu chí **< 2.0s**; 95% tải lên/xuống tệp ≤ 50MB **< 10s**; thông báo thời gian thực **< 1.0s**; đóng/mở cổng **≤ 01 phút**; đồng bộ Khoa **≤ 05 phút**. |
| **Throughput (Mục 5.3)** | **≥ 100 giao dịch đăng ký/xét duyệt/phút** và **≥ 250 yêu cầu tra cứu/phút** giờ cao điểm. |
| **Supportability (Mục 6)** | Cấu hình tham số động qua UI Admin không sửa code (mốc giai đoạn, trần 1–5 SV, dung lượng tệp tối đa 50MB / CV 5MB, hạn phúc khảo 07 ngày); kiến trúc mô-đun; triển khai qua **Docker trong ≤ 30 phút**. |
| **Constraints (Mục 7)** | Web app chạy Chrome/Edge/Firefox/Safari; Read-only REST API với CSDL Trường; xuất JSON/RESTful API hoặc Excel/CSV sang Khoa; Docker migration Cloud/On-Premise ≤ 30 phút; nâng cấp 2–4 lần/năm; tuân thủ Luật An ninh mạng VN. |
