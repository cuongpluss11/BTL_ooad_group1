---
trigger: always_on
description: Quy cách trình bày chuẩn (phông chữ Arial 13pt, căn hai bên thụt đầu dòng, hệ thống Heading, bảng biểu viền đen nền tiêu đề Light Cornflower Blue 2 căn giữa / dữ liệu căn trái, và nguyên tắc đồng bộ văn bản mô tả với hình ảnh phía dưới) áp dụng cho TẤT CẢ tài liệu Google Docs và Word của Nhóm 1.
---

# Quy cách trình bày tài liệu Google Docs & Word (Nhóm 1 - NCKH)

Áp dụng thống nhất các thông số dưới đây cho **tất cả các tài liệu** (bản chính thức trên Google Docs, bản mẫu Word `.docx`, báo cáo kiểm chứng và phụ lục kỹ thuật) của Nhóm 1 trong toàn bộ dự án, trừ khi người dùng chỉ định khác cho một trường hợp cụ thể.

## 1. Khổ giấy, Lề trang & Kiến trúc mở đầu tài liệu chính thức
- **Khổ giấy:** Letter (`612 pt × 792 pt` / `8.5" × 11"`) hoặc A4 đồng nhất trong cùng một tài liệu.
- **Lề trang:** Trên `72 pt`, Dưới `72 pt`, Trái `72 pt`, Phải `72 pt` (`1 inch` / `2.54 cm`).
- **Header / Footer:** `36 pt` (`0.5 inch`), giữ đánh số trang đồng bộ với các tài liệu chính thức khác.
- **Kiến trúc phần mở đầu bắt buộc cho tài liệu chính thức:**
  1. Trang bìa chuẩn của Nhóm 1 (Trường ĐH Công nghệ – ĐHQGHN, Khoa CNTT, logo UET, tên hệ thống, tên tài liệu, nhãn **Bản chính thức**, bảng 05 thành viên, địa danh và thời gian).
  2. `Heading 1`: **Mục lục**.
  3. `Heading 1`: **Lịch sử sửa đổi** (bảng theo dõi phiên bản).
  4. `Heading 1`: **1. Giới thiệu** gồm đúng 04 mục con (`Heading 2`): `1.1. Mục đích`, `1.2. Đối tượng dự kiến và đề xuất cách đọc`, `1.3. Phạm vi dự án`, `1.4. Tài liệu tham khảo`.

## 2. Phông chữ, Cỡ chữ & Hệ thống Heading
- **Văn bản thường (`NORMAL_TEXT`):**
  - Phông chữ: **Arial** (`weight: 400`).
  - Cỡ chữ: **13 pt**.
- **Tên lớp và tên phương thức trong văn bản thường (bắt buộc ở các tài liệu chính thức):**
  - Mọi **tên lớp** (Class, Interface, Enum, DTO, Form, Controller, Manager, `*DB`, Subsystem) và **tên phương thức / thao tác** (`methodName(...)`) xuất hiện trong văn bản thường (`NORMAL_TEXT`) phải được **in nghiêng (`italic`)**, giữ nguyên phông **Arial 13 pt** (không đổi phông hoặc cỡ chữ lệch với dòng xung quanh).
- **Hệ thống Heading (`namedStyles` — dùng đúng Heading chuẩn để Google Docs tự sinh Mục lục & Outline):**
  - `TITLE`: Arial **26 pt**, `spaceBelow: 3 pt`.
  - `SUBTITLE`: Arial **15 pt**, màu `#666666`, `spaceBelow: 16 pt`.
  - `HEADING_1`: Arial **20 pt**, **In đậm (Bold)**, màu xanh dương `#0000FF` (hoặc đồng bộ template tài liệu chính thức), `spaceAbove: 20 pt`, `spaceBelow: 6 pt`.
  - `HEADING_2`: Arial **16 pt**, màu đen mặc định, `spaceAbove: 18 pt`, `spaceBelow: 6 pt`.
  - `HEADING_3`: Arial **14 pt**, màu xám đậm `#434343`, `spaceAbove: 16 pt`, `spaceBelow: 4 pt`.
  - `HEADING_4`: Arial **12 pt**, màu `#666666`, `spaceAbove: 14 pt`, `spaceBelow: 4 pt`.
  - Tất cả các Heading giữ `keepLinesTogether: true`, `keepWithNext: true`, **không thụt đầu dòng** (`indentFirstLine: 0 pt`).

## 3. Căn lề, Thụt đầu dòng & Giãn cách đoạn
- **Văn bản thường (`NORMAL_TEXT`):**
  - **Căn đều hai bên (`JUSTIFIED`)**.
  - **Thụt đầu dòng (`indentFirstLine`):** **27 pt** (~`0.95 cm` / `540 dxa`).
  - **Giãn dòng:** `1.0` đến `1.15`, bật `avoidWidowAndOrphan: true`.
- **Chú thích hình ảnh (`Hình X.Y. ...`) và trang bìa:** căn giữa (`CENTER`), không thụt đầu dòng (`indentFirstLine: 0 pt`), chú thích hình in nghiêng (`italic`).
- **Tiêu đề bảng (`Bảng X.Y. ...`):** đặt **phía trên bảng**, giữ `keepWithNext: true`, không thụt đầu dòng.

## 4. Quy chuẩn Bảng biểu
- **Viền bảng:** toàn bộ đường viền ngoài và đường kẻ ô bên trong dùng nét liền màu **đen (`#000000`)**, độ dày `0.5 pt` – `1 pt`.
- **Hàng tiêu đề (Header row):**
  - Màu nền: **Light Cornflower Blue 2 (`#a4c2f4`)**.
  - Kiểu chữ: **Arial**, **In đậm (Bold)**, cỡ **13 pt** (hoặc **11–12 pt** cho bảng nhiều cột dày đặc), **căn giữa (`CENTER`)** theo chiều ngang và căn giữa dọc.
  - Bật lặp lại hàng tiêu đề khi ngắt trang (`tblHeader`).
- **Các hàng dữ liệu (Body rows):**
  - Màu nền: trắng (`#ffffff`).
  - Kiểu chữ: **Arial**, chữ thường (không in đậm toàn dòng), **căn trái (`LEFT`)**, không thụt đầu dòng (`indentFirstLine: 0 pt`).

## 5. Quy tắc Đồng bộ Văn bản Mô tả với Hình ảnh phía dưới
- **Bắt buộc đồng bộ 1-1 giữa đoạn mô tả và hình ngay phía dưới (cùng tệp nguồn `.xml` tương ứng):**
  1. Mọi đoạn văn bản giới thiệu hoặc diễn giải sơ đồ (Biểu đồ lớp, Biểu đồ tuần tự, Biểu đồ máy trạng thái, Biểu đồ phụ thuộc gói, ERD...) phải phản ánh **chính xác 100%** nội dung có trên hình đặt ngay phía dưới và trong tệp nguồn `.xml` sinh ra hình đó.
  2. Khớp tuyệt đối: **số hiệu hình (`Hình X.Y`)**, **số lượng và tên đầy đủ của lớp/giao diện/gói/bảng/Enum**, **tên và kiểu thuộc tính**, **tên và chữ ký thao tác**, **chiều và bội số quan hệ (`1`, `0..1`, `0..*`, `1..*`)**, **tên trạng thái, sự kiện, điều kiện `[guard]` và hành động `/action`**.
  3. **Tuyệt đối không** nêu trong đoạn mô tả những lớp, thuộc tính, thao tác, trạng thái hoặc mũi tên không xuất hiện trên hình ngay bên dưới; đồng thời không bỏ sót thành phần trọng yếu đã vẽ trên hình.
  4. Khi đặt vị trí chờ người dùng tự xuất hình thủ công từ Visual Paradigm, phải ghi rõ **tên tệp `.xml`** và **tên sơ đồ trong XML** (ví dụ `cd.xml` – `cd_01_domain_user`) ngay tại khung chờ để khi xuất và chèn hình khớp chính xác 100% với đoạn mô tả phía trên.
