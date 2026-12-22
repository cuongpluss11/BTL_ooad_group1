# Phân chia công việc Kiểm thử và Rà soát giao diện (Nhóm 1 — Song song, không xung đột)

Tài liệu này phân công 04 hạng mục kiểm thử và rà soát còn lại cho **05 thành viên Nhóm 1** theo nguyên tắc **chạy đồng thời 100% và không phát sinh xung đột** (không xung đột nhánh Git, không sửa chung tệp, không tranh cổng Docker và không phải chờ chung một đường hầm Kaggle Tunnel).

Nguồn đối chiếu chi tiết từng ca kiểm thử:
- Kế hoạch và 15 ca NFR chuyên sâu (`BG`, `FI`, `RCV`): [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md)
- Kịch bản 18 ca UI (`UI-01`–`UI-18`) và mã nguồn 05 Cell Kaggle `k6` (`LT-01`–`LT-05`): [`KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md)
- Tiêu chí rà soát văn phong AI: [`.agents/rules/humanizer.md`](../.agents/rules/humanizer.md)

---

## 1. Nguyên tắc làm song song và gộp thẳng vào `main` không xung đột

Quy trình tuân thủ nguyên tắc: **ai làm xong trước có thể tạo PR và gộp thẳng vào `main` ngay lập tức, không cần chờ các thành viên khác; phần tổng hợp số liệu và đồng bộ tài liệu chung thực hiện sau.**

1. **Pha 1 — Ai xong gộp luôn vào `main` (05 nhánh độc lập, 0 tệp dùng chung):**
   - Mỗi thành viên tạo **01 nhánh Git riêng** từ `main` (`test/cuong`, `test/luc`, `test/dung`, `test/lam`, `test/duyanh`).
   - Mỗi thành viên dựng **01 stack Docker QA + 01 Cloudflare Quick Tunnel độc lập ngay trên máy của mình** theo bộ cổng riêng để chạy UI, NFR và Kaggle `k6` cùng lúc mà không phải chờ người khác.
   - Mỗi thành viên **chỉ tạo/sửa tệp trong phạm vi sở hữu độc quyền của mình**:
     - Thư mục bằng chứng riêng: `nckh-demo/evidence/member-<ten>/` (`UI-RESULTS.md`, `NFR-RESULTS.md`, `COPY-REVIEW.md`, `k6/`, `screenshots/`).
     - Script tự động mới riêng (nếu viết thêm): `nckh-demo/scripts/check-nfr-<ten>.py`.
     - Lớp JUnit 5 mới riêng (nếu viết thêm): đặt tên riêng theo mảng phụ trách, không sửa chung lớp test có sẵn.
   - **Danh sách tệp KHÔNG sửa trên 05 nhánh cá nhân (để bất kỳ ai merge vào `main` theo thứ tự nào cũng đạt 0% xung đột Git):**
     - `nckh-demo/src/main/resources/static/js/messages-en.js` và các tệp `static/js/**` đang chạy (đề xuất sửa câu chữ ghi vào `COPY-REVIEW.md` trong thư mục riêng của từng người).
     - `nckh-demo/scripts/check-demo.py`, `check-level3.py`, `check-level4.py`.
     - `nckh-demo/TESTING-PLAN.md`.
     - `baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md`.
   - Làm xong kiểm thử phần mình → chạy `git diff --check` (và `mvn -B test` nếu có thêm lớp JUnit mới) → mở PR và **gộp thẳng vào `main` ngay**, không phải đợi 04 người còn lại.
2. **Pha 2 — Tổng hợp sau (chạy sau khi các PR đã vào `main`):**
   - **Nguyễn Mạnh Cường** gom kết quả từ các thư mục `nckh-demo/evidence/member-*/` đã có trên `main` để áp toàn bộ câu chữ VI/EN từ các tệp `COPY-REVIEW.md` vào `static/js/**` + `messages-en.js` (chạy `node --check` + `mvn -B test`), cập nhật 01 lần vào `TESTING-PLAN.md`, `baseline-logs/25-...md` và Mục 4 Google Docs *Báo cáo cài đặt thử nghiệm hệ thống*.
   - **Tạ Duy Anh** chạy Cell 4 trên toàn bộ `*_summary.json` / `*_raw.csv` đã gộp trong `nckh-demo/evidence/member-*/k6/` để xuất `nckh_sla_report.csv` và biểu đồ `nckh_k6_latency_charts.png` vào `nckh-demo/evidence/kaggle-k6-summary/`.

---

## 2. Trạng thái kiểm thử đã chạy (Baseline — không cần làm lại)

Các đợt dưới đây đã chạy đạt trên stack QA sạch và đã ghi nhận vào [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md) cùng Báo cáo cài đặt thử nghiệm hệ thống (`v1.1`):

| Cấp độ | Phạm vi đã xác minh | Bản mã | Kết quả đã chốt | Bằng chứng |
| :--- | :--- | :---: | :--- | :--- |
| **Cấp độ 1** | `mvn -B test` & `node --check` | `e238158` | `34/34` ca `@Test` PASS (`0` lỗi); `39/39` tệp JS đạt `0` lỗi | [Log 25](../baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md) |
| **Cấp độ 2 (API E2E)** | `scripts/check-demo.py` (ClamAV thật) | `e238158` | `20/20` nhóm PASS (`53` giây), SSE `0,364s`, phủ `19/19` UC lõi + `9` UC bổ sung | [TESTING-PLAN.md](../nckh-demo/TESTING-PLAN.md#42-cấp-độ-2-biên-bản-e2e-và-kiểm-thử-trình-duyệt-chrome) |
| **Cấp độ 2 (UI nền)** | Chrome headless (Playwright) | `0325ff8` | Desktop `1440×900` & Mobile `390×844` không tràn ngang, VI/EN, 05 tài khoản vai trò, SSE `927 ms` | [`level2-0325ff8/RESULTS.md`](../nckh-demo/evidence/level2-0325ff8/RESULTS.md) |
| **Cấp độ 3** | `scripts/check-level3.py` | `e238158` | `5/5` PASS (`CONC-01`–`CONC-03`, `REC-01` `12,25s`, `REC-02` RTO `7,33s`) | [`level3-e238158/RESULTS.md`](../nckh-demo/evidence/level3-e238158/RESULTS.md) |
| **Cấp độ 4** | `scripts/check-level4.py` + `compose.tls.yml` | `e238158` | `5/5` PASS (`SEC-01`–`SEC-05`, `TLSv1.3`, ClamAV fail-closed `503`, `SQLSTATE 45000`) | [`level4-e238158/RESULTS.md`](../nckh-demo/evidence/level4-e238158/RESULTS.md) |
| **Cấp độ 5 (nội mạng)** | `scripts/load-test.js` (`150 VUs`, `80s`) | `06/12/2026` | `31.857` req (`395,3 req/s`), `0,00%` lỗi, `p(95) = 290,69 ms`, `p(99) = 383,86 ms` | [Log 17 Mục 4.6](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md#46-06122026--mở-rộng-theo-srscsdl--mở-rộng-demoqa-hoàn-thiện-mục-63--đo-tải-sla-k6) |

---

## 3. Ma trận phân tách môi trường & quyền sở hữu độc quyền (Pha 1)

Mỗi hàng dưới đây hoàn toàn tách biệt về **nhánh Git**, **cổng Docker**, **thư mục bằng chứng**, **tệp tự động hóa mới** và **nhóm tệp UI cần rà soát**:

| Thành viên (MSSV) | Nhánh Git | Dự án Compose & Cổng cục bộ (`Web / Mailpit / Uni / Fac`) | Thư mục nộp độc quyền (`nckh-demo/evidence/...`) | Script / JUnit mới độc quyền (tùy chọn) |
| :--- | :--- | :--- | :--- | :--- |
| **Nguyễn Mạnh Cường** (`24020052`) | `test/cuong` | `nckh-qa-cuong` (`8181 / 8121 / 8191 / 8291`) | `evidence/member-cuong/` | `scripts/check-nfr-cuong.py`, `PeriodAutoTransitionTest.java` |
| **Hoàng Xuân Lực** (`24020214`) | `test/luc` | `nckh-qa-luc` (`8182 / 8122 / 8192 / 8292`) | `evidence/member-luc/` | `scripts/check-nfr-luc.py`, `AppointmentReminderJobTest.java` |
| **Vũ Việt Dũng** (`24020097`) | `test/dung` | `nckh-qa-dung` (`8183 / 8123 / 8193 / 8293`) | `evidence/member-dung/` | `scripts/check-nfr-dung.py`, `FacultyFaultInjectionTest.java` |
| **Nguyễn Tuấn Lâm** (`24020196`) | `test/lam` | `nckh-qa-lam` (`8184 / 8124 / 8194 / 8294`) | `evidence/member-lam/` | `scripts/check-nfr-lam.py`, `SessionExpirationClockTest.java` |
| **Tạ Duy Anh** (`24020025`) | `test/duyanh` | `nckh-qa-duyanh` (`8185 / 8125 / 8195 / 8295`) | `evidence/member-duyanh/` | `scripts/check-nfr-duyanh.py`, `AuditLockoutRecoveryTest.java` |

Lệnh khởi chạy stack độc lập mẫu (thay tên và cổng theo hàng của mình trong thư mục `nckh-demo/`):

```bash
# Ví dụ cho Hoàng Xuân Lực (nckh-qa-luc, cổng 8182)
NCKH_PORT=8182 NCKH_MAILPIT_PORT=8122 NCKH_UNIVERSITY_PORT=8192 NCKH_FACULTY_PORT=8292 \
  docker compose -p nckh-qa-luc up -d --build

# Mở tunnel riêng trên chính máy mình để chạy Kaggle k6 song song
# Cách 1 (mặc định): Cloudflare Quick Tunnel
cloudflared tunnel --url http://localhost:8182

# Cách 2 (dự phòng khi trycloudflare.com trả NXDOMAIN, không cần cài thêm trên Windows/macOS/Linux):
ssh -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -R 80:127.0.0.1:8182 serveo.net

# Dọn sạch sau khi thu đủ bằng chứng
docker compose -p nckh-qa-luc down -v
```

---

## 4. Phân công chi tiết 04 mảng cho 05 thành viên

| Thành viên | 1. Kiểm thử UI chuyên sâu (`UI-01`–`UI-18`) | 2. NFR nền, Tiêm lỗi & Phục hồi (`TESTING-PLAN.md` Mục 5) | 3. Kiểm tải Kaggle `k6` độc lập (`LT-01`–`LT-05`) | 4. Nhóm tệp UI cần rà soát câu chữ AI (độc quyền, không trùng) |
| :--- | :--- | :--- | :--- | :--- |
| **Nguyễn Mạnh Cường** | `UI-01`, `UI-02`, `UI-03`, `UI-06` (Trang khách, menu 5 vai trò ≤ 3 click, VI/EN & sidebar, tra cứu/lọc/phân trang) | `BG-02` (chuyển giai đoạn & báo cáo quá hạn), `FI-02` (tiêm lỗi `UniversityAPI`), `RCV-01` (`docker kill` `backend` RPO=0 & B3) | Chạy **`LT-01` (`smoke`)** và **`LT-02` (`standard_150`)** qua tunnel riêng trên máy mình | `index.html`, `js/app.js`, `js/ui.js`, `js/views/GuestLandingView.js`, `js/views/HomeView.js`, `js/forms/SignInForm.js`, `js/forms/TopicSearchForm.js`, `js/forms/PeriodScheduleForm.js` |
| **Hoàng Xuân Lực** | `UI-04`, `UI-05`, `UI-09`, `UI-12` (Responsive 4 khung hình, đa trình duyệt Chrome/Edge/Firefox/Safari, không gian đề tài & chat/preview, SSE gửi/thu hồi không F5) | `BG-01` (nhắc lịch hẹn trước 30 phút & hủy trước giờ nhắc), `FI-03` (dừng `mailpit` độc lập `WEB`/`EMAIL`), `RCV-02` (thu hồi lease Outbox & hủy gửi khi thu hồi) | Chạy **`LT-04` (`spike_500`)** (`20 -> 500 VUs` đột biến) qua tunnel riêng + lưu `docker stats` | `js/views/NotificationView.js`, `js/views/ResearchWorkspaceView.js`, `js/views/ResearchChatView.js`, `js/forms/AppointmentBookingForm.js`, `js/forms/AppointmentManagementForm.js`, `js/forms/ReportSubmissionForm.js`, `js/forms/ReportTrackingForm.js`, `js/forms/ReportAssignmentForm.js`, `js/components/AppointmentTable.js`, `js/components/ReportTable.js` |
| **Vũ Việt Dũng** | `UI-10`, `UI-11`, `UI-13` (Khóa trường cốt lõi khi `APPROVED`, bắt buộc lý do & xác nhận trên đủ 05 luồng từ chối/hủy, thu hồi phiên tức thời trên UI khi khóa TK) | `BG-03` (tự động mở/đóng ca & đồng bộ Khoa `<= 5p`), `FI-01` (`FacultyAPI` `503`+`Retry-After`/timeout/`422`), `RCV-03` (thu hồi lease 2 phút & chống trùng `Idempotency-Key`) | Chạy **`LT-03` (`peak_500`)** (`500 VUs` trong 4 phút) qua tunnel riêng + chạy Cell 5 ghi `docker stats` và kiểm log lỗi `Hikari`/`500` | `js/forms/RegistrationShiftManagementForm.js`, `js/forms/TopicProposalForm.js`, `js/forms/TopicSupervisionForm.js`, `js/forms/TopicApprovalForm.js`, `js/forms/ApplicantApprovalForm.js`, `js/components/topicDisplay.js` |
| **Nguyễn Tuấn Lâm** | `UI-07`, `UI-08`, `UI-15` (Hồ sơ SV chỉ đọc + đồng bộ + xem trước CV, cảnh báo hết chỉ tiêu & chống bấm đúp, chặn `.exe`/`.sh` & quá cỡ `5 MB`/`50 MB` trên 04 form) | `BG-04` (hết hạn phiên 30 phút & heartbeat SSE không tự gia hạn), `FI-04` (dừng `clamav` fail-closed `503` đủ 04 luồng & rollback), `RCV-04` (RTO + mất/sai `SHA-256` + dọn `.upload`) | Chạy **`LT-05` (`upload_50mb`)**: tải CV `4,5 MB` qua tunnel Kaggle và đo PDF `10 MB` / `45 MB` nội mạng Docker với ClamAV thật (`95% < 10s`) | `js/forms/StudentProfileForm.js`, `js/forms/TopicRegistrationForm.js`, `js/forms/GradeAppealSubmissionForm.js` + rà thông báo lỗi tải tệp/hồ sơ ở `FileValidationPolicy` và `StudentProfileManager` |
| **Tạ Duy Anh** | `UI-14`, `UI-16`, `UI-17`, `UI-18` (Báo cáo lỗi khách & đính kèm tệp, ẩn/hiện điểm theo mốc công bố, biểu đồ tổng hợp đợt & xuất CSV/JSON, Nhật ký kiểm toán chỉ đọc `[MASKED]`) | `BG-05` (hết hạn khóa 30 phút & độ phủ `audit_logs` nền), `FI-05` (`UPDATE`/`DELETE` `audit_logs` `SQLSTATE 45000` + `REQUIRES_NEW` vượt quyền), `RCV-05` (đối soát toàn vẹn chéo hậu khôi phục DB) | Chạy đối chứng nội mạng `load-test.js` (`TARGET_VUS=150` và `500` trên mạng Docker nội bộ không qua tunnel) ở Pha 1; sang Pha 2 chạy **Cell 4** tổng hợp 05 bộ `k6` thành CSV & biểu đồ chung | `js/views/EvaluationResultView.js`, `js/views/PeriodReportStatisticalView.js`, `js/forms/DefenseEvaluationForm.js`, `js/forms/AppealResolutionForm.js`, `js/forms/CouncilAssignmentForm.js`, `js/forms/SystemConfigAndErrorForm.js`, `js/forms/UserAccountManagementForm.js`, `js/components/EvaluationScoreForm.js` |

---

## 5. Hướng dẫn nhanh từng mảng (không phụ thuộc chéo)

### 5.1. Kiểm thử UI chuyên sâu (`UI-01`–`UI-18`)
- Thực hiện đúng bước trong [Mục 2 của `KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md#2-kịch-bản-kiểm-thử-giao-diện-ui--usability-testing) trên stack QA riêng của mình.
- Mở DevTools (`Console` + `Network`) xuyên suốt: xác nhận `0` lỗi JS và `0` phản hồi `500`.
- Lưu ảnh chụp vào `evidence/member-<ten>/screenshots/` và ghi kết quả từng ca vào `evidence/member-<ten>/UI-RESULTS.md`.

### 5.2. Kiểm thử NFR tiến trình nền, tiêm lỗi & phục hồi (`BG`, `FI`, `RCV`)
- Thực hiện đúng các bước và 04 kỹ thuật (`KT-A` `Clock.fixed`, `KT-B` mốc sát ngưỡng như `startTime = now + 30p 5s`, `KT-C` dịch mốc trên MySQL QA, `KT-D` tiêm lỗi Docker/WireMock/tệp) tại [Mục 5 của `nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md#5-bộ-ca-kiểm-thử-phi-chức-năng-chuyên-sâu-tiến-trình-nền-tiêm-lỗi--phục-hồi-và-phân-công-nhóm).
- Lưu đầu ra log/SQL/HTTP/Mailpit nguyên bản và giá trị đo so với SLA vào `evidence/member-<ten>/NFR-RESULTS.md`.

### 5.3. Kiểm tải trên Kaggle Notebook (`LT-01`–`LT-05`)
- Dùng trực tiếp 05 Cell trong [Mục 5.3 của `KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md#53-mã-nguồn-kaggle-notebook-copy-paste-chạy-tuần-tự-05-cell) trên tài khoản Kaggle của riêng từng thành viên, trỏ `BASE_URL` về URL tunnel của chính máy mình.
- **Nếu `trycloudflare.com` lỗi DNS (`NXDOMAIN` / `Name or service not known`)** như đã gặp thực tế ngày 22/12/2026, chuyển sang đường hầm SSH tích hợp sẵn trong hệ điều hành (không cần cài thêm công cụ):
  - **Ưu tiên dùng `serveo.net`** (chịu tải cao, đã kiểm chứng đạt `150 VUs` với `< 0,5%` lỗi):
    ```bash
    ssh -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -R 80:127.0.0.1:<CONG_CUA_BAN> serveo.net
    ```
    *Lưu ý quan trọng:* đường hầm `serveo.net` ẩn danh tự ngắt sau **10 phút**. Khi chạy trực tiếp trên giao diện web Kaggle (không mất thời gian `QUEUED`), 10 phút đủ cho từng bài (`smoke`, `standard_150`, `peak_500`, `spike_500`). Nếu chạy qua Kaggle CLI (hay phải đợi `QUEUED` 3 đến 5 phút) hoặc muốn giữ URL không hết hạn, thêm khóa SSH công khai tại `https://console.serveo.net/ssh/keys` (miễn phí).
  - **Dự phòng khi mạng chặn cổng 22 (`pinggy.io`, đi qua cổng 443, hạn 60 phút không cần tài khoản):**
    ```bash
    ssh -p 443 -o StrictHostKeyChecking=no -o ServerAliveInterval=30 -R0:127.0.0.1:<CONG_CUA_BAN> a.pinggy.io
    ```
    *Lưu ý:* gói miễn phí Pinggy phù hợp cho `LT-01` (`smoke`) hoặc `LT-05` (`upload_50mb`); ở mức tải cao (`≥ 150 VUs`) Pinggy miễn phí có thể reset khoảng 10 đến 15% kết nối TCP nên không dùng để đánh giá tỉ lệ lỗi `LT-02`/`LT-03`/`LT-04`.
  - **Không dùng `localhost.run` miễn phí để đo SLA** vì dịch vụ này tự chèn trễ nhân tạo khi bận (`delayed 0.8s+`, khiến độ trễ đo bị đội lên nhiều giây).
- Cài nhị phân `k6` vào `/tmp/bin/k6` thay vì `/kaggle/working/bin/k6` để `kaggle kernels output` không tải thừa tệp 61 MB; nén `*_raw.csv` sang `*_raw.csv.gz` ngay trong Cell 3 vì tệp CSV `standard_150`/`peak_500` vượt ngưỡng 100 MB của GitHub.
- Khi kéo `500 VUs` (`LT-03`, `LT-04`), có thể bật `compose.mock-clamav.yml` nếu máy dưới 16 GB RAM; riêng `LT-05` (`upload_50mb`) dùng `clamav` thật.
- Lưu `<profile>_summary.json`, `<profile>_raw.csv` (hoặc bản nén `.csv.gz` nếu tệp lớn) và `docker-stats.txt` vào `evidence/member-<ten>/k6/`.
- Không dùng sai mật khẩu trong `k6` để tránh tự kích hoạt khóa tài khoản 30 phút (`NFR-05`).

### 5.4. Rà soát câu chữ "quá AI" trên giao diện (VI & EN) — ghi vào `COPY-REVIEW.md`

Trong Pha 1, mỗi thành viên kiểm tra nhóm tệp JS độc quyền ở Cột 4 (và đối chiếu bản dịch tiếng Anh tương ứng trong `js/messages-en.js`) theo **06 tiêu chí** dựa trên [`.agents/rules/humanizer.md`](../.agents/rules/humanizer.md):
1. Cắt câu dẫn kiểu chatbot (*"Hãy chia sẻ..."*, *"Hãy khám phá..."*) và bộ ba liệt kê rườm rà.
2. Loại bỏ tính từ rỗng/thổi phồng (*"toàn diện"*, *"mượt mà"*, *"tối ưu"*, *"vượt trội"*, *"liền mạch"*, *"linh hoạt"*).
3. Không để lộ mã Enum, chữ *"demo"* hay thuật ngữ nội bộ ra giao diện người dùng cuối (`"SUMMARIZED"`, `"hàng đợi"`, `"tác vụ đồng bộ"`, `"tham số động"`, `"trường cốt lõi"`, `"tài khoản demo"`).
4. Không dùng dấu gạch ngang dài (`—`, `–`) nối câu; thông báo lỗi ngắn gọn, nêu đúng nguyên nhân và cách xử lý.
5. Bản tiếng Anh tự nhiên theo ngữ cảnh đại học, không dịch cứng từng từ và không sót tiếng Việt.
6. Hộp thoại xác nhận và trạng thái rỗng viết ngắn, nêu thẳng hành động và hậu quả.

**Các mẫu câu thực tế đã quét thấy sẵn để từng thành viên đưa vào `COPY-REVIEW.md` và rà thêm toàn bộ nhóm tệp của mình:**

| Tệp nguồn (`static/js/`) | Câu chữ hiện tại | Vấn đề và hướng chỉnh | Người phụ trách |
| :--- | :--- | :--- | :--- |
| `views/GuestLandingView.js` | `"Sử dụng tài khoản demo của hệ thống."` | Lộ chữ `"demo"` ở màn hình khách; đổi thành `"Đăng nhập bằng tài khoản được cấp."` | **Nguyễn Mạnh Cường** |
| `views/NotificationView.js` | `"Đã đưa thông báo vào hàng đợi."` | Lộ thuật ngữ outbox (`hàng đợi`); đổi thành `"Đã gửi thông báo."` | **Hoàng Xuân Lực** |
| `forms/RegistrationShiftManagementForm.js` | `"Chốt các nhóm đủ điều kiện và tạo tác vụ đồng bộ sang Khoa?"` | Lộ thuật ngữ nội bộ (`tác vụ đồng bộ`); đổi thành `"Đóng ca, chốt các nhóm đủ chỉ tiêu và chuyển danh sách sang Khoa?"` | **Vũ Việt Dũng** |
| `forms/TopicApprovalForm.js` | `"Đề tài được công bố và các trường cốt lõi của giảng viên sẽ khóa."` | Dịch sát chữ (`core fields`); nêu cụ thể `"Sau khi duyệt, đề tài sẽ công bố và khóa tên đề tài, mục tiêu cùng chỉ tiêu tối đa."` | **Vũ Việt Dũng** |
| `forms/TopicRegistrationForm.js` | `"Hãy chia sẻ nguyện vọng, lý do bạn muốn tham gia và cách bạn dự định đáp ứng yêu cầu của đề tài."` | Văn phong chatbot + bộ ba rườm rà; đổi thành `"Nêu lý do muốn tham gia và mức độ đáp ứng yêu cầu của đề tài."` | **Nguyễn Tuấn Lâm** |
| `views/PeriodReportStatisticalView.js` | `"Chuyển đợt sang trạng thái Đã tổng hợp (SUMMARIZED)? Thao tác này không thể hoàn tác."` | Lẫn mã Enum `SUMMARIZED`; đổi thành `"Chốt tổng kết đợt nghiên cứu? Sau khi chốt sẽ không thể hoàn tác."` | **Tạ Duy Anh** |
| `forms/SystemConfigAndErrorForm.js` | `"Quản lý các tham số động của hệ thống (lưu lịch sử kiểm toán khi thay đổi)."` | Ngôn ngữ đặc tả (`tham số động`, `lịch sử kiểm toán`); đổi thành `"Điều chỉnh cấu hình vận hành. Mọi thay đổi đều được ghi nhật ký."` | **Tạ Duy Anh** |

**Mẫu bảng ghi trong `evidence/member-<ten>/COPY-REVIEW.md` (không sửa thẳng `messages-en.js` ở Pha 1):**

```markdown
| Tệp & dòng | Chuỗi VI hiện tại | Đề xuất VI mới | Đề xuất EN tương ứng (`messages-en.js`) | Ghi chú (có ảnh hưởng test không) |
| :--- | :--- | :--- | :--- | :--- |
```

---

## 6. Cấu trúc bàn giao chuẩn cho từng PR (Pha 1 → Pha 2)

```text
nckh-demo/evidence/member-<ten>/
├── UI-RESULTS.md         # Kết quả các ca UI được giao + kiểm tra Console/Network
├── NFR-RESULTS.md        # Kết quả 03 ca BG/FI/RCV + đầu ra HTTP/SQL/log nguyên bản
├── COPY-REVIEW.md        # Bảng đề xuất sửa câu chữ VI/EN cho nhóm tệp JS độc quyền
├── screenshots/          # Ảnh chụp màn hình UI, Mailpit, DevTools
└── k6/                   # <profile>_summary.json, <profile>_raw.csv, docker-stats.txt
```

- **Pha 1 (ai xong trước gộp luôn vào `main`):** Ngay khi xong phần việc của mình, mỗi thành viên đẩy nhánh `test/<ten>`, mở PR và gộp thẳng vào `main` (chỉ chứa thư mục `evidence/member-<ten>/` và script/JUnit mới mang tên riêng nếu có). Không cần chờ 04 người còn lại và không xảy ra xung đột Git bất kể thứ tự gộp.
- **Pha 2 (tổng hợp sau khi các PR đã vào `main`):**
  1. **Nguyễn Mạnh Cường** áp trọn bộ chỉnh sửa câu chữ từ 05 tệp `COPY-REVIEW.md` vào `static/js/**` và `messages-en.js`, chạy `node --check` (`39/39`) + `mvn -B test`, sau đó cập nhật 01 lần duy nhất vào `nckh-demo/TESTING-PLAN.md`, `baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md` và Mục 4 Google Docs *Báo cáo cài đặt thử nghiệm hệ thống*.
  2. **Tạ Duy Anh** chạy Cell 4 trên toàn bộ kết quả `evidence/member-*/k6/` để xuất bảng `nckh_sla_report.csv` và biểu đồ `nckh_k6_latency_charts.png` vào `nckh-demo/evidence/kaggle-k6-summary/` gửi Cường chèn làm **Hình 4.3** trong báo cáo chính thức.
