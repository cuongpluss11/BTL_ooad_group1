package vn.edu.vnu.uet.nckh.api.controller;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Reason;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.CouncilEvaluationManager;
import vn.edu.vnu.uet.nckh.service.CouncilEvaluationManager.EvaluationInput;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

@RestController
@RequestMapping("/api/v1/evaluations")
class EvaluationApiController {
    private final CouncilEvaluationManager evaluations;
    EvaluationApiController(CouncilEvaluationManager evaluations) { this.evaluations=evaluations; }

    @GetMapping("/pending") @PreAuthorize("hasAnyRole('COUNCIL_MEMBER','DEAN')")
    Object pending(@AuthenticationPrincipal PrincipalAccount actor) { return evaluations.pending(actor.id()); }

    @PostMapping("/topics/{topic}/{action}") @PreAuthorize("hasAnyRole('COUNCIL_MEMBER','DEAN')")
    void decide(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic,@PathVariable String action,
                @RequestBody(required=false) Reason reason) {
        require(Set.of("approve","reject").contains(action),HttpStatus.NOT_FOUND,"Thao tác không tồn tại.");
        evaluations.decide(actor.id(),topic,action.equals("approve"),reason==null?null:reason.reason());
    }

    @GetMapping("/assigned") @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    Object assigned(@AuthenticationPrincipal PrincipalAccount actor) { return evaluations.assigned(actor.id()); }

    @GetMapping("/topics/{topic}/reports") @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    Object reports(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic) { return evaluations.defenseReports(actor.id(),topic); }

    @GetMapping("/topics/{topic}/files/{file}") @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    Object reportFile(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic,@PathVariable String file) {
        return HttpFiles.download(evaluations.download(actor.id(),topic,file));
    }

    @PutMapping("/topics/{topic}") @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    Object evaluate(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic,@RequestBody EvaluationInput input) {
        return evaluations.evaluate(actor.id(),topic,input);
    }
}
