package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;

public record ScheduledJob(
        String jobId,
        String jobType,
        String targetId,
        LocalDateTime scheduledAt,
        String status,
        int retryCount,
        LocalDateTime nextRetryAt,
        long scheduleVersion) {}
