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
public class CouncilEvaluationManager {
    private final ResearchTopicDB topics;
    private final EvaluationDB evaluations;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    CouncilEvaluationManager(ResearchTopicDB topics,EvaluationDB evaluations,IFileSecurityAndStorageSystem files,
                             INotificationSystem notify,IAuditLogSystem audit,Clock clock) {
        this.topics=topics; this.evaluations=evaluations; this.files=files; this.notify=notify; this.audit=audit; this.clock=clock;
    }

    public record EvaluationInput(BigDecimal score,String comment,Long version) {}

    public List<Map<String,Object>> pending(String council) {
        return topics.list("""
            SELECT t.topic_id,t.topic_code,t.title,t.research_area,t.description_and_objectives,t.max_quota,
            p.period_name,a.full_name AS supervisor_name FROM research_topics t JOIN research_periods p USING(period_id)
            JOIN accounts a ON a.account_id=t.supervisor_id WHERE t.status='PENDING_APPROVAL' AND t.supervisor_id<>?
            ORDER BY t.topic_code
            """,council);
    }

    @Transactional
    public void decide(String actor,String topicId,boolean approved,String reason) {
        var topic=topics.lockTopic(topicId);
        require(!actor.equals(topic.get("supervisor_id")),HttpStatus.FORBIDDEN,"Bạn không thể tự duyệt đề tài do mình hướng dẫn.");
        require("PENDING_APPROVAL".equals(topic.get("status")),HttpStatus.CONFLICT,"Đề tài đã được xử lý.");
        var period=topics.one("SELECT approval_end_date FROM research_periods WHERE period_id=?",topic.get("period_id"));
        require(LocalDateTime.now(clock).isBefore(time(period,"approval_end_date")),HttpStatus.CONFLICT,"Đã quá hạn phê duyệt.");
        String rejection=approved?null:text(reason,1000,"Lý do");
        topics.run("UPDATE research_topics SET status=?,is_core_locked=?,rejection_reason=?,version=version+1 WHERE topic_id=?",
            approved?"APPROVED":"REJECTED",approved,rejection,topicId);
        notify.send(actor,List.of(str(topic,"supervisor_id")),approved?"Đề tài đã được phê duyệt":"Đề tài bị từ chối",
            approved?str(topic,"title"):rejection,"BOTH");
        audit.record(actor,approved?"TOPIC_APPROVED":"TOPIC_REJECTED","ResearchTopic",topicId,Map.of("coreLocked",approved));
    }

    public List<Map<String,Object>> assigned(String actor) {
        return evaluations.list("""
            SELECT a.assignment_id,a.topic_id,a.defense_room_or_link,a.defense_time,a.session_order,
            t.topic_code,t.title,t.status,e.score,e.comment,e.version,p.defense_date,p.result_publish_date
            FROM council_assignments a JOIN research_topics t USING(topic_id) JOIN research_periods p USING(period_id)
            LEFT JOIN evaluation_records e ON e.assignment_id=a.assignment_id AND e.evaluation_round='INITIAL_DEFENSE'
            WHERE a.council_member_id=? AND a.council_type='DEFENSE' ORDER BY t.topic_code
            """,actor);
    }

    public List<Map<String,Object>> defenseReports(String actor,String topic) {
        assignment(actor,topic,"DEFENSE");
        return topics.list("""
            SELECT r.report_id,r.attachment_file_id,r.submitted_at,a.original_file_name
            FROM progress_reports r JOIN attachment_metadata a ON a.file_id=r.attachment_file_id
            WHERE r.topic_id=? AND r.report_type='FINAL' ORDER BY r.submitted_at DESC
            """,topic);
    }

    public IFileSecurityAndStorageSystem.Download download(String actor,String topic,String file) {
        assignment(actor,topic,"DEFENSE");
        var report=topics.one("SELECT report_id FROM progress_reports WHERE topic_id=? AND attachment_file_id=? AND report_type='FINAL'",topic,file);
        return files.load("REPORT",str(report,"report_id"),file);
    }

    @Transactional
    public Map<String,Object> evaluate(String actor,String topicId,EvaluationInput input) {
        var topic=topics.lockTopic(topicId);
        var assignment=assignment(actor,topicId,"DEFENSE");
        String assignId=str(assignment,"assignment_id");
        var previous=evaluations.optional("""
            SELECT evaluation_id,version,score FROM evaluation_records WHERE topic_id=? AND evaluator_id=? AND evaluation_round='INITIAL_DEFENSE'
            """,topicId,actor);
        require(previous==null ? input.version()==null : Objects.equals(input.version(),((Number)previous.get("version")).longValue()),
            HttpStatus.CONFLICT,"Phiếu điểm đã thay đổi. Hãy tải lại trước khi lưu.");
        var period=topics.one("SELECT defense_date,result_publish_date FROM research_periods WHERE period_id=?",topic.get("period_id"));
        var now=LocalDateTime.now(clock);
        require("UNDER_EVALUATION".equals(topic.get("status")) && !now.isBefore(time(period,"defense_date")) &&
            now.isBefore(time(period,"result_publish_date")),HttpStatus.CONFLICT,"Đề tài hiện không mở chấm nghiệm thu.");
        BigDecimal score=score(input.score());
        var record=previous==null?new EvaluationRecord(id(),topicId,assignId,actor,"INITIAL_DEFENSE"):
            evaluations.findRecord(str(previous,"evaluation_id"));
        record.evaluate(score,optional(input.comment(),8000),now);
        evaluations.save(record);
        var data=new LinkedHashMap<String,Object>();
        if (previous!=null) data.put("oldScore",previous.get("score"));
        data.put("score",score);
        audit.record(actor,"DEFENSE_SCORED","EvaluationRecord",record.id(),data);
        BigDecimal finalScore=roundAverage(topicId,"DEFENSE","INITIAL_DEFENSE",topicId);
        if (finalScore!=null) {
            topics.run("UPDATE research_topics SET final_defense_score=?,status='EVALUATED',version=version+1 WHERE topic_id=?",finalScore,topicId);
            audit.record(actor,"DEFENSE_FINALIZED","ResearchTopic",topicId,Map.of("finalDefenseScore",finalScore));
        }
        return Map.of("evaluationId",record.id(),"version",record.version(),"score",score,"completed",finalScore!=null);
    }

    Map<String,Object> assignment(String member,String topic,String type) {
        var assignment=evaluations.optional("""
            SELECT assignment_id FROM council_assignments WHERE topic_id=? AND council_member_id=? AND council_type=?
            """,topic,member,type);
        require(assignment!=null,HttpStatus.FORBIDDEN,"Bạn chưa được phân công cho hội đồng này.");
        return assignment;
    }

    BigDecimal roundAverage(String topic,String type,String round,String scope) {
        var counts=evaluations.one("""
            SELECT COUNT(*) expected_count,COUNT(e.evaluation_id) scored_count,ROUND(AVG(e.score),2) mean_score
            FROM council_assignments a LEFT JOIN evaluation_records e ON e.assignment_id=a.assignment_id
             AND e.topic_id=a.topic_id AND e.evaluator_id=a.council_member_id AND e.evaluation_round=? AND e.is_finalized
            WHERE a.topic_id=? AND a.council_type=? AND a.round_scope=?
            """,round,topic,type,scope);
        int required=number(counts,"expected_count");
        return required>0 && required==number(counts,"scored_count") ? (BigDecimal)counts.get("mean_score") : null;
    }
}
