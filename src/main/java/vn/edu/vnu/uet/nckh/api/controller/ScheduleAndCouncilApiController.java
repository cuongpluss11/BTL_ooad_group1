package vn.edu.vnu.uet.nckh.api.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.CouncilAssignmentDTO;
import vn.edu.vnu.uet.nckh.api.dto.CreatedResource;
import vn.edu.vnu.uet.nckh.api.dto.PeriodSummaryDTO;
import vn.edu.vnu.uet.nckh.api.dto.ResearchPeriodDTO;
import vn.edu.vnu.uet.nckh.api.dto.ResearchPeriodDTO.CouncilCandidatesDTO;
import vn.edu.vnu.uet.nckh.api.dto.ResearchPeriodDTO.ShiftScheduleEntry;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.ScheduleAndCouncilManager;
import vn.edu.vnu.uet.nckh.service.ScheduleAndCouncilManager.*;

@RestController
@RequestMapping("/api/v1")
class ScheduleAndCouncilApiController {
    private final ScheduleAndCouncilManager schedule;

    ScheduleAndCouncilApiController(ScheduleAndCouncilManager schedule) {
        this.schedule = schedule;
    }

    @GetMapping("/periods")
    List<ResearchPeriodDTO> periods() {
        return schedule.periods().stream().map(ResearchPeriodDTO::from).toList();
    }

    @GetMapping("/periods/current")
    ResponseEntity<ResearchPeriodDTO> currentPeriod() {
        var period = schedule.currentPeriod();
        if (period == null) return ResponseEntity.noContent().build();
        var shifts = schedule.shiftSchedule((String) period.get("period_id")).stream()
                .map(ShiftScheduleEntry::from)
                .toList();
        return ResponseEntity.ok(ResearchPeriodDTO.from(period, shifts));
    }

    @PostMapping("/periods")
    @PreAuthorize("hasRole('DEAN')")
    ResponseEntity<CreatedResource<ResearchPeriodDTO>> publish(
            @AuthenticationPrincipal PrincipalAccount actor, @RequestBody PeriodInput input) {
        var period = ResearchPeriodDTO.from(schedule.publish(actor.id(), input));
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreatedResource<>(period.periodId(), period));
    }

    @GetMapping("/periods/{id}/summary")
    @PreAuthorize("hasRole('DEAN')")
    PeriodSummaryDTO summary(@PathVariable String id) {
        return PeriodSummaryDTO.from(schedule.summary(id));
    }

    @PostMapping("/periods/{id}/summarize")
    @PreAuthorize("hasRole('DEAN')")
    PeriodSummaryDTO summarize(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        return PeriodSummaryDTO.from(schedule.summarize(actor.id(), id));
    }

    @GetMapping("/periods/{id}/report")
    @PreAuthorize("hasRole('DEAN')")
    ResponseEntity<byte[]> exportReport(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) List<String> metrics) {
        var exported = schedule.exportReport(actor.id(), id, format, metrics);
        return ResponseEntity.ok()
                .header(
                        org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + exported.filename() + "\"")
                .header(org.springframework.http.HttpHeaders.CONTENT_TYPE, exported.contentType())
                .body(exported.content());
    }

    @GetMapping("/councils/candidates")
    @PreAuthorize("hasRole('DEAN')")
    CouncilCandidatesDTO candidates(@RequestParam String type) {
        return CouncilCandidatesDTO.from(schedule.candidates(type));
    }

    @PostMapping("/councils/assignments")
    @PreAuthorize("hasRole('DEAN')")
    @ResponseStatus(HttpStatus.CREATED)
    List<CouncilAssignmentDTO> assign(
            @AuthenticationPrincipal PrincipalAccount actor, @RequestBody AssignmentInput input) {
        return schedule.assign(actor.id(), input).stream()
                .map(CouncilAssignmentDTO::from)
                .toList();
    }
}
