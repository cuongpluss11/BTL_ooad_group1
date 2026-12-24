package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.AppealWindowDTO;
import vn.edu.vnu.uet.nckh.api.dto.CreatedResource;
import vn.edu.vnu.uet.nckh.api.dto.GradeAppealDTO;
import vn.edu.vnu.uet.nckh.api.dto.GradeAppealDTO.ResolutionDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.CouncilEvaluationManager.EvaluationInput;
import vn.edu.vnu.uet.nckh.service.GradeAppealManager;
import vn.edu.vnu.uet.nckh.service.GradeAppealManager.AppealInput;

@RestController
@RequestMapping("/api/v1/appeals")
class GradeAppealApiController {
    private final GradeAppealManager appeals;

    GradeAppealApiController(GradeAppealManager appeals) {
        this.appeals = appeals;
    }

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    List<GradeAppealDTO> mine(@AuthenticationPrincipal PrincipalAccount actor) {
        return appeals.mine(actor.id()).stream().map(GradeAppealDTO::from).toList();
    }

    @GetMapping("/topics/{topic}/window")
    @PreAuthorize("hasRole('STUDENT')")
    AppealWindowDTO window(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String topic) {
        return AppealWindowDTO.from(appeals.window(actor.id(), topic));
    }

    @PostMapping(path = "/topics/{topic}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    ResponseEntity<CreatedResource<GradeAppealDTO>> submit(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String topic,
            @RequestPart("data") AppealInput data,
            @RequestPart("file") MultipartFile file)
            throws IOException {
        var appeal = GradeAppealDTO.from(appeals.submit(actor.id(), topic, data, HttpFiles.upload(file)));
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreatedResource<>(appeal.appealId(), appeal));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    List<GradeAppealDTO> assigned(@AuthenticationPrincipal PrincipalAccount actor) {
        return appeals.assigned(actor.id()).stream().map(GradeAppealDTO::from).toList();
    }

    @GetMapping("/{id}/files/{file}")
    @PreAuthorize("hasAnyRole('STUDENT','COUNCIL_MEMBER')")
    ResponseEntity<?> evidence(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String file,
            @RequestParam(defaultValue = "false") boolean preview) {
        return HttpFiles.attachment(appeals.evidence(actor.id(), id, file), preview);
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    ResolutionDTO resolve(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestBody EvaluationInput input) {
        var result = appeals.resolve(actor.id(), id, input);
        return new ResolutionDTO(
                result.evaluationId(), result.version(), result.completed(), GradeAppealDTO.from(result.appeal()));
    }
}
