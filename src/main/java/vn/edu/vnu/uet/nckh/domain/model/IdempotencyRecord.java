package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;

public record IdempotencyRecord(
        String recordId,
        String studentId,
        String operation,
        String idempotencyKey,
        String targetResourceId,
        String responseSnapshotJson,
        LocalDateTime createdAt) {}
