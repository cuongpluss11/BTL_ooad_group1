# Baseline Log 23 — Kiểm chứng toàn diện 04 tài liệu Thiết kế chi tiết (chuẩn bị trình bày)

Ngày 17/12/2026 21:15 (UTC+7). Kiểm chứng chéo 04 tài liệu Thiết kế chi tiết (UCD RUP v2.2, SSD v2.3, Class Design v1.2, Database Design v1.1) đối chiếu với bộ slide/bài mẫu IBM Lecture 11–14, các pha trước (Report 1, Report 2, Thiết kế kiến trúc As3) và mã nguồn `nckh-demo` tại commit `b366c5b`.

## 1. Phạm vi và bản đã xác minh trên Drive

| Tài liệu | Phiên bản | Drive ID | SHA-256 | Nguồn XML đối chiếu |
| --- | --- | --- | --- | --- |
| Thiết kế ca sử dụng (UCD) | RUP v2.2 (19 UC, 188 hình) | `1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS` | `ee818a41cc005fad626929d3f094d0ebce685bd87cc15b65fec5fc87dfa7eca6` | 21 XML (`2.1`–`2.19`, `3.1`, `3.2`) |
| Thiết kế hệ thống con (SSD) | v2.3 Phương án A (38 sơ đồ) | `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z` | `b99d11a5679d9f44fea04bb0c178e65cc5279bd5c6609911391c339bd000128e` | 7 XML (`1.1`, `2.1`–`2.6`, 38 sơ đồ, `0` trùng `visibility`) |
| Thiết kế lớp (Class Design) | v1.2 (16 sơ đồ, 13 bảng) | `1nMF9c9P6HuRT_wlqMry4BsGTxAyikTak` | `2424773621742c5399cfd6cab9ecc92bd4befee2824f30244c3708940f5c8ef5` | `cd.xml` (`0b5ade19...`, 91 lớp/Enum), `sm.xml` (`87a8ba54...`, 76 chuyển tiếp) |
| Thiết kế cơ sở dữ liệu (DB) | v1.1 (5 ERD, 27 bảng V1) | `15rVMAO9H2g2QbJ5Ctu8OvgQz8-fTp0mE` | `a071d6449963b26067fff7b784e29bedb22a03749516d8e1c9198f4ca608969` | `erd.xml` (`1vDrPpgMMK9elpEWGS2mB1mzUe8VtOV-_`, 5 ERD, 27 bảng, `0` broken ref) |

## 2. Kết quả kiểm chứng chính

- **Tuân thủ mẫu IBM Lecture 11–14 và nhận xét khóa trước:** Cả 4 tài liệu đạt đầy đủ quy trình và Checkpoints tương ứng (UCD tích hợp tăng dần 5 bước + VOPC hợp nhất; SSD đủ 19 Sequence theo giao diện + 6 luồng nền + đóng gói proxy `~`; Class Design v1.2 đạt đủ 11 bước Lecture 13, 8 Statecharts, 8 quy chuẩn `NS-01`–`NS-08`, bỏ stereotype phân tích/khung công nghệ; Database Design v1.1 đủ 2 bước ánh xạ CD → 27 bảng V1 + phân bổ hành vi MySQL/Java + 7 chỉ mục SLA). Không có bình luận tồn đọng trên Drive hoặc `word/comments.xml`.
- **Truy vết các pha trước (`Report 1` → `Report 2` → `Kiến trúc As3`):** Truy vết đủ 40/40 lớp phân tích (Report 2), 19/19 UC lõi (9 UC mở rộng `R-11` đối chiếu ở CD v1.2 Mục 7.1 và mã demo), giải quyết nhất quán 13/13 xung đột gốc `R-01`–`R-13`, và đồng bộ 8 cơ chế thiết kế (gồm `2.4.8 Phân tán`), 4 tầng kiến trúc, 6 `I*System`, 6 `*DB`.
- **Đối chiếu mã nguồn `nckh-demo` tại commit `b366c5b`:** Khớp 20/20 Enum (`RoleCode` đã hợp nhất), 11/11 core Controllers & 11/11 core Managers (+ 4 cặp mở rộng cho `R-11`/Workspace), 6/6 `*DB`, 19/19 tên thao tác `I*System`, `LoginAttemptPersistenceHelper` (`REQUIRES_NEW` — khớp `NS-02`), `ScheduledJobHandler` ghi `SKIPPED` khi lệch `schedule_version`, `NS-05` trả `409 Conflict`, lược đồ `V1` khớp 27/27 bảng (`42` FK, `9` CHECK, `2` Trigger) và `V3`–`V15` (30 bảng) được công bố minh bạch. Bộ kiểm thử tự động đạt 21/21 `@Test` (10 lớp test).
- **3 điểm nhỏ cần lưu ý / hoàn thiện trước khi nộp bản cứng:**
  1. Xuất lại thủ công 16 ảnh PNG từ `cd.xml` & `sm.xml` v1.2 thay thế ảnh tạm trong `Thiết kế lớp v1.2`.
  2. Cập nhật 2 chỗ viện dẫn phiên bản cũ trong `Thiết kế cơ sở dữ liệu v1.1` (`Thiết kế lớp 1.1 → 1.2`, `Thiết kế hệ thống con 2.1 → 2.3`).
  3. Cột sinh `student_period_memberships.active_student_period` có trong `V1__init_nckh_schema.sql` và Mục 5/7.1 của `04_db.docx` nhưng chưa hiển thị trong `erd.xml` (nên bổ sung nếu xuất lại ERD).

## 3. Ảnh hưởng và xác minh

- Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.
- Toàn bộ kiểm chứng thực hiện trực tiếp bằng script đối chiếu tự động trên 4 tệp `.docx`, 9 tệp XML (`cd.xml`, `sm.xml`, `erd.xml`, 7 SSD XML), 7 PDF IBM (`slide_11`–`14`, `Eg_11`–`13`) và cây mã nguồn `nckh-demo` tại `b366c5b`.
