package vn.edu.vnu.uet.nckh.subsystem.notification;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vn.edu.vnu.uet.nckh.domain.enums.DeliveryStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Component
class NotificationSystem implements INotificationSystem {
    private final InteractionDB db;
    private final SsePublisherRegistry registry;
    private final EmailNotificationChannel email;

    NotificationSystem(InteractionDB db, SsePublisherRegistry registry, EmailNotificationChannel email) {
        this.db = db;
        this.registry = registry;
        this.email = email;
    }

    @Override
    @Transactional
    public String sendUserNotification(
            String sender, Collection<String> recipients, String title, String content, String channel) {
        return stageNotification(null, null, sender, recipients, title, content, channel, "#notifications");
    }

    @Override
    @Transactional
    public String sendLinked(
            String sender, Collection<String> recipients, String title, String content, String channel, String target) {
        return stageNotification(null, null, sender, recipients, title, content, channel, target);
    }

    @Override
    @Transactional
    public String broadcastNotification(
            String sender, Collection<String> recipients, String title, String content, String channel) {
        return stageNotification(null, null, sender, recipients, title, content, channel, "#notifications");
    }

    @Override
    @Transactional
    public String sendToResearchGroup(
            String topic, String sender, Collection<String> recipients, String title, String content) {
        return stageNotification(
                topic, null, sender, recipients, title, content, "WEB", "#workspace/" + topic + "/announcements");
    }

    @Override
    @Transactional
    public void sendResearchChatNotification(
            String topic, long message, String sender, Collection<String> recipients, String topicLabel) {
        stageNotification(
                topic,
                message,
                sender,
                recipients,
                "Tin nhắn mới trong đề tài",
                topicLabel,
                "WEB",
                "#workspace/" + topic + "/chat");
    }

    private String stageNotification(
            String topic,
            Long message,
            String sender,
            Collection<String> recipients,
            String title,
            String content,
            String channel,
            String target) {
        String notification = id();
        db.saveNotification(notification, sender, title, content, channel, topic, message, target);
        for (String account : recipients.stream().distinct().toList()) {
            String webStatus =
                    "EMAIL".equals(channel) ? DeliveryStatusEnum.SKIPPED.name() : DeliveryStatusEnum.PENDING.name();
            String emailStatus =
                    "WEB".equals(channel) ? DeliveryStatusEnum.SKIPPED.name() : DeliveryStatusEnum.PENDING.name();
            db.saveNotificationRecipient(id(), notification, account, webStatus, emailStatus);
            if (!"EMAIL".equals(channel)) db.stageOutboxEvent(id(), notification, account, "WEB");
            if (!"WEB".equals(channel)) db.stageOutboxEvent(id(), notification, account, "EMAIL");
        }
        return notification;
    }

    @Override
    public List<Map<String, Object>> researchGroupAnnouncements(String topic) {
        return db.findGroupAnnouncements(topic);
    }

    @Override
    public List<Map<String, Object>> inbox(String account) {
        return db.findInboxByAccount(account);
    }

    @Override
    public List<Map<String, Object>> sent(String sender) {
        return db.findSentBySender(sender);
    }

    @Override
    public void markAsRead(String account, String id) {
        require(db.markRecipientRead(account, id), HttpStatus.NOT_FOUND, "Không tìm thấy thông báo.");
    }

    @Override
    @Transactional
    public void revokeNotification(String actor, String id) {
        var recipients = db.markNotificationRevoked(id);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                recipients.forEach(account -> registry.publish(account, "revoked", id));
            }
        });
    }

    @Override
    public SseEmitter connect(String account, String sessionHash) {
        return registry.connect(account, sessionHash);
    }

    @Override
    public void closeAccount(String account) {
        registry.close(account, null);
    }

    @Override
    public void closeSession(String sessionHash) {
        registry.close(null, sessionHash);
    }

    @Override
    public void sendDirectEmail(String toEmail, String subject, String content) {
        if (toEmail == null || toEmail.isBlank()) return;
        Runnable sendTask = () -> {
            try {
                email.sendEmail(toEmail.strip(), subject, content);
            } catch (RuntimeException ex) {
                LoggerFactory.getLogger(NotificationSystem.class)
                        .warn("Không thể gửi email phản hồi tới {}", toEmail, ex);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendTask.run();
                }
            });
        } else {
            sendTask.run();
        }
    }
}
