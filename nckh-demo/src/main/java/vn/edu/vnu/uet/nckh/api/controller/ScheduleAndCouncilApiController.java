package vn.edu.vnu.uet.nckh.api.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.ScheduleAndCouncilManager;
import vn.edu.vnu.uet.nckh.service.ScheduleAndCouncilManager.*;

@RestController
@RequestMapping("/api/v1")
class ScheduleAndCouncilApiController {
    private final ScheduleAndCouncilManager schedule;
    ScheduleAndCouncilApiController(ScheduleAndCouncilManager schedule) { this.schedule=schedule; }

    @GetMapping("/periods") Object periods() { return schedule.periods(); }

    @GetMapping("/periods/current") ResponseEntity<?> currentPeriod() {
        var period=schedule.currentPeriod();
        return period==null?ResponseEntity.noContent().build():ResponseEntity.ok(period);
    }

    @PostMapping("/periods") @PreAuthorize("hasRole('DEAN')")
    Identifier publish(@AuthenticationPrincipal PrincipalAccount actor,@RequestBody PeriodInput input) {
        return new Identifier(schedule.publish(actor.id(),input));
    }

    @GetMapping("/councils/candidates") @PreAuthorize("hasRole('DEAN')")
    Object candidates(@RequestParam String type) { return schedule.candidates(type); }

    @PostMapping("/councils/assignments") @PreAuthorize("hasRole('DEAN')")
    void assign(@AuthenticationPrincipal PrincipalAccount actor,@RequestBody AssignmentInput input) { schedule.assign(actor.id(),input); }
}
