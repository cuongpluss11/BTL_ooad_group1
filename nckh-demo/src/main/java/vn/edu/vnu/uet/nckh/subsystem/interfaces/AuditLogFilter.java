package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.time.LocalDateTime;

public record AuditLogFilter(String action, String actorId, LocalDateTime from, LocalDateTime to, int page, int size) {
    public AuditLogFilter {
        page = Math.clamp(page, 0, 100_000);
        size = Math.clamp(size, 1, 150);
    }
}
