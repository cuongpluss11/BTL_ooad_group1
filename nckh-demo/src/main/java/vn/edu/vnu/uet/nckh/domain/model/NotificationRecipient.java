package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.DeliveryStatusEnum;

public record NotificationRecipient(
        String recipientId,
        String notificationId,
        String accountId,
        LocalDateTime readAt,
        DeliveryStatusEnum webDeliveryStatus,
        DeliveryStatusEnum emailDeliveryStatus) {
    public NotificationRecipient markRead(LocalDateTime now) {
        return new NotificationRecipient(
                recipientId,
                notificationId,
                accountId,
                readAt != null ? readAt : now,
                webDeliveryStatus,
                emailDeliveryStatus);
    }

    public NotificationRecipient updateDeliveryStatus(String channel, DeliveryStatusEnum status) {
        boolean isEmail = "EMAIL".equalsIgnoreCase(channel);
        return new NotificationRecipient(
                recipientId,
                notificationId,
                accountId,
                readAt,
                isEmail ? webDeliveryStatus : status,
                isEmail ? status : emailDeliveryStatus);
    }
}
