package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    AppointmentCoordinator(InteractionDB db,ResearchTopicDB topics,UserDB users,IBackgroundJobSchedulerSystem jobs,
                           INotificationSystem notify,IAuditLogSystem audit,Clock clock) {
        this.db=db; this.topics=topics; this.users=users; this.jobs=jobs; this.notify=notify; this.audit=audit; this.clock=clock;
    }

    public record AppointmentInput(String topicId,String lecturerId,LocalDateTime startTime,LocalDateTime endTime,
                                   String meetingMode,String location,String content) {}

    public List<Map<String,Object>> list(String account,boolean lecturer) {
        return db.list("""
            SELECT p.*,t.title,a.full_name AS student_name,b.full_name AS lecturer_name
            FROM appointments p JOIN research_topics t USING(topic_id)
            JOIN accounts a ON a.account_id=p.student_id JOIN accounts b ON b.account_id=p.lecturer_id
            WHERE
            """+(lecturer?"p.lecturer_id=?":"p.student_id=?")+" ORDER BY p.start_time DESC LIMIT 100",account);
    }

    public Map<String,Object> scheduleNote(String student,String lecturer) {
        require(topics.count("""
            SELECT COUNT(*) FROM student_period_memberships m JOIN research_topics t USING(topic_id)
            WHERE m.student_id=? AND m.is_active AND t.supervisor_id=?
            """,student,lecturer)>0,HttpStatus.FORBIDDEN,"Bạn không thuộc nhóm của giảng viên.");
        return users.one("SELECT general_schedule_note FROM staff_profiles WHERE account_id=?",lecturer);
    }

    public void updateNote(String lecturer,String note) {
        users.run("""
            INSERT INTO staff_profiles(staff_profile_id,account_id,general_schedule_note) VALUES(?,?,?)
            ON DUPLICATE KEY UPDATE general_schedule_note=VALUES(general_schedule_note)
            """,id(),lecturer,optional(note,5000));
    }

    @Transactional
    public String book(String student,AppointmentInput dto) {
        require(dto.startTime()!=null && dto.endTime()!=null && dto.startTime().isAfter(LocalDateTime.now(clock)) &&
            dto.endTime().isAfter(dto.startTime()),HttpStatus.BAD_REQUEST,"Lịch hẹn phải có giờ kết thúc sau giờ bắt đầu và ở tương lai.");
        require(dto.meetingMode()!=null && Set.of("ONLINE","OFFLINE").contains(dto.meetingMode()),HttpStatus.BAD_REQUEST,"Chọn hình thức hẹn.");
        String topicId=text(dto.topicId(),36,"Đề tài"), lecturer=text(dto.lecturerId(),36,"Giảng viên");
        lockParticipants(student,lecturer);
        var topic=topics.one("SELECT supervisor_id FROM research_topics WHERE topic_id=?",topicId);
        require(lecturer.equals(topic.get("supervisor_id")) && topics.member(student,topicId),
            HttpStatus.FORBIDDEN,"Chỉ được đặt hẹn với giảng viên hướng dẫn của nhóm.");
        checkOverlap(student,lecturer,dto.startTime(),dto.endTime());
        String appointment=id();
        db.run("""
            INSERT INTO appointments(appointment_id,topic_id,student_id,lecturer_id,start_time,end_time,meeting_mode,location_or_meeting_link,discussion_content)
            VALUES(?,?,?,?,?,?,?,?,?)
            """,appointment,topicId,student,lecturer,dto.startTime(),dto.endTime(),dto.meetingMode(),
            text(dto.location(),255,"Địa điểm hoặc đường dẫn"),text(dto.content(),5000,"Nội dung"));
        notify.send(student,List.of(lecturer),"Yêu cầu lịch hẹn mới",LocalDateTime.now(clock).toLocalDate()+" · Mở Lịch hẹn để phản hồi.","WEB");
        return appointment;
    }

    @Transactional
    public void decide(String actor,String appointment,String action,String reason) {
        var relation=db.one("SELECT student_id,lecturer_id FROM appointments WHERE appointment_id=?",appointment);
        String student=str(relation,"student_id"), lecturer=str(relation,"lecturer_id");
        require(actor.equals(lecturer) || (action.equals("cancel") && actor.equals(student)),
            HttpStatus.FORBIDDEN,"Bạn không được xử lý lịch hẹn này.");
        lockParticipants(student,lecturer);
        var entry=db.one("SELECT * FROM appointments WHERE appointment_id=? FOR UPDATE",appointment);
        var start=time(entry,"start_time");
        var now=LocalDateTime.now(clock);
        require(start.isAfter(now),HttpStatus.CONFLICT,"Lịch hẹn đã quá giờ.");
        String newStatus;
        long version=((Number)entry.get("schedule_version")).longValue()+1;
        if (action.equals("confirm")) {
            require("PENDING".equals(entry.get("status")),HttpStatus.CONFLICT,"Yêu cầu đã được xử lý.");
            checkOverlap(student,lecturer,start,time(entry,"end_time"));
            jobs.schedule("APPOINTMENT_REMINDER",appointment,start.minusMinutes(30),version);
            newStatus="CONFIRMED";
        } else if (action.equals("reject")) {
            require("PENDING".equals(entry.get("status")),HttpStatus.CONFLICT,"Yêu cầu đã được xử lý.");
            reason=text(reason,1000,"Lý do");
            newStatus="REJECTED";
        } else {
            require("CONFIRMED".equals(entry.get("status")),HttpStatus.CONFLICT,"Chỉ có thể hủy lịch đã được xác nhận.");
            reason=text(reason,1000,"Lý do");
            jobs.cancel(appointment);
            newStatus="CANCELLED";
        }
        db.run("UPDATE appointments SET status=?,schedule_version=?,rejection_reason=? WHERE appointment_id=?",
            newStatus,version,action.equals("confirm")?null:reason,appointment);
        String label=switch(newStatus){case "CONFIRMED"->"Lịch hẹn đã được xác nhận"; case "REJECTED"->"Lịch hẹn bị từ chối"; default->"Lịch hẹn đã bị hủy";};
        notify.send(actor,List.of(actor.equals(lecturer)?student:lecturer),label,reason==null?start.toString():reason,"BOTH");
        audit.record(actor,"APPOINTMENT_"+newStatus,"Appointment",appointment,Map.of());
    }

    private void lockParticipants(String student,String lecturer) {
        for (String account : java.util.stream.Stream.of(student,lecturer).distinct().sorted().toList()) users.lock(account);
    }

    private void checkOverlap(String student,String lecturer,LocalDateTime from,LocalDateTime until) {
        require(db.optional("""
            SELECT appointment_id FROM appointments WHERE (lecturer_id=? OR student_id=?) AND status='CONFIRMED'
            AND start_time<? AND end_time>? LIMIT 1 FOR UPDATE
            """,lecturer,student,until,from)==null,HttpStatus.CONFLICT,"Trùng khung giờ với lịch đã xác nhận.");
    }

    @Transactional
    public void remind(String appointment,long version) {
        var row=db.one("SELECT * FROM appointments WHERE appointment_id=? FOR UPDATE",appointment);
        if (!"CONFIRMED".equals(row.get("status")) || flag(row,"is_reminder_sent") ||
            ((Number)row.get("schedule_version")).longValue()!=version || !LocalDateTime.now(clock).isBefore(time(row,"start_time"))) return;
        db.run("UPDATE appointments SET is_reminder_sent=TRUE WHERE appointment_id=?",appointment);
        notify.send(null,List.of(str(row,"student_id"),str(row,"lecturer_id")),"Lịch hẹn sắp bắt đầu",
            "Giờ hẹn "+time(row,"start_time").toString().replace('T',' '),"BOTH");
    }
}
