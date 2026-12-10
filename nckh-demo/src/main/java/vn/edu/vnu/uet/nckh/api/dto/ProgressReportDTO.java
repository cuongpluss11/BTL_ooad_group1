package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record ProgressReportDTO(
        @JsonProperty("report_id") String reportId,
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("report_type") String reportType,
        @JsonProperty("phase_number") Integer phaseNumber,
        @JsonProperty("progress_note") String progressNote,
        @JsonProperty("attachment_file_id") String attachmentFileId,
        @JsonProperty("submitted_at") LocalDateTime submittedAt,
        @JsonProperty("lecturer_comment") String lecturerComment,
        @JsonProperty("process_score") BigDecimal processScore,
        @JsonProperty("submission_status") String submissionStatus,
        @JsonProperty("version_no") Integer versionNo,
        String title,
        @JsonProperty("submitted_name") String submittedName,
        @JsonProperty("report_deadline") LocalDateTime reportDeadline) {
    public record StudentGroupDTO(
            @JsonProperty("topic_id") String topicId,
            @JsonProperty("topic_code") String topicCode,
            String title,
            String status,
            @JsonProperty("supervisor_id") String supervisorId,
            @JsonProperty("supervisor_name") String supervisorName,
            @JsonProperty("report_deadline") LocalDateTime reportDeadline,
            @JsonProperty("defense_date") LocalDateTime defenseDate,
            @JsonProperty("period_id") String periodId) {
        public static StudentGroupDTO from(Map<String, Object> row) {
            return new StudentGroupDTO(
                    str(row, "topic_id"),
                    str(row, "topic_code"),
                    str(row, "title"),
                    str(row, "status"),
                    str(row, "supervisor_id"),
                    str(row, "supervisor_name"),
                    time(row, "report_deadline"),
                    time(row, "defense_date"),
                    str(row, "period_id"));
        }
    }

    public record DefenseReportDTO(
            @JsonProperty("report_id") String reportId,
            @JsonProperty("attachment_file_id") String attachmentFileId,
            @JsonProperty("submitted_at") LocalDateTime submittedAt,
            @JsonProperty("original_file_name") String originalFileName) {
        public static DefenseReportDTO from(Map<String, Object> row) {
            return new DefenseReportDTO(
                    str(row, "report_id"),
                    str(row, "attachment_file_id"),
                    time(row, "submitted_at"),
                    str(row, "original_file_name"));
        }
    }

    public static ProgressReportDTO from(Map<String, Object> row) {
        return new ProgressReportDTO(
                str(row, "report_id"),
                str(row, "topic_id"),
                str(row, "report_type"),
                integer(row, "phase_number"),
                str(row, "progress_note"),
                str(row, "attachment_file_id"),
                time(row, "submitted_at"),
                str(row, "lecturer_comment"),
                decimal(row, "process_score"),
                str(row, "submission_status"),
                integer(row, "version_no"),
                str(row, "title"),
                str(row, "submitted_name"),
                time(row, "report_deadline"));
    }
}
