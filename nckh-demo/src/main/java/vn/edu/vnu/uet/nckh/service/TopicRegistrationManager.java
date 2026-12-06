package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class TopicRegistrationManager {
    private static final String REGISTER_TOPIC = "REGISTER_TOPIC";
    private final ResearchTopicDB db;
    private final UserDB users;
    private final INotificationSystem notify;
    private final IFileSecurityAndStorageSystem files;
    private final IAuditLogSystem audit;
    private final Clock clock;

    TopicRegistrationManager(ResearchTopicDB db, UserDB users, INotificationSystem notify, IFileSecurityAndStorageSystem files,
                             IAuditLogSystem audit, Clock clock) {
        this.db = db; this.users = users; this.notify = notify; this.files = files; this.audit = audit; this.clock = clock;
    }

    @Transactional
    public Map<String,Object> register(String student, String topicId, String rawKey) {
        String key = text(rawKey, 128, "Idempotency-Key");
        users.lock(student);
        var saved = db.findIdempotencyRecord(student, REGISTER_TOPIC, key);
        if (saved != null) {
            require(topicId.equals(saved.get("target_resource_id")), HttpStatus.CONFLICT, "Khóa yêu cầu đã dùng cho đề tài khác.");
            return Map.of("registrationId", str(saved, "response_id"), "status", RegistrationStatusEnum.PENDING.name());
        }
        ensureShift(topicId);
        var topic = db.lockTopic(topicId);
        String period = str(topic, "period_id");
        require(TopicStatusEnum.APPROVED.name().equals(topic.get("status")) && number(topic, "current_approved_students") < number(topic, "max_quota"),
            HttpStatus.CONFLICT, "Đề tài chưa nhận đăng ký hoặc đã đủ chỉ tiêu.");
        require(!db.existsActiveMembershipForPeriod(student, period), HttpStatus.CONFLICT, "Bạn đã thuộc một nhóm trong đợt này.");
        require(!db.existsActiveRegistrationForTopic(topicId, student), HttpStatus.CONFLICT, "Bạn đã gửi đăng ký đề tài này.");
        var snapshot = users.findStudentProfileSnapshot(student);
        String registered = id();
        db.insertRegistration(registered, topicId, student, period, snapshot);
        db.saveIdempotencyRecord(id(), student, REGISTER_TOPIC, key, topicId, registered);
        notify.send(student, List.of(str(topic, "supervisor_id")), "Có đăng ký đề tài mới", str(topic, "title"), "WEB");
        audit.record(student, "TOPIC_REGISTERED", "TopicRegistration", registered, Map.of("topicId", topicId));
        return Map.of("registrationId", registered, "status", RegistrationStatusEnum.PENDING.name());
    }

    public List<Map<String,Object>> mine(String student) {
        return db.findRegistrationsByStudent(student);
    }

    public List<Map<String,Object>> applicants(String lecturer) {
        return db.findApplicantsBySupervisor(lecturer);
    }

    public IFileSecurityAndStorageSystem.Download applicantCv(String lecturer, String registration, String file) {
        var row = db.findApplicantCvMeta(registration);
        require(lecturer.equals(row.get("supervisor_id")), HttpStatus.FORBIDDEN, "Bạn không được truy cập hồ sơ của đề tài này.");
        require(file.equals(row.get("submitted_cv")), HttpStatus.NOT_FOUND, "Tệp không thuộc hồ sơ đã gửi.");
        return files.load("PROFILE", str(row, "profile_id"), file);
    }

    @Transactional
    public void decide(String lecturer, String registration, String action, String reason) {
        var reference = db.findRegistrationRef(registration);
        String student = str(reference, "student_id"), topicId = str(reference, "topic_id");
        users.lock(student);
        ensureShift(topicId);
        var topic = db.lockTopic(topicId);
        var request = db.lockRegistration(registration);
        require(lecturer.equals(topic.get("supervisor_id")), HttpStatus.FORBIDDEN, "Bạn không hướng dẫn đề tài này.");
        String period = str(topic, "period_id");
        if (action.equals("unassign")) {
            require(RegistrationStatusEnum.APPROVED.name().equals(request.get("status")) && db.countReportsByTopic(topicId) == 0,
                HttpStatus.CONFLICT, "Không thể hủy phân công khi đề tài đã nộp báo cáo hoặc hồ sơ chưa được duyệt.");
            db.deactivateMembership(student, topicId);
            db.decrementTopicApprovedCount(topicId);
            setStatus(registration, RegistrationStatusEnum.UNASSIGNED.name(), text(reason, 1000, "Lý do"));
            notify.send(lecturer, List.of(student), "Đã hủy phân công", reason, "BOTH");
        } else {
            require(RegistrationStatusEnum.PENDING.name().equals(request.get("status")), HttpStatus.CONFLICT, "Đơn đã được xử lý.");
            if (action.equals("reject")) {
                setStatus(registration, RegistrationStatusEnum.REJECTED.name(), text(reason, 1000, "Lý do"));
                notify.send(lecturer, List.of(student), "Đăng ký đề tài bị từ chối", reason, "BOTH");
            } else {
                approve(lecturer, registration, student, topicId, period, topic);
            }
        }
        audit.record(lecturer, "REGISTRATION_" + action.toUpperCase(Locale.ROOT), "TopicRegistration", registration, Map.of("topicId", topicId));
    }

    private void approve(String lecturer, String registration, String student, String topicId, String period, Map<String,Object> topic) {
        int next = number(topic, "current_approved_students") + 1, max = number(topic, "max_quota");
        require(TopicStatusEnum.APPROVED.name().equals(topic.get("status")) && next <= max, HttpStatus.CONFLICT, "Đề tài đã đủ chỉ tiêu.");
        require(!db.existsActiveMembershipForPeriod(student, period), HttpStatus.CONFLICT, "Sinh viên đã thuộc một nhóm trong đợt.");
        db.saveMembership(id(), student, period, topicId);
        setStatus(registration, RegistrationStatusEnum.APPROVED.name(), null);
        db.cancelOtherPendingRegistrations(student, period, registration);
        db.updateTopicApprovedCountAndStatus(topicId, next, (next == max ? TopicStatusEnum.FULL_QUOTA : TopicStatusEnum.APPROVED).name());
        if (next == max) {
            List<String> remaining = db.findPendingStudentsForTopicForUpdate(topicId);
            db.rejectRemainingPendingForTopic(topicId, "Đề tài đã đủ chỉ tiêu");
            if (!remaining.isEmpty()) notify.send(lecturer, remaining, "Đề tài đã đủ chỉ tiêu", str(topic, "title"), "BOTH");
        }
        notify.send(lecturer, List.of(student), "Đăng ký đề tài được chấp thuận", str(topic, "title"), "BOTH");
    }

    private void setStatus(String id, String status, String reason) {
        db.updateRegistrationStatus(id, status, LocalDateTime.now(clock), reason);
    }

    private void ensureShift(String topic) {
        var now = LocalDateTime.now(clock);
        var shift = db.findOpenShiftForTopicForUpdate(topic, now);
        require(shift != null && !now.isBefore(time(shift, "registration_start_date")) && now.isBefore(time(shift, "registration_end_date")),
            HttpStatus.CONFLICT, "Ca đăng ký đang đóng hoặc chưa đến thời gian xử lý.");
    }
}
