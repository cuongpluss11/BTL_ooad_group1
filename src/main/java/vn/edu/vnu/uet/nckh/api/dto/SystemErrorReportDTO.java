package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

public record SystemErrorReportDTO(
        @JsonProperty("report_id") String reportId,
        @JsonProperty("reporter_account_id") String reporterAccountId,
        @JsonProperty("reporter_name") String reporterName,
        @JsonProperty("handler_admin_id") String handlerAdminId,
        @JsonProperty("handler_name") String handlerName,
        @JsonProperty("sender_email") String senderEmail,
        String title,
        @JsonProperty("error_description") String errorDescription,
        @JsonProperty("attachment_file_id") String attachmentFileId,
        @JsonProperty("admin_resolution") String adminResolution,
        @JsonProperty("rejection_reason") String rejectionReason,
        @JsonProperty("created_at") LocalDateTime createdAt,
        @JsonProperty("resolved_at") LocalDateTime resolvedAt,
        String status) {
    public static SystemErrorReportDTO from(Map<String, Object> row) {
        return new SystemErrorReportDTO(
                str(row, "report_id"),
                str(row, "reporter_account_id"),
                str(row, "reporter_name"),
                str(row, "handler_admin_id"),
                str(row, "handler_name"),
                str(row, "sender_email"),
                str(row, "title"),
                str(row, "error_description"),
                str(row, "attachment_file_id"),
                str(row, "admin_resolution"),
                str(row, "rejection_reason"),
                time(row, "created_at"),
                time(row, "resolved_at"),
                str(row, "status"));
    }
}
