# Kiểm thử giao diện của Lực · 23/12/2026

Playwright điều khiển trình duyệt thật trên máy ảo GitHub Actions, stack `nckh-qa-luc` mới, mã ứng dụng `main` `c52e052`. Số liệu dưới đây lấy từ [lượt 3](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51131712433); [lượt 4](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51135565339) và [lượt 6](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51146958985) bổ sung các chỗ ghi rõ bên dưới. Lượt 5 không chạy được phần giao diện do cài trình duyệt quá giờ. Script: [`check-ui-luc.py`](../../scripts/check-ui-luc.py). Ảnh trong [`screenshots/`](screenshots/) chụp ở lượt 4 và đã được xem lại. Việc này phát hiện ba chỗ phép đo báo đạt sai (PDF thử rỗng, đo thu hồi quá sớm, bỏ sót nút bị ngắt chữ); lượt 6 đo lại bằng script đã sửa.

| Ca | Kết quả đo | Đánh giá |
|---|---|---|
| UI-04, 1440×900, 1366×768 | Mỗi khung 15 màn hình, 9 bảng. Không tràn ngang, hộp thoại căn giữa, nút không bị khuất hay đè nhau. | Đạt. |
| UI-04, 768×1024 | Không tràn ngang. Nút "Tải tệp" trong bảng báo cáo bị ngắt chữ thành 6 dòng (sinh viên) và 4 dòng (giảng viên), đo ở lượt 6. | Không đạt. Xem Lỗi 5. |
| UI-04, 390×844 | 7 trên 9 bảng cuộn trong khung. Trang **Báo cáo** của đề tài tràn ngang 173 px, nút "Nộp báo cáo" nằm ngoài khung nhìn, nút "Tải tệp" bị ngắt thành 6 dòng. | Không đạt. Xem Lỗi 1 và 5. |
| UI-05, luồng chính | Tra cứu, đăng nhập, tải tệp và nhận SSE chạy được trên Chrome 159, Edge 159, Firefox 162 và WebKit 27.2. SSE tới sau 210, 119, 161 và 410 ms. | Đạt. Chưa kiểm trên Safari thật; WebKit của Playwright chỉ gần với Safari. |
| UI-05, 0 lỗi đỏ trên Console | Chrome, Edge và WebKit có 1 lỗi 401 của `/api/v1/auth/me` khi mở trang lúc chưa đăng nhập. Firefox 0 lỗi. Không có lỗi nào khác. | Không đạt nếu hiểu tiêu chí theo đúng chữ. Xem Lỗi 2. |
| UI-09, lịch sử báo cáo | Nộp hai lần liên tiếp: "Lần nộp" tăng từ 5 lên 6, nhãn "Đúng hạn". Nộp sau hạn: lần 7, nhãn "Nộp trễ". | Đạt. Kịch bản ghi "Trễ hạn", giao diện ghi "Nộp trễ". |
| UI-09, thanh tiến độ | Trang đề tài không có phần tử nào. | Không đạt so với kịch bản. Xem Lỗi 3. |
| UI-09, trao đổi đề tài | Tin nhắn hiện ở cửa sổ giảng viên sau 413 ms, không tải lại trang. | Đạt. |
| UI-09, xem trước tệp | PNG hiện đúng kích thước gốc. DOCX hiện đúng chữ trong tệp. PPTX và ZIP hiện đúng nội dung ở lượt 4 và 6. PDF hiện đúng trang thử ở lượt 6 (trang đỏ chiếm 34% khung). | Đạt. |
| UI-12, toast và số chưa đọc | 25 lần gửi qua năm lượt (1, 2, 3, 4, 6), tính từ lúc admin bấm gửi: 24 lần từ 203 đến 445 ms, 1 lần 2.397 ms (lượt 4). | Đạt 24/25 lần. Xem Lỗi 4. |
| UI-12, đọc và thu hồi | Mở thông báo thì chuyển "Đã đọc". Thu hồi thì thông báo biến khỏi danh sách đã tải xong sau 82 ms (lượt 6), trang không tải lại. | Đạt. |

## Vấn đề ghi nhận, chưa sửa mã

1. **Trang Báo cáo tràn ngang ở 390 px.** Bảng báo cáo làm khung `.workspace-report-sections` rộng hơn màn hình thay vì cuộn trong `.table-wrap`. Chỉ thấy khi đã có báo cáo trong bảng.
2. **Lỗi 401 trên Console khi chưa đăng nhập.** `app.js:514` gọi `/auth/me` ngay khi mở trang để biết có phiên hay không, trình duyệt ghi phản hồi 401 thành lỗi đỏ.
3. **Thiếu thanh tiến độ.** Kịch bản `UI-09` yêu cầu nhưng giao diện chưa có. Nhóm cần chọn làm thêm hoặc sửa kịch bản.
4. **Một thông báo tới chậm 2,4 s.** Lần thứ hai của lượt 4 vượt ngưỡng 1 s, chưa rõ nguyên nhân. Cần đo lại nhiều lần hơn trước khi kết luận.
5. **Nút "Tải tệp" bị ngắt giữa từ ở 768 px và 390 px.** Cột cuối của bảng báo cáo quá hẹp nên chữ trong nút xuống dòng từng một hai ký tự.
