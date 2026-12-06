package vn.edu.vnu.uet.nckh.api.controller;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.*;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.UserAccountManager;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
class UserAccountApiController {
    private final UserAccountManager users;
    private final IAuditLogSystem audit;
    UserAccountApiController(UserAccountManager users,IAuditLogSystem audit) { this.users=users; this.audit=audit; }

    @GetMapping("/accounts") Object list(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String role,
        @RequestParam(defaultValue="") String status,@RequestParam(defaultValue="0") int page) { return users.list(q,role,status,page); }

    @PutMapping("/accounts/{id}/roles")
    void roles(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@RequestBody Roles input) {
        users.roles(actor.id(),id,input.roles());
    }

    @PostMapping("/accounts/{id}/{action}")
    void lock(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@PathVariable String action,@RequestBody Reason input) {
        require(Set.of("lock","unlock").contains(action),HttpStatus.NOT_FOUND,"Thao tác không tồn tại.");
        users.lock(actor.id(),id,action.equals("lock"),input.reason());
    }

    @GetMapping("/audit") Object audit() { return audit.listMasked(); }
}
