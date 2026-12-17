# Baseline Log 22 — Nhật ký quy tắc dự án (Project Rules)

## 17/12/2026 19:11 (UTC+7) — Bổ sung quy tắc rà soát hình ảnh sơ đồ đối chiếu theo XML

- **Tóm tắt thay đổi:**
  - Thêm tệp quy tắc `verify-diagrams-against-xml.md` (`trigger: always_on`) yêu cầu khi rà soát hoặc kiểm chứng các hình ảnh sơ đồ phải luôn đối chiếu trực tiếp với tệp nguồn `.xml` (Visual Paradigm XML tương ứng) làm chuẩn xác minh mô hình.
  - Không trực tiếp đọc và nhận xét/lập lỗi từ các hình ảnh mẫu đã xuất hiện có (trừ khi người dùng đã xuất lại hình bằng tay và yêu cầu kiểm tra trực quan bản cuối), vì hình mẫu xuất tự động/tạm chưa chuẩn hiển thị và sẽ được xuất lại thủ công.
- **Danh sách tệp chính:**
  - Google Drive (`rules`, folder ID `1LZz7nkGMOBc9pKzjTHFKkD3W0_xF5Hvo`): `verify-diagrams-against-xml.md`
    - Drive ID: `1oWhNFb_LwUh0ckWrQHmc30pIbBZwjn7z`
    - `SHA-256`: `133281dd6d37e13f74b0db061d00d0b765aeb23c5c503d2dfafab5bf4bfa8d1e`
  - Kho `cuongpluss11/BTL_ooad_group1`:
    - [`.agents/rules/verify-diagrams-against-xml.md`](../.agents/rules/verify-diagrams-against-xml.md)
    - [`.agent/rule/verify-diagrams-against-xml.md`](../.agent/rule/verify-diagrams-against-xml.md)
  - Kho `cuongpluss11/assignment-03-nckh`:
    - `.agents/rules/verify-diagrams-against-xml.md`
- **Ảnh hưởng kỹ thuật / vận hành:**
  - Mọi phiên rà soát/kiểm chứng sơ đồ về sau sẽ ưu tiên trích xuất và kiểm chứng từ tệp `.xml` gốc thay vì đánh giá trực tiếp trên ảnh mẫu chưa xuất thủ công.
  - Không làm thay đổi mã nguồn, cấu hình, phụ thuộc hoặc migration của `nckh-demo`.
- **Kết quả kiểm chứng thực tế:**
  - Xác minh tệp `verify-diagrams-against-xml.md` tồn tại trên thư mục Google Drive `1LZz7nkGMOBc9pKzjTHFKkD3W0_xF5Hvo` với loại `text/markdown` và khớp nội dung/SHA-256 giữa ba bản cục bộ trên hai kho GitHub.
