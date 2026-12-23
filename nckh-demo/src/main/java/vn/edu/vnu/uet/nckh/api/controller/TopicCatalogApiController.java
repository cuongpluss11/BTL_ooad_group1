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
import vn.edu.vnu.uet.nckh.api.dto.CreatedResource;
import vn.edu.vnu.uet.nckh.api.dto.TopicDetailDTO;
import vn.edu.vnu.uet.nckh.api.dto.TopicDetailDTO.GuidanceFileDTO;
import vn.edu.vnu.uet.nckh.api.dto.TopicSummaryDTO;
import vn.edu.vnu.uet.nckh.api.dto.TopicSummaryDTO.PageDTO;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.TopicCatalogManager;
import vn.edu.vnu.uet.nckh.service.TopicCatalogManager.TopicInput;

@RestController
@RequestMapping("/api/v1/topics")
class TopicCatalogApiController {
    private final TopicCatalogManager topics;

    TopicCatalogApiController(TopicCatalogManager topics) {
        this.topics = topics;
    }

    @GetMapping
    PageDTO search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "") String area,
            @RequestParam(defaultValue = "") String period,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + TopicCatalogManager.DEFAULT_PAGE_SIZE) int size) {
        var result = topics.search(keyword == null ? q : keyword, area, period, status, page, size);
        return new PageDTO(
                result.items().stream().map(TopicSummaryDTO::from).toList(),
                result.page(),
                result.pageSize(),
                result.total());
    }

    @GetMapping("/{id}")
    TopicDetailDTO detail(@PathVariable String id, @AuthenticationPrincipal PrincipalAccount actor) {
        return TopicDetailDTO.from(topics.detail(id, actor));
    }

    @GetMapping("/{id}/files/{file}")
    ResponseEntity<?> download(
            @PathVariable String id,
            @PathVariable String file,
            @RequestParam(defaultValue = "false") boolean preview) {
        return HttpFiles.attachment(topics.file(id, file), preview);
    }

    @GetMapping("/supervision")
    @PreAuthorize("hasRole('LECTURER')")
    List<TopicSummaryDTO> own(@AuthenticationPrincipal PrincipalAccount actor) {
        return topics.own(actor.id()).stream().map(TopicSummaryDTO::from).toList();
    }

    @GetMapping("/supervision/{id}/files")
    @PreAuthorize("hasRole('LECTURER')")
    List<GuidanceFileDTO> ownFiles(@PathVariable String id, @AuthenticationPrincipal PrincipalAccount actor) {
        return topics.ownFiles(actor.id(), id).stream()
                .map(GuidanceFileDTO::from)
                .toList();
    }

    @DeleteMapping("/{id}/files/{file}")
    @PreAuthorize("hasRole('LECTURER')")
    void removeFile(
            @PathVariable String id, @PathVariable String file, @AuthenticationPrincipal PrincipalAccount actor) {
        topics.removeFile(actor.id(), id, file);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('LECTURER')")
    ResponseEntity<CreatedResource<TopicDetailDTO>> propose(
            @AuthenticationPrincipal PrincipalAccount actor,
            @RequestPart("data") TopicInput input,
            @RequestPart(value = "file", required = false) MultipartFile file)
            throws IOException {
        var topic = TopicDetailDTO.from(topics.propose(actor.id(), input, HttpFiles.upload(file)));
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreatedResource<>(topic.topicId(), topic));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('LECTURER')")
    TopicDetailDTO edit(
            @PathVariable String id,
            @AuthenticationPrincipal PrincipalAccount actor,
            @RequestPart(value = "data", required = false) TopicInput input,
            @RequestPart(value = "file", required = false) MultipartFile file)
            throws IOException {
        return TopicDetailDTO.from(topics.edit(actor.id(), id, input, HttpFiles.upload(file)));
    }
}
