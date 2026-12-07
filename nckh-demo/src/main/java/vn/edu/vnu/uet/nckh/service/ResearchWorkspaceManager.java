package vn.edu.vnu.uet.nckh.service;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.AttachmentDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class ResearchWorkspaceManager {
    private final ResearchTopicDB db;
    private final AttachmentDB attachments;
    private final ReportTrackingManager reports;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notifications;
    private final IAuditLogSystem audit;

    ResearchWorkspaceManager(ResearchTopicDB db, AttachmentDB attachments, ReportTrackingManager reports,
                             IFileSecurityAndStorageSystem files, INotificationSystem notifications, IAuditLogSystem audit) {
        this.db = db; this.attachments = attachments; this.reports = reports;
        this.files = files; this.notifications = notifications; this.audit = audit;
    }

    public record Workspace(Map<String,Object> topic, boolean supervisor, boolean submissionsOpen, List<String> members,
                            List<Map<String,Object>> materials, List<Map<String,Object>> announcements,
                            List<Map<String,Object>> reports) {}

    public Map<String,Object> currentTopic(String student) {
        return db.findCurrentWorkspaceTopic(student);
    }

    public Map<String,Object> shortcut(String student) {
        return db.findWorkspaceShortcut(student);
    }

    @Transactional(readOnly = true)
    public Workspace open(PrincipalAccount actor, String id) {
        var topic = db.findWorkspaceTopic(id);
        boolean supervisor = authorize(actor, topic);
        var members = db.findActiveMemberNames(id);
        boolean canSubmit = !supervisor && reports.submissionsOpen(topic, time(topic, "defense_date"));
        return new Workspace(topic, supervisor, canSubmit, members, attachments.findGuidanceFilesByTopic(id, true),
            notifications.researchGroupAnnouncements(id), reports.list(actor.id(), supervisor, id));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> messages(PrincipalAccount actor, String topic, long before) {
        authorize(actor, db.findTopicSupervisor(topic));
        return db.findMessages(topic, before).reversed();
    }

    @Transactional
    public void sendMessage(PrincipalAccount actor, String topic, String body, IFileSecurityAndStorageSystem.Upload upload) {
        var record = db.lockTopic(topic);
        authorize(actor, record);
        String message = upload != null && (body == null || body.isBlank()) ? "" : text(body, 2000, "Tin nhắn");
        String file = upload == null ? null : files.store(actor.id(), "RESEARCH_CHAT", topic,
            IFileSecurityAndStorageSystem.Purpose.CHAT_ATTACHMENT, upload);
        long messageId = db.insertMessage(topic, actor.id(), message, file);
        var recipients = db.findChatRecipients(topic, actor.id());
        if (!recipients.isEmpty()) {
            notifications.sendResearchChatNotification(topic, messageId, actor.id(), recipients,
                str(record, "topic_code") + " · " + str(record, "title"));
        }
    }

    public IFileSecurityAndStorageSystem.Download messageAttachment(PrincipalAccount actor, String topic, long messageId) {
        authorize(actor, db.findTopicSupervisor(topic));
        return files.load("RESEARCH_CHAT", topic, db.findMessageAttachmentId(topic, messageId));
    }

    public IFileSecurityAndStorageSystem.DocumentPreview previewChatDocument(IFileSecurityAndStorageSystem.Download file) {
        return files.previewChatDocument(file);
    }

    @Transactional
    public String announce(PrincipalAccount actor, String id, String title, String content) {
        var topic = db.lockTopic(id);
        requireSupervisor(actor, topic);
        var students = db.findActiveMemberIdsForActiveAccounts(id);
        require(!students.isEmpty(), HttpStatus.CONFLICT, "Đề tài chưa có thành viên đang tham gia.");
        String announcement = notifications.sendToResearchGroup(id, actor.id(), students,
            text(title, 200, "Tiêu đề"), text(content, 10000, "Nội dung"));
        audit.record(actor.id(), "RESEARCH_GROUP_ANNOUNCEMENT", "ResearchTopic", id, Map.of("notificationId", announcement));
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
        require(!TopicStatusEnum.REJECTED.name().equals(record.get("status")), HttpStatus.CONFLICT, "Đề tài đã bị từ chối.");
        require(upload != null, HttpStatus.BAD_REQUEST, "Hãy chọn tài liệu hướng dẫn.");
        String file = files.store(actor.id(), "RESEARCH_WORKSPACE", topic, IFileSecurityAndStorageSystem.Purpose.GUIDANCE_DOC, upload);
        audit.record(actor.id(), "RESEARCH_GROUP_MATERIAL_ADDED", "ResearchTopic", topic, Map.of("fileId", file));
        return file;
    }

    @Transactional
    public void removeMaterial(PrincipalAccount actor, String topic, String file) {
        requireSupervisor(actor, db.lockTopic(topic));
        files.remove("RESEARCH_WORKSPACE", topic, file);
        audit.record(actor.id(), "RESEARCH_GROUP_MATERIAL_REMOVED", "ResearchTopic", topic, Map.of("fileId", file));
    }

    private boolean authorize(PrincipalAccount actor, Map<String,Object> topic) {
        boolean supervisor = isSupervisor(actor, topic);
        require(supervisor || (actor.has("STUDENT") && db.member(actor.id(), str(topic, "topic_id"))),
            HttpStatus.FORBIDDEN, "Trang đề tài dành cho thành viên và giảng viên hướng dẫn.");
        return supervisor;
    }

    private static boolean isSupervisor(PrincipalAccount actor, Map<String,Object> topic) {
        return actor.has("LECTURER") && actor.id().equals(topic.get("supervisor_id"));
    }

    private static void requireSupervisor(PrincipalAccount actor, Map<String,Object> topic) {
        require(isSupervisor(actor, topic), HttpStatus.FORBIDDEN, "Chỉ giảng viên hướng dẫn được quản lý nội dung của nhóm.");
    }
}
