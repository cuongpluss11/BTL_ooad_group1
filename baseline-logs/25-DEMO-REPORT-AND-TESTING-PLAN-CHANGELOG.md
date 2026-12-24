# Baseline Log 25 — Bản chính thức Báo cáo cài đặt thử nghiệm hệ thống, README GitHub & Kế hoạch kiểm thử

Ngày 22/12/2026 19:42 (UTC+7). Phạm vi gồm khởi tạo bản chính thức Google Docs [`Báo cáo cài đặt thử nghiệm hệ thống `](https://docs.google.com/document/d/1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I/edit) trong thư mục Drive [`Demo`](https://drive.google.com/drive/folders/1uTMCvisGoAKZlEtwnhTPyiUyzJ8ydIjg), cập nhật đồng bộ tài liệu GitHub (`README.md`, `nckh-demo/README.md`) và khởi tạo tài liệu README Kế hoạch kiểm thử chi tiết (`nckh-demo/TESTING-PLAN.md`).

## 1. Tài liệu GitHub đã tạo và cập nhật

1. **[`README.md`](../README.md):** Cập nhật cấu trúc tổng quan kho `BTL_ooad_group1` kèm liên kết trực tiếp sang `nckh-demo/README.md` và `nckh-demo/TESTING-PLAN.md`.
2. **[`nckh-demo/README.md`](../nckh-demo/README.md):** Cập nhật toàn diện khớp mã nguồn hiện hành (`163` tệp Java, `39` mô-đun JS ES6, `15` migration Flyway `V1`–`V15`, `30` bảng gồm `27` bảng lõi + `03` bảng mở rộng demo, `11` lớp JUnit 5 / `32` ca `@Test`, `20` kịch bản E2E `check-demo.py`, `load-test.js`):
   - Cây thư mục cài đặt chi tiết và ngăn xếp công nghệ (`Java 21`, `Spring Boot 3.3.13`, `MySQL 8.0`, `Flyway 10`, `ClamAV`, `Mailpit`, `WireMock`, `Docker Compose v2`, `Grafana k6`).
   - Hướng dẫn triển khai Docker Compose mặc định, chế độ TLS 1.3 (`compose.tls.yml`) và chế độ Mock ClamAV (`compose.mock-clamav.yml`).
   - Ánh xạ từ Thiết kế sang Cài đặt (tầng kiến trúc, `06` Subsystem đóng gói `package-private`, `06` `*DB`, `26` thực thể, `20` Enum) và phân tách minh bạch **19 ca sử dụng cốt lõi đã thiết kế chi tiết** với **09 ca sử dụng bổ sung hoàn thiện trọn bộ 28 ca sử dụng** cùng nhóm tiện ích mở rộng demo.
3. **[`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md):** Khởi tạo **README Kế hoạch kiểm thử chi tiết** cho 05 cấp độ:
   - Cấp độ 1: Kiểm thử đơn vị & hợp đồng API (`11` lớp JUnit 5 / `32` ca `@Test`) + kiểm tra cú pháp tĩnh `39` mô-đun JS (`node --check`).
   - Cấp độ 2: Kiểm thử chức năng đầu-cuối (`20` kịch bản tự động `DS-01`–`DS-10` & mở rộng trên `scripts/check-demo.py` + kiểm thử giao diện đa vai trò Desktop/Mobile/VI-EN).
   - Cấp độ 3: Kiểm thử đồng thời, giao dịch và sao lưu/phục hồi (`CONC-01` 20 luồng duyệt song song, `CONC-02` `@Version` `409`, `CONC-03` trùng lịch hẹn, `REC-01` Startup Recovery B3, `REC-02` sao lưu & đối soát tệp thiếu `UNAVAILABLE`).
   - Cấp độ 4: Kiểm thử bảo mật, phân quyền RBAC `7×5`, ClamAV fail-closed `EICAR`, trigger `audit_logs`, thu hồi phiên/SSE và TLS 1.3 / CSRF (`SEC-01`–`SEC-05`).
   - Cấp độ 5: Kiểm thử hiệu năng và chịu tải bằng Grafana `k6` (`100–150 CCU` SLA, `300–500 CCU` stress test và tải tệp `≤ 50 MB`), kèm cấu hình môi trường QA độc lập (`nckh-qa`, cổng `8180`) và quy trình thu thập bằng chứng cho Mục 4 của báo cáo chính thức.

## 2. Bản chính thức Google Docs `Báo cáo cài đặt thử nghiệm hệ thống` (`v1.0`)

- Giữ nguyên trang bìa chuẩn Nhóm 1 (logo UET, bảng 05 thành viên, sửa lỗi dư dấu cách tiêu đề) và bổ sung đánh số trang sau trang bìa (`titlePg`), định dạng đồng bộ hoàn toàn với `Thiết kế lớp` và `Thiết kế cơ sở dữ liệu` theo `gdocs-doc-formatting.md` và `humanizer.md`.
- Cấu trúc `08` `Heading 1`, `15` `Heading 2`, `14` bảng (toàn bộ bảng dữ liệu viền đen `#000000`, hàng tiêu đề `#a4c2f4` in đậm căn giữa):
  - `Mục lục` (trường TOC tự động), `Lịch sử sửa đổi` (`Bảng 0.1`), `1. Giới thiệu` (`1.1`–`1.4`).
  - `2. Môi trường thực thi và cấu trúc cài đặt` (`Bảng 2.1`–`2.3`, `Hình 2.1` chờ ảnh chạy container).
  - `3. Ánh xạ từ thiết kế sang cài đặt` (`Bảng 3.1`–`3.3`, phân tách rõ 19 UC lõi, trọn bộ 28 UC, 27 bảng lõi `V1+V3` vs 30 bảng demo và tiện ích UX mở rộng).
  - `4. Kết quả kiểm thử hệ thống` (chỉ trình bày kết quả và khung ghi nhận kết quả thực đo cho `4.1` Đơn vị & tĩnh, `4.2` Chức năng E2E 19/28 UC, `4.3` Phi chức năng, `4.4` Chịu tải `k6`, dẫn chiếu kế hoạch chi tiết sang `nckh-demo/TESTING-PLAN.md`; đã điền sẵn kết quả kiểm tra cú pháp tĩnh `39/39` mô-đun JS đạt `0` lỗi).
  - `5. Đánh giá chung và hướng hoàn thiện` và `Phụ lục A` (`11` tài khoản mẫu), `Phụ lục B` (Thuật ngữ).

## 3. Ảnh hưởng và kiểm chứng

- Không thay đổi mã nguồn Java, cấu hình Docker hay migration SQL của `nckh-demo`.
- Kiểm tra cú pháp tĩnh toàn bộ `39/39` mô-đun JavaScript bằng `node --check` đạt `0` lỗi.
- Xuất ngược bản `.docx` từ Google Docs xác nhận giữ nguyên `2/2` ảnh trang bìa, `8` `Heading 1`, `15` `Heading 2`, `14` bảng (`#a4c2f4`), `0` lỗi `ns0:` và `0` gạch ngang dài (`—`, `–`).

### Phiên bản đã xác minh trên Drive (22/12/2026 19:42 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Báo cáo cài đặt thử nghiệm hệ thống ` (Google Docs v1.0 — `.docx` nguồn nạp lên Drive) | `1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I` | `8ed6f5c2f9d446284482907158eeccca3a9d4a68b4079edb6d2e8dc7ed98cdbc` |
| `Báo cáo cài đặt thử nghiệm hệ thống ` (`.docx` xuất ngược kiểm chứng từ Google Docs) | `1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I` | `5437256b120b5ea69ae53ce3cb0aceac0100f4708786c186359455418e7cd1e5` |

## 22/12/2026 · Kiểm chứng bản bảo vệ

Lần chạy tiếp theo trên `0325ff8` đạt 32/32 test Maven, 39/39 tệp JS và 20/20 nhóm E2E. Đã kiểm tra thêm giao diện Chrome ở hai kích thước, năm tài khoản, đổi ngôn ngữ và gửi/thu hồi thông báo giữa hai phiên. [Biên bản và ảnh](../nckh-demo/evidence/level2-0325ff8/RESULTS.md).

Bổ sung ma trận 19 UC lõi và biên bản E2E vào [kế hoạch kiểm thử](../nckh-demo/TESTING-PLAN.md). Bản 044969c đạt 20/20 nhóm trên stack QA riêng với ClamAV thật, mã thoát 0. Độ trễ SSE đo tại DS-07 là 0,306 giây.

## 22/12/2026 21:25 (UTC+7) · Khép kín khoảng trống kiểm thử Cấp độ 1–2 đối chiếu Thiết kế chi tiết

- **Cấp độ 1 (`FileValidationAndScannerTest.java`):** Bổ sung 02 ca `@Test` (`32 → 34` ca JUnit 5 trên `11` lớp test):
  1. `rejectsUploadFailClosedWith503AndDeletesTempFileWhenScannerUnavailable`: xác nhận `FileSecurityAndStorageSystem` từ chối fail-closed `HTTP 503`, gửi cảnh báo `MalwareAlert.scannerUnavailable`, không lưu metadata và dọn sạch tệp tạm khi ClamAV không phản hồi.
  2. `reconciliationMarksMissingAndCorruptedFilesUnavailableWithAudit`: xác nhận `AttachmentReconciliationService.verifyChecksums()` đánh dấu `UNAVAILABLE` và ghi `ATTACHMENT_INTEGRITY_FAILED` (`MISSING_FILE`, `CHECKSUM_MISMATCH`) trong khi giữ nguyên tệp hợp lệ.
  - Kết quả chạy thực tế `mvn -B test`: **`Tests run: 34, Failures: 0, Errors: 0, Skipped: 0`**.
- **Cấp độ 2 (`scripts/check-demo.py`):** Bổ sung kiểm chứng khép kín 19/19 UC lõi và thực thi trên stack QA sạch `nckh-qa-verify` (MySQL 8.0, ClamAV thật, Mailpit, WireMock):
  - `UC 2.13` (`current period`): xác nhận thông báo toàn khoa `"Đã công bố đợt nghiên cứu"` tới SV & GV và sinh đủ `>= 5` `scheduled_jobs` `PENDING`.
  - `UC 2.14` (`DS-06`): bổ sung phân công hội đồng nghiệm thu `DEFENSE` (chuyển đề tài sang `UNDER_EVALUATION`) và chặn GVHD (`gv01`/`gv02`) cùng tự phân công (`dean01`) với `422` trên cả `DEFENSE` và `APPEAL`.
  - `UC 2.15` (`DS-08`): bổ sung kịch bản hủy ca `DS08-cancel` (chặn lý do trống `400`, chuyển `CANCELLED`, hủy `scheduled_jobs` `PENDING`, ghi audit `SHIFT_CANCELLED`).
  - Kết quả chạy thực tế `python -X utf8 scripts/check-demo.py --project nckh-qa-verify`: **mã thoát `0`, đạt `20/20` nhóm trong `53` giây, độ trễ SSE tại `DS-07` là `0,364` giây** (`< 1,0` giây); đã dọn sạch stack bằng `docker compose -p nckh-qa-verify down -v`.
- **Đồng bộ tài liệu:** Cập nhật liên kết truy vết `UC 3.7 (2.5)` cùng các dòng `UC 3.21`, `3.22`, `3.28` và tổng `34/34` `@Test` trong [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md); đồng bộ mã trạng thái `201`/`204` và phản hồi `ProgressReportDTO`/`AppointmentDTO` trong [`docs/anh-xa-api-thiet-ke-va-demo.md`](../docs/anh-xa-api-thiet-ke-va-demo.md).

## 22/12/2026 21:38 (UTC+7) · Kiểm chứng Cấp độ 3 (Đồng thời, Giao dịch & Phục hồi/Sao lưu)

- Khởi tạo kịch bản tự động [`nckh-demo/scripts/check-level3.py`](../nckh-demo/scripts/check-level3.py) và chạy thực tế trên stack QA sạch `nckh-level3` (commit `e238158`, `MySQL 8.0`, `ClamAV` thật, `Mailpit`, `WireMock`): đạt **`5/5` PASS** (mã thoát `0`):
  - `CONC-01`: 20 luồng duyệt song song → `1×200`, `19×409`, `0×500`, `FULL_QUOTA`, `active_members = 1`.
  - `CONC-02`: 02 luồng ghi song song cùng `@Version = 0` → `1×200`, `1×409`, `version = 1`.
  - `CONC-03`: 02 luồng xác nhận song song lịch hẹn chồng lấn → `1×200`, `1×409`, `confirmed = 1`, `APPOINTMENT_REMINDER = 1`.
  - `REC-01`: restart `backend` thu hồi tác vụ treo `IN_PROGRESS` trong **`12,25` giây** trên đủ 03 bảng (`scheduled_jobs = COMPLETED`, `outbox_events = DELIVERED`, `faculty_sync_tasks = COMPLETED`).
  - `REC-02`: `mysqldump --single-transaction` (`92,1 KB` trong `0,59s`), khôi phục toàn bộ CSDL **RTO = `7,33` giây** (`<= 7.200s`), xóa tệp vật lý trong `/var/nckh/files` → API trả `404`, `storage_status = UNAVAILABLE` và ghi audit `FILE_MISSING_AFTER_RESTORE`.
- Lưu biên bản bằng chứng tại [`nckh-demo/evidence/level3-e238158/RESULTS.md`](../nckh-demo/evidence/level3-e238158/RESULTS.md), cập nhật dẫn chiếu vào [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md) và dọn sạch stack (`docker compose -p nckh-level3 down -v`).

## 22/12/2026 21:45 (UTC+7) · Kiểm chứng Cấp độ 4 (Bảo mật, Phân quyền RBAC, ClamAV fail-closed & TLS 1.3)

- Khởi tạo kịch bản tự động [`nckh-demo/scripts/check-level4.py`](../nckh-demo/scripts/check-level4.py) và chạy thực tế trên stack QA sạch `nckh-level4` bật `compose.tls.yml` (commit `e238158`, `MySQL 8.0`, `ClamAV` thật, `Mailpit`, `WireMock`): đạt **`5/5` PASS** (mã thoát `0`):
  - `SEC-01`: `401` đồng nhất, 5 lần sai khóa `29–30` phút, cảnh báo Admin trong **`2,59` giây** (`<= 60s`).
  - `SEC-02`: 13 phép thử vượt quyền trên 6 nhóm vai trò đều trả `401`/`403`/`404`, `0` rò rỉ điểm chưa công bố hay `password_hash`, ghi `9` dòng `ACCESS_DENIED` và `2` dòng `UNAUTHENTICATED_ACCESS`.
  - `SEC-03`: chặn `.exe`, `.pdf` giả mạo magic bytes và `EICAR` (`422` + `FILE_MALWARE_BLOCKED`); dừng `clamav` → từ chối **fail-closed `503`**, `0` tệp `.upload` rác.
  - `SEC-04`: khóa `sv02` ngắt ngay SSE (`session-ended`) & thu hồi HTTP (`401`); trigger MySQL chặn `UPDATE`/`DELETE` trên `audit_logs` (`SQLSTATE 45000`).
  - `SEC-05`: đàm phán **`TLSv1.3`** (`TLS_AES_256_GCM_SHA384`), từ chối `TLSv1.2`, cookie gắn đủ `HttpOnly` + `Secure`, thiếu `X-CSRF-TOKEN` trả `403`.
- Lưu biên bản bằng chứng tại [`nckh-demo/evidence/level4-e238158/RESULTS.md`](../nckh-demo/evidence/level4-e238158/RESULTS.md), cập nhật dẫn chiếu vào [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md), dọn sạch stack (`docker compose -p nckh-level4 down -v`) và xóa chứng chỉ tạm `tls/server.p12`.

## 22/12/2026 22:08 (UTC+7) · Bổ sung kết quả kiểm thử thực đo và bằng chứng vào Báo cáo chính thức (`v1.1`) & README kiểm thử

- **Bản chính thức Google Docs [`Báo cáo cài đặt thử nghiệm hệ thống `](https://docs.google.com/document/d/1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I/edit) (`v1.0` → `v1.1`):**
  - Cập nhật `Bảng 0.1` (bổ sung dòng `v1.1`), `Bảng 2.1` và `Bảng 2.3` đồng bộ kiểm kê thực tế (`34` ca `@Test` JUnit 5, `04` kịch bản tự động `check-demo.py`, `check-level3.py`, `check-level4.py`, `load-test.js`, Playwright Chrome và `03` bộ bằng chứng trong `nckh-demo/evidence/`).
  - Cập nhật `Mục 4.1` và `Bảng 4.1`: điền đầy đủ kết quả `34/34` ca JUnit 5 trên `11` lớp (gồm `05` ca trên *FileValidationAndScannerTest*) và `39/39` tệp JS (`0` lỗi) tại commit `e238158`.
  - Cập nhật `Mục 4.2` và `Bảng 4.2`: điền kết quả `20/20` nhóm E2E trên `e238158` (`53` giây, SSE `0,364` giây; đối chứng `0,306s` trên `044969c` và `0,331s` trên `0325ff8`), kết quả kiểm thử trình duyệt Chrome/Playwright trên `0325ff8` (`1440×900`, `390×844`, VI/EN, 05 tài khoản vai trò, SSE gửi/thu hồi `927 ms`), đồng thời **chèn trực tiếp 02 ảnh bằng chứng thật** (`desktop-admin.png` thành **Hình 4.1** và `mobile-student.png` thành **Hình 4.2**, căn giữa cùng chú thích in nghiêng trên cùng trang).
  - Cập nhật `Mục 4.3` và `Bảng 4.3`: điền đầy đủ kết quả thực đo của `11` hạng mục phi chức năng trên `e238158` (`SEC-01`–`SEC-05`, `CONC-01`–`CONC-03`, `SSE & Outbox`, `REC-01` `12,25s`, `REC-02` RTO `7,33s`), bổ sung dòng `CONC-03` (trùng lịch hẹn).
  - Cập nhật `Mục 4.4`, `Bảng 4.4` và `Mục 5`: điền kết quả đo tải chuẩn `k6` `100–150 CCU` mốc `06/12/2026` (`395,3 req/s`, `31.857` request, `p95 = 290,69 ms`, `p99 = 383,86 ms`, `0,00%` lỗi, `38.227/38.227` checks PASS), ghi trung thực trạng thái `Chưa thực thi` cho stress test `300–500 VUs` và tải tệp `10/45 MB`, đánh lại số `Hình 4.3` và bổ sung tổng kết kiểm thử vào Mục 5.
- **README kiểm thử & README GitHub:**
  - [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md): bổ sung cột kết quả thực đo Cấp độ 1, lệnh thực thi Cấp độ 3–4, bảng tổng hợp 05 cấp độ và các tiểu mục biên bản `4.1`–`4.5` kèm dẫn chiếu trực tiếp sang `evidence/level2-0325ff8/`, `evidence/level3-e238158/`, `evidence/level4-e238158/` và Log 17 Mục 4.6.
  - [`nckh-demo/README.md`](../nckh-demo/README.md) & [`README.md`](../README.md): đồng bộ số lượng `34` ca `@Test`, `04` kịch bản tự động, cây thư mục `evidence/` và tóm tắt kết quả kiểm thử đã thực thi.
- **Kiểm chứng:**
  - Xuất kiểm chứng bản `.docx` và `.pdf` từ Google Docs xác nhận giữ nguyên `8` `Heading 1`, `15` `Heading 2`, `14` bảng (`#a4c2f4`, viền đen `#000000`), `4` hình ảnh (`i.0`, `d.0`, `Hình 4.1`, `Hình 4.2`), `0` dấu gạch ngang dài (`—`, `–`), `0` chuỗi chờ `[Chờ...]`, và hình `Hình 4.1`–`Hình 4.2` hiển thị gọn cùng chú thích trên từng trang.
  - Không thay đổi mã nguồn Java, cấu hình Docker hay migration SQL của `nckh-demo`.

### Phiên bản đã xác minh trên Drive (22/12/2026 22:08 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Báo cáo cài đặt thử nghiệm hệ thống ` (`.docx` xuất ngược kiểm chứng bản `v1.1`) | `1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I` | `8aff7d77c8cbc02102e05a95cdaa1efae15fa27647a3d514d26785c55742837a` |
| `Báo cáo cài đặt thử nghiệm hệ thống ` (`.pdf` xuất kiểm chứng trực quan bản `v1.1`) | `1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I` | `d2c1901429cd21a1c7c2aef5a050bc90cf8069a37284fef9dabb97ed214172a1` |

## 22/12/2026 22:41 (UTC+7) · Bổ sung Mục 5 kế hoạch kiểm thử phi chức năng chuyên sâu (Tiến trình nền, Tiêm lỗi & Phục hồi) và phân công 05 thành viên

- Cập nhật [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md) (bổ sung **Mục 5**):
  - **5.1. Chuẩn hóa 04 kỹ thuật kiểm thử thời gian và tiến trình nền:** `KT-A` (`Clock.fixed`), `KT-B` (mốc nghiệp vụ sát ngưỡng E2E như `startTime = now + 30p 5s`), `KT-C` (dịch mốc dữ liệu trên DB QA), `KT-D` (tiêm lỗi Docker/WireMock/tệp vật lý).
  - **5.2. Danh mục 15 ca kiểm thử phi chức năng chuyên sâu** chia thành 03 nhóm:
    - Tiến trình nền theo thời gian (`BG-01`–`BG-05`): nhắc lịch hẹn trước 30 phút & hủy trước giờ nhắc, chuyển giai đoạn đợt & gắn nhãn báo cáo quá hạn, tự động mở/đóng ca & đồng bộ Khoa `<= 5p`, hết hạn phiên 30 phút & heartbeat SSE không tự gia hạn, hết hạn khóa đăng nhập 30 phút & độ phủ `audit_logs` tiến trình nền.
    - Tiêm lỗi dịch vụ ngoài & ranh giới an toàn (`FI-01`–`FI-05`): `FacultyAPI` (`503`+`Retry-After`, timeout `> 3,5s`, `422`), `UniversityAPI` (`503`/`404`/timeout/JSON lỗi), dừng `mailpit` kiểm tra độc lập kênh `WEB`/`EMAIL`, dừng `clamav` kiểm tra fail-closed `503` đủ 04 luồng tải tệp & dọn tệp rollback, tiêm lỗi `UPDATE`/`DELETE` trên `audit_logs` & giao dịch `REQUIRES_NEW` khi vượt quyền.
    - Phục hồi sự cố tiến trình nền & toàn vẹn (`RCV-01`–`RCV-05`): `docker kill` `backend` (`RPO = 0`) & phục hồi B3 đa bảng, thu hồi lease `outbox_events` 10 phút & hủy gửi khi thu hồi thông báo đang kẹt, thu hồi lease `FacultySyncWorker` 2 phút & giữ nguyên `Idempotency-Key`, sao lưu/RTO + kiểm tra mất tệp/sai `SHA-256` (`AttachmentReconciliationService`) + dọn `.upload` quá hạn, đối soát toàn vẹn chéo hậu khôi phục & chạy bổ sung Cấp độ 5 `k6` (`300–500 VUs` + tệp `10/45 MB`).
  - **5.3. Bảng phân công 05 thành viên Nhóm 1** (đúng `03` ca/người khớp mảng Hệ thống con từng thành viên: Cường `BG-02/FI-02/RCV-01`, Lực `BG-01/FI-03/RCV-02`, Dũng `BG-03/FI-01/RCV-03`, Lâm `BG-04/FI-04/RCV-04`, Duy Anh `BG-05/FI-05/RCV-05`) kèm quy chuẩn cô lập stack QA và thư mục bàn giao bằng chứng `nckh-demo/evidence/nfr-<ten>/`.
- Không thay đổi mã nguồn Java, cấu hình Docker hay migration SQL của `nckh-demo`; kiểm tra định dạng sạch bằng `git diff --check`.

## 22/12/2026 22:58 (UTC+7) · Cập nhật kết quả trực tiếp vào `TESTING-PLAN.md` & tạo tệp phân công kiểm thử 05 thành viên (`docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md`)

- Cập nhật [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md):
  - Bổ sung cột **`Kết quả thực đo (e238158)`** trực tiếp vào bảng Cấp độ 3 (`CONC-01`–`CONC-03`, `REC-01`–`REC-02`) và Cấp độ 4 (`SEC-01`–`SEC-05`).
  - Bổ sung mục dẫn chiếu kiểm thử UI chuyên sâu (`UI-01`–`UI-18`) ở Cấp độ 2, bổ sung Mục `5.4` về kiểm tải từ xa trên Kaggle Notebook (`LT-01`–`LT-05`) ở Cấp độ 5, và gắn liên kết sang tệp phân công chung ở Mục `4` và Mục `5.3`.
- Khởi tạo [`docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md`](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md) (và thêm liên kết tại [`README.md`](../README.md)):
  - Tóm tắt baseline các đợt kiểm thử đã PASS (Cấp độ 1–4 trên `e238158`/`0325ff8` và `k6` nội mạng `150 VUs` mốc `06/12/2026`) để tránh làm trùng.
  - Phân công đồng đều cho đủ **05 thành viên Nhóm 1** trên cả **04 mảng**: kiểm thử UI chuyên sâu (`UI-01`–`UI-18` từ `KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`), 15 ca NFR nền/tiêm lỗi/phục hồi (`BG`/`FI`/`RCV`), kiểm tải Kaggle Notebook (`LT-01`–`LT-05` + Cell 4/5), và rà soát/sửa câu chữ "quá AI" trên giao diện (kèm 06 tiêu chí theo `.agents/rules/humanizer.md`, 07 mẫu câu thực tế đã quét thấy trên `static/js/**` và quy tắc đồng bộ `messages-en.js` + `node --check` + `mvn -B test`).
- Không thay đổi mã nguồn Java/JS, cấu hình Docker hay migration SQL; kiểm tra `git diff --check` đạt sạch.

## 22/12/2026 23:06–23:10 (UTC+7) · Chuẩn hóa quy trình phân công song song không xung đột (ai xong gộp thẳng vào `main`, tổng hợp sau)

- Nâng cấp [`docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md`](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md) và đồng bộ [`nckh-demo/TESTING-PLAN.md`](../nckh-demo/TESTING-PLAN.md) sang mô hình **02 pha hoàn toàn không xung đột**:
  - **Pha 1 (ai xong trước gộp thẳng vào `main`, 0 tệp dùng chung):** cấp riêng nhánh `test/<ten>`, bộ cổng Docker (`8181`–`8185`), Cloudflare Quick Tunnel độc lập trên từng máy, thư mục bằng chứng độc quyền `nckh-demo/evidence/member-<ten>/` (`UI-RESULTS.md`, `NFR-RESULTS.md`, `COPY-REVIEW.md`, `screenshots/`, `k6/`), và tên script/lớp JUnit mới tách biệt (`check-nfr-<ten>.py`); không sửa chung `messages-en.js`, `static/js/**`, `check-demo.py`, `TESTING-PLAN.md`, `baseline-logs/25-...md` để bất kỳ ai xong trước đều merge ngay vào `main` mà đạt 0% merge conflict.
  - **Pha 2 (tổng hợp sau khi các PR đã vào `main`):** Cường áp trọn bộ `COPY-REVIEW.md` vào `static/js/**` + `messages-en.js`, chạy `node --check` + `mvn -B test`, cập nhật 01 lần vào `TESTING-PLAN.md`, `baseline-logs/25-...md` và báo cáo chính thức; Duy Anh chạy Cell 4 tổng hợp `evidence/member-*/k6/` vào `evidence/kaggle-k6-summary/`.
- Không thay đổi mã nguồn Java/JS, cấu hình Docker hay migration SQL; kiểm tra `git diff --check` đạt sạch.

## 24/12/2026 02:24 (UTC+7) · Báo cáo tổng hợp kết quả kiểm thử

- Thêm [`docs/BAO-CAO-TONG-HOP-KET-QUA-KIEM-THU.md`](../docs/BAO-CAO-KIEM-THU.md): gom kết quả Cấp độ 1 đến 5, `UI-01` đến `UI-18`, 15 ca `BG`/`FI`/`RCV`, `LT-01` đến `LT-05` và lượt đo trên nhánh `test/nfr-luc`, để viết Mục 4 của báo cáo chính thức.
- Kiểm chứng: đối chiếu số k6 với các tệp `*_summary.json`, chạy `node --check` đạt 40/40 tệp. Không chạy lại các bài kiểm thử khác.
- Không đổi mã nguồn, cấu hình hay `TESTING-PLAN.md`. Chưa cập nhật Google Docs.

## 24/12/2026 02:59 (UTC+7) · Báo cáo 28 ca sử dụng, phi chức năng, kiểm thử và dọn tài liệu phân công

- Thêm [`docs/bao-cao-ca-su-dung/`](../docs/bao-cao-ca-su-dung/README.md): 28 tệp, mỗi ca sử dụng một tệp, kèm 55 ảnh chụp trên bản `4945246`. Các chỗ khác đặc tả ghi ở mục Hạn chế.
- Thêm [`docs/BAO-CAO-PHI-CHUC-NANG.md`](../docs/BAO-CAO-PHI-CHUC-NANG.md). Báo cáo tổng hợp kiểm thử đổi tên thành [`docs/BAO-CAO-KIEM-THU.md`](../docs/BAO-CAO-KIEM-THU.md); bảng NFR chuyển sang báo cáo phi chức năng.
- Xóa ba tệp `PHAN-CHIA-CONG-VIEC-*` và `KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md`. Liên kết trong nhật ký và biên bản cũ trỏ về bản lưu trên GitHub tại commit `1bb987f`.
- Phần còn dùng được giữ lại: [`docs/HUONG-DAN-VE-UML.md`](../docs/HUONG-DAN-VE-UML.md), [`docs/HUONG-DAN-KIEM-TAI-K6.md`](../docs/HUONG-DAN-KIEM-TAI-K6.md) và script [`nckh-sla-k6.js`](../nckh-demo/scripts/nckh-sla-k6.js). `check-load-lam.py`, `check-load-luc.py` đọc script này thay cho tệp kịch bản đã xóa.
- Cập nhật `README.md`, `nckh-demo/README.md`, `nckh-demo/TESTING-PLAN.md` theo số liệu mới.
- Kiểm chứng: JUnit 56/56, `check-demo.py` 20/20 (ClamAV giả lập), `node --check` 40/40. Không đổi mã ứng dụng. Hai script k6 mới kiểm cú pháp, chưa chạy lại bài tải.

## 24/12/2026 (UTC+7) · Hoàn thiện báo cáo demo `v1.2`: nguồn GitHub, kết quả 28 ca sử dụng, kết quả kiểm thử và ánh xạ thiết kế

- **Yêu cầu của người dùng:** báo cáo dẫn nguồn GitHub, trình bày kết quả cài đặt từng ca sử dụng, báo cáo kiểm thử và ánh xạ tài liệu thiết kế. Không đưa ảnh giao diện vào báo cáo, mỗi ca chỉ dẫn liên kết tới tệp mô tả trên GitHub.
- **Sửa trực tiếp trên Google Doc** `Báo cáo cài đặt thử nghiệm hệ thống` (giữ nguyên liên kết):
  - Mục 2: thêm Bảng 2.1 các nguồn trên GitHub, Hình 2.1 sơ đồ triển khai; cập nhật kiểm kê theo `main` tại `46f9182`.
  - Mục 3: Bảng 3.1 đến 3.6 ghi kết quả của 28 ca theo vai trò, tên ca dẫn tới `docs/bao-cao-ca-su-dung/UC-3.XX-*.md`; Bảng 3.7 ghi hạn chế đã biết.
  - Mục 4: Bảng 4.1 đến 4.9 theo `docs/BAO-CAO-KIEM-THU.md` và `docs/BAO-CAO-PHI-CHUC-NANG.md`; Hình 4.1 vẽ từ `nckh-demo/evidence/member-luc/k6/spike_500_raw.csv.gz`.
  - Mục 5: ánh xạ tầng kiến trúc, 28 ca sử dụng, 06 hệ thống con, lược đồ dữ liệu và API.
  - Gỡ hai ảnh giao diện của bản `v1.1`; bỏ trang trắng sau bìa; đưa chữ trong bảng về cỡ 13.
- **Kiểm chứng:** 76 vị trí liên kết tới 54 địa chỉ trong kho, mọi tệp đích có trên `main`, đủ 28 tệp mô tả và đúng số hiệu ca. Bản PDF 39 trang đã xem lại toàn bộ. Mục lục cần bấm làm mới trong Google Docs vì API không cập nhật được.
- Không thay đổi mã nguồn của `nckh-demo`.

| Tệp | Drive ID hoặc đường dẫn | SHA-256 |
| --- | --- | --- |
| `Báo cáo cài đặt thử nghiệm hệ thống ` (`.pdf` xuất kiểm chứng bản `v1.2`) | `1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I` | `796333ba6b021a8adb0dd78fac42836433484658bcd91530bc80302b0e0e9125` |
| Hình 2.1 | `docs/bao-cao-demo/hinh/hinh-2-1-trien-khai-docker.png` | `4bca1954b3eee166b7734fef8e729c4f3cf6c6be2312a92e1d0836892e041780` |
| Hình 4.1 | `docs/bao-cao-demo/hinh/hinh-4-1-kiem-tai-500.png` | `0d4a202e68a239362dd953169ea13eeb082b17fbe6e39da0a2f58eefe108c108` |

## 24/12/2026 09:05 (UTC+7) · Đồng bộ `nckh-demo/README.md` với báo cáo demo `v1.2`

- Mục 1: sửa kiểm kê thành 18 kịch bản và 08 bộ bằng chứng (trước ghi 03 bộ), bổ sung các nhóm kịch bản còn thiếu trong cây thư mục, ghi mốc `46f9182`.
- Mục 2.2: thêm sơ đồ triển khai (Hình 2.1 của báo cáo).
- Mục 3: sửa số tệp `components/` từ 04 thành 05. Mục 3.2 thay bảng gộp theo vai trò bằng bảng 28 ca, mỗi ca dẫn tới tệp mô tả kèm màn hình, controller, lớp điều phối (khớp Bảng 5.2 của báo cáo). Thêm Mục 3.3 ánh xạ 06 hệ thống con (khớp Bảng 5.3).
- Mục 4: thay phần tóm tắt theo cấp độ bằng bảng tổng hợp khớp Bảng 4.1; nêu chỉ tiêu thông báo toàn trường không đạt.
- Mục 5 mới: hạn chế của 08 ca sử dụng (khớp Bảng 3.7).
- `README.md` gốc: thêm liên kết tới báo cáo demo trên Google Docs.
- Kiểm chứng: mọi liên kết nội bộ và mã neo trong hai tệp README đều tồn tại; tên controller, lớp điều phối và màn hình trong bảng 28 ca đều có trong mã nguồn. Không đổi mã nguồn hay cấu hình.

## 24/12/2026 (UTC+7) · Báo cáo demo: thêm Mục 5.5 về thao tác khác tên, sửa nhận định "33/33"

- **Yêu cầu của người dùng:** bổ sung vào báo cáo demo các bảng nêu chỗ cài đặt khác thiết kế mà vẫn cùng chức năng.
- **Đối chiếu:** 11 lớp điều phối trong `docs/class-design/xml/cd.xml` có 53 thao tác, 07 thao tác trùng tên với mã nguồn. Hai nhận định trước đây "33/33 tên phương thức" và "4/4 hàm" của `SessionTokenStore` không đúng nên đã bỏ.
- **Google Doc** (giữ nguyên liên kết): thêm Mục 5.5 với Bảng 5.5 (thao tác chỉ khác tên) và Bảng 5.6 (thao tác được tổ chức lại, kèm lý do); sửa ba dòng của Bảng 5.1 về Controller, lớp điều phối và Security Framework (05 lớp, có `SecurityIntrusionRecorder`).
- `docs/anh-xa-ten-thao-tac-thiet-ke-ma-nguon.md`: bổ sung đủ 53 thao tác của lớp điều phối, thêm phần phiên đăng nhập và thao tác nội bộ hệ thống con.
- `nckh-demo/README.md`: sửa Mục 3.1 theo Bảng 5.1 của báo cáo, dẫn tới bảng ánh xạ tên thao tác.
- **Kiểm chứng:** tên phương thức trong bảng ánh xạ đều có trong mã nguồn. Bản PDF 42 trang, đã xem lại Bảng 5.1 và Mục 5.5. Mục lục cần bấm làm mới trong Google Docs. Không đổi mã nguồn.

| Tệp | Drive ID hoặc đường dẫn | SHA-256 |
| --- | --- | --- |
| `Báo cáo cài đặt thử nghiệm hệ thống ` (`.pdf` xuất kiểm chứng) | `1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I` | `a644daaecea88b9ef7e9942e8bc18fa20bbc23d6c27e15501049144a97127d94` |

## 24/12/2026 (UTC+7) · Sửa cách trình bày bảng trong báo cáo demo

- Bỏ thụt đầu dòng và khoảng cách thừa trong ô của 29 bảng vì bản PDF bị vỡ chữ ở cột hẹp. Bản PDF còn 43 trang (trước là 47). Không đổi nội dung.
- Mục lục cần bấm làm mới trong Google Docs.

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `Báo cáo cài đặt thử nghiệm hệ thống ` (`.pdf` xuất kiểm chứng) | `1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I` | `88ac66a94673bf7cde4cf36d787eb3c213ce9d9fb7c615d2eb4e041bb4a0fc61` |
