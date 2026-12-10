package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.AppointmentStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.MeetingModeEnum;

public record Appointment(
        String appointmentId,
        String topicId,
        String studentId,
        String lecturerId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        MeetingModeEnum meetingMode,
        String locationOrMeetingLink,
        String discussionContent,
        String rejectionReason,
        boolean reminderSent,
        AppointmentStatusEnum status,
        long scheduleVersion,
        LocalDateTime createdAt) {}
