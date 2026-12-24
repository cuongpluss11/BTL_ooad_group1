package vn.edu.vnu.uet.nckh.api.controller;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.*;
import vn.edu.vnu.uet.nckh.api.dto.ShiftDTO;
import vn.edu.vnu.uet.nckh.api.dto.ShiftDTO.EligibleTopicDTO;
import vn.edu.vnu.uet.nckh.api.dto.SyncTaskStatusDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.RegistrationShiftManager;
import vn.edu.vnu.uet.nckh.service.RegistrationShiftManager.*;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
class AdminShiftApiController {
    private final RegistrationShiftManager shifts;

    AdminShiftApiController(RegistrationShiftManager shifts) {
        this.shifts = shifts;
    }

    @GetMapping("/shifts")
    List<ShiftDTO> list() {
        return shifts.list().stream().map(ShiftDTO::from).toList();
    }

    @GetMapping("/periods/{period}/eligible-topics")
    List<EligibleTopicDTO> topics(@PathVariable String period) {
        return shifts.eligibleTopics(period).stream()
                .map(EligibleTopicDTO::from)
                .toList();
    }

    @PostMapping("/shifts")
    Identifier create(@AuthenticationPrincipal PrincipalAccount actor, @RequestBody ShiftInput input) {
        return new Identifier(shifts.create(actor.id(), input));
    }

    @PostMapping("/shifts/{id}/topics")
    void attach(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestBody ShiftTopic input) {
        shifts.addTopic(actor.id(), id, input);
    }

    @PostMapping("/shifts/{id}/cancel")
    void cancel(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestBody Reason input) {
        shifts.cancel(actor.id(), id, input.reason());
    }

    record CloseShiftResponse(String id, @JsonUnwrapped SyncTaskStatusDTO task) {}

    @PostMapping("/shifts/{id}/close")
    ResponseEntity<CloseShiftResponse> close(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        String taskId = shifts.close(actor.id(), id);
        var queuedTask = new SyncTaskStatusDTO(taskId, id, "PENDING", 0, null, null);
        return ResponseEntity.accepted().body(new CloseShiftResponse(taskId, queuedTask));
    }

    @GetMapping("/faculty-sync")
    List<SyncTaskStatusDTO> tasks() {
        return shifts.tasks().stream().map(SyncTaskStatusDTO::from).toList();
    }

    @PostMapping("/faculty-sync/{id}/retry")
    void retry(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        shifts.retry(actor.id(), id);
    }
}
