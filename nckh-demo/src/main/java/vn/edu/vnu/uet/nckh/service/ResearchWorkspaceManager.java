package vn.edu.vnu.uet.nckh.service;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class ResearchWorkspaceManager {
    private static final String TOPIC = """
        SELECT t.topic_id,t.topic_code,t.title,t.research_area,t.description_and_objectives,t.expected_products,
        t.status,t.is_core_locked,p.period_id,p.period_name,p.report_deadline,p.defense_date,a.full_name AS supervisor_name,t.supervisor_id
        FROM research_topics t JOIN research_periods p USING(period_id) JOIN accounts a ON a.account_id=t.supervisor_id
        """;

    private final ResearchTopicDB db;
    private final ReportTrackingManager reports;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notifications;
    private final IAuditLogSystem audit;

    ResearchWorkspaceManager(ResearchTopicDB db,ReportTrackingManager reports,IFileSecurityAndStorageSystem files,
                             INotificationSystem notifications,IAuditLogSystem audit) {
        this.db=db; this.reports=reports; this.files=files; this.notifications=notifications; this.audit=audit;
    }

    public record Workspace(Map<String,Object> topic,boolean supervisor,boolean submissionsOpen,List<String> members,
                            List<Map<String,Object>> materials,List<Map<String,Object>> announcements,
                            List<Map<String,Object>> reports) {}

    public Map<String,Object> currentTopic(String student) {
        return db.optional(TOPIC+"""
            JOIN student_period_memberships m ON m.topic_id=t.topic_id AND m.period_id=p.period_id
            JOIN system_configs c ON c.config_value=p.period_id
            WHERE c.config_key='current_research_period' AND p.status<>'DRAFT' AND m.student_id=? AND m.is_active
            """,student);
    }

    @Transactional(readOnly=true)
    public Workspace open(PrincipalAccount actor,String id) {
        var topic=db.one(TOPIC+" WHERE t.topic_id=?",id);
        boolean supervisor=authorize(actor,topic);
        var members=db.strings("""
            SELECT a.full_name FROM student_period_memberships m JOIN accounts a ON a.account_id=m.student_id
            WHERE m.topic_id=? AND m.is_active ORDER BY a.full_name,m.student_id
            """,id);
        boolean canSubmit=!supervisor && reports.submissionsOpen(topic,time(topic,"defense_date"));
        return new Workspace(topic,supervisor,canSubmit,members,db.guidanceFiles(id,true),
            notifications.researchGroupAnnouncements(id),reports.list(actor.id(),supervisor,id));
    }

    @Transactional
    public String announce(PrincipalAccount actor,String id,String title,String content) {
        var topic=db.lockTopic(id);
        requireSupervisor(actor,topic);
        var students=db.strings("""
            SELECT m.student_id FROM student_period_memberships m JOIN accounts a ON a.account_id=m.student_id
            WHERE m.topic_id=? AND m.is_active AND a.status='ACTIVE' ORDER BY m.student_id
            """,id);
        require(!students.isEmpty(),HttpStatus.CONFLICT,"Đề tài chưa có thành viên đang tham gia.");
        String announcement=notifications.sendToResearchGroup(id,actor.id(),students,
            text(title,200,"Tiêu đề"),text(content,10000,"Nội dung"));
        audit.record(actor.id(),"RESEARCH_GROUP_ANNOUNCEMENT","ResearchTopic",id,Map.of("notificationId",announcement));
        return announcement;
    }

    public IFileSecurityAndStorageSystem.Download material(PrincipalAccount actor,String topic,String file) {
        authorize(actor,db.one("SELECT topic_id,supervisor_id FROM research_topics WHERE topic_id=?",topic));
        var linked=db.one("""
            SELECT linked_entity_type FROM attachment_metadata WHERE file_id=? AND linked_entity_id=?
            AND linked_entity_type IN ('TOPIC','RESEARCH_WORKSPACE') AND attachment_type='GUIDANCE_DOC'
            """,file,topic);
        return files.load(str(linked,"linked_entity_type"),topic,file);
    }

    @Transactional
    public String addMaterial(PrincipalAccount actor,String topic,IFileSecurityAndStorageSystem.Upload upload) {
        var record=db.lockTopic(topic);
        requireSupervisor(actor,record);
        require(!"REJECTED".equals(record.get("status")),HttpStatus.CONFLICT,"Đề tài đã bị từ chối.");
        require(upload!=null,HttpStatus.BAD_REQUEST,"Hãy chọn tài liệu hướng dẫn.");
        String file=files.store(actor.id(),"RESEARCH_WORKSPACE",topic,IFileSecurityAndStorageSystem.Purpose.GUIDANCE_DOC,upload);
        audit.record(actor.id(),"RESEARCH_GROUP_MATERIAL_ADDED","ResearchTopic",topic,Map.of("fileId",file));
        return file;
    }

    @Transactional
    public void removeMaterial(PrincipalAccount actor,String topic,String file) {
        requireSupervisor(actor,db.lockTopic(topic));
        files.remove("RESEARCH_WORKSPACE",topic,file);
        audit.record(actor.id(),"RESEARCH_GROUP_MATERIAL_REMOVED","ResearchTopic",topic,Map.of("fileId",file));
    }

    private boolean authorize(PrincipalAccount actor,Map<String,Object> topic) {
        boolean supervisor=isSupervisor(actor,topic);
        require(supervisor || (actor.has("STUDENT") && db.member(actor.id(),str(topic,"topic_id"))),
            HttpStatus.FORBIDDEN,"Trang đề tài dành cho thành viên và giảng viên hướng dẫn.");
        return supervisor;
    }

    private static boolean isSupervisor(PrincipalAccount actor,Map<String,Object> topic) {
        return actor.has("LECTURER") && actor.id().equals(topic.get("supervisor_id"));
    }

    private static void requireSupervisor(PrincipalAccount actor,Map<String,Object> topic) {
        require(isSupervisor(actor,topic),HttpStatus.FORBIDDEN,"Chỉ giảng viên hướng dẫn được quản lý nội dung của nhóm.");
    }
}
