# UC 3.21 · Lên lịch trình các đợt NCKH

| | |
| :--- | :--- |
| Tác nhân | Trưởng khoa |
| Phạm vi | Ca sử dụng lõi, thiết kế 2.13 |
| Màn hình | `#periods` |
| Tài khoản mẫu | `dean01` |

## Mô tả

Trưởng khoa công bố đợt nghiên cứu với tám mốc thời gian. Hệ thống dựa vào các mốc này để tự mở và đóng từng giai đoạn.

## Giao diện

![Lịch của đợt hiện hành.](hinh/uc-3-21-lich-dot.png)

*Lịch của đợt hiện hành.*

![Biểu mẫu công bố đợt.](hinh/uc-3-21-cong-bo-dot.png)

*Biểu mẫu công bố đợt.*

## Luồng chính

1. Mở Lịch và công bố đợt, bấm Công bố đợt.
2. Nhập tên đợt, năm học và các mốc.
3. Bấm Công bố. Hệ thống tạo các việc chạy nền và thông báo tới sinh viên, giảng viên.

## Quy tắc và trường hợp ngoại lệ

- Các mốc phải tăng dần, sai thứ tự trả 422.
- Hạn đề xuất phải ở tương lai.
- Thành viên của đợt trước vẫn mở được trang đề tài cũ.

## Cài đặt

- Giao diện: [PeriodScheduleForm.js](../../nckh-demo/src/main/resources/static/js/forms/PeriodScheduleForm.js)
- Xử lý nghiệp vụ: [ScheduleAndCouncilManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ScheduleAndCouncilManager.java)
- API:
  - `GET /api/v1/periods`
  - `GET /api/v1/periods/current`
  - `POST /api/v1/periods`

## Kiểm thử

Nhóm `current period` đạt. `BG-02`: đợt chuyển giai đoạn sau 1,71 s kể từ mốc.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.20](UC-3.20-phuc-khao.md) · [Tiếp: UC 3.22](UC-3.22-phan-cong-hoi-dong.md)
