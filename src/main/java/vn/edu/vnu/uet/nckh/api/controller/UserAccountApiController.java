package vn.edu.vnu.uet.nckh.api.controller;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.AccountSummaryDTO;
import vn.edu.vnu.uet.nckh.api.dto.Actions.*;
import vn.edu.vnu.uet.nckh.api.dto.AuditLogDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.UserAccountManager;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditLogFilter;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
class UserAccountApiController {
    private final UserAccountManager users;

    UserAccountApiController(UserAccountManager users) {
        this.users = users;
    }

    @GetMapping("/accounts")
    List<AccountSummaryDTO> list(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String role,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "0") int page) {
        return users.list(q, role, status, page).stream()
                .map(AccountSummaryDTO::from)
                .toList();
    }

    @PutMapping("/accounts/{id}/roles")
    AccountSummaryDTO roles(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestBody Roles input) {
        return AccountSummaryDTO.from(users.roles(actor.id(), id, input.roles()));
    }

    @PostMapping("/accounts/{id}/{action}")
    AccountSummaryDTO lock(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String action,
            @RequestBody Reason input) {
        require(Set.of("lock", "unlock").contains(action), HttpStatus.NOT_FOUND, "Thao tác không tồn tại.");
        return AccountSummaryDTO.from(users.lock(actor.id(), id, action.equals("lock"), input.reason()));
    }

    @GetMapping("/audit")
    List<AuditLogDTO> audit(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String actorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "150") int size) {
        require(
                from == null || to == null || !from.isAfter(to),
                HttpStatus.BAD_REQUEST,
                "Khoảng thời gian tra cứu không hợp lệ.");
        return users.audit(new AuditLogFilter(action, actorId, from, to, page, size)).stream()
                .map(AuditLogDTO::from)
                .toList();
    }
}
