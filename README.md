# Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) - Nhóm 1

Bài tập lớn môn **Phân tích và Thiết kế Hướng đối tượng (OOAD)** tại Khoa Công nghệ Thông tin, Trường Đại học Công nghệ, ĐHQGHN.

## Tính năng bổ sung của demo (ngoài 28 ca sử dụng)

- **Lịch tháng** trên trang Lịch NCKH đánh dấu hôm nay, ngày mở, ngày đóng và các mốc của đợt. Trang Báo cáo được giao hiển thị hạn nộp từng bài trên lịch.
- **Xem trước tệp tải lên** cho phép người có quyền truy cập xem PDF, ảnh, nội dung Word/PowerPoint và danh sách tệp trong ZIP/RAR ngay trên trình duyệt.

[Danh sách tính năng bổ sung và hướng dẫn trong README demo](nckh-demo/README.md#tính-năng-bổ-sung-của-demo)

## Tài liệu hướng dẫn chính trên GitHub

- **[Báo cáo cài đặt thử nghiệm hệ thống](https://docs.google.com/document/d/1TZM7L-LdjEonzBKXBgqOdwP929rjgChhEjdHdlKEw_I/edit)** (Google Docs): báo cáo demo của nhóm, gồm nguồn GitHub, kết quả 28 ca sử dụng, kết quả kiểm thử và ánh xạ tài liệu thiết kế.
- **[`nckh-demo/README.md`](nckh-demo/README.md)**: Tài liệu cài đặt thử nghiệm ứng dụng, cấu trúc mã nguồn, môi trường thực thi (Docker Compose, MySQL 8.0, ClamAV, Mailpit, WireMock), và bảng ánh xạ từ Thiết kế sang Cài đặt (phân biệt rõ **19 ca sử dụng cốt lõi** đã thiết kế chi tiết và **trọn bộ 28 ca sử dụng**).
- **[`nckh-demo/TESTING-PLAN.md`](nckh-demo/TESTING-PLAN.md)**: **Kế hoạch và kết quả kiểm thử chi tiết** cho 05 cấp độ (Đơn vị & hợp đồng API, E2E 19/28 UC, Đồng thời/giao dịch/phục hồi, Bảo mật/RBAC/ClamAV/TLS 1.3, Chịu tải Grafana `k6` và 15 ca NFR tiến trình nền/tiêm lỗi/phục hồi).
- **[`docs/bao-cao-ca-su-dung/`](docs/bao-cao-ca-su-dung/README.md)**: Báo cáo 28 ca sử dụng đã cài đặt, mỗi ca một tệp gồm mô tả và ảnh giao diện.
- **[`docs/BAO-CAO-PHI-CHUC-NANG.md`](docs/BAO-CAO-PHI-CHUC-NANG.md)**: Cách cài đặt và kết quả đo của các yêu cầu phi chức năng.
- **[`docs/BAO-CAO-KIEM-THU.md`](docs/BAO-CAO-KIEM-THU.md)**: Kết quả kiểm thử của cả nhóm và các lỗi còn mở.
- **[`docs/HUONG-DAN-KIEM-TAI-K6.md`](docs/HUONG-DAN-KIEM-TAI-K6.md)**, **[`docs/HUONG-DAN-VE-UML.md`](docs/HUONG-DAN-VE-UML.md)**: Cách chạy lại kiểm tải và quy chuẩn vẽ sơ đồ.

## Cấu trúc kho lưu trữ

| Thư mục / Tệp | Nội dung chính |
| :--- | :--- |
| [`nckh-demo/`](nckh-demo/) | Mã nguồn ứng dụng thử nghiệm (Java 21, Spring Boot 3.3.13, MySQL 8.0, Flyway `V1`-`V15`, ClamAV, Vanilla JS/SSE), bộ kiểm thử JUnit 5 (56 ca), các kịch bản tự động trong [`scripts/`](nckh-demo/scripts/) và thư mục bằng chứng [`evidence/`](nckh-demo/evidence/). |
| [`docs/`](docs/) | Báo cáo ca sử dụng, phi chức năng và kiểm thử, tài liệu bảo vệ kiến trúc, bảng ánh xạ API thiết kế với demo ([`anh-xa-api-thiet-ke-va-demo.md`](docs/anh-xa-api-thiet-ke-va-demo.md)), các dự án/ảnh sơ đồ Visual Paradigm. |
| [`baseline-logs/`](baseline-logs/) | Nhật ký chuẩn hóa dữ liệu qua các pha Phân tích, Thiết kế kiến trúc, Thiết kế chi tiết và Cài đặt thử nghiệm (bắt đầu từ [`00-INDEX-AND-KNOWN-CONFLICTS.md`](baseline-logs/00-INDEX-AND-KNOWN-CONFLICTS.md)). |
| [`.agents/rules/`](.agents/rules/) | Bộ quy tắc làm việc hợp nhất của nhóm (chuẩn trình bày tài liệu, đối chiếu XML, văn phong kỹ thuật và ghi nhật ký GitHub). |
| [`AGENTS.md`](AGENTS.md) | Quy định ghi nhận lịch sử thay đổi vào `baseline-logs/`. |
| `BTL_ooad_group1.vpp`, `Ve_RE.vpp` | Tệp dự án mô hình hóa Visual Paradigm gốc của nhóm. |

## Chạy nhanh hệ thống thử nghiệm

```bash
cd nckh-demo
docker compose up -d --build
docker compose ps
```

Sau khi dịch vụ `backend` sẵn sàng (`http://localhost:8080/actuator/health` trả `{"status":"UP"}`), truy cập ứng dụng tại `http://localhost:8080` và hộp thư kiểm thử Mailpit tại `http://localhost:8025`. Xem hướng dẫn chi tiết, tùy chọn TLS 1.3 và tài khoản mẫu tại [`nckh-demo/README.md`](nckh-demo/README.md).
