package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.AppealStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.CouncilTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.EvaluationRoundEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.domain.model.EvaluationRecord;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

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

    GradeAppealManager(
            ResearchTopicDB topics,
            EvaluationDB db,
            UserDB users,
            WorkingDayCalendar calendar,
            CouncilEvaluationManager council,
            IFileSecurityAndStorageSystem files,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock) {
        this.topics = topics;
        this.db = db;
        this.users = users;
        this.calendar = calendar;
        this.council = council;
        this.files = files;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
    }

    public record AppealInput(String reason) {}

    public record AppealWindow(boolean eligible, LocalDateTime publishedAt, LocalDateTime closesAt) {}

    public AppealWindow window(String student, String topicId) {
        var topic = topics.findTopicById(topicId);
        return windowFor(student, topic);
    }

    private AppealWindow windowFor(String student, Map<String, Object> topic) {
        String topicId = str(topic, "topic_id");
        require(
                topics.member(student, topicId),
                HttpStatus.FORBIDDEN,
                "Chỉ thành viên nhóm đề tài được gửi khiếu nại.");
        var period = topics.findPeriodById(str(topic, "period_id"));
        var publish = time(period, "result_publish_date");
        var closes = calendar.seventhWorkingDay(publish);
        var now = LocalDateTime.now(clock);
        boolean available = TopicStatusEnum.EVALUATED.name().equals(topic.get("status"))
                && topic.get("final_defense_score") != null
                && !now.isBefore(publish)
                && now.isBefore(closes)
                && !db.existsOpenAppealForTopic(topicId);
        return new AppealWindow(available, publish, closes);
    }

    @Transactional
    public Map<String, Object> submit(
            String student, String topicId, AppealInput input, IFileSecurityAndStorageSystem.Upload evidence) {
        var topic = topics.lockTopic(topicId);
        require(
                windowFor(student, topic).eligible(),
                HttpStatus.CONFLICT,
                "Chưa đến hoặc đã hết cửa sổ phúc khảo, hoặc đề tài đang có đơn mở.");
        require(evidence != null, HttpStatus.BAD_REQUEST, "Hãy đính kèm minh chứng.");
        String reason = text(input.reason(), 8000, "Lý do", HttpStatus.UNPROCESSABLE_ENTITY);
        String appeal = id();
        String file =
                files.store(student, "APPEAL", appeal, IFileSecurityAndStorageSystem.Purpose.APPEAL_EVIDENCE, evidence);
        db.insertGradeAppeal(
                appeal, topicId, student, reason, file, topic.get("final_defense_score"));
        topics.updateTopicStatus(topicId, TopicStatusEnum.UNDER_APPEAL.name());
        notify.sendLinked(
                student,
                users.activeWithRole("DEAN"),
                "Có đơn phúc khảo mới",
                str(topic, "title"),
                "BOTH",
                "#councils/APPEAL");
        audit.record(student, "APPEAL_SUBMITTED", "GradeAppeal", appeal, Map.of("topicId", topicId));
        return db.findAppealDetail(appeal);
    }

    public List<Map<String, Object>> mine(String actor) {
        return db.findAppealsByStudent(actor);
    }

    public List<Map<String, Object>> assigned(String actor) {
        return db.findAssignedAppealsByMember(actor);
    }

    public IFileSecurityAndStorageSystem.Download evidence(String actor, String appealId, String file) {
        var appeal = db.findAppealEvidenceMeta(appealId);
        if (!actor.equals(appeal.get("student_id"))) assignment(actor, appealId);
        require(
                file.equals(appeal.get("evidence_file_id")),
                HttpStatus.NOT_FOUND,
                "Minh chứng không thuộc đơn phúc khảo này.");
        return files.load("APPEAL", appealId, file);
    }

    public record Resolution(String evaluationId, Long version, boolean completed, Map<String, Object> appeal) {}

    @Transactional
    public Resolution resolve(String actor, String appealId, CouncilEvaluationManager.EvaluationInput input) {
        var ref = db.findAppealTopicId(appealId);
        String topicId = str(ref, "topic_id");
        var topic = topics.lockTopic(topicId);
        var appeal = db.lockGradeAppeal(appealId);
        var assignment = assignment(actor, appealId);
        require(
                !actor.equals(topic.get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Giảng viên hướng dẫn không được chấm phúc khảo đề tài mình hướng dẫn.");
        require(
                !db.findDefenseMemberIdsForTopic(topicId).contains(actor),
                HttpStatus.FORBIDDEN,
                "Thành viên hội đồng nghiệm thu không được chấm phúc khảo cùng đề tài.");
        require(
                AppealStatusEnum.UNDER_REVIEW.name().equals(appeal.get("status")),
                HttpStatus.CONFLICT,
                "Đơn không còn ở giai đoạn chấm phúc khảo.");
        var earlier = db.findAppealEvaluationMetaForUpdate(str(assignment, "assignment_id"));
        require(
                earlier == null
                        ? input.version() == null
                        : Objects.equals(input.version(), ((Number) earlier.get("version")).longValue()),
                HttpStatus.CONFLICT,
                "Phiếu phúc khảo đã thay đổi.");
        var entry = earlier == null
                ? new EvaluationRecord(
                        id(), topicId, str(assignment, "assignment_id"), actor, EvaluationRoundEnum.APPEAL.name())
                : db.findRecord(str(earlier, "evaluation_id"));
        var now = LocalDateTime.now(clock);
        String comment = text(input.comment(), 8000, "Nhận xét phúc khảo", HttpStatus.UNPROCESSABLE_ENTITY);
        BigDecimal score = score(input.score());
        entry.evaluate(score, comment, now);
        db.save(entry);
        audit.record(actor, "APPEAL_SCORED", "EvaluationRecord", entry.id(), Map.of("score", score));
        BigDecimal outcome = council.roundAverage(
                topicId, CouncilTypeEnum.APPEAL.name(), EvaluationRoundEnum.APPEAL.name(), appealId);
        if (outcome != null) {
            String status = (outcome.compareTo((BigDecimal) appeal.get("old_score")) == 0
                            ? AppealStatusEnum.REJECTED
                            : AppealStatusEnum.RESOLVED)
                    .name();
            db.resolveGradeAppeal(appealId, outcome, comment, now, status);
            topics.updateTopicFinalScore(topicId, outcome, TopicStatusEnum.EVALUATED.name());
            var recipients = new LinkedHashSet<>(topics.findActiveMemberIds(topicId));
            recipients.add(str(appeal, "student_id"));
            notify.sendLinked(
                    actor,
                    recipients,
                    "Đã có kết quả phúc khảo",
                    "Mở mục Phúc khảo để xem kết quả.",
                    "BOTH",
                    "#appeals");
            audit.recordChange(
                    actor,
                    "APPEAL_FINALIZED",
                    "GradeAppeal",
                    appealId,
                    Map.of("score", appeal.get("old_score"), "status", str(appeal, "status")),
                    Map.of("score", outcome, "status", status));
        }
        return new Resolution(entry.id(), entry.version(), outcome != null, db.findAppealDetail(appealId));
    }

    private Map<String, Object> assignment(String member, String appeal) {
        var assignment = db.findAppealAssignment(appeal, member);
        require(assignment != null, HttpStatus.FORBIDDEN, "Bạn chưa được phân công xử lý đơn này.");
        return assignment;
    }
}
