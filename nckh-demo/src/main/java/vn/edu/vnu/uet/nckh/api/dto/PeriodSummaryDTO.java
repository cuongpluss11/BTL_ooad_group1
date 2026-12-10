package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Map;

public record PeriodSummaryDTO(
        ResearchPeriodDTO period,
        @JsonProperty("total_topics") Integer totalTopics,
        @JsonProperty("pending_topics") Integer pendingTopics,
        @JsonProperty("approved_topics") Integer approvedTopics,
        @JsonProperty("in_progress_topics") Integer inProgressTopics,
        @JsonProperty("under_evaluation_topics") Integer underEvaluationTopics,
        @JsonProperty("evaluated_topics") Integer evaluatedTopics,
        @JsonProperty("under_appeal_topics") Integer underAppealTopics,
        @JsonProperty("rejected_topics") Integer rejectedTopics,
        @JsonProperty("average_defense_score") BigDecimal averageDefenseScore,
        @JsonProperty("active_students") Integer activeStudents,
        @JsonProperty("submitted_reports") Integer submittedReports,
        @JsonProperty("open_appeals") Integer openAppeals,
        @JsonProperty("can_summarize") boolean canSummarize) {
    @SuppressWarnings("unchecked")
    public static PeriodSummaryDTO from(Map<String, Object> data) {
        return new PeriodSummaryDTO(
                ResearchPeriodDTO.from((Map<String, Object>) data.get("period")),
                integer(data, "total_topics"),
                integer(data, "pending_topics"),
                integer(data, "approved_topics"),
                integer(data, "in_progress_topics"),
                integer(data, "under_evaluation_topics"),
                integer(data, "evaluated_topics"),
                integer(data, "under_appeal_topics"),
                integer(data, "rejected_topics"),
                decimal(data, "average_defense_score"),
                integer(data, "active_students"),
                integer(data, "submitted_reports"),
                integer(data, "open_appeals"),
                Boolean.TRUE.equals(bool(data, "can_summarize")));
    }
}
