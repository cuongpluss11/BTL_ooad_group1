package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;

public record FacultySyncTask(
        String taskId,
        String shiftId,
        String approvedPayload,
        String status,
        int retryCount,
        LocalDateTime nextRetryAt,
        String idempotencyKey) {}
