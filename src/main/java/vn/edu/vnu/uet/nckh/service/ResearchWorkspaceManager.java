package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.PeriodStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ReportStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.AttachmentDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Service
public class ResearchWorkspaceManager {
    private static final String REPORT_ASSIGNMENT_SUBMISSION = "REPORT_ASSIGNMENT_SUBMISSION";
    private final ResearchTopicDB db;
    private final AttachmentDB attachments;
    private final ReportTrackingManager reports;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notifications;
    private final IAuditLogSystem audit;
    private final Clock clock;

    ResearchWorkspaceManager(
            ResearchTopicDB db,
            AttachmentDB attachments,
            ReportTrackingManager reports,
            IFileSecurityAndStorageSystem files,
            INotificationSystem notifications,
            IAuditLogSystem audit,
            Clock clock) {
        this.db = db;
        this.attachments = attachments;
        this.reports = reports;
        this.files = files;
        this.notifications = notifications;
        this.audit = audit;
        this.clock = clock;
    }

    public record Workspace(
            Map<String, Object> topic,
            boolean supervisor,
            boolean submissionsOpen,
            List<String> members,
            List<Map<String, Object>> memberProfiles,
            boolean canUnassignMembers,
            List<Map<String, Object>> materials,
            List<Map<String, Object>> announcements,
            List<Map<String, Object>> reports,
            boolean reportAssignmentsOpen,
            List<Map<String, Object>> reportAssignments,
            List<Map<String, Object>> assignmentSubmissions) {}

    public record ReportAssignmentInput(String title, String requirements, LocalDateTime dueAt) {}

    public Map<String, Object> currentTopic(String student) {
        return db.findCurrentWorkspaceTopic(student);
    }

    public Map<String, Object> shortcut(String student) {
        return db.findWorkspaceShortcut(student);
    }

    @Transactional(readOnly = true)
    public Workspace open(PrincipalAccount actor, String id) {
        var topic = db.findWorkspaceTopic(id);
        boolean supervisor = authorize(actor, topic);
        var members = db.findActiveMemberNames(id);
        var memberProfiles = db.findActiveMemberProfilesForTopic(id);
        boolean canSubmit = !supervisor && reports.submissionsOpen(topic, time(topic, "defense_date"));
        var now = LocalDateTime.now(clock);
        var openShift = supervisor ? db.findOpenShiftForTopic(id, now) : null;
        boolean canUnassign = supervisor
                && openShift != null
                && !now.isBefore(time(openShift, "registration_start_date"))
                && now.isBefore(time(openShift, "registration_end_date"))
                && db.countReportsByTopic(id) == 0
                && db.countReportAssignmentSubmissionsByTopic(id) == 0;
        return new Workspace(
                topic,
                supervisor,
                canSubmit,
                members,
                memberProfiles,
                canUnassign,
                attachments.findGuidanceFilesByTopic(id, true),
                notifications.researchGroupAnnouncements(id),
                reports.list(actor.id(), supervisor, id),
                reportAssignmentsOpen(topic, str(topic, "period_status")),
                db.findReportAssignments(id),
                db.findReportAssignmentSubmissions(id));
    }

    @Transactional
    public String createReportAssignment(PrincipalAccount actor, String topicId, ReportAssignmentInput input) {
        var topic = db.lockTopic(topicId);
        requireSupervisor(actor, topic);
        ensureReportAssignmentsOpen(topic);
        String title = text(input.title(), 255, "Tên mục báo cáo");
        String requirements = text(input.requirements(), 8000, "Yêu cầu báo cáo");
        var dueAt = input.dueAt() == null ? null : input.dueAt().truncatedTo(ChronoUnit.MILLIS);
        require(
                dueAt != null && dueAt.isAfter(LocalDateTime.now(clock)),
                HttpStatus.BAD_REQUEST,
                "Hạn nộp báo cáo phải ở tương lai.");
        String assignmentId = id();
        db.insertReportAssignment(assignmentId, topicId, title, requirements, dueAt);
        var students = db.findActiveMemberIdsForActiveAccounts(topicId);
        if (!students.isEmpty()) {
            notifications.sendLinked(
                    actor.id(), students, "Có mục báo cáo cần nộp", title, "WEB", reportsPath(topicId));
        }
        audit.record(
                actor.id(),
                "REPORT_ASSIGNMENT_CREATED",
                "ReportAssignment",
                assignmentId,
                Map.of("topicId", topicId, "title", title, "dueAt", dueAt));
        return assignmentId;
    }

    @Transactional
    public String submitReportAssignment(
            PrincipalAccount actor,
            String topicId,
            String assignmentId,
            IFileSecurityAndStorageSystem.Upload upload,
            String rawKey) {
        var submittedAt = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MILLIS);
        var topic = db.lockTopic(topicId);
        require(
                actor.has("STUDENT") && db.member(actor.id(), topicId),
                HttpStatus.FORBIDDEN,
                "Bạn không thuộc nhóm nghiên cứu này.");
        var assignment = db.findReportAssignment(topicId, assignmentId);
        String key = rawKey == null ? null : text(rawKey, 128, "Idempotency-Key");
        if (key != null) {
            var existing = db.findReportAssignmentSubmissionByKey(assignmentId, actor.id(), key);
            if (existing != null) return str(existing, "submission_id");
        }
        ensureReportAssignmentsOpen(topic);
        require(upload != null, HttpStatus.BAD_REQUEST, "Chọn tệp báo cáo.");
        String submissionId = id();
        String fileId = files.store(
                actor.id(),
                REPORT_ASSIGNMENT_SUBMISSION,
                submissionId,
                IFileSecurityAndStorageSystem.Purpose.PROGRESS_REPORT,
                upload);
        String status = (submittedAt.isAfter(time(assignment, "due_at"))
                        ? ReportStatusEnum.LATE
                        : ReportStatusEnum.ON_TIME)
                .name();
        db.insertReportAssignmentSubmission(submissionId, assignmentId, actor.id(), fileId, submittedAt, status, key);
        notifications.sendLinked(
                actor.id(),
                List.of(str(topic, "supervisor_id")),
                "Có bài nộp cho mục báo cáo",
                str(assignment, "title"),
                "WEB",
                reportsPath(topicId));
        audit.record(
                actor.id(),
                "REPORT_ASSIGNMENT_SUBMITTED",
                "ReportAssignmentSubmission",
                submissionId,
                Map.of(
                        "topicId",
                        topicId,
                        "assignmentId",
                        assignmentId,
                        "fileId",
                        fileId,
                        "timing",
                        status,
                        "submittedAt",
                        submittedAt));
        return submissionId;
    }

    public IFileSecurityAndStorageSystem.Download reportAssignmentFile(
            PrincipalAccount actor, String topicId, String assignmentId, String submissionId) {
        authorize(actor, db.findTopicSupervisor(topicId));
        String fileId = db.findReportAssignmentSubmissionFile(topicId, assignmentId, submissionId);
        return files.load(REPORT_ASSIGNMENT_SUBMISSION, submissionId, fileId);
    }

    private void ensureReportAssignmentsOpen(Map<String, Object> topic) {
        var period = db.findPeriodById(str(topic, "period_id"));
        require(
                reportAssignmentsOpen(topic, str(period, "status")),
                HttpStatus.CONFLICT,
                "Mục báo cáo chỉ mở cho đề tài đã duyệt thuộc đợt chưa tổng kết.");
    }

    private static boolean reportAssignmentsOpen(Map<String, Object> topic, String periodStatus) {
        return flag(topic, "is_core_locked")
                && !PeriodStatusEnum.SUMMARIZED.name().equals(periodStatus);
    }

    private static String reportsPath(String topicId) {
        return "#workspace/" + topicId + "/reports";
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> messages(PrincipalAccount actor, String topic, long before) {
        authorize(actor, db.findTopicSupervisor(topic));
        return db.findMessages(topic, before).reversed();
    }

    @Transactional
    public void sendMessage(
            PrincipalAccount actor, String topic, String body, IFileSecurityAndStorageSystem.Upload upload) {
        var record = db.lockTopic(topic);
        authorize(actor, record);
        String message = upload != null && (body == null || body.isBlank()) ? "" : text(body, 2000, "Tin nhắn");
        String file = upload == null
                ? null
                : files.store(
                        actor.id(),
                        "RESEARCH_CHAT",
                        topic,
                        IFileSecurityAndStorageSystem.Purpose.CHAT_ATTACHMENT,
                        upload);
        long messageId = db.insertMessage(topic, actor.id(), message, file);
        var recipients = db.findChatRecipients(topic, actor.id());
        if (!recipients.isEmpty()) {
            notifications.sendResearchChatNotification(
                    topic, messageId, actor.id(), recipients, str(record, "topic_code") + " · " + str(record, "title"));
        }
    }

    public IFileSecurityAndStorageSystem.Download messageAttachment(
            PrincipalAccount actor, String topic, long messageId) {
        authorize(actor, db.findTopicSupervisor(topic));
        return files.load("RESEARCH_CHAT", topic, db.findMessageAttachmentId(topic, messageId));
    }

    public IFileSecurityAndStorageSystem.DocumentPreview previewChatDocument(
            IFileSecurityAndStorageSystem.Download file) {
        return files.previewChatDocument(file);
    }

    @Transactional
    public String announce(PrincipalAccount actor, String id, String title, String content) {
        var topic = db.lockTopic(id);
        requireSupervisor(actor, topic);
        var students = db.findActiveMemberIdsForActiveAccounts(id);
        require(!students.isEmpty(), HttpStatus.CONFLICT, "Đề tài chưa có thành viên đang tham gia.");
        String announcement = notifications.sendToResearchGroup(
                id, actor.id(), students, text(title, 200, "Tiêu đề"), text(content, 10000, "Nội dung"));
        audit.record(
                actor.id(), "RESEARCH_GROUP_ANNOUNCEMENT", "ResearchTopic", id, Map.of("notificationId", announcement));
        return announcement;
    }

    public IFileSecurityAndStorageSystem.Download material(PrincipalAccount actor, String topic, String file) {
        authorize(actor, db.findTopicSupervisor(topic));
        String linkType = attachments.findGuidanceLinkType(file, topic);
        return files.load(linkType, topic, file);
    }

    @Transactional
    public String addMaterial(PrincipalAccount actor, String topic, IFileSecurityAndStorageSystem.Upload upload) {
        var record = db.lockTopic(topic);
        requireSupervisor(actor, record);
        require(
                !TopicStatusEnum.REJECTED.name().equals(record.get("status")),
                HttpStatus.CONFLICT,
                "Đề tài đã bị từ chối.");
        require(upload != null, HttpStatus.BAD_REQUEST, "Hãy chọn tài liệu hướng dẫn.");
        String file = files.store(
                actor.id(), "RESEARCH_WORKSPACE", topic, IFileSecurityAndStorageSystem.Purpose.GUIDANCE_DOC, upload);
        audit.record(actor.id(), "RESEARCH_GROUP_MATERIAL_ADDED", "ResearchTopic", topic, Map.of("fileId", file));
        return file;
    }

    @Transactional
    public void removeMaterial(PrincipalAccount actor, String topic, String file) {
        requireSupervisor(actor, db.lockTopic(topic));
        files.remove("RESEARCH_WORKSPACE", topic, file);
        audit.record(actor.id(), "RESEARCH_GROUP_MATERIAL_REMOVED", "ResearchTopic", topic, Map.of("fileId", file));
    }

    private boolean authorize(PrincipalAccount actor, Map<String, Object> topic) {
        boolean supervisor = isSupervisor(actor, topic);
        require(
                supervisor || (actor.has("STUDENT") && db.member(actor.id(), str(topic, "topic_id"))),
                HttpStatus.FORBIDDEN,
                "Trang đề tài dành cho thành viên và giảng viên hướng dẫn.");
        return supervisor;
    }

    private static boolean isSupervisor(PrincipalAccount actor, Map<String, Object> topic) {
        return actor.has("LECTURER") && actor.id().equals(topic.get("supervisor_id"));
    }

    private static void requireSupervisor(PrincipalAccount actor, Map<String, Object> topic) {
        require(
                isSupervisor(actor, topic),
                HttpStatus.FORBIDDEN,
                "Chỉ giảng viên hướng dẫn được quản lý nội dung của nhóm.");
    }
}
