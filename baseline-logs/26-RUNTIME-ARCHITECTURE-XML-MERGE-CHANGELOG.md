# Baseline Log 26 — Gộp bộ XML Bài 9 (Kiến trúc thực thi) thành 01 tệp Visual Paradigm duy nhất

- **Thời điểm thực hiện:** `2026-12-23 23:59 UTC+7`
- **Phạm vi:** Gộp toàn bộ `21` tệp XML từng sơ đồ của Bài 9 (`Bai 9 - Kien truc thuc thi/` trong `Kien-truc-Nhom-1-XML-v2.1.zip`, Drive ID `1elCbpeiZXaxrDicraB6Q4iSZiUReCHjC`) thành **01 tệp Visual Paradigm 16.1 Traditional XML duy nhất** để import và chỉnh sửa thuận tiện.

## 1. Tóm tắt thay đổi kỹ thuật

- **Cấp phát lại toàn bộ định danh (ID) 16 ký tự không trùng lặp:**
  - Trong `21` tệp gốc có `126` ID dạng `ARC...` bị trùng chéo giữa các tệp (ví dụ `RT_2_04.xml` trùng ID với `RT_3_1_1.xml`).
  - Toàn bộ định danh được ánh xạ lại sang chuỗi 16 ký tự duy nhất `B900000000000001` → `B90000000000048C` (`1.164` ID định nghĩa, `0` trùng lặp, `0` mã `ARC` còn sót).
- **Khử trùng lặp `Stereotype` và hợp nhất `ModelRelationshipContainer`:**
  - Gom `92` bản ghi `Stereotype` lặp thành đúng `08` stereotype chuẩn dùng chung (`Interface`, `Persistence`, `boundary`, `control`, `external system`, `process`, `subsystem proxy`, `thread`, `baseType="Class"`).
  - Hợp nhất `21` khối `ModelRelationshipContainer[@name="relationships"]` thành **01 khối duy nhất** gồm `Dependency` (`83` quan hệ) và `Association` (`93` quan hệ).
- **Cô lập mô hình lớp theo từng sơ đồ:**
  - Mỗi sơ đồ (`RT_2_01`..`RT_2_19`, `RT_3_1_1`, `RT_3_1_2`) được nhóm các lớp vào một `<Model modelType="Model" name="<TenSoDo>">` riêng trong `<Models>`, tránh lẫn lớp trùng tên giữa các lát cắt và giúp sửa một hình không ảnh hưởng các hình khác.
  - Đặt `showOwnerOption="0"` (cùng `showOwner="false"` sẵn có) trên toàn bộ `Class` `Shape` để Visual Paradigm không tự hiển thị nhãn `(from RT_...)` kể cả khi import vào dự án đang bật `defaultShowOwner="true"`.

## 2. Tệp đầu ra & Kiểm kê xuất bản

| Tệp | Đường dẫn GitHub / Drive | Drive ID | Kích thước | `SHA-256` |
| :--- | :--- | :--- | ---: | :--- |
| **`Bai_9_Kien_truc_thuc_thi.xml`** | `docs/kien-truc-thuc-thi/Bai_9_Kien_truc_thuc_thi.xml` & Drive `Thiết kế kiến trúc` (`1H4vd_T3erZU_Dc7h0-4Fq-0Hkn3Y8OLy`) | `1m70dLTXlhMDLUnL2CO6FBW_ViTg509A4` | `1.877.984 bytes` | `593b8ab713a8c9859cf7255ce022e7bc996f79d13cb8c5953673a2f9045e6f8c` |

## 3. Ảnh hưởng vận hành & Kết quả kiểm chứng

- **Ảnh hưởng:** Không thay đổi `Kien-truc-Nhom-1-XML-v2.1.zip` gốc trên Drive; bổ sung tệp `Bai_9_Kien_truc_thuc_thi.xml` trực tiếp trong thư mục `Thiết kế kiến trúc` để người dùng import 1 lần (`File → Import → XML...`) trong Visual Paradigm 16.1.
- **Lưu ý phạm vi:** Gồm đầy đủ `21/21` tệp XML có trong `Bai 9 - Kien truc thuc thi/` (`RT_2_01`–`RT_2_19`, `RT_3_1_1`, `RT_3_1_2`). Các `Hình 3.3.1`–`3.3.4` trong tài liệu Word/Docs không có tệp XML nguồn trong gói `Kien-truc-Nhom-1-XML-v2.1.zip`.
- **Kết quả kiểm chứng tự động:**
  - `21/21` `ClassDiagram` bảo toàn 100% số lượng và tọa độ/kích thước hình (`167` `Class` `Shape`, `239` `TextBox` `Shape`, `93` `Association` `Connector`, `83` `Dependency` `Connector`).
  - `1.164` ID định nghĩa duy nhất (16 ký tự chữ-số), `0` trùng lặp, `0` ID `ARC` tồn dư.
  - `3.142/3.142` tham chiếu ID (`Shape@model`, `Connector@model/from/to`, `DiagramElementRef`, `ModelRef`, `RelationshipRef`) hợp lệ, không có tham chiếu treo hay nối chéo giữa hai sơ đồ.
