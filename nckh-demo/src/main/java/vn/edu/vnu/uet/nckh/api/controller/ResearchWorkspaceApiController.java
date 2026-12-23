package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.api.dto.WorkspaceDTO;
import vn.edu.vnu.uet.nckh.api.dto.WorkspaceDTO.MessageDTO;
import vn.edu.vnu.uet.nckh.api.dto.WorkspaceDTO.WorkspaceTopicDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.ResearchWorkspaceManager;
import vn.edu.vnu.uet.nckh.service.ResearchWorkspaceManager.ReportAssignmentInput;

@RestController
@RequestMapping("/api/v1/workspaces")
class ResearchWorkspaceApiController {
    private final ResearchWorkspaceManager workspaces;

    ResearchWorkspaceApiController(ResearchWorkspaceManager workspaces) {
        this.workspaces = workspaces;
    }

    record Announcement(String title, String content) {}

    record MessageInput(String body) {}

    @GetMapping("/current")
    @PreAuthorize("hasRole('STUDENT')")
    ResponseEntity<WorkspaceTopicDTO> currentTopic(@AuthenticationPrincipal PrincipalAccount actor) {
        var topic = workspaces.currentTopic(actor.id());
        return topic == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(WorkspaceTopicDTO.from(topic));
    }

    @GetMapping("/shortcut")
    @PreAuthorize("hasRole('STUDENT')")
    ResponseEntity<WorkspaceTopicDTO> shortcut(@AuthenticationPrincipal PrincipalAccount actor) {
        var topic = workspaces.shortcut(actor.id());
        return topic == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(WorkspaceTopicDTO.from(topic));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    WorkspaceDTO open(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        return WorkspaceDTO.from(workspaces.open(actor, id));
    }

    @PostMapping("/{id}/report-assignments")
    @PreAuthorize("hasRole('LECTURER')")
    Identifier createReportAssignment(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestBody ReportAssignmentInput input) {
        return new Identifier(workspaces.createReportAssignment(actor, id, input));
    }

    @PostMapping(
            path = "/{id}/report-assignments/{assignment}/submissions",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    Identifier submitReportAssignment(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String assignment,
            @RequestPart("file") MultipartFile file,
            @RequestHeader(value = "Idempotency-Key", required = false) String key)
            throws IOException {
        return new Identifier(workspaces.submitReportAssignment(actor, id, assignment, HttpFiles.upload(file), key));
    }

    @GetMapping("/{id}/report-assignments/{assignment}/submissions/{submission}/file")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    ResponseEntity<?> reportAssignmentFile(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String assignment,
            @PathVariable String submission,
            @RequestParam(defaultValue = "false") boolean preview) {
        return HttpFiles.attachment(workspaces.reportAssignmentFile(actor, id, assignment, submission), preview);
    }

    @GetMapping("/{id}/messages")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    List<MessageDTO> messages(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestParam(required = false) Long before) {
        return workspaces.messages(actor, id, before == null ? Long.MAX_VALUE : before).stream()
                .map(MessageDTO::from)
                .toList();
    }

    @PostMapping(path = "/{id}/messages", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void sendMessage(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestBody MessageInput input) {
        workspaces.sendMessage(actor, id, input.body(), null);
    }

    @PostMapping(path = "/{id}/messages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void sendMessageWithAttachment(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestPart(value = "data", required = false) MessageInput input,
            @RequestPart("file") MultipartFile file)
            throws IOException {
        workspaces.sendMessage(actor, id, input == null ? null : input.body(), HttpFiles.upload(file));
    }

    @GetMapping("/{id}/messages/{message}/file")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    ResponseEntity<Resource> messageAttachment(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable long message,
            @RequestParam(defaultValue = "false") boolean download) {
        var file = workspaces.messageAttachment(actor, id, message);
        return download ? HttpFiles.download(file) : HttpFiles.previewChatImage(file);
    }

    @GetMapping("/{id}/messages/{message}/file/preview")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    ResponseEntity<?> previewMessageAttachment(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @PathVariable long message) {
        var file = workspaces.messageAttachment(actor, id, message);
        return HttpFiles.supportsInlinePreview(file)
                ? HttpFiles.inline(file)
                : ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(workspaces.previewChatDocument(file));
    }

    @GetMapping("/{id}/files/{file}")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    ResponseEntity<?> material(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String file,
            @RequestParam(defaultValue = "false") boolean preview) {
        return HttpFiles.attachment(workspaces.material(actor, id, file), preview);
    }

    @PostMapping(path = "/{id}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('LECTURER')")
    Identifier addMaterial(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestPart("file") MultipartFile file)
            throws IOException {
        return new Identifier(workspaces.addMaterial(actor, id, HttpFiles.upload(file)));
    }

    @DeleteMapping("/{id}/files/{file}")
    @PreAuthorize("hasRole('LECTURER')")
    void removeMaterial(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @PathVariable String file) {
        workspaces.removeMaterial(actor, id, file);
    }

    @PostMapping("/{id}/announcements")
    @PreAuthorize("hasRole('LECTURER')")
    Identifier announce(
            @AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestBody Announcement body) {
        return new Identifier(workspaces.announce(actor, id, body.title(), body.content()));
    }
}
