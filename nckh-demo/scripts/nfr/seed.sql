-- Dữ liệu thử cho kiểm thử phi chức năng, đúng quy mô mục 5.1 của Đặc tả bổ sung:
-- 10.000 sinh viên, 500 giảng viên, 300 đề tài mở đăng ký. Chỉ nạp vào stack tạm do nfr_test.py dựng.
-- Phiên đăng nhập được nạp sẵn để phép đo tải không bị lẫn thời gian băm mật khẩu.
SET NAMES utf8mb4;
SET SESSION cte_max_recursion_depth = 20000;
SET @now = NOW(3);
SET @hash = (SELECT password_hash FROM accounts WHERE account_id='gv01');

CREATE TABLE nfr_seq (n INT NOT NULL PRIMARY KEY);
INSERT INTO nfr_seq WITH RECURSIVE s(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM s WHERE n<10000) SELECT n FROM s;

INSERT INTO accounts(account_id,username,password_hash,email,full_name,department)
SELECT CONCAT('nfr-sv-',LPAD(n,5,'0')),CONCAT('nfrsv',LPAD(n,5,'0')),@hash,CONCAT('nfrsv',n,'@uet.demo'),
    CONCAT('Sinh viên thử ',n),'Khoa Công nghệ thông tin' FROM nfr_seq;
INSERT INTO accounts(account_id,username,password_hash,email,full_name,department)
SELECT CONCAT('nfr-gv-',LPAD(n,5,'0')),CONCAT('nfrgv',LPAD(n,5,'0')),@hash,CONCAT('nfrgv',n,'@uet.demo'),
    CONCAT('Giảng viên thử ',n),'Khoa Công nghệ thông tin' FROM nfr_seq WHERE n<=500;
INSERT INTO account_roles(account_role_id,account_id,role_id)
SELECT CONCAT('nfr-rs-',LPAD(n,5,'0')),CONCAT('nfr-sv-',LPAD(n,5,'0')),'role-STUDENT' FROM nfr_seq;
INSERT INTO account_roles(account_role_id,account_id,role_id)
SELECT CONCAT('nfr-rg-',LPAD(n,5,'0')),CONCAT('nfr-gv-',LPAD(n,5,'0')),'role-LECTURER' FROM nfr_seq WHERE n<=500;
INSERT INTO student_profiles(profile_id,account_id,student_code,class_name,academic_year,gpa,cpa)
SELECT CONCAT('nfr-ps-',LPAD(n,5,'0')),CONCAT('nfr-sv-',LPAD(n,5,'0')),CONCAT('NFR',LPAD(n,5,'0')),'K69-NFR','2024–2028',3.20,3.20
FROM nfr_seq;
INSERT INTO staff_profiles(staff_profile_id,account_id,lecturer_code)
SELECT CONCAT('nfr-pg-',LPAD(n,5,'0')),CONCAT('nfr-gv-',LPAD(n,5,'0')),CONCAT('NFRGV',LPAD(n,5,'0')) FROM nfr_seq WHERE n<=500;

INSERT INTO research_periods(period_id,period_name,academic_year,proposal_start_date,proposal_end_date,approval_end_date,
    registration_start_date,registration_end_date,report_deadline,defense_date,result_publish_date,status) VALUES
('nfr-period','Đợt thử tải đăng ký','2026–2027',@now-INTERVAL 30 DAY,@now-INTERVAL 12 DAY,@now-INTERVAL 7 DAY,@now-INTERVAL 3 DAY,
    @now+INTERVAL 12 DAY,@now+INTERVAL 56 DAY,@now+INTERVAL 65 DAY,@now+INTERVAL 71 DAY,'REGISTRATION_OPEN'),
('nfr-exec','Đợt thử nộp báo cáo','2026–2027',@now-INTERVAL 60 DAY,@now-INTERVAL 53 DAY,@now-INTERVAL 49 DAY,@now-INTERVAL 46 DAY,
    @now-INTERVAL 38 DAY,@now+INTERVAL 15 DAY,@now+INTERVAL 22 DAY,@now+INTERVAL 28 DAY,'IN_EXECUTION');
INSERT INTO registration_shifts(shift_id,period_id,shift_name,open_time,close_time,status)
VALUES('nfr-shift','nfr-period','Ca thử tải',@now-INTERVAL 2 DAY,@now+INTERVAL 10 DAY,'OPEN');

INSERT INTO research_topics(topic_id,period_id,supervisor_id,topic_code,title,research_area,description_and_objectives,
    max_quota,current_approved_students,is_core_locked,status)
SELECT CONCAT('nfr-topic-',LPAD(n,3,'0')),'nfr-period',CONCAT('nfr-gv-',LPAD(n,5,'0')),CONCAT('NFR-',LPAD(n,3,'0')),
    CONCAT(ELT(1+n%4,'Tối ưu mô hình ','Phân tích dữ liệu ','Trợ lý tra cứu ','Giám sát cảm biến '),n),
    ELT(1+n%5,'Khoa học dữ liệu','Trí tuệ nhân tạo','Kỹ thuật phần mềm','Internet vạn vật','Hệ thống thông tin'),
    REPEAT('Mô tả và mục tiêu của đề tài thử. ',10),5,0,TRUE,'APPROVED'
FROM nfr_seq WHERE n<=300;
INSERT INTO shift_topics(shift_id,topic_id) SELECT 'nfr-shift',topic_id FROM research_topics WHERE period_id='nfr-period';

INSERT INTO research_topics(topic_id,period_id,supervisor_id,topic_code,title,research_area,description_and_objectives,
    max_quota,current_approved_students,is_core_locked,status)
SELECT CONCAT('nfr-exec-',LPAD(n,2,'0')),'nfr-exec',CONCAT('nfr-gv-',LPAD(490+n,5,'0')),CONCAT('NFR-E',LPAD(n,2,'0')),
    CONCAT('Đề tài thử nộp báo cáo ',n),'Kỹ thuật phần mềm','Đề tài dùng để đo tải lên và tải xuống tệp.',3,1,TRUE,'IN_PROGRESS'
FROM nfr_seq WHERE n<=10;
INSERT INTO student_period_memberships(membership_id,student_id,period_id,topic_id)
SELECT CONCAT('nfr-mem-',n),CONCAT('nfr-sv-',LPAD(9950+n,5,'0')),'nfr-exec',CONCAT('nfr-exec-',LPAD(n,2,'0')) FROM nfr_seq WHERE n<=10;

-- 500 sinh viên tra cứu (5001–5500) có sẵn 3 đơn cũ và 20 thông báo, để danh sách không rỗng.
INSERT INTO topic_registrations(registration_id,topic_id,student_id,period_id,profile_snapshot_json,status,approved_or_rejected_at)
SELECT CONCAT('nfr-old-',s.n,'-',k.n),CONCAT('nfr-topic-',LPAD(1+(s.n*k.n)%300,3,'0')),CONCAT('nfr-sv-',LPAD(5000+s.n,5,'0')),
    'nfr-period','{}','REJECTED',@now FROM nfr_seq s JOIN nfr_seq k ON k.n<=3 WHERE s.n<=500;
INSERT INTO notifications(notification_id,title,content,notification_type,target_path)
SELECT CONCAT('nfr-note-',n),CONCAT('Thông báo thử ',n),'Nội dung thông báo thử.','WEB','#notifications' FROM nfr_seq WHERE n<=20;
INSERT INTO notification_recipients(recipient_id,notification_id,account_id,web_delivery_status,email_delivery_status)
SELECT CONCAT('nfr-rcp-',s.n,'-',k.n),CONCAT('nfr-note-',k.n),CONCAT('nfr-sv-',LPAD(5000+s.n,5,'0')),'DELIVERED','SKIPPED'
FROM nfr_seq s JOIN nfr_seq k ON k.n<=20 WHERE s.n<=500;

-- Mã phiên gốc: 'nfr-sv-00001-' hoặc 'nfr-gv-00001-' thêm 'x' cho đủ 43 ký tự (khớp tai.js và nfr_test.py).
INSERT INTO user_sessions(session_token_hash,account_id,active_roles_json,last_accessed_at)
SELECT SHA2(RPAD(CONCAT('nfr-sv-',LPAD(n,5,'0'),'-'),43,'x'),256),CONCAT('nfr-sv-',LPAD(n,5,'0')),'["STUDENT"]',@now FROM nfr_seq;
INSERT INTO user_sessions(session_token_hash,account_id,active_roles_json,last_accessed_at)
SELECT SHA2(RPAD(CONCAT('nfr-gv-',LPAD(n,5,'0'),'-'),43,'x'),256),CONCAT('nfr-gv-',LPAD(n,5,'0')),'["LECTURER"]',@now
FROM nfr_seq WHERE n<=500;

UPDATE system_configs SET config_value='nfr-period' WHERE config_key='current_research_period';
DROP TABLE nfr_seq;
ANALYZE TABLE accounts,research_topics,topic_registrations,notification_recipients,user_sessions;
