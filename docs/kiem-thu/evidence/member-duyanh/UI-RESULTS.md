# Kiểm thử giao diện của Tạ Duy Anh · 23/12/2026

Đo bằng Playwright Chrome headless `1440×900` ([`check-ui-duyanh.py`](../../../../scripts/check-ui-duyanh.py)) trên stack QA sạch `nckh-qa-duyanh` (cổng `8185`, MySQL 8.0, Mailpit `8125`, ClamAV thật), mã ứng dụng `main` (`1459fb1`). Dữ liệu thô lưu tại [`ui-raw.json`](ui-raw.json), ảnh chụp lưu trong [`screenshots/`](screenshots/).

| Ca | Kết quả đo | Đánh giá |
| :--- | :--- | :--- |
| `UI-14`, khách báo cáo lỗi (`#reportError`) | `senderEmail` có `required = true`, không hiển thị ô tải tệp (`hasFileInput = false`). Thử gửi khi bỏ trống email bị validation trình duyệt chặn (`0` request `POST`). Nhập email `khach.duyanh@uet.demo`, tiêu đề và mô tả gửi JSON `POST /api/v1/error-reports` trả HTTP `200`, hiện toast `"Đã gửi báo cáo lỗi đến quản trị viên."`. Ảnh: [`UI-14-guest-error-report.png`](screenshots/UI-14-guest-error-report.png). | Đạt. |
| `UI-14`, người dùng đính kèm tệp & Admin xử lý (`#errorReports`) | Đăng nhập `24020025` gửi báo cáo lỗi kèm ảnh `.png` (`ERROR_ATTACHMENT`) trả HTTP `200`. Đăng nhập `admin01` mở `#errorReports`: thấy cả hai báo cáo, báo cáo của SV có nút **Xem trước** và **Tệp đính kèm** (`/api/v1/admin/error-reports/.../files/...`); bấm **Tiếp nhận** (`200`) → **Giải quyết** (`200`, `Đã giải quyết`). Trên báo cáo khách: bấm **Từ chối** khi bỏ trống lý do bị chặn; nhập lý do trả `200` (`Đã từ chối`). Ảnh: [`UI-14-student-error-report.png`](screenshots/UI-14-student-error-report.png), [`UI-14-admin-error-reports.png`](screenshots/UI-14-admin-error-reports.png). | Đạt. |
| `UI-16`, ẩn điểm trước hạn & hiện điểm sau công bố (`#results`) | Sau khi `hd02` chấm `NCKH-005` (`topic-defense`, trạng thái `EVALUATED` / `"Đã chấm"`, mốc công bố trong tương lai): giao diện SV `24020052` hiển thị `"Điểm nghiệm thu: —"`, banner `"Kết quả đánh giá chưa được công bố."`, ẩn bảng điểm hội đồng và không có nút **Khiếu nại điểm**. Trên `NCKH-006` (`topic-appeal`, đã qua mốc công bố): hiển thị `"7.5 / 10"`, đủ bảng điểm hội đồng và nút **Khiếu nại điểm**. Ảnh: [`UI-16-results.png`](screenshots/UI-16-results.png). | Đạt. |
| `UI-17`, tổng hợp đợt, biểu đồ & xuất CSV/JSON (`#summary`) | Đăng nhập `dean01` chọn `period-results`: hiển thị đủ số liệu tổng hợp (`1` đề tài, trung bình `7.5 / 10`, `1` SV) và biểu đồ `svg.report-chart` (`7` cột trạng thái). Xuất thành công `bao-cao-dot-period-results.csv` (`844` byte) và `bao-cao-dot-period-results.json` (`1.687` byte). Bấm **Chốt tổng hợp đợt** → xác nhận trả HTTP `200`, badge đổi sang `"Đã tổng hợp"` (`SUMMARIZED`) và ẩn nút chốt. Ảnh: [`UI-17-summary-before-finalize.png`](screenshots/UI-17-summary-before-finalize.png), [`UI-17-summary-summarized.png`](screenshots/UI-17-summary-summarized.png). | Đạt. |
| `UI-18`, nhật ký kiểm toán chỉ đọc & che điểm (`#audit`) | Đăng nhập `admin01` mở `#audit`: bảng có `39` dòng ban đầu và `0` nút sửa/xóa trong bảng (`read_only_table_buttons = 0`). Lọc theo `DEFENSE_SCORED` hiển thị payload JSON với `"score": "[MASKED]"`, không rò rỉ điểm số hay nhận xét gốc. Ảnh: [`UI-18-audit-masked.png`](screenshots/UI-18-audit-masked.png). | Đạt. |
| Console & Network (DevTools) | `0` ngoại lệ JS (`page_errors = []`), `0` phản hồi HTTP `5xx` (`http_500 = []`), `0` lỗi `4xx` nghiệp vụ ngoài ý muốn. Ghi nhận `6` phản hồi `401` của `/api/v1/auth/me` lúc mở trang ở trạng thái chưa đăng nhập và `3` cảnh báo CSP inline style trên trang kết quả. | Ghi nhận 2 lưu ý bên dưới. |

## Ghi nhận thêm (chưa sửa mã ở Pha 1)

1. Console ghi nhận `3` lỗi CSP (`Applying inline style violates the following Content Security Policy directive 'default-src 'self'`) khi hiển thị liên kết chân thẻ trên trang `#results` do `EvaluationResultView.js:97` dùng thuộc tính inline `style="margin-top:12px"`.
2. Console ghi nhận `6` phản hồi `401` từ `GET /api/v1/auth/me` mỗi lần tải trang trước khi đăng nhập (cùng hiện tượng đã ghi nhận ở báo cáo UI của Lực và Lâm).

## Chi tiết các bước kiểm thử đã thực hiện & lệnh tái chạy

- **Môi trường & câu lệnh chạy:**
  ```bash
  # Dựng stack QA độc lập cổng 8185 (từ thư mục gốc của kho)
  NCKH_PORT=8185 NCKH_MAILPIT_PORT=8125 NCKH_UNIVERSITY_PORT=8195 NCKH_FACULTY_PORT=8295 docker compose -p nckh-qa-duyanh up -d --build
  # Chạy bộ kiểm thử UI tự động
  python -X utf8 scripts/check-ui-duyanh.py --port 8185 --out docs/kiem-thu/evidence/member-duyanh
  ```
- **Bước 1 (`UI-14` — Báo cáo lỗi khách & người dùng):** Mở `#reportError` ở trạng thái chưa đăng nhập, kiểm tra ô `senderEmail` bắt buộc và không có ô tải tệp; thử gửi khi bỏ trống email để xác nhận trình duyệt chặn (`0` POST); gửi báo cáo JSON hợp lệ bằng email khách (`200`). Đăng nhập `24020025`, gửi báo cáo đính kèm tệp `.png` (`ERROR_ATTACHMENT`, `200`). Đăng nhập `admin01` vào `#errorReports`, kiểm tra liên kết **Xem trước** / **Tệp đính kèm**, bấm **Tiếp nhận** → **Giải quyết** trên báo cáo SV, thử **Từ chối** rỗng (bị chặn) rồi nhập lý do hợp lệ trên báo cáo khách (`200`).
- **Bước 2 (`UI-16` — Ẩn/hiện điểm theo mốc công bố):** Dùng tài khoản hội đồng `hd02` chấm `NCKH-005` (`topic-defense`, mốc công bố trong tương lai) lên trạng thái `EVALUATED` (`7,75`). Đăng nhập SV `24020052` vào `#results` để đối chiếu đồng thời `NCKH-005` (ẩn điểm nghiệm thu, hiện banner chưa công bố, không có bảng điểm hội đồng và nút khiếu nại) với `NCKH-006` (đã qua mốc công bố: hiện `7.5 / 10`, đủ bảng điểm hội đồng và nút **Khiếu nại điểm**).
- **Bước 3 (`UI-17` — Tổng hợp đợt, biểu đồ & xuất tệp):** Đăng nhập `dean01` vào `#summary`, chọn `period-results`, kiểm tra `svg.report-chart` (`7` thanh) và 8 chỉ số thống kê. Chọn xuất định dạng `CSV` và `JSON` để kiểm chứng tải xuống hợp lệ (`NCKH-006` trong CSV, cấu trúc `summary`/`topics` trong JSON). Bấm **Chốt tổng hợp đợt** → xác nhận chuyển sang `SUMMARIZED` (`Đã tổng hợp`) và ẩn nút chốt.
- **Bước 4 (`UI-18` — Nhật ký kiểm toán chỉ đọc & `[MASKED]`):** Đăng nhập `admin01` vào `#audit`, xác nhận không có nút sửa/xóa trong bảng dữ liệu (`read_only_table_buttons = 0`), lọc theo `DEFENSE_SCORED` và kiểm tra payload JSON hiển thị `"score": "[MASKED]"`, không lộ điểm hay nhận xét gốc.
