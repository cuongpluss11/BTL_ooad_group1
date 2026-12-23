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
  - Kho `cuongpluss11/assignment-03-nckh`:
    - `.agents/rules/verify-diagrams-against-xml.md`
- **Ảnh hưởng kỹ thuật / vận hành:**
  - Mọi phiên rà soát/kiểm chứng sơ đồ về sau sẽ ưu tiên trích xuất và kiểm chứng từ tệp `.xml` gốc thay vì đánh giá trực tiếp trên ảnh mẫu chưa xuất thủ công.
  - Không làm thay đổi mã nguồn, cấu hình, phụ thuộc hoặc migration của `nckh-demo`.
- **Kết quả kiểm chứng thực tế:**
  - Xác minh tệp `verify-diagrams-against-xml.md` tồn tại trên thư mục Google Drive `1LZz7nkGMOBc9pKzjTHFKkD3W0_xF5Hvo` với loại `text/markdown` và khớp nội dung/SHA-256 giữa ba bản cục bộ trên hai kho GitHub.

## 18/12/2026 00:47 (UTC+7) — Bổ sung quy tắc mũi tên Reply, Lời gọi Phản thân và Tương thích Sequence ↔ VOPC

- **Tóm tắt thay đổi:**
  - Thêm tệp quy tắc `sequence-reply-and-vopc-rules.md` (`trigger: always_on`) cấm viết tên phương thức trên mũi tên reply (`ActionTypeReturn`), bắt buộc tách thao tác xử lý trước khi trả về thành lời gọi phản thân (`ActionTypeCall`, `from == to`) và yêu cầu tương thích 1-1 giữa Sequence và VOPC (lớp, thao tác, chiều liên kết).
- **Danh sách tệp chính:**
  - Google Drive (`rules`, folder ID `1LZz7nkGMOBc9pKzjTHFKkD3W0_xF5Hvo`): `sequence-reply-and-vopc-rules.md`
    - Drive ID: `1L0ygzPzV1Bx1BVWNDl0EPhIKDFC3Sr-L`
    - `SHA-256`: `1c9ac86f529006d270f364c332c345bd40c1e82ac06230ac4fce626f3a7b7454`
  - Kho `cuongpluss11/BTL_ooad_group1`:
    - [`.agents/rules/sequence-reply-and-vopc-rules.md`](../.agents/rules/sequence-reply-and-vopc-rules.md)
  - Kho `cuongpluss11/assignment-03-nckh`:
    - `.agents/rules/sequence-reply-and-vopc-rules.md`
- **Ảnh hưởng kỹ thuật / vận hành:**
  - Áp dụng trực tiếp ngay trên toàn bộ 19 tệp XML UCD (`2.1.xml`–`2.19.xml`, xem Baseline Log 19 Mục 7) và mọi phiên rà soát/sinh sơ đồ Sequence về sau. Không làm thay đổi mã nguồn `nckh-demo`.
- **Kết quả kiểm chứng thực tế:**
  - Đã tải tệp lên Google Drive (`1L0ygzPzV1Bx1BVWNDl0EPhIKDFC3Sr-L`), khớp `SHA-256` giữa 3 bản cục bộ và kiểm chứng 0 mũi tên reply dạng phương thức trên 93/93 sơ đồ tuần tự UCD.

## 18/12/2026 00:58 (UTC+7) — Làm rõ quy định tác giả commit Git (`cuongpluss11` vs thành viên nhóm)

- **Tóm tắt thay đổi:**
  - Cấu hình `git config --global` và `--local` trên môi trường đám mây với `user.name = cuongpluss11`, `user.email = 24020052@vnu.edu.vn`.
  - Cập nhật rule `log-changes-to-github.md` (`SHA-256`: `14a265d77a3d13de9248689814ddc577568badf16ad8b54a7616613a1063ef74`): không dùng tác giả mặc định dạng bot/web như `Antigravity <noreply@github.com>`; dùng `cuongpluss11 <24020052@vnu.edu.vn>` khi `cuongpluss11` làm việc trên đám mây, còn các thành viên khác trong nhóm giữ đúng tên và email Git của chính họ.
- **Danh sách tệp chính:**
  - Kho `cuongpluss11/BTL_ooad_group1`:
    - [`.agents/rules/log-changes-to-github.md`](../.agents/rules/log-changes-to-github.md)
    - [`baseline-logs/22-PROJECT-RULES-CHANGELOG.md`](./22-PROJECT-RULES-CHANGELOG.md)
  - Kho `cuongpluss11/assignment-03-nckh`:
    - `.agents/rules/log-changes-to-github.md`
- **Ảnh hưởng kỹ thuật / vận hành:**
  - Đảm bảo lịch sử commit phản ánh đúng người thực hiện (`cuongpluss11` hoặc từng thành viên nhóm), tránh lẫn tác giả bot/web. Không làm thay đổi mã nguồn `nckh-demo`.
- **Kết quả kiểm chứng thực tế:**
  - Đã kiểm tra `git config --global --list` và push trực tiếp bằng tác giả `cuongpluss11 <24020052@vnu.edu.vn>` trên cả hai kho.

## 18/12/2026 08:52 (UTC+7) — Dọn dẹp cấu trúc kho GitHub: hợp nhất `.agent/rule` → `.agents/rules` và `doc` → `docs`

- **Tóm tắt thay đổi:**
  - **Hợp nhất thư mục quy tắc:** chuyển 04 tệp quy tắc chỉ có trong `.agent/rule/` (`always-reread-working-doc.md`, `gdocs-doc-formatting.md`, `humanizer.md`, `use-baseline-logs.md`) vào `.agents/rules/` (03 tệp còn lại trùng khớp 100% theo `diff -ru`), xóa hoàn toàn thư mục thừa `.agent/` → chỉ giữ duy nhất `.agents/rules/` gồm đủ 07 quy tắc.
  - **Hợp nhất thư mục tài liệu:** gộp toàn bộ nội dung `doc/` vào `docs/` theo nguyên tắc giữ bản mới/đầy đủ nhất không mất dữ liệu (giữ `docs/BAO-CAO-KY-THUAT-KIEN-TRUC-NCKH.md` 221 KB thay cho file chuyển hướng 142 B ở `doc/`; giữ các bản mới hơn từ `doc/` cho `PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md`, `java-spring-boot-va-rest-api-trong-bai-tap-lon.md`, `tai-lieu-bao-ve-thiet-ke-kien-truc.md` và `ucd-{2.5,2.9,2.16,2.18}/`; chuyển 03 tệp chỉ có ở `doc/` sang `docs/` và giữ nguyên `KICH-BAN-BAO-VE-KIEN-TRUC-15-PHUT.md`, `phan-tich-co-che-thiet-ke-on-bao-ve.md`, `hinh-kien-truc/`), xóa hoàn toàn thư mục thừa `doc/`.
  - **Chuẩn hóa liên kết và tệp cấu hình gốc:** cập nhật toàn bộ đường dẫn `../doc/`, `` `doc/ ``, `.agent/rule/` và 04 liên kết cứng `file://` cũ trong `baseline-logs/10a`–`10d`; bổ sung mẫu bỏ qua tệp rác/build vào `.gitignore` và cập nhật bảng chỉ dẫn thư mục trong `README.md`.
- **Ảnh hưởng kỹ thuật / vận hành:**
  - Không thay đổi mã nguồn Java, cấu hình Docker, phụ thuộc hay migration của `nckh-demo` (chỉ sửa 01 liên kết `../doc` → `../docs` trong `nckh-demo/README.md`).
- **Kết quả kiểm chứng thực tế:**
  - Quét toàn bộ tệp `.md` trên kho: **`0` liên kết cục bộ bị gãy** (`BROKEN LINKS = 0`).
  - Thư mục gốc chỉ còn 04 thư mục gọn rõ: `.agents/rules/`, `baseline-logs/`, `docs/`, `nckh-demo/`.

## 21/12/2026 16:15 (UTC+7) — Mở rộng quy chuẩn trình bày `gdocs-doc-formatting.md` áp dụng cho toàn bộ tài liệu dự án

- **Tóm tắt thay đổi:**
  - Chuyển `gdocs-doc-formatting.md` sang phạm vi áp dụng chung (`trigger: always_on`) cho **tất cả tài liệu Google Docs và Word** của Nhóm 1 (bỏ giới hạn gắn một Drive ID đơn lẻ).
  - Chốt quy cách văn bản thường: phông **Arial 13 pt**, căn đều hai bên (`JUSTIFIED`), thụt đầu dòng (`27 pt`); bổ sung quy tắc **in nghiêng toàn bộ tên lớp và tên phương thức/thao tác** xuất hiện trong văn bản thường (`NORMAL_TEXT`) ở các tài liệu chính thức; hệ thống `Heading 1`–`Heading 4` chuẩn Google Docs và kiến trúc phần mở đầu thống nhất cho tài liệu chính thức (`Bìa` → `Mục lục` → `Lịch sử sửa đổi` → `1. Giới thiệu` `1.1`–`1.4`).
  - Chốt quy chuẩn bảng biểu: viền đen (`#000000`), hàng tiêu đề tô nền **Light Cornflower Blue 2 (`#a4c2f4`)** in đậm căn giữa (`CENTER`), các hàng dữ liệu căn trái (`LEFT`).
  - Bổ sung **Mục 5 — Quy tắc đồng bộ văn bản mô tả với hình ảnh phía dưới**: bắt buộc mọi đoạn diễn giải sơ đồ khớp 1-1 với hình đặt ngay bên dưới và tệp `.xml` nguồn (số hiệu hình, lớp/Enum, thuộc tính, thao tác, bội số, trạng thái và chuyển tiếp).
- **Danh sách tệp chính:**
  - Google Drive (`rules`, folder ID `1LZz7nkGMOBc9pKzjTHFKkD3W0_xF5Hvo`): `gdocs-doc-formatting.md`
    - Drive ID: `1DOonDXhZ87AlbGPGIEpbx-IQOgZK4Ruz`
    - `SHA-256`: `9f8eafaa099f5066b29839bcaec2dd08a0da6e91d228eb37b694f7e18333abeb`
  - Kho `cuongpluss11/BTL_ooad_group1`: [`.agents/rules/gdocs-doc-formatting.md`](../.agents/rules/gdocs-doc-formatting.md)
  - Kho `cuongpluss11/assignment-03-nckh`: `.agents/rules/gdocs-doc-formatting.md`
- **Ảnh hưởng và kiểm chứng:** Áp dụng ngay trên bản chính thức v1.0 của `Thiết kế lớp ` (`12sXVWUuLEkAnjZTqqe4IuHxoJyHTul0RLDwQ_SVU4oo`) và xác minh `SHA-256` trùng khớp trên Drive cùng cả hai kho GitHub. Không sửa mã nguồn `nckh-demo`.



