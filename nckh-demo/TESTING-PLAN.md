# Kế hoạch kiểm thử hệ thống (`nckh-demo`)

Tài liệu này mô tả chi tiết kế hoạch kiểm thử cho bản cài đặt thử nghiệm **Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (Nhóm 1)** nhằm chứng minh mã nguồn đáp ứng đầy đủ yêu cầu chức năng (19 ca sử dụng cốt lõi trong Thiết kế chi tiết và trọn bộ 28 ca sử dụng của Mô hình ca sử dụng), yêu cầu phi chức năng (bảo mật, đồng thời, toàn vẹn, phục hồi) và chỉ tiêu hiệu năng/chịu tải.

> **Lưu ý về phân tách tài liệu:** Tài liệu này trình bày **kế hoạch, kịch bản, hướng dẫn thực thi** cùng **biên bản các đợt chạy kiểm thử đã thực hiện** và liên kết tới bằng chứng trong thư mục [`evidence/`](evidence/). Kết quả tổng hợp chính thức được đồng bộ tại Mục 4 của tài liệu **Báo cáo cài đặt thử nghiệm hệ thống**.

---

## 1. Mục tiêu, phạm vi và tiêu chí hoàn tất

### 1.1. Phạm vi kiểm thử
- **Chức năng lõi (19 UC đã thiết kế chi tiết):** `3.1`, `3.2`, `3.5`, `3.6`, `3.7`, `3.8`, `3.10`, `3.11`, `3.12`, `3.13`, `3.15`, `3.17`, `3.18`, `3.19`, `3.20`, `3.21`, `3.22`, `3.24`, `3.28`.
- **Chức năng bổ sung (09 UC hoàn thiện trọn bộ 28 UC):** `3.3`, `3.4`, `3.9`, `3.14`, `3.16`, `3.23`, `3.25`, `3.26`, `3.27` và cấu hình động `system_configs`.
- **Mở rộng demo/UX:** Không gian làm việc nhóm (`workspace`), trao đổi tệp đính kèm, tiêu chí ngoại lệ và mục báo cáo giao riêng theo đề tài.
- **Yêu cầu phi chức năng (theo Đặc tả bổ sung v2.0):**
  - Toàn vẹn dữ liệu & đồng thời (chỉ tiêu 1-5 SV, 01 đề tài hoạt động/SV/đợt, chống trùng `Idempotency-Key`, khóa lạc quan `@Version`, trigger bất biến `audit_logs`).
  - Bảo mật (khóa tạm 30 phút sau 05 lần sai/05 phút, cảnh báo Admin `<= 01` phút, ma trận RBAC `7 x 5`, ẩn điểm trước ngày công bố, che điểm `[MASKED]` trên `AuditLog`, quét mã độc ClamAV 100% tệp fail-closed, chặn tệp thực thi & giả mạo magic bytes, TLS 1.3).
  - Tiến trình nền & phục hồi (đóng/mở cổng `<= 01` phút, đồng bộ Khoa `<= 05` phút, nhắc hẹn trước 30 phút, thu hồi tác vụ treo `IN_PROGRESS` khi khởi động lại, sao lưu và đối soát tệp thiếu `UNAVAILABLE`).
  - Hiệu năng & chịu tải (ở `100-150 CCU`: 95% xem danh sách `< 1.5s`, tìm kiếm `< 2.0s`, SSE `< 1.0s`, tải tệp `<= 50 MB` `< 10s`; chịu tải đỉnh hướng tới `500 CCU`, thông lượng `>= 100` đăng ký/xét duyệt/phút và `>= 250` tra cứu/phút).

### 1.2. Tiêu chí đạt (Exit Criteria)
1. **100% kiểm thử đơn vị & hợp đồng (`34/34` `@Test`)** và **kiểm tra cú pháp JavaScript (`39/39` tệp)** đạt 0 lỗi.
2. **100% kịch bản E2E tự động (`20/20` mục trong `scripts/check-demo.py`)** đạt trên stack Docker QA sạch (MySQL 8.0 + ClamAV thật + Mailpit + WireMock).
3. **0 lỗi nghiêm trọng** về rò rỉ dữ liệu nhạy cảm, vượt quyền RBAC, ghi đè điểm hoặc vượt chỉ tiêu khi chạy đồng thời.
4. **Kiểm tải `k6` đạt toàn bộ ngưỡng SLA** (`http_req_failed < 1%`, `p(95) < 500 ms`, `p(99) < 1200 ms`, `checks > 99%` ở tải chuẩn 100-150 CCU) và ghi nhận đầy đủ ngưỡng giới hạn tại tải đỉnh 300-500 CCU.

---

## 2. Môi trường kiểm thử độc lập (QA Stack)

Để không làm thay đổi dữ liệu của stack trình diễn chính (`nckh-demo`, cổng `8080`), toàn bộ kiểm thử tích hợp và kiểm tải chạy trên một dự án Docker Compose độc lập `nckh-qa` với CSDL khởi tạo mới từ đầu:

| Biến môi trường / Dịch vụ | Giá trị trên stack `nckh-qa` | Ghi chú |
| :--- | :--- | :--- |
| `NCKH_PORT` (`backend`) | `8180` | Cổng Web UI và REST API kiểm thử |
| `NCKH_MAILPIT_PORT` (`mailpit`) | `8125` | Kiểm tra email gửi ra qua API Mailpit |
| `NCKH_UNIVERSITY_PORT` (`external-mock`) | `8191` | API học vụ Nhà trường giả lập |
| `NCKH_FACULTY_PORT` (`external-mock`) | `8192` | API đồng bộ Khoa giả lập (hỗ trợ cấu hình mã lỗi `503`/`422`) |
| `clamav` | `clamav/clamav:stable` | Quét mã độc thật cho mẫu chuẩn `EICAR` |
| `mysql` | `mysql:8.0` | `REPEATABLE READ`, `innodb_flush_log_at_trx_commit=1`, `sync_binlog=1`, Flyway `V1`-`V15` |

Khởi tạo và dọn dẹp môi trường QA (Bash / PowerShell):

```bash
# Khởi tạo stack QA sạch
NCKH_PORT=8180 NCKH_MAILPIT_PORT=8125 NCKH_UNIVERSITY_PORT=8191 NCKH_FACULTY_PORT=8192 \
  docker compose -p nckh-qa up -d --build

# Chờ healthcheck sẵn sàng
curl -sf http://127.0.0.1:8180/actuator/health

# Dọn sạch sau đợt kiểm thử
docker compose -p nckh-qa down -v
```

---

### 2.1. Ma trận truy vết 19 ca sử dụng lõi

Mã UC theo [mô hình ca sử dụng](../baseline-logs/02-USE-CASE-MODEL-28-UCS.md). Mã thiết kế theo bộ 19 ca sử dụng chi tiết. Mỗi liên kết trỏ tới đoạn thực thi trong `check-demo.py`; các UC dùng chung kịch bản được phân biệt bằng hậu điều kiện riêng. Kết quả thực chạy được ghi tại mục 4.

| UC | Thiết kế | Tác nhân và ca sử dụng | Đoạn kiểm thử E2E | Điều kiện và kết quả cần quan sát |
|---|---|---|---|---|
| 3.1 | 2.1 | Người dùng · Đăng nhập | [DS-01](scripts/check-demo.py#L133) | Đăng nhập đúng nhận vai trò. Sai 5 lần nhận 401, DB ghi khóa 29–30 phút và Admin nhận cảnh báo. |
| 3.2 | 2.2 | Người dùng · Tra cứu đề tài | [Khởi tạo trước DS-01](scripts/check-demo.py#L125) | Khách tìm NCKH-004 với cỡ trang 1, nhận đúng topic-report. Trang kế tiếp rỗng. |
| 3.5 | 2.3 | SV · Quản lý hồ sơ | [DS-02](scripts/check-demo.py#L160) | Cập nhật hồ sơ có tệp, đối chiếu dữ liệu học vụ sau đồng bộ và phản hồi khi bộ quét chặn tệp. |
| 3.6 | 2.4 | SV · Đăng ký đề tài | [DS-04](scripts/check-demo.py#L230) | Kiểm tra điều kiện đăng ký và gửi lại cùng khóa idempotency. SV đã trúng tuyển đăng ký đề tài khác nhận 409. |
| 3.7 | 2.5 | SV · Nộp báo cáo | [reports and appointments](scripts/check-demo.py#L439) | Lấy ngữ cảnh nộp (`GET .../context`), nộp lặp cùng khóa idempotency trả `201`/`200` cùng ID, tạo nhiều phiên bản (`version_no = {1, 2}`); nhánh `ON_TIME`/`LATE` và chặn ngoài nhóm kiểm thêm tại [assigned reports](scripts/check-demo.py#L339). |
| 3.8 | 2.16 | SV · Đặt lịch hẹn | [reports and appointments](scripts/check-demo.py#L459) | Đọc khung giờ GV, đặt lịch nhận PENDING. đặt trùng nhận 409. |
| 3.10 | 2.6 | SV · Khiếu nại điểm | [DS-06](scripts/check-demo.py#L504) | Trong cửa sổ hợp lệ, đơn có mã và trạng thái PENDING. Mở đơn thứ hai cùng đề tài nhận 409. |
| 3.11 | 2.7 | GV · Đề xuất đề tài | [DS-03](scripts/check-demo.py#L202) | Thiếu tiêu chí nhận 400. đề xuất hợp lệ có tệp nhận 201 và PENDING_APPROVAL. |
| 3.12 | 2.8 | GV · Phê duyệt sinh viên | [DS-04](scripts/check-demo.py#L292) | 20 yêu cầu tranh suất cuối. Kiểm tra kết quả duyệt và chỉ một thành viên hoạt động trong DB. |
| 3.13 | 2.17 | GV · Quản lý đề tài hướng dẫn | [DS-03](scripts/check-demo.py#L220) | Sau duyệt, sửa tiêu chí được lưu. Sửa tên và chỉ tiêu nhận 409, dữ liệu công khai giữ chỉ tiêu ban đầu. |
| 3.15 | 2.9 | GV · Theo dõi báo cáo | [reports and appointments](scripts/check-demo.py#L439) | GV đánh giá báo cáo. SV đọc lại danh sách và thấy điểm quá trình 8,5. |
| 3.17 | 2.18 | GV · Quản lý lịch hẹn | [reports and appointments](scripts/check-demo.py#L471) | GV khác xác nhận nhận 403. GV phụ trách xác nhận thành CONFIRMED. Từ chối lịch hết giờ được lưu REJECTED. |
| 3.18 | 2.10 | HĐ khoa · Phê duyệt đề tài | [DS-03](scripts/check-demo.py#L213) | GV tự duyệt nhận 403. HĐ từ chối với lý do trống nhận 422. Khi duyệt, đề tài APPROVED và khóa trường lõi. |
| 3.19 | 2.11 | HĐ khoa · Đánh giá đề tài | [DS-05](scripts/check-demo.py#L491) | Ghi điểm làm tăng phiên bản. Gửi phiên bản cũ nhận 409. đủ thành viên thì hoàn tất và điểm trung bình bằng 8,5. |
| 3.20 | 2.12 | HĐ phúc khảo · Phúc khảo | [DS-06](scripts/check-demo.py#L515) | Người ngoài HĐ nhận 403. Hai phiếu đưa đơn từ UNDER_REVIEW sang RESOLVED. DB giữ điểm vòng đầu. |
| 3.21 | 2.13 | Trưởng khoa · Lên lịch trình đợt | [current period](scripts/check-demo.py#L648) | Mốc đảo thứ tự nhận `422`. Công bố đợt mới trả `201`, khách đọc đúng ID đợt hiện hành, SV và GV đều nhận thông báo toàn khoa, sinh đủ `>= 5` tác vụ nền `PENDING`, và thành viên cũ vẫn truy cập được đề tài cũ. |
| 3.22 | 2.14 | Trưởng khoa · Phân công hội đồng | [DS-06](scripts/check-demo.py#L510) | Phúc khảo (`APPEAL`): từ chối thành viên vòng đầu (`hd01`), GVHD (`gv02`) và tự phân công (`dean01`) với `422`; phân công `hd02`, `hd03` trả `201`. Nghiệm thu (`DEFENSE`, [L523](scripts/check-demo.py#L523)): chặn GVHD (`gv01`) và tự phân công (`dean01`) với `422`; phân công `hd01`, `hd02` trả `201` và chuyển đề tài sang `UNDER_EVALUATION`. |
| 3.24 | 2.19 | Admin · Quản lý người dùng | [DS-09](scripts/check-demo.py#L610) | Khóa tài khoản làm phiên cũ nhận 401. Chặn khóa Admin cuối (409). Mở khóa trả ACTIVE. |
| 3.28 | 2.15 | Admin · Quản lý ca đăng ký | [DS-08](scripts/check-demo.py#L557) | Đóng ca đang mở trả `202` tạo tác vụ `PENDING`, API công khai báo `CLOSED`, thử lại đồng bộ giữ nguyên khóa idempotency. Hủy ca sắp mở chặn lý do trống (`400`), chuyển `CANCELLED`, hủy hết tác vụ `PENDING` và ghi `SHIFT_CANCELLED`. |

## 3. Kế hoạch kiểm thử theo 05 cấp độ

### Cấp độ 1: Kiểm thử đơn vị, hợp đồng API và kiểm tra tĩnh

Kết quả thực chạy mới nhất ngày 22/12/2026 trên commit `e238158` đạt **`34/34` ca `@Test` PASS** (`mvn -B test`: `Tests run: 34, Failures: 0, Errors: 0, Skipped: 0`) trên `11` lớp kiểm thử và **`39/39` tệp JavaScript** đạt `0` lỗi qua `node --check`.

Xác minh logic miền, chuyển trạng thái, quy tắc bảo mật, bộ quét tệp, lịch làm việc và hợp đồng HTTP Controller không phụ thuộc hạ tầng ngoài.

| Lớp kiểm thử (`src/test/java/...`) | Số ca `@Test` | Trọng tâm xác minh | Kết quả (`e238158`) |
| :--- | :---: | :--- | :---: |
| `DomainRulesAndStateTest` | 04 | Khóa tài khoản 5 lần/5 phút, khóa trường cốt lõi đề tài & whitelist sửa thông tin, gắn nhãn báo cáo đúng/trễ hạn, `AuditLog.copyWithMaskedScores()`, các phép chuyển trạng thái lớp miền. | Đạt (`4/4`) |
| `UseCaseApiContractTest` | 05 | Mã trả về `201` vs replay `200` (`Idempotency-Key`), nộp báo cáo multipart, đóng ca trả `202` kèm task đồng bộ, xuất báo cáo đợt với header tải tệp, ẩn `finalDefenseScore` trước ngày công bố. | Đạt (`5/5`) |
| `UseCase28GapClosureTest` | 09 | Khép kín 09 UC bổ sung: `UC 3.9` chặn Admin/ẩn điểm, `UC 3.14` ẩn trường học vụ riêng tư, `UC 3.19` & `3.20` chặn GVHD tự chấm/phúc khảo đề tài mình, `UC 3.23` xuất CSV/JSON + audit, `UC 3.24` thông báo khóa/mở TK, `UC 3.26` gửi theo nhóm vai trò, `UC 3.27` gửi email phản hồi báo cáo ẩn danh, `UC 3.28` thông báo cả SV và GV khi tạo ca. | Đạt (`9/9`) |
| `FileValidationAndScannerTest` | 05 | Chặn đuôi thực thi (`.exe`, `.bat`, `.sh`, `.vbs`, `.cmd`, `.msi`), từ chối tệp PDF giả mạo magic bytes, phát hiện mẫu `EICAR`, từ chối fail-closed `503` kèm dọn tệp tạm khi ClamAV không phản hồi, và đối soát `AttachmentReconciliationService` đánh dấu `UNAVAILABLE` + ghi audit cho tệp thiếu/sai checksum. | Đạt (`5/5`) |
| `AuditLogSecurityTest` | 02 | `AuditEventSanitizer` lọc khóa nhạy cảm đệ quy, `ScoreMaskingFilter` che điểm/nhận xét trên bản sao mà không làm biến đổi nguồn. | Đạt (`2/2`) |
| `ScheduledJobHandlerTest` | 02 | Tác vụ lệch `scheduleVersion` chuyển sang `SKIPPED`; tác vụ khớp phiên bản chuyển `COMPLETED`. | Đạt (`2/2`) |
| `WorkingDayCalendarTest` | 02 | Tính cửa sổ 07 ngày làm việc bỏ qua cuối tuần, ngày lễ dương lịch và âm lịch đọc từ `SystemConfig`. | Đạt (`2/2`) |
| `AcademicProfileMapperTest` | 02 | Chấp nhận hồ sơ học vụ đầy đủ và từ chối hồ sơ thiếu trường bắt buộc trước khi cập nhật `StudentProfile`. | Đạt (`2/2`) |
| `LoginAttemptPersistenceHelperTest` | 01 | Giao dịch độc lập `REQUIRES_NEW` lưu bộ đếm đăng nhập sai và trạng thái khóa 30 phút. | Đạt (`1/1`) |
| `ReportTrackingManagerTest` | 01 | Từ chối nộp báo cáo nếu quá trình quét tệp hoàn tất đúng hoặc sau mốc giờ bảo vệ. | Đạt (`1/1`) |
| `FacultyApiClientTest` | 01 | Phân tích đúng header `Retry-After` dạng số giây và dạng `HTTP-date`. | Đạt (`1/1`) |
| **Kiểm tra tĩnh Frontend (`node --check`)** | **39 tệp** | Kiểm tra cú pháp ES6 không lỗi trên 21 forms, 07 views, 04 components và 07 mô-đun lõi. | Đạt (`39/39`) |

**Lệnh thực thi:**
```bash
mvn -B test
find src/main/resources/static/js -name '*.js' -exec node --check {} +
```

---

### Cấp độ 2: Kiểm thử chức năng đầu-cuối (19 UC cốt lõi và trọn bộ 28 UC)

Các đợt thực thi ngày 22/12/2026 trên stack QA sạch (MySQL 8.0, ClamAV thật, Mailpit, WireMock):
- **E2E khép kín 19/19 UC lõi (commit `e238158`, 21:25 UTC+7):** đạt **`20/20` nhóm PASS** trong `53` giây (mã thoát `0`, độ trễ SSE tại `DS-07` là `0,364` giây), bổ sung kiểm chứng thông báo toàn khoa và `>= 5` `scheduled_jobs` `PENDING` cho `UC 2.13`, phân công hội đồng nghiệm thu `DEFENSE` + chặn xung đột `422` cho `UC 2.14` và kịch bản hủy ca `DS08-cancel` cho `UC 2.15`.
- **E2E và kiểm thử giao diện Chrome (commit `0325ff8`, 20:28 UTC+7):** đạt **`20/20` nhóm PASS** (SSE `0,331` giây), kèm kiểm thử Playwright Chrome trên 05 tài khoản đại diện vai trò ở viewport `1440×900` và `390×844`, chuyển ngôn ngữ VI/EN và gửi/thu hồi thông báo SSE giữa 02 phiên trình duyệt độc lập (`927 ms`). [Xem biên bản và ảnh bằng chứng](evidence/level2-0325ff8/RESULTS.md).

Chạy tự động qua `scripts/check-demo.py` trên stack `nckh-qa` kết hợp kiểm thử giao diện đa vai trò trên trình duyệt (Desktop `1440 px` và Mobile `390 px`, kiểm tra 2 cửa sổ độc lập song song cho SSE và chuyển đổi song ngữ VI/EN).

| Mã kịch bản (`check-demo.py`) | Phạm vi UC ánh xạ | Kịch bản kiểm chứng chính |
| :--- | :--- | :--- |
| `DS-01` | `UC 3.1` (`2.1`) | Đăng nhập sai tài khoản/mật khẩu trả `401` đồng nhất; 5 lần sai/5 phút khóa 30 phút (`V5`), cảnh báo Admin và ghi `ACCESS_DENIED`/`UNAUTHENTICATED_ACCESS`. |
| `DS-02` | `UC 3.5` (`2.3`) | Đồng bộ học vụ chỉ đọc từ `UniversityAPI`, bảo toàn dữ liệu tự khai; ClamAV thật chặn tệp `EICAR` (`422`) và cho qua tệp PDF sạch. |
| `DS-03` | `UC 3.11`, `3.13`, `3.18` (`2.7`, `2.17`, `2.10`) | Đề xuất đề tài, chặn GVHD tự duyệt (`403`), Hội đồng phê duyệt khóa `is_core_locked = true`, kiểm tra whitelist chặn sửa trường cốt lõi (`409`). |
| `DS-04` | `UC 3.6`, `3.12` (`2.4`, `2.8`) | Gửi trùng `Idempotency-Key`, kiểm tra quyền sở hữu đề tài, 20 luồng duyệt song song suất cuối, tự chuyển `FULL_QUOTA`, từ chối đơn chờ và hủy đơn khác của SV. |
| `DS-05` | `UC 3.19` (`2.11`) | Phân công hội đồng, khóa lạc quan `@Version` trả `409` khi hai thành viên ghi đè đồng thời, tổng hợp điểm khi đạt 100% hội đồng, ẩn `final_defense_score` trước `result_publish_date`. |
| `DS-06` | `UC 3.10`, `3.20`, `3.22` (`2.6`, `2.12`, `2.14`) | Kiểm tra cửa sổ 07 ngày làm việc, giới hạn 01 đơn mở/đề tài, phân công hội đồng nghiệm thu (`DEFENSE`) và phúc khảo (`APPEAL`) không trùng GVHD/HĐ cũ/Trưởng khoa (`422`), chốt điểm phúc khảo bảo toàn phiếu chấm vòng đầu. |
| `DS-07` | `UC 3.3`, `3.16`, `3.26` | Transactional Outbox đẩy thông báo SSE dưới `1.0s`, xác nhận email trên Mailpit và kiểm tra Admin thu hồi thông báo. |
| `DS-08` | `UC 3.25`, `3.28` (`2.15`) | Tạo ca, gắn đề tài, đóng ca thủ công/tự động, xử lý lỗi `503` (retry lùi thời gian), lỗi `422` (`FAILED_INTERVENTION_REQUIRED` + cảnh báo Admin), Admin `retrySync` giữ nguyên `idempotency_key`, và hủy ca sắp mở `DS08-cancel` (`400` khi thiếu lý do, `CANCELLED`, hủy `scheduled_jobs` `PENDING`, ghi `SHIFT_CANCELLED`). |
| `DS-09` | `UC 3.24` (`2.19`) | Phân quyền đa vai trò, khóa tài khoản thu hồi ngay phiên DB và ngắt kênh SSE, chặn khóa Quản trị viên hoạt động cuối cùng. |
| `DS-10` | Toàn hệ thống | Admin tra cứu `audit_logs` thấy điểm/nhận xét bị che `[MASKED]`, trigger MySQL chặn `UPDATE`/`DELETE`, xác nhận đúng 30 bảng nghiệp vụ. |
| `UC 3.4 & 3.27` | `UC 3.4`, `3.27` | Gửi báo cáo lỗi khi chưa đăng nhập và khi đã đăng nhập; Admin tiếp nhận, giải quyết/từ chối và gửi email phản hồi. |
| `UC 3.9 & 3.26` | `UC 3.9`, `3.26` | Kiểm tra phân quyền xem kết quả (chặn Admin, ẩn điểm chưa công bố) và gửi thông báo theo nhóm vai trò cụ thể. |
| `UC 3.23` | `UC 3.23` | Trưởng khoa xem thống kê đợt, xuất tệp CSV/JSON và chốt đợt sang trạng thái `SUMMARIZED`. |
| `NFR 6` | Cấu hình động | Admin xem, kiểm tra hợp lệ và cập nhật tham số trong `system_configs` có ghi `audit_logs`. |
| `Reports & Appointments` | `UC 3.7`, `3.8`, `3.15`, `3.17` (`2.5`, `2.9`, `2.16`, `2.18`) | Nộp nhiều phiên bản báo cáo (`version_no`), phân quyền tải tệp, chấm điểm quá trình, nhắc nộp quá hạn, đặt lịch hẹn và chặn trùng khung giờ đã xác nhận. |
| `Current Period & Extensions` | `UC 3.2`, `3.14`, `3.21` (`2.13`) + Mở rộng UX | Công bố đợt hiện hành (thông báo toàn khoa, sinh `>= 5` `scheduled_jobs` `PENDING`), tiêu chí ngoại lệ GPA/năm học, bản chụp hồ sơ lịch sử, không gian nhóm (chat, tệp đính kèm, xem trước PDF/DOCX/PPTX/ZIP), mục báo cáo giao riêng (`V15`). |
| `Startup Recovery B3` | Tác vụ nền | Mô phỏng tác vụ `IN_PROGRESS` bị ngắt giữa chừng, khởi động lại `backend`, xác nhận hệ thống thu hồi về `PENDING` và thực thi bù thành `COMPLETED`. |

**Lệnh thực thi:**
```bash
python3 scripts/check-demo.py --project nckh-qa
```

---

### Cấp độ 3: Kiểm thử đồng thời, giao dịch và sao lưu/phục hồi

Biên bản ngày 22/12/2026 cho commit `e238158` ghi nhận **`5/5` ca đạt** (`CONC-01`–`CONC-03`, `REC-01`–`REC-02`) qua kịch bản tự động [`scripts/check-level3.py`](scripts/check-level3.py) trên stack QA sạch `nckh-level3`. [Xem kết quả thực chạy](evidence/level3-e238158/RESULTS.md).

| Mã ca | Hạng mục kiểm thử | Cách thực hiện | Kỳ vọng đạt |
| :--- | :--- | :--- | :--- |
| `CONC-01` | Duyệt suất cuối 20 luồng đồng thời | Gửi 20 yêu cầu `POST /api/v1/registrations/{id}/approve` song song cho suất cuối cùng (có sẵn trong `DS-04`). | Đúng `1` sinh viên được duyệt, `current_approved_students == max_quota`, không có sinh viên thuộc 2 đề tài hoạt động trong cùng đợt, `0` lỗi deadlock thoát ra cho người dùng. |
| `CONC-02` | Ghi đè điểm hội đồng (`@Version`) | 02 thành viên hoặc 02 phiên cập nhật đồng thời cùng `evaluation_record` với `expectedVersion` cũ (`DS-05`). | 01 yêu cầu thành công, yêu cầu còn lại nhận `HTTP 409 Conflict`, dữ liệu điểm không bị ghi đè âm thầm. |
| `CONC-03` | Trùng khung giờ lịch hẹn | 02 yêu cầu xác nhận lịch hẹn chồng lấn thời gian cho cùng `lecturer_id`. | Chỉ 01 lịch chuyển `CONFIRMED`, lịch còn lại bị từ chối với lỗi xung đột. |
| `REC-01` | Phục hồi tác vụ treo khi khởi động lại | Đặt 01 bản ghi `scheduled_jobs`, `outbox_events`, `faculty_sync_tasks` sang `IN_PROGRESS` quá hạn, chạy `docker compose -p nckh-qa restart backend`. | Trong vòng 01 chu kỳ polling sau khi khởi động, toàn bộ bản ghi được thu hồi và hoàn tất (`COMPLETED` / `DELIVERED`). |
| `REC-02` | Sao lưu, khôi phục và đối soát tệp thiếu | Chạy `mysqldump --single-transaction`, khôi phục toàn bộ CSDL để đo RTO, xóa 01 tệp vật lý trong volume `/var/nckh/files` và truy vấn tải tệp. | Thời gian khôi phục `RTO <= 2 giờ` (thực tế demo `< 5 phút`); bản ghi mất tệp gốc trả `404`, tự động đánh dấu `storage_status = UNAVAILABLE` qua `REQUIRES_NEW` và ghi audit `FILE_MISSING_AFTER_RESTORE`. |

**Lệnh thực thi:**
```bash
python3 scripts/check-level3.py --project nckh-qa
```

---

### Cấp độ 4: Kiểm thử bảo mật, phân quyền và TLS 1.3

Biên bản ngày 22/12/2026 cho commit `e238158` ghi nhận **`5/5` ca đạt** (`SEC-01`–`SEC-05`) qua kịch bản tự động [`scripts/check-level4.py`](scripts/check-level4.py) trên stack QA sạch bật `compose.tls.yml` (`TLSv1.3`). [Xem kết quả thực chạy](evidence/level4-e238158/RESULTS.md).

| Mã ca | Hạng mục bảo mật | Cách thực hiện | Kỳ vọng đạt |
| :--- | :--- | :--- | :--- |
| `SEC-01` | Chống dò mật khẩu & khóa 30 phút | Gửi 05 lần sai mật khẩu liên tiếp trong 05 phút từ cùng IP. | Trả `401` đồng nhất (không lộ tồn tại tài khoản), lần thứ 5 khóa tạm 30 phút và gửi cảnh báo cho Admin trong `<= 01` phút. |
| `SEC-02` | Kiểm tra ma trận RBAC `7 x 5` | Dùng token của từng vai trò (Khách, SV, GV, HĐ, Trưởng khoa, Admin) gọi các endpoint vượt quyền (Admin xem điểm, SV tải CV SV khác, GV duyệt đề tài mình, SV xem điểm trước `result_publish_date`). | `100%` trả `401`/`403`/`404`, không rò rỉ `password_hash` hay điểm chưa công bố, và ghi nhận `ACCESS_DENIED`/`UNAUTHENTICATED_ACCESS` vào `audit_logs`. |
| `SEC-03` | Quét mã độc fail-closed & magic bytes | Tải lên tệp `.exe`, tệp `.pdf` giả mạo header, tệp chứa chuỗi `EICAR`, và thử tải lên khi dừng container `clamav`. | Chặn 100% tệp độc hại/giả mạo (`400`/`422`); khi `clamav` dừng phải từ chối fail-closed (`503`), không phát hành tệp chưa quét và dọn sạch tệp tạm. |
| `SEC-04` | Thu hồi phiên tức thời & bất biến nhật ký | Admin khóa tài khoản đang mở phiên Web + SSE; thử chạy `UPDATE`/`DELETE` trực tiếp trên `audit_logs` trong MySQL. | Phiên HTTP trả `401` ngay lập tức, kết nối SSE nhận `session-ended` và đóng; MySQL từ chối `UPDATE`/`DELETE` với `SQLSTATE 45000`. |
| `SEC-05` | Mã hóa đường truyền TLS 1.3 & CSRF | Khởi động với `compose.tls.yml`, kiểm tra giao thức `TLSv1.3` qua `openssl s_client` / SSLSocket, gửi `POST` không kèm `X-CSRF-TOKEN`. | Kết nối chỉ đàm phán `TLSv1.3` (từ chối `TLSv1.2`), cookie gắn `HttpOnly` + `Secure`, yêu cầu thiếu CSRF bị chặn `403`. |

**Lệnh thực thi:**
```bash
python3 scripts/check-level4.py --project nckh-qa --url https://127.0.0.1:8180
```

---

### Cấp độ 5: Kiểm thử hiệu năng và chịu tải (Grafana `k6`)

Sử dụng kịch bản [`scripts/load-test.js`](scripts/load-test.js) chạy trong cùng mạng Docker với `nckh-qa` để loại trừ nhiễu mạng ngoài. Kịch bản tải chuẩn `100 - 150 CCU` đã được chạy kiểm chứng ngày 06/12/2026 trên stack QA `nckh-sync-qa` (đạt `0,00%` lỗi, `p(95) = 290,69 ms`, xem Mục 4.5); hai kịch bản tải đỉnh `300 - 500 CCU` và tải tệp lớn `<= 50 MB` chưa thực thi trên bản `e238158`.

#### 5.1. Kịch bản tải chuẩn (`100 - 150 CCU` — kiểm chứng SLA NFR 5.2)
- **Đường cong tải:** Ramp lên `50 VUs` (15s) -> duy trì `120 VUs` (30s) -> đỉnh `150 VUs` (20s) -> hạ về `0` (15s).
- **Tổ hợp yêu cầu mỗi vòng lặp:** `GET /api/v1/topics?page=0`, `GET /api/v1/periods/current`, `GET /api/v1/profile`, `GET /api/v1/registrations`, `GET /api/v1/notifications`.
- **Ngưỡng đạt:** `http_req_failed < 1%`, `p(95) < 500 ms` (chặt hơn mục tiêu NFR `< 1.5s` / `< 2.0s`), `p(99) < 1200 ms`, `checks > 99%`.

```bash
NET=$(docker inspect nckh-qa-backend-1 --format '{{range $k,$v := .NetworkSettings.Networks}}{{$k}}{{end}}')
docker run --rm --network "$NET" \
  -v "$(pwd)/scripts:/scripts:ro" \
  -e BASE_URL=http://backend:8080 \
  -e TARGET_VUS=150 \
  grafana/k6:latest run /scripts/load-test.js
```

#### 5.2. Kịch bản tải đỉnh (`300 - 500 CCU` — Stress Test giờ mở ca đăng ký NFR 5.1 & 5.3)
- **Mục tiêu:** Đo khả năng chịu tải tối đa trên cấu hình 01 node Docker (`DB_POOL_SIZE=30`), xác định thông lượng đỉnh (`req/s`, số giao dịch tra cứu/phút `>= 250`, số giao dịch đăng ký/xét duyệt/phút `>= 100`), theo dõi `docker stats` (CPU/RAM của `backend` và `mysql`) và điểm bão hòa.

```bash
docker run --rm --network "$NET" \
  -v "$(pwd)/scripts:/scripts:ro" \
  -e BASE_URL=http://backend:8080 \
  -e TARGET_VUS=500 \
  grafana/k6:latest run /scripts/load-test.js
```

#### 5.3. Kịch bản tải tệp dung lượng lớn (`<= 50 MB`)
- Tạo tệp PDF hợp lệ kích thước `10 MB` và `45 MB`, đo thời gian trọn gói `POST /api/v1/reports/topics/{topic}` (gồm truyền multipart + kiểm tra magic bytes + quét ClamAV + lưu đĩa + ghi DB) và `GET /api/v1/reports/{id}/files/{file}`.
- **Ngưỡng đạt:** `95%` hoàn tất dưới `10 giây` theo Đặc tả bổ sung Mục 5.2.

---

## 4. Kết quả kiểm thử đã thực thi và hồ sơ bằng chứng

Bảng dưới đây tổng hợp toàn bộ các đợt kiểm thử đã chạy thực tế trên kho `BTL_ooad_group1` cùng tệp biên bản bằng chứng tương ứng (đồng bộ trực tiếp với Mục 4 của tài liệu *Báo cáo cài đặt thử nghiệm hệ thống*).

| Cấp độ | Phạm vi & Công cụ | Bản mã & Ngày chạy (UTC+7) | Kết quả thực đo | Bằng chứng lưu trữ |
| :--- | :--- | :--- | :--- | :--- |
| **Cấp độ 1** | JUnit 5 (`mvn -B test`) & JS (`node --check`) | `e238158` (22/12/2026) | `34/34` ca `@Test` PASS (`0` lỗi, `0` bỏ qua); `39/39` tệp JS đạt `0` lỗi | [Log 25](../baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md) |
| **Cấp độ 2 (API E2E)** | `scripts/check-demo.py` trên stack QA sạch (ClamAV thật) | `e238158` (22/12/2026 21:25) | `20/20` nhóm PASS trong `53` giây (mã thoát `0`), SSE `DS-07` = `0,364s`, phủ đủ `19/19` UC lõi + `9` UC bổ sung | [Log 25](../baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md) · [Biên bản `044969c`](#42-cấp-độ-2-biên-bản-e2e-và-kiểm-thử-trình-duyệt-chrome) |
| **Cấp độ 2 (UI Browser)** | Playwright Chrome (`1440×900`, `390×844`, 05 vai trò, VI/EN, 2 phiên SSE) | `0325ff8` (22/12/2026 20:28) | `20/20` E2E PASS (SSE `0,331s`); không tràn ngang ở Desktop/Mobile, giữ ngôn ngữ VI/EN, gửi/thu hồi SSE trực tiếp trong `927 ms` | [`evidence/level2-0325ff8/RESULTS.md`](evidence/level2-0325ff8/RESULTS.md) · [`desktop-admin.png`](evidence/level2-0325ff8/desktop-admin.png) · [`mobile-student.png`](evidence/level2-0325ff8/mobile-student.png) |
| **Cấp độ 3** | `scripts/check-level3.py` (Đồng thời, `@Version`, lịch hẹn, phục hồi, RTO) | `e238158` (22/12/2026 21:38) | `5/5` PASS (`CONC-01` `1×200/19×409`, `CONC-02` `1×200/1×409`, `CONC-03` `1×200/1×409`, `REC-01` `12,25s`, `REC-02` RTO `7,33s`) | [`evidence/level3-e238158/RESULTS.md`](evidence/level3-e238158/RESULTS.md) |
| **Cấp độ 4** | `scripts/check-level4.py` với `compose.tls.yml` (RBAC, ClamAV fail-closed, TLS 1.3) | `e238158` (22/12/2026 21:45) | `5/5` PASS (`SEC-01` cảnh báo `2,59s`, `SEC-02` `13/13` chặn vượt quyền, `SEC-03` fail-closed `503`, `SEC-04` ngắt SSE + `SQLSTATE 45000`, `SEC-05` `TLSv1.3`) | [`evidence/level4-e238158/RESULTS.md`](evidence/level4-e238158/RESULTS.md) |
| **Cấp độ 5 (SLA 150 CCU)** | `scripts/load-test.js` (`grafana/k6:latest`, `50->120->150->0` VUs / 80s) | Mốc 06/12/2026 (`nckh-sync-qa`) | `31.857` request (`395,3 req/s`), `0,00%` lỗi, `38.227/38.227` checks PASS, `avg = 113,28 ms`, `p(95) = 290,69 ms`, `p(99) = 383,86 ms`, `max = 676,24 ms` | [Log 17 Mục 4.6](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md#46-06122026--mở-rộng-theo-srscsdl--mở-rộng-demoqa-hoàn-thiện-mục-63--đo-tải-sla-k6) |
| **Cấp độ 5 (Stress 500 CCU & Tệp 50 MB)** | `load-test.js` (`TARGET_VUS=500`) & upload `10/45 MB` | Chưa thực thi | Chưa có biên bản chạy trên bản `e238158` (cần chạy bổ sung khi chuẩn bị vận hành thực tế) | *(Chưa có)* |

### 4.1. Cấp độ 1: Kiểm thử đơn vị và kiểm tra tĩnh (commit `e238158`)

Sau khi bổ sung 02 ca kiểm thử trên `FileValidationAndScannerTest` (kiểm chứng từ chối fail-closed `HTTP 503` kèm dọn tệp tạm khi ClamAV không khả dụng, và đối soát `AttachmentReconciliationService.verifyChecksums()` đánh dấu `UNAVAILABLE` + ghi `ATTACHMENT_INTEGRITY_FAILED` cho tệp thiếu/sai SHA-256), kết quả thực thi trên bản `e238158` (22/12/2026 21:25 UTC+7):
- `mvn -B test`: **`Tests run: 34, Failures: 0, Errors: 0, Skipped: 0`** trên đủ `11/11` lớp kiểm thử.
- `find src/main/resources/static/js -name '*.js' -exec node --check {} +`: **`39/39` tệp đạt, `0` lỗi cú pháp**.

### 4.2. Cấp độ 2: Biên bản E2E và kiểm thử trình duyệt Chrome

Đã hoàn tất 03 lần chạy E2E trên stack QA độc lập (MySQL 8.0, ClamAV thật, Mailpit, WireMock) với mã thoát `0` và `20/20` nhóm PASS:
1. **Commit `044969c` (22/12/2026, stack `nckh-qa-defense-044969c`):** `20/20` nhóm PASS, độ trễ SSE tại `DS-07` là `0,306` giây.
2. **Commit `0325ff8` (22/12/2026 20:28 UTC+7, stack `nckh-level2-0325ff8`):** `20/20` nhóm PASS, độ trễ SSE `0,331` giây, kết hợp kiểm thử giao diện Playwright Chrome headless với hai ngữ cảnh trình duyệt độc lập (Admin và Sinh viên). Chi tiết tại [`evidence/level2-0325ff8/RESULTS.md`](evidence/level2-0325ff8/RESULTS.md):
   - Desktop `1440×900` và Mobile `390×844` có chiều rộng tài liệu đúng `1440 px` và `390 px`, không tràn ngang.
   - Chuyển đổi ngôn ngữ VI/EN giữ đúng trạng thái sau khi tải lại trang (`"Sign in"`).
   - Đăng nhập 05 tài khoản (`24020052`, `gv01`, `hd01`, `dean01`, `admin01`) hiển thị đúng tổ hợp vai trò RBAC trên giao diện.
   - Admin gửi thông báo web, phiên SV thấy tiêu đề mới sau `927 ms` và mục tự biến mất khi Admin thu hồi mà không cần tải lại trang.
   - Ảnh bằng chứng: [`desktop-admin.png`](evidence/level2-0325ff8/desktop-admin.png) và [`mobile-student.png`](evidence/level2-0325ff8/mobile-student.png).
3. **Commit `e238158` (22/12/2026 21:25 UTC+7, stack `nckh-qa-verify`):** `20/20` nhóm PASS trong `53` giây, độ trễ SSE `0,364` giây, bổ sung đầy đủ assertions khép kín cho `UC 2.13` (thông báo toàn khoa và `>= 5` `scheduled_jobs` `PENDING`), `UC 2.14` (hội đồng nghiệm thu `DEFENSE` và chặn xung đột `422`) và `UC 2.15` (hủy ca `DS08-cancel`, chặn lý do trống `400`, hủy job `PENDING`, ghi `SHIFT_CANCELLED`).

<details>
<summary>Đầu ra nguyên bản của lần chạy E2E (20 dòng PASS — commit 044969c)</summary>

```text
PASS DS-01: common 401, five attempts, 30-minute lock and alert
PASS DS-02: read-only academic sync and scanner blocking
PASS DS-03: proposal, role and ownership, core fields locked with NS-05 whitelist
PASS extension: eligibility, required exception, historical snapshot, CV scope and applicant link
PASS DS-04: idempotency, ownership, 20 approvals, one active membership
PASS extension: assigned reports, authorized uploads, on-time and late submissions, idempotency and audit
PASS workspace: group materials and announcements, chat attachments, previews and SSE
PASS reports and appointments: repeat uploads, object authorization, calendar conflict
PASS DS-05: @Version conflict, 100% panel, scores hidden before publication
PASS DS-06: window, same-topic guard, independent panel and original result preserved
PASS DS-07: SSE in 0.306s, Mailpit, revoke
PASS DS-08: public manual and scheduled close status, 503 retry, 422 intervention, stable idempotency key
PASS DS-09: revoke persisted session and SSE, keep one active admin
PASS DS-10: masked audit, immutable triggers, 30 business tables
PASS current period: publishing switches the calendar while enrolled members can still open the previous workspace
PASS UC 3.4 & 3.27: anonymous and authenticated error reports, admin take/resolve/reject
PASS NFR 6: dynamic system_configs listing, validation, update and audit
PASS UC 3.23: Dean period summary, report export, and transition to SUMMARIZED
PASS UC 3.9 & 3.26: evaluation results RBAC gating and targeted role notifications
PASS Startup Recovery B3: interrupted IN_PROGRESS scheduled job recovered to COMPLETED
```

</details>

### 4.3. Cấp độ 3: Đồng thời, giao dịch và phục hồi/sao lưu (commit `e238158`)

Thực thi ngày 22/12/2026 21:38 UTC+7 trên stack QA sạch `nckh-level3` bằng lệnh `python -X utf8 scripts/check-level3.py --project nckh-level3`, đạt **`5/5` PASS** (mã thoát `0`). Biên bản đầy đủ tại [`evidence/level3-e238158/RESULTS.md`](evidence/level3-e238158/RESULTS.md):

```text
PASS CONC-01: 20 parallel approvals -> 1x200, 19x409, 0x403, 0x500; status=FULL_QUOTA, active_members=1
PASS CONC-02: 2 parallel @Version=0 writes -> 1x200, 1x409; persisted version=1
PASS CONC-03: 2 parallel overlapping appointment confirms -> 1x200, 1x409; confirmed=1, pending APPOINTMENT_REMINDER=1
PASS REC-01: restart recovery in 12.25s -> scheduled_jobs=COMPLETED, outbox_events=DELIVERED, faculty_sync_tasks=COMPLETED
PASS REC-02: mysqldump 92.1 KB in 0.59s, full restore RTO=7.33s (<= 7200s); missing physical file -> 404, storage_status=UNAVAILABLE, audit=FILE_MISSING_AFTER_RESTORE
```

### 4.4. Cấp độ 4: Bảo mật, phân quyền RBAC, ClamAV fail-closed và TLS 1.3 (commit `e238158`)

Thực thi ngày 22/12/2026 21:45 UTC+7 trên stack QA sạch `nckh-level4` bật `compose.tls.yml` (`TLS_ENABLED=true`, `COOKIE_SECURE=true`) bằng lệnh `python -X utf8 scripts/check-level4.py --project nckh-level4 --url https://127.0.0.1:8180`, đạt **`5/5` PASS** (mã thoát `0`). Biên bản đầy đủ tại [`evidence/level4-e238158/RESULTS.md`](evidence/level4-e238158/RESULTS.md):

```text
PASS SEC-05: negotiated=TLSv1.3 (TLS_AES_256_GCM_SHA384), TLSv1.2 rejected, Set-Cookie has HttpOnly+Secure, missing X-CSRF-TOKEN -> 403
PASS SEC-01: uniform 401, 5 failures -> 29-min lockout, admin alert delivered in 2.59s (<= 60s)
PASS SEC-02: RBAC matrix enforced across 6 actor roles (13 checks 401/403/404), 0 score/password leaks, audit ACCESS_DENIED=9, UNAUTHENTICATED=2
PASS SEC-03: .exe/spoofed-PDF/EICAR blocked (422 + FILE_MALWARE_BLOCKED); ClamAV stopped -> fail-closed 503, 0 leftover .upload temp files
PASS SEC-04: admin lock immediately closed SSE (session-ended) & revoked HTTP (401); MySQL triggers rejected UPDATE/DELETE on audit_logs (SQLSTATE 45000)
```

### 4.5. Cấp độ 5: Hiệu năng và chịu tải Grafana `k6`

- **Đã thực thi (tải chuẩn SLA `100 - 150 CCU`, ngày 06/12/2026 trên stack QA `nckh-sync-qa`):** chạy `grafana/k6:latest` với `scripts/load-test.js` (`50 -> 120 -> 150 -> 0` VUs trong `80` giây), ghi nhận tại [Baseline Log 17 Mục 4.6](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md#46-06122026--mở-rộng-theo-srscsdl--mở-rộng-demoqa-hoàn-thiện-mục-63--đo-tải-sla-k6):
  - Đỉnh `150 VUs`, tổng **`31.857` request** (thông lượng **`395,3 req/s`**, tương đương `23.718` yêu cầu/phút).
  - Tỷ lệ lỗi **`0,00%`**, **`38.227/38.227` checks PASS (`100%`)**.
  - Độ trễ phản hồi: `avg = 113,28 ms`, **`p(95) = 290,69 ms`** (`< 500 ms` mục tiêu và `< 1.500 ms` NFR), **`p(99) = 383,86 ms`** (`< 1.200 ms`), `max = 676,24 ms`.
- **Chưa thực thi trên bản `e238158`:** Kịch bản tải đỉnh mở ca `300 - 500 CCU` (`TARGET_VUS=500`) và đo thời gian trọn gói tải lên/xuống tệp PDF `10 MB` / `45 MB` có quét ClamAV thật; khi chạy bổ sung, lưu log tóm tắt `k6` và `docker stats` vào `evidence/level5-<commit>/RESULTS.md` và cập nhật Bảng 4.4 trong báo cáo chính thức.
