package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.AttachmentTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ScanStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.StorageStatusEnum;

public record AttachmentMetadata(
        String fileId,
        String ownerAccountId,
        String linkedEntityType,
        String linkedEntityId,
        AttachmentTypeEnum attachmentType,
        String originalFileName,
        String storageKey,
        long sizeBytes,
        String contentType,
        String sha256Checksum,
        ScanStatusEnum scanStatus,
        StorageStatusEnum storageStatus,
        LocalDateTime uploadedAt) {
    public AttachmentMetadata markUnavailable() {
        return new AttachmentMetadata(
                fileId,
                ownerAccountId,
                linkedEntityType,
                linkedEntityId,
                attachmentType,
                originalFileName,
                storageKey,
                sizeBytes,
                contentType,
                sha256Checksum,
                scanStatus,
                StorageStatusEnum.UNAVAILABLE,
                uploadedAt);
    }

    public boolean isDownloadable() {
        return scanStatus == ScanStatusEnum.CLEAN && storageStatus == StorageStatusEnum.AVAILABLE;
    }
}
