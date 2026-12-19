# Việc cần báo lại cho nhóm (19/12/2026)

Trạng thái đọc từ Google Docs "Thiết kế ca sử dụng" ngày 19/12/2026. Phân công theo `PHAN-CHIA-CONG-VIEC-THIET-KE-CA-SU-DUNG.md`.

## Cả nhóm

- `SecurityFilterChain.doFilterInternal(request, response, chain)` dùng chung cho mọi UC. Ai vẽ lời gọi này với tham số khác thì sửa cho khớp.
- Bảng cơ chế của UC 2.5, 2.9, 2.16, 2.18 nay dùng đúng tên trong tài liệu cơ chế thiết kế: "Quản lý giao dịch và đồng thời", "Bảo mật", "Bảo mật tệp đính kèm", "Giao tiếp", "Tiến trình chạy ngầm". Mục 2.3, 2.4, 2.8 còn tên cũ thì nên đổi theo.

## Cường

- Danh sách lớp, thao tác, phần đối chiếu Hình 3.1 và tin nhắn mẫu: `LOP-THAO-TAC-UC-2.5-2.9-2.16-2.18.md`.
- Mục 3.2 có hình nhưng chưa có chữ. Chưa thấy Bảng 3.1 đến 3.3.
- Hình 2.8.2b: chú thích nằm cùng dòng với ảnh.
- Mục 2.4: có một ảnh đang mang kiểu tiêu đề (heading), làm mục lục dễ bị lẫn.
- Tên thao tác trên VOPC mới khác `BAN-GIAO-LOP-PHUONG-THUC-UC-2.5-2.9-2.16-2.18.md`; dùng danh sách mới.

## Lâm

- Docs mới có tiêu đề 2.1, chưa có nội dung. Chưa có mục 2.2, 2.7, 2.17.

## Duy Anh

- Chưa có mục 2.6, 2.10, 2.11, 2.12.

## Dũng

- Chưa có mục 2.13, 2.14, 2.15, 2.19.

## Lực tự làm: trả lời bình luận của Cường trên Docs

Các bình luận này gắn vào bản cũ của mục, chỗ gắn không còn trong văn bản. Câu trả lời gợi ý, đọc lại trước khi gửi:

| Bình luận | Trả lời gợi ý |
| --- | --- |
| "giao tác là gì? ... ứng với cơ chế nào" | Đã đổi thành "Quản lý giao dịch và đồng thời" theo mục 2.4.3 tài liệu cơ chế. |
| Gửi file trùng, bên cơ chế không nói | Bảng 2.4.3 tài liệu cơ chế, dòng "Đăng ký, nộp báo cáo": idempotency key theo thao tác kết hợp UNIQUE, gửi lại cùng khóa trả kết quả cũ. |
| Giải thích kỹ lớp trong security client | Mục 2.4.1 tài liệu cơ chế: WebSecurity là vai trò đại diện cho `SecurityFilterChain`, kiểm tra phiên và quản lý `SecurityContext`. |
| "ko cần viết void" | Nhãn trả về trên biểu đồ tuần tự mới không còn `void`. |
| "chú ý bỏ các stereotype" | Chưa trả lời được: nhãn trả về lỗi trên biểu đồ tuần tự vẫn ghi `<<exception>>`. Hỏi Cường có cần bỏ không. |
| "cập nhật theo biểu đồ động", "cả cái này nữa", "thêm 3 cái này để làm gì", mũi tên reply cuối | Không còn biết chỗ được gắn. Mở bình luận trên Docs để xem, hoặc hỏi lại Cường. |
