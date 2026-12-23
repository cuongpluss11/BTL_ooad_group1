package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TopicResultDTO(
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("topic_code") String topicCode,
        String title,
        @JsonProperty("period_name") String periodName,
        @JsonProperty("supervisor_name") String supervisorName,
        String status,
        @JsonProperty("result_publish_date") LocalDateTime resultPublishDate,
        boolean published,
        String message,
        @JsonProperty("final_defense_score") BigDecimal finalDefenseScore,
        @JsonProperty("process_reports") List<ProgressReportDTO> processReports,
        @JsonProperty("defense_evaluations") List<DefenseScoreItemDTO> defenseEvaluations,
        List<GradeAppealDTO> appeals) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record DefenseScoreItemDTO(
            @JsonProperty("evaluation_id") String evaluationId,
            @JsonProperty("evaluation_round") String evaluationRound,
            @JsonProperty("evaluator_name") String evaluatorName,
            BigDecimal score,
            String comment,
            @JsonProperty("evaluated_at") LocalDateTime evaluatedAt) {
        public static DefenseScoreItemDTO from(Map<String, Object> row) {
            return new DefenseScoreItemDTO(
                    str(row, "evaluation_id"),
                    str(row, "evaluation_round"),
                    str(row, "evaluator_name"),
                    decimal(row, "score"),
                    str(row, "comment"),
                    time(row, "evaluated_at"));
        }
    }

    public static TopicResultDTO from(
            Map<String, Object> topic,
            boolean published,
            String message,
            BigDecimal finalDefenseScore,
            List<Map<String, Object>> processReports,
            List<Map<String, Object>> defenseEvaluations,
            List<Map<String, Object>> appeals) {
        return new TopicResultDTO(
                str(topic, "topic_id"),
                str(topic, "topic_code"),
                str(topic, "title"),
                str(topic, "period_name"),
                str(topic, "supervisor_name"),
                str(topic, "status"),
                time(topic, "result_publish_date"),
                published,
                message,
                finalDefenseScore,
                processReports.stream().map(ProgressReportDTO::from).toList(),
                defenseEvaluations == null
                        ? null
                        : defenseEvaluations.stream()
                                .map(DefenseScoreItemDTO::from)
                                .toList(),
                appeals == null
                        ? null
                        : appeals.stream().map(GradeAppealDTO::from).toList());
    }
}
