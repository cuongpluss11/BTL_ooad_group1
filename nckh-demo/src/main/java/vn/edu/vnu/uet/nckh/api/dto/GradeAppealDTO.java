package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GradeAppealDTO(
        @JsonProperty("appeal_id") String appealId,
        @JsonProperty("topic_id") String topicId,
        String status,
        @JsonProperty("appeal_reason") String appealReason,
        @JsonProperty("created_at") LocalDateTime createdAt,
        @JsonProperty("resolved_at") LocalDateTime resolvedAt,
        @JsonProperty("old_score") BigDecimal oldScore,
        @JsonProperty("new_appeal_score") BigDecimal newAppealScore,
        @JsonProperty("council_resolution_comment") String councilResolutionComment,
        @JsonProperty("evidence_file_id") String evidenceFileId,
        String title,
        @JsonProperty("topic_code") String topicCode,
        BigDecimal score,
        String comment,
        Long version) {
    public record ResolutionDTO(String evaluationId, Long version, boolean completed) {
        public static ResolutionDTO from(Map<String, Object> row) {
            return new ResolutionDTO(
                    str(row, "evaluationId"), longVal(row, "version"), Boolean.TRUE.equals(bool(row, "completed")));
        }
    }

    public static GradeAppealDTO from(Map<String, Object> row) {
        return new GradeAppealDTO(
                str(row, "appeal_id"),
                str(row, "topic_id"),
                str(row, "status"),
                str(row, "appeal_reason"),
                time(row, "created_at"),
                time(row, "resolved_at"),
                decimal(row, "old_score"),
                decimal(row, "new_appeal_score"),
                str(row, "council_resolution_comment"),
                str(row, "evidence_file_id"),
                str(row, "title"),
                str(row, "topic_code"),
                decimal(row, "score"),
                str(row, "comment"),
                longVal(row, "version"));
    }
}
