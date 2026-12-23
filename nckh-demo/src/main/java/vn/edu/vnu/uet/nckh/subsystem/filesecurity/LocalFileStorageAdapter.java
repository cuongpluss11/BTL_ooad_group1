package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
class LocalFileStorageAdapter {
    record StoredTemp(Path tempPath, long sizeBytes, String sha256) {}

    private static final int IO_BUFFER_BYTES = 262144;
    private final Path root;

    LocalFileStorageAdapter(@Value("${nckh.storage}") String root) {
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    Path tempPath(String fileId) {
        return root.resolve(fileId + ".upload");
    }

    Path permanentPath(String fileId) {
        return root.resolve(fileId);
    }

    StoredTemp writeTempWithDigest(String fileId, InputStream content, long limitBytes)
            throws IOException, NoSuchAlgorithmException {
        Files.createDirectories(root);
        Path temp = tempPath(fileId);
        var digest = MessageDigest.getInstance("SHA-256");
        long size = 0;
        try (var input = new DigestInputStream(content, digest);
                var output = new BufferedOutputStream(
                        Files.newOutputStream(temp, StandardOpenOption.CREATE_NEW), IO_BUFFER_BYTES)) {
            byte[] buffer = new byte[IO_BUFFER_BYTES];
            int copied;
            while ((copied = input.read(buffer)) != -1) {
                size += copied;
                require(size <= limitBytes, HttpStatus.UNPROCESSABLE_ENTITY, "Dung lượng tệp vượt giới hạn.");
                output.write(buffer, 0, copied);
            }
        }
        require(size > 0, HttpStatus.UNPROCESSABLE_ENTITY, "Tệp trống.");
        return new StoredTemp(temp, size, HexFormat.of().formatHex(digest.digest()));
    }

    Path moveToPermanent(Path temp, String fileId) throws IOException {
        Path destination = permanentPath(fileId);
        Files.move(temp, destination);
        return destination;
    }

    Path resolveExistingFile(String storageKey) {
        Path path = root.resolve(storageKey).normalize();
        return path.getParent().equals(root) && Files.isRegularFile(path) ? path : null;
    }

    Path resolveInRoot(String storageKey) {
        Path path = root.resolve(storageKey).normalize();
        return path.getParent().equals(root) ? path : null;
    }

    void deleteQuietly(Path path) {
        if (path == null) return;
        try {
            Files.deleteIfExists(path);
        } catch (IOException error) {
            LoggerFactory.getLogger(LocalFileStorageAdapter.class)
                    .warn("Không thể dọn tệp {}", path.getFileName(), error);
        }
    }
}
