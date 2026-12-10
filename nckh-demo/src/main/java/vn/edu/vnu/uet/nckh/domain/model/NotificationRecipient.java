package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.DeliveryStatusEnum;

public record NotificationRecipient(
        String recipientId,
        String notificationId,
        String accountId,
        LocalDateTime readAt,
        DeliveryStatusEnum webDeliveryStatus,
        DeliveryStatusEnum emailDeliveryStatus) {}
