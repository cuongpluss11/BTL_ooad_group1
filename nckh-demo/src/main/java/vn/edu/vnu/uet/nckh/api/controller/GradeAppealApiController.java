package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.GradeAppealManager;
import vn.edu.vnu.uet.nckh.service.GradeAppealManager.AppealInput;
import vn.edu.vnu.uet.nckh.service.CouncilEvaluationManager.EvaluationInput;

@RestController
@RequestMapping("/api/v1/appeals")
class GradeAppealApiController {
    private final GradeAppealManager appeals;
    GradeAppealApiController(GradeAppealManager appeals) { this.appeals=appeals; }

    @GetMapping @PreAuthorize("hasRole('STUDENT')")
    Object mine(@AuthenticationPrincipal PrincipalAccount actor) { return appeals.mine(actor.id()); }

    @GetMapping("/topics/{topic}/window") @PreAuthorize("hasRole('STUDENT')")
    Object window(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic) { return appeals.window(actor.id(),topic); }

    @PostMapping(path="/topics/{topic}",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('STUDENT')")
    Identifier submit(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic,@RequestPart("data") AppealInput data,
                      @RequestPart("file") MultipartFile file) throws IOException {
        return new Identifier(appeals.submit(actor.id(),topic,data,HttpFiles.upload(file)));
    }

    @GetMapping("/assigned") @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    Object assigned(@AuthenticationPrincipal PrincipalAccount actor) { return appeals.assigned(actor.id()); }

    @GetMapping("/{id}/files/{file}") @PreAuthorize("hasAnyRole('STUDENT','COUNCIL_MEMBER')")
    Object evidence(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@PathVariable String file) {
        return HttpFiles.download(appeals.evidence(actor.id(),id,file));
    }

    @PostMapping("/{id}/resolve") @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    Object resolve(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@RequestBody EvaluationInput input) {
        return appeals.resolve(actor.id(),id,input);
    }
}
