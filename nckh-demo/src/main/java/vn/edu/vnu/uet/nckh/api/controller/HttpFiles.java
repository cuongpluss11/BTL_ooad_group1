package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem.*;

final class HttpFiles {
    private HttpFiles() {}

    static Upload upload(MultipartFile part) throws IOException {
        return part==null || part.isEmpty()?null:new Upload(part.getOriginalFilename(),part.getSize(),part.getInputStream());
    }

    static ResponseEntity<Resource> download(Download file) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(file.name(),StandardCharsets.UTF_8).build().toString())
            .header(HttpHeaders.CACHE_CONTROL,"private, no-store")
            .body(file.resource());
    }
}
