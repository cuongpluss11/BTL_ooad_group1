package vn.edu.vnu.uet.nckh.api.controller;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Reason;
import vn.edu.vnu.uet.nckh.api.dto.EvaluationRecordDTO;
import vn.edu.vnu.uet.nckh.api.dto.EvaluationRecordDTO.ReceiptDTO;
import vn.edu.vnu.uet.nckh.api.dto.ProgressReportDTO.DefenseReportDTO;
import vn.edu.vnu.uet.nckh.api.dto.TopicDetailDTO;
import vn.edu.vnu.uet.nckh.api.dto.TopicSummaryDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.CouncilEvaluationManager;
import vn.edu.vnu.uet.nckh.service.CouncilEvaluationManager.EvaluationInput;

@RestController
@RequestMapping("/api/v1/evaluations")
class EvaluationApiController {
    private final CouncilEvaluationManager evaluations;

    EvaluationApiController(CouncilEvaluationManager evaluations) {
        this.evaluations = evaluations;
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('COUNCIL_MEMBER','DEAN')")
    List<TopicSummaryDTO> pending(@AuthenticationPrincipal PrincipalAccount actor) {
        return evaluations.pending(actor.id()).stream()
                .map(TopicSummaryDTO::from)
                .toList();
    }

    @PostMapping("/topics/{topic}/{action}")
    @PreAuthorize("hasAnyRole('COUNCIL_MEMBER','DEAN')")
    TopicDetailDTO decide(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String topic,
            @PathVariable String action,
            @RequestBody(required = false) Reason reason) {
        require(Set.of("approve", "reject").contains(action), HttpStatus.NOT_FOUND, "Thao tác không tồn tại.");
        return TopicDetailDTO.from(
                evaluations.decide(actor.id(), topic, action.equals("approve"), reason == null ? null : reason.reason()));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    List<EvaluationRecordDTO> assigned(@AuthenticationPrincipal PrincipalAccount actor) {
        return evaluations.assigned(actor.id()).stream()
                .map(EvaluationRecordDTO::from)
                .toList();
    }

    @GetMapping("/topics/{topic}/reports")
    @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    List<DefenseReportDTO> reports(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String topic) {
        return evaluations.defenseReports(actor.id(), topic).stream()
                .map(DefenseReportDTO::from)
                .toList();
    }

    @GetMapping("/topics/{topic}/files/{file}")
    @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    ResponseEntity<?> reportFile(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String topic,
            @PathVariable String file,
            @RequestParam(defaultValue = "false") boolean preview) {
        return HttpFiles.attachment(evaluations.download(actor.id(), topic, file), preview);
    }

    @PutMapping("/topics/{topic}")
    @PreAuthorize("hasRole('COUNCIL_MEMBER')")
    ReceiptDTO evaluate(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String topic,
            @RequestBody EvaluationInput input) {
        var result = evaluations.evaluate(actor.id(), topic, input);
        return new ReceiptDTO(result.evaluationId(), result.completed(), EvaluationRecordDTO.from(result.detail()));
    }

    @GetMapping("/results")
    @PreAuthorize("hasRole('STUDENT')")
    List<vn.edu.vnu.uet.nckh.api.dto.TopicResultDTO> studentResults(@AuthenticationPrincipal PrincipalAccount actor) {
        return evaluations.studentResults(actor).stream()
                .map(result -> vn.edu.vnu.uet.nckh.api.dto.TopicResultDTO.from(
                        result.topic(),
                        result.published(),
                        result.message(),
                        result.finalDefenseScore(),
                        result.processReports(),
                        result.defenseEvaluations(),
                        result.appeals()))
                .toList();
    }

    @GetMapping("/topics/{topic}/result")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','COUNCIL_MEMBER','DEAN')")
    vn.edu.vnu.uet.nckh.api.dto.TopicResultDTO topicResult(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String topic) {
        var result = evaluations.topicResult(actor, topic);
        return vn.edu.vnu.uet.nckh.api.dto.TopicResultDTO.from(
                result.topic(),
                result.published(),
                result.message(),
                result.finalDefenseScore(),
                result.processReports(),
                result.defenseEvaluations(),
                result.appeals());
    }
}
