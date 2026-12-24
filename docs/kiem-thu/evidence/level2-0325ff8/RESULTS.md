# Kết quả kiểm thử Cấp độ 2 ngày 22/12/2026

**Bản kiểm thử** `0325ff8` trên nhánh `codex/class-design-rup-1.1`. Cấp độ 1 vừa đạt 32/32 kiểm thử Maven (gồm 5 hợp đồng API) và 39/39 tệp JavaScript qua `node --check`.

## E2E qua API

Stack Compose mới `nckh-level2-0325ff8` dùng volume riêng, MySQL 8.0, ClamAV thật, Mailpit và WireMock. Sau khi `/actuator/health` trả `UP`, chạy `python -X utf8 scripts/check-demo.py --project nckh-level2-0325ff8` từ thư mục `nckh-demo`. Mã thoát 0, đạt 20/20 nhóm. Xem [ma trận 19 UC lõi](../../ke-hoach-kiem-thu.md#21-ma-trận-truy-vết-19-ca-sử-dụng-lõi) để đối chiếu từng assertion với luồng thiết kế.

```text
PASS DS-01: common 401, five attempts, 30-minute lock and alert
PASS DS-02: read-only academic sync and scanner blocking
PASS DS-03: proposal, role and ownership, core fields locked with NS-05 whitelist
PASS extension: eligibility, required exception, historical snapshot, CV scope and applicant link
PASS DS-04: idempotency, ownership, 20 approvals, one active membership
PASS extension: assigned reports, authorized uploads, on-time and late submissions, idempotency and audit
PASS workspace: group materials and announcements, chat attachments, previews and SSE
PASS reports and appointments: repeat uploads, object authorization, calendar conflict
PASS DS-05: @Version conflict, 100% panel, scores hidden before publication
PASS DS-06: window, same-topic guard, independent panel and original result preserved
PASS DS-07: SSE in 0.331s, Mailpit, revoke
PASS DS-08: public manual and scheduled close status, 503 retry, 422 intervention, stable idempotency key
PASS DS-09: revoke persisted session and SSE, keep one active admin
PASS DS-10: masked audit, immutable triggers, 30 business tables
PASS current period: publishing switches the calendar while enrolled members can still open the previous workspace
PASS UC 3.4 & 3.27: anonymous and authenticated error reports, admin take/resolve/reject
PASS NFR 6: dynamic system_configs listing, validation, update and audit
PASS UC 3.23: Dean period summary, report export, and transition to SUMMARIZED
PASS UC 3.9 & 3.26: evaluation results RBAC gating and targeted role notifications
PASS Startup Recovery B3: interrupted IN_PROGRESS scheduled job recovered to COMPLETED
```

## Kiểm tra trên Chrome

Playwright điều khiển Chrome headless trên cùng stack sau khi hoàn tất E2E. Phiên Admin và sinh viên dùng hai ngữ cảnh trình duyệt độc lập.

| Phép kiểm | Quan sát thực tế |
|---|---|
| Trang khách trên desktop và mobile | Với viewport 1440×900 và 390×844, chiều rộng tài liệu lần lượt là 1440 và 390 px. Trang khách không tràn ngang tại hai kích thước này. |
| VI/EN | Chuyển sang English trên mobile, tải lại và đọc được nhãn “Sign in”. Chuyển về tiếng Việt trước khi đăng nhập. |
| Đăng nhập đa vai trò | Trên giao diện, `24020052` hiển thị Sinh viên, `gv01` hiển thị Hội đồng và Giảng viên, `hd01` hiển thị Hội đồng, `dean01` hiển thị Hội đồng, Trưởng khoa và Giảng viên, `admin01` hiển thị Quản trị viên. |
| Gửi và thu hồi thông báo | Admin gửi qua form với kênh web. Phiên SV đang mở hộp thư thấy tiêu đề sau 927 ms tính từ trước thao tác bấm gửi tới khi automation quan sát được. Sau khi Admin xác nhận thu hồi, mục tương ứng tự biến mất ở phiên SV. Cả hai quan sát đều không cần tải lại trang. |

[Ảnh màn hình Admin trên desktop](desktop-admin.png) · [Ảnh hộp thư sinh viên trên mobile](mobile-student.png)

Phép đo 927 ms là một lần quan sát trên giao diện. Số đo 0,331 giây của DS-07 là thời gian riêng trên đường API/SSE. Phạm vi trình duyệt lần này gồm các thao tác trong bảng; bộ kịch bản UI mở rộng, trình duyệt khác và tải đồng thời chưa được xác nhận qua đợt này.
