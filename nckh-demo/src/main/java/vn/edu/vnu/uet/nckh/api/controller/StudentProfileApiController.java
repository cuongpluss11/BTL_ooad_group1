package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.StudentProfileManager;
import vn.edu.vnu.uet.nckh.service.StudentProfileManager.ProfileInput;

@RestController
@RequestMapping("/api/v1/profile")
@PreAuthorize("hasRole('STUDENT')")
class StudentProfileApiController {
    private final StudentProfileManager profiles;
    StudentProfileApiController(StudentProfileManager profiles) { this.profiles=profiles; }

    @GetMapping Object get(@AuthenticationPrincipal PrincipalAccount actor) { return profiles.get(actor.id()); }

    @PostMapping("/sync") Object sync(@AuthenticationPrincipal PrincipalAccount actor) { return profiles.sync(actor.id()); }

    @PutMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    Object update(@AuthenticationPrincipal PrincipalAccount actor,@RequestPart(value="data",required=false) ProfileInput input,
                  @RequestPart(value="file",required=false) MultipartFile file) throws IOException {
        return profiles.update(actor.id(),input,HttpFiles.upload(file));
    }

    @GetMapping("/cv/{file}")
    Object cv(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String file) {
        return HttpFiles.download(profiles.cv(actor.id(),file));
    }
}
