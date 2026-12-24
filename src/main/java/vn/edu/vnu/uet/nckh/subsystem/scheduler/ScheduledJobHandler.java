package vn.edu.vnu.uet.nckh.subsystem.scheduler;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import vn.edu.vnu.uet.nckh.domain.enums.AppointmentStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.PeriodStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ReportTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ShiftStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFacultyManagementSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Component
class ScheduledJobHandler {
    private final AdminDB admin;
    private final ResearchTopicDB topics;
    private final InteractionDB interactions;
    private final UserDB users;
    private final IFacultyManagementSystem faculty;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;
    private final TransactionTemplate tx;

    ScheduledJobHandler(
            AdminDB admin,
            ResearchTopicDB topics,
            InteractionDB interactions,
            UserDB users,
            IFacultyManagementSystem faculty,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock,
            PlatformTransactionManager transactionManager) {
        this.admin = admin;
        this.topics = topics;
        this.interactions = interactions;
        this.users = users;
        this.faculty = faculty;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
        this.tx = new TransactionTemplate(transactionManager);
    }

    void executeFallbackRecovery() {
        int resetCount = admin.resetInterruptedJobs();
        int overdueCount = admin.countOverduePendingJobs(LocalDateTime.now(clock));
        if (resetCount > 0 || overdueCount > 0) {
            audit.record(
                    null,
                    "SYSTEM_JOB_FALLBACK_RECOVERY",
                    "ScheduledJob",
                    null,
                    Map.of("resetCount", resetCount, "overdueCount", overdueCount));
        }
        runDue();
    }

    void runDue() {
        var now = LocalDateTime.now(clock);
        var jobs = admin.claimDueJobs(now);
        for (var job : jobs) {
            String jobId = str(job, "job_id");
            if (!admin.leaseScheduledJob(jobId)) continue;
            int attempts = number(job, "retry_count") + 1;
            try {
                String type = str(job, "job_type");
                String targetId = str(job, "target_id");
                long version = ((Number) job.get("schedule_version")).longValue();
                boolean executed = Boolean.TRUE.equals(tx.execute(status -> dispatch(type, targetId, version)));
                admin.updateJobStatus(jobId, executed ? "COMPLETED" : "SKIPPED", null, null);
            } catch (RuntimeException error) {
                LoggerFactory.getLogger(getClass()).warn("Không thể hoàn thành tác vụ {}", jobId, error);
                admin.updateJobStatus(
                        jobId, attempts >= 5 ? "FAILED" : "PENDING", attempts, now.plusSeconds(1L << attempts));
            }
        }
    }

    private boolean dispatch(String type, String targetId, long version) {
        return switch (type) {
            case "SHIFT_OPEN" -> handleShift(targetId, version, true);
            case "SHIFT_CLOSE" -> handleShift(targetId, version, false);
            case "PERIOD_REFRESH" -> refreshPeriod(targetId, version);
            case "REPORT_DEADLINE" -> {
                boolean refreshed = refreshPeriod(targetId, version);
                boolean marked = markOverdueReports(targetId, version);
                yield refreshed || marked;
            }
            case "APPOINTMENT_REMINDER" -> remindAppointment(targetId, version);
            default -> throw new IllegalArgumentException("Loại tác vụ không hợp lệ: " + type);
        };
    }

    private boolean handleShift(String shiftId, long version, boolean opening) {
        var shift = topics.lockShift(shiftId);
        if (version != ((Number) shift.get("schedule_version")).longValue()) return false;
        String status = str(shift, "status");
        var now = LocalDateTime.now(clock);
        if (opening
                && ShiftStatusEnum.UPCOMING.name().equals(status)
                && !now.isBefore(time(shift, "open_time"))
                && now.isBefore(time(shift, "close_time"))) {
            topics.openShift(shiftId);
            notify.sendLinked(
                    null,
                    users.activeWithRole("STUDENT"),
                    "Ca đăng ký đã mở",
                    str(shift, "shift_name"),
                    "WEB",
                    "#topics");
            audit.record(null, "SHIFT_OPENED", "RegistrationShift", shiftId, Map.of());
            return true;
        }
        if (!opening
                && Set.of(ShiftStatusEnum.OPEN.name(), ShiftStatusEnum.UPCOMING.name())
                        .contains(status)
                && !now.isBefore(time(shift, "close_time"))) {
            long nextVersion = ((Number) shift.get("schedule_version")).longValue() + 1;
            var shiftTopics = topics.findTopicIdsInShift(shiftId);
            var approved = new ArrayList<Map<String, Object>>();
            for (String topicId : shiftTopics) {
                var topic = topics.lockTopic(topicId);
                var students = topics.findActiveMembersForTopic(topicId);
                if (Set.of(TopicStatusEnum.APPROVED.name(), TopicStatusEnum.FULL_QUOTA.name())
                                .contains(topic.get("status"))
                        && students.size() >= number(shift, "min_student_quota")) {
                    topics.updateTopicStatus(topicId, TopicStatusEnum.IN_PROGRESS.name());
                    approved.add(Map.of(
                            "topicId",
                            topicId,
                            "topicCode",
                            topic.get("topic_code"),
                            "title",
                            topic.get("title"),
                            "supervisorId",
                            topic.get("supervisor_id"),
                            "students",
                            students));
                }
            }
            topics.rejectPendingRegistrationsInShift(shiftId, "Ca đăng ký đã đóng");
            topics.closeShift(shiftId, nextVersion);
            admin.cancelPendingJobs(shiftId);
            String task = faculty.exportApprovedTopicsAndGroups(shiftId, nextVersion, approved);
            notify.sendLinked(
                    null,
                    users.activeWithRole("ADMIN"),
                    "Ca đăng ký đã đóng",
                    str(shift, "shift_name"),
                    "WEB",
                    "#shifts");
            audit.record(
                    null,
                    "SHIFT_CLOSED",
                    "RegistrationShift",
                    shiftId,
                    Map.of("syncTaskId", task, "groups", approved.size()));
            return true;
        }
        return false;
    }

    private boolean refreshPeriod(String periodId, long version) {
        var period = topics.lockPeriod(periodId);
        if (version != ((Number) period.get("schedule_version")).longValue()
                || Set.of(PeriodStatusEnum.DRAFT.name(), PeriodStatusEnum.SUMMARIZED.name())
                        .contains(period.get("status"))) return false;
        var now = LocalDateTime.now(clock);
        String status;
        if (!now.isBefore(time(period, "result_publish_date"))) status = PeriodStatusEnum.RESULTS_PUBLISHED.name();
        else if (!now.isBefore(time(period, "report_deadline"))) status = PeriodStatusEnum.DEFENSE_PHASE.name();
        else if (!now.isBefore(time(period, "registration_end_date"))) status = PeriodStatusEnum.IN_EXECUTION.name();
        else if (!now.isBefore(time(period, "registration_start_date")))
            status = PeriodStatusEnum.REGISTRATION_OPEN.name();
        else if (!now.isBefore(time(period, "proposal_start_date"))) status = PeriodStatusEnum.PROPOSAL_OPEN.name();
        else status = PeriodStatusEnum.PUBLISHED.name();
        if (!status.equals(period.get("status"))) {
            topics.updatePeriodStatus(periodId, status);
            audit.record(null, "PERIOD_PHASE_CHANGED", "ResearchPeriod", periodId, Map.of("status", status));
        }
        return true;
    }

    private boolean markOverdueReports(String periodId, long version) {
        var period = topics.lockPeriod(periodId);
        if (((Number) period.get("schedule_version")).longValue() != version
                || LocalDateTime.now(clock).isBefore(time(period, "report_deadline"))) return false;
        var groupIds = topics.findActiveTopicsInPeriod(periodId);
        for (String topicId : groupIds) {
            topics.lockTopic(topicId);
            var members = topics.findActiveMemberIds(topicId);
            if (members.isEmpty()) continue;
            for (String type : List.of(ReportTypeEnum.PERIODIC.name(), ReportTypeEnum.FINAL.name())) {
                if (topics.existsReportForPhaseForUpdate(topicId, type)) continue;
                topics.insertNotSubmittedReport(id(), topicId, members.getFirst(), type);
            }
        }
        return true;
    }

    private boolean remindAppointment(String appointmentId, long version) {
        var row = interactions.findAppointmentByIdForUpdate(appointmentId);
        if (!AppointmentStatusEnum.CONFIRMED.name().equals(row.get("status"))
                || flag(row, "is_reminder_sent")
                || ((Number) row.get("schedule_version")).longValue() != version
                || !LocalDateTime.now(clock).isBefore(time(row, "start_time"))) return false;
        interactions.markAppointmentReminderSent(appointmentId);
        String content = "Giờ hẹn " + time(row, "start_time").toString().replace('T', ' ');
        notify.sendLinked(null, List.of(str(row, "student_id")), "Lịch hẹn sắp bắt đầu", content, "BOTH", "#booking");
        notify.sendLinked(
                null, List.of(str(row, "lecturer_id")), "Lịch hẹn sắp bắt đầu", content, "BOTH", "#appointments");
        return true;
    }
}
