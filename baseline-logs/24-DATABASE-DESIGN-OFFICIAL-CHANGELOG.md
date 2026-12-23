# Baseline Log 24 — Khởi tạo Bản chính thức Thiết kế cơ sở dữ liệu (RUP) & Đồng bộ `erd.xml`

Ngày 22/12/2026 18:52 (UTC+7). Phạm vi gồm kiểm chứng và đồng bộ toàn diện [`erd.xml`](https://drive.google.com/file/d/1vDrPpgMMK9elpEWGS2mB1mzUe8VtOV-_/view) (05 sơ đồ ERD, 27 bảng) với `Thiết kế lớp` (`cd.xml`), `Thiết kế hệ thống con` (SSD v2.5), `Thiết kế ca sử dụng` (UCD RUP v2.2) và lược đồ `V1 + V3` (19 ca sử dụng lõi) trong mã nguồn `nckh-demo`; đồng thời khởi tạo bản chính thức Google Docs [`Thiết kế cơ sở dữ liệu `](https://docs.google.com/document/d/1TqlqReOlkPr-VcedfO4sBkV308Q-rm_H6sOfuNinxLs/edit) trong thư mục [`Thiết kế cơ sở dữ liệu `](https://drive.google.com/drive/folders/14waN1SUj6rHbJuhPusNTIdwaRUJt9Xro) theo chuẩn quy trình Thiết kế cơ sở dữ liệu RUP và quy cách trình bày `gdocs-doc-formatting.md` + `humanizer.md`.

## 1. Kiểm chứng và đồng bộ `erd.xml` (`05` sơ đồ ERD, `27` bảng lõi)

Đối chiếu trực tiếp tệp XML nguồn `erd.xml` với `cd.xml` (đã cập nhật 22/12/2026), SSD v2.5 và các migration `V1`–`V15` của `nckh-demo` trong phạm vi 19 ca sử dụng lõi phát hiện `04` điểm cần đồng bộ và đã cập nhật triệt để trên `erd.xml` (`593` ID duy nhất, `0` ID trùng, `0` lỗi `metaModelElement`, `0` lỗi `DiagramElementRef`, `0` broken ref, `0` chồng hộp):

1. **`progress_reports` (`erd_03_research_reg` — `Hình 3.3`):** Bổ sung cột `version_no` (`INT NOT NULL`, `DCOLV13000000001`, tăng chiều cao hộp lên `248 px`) khớp thuộc tính `ProgressReport.versionNo` trên `cd.xml` và ràng buộc `uq_report_version` trong `V3__scope_appeal_rounds_and_report_versions.sql`.
2. **`council_assignments` & `grade_appeals` (`erd_04_eval_appeal` — `Hình 3.4`):** Bổ sung `appeal_id` (`CHAR(36) NULL`, `DCOLV13000000002`) và cột sinh `round_scope` (`CHAR(36) NOT NULL`, `DCOLV13000000003`, tăng chiều cao hộp lên `229 px`) lên `council_assignments`; đảo chiều khóa ngoại `DFKY000000000026` (`appeal review`) thành **`grade_appeals (1) --< (0..*) council_assignments`** để khớp `GradeAppeal (1) --> (0..*) CouncilAssignment` trên `cd_03_domain_evaluation` và `fk_ca_appeal` của `V3` (hỗ trợ hội đồng phúc khảo đa thành viên).
3. **`research_periods -> registration_shifts` (`erd_03_research_reg` — `Hình 3.3`):** Chuẩn hóa nhãn `DFKY00000000001A` từ `'1..*'` sang `'shifts'` cho khớp bội số `1 *-- 0..*` của `cd_02_domain_research`.
4. **`attachment_metadata -> system_error_reports` (`erd_05_interaction_infra` — `Hình 3.5`):** Bổ sung khóa ngoại `DFKYV13000000001` / `CONNV13000000001` (`error attachment`, `0..1` → `0..*`, `ON DELETE SET NULL`) đi qua hành lang ngang trống `y=528` (không cắt hộp nào) để khớp `fk_err_att` trong `V1` và `SystemErrorReport (0..*) --> (0..1) AttachmentMetadata` trên `cd_05_domain_admin_infra`.

*(Ghi chú phạm vi mã nguồn `nckh-demo`: lược đồ chính thức giữ đúng 27 bảng cốt lõi đồng bộ 100% với `V1 + V3` phục vụ 19 ca sử dụng lõi của bộ tài liệu Thiết kế chi tiết; 03 bảng mở rộng chat/bài tập báo cáo ở `V8`/`V15` và các cột mở rộng riêng của demo ở `V4`/`V9`/`V12`/`V13` thuộc phạm vi bản demo mở rộng ngoài 19 UC lõi).*

## 2. Khởi tạo Bản chính thức Google Docs `Thiết kế cơ sở dữ liệu ` (`v1.1`)

- **Cấu trúc thuần RUP (theo IBM Lecture 14 & rút kinh nghiệm khóa trước):**
  - Bảo toàn nguyên vẹn trang bìa chuẩn Nhóm 1 (logo UET, bảng 05 thành viên, sửa lỗi thừa dấu cách ở tiêu đề bìa) và bổ sung đánh số trang ở chân trang bắt đầu sau trang bìa (`titlePg`).
  - Hệ thống mục chuẩn: `Mục lục` (trường TOC tự động), `Lịch sử sửa đổi` (`Bảng 0.1`), `1. Giới thiệu` (`1.1`–`1.4`), `2. Ánh xạ mô hình lớp thiết kế sang mô hình dữ liệu quan hệ` (`2.1` Quy tắc chuyển đổi lớp/thuộc tính/quan hệ/kế thừa + `Bảng 2.1`, `2.2` Phân bổ 27 bảng cho 06 `*DB` + `Bảng 2.2`), `3. Lược đồ cơ sở dữ liệu quan hệ` (`3.1`–`3.5` kèm 05 khung chờ xuất ảnh từ `erd.xml :: erd_01_overview` .. `erd_05_interaction_infra` đồng bộ 1-1 với văn bản phía trên), `4. Đặc tả chi tiết 27 bảng dữ liệu` (`Bảng 4.1`), `5. Phân bổ hành vi lớp vào cơ sở dữ liệu` (`5.1`–`5.2`, `Bảng 5.1`, `Đoạn mã 5.1` SQL `student_period_memberships` và 02 trigger `audit_logs`), `6. Thiết kế chỉ mục, hiệu năng và phục hồi dữ liệu` (`6.1` `Bảng 6.1`, `6.2`), `Phụ lục` (`Phụ lục A. Danh mục hình ảnh` `Bảng A.1`, `Phụ lục B. Bảng thuật ngữ và từ viết tắt` `Bảng B.1`).
- **Quy chuẩn trình bày & biên tập (`gdocs-doc-formatting.md` + `humanizer.md`):**
  - Khổ Letter, lề 1 inch, `NORMAL_TEXT` Arial 13 pt căn đều thụt đầu dòng `27 pt`, in nghiêng tự động tên lớp/giao diện/phương thức trong văn xuôi, Heading 1 xanh dương đậm `20 pt`, Heading 2 `16 pt`, toàn bộ bảng viền đen `#000000` với hàng tiêu đề nền `#a4c2f4` in đậm căn giữa.
  - Không để lọt viện dẫn bài giảng (`IBM`, `Lecture 14`, `Slide`), mã nội bộ (`R-01`–`R-13`, `NS-01`), thuật ngữ demo (`Flyway`, `V1`–`V15`, `nckh-demo`) hay dấu gạch ngang dài (`—`, `–`).

## 3. Ảnh hưởng và kiểm chứng

- Không sửa đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`.
- Kiểm chứng `erd.xml` tải ngược từ Drive đạt `0` lỗi và khớp `100%` `SHA-256`.
- Kiểm chứng bản `.docx` xuất ngược từ Google Docs xác nhận giữ nguyên `9` `Heading 1`, `17` `Heading 2`, `10` bảng (`#a4c2f4`), `2/2` ảnh bìa, `5/5` khung chờ sơ đồ ERD, `0` lỗi namespace `ns0:`. Nhóm chỉ cần nhập `erd.xml` mới vào Visual Paradigm để xuất 05 ảnh ERD chèn vào các vị trí chờ rồi cập nhật mục lục.

### Phiên bản đã xác minh trên Drive (22/12/2026 18:52 UTC+7)

| Tệp | Drive ID | SHA-256 |
| --- | --- | --- |
| `erd.xml` (đồng bộ `cd.xml` & `V1+V3`: `version_no`, `appeal_id`, `round_scope`, đảo chiều `appeal review`, thêm `error attachment`) | `1vDrPpgMMK9elpEWGS2mB1mzUe8VtOV-_` | `6fcf3c4c19d747237c7e80df2eed7247b261728dd90bc0530bf456fd09b04fa6` |
| `Thiết kế cơ sở dữ liệu ` (Google Docs bản chính thức v1.1 — `.docx` nguồn nạp lên Drive) | `1TqlqReOlkPr-VcedfO4sBkV308Q-rm_H6sOfuNinxLs` | `667955200ff81764e75db0dff777e313d927de0b6dac9e1dc4f2f54ee63457bb` |
| `Thiết kế cơ sở dữ liệu ` (`.docx` xuất ngược kiểm chứng từ Google Docs) | `1TqlqReOlkPr-VcedfO4sBkV308Q-rm_H6sOfuNinxLs` | `7f15566430487c32c8c6a40a6842abf39cbd6f86a6a21f04144ff7f5dc16d276` |

## Sửa nội dung bản chính thức và gom hình cần xuất lại (24/12/2026 UTC+7)

- **Chữ trên Google Docs `Thiết kế cơ sở dữ liệu`:** Bảng 2.1, 4.1, 5.1, 6.1 và Mục 3.3 sửa theo Flyway V1 và V3 (khóa ngoại thực có, quy tắc xóa, tên chỉ mục, UPDATE có điều kiện thay SKIP LOCKED, 09 liên kết ở Hình 3.3); bổ sung ghi chú kiểu dữ liệu hiển thị và hai dòng lịch sử sửa đổi.
- **Hình cần thay trong bản chính thức:** nằm trong thư mục `docs/detail-design-fixes/`, gồm `fix_hinh_ssd.xml` (26 biểu đồ hệ thống con, 2.343 định danh) và `fix_hinh_cd_db.xml` (Hình 3.7 Thiết kế lớp, Hình 3.3 và 3.4 Thiết kế cơ sở dữ liệu, 375 định danh); hai tệp cũng đặt ở thư mục tổng trên Drive, không trùng định danh, không tham chiếu hỏng. Cả hai tệp **đã nhập và xuất đủ 29 ảnh PNG bằng Visual Paradigm Community Edition**, đã soát từng ảnh. Ngày 24/12/2026 đã chèn đủ 29 ảnh (bản PNG ở `docs/detail-design-fixes/images/`) vào ba Google Docs, thay đúng ảnh cũ theo số hình, rộng 468 pt; chữ giữ nguyên, đã xuất PDF soát từng trang có hình thay.
- **Hình trong tệp thuộc tài liệu này:** `erd_03_research_reg` (Hình 3.3: kiểu `version_no`, thêm liên kết research_periods tới topic_registrations) và `erd_04_eval_appeal` (Hình 3.4: khóa ngoại đặt ở `council_assignments.appeal_id`, bội số 0..1 phía grade_appeals).

## Bỏ thụt đầu dòng 5 hình và chú thích (24/12/2026 UTC+7)

- **Thay đổi trên Google Docs:** hình và chú thích căn giữa, bỏ thụt đầu dòng; cỡ chữ 13 giữ nguyên. Không sửa chữ, không sửa hình.
- **Kiểm chứng:** đọc lại Google Docs, 5/5 chú thích cỡ 13; đã xem lại 5 hình.

## Thêm Bảng 2.3 ánh xạ 26 lớp sang 27 bảng (24/12/2026 UTC+7)

- **Thay đổi trên Google Docs:** Mục 2.2 thêm `Bảng 2.3` (27 dòng: 26 lớp và quan hệ kết tập sinh ra `shift_topics`) cùng hai đoạn dẫn. Không sửa hình, không sửa `erd.xml`.
- **Kiểm chứng:** script so khóa chính và khóa ngoại của cả 27 dòng với `Bảng 4.1`, khớp hết; đọc lại Google Docs còn `7` ảnh, `5` chú thích hình; đã xem bản PDF 30 trang. Từ Mục 3 trở đi lùi 03 trang nên cần cập nhật mục lục.

## Bổ sung cột `available_slots_json` cho `staff_profiles` (24/12/2026 UTC+7)

- **Lý do:** tương ứng thuộc tính `availableSlotsJson` của `StaffProfile`.
- **Thay đổi trên Google Docs:** thay Hình 3.2; Mục 3.2 đổi `staff_profiles` từ 11 thành 12 cột. `erd.xml` chỉ có trên Drive, chưa sửa.
- **Kiểm chứng:** đọc lại Google Docs còn `7` ảnh, `5` chú thích.

| Tệp | SHA-256 |
| --- | --- |
| `docs/detail-design-fixes/images/Hinh_DB_3_2.png` | `9f324dddbe88fce2ecaf27d43995d56fc77ed4e12e4b439504a2026b72c43cde` |

## Đưa chữ trong các bảng về cỡ 13 (24/12/2026 UTC+7)

- **Thay đổi trên Google Docs:** chữ còn ở cỡ 11, 11,5 và 12 trong bảng Lịch sử sửa đổi, `Bảng 2.1`, `2.2`, `2.3`, `4.1`, `5.1`, `6.1`, `A.1`, `B.1` lên cỡ 13. Cân lại độ rộng cột ở Lịch sử sửa đổi, `Bảng 2.2`, `2.3`, `A.1` (tổng độ rộng giữ nguyên), lề ô của `Bảng 2.3` còn 2,5 pt để tên không bị ngắt giữa chừng.
- **Không đổi:** `Đoạn mã 5.1` giữ cỡ 9,5; chữ, hình và chú thích.
- **Kiểm chứng:** đọc lại Google Docs, 10/10 bảng chỉ còn cỡ 13, vẫn `7` ảnh; đã xem bản PDF 32 trang.

## Vẽ lại Hình 3.3, 3.4, 3.5 với đủ khóa ngoại (24/12/2026 UTC+7)

- **Lý do:** ba hình thiếu đường nối tới bảng thuộc cụm khác dù cột đã ghi khóa ngoại.
- **Thay đổi trên Google Docs:** thay 03 hình, thêm bảng ngữ cảnh vẽ rút gọn nền nhạt. Số liên kết khóa ngoại: `Hình 3.3` từ 09 thành 14, `Hình 3.4` từ 05 thành 10, `Hình 3.5` từ 03 thành 13; sửa theo ở Mục 3.3, 3.4, 3.5 và `Bảng A.1`. Mục 3 thêm chú giải ký hiệu `PK`, `FK`, `PF`, `N`, `U`. Bỏ dấu cách thừa ở trang bìa.
- **Ảnh hưởng:** không đổi mã nguồn, cấu hình hay phụ thuộc của `nckh-demo`. Ảnh PNG sửa hoặc vẽ bằng script, chưa có bản tương ứng trong Visual Paradigm; XML trên Drive **chưa** thay. Số trang thay đổi nên cần cập nhật mục lục.
- **Kiểm chứng:** đọc lại Google Docs còn `7` ảnh, 3/3 ảnh đúng chú thích; đã xem bản PDF.

| Tệp trong `docs/hinh-hoan-thien/images/` | SHA-256 |
| --- | --- |
| `DB_3.3.png` | `40ae5902606ffe5813375de97dea7aedd04275685294b89bf99591fd6c5d1663` |
| `DB_3.4.png` | `257a7e529ec3cf56d1ab93e496820dec869ccfa49393a951ee27b768a894434b` |
| `DB_3.5.png` | `810ada7ee960017933fa0de4f297d59e7dee5389d84c15d7909bdd516eae4e7c` |
