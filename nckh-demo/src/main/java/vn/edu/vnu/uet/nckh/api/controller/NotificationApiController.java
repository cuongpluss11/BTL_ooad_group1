package vn.edu.vnu.uet.nckh.api.controller;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vn.edu.vnu.uet.nckh.api.dto.Actions.*;
import vn.edu.vnu.uet.nckh.api.dto.NotificationDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.NotificationManager;

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationApiController {
    private final NotificationManager notifications;

    NotificationApiController(NotificationManager notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    List<NotificationDTO> inbox(@AuthenticationPrincipal PrincipalAccount actor) {
        return notifications.inbox(actor.id()).stream()
                .map(NotificationDTO::from)
                .toList();
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    SseEmitter stream(@AuthenticationPrincipal PrincipalAccount actor) {
        return notifications.stream(actor.id(), actor.sessionHash());
    }

    @PostMapping("/{id}/read")
    void read(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        notifications.read(actor.id(), id);
    }

    @GetMapping("/sent")
    @PreAuthorize("hasRole('ADMIN')")
    List<NotificationDTO> sent(@AuthenticationPrincipal PrincipalAccount actor) {
        return notifications.sent(actor.id()).stream()
                .map(NotificationDTO::from)
                .toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    Identifier send(@AuthenticationPrincipal PrincipalAccount actor, @RequestBody Announcement input) {
        return new Identifier(
                notifications.send(actor.id(), input.title(), input.content(), input.channel(), input.targetRoles()));
    }

    @PostMapping("/{id}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    void revoke(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        notifications.revoke(actor.id(), id);
    }
}
