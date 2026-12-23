# UC 3.11 · Đề xuất đề tài nghiên cứu

| | |
| :--- | :--- |
| Tác nhân | Giảng viên |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.7 |
| Màn hình | `#supervision` |
| Tài khoản mẫu | `gv01` |

## Mô tả

Giảng viên gửi đề tài mới vào đợt đang nhận đề xuất. Đề tài chờ hội đồng khoa duyệt trước khi công khai.

## Giao diện

![Biểu mẫu đề xuất với tiêu chí tuyển chọn, GPA và năm học.](hinh/uc-3-11-de-xuat.png)

*Biểu mẫu đề xuất với tiêu chí tuyển chọn, GPA và năm học.*

## Luồng chính

1. Mở Đề tài hướng dẫn, bấm Đề xuất đề tài.
2. Chọn đợt, nhập tên, lĩnh vực, số sinh viên, mô tả và mục tiêu.
3. Nhập tiêu chí tuyển chọn, GPA tối thiểu, năm học, sản phẩm dự kiến. Có thể kèm tệp.
4. Gửi. Đề tài ở trạng thái Chờ phê duyệt, hội đồng khoa nhận thông báo.

## Quy tắc và trường hợp ngoại lệ

- Chỉ gửi được khi đợt đang mở đề xuất.
- Số sinh viên từ 1 đến 5.
- Bắt buộc có GPA tối thiểu và ít nhất một năm học.

## Cài đặt

- Giao diện: [TopicProposalForm.js](../../nckh-demo/src/main/resources/static/js/forms/TopicProposalForm.js)
- Xử lý nghiệp vụ: [TopicCatalogManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicCatalogManager.java)
- API:
  - `POST /api/v1/topics`

## Kiểm thử

`DS-03` đạt.

## Hạn chế

- Đặc tả nêu hỗ trợ định dạng LaTeX/Beamer. Bản demo chỉ nhận văn bản thường và tệp đính kèm.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.10](UC-3.10-khieu-nai-diem.md) · [Tiếp: UC 3.12](UC-3.12-phe-duyet-sinh-vien.md)
