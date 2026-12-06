package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class RegistrationShiftManager {
    private final ResearchTopicDB db;
    private final UserDB users;
    private final IBackgroundJobSchedulerSystem jobs;
    private final IFacultyManagementSystem faculty;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    RegistrationShiftManager(ResearchTopicDB db,UserDB users,IBackgroundJobSchedulerSystem jobs,IFacultyManagementSystem faculty,
                             INotificationSystem notify,IAuditLogSystem audit,Clock clock) {
        this.db=db; this.users=users; this.jobs=jobs; this.faculty=faculty; this.notify=notify; this.audit=audit; this.clock=clock;
    }

    public record ShiftInput(String periodId,String shiftName,LocalDateTime openTime,LocalDateTime closeTime,
                             Integer minStudentQuota,List<String> topicIds) {}
    public record ShiftTopic(String topicId,Integer maxQuota) {}

    public List<Map<String,Object>> list() {
        return db.list("""
            SELECT s.*,p.period_name,(SELECT COUNT(*) FROM shift_topics st WHERE st.shift_id=s.shift_id) topic_count
            FROM registration_shifts s JOIN research_periods p USING(period_id) ORDER BY s.open_time DESC LIMIT 100
            """);
    }

    public List<Map<String,Object>> eligibleTopics(String period) {
        return db.list("""
            SELECT topic_id,title,topic_code,max_quota,current_approved_students FROM research_topics
            WHERE period_id=? AND status IN ('APPROVED','FULL_QUOTA') ORDER BY topic_code
            """,period);
    }

    @Transactional
    public String create(String actor, ShiftInput input) {
        String periodId=text(input.periodId(),36,"Đợt");
        var period=db.lockPeriod(periodId);
        var now=LocalDateTime.now(clock);
        require(Set.of("PUBLISHED","PROPOSAL_OPEN","REGISTRATION_OPEN").contains(period.get("status")) &&
            input.openTime()!=null && input.closeTime()!=null && input.openTime().isBefore(input.closeTime()) &&
            input.closeTime().isAfter(now) && !input.openTime().isBefore(time(period,"registration_start_date")) &&
            !input.closeTime().isAfter(time(period,"registration_end_date")),
            HttpStatus.BAD_REQUEST,"Mốc giờ của ca phải nằm trong cửa sổ đăng ký của đợt đã công bố.");
        int min=input.minStudentQuota()==null?1:input.minStudentQuota();
        require(min>=1 && min<=5,HttpStatus.BAD_REQUEST,"Chỉ tiêu tối thiểu từ 1 đến 5.");
        require(db.optional("""
            SELECT shift_id FROM registration_shifts WHERE period_id=? AND status IN ('UPCOMING','OPEN')
            AND open_time<? AND close_time>? LIMIT 1 FOR UPDATE
            """,periodId,input.closeTime(),input.openTime())==null,HttpStatus.CONFLICT,"Lịch ca đăng ký bị chồng lấn.");
        String shift=id();
        db.run("""
            INSERT INTO registration_shifts(shift_id,period_id,shift_name,open_time,close_time,min_student_quota)
            VALUES(?,?,?,?,?,?)
            """,shift,periodId,text(input.shiftName(),150,"Tên ca"),input.openTime(),input.closeTime(),min);
        if (input.topicIds()!=null) {
            require(input.topicIds().size()<=100,HttpStatus.BAD_REQUEST,"Tối đa 100 đề tài trong một yêu cầu.");
            for (String topic : input.topicIds().stream().distinct().sorted().toList())
                attach(shift,periodId,min,new ShiftTopic(topic,null));
        }
        jobs.schedule("SHIFT_OPEN",shift,input.openTime(),0);
        jobs.schedule("SHIFT_CLOSE",shift,input.closeTime(),0);
        notify.send(actor,users.activeWithRole("STUDENT"),"Đã lên lịch ca đăng ký",input.shiftName(),"WEB");
        audit.record(actor,"SHIFT_CREATED","RegistrationShift",shift,Map.of("periodId",periodId));
        return shift;
    }

    @Transactional
    public void addTopic(String actor, String shiftId, ShiftTopic input) {
        var shift=db.lockShift(shiftId);
        require(Set.of("UPCOMING","OPEN").contains(shift.get("status")) && LocalDateTime.now(clock).isBefore(time(shift,"close_time")),
            HttpStatus.CONFLICT,"Ca đã kết thúc hoặc bị hủy.");
        attach(shiftId,str(shift,"period_id"),number(shift,"min_student_quota"),input);
        audit.record(actor,"SHIFT_TOPIC_UPDATED","RegistrationShift",shiftId,Map.of("topicId",input.topicId()));
    }

    private void attach(String shiftId, String period, int min, ShiftTopic input) {
        var topic=db.lockTopic(text(input.topicId(),36,"Đề tài"));
        require(period.equals(topic.get("period_id")) && Set.of("APPROVED","FULL_QUOTA").contains(topic.get("status")),
            HttpStatus.CONFLICT,"Chỉ đưa đề tài đã duyệt trong cùng đợt vào ca.");
        String existing = db.strings("""
            SELECT st.shift_id FROM shift_topics st JOIN registration_shifts s USING(shift_id)
            WHERE st.topic_id=? AND s.status IN ('OPEN','UPCOMING') LIMIT 1
            """,input.topicId()).stream().findFirst().orElse(null);
        require(existing==null || existing.equals(shiftId),HttpStatus.CONFLICT,"Đề tài đã có mặt trong ca đăng ký khác.");
        int count=number(topic,"current_approved_students");
        int capacity=input.maxQuota()==null?number(topic,"max_quota"):input.maxQuota();
        require(capacity>=min && capacity>=count && capacity<=5,HttpStatus.BAD_REQUEST,"Chỉ tiêu phải phù hợp với ca và số sinh viên đã duyệt.");
        db.run("INSERT INTO shift_topics(shift_id,topic_id) VALUES(?,?) ON DUPLICATE KEY UPDATE topic_id=VALUES(topic_id)",shiftId,input.topicId());
        if (input.maxQuota()!=null) {
            db.run("UPDATE research_topics SET max_quota=?,status=?,version=version+1 WHERE topic_id=?",
                capacity,capacity==count?"FULL_QUOTA":"APPROVED",input.topicId());
            if (capacity==count) {
                var waiting=db.strings("SELECT student_id FROM topic_registrations WHERE topic_id=? AND status='PENDING' FOR UPDATE",input.topicId());
                db.run("""
                    UPDATE topic_registrations SET status='REJECTED',approved_or_rejected_at=CURRENT_TIMESTAMP(3),
                    rejection_or_cancel_reason='Đề tài đã đủ chỉ tiêu' WHERE topic_id=? AND status='PENDING'
                    """,input.topicId());
                if (!waiting.isEmpty()) notify.send(null,waiting,"Đề tài đã đủ chỉ tiêu",str(topic,"title"),"BOTH");
            }
        }
    }

    @Transactional
    public void cancel(String actor,String shiftId,String reason) {
        reason=text(reason,1000,"Lý do");
        var shift=db.lockShift(shiftId);
        require(Set.of("OPEN","UPCOMING").contains(shift.get("status")),HttpStatus.CONFLICT,"Chỉ hủy được ca chưa kết thúc.");
        db.run("UPDATE registration_shifts SET status='CANCELLED',cancel_reason=?,schedule_version=schedule_version+1 WHERE shift_id=?",reason,shiftId);
        jobs.cancel(shiftId);
        var affected=db.strings("""
            SELECT DISTINCT r.student_id FROM topic_registrations r JOIN shift_topics st USING(topic_id)
            WHERE st.shift_id=? AND r.status='PENDING'
            """,shiftId);
        db.run("""
            UPDATE topic_registrations r JOIN shift_topics st USING(topic_id)
            SET r.status='CANCELLED',r.rejection_or_cancel_reason=?,r.approved_or_rejected_at=CURRENT_TIMESTAMP(3)
            WHERE st.shift_id=? AND r.status='PENDING'
            """,reason,shiftId);
        var supervisors=db.strings("""
            SELECT DISTINCT t.supervisor_id FROM shift_topics st JOIN research_topics t USING(topic_id) WHERE st.shift_id=?
            """,shiftId);
        var recipients=new LinkedHashSet<>(affected);
        recipients.addAll(supervisors);
        notify.send(actor,recipients,"Ca đăng ký đã bị hủy",reason,"BOTH");
        audit.record(actor,"SHIFT_CANCELLED","RegistrationShift",shiftId,Map.of("reason",reason));
    }

    @Transactional
    public String close(String actor,String shiftId) {
        var shift=db.lockShift(shiftId);
        require("OPEN".equals(shift.get("status")),HttpStatus.CONFLICT,"Chỉ đóng được ca đang mở.");
        return closeLocked(actor,shift);
    }

    @Transactional
    public void scheduled(String shiftId,long version,boolean opening) {
        var shift=db.lockShift(shiftId);
        if (version!=((Number)shift.get("schedule_version")).longValue()) return;
        String status=str(shift,"status");
        var now=LocalDateTime.now(clock);
        if (opening && status.equals("UPCOMING") && !now.isBefore(time(shift,"open_time")) && now.isBefore(time(shift,"close_time"))) {
            db.run("UPDATE registration_shifts SET status='OPEN' WHERE shift_id=?",shiftId);
            notify.send(null,users.activeWithRole("STUDENT"),"Ca đăng ký đã mở",str(shift,"shift_name"),"WEB");
            audit.record(null,"SHIFT_OPENED","RegistrationShift",shiftId,Map.of());
        }
        if (!opening && Set.of("OPEN","UPCOMING").contains(status) && !now.isBefore(time(shift,"close_time"))) closeLocked(null,shift);
    }

    private String closeLocked(String actor,Map<String,Object> shift) {
        String shiftId=str(shift,"shift_id");
        long version=((Number)shift.get("schedule_version")).longValue()+1;
        var topics=db.strings("SELECT topic_id FROM shift_topics WHERE shift_id=? ORDER BY topic_id",shiftId);
        var approved=new ArrayList<Map<String,Object>>();
        for (String topicId : topics) {
            var topic=db.lockTopic(topicId);
            var students=db.list("""
                SELECT m.student_id,a.full_name,p.student_code FROM student_period_memberships m
                JOIN accounts a ON a.account_id=m.student_id JOIN student_profiles p ON p.account_id=m.student_id
                WHERE m.topic_id=? AND m.is_active ORDER BY p.student_code
                """,topicId);
            if (Set.of("APPROVED","FULL_QUOTA").contains(topic.get("status")) && students.size()>=number(shift,"min_student_quota")) {
                db.run("UPDATE research_topics SET status='IN_PROGRESS',version=version+1 WHERE topic_id=?",topicId);
                approved.add(Map.of("topicId",topicId,"topicCode",topic.get("topic_code"),"title",topic.get("title"),
                    "supervisorId",topic.get("supervisor_id"),"students",students));
            }
        }
        db.run("""
            UPDATE topic_registrations r JOIN shift_topics st USING(topic_id) SET r.status='REJECTED',
            r.rejection_or_cancel_reason='Ca đăng ký đã đóng',r.approved_or_rejected_at=CURRENT_TIMESTAMP(3)
            WHERE st.shift_id=? AND r.status='PENDING'
            """,shiftId);
        db.run("UPDATE registration_shifts SET status='CLOSED',schedule_version=? WHERE shift_id=?",version,shiftId);
        jobs.cancel(shiftId);
        String task=faculty.stage(shiftId,version,approved);
        notify.send(actor,users.activeWithRole("ADMIN"),"Ca đăng ký đã đóng",str(shift,"shift_name"),"WEB");
        audit.record(actor,"SHIFT_CLOSED","RegistrationShift",shiftId,Map.of("syncTaskId",task,"groups",approved.size()));
        return task;
    }

    public List<Map<String,Object>> tasks() { return faculty.tasks(); }
    @Transactional public void retry(String actor,String task) {
        faculty.retrySync(task);
        audit.record(actor,"FACULTY_SYNC_REQUEUED","FacultySyncTask",task,Map.of());
    }
}
