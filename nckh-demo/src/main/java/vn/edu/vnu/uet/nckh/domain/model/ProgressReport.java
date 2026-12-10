package vn.edu.vnu.uet.nckh.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.ReportStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ReportTypeEnum;

public record ProgressReport(
        String reportId,
        String topicId,
        String submittedBy,
        ReportTypeEnum reportType,
        int phaseNumber,
        String progressNote,
        String attachmentFileId,
        LocalDateTime submittedAt,
        String lecturerComment,
        BigDecimal processScore,
        ReportStatusEnum submissionStatus,
        int versionNo) {
    public ProgressReport markSubmitted(LocalDateTime now, LocalDateTime deadline) {
        ReportStatusEnum timing = now.isAfter(deadline) ? ReportStatusEnum.LATE : ReportStatusEnum.ON_TIME;
        return new ProgressReport(
                reportId,
                topicId,
                submittedBy,
                reportType,
                phaseNumber,
                progressNote,
                attachmentFileId,
                now,
                lecturerComment,
                processScore,
                timing,
                versionNo);
    }
}
