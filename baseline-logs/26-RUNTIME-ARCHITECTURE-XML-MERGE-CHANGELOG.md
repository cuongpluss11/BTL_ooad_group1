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

## 4. Sửa nhãn đè lên đường liên kết ở 25 hình (24/12/2026 UTC+7)

- **Lý do:** nhãn (`HTTPS`, `JDBC (qua JPA)`, `invokes`, `qua interface`, bội số `1`...) nằm trên đường liên kết hoặc che mất một đoạn đường; ở 4 biểu đồ tuần tự nhãn đè lên đường sống và thanh kích hoạt.
- **XML:** `Bai_9_Kien_truc_thuc_thi.xml` đổi vị trí 83 nhãn liên kết và 3 nhãn bội số; đi lại đường `invokes`, `clamd`, `qua IFileSecurityAndStorageSystem` và dời `ClamAVProcess` ở `RT_2_03`; đi lại `invokes` ở `RT_3_1_2`; làm thẳng `Backup / Restore` ở `RT_3_1_1`. Không thêm, bớt phần tử hay quan hệ. Bản XML trên Drive chưa thay.
- **Ảnh:** 21 mô hình tiến trình vẽ bằng script theo tọa độ XML mới; Hình 3.3.1–3.3.4 không có XML nguồn nên vẽ lại theo hình cũ, giữ nguyên thông điệp và thứ tự. Chưa xuất từ Visual Paradigm.
- **Thay đổi trên Google Docs `Tài liệu mô tả kiến trúc thực thi`:** thay 25 hình, chữ và chú thích giữ nguyên; tài liệu từ 41 còn 40 trang.
- **Kiểm chứng:** script kiểm tra 25/25 hình không còn nhãn chạm đường; `0` định danh trùng; đọc lại Google Docs còn `27` ảnh; đã xem bản PDF.

| Tệp | SHA-256 |
| --- | --- |
| `docs/kien-truc-thuc-thi/Bai_9_Kien_truc_thuc_thi.xml` | `e2c92956a965862897bd4b4a1c391ca47de7a6e9fb31eb402626681f10f877f3` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_1.png` | `66e90e0499fe2cf2cdf3f25cbc87aa1413ff8bd9c81e37eaa6a3026d4c733ead` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_10.png` | `07574d839aab61bdcf50be93cc60d7b38e35aef84e774d68c1ef1e69aa8b5d81` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_11.png` | `1649b233e3ac10ebee076777cf1634f47424e7079ca010b2323f1e8c13bbe8f9` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_12.png` | `b690ac6e57c5ea424645d258ed2919a164268a9d55ee4bf06de89048ed3b5e89` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_13.png` | `9bb7360968fd1b4df6f6860b63a2aae29f6685d195fca9fffdafe30de7646079` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_14.png` | `e5337a96b137a009b3e48a3765d0afa1ae845aa6341e581adcfd9d84751ea6ad` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_15.png` | `cf6b477696d8cc4f297c16459a7e3b03e9fcb6089b0532b8d510f799e7658925` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_16.png` | `de0bc32ab43bed5c8f012ef7d16cfe22a18e1b0bc9c253b8124d0e86329e71ab` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_17.png` | `27505de53dfd6bbd7e204bcb9a27057cebfd59d17b2aeb47034a52590d2bf68b` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_18.png` | `780270b5d4bc60f35b432dca9101108a9683b3c2685b2696ad52976e57dd7afe` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_19.png` | `320e02b70e9779b8ae952247730cccfa419d4cb5b35c71a34c5ad64771b8e3b6` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_2.png` | `8c47d2e9c4ee16c9dc7b873f115355d25b725f955939fc351596a3e90b521694` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_3.png` | `51cf23ab02230d485291283685070ccc3e7dbfa3cbd7730653ff9963238f3b43` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_4.png` | `4c341052ca58e052c68a1fa893d87ae761aeb8ba8caac2425043ad579dbfd5a9` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_5.png` | `ca91c7c5f3cb30cbb1b28c920d768f975ec45581356ec19d066afbd866850385` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_6.png` | `02d220a0742ed57cbbf71f8b1f84cc9c9b537b9a7707ee5d3ea986a27fa82f0f` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_7.png` | `4d1904818da1bf849eadb338eea25d15655a1feba9575fa9914a7b803a1ab133` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_8.png` | `20e48f05678eecab118963eb583a95f5cbcd7315bde2db0188dc3cb0f191f3bf` |
| `docs/kien-truc-thuc-thi/images/Hinh_2_9.png` | `1f131d6c636a7aa638c17219179a7d8e42bc1caa4f608f6bbfd01cc74e6c8d1b` |
| `docs/kien-truc-thuc-thi/images/Hinh_3_1_1.png` | `d6702d0465bba007e81c3ec8bd59e407cbb2cfc07dac4459eb81338215848be7` |
| `docs/kien-truc-thuc-thi/images/Hinh_3_1_2.png` | `8c7b6c06c6145a31b4b4539c4b9567358b2ba8e272a29dc13fb844bbf49af827` |
| `docs/kien-truc-thuc-thi/images/Hinh_3_3_1.png` | `febde5b4c23a1b32ba26ed460147e40664618abfa8230ade9ef16e456dd3af3d` |
| `docs/kien-truc-thuc-thi/images/Hinh_3_3_2.png` | `e78d38ca19babb8a1564dd860ec550c6d22019790053c02bfdff8c42de485abe` |
| `docs/kien-truc-thuc-thi/images/Hinh_3_3_3.png` | `aae142f5132a310ab5fe0a9ce274fcffd599cf346edf4c30342f2b39dfcd8c16` |
| `docs/kien-truc-thuc-thi/images/Hinh_3_3_4.png` | `07bfce230de11982ab3c33d9f2943c1a92985e1ac4303e2a3a44346ba22f1f6a` |
