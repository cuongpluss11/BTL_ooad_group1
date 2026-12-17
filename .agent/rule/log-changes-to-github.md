---
trigger: always_on
description: Bắt buộc ghi nhận mọi thay đổi (mã nguồn, cấu hình, tài liệu, sơ đồ, báo cáo kiểm chứng, quy tắc) vào thư mục baseline-logs/ và đẩy (commit/push) lên GitHub trong cùng đợt thực hiện.
---

# Nguyên tắc ghi nhật ký thay đổi lên GitHub

- Mọi đợt thay đổi liên quan đến dự án — bao gồm mã nguồn, cấu hình, phụ thuộc, migration, tài liệu Word/Google Docs, sơ đồ XML/PNG, báo cáo kiểm chứng hoặc tệp rule — **bắt buộc phải được ghi nhận vào nhật ký trong `baseline-logs/` trên kho GitHub `cuongpluss11/BTL_ooad_group1`** trong cùng đợt làm việc.
- **Chọn tệp nhật ký đúng phạm vi:**
  1. Thay đổi mã nguồn, cấu hình, image, cổng, thư viện hoặc migration của `nckh-demo`: cập nhật `baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md` (kèm mục kiểm kê tương ứng).
  2. Thay đổi tài liệu thiết kế, sơ đồ hoặc kiểm chứng theo từng pha: cập nhật tệp changelog tương ứng trong `baseline-logs/` (ví dụ `19-USE-CASE-DESIGN-RUP-2.2-CHANGELOG.md`, `20-SUBSYSTEM-DESIGN-RUP-2.0-CHANGELOG.md`, `21-CLASS-DESIGN-RUP-1.1-CHANGELOG.md`) hoặc tạo tệp log mới kế tiếp và cập nhật bảng chỉ mục `baseline-logs/00-INDEX-AND-KNOWN-CONFLICTS.md`.
- **Nội dung bắt buộc trong mỗi mục nhật ký:**
  - Ngày/giờ thực hiện theo múi giờ `UTC+7`.
  - Tóm tắt cụ thể các thay đổi và danh sách tệp chính (kèm Drive ID và mã băm `SHA-256` nếu có tệp tải lên Google Drive).
  - Ảnh hưởng kỹ thuật/vận hành và kết quả kiểm chứng thực tế.
- **Lưu vết lên GitHub:** Sau khi cập nhật log, bắt buộc `git commit` và `git push` lên GitHub (nếu nhánh `main` bị khóa bảo vệ thì đẩy nhánh mới và mở Pull Request) để toàn bộ lịch sử thay đổi được đồng bộ trên GitHub, không chỉ lưu cục bộ hoặc trên Google Drive.
- **Tác giả commit Git:** Không dùng tác giả mặc định dạng bot/web như `Antigravity <noreply@github.com>`. Khi người dùng đang làm việc trên môi trường đám mây là `cuongpluss11`, mọi commit đều phải dùng tác giả `cuongpluss11 <24020052@vnu.edu.vn>` (`git config user.name "cuongpluss11"` và `git config user.email "24020052@vnu.edu.vn"`); khi các thành viên khác trong nhóm làm việc, giữ đúng tên và email Git của chính thành viên đó.
