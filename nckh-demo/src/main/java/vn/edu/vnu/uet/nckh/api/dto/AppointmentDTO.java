package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import vn.edu.vnu.uet.nckh.api.dto.Actions.ScheduleSlot;

public record AppointmentDTO(
        @JsonProperty("appointment_id") String appointmentId,
        @JsonProperty("topic_id") String topicId,
        @JsonProperty("student_id") String studentId,
        @JsonProperty("lecturer_id") String lecturerId,
        @JsonProperty("start_time") LocalDateTime startTime,
        @JsonProperty("end_time") LocalDateTime endTime,
        @JsonProperty("meeting_mode") String meetingMode,
        @JsonProperty("location_or_meeting_link") String locationOrMeetingLink,
        @JsonProperty("discussion_content") String discussionContent,
        @JsonProperty("rejection_reason") String rejectionReason,
        @JsonProperty("is_reminder_sent") Boolean reminderSent,
        String status,
        @JsonProperty("schedule_version") Long scheduleVersion,
        @JsonProperty("created_at") LocalDateTime createdAt,
        String title,
        @JsonProperty("student_name") String studentName,
        @JsonProperty("lecturer_name") String lecturerName) {
    public record ScheduleSlotDTO(
            @JsonProperty("start_time") LocalDateTime startTime, @JsonProperty("end_time") LocalDateTime endTime) {
        public static ScheduleSlotDTO from(ScheduleSlot slot) {
            return new ScheduleSlotDTO(slot.startTime(), slot.endTime());
        }
    }

    public record ScheduleNoteDTO(
            @JsonProperty("general_schedule_note") String generalScheduleNote, List<ScheduleSlotDTO> slots) {
        @SuppressWarnings("unchecked")
        public static ScheduleNoteDTO from(Map<String, Object> data) {
            var rawSlots = (List<ScheduleSlot>) data.get("slots");
            var slots = rawSlots == null
                    ? List.<ScheduleSlotDTO>of()
                    : rawSlots.stream().map(ScheduleSlotDTO::from).toList();
            return new ScheduleNoteDTO(str(data, "general_schedule_note"), slots);
        }
    }

    public static AppointmentDTO from(Map<String, Object> row) {
        return new AppointmentDTO(
                str(row, "appointment_id"),
                str(row, "topic_id"),
                str(row, "student_id"),
                str(row, "lecturer_id"),
                time(row, "start_time"),
                time(row, "end_time"),
                str(row, "meeting_mode"),
                str(row, "location_or_meeting_link"),
                str(row, "discussion_content"),
                str(row, "rejection_reason"),
                bool(row, "is_reminder_sent"),
                str(row, "status"),
                longVal(row, "schedule_version"),
                time(row, "created_at"),
                str(row, "title"),
                str(row, "student_name"),
                str(row, "lecturer_name"));
    }
}
