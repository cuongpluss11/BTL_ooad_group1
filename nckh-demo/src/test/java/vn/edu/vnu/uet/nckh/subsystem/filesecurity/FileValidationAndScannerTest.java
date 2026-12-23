package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.AttachmentDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AttachmentType;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.FileData;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;

class FileValidationAndScannerTest {

    @Test
    void blocksExecutableExtensions() {
        AdminDB admin = mock(AdminDB.class);
        when(admin.getIntConfigValue(anyString(), anyInt())).thenReturn(50);
        var policy = new FileValidationPolicy(admin);

        for (String ext : new String[] {"exe", "bat", "sh", "vbs", "cmd", "msi"}) {
            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> policy.validatePreScan(
                            ext, 1024, AttachmentType.PROGRESS_REPORT.maxBytes(), AttachmentType.PROGRESS_REPORT));
            assertEquals(422, ex.getStatusCode().value(), "Extension ." + ext + " must be blocked with 422");
        }
    }

    @Test
    void rejectsSpoofedPdfMagicBytesAndAcceptsValidPdf(@TempDir Path dir) throws Exception {
        Path fakePdf = dir.resolve("fake.pdf");
        Files.writeString(fakePdf, "MZ\u0090\u0000not-a-real-pdf", StandardCharsets.ISO_8859_1);
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class, () -> FileValidationPolicy.detectContentType(fakePdf, "pdf"));
        assertEquals(422, ex.getStatusCode().value());

        Path validPdf = dir.resolve("real.pdf");
        Files.writeString(validPdf, "%PDF-1.4\n%%EOF\n", StandardCharsets.US_ASCII);
        assertEquals("application/pdf", FileValidationPolicy.detectContentType(validPdf, "pdf"));
    }

    @Test
    void mockClamAvDetectsEicarAndPassesCleanFile(@TempDir Path dir) throws Exception {
        var client = new ClamAvScanClient("localhost", 3310, true);
        String eicar = "X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*";
        byte[] eicarBytes = eicar.getBytes(StandardCharsets.US_ASCII);
        Path eicarPath = dir.resolve("eicar.txt");
        Files.write(eicarPath, eicarBytes);
        String eicarSha =
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(eicarBytes));

        assertTrue(client.infected(eicarPath, eicarSha));

        byte[] cleanBytes = "%PDF-1.4\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        Path cleanPath = dir.resolve("clean.pdf");
        Files.write(cleanPath, cleanBytes);
        String cleanSha =
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(cleanBytes));

        assertFalse(client.infected(cleanPath, cleanSha));
    }

    @Test
    void rejectsUploadFailClosedWith503AndDeletesTempFileWhenScannerUnavailable(@TempDir Path dir) throws Exception {
        AdminDB admin = mock(AdminDB.class);
        when(admin.getIntConfigValue(anyString(), anyInt())).thenReturn(50);
        var attachments = mock(AttachmentDB.class);
        var scanner = mock(ClamAvScanClient.class);
        var alert = mock(MalwareAlert.class);
        var audit = mock(IAuditLogSystem.class);
        when(scanner.infected(any(Path.class), anyString())).thenThrow(new IOException("Connection refused"));

        var system = new FileSecurityAndStorageSystem(
                attachments,
                new FileValidationPolicy(admin),
                scanner,
                new LocalFileStorageAdapter(dir.toString()),
                alert,
                audit);
        byte[] pdf = "%PDF-1.4\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        var upload = new FileData("report.pdf", pdf.length, new ByteArrayInputStream(pdf));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> system.uploadSecureAttachment("sv01", "REPORT", "r1", AttachmentType.PROGRESS_REPORT, upload));
        assertEquals(503, ex.getStatusCode().value());
        verify(alert).scannerUnavailable("sv01", "r1", "PROGRESS_REPORT");
        verifyNoInteractions(attachments);
        try (var remaining = Files.list(dir)) {
            assertEquals(0, remaining.count(), "Temp and permanent files must be cleaned up on 503 fail-closed");
        }
    }

    @Test
    void reconciliationMarksMissingAndCorruptedFilesUnavailableWithAudit(@TempDir Path dir) throws Exception {
        byte[] validBytes = "%PDF-1.4\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        String validKey = "11111111-1111-1111-1111-111111111111";
        Files.write(dir.resolve(validKey), validBytes);
        String validSha =
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(validBytes));

        String corruptKey = "22222222-2222-2222-2222-222222222222";
        Files.writeString(dir.resolve(corruptKey), "corrupted-content", StandardCharsets.UTF_8);

        String missingKey = "33333333-3333-3333-3333-333333333333";

        var attachments = mock(AttachmentDB.class);
        var audit = mock(IAuditLogSystem.class);
        when(attachments.findAllAvailable())
                .thenReturn(List.of(
                        Map.of("file_id", "f-valid", "storage_key", validKey, "sha256_checksum", validSha),
                        Map.of("file_id", "f-corrupt", "storage_key", corruptKey, "sha256_checksum", validSha),
                        Map.of("file_id", "f-missing", "storage_key", missingKey, "sha256_checksum", validSha)));

        var service = new AttachmentReconciliationService(attachments, audit, dir.toString());
        service.verifyChecksums();

        verify(attachments, never()).markUnavailable("f-valid");
        verify(attachments).markUnavailable("f-corrupt");
        verify(attachments).markUnavailable("f-missing");
        verify(audit)
                .record(
                        null,
                        "ATTACHMENT_INTEGRITY_FAILED",
                        "AttachmentMetadata",
                        "f-corrupt",
                        Map.of("reason", "CHECKSUM_MISMATCH"));
        verify(audit)
                .record(
                        null,
                        "ATTACHMENT_INTEGRITY_FAILED",
                        "AttachmentMetadata",
                        "f-missing",
                        Map.of("reason", "MISSING_FILE"));
    }
}
