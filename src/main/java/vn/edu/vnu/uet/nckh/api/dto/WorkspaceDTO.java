package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import vn.edu.vnu.uet.nckh.api.dto.TopicDetailDTO.GuidanceFileDTO;
import vn.edu.vnu.uet.nckh.service.ResearchWorkspaceManager.Workspace;

public record WorkspaceDTO(
        WorkspaceTopicDTO topic,
        boolean supervisor,
        boolean submissionsOpen,
        List<String> members,
        List<MemberProfileDTO> memberProfiles,
        boolean canUnassignMembers,
        List<GuidanceFileDTO> materials,
        List<NotificationDTO> announcements,
        List<ProgressReportDTO> reports,
        boolean reportAssignmentsOpen,
        List<ReportAssignmentDTO> reportAssignments) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record MemberProfileDTO(
            @JsonProperty("student_id") String studentId,
            @JsonProperty("full_name") String fullName,
            @JsonProperty("student_code") String studentCode,
            @JsonProperty("class_name") String className,
            @JsonProperty("academic_year") String academicYear,
            String email,
            BigDecimal gpa,
            BigDecimal cpa,
            @JsonProperty("phone_number") String phoneNumber,
            @JsonProperty("skills_json") String skillsJson,
            @JsonProperty("research_interests_json") String researchInterestsJson,
            String experiences,
            @JsonProperty("cv_file_id") String cvFileId,
            @JsonProperty("registration_id") String registrationId) {
        public static MemberProfileDTO from(Map<String, Object> row, boolean includePrivateAcademicFields) {
            return new MemberProfileDTO(
                    str(row, "student_id"),
                    str(row, "full_name"),
                    str(row, "student_code"),
                    str(row, "class_name"),
                    str(row, "academic_year"),
                    str(row, "email"),
                    includePrivateAcademicFields ? decimal(row, "gpa") : null,
                    includePrivateAcademicFields ? decimal(row, "cpa") : null,
                    includePrivateAcademicFields ? str(row, "phone_number") : null,
                    includePrivateAcademicFields ? str(row, "skills_json") : null,
                    includePrivateAcademicFields ? str(row, "research_interests_json") : null,
                    includePrivateAcademicFields ? str(row, "experiences") : null,
                    includePrivateAcademicFields ? str(row, "cv_file_id") : null,
                    includePrivateAcademicFields ? str(row, "registration_id") : null);
        }
    }

    public record MessageAttachmentDTO(String name, String contentType, long sizeBytes) {}

    public record MessageDTO(
            long id,
            String senderId,
            String senderName,
            String body,
            LocalDateTime sentAt,
            @JsonInclude(JsonInclude.Include.NON_NULL) MessageAttachmentDTO attachment) {
        public static MessageDTO from(Map<String, Object> row) {
            String name = str(row, "original_file_name");
            var attachment = name == null
                    ? null
                    : new MessageAttachmentDTO(name, str(row, "content_type"), longVal(row, "size_bytes"));
            return new MessageDTO(
                    longVal(row, "message_id"),
                    str(row, "sender_id"),
                    str(row, "sender_name"),
                    str(row, "body"),
                    time(row, "sent_at"),
                    attachment);
        }
    }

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
            @JsonProperty("result_publish_date") LocalDateTime resultPublishDate,
            @JsonProperty("supervisor_name") String supervisorName,
            @JsonProperty("supervisor_id") String supervisorId) {
        public static WorkspaceTopicDTO from(Map<String, Object> row) {
            return new WorkspaceTopicDTO(
                    str(row, "topic_id"),
                    str(row, "topic_code"),
                    str(row, "title"),
                    str(row, "research_area"),
                    str(row, "description_and_objectives"),
                    str(row, "expected_products"),
                    str(row, "status"),
                    bool(row, "is_core_locked"),
                    str(row, "period_id"),
                    str(row, "period_name"),
                    time(row, "report_deadline"),
                    time(row, "defense_date"),
                    time(row, "result_publish_date"),
                    str(row, "supervisor_name"),
                    str(row, "supervisor_id"));
        }
    }

    public static WorkspaceDTO from(Workspace workspace) {
        var submissions = workspace.assignmentSubmissions().stream()
                .collect(Collectors.groupingBy(
                        row -> str(row, "assignment_id"),
                        Collectors.mapping(ReportAssignmentDTO.Submission::from, Collectors.toList())));
        return new WorkspaceDTO(
                WorkspaceTopicDTO.from(workspace.topic()),
                workspace.supervisor(),
                workspace.submissionsOpen(),
                workspace.members(),
                workspace.memberProfiles().stream()
                        .map(row -> MemberProfileDTO.from(row, workspace.supervisor()))
                        .toList(),
                workspace.canUnassignMembers(),
                workspace.materials().stream().map(GuidanceFileDTO::from).toList(),
                workspace.announcements().stream().map(NotificationDTO::from).toList(),
                workspace.reports().stream().map(ProgressReportDTO::from).toList(),
                workspace.reportAssignmentsOpen(),
                workspace.reportAssignments().stream()
                        .map(row -> ReportAssignmentDTO.from(
                                row, submissions.getOrDefault(str(row, "assignment_id"), List.of())))
                        .toList());
    }
}
