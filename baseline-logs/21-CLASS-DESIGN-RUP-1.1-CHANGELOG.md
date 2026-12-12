# Baseline Log 21 — Thiết kế lớp RUP 1.1

Ngày 12/12/2026 (UTC+7). Phạm vi gồm 8 biểu đồ lớp và 8 biểu đồ máy trạng thái theo Lecture 13. [Thiết kế lớp](https://docs.google.com/document/d/1nMF9c9P6HuRT_wlqMry4BsGTxAyikTak/edit) · [XML Visual Paradigm](https://drive.google.com/drive/folders/1J0ptdOpc14NGtA5R3HodsW1v2DDHaaC1)

## XML Visual Paradigm

- `cd.xml` biểu diễn `ResearchTopic.remainingQuota` bằng thuộc tính UML dẫn xuất, kiểu `int`, chỉ đọc. Làm trong suốt nền gói ở Hình 3.6 và Hình 5.1 để các lớp bên trong hiện rõ khi xuất ảnh.
- `sm.xml` chuẩn hóa cạnh từ nút khởi tạo. Ở Hình 4.5, `NOT_SUBMITTED` là trạng thái logic ban đầu. Hai nhánh nộp đúng và trễ hạn cùng xuất phát từ trạng thái này, đều cần tệp quét đạt và còn trước giờ bảo vệ. Tác vụ đến hạn có thể lưu dấu chưa nộp.
- Hình 4.2 ghi hợp đồng xếp hàng đồng bộ Khoa theo `shiftId`, `nextVersion` và danh sách nhóm. Hình 4.7 ghi chữ ký đặt và hủy nhắc hẹn, cùng sự kiện thời gian kết thúc cuộc hẹn. Hình 4.8 trình bày hai vòng đời độc lập và dùng nền trong suốt để hiển thị các trạng thái bên trong.

## Tài liệu và mã triển khai

- Bản Word có trang bìa, mục lục tự động, lịch sử sửa đổi, chú giải ảnh và danh mục hình. Cập nhật viện dẫn Thiết kế ca sử dụng 2.2 (19 ca, 188 sơ đồ) và Thiết kế hệ thống con 2.1 (6 hệ thống con, 38 sơ đồ). Bảng 7.2 đối chiếu các phần tử logic với Java và nguồn thiết kế.
- Mục 4.5 của Word và Hình 4.5 áp dụng cùng quy tắc với `ReportTrackingManager.submit`. Nếu quá trình quét tệp đi qua mốc đóng nhận, giao dịch nộp báo cáo bị từ chối. [Baseline Log 17](17-DEMO-IMPLEMENTATION-CHANGELOG.md#428-12122026-utc7--kiểm-tra-mốc-đóng-nhận-báo-cáo-sau-khi-quét-tệp)

## Kiểm chứng

- Nhập lại bằng Visual Paradigm 18.1 và kết xuất 16 ảnh dùng trong Word. Kiểm tra 56 cạnh ở 8 biểu đồ lớp, 75 chuyển trạng thái ở 8 biểu đồ máy trạng thái, cùng các tham chiếu từ cạnh đến mô hình và các đầu mút. Mỗi nút khởi tạo có đúng một cạnh đi ra.
- Rà bố cục Word 29 trang, mục lục, 16 chú thích hình và 12 bảng. Maven chạy 17 kiểm thử Java, 0 lỗi.

### Phiên bản đã xác minh trên Drive

| Tệp | SHA-256 |
| --- | --- |
| `cd.xml` | `074ae9b132746ba14187886fc671741b8bd2b7d036a6ae05433c11560de7bc20` |
| `sm.xml` | `757fb04bcee4f5dc4fc8a32c5929e4a7a9a97f104e3c7d2f822469b85f63be2a` |
| Word 1.1 | `c0cf110a385db61852d81cc285a82887c630f8da2b41366e95f973503847205f` |
