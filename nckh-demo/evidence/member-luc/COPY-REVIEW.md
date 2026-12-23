# Rà soát câu chữ VI/EN của Lực

Phạm vi: 10 tệp được giao trong [bảng phân công](https://github.com/cuongpluss11/BTL_ooad_group1/blob/1bb987f861cea46170cd112f475256fc49f5fa2b/docs/PHAN-CHIA-CONG-VIEC-KIEM-THU.md), đối chiếu `messages-en.js` ở commit `c52e052`. Chưa sửa tệp giao diện nào.

| Tệp & dòng | Chuỗi VI hiện tại | Đề xuất VI mới | Đề xuất EN tương ứng (`messages-en.js`) | Ghi chú (có ảnh hưởng test không) |
| :--- | :--- | :--- | :--- | :--- |
| `views/NotificationView.js:172` | Đã đưa thông báo vào hàng đợi. | Đã gửi thông báo. | Announcement sent. | Bỏ thuật ngữ nội bộ "hàng đợi". Không ảnh hưởng test. |
| `views/NotificationView.js:179` | Soạn, gửi theo nhóm người dùng và thu hồi thông báo trên cổng nghiên cứu. | Gửi thông báo theo nhóm người dùng hoặc thu hồi thông báo đã gửi. | Send announcements to user groups or revoke sent ones. | Bỏ chuỗi ba động từ và cụm "trên cổng nghiên cứu". |
| `views/NotificationView.js:195` | Gỡ thông báo khỏi hộp thư web? | Thông báo sẽ biến khỏi hộp thư trên web. Email đã gửi không thu hồi được. | The announcement will disappear from web inboxes. Emails already sent cannot be recalled. | Hộp xác nhận nêu rõ hậu quả. |
| `views/NotificationView.js:84` | Bạn đã đọc tất cả thông báo hiện có. | Không có thông báo chưa đọc. | No unread notifications. | Bản EN hiện tại "You are all caught up." theo giọng chatbot. |
| `views/NotificationView.js:95` | Mở mục liên quan | Xem chi tiết | View details | Chuỗi này còn dùng ở `app.js` (tệp của Cường), cần sửa cùng lúc. |
| `views/ResearchWorkspaceView.js:55` | Mã đề tài sẽ xuất hiện trên thanh điều hướng sau khi giảng viên duyệt đăng ký. | Sau khi giảng viên duyệt đăng ký, đề tài sẽ hiện trong menu. | Your topic will appear in the menu once the supervisor approves your application. | "Thanh điều hướng" là từ kỹ thuật. |
| `views/ResearchWorkspaceView.js:119` | Giảng viên hướng dẫn · | Giảng viên hướng dẫn: | Supervisor: | Dùng dấu hai chấm cho nhãn đi trước giá trị. |
| `views/ResearchWorkspaceView.js:147` | Hạn nộp · | Hạn nộp: | Due: | Cùng lý do; chuỗi còn dùng ở `ReportAssignmentForm.js:109`. |
| `views/ResearchChatView.js:84` | Bản xem trước chỉ hiển thị phần nội dung đầu tiên. | Bản xem trước chỉ hiện phần đầu của tệp. | The preview shows only the first part of the file. | Câu VI bám sát chữ tiếng Anh; giữ nguyên bản EN. |
| `forms/AppointmentBookingForm.js:47` | Chọn nhóm nghiên cứu | Chọn đề tài | Select a topic | Danh sách chọn hiển thị tên đề tài. |
| `forms/AppointmentBookingForm.js:50` | Nhóm đề tài | Đề tài | Topic | Đi cùng dòng trên. |
| `forms/AppointmentBookingForm.js:62` | Chọn nhanh khung giờ rảnh của giảng viên | Khung giờ rảnh của giảng viên | Supervisor's available slots | Bỏ "Chọn nhanh". |
| `forms/AppointmentBookingForm.js:76` | Giảng viên chưa thêm khung giờ cố định, bạn có thể tự chọn ngày và giờ bên dưới. | Giảng viên chưa thêm khung giờ rảnh. Bạn tự chọn ngày giờ bên dưới. | No available slots have been added. Choose a date and time below. | Tách câu, dùng cùng từ "khung giờ rảnh" với các màn khác. |
| `forms/AppointmentBookingForm.js:81` | Giảng viên chưa công bố lịch rảnh. | Giảng viên chưa ghi chú lịch rảnh. | The supervisor has not added availability notes. | Câu cũ trùng ý với dòng khung giờ hiện ngay bên dưới. |
| `forms/AppointmentBookingForm.js:131` | Đặt hẹn với giảng viên hướng dẫn của nhóm, theo giờ Việt Nam. | Đặt lịch gặp giảng viên hướng dẫn. Giờ hiển thị là giờ Việt Nam. | Book a meeting with your supervisor. Times are shown in Vietnam time. | Giữ nguyên bản EN. |
| `forms/AppointmentManagementForm.js:35` | Lịch làm việc chung | Cập nhật lịch rảnh | Update Availability | Tiêu đề hộp thoại nên trùng với nút mở nó; khóa đã có sẵn bản EN. |
| `forms/AppointmentManagementForm.js:39` | Khung giờ rảnh theo ngày, giờ | Khung giờ rảnh | Available slots | Bỏ phần thừa. |
| `forms/AppointmentManagementForm.js:70` | Chưa có khung giờ rảnh theo ngày. | Chưa có khung giờ rảnh. | No available slots yet. | Bỏ phần thừa. |
| `forms/ReportAssignmentForm.js:39` | Đã tạo mục báo cáo. | Đã giao báo cáo. | Report assigned. | Khớp với nút "Giao báo cáo" vừa bấm. |
| `components/AppointmentTable.js:24` | Hủy lịch | Hủy lịch | Cancel appointment | Chỉ sửa bản EN: "Cancel" dễ hiểu nhầm là đóng hộp thoại. |

## Tệp không cần sửa

`forms/ReportSubmissionForm.js`, `forms/ReportTrackingForm.js` và `components/ReportTable.js` không lộ mã Enum hay thuật ngữ nội bộ.

## Câu giữ nguyên

- `views/NotificationView.js:133` "Bạn chưa có thông báo mới nào.": Log 17 mục 4.30 ghi câu này lấy theo đặc tả UC 3.3.
- Dấu gạch ngang trong khung giờ (`09:00 – 10:30`) là ký hiệu khoảng thời gian.
- Nhãn "Nộp trễ" nằm ở `ui.js`, ngoài phạm vi của Lực. Kịch bản UI-09 ghi "Trễ hạn"; nhóm nên chọn một cách gọi.
