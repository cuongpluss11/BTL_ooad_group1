package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.util.Map;

public record AuditEvent(
        String actorId,
        String clientIp,
        String action,
        String target,
        String targetId,
        Map<String, ?> previousData,
        Map<String, ?> newData) {}
