package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RegistrationDTO(
        @JsonProperty("registration_id") String registrationId,
        String status,
        @JsonProperty("registered_at") LocalDateTime registeredAt,
        @JsonProperty("rejection_or_cancel_reason") String rejectionOrCancelReason,
        @JsonProperty("exception_reason") String exceptionReason,
        @JsonProperty("review_note") String reviewNote,
        @JsonProperty("profile_snapshot_json") String profileSnapshotJson,
        @JsonProperty("student_id") String studentId,
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("topic_code") String topicCode,
        String title,
        @JsonProperty("full_name") String fullName) {
    public record ReceiptDTO(String registrationId, String status) {
        public static ReceiptDTO from(Map<String, Object> row) {
            return new ReceiptDTO(str(row, "registrationId"), str(row, "status"));
        }
    }

    public static RegistrationDTO from(Map<String, Object> row) {
        return new RegistrationDTO(
                str(row, "registration_id"),
                str(row, "status"),
                time(row, "registered_at"),
                str(row, "rejection_or_cancel_reason"),
                str(row, "exception_reason"),
                str(row, "review_note"),
                str(row, "profile_snapshot_json"),
                str(row, "student_id"),
                str(row, "topic_id"),
                str(row, "topic_code"),
                str(row, "title"),
                str(row, "full_name"));
    }
}
