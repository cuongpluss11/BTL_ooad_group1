package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.Resource;

public interface IFileSecurityAndStorageSystem {
    enum Purpose {
        CV(5),
        PROGRESS_REPORT(50),
        GUIDANCE_DOC(50),
        APPEAL_EVIDENCE(50),
        ERROR_ATTACHMENT(10),
        CHAT_ATTACHMENT(10);
        private final int maxMb;

        Purpose(int maxMb) {
            this.maxMb = maxMb;
        }

        public long maxBytes() {
            return maxMb * 1024L * 1024;
        }

        public AttachmentType toAttachmentType() {
            return AttachmentType.valueOf(name());
        }
    }

    record Upload(String name, long size, InputStream input) {}

    record Download(String name, String contentType, Resource resource) {}

    record PreviewSection(Integer slideNumber, String text) {}

    record DocumentPreview(List<PreviewSection> sections, boolean truncated) {}

    String uploadSecureAttachment(String owner, String entityType, String entityId, AttachmentType type, FileData file);

    Download retrieveAttachment(String entityType, String entityId, String fileId);

    DocumentPreview previewChatDocument(Download file);

    void deleteAttachment(String entityType, String entityId, String fileId);

    default String store(String owner, String entityType, String entity, Purpose purpose, Upload upload) {
        return uploadSecureAttachment(
                owner,
                entityType,
                entity,
                purpose.toAttachmentType(),
                new FileData(upload.name(), upload.size(), upload.input()));
    }

    default Download load(String entityType, String entity, String fileId) {
        return retrieveAttachment(entityType, entity, fileId);
    }

    default void remove(String entityType, String entity, String fileId) {
        deleteAttachment(entityType, entity, fileId);
    }
}
