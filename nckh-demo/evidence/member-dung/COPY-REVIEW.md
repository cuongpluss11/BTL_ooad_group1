# Rà soát câu chữ VI/EN — Vũ Việt Dũng

Đã đối chiếu sáu mô-đun giao diện trong phân công với từ điển tiếng Anh. Bảng dưới dành cho bước tích hợp của nhóm. Các dòng tham chiếu là của commit `b984fc9`.

| Tệp & dòng | Câu hiện tại | Đề xuất VI | Đề xuất EN | Ghi chú |
| --- | --- | --- | --- | --- |
| RegistrationShiftManagementForm.js:116 | Chốt các nhóm đủ điều kiện và tạo tác vụ đồng bộ sang Khoa? | Đóng ca, chốt các nhóm đủ số sinh viên và gửi danh sách sang Khoa? | Close registration and send the list of groups with enough students to the faculty? | Nêu hệ quả trước khi quản trị viên xác nhận. |
| TopicProposalForm.js:36 | Chỉ tiêu | Số sinh viên tối đa | Maximum number of students | Trường số nguyên từ 1 đến 5. |
| TopicSupervisionForm.js:35 | Cập nhật bổ sung | Sửa thông tin bổ sung | Edit additional details | Nút trên thẻ đề tài đã khóa. Nếu đổi, cập nhật bộ chọn theo tên nút trong UI-10. |
| TopicApprovalForm.js:56 | Đề tài được công bố và các trường cốt lõi của giảng viên sẽ khóa. | Sau khi duyệt, đề tài sẽ được công bố. Giảng viên sẽ không thể sửa tên, mục tiêu và số sinh viên tối đa. | Once approved, the topic will be published. The lecturer can no longer edit its title, objectives or maximum number of students. | Làm rõ hệ quả của thao tác duyệt. |
| ApplicantApprovalForm.js:58 | Hủy phân công sinh viên | Hủy phân công sinh viên khỏi đề tài | Remove student from this topic | Tiêu đề hộp thoại ở UI-11. |
| topicDisplay.js:24–28 | {số đã duyệt}/{chỉ tiêu} sinh viên | Đã duyệt {đã duyệt}/{tối đa} sinh viên | Students approved: {approved}/{capacity} | Dùng mẫu dịch riêng cho toàn cụm trên thẻ để số đếm có nghĩa rõ ràng. |
