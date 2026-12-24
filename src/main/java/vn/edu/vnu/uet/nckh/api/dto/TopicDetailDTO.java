package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record TopicDetailDTO(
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
        @JsonProperty("is_registration_open") Boolean registrationOpen,
        @JsonProperty("guidance_files") List<GuidanceFileDTO> guidanceFiles,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("final_defense_score") BigDecimal finalDefenseScore) {
    public record GuidanceFileDTO(
            @JsonProperty("file_id") String fileId,
            @JsonProperty("original_file_name") String originalFileName,
            @JsonProperty("size_bytes") Long sizeBytes,
            @JsonProperty("uploaded_at") LocalDateTime uploadedAt,
            @JsonProperty("linked_entity_type") String linkedEntityType) {
        public static GuidanceFileDTO from(Map<String, Object> row) {
            return new GuidanceFileDTO(
                    str(row, "file_id"),
                    str(row, "original_file_name"),
                    longVal(row, "size_bytes"),
                    time(row, "uploaded_at"),
                    str(row, "linked_entity_type"));
        }
    }

    @SuppressWarnings("unchecked")
    public static TopicDetailDTO from(Map<String, Object> row) {
        var rawFiles = (List<Map<String, Object>>) row.get("guidance_files");
        var files = rawFiles == null
                ? List.<GuidanceFileDTO>of()
                : rawFiles.stream().map(GuidanceFileDTO::from).toList();
        BigDecimal score = row.containsKey("final_defense_score") ? decimal(row, "final_defense_score") : null;
        return new TopicDetailDTO(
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
                bool(row, "is_registration_open"),
                files,
                score);
    }
}
