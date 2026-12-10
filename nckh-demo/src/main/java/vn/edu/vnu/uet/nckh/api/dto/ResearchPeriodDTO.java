package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ResearchPeriodDTO(
        @JsonProperty("period_id") String periodId,
        @JsonProperty("period_name") String periodName,
        @JsonProperty("academic_year") String academicYear,
        @JsonProperty("proposal_start_date") LocalDateTime proposalStartDate,
        @JsonProperty("proposal_end_date") LocalDateTime proposalEndDate,
        @JsonProperty("approval_end_date") LocalDateTime approvalEndDate,
        @JsonProperty("registration_start_date") LocalDateTime registrationStartDate,
        @JsonProperty("registration_end_date") LocalDateTime registrationEndDate,
        @JsonProperty("report_deadline") LocalDateTime reportDeadline,
        @JsonProperty("defense_date") LocalDateTime defenseDate,
        @JsonProperty("result_publish_date") LocalDateTime resultPublishDate,
        String status,
        @JsonProperty("schedule_version") Long scheduleVersion,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("registration_shifts")
                List<ShiftScheduleEntry> registrationShifts) {
    public record ShiftScheduleEntry(
            @JsonProperty("shift_id") String shiftId,
            @JsonProperty("shift_name") String shiftName,
            @JsonProperty("open_time") LocalDateTime openTime,
            @JsonProperty("close_time") LocalDateTime closeTime,
            String status) {
        public static ShiftScheduleEntry from(Map<String, Object> row) {
            return new ShiftScheduleEntry(
                    str(row, "shift_id"),
                    str(row, "shift_name"),
                    time(row, "open_time"),
                    time(row, "close_time"),
                    str(row, "status"));
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CandidateTopicDTO(
            @JsonProperty("topic_id") String topicId,
            @JsonProperty("topic_code") String topicCode,
            String title,
            @JsonProperty("supervisor_id") String supervisorId,
            @JsonProperty("defense_date") LocalDateTime defenseDate,
            @JsonProperty("result_publish_date") LocalDateTime resultPublishDate,
            @JsonProperty("appeal_id") String appealId) {
        public static CandidateTopicDTO from(Map<String, Object> row) {
            return new CandidateTopicDTO(
                    str(row, "topic_id"),
                    str(row, "topic_code"),
                    str(row, "title"),
                    str(row, "supervisor_id"),
                    time(row, "defense_date"),
                    time(row, "result_publish_date"),
                    str(row, "appeal_id"));
        }
    }

    public record CouncilMemberDTO(
            @JsonProperty("account_id") String accountId, @JsonProperty("full_name") String fullName) {
        public static CouncilMemberDTO from(Map<String, Object> row) {
            return new CouncilMemberDTO(str(row, "account_id"), str(row, "full_name"));
        }
    }

    public record CouncilCandidatesDTO(List<CandidateTopicDTO> topics, List<CouncilMemberDTO> members) {
        @SuppressWarnings("unchecked")
        public static CouncilCandidatesDTO from(Map<String, Object> data) {
            var topics = ((List<Map<String, Object>>) data.get("topics"))
                    .stream().map(CandidateTopicDTO::from).toList();
            var members = ((List<Map<String, Object>>) data.get("members"))
                    .stream().map(CouncilMemberDTO::from).toList();
            return new CouncilCandidatesDTO(topics, members);
        }
    }

    public static ResearchPeriodDTO from(Map<String, Object> row) {
        return from(row, null);
    }

    public static ResearchPeriodDTO from(Map<String, Object> row, List<ShiftScheduleEntry> registrationShifts) {
        return new ResearchPeriodDTO(
                str(row, "period_id"),
                str(row, "period_name"),
                str(row, "academic_year"),
                time(row, "proposal_start_date"),
                time(row, "proposal_end_date"),
                time(row, "approval_end_date"),
                time(row, "registration_start_date"),
                time(row, "registration_end_date"),
                time(row, "report_deadline"),
                time(row, "defense_date"),
                time(row, "result_publish_date"),
                str(row, "status"),
                longVal(row, "schedule_version"),
                registrationShifts);
    }
}
