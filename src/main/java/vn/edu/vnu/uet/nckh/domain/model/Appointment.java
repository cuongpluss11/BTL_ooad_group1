package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.text;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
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
        LocalDateTime createdAt) {
    public Appointment confirm() {
        require(status == AppointmentStatusEnum.PENDING, HttpStatus.CONFLICT, "Yêu cầu lịch hẹn đã được xử lý.");
        return new Appointment(
                appointmentId,
                topicId,
                studentId,
                lecturerId,
                startTime,
                endTime,
                meetingMode,
                locationOrMeetingLink,
                discussionContent,
                null,
                reminderSent,
                AppointmentStatusEnum.CONFIRMED,
                scheduleVersion + 1,
                createdAt);
    }

    public Appointment reject(String reason) {
        require(status == AppointmentStatusEnum.PENDING, HttpStatus.CONFLICT, "Yêu cầu lịch hẹn đã được xử lý.");
        String cleaned = text(reason, 1000, "Lý do từ chối", HttpStatus.UNPROCESSABLE_ENTITY);
        return new Appointment(
                appointmentId,
                topicId,
                studentId,
                lecturerId,
                startTime,
                endTime,
                meetingMode,
                locationOrMeetingLink,
                discussionContent,
                cleaned,
                reminderSent,
                AppointmentStatusEnum.REJECTED,
                scheduleVersion + 1,
                createdAt);
    }

    public Appointment cancel(String reason) {
        require(
                status == AppointmentStatusEnum.CONFIRMED,
                HttpStatus.CONFLICT,
                "Chỉ có thể hủy lịch hẹn đã được xác nhận.");
        String cleaned = text(reason, 1000, "Lý do hủy lịch hẹn", HttpStatus.UNPROCESSABLE_ENTITY);
        return new Appointment(
                appointmentId,
                topicId,
                studentId,
                lecturerId,
                startTime,
                endTime,
                meetingMode,
                locationOrMeetingLink,
                discussionContent,
                cleaned,
                reminderSent,
                AppointmentStatusEnum.CANCELLED,
                scheduleVersion + 1,
                createdAt);
    }

    public Appointment markReminderSent() {
        return new Appointment(
                appointmentId,
                topicId,
                studentId,
                lecturerId,
                startTime,
                endTime,
                meetingMode,
                locationOrMeetingLink,
                discussionContent,
                rejectionReason,
                true,
                status,
                scheduleVersion,
                createdAt);
    }
}
