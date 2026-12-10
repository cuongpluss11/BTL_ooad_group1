package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record EvaluationRecordDTO(
        @JsonProperty("assignment_id") String assignmentId,
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("defense_room_or_link") String defenseRoomOrLink,
        @JsonProperty("defense_time") LocalDateTime defenseTime,
        @JsonProperty("session_order") Integer sessionOrder,
        @JsonProperty("topic_code") String topicCode,
        String title,
        String status,
        BigDecimal score,
        String comment,
        Long version,
        @JsonProperty("defense_date") LocalDateTime defenseDate,
        @JsonProperty("result_publish_date") LocalDateTime resultPublishDate) {
    public record ReceiptDTO(String evaluationId, Long version, BigDecimal score, boolean completed) {
        public static ReceiptDTO from(Map<String, Object> row) {
            return new ReceiptDTO(
                    str(row, "evaluationId"),
                    longVal(row, "version"),
                    decimal(row, "score"),
                    Boolean.TRUE.equals(bool(row, "completed")));
        }
    }

    public static EvaluationRecordDTO from(Map<String, Object> row) {
        return new EvaluationRecordDTO(
                str(row, "assignment_id"),
                str(row, "topic_id"),
                str(row, "defense_room_or_link"),
                time(row, "defense_time"),
                integer(row, "session_order"),
                str(row, "topic_code"),
                str(row, "title"),
                str(row, "status"),
                decimal(row, "score"),
                str(row, "comment"),
                longVal(row, "version"),
                time(row, "defense_date"),
                time(row, "result_publish_date"));
    }
}
