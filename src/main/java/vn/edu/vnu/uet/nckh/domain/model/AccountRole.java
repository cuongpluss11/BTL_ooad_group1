package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;

public record AccountRole(
        String accountRoleId, String accountId, String roleId, LocalDateTime assignedAt, String assignedBy) {}
