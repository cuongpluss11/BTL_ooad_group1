# Nhật ký triển khai NCKH

- Mọi đợt thay đổi của dự án (mã nguồn, cấu hình, phụ thuộc, tài liệu, sơ đồ XML/PNG, báo cáo kiểm chứng hoặc tệp rule) **bắt buộc phải được ghi vào nhật ký trong `baseline-logs/` và commit/push lên GitHub** trong cùng đợt sửa (xem thêm [.agents/rules/log-changes-to-github.md](.agents/rules/log-changes-to-github.md)).
- Thay đổi mã nguồn, cấu hình hoặc phụ thuộc của demo NCKH: cập nhật [Baseline Log 17](baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md). Ghi ngày UTC+7, thay đổi, tệp chính, ảnh hưởng vận hành và kết quả kiểm chứng. Khi thay image, thư viện, cổng hoặc migration, cập nhật mục kiểm kê tương ứng trong log.
- Thay đổi tài liệu thiết kế, sơ đồ hoặc kiểm chứng: cập nhật tệp log chuyên biệt tương ứng trong `baseline-logs/` (hoặc tạo log mới kế tiếp và cập nhật [Baseline Log 00](baseline-logs/00-INDEX-AND-KNOWN-CONFLICTS.md)), kèm Drive ID và mã băm `SHA-256` của tệp đã xuất bản.
