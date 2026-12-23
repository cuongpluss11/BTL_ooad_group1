package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.CouncilTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.EvaluationRoundEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.domain.model.EvaluationRecord;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class CouncilEvaluationManager {
    private final ResearchTopicDB topics;
    private final EvaluationDB evaluations;
    private final TopicCatalogManager catalog;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    CouncilEvaluationManager(
            ResearchTopicDB topics,
            EvaluationDB evaluations,
            TopicCatalogManager catalog,
            IFileSecurityAndStorageSystem files,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock) {
        this.topics = topics;
        this.evaluations = evaluations;
        this.catalog = catalog;
        this.files = files;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
    }

    public record EvaluationInput(BigDecimal score, String comment, Long version) {}

    public record EvaluationResult(String evaluationId, boolean completed, Map<String, Object> detail) {}

    public List<Map<String, Object>> pending(String council) {
        return topics.findPendingTopicsForCouncil(council);
    }

    @Transactional
    public Map<String, Object> decide(String actor, String topicId, boolean approved, String reason) {
        var topic = topics.lockTopic(topicId);
        require(
                !actor.equals(topic.get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Bạn không thể tự duyệt đề tài do mình hướng dẫn.");
        require(
                TopicStatusEnum.PENDING_APPROVAL.name().equals(topic.get("status")),
                HttpStatus.CONFLICT,
                "Đề tài đã được xử lý.");
        var period = topics.findPeriodById(str(topic, "period_id"));
        require(
                LocalDateTime.now(clock).isBefore(time(period, "approval_end_date")),
                HttpStatus.CONFLICT,
                "Đã quá hạn phê duyệt.");
        String rejection = approved ? null : text(reason, 1000, "Lý do", HttpStatus.UNPROCESSABLE_ENTITY);
        topics.updateTopicDecision(
                topicId, (approved ? TopicStatusEnum.APPROVED : TopicStatusEnum.REJECTED).name(), approved, rejection);
        notify.sendLinked(
                actor,
                List.of(str(topic, "supervisor_id")),
                approved ? "Đề tài đã được phê duyệt" : "Đề tài bị từ chối",
                approved ? str(topic, "title") : rejection,
                "BOTH",
                "#supervision");
        audit.record(
                actor,
                approved ? "TOPIC_APPROVED" : "TOPIC_REJECTED",
                "ResearchTopic",
                topicId,
                Map.of("coreLocked", approved));
        return catalog.mutationDetail(topicId);
    }

    public List<Map<String, Object>> assigned(String actor) {
        return evaluations.findDefenseAssignmentsByMember(actor);
    }

    public List<Map<String, Object>> defenseReports(String actor, String topic) {
        assignment(actor, topic, CouncilTypeEnum.DEFENSE.name());
        return topics.findDefenseFinalReports(topic);
    }

    public IFileSecurityAndStorageSystem.Download download(String actor, String topic, String file) {
        assignment(actor, topic, CouncilTypeEnum.DEFENSE.name());
        var report = topics.findFinalReportIdByFile(topic, file);
        return files.load("REPORT", str(report, "report_id"), file);
    }

    @Transactional
    public EvaluationResult evaluate(String actor, String topicId, EvaluationInput input) {
        var topic = topics.lockTopic(topicId);
        require(
                !actor.equals(topic.get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Giảng viên hướng dẫn không được chấm nghiệm thu đề tài mình hướng dẫn.");
        var assignment = assignment(actor, topicId, CouncilTypeEnum.DEFENSE.name());
        String assignId = str(assignment, "assignment_id");
        var previous = evaluations.findInitialEvaluationMeta(topicId, actor);
        require(
                previous == null
                        ? input.version() == null
                        : Objects.equals(input.version(), ((Number) previous.get("version")).longValue()),
                HttpStatus.CONFLICT,
                "Phiếu điểm đã thay đổi. Hãy tải lại trước khi lưu.");
        var period = topics.findPeriodById(str(topic, "period_id"));
        var now = LocalDateTime.now(clock);
        require(
                TopicStatusEnum.UNDER_EVALUATION.name().equals(topic.get("status"))
                        && !now.isBefore(time(period, "defense_date"))
                        && now.isBefore(time(period, "result_publish_date")),
                HttpStatus.CONFLICT,
                "Đề tài hiện không mở chấm nghiệm thu.");
        BigDecimal score = score(input.score());
        var record = previous == null
                ? new EvaluationRecord(id(), topicId, assignId, actor, EvaluationRoundEnum.INITIAL_DEFENSE.name())
                : evaluations.findRecord(str(previous, "evaluation_id"));
        record.evaluate(score, optional(input.comment(), 8000), now);
        evaluations.save(record);
        var data = new LinkedHashMap<String, Object>();
        if (previous != null) data.put("score", previous.get("score"));
        audit.recordChange(actor, "DEFENSE_SCORED", "EvaluationRecord", record.id(), data, Map.of("score", score));
        BigDecimal finalScore = roundAverage(
                topicId, CouncilTypeEnum.DEFENSE.name(), EvaluationRoundEnum.INITIAL_DEFENSE.name(), topicId);
        if (finalScore != null) {
            topics.updateTopicFinalScore(topicId, finalScore, TopicStatusEnum.EVALUATED.name());
            audit.recordChange(
                    actor,
                    "DEFENSE_FINALIZED",
                    "ResearchTopic",
                    topicId,
                    Map.of("status", str(topic, "status")),
                    Map.of("finalDefenseScore", finalScore, "status", TopicStatusEnum.EVALUATED.name()));
        }
        return new EvaluationResult(record.id(), finalScore != null, evaluations.findDefenseDetail(assignId));
    }

    public record TopicEvaluationResult(
            Map<String, Object> topic,
            boolean published,
            String message,
            BigDecimal finalDefenseScore,
            List<Map<String, Object>> processReports,
            List<Map<String, Object>> defenseEvaluations,
            List<Map<String, Object>> appeals) {}

    public TopicEvaluationResult topicResult(vn.edu.vnu.uet.nckh.security.PrincipalAccount actor, String topicId) {
        require(!actor.has("ADMIN"), HttpStatus.FORBIDDEN, "Quản trị viên không có quyền xem điểm số.");
        var topic = topics.findTopicDetail(topicId);
        boolean isMember = actor.has("STUDENT") && topics.member(actor.id(), topicId);
        boolean isSupervisor = actor.has("LECTURER") && actor.id().equals(topic.get("supervisor_id"));
        boolean isAssignedCouncil =
                actor.has("COUNCIL_MEMBER") && evaluations.isCouncilMemberAssigned(topicId, actor.id());
        boolean isDean = actor.has("DEAN");
        boolean isStaff = isSupervisor || isAssignedCouncil || isDean;
        require(
                isMember || isStaff,
                HttpStatus.FORBIDDEN,
                "Bạn không có quyền xem kết quả đánh giá của đề tài này.");
        var processReports = topics.findReportsByTopic(topicId);
        var publishDate = time(topic, "result_publish_date");
        boolean afterPublish = publishDate != null && !LocalDateTime.now(clock).isBefore(publishDate);
        var scoreRow = topics.findFinalDefenseScore(topicId);
        BigDecimal finalScore = scoreRow.get("final_defense_score") instanceof BigDecimal bd ? bd : null;
        boolean published = afterPublish && finalScore != null;
        if (!published && !isStaff) {
            return new TopicEvaluationResult(
                    topic,
                    false,
                    "Kết quả đánh giá chưa được công bố.",
                    null,
                    processReports,
                    null,
                    null);
        }
        return new TopicEvaluationResult(
                topic,
                published,
                published ? null : "Kết quả đánh giá chưa được công bố.",
                finalScore,
                processReports,
                evaluations.findTopicEvaluationRecords(topicId),
                evaluations.findAppealsByTopic(topicId));
    }

    public List<TopicEvaluationResult> studentResults(vn.edu.vnu.uet.nckh.security.PrincipalAccount actor) {
        require(!actor.has("ADMIN"), HttpStatus.FORBIDDEN, "Quản trị viên không có quyền xem điểm số.");
        return topics.findStudentActiveTopics(actor.id()).stream()
                .map(row -> topicResult(actor, str(row, "topic_id")))
                .toList();
    }

    Map<String, Object> assignment(String member, String topic, String type) {
        var assignment = evaluations.findAssignment(topic, member, type);
        require(assignment != null, HttpStatus.FORBIDDEN, "Bạn chưa được phân công cho hội đồng này.");
        return assignment;
    }

    BigDecimal roundAverage(String topic, String type, String round, String scope) {
        return evaluations.calculateRoundAverage(topic, type, round, scope);
    }
}
