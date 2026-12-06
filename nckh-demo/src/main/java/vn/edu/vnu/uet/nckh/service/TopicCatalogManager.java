package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class TopicCatalogManager {
    private static final String VISIBLE = "('APPROVED','FULL_QUOTA','IN_PROGRESS','UNDER_EVALUATION','EVALUATED','UNDER_APPEAL')";
    private static final String SUMMARY = """
        SELECT t.topic_id,t.topic_code,t.title,t.research_area,t.description_and_objectives,t.selection_criteria,
        t.expected_products,t.status,t.is_core_locked,t.max_quota,t.current_approved_students,p.period_id,p.period_name,
        p.result_publish_date,t.supervisor_id,a.full_name AS supervisor_name,
        EXISTS(SELECT 1 FROM shift_topics st JOIN registration_shifts s USING(shift_id)
          WHERE st.topic_id=t.topic_id AND s.status='OPEN' AND CURRENT_TIMESTAMP(3)>=s.open_time
          AND CURRENT_TIMESTAMP(3)<s.close_time) AS is_registration_open
        FROM research_topics t JOIN research_periods p USING(period_id) JOIN accounts a ON a.account_id=t.supervisor_id
        """;
    private final ResearchTopicDB db;
    private final UserDB users;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    TopicCatalogManager(ResearchTopicDB db, UserDB users, IFileSecurityAndStorageSystem files, INotificationSystem notify,
                        IAuditLogSystem audit, Clock clock) {
        this.db=db; this.users=users; this.files=files; this.notify=notify; this.audit=audit; this.clock=clock;
    }

    public record TopicInput(String periodId, String title, String researchArea, String description,
                             String selectionCriteria, String expectedProducts, Integer maxQuota) {}
    public record Page(List<Map<String,Object>> items, int page, int pageSize, int total) {}

    public Page search(String q, String area, String period, String status, int page) {
        String where = " WHERE t.status IN "+VISIBLE+"""
             AND (t.title LIKE ? OR t.topic_code LIKE ? OR a.full_name LIKE ? OR t.research_area LIKE ?)
             AND (?='' OR t.research_area LIKE ?) AND (?='' OR t.period_id=?) AND (?='' OR t.status=?)
            """;
        String term = "%"+q+"%", filter = "%"+area+"%";
        int offset = Math.clamp(page,0,1000);
        var results=db.list(SUMMARY+where+" ORDER BY t.topic_code LIMIT 12 OFFSET ?",
            term,term,term,term,area,filter,period,period,status,status,offset*12);
        int total = db.count("""
            SELECT COUNT(*) FROM research_topics t JOIN accounts a ON a.account_id=t.supervisor_id
            """+where,term,term,term,term,area,filter,period,period,status,status);
        return new Page(results,offset,12,total);
    }

    public List<Map<String,Object>> own(String lecturer) {
        return db.list(SUMMARY+" WHERE t.supervisor_id=? ORDER BY t.topic_code",lecturer);
    }

    public Map<String,Object> detail(String id, PrincipalAccount actor) {
        var topic = db.one(SUMMARY+" WHERE t.topic_id=? AND t.status IN "+VISIBLE,id);
        topic.put("guidance_files",db.guidanceFiles(id,false));
        if (actor != null && !actor.has("ADMIN")) {
            boolean published = !LocalDateTime.now(clock).isBefore(time(topic,"result_publish_date"));
            boolean student = actor.has("STUDENT") && published && db.member(actor.id(),id);
            boolean staff = actor.has("DEAN") || actor.id().equals(topic.get("supervisor_id")) ||
                (actor.has("COUNCIL_MEMBER") && db.count("SELECT COUNT(*) FROM council_assignments WHERE topic_id=? AND council_member_id=?",id,actor.id())>0);
            if (student || staff) topic.putAll(db.one("SELECT final_defense_score FROM research_topics WHERE topic_id=?",id));
        }
        return topic;
    }

    public IFileSecurityAndStorageSystem.Download file(String id, String file) {
        db.one("SELECT topic_id FROM research_topics WHERE topic_id=? AND status IN "+VISIBLE,id);
        return files.load("TOPIC",id,file);
    }

    public List<Map<String,Object>> ownFiles(String actor,String topic) {
        require(actor.equals(db.one("SELECT supervisor_id FROM research_topics WHERE topic_id=?",topic).get("supervisor_id")),
            HttpStatus.FORBIDDEN,"Bạn không hướng dẫn đề tài này.");
        return db.guidanceFiles(topic,false);
    }

    @Transactional
    public void removeFile(String actor,String topic,String file) {
        require(actor.equals(db.lockTopic(topic).get("supervisor_id")),HttpStatus.FORBIDDEN,"Bạn không hướng dẫn đề tài này.");
        files.remove("TOPIC",topic,file);
        audit.record(actor,"TOPIC_GUIDANCE_REMOVED","ResearchTopic",topic,Map.of("fileId",file));
    }

    @Transactional
    public String propose(String actor, TopicInput input, IFileSecurityAndStorageSystem.Upload upload) {
        var period = db.lockPeriod(text(input.periodId(),36,"Đợt"));
        var now=LocalDateTime.now(clock);
        require(!"DRAFT".equals(period.get("status")) && !now.isBefore(time(period,"proposal_start_date")) &&
            now.isBefore(time(period,"proposal_end_date")),HttpStatus.CONFLICT,"Đợt đang ngoài thời gian nhận đề xuất.");
        String topic=id();
        db.run("""
            INSERT INTO research_topics(topic_id,period_id,supervisor_id,topic_code,title,research_area,
            description_and_objectives,selection_criteria,expected_products,max_quota) VALUES(?,?,?,?,?,?,?,?,?,?)
            """,topic,input.periodId(),actor,"NCKH-"+topic.substring(0,8).toUpperCase(java.util.Locale.ROOT),
            title(input),area(input),description(input),optional(input.selectionCriteria(),10000),optional(input.expectedProducts(),10000),quota(input));
        if (upload != null) files.store(actor,"TOPIC",topic,IFileSecurityAndStorageSystem.Purpose.GUIDANCE_DOC,upload);
        notify.send(actor,users.activeWithRole("COUNCIL_MEMBER"),"Đề xuất nghiên cứu mới",input.title(),"WEB");
        audit.record(actor,"TOPIC_PROPOSED","ResearchTopic",topic,Map.of("title",title(input)));
        return topic;
    }

    @Transactional
    public void edit(String actor, String topicId, TopicInput input, IFileSecurityAndStorageSystem.Upload upload) {
        var topic=db.lockTopic(topicId);
        require(actor.equals(topic.get("supervisor_id")),HttpStatus.FORBIDDEN,"Chỉ giảng viên hướng dẫn được cập nhật đề tài.");
        require(!"REJECTED".equals(topic.get("status")),HttpStatus.CONFLICT,"Đề tài đã bị từ chối.");
        if (flag(topic,"is_core_locked")) {
            require(input == null || (input.title()==null && input.maxQuota()==null && input.researchArea()==null &&
                input.description()==null && input.selectionCriteria()==null && input.expectedProducts()==null && input.periodId()==null),
                HttpStatus.CONFLICT,"Thông tin cốt lõi đã khóa. Bạn có thể bổ sung tài liệu hướng dẫn.");
        } else {
            require(input!=null,HttpStatus.BAD_REQUEST,"Thiếu nội dung đề tài.");
            require(input.periodId()==null || input.periodId().equals(topic.get("period_id")),HttpStatus.BAD_REQUEST,"Không thể chuyển đề tài sang đợt khác.");
            db.run("""
                UPDATE research_topics SET title=?,research_area=?,description_and_objectives=?,selection_criteria=?,
                expected_products=?,max_quota=?,version=version+1 WHERE topic_id=?
                """,title(input),area(input),description(input),optional(input.selectionCriteria(),10000),optional(input.expectedProducts(),10000),quota(input),topicId);
        }
        if (upload != null) files.store(actor,"TOPIC",topicId,IFileSecurityAndStorageSystem.Purpose.GUIDANCE_DOC,upload);
        audit.record(actor,"TOPIC_UPDATED","ResearchTopic",topicId,Map.of("coreLocked",flag(topic,"is_core_locked")));
    }

    private static String title(TopicInput dto){ return text(dto.title(),255,"Tên đề tài"); }
    private static String area(TopicInput dto){ return text(dto.researchArea(),150,"Lĩnh vực"); }
    private static String description(TopicInput dto){ return text(dto.description(),10000,"Mục tiêu"); }
    private static int quota(TopicInput dto){
        require(dto.maxQuota()!=null && dto.maxQuota()>=1 && dto.maxQuota()<=5,HttpStatus.BAD_REQUEST,"Chỉ tiêu từ 1 đến 5 sinh viên.");
        return dto.maxQuota();
    }
}
