package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;

public record OutboxEvent(
        String eventId,
        String notificationId,
        String accountId,
        String channel,
        String payloadJson,
        String status,
        int retryCount,
        LocalDateTime nextRetryAt,
        LocalDateTime createdAt) {}
