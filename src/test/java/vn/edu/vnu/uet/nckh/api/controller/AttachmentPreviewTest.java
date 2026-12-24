package vn.edu.vnu.uet.nckh.api.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.FileSystemResource;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem.Download;

class AttachmentPreviewTest {
    @TempDir
    Path directory;

    @ParameterizedTest
    @ValueSource(strings = {"application/pdf", "image/jpeg", "image/png"})
    void previewsOriginalInlineAndKeepsDownload(String type) {
        var file = new Download("original", type, new FileSystemResource(directory.resolve("original")));
        var response = HttpFiles.attachment(file, true);
        assertSame(file.resource(), response.getBody());
        assertEquals(type, response.getHeaders().getContentType().toString());
        assertTrue(response.getHeaders().getContentDisposition().isInline());
        assertTrue(HttpFiles.attachment(file, false)
                .getHeaders()
                .getContentDisposition()
                .isAttachment());
    }

    @ParameterizedTest
    @CsvSource({
        "application/zip, notes.txt, notes.txt",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document, word/document.xml, Nội dung",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation, ppt/slides/slide1.xml, Slide 1"
    })
    void returnsReadableDocumentText(String type, String entry, String expected) throws Exception {
        var path = directory.resolve("stored");
        try (var zip = new ZipOutputStream(Files.newOutputStream(path))) {
            zip.putNextEntry(new ZipEntry(entry));
            zip.write(("<t xmlns='http://schemas.openxmlformats.org/drawingml/2006/main'>Nội dung</t>")
                    .getBytes(StandardCharsets.UTF_8));
        }
        var response = HttpFiles.attachment(new Download("file", type, new FileSystemResource(path)), true);
        assertEquals(
                "text/plain;charset=UTF-8",
                response.getHeaders().getContentType().toString());
        assertTrue(((String) response.getBody()).contains(expected));
    }

    @Test
    void listsRarEntriesWithoutExtractingThem() throws Exception {
        // A RAR4 archive with one stored file named bao-cao.txt.
        var path = directory.resolve("rar");
        Files.write(
                path,
                Base64.getDecoder()
                        .decode(
                                "UmFyIRoHAM+QcwAADQAAAAAAAADGWXQAgCsABQAAAAUAAAACgonR9wAAAAAUMAsAIAAAAGJhby1jYW8udHh0SGVsbG8EsHsAAAcA"));
        var file = new Download("submission.rar", "application/vnd.rar", new FileSystemResource(path));
        assertEquals("bao-cao.txt", HttpFiles.attachment(file, true).getBody());
        assertFalse(Files.exists(directory.resolve("bao-cao.txt")));
    }
}
