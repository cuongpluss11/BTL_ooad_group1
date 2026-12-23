# Rà soát câu chữ VI/EN (Đã áp dụng trên nhánh `test/cuong`)

| Tệp và dòng | VI trước khi sửa | VI đã sửa | EN tương ứng (`messages-en.js`) | Ghi chú |
|---|---|---|---|---|
| `views/GuestLandingView.js:14` | Tìm đề tài, theo dõi lịch nghiên cứu và làm việc cùng nhóm hướng dẫn tại UET. | *(giữ nguyên)* | Browse topics, track research dates, and work with your research group at UET. | Thay `"Explore..."` ở bản EN. |
| `views/GuestLandingView.js:32` | Sử dụng tài khoản demo của hệ thống. | Đăng nhập bằng tài khoản được cấp. | Sign in with your assigned account. | Bỏ chữ `"demo"` ở trang khách. |
| `forms/SignInForm.js:15` | Tài khoản mẫu | *(giữ nguyên)* | Sample accounts | Sửa bản EN từ `"Demo account"`. |
| `forms/SignInForm.js:28` | Chọn tài khoản demo | Chọn tài khoản mẫu | Choose a sample account | Nhất quán với nhãn của trường. |
| `forms/SignInForm.js:44` | Tài khoản trình diễn | Tài khoản mẫu | Sample accounts | Cập nhật bước `UI-01` theo nhãn mới. |
| `forms/PeriodScheduleForm.js:26,56` | Mở cửa sổ đăng ký / Mở đăng ký | Bắt đầu đăng ký | Registration opens | Đồng nhất nhãn giữa bảng mốc và form. |
| `forms/PeriodScheduleForm.js:27,57` | Hạn cửa sổ đăng ký / Kết thúc đăng ký | Hạn đăng ký | Registration deadline | Đồng nhất nhãn giữa bảng mốc và form. |
| `app.js:472` | Hãy đăng nhập với vai trò phù hợp để sử dụng chức năng này. | Đăng nhập bằng tài khoản có vai trò phù hợp để sử dụng chức năng này. | Sign in with an account that has the required role to use this feature. | Bỏ câu mở đầu `"Hãy..."`. |
| `forms/TopicSearchForm.js:85` | Cảnh báo hết chỉ tiêu | Đề tài đã đủ chỉ tiêu | Topic at capacity | Nhãn gọn, trực diện hơn. |
| `forms/TopicSearchForm.js:87` | Đề tài đã đủ số lượng sinh viên đăng ký và tạm ngừng nhận thêm hồ sơ mới. | Đề tài đã nhận đủ sinh viên, tạm ngừng nhận đăng ký mới. | This topic has reached its student quota and is no longer accepting applications. | Cắt từ thừa. |
