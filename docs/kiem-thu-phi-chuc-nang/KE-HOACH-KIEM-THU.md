# Kế hoạch kiểm thử phi chức năng — Nhóm 1

**Trạng thái:** cập nhật 23/12/2026 theo mã trên nhánh `main` (`03f612d`). Kết quả sẽ nằm ở `BAO-CAO-KIEM-THU.md` cùng thư mục.

**Nguồn yêu cầu:** Đặc tả bổ sung, trích trong [Baseline Log 01](../../baseline-logs/01-REQUIREMENTS-NFR-GLOSSARY.md), mục 3. Số mục trong bảng là số mục của Đặc tả bổ sung. Ngưỡng ghi "nhóm" lấy từ [kịch bản kiểm thử của nhóm](../KICH-BAN-KIEM-THU-UI-CHUC-NANG-NFR-KAGGLE-K6.md) (NFR-15, LT-03, LT-04).

## 1. Môi trường

- Máy ảo GitHub Actions `ubuntu-latest` (4 vCPU, 16 GB RAM theo tài liệu GitHub). Cấu hình thực tế của từng lượt được ghi kèm kết quả.
- Stack Docker tạm `nckh-nfr` ở `127.0.0.1:8180`, CSDL mới, dùng ClamAV thật.
- Ba nhóm chạy trên ba máy ảo riêng: `tai-chuan`, `suc-chua`, `an-toan`. Trong một nhóm, các bước đo chạy lần lượt.
- Backend, MySQL và k6 chung một máy ảo, nên k6 chiếm một phần CPU của hệ thống.
- Dữ liệu thử: 10.000 sinh viên, 500 giảng viên, 300 đề tài mở đăng ký, thêm 10 đề tài để đo nộp tệp.
- Công cụ: k6 (image `grafana/k6`) và Python 3, không cần thư viện ngoài.

## 2. Ca kiểm thử

| Mã | Yêu cầu (mục) | Cách đo | Ngưỡng đạt |
| --- | --- | --- | --- |
| HN-01 | Xem danh sách (5.2) | 100 lên 150 người dùng ảo trong 60 giây | p95 < 1,5 giây |
| HN-02 | Tìm kiếm, lọc nhiều tiêu chí (5.2) | Cùng lượt đo HN-01 | p95 < 2,0 giây |
| HN-03 | Thông báo thời gian thực (5.2) | Sinh viên đăng ký, đo lúc giảng viên nhận qua SSE; 20 lần khi có 150 người dùng | mọi mẫu < 1,0 giây |
| HN-04 | Tải lên tệp 50 MB (5.2) | 2 luồng tệp trên nền 100 người dùng, tối đa 20 lượt | p95 < 10 giây |
| HN-05 | Tải xuống tệp 50 MB (5.2) | Cùng lượt đo HN-04 | p95 < 10 giây |
| HN-06 | Thông báo thời gian thực (5.2) | Admin gửi thông báo chung tới hơn 10.000 tài khoản, 20 người đang mở trang | mọi mẫu < 1,0 giây |
| HN-07 | Tỉ lệ lỗi ở tải chuẩn (nhóm) | Cùng lượt đo HN-01 | < 1% |
| TL-01 | Đăng ký, xét duyệt (5.3) | Bơm 120 giao dịch/phút | ≥ 100 giao dịch/phút |
| TL-02 | Tra cứu (5.3) | Bơm 300 yêu cầu/phút cùng lúc với TL-01 | ≥ 250 yêu cầu/phút |
| TL-03 | Dư địa giao dịch | Bơm 600 giao dịch/phút | chỉ ghi số đo |
| SC-01 | Quy mô dữ liệu (5.1) | Đếm sau khi nạp | ≥ 10.000 SV, 500 GV, 300 đề tài |
| SC-02 | Sức chứa (5.1) | Bậc 100, 200, 300, 400, 500 người dùng, mỗi bậc 25 giây | ở 500 người dùng: lỗi < 1%, ≥ 250 tra cứu/phút (nhóm) |
| SC-03 | Đột biến khi mở ca (nhóm, LT-04) | 20 lên 500 người dùng trong 20 giây, giữ 60 giây, giảm 20 giây; đo 20 người dùng trước và sau | lỗi < 1% (nhóm) |
| TV-01 | Trần chỉ tiêu 1–5 SV (2.1) | Đối chiếu số đếm sau TL-01 và TL-03 | 0 đề tài sai |
| BM-01 | Hết phiên sau 30 phút (2.5.2) | Lùi thời điểm hoạt động 29 và 31 phút | 200 và 401 |
| BM-02 | Không lưu mật khẩu thuần (2.5.2) | Kiểm tra định dạng băm mọi tài khoản | 0 vi phạm |
| BM-03 | Ma trận RBAC (2.5.3, 2.5.5) | 14 yêu cầu vượt quyền từ 5 vai trò | bị chặn hết |
| BM-04 | Chặn tệp thực thi (2.5.4) | Tải lên 6 định dạng cấm | 6/6 bị chặn |
| BM-05 | TLS 1.3 (2.5.2) | Bật cấu hình TLS, thử TLS 1.3 và 1.2 | chỉ nhận 1.3 |
| BM-06 | Khóa sau 5 lần sai, cảnh báo Admin (2.5.5) | `check-demo.py`, DS-01 | PASS |
| BM-07 | Nhật ký bất biến, che điểm với Admin (2.4, 2.5.3) | `check-demo.py`, DS-10 | PASS |
| TC-01 | Sự cố loại 1 (4) | Tắt đột ngột MySQL và backend khi đang ghi, đếm lại đăng ký đã xác nhận | RPO = 0 |
| TC-02 | Thời gian phục hồi (4) | Cùng lượt TC-01, tính tới khi hệ thống sẵn sàng | ≤ 2 giờ |
| TC-03 | Xử lý bù sau gián đoạn (2.3) | `check-demo.py`, Startup Recovery B3 | PASS |
| HT-01 | Triển khai Docker (6) | Dựng từ CSDL trống tới khi sẵn sàng | ≤ 30 phút |

BM-06, BM-07 và TC-03 nằm chung trong lượt chạy `check-demo.py` có sẵn của nhóm (19 kiểm chứng), nên kết quả ghi thành một dòng.

**Chưa kiểm được trong đợt này:** uptime 99,5%/tháng, sao lưu và sự cố loại 2, lưu nhật ký 24 tháng, kho tệp 100 GB, các chỉ tiêu dễ dùng cần người thật tham gia.

## 3. Cách chạy

**Trên GitHub Actions:** đẩy thay đổi của `nckh-demo/scripts/nfr/` lên nhánh `test/nfr-luc`, workflow [nfr-test.yml](../../.github/workflows/nfr-test.yml) tự chạy. Muốn đo lại mà không đổi gì, mở lượt chạy cũ trong tab Actions và chọn "Re-run all jobs". Bảng kết quả nằm ở trang tóm tắt của lượt chạy, số liệu gốc nằm trong tệp đính kèm `ket-qua-nfr-*`.

**Trên máy cá nhân:** cần khoảng 3 GB RAM trống. Từ thư mục `nckh-demo`:

```powershell
python scripts/nfr/nfr_test.py
```

Lệnh này dùng bộ quét giả lập; thêm `--real-clamav` để dùng ClamAV thật. Xóa stack tạm sau khi xong:

```powershell
python scripts/nfr/nfr_test.py --stages don
```

Kết quả nằm trong `nckh-demo/target/nfr/<thời điểm>/` (Git bỏ qua). Script tự dừng k6 khi máy còn dưới 350 MB RAM hoặc hơn nửa số yêu cầu bị lỗi.

## 4. Giả định cần nhóm xác nhận

1. **Thời gian nghỉ giữa hai thao tác của một người dùng:** 1–3 giây. Đặc tả không ghi. Đổi bằng `--think-min` và `--think-max`.
2. **Số người tải tệp cùng lúc:** 2. Đặc tả không ghi.
3. **Độ trễ ở 500 người dùng:** đặc tả không ghi ngưỡng, nên chỉ ghi số đo.
