package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AttachmentDB extends SqlStore {
    AttachmentDB(JdbcTemplate jdbc, ObjectMapper mapper) {
        super(jdbc, mapper);
    }

    public void saveMetadata(
            String fileId,
            String owner,
            String entityType,
            String entityId,
            String attachmentType,
            String originalFileName,
            String storageKey,
            long sizeBytes,
            String contentType,
            String sha256) {
        run(
                """
            INSERT INTO attachment_metadata(file_id,owner_account_id,linked_entity_type,linked_entity_id,attachment_type,
             original_file_name,storage_key,size_bytes,content_type,sha256_checksum,scan_status)
            VALUES(?,?,?,?,?,?,?,?,?,?,'CLEAN')
            """,
                fileId,
                owner,
                entityType,
                entityId,
                attachmentType,
                originalFileName,
                storageKey,
                sizeBytes,
                contentType,
                sha256);
    }

    public Map<String, Object> findAvailableByIdAndEntity(String fileId, String entityType, String entityId) {
        return one(
                """
            SELECT original_file_name,storage_key,content_type FROM attachment_metadata WHERE file_id=? AND linked_entity_type=?
            AND linked_entity_id=? AND scan_status='CLEAN' AND storage_status='AVAILABLE'
            """,
                fileId,
                entityType,
                entityId);
    }

    public List<Map<String, Object>> findAllAvailable() {
        return list(
                """
            SELECT file_id,storage_key,sha256_checksum FROM attachment_metadata WHERE storage_status='AVAILABLE'
            """);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markUnavailable(String fileId) {
        run(
                "UPDATE attachment_metadata SET storage_status='UNAVAILABLE' WHERE file_id=? AND storage_status='AVAILABLE'",
                fileId);
    }

    public boolean markDeleted(String fileId, String entityType, String entityId) {
        return run(
                        """
            UPDATE attachment_metadata SET storage_status='DELETED' WHERE file_id=? AND linked_entity_type=?
            AND linked_entity_id=? AND storage_status='AVAILABLE'
            """,
                        fileId,
                        entityType,
                        entityId)
                == 1;
    }

    public boolean existsNonDeletedByStorageKey(String storageKey) {
        return count(
                        "SELECT COUNT(*) FROM attachment_metadata WHERE storage_key=? AND storage_status<>'DELETED'",
                        storageKey)
                > 0;
    }

    public List<Map<String, Object>> findGuidanceFilesByTopic(String topicId, boolean includeWorkspace) {
        return list(
                """
            SELECT file_id,original_file_name,size_bytes,uploaded_at,linked_entity_type FROM attachment_metadata
            WHERE (linked_entity_type='TOPIC' OR (? AND linked_entity_type='RESEARCH_WORKSPACE'))
            AND linked_entity_id=? AND attachment_type='GUIDANCE_DOC'
            AND storage_status='AVAILABLE' AND scan_status='CLEAN' ORDER BY uploaded_at DESC,file_id
            """,
                includeWorkspace,
                topicId);
    }

    public String findGuidanceLinkType(String fileId, String topicId) {
        return one(
                        """
            SELECT linked_entity_type FROM attachment_metadata WHERE file_id=? AND linked_entity_id=?
            AND linked_entity_type IN ('TOPIC','RESEARCH_WORKSPACE') AND attachment_type='GUIDANCE_DOC'
            """,
                        fileId,
                        topicId)
                .get("linked_entity_type")
                .toString();
    }
}
