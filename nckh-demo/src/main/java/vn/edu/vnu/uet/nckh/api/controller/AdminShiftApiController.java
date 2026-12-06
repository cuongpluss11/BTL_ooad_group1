package vn.edu.vnu.uet.nckh.api.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.*;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.RegistrationShiftManager;
import vn.edu.vnu.uet.nckh.service.RegistrationShiftManager.*;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
class AdminShiftApiController {
    private final RegistrationShiftManager shifts;
    AdminShiftApiController(RegistrationShiftManager shifts) { this.shifts=shifts; }

    @GetMapping("/shifts") Object list() { return shifts.list(); }

    @GetMapping("/periods/{period}/eligible-topics") Object topics(@PathVariable String period) { return shifts.eligibleTopics(period); }

    @PostMapping("/shifts") Identifier create(@AuthenticationPrincipal PrincipalAccount actor,@RequestBody ShiftInput input) {
        return new Identifier(shifts.create(actor.id(),input));
    }

    @PostMapping("/shifts/{id}/topics") void attach(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@RequestBody ShiftTopic input) {
        shifts.addTopic(actor.id(),id,input);
    }

    @PostMapping("/shifts/{id}/cancel") void cancel(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@RequestBody Reason input) {
        shifts.cancel(actor.id(),id,input.reason());
    }

    @PostMapping("/shifts/{id}/close") Identifier close(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id) {
        return new Identifier(shifts.close(actor.id(),id));
    }

    @GetMapping("/faculty-sync") Object tasks() { return shifts.tasks(); }

    @PostMapping("/faculty-sync/{id}/retry") void retry(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id) {
        shifts.retry(actor.id(),id);
    }
}
