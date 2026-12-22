# Phân chia công việc Kiểm thử và Rà soát giao diện (Nhóm 1)

Tài liệu này phân công 04 hạng mục kiểm thử và hoàn thiện còn lại cho 05 thành viên Nhóm 1 dựa trên trạng thái kiểm thử đã xác nhận tại [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md), bám sát bộ kịch bản chi tiết trong [`KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md) và mảng hệ thống con từng thành viên phụ trách ở [`PHAN-CHIA-CONG-VIEC-THIET-KE-HE-THONG-CON.md`](PHAN-CHIA-CONG-VIEC-THIET-KE-HE-THONG-CON.md).

Phạm vi phân công gồm:
1. **Kiểm thử giao diện chuyên sâu (`UI-01`–`UI-18`):** mở rộng từ đợt kiểm thử nền trên Chrome (`0325ff8`) ra đủ 18 ca UI, 4 kích thước màn hình và đa trình duyệt.
2. **Kiểm thử phi chức năng chuyên sâu (`BG-01`–`BG-05`, `FI-01`–`FI-05`, `RCV-01`–`RCV-05`):** tiến trình nền hẹn giờ (nhắc lịch trước 30 phút, hết hạn phiên/khóa 30 phút, chuyển giai đoạn), tiêm lỗi dịch vụ ngoài và phục hồi sự cố.
3. **Kiểm tải từ xa trên Kaggle Notebook bằng Grafana `k6` (`LT-01`–`LT-05`):** chạy đủ 05 hồ sơ (`smoke`, `standard_150`, `peak_500`, `spike_500`, `upload_50mb`), thu thập biểu đồ độ trễ và tài nguyên `docker stats`.
4. **Rà soát và sửa câu chữ mang văn phong AI trên giao diện (Tiếng Việt & Tiếng Anh):** kiểm tra các tệp `static/js/**`, `index.html`, `messages-en.js` và thông điệp trả về từ backend theo chuẩn [`.agents/rules/humanizer.md`](../.agents/rules/humanizer.md).

---

## 1. Trạng thái kiểm thử đã chạy (không cần làm lại)

Các đợt dưới đây đã chạy thực tế trên stack QA sạch và đã cập nhật vào [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md) cùng Báo cáo cài đặt thử nghiệm hệ thống (`v1.1`). Các thành viên lấy mốc này làm nền để không chạy trùng:

| Cấp độ | Phạm vi đã xác minh | Bản mã | Kết quả đã chốt | Bằng chứng |
| :--- | :--- | :---: | :--- | :--- |
| **Cấp độ 1** | `mvn -B test` & `node --check` | `e238158` | `34/34` ca `@Test` PASS (`0` lỗi); `39/39` tệp JS đạt `0` lỗi | [Log 25](../baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md) |
| **Cấp độ 2 (API E2E)** | `scripts/check-demo.py` (ClamAV thật) | `e238158` | `20/20` nhóm PASS trong `53` giây, SSE `0,364s`, phủ `19/19` UC lõi + `9` UC bổ sung | [TESTING-PLAN.md](../nckh-demo/TESTING-PLAN.md#42-cấp-độ-2-biên-bản-e2e-và-kiểm-thử-trình-duyệt-chrome) |
| **Cấp độ 2 (UI nền)** | Chrome headless (Playwright) | `0325ff8` | Desktop `1440×900` & Mobile `390×844` không tràn ngang, VI/EN, 05 tài khoản vai trò, SSE gửi/thu hồi `927 ms` | [`level2-0325ff8/RESULTS.md`](../nckh-demo/evidence/level2-0325ff8/RESULTS.md) |
| **Cấp độ 3** | `scripts/check-level3.py` | `e238158` | `5/5` PASS (`CONC-01`–`CONC-03`, `REC-01` `12,25s`, `REC-02` RTO `7,33s`) | [`level3-e238158/RESULTS.md`](../nckh-demo/evidence/level3-e238158/RESULTS.md) |
| **Cấp độ 4** | `scripts/check-level4.py` + `compose.tls.yml` | `e238158` | `5/5` PASS (`SEC-01`–`SEC-05`, `TLSv1.3`, ClamAV fail-closed `503`, `SQLSTATE 45000`) | [`level4-e238158/RESULTS.md`](../nckh-demo/evidence/level4-e238158/RESULTS.md) |
| **Cấp độ 5 (nội mạng)** | `scripts/load-test.js` (`150 VUs`, `80s`) | `06/12/2026` | `31.857` req (`395,3 req/s`), `0,00%` lỗi, `p(95) = 290,69 ms`, `p(99) = 383,86 ms` | [Log 17 Mục 4.6](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md#46-06122026--mở-rộng-theo-srscsdl--mở-rộng-demoqa-hoàn-thiện-mục-63--đo-tải-sla-k6) |

---

## 2. Bảng phân công tổng thể 05 thành viên

Mỗi thành viên nhận đủ cả 04 nhóm đầu việc (UI chuyên sâu, NFR nền/tiêm lỗi/phục hồi, kiểm tải Kaggle `k6` và rà soát câu chữ giao diện trên đúng các màn hình thuộc mảng phụ trách):

| Thành viên (MSSV) | 1. Kiểm thử UI chuyên sâu (`UI-01`–`UI-18`) | 2. NFR nền, Tiêm lỗi & Phục hồi (`TESTING-PLAN.md` Mục 5) | 3. Kiểm tải Kaggle `k6` (`LT-01`–`LT-05`) | 4. Tệp giao diện cần rà soát câu chữ AI (VI & EN) |
| :--- | :--- | :--- | :--- | :--- |
| **Nguyễn Mạnh Cường** (`24020052`) | `UI-01`, `UI-02`, `UI-03`, `UI-06` (Trang khách, menu 5 vai trò ≤ 3 click, VI/EN & sidebar, tra cứu/lọc/phân trang) | `BG-02`, `FI-02`, `RCV-01` (Chuyển giai đoạn & báo cáo quá hạn, tiêm lỗi `UniversityAPI`, `docker kill` `backend` RPO=0 & B3) | Dựng stack `nckh-load` + Cloudflare Tunnel; chạy **`LT-01` (`smoke`)** và **`LT-02` (`standard_150`)**; hợp nhất kết quả vào báo cáo | `index.html`, `js/app.js`, `js/ui.js`, `js/views/GuestLandingView.js`, `js/views/HomeView.js`, `js/forms/SignInForm.js`, `js/forms/TopicSearchForm.js`, `js/forms/PeriodScheduleForm.js` + khóa tương ứng trong `js/messages-en.js` |
| **Hoàng Xuân Lực** (`24020214`) | `UI-04`, `UI-05`, `UI-09`, `UI-12` (Responsive 4 khung hình, đa trình duyệt Chrome/Edge/Firefox/Safari, không gian đề tài & chat/preview, SSE gửi/thu hồi không F5) | `BG-01`, `FI-03`, `RCV-02` (Nhắc lịch hẹn trước 30 phút & hủy trước giờ nhắc, dừng `mailpit` độc lập `WEB`/`EMAIL`, thu hồi lease Outbox & hủy gửi khi thu hồi thông báo) | Chạy **`LT-04` (`spike_500`)**: đột biến `20 -> 500 VUs` trong 20s, giữ 60s, đánh giá độ trễ hồi phục và nghẽn Tomcat/HikariCP | `js/views/NotificationView.js`, `js/views/ResearchWorkspaceView.js`, `js/views/ResearchChatView.js`, `js/forms/AppointmentBookingForm.js`, `js/forms/AppointmentManagementForm.js`, `js/forms/ReportSubmissionForm.js`, `js/forms/ReportTrackingForm.js`, `js/forms/ReportAssignmentForm.js`, `js/components/AppointmentTable.js`, `js/components/ReportTable.js` + `js/messages-en.js` |
| **Vũ Việt Dũng** (`24020097`) | `UI-10`, `UI-11`, `UI-13` (Khóa trường cốt lõi khi `APPROVED`, bắt buộc lý do & xác nhận trên đủ 05 luồng từ chối/hủy, thu hồi phiên tức thời trên UI khi khóa TK) | `BG-03`, `FI-01`, `RCV-03` (Tự động mở/đóng ca & đồng bộ Khoa `<= 5p`, tiêm lỗi `FacultyAPI` `503`+`Retry-After`/timeout/`422`, thu hồi lease 2 phút & chống trùng `Idempotency-Key`) | Chạy **`LT-03` (`peak_500`)**: đỉnh `500 VUs` trong 4 phút, chạy song song Cell 5 (`docker stats` CPU/RAM và kiểm log lỗi `Hikari`/`500`) | `js/forms/RegistrationShiftManagementForm.js`, `js/forms/TopicProposalForm.js`, `js/forms/TopicSupervisionForm.js`, `js/forms/TopicApprovalForm.js`, `js/forms/ApplicantApprovalForm.js`, `js/components/topicDisplay.js` + `js/messages-en.js` |
| **Nguyễn Tuấn Lâm** (`24020196`) | `UI-07`, `UI-08`, `UI-15` (Hồ sơ SV chỉ đọc + đồng bộ + xem trước CV, cảnh báo hết chỉ tiêu & chống bấm đúp, chặn `.exe`/`.sh` & quá cỡ `5 MB`/`50 MB` trên 04 form) | `BG-04`, `FI-04`, `RCV-04` (Hết hạn phiên 30 phút & heartbeat SSE không tự gia hạn, dừng `clamav` fail-closed `503` 04 luồng & rollback, RTO + mất/sai `SHA-256` + dọn `.upload`) | Chạy **`LT-05` (`upload_50mb`)**: tải CV `4,5 MB` qua tunnel Kaggle và đo PDF `10 MB` / `45 MB` trên mạng Docker nội bộ với ClamAV thật (`95% < 10s`) | `js/forms/StudentProfileForm.js`, `js/forms/TopicRegistrationForm.js`, `js/forms/GradeAppealSubmissionForm.js`, thông báo lỗi tải tệp từ `FileValidationPolicy` / `StudentProfileManager` + `js/messages-en.js` |
| **Tạ Duy Anh** (`24020025`) | `UI-14`, `UI-16`, `UI-17`, `UI-18` (Báo cáo lỗi khách & đính kèm tệp, ẩn/hiện điểm theo mốc công bố, biểu đồ tổng hợp đợt & xuất CSV/JSON, Nhật ký kiểm toán chỉ đọc `[MASKED]`) | `BG-05`, `FI-05`, `RCV-05` (Hết hạn khóa đăng nhập 30 phút & độ phủ `audit_logs` nền, chặn `UPDATE`/`DELETE` `audit_logs` + `REQUIRES_NEW` vượt quyền, đối soát toàn vẹn chéo hậu khôi phục DB) | Thu gom toàn bộ `*_summary.json` và `*_raw.csv` của `LT-01`–`LT-05`, chạy **Cell 4** xuất `nckh_sla_report.csv`, `nckh_k6_latency_charts.png` và đối chiếu RTT tunnel vs nội mạng Docker | `js/views/EvaluationResultView.js`, `js/views/PeriodReportStatisticalView.js`, `js/forms/DefenseEvaluationForm.js`, `js/forms/AppealResolutionForm.js`, `js/forms/CouncilAssignmentForm.js`, `js/forms/SystemConfigAndErrorForm.js`, `js/forms/UserAccountManagementForm.js`, `js/components/EvaluationScoreForm.js` + `js/messages-en.js` |

---

## 3. Hướng dẫn thực hiện từng mảng công việc

### 3.1. Mảng 1: Kiểm thử UI chuyên sâu (`UI-01` đến `UI-18`)

Các bước thao tác và tiêu chí đạt của từng mã `UI-01` đến `UI-18` nằm tại [Mục 2 của `KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md#2-kịch-bản-kiểm-thử-giao-diện-ui--usability-testing). Khi chạy, mỗi thành viên kiểm tra thêm 03 điểm bắt buộc:
1. Mở DevTools (`Console` và `Network`) trong suốt quá trình thao tác: xác nhận `0` lỗi JavaScript chưa bắt và không phát sinh phản hồi HTTP `500`.
2. Với các ca có trạng thái giao diện (`UI-01`, `UI-04`, `UI-07`, `UI-09`, `UI-12`, `UI-16`, `UI-17`, `UI-18`), chụp tối thiểu 01 ảnh màn hình rõ nét ở đúng trạng thái kiểm chứng và lưu cùng `RESULTS.md`.
3. Với `UI-02` (Usability), đếm số cú nhấp chuột từ trang Tổng quan đến từng chức năng chính của 05 vai trò để xác nhận tiêu chí `<= 03 cú nhấp chuột` theo Đặc tả bổ sung Mục 3.

### 3.2. Mảng 2: Kiểm thử NFR tiến trình nền, tiêm lỗi và phục hồi (`BG`, `FI`, `RCV`)

Chi tiết từng ca (`BG-01`–`BG-05`, `FI-01`–`FI-05`, `RCV-01`–`RCV-05`) cùng 04 kỹ thuật chuẩn hóa (`KT-A` `Clock.fixed`, `KT-B` mốc sát ngưỡng như `startTime = now + 30p 5s`, `KT-C` dịch mốc trên MySQL QA, `KT-D` tiêm lỗi Docker/WireMock/tệp vật lý) được đặc tả đầy đủ tại **[Mục 5 của `nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md#5-bộ-ca-kiểm-thử-phi-chức-năng-chuyên-sâu-tiến-trình-nền-tiêm-lỗi--phục-hồi-và-phân-công-nhóm)**.

- Luôn dựng stack QA độc lập theo tên riêng (ví dụ `docker compose -p nckh-qa-luc up -d --build`) và dọn bằng `docker compose -p nckh-qa-luc down -v` sau khi thu xong bằng chứng.
- Nếu bổ sung ca unit test `Clock.fixed` (`BG-01`, `BG-02`, `BG-04`) hoặc script tự động trong `nckh-demo/scripts/`, chạy lại `mvn -B test` xác nhận 100% PASS trước khi mở PR.

### 3.3. Mảng 3: Kiểm tải từ xa trên Kaggle Notebook (`LT-01` đến `LT-05`)

Sử dụng trọn bộ mã nguồn 05 Cell Python/k6 đã viết sẵn tại [Mục 5 của `KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md#5-kiểm-tải-nfr-trên-kaggle-notebook-bằng-grafana-k6). Quy trình phối hợp chạy 05 hồ sơ:

1. **Chuẩn bị phía máy chủ (Cường):** dựng `docker compose -p nckh-load up -d --build` (dùng `compose.mock-clamav.yml` khi kéo `500 VUs` nếu máy thiếu RAM; dùng `clamav` thật khi Lâm đo `LT-05`), mở `cloudflared tunnel --url http://localhost:8080` và chia sẻ URL `https://<subdomain>.trycloudflare.com` cho nhóm.
2. **Chạy theo thứ tự hồ sơ (không chạy đè cùng lúc lên một tunnel):**
   - `LT-01` (`smoke`, 10 VUs / 30s) → `LT-02` (`standard_150`, 150 VUs / 3 phút) do **Cường** chạy trước để xác nhận tunnel và đạt SLA chuẩn.
   - `LT-03` (`peak_500`, 500 VUs / 4 phút) do **Dũng** chạy kèm Cell 5 ghi `docker stats` và kiểm log backend.
   - `LT-04` (`spike_500`, 20 -> 500 VUs đột biến) do **Lực** chạy sau khi hệ thống hạ nhiệt 1 phút.
   - `LT-05` (`upload_50mb`, `UPLOAD_MB=4.5` qua tunnel và PDF `10 MB` / `45 MB` nội mạng Docker với ClamAV thật) do **Lâm** chạy.
3. **Tổng hợp kết quả (Duy Anh):** gộp các tệp `*_summary.json` và `*_raw.csv` vào Cell 4 để xuất `nckh_sla_report.csv` và biểu đồ `nckh_k6_latency_charts.png`, ghi tách bạch độ trễ đo qua tunnel Kaggle (bao gồm RTT Internet `30–120 ms`) với độ trễ nội mạng Docker.
4. **Lưu ý tránh hỏng phiên test:** tuyệt đối không dùng sai mật khẩu trong kịch bản `k6` vì 5 lần sai/5 phút từ cùng IP Kaggle sẽ kích hoạt khóa tài khoản 30 phút (`NFR-05`).

---

## 4. Yêu cầu rà soát và sửa các câu chữ "quá AI" trên giao diện (VI & EN)

Mọi thành viên phải đọc trực tiếp các tệp giao diện được phân công ở Cột 4 của Bảng Mục 2 (đồng thời mở từng màn hình trên trình duyệt ở cả hai chế độ **Tiếng Việt** và **English**) để loại bỏ các câu chữ rập khuôn kiểu AI, máy móc hoặc lộ thuật ngữ lập trình ra giao diện người dùng cuối.

### 4.1. Sáu tiêu chí rà soát câu chữ giao diện (theo `.agents/rules/humanizer.md`)

1. **Cắt câu dẫn kiểu chatbot / văn mẫu AI:** loại bỏ kiểu mở đầu *"Hãy chia sẻ..."*, *"Hãy khám phá..."*, *"Vui lòng trải nghiệm..."* và kiểu ép liệt kê bộ ba cân xứng không cần thiết. Đổi sang câu ngắn, nêu thẳng yêu cầu nhập liệu hoặc thao tác.
2. **Loại bỏ tính từ rỗng / thổi phồng:** không dùng *"toàn diện"*, *"mượt mà"*, *"tối ưu"*, *"vượt trội"*, *"liền mạch"*, *"linh hoạt"*, *"trực quan"* trên tiêu đề phụ, banner hoặc thông báo.
3. **Không để lộ thuật ngữ nội bộ, mã Enum hoặc chữ "demo" ra UI người dùng cuối:** thay các cụm như `"SUMMARIZED"`, `"hàng đợi"`, `"tác vụ đồng bộ"`, `"tham số động"`, `"trường cốt lõi"`, `"tài khoản demo"` bằng từ ngữ nghiệp vụ học vụ tự nhiên của trường đại học.
4. **Không dùng dấu gạch ngang dài (`—`, `–`) nối câu:** dùng dấu chấm, dấu phẩy hoặc ngoặc đơn gọn gàng; thông báo lỗi phải nêu đúng nguyên nhân và cách xử lý trong 1 câu ngắn.
5. **Nhất quán văn phong giữa Tiếng Việt và Tiếng Anh (`messages-en.js`):** bản tiếng Anh phải dùng thuật ngữ đại học tự nhiên, không dịch sát từng từ tiếng Việt và không còn câu tiếng Việt bị sót chưa dịch.
6. **Gọn hóa hộp thoại xác nhận và trạng thái rỗng:** hộp thoại xác nhận ghi thẳng hành động và hậu quả (ví dụ: có hoàn tác được hay không); trạng thái rỗng ngắn gọn, không giảng giải dài dòng.

### 4.2. Các điểm cụ thể đã quét thấy trên giao diện cần xử lý trước

| Tệp nguồn (`nckh-demo/src/main/resources/static/js/`) | Câu chữ hiện tại | Vấn đề cần sửa | Người rà & sửa |
| :--- | :--- | :--- | :--- |
| `forms/TopicRegistrationForm.js` | `"Hãy chia sẻ nguyện vọng, lý do bạn muốn tham gia và cách bạn dự định đáp ứng yêu cầu của đề tài."` | Văn phong chatbot ("Hãy chia sẻ...") + bộ ba câu rườm rà. Đổi ngắn thành ví dụ: `"Nêu lý do muốn tham gia và mức độ đáp ứng yêu cầu của đề tài."` | **Nguyễn Tuấn Lâm** |
| `views/GuestLandingView.js` | `"Sử dụng tài khoản demo của hệ thống."` | Lộ chữ `"demo"` ngay khung đăng nhập chính; cân nhắc đổi thành `"Đăng nhập bằng tài khoản được cấp."` (vẫn giữ nút điền nhanh trình diễn ở bên dưới). | **Nguyễn Mạnh Cường** |
| `views/NotificationView.js` | `"Đã đưa thông báo vào hàng đợi."` | Lộ thuật ngữ kỹ thuật outbox (`hàng đợi`) ra giao diện Quản trị viên; đổi thành `"Đã gửi thông báo."` hoặc `"Thông báo đang được gửi."` | **Hoàng Xuân Lực** |
| `forms/RegistrationShiftManagementForm.js` | `"Chốt các nhóm đủ điều kiện và tạo tác vụ đồng bộ sang Khoa?"` | Lộ thuật ngữ nội bộ `"tác vụ đồng bộ"`; đổi thành `"Đóng ca, chốt các nhóm đủ chỉ tiêu và chuyển danh sách sang Khoa?"` | **Vũ Việt Dũng** |
| `forms/TopicApprovalForm.js` | `"Đề tài được công bố và các trường cốt lõi của giảng viên sẽ khóa."` | Dịch sát chữ `"trường cốt lõi"` (`core fields`); nêu cụ thể `"Sau khi duyệt, đề tài sẽ công bố và khóa tên đề tài, mục tiêu cùng chỉ tiêu tối đa."` | **Vũ Việt Dũng** |
| `views/PeriodReportStatisticalView.js` | `"Chuyển đợt sang trạng thái Đã tổng hợp (SUMMARIZED)? Thao tác này không thể hoàn tác."` | Lẫn mã Enum `SUMMARIZED` trong hộp thoại tiếng Việt; đổi thành `"Chốt tổng kết đợt nghiên cứu? Sau khi chốt sẽ không thể hoàn tác."` | **Tạ Duy Anh** |
| `forms/SystemConfigAndErrorForm.js` | `"Quản lý các tham số động của hệ thống (lưu lịch sử kiểm toán khi thay đổi)."` | Lộ cụm đặc tả `"tham số động"`, `"lịch sử kiểm toán"`; đổi tự nhiên thành `"Điều chỉnh cấu hình vận hành. Mọi thay đổi đều được ghi nhật ký."` | **Tạ Duy Anh** |

### 4.3. Quy tắc kỹ thuật bắt buộc khi sửa câu chữ giao diện

1. Mỗi khi đổi chuỗi gốc trong hàm `t("...")`, **bắt buộc cập nhật đồng bộ đúng khóa tương ứng trong [`js/messages-en.js`](../nckh-demo/src/main/resources/static/js/messages-en.js)** và kiểm tra không phát sinh khóa thừa hoặc khóa trùng lặp.
2. Kiểm tra chéo với [`nckh-demo/scripts/check-demo.py`](../nckh-demo/scripts/check-demo.py) và các kiểm thử JUnit 5 để chắc chắn việc đổi câu chữ không làm gãy assertion đối chiếu chuỗi (nếu có assertion khớp chuỗi cũ thì cập nhật đồng bộ).
3. Sau khi sửa, chạy bắt buộc 02 lệnh kiểm chứng trước khi tạo Pull Request:
   ```bash
   cd nckh-demo
   find src/main/resources/static/js -name '*.js' -exec node --check {} +
   mvn -B test
   ```

---

## 5. Quy chuẩn nộp bằng chứng và cập nhật báo cáo

Mỗi thành viên tạo một Pull Request vào nhánh `main` (dùng đúng tên và email Git của chính thành viên) bao gồm:

| Thành viên | Thư mục lưu bằng chứng UI & NFR | Thư mục lưu bằng chứng Kaggle `k6` | Tệp nhật ký cần cập nhật |
| :--- | :--- | :--- | :--- |
| **Nguyễn Mạnh Cường** | `nckh-demo/evidence/nfr-cuong/`, `nckh-demo/evidence/ui-cuong/` | `nckh-demo/evidence/kaggle-k6/` (`smoke`, `standard_150`) | `baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md` |
| **Hoàng Xuân Lực** | `nckh-demo/evidence/nfr-luc/`, `nckh-demo/evidence/ui-luc/` | `nckh-demo/evidence/kaggle-k6/` (`spike_500`) | `baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md` |
| **Vũ Việt Dũng** | `nckh-demo/evidence/nfr-dung/`, `nckh-demo/evidence/ui-dung/` | `nckh-demo/evidence/kaggle-k6/` (`peak_500`, `docker-stats.txt`) | `baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md` |
| **Nguyễn Tuấn Lâm** | `nckh-demo/evidence/nfr-lam/`, `nckh-demo/evidence/ui-lam/` | `nckh-demo/evidence/kaggle-k6/` (`upload_50mb`) | `baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md` |
| **Tạ Duy Anh** | `nckh-demo/evidence/nfr-duyanh/`, `nckh-demo/evidence/ui-duyanh/` | `nckh-demo/evidence/kaggle-k6/` (`nckh_sla_report.csv`, `nckh_k6_latency_charts.png`) | `baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md` |

Mỗi thư mục bằng chứng bắt buộc có tệp `RESULTS.md` ghi rõ: **mã commit đã kiểm thử**, **câu lệnh đã chạy**, **bảng kết quả từng mã ca (`PASS`/`FAIL`, giá trị thực đo so với SLA)**, **đầu ra log/SQL/HTTP nguyên bản**, **ảnh chụp màn hình/Mailpit/biểu đồ** và **danh sách các câu chữ UI đã rà soát/chỉnh sửa** (nếu có sửa mã trong PR). Sau khi đủ 05 PR được gộp vào `main`, Cường tổng hợp số liệu và ảnh cuối vào Mục 4 của bản chính thức *Báo cáo cài đặt thử nghiệm hệ thống*.
