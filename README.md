# Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) - Nhóm 1

Bài tập lớn môn **Phân tích và Thiết kế Hướng đối tượng (OOAD)** tại Khoa Công nghệ Thông tin, Trường Đại học Công nghệ, ĐHQGHN.

## Tài liệu hướng dẫn chính trên GitHub

- **[`nckh-demo/README.md`](nckh-demo/README.md)**: Tài liệu cài đặt thử nghiệm ứng dụng, cấu trúc mã nguồn, môi trường thực thi (Docker Compose, MySQL 8.0, ClamAV, Mailpit, WireMock), và bảng ánh xạ từ Thiết kế sang Cài đặt (phân biệt rõ **19 ca sử dụng cốt lõi** đã thiết kế chi tiết và **trọn bộ 28 ca sử dụng**).
- **[`nckh-demo/TESTING-PLAN.md`](nckh-demo/TESTING-PLAN.md)**: **Kế hoạch kiểm thử chi tiết** cho 05 cấp độ (Kiểm thử đơn vị & hợp đồng API, Kiểm thử chức năng đầu-cuối 19/28 UC, Kiểm thử đồng thời/giao dịch/phục hồi, Kiểm thử bảo mật/RBAC/ClamAV, và Kiểm thử chịu tải Grafana `k6` ở 100-150 CCU và tải đỉnh 300-500 CCU).

## Cấu trúc kho lưu trữ

| Thư mục / Tệp | Nội dung chính |
| :--- | :--- |
| [`nckh-demo/`](nckh-demo/) | Mã nguồn ứng dụng thử nghiệm (Java 21, Spring Boot 3.3.13, MySQL 8.0, Flyway `V1`-`V15`, ClamAV, Vanilla JS/SSE), bộ kiểm thử JUnit 5 (`34` ca `@Test`), `04` kịch bản tự động (`check-demo.py`, `check-level3.py`, `check-level4.py`, `load-test.js`) và thư mục bằng chứng [`evidence/`](nckh-demo/evidence/). |
| [`docs/`](docs/) | Tài liệu bảo vệ kiến trúc, bảng ánh xạ API thiết kế với demo ([`anh-xa-api-thiet-ke-va-demo.md`](docs/anh-xa-api-thiet-ke-va-demo.md)), báo cáo kiểm chứng và các dự án/ảnh sơ đồ Visual Paradigm. |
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
