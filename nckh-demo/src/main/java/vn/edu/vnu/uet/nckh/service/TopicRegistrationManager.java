package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class TopicRegistrationManager {
    private static final String REGISTER_TOPIC = "REGISTER_TOPIC";
    private static final String ALREADY_APPROVED = "Bạn đã được duyệt vào một đề tài đang tham gia.";
    private static final String ALREADY_APPLIED = "Bạn đã gửi đăng ký đề tài này.";
    private final ResearchTopicDB db;
    private final UserDB users;
    private final INotificationSystem notify;
    private final IFileSecurityAndStorageSystem files;
    private final IAuditLogSystem audit;
    private final Clock clock;
    private final TopicEligibility eligibility;

    TopicRegistrationManager(
            ResearchTopicDB db,
            UserDB users,
            INotificationSystem notify,
            IFileSecurityAndStorageSystem files,
            IAuditLogSystem audit,
            Clock clock,
            TopicEligibility eligibility) {
        this.db = db;
        this.users = users;
        this.notify = notify;
        this.files = files;
        this.audit = audit;
        this.clock = clock;
        this.eligibility = eligibility;
    }

    public record RegistrationEligibility(Integer studyYear, List<String> warnings, String blockedReason) {}

    public RegistrationEligibility eligibility(String student, String topicId) {
        var topic = db.findVisibleTopicDetail(topicId);
        String blockedReason = registrationBlock(student, topicId);
        if (blockedReason != null) return new RegistrationEligibility(null, List.of(), blockedReason);
        var result = eligibility.check(topic, users.findStudentProfileByAccountId(student));
        return new RegistrationEligibility(result.studyYear(), result.warnings(), null);
    }

    public record RegistrationReceipt(String registrationId, RegistrationStatusEnum status, boolean created) {}

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public RegistrationReceipt register(String student, String topicId, String rawKey, String explanation) {
        String key = text(rawKey, 128, "Idempotency-Key");
        users.lock(student);
        var saved = db.findIdempotencyRecord(student, REGISTER_TOPIC, key);
        if (saved != null) {
            require(
                    topicId.equals(saved.get("target_resource_id")),
                    HttpStatus.CONFLICT,
                    "Yêu cầu này đã được gửi cho đề tài khác. Tải lại trang rồi thử lại.");
            return new RegistrationReceipt(str(saved, "response_id"), RegistrationStatusEnum.PENDING, false);
        }
        String blockedReason = registrationBlock(student, topicId);
        require(blockedReason == null, HttpStatus.CONFLICT, blockedReason);
        ensureShift(topicId);
        var topic = db.lockTopic(topicId);
        String period = str(topic, "period_id");
        require(
                TopicStatusEnum.APPROVED.name().equals(topic.get("status"))
                        && number(topic, "current_approved_students") < number(topic, "max_quota"),
                HttpStatus.CONFLICT,
                "Đề tài chưa nhận đăng ký hoặc đã đủ chỉ tiêu.");
        var snapshot = users.findStudentProfileSnapshot(student);
        var result = eligibility.check(topic, snapshot);
        boolean exception = !result.warnings().isEmpty();
        require(
                !exception || (explanation != null && !explanation.isBlank()),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Bạn chưa đạt tiêu chí của đề tài. Nhập lý do đăng ký ngoại lệ để gửi.");
        String exceptionReason = exception ? text(explanation, 2000, "Lý do đăng ký ngoại lệ") : null;
        snapshot.put("study_year", result.studyYear());
        snapshot.put("minimum_gpa", topic.get("minimum_gpa"));
        snapshot.put("eligible_study_years", topic.get("eligible_study_years"));
        snapshot.put("eligibility_warnings", result.warnings());
        String registered = id();
        db.insertRegistration(registered, topicId, student, period, snapshot, exceptionReason);
        db.saveIdempotencyRecord(id(), student, REGISTER_TOPIC, key, topicId, registered);
        notify.sendLinked(
                student,
                List.of(str(topic, "supervisor_id")),
                exception ? "Có đăng ký đề tài ngoại lệ" : "Có đăng ký đề tài mới",
                topicLabel(topic),
                "WEB",
                "#applicants/" + registered);
        audit.record(
                student,
                "TOPIC_REGISTERED",
                "TopicRegistration",
                registered,
                Map.of("topicId", topicId, "exception", exception));
        return new RegistrationReceipt(registered, RegistrationStatusEnum.PENDING, true);
    }

    private String registrationBlock(String student, String topicId) {
        if (db.hasAcceptedTopic(student)) return ALREADY_APPROVED;
        if (db.existsActiveRegistrationForTopic(topicId, student)) return ALREADY_APPLIED;
        return null;
    }

    public List<Map<String, Object>> mine(String student) {
        return db.findRegistrationsByStudent(student);
    }

    public List<Map<String, Object>> applicants(String lecturer) {
        return db.findApplicantsBySupervisor(lecturer);
    }

    public IFileSecurityAndStorageSystem.Download applicantCv(String lecturer, String registration, String file) {
        var row = db.findApplicantCvMeta(registration);
        require(
                lecturer.equals(row.get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Bạn không được truy cập hồ sơ của đề tài này.");
        require(file.equals(row.get("submitted_cv")), HttpStatus.NOT_FOUND, "Tệp không thuộc hồ sơ đã gửi.");
        return files.load("PROFILE", str(row, "profile_id"), file);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Map<String, Object> decide(String lecturer, String registration, String action, String reason) {
        var reference = db.findRegistrationRef(registration);
        String student = str(reference, "student_id"), topicId = str(reference, "topic_id");
        users.lock(student);
        ensureShift(topicId);
        var topic = db.lockTopic(topicId);
        var request = db.lockRegistration(registration);
        require(lecturer.equals(topic.get("supervisor_id")), HttpStatus.FORBIDDEN, "Bạn không hướng dẫn đề tài này.");
        String period = str(topic, "period_id");
        String target = "#registrations/" + registration;
        if (action.equals("unassign")) {
            require(
                    RegistrationStatusEnum.APPROVED.name().equals(request.get("status"))
                            && db.countReportsByTopic(topicId) == 0
                            && db.countReportAssignmentSubmissionsByTopic(topicId) == 0,
                    HttpStatus.CONFLICT,
                    "Không thể hủy phân công khi đề tài đã nộp báo cáo hoặc hồ sơ chưa được duyệt.");
            db.deactivateMembership(student, topicId);
            db.decrementTopicApprovedCount(topicId);
            setStatus(registration, RegistrationStatusEnum.UNASSIGNED.name(), text(reason, 1000, "Lý do"));
            notify.sendLinked(lecturer, List.of(student), "Đã hủy phân công", reason, "BOTH", target);
        } else {
            require(
                    RegistrationStatusEnum.PENDING.name().equals(request.get("status")),
                    HttpStatus.CONFLICT,
                    "Đơn đã được xử lý.");
            if (action.equals("reject")) {
                String rejection = text(reason, 1000, "Lý do", HttpStatus.UNPROCESSABLE_ENTITY);
                setStatus(registration, RegistrationStatusEnum.REJECTED.name(), rejection);
                notify.sendLinked(lecturer, List.of(student), "Đăng ký đề tài bị từ chối", rejection, "BOTH", target);
            } else {
                approve(lecturer, registration, student, topicId, period, topic, optional(reason, 1000));
            }
        }
        audit.record(
                lecturer,
                "REGISTRATION_" + action.toUpperCase(Locale.ROOT),
                "TopicRegistration",
                registration,
                Map.of("topicId", topicId));
        return db.findApplicant(registration);
    }

    private void approve(
            String lecturer,
            String registration,
            String student,
            String topicId,
            String period,
            Map<String, Object> topic,
            String review) {
        int next = number(topic, "current_approved_students") + 1, max = number(topic, "max_quota");
        require(
                TopicStatusEnum.APPROVED.name().equals(topic.get("status")) && next <= max,
                HttpStatus.CONFLICT,
                "Đề tài đã đủ chỉ tiêu.");
        require(
                !db.hasAcceptedTopic(student),
                HttpStatus.CONFLICT,
                "Sinh viên đã được duyệt vào một đề tài đang tham gia.");
        db.saveMembership(id(), student, period, topicId);
        setStatus(registration, RegistrationStatusEnum.APPROVED.name(), null);
        if (review != null && !review.isBlank()) db.saveRegistrationReview(registration, review.strip());
        db.cancelOtherPendingRegistrations(student);
        db.updateTopicApprovedCountAndStatus(
                topicId, next, (next == max ? TopicStatusEnum.FULL_QUOTA : TopicStatusEnum.APPROVED).name());
        if (next == max) {
            List<String> remaining = db.findPendingStudentsForTopicForUpdate(topicId);
            db.rejectRemainingPendingForTopic(topicId, "Đề tài đã đủ chỉ tiêu");
            if (!remaining.isEmpty())
                notify.sendLinked(
                        lecturer, remaining, "Đề tài đã đủ chỉ tiêu", topicLabel(topic), "BOTH", "#registrations");
        }
        notify.sendLinked(
                lecturer,
                List.of(student),
                "Đăng ký đề tài được chấp thuận",
                topicLabel(topic),
                "BOTH",
                "#registrations/" + registration);
    }

    private static String topicLabel(Map<String, Object> topic) {
        return str(topic, "topic_code") + " · " + str(topic, "title");
    }

    private void setStatus(String id, String status, String reason) {
        db.updateRegistrationStatus(id, status, LocalDateTime.now(clock), reason);
    }

    private void ensureShift(String topic) {
        var now = LocalDateTime.now(clock);
        var shift = db.findOpenShiftForTopicForUpdate(topic, now);
        require(
                shift != null
                        && !now.isBefore(time(shift, "registration_start_date"))
                        && now.isBefore(time(shift, "registration_end_date")),
                HttpStatus.CONFLICT,
                "Ca đăng ký đang đóng hoặc chưa đến thời gian xử lý.");
    }
}
