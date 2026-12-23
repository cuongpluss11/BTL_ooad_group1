# Rà soát câu chữ VI/EN của Tạ Duy Anh

Phạm vi: 08 tệp giao diện độc quyền (`views/EvaluationResultView.js`, `views/PeriodReportStatisticalView.js`, `forms/DefenseEvaluationForm.js`, `forms/AppealResolutionForm.js`, `forms/CouncilAssignmentForm.js`, `forms/SystemConfigAndErrorForm.js`, `forms/UserAccountManagementForm.js`, `components/EvaluationScoreForm.js`), đối chiếu bản dịch tiếng Anh trong `messages-en.js` tại commit `1459fb1`. Chưa sửa tệp nguồn nào ở Pha 1.

| Tệp & dòng | Chuỗi VI hiện tại | Đề xuất VI mới | Đề xuất EN tương ứng (`messages-en.js`) | Ghi chú (có ảnh hưởng test không) |
| :--- | :--- | :--- | :--- | :--- |
| `views/PeriodReportStatisticalView.js:130` | `"Chuyển đợt sang trạng thái Đã tổng hợp (SUMMARIZED)? Thao tác này không thể hoàn tác."` | `"Chốt tổng kết đợt nghiên cứu? Sau khi chốt sẽ không thể hoàn tác."` | `"Finalize this research period? This cannot be undone."` | Lẫn mã Enum `SUMMARIZED` ra giao diện người dùng cuối. Không ảnh hưởng test. |
| `views/PeriodReportStatisticalView.js:99` | `"Định dạng xuất file"` | `"Định dạng tệp"` | `"Export format"` | Thống nhất dùng `"tệp"` thay vì pha tiếng Anh `"file"`. Không ảnh hưởng test. |
| `views/PeriodReportStatisticalView.js:118` | `"Đang tải xuống báo cáo đợt NCKH."` | `"Đang tải xuống báo cáo tổng hợp đợt."` | `"Downloading research period report."` | Ngắn gọn, đồng bộ ngữ cảnh báo cáo tổng hợp. Không ảnh hưởng test. |
| `forms/SystemConfigAndErrorForm.js:54` | `"Quản lý các tham số động của hệ thống (lưu lịch sử kiểm toán khi thay đổi)."` | `"Điều chỉnh cấu hình vận hành. Mọi thay đổi đều được ghi nhật ký."` | `"Adjust operational settings. All changes are logged."` | Tránh ngôn ngữ đặc tả (`tham số động`, `lịch sử kiểm toán`) và bỏ ngoặc đơn rườm rà. Không ảnh hưởng test. |
| `forms/SystemConfigAndErrorForm.js:84` | `"Gửi phản ánh sự cố kỹ thuật (hỗ trợ cả người dùng chưa đăng nhập)."` | `"Gửi phản ánh sự cố kỹ thuật, kể cả khi chưa đăng nhập."` | `"Report a technical issue, even when not signed in."` | Bỏ ngoặc đơn, câu trực diện hơn. Không ảnh hưởng test. |
| `forms/SystemConfigAndErrorForm.js:118` (EN `messages-en.js:491`) | `"Tiếp nhận"` | `"Tiếp nhận"` *(giữ nguyên)* | `"Take over"` *(thay cho `"Take Ownership"`)* | `"Take Ownership"` mang văn phong doanh nghiệp cứng; `"Take over"` tự nhiên hơn trong hệ thống trường học. Không ảnh hưởng test. |
| `views/EvaluationResultView.js:112` | `"Bạn chưa có đề tài nghiên cứu nào để xem kết quả."` | `"Bạn chưa tham gia đề tài nào nên chưa có kết quả."` | `"You have not joined a research topic yet."` | Rõ nguyên nhân hơn với sinh viên. Không ảnh hưởng test. |

## Ghi nhận bổ sung

- Các tệp `forms/DefenseEvaluationForm.js`, `forms/AppealResolutionForm.js`, `forms/CouncilAssignmentForm.js`, `forms/UserAccountManagementForm.js` và `components/EvaluationScoreForm.js` câu chữ đã ngắn gọn, không dùng bộ ba liệt kê hay từ sáo rỗng (`mượt mà`, `toàn diện`, `tối ưu`, `vượt trội`, `liền mạch`, `linh hoạt`) và không dùng dấu gạch ngang dài (`—`, `–`) nối câu văn xuôi.
- Trên `forms/UserAccountManagementForm.js:126`–`152`, bảng `auditLabels` hiện còn thiếu nhãn tiếng Việt cho các thao tác phát sinh thực tế như `PERIOD_PUBLISHED`, `REPORT_SUBMITTED`, `FILE_UPLOADED`, `SHIFT_OPENED`, `PERIOD_PHASE_CHANGED`, `FILE_MISSING_AFTER_RESTORE`, `ATTACHMENT_INTEGRITY_FAILED` (hiện rơi về mã Enum thô `UPPER_SNAKE_CASE` khi hiển thị ở cột Thao tác). Pha 2 nên bổ sung nhãn tiếng Việt + bản dịch EN tương ứng trong `auditLabels` và `messages-en.js`.
- Không có chuỗi đề xuất nào nằm trong assertion của `scripts/check-demo.py`, `check-level3.py` hoặc `check-level4.py`.
