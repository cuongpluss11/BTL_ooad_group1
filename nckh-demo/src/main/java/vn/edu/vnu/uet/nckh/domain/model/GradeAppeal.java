package vn.edu.vnu.uet.nckh.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.AppealStatusEnum;

public record GradeAppeal(
        String appealId,
        String topicId,
        String studentId,
        String appealAssignmentId,
        String targetScoreCategory,
        String appealReason,
        String evidenceFileId,
        BigDecimal oldScore,
        BigDecimal newAppealScore,
        String councilResolutionComment,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt,
        AppealStatusEnum status) {}
