# UC 3.23 · Tạo báo cáo đợt NCKH

| | |
| :--- | :--- |
| Tác nhân | Trưởng khoa |
| Phạm vi | Ca sử dụng bổ sung, chỉ có trong mô hình ca sử dụng |
| Màn hình | `#summary` |
| Tài khoản mẫu | `dean01` |

## Mô tả

Trưởng khoa xem số liệu của một đợt, xuất báo cáo ra tệp và chốt đợt khi mọi việc đã xong.

## Giao diện

![Số liệu, biểu đồ trạng thái đề tài và phần xuất báo cáo.](hinh/uc-3-23-tong-hop.png)

*Số liệu, biểu đồ trạng thái đề tài và phần xuất báo cáo.*

## Luồng chính

1. Mở Tổng hợp đợt NCKH, chọn đợt, bấm Xem tổng hợp.
2. Chọn số liệu cần đưa vào, chọn CSV hoặc JSON, bấm Xuất báo cáo.
3. Khi đợt đủ điều kiện, chốt đợt. Admin và giảng viên nhận thông báo.

## Quy tắc và trường hợp ngoại lệ

- Chỉ chốt được đợt đã công bố kết quả và không còn đơn phúc khảo mở (409).
- Mỗi lần xuất báo cáo hoặc chốt đợt đều được ghi nhật ký.

## Cài đặt

- Giao diện: [PeriodReportStatisticalView.js](../../nckh-demo/src/main/resources/static/js/views/PeriodReportStatisticalView.js)
- Xử lý nghiệp vụ: [ScheduleAndCouncilManager](../../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/service/ScheduleAndCouncilManager.java)
- API:
  - `GET /api/v1/periods/{id}/summary`
  - `GET /api/v1/periods/{id}/report`
  - `POST /api/v1/periods/{id}/summarize`

## Kiểm thử

Nhóm `UC 3.23` và `UI-17` đạt.

## Hạn chế

- Trong đặc tả, xuất báo cáo đồng thời chuyển trạng thái đợt. Bản demo tách thành hai thao tác.

---

[Danh sách ca sử dụng](README.md) · [Trước: UC 3.22](UC-3.22-phan-cong-hoi-dong.md) · [Tiếp: UC 3.24](UC-3.24-quan-ly-nguoi-dung.md)
