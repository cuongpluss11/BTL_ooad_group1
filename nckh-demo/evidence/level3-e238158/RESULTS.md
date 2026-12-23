# Kết quả kiểm thử Cấp độ 3 ngày 22/12/2026

**Bản kiểm thử:** `e238158` trên nhánh `codex/class-design-rup-1.1`.  
**Môi trường:** Stack Docker Compose QA sạch `nckh-level3` (`MySQL 8.0`, `ClamAV` thật, `Mailpit`, `WireMock`), khởi tạo mới hoàn toàn và chạy lệnh `python -X utf8 scripts/check-level3.py --project nckh-level3` sau khi `/actuator/health` trả `UP`.

## Tổng hợp kết quả (`5/5` PASS, mã thoát `0`)

| Mã ca | Hạng mục kiểm thử | Kết quả thực đo | Trạng thái |
| :--- | :--- | :--- | :---: |
| `CONC-01` | 20 luồng duyệt song song tranh suất cuối (`topic-slot`, `max_quota = 1`) | `1×200`, `19×409`, `0×403`, `0×500`; `research_topics.status = FULL_QUOTA`, `current_approved_students = 1`, `student_period_memberships` hoạt động = `1`, `0` sinh viên trùng 2 đề tài trong cùng đợt. | **PASS** |
| `CONC-02` | 02 phiên chấm điểm hội đồng ghi song song cùng `@Version = 0` (`topic-defense`) | `1×200`, `1×409`, `0×500`; `evaluation_records.version` tăng đúng lên `1`, không ghi đè âm thầm. | **PASS** |
| `CONC-03` | 02 luồng xác nhận song song 02 lịch hẹn chồng lấn (`14:00–14:40` & `14:20–15:00`) cho cùng `gv01` | `1×200`, `1×409`, `0×500`; đúng `1` lịch `CONFIRMED` trong CSDL và sinh đúng `1` tác vụ `APPOINTMENT_REMINDER` trạng thái `PENDING`. | **PASS** |
| `REC-01` | Khởi động lại `backend` thu hồi tác vụ treo `IN_PROGRESS` quá hạn trên cả 03 bảng nền | Tổng thời gian restart + phục hồi: **`12,25` giây**; `scheduled_jobs -> COMPLETED`, `outbox_events -> DELIVERED`, `faculty_sync_tasks -> COMPLETED`. | **PASS** |
| `REC-02` | Sao lưu `mysqldump --single-transaction`, khôi phục toàn bộ CSDL (đo RTO) và xóa tệp vật lý trong `/var/nckh/files` | Sao lưu **`92,1 KB`** trong **`0,59` giây**; khôi phục toàn bộ CSDL **RTO = `7,33` giây** (`<= 7.200` giây / 2 giờ); truy cập tệp bị xóa trả **`404`**, `attachment_metadata.storage_status` tự cập nhật **`UNAVAILABLE`** (qua `REQUIRES_NEW`) và ghi `audit_logs` hành động **`FILE_MISSING_AFTER_RESTORE`**. | **PASS** |

## Đầu ra nguyên bản

```text
PASS CONC-01: 20 parallel approvals -> 1x200, 19x409, 0x403, 0x500; status=FULL_QUOTA, active_members=1
PASS CONC-02: 2 parallel @Version=0 writes -> 1x200, 1x409; persisted version=1
PASS CONC-03: 2 parallel overlapping appointment confirms -> 1x200, 1x409; confirmed=1, pending APPOINTMENT_REMINDER=1
PASS REC-01: restart recovery in 12.25s -> scheduled_jobs=COMPLETED, outbox_events=DELIVERED, faculty_sync_tasks=COMPLETED
PASS REC-02: mysqldump 92.1 KB in 0.59s, full restore RTO=7.33s (<= 7200s); missing physical file -> 404, storage_status=UNAVAILABLE, audit=FILE_MISSING_AFTER_RESTORE
```

Sau khi hoàn tất, stack `nckh-level3` cùng toàn bộ volume tạm đã được dọn sạch bằng `docker compose -p nckh-level3 down -v`.
