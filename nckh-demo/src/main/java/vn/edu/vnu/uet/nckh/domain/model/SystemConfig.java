package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;

public record SystemConfig(
        String configKey,
        String configValue,
        String dataType,
        String description,
        String updatedByAdminId,
        LocalDateTime updatedAt) {}
