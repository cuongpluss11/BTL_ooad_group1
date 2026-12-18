---
trigger: model_decision
description: Quy cách trình bày (phông chữ, cỡ chữ, lề trang, thụt đầu dòng, giãn dòng, heading, bảng biểu) cho tài liệu Google Docs môn Phân tích & Thiết kế hướng đối tượng - Nhóm 1 (ID: 1V2vMcMdKlfCww4b6UEEQe5ZhrD4oUXTD).
---

# Quy cách trình bày tài liệu Google Docs (Nhóm 1 - NCKH)

Áp dụng các thông số dưới đây khi chỉnh sửa, bổ sung hoặc định dạng tài liệu [Tài liệu về xác định các cơ chế thiết kế.docx](https://docs.google.com/document/d/1V2vMcMdKlfCww4b6UEEQe5ZhrD4oUXTD/edit) (và các tài liệu đồng bộ cùng bộ của Nhóm 1) trừ khi người dùng yêu cầu khác.

## 1. Khổ giấy & Lề trang (`documentStyle`)
- **Khổ giấy:** Letter (`612 pt × 792 pt` / `8.5" × 11"`).
- **Lề trang:** Trên `72 pt`, Dưới `72 pt`, Trái `72 pt`, Phải `72 pt` (`1 inch` / `2.54 cm`).
- **Header / Footer:** `36 pt` (`0.5 inch`).

## 2. Phông chữ & Cỡ chữ
- **Văn bản thường (`NORMAL_TEXT`):**
  - Phông chữ: **Arial** (`weight: 400`).
  - Cỡ chữ: **13 pt** (một số bảng hoặc ghi chú dày có thể dùng **12 pt**).
- **Mã nguồn / Tên lớp / Định danh kỹ thuật:** **Roboto Mono** (inline code).
- **Hệ thống Heading (`namedStyles`):**
  - `TITLE`: **26 pt**, `spaceBelow: 3 pt`.
  - `SUBTITLE`: **15 pt**, màu `#666666`, `spaceBelow: 16 pt`.
  - `HEADING_1`: **20 pt**, **In đậm (Bold)**, màu xanh dương `#0000FF`, `spaceAbove: 20 pt`, `spaceBelow: 6 pt`.
  - `HEADING_2`: **16 pt**, màu đen mặc định.
  - `HEADING_3`: **14 pt**, màu xám đậm `#434343`, `spaceAbove: 16 pt`, `spaceBelow: 4 pt`.
  - `HEADING_4`: **12 pt**, màu `#666666`, `spaceAbove: 14 pt`, `spaceBelow: 4 pt`.
  - Tất cả các Heading giữ `keepLinesTogether: true`, `keepWithNext: true`, không thụt đầu dòng (`indentFirstLine: 0 pt`).

## 3. Căn lề, Thụt đầu dòng & Giãn cách đoạn
- **Căn lề (`alignment`):** **Căn đều hai bên (`JUSTIFIED`)** cho đoạn văn bản thường và nội dung trong bảng; dùng `CENTER` cho trang bìa hoặc cột số/tiêu đề ngắn khi cần.
- **Thụt đầu dòng (`indentFirstLine`):** **27 pt** (~`0.95 cm`) cho các đoạn văn bản `NORMAL_TEXT`.
- **Giãn dòng (`lineSpacing`):** **100** (giãn dòng đơn `1.0`, một số đoạn đặc thù dùng `115` = `1.15`).
- **Tránh tách đoạn xấu:** Bật `avoidWidowAndOrphan: true`.

## 4. Bảng biểu
- Nội dung ô bảng dùng `NORMAL_TEXT`, cỡ **13 pt** (hoặc **12 pt** cho bảng nhiều cột), giãn dòng **100** (`1.0`), căn đều `JUSTIFIED` (hoặc `CENTER` cho cột STT/phiên bản).
- Hàng tiêu đề (header row): in đậm chữ, không tô màu nền mặc định (`backgroundColor: None`).
- Khi cập nhật bảng bằng `gdocs`, giữ nguyên nguyên tắc không làm mất bold ở hàng tiêu đề và giữ các dòng dữ liệu không in đậm (`mutate update-table`).
