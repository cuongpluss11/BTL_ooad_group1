package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum;

public record TopicRegistration(
        String registrationId,
        String topicId,
        String studentId,
        String periodId,
        String profileSnapshotJson,
        LocalDateTime registeredAt,
        LocalDateTime approvedOrRejectedAt,
        String rejectionOrCancelReason,
        RegistrationStatusEnum status) {}
