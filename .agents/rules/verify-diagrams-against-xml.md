---
trigger: always_on
description: Khi rà soát hoặc kiểm chứng các hình ảnh sơ đồ, luôn đối chiếu trực tiếp với tệp nguồn XML thay vì nhận xét hoặc kết luận trực tiếp từ hình ảnh mẫu đã xuất.
---

# Nguyên tắc rà soát hình ảnh sơ đồ bằng cách đối chiếu XML

- Khi rà soát, kiểm chứng hoặc đối chiếu các hình ảnh sơ đồ trong tài liệu (Google Docs, `.docx`) hoặc trong thư mục xuất ảnh, **luôn đối chiếu trực tiếp với tệp nguồn `.xml`** (Visual Paradigm XML tương ứng) làm nguồn chuẩn để đánh giá.
- **Không nhận xét trực tiếp dựa trên việc đọc hình ảnh mẫu đã xuất:** Không phê bình, suy diễn hoặc lập danh sách lỗi dựa trực tiếp trên các hình ảnh mẫu hiện có, vì các hình ảnh mẫu xuất ra hiện chưa chuẩn về hiển thị và sẽ được xuất lại bằng tay sau khi hoàn thiện để đạt độ chính xác cao nhất.
- **Cách thực hiện khi rà soát:**
  1. Chỉ dùng hình ảnh để xác định sơ đồ đang xét tương ứng với tệp/diagram `.xml` nào và vị trí nhúng trong tài liệu.
  2. Mọi đánh giá, nhận xét hoặc phát hiện sai sót về mô hình và ngữ nghĩa (lớp, thuộc tính, thao tác, kiểu dữ liệu, phạm vi truy cập, bội số, quan hệ, nhãn chuyển trạng thái, luồng thông điệp, thứ tự lời gọi, bảng/cột/khóa ngoại...) phải kiểm chứng và trích dẫn trực tiếp từ tệp `.xml`.
  3. Không ghi nhận lỗi cắt chữ, lệch bố cục, chập nét hoặc lỗi kết xuất trực quan trên các hình ảnh mẫu tạm làm kết luận kiểm chứng, trừ khi người dùng đã xuất lại hình bằng tay và yêu cầu kiểm tra trực quan bản cuối.
