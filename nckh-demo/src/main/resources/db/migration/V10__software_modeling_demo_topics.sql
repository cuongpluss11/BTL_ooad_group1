-- Additional sample topics for the demo catalog.
START TRANSACTION;

INSERT INTO research_topics(topic_id,period_id,supervisor_id,topic_code,title,research_area,
    description_and_objectives,selection_criteria,expected_products,max_quota,is_core_locked,status) VALUES
('topic-uml-state','period-registration','gv01','NCKH-007',
    'Kiểm chứng vòng đời nghiệp vụ bằng biểu đồ trạng thái UML','Mô hình hóa phần mềm',
    'Mô hình hóa vòng đời yêu cầu duyệt và ghi danh. Kiểm tra trạng thái không thể đạt tới, nhánh cụt và luật chuyển trạng thái bằng tập kịch bản đối chiếu.',
    'Có kiến thức cơ bản về UML và kiểm thử phần mềm.',
    'Bộ biểu đồ trạng thái UML, tập kịch bản kiểm thử và báo cáo lỗi mô hình.',3,1,'APPROVED'),
('topic-uml-trace','period-registration','gv02','NCKH-008',
    'Đối soát biểu đồ lớp và biểu đồ tuần tự UML với hỗ trợ LLM','Mô hình hóa phần mềm',
    'Đối chiếu thông điệp trong biểu đồ tuần tự với thao tác, kiểu dữ liệu và quan hệ trong biểu đồ lớp. Đánh giá độ chính xác của LLM trên bộ lỗi được gắn nhãn.',
    'Có thể đọc PlantUML và xây dựng kịch bản đánh giá.',
    'Tập biểu đồ tham chiếu, công cụ đối soát thử nghiệm và kết quả đánh giá.',3,1,'APPROVED'),
('topic-bpmn-model','period-registration','gv01','NCKH-009',
    'Chuyển quy trình BPMN thành ca sử dụng và mô hình miền','Mô hình hóa phần mềm',
    'Ánh xạ tác nhân, bước nghiệp vụ, điểm quyết định và dữ liệu trong BPMN sang ca sử dụng UML, biểu đồ lớp miền và ma trận truy vết yêu cầu.',
    'Quan tâm đến phân tích nghiệp vụ và thiết kế hướng đối tượng.',
    'Mẫu ánh xạ, bộ ví dụ BPMN/UML và ma trận truy vết.',4,1,'APPROVED');

INSERT INTO shift_topics(shift_id,topic_id)
SELECT s.shift_id,t.topic_id FROM registration_shifts s JOIN research_topics t ON t.period_id=s.period_id
WHERE s.shift_id='shift-demo' AND s.status IN ('OPEN','UPCOMING')
    AND t.topic_id IN ('topic-uml-state','topic-uml-trace','topic-bpmn-model');

COMMIT;
