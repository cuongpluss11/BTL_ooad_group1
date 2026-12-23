# Báo cáo tổng hợp kết quả kiểm thử · Nhóm 1

Cập nhật 24/12/2026, theo `main` `8dbb2b0`. Tài liệu gom kết quả các đợt kiểm thử từ 06/12 đến 24/12/2026 để viết Mục 4 của *Báo cáo cài đặt thử nghiệm hệ thống*. Mọi số liệu lấy từ biên bản đã nộp; số k6 đã đối chiếu lại với tệp `*_summary.json`.

## 1. Kết luận

Các luồng nghiệp vụ chính, phân quyền, xử lý đồng thời và phục hồi dữ liệu đều chạy đúng trong các đợt đo. Hệ thống phục vụ 500 người dùng ảo với 0% lỗi khi đo nội mạng. Còn một chỉ tiêu phi chức năng không đạt rõ rệt: thông báo gửi cho toàn trường.

| Nhóm kiểm thử | Số ca | Đạt | Chưa trọn vẹn | Ghi chú |
| :--- | ---: | ---: | ---: | :--- |
| Đơn vị và hợp đồng API (JUnit 5) | 56 | 56 | 0 | 16 lớp kiểm thử |
| Chức năng đầu-cuối (`check-demo.py`) | 20 nhóm | 20 | 0 | Phủ 19 UC lõi và 9 UC bổ sung |
| Đồng thời và phục hồi (Cấp độ 3) | 5 | 5 | 0 | |
| Bảo mật (Cấp độ 4) | 5 | 5 | 0 | |
| Giao diện (`UI-01` đến `UI-18`) | 18 | 10 | 8 | 5 ca có tiêu chí không đạt, 3 ca chưa kiểm hết |
| Tiến trình nền, tiêm lỗi, phục hồi (`BG`, `FI`, `RCV`) | 15 | 12 | 3 | `FI-02`, `RCV-01`, `RCV-02` |
| Kiểm tải (`LT-01` đến `LT-05`) | 5 | 5 | 0 | Chỉ `LT-01`, `LT-02` đo qua Internet |

Ba vấn đề nên nêu trong báo cáo:

1. **Thông báo chung tới 10.513 tài khoản mất tới 126,1 giây**, trong khi yêu cầu là dưới 1 giây. Thông báo cho từng người vẫn nhanh (tối đa 242 ms ở tải 150 người dùng).
2. **Email bị mất nếu máy chủ thư dừng quá khoảng 33 giây.** Sau 5 lần thử, hệ thống đánh dấu FAILED và không gửi lại.
3. **Trang Báo cáo tràn ngang 173 px trên điện thoại** (390 px), nút "Nộp báo cáo" nằm ngoài khung nhìn.

## 2. Đối chiếu với yêu cầu phi chức năng

Ngưỡng lấy từ Đặc tả bổ sung ([Log 01](../baseline-logs/01-REQUIREMENTS-NFR-GLOSSARY.md), Mục 3).

| Yêu cầu | Ngưỡng | Kết quả đo | Đánh giá | Nguồn |
| :--- | :--- | :--- | :--- | :--- |
| Xem danh sách, 100-150 người dùng | P95 < 1,5 s | 1.376 ms qua Internet; 5 ms nội mạng | Đạt | `LT-02`, `HN-01` |
| Tìm kiếm, lọc | P95 < 2,0 s | 1.327 ms qua Internet; 7 ms nội mạng | Đạt | `LT-02`, `HN-02` |
| Tải lên tệp tới 50 MB | P95 < 10 s | 5,03 s và 8,41 s (45 MB); 1,46 s (50 MB) | Đạt | `LT-05`, `RCV-05`, `HN-04` |
| Tải xuống tệp tới 50 MB | P95 < 10 s | 0,47 s và 2,53 s (45 MB); 0,25 s (50 MB) | Đạt | như trên |
| Thông báo cho từng người | < 1,0 s | Tối đa 242 ms, 20 mẫu, tải 150 người dùng | Đạt | `HN-03` |
| Thông báo trên giao diện | < 1,0 s | 24/25 lần từ 203 đến 445 ms, 1 lần 2.397 ms | Đạt 24/25 | `UI-12` |
| Thông báo chung toàn trường | < 1,0 s | 6,4 đến 126,1 s, 10.513 tài khoản | **Không đạt** | `HN-06` |
| Đóng, mở ca đăng ký | ≤ 1 phút | 0,66 s và 0,77 s | Đạt | `BG-03` |
| Đồng bộ danh sách sang Khoa | ≤ 5 phút | 1,48 s | Đạt | `BG-03` |
| Đăng ký, xét duyệt | ≥ 100 giao dịch/phút | 122 giao dịch/phút; thử tiếp đạt 600 | Đạt | `TL-01`, `TL-03` |
| Tra cứu | ≥ 250 yêu cầu/phút | 301, chạy cùng lúc với giao dịch ghi | Đạt | `TL-02` |
| Sức chứa giờ cao điểm | ≥ 500 người dùng | 500 người dùng ảo, 0% lỗi | Đạt | `LT-03`, `LT-04`, `SC-02` |
| Quy mô dữ liệu | 10.000 SV, 500 GV, 300 đề tài | 10.005 SV, 508 GV và cán bộ, 319 đề tài | Đạt | `SC-01` |
| Hết phiên khi không hoạt động | 30 phút | Trả 401 sau 31 phút, 200 ở 29 phút | Đạt | `BG-04`, `BM-01` |
| Khóa đăng nhập sau 5 lần sai | 30 phút, báo Admin ≤ 1 phút | Khóa 29-30 phút, Admin nhận sau 2,59 s | Đạt | `SEC-01`, `BG-05` |
| Chặn vượt quyền | ≥ 99,99%, báo Admin ≤ 1 phút | 13/13, 14/14 và 5/5 yêu cầu bị chặn; báo sau 0,32 s | Đạt trên mẫu thử | `SEC-02`, `BM-03`, `FI-05` |
| Mã hóa đường truyền | TLS 1.3 | Nhận TLS 1.3, từ chối TLS 1.2 | Đạt | `SEC-05`, `BM-05` |
| Sự cố loại 1 | RPO = 0 | Giữ 1.151/1.151 đăng ký đã xác nhận | Đạt | `TC-01`, `RCV-01` |
| Thời gian phục hồi | RTO ≤ 2 giờ | Khởi động lại 10-13,55 s; khôi phục CSDL 7,33-28,77 s | Đạt | `TC-02`, `RCV-01`, `REC-02`, `RCV-04`, `RCV-05` |

Mã `HN`, `TL`, `SC`, `BM`, `TC` thuộc bộ kiểm thử trên nhánh `test/nfr-luc` (Mục 6.2). Nhánh này chưa gộp vào `main`.

**Chưa kiểm được:** uptime 99,5%/tháng, sao lưu theo lịch và sự cố loại 2, lưu nhật ký 24 tháng, kho tệp 100 GB, các chỉ tiêu dễ dùng cần người thật tham gia.

## 3. Kiểm thử chức năng

### 3.1. Đơn vị và kiểm tra tĩnh

`mvn -B test` ngày 24/12/2026: 56 ca, 0 lỗi, 0 bỏ qua ([đầu ra](../nckh-demo/evidence/member-dung/junit.txt)). Số ca tăng từ 34 (22/12) lên 56 khi các thành viên thêm lớp kiểm thử. `node --check` trên `main` hiện tại: 40/40 tệp JavaScript không lỗi cú pháp.

### 3.2. Đầu-cuối qua API

`check-demo.py` chạy trên stack mới với MySQL 8.0, ClamAV thật, Mailpit và WireMock. Tất cả các lượt đều đạt 20/20 nhóm.

| Ngày | Bản mã | Kết quả | Độ trễ SSE |
| :--- | :--- | :--- | ---: |
| 22/12 | `044969c` | 20/20 | 0,306 s |
| 22/12 | `0325ff8` | 20/20 | 0,331 s |
| 22/12 | `e238158` | 20/20 trong 53 s | 0,364 s |
| 23/12 | `3d6b4b4` | 20/20, mã thoát 0 | không ghi lại |

Ma trận 19 UC lõi nằm ở [TESTING-PLAN.md, Mục 2.1](../nckh-demo/TESTING-PLAN.md#21-ma-trận-truy-vết-19-ca-sử-dụng-lõi).

### 3.3. Đồng thời và phục hồi

Bản `e238158`, 22/12/2026, đạt 5/5 ([biên bản](../nckh-demo/evidence/level3-e238158/RESULTS.md)).

| Ca | Tình huống | Kết quả |
| :--- | :--- | :--- |
| `CONC-01` | 20 yêu cầu duyệt tranh suất cuối | 1 thành công, 19 nhận 409. Không vượt chỉ tiêu. |
| `CONC-02` | 2 phiên cùng sửa một phiếu điểm | 1 thành công, 1 nhận 409. Không ghi đè. |
| `CONC-03` | 2 lịch hẹn chồng giờ của một giảng viên | 1 xác nhận, 1 nhận 409. |
| `REC-01` | Khởi động lại khi tác vụ nền đang dở | Cả 3 hàng đợi chạy bù xong sau 12,25 s. |
| `REC-02` | Sao lưu và khôi phục CSDL | Sao lưu 0,59 s, khôi phục 7,33 s. Tệp thiếu được đánh dấu `UNAVAILABLE`. |

### 3.4. Bảo mật

Bản `e238158`, 22/12/2026, đạt 5/5 ([biên bản](../nckh-demo/evidence/level4-e238158/RESULTS.md)).

| Ca | Nội dung | Kết quả |
| :--- | :--- | :--- |
| `SEC-01` | Dò mật khẩu | Luôn trả 401 như nhau, kể cả tài khoản không tồn tại. Khóa sau 5 lần, Admin được báo sau 2,59 s. |
| `SEC-02` | Phân quyền | 13/13 phép thử vượt quyền của 6 nhóm bị chặn, không lộ điểm hay mã băm mật khẩu. |
| `SEC-03` | Quét tệp | Chặn `.exe`, PDF giả và mẫu EICAR. Khi ClamAV dừng, hệ thống từ chối tệp với mã 503. |
| `SEC-04` | Thu hồi phiên, nhật ký | Khóa tài khoản ngắt phiên ngay. MySQL chặn sửa, xóa `audit_logs`. |
| `SEC-05` | TLS, cookie, CSRF | Chỉ nhận TLS 1.3. Cookie có `HttpOnly` và `Secure`. Thiếu CSRF trả 403. |

## 4. Kiểm thử giao diện

| Ca | Nội dung | Người đo | Kết quả | Đánh giá |
| :--- | :--- | :--- | :--- | :--- |
| `UI-01` | Trang khách, đăng nhập | Cường | Tài khoản mẫu và đăng nhập chạy đúng. Chưa so thông báo lỗi với tài khoản không tồn tại trên giao diện (API đã kiểm ở `SEC-01`). | Chưa kiểm hết |
| `UI-02` | Menu theo vai trò | Cường | Đủ 5 vai trò, mỗi vai trò có menu riêng. Chưa đo tiêu chí tối đa 3 lần nhấp. | Chưa kiểm hết |
| `UI-03` | Ngôn ngữ, sidebar | Cường | Giữ English và trạng thái thu gọn sau khi tải lại. | Đạt |
| `UI-04` | Bốn cỡ màn hình | Lực | 1440 và 1366 px đạt. 768 px: nút "Tải tệp" bị ngắt chữ. 390 px: trang Báo cáo tràn ngang 173 px. | Không đạt ở 2 cỡ |
| `UI-05` | Bốn trình duyệt | Lực | Luồng chính chạy trên Chrome, Edge, Firefox và WebKit. Console có lỗi 401 khi chưa đăng nhập, trừ Firefox. | Không đạt tiêu chí 0 lỗi Console |
| `UI-06` | Tra cứu, lọc | Cường | Tìm kiếm và bộ lọc hoạt động. Chưa kiểm phân trang và tệp hướng dẫn trên giao diện. | Chưa kiểm hết |
| `UI-07` | Hồ sơ, đồng bộ, CV | Lâm | Trường học vụ chỉ đọc, đồng bộ giữ dữ liệu tự khai, xem trước CV được. | Đạt |
| `UI-08` | Hết chỉ tiêu, bấm đúp | Lâm | Đề tài đủ người không còn nút đăng ký. Bấm đúp chỉ gửi 1 yêu cầu. | Đạt |
| `UI-09` | Báo cáo, trao đổi | Lực | Phiên bản, nhãn trễ hạn, tin nhắn (413 ms) và xem trước tệp đều đúng. Không có thanh tiến độ. | Thiếu 1 tiêu chí |
| `UI-10` | Khóa trường sau duyệt | Dũng | Chờ duyệt sửa được; đã duyệt thì khóa tên, mục tiêu, chỉ tiêu. | Đạt 3/3 lượt |
| `UI-11` | Bắt buộc nhập lý do | Dũng | 7/7 thao tác bị chặn khi thiếu lý do. Thông báo hiện theo ngôn ngữ trình duyệt, không theo ngôn ngữ ứng dụng. | Không đạt 1 tiêu chí |
| `UI-12` | Thông báo trực tiếp | Lực | 24/25 lần dưới 1 s. Thu hồi có hiệu lực sau 82 ms. | Đạt 24/25 |
| `UI-13` | Khóa tài khoản | Dũng | Sinh viên về màn hình đăng nhập sau 0,118-0,138 s. | Đạt 3/3 lượt |
| `UI-14` | Báo cáo lỗi | Duy Anh | Khách phải nhập email. Admin tiếp nhận, giải quyết, từ chối được. | Đạt |
| `UI-15` | Chặn tệp sai loại, quá cỡ | Lâm | Chặn đúng ở cả 4 biểu mẫu, sau khi đã sửa mã. | Đạt |
| `UI-16` | Ẩn điểm trước công bố | Duy Anh | Ẩn trước mốc công bố, hiện đủ sau mốc. | Đạt |
| `UI-17` | Tổng hợp đợt | Duy Anh | Biểu đồ, xuất CSV/JSON và chốt đợt đều chạy. | Đạt |
| `UI-18` | Nhật ký kiểm toán | Duy Anh | Chỉ đọc, điểm hiện `[MASKED]`. | Đạt |

Các lượt đo không ghi nhận ngoại lệ JavaScript hay phản hồi 5xx ở phần của Cường, Dũng, Lâm và Duy Anh. Ngoài ra, trang kết quả có 3 cảnh báo CSP do kiểu viết trực tiếp trong HTML (Duy Anh).

## 5. Tiến trình nền, tiêm lỗi và phục hồi

| Ca | Người đo | Kết quả chính | Đánh giá |
| :--- | :--- | :--- | :--- |
| `BG-01` Nhắc lịch hẹn | Lực | Thông báo sau 0,48-1,01 s, đủ 2 email. Lịch đã hủy không bị nhắc. | Đạt 3/3 lượt |
| `BG-02` Chuyển giai đoạn đợt | Cường | Chuyển sau 1,71 s. Nộp sau hạn bị gắn `LATE`. | Đạt |
| `BG-03` Mở, đóng ca, đồng bộ Khoa | Dũng | Mở 0,66 s, đóng 0,77 s, đồng bộ 1,48 s. | Đạt (1 lượt) |
| `BG-04` Hết phiên 30 phút | Lâm | Kênh SSE không tự gia hạn phiên. Quá 30 phút trả 401. | Đạt |
| `BG-05` Hết hạn khóa, nhật ký nền | Duy Anh | Đang khóa thì mật khẩu đúng vẫn bị chặn. Hết hạn thì đăng nhập được. | Đạt |
| `FI-01` API Khoa lỗi | Dũng | `503` gửi lại sau 2,06 s, `429` sau 3,05 s, chậm 5 s thì gửi lại sau 5,55 s. `422` chờ Admin. | Đạt, xem ghi chú |
| `FI-02` API Trường lỗi | Cường | Hồ sơ giữ nguyên 4/4 trường hợp. Cảnh báo khi thiếu trường chưa nêu rõ nguyên nhân. | Thiếu 1 tiêu chí |
| `FI-03` Máy chủ thư dừng | Lực | Web vẫn nhận sau 94-200 ms. Email gửi bù sau 1,2-1,6 s khi thư chạy lại sớm. | Đạt |
| `FI-04` ClamAV dừng | Lâm | 4/4 luồng trả 503, không để lại tệp rác, Admin được báo. | Đạt |
| `FI-05` Sửa nhật ký, vượt quyền | Duy Anh | MySQL chặn sửa và xóa. 5/5 yêu cầu vượt quyền bị chặn và ghi nhật ký. | Đạt |
| `RCV-01` Tắt đột ngột backend | Cường | Chạy lại sau 13,55 s, dữ liệu nguyên vẹn, 3 hàng đợi chạy bù xong. Thiếu nhật ký `SYSTEM_FACULTY_SYNC_RECOVERED`. | Thiếu 1 tiêu chí |
| `RCV-02` Thu hồi thông báo đang gửi | Lực | 1/27 lần vẫn lọt 1 email. Thu hồi lease quá hạn đạt 3/3 lượt. | Chưa ổn định |
| `RCV-03` Đồng bộ Khoa bị treo | Dũng | Gửi lại đúng khóa và nội dung cũ, có nhật ký phục hồi. | Đạt (1 lượt) |
| `RCV-04` Khôi phục, tệp hỏng | Lâm | Khôi phục 11,07 s. Phát hiện đúng tệp thiếu và tệp sai SHA-256. | Đạt |
| `RCV-05` Toàn vẹn sau khôi phục | Duy Anh | Khôi phục 28,77 s. Không có sai lệch chỉ tiêu, thành viên hay điểm. | Đạt |

**Ghi chú `FI-01`:** hai lượt đầu, nhánh `503` không đạt vì kịch bản cũ yêu cầu chờ theo `Retry-After`. Thiết kế chỉ dùng `Retry-After` cho `429`, nên nhóm sửa kịch bản rồi đo lại. Mã ứng dụng không đổi.

**Ghi chú `RCV-01`:** nhật ký còn thiếu ở ca này lại có ở `RCV-03`. Biên bản chưa xác định nguyên nhân.

## 6. Kiểm tải

### 6.1. Các hồ sơ tải trên `main`

Không so trực tiếp các dòng với nhau, vì máy và đường truyền khác nhau.

| Hồ sơ | Người dùng ảo | Nơi đo | Yêu cầu | Yêu cầu/giây | Lỗi | P50 (ms) | P95 (ms) |
| :--- | ---: | :--- | ---: | ---: | ---: | ---: | ---: |
| Tải chuẩn 06/12 | 150 | Nội mạng | 31.857 | 395,3 | 0% | không ghi lại | 290,7 |
| `LT-01` (Cường) | 10 | Kaggle, qua Internet | 307 | 7,6 | 0% | 486,8 | 563,3 |
| `LT-02` (Cường) | 150 | Kaggle, qua Internet | 22.083 | 116,9 | 0,475% | 626,2 | 1.338,2 |
| `load_150` (Duy Anh) | 150 | Nội mạng | 25.352 | 314,7 | 0% | 161,6 | 519,6 |
| `load_500` (Duy Anh) | 500 | Nội mạng | 36.407 | 451,6 | 0% | 518,6 | 1.141,1 |
| `LT-03` (Dũng) | 500 | Nội mạng, ClamAV giả lập | 338.747 | 1.405,2 | 0% | 129,3 | 372,2 |
| `LT-04` (Lực), lượt 3 | 20 → 500 | GitHub Actions | 222.899 | 1.644,1 | 0% | 113 | 288 |
| `LT-04` (Lực), lượt 2 | 20 → 500 | GitHub Actions | 148.787 | 1.096,0 | 0% | 215 | 501 |

- `LT-02`: cả 105 lỗi phát sinh ở đường hầm, backend không ghi lỗi nào.
- `LT-03`: từ khoảng 370 người dùng, thông lượng giữ quanh 1.600-1.700 yêu cầu/giây còn độ trễ tăng dần. Đây là dấu hiệu gần bão hòa của máy đo.
- `LT-04`: bảng ghi lượt nhanh nhất và lượt chậm nhất trong 6 lượt; mọi lượt đều 0% lỗi. Khi tải giảm còn 40 người dùng, P95 về 7 ms.
- `load_150` vượt ngưỡng nội bộ 500 ms của nhóm (k6 thoát mã 99) nhưng đạt ngưỡng 1,5 s của đặc tả. `load_500` cũng thoát mã 99 vì cùng ngưỡng này.

Tải tệp, ClamAV thật, đo nội mạng:

| Tệp | Người đo | Lượt | Tải lên P95 | Tải xuống P95 | Lỗi |
| :--- | :--- | ---: | ---: | ---: | ---: |
| CV 4,5 MB, 10 người dùng | Lâm | 301 | 1.226 ms | không đo | 0% |
| PDF 10 MB | Lâm | 5 | 1.181 ms | 137 ms | 0% |
| PDF 45 MB | Lâm | 10 | 5.034 ms | 471 ms | 0% |
| PDF 10 MB | Duy Anh | 5 | 1.065 ms | 121 ms | 0% |
| PDF 45 MB | Duy Anh | 5 | 8.413 ms | 2.527 ms | 0% |

Kiểm thử đã dẫn tới một cải tiến đo được. Trước khi tối ưu bộ đệm, tệp 45 MB có P95 17.163 ms và 2/13 yêu cầu lỗi. Sau khi tối ưu, P95 còn 5.034 ms và không còn lỗi (số đo của Lâm).

### 6.2. Bộ đo trên dữ liệu đủ quy mô

Lực chạy một lượt trên GitHub Actions ngày 23/12/2026 với 10.005 sinh viên, bản mã `3d6b4b4`, ClamAV thật ([lượt chạy](https://github.com/cuongpluss11/BTL_ooad_group1/actions/runs/51119028258)). Đây là nguồn duy nhất đo được giao dịch ghi mỗi phút và thông báo toàn trường. Mỗi người dùng ảo nghỉ 1-3 giây giữa hai thao tác.

| Ca | Kết quả | Đánh giá |
| :--- | :--- | :--- |
| `TL-01`, `TL-02` | 122 giao dịch/phút cùng lúc với 301 tra cứu/phút | Đạt |
| `TL-03`, `TV-01` | 600 giao dịch/phút, không đề tài nào sai chỉ tiêu | Đạt |
| `SC-02`, 500 người dùng | P95 danh sách 229 ms, tìm kiếm 237 ms, 255,9 yêu cầu/giây, 0% lỗi | Đạt |
| `SC-03`, 20 → 500 người dùng | 0% lỗi | Đạt |
| `TC-01` | Tắt đột ngột MySQL và backend: giữ 1.151/1.151 đăng ký | Đạt |
| `HT-01` | Dựng hệ thống từ đầu trong 76-89 s | Đạt |
| `HN-06` | Thông báo tới 10.513 tài khoản: người đầu 6,4 s, người cuối 126,1 s | **Không đạt** |

Nguyên nhân `HN-06` theo mã nguồn: mỗi vòng quét chỉ lấy 24 thông báo rồi nghỉ 250 ms. Với 10.513 người nhận, riêng thời gian nghỉ đã khoảng 110 giây.

## 7. Lỗi còn mở

| STT | Vấn đề | Ảnh hưởng | Hướng xử lý | Nguồn |
| ---: | :--- | :--- | :--- | :--- |
| 1 | Thông báo chung gửi chậm | Người cuối nhận sau hơn 2 phút | Tăng số thông báo mỗi vòng, quét tiếp ngay khi còn hàng đợi | `HN-06` |
| 2 | Mất email khi máy chủ thư dừng quá 33 s | Người dùng không nhận được thư | Kéo dài thời gian thử lại hoặc cho Admin gửi lại | `FI-03` |
| 3 | Email vẫn có thể đi sau khi thu hồi | 1/27 lần thử | Kiểm tra lại trạng thái thu hồi ngay trước khi gửi (chỉ giảm, không loại bỏ hẳn) | `RCV-02` |
| 4 | Trang Báo cáo tràn ngang ở 390 px, nút "Tải tệp" bị ngắt chữ | Khó nộp báo cáo trên điện thoại | Cho bảng cuộn trong khung, giữ nút trên một dòng | `UI-04` |
| 5 | Thông báo thiếu lý do theo ngôn ngữ trình duyệt | Có thể hiện tiếng Anh trên giao diện tiếng Việt | Dùng `setCustomValidity()` | `UI-11` |
| 6 | Thiếu nhật ký phục hồi đồng bộ Khoa khi khởi động lại | Khó truy vết sự cố | Xác minh đường phục hồi lúc khởi động | `RCV-01` |
| 7 | Cảnh báo đồng bộ học vụ chưa nêu nguyên nhân thiếu trường | Người dùng không biết lý do | Thêm thông báo riêng | `FI-02` |
| 8 | Lỗi 401 trên Console khi chưa đăng nhập, 3 cảnh báo CSP | Không ảnh hưởng chức năng | Đổi cách kiểm tra phiên, chuyển kiểu sang CSS | `UI-05`, `UI-16` |
| 9 | Không có thanh tiến độ đề tài | Lệch với kịch bản và đặc tả | Làm thêm hoặc sửa kịch bản | `UI-09` |

Việc còn lại của Pha 2: áp dụng 47 đề xuất câu chữ của Lực, Dũng, Lâm và Duy Anh (10 đề xuất của Cường đã áp dụng), xuất biểu đồ k6 chung, cập nhật `TESTING-PLAN.md`.

## 8. Giới hạn của kết quả

- **Khác bản mã.** Cấp độ 3 và 4 đo trên `e238158`, `check-demo.py` gần nhất trên `3d6b4b4`. Sau đó mã còn đổi ở phần xem trước tệp, lịch và tải tệp. Nên chạy lại ba bộ này trên `main` trước khi nộp.
- **Phần lớn kiểm tải không qua Internet.** Chỉ `LT-01` và `LT-02` dùng Kaggle. Ở các bài khác, k6 dùng chung máy với hệ thống.
- **Không dùng cột "giao dịch/phút" của script Kaggle làm bằng chứng.** Script đếm yêu cầu kiểm tra điều kiện, vốn chỉ đọc. Số giao dịch ghi lấy từ `TL-01`.
- **Một số ca chỉ đo một lượt:** `BG-03`, `RCV-03`, nhánh `429` của `FI-01` và toàn bộ Mục 6.2.
- **Dữ liệu và dịch vụ giả lập.** API Trường và Khoa là WireMock. `UI-11` dùng một phần dữ liệu giả lập trong trình duyệt. WebKit chỉ gần với Safari thật.

## 9. Nguồn bằng chứng

| Người đo | Giao diện | Phi chức năng | Kiểm tải |
| :--- | :--- | :--- | :--- |
| Nguyễn Mạnh Cường | [UI](../nckh-demo/evidence/member-cuong/UI-RESULTS.md) | [NFR](../nckh-demo/evidence/member-cuong/NFR-RESULTS.md) | [k6](../nckh-demo/evidence/member-cuong/k6/RESULTS.md) |
| Hoàng Xuân Lực | [UI](../nckh-demo/evidence/member-luc/UI-RESULTS.md) | [NFR](../nckh-demo/evidence/member-luc/NFR-RESULTS.md) | [k6](../nckh-demo/evidence/member-luc/k6/RESULTS.md) |
| Vũ Việt Dũng | [UI](../nckh-demo/evidence/member-dung/UI-RESULTS.md) | [NFR](../nckh-demo/evidence/member-dung/NFR-RESULTS.md) | [k6](../nckh-demo/evidence/member-dung/k6/RESULTS.md) |
| Nguyễn Tuấn Lâm | [UI](../nckh-demo/evidence/member-lam/UI-RESULTS.md) | [NFR](../nckh-demo/evidence/member-lam/NFR-RESULTS.md) | [k6](../nckh-demo/evidence/member-lam/k6/RESULTS.md) |
| Tạ Duy Anh | [UI](../nckh-demo/evidence/member-duyanh/UI-RESULTS.md) | [NFR](../nckh-demo/evidence/member-duyanh/NFR-RESULTS.md) | [k6](../nckh-demo/evidence/member-duyanh/k6/RESULTS.md) |

Các đợt nền: [Cấp độ 2](../nckh-demo/evidence/level2-0325ff8/RESULTS.md), [Cấp độ 3](../nckh-demo/evidence/level3-e238158/RESULTS.md), [Cấp độ 4](../nckh-demo/evidence/level4-e238158/RESULTS.md), [tải chuẩn 06/12](../baseline-logs/17-DEMO-IMPLEMENTATION-CHANGELOG.md).
