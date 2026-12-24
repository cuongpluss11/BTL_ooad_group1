package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

public record CouncilAssignmentDTO(
        @JsonProperty("assignment_id") String assignmentId,
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("council_member_id") String memberId,
        @JsonProperty("council_type") String type,
        @JsonProperty("session_order") Integer sessionOrder,
        @JsonProperty("defense_room_or_link") String roomOrLink,
        @JsonProperty("defense_time") LocalDateTime defenseTime,
        @JsonProperty("appeal_id") String appealId) {
    public static CouncilAssignmentDTO from(Map<String, Object> row) {
        return new CouncilAssignmentDTO(
                str(row, "assignment_id"),
                str(row, "topic_id"),
                str(row, "council_member_id"),
                str(row, "council_type"),
                integer(row, "session_order"),
                str(row, "defense_room_or_link"),
                time(row, "defense_time"),
                str(row, "appeal_id"));
    }
}
