package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.ErrorReportStatusEnum;

public record SystemErrorReport(
        String reportId,
        String reporterAccountId,
        String handlerAdminId,
        String senderEmail,
        String title,
        String errorDescription,
        String attachmentFileId,
        String adminResolution,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt,
        ErrorReportStatusEnum status) {}
