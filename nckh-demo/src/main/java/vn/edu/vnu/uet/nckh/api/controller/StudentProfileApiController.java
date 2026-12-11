package vn.edu.vnu.uet.nckh.api.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.StudentProfileDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.StudentProfileManager;
import vn.edu.vnu.uet.nckh.service.StudentProfileManager.ProfileInput;

@RestController
@RequestMapping("/api/v1/profile")
@PreAuthorize("hasRole('STUDENT')")
class StudentProfileApiController {
    private final StudentProfileManager profiles;

    StudentProfileApiController(StudentProfileManager profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    StudentProfileDTO get(@AuthenticationPrincipal PrincipalAccount actor) {
        return StudentProfileDTO.from(profiles.get(actor.id()));
    }

    record ProfileSyncResponse(
            @JsonUnwrapped StudentProfileDTO profile,
            @JsonInclude(JsonInclude.Include.NON_NULL) String warning) {}

    @PostMapping("/sync")
    ProfileSyncResponse sync(@AuthenticationPrincipal PrincipalAccount actor) {
        var result = profiles.sync(actor.id());
        return new ProfileSyncResponse(StudentProfileDTO.from(result.profile()), result.warning());
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    StudentProfileDTO update(
            @AuthenticationPrincipal PrincipalAccount actor,
            @RequestPart(value = "data", required = false) ProfileInput input,
            @RequestPart(value = "file", required = false) MultipartFile file)
            throws IOException {
        return StudentProfileDTO.from(profiles.update(actor.id(), input, HttpFiles.upload(file)));
    }

    @GetMapping("/cv/{file}")
    ResponseEntity<Resource> cv(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String file) {
        return HttpFiles.download(profiles.cv(actor.id(), file));
    }

    @GetMapping("/cv/{file}/preview")
    ResponseEntity<Resource> previewCv(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String file) {
        return HttpFiles.previewCv(profiles.cv(actor.id(), file));
    }
}
