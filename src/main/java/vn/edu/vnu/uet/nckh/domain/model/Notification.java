package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.NotificationTypeEnum;

public record Notification(
        String notificationId,
        String senderId,
        String topicId,
        String title,
        String content,
        NotificationTypeEnum notificationType,
        LocalDateTime sentAt,
        boolean revoked,
        LocalDateTime revokedAt) {
    public Notification revoke(LocalDateTime now) {
        if (revoked) return this;
        return new Notification(notificationId, senderId, topicId, title, content, notificationType, sentAt, true, now);
    }
}
