package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.CouncilTypeEnum;

public record CouncilAssignment(
        String assignmentId,
        String topicId,
        String councilMemberId,
        String assignedByDeanId,
        CouncilTypeEnum councilType,
        Integer sessionOrder,
        String defenseRoomOrLink,
        LocalDateTime defenseTime,
        LocalDateTime assignedAt,
        String appealId) {}
