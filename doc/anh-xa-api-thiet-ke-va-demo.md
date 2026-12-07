# Ánh xạ API trên biểu đồ thiết kế với API của demo

Bảng đối chiếu các thao tác HTTP ở hình 4a và 5a của UC 2.5, 2.9, 2.16 và 2.18 với Spring controller và luồng giao diện của `nckh-demo`. Khi trình bày biểu đồ, dùng cột **Biểu đồ thiết kế**. Khi minh họa bằng trình duyệt hoặc gọi API, dùng cột **Demo**.

| UC và thao tác | Biểu đồ thiết kế | Demo | Khác biệt cần nêu khi bảo vệ |
| --- | --- | --- | --- |
| 2.5 · Mở biểu mẫu nộp báo cáo | `GET /api/topics/{topicId}/reports/context` | `GET /api/v1/workspaces/{id}` | Tab **Báo cáo** lấy hạn nộp, danh sách báo cáo theo đề tài và cờ `submissionsOpen` từ phản hồi workspace. Demo kiểm tra lại cửa sổ nộp khi xử lý `POST`. `GET /api/v1/reports/groups` dùng ở màn **Đề tài của tôi** trước khi mở workspace. |
| 2.5 · Nộp báo cáo | `POST /api/topics/{topicId}/reports` | `POST /api/v1/reports/topics/{topic}` | Biểu đồ trả `201` kèm `ProgressReportDTO`. Demo nhận hai phần multipart `data` và `file`, trả `200` kèm `{"id": "…"}`. Giao diện gửi `Idempotency-Key`; controller chấp nhận request có hoặc không có header này. |
| 2.9 · Xem danh sách báo cáo | `GET /api/topics/{topicId}/reports` | `GET /api/v1/reports/tracking` tại màn **Theo dõi báo cáo** | Biểu đồ lấy báo cáo theo một đề tài. Route `tracking` trả báo cáo của các đề tài do giảng viên đang đăng nhập hướng dẫn. Khi mở riêng một đề tài, tab **Báo cáo** lấy danh sách theo đề tài từ `GET /api/v1/workspaces/{id}`. |
| 2.9 · Tải tệp báo cáo | `GET /api/reports/{reportId}/files/{fileId}` | `GET /api/v1/reports/{id}/files/{file}` | Cả hai trả tệp khi người gọi có quyền. Demo cho phép giảng viên hướng dẫn hoặc sinh viên là thành viên của đề tài tải tệp. |
| 2.9 · Chấm điểm quá trình | `PUT /api/reports/{reportId}/evaluation` | `PUT /api/v1/reports/{id}/evaluation` | Demo gửi `score` và `comment`. Biểu đồ trả `200` kèm `ProgressReportDTO`. Demo trả `200` với thân phản hồi rỗng. |
| 2.9 · Nhắc nộp quá hạn | `POST /api/topics/{topicId}/reports/remind` | `POST /api/v1/reports/topics/{topic}/remind` | Biểu đồ trả `204`. Demo trả `200` với thân phản hồi rỗng. |
| 2.16 · Xem ghi chú và khung giờ rảnh | `GET /api/lecturers/{lecturerId}/schedule-note` | `GET /api/v1/appointments/schedule-note/{lecturer}` | Cả hai trả `200` với dữ liệu lịch rảnh. Demo kiểm tra giảng viên có hướng dẫn sinh viên đang gọi. |
| 2.16 · Đặt lịch | `POST /api/appointments` | `POST /api/v1/appointments` | Biểu đồ trả `201` kèm `AppointmentDTO`. Demo trả `200` kèm `{"id": "…"}`. |
| 2.18 · Xem danh sách lịch hẹn | `GET /api/appointments/pending` | `GET /api/v1/appointments/supervision` | Biểu đồ chỉ truy vấn yêu cầu `PENDING`. Demo trả tối đa 100 lịch của giảng viên, gồm nhiều trạng thái và sắp xếp theo giờ bắt đầu giảm dần. |
| 2.18 · Xác nhận lịch | `POST /api/appointments/{id}/confirm` | `POST /api/v1/appointments/{id}/confirm` | Giảng viên xác nhận, không cần gửi lý do. Biểu đồ trả `200` kèm `AppointmentDTO`. Demo trả `200` với thân phản hồi rỗng. |
| 2.18 · Từ chối lịch | `POST /api/appointments/{id}/reject` | `POST /api/v1/appointments/{id}/reject` | Giảng viên gửi `{"reason": "…"}`. Biểu đồ trả `200` kèm `AppointmentDTO`. Demo trả `200` với thân phản hồi rỗng. |
| 2.18 · Hủy lịch | `POST /api/appointments/{id}/cancel` | `POST /api/v1/appointments/{id}/cancel` | Biểu đồ minh họa giảng viên hủy. Demo cho phép giảng viên hoặc sinh viên của lịch hẹn đã xác nhận hủy trước giờ bắt đầu. Request gửi `{"reason": "…"}`. Demo trả `200` với thân phản hồi rỗng, còn biểu đồ trả `200` kèm `AppointmentDTO`. |

Hình 2.18.5a viết gộp ba thao tác xử lý lịch thành `POST /api/appointments/{id}/{action}`. Demo cũng dùng một handler cho cả ba, tại `POST /api/v1/appointments/{id}/{action}`.

Đối chiếu theo [Baseline Log 17, mục 4.16–4.19](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md), [ProgressReportApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/ProgressReportApiController.java), [ResearchWorkspaceApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/ResearchWorkspaceApiController.java), [AppointmentApiController](../nckh-demo/src/main/java/vn/edu/vnu/uet/nckh/api/controller/AppointmentApiController.java) và [các API tải dữ liệu của giao diện](../nckh-demo/src/main/resources/static/js/app.js).
