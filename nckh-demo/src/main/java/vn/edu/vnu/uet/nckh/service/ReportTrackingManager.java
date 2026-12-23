package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.ReportStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ReportTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class ReportTrackingManager {
    private static final String SUBMIT_REPORT = "SUBMIT_REPORT";
    private static final int REPORT_PHASE = 1;
    private static final List<ReportTypeEnum> SUBMISSION_TYPES = List.of(ReportTypeEnum.PERIODIC, ReportTypeEnum.FINAL);
    private final ResearchTopicDB topics;
    private final UserDB users;
    private final AdminDB admin;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    ReportTrackingManager(
            ResearchTopicDB topics,
            UserDB users,
            AdminDB admin,
            IFileSecurityAndStorageSystem files,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock) {
        this.topics = topics;
        this.users = users;
        this.admin = admin;
        this.files = files;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
    }

    public record ReportInput(String reportType, Integer phaseNumber, String note) {}

    public record TrackingInput(BigDecimal score, String comment) {}

    public record SubmissionContext(
            LocalDateTime reportDeadline, boolean submissionsOpen, int phaseNumber, List<ReportTypeEnum> reportTypes) {}

    public record SubmissionReceipt(String id, boolean created) {}

    @Transactional(readOnly = true)
    public SubmissionContext getSubmissionContext(String student, String topicId) {
        require(topics.member(student, topicId), HttpStatus.FORBIDDEN, "Bạn không thuộc nhóm nghiên cứu này.");
        var topic = topics.findWorkspaceTopic(topicId);
        return new SubmissionContext(
                time(topic, "report_deadline"),
                submissionsOpen(topic, time(topic, "defense_date")),
                REPORT_PHASE,
                SUBMISSION_TYPES);
    }

    public List<Map<String, Object>> myTopics(String student) {
        return topics.findStudentActiveTopics(student);
    }

    public List<Map<String, Object>> list(String actor, boolean staff) {
        return list(actor, staff, null);
    }

    List<Map<String, Object>> list(String actor, boolean staff, String topicId) {
        return topics.findReportsByActor(actor, staff, topicId);
    }

    boolean submissionsOpen(Map<String, Object> topic, LocalDateTime defenseDate) {
        return Set.of(TopicStatusEnum.IN_PROGRESS.name(), TopicStatusEnum.UNDER_EVALUATION.name())
                        .contains(topic.get("status"))
                && LocalDateTime.now(clock).isBefore(defenseDate);
    }

    @Transactional
    public SubmissionReceipt submit(
            String actor, String topicId, ReportInput dto, IFileSecurityAndStorageSystem.Upload upload, String rawKey) {
        String key = rawKey == null ? null : text(rawKey, 128, "Idempotency-Key");
        if (key != null) users.lock(actor);
        var topic = topics.lockTopic(topicId);
        require(topics.member(actor, topicId), HttpStatus.FORBIDDEN, "Bạn không thuộc nhóm nghiên cứu này.");
        if (key != null) {
            var saved = topics.findIdempotencyRecord(actor, SUBMIT_REPORT, key);
            if (saved != null) {
                require(
                        topicId.equals(saved.get("target_resource_id")),
                        HttpStatus.CONFLICT,
                        "Yêu cầu này đã được gửi cho đề tài khác. Tải lại trang rồi thử lại.");
                return new SubmissionReceipt(str(saved, "response_id"), false);
            }
        }
        require(upload != null, HttpStatus.BAD_REQUEST, "Chọn tệp báo cáo.");
        require(
                SUBMISSION_TYPES.stream().anyMatch(type -> type.name().equals(dto.reportType()))
                        && Integer.valueOf(REPORT_PHASE).equals(dto.phaseNumber()),
                HttpStatus.BAD_REQUEST,
                "Đợt này sử dụng mốc 1 cho báo cáo định kỳ và báo cáo tổng kết.");
        var period = topics.findPeriodById(str(topic, "period_id"));
        LocalDateTime defenseDate = time(period, "defense_date");
        require(submissionsOpen(topic, defenseDate), HttpStatus.CONFLICT, "Đề tài hiện không nhận báo cáo.");
        var prior = topics.findLatestReportForUpdate(topicId, dto.reportType(), dto.phaseNumber());
        boolean replacePlaceholder =
                prior != null && ReportStatusEnum.NOT_SUBMITTED.name().equals(prior.get("submission_status"));
        int version = prior == null ? 1 : number(prior, "version_no") + 1;
        String report = replacePlaceholder ? str(prior, "report_id") : id();
        String file =
                files.store(actor, "REPORT", report, IFileSecurityAndStorageSystem.Purpose.PROGRESS_REPORT, upload);
        LocalDateTime submitted = LocalDateTime.now(clock);
        require(submitted.isBefore(defenseDate), HttpStatus.CONFLICT, "Đề tài hiện không nhận báo cáo.");
        String status = (submitted.isAfter(time(period, "report_deadline"))
                        ? ReportStatusEnum.LATE
                        : ReportStatusEnum.ON_TIME)
                .name();
        if (replacePlaceholder) {
            topics.updateProgressReportSubmission(
                    report, actor, optional(dto.note(), 8000), file, submitted, status, version);
        } else {
            topics.insertProgressReport(
                    report,
                    topicId,
                    actor,
                    dto.reportType(),
                    dto.phaseNumber(),
                    optional(dto.note(), 8000),
                    file,
                    submitted,
                    status,
                    version);
        }
        if (key != null) topics.saveIdempotencyRecord(id(), actor, SUBMIT_REPORT, key, topicId, report);
        notify.sendLinked(
                actor,
                List.of(str(topic, "supervisor_id")),
                "Có báo cáo nghiên cứu mới",
                str(topic, "title"),
                "WEB",
                "#tracking/" + report);
        audit.record(actor, "REPORT_SUBMITTED", "ProgressReport", report, Map.of("topicId", topicId, "timing", status));
        return new SubmissionReceipt(report, true);
    }

    @Transactional
    public Map<String, Object> scoreReport(String lecturer, String reportId, TrackingInput dto) {
        var relation = topics.findReportTopicId(reportId);
        var topic = topics.lockTopic(str(relation, "topic_id"));
        require(
                lecturer.equals(topic.get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Chỉ giảng viên hướng dẫn được chấm báo cáo.");
        var report = topics.lockProgressReport(reportId);
        require(
                Set.of(TopicStatusEnum.IN_PROGRESS.name(), TopicStatusEnum.UNDER_EVALUATION.name())
                                .contains(topic.get("status"))
                        && Set.of(
                                        ReportStatusEnum.ON_TIME.name(),
                                        ReportStatusEnum.LATE.name(),
                                        ReportStatusEnum.EVALUATED.name())
                                .contains(report.get("submission_status")),
                HttpStatus.CONFLICT,
                "Báo cáo chưa được nộp hoặc đề tài đã chốt điểm.");
        String comment = text(dto.comment(), 8000, "Nhận xét", HttpStatus.UNPROCESSABLE_ENTITY);
        BigDecimal newScore = score(dto.score());
        topics.updateProgressReportEvaluation(reportId, newScore, comment);
        var previous = new LinkedHashMap<String, Object>();
        previous.put("score", report.get("process_score"));
        previous.put("status", report.get("submission_status"));
        audit.recordChange(
                lecturer,
                "REPORT_EVALUATED",
                "ProgressReport",
                reportId,
                previous,
                Map.of("score", newScore, "status", ReportStatusEnum.EVALUATED.name()));
        var group = topics.findActiveMemberIds(str(topic, "topic_id"));
        notify.sendLinked(
                lecturer,
                group,
                "Báo cáo đã được nhận xét",
                str(topic, "title"),
                "WEB",
                "#workspace/" + str(topic, "topic_id") + "/reports");
        return topics.findReportDetail(reportId);
    }

    @Transactional
    public void remind(String lecturer, String topicId) {
        var topic = topics.lockTopic(topicId);
        require(lecturer.equals(topic.get("supervisor_id")), HttpStatus.FORBIDDEN, "Bạn không hướng dẫn đề tài này.");
        var period = topics.findPeriodById(str(topic, "period_id"));
        require(
                LocalDateTime.now(clock).isAfter(time(period, "report_deadline"))
                        && topics.countSubmittedPeriodicReports(topicId) == 0,
                HttpStatus.CONFLICT,
                "Nhóm chưa quá hạn hoặc đã nộp báo cáo.");
        int cooldown = admin.getIntConfigValue("report_reminder_cooldown_hours", 24);
        var since = LocalDateTime.now(clock).minusHours(cooldown);
        require(
                admin.countRecentReminders(topicId, since) == 0,
                HttpStatus.CONFLICT,
                "Đã có nhắc hạn trong thời gian gần đây.");
        var students = topics.findActiveMemberIds(topicId);
        require(!students.isEmpty(), HttpStatus.CONFLICT, "Đề tài chưa có nhóm sinh viên.");
        notify.sendLinked(
                lecturer,
                students,
                "Nhắc nộp báo cáo quá hạn",
                str(topic, "title"),
                "BOTH",
                "#workspace/" + topicId + "/reports");
        audit.record(lecturer, "REPORT_REMINDER_SENT", "ResearchTopic", topicId, Map.of());
    }

    public IFileSecurityAndStorageSystem.Download download(
            String actor, String reportId, String fileId, boolean staff, boolean student) {
        var report = topics.findReportDownloadMeta(reportId);
        require(
                (staff && actor.equals(report.get("supervisor_id")))
                        || (student && topics.member(actor, str(report, "topic_id"))),
                HttpStatus.FORBIDDEN,
                "Bạn không có quyền đọc báo cáo của đề tài này.");
        require(fileId.equals(report.get("attachment_file_id")), HttpStatus.NOT_FOUND, "Tệp không thuộc báo cáo này.");
        return files.load("REPORT", reportId, fileId);
    }
}
