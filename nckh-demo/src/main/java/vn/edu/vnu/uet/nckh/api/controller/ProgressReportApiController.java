package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.api.dto.ProgressReportDTO;
import vn.edu.vnu.uet.nckh.api.dto.ProgressReportDTO.StudentGroupDTO;
import vn.edu.vnu.uet.nckh.api.dto.ReportContextDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager.*;

@RestController
@RequestMapping("/api/v1/reports")
class ProgressReportApiController {
    private final ReportTrackingManager reports;

    ProgressReportApiController(ReportTrackingManager reports) {
        this.reports = reports;
    }

    @GetMapping("/groups")
    @PreAuthorize("hasRole('STUDENT')")
    List<StudentGroupDTO> groups(@AuthenticationPrincipal PrincipalAccount actor) {
        return reports.myTopics(actor.id()).stream().map(StudentGroupDTO::from).toList();
    }

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    List<ProgressReportDTO> list(@AuthenticationPrincipal PrincipalAccount actor) {
        return reports.list(actor.id(), false).stream()
                .map(ProgressReportDTO::from)
                .toList();
    }

    @GetMapping("/tracking")
    @PreAuthorize("hasRole('LECTURER')")
    List<ProgressReportDTO> tracking(@AuthenticationPrincipal PrincipalAccount actor) {
        return reports.list(actor.id(), true).stream()
                .map(ProgressReportDTO::from)
                .toList();
    }

    @GetMapping("/topics/{topic}/context")
    @PreAuthorize("hasRole('STUDENT')")
    ReportContextDTO getSubmissionContext(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String topic) {
        var context = reports.getSubmissionContext(actor.id(), topic);
        return new ReportContextDTO(
                context.reportDeadline(), context.submissionsOpen(), context.phaseNumber(), context.reportTypes());
    }

    @PostMapping(path = "/topics/{topic}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    ResponseEntity<Identifier> submit(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String topic,
            @RequestPart("data") ReportInput data,
            @RequestPart("file") MultipartFile file,
            @RequestHeader(value = "Idempotency-Key", required = false) String key)
            throws IOException {
        var receipt = reports.submit(actor.id(), topic, data, HttpFiles.upload(file), key);
        return ResponseEntity.status(receipt.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(new Identifier(receipt.id()));
    }

    @PutMapping("/{id}/evaluation")
    @PreAuthorize("hasRole('LECTURER')")
    ProgressReportDTO evaluate(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestBody TrackingInput input) {
        return ProgressReportDTO.from(reports.scoreReport(actor.id(), id, input));
    }

    @PostMapping("/topics/{topic}/remind")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('LECTURER')")
    void remind(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String topic) {
        reports.remind(actor.id(), topic);
    }

    @GetMapping("/{id}/files/{file}")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    ResponseEntity<?> download(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @PathVariable String file,
            @RequestParam(defaultValue = "false") boolean preview) {
        var attachment = reports.download(actor.id(), id, file, actor.has("LECTURER"), actor.has("STUDENT"));
        return HttpFiles.attachment(attachment, preview);
    }
}
