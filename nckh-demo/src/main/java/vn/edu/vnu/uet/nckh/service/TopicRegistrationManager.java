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
public class TopicRegistrationManager {
    private final ResearchTopicDB db;
    private final UserDB users;
    private final INotificationSystem notify;
    private final IFileSecurityAndStorageSystem files;
    private final IAuditLogSystem audit;
    private final Clock clock;
    TopicRegistrationManager(ResearchTopicDB db, UserDB users, INotificationSystem notify, IFileSecurityAndStorageSystem files,
                             IAuditLogSystem audit, Clock clock) {
        this.db=db; this.users=users; this.notify=notify; this.files=files; this.audit=audit; this.clock=clock;
    }

    @Transactional
    public Map<String,Object> register(String student, String topicId, String rawKey) {
        String key=text(rawKey,128,"Idempotency-Key");
        users.lock(student);
        var saved=db.optional("""
            SELECT target_resource_id,JSON_UNQUOTE(response_snapshot_json) AS registration_id FROM idempotency_records
            WHERE student_id=? AND operation='REGISTER_TOPIC' AND idempotency_key=? FOR UPDATE
            """,student,key);
        if (saved!=null) {
            require(topicId.equals(saved.get("target_resource_id")),HttpStatus.CONFLICT,"Khóa yêu cầu đã dùng cho đề tài khác.");
            return Map.of("registrationId",str(saved,"registration_id"),"status","PENDING");
        }
        ensureShift(topicId);
        var topic=db.lockTopic(topicId);
        String period=str(topic,"period_id");
        require("APPROVED".equals(topic.get("status")) && number(topic,"current_approved_students")<number(topic,"max_quota"),
            HttpStatus.CONFLICT,"Đề tài chưa nhận đăng ký hoặc đã đủ chỉ tiêu.");
        require(db.optional("SELECT membership_id FROM student_period_memberships WHERE student_id=? AND period_id=? AND is_active FOR UPDATE",
            student,period)==null,HttpStatus.CONFLICT,"Bạn đã thuộc một nhóm trong đợt này.");
        require(db.optional("""
            SELECT registration_id FROM topic_registrations WHERE topic_id=? AND student_id=? AND status IN ('PENDING','APPROVED') FOR UPDATE
            """,topicId,student)==null,HttpStatus.CONFLICT,"Bạn đã gửi đăng ký đề tài này.");
        var snapshot=users.one("""
            SELECT p.student_code,p.class_name,p.academic_year,p.gpa,p.cpa,p.skills_json,p.experiences,p.cv_file_id,a.full_name
            FROM student_profiles p JOIN accounts a USING(account_id) WHERE p.account_id=?
            """,student);
        String registered=id();
        db.run("""
            INSERT INTO topic_registrations(registration_id,topic_id,student_id,period_id,profile_snapshot_json)
            VALUES(?,?,?,?,?)
            """,registered,topicId,student,period,db.encode(snapshot));
        db.run("""
            INSERT INTO idempotency_records(record_id,student_id,operation,idempotency_key,target_resource_id,response_snapshot_json)
            VALUES(?,?,'REGISTER_TOPIC',?,?,?)
            """,id(),student,key,topicId,db.encode(registered));
        notify.send(student,List.of(str(topic,"supervisor_id")),"Có đăng ký đề tài mới",str(topic,"title"),"WEB");
        audit.record(student,"TOPIC_REGISTERED","TopicRegistration",registered,Map.of("topicId",topicId));
        return Map.of("registrationId",registered,"status","PENDING");
    }

    public List<Map<String,Object>> mine(String student) {
        return db.list("""
            SELECT r.registration_id,r.status,r.registered_at,r.rejection_or_cancel_reason,t.topic_id,t.topic_code,t.title
            FROM topic_registrations r JOIN research_topics t USING(topic_id) WHERE r.student_id=? ORDER BY r.registered_at DESC
            """,student);
    }

    public List<Map<String,Object>> applicants(String lecturer) {
        return db.list("""
            SELECT r.registration_id,r.status,r.registered_at,r.rejection_or_cancel_reason,r.profile_snapshot_json,
            r.student_id,t.topic_id,t.topic_code,t.title,a.full_name
            FROM topic_registrations r JOIN research_topics t USING(topic_id) JOIN accounts a ON a.account_id=r.student_id
            WHERE t.supervisor_id=? ORDER BY r.registered_at DESC
            """,lecturer);
    }

    public IFileSecurityAndStorageSystem.Download applicantCv(String lecturer, String registration, String file) {
        var row=db.one("""
            SELECT t.supervisor_id,p.profile_id,JSON_UNQUOTE(JSON_EXTRACT(r.profile_snapshot_json,'$.cv_file_id')) AS submitted_cv
            FROM topic_registrations r JOIN research_topics t USING(topic_id)
            JOIN student_profiles p ON p.account_id=r.student_id WHERE r.registration_id=?
            """,registration);
        require(lecturer.equals(row.get("supervisor_id")),HttpStatus.FORBIDDEN,"Bạn không được truy cập hồ sơ của đề tài này.");
        require(file.equals(row.get("submitted_cv")),HttpStatus.NOT_FOUND,"Tệp không thuộc hồ sơ đã gửi.");
        return files.load("PROFILE",str(row,"profile_id"),file);
    }

    @Transactional
    public void decide(String lecturer, String registration, String action, String reason) {
        var reference=db.one("SELECT student_id,topic_id FROM topic_registrations WHERE registration_id=?",registration);
        String student=str(reference,"student_id"), topicId=str(reference,"topic_id");
        users.lock(student);
        ensureShift(topicId);
        var topic=db.lockTopic(topicId);
        var request=db.one("SELECT status FROM topic_registrations WHERE registration_id=? FOR UPDATE",registration);
        require(lecturer.equals(topic.get("supervisor_id")),HttpStatus.FORBIDDEN,"Bạn không hướng dẫn đề tài này.");
        String period=str(topic,"period_id");
        if (action.equals("unassign")) {
            require("APPROVED".equals(request.get("status")) && db.count("SELECT COUNT(*) FROM progress_reports WHERE topic_id=?",topicId)==0,
                HttpStatus.CONFLICT,"Không thể hủy phân công khi đề tài đã nộp báo cáo hoặc hồ sơ chưa được duyệt.");
            db.run("UPDATE student_period_memberships SET is_active=FALSE WHERE student_id=? AND topic_id=? AND is_active",student,topicId);
            db.run("UPDATE research_topics SET current_approved_students=current_approved_students-1,status='APPROVED',version=version+1 WHERE topic_id=?",topicId);
            setStatus(registration,"UNASSIGNED",text(reason,1000,"Lý do"));
            notify.send(lecturer,List.of(student),"Đã hủy phân công",reason,"BOTH");
        } else {
            require("PENDING".equals(request.get("status")),HttpStatus.CONFLICT,"Đơn đã được xử lý.");
            if (action.equals("reject")) {
                setStatus(registration,"REJECTED",text(reason,1000,"Lý do"));
                notify.send(lecturer,List.of(student),"Đăng ký đề tài bị từ chối",reason,"BOTH");
            } else {
                approve(lecturer,registration,student,topicId,period,topic);
            }
        }
        audit.record(lecturer,"REGISTRATION_"+action.toUpperCase(Locale.ROOT),"TopicRegistration",registration,Map.of("topicId",topicId));
    }

    private void approve(String lecturer, String registration, String student, String topicId, String period, Map<String,Object> topic) {
        int next=number(topic,"current_approved_students")+1, max=number(topic,"max_quota");
        require("APPROVED".equals(topic.get("status")) && next<=max,HttpStatus.CONFLICT,"Đề tài đã đủ chỉ tiêu.");
        require(db.optional("SELECT membership_id FROM student_period_memberships WHERE student_id=? AND period_id=? AND is_active FOR UPDATE",
            student,period)==null,HttpStatus.CONFLICT,"Sinh viên đã thuộc một nhóm trong đợt.");
        db.run("INSERT INTO student_period_memberships(membership_id,student_id,period_id,topic_id) VALUES(?,?,?,?)",id(),student,period,topicId);
        setStatus(registration,"APPROVED",null);
        db.run("""
            UPDATE topic_registrations SET status='CANCELLED',approved_or_rejected_at=CURRENT_TIMESTAMP(3),
            rejection_or_cancel_reason='Sinh viên đã được duyệt vào đề tài khác trong đợt'
            WHERE student_id=? AND period_id=? AND status='PENDING' AND registration_id<>?
            """,student,period,registration);
        db.run("UPDATE research_topics SET current_approved_students=?,status=?,version=version+1 WHERE topic_id=?",
            next,next==max?"FULL_QUOTA":"APPROVED",topicId);
        if (next==max) {
            List<String> remaining=db.strings("SELECT student_id FROM topic_registrations WHERE topic_id=? AND status='PENDING' FOR UPDATE",topicId);
            db.run("""
                UPDATE topic_registrations SET status='REJECTED',approved_or_rejected_at=CURRENT_TIMESTAMP(3),
                rejection_or_cancel_reason='Đề tài đã đủ chỉ tiêu' WHERE topic_id=? AND status='PENDING'
                """,topicId);
            if (!remaining.isEmpty()) notify.send(lecturer,remaining,"Đề tài đã đủ chỉ tiêu",str(topic,"title"),"BOTH");
        }
        notify.send(lecturer,List.of(student),"Đăng ký đề tài được chấp thuận",str(topic,"title"),"BOTH");
    }

    private void setStatus(String id, String status, String reason) {
        db.run("UPDATE topic_registrations SET status=?,approved_or_rejected_at=?,rejection_or_cancel_reason=? WHERE registration_id=?",
            status,LocalDateTime.now(clock),reason,id);
    }

    private void ensureShift(String topic) {
        var shift=db.optional("""
            SELECT s.shift_id,s.open_time,s.close_time,p.registration_start_date,p.registration_end_date
            FROM shift_topics st JOIN registration_shifts s USING(shift_id) JOIN research_periods p ON p.period_id=s.period_id
            WHERE st.topic_id=? AND s.status='OPEN' AND s.open_time<=? AND s.close_time>? ORDER BY s.open_time LIMIT 1 FOR UPDATE OF s
            """,topic,LocalDateTime.now(clock),LocalDateTime.now(clock));
        var now=LocalDateTime.now(clock);
        require(shift!=null && !now.isBefore(time(shift,"registration_start_date")) && now.isBefore(time(shift,"registration_end_date")),
            HttpStatus.CONFLICT,"Ca đăng ký đang đóng hoặc chưa đến thời gian xử lý.");
    }
}
