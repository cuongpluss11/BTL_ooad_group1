package vn.edu.vnu.uet.nckh.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import vn.edu.vnu.uet.nckh.api.dto.TopicDetailDTO.GuidanceFileDTO;
import vn.edu.vnu.uet.nckh.service.ResearchWorkspaceManager.Workspace;
import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

public record WorkspaceDTO(
    WorkspaceTopicDTO topic,
    boolean supervisor,
    boolean submissionsOpen,
    List<String> members,
    List<GuidanceFileDTO> materials,
    List<NotificationDTO> announcements,
    List<ProgressReportDTO> reports
) {
    public record WorkspaceTopicDTO(
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("topic_code") String topicCode,
        String title,
        @JsonProperty("research_area") String researchArea,
        @JsonProperty("description_and_objectives") String descriptionAndObjectives,
        @JsonProperty("expected_products") String expectedProducts,
        String status,
        @JsonProperty("is_core_locked") Boolean coreLocked,
        @JsonProperty("period_id") String periodId,
        @JsonProperty("period_name") String periodName,
        @JsonProperty("report_deadline") LocalDateTime reportDeadline,
        @JsonProperty("defense_date") LocalDateTime defenseDate,
        @JsonProperty("supervisor_name") String supervisorName,
        @JsonProperty("supervisor_id") String supervisorId
    ) {
        public static WorkspaceTopicDTO from(Map<String, Object> row) {
            return new WorkspaceTopicDTO(
                str(row, "topic_id"), str(row, "topic_code"), str(row, "title"), str(row, "research_area"),
                str(row, "description_and_objectives"), str(row, "expected_products"), str(row, "status"),
                bool(row, "is_core_locked"), str(row, "period_id"), str(row, "period_name"),
                time(row, "report_deadline"), time(row, "defense_date"),
                str(row, "supervisor_name"), str(row, "supervisor_id")
            );
        }
    }

    public static WorkspaceDTO from(Workspace workspace) {
        return new WorkspaceDTO(
            WorkspaceTopicDTO.from(workspace.topic()),
            workspace.supervisor(),
            workspace.submissionsOpen(),
            workspace.members(),
            workspace.materials().stream().map(GuidanceFileDTO::from).toList(),
            workspace.announcements().stream().map(NotificationDTO::from).toList(),
            workspace.reports().stream().map(ProgressReportDTO::from).toList()
        );
    }
}
