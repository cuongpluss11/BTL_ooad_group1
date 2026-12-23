# UC 3.2 · Tra cứu đề tài

| | |
| :--- | :--- |
| Tác nhân | Mọi người dùng, kể cả khách |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.2 |
| Màn hình | `#topics`, `#topic/<mã>` |
| Tài khoản mẫu | Khách |

## Mô tả

Tìm và xem đề tài đã được duyệt mà không cần đăng nhập. Người dùng lọc theo từ khóa, lĩnh vực, đợt và trạng thái. Đây cũng là phần cài đặt quan hệ mở rộng Lọc đề tài.

## Giao diện

![Danh sách đề tài và bộ lọc.](hinh/uc-3-02-tra-cuu.png)

*Danh sách đề tài và bộ lọc.*

![Trang chi tiết: giảng viên, đợt, trạng thái, số sinh viên đã duyệt và mục tiêu.](hinh/uc-3-02-chi-tiet.png)

*Trang chi tiết: giảng viên, đợt, trạng thái, số sinh viên đã duyệt và mục tiêu.*

## Luồng chính

1. Mở Tra cứu đề tài.
2. Nhập điều kiện lọc, bấm Tìm kiếm.
3. Chọn một đề tài để xem chi tiết.
4. Sinh viên bấm Đăng ký đề tài để chuyển sang UC 3.6.

## Quy tắc và trường hợp ngoại lệ

- Đề tài đang chờ duyệt hoặc bị từ chối không xuất hiện với khách và sinh viên.
- Kết quả chia trang; trang không có dữ liệu trả danh sách rỗng.

## Cài đặt

- Giao diện: [TopicSearchForm.js](../../nckh-demo/src/main/resources/static/js/forms/TopicSearchForm.js)
- Xử lý nghiệp vụ: [TopicCatalogManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/TopicCatalogManager.java)
- API:
  - `GET /api/v1/topics`
  - `GET /api/v1/topics/{id}`
  - `GET /api/v1/topics/{id}/files/{file}`

## Kiểm thử

Bước khởi tạo của `check-demo.py` đạt. P95 tìm kiếm 1.327 ms khi 150 người dùng truy cập qua Internet (`LT-02`), dưới ngưỡng 2 s. `UI-06` chưa kiểm phân trang trên giao diện.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.1](UC-3.01-dang-nhap.md) · [Tiếp: UC 3.3](UC-3.03-xem-thong-bao.md)
