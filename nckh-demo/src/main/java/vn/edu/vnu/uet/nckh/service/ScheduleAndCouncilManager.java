package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class ScheduleAndCouncilManager {
    private final ResearchTopicDB db;
    private final UserDB users;
    private final EvaluationDB evaluations;
    private final IBackgroundJobSchedulerSystem jobs;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    ScheduleAndCouncilManager(ResearchTopicDB db,UserDB users,EvaluationDB evaluations,IBackgroundJobSchedulerSystem jobs,
                              INotificationSystem notify,IAuditLogSystem audit,Clock clock) {
        this.db=db; this.users=users; this.evaluations=evaluations; this.jobs=jobs; this.notify=notify; this.audit=audit; this.clock=clock;
    }

    public record PeriodInput(String name,String academicYear,LocalDateTime proposalStart,LocalDateTime proposalEnd,
        LocalDateTime approvalEnd,LocalDateTime registrationStart,LocalDateTime registrationEnd,LocalDateTime reportDeadline,
        LocalDateTime defenseDate,LocalDateTime resultPublishDate) {}
    public record AssignmentInput(String topicId,String type,List<String> memberIds,Integer sessionOrder,
                                  String roomOrLink,LocalDateTime defenseTime) {}

    public List<Map<String,Object>> periods() {
        return db.list("SELECT * FROM research_periods WHERE status<>'DRAFT' ORDER BY proposal_start_date DESC LIMIT 100");
    }

    public Map<String,Object> currentPeriod() { return db.currentPeriod(); }

    @Transactional
    public String publish(String dean,PeriodInput input) {
        var dates=Arrays.asList(input.proposalStart(),input.proposalEnd(),input.approvalEnd(),input.registrationStart(),
            input.registrationEnd(),input.reportDeadline(),input.defenseDate(),input.resultPublishDate());
        require(!dates.contains(null) && input.proposalEnd().isAfter(LocalDateTime.now(clock)),
            HttpStatus.BAD_REQUEST,"Điền đủ các mốc và đặt hạn đề xuất trong tương lai.");
        for (int i=1;i<dates.size();i++)
            require(dates.get(i).isAfter(dates.get(i-1)),HttpStatus.BAD_REQUEST,"Các mốc thời gian phải tăng theo thứ tự.");
        String period=id();
        String name=text(input.name(),150,"Tên đợt");
        db.run("""
            INSERT INTO research_periods(period_id,period_name,academic_year,proposal_start_date,proposal_end_date,
            approval_end_date,registration_start_date,registration_end_date,report_deadline,defense_date,result_publish_date,status)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,'PUBLISHED')
            """,period,name,text(input.academicYear(),32,"Năm học"),input.proposalStart(),input.proposalEnd(),input.approvalEnd(),
            input.registrationStart(),input.registrationEnd(),input.reportDeadline(),input.defenseDate(),input.resultPublishDate());
        db.run("""
            INSERT INTO system_configs(config_key,config_value,data_type,description)
            VALUES('current_research_period',?,'STRING','Đợt hiển thị trên lịch NCKH và trang đề tài của sinh viên')
            ON DUPLICATE KEY UPDATE config_value=VALUES(config_value)
            """,period);
        for (var date : List.of(input.proposalStart(),input.registrationStart(),input.registrationEnd(),input.resultPublishDate()))
            jobs.schedule("PERIOD_REFRESH",period,date,0);
        jobs.schedule("REPORT_DEADLINE",period,input.reportDeadline(),0);
        var recipients=db.strings("SELECT account_id FROM accounts WHERE status='ACTIVE'");
        notify.send(dean,recipients,"Đã công bố đợt nghiên cứu",name,"WEB");
        audit.record(dean,"PERIOD_PUBLISHED","ResearchPeriod",period,Map.of("name",name));
        return period;
    }

    public Map<String,Object> candidates(String type) {
        require(Set.of("DEFENSE","APPEAL").contains(type),HttpStatus.BAD_REQUEST,"Loại hội đồng không hợp lệ.");
        var topics = type.equals("DEFENSE") ? db.list("""
            SELECT t.topic_id,t.topic_code,t.title,t.supervisor_id,p.defense_date,p.result_publish_date FROM research_topics t
            JOIN research_periods p USING(period_id) WHERE t.status='IN_PROGRESS' AND p.status='DEFENSE_PHASE' ORDER BY t.topic_code
            """) : db.list("""
            SELECT t.topic_id,t.topic_code,t.title,t.supervisor_id,g.appeal_id FROM research_topics t JOIN grade_appeals g USING(topic_id)
            WHERE g.status='PENDING' ORDER BY t.topic_code
            """);
        return Map.of("topics",topics,"members",users.list("""
            SELECT a.account_id,a.full_name FROM accounts a JOIN account_roles x USING(account_id)
            JOIN roles r USING(role_id) WHERE a.status='ACTIVE' AND r.role_code='COUNCIL_MEMBER' ORDER BY a.full_name
            """));
    }

    @Transactional
    public void assign(String dean,AssignmentInput input) {
        String type=text(input.type(),20,"Loại hội đồng");
        require(Set.of("DEFENSE","APPEAL").contains(type),HttpStatus.BAD_REQUEST,"Loại hội đồng không hợp lệ.");
        require(input.memberIds()!=null && !input.memberIds().isEmpty() && input.memberIds().size()<=30 &&
            new HashSet<>(input.memberIds()).size()==input.memberIds().size() && !input.memberIds().contains(null),
            HttpStatus.BAD_REQUEST,"Chọn các thành viên hội đồng hợp lệ, không trùng nhau.");
        String topicId=text(input.topicId(),36,"Đề tài");
        var topic=db.lockTopic(topicId);
        Map<String,Object> appeal=null;
        if (type.equals("DEFENSE")) {
            var period=db.one("SELECT status,defense_date,result_publish_date FROM research_periods WHERE period_id=?",topic.get("period_id"));
            require("IN_PROGRESS".equals(topic.get("status")) && "DEFENSE_PHASE".equals(period.get("status")),
                HttpStatus.CONFLICT,"Đề tài chưa đến giai đoạn phân công nghiệm thu.");
            if(input.defenseTime()!=null) require(!input.defenseTime().isBefore(time(period,"defense_date")) &&
                input.defenseTime().isBefore(time(period,"result_publish_date")),HttpStatus.BAD_REQUEST,"Lịch bảo vệ phải nằm trong giai đoạn nghiệm thu.");
        } else {
            appeal=evaluations.optional("SELECT appeal_id FROM grade_appeals WHERE topic_id=? AND status='PENDING' FOR UPDATE",topicId);
            require(appeal!=null,HttpStatus.CONFLICT,"Không có đơn phúc khảo chờ phân công.");
        }
        String scope=appeal==null?topicId:str(appeal,"appeal_id");
        require(evaluations.count("SELECT COUNT(*) FROM council_assignments WHERE topic_id=? AND council_type=? AND round_scope=?",topicId,type,scope)==0,
            HttpStatus.CONFLICT,"Đề tài đã có hội đồng cho vòng này.");
        var initial=evaluations.strings("SELECT council_member_id FROM council_assignments WHERE topic_id=? AND council_type='DEFENSE'",topicId);
        var eligible=users.activeWithRole("COUNCIL_MEMBER");
        String first=null;
        for (String member:input.memberIds()) {
            require(eligible.contains(member) && !member.equals(dean) && !member.equals(topic.get("supervisor_id")) &&
                (!type.equals("APPEAL") || !initial.contains(member)),
                HttpStatus.BAD_REQUEST,"Thành viên không hợp lệ hoặc có xung đột lợi ích.");
            String assignment=id();
            if(first==null) first=assignment;
            evaluations.run("""
                INSERT INTO council_assignments(assignment_id,topic_id,council_member_id,assigned_by_dean_id,council_type,
                session_order,defense_room_or_link,defense_time,appeal_id) VALUES(?,?,?,?,?,?,?,?,?)
                """,assignment,topicId,member,dean,type,input.sessionOrder(),optional(input.roomOrLink(),255),input.defenseTime(),
                appeal==null?null:scope);
        }
        if (appeal==null) db.run("UPDATE research_topics SET status='UNDER_EVALUATION',version=version+1 WHERE topic_id=?",topicId);
        else evaluations.run("UPDATE grade_appeals SET status='UNDER_REVIEW',appeal_assignment_id=? WHERE appeal_id=?",first,appeal.get("appeal_id"));
        notify.send(dean,input.memberIds(),"Phân công hội đồng",str(topic,"title"),"BOTH");
        audit.record(dean,"COUNCIL_ASSIGNED","ResearchTopic",topicId,Map.of("type",type,"members",input.memberIds()));
    }

    @Transactional
    public void refresh(String periodId,long version) {
        var period=db.lockPeriod(periodId);
        if (version!=((Number)period.get("schedule_version")).longValue() || Set.of("DRAFT","SUMMARIZED").contains(period.get("status"))) return;
        var now=LocalDateTime.now(clock);
        String status;
        if (!now.isBefore(time(period,"result_publish_date"))) status="RESULTS_PUBLISHED";
        else if (!now.isBefore(time(period,"report_deadline"))) status="DEFENSE_PHASE";
        else if (!now.isBefore(time(period,"registration_end_date"))) status="IN_EXECUTION";
        else if (!now.isBefore(time(period,"registration_start_date"))) status="REGISTRATION_OPEN";
        else if (!now.isBefore(time(period,"proposal_start_date"))) status="PROPOSAL_OPEN";
        else status="PUBLISHED";
        if (!status.equals(period.get("status"))) {
            db.run("UPDATE research_periods SET status=? WHERE period_id=?",status,periodId);
            audit.record(null,"PERIOD_PHASE_CHANGED","ResearchPeriod",periodId,Map.of("status",status));
        }
    }
}
