package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.AttachmentDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Component
public class FileSecurityAndStorageSystem implements IFileSecurityAndStorageSystem {
    private final AttachmentDB attachments;
    private final AdminDB admin;
    private final ClamAvScanner scanner;
    private final MalwareAlert alert;
    private final Path root;

    FileSecurityAndStorageSystem(AttachmentDB attachments, AdminDB admin, ClamAvScanner scanner, MalwareAlert alert,
                                @Value("${nckh.storage}") String root) {
        this.attachments = attachments;
        this.admin = admin;
        this.scanner = scanner;
        this.alert = alert;
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    @Override public String store(String owner, String entityType, String entity, Purpose purpose, Upload upload) {
        String name = text(upload.name(), 255, "Tên tệp");
        require(!name.contains("/") && !name.contains("\\") && name.chars().noneMatch(Character::isISOControl),
            HttpStatus.UNPROCESSABLE_ENTITY,"Tên tệp không hợp lệ.");
        long limit = limit(purpose);
        require(upload.size() > 0 && upload.size() <= limit,HttpStatus.UNPROCESSABLE_ENTITY,
            "Dung lượng tệp phải lớn hơn 0 và không vượt quá " + (limit / (1024 * 1024)) + " MB.");
        var extension = name.substring(name.lastIndexOf('.')+1).toLowerCase(Locale.ROOT);
        var allowed = switch (purpose) {
            case CV -> Set.of("pdf","png","jpg","jpeg");
            case PROGRESS_REPORT -> Set.of("pdf","docx","rar","zip");
            case GUIDANCE_DOC -> Set.of("pdf","docx","pptx","rar","zip");
            case APPEAL_EVIDENCE -> Set.of("pdf","docx","zip");
        };
        // Raw text EICAR reaches the scanner before regular format validation.
        require(allowed.contains(extension) || "txt".equals(extension),
            HttpStatus.UNPROCESSABLE_ENTITY,"Định dạng tệp không phù hợp với loại tài liệu.");
        String fileId = id();
        Path temp = root.resolve(fileId + ".upload");
        Path destination = root.resolve(fileId);
        boolean registered = false;
        try {
            Files.createDirectories(root);
            var digest = MessageDigest.getInstance("SHA-256");
            long size;
            try (var input = new DigestInputStream(upload.input(),digest);
                 var output = Files.newOutputStream(temp, java.nio.file.StandardOpenOption.CREATE_NEW)) {
                size = 0;
                byte[] buffer = new byte[32768];
                int copied;
                while ((copied = input.read(buffer)) != -1) {
                    size += copied;
                    require(size <= limit,HttpStatus.UNPROCESSABLE_ENTITY,"Dung lượng tệp vượt giới hạn.");
                    output.write(buffer,0,copied);
                }
            }
            require(size>0,HttpStatus.UNPROCESSABLE_ENTITY,"Tệp trống.");
            String sha = HexFormat.of().formatHex(digest.digest());
            try {
                if (scanner.infected(temp,sha)) {
                    alert.rejected(owner,entity,purpose.name());
                    throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Tệp bị chặn vì phát hiện mã độc.");
                }
            } catch (IOException error) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Dịch vụ quét tệp chưa sẵn sàng. Tệp đã bị từ chối.");
            }
            require(allowed.contains(extension),HttpStatus.UNPROCESSABLE_ENTITY,"Định dạng tệp không phù hợp với loại tài liệu.");
            String type = detect(temp,extension);
            Files.move(temp,destination);
            attachments.run("""
                INSERT INTO attachment_metadata(file_id,owner_account_id,linked_entity_type,linked_entity_id,attachment_type,
                 original_file_name,storage_key,size_bytes,content_type,sha256_checksum,scan_status)
                VALUES(?,?,?,?,?,?,?,?,?,?,'CLEAN')
                """,fileId,owner,entityType,entity,purpose.name(),name,fileId,size,type,sha);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) delete(destination);
                }
            });
            registered = true;
            return fileId;
        } catch (IOException | NoSuchAlgorithmException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Không thể lưu tệp.");
        } finally {
            delete(temp);
            if (!registered) delete(destination);
        }
    }

    private long limit(Purpose purpose) {
        var row = admin.optional("SELECT config_value FROM system_configs WHERE config_key=?", "max_upload_mb."+purpose.name());
        return row == null ? purpose.maxBytes() : Math.min(purpose.maxBytes(),Long.parseLong(row.get("config_value").toString())*1024*1024);
    }

    private static String detect(Path path, String extension) throws IOException {
        byte[] header;
        try (var input = Files.newInputStream(path)) { header = input.readNBytes(8); }
        String prefix = HexFormat.of().formatHex(header);
        String type = switch (extension) {
            case "pdf" -> prefix.startsWith("255044462d") ? "application/pdf" : null;
            case "png" -> prefix.startsWith("89504e470d0a1a0a") ? "image/png" : null;
            case "jpg","jpeg" -> prefix.startsWith("ffd8ff") ? "image/jpeg" : null;
            case "docx","pptx","zip" -> {
                if (!prefix.startsWith("504b0304")) yield null;
                try (var zip = new java.util.zip.ZipFile(path.toFile())) {
                    if ("zip".equals(extension)) yield zip.size()>0?"application/zip":null;
                    if (zip.getEntry("[Content_Types].xml")==null) yield null;
                    if ("docx".equals(extension) && zip.getEntry("word/document.xml")!=null)
                        yield "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                    if ("pptx".equals(extension) && zip.getEntry("ppt/presentation.xml")!=null)
                        yield "application/vnd.openxmlformats-officedocument.presentationml.presentation";
                    yield null;
                } catch (java.util.zip.ZipException ex) { yield null; }
            }
            case "rar" -> prefix.startsWith("526172211a0700") || prefix.startsWith("526172211a070100")
                ? "application/vnd.rar" : null;
            default -> null;
        };
        require(type != null,HttpStatus.UNPROCESSABLE_ENTITY,"Định dạng thực của tệp không khớp phần mở rộng.");
        return type;
    }

    @Override public Download load(String entityType, String entity, String fileId) {
        Map<String,Object> stored = attachments.one("""
            SELECT original_file_name,storage_key FROM attachment_metadata WHERE file_id=? AND linked_entity_type=?
            AND linked_entity_id=? AND scan_status='CLEAN' AND storage_status='AVAILABLE'
            """,fileId,entityType,entity);
        Path path = root.resolve(str(stored,"storage_key")).normalize();
        if (!path.getParent().equals(root) || !Files.isRegularFile(path)) {
            attachments.run("UPDATE attachment_metadata SET storage_status='UNAVAILABLE' WHERE file_id=?",fileId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy tệp.");
        }
        return new Download(str(stored,"original_file_name"),new FileSystemResource(path));
    }

    @Override public void remove(String entityType,String entity,String fileId) {
        require(attachments.run("""
            UPDATE attachment_metadata SET storage_status='DELETED' WHERE file_id=? AND linked_entity_type=?
            AND linked_entity_id=? AND storage_status='AVAILABLE'
            """,fileId,entityType,entity)==1,HttpStatus.NOT_FOUND,"Không tìm thấy tài liệu.");
        Path destination=root.resolve(fileId).normalize();
        if (destination.getParent().equals(root)) TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { delete(destination); }
        });
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 3600000, initialDelay = 120000)
    void reconcile() {
        if (!Files.isDirectory(root)) return;
        var cutoff = java.time.Instant.now().minus(java.time.Duration.ofHours(1));
        try (var entries = Files.list(root)) {
            for (var entry : entries.toList()) {
                String name = entry.getFileName().toString();
                if (!name.matches("[0-9a-f-]{36}(\\.upload)?") || !Files.getLastModifiedTime(entry).toInstant().isBefore(cutoff)) continue;
                if (name.endsWith(".upload") || attachments.count("""
                    SELECT COUNT(*) FROM attachment_metadata WHERE storage_key=? AND storage_status<>'DELETED'
                    """,name) == 0)
                    delete(entry);
            }
        } catch (IOException error) {
            LoggerFactory.getLogger(getClass()).warn("Không thể đối chiếu kho tệp",error);
        }
    }

    private static void delete(Path path) {
        try { Files.deleteIfExists(path); }
        catch (IOException error) { LoggerFactory.getLogger(FileSecurityAndStorageSystem.class).warn("Không thể dọn tệp {}",path.getFileName(),error); }
    }
}
