package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record TopicSummaryDTO(
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("topic_code") String topicCode,
        String title,
        @JsonProperty("research_area") String researchArea,
        @JsonProperty("description_and_objectives") String descriptionAndObjectives,
        @JsonProperty("selection_criteria") String selectionCriteria,
        @JsonProperty("minimum_gpa") BigDecimal minimumGpa,
        @JsonProperty("eligible_study_years") String eligibleStudyYears,
        @JsonProperty("expected_products") String expectedProducts,
        String status,
        @JsonProperty("is_core_locked") Boolean coreLocked,
        @JsonProperty("max_quota") Integer maxQuota,
        @JsonProperty("current_approved_students") Integer currentApprovedStudents,
        @JsonProperty("period_id") String periodId,
        @JsonProperty("period_name") String periodName,
        @JsonProperty("result_publish_date") LocalDateTime resultPublishDate,
        @JsonProperty("supervisor_id") String supervisorId,
        @JsonProperty("supervisor_name") String supervisorName,
        @JsonProperty("is_registration_open") Boolean registrationOpen) {
    public record PageDTO(List<TopicSummaryDTO> items, int page, int pageSize, int total) {}

    public static TopicSummaryDTO from(Map<String, Object> row) {
        return new TopicSummaryDTO(
                str(row, "topic_id"),
                str(row, "topic_code"),
                str(row, "title"),
                str(row, "research_area"),
                str(row, "description_and_objectives"),
                str(row, "selection_criteria"),
                decimal(row, "minimum_gpa"),
                str(row, "eligible_study_years"),
                str(row, "expected_products"),
                str(row, "status"),
                bool(row, "is_core_locked"),
                integer(row, "max_quota"),
                integer(row, "current_approved_students"),
                str(row, "period_id"),
                str(row, "period_name"),
                time(row, "result_publish_date"),
                str(row, "supervisor_id"),
                str(row, "supervisor_name"),
                bool(row, "is_registration_open"));
    }
}
