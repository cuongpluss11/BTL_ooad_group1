package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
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

    public record ExportedReport(String filename, String contentType, byte[] content) {}

    @Transactional
    public ExportedReport exportReport(String dean, String periodId, String rawFormat, List<String> rawMetrics) {
        String format = rawFormat == null || rawFormat.isBlank()
                ? "csv"
                : rawFormat.strip().toLowerCase(Locale.ROOT);
        require(
                Set.of("csv", "json").contains(format),
                HttpStatus.BAD_REQUEST,
                "Định dạng xuất báo cáo không hỗ trợ (chọn csv hoặc json).");
        var data = summary(periodId);
        @SuppressWarnings("unchecked")
        var period = (Map<String, Object>) data.get("period");
        var topics = db.findPeriodTopicsForReport(periodId);
        Set<String> allMetrics = Set.of("topics", "scores", "students", "reports", "appeals");
        List<String> selectedMetrics = (rawMetrics == null || rawMetrics.isEmpty())
                ? List.of("topics", "scores", "students", "reports", "appeals")
                : rawMetrics.stream()
                        .filter(Objects::nonNull)
                        .map(m -> m.strip().toLowerCase(Locale.ROOT))
                        .filter(allMetrics::contains)
                        .distinct()
                        .toList();
        if (selectedMetrics.isEmpty()) selectedMetrics = List.of("topics", "scores", "students", "reports", "appeals");
        String safeCode = str(period, "period_id").replaceAll("[^a-zA-Z0-9_-]", "_");
        byte[] bytes;
        String contentType;
        String filename;
        if ("json".equals(format)) {
            var payload = new LinkedHashMap<String, Object>();
            payload.put("period", period);
            payload.put("exported_at", LocalDateTime.now(clock).toString());
            payload.put("selected_metrics", selectedMetrics);
            var metricsMap = new LinkedHashMap<String, Object>();
            if (selectedMetrics.contains("topics")) {
                metricsMap.put("total_topics", data.get("total_topics"));
                metricsMap.put("pending_topics", data.get("pending_topics"));
                metricsMap.put("approved_topics", data.get("approved_topics"));
                metricsMap.put("in_progress_topics", data.get("in_progress_topics"));
                metricsMap.put("under_evaluation_topics", data.get("under_evaluation_topics"));
                metricsMap.put("evaluated_topics", data.get("evaluated_topics"));
                metricsMap.put("under_appeal_topics", data.get("under_appeal_topics"));
                metricsMap.put("rejected_topics", data.get("rejected_topics"));
            }
            if (selectedMetrics.contains("scores")) {
                metricsMap.put("average_defense_score", data.get("average_defense_score"));
            }
            if (selectedMetrics.contains("students")) {
                metricsMap.put("active_students", data.get("active_students"));
            }
            if (selectedMetrics.contains("reports")) {
                metricsMap.put("submitted_reports", data.get("submitted_reports"));
            }
            if (selectedMetrics.contains("appeals")) {
                metricsMap.put("open_appeals", data.get("open_appeals"));
            }
            payload.put("summary", metricsMap);
            payload.put("topics", topics);
            try {
                bytes = new ObjectMapper()
                        .findAndRegisterModules()
                        .writerWithDefaultPrettyPrinter()
                        .writeValueAsBytes(payload);
            } catch (Exception ex) {
                throw new IllegalStateException("Không thể kết xuất báo cáo JSON.", ex);
            }
            contentType = "application/json;charset=UTF-8";
            filename = "bao-cao-dot-" + safeCode + ".json";
        } else {
            var csv = new StringBuilder();
            csv.append('\uFEFF');
            csv.append("Báo cáo tổng hợp đợt NCKH,")
                    .append(csvCell(period.get("period_name")))
                    .append('\n');
            csv.append("Năm học,").append(csvCell(period.get("academic_year"))).append('\n');
            csv.append("Trạng thái đợt,").append(csvCell(period.get("status"))).append('\n');
            csv.append("Thời điểm xuất,")
                    .append(csvCell(LocalDateTime.now(clock).toString()))
                    .append("\n\n");
            csv.append("Chỉ tiêu thống kê,Giá trị\n");
            if (selectedMetrics.contains("topics")) {
                csv.append("Tổng số đề tài,")
                        .append(csvCell(data.get("total_topics")))
                        .append('\n');
                csv.append("Chờ phê duyệt,")
                        .append(csvCell(data.get("pending_topics")))
                        .append('\n');
                csv.append("Đã duyệt / mở đăng ký,")
                        .append(csvCell(data.get("approved_topics")))
                        .append('\n');
                csv.append("Đang thực hiện,")
                        .append(csvCell(data.get("in_progress_topics")))
                        .append('\n');
                csv.append("Đang nghiệm thu,")
                        .append(csvCell(data.get("under_evaluation_topics")))
                        .append('\n');
                csv.append("Đã đánh giá,")
                        .append(csvCell(data.get("evaluated_topics")))
                        .append('\n');
                csv.append("Đang phúc khảo,")
                        .append(csvCell(data.get("under_appeal_topics")))
                        .append('\n');
                csv.append("Từ chối,")
                        .append(csvCell(data.get("rejected_topics")))
                        .append('\n');
            }
            if (selectedMetrics.contains("scores")) {
                csv.append("Điểm nghiệm thu trung bình,")
                        .append(csvCell(data.get("average_defense_score")))
                        .append('\n');
            }
            if (selectedMetrics.contains("students")) {
                csv.append("Sinh viên tham gia,")
                        .append(csvCell(data.get("active_students")))
                        .append('\n');
            }
            if (selectedMetrics.contains("reports")) {
                csv.append("Báo cáo đã nộp,")
                        .append(csvCell(data.get("submitted_reports")))
                        .append('\n');
            }
            if (selectedMetrics.contains("appeals")) {
                csv.append("Đơn phúc khảo chưa xử lý,")
                        .append(csvCell(data.get("open_appeals")))
                        .append('\n');
            }
            csv.append(
                    "\nMã đề tài,Tên đề tài,Lĩnh vực,Giảng viên hướng dẫn,Trạng thái,SV đã duyệt,Chỉ tiêu,Số báo cáo đã nộp,Điểm nghiệm thu\n");
            for (var topic : topics) {
                csv.append(csvCell(topic.get("topic_code")))
                        .append(',')
                        .append(csvCell(topic.get("title")))
                        .append(',')
                        .append(csvCell(topic.get("research_area")))
                        .append(',')
                        .append(csvCell(topic.get("supervisor_name")))
                        .append(',')
                        .append(csvCell(topic.get("status")))
                        .append(',')
                        .append(csvCell(topic.get("current_approved_students")))
                        .append(',')
                        .append(csvCell(topic.get("max_quota")))
                        .append(',')
                        .append(csvCell(topic.get("submitted_reports")))
                        .append(',')
                        .append(csvCell(topic.get("final_defense_score")))
                        .append('\n');
            }
            bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
            contentType = "text/csv;charset=UTF-8";
            filename = "bao-cao-dot-" + safeCode + ".csv";
        }
        audit.record(
                dean,
                "PERIOD_REPORT_EXPORTED",
                "ResearchPeriod",
                periodId,
                Map.of("format", format, "metrics", selectedMetrics, "topicCount", topics.size()));
        return new ExportedReport(filename, contentType, bytes);
    }

    private static String csvCell(Object raw) {
        if (raw == null) return "";
        String value = raw.toString();
        if (!value.isEmpty() && Set.of('=', '+', '-', '@', '\t', '\r').contains(value.charAt(0))) {
            value = "'" + value;
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
