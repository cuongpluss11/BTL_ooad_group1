package vn.edu.vnu.uet.nckh.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.model.EvaluationRecord;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class GradeAppealManager {
    private final ResearchTopicDB topics;
    private final EvaluationDB db;
    private final UserDB users;
    private final WorkingDayCalendar calendar;
    private final CouncilEvaluationManager council;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    GradeAppealManager(ResearchTopicDB topics,EvaluationDB db,UserDB users,WorkingDayCalendar calendar,CouncilEvaluationManager council,
                       IFileSecurityAndStorageSystem files,INotificationSystem notify,IAuditLogSystem audit,Clock clock) {
        this.topics=topics; this.db=db; this.users=users; this.calendar=calendar; this.council=council;
        this.files=files; this.notify=notify; this.audit=audit; this.clock=clock;
    }

    public record AppealInput(String reason) {}
    public record AppealWindow(boolean eligible,LocalDateTime publishedAt,LocalDateTime closesAt) {}

    public AppealWindow window(String student,String topicId) {
        var topic=topics.one("SELECT * FROM research_topics WHERE topic_id=?",topicId);
        return windowFor(student,topic);
    }

    private AppealWindow windowFor(String student,Map<String,Object> topic) {
        String topicId=str(topic,"topic_id");
        require(topics.member(student,topicId),HttpStatus.FORBIDDEN,"Chỉ thành viên nhóm đề tài được gửi khiếu nại.");
        var period=topics.one("SELECT result_publish_date FROM research_periods WHERE period_id=?",topic.get("period_id"));
        var publish=time(period,"result_publish_date");
        var closes=calendar.seventhWorkingDay(publish);
        var now=LocalDateTime.now(clock);
        boolean available = "EVALUATED".equals(topic.get("status")) && topic.get("final_defense_score")!=null &&
            !now.isBefore(publish) && now.isBefore(closes) &&
            db.count("SELECT COUNT(*) FROM grade_appeals WHERE topic_id=? AND status IN ('PENDING','UNDER_REVIEW')",topicId)==0;
        return new AppealWindow(available,publish,closes);
    }

    @Transactional
    public String submit(String student,String topicId,AppealInput input,IFileSecurityAndStorageSystem.Upload evidence) {
        var topic=topics.lockTopic(topicId);
        require(windowFor(student,topic).eligible(),HttpStatus.CONFLICT,"Chưa đến hoặc đã hết cửa sổ phúc khảo, hoặc đề tài đang có đơn mở.");
        require(evidence!=null,HttpStatus.BAD_REQUEST,"Hãy đính kèm minh chứng.");
        String appeal=id();
        String file=files.store(student,"APPEAL",appeal,IFileSecurityAndStorageSystem.Purpose.APPEAL_EVIDENCE,evidence);
        db.run("""
            INSERT INTO grade_appeals(appeal_id,topic_id,student_id,target_score_category,appeal_reason,evidence_file_id,old_score)
            VALUES(?,?,?,'DEFENSE',?,?,?)
            """,appeal,topicId,student,text(input.reason(),8000,"Lý do"),file,topic.get("final_defense_score"));
        topics.run("UPDATE research_topics SET status='UNDER_APPEAL',version=version+1 WHERE topic_id=?",topicId);
        notify.send(student,users.activeWithRole("DEAN"),"Có đơn phúc khảo mới",str(topic,"title"),"BOTH");
        audit.record(student,"APPEAL_SUBMITTED","GradeAppeal",appeal,Map.of("topicId",topicId));
        return appeal;
    }

    public List<Map<String,Object>> mine(String actor) {
        return db.list("""
            SELECT g.appeal_id,g.topic_id,g.status,g.appeal_reason,g.created_at,g.resolved_at,g.old_score,g.new_appeal_score,
            g.council_resolution_comment,t.title FROM grade_appeals g JOIN research_topics t USING(topic_id)
            WHERE g.student_id=? ORDER BY g.created_at DESC
            """,actor);
    }

    public List<Map<String,Object>> assigned(String actor) {
        return db.list("""
            SELECT g.appeal_id,g.topic_id,g.appeal_reason,g.old_score,g.status,g.evidence_file_id,t.title,t.topic_code,
            e.score,e.comment,e.version FROM grade_appeals g JOIN research_topics t USING(topic_id)
            JOIN council_assignments a ON a.appeal_id=g.appeal_id AND a.council_type='APPEAL'
            LEFT JOIN evaluation_records e ON e.assignment_id=a.assignment_id AND e.evaluation_round='APPEAL'
            WHERE a.council_member_id=? ORDER BY g.created_at DESC
            """,actor);
    }

    public IFileSecurityAndStorageSystem.Download evidence(String actor,String appealId,String file) {
        var appeal=db.one("SELECT topic_id,evidence_file_id,student_id FROM grade_appeals WHERE appeal_id=?",appealId);
        if (!actor.equals(appeal.get("student_id"))) assignment(actor,appealId);
        require(file.equals(appeal.get("evidence_file_id")),HttpStatus.NOT_FOUND,"Minh chứng không thuộc đơn phúc khảo này.");
        return files.load("APPEAL",appealId,file);
    }

    @Transactional
    public Map<String,Object> resolve(String actor,String appealId,CouncilEvaluationManager.EvaluationInput input) {
        var ref=db.one("SELECT topic_id FROM grade_appeals WHERE appeal_id=?",appealId);
        String topicId=str(ref,"topic_id");
        topics.lockTopic(topicId);
        var appeal=db.one("SELECT * FROM grade_appeals WHERE appeal_id=? FOR UPDATE",appealId);
        var assignment=assignment(actor,appealId);
        require("UNDER_REVIEW".equals(appeal.get("status")),HttpStatus.CONFLICT,"Đơn không còn ở giai đoạn chấm phúc khảo.");
        var earlier=db.optional("SELECT evaluation_id,version FROM evaluation_records WHERE assignment_id=? AND evaluation_round='APPEAL' FOR UPDATE",assignment.get("assignment_id"));
        require(earlier==null?input.version()==null:Objects.equals(input.version(),((Number)earlier.get("version")).longValue()),
            HttpStatus.CONFLICT,"Phiếu phúc khảo đã thay đổi.");
        var entry=earlier==null?new EvaluationRecord(id(),topicId,str(assignment,"assignment_id"),actor,"APPEAL"):
            db.findRecord(str(earlier,"evaluation_id"));
        var now=LocalDateTime.now(clock);
        String comment=text(input.comment(),8000,"Nhận xét phúc khảo");
        BigDecimal score=score(input.score());
        entry.evaluate(score,comment,now);
        db.save(entry);
        audit.record(actor,"APPEAL_SCORED","EvaluationRecord",entry.id(),Map.of("score",score));
        BigDecimal outcome=council.roundAverage(topicId,"APPEAL","APPEAL",appealId);
        if (outcome!=null) {
            String status=outcome.compareTo((BigDecimal)appeal.get("old_score"))==0?"REJECTED":"RESOLVED";
            db.run("""
                UPDATE grade_appeals SET new_appeal_score=?,council_resolution_comment=?,resolved_at=?,status=? WHERE appeal_id=?
                """,outcome,comment,now,status,appealId);
            topics.run("UPDATE research_topics SET status='EVALUATED',final_defense_score=?,version=version+1 WHERE topic_id=?",outcome,topicId);
            notify.send(actor,List.of(str(appeal,"student_id")),"Đã có kết quả phúc khảo","Mở mục Phúc khảo để xem kết quả.","BOTH");
            audit.record(actor,"APPEAL_FINALIZED","GradeAppeal",appealId,Map.of("newScore",outcome,"status",status));
        }
        return Map.of("evaluationId",entry.id(),"version",entry.version(),"completed",outcome!=null);
    }

    private Map<String,Object> assignment(String member,String appeal) {
        var assignment=db.optional("""
            SELECT assignment_id FROM council_assignments WHERE appeal_id=? AND council_member_id=? AND council_type='APPEAL'
            """,appeal,member);
        require(assignment!=null,HttpStatus.FORBIDDEN,"Bạn chưa được phân công xử lý đơn này.");
        return assignment;
    }
}
