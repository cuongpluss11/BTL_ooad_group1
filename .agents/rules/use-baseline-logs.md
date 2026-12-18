---
trigger: always_on
description: Bắt buộc đọc bộ Baseline Log (baseline-logs/) trích xuất từ cả văn bản và 100% hình ảnh Report 1 & Report 2 trước khi tạo, phân tích hoặc chỉnh sửa tài liệu thiết kế/cài đặt ở các pha sau.
---

# Nguyên tắc tham chiếu Baseline Log Report 1 & Report 2

- Thư mục `baseline-logs/` trong project chứa bản trích xuất **100% văn bản và toàn bộ biểu đồ hình ảnh** từ `Report _ Assignment 1`, `Report _ Assignment 2` (52 biểu đồ) và `Tài liệu về xác định các cơ chế thiết kế.docx` (Assignment 3 — 25 biểu đồ mục 2.4 + 4 biểu đồ khung nhìn Logic/Process/Deployment).
- Trước khi phân tích, thiết kế, tạo mới hoặc chỉnh sửa bất kỳ tài liệu nào ở các pha sau (Thiết kế kiến trúc, Thiết kế ca sử dụng, Thiết kế Subsystem, Thiết kế Lớp, Thiết kế CSDL, Cài đặt/Kiểm thử):
  1. **Luôn đọc `baseline-logs/00-INDEX-AND-KNOWN-CONFLICTS.md`** để nắm bản đồ nguồn và danh mục các mâu thuẫn nội tại vốn có giữa Report 1 & Report 2 (`R-01` → `R-13`) cùng quy tắc ưu tiên xử lý.
  2. Đọc file log chuyên biệt tương ứng tác vụ (`01-REQUIREMENTS-NFR-GLOSSARY.md`, `02-USE-CASE-MODEL-28-UCS.md`, `03-ARCHITECTURE-AND-DOMAIN-MODEL.md`, `04-USE-CASE-ANALYSIS-19-REALIZATIONS.md`, **`05-DESIGN-MECHANISMS-AND-VIEWS.md`**) thay vì chỉ trích text PDF/DOCX thiếu hình ảnh.
  3. Mọi quyết định tinh chỉnh khác với Report 1/Report 2 phải tuân thủ quy tắc ưu tiên đã chốt và được ghi chú truy vết rõ ràng trong tài liệu thiết kế.
