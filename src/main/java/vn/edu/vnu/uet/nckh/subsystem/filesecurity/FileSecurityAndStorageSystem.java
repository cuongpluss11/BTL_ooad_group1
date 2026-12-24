package vn.edu.vnu.uet.nckh.subsystem.filesecurity;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.io.IOException;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.persistence.AttachmentDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AttachmentType;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.FileData;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem;

@Component
class FileSecurityAndStorageSystem implements IFileSecurityAndStorageSystem {
    private final AttachmentDB attachments;
    private final FileValidationPolicy policy;
    private final ClamAvScanClient scanner;
    private final LocalFileStorageAdapter storage;
    private final MalwareAlert alert;
    private final IAuditLogSystem audit;

    FileSecurityAndStorageSystem(
            AttachmentDB attachments,
            FileValidationPolicy policy,
            ClamAvScanClient scanner,
            LocalFileStorageAdapter storage,
            MalwareAlert alert,
            IAuditLogSystem audit) {
        this.attachments = attachments;
        this.policy = policy;
        this.scanner = scanner;
        this.storage = storage;
        this.alert = alert;
        this.audit = audit;
    }

    @Override
    public String uploadSecureAttachment(
            String owner, String entityType, String entityId, AttachmentType type, FileData file) {
        String name = policy.validateFileName(file.fileName());
        String extension = policy.extractExtension(name);
        long limit = policy.maxBytesFor(type);
        policy.validatePreScan(extension, file.sizeBytes(), limit, type);

        String fileId = id();
        Path temp = storage.tempPath(fileId);
        Path destination = storage.permanentPath(fileId);
        boolean registered = false;
        try {
            var stored = storage.writeTempWithDigest(fileId, file.content(), limit);
            try {
                if (scanner.infected(stored.tempPath(), stored.sha256())) {
                    alert.rejected(owner, entityId, type.name());
                    throw new ResponseStatusException(
                            HttpStatus.UNPROCESSABLE_ENTITY, "Tệp bị chặn vì phát hiện mã độc.");
                }
            } catch (IOException error) {
                alert.scannerUnavailable(owner, entityId, type.name());
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Dịch vụ quét tệp chưa sẵn sàng. Tệp đã bị từ chối.");
            }
            String contentType = policy.validatePostScanAndDetectContentType(stored.tempPath(), extension, type);
            storage.moveToPermanent(stored.tempPath(), fileId);
            attachments.saveMetadata(
                    fileId,
                    owner,
                    entityType,
                    entityId,
                    type.name(),
                    name,
                    fileId,
                    stored.sizeBytes(),
                    contentType,
                    stored.sha256());
            audit.record(
                    owner,
                    "FILE_UPLOADED",
                    "AttachmentMetadata",
                    fileId,
                    Map.of(
                            "entityType",
                            entityType,
                            "entityId",
                            entityId,
                            "attachmentType",
                            type.name(),
                            "sizeBytes",
                            stored.sizeBytes()));
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) storage.deleteQuietly(destination);
                }
            });
            registered = true;
            return fileId;
        } catch (IOException | NoSuchAlgorithmException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Không thể lưu tệp.");
        } finally {
            storage.deleteQuietly(temp);
            if (!registered) storage.deleteQuietly(destination);
        }
    }

    @Override
    public Download retrieveAttachment(String entityType, String entityId, String fileId) {
        Map<String, Object> stored = attachments.findAvailableByIdAndEntity(fileId, entityType, entityId);
        Path path = storage.resolveExistingFile(str(stored, "storage_key"));
        if (path == null) {
            attachments.markUnavailable(fileId);
            var auth = SecurityContextHolder.getContext().getAuthentication();
            String actorId = auth != null && auth.getPrincipal() instanceof PrincipalAccount p ? p.id() : null;
            audit.rejected(
                    actorId,
                    null,
                    "FILE_MISSING_AFTER_RESTORE",
                    "AttachmentMetadata",
                    fileId,
                    Map.of("entityType", entityType, "entityId", entityId));
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tệp.");
        }
        return new Download(
                str(stored, "original_file_name"), str(stored, "content_type"), new FileSystemResource(path));
    }

    @Override
    public DocumentPreview previewChatDocument(Download file) {
        return AttachmentDocumentPreview.read(file);
    }

    @Override
    public void deleteAttachment(String entityType, String entityId, String fileId) {
        require(
                attachments.markDeleted(fileId, entityType, entityId),
                HttpStatus.NOT_FOUND,
                "Không tìm thấy tài liệu.");
        Path destination = storage.resolveInRoot(fileId);
        if (destination != null) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    storage.deleteQuietly(destination);
                }
            });
        }
    }
}
