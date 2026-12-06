package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.api.dto.WorkspaceDTO;
import vn.edu.vnu.uet.nckh.api.dto.WorkspaceDTO.WorkspaceTopicDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.ResearchWorkspaceManager;

@RestController
@RequestMapping("/api/v1/workspaces")
class ResearchWorkspaceApiController {
    private final ResearchWorkspaceManager workspaces;

    ResearchWorkspaceApiController(ResearchWorkspaceManager workspaces) { this.workspaces = workspaces; }

    record Announcement(String title, String content) {}

    @GetMapping("/current") @PreAuthorize("hasRole('STUDENT')")
    ResponseEntity<WorkspaceTopicDTO> currentTopic(@AuthenticationPrincipal PrincipalAccount actor) {
        var topic = workspaces.currentTopic(actor.id());
        return topic == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(WorkspaceTopicDTO.from(topic));
    }

    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    WorkspaceDTO open(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        return WorkspaceDTO.from(workspaces.open(actor, id));
    }

    @GetMapping("/{id}/files/{file}") @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    ResponseEntity<Resource> material(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @PathVariable String file) {
        return HttpFiles.download(workspaces.material(actor, id, file));
    }

    @PostMapping(path = "/{id}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('LECTURER')")
    Identifier addMaterial(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestPart("file") MultipartFile file)
        throws IOException {
        return new Identifier(workspaces.addMaterial(actor, id, HttpFiles.upload(file)));
    }

    @DeleteMapping("/{id}/files/{file}") @PreAuthorize("hasRole('LECTURER')")
    void removeMaterial(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @PathVariable String file) {
        workspaces.removeMaterial(actor, id, file);
    }

    @PostMapping("/{id}/announcements") @PreAuthorize("hasRole('LECTURER')")
    Identifier announce(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestBody Announcement body) {
        return new Identifier(workspaces.announce(actor, id, body.title(), body.content()));
    }
}
