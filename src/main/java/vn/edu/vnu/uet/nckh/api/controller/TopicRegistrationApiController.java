package vn.edu.vnu.uet.nckh.api.controller;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.util.List;
import java.util.Set;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Reason;
import vn.edu.vnu.uet.nckh.api.dto.RegistrationDTO;
import vn.edu.vnu.uet.nckh.api.dto.RegistrationDTO.ReceiptDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.TopicRegistrationManager;
import vn.edu.vnu.uet.nckh.service.TopicRegistrationManager.RegistrationEligibility;

@RestController
@RequestMapping("/api/v1/registrations")
class TopicRegistrationApiController {
    private final TopicRegistrationManager registrations;

    TopicRegistrationApiController(TopicRegistrationManager registrations) {
        this.registrations = registrations;
    }

    record RegistrationRequestDTO(String exceptionReason) {}

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    List<RegistrationDTO> mine(@AuthenticationPrincipal PrincipalAccount actor) {
        return registrations.mine(actor.id()).stream()
                .map(RegistrationDTO::from)
                .toList();
    }

    @PostMapping("/topics/{topic}")
    @PreAuthorize("hasRole('STUDENT')")
    ResponseEntity<ReceiptDTO> register(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String topic,
            @RequestHeader("Idempotency-Key") String key,
            @RequestBody(required = false) RegistrationRequestDTO input) {
        var receipt = registrations.register(actor.id(), topic, key, input == null ? null : input.exceptionReason());
        var status = receipt.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status)
                .body(new ReceiptDTO(receipt.registrationId(), receipt.status().name()));
    }

    @GetMapping("/topics/{topic}/eligibility")
    @PreAuthorize("hasRole('STUDENT')")
    RegistrationEligibility eligibility(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String topic) {
        return registrations.eligibility(actor.id(), topic);
    }

    @GetMapping("/applicants")
    @PreAuthorize("hasRole('LECTURER')")
    List<RegistrationDTO> applicants(@AuthenticationPrincipal PrincipalAccount actor) {
        return registrations.applicants(actor.id()).stream()
                .map(RegistrationDTO::from)
                .toList();
    }

    @GetMapping("/{id}/files/{file}")
    @PreAuthorize("hasRole('LECTURER')")
    ResponseEntity<Resource> cv(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @PathVariable String file) {
        return HttpFiles.download(registrations.applicantCv(actor.id(), id, file));
    }

    @GetMapping("/{id}/files/{file}/preview")
    @PreAuthorize("hasRole('LECTURER')")
    ResponseEntity<Resource> previewCv(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @PathVariable String file) {
        return HttpFiles.previewCv(registrations.applicantCv(actor.id(), id, file));
    }

    @PostMapping("/{id}/{action}")
    @PreAuthorize("hasRole('LECTURER')")
    RegistrationDTO decide(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String action,
            @RequestBody(required = false) Reason reason) {
        require(
                Set.of("approve", "reject", "unassign").contains(action),
                HttpStatus.NOT_FOUND,
                "Thao tác không tồn tại.");
        return RegistrationDTO.from(
                registrations.decide(actor.id(), id, action, reason == null ? null : reason.reason()));
    }
}
