# Kiểm thử NFR của Lâm · 23/12/2026

Đo bằng [`check-nfr-lam.py`](../../scripts/check-nfr-lam.py) trên stack QA sạch `nckh-qa-lam` (cổng `8184`, MySQL 8.0, Mailpit `8124`, ClamAV thật), mã ứng dụng `origin/main` `8f7eb03`. Dữ liệu thô lưu tại [`nfr-raw.json`](nfr-raw.json).

| Ca | Kết quả đo | Đánh giá |
| :--- | :--- | :--- |
| `BG-04`, JUnit `SessionExpirationClockTest` | `3/3` ca đạt: mốc `29p 59s` xác thực và gọi `touchSession()`; mốc `30p 01s` trả `null` và không gọi `touchSession()`; đọc luồng SSE (`touch = false`) không gia hạn phiên. | Đạt. |
| `BG-04`, heartbeat SSE & hết hạn 30 phút (E2E) | Dịch `last_accessed_at` của `sv04` về `2026-12-23 20:57:16.000`, mở `/api/v1/notifications/stream`, nhận `ready` rồi `heartbeat` sau `9,06 s`: `last_accessed_at` giữ nguyên `2026-12-23 20:57:16.000`. Dịch lùi 31 phút (`20:46:27.000`): `GET /api/v1/auth/me` trả `401` và `last_accessed_at` không đổi. | Đạt. |
| `FI-04`, dừng `clamav` trên 04 luồng | CV (`UC 2.3`), Báo cáo (`UC 2.5`), Tài liệu hướng dẫn (`UC 2.17`) và Minh chứng khiếu nại (`UC 2.6`) đều trả `503` (`"Dịch vụ quét tệp chưa sẵn sàng. Tệp đã bị từ chối."`). `attachment_metadata` tăng `0`, thư mục `/var/nckh/files` không có tệp mới hay `.upload` rác. Ghi nhận `4` bản ghi `SCANNER_UNAVAILABLE` trong `audit_logs`, `4` thông báo web (`"Dịch vụ quét mã độc không sẵn sàng"`) và đủ email trên Mailpit (lưu ý tổng `16` email gồm `8` email của lượt chạy này cho `2` Admin và `8` email từ lượt chạy trước khi dừng do lỗi định dạng script). | Đạt. |
| `FI-04`, bật lại `clamav` & rollback sau lưu tệp | Sau khi `clamav` `healthy`, tải CV PDF sạch trả `200` (`cv_file_id = d2a0ebc8-f9a7-478b-b6b5-146a85a3f27b`). Thử nộp PDF `15 MB` với `defense_date = NOW() + 1 SECOND`: trả `409` (`"Đề tài hiện không nhận báo cáo."`), `0` tệp mới tồn đọng, `meta_delta = 0`. *(Nhánh thất bại đúng sau khi quét tệp được kiểm chứng tất định qua `ReportTrackingManagerTest.submissionIsRejectedWhenFileScanFinishesAtDefenseStart`.)* | Đạt. |
| `RCV-04`, sao lưu & khôi phục DB (`RTO`) | `mysqldump --single-transaction`: `81.990` byte trong `1,728 s`; khôi phục toàn bộ `nckh_db`: **RTO = `14,184 s`** (ngưỡng `<= 7.200 s`). | Đạt. |
| `RCV-04`, phát hiện tệp thiếu (`F1`) | Xóa vật lý `F1` (`85d39b6d-...`) rồi gọi tải: trả `404`, `storage_status = UNAVAILABLE`, ghi audit `FILE_MISSING_AFTER_RESTORE` (`{"entityId": "topic-report", "entityType": "RESEARCH_WORKSPACE"}`). | Đạt. |
| `RCV-04`, sai `SHA-256` (`F2`), dọn `.upload` & giữ nguyên `F3` | Sau khi khởi động lại backend, `AttachmentReconciliationService.reconcile()` chạy sau `120,11 s`: `F2` (`9a757afd-...`) chuyển `UNAVAILABLE` + audit `ATTACHMENT_INTEGRITY_FAILED` (`{"reason": "CHECKSUM_MISMATCH"}`); tệp `00000000-0000-4000-8000-000000000001.upload` (`mtime 19:18:49 +0700`) bị xóa; `F3` (`31b8fb7a-...`) tải `200`, `storage_status = AVAILABLE`, khớp `SHA-256` `cb7a1e49693ea6a5b53396f4bc39e767e14008afb941b7fab5870d2a0e1f0b07`. | Đạt. |

## Ghi nhận thêm

- Trong lần chạy `FI-04`, container `mailpit` không bị xóa giữa hai lần chạy script nên tổng số email có tiêu đề cảnh báo máy quét trên Mailpit là `16` (`2` tài khoản Admin × `4` luồng × `2` lượt). Số thông báo web và số dòng audit của lượt chạy này trên DB sạch đều đúng `4`.
