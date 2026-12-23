package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.PeriodStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ShiftStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class RegistrationShiftManager {
    private final ResearchTopicDB db;
    private final UserDB users;
    private final IBackgroundJobSchedulerSystem jobs;
    private final IFacultyManagementSystem faculty;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    RegistrationShiftManager(
            ResearchTopicDB db,
            UserDB users,
            IBackgroundJobSchedulerSystem jobs,
            IFacultyManagementSystem faculty,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock) {
        this.db = db;
        this.users = users;
        this.jobs = jobs;
        this.faculty = faculty;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
    }

    public record ShiftInput(
            String periodId,
            String shiftName,
            LocalDateTime openTime,
            LocalDateTime closeTime,
            Integer minStudentQuota,
            List<String> topicIds) {}

    public record ShiftTopic(String topicId, Integer maxQuota) {}

    public List<Map<String, Object>> list() {
        return db.listShifts();
    }

    public List<Map<String, Object>> eligibleTopics(String period) {
        return db.findEligibleTopicsForShift(period);
    }

    @Transactional
    public String create(String actor, ShiftInput input) {
        String periodId = text(input.periodId(), 36, "Đợt");
        var period = db.lockPeriod(periodId);
        var now = LocalDateTime.now(clock);
        require(
                Set.of(
                                        PeriodStatusEnum.PUBLISHED.name(),
                                        PeriodStatusEnum.PROPOSAL_OPEN.name(),
                                        PeriodStatusEnum.REGISTRATION_OPEN.name())
                                .contains(period.get("status"))
                        && input.openTime() != null
                        && input.closeTime() != null
                        && input.openTime().isBefore(input.closeTime())
                        && input.closeTime().isAfter(now)
                        && !input.openTime().isBefore(time(period, "registration_start_date"))
                        && !input.closeTime().isAfter(time(period, "registration_end_date")),
                HttpStatus.BAD_REQUEST,
                "Giờ mở và đóng ca phải nằm trong thời gian đăng ký của đợt đã công bố.");
        int min = input.minStudentQuota() == null ? 1 : input.minStudentQuota();
        require(min >= 1 && min <= 5, HttpStatus.BAD_REQUEST, "Chỉ tiêu tối thiểu từ 1 đến 5.");
        require(
                !db.existsOverlappingShift(periodId, input.openTime(), input.closeTime()),
                HttpStatus.CONFLICT,
                "Ca đăng ký bị trùng giờ với ca khác.");
        String shift = id();
        db.insertShift(
                shift, periodId, text(input.shiftName(), 150, "Tên ca"), input.openTime(), input.closeTime(), min);
        if (input.topicIds() != null) {
            require(input.topicIds().size() <= 100, HttpStatus.BAD_REQUEST, "Tối đa 100 đề tài trong một yêu cầu.");
            for (String topic : input.topicIds().stream().distinct().sorted().toList())
                attach(shift, periodId, min, new ShiftTopic(topic, null));
        }
        jobs.scheduleShiftJobs(shift, input.openTime(), input.closeTime(), 0);
        var recipients = new LinkedHashSet<>(users.activeWithRole("STUDENT"));
        recipients.addAll(users.activeWithRole("LECTURER"));
        if (!recipients.isEmpty()) {
            notify.sendLinked(actor, recipients, "Đã lên lịch ca đăng ký", input.shiftName(), "WEB", "#periods");
        }
        audit.record(actor, "SHIFT_CREATED", "RegistrationShift", shift, Map.of("periodId", periodId));
        return shift;
    }

    @Transactional
    public void addTopic(String actor, String shiftId, ShiftTopic input) {
        var shift = db.lockShift(shiftId);
        require(
                Set.of(ShiftStatusEnum.UPCOMING.name(), ShiftStatusEnum.OPEN.name())
                                .contains(shift.get("status"))
                        && LocalDateTime.now(clock).isBefore(time(shift, "close_time")),
                HttpStatus.CONFLICT,
                "Ca đã kết thúc hoặc bị hủy.");
        attach(shiftId, str(shift, "period_id"), number(shift, "min_student_quota"), input);
        audit.record(actor, "SHIFT_TOPIC_UPDATED", "RegistrationShift", shiftId, Map.of("topicId", input.topicId()));
    }

    private void attach(String shiftId, String period, int min, ShiftTopic input) {
        var topic = db.lockTopic(text(input.topicId(), 36, "Đề tài"));
        require(
                period.equals(topic.get("period_id"))
                        && Set.of(TopicStatusEnum.APPROVED.name(), TopicStatusEnum.FULL_QUOTA.name())
                                .contains(topic.get("status")),
                HttpStatus.CONFLICT,
                "Chỉ đưa đề tài đã duyệt trong cùng đợt vào ca.");
        String existing = db.findActiveShiftForTopic(input.topicId());
        require(
                existing == null || existing.equals(shiftId),
                HttpStatus.CONFLICT,
                "Đề tài đã có mặt trong ca đăng ký khác.");
        int count = number(topic, "current_approved_students");
        int capacity = input.maxQuota() == null ? number(topic, "max_quota") : input.maxQuota();
        require(
                capacity >= min && capacity >= count && capacity <= 5,
                HttpStatus.BAD_REQUEST,
                "Chỉ tiêu phải phù hợp với ca và số sinh viên đã duyệt.");
        db.attachTopicToShift(shiftId, input.topicId());
        if (input.maxQuota() != null) {
            db.updateTopicQuotaAndStatus(
                    input.topicId(),
                    capacity,
                    (capacity == count ? TopicStatusEnum.FULL_QUOTA : TopicStatusEnum.APPROVED).name());
            if (capacity == count) {
                var waiting = db.findPendingStudentsForTopicForUpdate(input.topicId());
                db.rejectRemainingPendingForTopic(input.topicId(), "Đề tài đã đủ chỉ tiêu");
                if (!waiting.isEmpty())
                    notify.sendLinked(
                            null, waiting, "Đề tài đã đủ chỉ tiêu", str(topic, "title"), "BOTH", "#registrations");
            }
        }
    }

    @Transactional
    public void cancel(String actor, String shiftId, String reason) {
        reason = text(reason, 1000, "Lý do");
        var shift = db.lockShift(shiftId);
        require(
                Set.of(ShiftStatusEnum.OPEN.name(), ShiftStatusEnum.UPCOMING.name())
                        .contains(shift.get("status")),
                HttpStatus.CONFLICT,
                "Chỉ hủy được ca chưa kết thúc.");
        db.cancelShift(shiftId, reason);
        jobs.cancel(shiftId);
        var affected = db.findPendingStudentsInShift(shiftId);
        db.cancelPendingRegistrationsInShift(shiftId, reason);
        var supervisors = db.findSupervisorsInShift(shiftId);
        if (!affected.isEmpty())
            notify.sendLinked(actor, affected, "Ca đăng ký đã bị hủy", reason, "BOTH", "#registrations");
        var lecturerRecipients =
                supervisors.stream().filter(id -> !affected.contains(id)).toList();
        if (!lecturerRecipients.isEmpty())
            notify.sendLinked(actor, lecturerRecipients, "Ca đăng ký đã bị hủy", reason, "BOTH", "#applicants");
        audit.record(actor, "SHIFT_CANCELLED", "RegistrationShift", shiftId, Map.of("reason", reason));
    }

    @Transactional
    public String close(String actor, String shiftId) {
        var shift = db.lockShift(shiftId);
        require(
                ShiftStatusEnum.OPEN.name().equals(shift.get("status")),
                HttpStatus.CONFLICT,
                "Chỉ đóng được ca đang mở.");
        long version = ((Number) shift.get("schedule_version")).longValue() + 1;
        var topics = db.findTopicIdsInShift(shiftId);
        var approved = new ArrayList<Map<String, Object>>();
        for (String topicId : topics) {
            var topic = db.lockTopic(topicId);
            var students = db.findActiveMembersForTopic(topicId);
            if (Set.of(TopicStatusEnum.APPROVED.name(), TopicStatusEnum.FULL_QUOTA.name())
                            .contains(topic.get("status"))
                    && students.size() >= number(shift, "min_student_quota")) {
                db.updateTopicStatus(topicId, TopicStatusEnum.IN_PROGRESS.name());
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
        db.rejectPendingRegistrationsInShift(shiftId, "Ca đăng ký đã đóng");
        db.closeShift(shiftId, version);
        jobs.cancel(shiftId);
        String task = faculty.exportApprovedTopicsAndGroups(shiftId, version, approved);
        notify.sendLinked(
                actor, users.activeWithRole("ADMIN"), "Ca đăng ký đã đóng", str(shift, "shift_name"), "WEB", "#shifts");
        audit.record(
                actor,
                "SHIFT_CLOSED",
                "RegistrationShift",
                shiftId,
                Map.of("syncTaskId", task, "groups", approved.size()));
        return task;
    }

    public List<Map<String, Object>> tasks() {
        return faculty.listSyncTasks();
    }

    @Transactional
    public void retry(String actor, String task) {
        faculty.retrySync(task);
        audit.record(actor, "FACULTY_SYNC_REQUEUED", "FacultySyncTask", task, Map.of());
    }
}
