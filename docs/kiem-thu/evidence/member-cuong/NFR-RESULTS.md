# Kiểm thử NFR của Cường · 03f612d

| Ca | Kết quả đo | Đánh giá |
|---|---|---|
| BG-02 | Đợt mới có 5 job PENDING. Sau khi dịch hạn và job, đợt chuyển DEFENSE_PHASE sau 1,71 s, có PERIOD_PHASE_CHANGED. Hai loại báo cáo được đánh NOT_SUBMITTED. Nộp sau hạn trả 201 và LATE. | Đạt ngưỡng 60 s. Xem [đầu ra](BG-02.txt). |
| FI-02 | HTTP 200 và hồ sơ đọc lại giữ nguyên trong 4/4 trường hợp. Cảnh báo phân biệt 404 với lỗi kết nối. Khi thiếu trường bắt buộc, cảnh báo chỉ nói chưa thể lấy dữ liệu. | Đạt về bảo toàn hồ sơ qua API. Cảnh báo thiếu trường chưa chỉ rõ nguyên nhân. Xem [bốn phản hồi](FI-02.jsonl). |
| RCV-01 | Sau docker kill, health UP sau 13,55 s. Hai hàng đăng ký và điểm đã trả thành công giữ nguyên mọi cột. Job, outbox và task đồng bộ lần lượt đạt COMPLETED, DELIVERED, COMPLETED. | Chưa đạt tiêu chí audit. Truy vấn hai event chỉ thấy SYSTEM_JOB_FALLBACK_RECOVERY. Xem [đối soát](RCV-01.txt) và [audit](RCV-audit.txt). |
