-- Bộ dữ liệu giả lập của Nhóm 1, dùng cùng mật khẩu demo với salt BCrypt riêng.
SET @now = NOW(3);
INSERT INTO roles(role_id,role_code,role_name) VALUES
('role-STUDENT','STUDENT','Sinh viên'),
('role-LECTURER','LECTURER','Giảng viên'),
('role-COUNCIL_MEMBER','COUNCIL_MEMBER','Thành viên Hội đồng'),
('role-DEAN','DEAN','Trưởng khoa'),
('role-ADMIN','ADMIN','Quản trị viên');
INSERT INTO accounts(account_id,username,password_hash,email,full_name,department) VALUES
('admin01','admin01','$2a$10$oTJslTLWV7GS5uljOirnYu29GtUq7awAuU7LRT9hBsDCX0PX7QJKC','admin01@uet.demo','Nguyễn Quang Minh','Khoa Công nghệ thông tin'),
('admin02','admin02','$2a$10$Rd2V5Coq7C76M.RETax2LupqhzUrR1cAjDd27a5FRJp4O1vjVCjSW','admin02@uet.demo','Trần Phương Linh','Khoa Công nghệ thông tin'),
('dean01','dean01','$2a$10$3vJ3tZo2Gr1BFHG3PjJ3WedUrftQIvLh2Q1yQzKWI3jN5Qsu1YlLq','dean01@uet.demo','PGS.TS. Lê Hoàng Anh','Khoa Công nghệ thông tin'),
('gv01','gv01','$2a$10$rsqr9PyZwIM.2iQps.wJNeiciVfTRpyAuQXN7r2ujalYMaA9QMfJq','gv01@uet.demo','TS. Nguyễn Hà My','Khoa Công nghệ thông tin'),
('gv02','gv02','$2a$10$UldXQnxA9dXssm.POWG2S.pdqrt/p20GrNjVfhtNMmBVxRYelivvG','gv02@uet.demo','TS. Trần Minh Đức','Khoa Công nghệ thông tin'),
('hd01','hd01','$2a$10$29Pmpu83BRMTzG.TJUXlWu/HX7K9idDg5P1vP6T.UJ/XbenwVACbu','hd01@uet.demo','TS. Hoàng Thu Trang','Khoa Công nghệ thông tin'),
('hd02','hd02','$2a$10$qAmZcIVbTMRBZVmG5TOX..uhw6Ad3CXQjifPkRD1MoU9LYzAMOlI2','hd02@uet.demo','TS. Vũ Quốc Huy','Khoa Công nghệ thông tin'),
('hd03','hd03','$2a$10$DaeDjhbsThpKNURKziDMTeNvnT9BLxqI/vQ/Ii65azPkYYnHFuJPy','hd03@uet.demo','TS. Phạm Thùy Dương','Khoa Công nghệ thông tin'),
('sv01','sv01','$2a$10$wmvdoBBdhSJIlSpmvnF1w.LAhEv6wn0omHRDHqCyO9YiKQNw6PPNK','sv01@uet.demo','Nguyễn An','Khoa Công nghệ thông tin'),
('sv02','sv02','$2a$10$ANQ9av3xVh/WbG9cwRe55OmfwVL.ku78rnXtkwVfLCq7CjylMuYPy','sv02@uet.demo','Trần Bình','Khoa Công nghệ thông tin'),
('sv03','sv03','$2a$10$JdW4rRHXahbtf2Z07WkiLO63A4bBkAthUTvcmSgGvL/5ntL5ZNWFq','sv03@uet.demo','Lê Chi','Khoa Công nghệ thông tin');
INSERT INTO account_roles(account_role_id,account_id,role_id) VALUES
('admin01-ADMIN','admin01','role-ADMIN'),
('admin02-ADMIN','admin02','role-ADMIN'),
('dean01-DEAN','dean01','role-DEAN'),
('dean01-LECTURER','dean01','role-LECTURER'),
('dean01-COUNCIL_MEMBER','dean01','role-COUNCIL_MEMBER'),
('gv01-LECTURER','gv01','role-LECTURER'),
('gv01-COUNCIL_MEMBER','gv01','role-COUNCIL_MEMBER'),
('gv02-LECTURER','gv02','role-LECTURER'),
('gv02-COUNCIL_MEMBER','gv02','role-COUNCIL_MEMBER'),
('hd01-COUNCIL_MEMBER','hd01','role-COUNCIL_MEMBER'),
('hd02-COUNCIL_MEMBER','hd02','role-COUNCIL_MEMBER'),
('hd03-COUNCIL_MEMBER','hd03','role-COUNCIL_MEMBER'),
('sv01-STUDENT','sv01','role-STUDENT'),
('sv02-STUDENT','sv02','role-STUDENT'),
('sv03-STUDENT','sv03','role-STUDENT');
INSERT INTO student_profiles(profile_id,account_id,student_code,class_name,academic_year) VALUES
('profile-sv01','sv01','24020001','K69-CA-CLC','2024–2028'),
('profile-sv02','sv02','24020002','K69-CA-CLC','2024–2028'),
('profile-sv03','sv03','24020003','K69-CA-CLC','2024–2028');
INSERT INTO staff_profiles(staff_profile_id,account_id,lecturer_code,general_schedule_note) VALUES
('staff-admin01','admin01',NULL,'Trao đổi theo lịch hẹn đã xác nhận.'),
('staff-admin02','admin02',NULL,'Trao đổi theo lịch hẹn đã xác nhận.'),
('staff-dean01','dean01','DEAN01','Trao đổi theo lịch hẹn đã xác nhận.'),
('staff-gv01','gv01','GV01','Trao đổi theo lịch hẹn đã xác nhận.'),
('staff-gv02','gv02','GV02','Trao đổi theo lịch hẹn đã xác nhận.'),
('staff-hd01','hd01',NULL,'Trao đổi theo lịch hẹn đã xác nhận.'),
('staff-hd02','hd02',NULL,'Trao đổi theo lịch hẹn đã xác nhận.'),
('staff-hd03','hd03',NULL,'Trao đổi theo lịch hẹn đã xác nhận.');
INSERT INTO research_periods(period_id,period_name,academic_year,proposal_start_date,proposal_end_date,approval_end_date,registration_start_date,registration_end_date,report_deadline,defense_date,result_publish_date,status) VALUES
('period-proposal','Đợt mở đề xuất','2026–2027',@now - INTERVAL 3 DAY,@now + INTERVAL 14 DAY,@now + INTERVAL 17 DAY,@now + INTERVAL 18 DAY,@now + INTERVAL 25 DAY,@now + INTERVAL 70 DAY,@now + INTERVAL 80 DAY,@now + INTERVAL 90 DAY,'PROPOSAL_OPEN'),
('period-registration','Đợt đăng ký đề tài','2026–2027',@now - INTERVAL 30 DAY,@now - INTERVAL 12 DAY,@now - INTERVAL 7 DAY,@now - INTERVAL 3 DAY,@now + INTERVAL 12 DAY,@now + INTERVAL 56 DAY,@now + INTERVAL 65 DAY,@now + INTERVAL 71 DAY,'REGISTRATION_OPEN'),
('period-execution','Đợt thực hiện nghiên cứu','2026–2027',@now - INTERVAL 60 DAY,@now - INTERVAL 53 DAY,@now - INTERVAL 49 DAY,@now - INTERVAL 46 DAY,@now - INTERVAL 38 DAY,@now + INTERVAL 15 DAY,@now + INTERVAL 22 DAY,@now + INTERVAL 28 DAY,'IN_EXECUTION'),
('period-defense','Đợt nghiệm thu','2026–2027',@now - INTERVAL 150 DAY,@now - INTERVAL 140 DAY,@now - INTERVAL 132 DAY,@now - INTERVAL 130 DAY,@now - INTERVAL 120 DAY,@now - INTERVAL 4 DAY,@now - INTERVAL 1 DAY,@now + INTERVAL 11 DAY,'DEFENSE_PHASE'),
('period-results','Đợt công bố kết quả','2026–2027',@now - INTERVAL 180 DAY,@now - INTERVAL 170 DAY,@now - INTERVAL 165 DAY,@now - INTERVAL 164 DAY,@now - INTERVAL 155 DAY,@now - INTERVAL 15 DAY,@now - INTERVAL 8 DAY,@now - INTERVAL 1 DAY,'RESULTS_PUBLISHED');
INSERT INTO registration_shifts(shift_id,period_id,shift_name,open_time,close_time,status) VALUES
('shift-demo','period-registration','Ca đăng ký đang mở',@now - INTERVAL 2 DAY,@now + INTERVAL 10 DAY,'OPEN');
INSERT INTO scheduled_jobs(job_id,job_type,target_id,scheduled_at) VALUES
('job-shift-demo','SHIFT_CLOSE','shift-demo',@now + INTERVAL 10 DAY),
('job-period-0-3','PERIOD_REFRESH','period-proposal',@now + INTERVAL 18 DAY),
('job-period-0-4','PERIOD_REFRESH','period-proposal',@now + INTERVAL 25 DAY),
('job-period-0-5','REPORT_DEADLINE','period-proposal',@now + INTERVAL 70 DAY),
('job-period-0-7','PERIOD_REFRESH','period-proposal',@now + INTERVAL 90 DAY),
('job-period-1-4','PERIOD_REFRESH','period-registration',@now + INTERVAL 12 DAY),
('job-period-1-5','REPORT_DEADLINE','period-registration',@now + INTERVAL 56 DAY),
('job-period-1-7','PERIOD_REFRESH','period-registration',@now + INTERVAL 71 DAY),
('job-period-2-5','REPORT_DEADLINE','period-execution',@now + INTERVAL 15 DAY),
('job-period-2-7','PERIOD_REFRESH','period-execution',@now + INTERVAL 28 DAY),
('job-period-3-7','PERIOD_REFRESH','period-defense',@now + INTERVAL 11 DAY);
INSERT INTO research_topics(topic_id,period_id,supervisor_id,topic_code,title,research_area,description_and_objectives,max_quota,current_approved_students,is_core_locked,final_defense_score,status) VALUES
('topic-slot','period-registration','gv01','NCKH-001','Phân tích chất lượng không khí đô thị','Khoa học dữ liệu','Xây dựng mô hình phân tích và dự báo chất lượng không khí từ dữ liệu cảm biến.',1,0,1,NULL,'APPROVED'),
('topic-other','period-registration','gv02','NCKH-002','Trợ lý tra cứu học liệu tiếng Việt','Trí tuệ nhân tạo','Nghiên cứu truy xuất tài liệu trong kho học liệu tiếng Việt.',3,0,1,NULL,'APPROVED'),
('topic-pending','period-proposal','gv01','NCKH-003','Tối ưu lịch sử dụng phòng thí nghiệm','Kỹ thuật phần mềm','Mô hình hóa ràng buộc và đánh giá phương án lập lịch.',2,0,0,NULL,'PENDING_APPROVAL'),
('topic-report','period-execution','gv01','NCKH-004','Giám sát vi khí hậu trong khuôn viên','Internet vạn vật','Đo và phân tích biến thiên nhiệt độ và độ ẩm bằng IoT.',3,1,1,NULL,'IN_PROGRESS'),
('topic-defense','period-defense','gv01','NCKH-005','Phát hiện bất thường trong chuỗi thời gian','Khoa học dữ liệu','So sánh các thuật toán phát hiện bất thường trên chuỗi thời gian.',3,1,1,NULL,'UNDER_EVALUATION'),
('topic-appeal','period-results','gv02','NCKH-006','Bản đồ tiếp cận dịch vụ công','Hệ thống thông tin','Tổng hợp dữ liệu mở và trực quan hóa mức độ tiếp cận.',3,1,1,7.5,'EVALUATED');
INSERT INTO shift_topics(shift_id,topic_id) VALUES ('shift-demo','topic-slot'),('shift-demo','topic-other');
INSERT INTO student_period_memberships(membership_id,student_id,period_id,topic_id) VALUES
('member-report','sv01','period-execution','topic-report'),('member-defense','sv01','period-defense','topic-defense'),('member-appeal','sv01','period-results','topic-appeal');
INSERT INTO council_assignments(assignment_id,topic_id,council_member_id,assigned_by_dean_id,council_type) VALUES
('assign-defense-1','topic-defense','hd01','dean01','DEFENSE'),
('assign-defense-2','topic-defense','hd02','dean01','DEFENSE'),
('assign-initial-1','topic-appeal','hd01','dean01','DEFENSE');
INSERT INTO evaluation_records(evaluation_id,topic_id,assignment_id,evaluator_id,evaluation_round,score,comment,is_finalized) VALUES
('score-demo','topic-defense','assign-defense-1','hd01','INITIAL_DEFENSE',7.0,'Điểm mẫu để trình diễn ghi đồng thời.',TRUE),
('score-appeal-original','topic-appeal','assign-initial-1','hd01','INITIAL_DEFENSE',7.5,'Điểm nghiệm thu ban đầu.',TRUE);
INSERT INTO system_configs(config_key,config_value,data_type,description) VALUES
('max_upload_mb.CV','5','INTEGER','Giới hạn CV'),
('max_upload_mb.PROGRESS_REPORT','50','INTEGER','Giới hạn báo cáo'),
('max_upload_mb.GUIDANCE_DOC','50','INTEGER','Giới hạn tài liệu hướng dẫn'),
('max_upload_mb.APPEAL_EVIDENCE','50','INTEGER','Giới hạn minh chứng'),
('working_day_holidays','01-01,04-30,05-01,09-02','STRING','Ngày nghỉ cố định. Bổ sung kỳ nghỉ theo lịch năm bằng YYYY-MM-DD.'),
('report_reminder_cooldown_hours','24','INTEGER','Khoảng cách tối thiểu giữa các lần nhắc nộp');
