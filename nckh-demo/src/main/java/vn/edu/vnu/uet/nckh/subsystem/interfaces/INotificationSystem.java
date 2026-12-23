package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface INotificationSystem {
    String sendUserNotification(
            String sender, Collection<String> recipients, String title, String content, String channel);

    String sendLinked(
            String sender, Collection<String> recipients, String title, String content, String channel, String target);

    String broadcastNotification(
            String sender, Collection<String> recipients, String title, String content, String channel);

    void revokeNotification(String actor, String notificationId);

    void markAsRead(String account, String notificationId);

    default String send(String sender, Collection<String> recipients, String title, String content, String channel) {
        return sendUserNotification(sender, recipients, title, content, channel);
    }

    String sendToResearchGroup(
            String topic, String sender, Collection<String> recipients, String title, String content);

    void sendResearchChatNotification(
            String topic, long message, String sender, Collection<String> recipients, String topicLabel);

    List<Map<String, Object>> researchGroupAnnouncements(String topic);

    List<Map<String, Object>> inbox(String account);

    List<Map<String, Object>> sent(String sender);

    default void read(String account, String id) {
        markAsRead(account, id);
    }

    default void revoke(String actor, String id) {
        revokeNotification(actor, id);
    }

    SseEmitter connect(String account, String sessionHash);

    void closeAccount(String account);

    void closeSession(String sessionHash);

    default void sendDirectEmail(String toEmail, String subject, String content) {}
}
