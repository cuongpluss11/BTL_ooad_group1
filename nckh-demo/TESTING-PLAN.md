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

**Kiểm thử giao diện chuyên sâu (`UI-01`–`UI-18`) và rà soát câu chữ giao diện:** Đợt `0325ff8` đã xác minh phần nền trên Chrome headless (`1440×900`, `390×844`, VI/EN, 05 tài khoản vai trò, SSE 2 phiên). Bộ đầy đủ `18` ca UI chuyên sâu (`UI-01`–`UI-18`, gồm responsive 4 kích thước, đa trình duyệt Chrome/Edge/Firefox/Safari, chống nhấn đúp, khóa trường cốt lõi, kiểm soát tệp/cảnh báo, biểu đồ tổng hợp, che điểm `[MASKED]` trên UI) theo [`docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](../docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md#2-kịch-bản-kiểm-thử-giao-diện-ui--usability-testing) và hạng mục rà soát câu chữ "quá AI" trên giao diện được phân công cho 05 thành viên tại [`docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md`](../docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md).

---

### Cấp độ 3: Kiểm thử đồng thời, giao dịch và sao lưu/phục hồi

Biên bản ngày 22/12/2026 cho commit `e238158` ghi nhận **`5/5` ca đạt** (`CONC-01`–`CONC-03`, `REC-01`–`REC-02`) qua kịch bản tự động [`scripts/check-level3.py`](scripts/check-level3.py) trên stack QA sạch `nckh-level3`. [Xem kết quả thực chạy](evidence/level3-e238158/RESULTS.md).

| Mã ca | Hạng mục kiểm thử | Cách thực hiện | Kỳ vọng đạt | Kết quả thực đo (`e238158`) |
| :--- | :--- | :--- | :--- | :--- |
| `CONC-01` | Duyệt suất cuối 20 luồng đồng thời | Gửi 20 yêu cầu `POST /api/v1/registrations/{id}/approve` song song cho suất cuối cùng (có sẵn trong `DS-04`). | Đúng `1` sinh viên được duyệt, `current_approved_students == max_quota`, không có sinh viên thuộc 2 đề tài hoạt động trong cùng đợt, `0` lỗi deadlock thoát ra cho người dùng. | **PASS** (`1×200`, `19×409`, `0×403`, `0×500`; `FULL_QUOTA`, `active_members = 1`) |
| `CONC-02` | Ghi đè điểm hội đồng (`@Version`) | 02 thành viên hoặc 02 phiên cập nhật đồng thời cùng `evaluation_record` với `expectedVersion` cũ (`DS-05`). | 01 yêu cầu thành công, yêu cầu còn lại nhận `HTTP 409 Conflict`, dữ liệu điểm không bị ghi đè âm thầm. | **PASS** (`1×200`, `1×409`, `0×500`; `version = 1`) |
| `CONC-03` | Trùng khung giờ lịch hẹn | 02 yêu cầu xác nhận lịch hẹn chồng lấn thời gian cho cùng `lecturer_id`. | Chỉ 01 lịch chuyển `CONFIRMED`, lịch còn lại bị từ chối với lỗi xung đột. | **PASS** (`1×200`, `1×409`, `0×500`; `confirmed = 1`, `APPOINTMENT_REMINDER = 1`) |
| `REC-01` | Phục hồi tác vụ treo khi khởi động lại | Đặt 01 bản ghi `scheduled_jobs`, `outbox_events`, `faculty_sync_tasks` sang `IN_PROGRESS` quá hạn, chạy `docker compose -p nckh-qa restart backend`. | Trong vòng 01 chu kỳ polling sau khi khởi động, toàn bộ bản ghi được thu hồi và hoàn tất (`COMPLETED` / `DELIVERED`). | **PASS** (thu hồi đủ 03 bảng trong `12,25` giây: `COMPLETED` / `DELIVERED` / `COMPLETED`) |
| `REC-02` | Sao lưu, khôi phục và đối soát tệp thiếu | Chạy `mysqldump --single-transaction`, khôi phục toàn bộ CSDL để đo RTO, xóa 01 tệp vật lý trong volume `/var/nckh/files` và truy vấn tải tệp. | Thời gian khôi phục `RTO <= 2 giờ` (thực tế demo `< 5 phút`); bản ghi mất tệp gốc trả `404`, tự động đánh dấu `storage_status = UNAVAILABLE` qua `REQUIRES_NEW` và ghi audit `FILE_MISSING_AFTER_RESTORE`. | **PASS** (`92,1 KB` trong `0,59s`; RTO = `7,33s`; tải tệp thiếu trả `404`, `UNAVAILABLE`, audit `FILE_MISSING_AFTER_RESTORE`) |

**Lệnh thực thi:**
```bash
python3 scripts/check-level3.py --project nckh-qa
```

---

### Cấp độ 4: Kiểm thử bảo mật, phân quyền và TLS 1.3

Biên bản ngày 22/12/2026 cho commit `e238158` ghi nhận **`5/5` ca đạt** (`SEC-01`–`SEC-05`) qua kịch bản tự động [`scripts/check-level4.py`](scripts/check-level4.py) trên stack QA sạch bật `compose.tls.yml` (`TLSv1.3`). [Xem kết quả thực chạy](evidence/level4-e238158/RESULTS.md).

| Mã ca | Hạng mục bảo mật | Cách thực hiện | Kỳ vọng đạt | Kết quả thực đo (`e238158`) |
| :--- | :--- | :--- | :--- | :--- |
| `SEC-01` | Chống dò mật khẩu & khóa 30 phút | Gửi 05 lần sai mật khẩu liên tiếp trong 05 phút từ cùng IP. | Trả `401` đồng nhất (không lộ tồn tại tài khoản), lần thứ 5 khóa tạm 30 phút và gửi cảnh báo cho Admin trong `<= 01` phút. | **PASS** (`401` đồng nhất, khóa `29-30` phút, cảnh báo Admin trong `2,59s`) |
| `SEC-02` | Kiểm tra ma trận RBAC `7 x 5` | Dùng token của từng vai trò (Khách, SV, GV, HĐ, Trưởng khoa, Admin) gọi các endpoint vượt quyền (Admin xem điểm, SV tải CV SV khác, GV duyệt đề tài mình, SV xem điểm trước `result_publish_date`). | `100%` trả `401`/`403`/`404`, không rò rỉ `password_hash` hay điểm chưa công bố, và ghi nhận `ACCESS_DENIED`/`UNAUTHENTICATED_ACCESS` vào `audit_logs`. | **PASS** (`13/13` chặn trên `06` nhóm vai trò, `0` rò rỉ, `9` `ACCESS_DENIED` + `2` `UNAUTHENTICATED_ACCESS`) |
| `SEC-03` | Quét mã độc fail-closed & magic bytes | Tải lên tệp `.exe`, tệp `.pdf` giả mạo header, tệp chứa chuỗi `EICAR`, và thử tải lên khi dừng container `clamav`. | Chặn 100% tệp độc hại/giả mạo (`400`/`422`); khi `clamav` dừng phải từ chối fail-closed (`503`), không phát hành tệp chưa quét và dọn sạch tệp tạm. | **PASS** (`422` + `FILE_MALWARE_BLOCKED` cho `.exe`/PDF giả/`EICAR`; dừng `clamav` trả `503`, `0` tệp `.upload` rác) |
| `SEC-04` | Thu hồi phiên tức thời & bất biến nhật ký | Admin khóa tài khoản đang mở phiên Web + SSE; thử chạy `UPDATE`/`DELETE` trực tiếp trên `audit_logs` trong MySQL. | Phiên HTTP trả `401` ngay lập tức, kết nối SSE nhận `session-ended` và đóng; MySQL từ chối `UPDATE`/`DELETE` với `SQLSTATE 45000`. | **PASS** (khóa `sv02` đóng SSE `session-ended` + `401`; MySQL chặn `UPDATE`/`DELETE` bằng `SQLSTATE 45000`) |
| `SEC-05` | Mã hóa đường truyền TLS 1.3 & CSRF | Khởi động với `compose.tls.yml`, kiểm tra giao thức `TLSv1.3` qua `openssl s_client` / SSLSocket, gửi `POST` không kèm `X-CSRF-TOKEN`. | Kết nối chỉ đàm phán `TLSv1.3` (từ chối `TLSv1.2`), cookie gắn `HttpOnly` + `Secure`, yêu cầu thiếu CSRF bị chặn `403`. | **PASS** (`TLSv1.3` `TLS_AES_256_GCM_SHA384`, từ chối `TLSv1.2`, `HttpOnly`+`Secure`, thiếu CSRF trả `403`) |

**Lệnh thực thi:**
```bash
python3 scripts/check-level4.py --project nckh-qa --url https://127.0.0.1:8180
```

---

### Cấp độ 5: Kiểm thử hiệu năng và chịu tải (Grafana `k6` nội mạng & Kaggle Notebook)

Sử dụng kịch bản nội mạng [`scripts/load-test.js`](scripts/load-test.js) kết hợp bộ kịch bản phát tải từ xa trên **Kaggle Notebook** ([`docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](../docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md#5-kiểm-tải-nfr-trên-kaggle-notebook-bằng-grafana-k6), gồm 05 hồ sơ `LT-01` đến `LT-05`) để tách máy phát tải khỏi tài nguyên Docker backend. Kịch bản tải chuẩn nội mạng `100 - 150 CCU` đã chạy đạt ngày 06/12/2026 (`0,00%` lỗi, `p(95) = 290,69 ms`, xem Mục 4.5); các hồ sơ Kaggle `LT-01`–`LT-05` (`smoke`, `standard_150`, `peak_500`, `spike_500`, `upload_50mb`) được phân công thực thi trong [`docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md`](../docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md).

#### 5.1. Kịch bản tải chuẩn nội mạng (`100 - 150 CCU` — kiểm chứng SLA NFR 5.2)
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

#### 5.2. Kịch bản tải đỉnh nội mạng (`300 - 500 CCU` — Stress Test giờ mở ca đăng ký NFR 5.1 & 5.3)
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

#### 5.4. Kiểm tải từ xa trên Kaggle Notebook (`LT-01` đến `LT-05`)
- Mở Cloudflare Quick Tunnel (`cloudflared tunnel --url http://localhost:8080`) trỏ vào stack QA và chạy lần lượt 05 Cell trong [`docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`](../docs/KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md#53-mã-nguồn-kaggle-notebook-copy-paste-chạy-tuần-tự-05-cell) cho 05 hồ sơ: `LT-01` (`smoke`, 10 VUs / 30s), `LT-02` (`standard_150`, 150 VUs / 3 phút), `LT-03` (`peak_500`, 500 VUs / 4 phút), `LT-04` (`spike_500`, 20 -> 500 VUs đột biến), `LT-05` (`upload_50mb`, 4,5 MB qua tunnel và 10/45 MB nội mạng), xuất `nckh_sla_report.csv`, `nckh_k6_latency_charts.png` và log `docker stats`.

---

## 4. Kết quả kiểm thử đã thực thi và hồ sơ bằng chứng

Bảng dưới đây tổng hợp toàn bộ các đợt kiểm thử đã chạy thực tế trên kho `BTL_ooad_group1` cùng tệp biên bản bằng chứng tương ứng (đồng bộ trực tiếp với Mục 4 của tài liệu *Báo cáo cài đặt thử nghiệm hệ thống*).

| Cấp độ | Phạm vi & Công cụ | Bản mã & Ngày chạy (UTC+7) | Kết quả thực đo | Bằng chứng lưu trữ |
| :--- | :--- | :--- | :--- | :--- |
| **Cấp độ 1** | JUnit 5 (`mvn -B test`) & JS (`node --check`) | `e238158` (22/12/2026) | `34/34` ca `@Test` PASS (`0` lỗi, `0` bỏ qua); `39/39` tệp JS đạt `0` lỗi | [Log 25](../baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md) |
| **Cấp độ 2 (API E2E)** | `scripts/check-demo.py` trên stack QA sạch (ClamAV thật) | `e238158` (22/12/2026 21:25) | `20/20` nhóm PASS trong `53` giây (mã thoát `0`), SSE `DS-07` = `0,364s`, phủ đủ `19/19` UC lõi + `9` UC bổ sung | [Log 25](../baseline-logs/25-DEMO-REPORT-AND-TESTING-PLAN-CHANGELOG.md) · [Biên bản `044969c`](#42-cấp-độ-2-biên-bản-e2e-và-kiểm-thử-trình-duyệt-chrome) |
| **Cấp độ 2 (UI Browser nền)** | Playwright Chrome (`1440×900`, `390×844`, 05 vai trò, VI/EN, 2 phiên SSE) | `0325ff8` (22/12/2026 20:28) | `20/20` E2E PASS (SSE `0,331s`); không tràn ngang ở Desktop/Mobile, giữ ngôn ngữ VI/EN, gửi/thu hồi SSE trực tiếp trong `927 ms` | [`evidence/level2-0325ff8/RESULTS.md`](evidence/level2-0325ff8/RESULTS.md) · [`desktop-admin.png`](evidence/level2-0325ff8/desktop-admin.png) · [`mobile-student.png`](evidence/level2-0325ff8/mobile-student.png) |
| **Cấp độ 3** | `scripts/check-level3.py` (Đồng thời, `@Version`, lịch hẹn, phục hồi, RTO) | `e238158` (22/12/2026 21:38) | `5/5` PASS (`CONC-01` `1×200/19×409`, `CONC-02` `1×200/1×409`, `CONC-03` `1×200/1×409`, `REC-01` `12,25s`, `REC-02` RTO `7,33s`) | [`evidence/level3-e238158/RESULTS.md`](evidence/level3-e238158/RESULTS.md) |
| **Cấp độ 4** | `scripts/check-level4.py` với `compose.tls.yml` (RBAC, ClamAV fail-closed, TLS 1.3) | `e238158` (22/12/2026 21:45) | `5/5` PASS (`SEC-01` cảnh báo `2,59s`, `SEC-02` `13/13` chặn vượt quyền, `SEC-03` fail-closed `503`, `SEC-04` ngắt SSE + `SQLSTATE 45000`, `SEC-05` `TLSv1.3`) | [`evidence/level4-e238158/RESULTS.md`](evidence/level4-e238158/RESULTS.md) |
| **Cấp độ 5 (SLA 150 CCU nội mạng)** | `scripts/load-test.js` (`grafana/k6:latest`, `50->120->150->0` VUs / 80s) | Mốc 06/12/2026 (`nckh-sync-qa`) | `31.857` request (`395,3 req/s`), `0,00%` lỗi, `38.227/38.227` checks PASS, `avg = 113,28 ms`, `p(95) = 290,69 ms`, `p(99) = 383,86 ms`, `max = 676,24 ms` | [Log 17 Mục 4.6](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md#46-06122026--mở-rộng-theo-srscsdl--mở-rộng-demoqa-hoàn-thiện-mục-63--đo-tải-sla-k6) |
| **Đợt mở rộng (UI `UI-01`–`UI-18`, NFR `BG`/`FI`/`RCV`, Kaggle `LT-01`–`LT-05`, rà văn phong UI)** | Giao 05 thành viên thực hiện song song không xung đột theo quy trình 02 pha | Đang phân công | Chưa nộp biên bản thực đo (xem phân công độc quyền nhánh/cổng/thư mục tại [`docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md`](../docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md)) | `evidence/member-*/`, `evidence/kaggle-k6-summary/` |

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

---

## 5. Bộ ca kiểm thử phi chức năng chuyên sâu (Tiến trình nền, Tiêm lỗi & Phục hồi) và Phân công nhóm

Mục này mở rộng các kịch bản chuyên sâu cho nhóm yêu cầu phi chức năng khó kiểm chứng bằng thao tác thông thường (hẹn giờ trước 30 phút, hết hạn phiên 30 phút, chuyển giai đoạn tự động, tiêm lỗi dịch vụ ngoài và phục hồi tiến trình nền sau sự cố) để phân công trực tiếp cho đủ **05 thành viên Nhóm 1** khớp với mảng Hệ thống con từng người phụ trách trong [`docs/PHAN-CHIA-CONG-VIEC-THIET-KE-HE-THONG-CON.md`](../docs/PHAN-CHIA-CONG-VIEC-THIET-KE-HE-THONG-CON.md).

### 5.1. Bốn kỹ thuật chuẩn hóa kiểm thử thời gian và tiến trình nền

Không chờ thời gian thực (30 phút hoặc nhiều ngày) và không chỉnh đồng hồ hệ điều hành. Toàn bộ các ca kiểm thử bên dưới dùng 04 kỹ thuật dựa trên hai điểm móc sẵn có của mã nguồn: bean `Clock` (`ClockConfig`, múi giờ `Asia/Ho_Chi_Minh`) và hàng đợi bền vững trong MySQL (`scheduled_jobs`, `outbox_events`, `faculty_sync_tasks`) được quét định kỳ (`1 giây` ở `JobPollingScheduler` và `FacultySyncWorker`; `250 ms` / `750 ms` ở `NotificationWorker`).

| Ký hiệu | Kỹ thuật kiểm thử | Cách áp dụng trên `nckh-demo` | Khi nào sử dụng |
| :---: | :--- | :--- | :--- |
| **KT-A** | Đồng hồ cố định (`Clock.fixed`) | Tiêm `Clock.fixed(Instant, ZoneId.of("Asia/Ho_Chi_Minh"))` trong JUnit 5 cho `ScheduledJobHandler`, `SessionTokenStore`, `WorkingDayCalendar`. | Kiểm tra nhanh (vài ms) các nhánh biên thời gian, lệch `schedule_version` (`SKIPPED`), chống gửi lặp idempotent. |
| **KT-B** | Mốc nghiệp vụ sát ngưỡng (Near-threshold E2E) | Tạo lịch/ca trên stack QA thật sát mốc kích hoạt, ví dụ `startTime = now + 30 phút 5 giây` (cho nhắc trước 30 phút) hoặc `openTime = now + 4s`, `closeTime = now + 10s`. | Chứng minh luồng đầu-cuối thật từ API đến DB, worker, SSE và Mailpit mà chỉ chờ 5–15 giây, không can thiệp DB. |
| **KT-C** | Dịch mốc dữ liệu trên DB QA (Time-travel QA) | Tạo nghiệp vụ qua API để xác nhận hệ thống tính đúng mốc gốc, sau đó chạy `UPDATE` dịch `scheduled_at`, `report_deadline`, `last_accessed_at`, `locked_until` hoặc `lease_until` trên MySQL của stack QA độc lập. | Kiểm tra mốc dài ngày (`REPORT_DEADLINE`, `PERIOD_REFRESH`), hết hạn phiên/khóa 30 phút và quá hạn lease worker. |
| **KT-D** | Tiêm lỗi & gián đoạn hạ tầng (Fault Injection) | Dùng `docker compose -p nckh-qa stop/start/kill` (`backend`, `clamav`, `mailpit`), lập trình WireMock (`503`, `429` + `Retry-After`, `422`, delay quá `3500 ms` timeout, JSON lỗi), hoặc sửa/xóa tệp trong `/var/nckh/files`. | Kiểm tra fail-closed, retry backoff, độc lập kênh `WEB`/`EMAIL`, `RPO = 0` khi sập đột ngột và phục hồi B3. |

---

### 5.2. Danh mục 15 ca kiểm thử phi chức năng chuyên sâu

#### Nhóm 1: Tiến trình nền theo thời gian và lịch trình (`BG-01` đến `BG-05`)

| Mã ca | Hạng mục kiểm thử | Phụ trách | Kỹ thuật | Cách thực hiện chi tiết trên stack QA (`nckh-qa`) | Tiêu chí đạt & Bằng chứng cần nộp |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `BG-01` | Nhắc lịch hẹn trước 30 phút (`APPOINTMENT_REMINDER`) & hủy trước giờ nhắc | **Hoàng Xuân Lực** | `KT-A`, `KT-B` | 1. **Nhánh gửi nhắc:** SV đặt lịch `startTime = now + 30p 5s`, `endTime = startTime + 30p`; GV xác nhận (`POST /appointments/{id}/confirm`); kiểm tra `scheduled_jobs.scheduled_at == startTime - 30p`; chờ 6–8 giây.<br>2. **Nhánh hủy trước giờ nhắc:** đặt lịch `startTime = now + 30p 15s`, xác nhận rồi gọi `POST /appointments/{id}/cancel` ngay lập tức; chờ qua mốc `scheduled_at`.<br>3. **Unit test (`ScheduledJobHandlerTest`):** dùng `Clock.fixed` kiểm tra `remindAppointment()` cho nhánh hợp lệ, nhánh lệch `schedule_version`, nhánh quá `start_time` và nhánh gọi lặp khi `is_reminder_sent = true`. | Nhánh 1: `scheduled_jobs.status = COMPLETED`, `appointments.is_reminder_sent = 1`, cả SV và GV nhận thông báo `"Lịch hẹn sắp bắt đầu"` qua Web/SSE và đủ 02 email trên Mailpit với độ trễ `<= 60s` so với `scheduled_at`. Nhánh 2: job chuyển `CANCELLED`, `0` thông báo/email gửi ra. Unit test đạt 100%. |
| `BG-02` | Chuyển giai đoạn đợt tự động (`PERIOD_REFRESH`) & gắn nhãn báo cáo quá hạn (`REPORT_DEADLINE`) | **Nguyễn Mạnh Cường** | `KT-A`, `KT-C` | 1. Trưởng khoa công bố đợt mới có 01 đề tài `IN_PROGRESS` chưa nộp báo cáo (`POST /api/v1/periods`), kiểm tra sinh `>= 5` `scheduled_jobs` `PENDING`.<br>2. Dịch `report_deadline` của đợt và `scheduled_at` của job `REPORT_DEADLINE` về `NOW() - 2s` trên MySQL QA; chờ 2 giây polling.<br>3. Sau khi worker chạy, SV nộp 01 báo cáo mới vào đề tài đó. | `research_periods.status` tự chuyển `DEFENSE_PHASE` trong `<= 60s`, ghi audit `PERIOD_PHASE_CHANGED`, `markOverdueReports()` tự tạo bản ghi `NOT_SUBMITTED` cho nhóm chưa nộp; tệp SV nộp sau hạn bị gắn `LATE` (`100%`). |
| `BG-03` | Tự động mở ca (`SHIFT_OPEN`), tự động đóng ca (`SHIFT_CLOSE`) & đồng bộ Khoa `<= 05` phút | **Vũ Việt Dũng** | `KT-B` | 1. Admin tạo ca mới gắn 01 đề tài đã đủ `min_student_quota` và 01 đơn `PENDING` khác, đặt `openTime = now + 4s`, `closeTime = now + 10s`.<br>2. Quan sát tự động sau mốc `openTime` (giây 5–6) và sau mốc `closeTime` (giây 11–13) mà không gọi API mở/đóng thủ công. | Mở ca trong `<= 60s` (`status = OPEN`, thông báo SV, audit `SHIFT_OPENED`); đóng ca trong `<= 60s` (`status = CLOSED`, đề tài đủ sĩ số sang `IN_PROGRESS`, đơn `PENDING` bị `REJECTED`, tạo `faculty_sync_tasks` và đẩy WireMock Khoa thành công trong `<= 5 phút`, ghi `SHIFT_CLOSED`). |
| `BG-04` | Hết hạn phiên 30 phút không hoạt động & Heartbeat SSE không tự gia hạn phiên | **Nguyễn Tuấn Lâm** | `KT-A`, `KT-C` | 1. **Unit test (`SessionTokenStore`):** dùng `Clock.fixed` kiểm tra `authenticate(raw, true)` tại `29p 59s` (trả `PrincipalAccount`) và `30p 01s` (trả `null`).<br>2. **E2E QA:** SV đăng nhập, mở luồng SSE `/api/v1/notifications/stream` (nhận heartbeat định kỳ 15s từ `SsePublisherRegistry`); chạy `UPDATE user_sessions SET last_accessed_at = NOW() - INTERVAL 31 MINUTE WHERE account_id = ...`; sau khi nhận 01 nhịp heartbeat SSE, gọi `GET /api/v1/auth/me`. | Unit test đúng tại mốc biên 30 phút; trên QA dù luồng SSE vẫn nhận heartbeat nhưng `last_accessed_at` không bị gia hạn và `GET /api/v1/auth/me` trả `401 Unauthorized`. |
| `BG-05` | Hết hạn khóa đăng nhập tạm 30 phút & Độ phủ `audit_logs` tiến trình nền | **Tạ Duy Anh** | `KT-A`, `KT-C` | 1. Gửi 05 lần sai mật khẩu cho 01 tài khoản SV để kích hoạt khóa 30 phút; thử đăng nhập đúng mật khẩu xác nhận vẫn trả `401`.<br>2. Dịch `accounts.locked_until = NOW() - INTERVAL 5 SECOND` trên DB QA và đăng nhập lại bằng mật khẩu đúng.<br>3. Truy vấn `audit_logs` đối chiếu đủ cả sự kiện người dùng và sự kiện tiến trình nền (`actor_id IS NULL`). | Khi đang khóa: mật khẩu đúng vẫn bị chặn `401`; sau mốc 30 phút: đăng nhập thành công `200` và `failed_login_attempts` đặt lại `0`; `audit_logs` có đủ `timestamp`, `ip_address`, `action`, `previous_data_value`/`new_data_value` cho cả tác nhân người dùng và job nền. |

#### Nhóm 2: Tiêm lỗi dịch vụ ngoài và ranh giới an toàn (`FI-01` đến `FI-05`)

| Mã ca | Hạng mục kiểm thử | Phụ trách | Kỹ thuật | Cách thực hiện chi tiết trên stack QA (`nckh-qa`) | Tiêu chí đạt & Bằng chứng cần nộp |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `FI-01` | Tiêm lỗi `FacultyAPI`: `503`, `429` + `Retry-After`, timeout mạng `> 3,5s` và `422` cần can thiệp | **Vũ Việt Dũng** | `KT-D` | 1. Cấu hình WireMock `:8192` trả `503`, rồi ở ca khác trả `429` kèm `Retry-After: 3` → đóng ca → quan sát `faculty_sync_tasks.retry_count` và `next_retry_at`, sau đó trả lại `200` để worker tự đồng bộ bù.<br>2. Cấu hình WireMock delay `5000 ms` (vượt `ReadTimeout = 3500 ms` trong `ClockConfig`) → đóng ca thứ 2.<br>3. Cấu hình WireMock trả `422` → kiểm tra trạng thái & cảnh báo Admin → nhả lỗi và gọi `POST /api/v1/admin/faculty-sync/{id}/retry`. | Nhánh `503`: lùi thời gian theo hàm mũ (lần đầu `2s`) và tự `COMPLETED` khi dịch vụ phục hồi. Nhánh `429`: lùi thời gian đúng `Retry-After` rồi tự `COMPLETED`. Nhánh timeout: không treo worker, ghi nhận lỗi và thử lại đúng lịch. Nhánh `422`: chuyển `FAILED_INTERVENTION_REQUIRED`, báo Admin `<= 60s`, `retry` giữ nguyên `approved_payload` và `idempotency_key` gốc. |
| `FI-02` | Tiêm lỗi `UniversityAPI`: `503`, `404`, timeout `5s` và JSON thiếu trường bắt buộc | **Nguyễn Mạnh Cường** | `KT-D` | 1. SV cập nhật sẵn kỹ năng tự khai và đồng bộ thành công lần đầu để có dữ liệu học vụ gốc (`gpa`, `cpa`, `class_name`).<br>2. Lần lượt lập trình WireMock `:8191` trả `503`, `404`, delay `5000 ms`, và `200` với JSON thiếu `gpa`/`className` (hoặc dừng hẳn `external-mock`).<br>3. Gọi `POST /api/v1/profile/sync` ở từng tình huống. | Cả 04 tình huống đều không trả `500`, không làm hỏng hoặc xóa trắng dữ liệu học vụ/tự khai đã lưu trong `student_profiles`, trả `HTTP 200` kèm hồ sơ hiện có và thông điệp `warning` mô tả rõ sự cố. |
| `FI-03` | Tiêm lỗi máy chủ SMTP (`mailpit` dừng) & độc lập kênh `WEB` vs `EMAIL` | **Hoàng Xuân Lực** | `KT-D` | 1. Chạy `docker compose -p nckh-qa stop mailpit`.<br>2. Admin gửi 01 thông báo kênh `"BOTH"` tới SV đang mở SSE.<br>3. Kiểm tra bảng `outbox_events` sau 3 giây, sau đó chạy `docker compose -p nckh-qa start mailpit` và chờ chu kỳ retry kế tiếp. | Giao dịch tạo thông báo không bị rollback; kênh `WEB` chuyển `DELIVERED` và đẩy SSE `< 1,0s` ngay cả khi `mailpit` dừng; kênh `EMAIL` tăng `retry_count` và đặt `next_retry_at`; khi `mailpit` bật lại, email tự gửi bù sang `DELIVERED` và xuất hiện trên hộp thư Mailpit. |
| `FI-04` | Tiêm lỗi `clamav` dừng giữa chừng (Fail-Closed `503`) trên 04 luồng tải tệp & dọn tệp khi rollback | **Nguyễn Tuấn Lâm** | `KT-D` | 1. Chạy `docker compose -p nckh-qa stop clamav`.<br>2. Thử tải tệp PDF sạch lên đủ 04 luồng: CV (`UC 2.3`), Báo cáo (`UC 2.5`), Tài liệu HD (`UC 2.17`), Minh chứng khiếu nại (`UC 2.6`).<br>3. Kiểm tra `/var/nckh/files`, bảng `attachment_metadata` và hộp thư cảnh báo Admin; sau đó bật lại `clamav` và tải lại tệp.<br>4. Kiểm chứng nhánh giao dịch nghiệp vụ bị lỗi sau bước lưu tệp (ví dụ quá giờ bảo vệ ở `UC 2.5`) không để lại tệp mồ côi. | 100% 04 luồng từ chối fail-closed `503`, phát cảnh báo `MalwareAlert` cho Admin, `0` bản ghi `attachment_metadata` mới và `0` tệp `.upload` tồn đọng; sau khi bật lại `clamav`, tải tệp hoạt động lại bình thường. |
| `FI-05` | Tiêm lỗi sửa/xóa `audit_logs` & kiểm chứng `REQUIRES_NEW` khi vượt quyền lặp lại | **Tạ Duy Anh** | `KT-D` | 1. Kết nối trực tiếp MySQL QA chạy `UPDATE audit_logs SET action='HACK' LIMIT 1` và `DELETE FROM audit_logs LIMIT 1`.<br>2. Gửi liên tiếp các yêu cầu vượt quyền từ SV/GV/Admin sang endpoint cấm (Admin xem điểm `UC 3.9`, SV duyệt đề tài, GV tự duyệt đề tài mình).<br>3. Dùng `admin01` gọi `GET /api/v1/admin/audit` kiểm tra bản ghi vượt quyền và che điểm. | Cả `UPDATE` và `DELETE` bị trigger MySQL chặn bằng `SQLSTATE 45000`; mọi nỗ lực vượt quyền trả `403` và vẫn lưu trọn vẹn `ACCESS_DENIED` / `OBJECT_ACCESS_DENIED` nhờ giao dịch `REQUIRES_NEW`, gửi cảnh báo Admin `<= 60s`; 100% giá trị điểm trả cho Admin hiển thị `[MASKED]`. |

#### Nhóm 3: Phục hồi sự cố tiến trình nền, tính bền vững và toàn vẹn dữ liệu (`RCV-01` đến `RCV-05`)

| Mã ca | Hạng mục kiểm thử | Phụ trách | Kỹ thuật | Cách thực hiện chi tiết trên stack QA (`nckh-qa`) | Tiêu chí đạt & Bằng chứng cần nộp |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `RCV-01` | Giết nóng `backend` (`docker kill` — Sự cố Loại 1, `RPO = 0`) & Phục hồi B3 đa bảng | **Nguyễn Mạnh Cường** | `KT-D` | 1. Thực hiện 01 giao dịch đăng ký + 01 lượt chấm điểm nhận `200`/`201`, đồng thời tạo các bản ghi đang dở dang `IN_PROGRESS` quá hạn lease trên đủ 03 bảng (`scheduled_jobs`, `outbox_events`, `faculty_sync_tasks`).<br>2. Chạy `docker kill nckh-qa-backend-1` (không graceful shutdown), sau đó `docker compose -p nckh-qa up -d backend`.<br>3. Đo thời gian đến khi `/actuator/health` trả `UP` và kiểm tra dữ liệu DB + 03 bảng hàng đợi. | `RPO = 0` (100% giao dịch đã trả thành công trước `kill` còn nguyên trong MySQL); sau khởi động, toàn bộ bản ghi `IN_PROGRESS` trên cả 03 bảng được thu hồi và chạy bù hoàn tất (`COMPLETED`/`DELIVERED`), ghi đủ `SYSTEM_JOB_FALLBACK_RECOVERY` và `SYSTEM_FACULTY_SYNC_RECOVERED`. |
| `RCV-02` | Thu hồi lease `outbox_events` quá hạn 10 phút & Hủy gửi khi thu hồi thông báo đang kẹt | **Hoàng Xuân Lực** | `KT-C`, `KT-D` | 1. **Kẹt lease:** đặt 01 bản ghi `outbox_events` sang `IN_PROGRESS` với `lease_until = NOW() - INTERVAL 11 MINUTE` → chờ `NotificationWorker` chạy `OutboxRecoveryHandler.recoverStuck()`.<br>2. **Thu hồi khi đang kẹt:** dừng `mailpit` → Admin gửi thông báo `"BOTH"` → Admin gọi `POST /api/v1/notifications/{id}/revoke` khi email chưa gửi được → bật lại `mailpit`. | Nhánh 1: bản ghi quá hạn lease tự thu hồi và gửi bù thành `DELIVERED`. Nhánh 2: khi `mailpit` bật lại, `NotificationWorker` thấy `findActiveDeliveryTarget == null`, chuyển `outbox_events.status = CANCELLED` và không gửi email cho thông báo đã thu hồi. |
| `RCV-03` | Thu hồi lease quá hạn 2 phút của `FacultySyncWorker` & Chống gửi trùng `Idempotency-Key` | **Vũ Việt Dũng** | `KT-C`, `KT-D` | 1. Đóng ca tạo 01 `faculty_sync_tasks`, chèn trạng thái `IN_PROGRESS` với `lease_until = NOW() - INTERVAL 10 SECOND` trong DB QA.<br>2. Theo dõi nhật ký request trên WireMock `:8192` (`GET /__admin/requests`) theo header `Idempotency-Key` trong quá trình worker thu hồi và gửi bù. | `FacultySyncWorker.poll()` tự thu hồi tác vụ quá lease 2 phút, ghi `SYSTEM_FACULTY_SYNC_RECOVERED`, gửi lại đúng `idempotency_key` gốc (không sinh khóa mới) và hoàn tất `COMPLETED` mà không nhân bản danh sách phía Khoa. |
| `RCV-04` | Sao lưu/khôi phục RTO, phát hiện tệp thiếu/sai `SHA-256` & dọn tệp mồ côi (`AttachmentReconciliationService`) | **Nguyễn Tuấn Lâm** | `KT-C`, `KT-D` | 1. Tải 03 tệp hợp lệ (`F1`, `F2`, `F3`), chạy `mysqldump --single-transaction`, đo thời gian khôi phục toàn bộ DB (`RTO`).<br>2. Trong `/var/nckh/files`: xóa vật lý `F1`, sửa sai 1 byte nội dung `F2`, giữ nguyên `F3`, tạo thêm 01 tệp giả `<uuid>.upload` và sửa mtime lùi 2 giờ (`touch -d "2 hours ago"`).<br>3. Gọi tải `F1`, đồng thời kiểm chứng `AttachmentReconciliationService.reconcile()` (`cleanupOrphanFiles` + `verifyChecksums`). | `RTO <= 2 giờ` (demo `< 5 phút`); `F1` trả `404`, `storage_status = UNAVAILABLE` + audit `FILE_MISSING_AFTER_RESTORE`; `F2` bị đánh dấu `UNAVAILABLE` + audit `ATTACHMENT_INTEGRITY_FAILED` (`CHECKSUM_MISMATCH`); tệp `.upload` quá hạn bị xóa sạch; `F3` vẫn tải được `200`. |
| `RCV-05` | Đối soát toàn vẹn chéo hậu khôi phục DB & Chạy bổ sung Cấp độ 5 (`k6` `300–500 VUs` + tệp `10/45 MB`) | **Tạ Duy Anh** | `KT-D`, `k6` | 1. Sau khi khôi phục bản sao lưu MySQL, chạy truy vấn kiểm tra 03 bất biến: `current_approved_students <= max_quota`, không SV nào có `> 1` `student_period_memberships` hoạt động/đợt, không lệch `final_defense_score` so với trung bình `evaluation_records`.<br>2. Thực thi bổ sung 02 kịch bản `k6` còn trống ở Mục 3 (Cấp độ 5.2 `TARGET_VUS=500` kèm `docker stats` và Cấp độ 5.3 tải PDF `10 MB` / `45 MB` qua ClamAV thật). | 0 vi phạm toàn vẹn dữ liệu hậu khôi phục; ghi nhận đầy đủ thông lượng, `p(95)`, `p(99)`, tỷ lệ lỗi, CPU/RAM `docker stats` ở `300–500 VUs` và độ trễ tải tệp `10/45 MB` (`95% < 10s`) để cập nhật Bảng 4.4 báo cáo chính thức. |

---

### 5.3. Tổng hợp phân công 05 thành viên và quy chuẩn bàn giao

Bảng phân công đầy đủ cho đủ **04 mảng công việc** (Kiểm thử UI chuyên sâu `UI-01`–`UI-18`, 15 ca NFR tiến trình nền/tiêm lỗi/phục hồi `BG`/`FI`/`RCV`, Kiểm tải Kaggle `k6` `LT-01`–`LT-05` và Rà soát câu chữ giao diện VI/EN) được quản lý tập trung tại **[`docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md`](../docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md)**. Riêng mảng NFR chuyên sâu, mỗi thành viên phụ trách đúng **03 ca** (01 ca tiến trình nền `BG`, 01 ca tiêm lỗi `FI` và 01 ca phục hồi `RCV`) gắn liền với hệ thống con đã đảm nhiệm:

| Thành viên | MSSV | Hệ thống con phụ trách chính | Danh mục 03 ca kiểm thử được giao | Thư mục nộp độc quyền (`Pha 1`) |
| :--- | :---: | :--- | :--- | :--- |
| **Nguyễn Mạnh Cường** | `24020052` | `BackgroundJobSchedulerSystem`, `UniversityDBSystem` | `BG-02`, `FI-02`, `RCV-01` (+ hợp nhất Pha 2) | `nckh-demo/evidence/member-cuong/` |
| **Hoàng Xuân Lực** | `24020214` | `NotificationSystem`, Lịch hẹn (`UC 2.16`, `2.18`) | `BG-01`, `FI-03`, `RCV-02` | `nckh-demo/evidence/member-luc/` |
| **Vũ Việt Dũng** | `24020097` | `FacultyManagementSystem`, Ca đăng ký (`UC 2.15`) | `BG-03`, `FI-01`, `RCV-03` | `nckh-demo/evidence/member-dung/` |
| **Nguyễn Tuấn Lâm** | `24020196` | `FileSecurityAndStorageSystem`, `UserDB` / Phiên | `BG-04`, `FI-04`, `RCV-04` | `nckh-demo/evidence/member-lam/` |
| **Tạ Duy Anh** | `24020025` | `AuditLogSystem`, Toàn vẹn hậu khôi phục & `k6` Cấp độ 5 | `BG-05`, `FI-05`, `RCV-05` (+ tổng hợp `k6` Cell 4) | `nckh-demo/evidence/member-duyanh/` |

**Quy chuẩn bàn giao không xung đột (ai xong gộp luôn vào `main`, tổng hợp sau):**
1. **Pha 1 (ai xong trước gộp thẳng vào `main`):** Mỗi thành viên chạy stack QA và Cloudflare Tunnel riêng theo bộ cổng phân tách (`8181`–`8185`), chỉ ghi tệp trong thư mục `nckh-demo/evidence/member-<ten>/` (`UI-RESULTS.md`, `NFR-RESULTS.md`, `COPY-REVIEW.md`, `screenshots/`, `k6/`) và script/lớp JUnit mới mang tên riêng; **không sửa chung** `messages-en.js`, `check-demo.py`, `TESTING-PLAN.md` hay `baseline-logs/25-...md` để bất kỳ ai xong trước đều merge ngay vào `main` mà không xung đột.
2. **Pha 2 (tổng hợp sau):** Sau khi các PR đã gộp vào `main`, Cường gom và áp 01 lần toàn bộ câu chữ VI/EN từ các tệp `COPY-REVIEW.md` vào `static/js/**` + `messages-en.js`, cập nhật `TESTING-PLAN.md`, `baseline-logs/25-...md` và báo cáo chính thức; Duy Anh chạy Cell 4 tổng hợp `evidence/member-*/k6/` vào `evidence/kaggle-k6-summary/`.
