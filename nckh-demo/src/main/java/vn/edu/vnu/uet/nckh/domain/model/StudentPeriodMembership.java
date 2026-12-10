package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;

public record StudentPeriodMembership(
        String membershipId,
        String studentId,
        String periodId,
        String topicId,
        LocalDateTime joinedAt,
        boolean active) {}
