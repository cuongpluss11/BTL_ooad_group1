package vn.edu.vnu.uet.nckh.persistence;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.number;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.vnu.uet.nckh.domain.model.EvaluationRecord;
import vn.edu.vnu.uet.nckh.persistence.repo.EvaluationRecordRepository;

@Repository
public class EvaluationDB extends SqlStore {
    private final EvaluationRecordRepository records;

    EvaluationDB(JdbcTemplate jdbc, ObjectMapper mapper, EvaluationRecordRepository records) {
        super(jdbc, mapper);
        this.records = records;
    }

    public EvaluationRecord findRecord(String id) {
        return records.findById(id).orElseThrow();
    }

    public void save(EvaluationRecord record) {
        records.saveAndFlush(record);
    }

    public boolean isCouncilMemberAssigned(String topicId, String memberId) {
        return count(
                        "SELECT COUNT(*) FROM council_assignments WHERE topic_id=? AND council_member_id=?",
                        topicId,
                        memberId)
                > 0;
    }

    private static final String DEFENSE_DETAILS =
            """
            SELECT a.assignment_id,a.topic_id,a.defense_room_or_link,a.defense_time,a.session_order,
            t.topic_code,t.title,t.status,e.score,e.comment,e.version,p.defense_date,p.result_publish_date
            FROM council_assignments a JOIN research_topics t USING(topic_id) JOIN research_periods p USING(period_id)
            LEFT JOIN evaluation_records e ON e.assignment_id=a.assignment_id AND e.evaluation_round='INITIAL_DEFENSE'
            """;

    public List<Map<String, Object>> findDefenseAssignmentsByMember(String memberId) {
        return list(
                DEFENSE_DETAILS + " WHERE a.council_member_id=? AND a.council_type='DEFENSE' ORDER BY t.topic_code",
                memberId);
    }

    public Map<String, Object> findDefenseDetail(String assignmentId) {
        return one(DEFENSE_DETAILS + " WHERE a.assignment_id=?", assignmentId);
    }

    public Map<String, Object> findAssignment(String topicId, String memberId, String councilType) {
        return optional(
                """
            SELECT assignment_id FROM council_assignments WHERE topic_id=? AND council_member_id=? AND council_type=?
            """,
                topicId,
                memberId,
                councilType);
    }

    public Map<String, Object> findAppealAssignment(String appealId, String memberId) {
        return optional(
                """
            SELECT assignment_id FROM council_assignments WHERE appeal_id=? AND council_member_id=? AND council_type='APPEAL'
            """,
                appealId,
                memberId);
    }

    public List<Map<String, Object>> findAssignmentsByScope(String topicId, String councilType, String scope) {
        return list(
                """
                SELECT assignment_id,topic_id,council_member_id,council_type,session_order,
                       defense_room_or_link,defense_time,appeal_id
                FROM council_assignments WHERE topic_id=? AND council_type=? AND round_scope=?
                ORDER BY council_member_id
                """,
                topicId,
                councilType,
                scope);
    }

    public int countAssignmentsByScope(String topicId, String councilType, String scope) {
        return count(
                "SELECT COUNT(*) FROM council_assignments WHERE topic_id=? AND council_type=? AND round_scope=?",
                topicId,
                councilType,
                scope);
    }

    public List<String> findDefenseMemberIdsForTopic(String topicId) {
        return strings(
                "SELECT council_member_id FROM council_assignments WHERE topic_id=? AND council_type='DEFENSE'",
                topicId);
    }

    public void insertAssignment(
            String assignmentId,
            String topicId,
            String memberId,
            String deanId,
            String type,
            Integer sessionOrder,
            String roomOrLink,
            LocalDateTime defenseTime,
            String appealId) {
        run(
                """
            INSERT INTO council_assignments(assignment_id,topic_id,council_member_id,assigned_by_dean_id,council_type,
            session_order,defense_room_or_link,defense_time,appeal_id) VALUES(?,?,?,?,?,?,?,?,?)
            """,
                assignmentId,
                topicId,
                memberId,
                deanId,
                type,
                sessionOrder,
                roomOrLink,
                defenseTime,
                appealId);
    }

    public Map<String, Object> findInitialEvaluationMeta(String topicId, String evaluatorId) {
        return optional(
                """
            SELECT evaluation_id,version,score FROM evaluation_records WHERE topic_id=? AND evaluator_id=? AND evaluation_round='INITIAL_DEFENSE'
            """,
                topicId,
                evaluatorId);
    }

    public Map<String, Object> findAppealEvaluationMetaForUpdate(String assignmentId) {
        return optional(
                "SELECT evaluation_id,version FROM evaluation_records WHERE assignment_id=? AND evaluation_round='APPEAL' FOR UPDATE",
                assignmentId);
    }

    public BigDecimal calculateRoundAverage(String topicId, String councilType, String round, String scope) {
        var counts = one(
                """
            SELECT COUNT(*) expected_count,COUNT(e.evaluation_id) scored_count,ROUND(AVG(e.score),2) mean_score
            FROM council_assignments a LEFT JOIN evaluation_records e ON e.assignment_id=a.assignment_id
             AND e.topic_id=a.topic_id AND e.evaluator_id=a.council_member_id AND e.evaluation_round=? AND e.is_finalized
            WHERE a.topic_id=? AND a.council_type=? AND a.round_scope=?
            """,
                round,
                topicId,
                councilType,
                scope);
        int required = number(counts, "expected_count");
        return required > 0 && required == number(counts, "scored_count")
                ? (BigDecimal) counts.get("mean_score")
                : null;
    }

    public boolean existsOpenAppealForTopic(String topicId) {
        return count(
                        "SELECT COUNT(*) FROM grade_appeals WHERE topic_id=? AND status IN ('PENDING','UNDER_REVIEW')",
                        topicId)
                > 0;
    }

    public int countOpenAppealsInPeriod(String periodId) {
        return count(
                """
            SELECT COUNT(*) FROM grade_appeals g JOIN research_topics t USING(topic_id)
            WHERE t.period_id=? AND g.status IN ('PENDING','UNDER_REVIEW')
            """,
                periodId);
    }

    public Map<String, Object> findPendingAppealForTopicForUpdate(String topicId) {
        return optional(
                "SELECT appeal_id FROM grade_appeals WHERE topic_id=? AND status='PENDING' FOR UPDATE", topicId);
    }

    public void insertGradeAppeal(
            String appealId, String topicId, String studentId, String reason, String fileId, Object oldScore) {
        run(
                """
            INSERT INTO grade_appeals(appeal_id,topic_id,student_id,target_score_category,appeal_reason,evidence_file_id,old_score)
            VALUES(?,?,?,'DEFENSE',?,?,?)
            """,
                appealId,
                topicId,
                studentId,
                reason,
                fileId,
                oldScore);
    }

    public void markAppealUnderReview(String appealId, String assignmentId) {
        run(
                "UPDATE grade_appeals SET status='UNDER_REVIEW',appeal_assignment_id=? WHERE appeal_id=?",
                assignmentId,
                appealId);
    }

    private static final String APPEAL_DETAILS =
            """
            SELECT g.appeal_id,g.topic_id,g.status,g.appeal_reason,g.created_at,g.resolved_at,g.old_score,g.new_appeal_score,
            g.council_resolution_comment,g.evidence_file_id,t.title,t.topic_code FROM grade_appeals g JOIN research_topics t USING(topic_id)
            """;

    public List<Map<String, Object>> findAppealsByStudent(String studentId) {
        return list(APPEAL_DETAILS + " WHERE g.student_id=? ORDER BY g.created_at DESC", studentId);
    }

    public List<Map<String, Object>> findAppealsByTopic(String topicId) {
        return list(APPEAL_DETAILS + " WHERE g.topic_id=? ORDER BY g.created_at DESC", topicId);
    }

    public List<Map<String, Object>> findTopicEvaluationRecords(String topicId) {
        return list(
                """
            SELECT e.evaluation_id,e.evaluation_round,e.score,e.comment,e.evaluated_at,a.full_name AS evaluator_name
            FROM evaluation_records e JOIN accounts a ON a.account_id=e.evaluator_id
            WHERE e.topic_id=? AND e.is_finalized
            ORDER BY e.evaluation_round,e.evaluated_at,e.evaluation_id
            """,
                topicId);
    }

    public Map<String, Object> findAppealDetail(String appealId) {
        return one(APPEAL_DETAILS + " WHERE g.appeal_id=?", appealId);
    }

    public List<Map<String, Object>> findAssignedAppealsByMember(String memberId) {
        return list(
                """
            SELECT g.appeal_id,g.topic_id,g.appeal_reason,g.old_score,g.status,g.evidence_file_id,t.title,t.topic_code,
            e.score,e.comment,e.version FROM grade_appeals g JOIN research_topics t USING(topic_id)
            JOIN council_assignments a ON a.appeal_id=g.appeal_id AND a.council_type='APPEAL'
            LEFT JOIN evaluation_records e ON e.assignment_id=a.assignment_id AND e.evaluation_round='APPEAL'
            WHERE a.council_member_id=? ORDER BY g.created_at DESC
            """,
                memberId);
    }

    public Map<String, Object> findAppealEvidenceMeta(String appealId) {
        return one("SELECT topic_id,evidence_file_id,student_id FROM grade_appeals WHERE appeal_id=?", appealId);
    }

    public Map<String, Object> findAppealTopicId(String appealId) {
        return one("SELECT topic_id FROM grade_appeals WHERE appeal_id=?", appealId);
    }

    public Map<String, Object> lockGradeAppeal(String appealId) {
        return one("SELECT * FROM grade_appeals WHERE appeal_id=? FOR UPDATE", appealId);
    }

    public void resolveGradeAppeal(
            String appealId, BigDecimal newScore, String comment, LocalDateTime resolvedAt, String status) {
        run(
                "UPDATE grade_appeals SET new_appeal_score=?,council_resolution_comment=?,resolved_at=?,status=? WHERE appeal_id=?",
                newScore,
                comment,
                resolvedAt,
                status,
                appealId);
    }
}
