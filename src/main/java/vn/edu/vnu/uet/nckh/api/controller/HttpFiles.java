package vn.edu.vnu.uet.nckh.api.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.subsystem.filesecurity.AttachmentDocumentPreview;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem.*;

final class HttpFiles {
    private static final Set<String> IMAGE_TYPES = Set.of("image/png", "image/jpeg");

    private HttpFiles() {}

    static Upload upload(MultipartFile part) throws IOException {
        return part == null || part.isEmpty()
                ? null
                : new Upload(part.getOriginalFilename(), part.getSize(), part.getInputStream());
    }

    static ResponseEntity<Resource> download(Download file) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(file.name(), StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .body(file.resource());
    }

    static ResponseEntity<?> attachment(Download file, boolean preview) {
        if (!preview) return download(file);
        if (supportsInlinePreview(file)) return inline(file);
        var document = AttachmentDocumentPreview.read(file);
        String text = document.sections().stream()
                .map(section -> section.slideNumber() == null
                        ? section.text()
                        : "Slide " + section.slideNumber() + "\n" + section.text())
                .collect(Collectors.joining("\n\n"));
        if (text.isBlank()) text = "Tệp không có nội dung chữ để xem trước.";
        if (document.truncated()) text += "\n…";
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .cacheControl(CacheControl.noStore())
                .body(text);
    }

    static ResponseEntity<Resource> previewCv(Download file) {
        if (!supportsInlinePreview(file)) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Không thể xem trước định dạng CV này.");
        }
        return inline(file);
    }

    static ResponseEntity<Resource> previewChatImage(Download file) {
        return IMAGE_TYPES.contains(file.contentType()) ? inline(file) : download(file);
    }

    static boolean supportsInlinePreview(Download file) {
        return "application/pdf".equals(file.contentType()) || IMAGE_TYPES.contains(file.contentType());
    }

    static ResponseEntity<Resource> inline(Download file) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(file.name(), StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .body(file.resource());
    }
}
