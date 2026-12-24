package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

public record ShiftDTO(
        @JsonProperty("shift_id") String shiftId,
        @JsonProperty("period_id") String periodId,
        @JsonProperty("shift_name") String shiftName,
        @JsonProperty("open_time") LocalDateTime openTime,
        @JsonProperty("close_time") LocalDateTime closeTime,
        @JsonProperty("min_student_quota") Integer minStudentQuota,
        String status,
        @JsonProperty("cancel_reason") String cancelReason,
        @JsonProperty("schedule_version") Long scheduleVersion,
        @JsonProperty("period_name") String periodName,
        @JsonProperty("topic_count") Integer topicCount) {
    public record EligibleTopicDTO(
            @JsonProperty("topic_id") String topicId,
            String title,
            @JsonProperty("topic_code") String topicCode,
            @JsonProperty("max_quota") Integer maxQuota,
            @JsonProperty("current_approved_students") Integer currentApprovedStudents) {
        public static EligibleTopicDTO from(Map<String, Object> row) {
            return new EligibleTopicDTO(
                    str(row, "topic_id"),
                    str(row, "title"),
                    str(row, "topic_code"),
                    integer(row, "max_quota"),
                    integer(row, "current_approved_students"));
        }
    }

    public static ShiftDTO from(Map<String, Object> row) {
        return new ShiftDTO(
                str(row, "shift_id"),
                str(row, "period_id"),
                str(row, "shift_name"),
                time(row, "open_time"),
                time(row, "close_time"),
                integer(row, "min_student_quota"),
                str(row, "status"),
                str(row, "cancel_reason"),
                longVal(row, "schedule_version"),
                str(row, "period_name"),
                integer(row, "topic_count"));
    }
}
