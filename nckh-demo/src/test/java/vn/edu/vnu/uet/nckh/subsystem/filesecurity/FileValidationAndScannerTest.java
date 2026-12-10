package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AttachmentType;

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
}
