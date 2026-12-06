package vn.edu.vnu.uet.nckh.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class ReportTrackingManager {
    private final ResearchTopicDB topics;
    private final AdminDB admin;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;
    ReportTrackingManager(ResearchTopicDB topics,AdminDB admin,IFileSecurityAndStorageSystem files,
                          INotificationSystem notify,IAuditLogSystem audit,Clock clock) {
        this.topics=topics; this.admin=admin; this.files=files; this.notify=notify; this.audit=audit; this.clock=clock;
    }

    public record ReportInput(String reportType,Integer phaseNumber,String note) {}
    public record TrackingInput(BigDecimal score,String comment) {}

    public List<Map<String,Object>> myTopics(String student) {
        return topics.list("""
            SELECT t.topic_id,t.topic_code,t.title,t.status,t.supervisor_id,a.full_name AS supervisor_name,
            p.report_deadline,p.defense_date,t.period_id
            FROM research_topics t JOIN research_periods p USING(period_id) JOIN student_period_memberships m USING(topic_id)
            JOIN accounts a ON a.account_id=t.supervisor_id WHERE m.student_id=? AND m.is_active ORDER BY t.topic_code
            """,student);
    }

    public List<Map<String,Object>> list(String actor,boolean staff) {
        return list(actor,staff,null);
    }

    List<Map<String,Object>> list(String actor,boolean staff,String topicId) {
        String scope=staff?"t.supervisor_id=?":"""
            EXISTS(SELECT 1 FROM student_period_memberships m WHERE m.topic_id=t.topic_id AND m.student_id=? AND m.is_active)
            """;
        return topics.list("""
            SELECT r.report_id,r.topic_id,r.report_type,r.phase_number,r.progress_note,r.attachment_file_id,r.submitted_at,
            r.lecturer_comment,r.process_score,r.submission_status,r.version_no,t.title,a.full_name AS submitted_name,p.report_deadline
            FROM progress_reports r JOIN research_topics t USING(topic_id) JOIN research_periods p USING(period_id)
            JOIN accounts a ON a.account_id=r.submitted_by WHERE
            """+scope+" AND (? IS NULL OR r.topic_id=?) ORDER BY r.submitted_at DESC LIMIT 150",actor,topicId,topicId);
    }

    boolean submissionsOpen(Map<String,Object> topic,LocalDateTime defenseDate) {
        return Set.of("IN_PROGRESS","UNDER_EVALUATION").contains(topic.get("status")) &&
            LocalDateTime.now(clock).isBefore(defenseDate);
    }

    @Transactional
    public String submit(String actor,String topicId,ReportInput dto,IFileSecurityAndStorageSystem.Upload upload) {
        var topic=topics.lockTopic(topicId);
        require(topics.member(actor,topicId),HttpStatus.FORBIDDEN,"Bạn không thuộc nhóm nghiên cứu này.");
        require(upload!=null,HttpStatus.BAD_REQUEST,"Chọn tệp báo cáo.");
        require(dto.reportType()!=null && Set.of("PERIODIC","FINAL").contains(dto.reportType()) && dto.phaseNumber()!=null && dto.phaseNumber()==1,
            HttpStatus.BAD_REQUEST,"Đợt này sử dụng mốc 1 cho báo cáo định kỳ và báo cáo tổng kết.");
        var period=topics.one("SELECT report_deadline,defense_date,result_publish_date FROM research_periods WHERE period_id=?",topic.get("period_id"));
        require(submissionsOpen(topic,time(period,"defense_date")),HttpStatus.CONFLICT,"Đề tài hiện không nhận báo cáo.");
        var prior=topics.optional("""
            SELECT report_id,version_no,submission_status FROM progress_reports WHERE topic_id=? AND report_type=? AND phase_number=?
            ORDER BY version_no DESC LIMIT 1 FOR UPDATE
            """,topicId,dto.reportType(),dto.phaseNumber());
        boolean replacePlaceholder=prior!=null && "NOT_SUBMITTED".equals(prior.get("submission_status"));
        int version=prior==null?1:number(prior,"version_no")+1;
        String report=replacePlaceholder?str(prior,"report_id"):id();
        String file=files.store(actor,"REPORT",report,IFileSecurityAndStorageSystem.Purpose.PROGRESS_REPORT,upload);
        LocalDateTime submitted=LocalDateTime.now(clock);
        String status=submitted.isAfter(time(period,"report_deadline"))?"LATE":"ON_TIME";
        if (replacePlaceholder) {
            topics.run("""
                UPDATE progress_reports SET submitted_by=?,progress_note=?,attachment_file_id=?,submitted_at=?,submission_status=?,version_no=?
                WHERE report_id=?
                """,actor,optional(dto.note(),8000),file,submitted,status,version,report);
        } else {
            topics.run("""
                INSERT INTO progress_reports(report_id,topic_id,submitted_by,report_type,phase_number,progress_note,
                attachment_file_id,submitted_at,submission_status,version_no) VALUES(?,?,?,?,?,?,?,?,?,?)
                """,report,topicId,actor,dto.reportType(),dto.phaseNumber(),optional(dto.note(),8000),file,submitted,status,version);
        }
        notify.send(actor,List.of(str(topic,"supervisor_id")),"Có báo cáo nghiên cứu mới",str(topic,"title"),"WEB");
        audit.record(actor,"REPORT_SUBMITTED","ProgressReport",report,Map.of("topicId",topicId,"timing",status));
        return report;
    }

    @Transactional
    public void scoreReport(String lecturer,String reportId,TrackingInput dto) {
        var relation=topics.one("SELECT topic_id FROM progress_reports WHERE report_id=?",reportId);
        var topic=topics.lockTopic(str(relation,"topic_id"));
        require(lecturer.equals(topic.get("supervisor_id")),HttpStatus.FORBIDDEN,"Chỉ giảng viên hướng dẫn được chấm báo cáo.");
        var report=topics.one("SELECT * FROM progress_reports WHERE report_id=? FOR UPDATE",reportId);
        require(Set.of("IN_PROGRESS","UNDER_EVALUATION").contains(topic.get("status")) &&
            Set.of("ON_TIME","LATE","EVALUATED").contains(report.get("submission_status")),
            HttpStatus.CONFLICT,"Báo cáo chưa được nộp hoặc đề tài đã chốt điểm.");
        String comment=text(dto.comment(),8000,"Nhận xét");
        BigDecimal newScore=score(dto.score());
        topics.run("UPDATE progress_reports SET process_score=?,lecturer_comment=?,submission_status='EVALUATED' WHERE report_id=?",
            newScore,comment,reportId);
        var data=new java.util.LinkedHashMap<String,Object>();
        data.put("oldScore",report.get("process_score"));
        data.put("newScore",newScore);
        audit.record(lecturer,"REPORT_EVALUATED","ProgressReport",reportId,data);
        var group=topics.strings("SELECT student_id FROM student_period_memberships WHERE topic_id=? AND is_active",topic.get("topic_id"));
        notify.send(lecturer,group,"Báo cáo đã được nhận xét",str(topic,"title"),"WEB");
    }

    @Transactional
    public void remind(String lecturer,String topicId) {
        var topic=topics.lockTopic(topicId);
        require(lecturer.equals(topic.get("supervisor_id")),HttpStatus.FORBIDDEN,"Bạn không hướng dẫn đề tài này.");
        var period=topics.one("SELECT report_deadline FROM research_periods WHERE period_id=?",topic.get("period_id"));
        require(LocalDateTime.now(clock).isAfter(time(period,"report_deadline")) &&
            topics.count("SELECT COUNT(*) FROM progress_reports WHERE topic_id=? AND report_type='PERIODIC' AND attachment_file_id IS NOT NULL",topicId)==0,
            HttpStatus.CONFLICT,"Nhóm chưa quá hạn hoặc đã nộp báo cáo.");
        var config=admin.one("SELECT config_value FROM system_configs WHERE config_key='report_reminder_cooldown_hours'");
        var since=LocalDateTime.now(clock).minusHours(Long.parseLong(config.get("config_value").toString()));
        require(admin.count("""
            SELECT COUNT(*) FROM audit_logs WHERE action_name='REPORT_REMINDER_SENT' AND target_entity_id=? AND timestamp>=?
            """,topicId,since)==0,HttpStatus.CONFLICT,"Đã có nhắc hạn trong thời gian gần đây.");
        var students=topics.strings("SELECT student_id FROM student_period_memberships WHERE topic_id=? AND is_active",topicId);
        require(!students.isEmpty(),HttpStatus.CONFLICT,"Đề tài chưa có nhóm sinh viên.");
        notify.send(lecturer,students,"Nhắc nộp báo cáo quá hạn",str(topic,"title"),"BOTH");
        audit.record(lecturer,"REPORT_REMINDER_SENT","ResearchTopic",topicId,Map.of());
    }

    public IFileSecurityAndStorageSystem.Download download(String actor,String reportId,String fileId,boolean staff,boolean student) {
        var report=topics.one("""
            SELECT r.topic_id,r.attachment_file_id,t.supervisor_id FROM progress_reports r
            JOIN research_topics t USING(topic_id) WHERE r.report_id=?
            """,reportId);
        require((staff && actor.equals(report.get("supervisor_id"))) || (student && topics.member(actor,str(report,"topic_id"))),
            HttpStatus.FORBIDDEN,"Bạn không có quyền đọc báo cáo của đề tài này.");
        require(fileId.equals(report.get("attachment_file_id")),HttpStatus.NOT_FOUND,"Tệp không thuộc báo cáo này.");
        return files.load("REPORT",reportId,fileId);
    }

    @Transactional
    public void markOverdue(String periodId,long version) {
        var period=topics.lockPeriod(periodId);
        if (((Number)period.get("schedule_version")).longValue()!=version || LocalDateTime.now(clock).isBefore(time(period,"report_deadline"))) return;
        var groupIds=topics.strings("""
            SELECT topic_id FROM research_topics WHERE period_id=? AND status IN ('IN_PROGRESS','UNDER_EVALUATION') ORDER BY topic_id
            """,periodId);
        for (String topicId:groupIds) {
            topics.lockTopic(topicId);
            var members=topics.strings("SELECT student_id FROM student_period_memberships WHERE topic_id=? AND is_active ORDER BY joined_at,student_id",topicId);
            if (members.isEmpty()) continue;
            for (String type:List.of("PERIODIC","FINAL")) {
                if(topics.optional("SELECT report_id FROM progress_reports WHERE topic_id=? AND report_type=? AND phase_number=1 LIMIT 1 FOR UPDATE",topicId,type)!=null) continue;
                topics.run("""
                    INSERT INTO progress_reports(report_id,topic_id,submitted_by,report_type,phase_number,submission_status)
                    VALUES(?,?,?,?,1,'NOT_SUBMITTED')
                    """,id(),topicId,members.getFirst(),type);
            }
        }
    }
}
