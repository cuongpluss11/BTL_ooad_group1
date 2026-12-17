package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.optional;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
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

    public ProgressReport evaluate(BigDecimal score, String comment) {
        require(
                submissionStatus == ReportStatusEnum.ON_TIME
                        || submissionStatus == ReportStatusEnum.LATE
                        || submissionStatus == ReportStatusEnum.EVALUATED,
                HttpStatus.CONFLICT,
                "Chỉ chấm điểm được báo cáo đã nộp.");
        return new ProgressReport(
                reportId,
                topicId,
                submittedBy,
                reportType,
                phaseNumber,
                progressNote,
                attachmentFileId,
                submittedAt,
                optional(comment, 5000),
                Rules.score(score),
                ReportStatusEnum.EVALUATED,
                versionNo);
    }

    public ProgressReport markNotSubmitted() {
        return new ProgressReport(
                reportId,
                topicId,
                submittedBy,
                reportType,
                phaseNumber,
                progressNote,
                attachmentFileId,
                null,
                lecturerComment,
                processScore,
                ReportStatusEnum.NOT_SUBMITTED,
                versionNo);
    }
}
