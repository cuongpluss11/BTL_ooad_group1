package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public record UserSession(
        String sessionTokenHash,
        String accountId,
        List<String> activeRoles,
        LocalDateTime createdAt,
        LocalDateTime lastAccessedAt,
        LocalDateTime revokedAt,
        String status) {
    public boolean isExpired(LocalDateTime now, int idleMin) {
        return !"ACTIVE".equals(status)
                || revokedAt != null
                || lastAccessedAt == null
                || lastAccessedAt.plusMinutes(idleMin).isBefore(now);
    }
}
