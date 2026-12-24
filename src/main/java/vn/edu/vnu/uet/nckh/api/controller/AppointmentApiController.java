package vn.edu.vnu.uet.nckh.api.controller;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.vnu.uet.nckh.api.dto.Actions.*;
import vn.edu.vnu.uet.nckh.api.dto.AppointmentDTO;
import vn.edu.vnu.uet.nckh.api.dto.AppointmentDTO.ScheduleNoteDTO;
import vn.edu.vnu.uet.nckh.api.dto.CreatedResource;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.AppointmentCoordinator;
import vn.edu.vnu.uet.nckh.service.AppointmentCoordinator.AppointmentInput;

@RestController
@RequestMapping("/api/v1/appointments")
class AppointmentApiController {
    private final AppointmentCoordinator appointments;

    AppointmentApiController(AppointmentCoordinator appointments) {
        this.appointments = appointments;
    }

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    List<AppointmentDTO> mine(@AuthenticationPrincipal PrincipalAccount actor) {
        return appointments.list(actor.id(), false).stream()
                .map(AppointmentDTO::from)
                .toList();
    }

    @GetMapping("/supervision")
    @PreAuthorize("hasRole('LECTURER')")
    List<AppointmentDTO> supervision(@AuthenticationPrincipal PrincipalAccount actor) {
        return appointments.list(actor.id(), true).stream()
                .map(AppointmentDTO::from)
                .toList();
    }

    @GetMapping("/schedule-note")
    @PreAuthorize("hasRole('LECTURER')")
    ScheduleNoteDTO ownNote(@AuthenticationPrincipal PrincipalAccount actor) {
        return ScheduleNoteDTO.from(appointments.ownScheduleNote(actor.id()));
    }

    @GetMapping("/schedule-note/{lecturer}")
    @PreAuthorize("hasRole('STUDENT')")
    ScheduleNoteDTO note(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String lecturer) {
        return ScheduleNoteDTO.from(appointments.scheduleNote(actor.id(), lecturer));
    }

    @PutMapping("/schedule-note")
    @PreAuthorize("hasRole('LECTURER')")
    void note(@AuthenticationPrincipal PrincipalAccount actor, @RequestBody ScheduleNote input) {
        appointments.updateNote(actor.id(), input.note(), input.slots());
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    ResponseEntity<CreatedResource<AppointmentDTO>> book(
            @AuthenticationPrincipal PrincipalAccount actor, @RequestBody AppointmentInput input) {
        var appointment = AppointmentDTO.from(appointments.book(actor.id(), input));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreatedResource<>(appointment.appointmentId(), appointment));
    }

    @PostMapping("/{id}/{action}")
    @PreAuthorize("hasAnyRole('LECTURER','STUDENT')")
    AppointmentDTO decide(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String action,
            @RequestBody(required = false) Reason reason) {
        require(
                Set.of("confirm", "reject", "cancel").contains(action),
                HttpStatus.NOT_FOUND,
                "Thao tác không tồn tại.");
        require(
                action.equals("cancel") || actor.has("LECTURER"),
                HttpStatus.FORBIDDEN,
                "Bạn không có quyền xử lý yêu cầu.");
        return AppointmentDTO.from(
                appointments.decide(actor.id(), id, action, reason == null ? null : reason.reason()));
    }
}
