package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.api.dto.Actions.ScheduleSlot;
import vn.edu.vnu.uet.nckh.domain.enums.AppointmentStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.MeetingModeEnum;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class AppointmentCoordinator {
    private static final TypeReference<List<ScheduleSlot>> SLOT_LIST = new TypeReference<>() {};
    private static final DateTimeFormatter NOTICE_TIME = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
    private final InteractionDB db;
    private final ResearchTopicDB topics;
    private final UserDB users;
    private final IBackgroundJobSchedulerSystem jobs;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;
    private final ObjectMapper json;

    AppointmentCoordinator(
            InteractionDB db,
            ResearchTopicDB topics,
            UserDB users,
            IBackgroundJobSchedulerSystem jobs,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock,
            ObjectMapper json) {
        this.db = db;
        this.topics = topics;
        this.users = users;
        this.jobs = jobs;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
        this.json = json;
    }

    public record AppointmentInput(
            String topicId,
            String lecturerId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String meetingMode,
            String location,
            String content) {}

    public List<Map<String, Object>> list(String account, boolean lecturer) {
        return db.findAppointmentsByParticipant(account, lecturer);
    }

    public Map<String, Object> ownScheduleNote(String lecturer) {
        return buildSchedulePayload(lecturer);
    }

    public Map<String, Object> scheduleNote(String student, String lecturer) {
        require(
                topics.isStudentSupervisedBy(student, lecturer),
                HttpStatus.FORBIDDEN,
                "Bạn không thuộc nhóm của giảng viên.");
        return buildSchedulePayload(lecturer);
    }

    public void updateNote(String lecturer, String note, List<ScheduleSlot> rawSlots) {
        List<ScheduleSlot> slots = rawSlots == null ? List.of() : rawSlots;
        require(slots.size() <= 30, HttpStatus.BAD_REQUEST, "Tối đa 30 khung giờ rảnh.");
        var now = LocalDateTime.now(clock);
        List<ScheduleSlot> normalized = slots.stream()
                .map(slot -> {
                    require(
                            isUpcomingSlot(slot, now),
                            HttpStatus.BAD_REQUEST,
                            "Khung giờ rảnh phải hợp lệ, kết thúc sau bắt đầu và chưa qua.");
                    return slot;
                })
                .distinct()
                .sorted(Comparator.comparing(ScheduleSlot::startTime).thenComparing(ScheduleSlot::endTime))
                .toList();
        String slotsJson;
        try {
            slotsJson = json.writeValueAsString(normalized);
        } catch (JsonProcessingException error) {
            throw new IllegalStateException("Không thể mã hóa khung giờ rảnh.", error);
        }
        users.upsertStaffScheduleNote(id(), lecturer, optional(note, 5000), slotsJson);
    }

    private Map<String, Object> buildSchedulePayload(String lecturer) {
        var row = users.findStaffScheduleNote(lecturer);
        var result = new LinkedHashMap<String, Object>();
        result.put("general_schedule_note", row == null ? null : row.get("general_schedule_note"));
        result.put("slots", parseFutureSlots(row == null ? null : row.get("available_slots_json")));
        return result;
    }

    private List<ScheduleSlot> parseFutureSlots(Object rawJson) {
        if (rawJson == null) return List.of();
        try {
            var now = LocalDateTime.now(clock);
            return json.readValue(rawJson.toString(), SLOT_LIST).stream()
                    .filter(slot -> isUpcomingSlot(slot, now))
                    .sorted(Comparator.comparing(ScheduleSlot::startTime).thenComparing(ScheduleSlot::endTime))
                    .toList();
        } catch (JsonProcessingException error) {
            return List.of();
        }
    }

    /** Khung giờ đủ hai mốc, kết thúc sau khi bắt đầu và chưa kết thúc tại {@code now}. */
    private static boolean isUpcomingSlot(ScheduleSlot slot, LocalDateTime now) {
        return slot != null
                && slot.startTime() != null
                && slot.endTime() != null
                && slot.endTime().isAfter(slot.startTime())
                && slot.endTime().isAfter(now);
    }

    @Transactional
    public Map<String, Object> book(String student, AppointmentInput dto) {
        require(
                dto.startTime() != null
                        && dto.endTime() != null
                        && dto.startTime().isAfter(LocalDateTime.now(clock))
                        && dto.endTime().isAfter(dto.startTime()),
                HttpStatus.BAD_REQUEST,
                "Lịch hẹn phải có giờ kết thúc sau giờ bắt đầu và ở tương lai.");
        require(
                dto.meetingMode() != null
                        && Set.of(MeetingModeEnum.ONLINE.name(), MeetingModeEnum.OFFLINE.name())
                                .contains(dto.meetingMode()),
                HttpStatus.BAD_REQUEST,
                "Chọn hình thức hẹn.");
        String topicId = text(dto.topicId(), 36, "Đề tài"), lecturer = text(dto.lecturerId(), 36, "Giảng viên");
        lockParticipants(student, lecturer);
        var topic = topics.findTopicSupervisor(topicId);
        require(
                lecturer.equals(topic.get("supervisor_id")) && topics.member(student, topicId),
                HttpStatus.FORBIDDEN,
                "Chỉ được đặt hẹn với giảng viên hướng dẫn của nhóm.");
        checkOverlap(student, lecturer, dto.startTime(), dto.endTime());
        require(
                !db.existsPendingOverlap(student, dto.startTime(), dto.endTime()),
                HttpStatus.CONFLICT,
                "Bạn đã có yêu cầu đang chờ phản hồi trùng khung giờ này.");
        String appointment = id();
        db.saveAppointment(
                appointment,
                topicId,
                student,
                lecturer,
                dto.startTime(),
                dto.endTime(),
                dto.meetingMode(),
                text(dto.location(), 255, "Địa điểm hoặc đường dẫn"),
                text(dto.content(), 5000, "Nội dung"));
        notify.sendLinked(
                student,
                List.of(lecturer),
                "Yêu cầu lịch hẹn mới",
                NOTICE_TIME.format(dto.startTime()) + " – " + NOTICE_TIME.format(dto.endTime())
                        + " · Mở Lịch hẹn để phản hồi.",
                "WEB",
                "#appointments");
        return db.findAppointmentDetail(appointment);
    }

    @Transactional
    public Map<String, Object> decide(String actor, String appointment, String action, String reason) {
        var relation = db.findAppointmentParticipants(appointment);
        String student = str(relation, "student_id"), lecturer = str(relation, "lecturer_id");
        require(
                actor.equals(lecturer) || (action.equals("cancel") && actor.equals(student)),
                HttpStatus.FORBIDDEN,
                "Bạn không được xử lý lịch hẹn này.");
        lockParticipants(student, lecturer);
        var entry = db.findAppointmentByIdForUpdate(appointment);
        var start = time(entry, "start_time");
        var now = LocalDateTime.now(clock);
        // Yêu cầu chờ đã quá giờ vẫn từ chối được để không bị treo ở PENDING.
        require(action.equals("reject") || start.isAfter(now), HttpStatus.CONFLICT, "Lịch hẹn đã quá giờ.");
        String newStatus;
        long version = ((Number) entry.get("schedule_version")).longValue() + 1;
        if (action.equals("confirm")) {
            require(
                    AppointmentStatusEnum.PENDING.name().equals(entry.get("status")),
                    HttpStatus.CONFLICT,
                    "Yêu cầu đã được xử lý.");
            checkOverlap(student, lecturer, start, time(entry, "end_time"));
            jobs.scheduleAppointmentReminder(appointment, start.minusMinutes(30), version);
            newStatus = AppointmentStatusEnum.CONFIRMED.name();
        } else if (action.equals("reject")) {
            require(
                    AppointmentStatusEnum.PENDING.name().equals(entry.get("status")),
                    HttpStatus.CONFLICT,
                    "Yêu cầu đã được xử lý.");
            reason = text(reason, 1000, "Lý do", HttpStatus.UNPROCESSABLE_ENTITY);
            newStatus = AppointmentStatusEnum.REJECTED.name();
        } else {
            require(
                    AppointmentStatusEnum.CONFIRMED.name().equals(entry.get("status")),
                    HttpStatus.CONFLICT,
                    "Chỉ có thể hủy lịch đã được xác nhận.");
            reason = text(reason, 1000, "Lý do", HttpStatus.UNPROCESSABLE_ENTITY);
            jobs.cancelAppointmentReminder(appointment);
            newStatus = AppointmentStatusEnum.CANCELLED.name();
        }
        db.updateAppointmentDecision(appointment, newStatus, version, action.equals("confirm") ? null : reason);
        String label =
                switch (newStatus) {
                    case "CONFIRMED" -> "Lịch hẹn đã được xác nhận";
                    case "REJECTED" -> "Lịch hẹn bị từ chối";
                    default -> "Lịch hẹn đã bị hủy";
                };
        String when = NOTICE_TIME.format(start) + " – " + NOTICE_TIME.format(time(entry, "end_time"));
        notify.sendLinked(
                actor,
                List.of(actor.equals(lecturer) ? student : lecturer),
                label,
                action.equals("confirm") ? when : when + " · Lý do: " + reason,
                "BOTH",
                actor.equals(lecturer) ? "#booking" : "#appointments");
        audit.record(actor, "APPOINTMENT_" + newStatus, "Appointment", appointment, Map.of());
        return db.findAppointmentDetail(appointment);
    }

    private void lockParticipants(String student, String lecturer) {
        for (String account : Stream.of(student, lecturer).distinct().sorted().toList()) users.lock(account);
    }

    private void checkOverlap(String student, String lecturer, LocalDateTime from, LocalDateTime until) {
        require(
                !db.existsConfirmedOverlap(student, lecturer, from, until),
                HttpStatus.CONFLICT,
                "Trùng khung giờ với lịch đã xác nhận.");
    }
}
