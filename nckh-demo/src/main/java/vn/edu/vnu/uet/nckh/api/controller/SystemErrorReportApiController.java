package vn.edu.vnu.uet.nckh.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Reason;
import vn.edu.vnu.uet.nckh.api.dto.SystemErrorReportDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.SystemErrorReportManager;
import vn.edu.vnu.uet.nckh.service.SystemErrorReportManager.ErrorReportInput;
import vn.edu.vnu.uet.nckh.service.SystemErrorReportManager.ResolutionInput;

@RestController
@RequestMapping("/api/v1")
class SystemErrorReportApiController {
    private final SystemErrorReportManager reports;

    SystemErrorReportApiController(SystemErrorReportManager reports) {
        this.reports = reports;
    }

    @PostMapping(path = "/error-reports", consumes = MediaType.APPLICATION_JSON_VALUE)
    Identifier submitJson(
            @AuthenticationPrincipal PrincipalAccount actor,
            HttpServletRequest request,
            @RequestBody ErrorReportInput input) {
        return new Identifier(reports.submit(actor, request.getRemoteAddr(), input, null));
    }

    @PostMapping(path = "/error-reports", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Identifier submitMultipart(
            @AuthenticationPrincipal PrincipalAccount actor,
            HttpServletRequest request,
            @RequestPart("data") ErrorReportInput input,
            @RequestPart(value = "file", required = false) MultipartFile file)
            throws IOException {
        return new Identifier(reports.submit(actor, request.getRemoteAddr(), input, HttpFiles.upload(file)));
    }

    @GetMapping("/admin/error-reports")
    @PreAuthorize("hasRole('ADMIN')")
    List<SystemErrorReportDTO> list(@RequestParam(defaultValue = "") String status) {
        return reports.list(status).stream().map(SystemErrorReportDTO::from).toList();
    }

    @PostMapping("/admin/error-reports/{id}/take")
    @PreAuthorize("hasRole('ADMIN')")
    void take(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id) {
        reports.take(actor.id(), id);
    }

    @PostMapping("/admin/error-reports/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    void resolve(
            @AuthenticationPrincipal PrincipalAccount actor,
            @PathVariable String id,
            @RequestBody ResolutionInput input) {
        reports.resolve(actor.id(), id, input.resolution());
    }

    @PostMapping("/admin/error-reports/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    void reject(@AuthenticationPrincipal PrincipalAccount actor, @PathVariable String id, @RequestBody Reason input) {
        reports.reject(actor.id(), id, input.reason());
    }

    @GetMapping("/admin/error-reports/{id}/files/{file}")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<?> attachment(
            @PathVariable String id,
            @PathVariable String file,
            @RequestParam(defaultValue = "false") boolean preview) {
        return HttpFiles.attachment(reports.attachment(id, file), preview);
    }
}
