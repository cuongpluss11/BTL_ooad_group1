-- Keep account and topic IDs so existing demo registrations and reports retain their links.
START TRANSACTION;

UPDATE accounts a
JOIN student_profiles p ON p.account_id = a.account_id
JOIN (
    SELECT 'sv01' AS account_id, '24020052' AS student_code, 'Nguyễn Mạnh Cường' AS full_name
    UNION ALL SELECT 'sv02', '24020196', 'Nguyễn Tuấn Lâm'
    UNION ALL SELECT 'sv03', '24020214', 'Hoàng Xuân Lực'
) AS demo ON demo.account_id = a.account_id
SET a.username = demo.student_code, a.full_name = demo.full_name,
    a.email = CONCAT(demo.student_code, '@uet.demo'), p.student_code = demo.student_code;

INSERT INTO accounts(account_id,username,password_hash,email,full_name,department)
SELECT demo.account_id, demo.student_code, a.password_hash, CONCAT(demo.student_code, '@uet.demo'),
       demo.full_name, a.department
FROM accounts a
CROSS JOIN (
    SELECT 'sv04' AS account_id, '24020097' AS student_code, 'Vũ Việt Dũng' AS full_name
    UNION ALL SELECT 'sv05', '24020025', 'Tạ Duy Anh'
) AS demo
WHERE a.account_id = 'sv01';

INSERT INTO account_roles(account_role_id,account_id,role_id) VALUES
('sv04-STUDENT','sv04','role-STUDENT'), ('sv05-STUDENT','sv05','role-STUDENT');

INSERT INTO student_profiles(profile_id,account_id,student_code,class_name,academic_year) VALUES
('profile-sv04','sv04','24020097','K69-CA-CLC','2024–2028'),
('profile-sv05','sv05','24020025','K69-CA-CLC','2024–2028');

UPDATE research_topics SET
    title = 'Sinh mô hình quy hoạch nguyên hỗn hợp từ mô tả bằng LLM',
    research_area = 'LLM và tối ưu hóa toán học',
    description_and_objectives = 'Dùng LLM chuyển mô tả bài toán thành biến, hàm mục tiêu và ràng buộc MILP. Đối chiếu tính khả thi và độ lệch tối ưu với mô hình tham chiếu qua bộ giải.'
WHERE topic_id = 'topic-slot';

UPDATE research_topics SET
    title = 'Đánh giá khả năng lập mô hình tối ưu của LLM',
    research_area = 'Đánh giá LLM',
    description_and_objectives = 'Xây dựng bộ bài toán quy hoạch tuyến tính có đáp án và mô hình chuẩn. So sánh độ đúng của ràng buộc, tỷ lệ giải được và kết quả khi đổi cách diễn đạt đề bài.'
WHERE topic_id = 'topic-other';

UPDATE research_topics SET
    title = 'Trích xuất yêu cầu phần mềm và dựng ca sử dụng bằng LLM',
    research_area = 'LLM và mô hình hóa yêu cầu',
    description_and_objectives = 'Chuyển đặc tả tiếng Việt thành tác nhân, ca sử dụng và luồng ngoại lệ. Đánh giá độ bao phủ và khả năng truy vết về câu yêu cầu nguồn.'
WHERE topic_id = 'topic-pending';

UPDATE research_topics SET
    title = 'Sửa mô hình tối ưu do LLM sinh bằng phản hồi từ bộ giải',
    research_area = 'LLM và tối ưu hóa toán học',
    description_and_objectives = 'Đưa lỗi cú pháp và tập ràng buộc xung đột từ bộ giải vào vòng lặp hiệu chỉnh. Đo tỷ lệ khôi phục tính khả thi và số lượt hiệu chỉnh trên bài toán lập lịch.'
WHERE topic_id = 'topic-report';

UPDATE research_topics SET
    title = 'Đánh giá độ tin cậy của LLM khi chấm lời giải tối ưu hóa',
    research_area = 'Đánh giá LLM',
    description_and_objectives = 'So sánh điểm do LLM chấm với bộ kiểm tra ràng buộc và nghiệm tham chiếu. Đo độ đồng thuận, sai lệch khi đảo thứ tự và tỷ lệ chấp nhận nghiệm sai.'
WHERE topic_id = 'topic-defense';

UPDATE research_topics SET
    title = 'Phát hiện mâu thuẫn yêu cầu phần mềm bằng LLM và mô hình miền',
    research_area = 'LLM và mô hình hóa yêu cầu',
    description_and_objectives = 'Kết hợp LLM với mô hình lớp và trạng thái để phát hiện quy tắc thiếu hoặc xung đột. Đánh giá cảnh báo theo bộ yêu cầu có lỗi được chuyên gia gắn nhãn.'
WHERE topic_id = 'topic-appeal';

COMMIT;
