package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.api.dto.Actions.Identifier;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.TopicCatalogManager;
import vn.edu.vnu.uet.nckh.service.TopicCatalogManager.TopicInput;

@RestController
@RequestMapping("/api/v1/topics")
class TopicCatalogApiController {
    private final TopicCatalogManager topics;
    TopicCatalogApiController(TopicCatalogManager topics) { this.topics=topics; }

    @GetMapping Object search(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String area,
                              @RequestParam(defaultValue="") String period,@RequestParam(defaultValue="") String status,
                              @RequestParam(defaultValue="0") int page) {
        return topics.search(q,area,period,status,page);
    }

    @GetMapping("/{id}") Object detail(@PathVariable String id,@AuthenticationPrincipal PrincipalAccount actor) {
        return topics.detail(id,actor);
    }

    @GetMapping("/{id}/files/{file}") Object download(@PathVariable String id,@PathVariable String file) {
        return HttpFiles.download(topics.file(id,file));
    }

    @GetMapping("/supervision") @PreAuthorize("hasRole('LECTURER')")
    Object own(@AuthenticationPrincipal PrincipalAccount actor) { return topics.own(actor.id()); }

    @GetMapping("/supervision/{id}/files") @PreAuthorize("hasRole('LECTURER')")
    Object ownFiles(@PathVariable String id,@AuthenticationPrincipal PrincipalAccount actor) {
        return topics.ownFiles(actor.id(),id);
    }

    @DeleteMapping("/{id}/files/{file}") @PreAuthorize("hasRole('LECTURER')")
    void removeFile(@PathVariable String id,@PathVariable String file,@AuthenticationPrincipal PrincipalAccount actor) {
        topics.removeFile(actor.id(),id,file);
    }

    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('LECTURER')")
    Identifier propose(@AuthenticationPrincipal PrincipalAccount actor,@RequestPart("data") TopicInput input,
                       @RequestPart(value="file",required=false) MultipartFile file) throws IOException {
        return new Identifier(topics.propose(actor.id(),input,HttpFiles.upload(file)));
    }

    @PutMapping(path="/{id}",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('LECTURER')")
    void edit(@PathVariable String id,@AuthenticationPrincipal PrincipalAccount actor,
              @RequestPart(value="data",required=false) TopicInput input,
              @RequestPart(value="file",required=false) MultipartFile file) throws IOException {
        topics.edit(actor.id(),id,input,HttpFiles.upload(file));
    }
}
