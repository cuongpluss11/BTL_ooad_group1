package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager.*;

@RestController
@RequestMapping("/api/v1/reports")
class ProgressReportApiController {
    private final ReportTrackingManager reports;
    ProgressReportApiController(ReportTrackingManager reports) { this.reports=reports; }

    @GetMapping("/groups") @PreAuthorize("hasRole('STUDENT')")
    Object groups(@AuthenticationPrincipal PrincipalAccount actor) { return reports.myTopics(actor.id()); }

    @GetMapping @PreAuthorize("hasRole('STUDENT')")
    Object list(@AuthenticationPrincipal PrincipalAccount actor) { return reports.list(actor.id(),false); }

    @GetMapping("/tracking") @PreAuthorize("hasRole('LECTURER')")
    Object tracking(@AuthenticationPrincipal PrincipalAccount actor) { return reports.list(actor.id(),true); }

    @PostMapping(path="/topics/{topic}",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('STUDENT')")
    Identifier submit(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic,@RequestPart("data") ReportInput data,
                      @RequestPart("file") MultipartFile file) throws IOException {
        return new Identifier(reports.submit(actor.id(),topic,data,HttpFiles.upload(file)));
    }

    @PutMapping("/{id}/evaluation") @PreAuthorize("hasRole('LECTURER')")
    void evaluate(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@RequestBody TrackingInput input) {
        reports.scoreReport(actor.id(),id,input);
    }

    @PostMapping("/topics/{topic}/remind") @PreAuthorize("hasRole('LECTURER')")
    void remind(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String topic) { reports.remind(actor.id(),topic); }

    @GetMapping("/{id}/files/{file}") @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    Object download(@AuthenticationPrincipal PrincipalAccount actor,@PathVariable String id,@PathVariable String file) {
        return HttpFiles.download(reports.download(actor.id(),id,file,actor.has("LECTURER"),actor.has("STUDENT")));
    }
}
