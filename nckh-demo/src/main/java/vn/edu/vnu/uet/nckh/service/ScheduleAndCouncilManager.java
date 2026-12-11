package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.CouncilTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.PeriodStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class ScheduleAndCouncilManager {
    private final ResearchTopicDB db;
    private final UserDB users;
    private final EvaluationDB evaluations;
    private final AdminDB admin;
    private final IBackgroundJobSchedulerSystem jobs;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    ScheduleAndCouncilManager(
            ResearchTopicDB db,
            UserDB users,
            EvaluationDB evaluations,
            AdminDB admin,
            IBackgroundJobSchedulerSystem jobs,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock) {
        this.db = db;
        this.users = users;
        this.evaluations = evaluations;
        this.admin = admin;
        this.jobs = jobs;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
    }

    public record PeriodInput(
            String name,
            String academicYear,
            LocalDateTime proposalStart,
            LocalDateTime proposalEnd,
            LocalDateTime approvalEnd,
            LocalDateTime registrationStart,
            LocalDateTime registrationEnd,
            LocalDateTime reportDeadline,
            LocalDateTime defenseDate,
            LocalDateTime resultPublishDate) {}

    public record AssignmentInput(
            String topicId,
            String type,
            List<String> memberIds,
            Integer sessionOrder,
            String roomOrLink,
            LocalDateTime defenseTime) {}

    public List<Map<String, Object>> periods() {
        return db.findPublishedPeriods();
    }

    public Map<String, Object> currentPeriod() {
        return db.currentPeriod();
    }

    public List<Map<String, Object>> shiftSchedule(String periodId) {
        return db.listShiftSchedule(periodId);
    }

    @Transactional
    public Map<String, Object> publish(String dean, PeriodInput input) {
        var dates = Arrays.asList(
                input.proposalStart(),
                input.proposalEnd(),
                input.approvalEnd(),
                input.registrationStart(),
                input.registrationEnd(),
                input.reportDeadline(),
                input.defenseDate(),
                input.resultPublishDate());
        require(
                !dates.contains(null) && input.proposalEnd().isAfter(LocalDateTime.now(clock)),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Điền đủ các mốc và đặt hạn đề xuất trong tương lai.");
        for (int i = 1; i < dates.size(); i++)
            require(
                    dates.get(i).isAfter(dates.get(i - 1)),
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Các mốc thời gian phải tăng theo thứ tự.");
        String period = id();
        String name = text(input.name(), 150, "Tên đợt");
        db.insertPeriod(
                period,
                name,
                text(input.academicYear(), 32, "Năm học"),
                input.proposalStart(),
                input.proposalEnd(),
                input.approvalEnd(),
                input.registrationStart(),
                input.registrationEnd(),
                input.reportDeadline(),
                input.defenseDate(),
                input.resultPublishDate());
        admin.upsertConfigValue(
                "current_research_period",
                period,
                "STRING",
                "Đợt hiển thị trên lịch NCKH và trang đề tài của sinh viên");
        jobs.schedulePhaseGateJobs(
                period,
                List.of(
                        input.proposalStart(),
                        input.registrationStart(),
                        input.registrationEnd(),
                        input.resultPublishDate()),
                0);
        jobs.scheduleReportDeadlineJob(period, input.reportDeadline(), 0);
        var recipients = users.activeAccountIds();
        notify.sendLinked(dean, recipients, "Đã công bố đợt nghiên cứu", name, "WEB", "#periods");
        audit.record(dean, "PERIOD_PUBLISHED", "ResearchPeriod", period, Map.of("name", name));
        return db.findPeriodById(period);
    }

    public Map<String, Object> candidates(String type) {
        require(
                Set.of(CouncilTypeEnum.DEFENSE.name(), CouncilTypeEnum.APPEAL.name())
                        .contains(type),
                HttpStatus.BAD_REQUEST,
                "Loại hội đồng không hợp lệ.");
        var topics = CouncilTypeEnum.DEFENSE.name().equals(type)
                ? db.findDefenseCandidateTopics()
                : db.findAppealCandidateTopics();
        return Map.of("topics", topics, "members", users.findAvailableCouncilMembers());
    }

    @Transactional
    public List<Map<String, Object>> assign(String dean, AssignmentInput input) {
        String type = text(input.type(), 20, "Loại hội đồng");
        require(
                Set.of(CouncilTypeEnum.DEFENSE.name(), CouncilTypeEnum.APPEAL.name())
                        .contains(type),
                HttpStatus.BAD_REQUEST,
                "Loại hội đồng không hợp lệ.");
        require(
                input.memberIds() != null
                        && !input.memberIds().isEmpty()
                        && input.memberIds().size() <= 30
                        && new HashSet<>(input.memberIds()).size()
                                == input.memberIds().size()
                        && !input.memberIds().contains(null),
                HttpStatus.BAD_REQUEST,
                "Chọn các thành viên hội đồng hợp lệ, không trùng nhau.");
        String topicId = text(input.topicId(), 36, "Đề tài");
        var topic = db.lockTopic(topicId);
        Map<String, Object> appeal = null;
        if (CouncilTypeEnum.DEFENSE.name().equals(type)) {
            var period = db.findPeriodById(str(topic, "period_id"));
            require(
                    TopicStatusEnum.IN_PROGRESS.name().equals(topic.get("status"))
                            && PeriodStatusEnum.DEFENSE_PHASE.name().equals(period.get("status")),
                    HttpStatus.CONFLICT,
                    "Đề tài chưa đến giai đoạn phân công nghiệm thu.");
            if (input.defenseTime() != null)
                require(
                        !input.defenseTime().isBefore(time(period, "defense_date"))
                                && input.defenseTime().isBefore(time(period, "result_publish_date")),
                        HttpStatus.BAD_REQUEST,
                        "Lịch bảo vệ phải nằm trong giai đoạn nghiệm thu.");
        } else {
            appeal = evaluations.findPendingAppealForTopicForUpdate(topicId);
            require(appeal != null, HttpStatus.CONFLICT, "Không có đơn phúc khảo chờ phân công.");
        }
        String scope = appeal == null ? topicId : str(appeal, "appeal_id");
        require(
                evaluations.countAssignmentsByScope(topicId, type, scope) == 0,
                HttpStatus.CONFLICT,
                "Đề tài đã có hội đồng cho vòng này.");
        var initial = evaluations.findDefenseMemberIdsForTopic(topicId);
        var eligible = users.activeWithRole("COUNCIL_MEMBER");
        String first = null;
        for (String member : input.memberIds()) {
            require(
                    eligible.contains(member)
                            && !member.equals(dean)
                            && !member.equals(topic.get("supervisor_id"))
                            && (!CouncilTypeEnum.APPEAL.name().equals(type) || !initial.contains(member)),
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Thành viên không hợp lệ hoặc có xung đột lợi ích.");
            String assignment = id();
            if (first == null) first = assignment;
            evaluations.insertAssignment(
                    assignment,
                    topicId,
                    member,
                    dean,
                    type,
                    input.sessionOrder(),
                    optional(input.roomOrLink(), 255),
                    input.defenseTime(),
                    appeal == null ? null : scope);
        }
        if (appeal == null) db.updateTopicStatus(topicId, TopicStatusEnum.UNDER_EVALUATION.name());
        else evaluations.markAppealUnderReview(str(appeal, "appeal_id"), first);
        notify.sendLinked(
                dean,
                input.memberIds(),
                "Phân công hội đồng",
                str(topic, "title"),
                "BOTH",
                appeal == null ? "#defense" : "#review");
        audit.record(
                dean, "COUNCIL_ASSIGNED", "ResearchTopic", topicId, Map.of("type", type, "members", input.memberIds()));
        return evaluations.findAssignmentsByScope(topicId, type, scope);
    }

    public Map<String, Object> summary(String periodId) {
        var period = db.findPeriodById(periodId);
        var metrics = db.findPeriodSummaryMetrics(periodId);
        boolean canSummarize = PeriodStatusEnum.RESULTS_PUBLISHED.name().equals(period.get("status"))
                && number(metrics, "open_appeals") == 0;
        var result = new LinkedHashMap<String, Object>(metrics);
        result.put("period", period);
        result.put("can_summarize", canSummarize);
        return result;
    }

    @Transactional
    public Map<String, Object> summarize(String dean, String periodId) {
        var period = db.lockPeriod(periodId);
        String previousStatus = str(period, "status");
        require(
                PeriodStatusEnum.RESULTS_PUBLISHED.name().equals(previousStatus),
                HttpStatus.CONFLICT,
                "Chỉ tổng hợp được đợt đã công bố kết quả.");
        require(
                evaluations.countOpenAppealsInPeriod(periodId) == 0,
                HttpStatus.CONFLICT,
                "Không thể tổng hợp khi đợt vẫn còn đơn phúc khảo chưa xử lý.");
        db.updatePeriodStatus(periodId, PeriodStatusEnum.SUMMARIZED.name());
        jobs.cancel(periodId);
        var recipients = new LinkedHashSet<>(users.activeWithRole("ADMIN"));
        recipients.addAll(users.activeWithRole("LECTURER"));
        if (!recipients.isEmpty()) {
            notify.sendLinked(
                    dean, recipients, "Đợt nghiên cứu đã tổng hợp", str(period, "period_name"), "WEB", "#periods");
        }
        audit.recordChange(
                dean,
                "PERIOD_SUMMARIZED",
                "ResearchPeriod",
                periodId,
                Map.of("status", previousStatus),
                Map.of("status", PeriodStatusEnum.SUMMARIZED.name()));
        return summary(periodId);
    }
}
