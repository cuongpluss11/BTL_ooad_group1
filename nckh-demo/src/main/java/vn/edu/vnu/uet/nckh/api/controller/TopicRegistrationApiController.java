package vn.edu.vnu.uet.nckh.api.controller;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Reason;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.TopicRegistrationManager;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

@RestController
@RequestMapping("/api/v1/registrations")
class TopicRegistrationApiController {
    private final TopicRegistrationManager registrations;
    TopicRegistrationApiController(TopicRegistrationManager registrations) { this.registrations=registrations; }

    @GetMapping @PreAuthorize("hasRole('STUDENT')")
    Object mine(@AuthenticationPrincipal PrincipalAccount actor) { return registrations.mine(actor.id()); }

    @PostMapping("/topics/{topic}") @PreAuthorize("hasRole('STUDENT')")
    Object register(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic,@RequestHeader("Idempotency-Key") String key) {
        return registrations.register(actor.id(),topic,key);
    }

    @GetMapping("/applicants") @PreAuthorize("hasRole('LECTURER')")
    Object applicants(@AuthenticationPrincipal PrincipalAccount actor) { return registrations.applicants(actor.id()); }

    @GetMapping("/{id}/files/{file}") @PreAuthorize("hasRole('LECTURER')")
    Object cv(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@PathVariable String file) {
        return HttpFiles.download(registrations.applicantCv(actor.id(),id,file));
    }

    @PostMapping("/{id}/{action}") @PreAuthorize("hasRole('LECTURER')")
    void decide(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@PathVariable String action,
                @RequestBody(required=false) Reason reason) {
        require(Set.of("approve","reject","unassign").contains(action),HttpStatus.NOT_FOUND,"Thao tác không tồn tại.");
        registrations.decide(actor.id(),id,action,reason==null?null:reason.reason());
    }
}
