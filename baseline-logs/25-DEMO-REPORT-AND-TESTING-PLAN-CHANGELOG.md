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
