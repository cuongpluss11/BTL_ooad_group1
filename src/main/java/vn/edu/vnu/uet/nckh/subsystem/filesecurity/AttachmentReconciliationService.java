package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.str;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AttachmentDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;

@Component
class AttachmentReconciliationService {
    private final AttachmentDB attachments;
    private final IAuditLogSystem audit;
    private final Path root;

    AttachmentReconciliationService(
            AttachmentDB attachments, IAuditLogSystem audit, @Value("${nckh.storage}") String root) {
        this.attachments = attachments;
        this.audit = audit;
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    @Scheduled(fixedDelay = 3600000, initialDelay = 120000)
    void reconcile() {
        cleanupOrphanFiles();
        verifyChecksums();
    }

    void cleanupOrphanFiles() {
        if (!Files.isDirectory(root)) return;
        var cutoff = Instant.now().minus(Duration.ofHours(1));
        try (var entries = Files.list(root)) {
            for (var entry : entries.toList()) {
                String name = entry.getFileName().toString();
                if (!name.matches("[0-9a-f-]{36}(\\.upload)?")
                        || !Files.getLastModifiedTime(entry).toInstant().isBefore(cutoff)) continue;
                if (name.endsWith(".upload") || !attachments.existsNonDeletedByStorageKey(name)) {
                    delete(entry);
                }
            }
        } catch (IOException error) {
            LoggerFactory.getLogger(getClass()).warn("Không thể đối chiếu kho tệp", error);
        }
    }

    void verifyChecksums() {
        for (var row : attachments.findAllAvailable()) {
            String fileId = str(row, "file_id");
            String storageKey = str(row, "storage_key");
            String expected = str(row, "sha256_checksum");
            Path path = root.resolve(storageKey).normalize();
            if (!path.getParent().equals(root) || !Files.isRegularFile(path)) {
                markCorrupted(fileId, "MISSING_FILE");
                continue;
            }
            try {
                String actual = sha256(path);
                if (!expected.equalsIgnoreCase(actual)) {
                    markCorrupted(fileId, "CHECKSUM_MISMATCH");
                }
            } catch (IOException | NoSuchAlgorithmException error) {
                LoggerFactory.getLogger(getClass()).warn("Không thể kiểm tra SHA-256 cho tệp {}", fileId, error);
            }
        }
    }

    private void markCorrupted(String fileId, String reason) {
        attachments.markUnavailable(fileId);
        audit.record(null, "ATTACHMENT_INTEGRITY_FAILED", "AttachmentMetadata", fileId, Map.of("reason", reason));
    }

    static String sha256(Path path) throws IOException, NoSuchAlgorithmException {
        var digest = MessageDigest.getInstance("SHA-256");
        try (var input = new DigestInputStream(Files.newInputStream(path), digest)) {
            byte[] buffer = new byte[32768];
            while (input.read(buffer) != -1) {
                /* digest updates automatically */
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static void delete(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException error) {
            LoggerFactory.getLogger(AttachmentReconciliationService.class)
                    .warn("Không thể dọn tệp {}", path.getFileName(), error);
        }
    }
}
