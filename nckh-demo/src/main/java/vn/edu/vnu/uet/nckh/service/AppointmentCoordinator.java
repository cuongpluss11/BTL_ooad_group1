package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.AppointmentStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.MeetingModeEnum;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class AppointmentCoordinator {
    private final InteractionDB db;
    private final ResearchTopicDB topics;
    private final UserDB users;
    private final IBackgroundJobSchedulerSystem jobs;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    AppointmentCoordinator(InteractionDB db, ResearchTopicDB topics, UserDB users, IBackgroundJobSchedulerSystem jobs,
                           INotificationSystem notify, IAuditLogSystem audit, Clock clock) {
        this.db = db; this.topics = topics; this.users = users; this.jobs = jobs; this.notify = notify; this.audit = audit; this.clock = clock;
    }

    public record AppointmentInput(String topicId, String lecturerId, LocalDateTime startTime, LocalDateTime endTime,
                                   String meetingMode, String location, String content) {}

    public List<Map<String,Object>> list(String account, boolean lecturer) {
        return db.findAppointmentsByParticipant(account, lecturer);
    }

    public Map<String,Object> scheduleNote(String student, String lecturer) {
        require(topics.isStudentSupervisedBy(student, lecturer), HttpStatus.FORBIDDEN, "Bạn không thuộc nhóm của giảng viên.");
        return users.findStaffScheduleNote(lecturer);
    }

    public void updateNote(String lecturer, String note) {
        users.upsertStaffScheduleNote(id(), lecturer, optional(note, 5000));
    }

    @Transactional
    public String book(String student, AppointmentInput dto) {
        require(dto.startTime() != null && dto.endTime() != null && dto.startTime().isAfter(LocalDateTime.now(clock)) &&
            dto.endTime().isAfter(dto.startTime()), HttpStatus.BAD_REQUEST, "Lịch hẹn phải có giờ kết thúc sau giờ bắt đầu và ở tương lai.");
        require(dto.meetingMode() != null && Set.of(MeetingModeEnum.ONLINE.name(), MeetingModeEnum.OFFLINE.name()).contains(dto.meetingMode()),
            HttpStatus.BAD_REQUEST, "Chọn hình thức hẹn.");
        String topicId = text(dto.topicId(), 36, "Đề tài"), lecturer = text(dto.lecturerId(), 36, "Giảng viên");
        lockParticipants(student, lecturer);
        var topic = topics.findTopicSupervisor(topicId);
        require(lecturer.equals(topic.get("supervisor_id")) && topics.member(student, topicId),
            HttpStatus.FORBIDDEN, "Chỉ được đặt hẹn với giảng viên hướng dẫn của nhóm.");
        checkOverlap(student, lecturer, dto.startTime(), dto.endTime());
        String appointment = id();
        db.saveAppointment(appointment, topicId, student, lecturer, dto.startTime(), dto.endTime(), dto.meetingMode(),
            text(dto.location(), 255, "Địa điểm hoặc đường dẫn"), text(dto.content(), 5000, "Nội dung"));
        notify.send(student, List.of(lecturer), "Yêu cầu lịch hẹn mới", LocalDateTime.now(clock).toLocalDate() + " · Mở Lịch hẹn để phản hồi.", "WEB");
        return appointment;
    }

    @Transactional
    public void decide(String actor, String appointment, String action, String reason) {
        var relation = db.findAppointmentParticipants(appointment);
        String student = str(relation, "student_id"), lecturer = str(relation, "lecturer_id");
        require(actor.equals(lecturer) || (action.equals("cancel") && actor.equals(student)),
            HttpStatus.FORBIDDEN, "Bạn không được xử lý lịch hẹn này.");
        lockParticipants(student, lecturer);
        var entry = db.findAppointmentByIdForUpdate(appointment);
        var start = time(entry, "start_time");
        var now = LocalDateTime.now(clock);
        require(start.isAfter(now), HttpStatus.CONFLICT, "Lịch hẹn đã quá giờ.");
        String newStatus;
        long version = ((Number) entry.get("schedule_version")).longValue() + 1;
        if (action.equals("confirm")) {
            require(AppointmentStatusEnum.PENDING.name().equals(entry.get("status")), HttpStatus.CONFLICT, "Yêu cầu đã được xử lý.");
            checkOverlap(student, lecturer, start, time(entry, "end_time"));
            jobs.schedule("APPOINTMENT_REMINDER", appointment, start.minusMinutes(30), version);
            newStatus = AppointmentStatusEnum.CONFIRMED.name();
        } else if (action.equals("reject")) {
            require(AppointmentStatusEnum.PENDING.name().equals(entry.get("status")), HttpStatus.CONFLICT, "Yêu cầu đã được xử lý.");
            reason = text(reason, 1000, "Lý do");
            newStatus = AppointmentStatusEnum.REJECTED.name();
        } else {
            require(AppointmentStatusEnum.CONFIRMED.name().equals(entry.get("status")), HttpStatus.CONFLICT, "Chỉ có thể hủy lịch đã được xác nhận.");
            reason = text(reason, 1000, "Lý do");
            jobs.cancel(appointment);
            newStatus = AppointmentStatusEnum.CANCELLED.name();
        }
        db.updateAppointmentDecision(appointment, newStatus, version, action.equals("confirm") ? null : reason);
        String label = switch (newStatus) {
            case "CONFIRMED" -> "Lịch hẹn đã được xác nhận";
            case "REJECTED" -> "Lịch hẹn bị từ chối";
            default -> "Lịch hẹn đã bị hủy";
        };
        notify.send(actor, List.of(actor.equals(lecturer) ? student : lecturer), label, reason == null ? start.toString() : reason, "BOTH");
        audit.record(actor, "APPOINTMENT_" + newStatus, "Appointment", appointment, Map.of());
    }

    private void lockParticipants(String student, String lecturer) {
        for (String account : Stream.of(student, lecturer).distinct().sorted().toList()) users.lock(account);
    }

    private void checkOverlap(String student, String lecturer, LocalDateTime from, LocalDateTime until) {
        require(!db.existsConfirmedOverlap(student, lecturer, from, until), HttpStatus.CONFLICT, "Trùng khung giờ với lịch đã xác nhận.");
    }
}
