# Kết quả kiểm thử Cấp độ 4 ngày 22/12/2026

**Bản kiểm thử:** `e238158` trên nhánh `codex/class-design-rup-1.1`.  
**Môi trường:** Stack Docker Compose QA sạch `nckh-level4` khởi chạy với `compose.tls.yml` (`TLS_ENABLED=true`, `COOKIE_SECURE=true`, chứng chỉ PKCS12 2048-bit RSA sinh tạm bằng `keytool`), cùng `MySQL 8.0`, `ClamAV` thật, `Mailpit` và `WireMock`. Thực thi lệnh `python -X utf8 scripts/check-level4.py --project nckh-level4 --url https://127.0.0.1:8180` sau khi `/actuator/health` trả `UP`.

## Tổng hợp kết quả (`5/5` PASS, mã thoát `0`)

| Mã ca | Hạng mục bảo mật | Kết quả thực đo | Trạng thái |
| :--- | :--- | :--- | :---: |
| `SEC-01` | Chống dò mật khẩu & khóa 30 phút | 05 lần sai mật khẩu nhận `401` đồng nhất (cả tài khoản thật lẫn không tồn tại); lần thứ 5 kích hoạt khóa `29–30` phút trong DB và gửi cảnh báo tới Admin trong **`2,59` giây** (`<= 60` giây). | **PASS** |
| `SEC-02` | Ma trận phân quyền RBAC & chống rò rỉ dữ liệu | Thực thi `13` phép thử vượt quyền trên `06` nhóm vai trò (Khách, SV, GV, HĐ, Trưởng khoa, Admin) đều bị chặn (`401`/`403`/`404`); `0` rò rỉ `final_defense_score` chưa công bố hay `password_hash`; ghi `9` dòng `ACCESS_DENIED` và `2` dòng `UNAUTHENTICATED_ACCESS` vào `audit_logs`. | **PASS** |
| `SEC-03` | Quét mã độc fail-closed & magic bytes | Chặn `100%` tệp `.exe`, `.pdf` giả mạo header `MZ` và mẫu `EICAR` với mã `422` + audit `FILE_MALWARE_BLOCKED`; khi dừng container `clamav`, tải tệp PDF sạch bị từ chối **fail-closed `503`** và `0` tệp `.upload` tồn đọng trong `/var/nckh/files`. | **PASS** |
| `SEC-04` | Thu hồi phiên tức thời & bất biến nhật ký | Admin khóa `sv02` khiến kênh SSE nhận ngay `event: session-ended` và `GET /auth/me` trả `401` tức thời; cả `UPDATE` và `DELETE` trực tiếp trên `audit_logs` trong MySQL bị trigger từ chối (`SQLSTATE 45000` / `append-only`). | **PASS** |
| `SEC-05` | Mã hóa đường truyền TLS 1.3, Cookie & CSRF | Đàm phán thành công **`TLSv1.3`** (`TLS_AES_256_GCM_SHA384`), từ chối bắt tay **`TLSv1.2`**; `Set-Cookie` khi đăng nhập chứa đủ **`HttpOnly`** và **`Secure`**; gửi `POST` thiếu `X-CSRF-TOKEN` bị chặn **`403`**. | **PASS** |

## Đầu ra nguyên bản

```text
PASS SEC-05: negotiated=TLSv1.3 (TLS_AES_256_GCM_SHA384), TLSv1.2 rejected, Set-Cookie has HttpOnly+Secure, missing X-CSRF-TOKEN -> 403
PASS SEC-01: uniform 401, 5 failures -> 29-min lockout, admin alert delivered in 2.59s (<= 60s)
PASS SEC-02: RBAC matrix enforced across 6 actor roles (13 checks 401/403/404), 0 score/password leaks, audit ACCESS_DENIED=9, UNAUTHENTICATED=2
PASS SEC-03: .exe/spoofed-PDF/EICAR blocked (422 + FILE_MALWARE_BLOCKED); ClamAV stopped -> fail-closed 503, 0 leftover .upload temp files
PASS SEC-04: admin lock immediately closed SSE (session-ended) & revoked HTTP (401); MySQL triggers rejected UPDATE/DELETE on audit_logs (SQLSTATE 45000)
```

Sau khi hoàn tất, stack `nckh-level4`, toàn bộ volume tạm và tệp chứng chỉ tạm `tls/server.p12` đã được dọn sạch.
