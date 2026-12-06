# Baseline Log 13 — Chuẩn hóa UML 2.5 & Phong cách Visual Paradigm cho Bộ 228 Sơ đồ UCD (192) và SSD (36)

- **Ngày thực hiện:** `05/12/2026`
- **Phạm vi chuẩn hóa:**
  - `Thiết kế ca sử dụng (Bản mẫu hoàn chỉnh 19 UC - 192 sơ đồ).docx` (Drive ID: `1uJPJ43jUUlScFhgXwlkoBKHbDirBMTQS`, cập nhật in-place) + `diagrams-ucd-192-png-and-puml.zip` (Drive ID: `1AVt7cF4Sj9GAW0UmjZY-5NbqalpD0Fb3`) — **192/192 sơ đồ** (`95 Sequence`, `96 VOPC/Class`, `1 Package`).
  - `Thiết kế hệ thống con (Bản mẫu hoàn chỉnh 6 Subsystems - 36 sơ đồ).docx` (Drive ID: `1OO_DM6gmj1DHjZp98pbeb_OWEJDiAA_z`, cập nhật in-place) + `diagrams-ssd-36-png-and-puml.zip` (Drive ID: `1-3Hsy3Ql4ODMHVyhT0sHZCX7it9sns1_`) — **36/36 sơ đồ** (`23 Sequence`, `7 Internal Class`, `6 Package`).
- **Chuẩn đối chiếu:** Phong cách Visual Paradigm chuẩn UML 2.5 mà Nhóm 1 đã sử dụng thống nhất trong thư mục `Thiết kế kiến trúc` (`Tài liệu về xác định các phần tử thiết kế`, `Tài liệu về xác định các cơ chế thiết kế`, `Các hình Khung nhìn động chuẩn UML 2.5` — Log `12-DM-DYNAMIC-VIEWS-UML25-FIX.md`).

---

## 1. Danh mục Lỗi UML 2.5 & Lệch Phong cách đã Khắc phục (228 Sơ đồ)

| STT | Vấn đề trên bản gốc UCD (192) & SSD (36) | Mức độ tác động | Chuẩn hóa UML 2.5 + Visual Paradigm đã áp dụng |
| :-: | :--- | :--- | :--- |
| 1 | Hiển thị biểu tượng vòng tròn màu `(C)` / `(I)` của PlantUML trên toàn bộ **96 VOPC (UCD)** và **7 Class Diagrams (SSD)** | Không thuộc chuẩn UML 2.5; lệch Visual Paradigm | Thêm **`hide circle`** + **`skinparam classAttributeIconSize 0`** + **`skinparam hideEmptyMembers false`** (hiển thị hộp lớp 3 ngăn chuẩn Visual Paradigm và tầm nhìn `+`, `-`, `#`, `~`). |
| 2 | Lặp hộp đối tượng dưới chân đường đời (*footbox*) trên toàn bộ **95 Sequence (UCD)** và **23 Sequence (SSD)** | Không chuẩn UML 2.5; khác `DM-Dynamic-UML25` | Thêm **`hide footbox`** cho 100% Sequence Diagrams. |
| 3 | Màu sắc mặc định đỏ tía (`#A80036`) của PlantUML, bo góc tròn (`roundcorner 6`) và hộp xám/vàng không đồng bộ với `Thiết kế kiến trúc` | Lệch phong cách Visual Paradigm của Nhóm 1 | Áp dụng **`roundcorner 0`**, **`shadowing false`**, viền/mũi tên xanh than **`#2C3E50` / `#37474F`**, bảng màu Visual Paradigm đồng bộ `DM-Dynamic-UML25`: Forms/Clients **`#FFF5B8`**, Controllers/Managers/Proxies/`*DB` **`#81D4FA`**, Entities/Interfaces **`#B3E5FC`**, Spring/Framework **`#E1F5FE`**, Workers/Adapters/ClamAV **`#E0F2F1`**, DB/Storage **`#CFD8DC`**, External APIs **`#ECEFF1`**, Notes **`#FFFDE7`** viền `#C5B358`. |
| 4 | Dùng `actor ":UniversityAPI"`, `actor ":FacultyAPI"`, `actor ":MailServer"`, `actor ":ClamAV"`, `actor ":FileStorage"` trên **06 Sequence Diagrams của SSD** | Sai ngữ nghĩa UML 2.5 (hệ thống/kho dữ liệu mang dấu `:` không vẽ hình người) | Chuyển sang **`participant`** chuẩn UML 2.5 kèm mã màu phân loại (`#ECEFF1`, `#E0F2F1`, `#CFD8DC`) khớp 100% `DM-Dynamic-UML25`. |
| 5 | Dùng stereotype phụ thuộc không chuẩn UML 2.5 (`<<creates/populates>>`, `<<realizes>>`, `<<uses>>`) trong SSD | Lệch từ khóa chuẩn UML 2.5 | Chuẩn hóa về từ khóa UML 2.5 chuẩn: **`<<create>>`**, **`<<realize>>`**, **`<<use>>`**. |
| 6 | Trả ngoại lệ dạng mã nguồn Java (`--> : throw FooException`) và lặp tiêu đề `title Hình ...` bên trong ảnh khi Word đã có chú thích ngay dưới hình | Thiếu nhất quán UML 2.5 & lặp caption | Chuẩn hóa thành thông điệp trả về chuẩn UML 2.5 **`<<exception>> FooException`**; bỏ `title` nội ảnh để khớp Visual Paradigm export và giữ nguyên chú thích đánh số trong `.docx`. |
| 7 | Tỉ lệ khung ảnh (`wp:extent` / `a:ext`) khi thay ảnh mới có kích thước khác ảnh cũ trong `.docx` | Nguy cơ méo hình trong Word/Google Docs | Tính lại `cx`/`cy` tự động từ kích thước pixel 180 DPI thực tế của từng PNG (giới hạn `6.35" × 8.2"`), bảo đảm 0 hình bị co giãn sai tỉ lệ. |

---

## 2. Kết quả Kiểm chứng Tự động & Cập nhật Google Drive

- **UCD (`192/192` sơ đồ):** `192/192` file `.puml` biên dịch thành công (0 lỗi cú pháp, kích thước PNG từ `59 KB` đến `1.09 MB`); thay thế đủ `192/192` ảnh và cập nhật `192/192` `wp:extent` trong `Thiết kế ca sử dụng (Bản mẫu hoàn chỉnh 19 UC - 192 sơ đồ).docx`.
- **SSD (`36/36` sơ đồ):** `36/36` file `.puml` biên dịch thành công (0 lỗi cú pháp, kích thước PNG từ `60 KB` đến `536 KB`, đã sửa luôn màu lollipop `InterfaceBorderColor #2C3E50`); thay thế đủ `36/36` ảnh và cập nhật `36/36` `wp:extent` trong `Thiết kế hệ thống con (Bản mẫu hoàn chỉnh 6 Subsystems - 36 sơ đồ).docx`.
- **Tài liệu mới tạo & upload đồng bộ trong thư mục `Thiết kế chi tiết` (`1WFOeE6V-tmpTmN2bVXh34I8cNimetNL-`):**
  - `Thiết kế lớp (Bản mẫu hoàn chỉnh - Class Design).docx` — Drive ID: `1nMF9c9P6HuRT_wlqMry4BsGTxAyikTak` (`16 sơ đồ UML 2.5` + `diagrams-class-design-16-png-and-puml.zip`: `1U3QHPOE-Qj9_iUOonjqdXiqVX38an9W8`) → xem **`14-CLASS-DESIGN-TEMPLATE-AND-SPEC.md`**.
  - `Thiết kế cơ sở dữ liệu (Bản mẫu hoàn chỉnh - Database Design).docx` — Drive ID: `15rVMAO9H2g2QbJ5Ctu8OvgQz8-fTp0mE` (`5 ERD` + `V1__init_nckh_schema.sql` + `diagrams-database-design-5-erd-and-sql.zip`: `1bj141y2U-MsTtJ0OwO2YwkKQFqXbMxjM`) → xem **`15-DATABASE-DESIGN-TEMPLATE-AND-SPEC.md`**.
  - `Kế hoạch chi tiết cài đặt Demo (Hệ thống Quản lý Sinh viên NCKH).docx` — Drive ID: `14c4cJSEPKqqvmIizYEZ7gcgBhcn0RWYG` (`3 sơ đồ` + `diagrams-demo-plan-3-png-and-puml.zip`: `1e-O_8Sk6g3_uGz6tDuo5NDq7C0r_MRcl`) → xem **`16-DEMO-IMPLEMENTATION-PLAN.md`**.
