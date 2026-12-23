# Baseline Log 27 — Chỉnh hình kiến trúc Bài 7, 8, 10 theo nhận xét của giảng viên

- **Thời điểm thực hiện:** `2026-12-24 UTC+7`
- **Căn cứ:** `DanhGia_Assignment03_INT3110_1.xlsx` (nhận xét Nhóm 1 cho Bài 7, 8, 9, 10).
- **Phạm vi:** Thay 17 vị trí hình (15 ảnh) trong ba Google Docs. Không sửa chữ, chú thích, thứ tự hay số hình.

## 1. Đối chiếu nhận xét

| Nhận xét | Trạng thái trước lượt này | Việc đã làm |
| :--- | :--- | :--- |
| Bìa thiếu tình trạng tài liệu | Đã đạt ở cả bốn tài liệu | Không sửa |
| Bài 7: lớp `<<control>>` dùng `//`, thiếu kiểu | Đã đạt (Hình 2.1.1 đến 2.6.1) | Không sửa |
| Bài 7: Hình 6.1 mũi tên chồng chéo, dùng `..\|>` giữa gói | Hết `..\|>`, còn chồng chéo | Vẽ lại Hình 6.1; dùng chung cho Hình 3.2 Bài 8 |
| Bài 8: hình thiếu chú thích, dấu `*` ở 2.4.1b | Đã đạt | Không sửa |
| Bài 8: điều kiện `[...]` gộp vào tên thông điệp | Bài 8 đã đạt; Hình 2.2.3.1 Bài 10 còn 7 thông điệp | Tách điều kiện thành ghi chú UML |
| Bài 8: nhãn đè đường sinh mệnh | Còn | Vẽ lại Hình 2.4.1b, 2.4.1e, 2.4.2g, 2.4.4b, 2.4.5b, 2.4.6d (Bài 8) và 2.2.3.1, 2.2.3.2, 2.2.3.3 (Bài 10) |
| Bài 9: nhảy số hình, thiếu bội số, watermark | Đã đạt; Hình 4.1 Bài 8 còn bản cũ | Thay Hình 4.1 Bài 8 bằng Hình 3.1.1 Bài 9 |
| Bài 10: thiếu lực lượng, trộn nét, `REST mock` | Đã đạt; còn nhãn đè đường | Vẽ lại Hình 2.1, dùng chung cho Hình 5.1 Bài 8; sửa Hình 2.2, 2.3b |

Chi tiết nhỏ sửa kèm: `UNIQUE(accountId,` bị cắt ở Hình 2.4.1a; điều kiện bị cắt cụt ở 2.4.1b, 2.4.1e, 2.4.6d; tên `IAuditLogSystem3` ở 2.4.1e thành `IAuditLogSystem`; số thông điệp `4a: 1.`, `4b: 1.`, `4b: 2.` ở 2.4.2g thành `4a.1`, `4b.1`, `4b.2`.

## 2. Kiểm chứng

- Ba tài liệu giữ nguyên số đoạn, nội dung chữ và số ảnh (`10`, `34`, `9`); số trang giữ `47`, `72`, `23`.
- Tập phụ thuộc của Hình 6.1 và 2.3b giữ nguyên so với hình cũ và khớp Mục 6.2 Bài 7, Mục 3.2.2 Bài 8.
- Các hình được vẽ lại trực tiếp thành ảnh, chưa có trong dự án Visual Paradigm.

| Tài liệu | Google Docs ID | `SHA-256` bản PDF sau sửa |
| :--- | :--- | :--- |
| Bài 7 | `1gTrlX5qwtwRwCuwO_-DIl1jZknVmGQRhS5RjtAfS0rY` | `598da86cb6f5f45e21628684a4af7e58d5150699d58c528f0611fe410d5473b1` |
| Bài 8 | `1hWg4J012aq8aCc3NKENZb7O4Q5AWBzVF42zXj39NmwA` | `15b83806a50cc6527bcc8483110eaedcda65ed876cc4da3e883bd17644993b39` |
| Bài 10 | `1V9oz11RwuvxnnV54ekmqMjCASp2gsVEojOI0ghx1cwI` | `1481dbcd0fc53c16cfe355ac1e410a273cf43310f0a56fe87d11b794ded475ab` |

## 3. Ảnh

| Tệp | `SHA-256` |
| :--- | :--- |
| `docs/kien-truc-theo-nhan-xet/images/Bai10_Hinh_2_1.png` | `48a264321d2bfc188d8e2868c280b9e7bb9c34f628addd49b99df84d451ea3af` |
| `docs/kien-truc-theo-nhan-xet/images/Bai10_Hinh_2_2.png` | `04868ee24ce1e98ef11b394179f5de9b4bc1f9cac9371c0f2b3eabf896151286` |
| `docs/kien-truc-theo-nhan-xet/images/Bai10_Hinh_2_2_3_1.png` | `1d36f2f07d342549abf56ce90bfc251ce54550e14e1d9d69baf6528eec02ea78` |
| `docs/kien-truc-theo-nhan-xet/images/Bai10_Hinh_2_2_3_2.png` | `f951263e4552fd3b9cbc6e9ae46d73ac01cc86013cb316f4f25575ddb3f081f8` |
| `docs/kien-truc-theo-nhan-xet/images/Bai10_Hinh_2_2_3_3.png` | `5f25222edf084ff1aa94dc813bd0a6f85b9d7aee42100c563bdc74c345aeb9c1` |
| `docs/kien-truc-theo-nhan-xet/images/Bai10_Hinh_2_3b.png` | `f2f189828ce6cceccda8884108531812b76204d180f452a70452c6f5e740e749` |
| `docs/kien-truc-theo-nhan-xet/images/Bai7_Hinh_6_1.png` | `ddeb562b7eca363cc5681450793729948f654c6d8b7faa06759b8ea2a16314b7` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_2_4_1a.png` | `95b6594775da489c97243e3035619d627a36b5516bb0f949391d890e0b79ba68` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_2_4_1b.png` | `fe0a0652970e93e7894a6c5e7fc7206c663ed56c025418bdd124560e425c4837` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_2_4_1e.png` | `dbaa40fbd27be37b422b1af1ed0b349842754040beb9a1495d698be8553722a0` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_2_4_2g.png` | `dc045528576b0a727068789130c6e156f9c1f08f5b6d310035e590ddf8b419c9` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_2_4_4b.png` | `12befa76d68b8f74d626f11e5f793b4f7fd4039cb3eef00430c89ccd3503446a` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_2_4_5b.png` | `f48f394985a9b8281cb5a071f947516ca482c7879c9242e511b04a58b44e794f` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_2_4_6d.png` | `8b9b4a4995b287d0b6293f206b642c8f4c8fae8279390f8bdfc6f6f309d97fd2` |
| `docs/kien-truc-theo-nhan-xet/images/Bai8_Hinh_4_1.png` | `d6702d0465bba007e81c3ec8bd59e407cbb2cfc07dac4459eb81338215848be7` |
