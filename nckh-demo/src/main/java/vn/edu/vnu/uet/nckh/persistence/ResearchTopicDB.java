package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ResearchTopicDB extends SqlStore {
    private static final String VISIBLE =
            "('APPROVED','FULL_QUOTA','IN_PROGRESS','UNDER_EVALUATION','EVALUATED','UNDER_APPEAL')";
    private static final String SUMMARY =
            """
        SELECT t.topic_id,t.topic_code,t.title,t.research_area,t.description_and_objectives,t.selection_criteria,
        t.expected_products,t.status,t.is_core_locked,t.max_quota,t.current_approved_students,p.period_id,p.period_name,
        p.result_publish_date,t.supervisor_id,a.full_name AS supervisor_name,t.minimum_gpa,t.eligible_study_years,
        EXISTS(SELECT 1 FROM shift_topics st JOIN registration_shifts s USING(shift_id)
          WHERE st.topic_id=t.topic_id AND s.status='OPEN' AND CURRENT_TIMESTAMP(3)>=s.open_time
          AND CURRENT_TIMESTAMP(3)<s.close_time) AS is_registration_open
        FROM research_topics t JOIN research_periods p USING(period_id) JOIN accounts a ON a.account_id=t.supervisor_id
        """;
    private static final String WORKSPACE_TOPIC =
            """
        SELECT t.topic_id,t.topic_code,t.title,t.research_area,t.description_and_objectives,t.expected_products,
        t.status,t.is_core_locked,p.period_id,p.period_name,p.status AS period_status,p.report_deadline,p.defense_date,
        p.result_publish_date,a.full_name AS supervisor_name,t.supervisor_id
        FROM research_topics t JOIN research_periods p USING(period_id) JOIN accounts a ON a.account_id=t.supervisor_id
        """;

    private static final String SEARCH_FILTER = " WHERE t.status IN " + VISIBLE
            + """
             AND (t.title LIKE ? OR t.topic_code LIKE ? OR a.full_name LIKE ? OR t.research_area LIKE ?)
             AND (?='' OR t.research_area LIKE ?) AND (?='' OR t.period_id=?) AND (?='' OR t.status=?)
            """;

    ResearchTopicDB(JdbcTemplate jdbc, ObjectMapper mapper) {
        super(jdbc, mapper);
    }

    // --- Topics ---
    public List<Map<String, Object>> searchTopics(
            String q, String area, String period, String status, int page, int size) {
        var arguments = new ArrayList<>(List.of(searchArguments(q, area, period, status)));
        arguments.add(size);
        arguments.add(page * size);
        return list(SUMMARY + SEARCH_FILTER + " ORDER BY t.topic_code LIMIT ? OFFSET ?", arguments.toArray());
    }

    public int countTopics(String q, String area, String period, String status) {
        return count(
                "SELECT COUNT(*) FROM research_topics t JOIN accounts a ON a.account_id=t.supervisor_id"
                        + SEARCH_FILTER,
                searchArguments(q, area, period, status));
    }

    /** Tham số theo đúng thứ tự các dấu {@code ?} trong {@link #SEARCH_FILTER}. */
    private static Object[] searchArguments(String q, String area, String period, String status) {
        String term = "%" + q + "%", areaTerm = "%" + area + "%";
        return new Object[] {term, term, term, term, area, areaTerm, period, period, status, status};
    }

    public List<Map<String, Object>> findTopicsBySupervisor(String lecturer) {
        return list(SUMMARY + " WHERE t.supervisor_id=? ORDER BY t.topic_code", lecturer);
    }

    public Map<String, Object> findVisibleTopicDetail(String topicId) {
        return one(SUMMARY + " WHERE t.topic_id=? AND t.status IN " + VISIBLE, topicId);
    }

    public Map<String, Object> findTopicDetail(String topicId) {
        return one(SUMMARY + " WHERE t.topic_id=?", topicId);
    }

    public void ensureVisibleTopic(String topicId) {
        one("SELECT topic_id FROM research_topics WHERE topic_id=? AND status IN " + VISIBLE, topicId);
    }

    public Map<String, Object> findFinalDefenseScore(String topicId) {
        return one("SELECT final_defense_score FROM research_topics WHERE topic_id=?", topicId);
    }

    public Map<String, Object> findTopicSupervisor(String topicId) {
        return one("SELECT topic_id,supervisor_id FROM research_topics WHERE topic_id=?", topicId);
    }

    public Map<String, Object> findTopicById(String topicId) {
        return one("SELECT * FROM research_topics WHERE topic_id=?", topicId);
    }

    public Map<String, Object> lockTopic(String id) {
        return one("SELECT * FROM research_topics WHERE topic_id=? FOR UPDATE", id);
    }

    public void insertTopic(
            String topicId,
            String periodId,
            String supervisorId,
            String topicCode,
            String title,
            String researchArea,
            String description,
            String selectionCriteria,
            String expectedProducts,
            int maxQuota) {
        run(
                """
            INSERT INTO research_topics(topic_id,period_id,supervisor_id,topic_code,title,research_area,
            description_and_objectives,selection_criteria,expected_products,max_quota) VALUES(?,?,?,?,?,?,?,?,?,?)
            """,
                topicId,
                periodId,
                supervisorId,
                topicCode,
                title,
                researchArea,
                description,
                selectionCriteria,
                expectedProducts,
                maxQuota);
    }

    public void updateTopicFull(
            String topicId,
            String title,
            String researchArea,
            String description,
            String selectionCriteria,
            String expectedProducts,
            int maxQuota) {
        run(
                """
            UPDATE research_topics SET title=?,research_area=?,description_and_objectives=?,selection_criteria=?,
            expected_products=?,max_quota=?,version=version+1 WHERE topic_id=?
            """,
                title,
                researchArea,
                description,
                selectionCriteria,
                expectedProducts,
                maxQuota,
                topicId);
    }

    public void updateSupervisedDetails(String topicId, String selectionCriteria, String expectedProducts) {
        run(
                """
            UPDATE research_topics SET selection_criteria=COALESCE(?,selection_criteria),
            expected_products=COALESCE(?,expected_products),version=version+1 WHERE topic_id=?
            """,
                selectionCriteria,
                expectedProducts,
                topicId);
    }

    public void updateAdmissionCriteria(String topicId, BigDecimal minimumGpa, List<Integer> studyYears) {
        run(
                "UPDATE research_topics SET minimum_gpa=?,eligible_study_years=?,version=version+1 WHERE topic_id=?",
                minimumGpa,
                studyYears.isEmpty() ? null : encode(studyYears),
                topicId);
    }

    public void updateTopicDecision(String topicId, String status, boolean coreLocked, String rejectionReason) {
        run(
                "UPDATE research_topics SET status=?,is_core_locked=?,rejection_reason=?,version=version+1 WHERE topic_id=?",
                status,
                coreLocked,
                rejectionReason,
                topicId);
    }

    public void updateTopicQuotaAndStatus(String topicId, int maxQuota, String status) {
        run(
                "UPDATE research_topics SET max_quota=?,status=?,version=version+1 WHERE topic_id=?",
                maxQuota,
                status,
                topicId);
    }

    public void updateTopicApprovedCountAndStatus(String topicId, int approvedCount, String status) {
        run(
                "UPDATE research_topics SET current_approved_students=?,status=?,version=version+1 WHERE topic_id=?",
                approvedCount,
                status,
                topicId);
    }

    public void decrementTopicApprovedCount(String topicId) {
        run(
                "UPDATE research_topics SET current_approved_students=current_approved_students-1,status='APPROVED',version=version+1 WHERE topic_id=?",
                topicId);
    }

    public void updateTopicStatus(String topicId, String status) {
        run("UPDATE research_topics SET status=?,version=version+1 WHERE topic_id=?", status, topicId);
    }

    public void updateTopicFinalScore(String topicId, BigDecimal finalScore, String status) {
        run(
                "UPDATE research_topics SET final_defense_score=?,status=?,version=version+1 WHERE topic_id=?",
                finalScore,
                status,
                topicId);
    }

    public List<Map<String, Object>> findPendingTopicsForCouncil(String excludeSupervisorId) {
        return list(
                """
            SELECT t.topic_id,t.topic_code,t.title,t.research_area,t.description_and_objectives,
            t.selection_criteria,t.expected_products,t.minimum_gpa,t.eligible_study_years,t.max_quota,
            p.period_name,a.full_name AS supervisor_name FROM research_topics t JOIN research_periods p USING(period_id)
            JOIN accounts a ON a.account_id=t.supervisor_id WHERE t.status='PENDING_APPROVAL' AND t.supervisor_id<>?
            ORDER BY t.topic_code
            """,
                excludeSupervisorId);
    }

    public List<Map<String, Object>> findEligibleTopicsForShift(String periodId) {
        return list(
                """
            SELECT topic_id,title,topic_code,max_quota,current_approved_students FROM research_topics
            WHERE period_id=? AND status IN ('APPROVED','FULL_QUOTA') ORDER BY topic_code
            """,
                periodId);
    }

    public List<Map<String, Object>> findDefenseCandidateTopics() {
        return list(
                """
            SELECT t.topic_id,t.topic_code,t.title,t.supervisor_id,p.defense_date,p.result_publish_date FROM research_topics t
            JOIN research_periods p USING(period_id) WHERE t.status='IN_PROGRESS' AND p.status='DEFENSE_PHASE' ORDER BY t.topic_code
            """);
    }

    public List<Map<String, Object>> findAppealCandidateTopics() {
        return list(
                """
            SELECT t.topic_id,t.topic_code,t.title,t.supervisor_id,g.appeal_id FROM research_topics t JOIN grade_appeals g USING(topic_id)
            WHERE g.status='PENDING' ORDER BY t.topic_code
            """);
    }

    public Map<String, Object> findWorkspaceTopic(String topicId) {
        return one(WORKSPACE_TOPIC + " WHERE t.topic_id=?", topicId);
    }

    public Map<String, Object> findCurrentWorkspaceTopic(String studentId) {
        return optional(
                WORKSPACE_TOPIC
                        + """
            JOIN student_period_memberships m ON m.topic_id=t.topic_id AND m.period_id=p.period_id
            JOIN system_configs c ON c.config_value=p.period_id
            WHERE c.config_key='current_research_period' AND p.status<>'DRAFT' AND m.student_id=? AND m.is_active
            """,
                studentId);
    }

    public Map<String, Object> findWorkspaceShortcut(String studentId) {
        return optional(
                WORKSPACE_TOPIC
                        + """
            JOIN student_period_memberships m ON m.topic_id=t.topic_id AND m.period_id=p.period_id
            LEFT JOIN system_configs c ON c.config_key='current_research_period' AND c.config_value=p.period_id
            WHERE p.status<>'DRAFT' AND m.student_id=? AND m.is_active
            ORDER BY (c.config_key IS NOT NULL) DESC,m.joined_at DESC,m.membership_id DESC LIMIT 1
            """,
                studentId);
    }

    public List<String> findActiveTopicsInPeriod(String periodId) {
        return strings(
                """
            SELECT topic_id FROM research_topics WHERE period_id=? AND status IN ('IN_PROGRESS','UNDER_EVALUATION') ORDER BY topic_id
            """,
                periodId);
    }

    public List<String> findTopicIdsInShift(String shiftId) {
        return strings("SELECT topic_id FROM shift_topics WHERE shift_id=? ORDER BY topic_id", shiftId);
    }

    // --- Periods & Shifts ---
    public List<Map<String, Object>> findPublishedPeriods() {
        return list("SELECT * FROM research_periods WHERE status<>'DRAFT' ORDER BY proposal_start_date DESC LIMIT 100");
    }

    public Map<String, Object> findPeriodById(String periodId) {
        return one("SELECT * FROM research_periods WHERE period_id=?", periodId);
    }

    public Map<String, Object> lockPeriod(String id) {
        return one("SELECT * FROM research_periods WHERE period_id=? FOR UPDATE", id);
    }

    public void insertPeriod(
            String periodId,
            String name,
            String academicYear,
            LocalDateTime proposalStart,
            LocalDateTime proposalEnd,
            LocalDateTime approvalEnd,
            LocalDateTime registrationStart,
            LocalDateTime registrationEnd,
            LocalDateTime reportDeadline,
            LocalDateTime defenseDate,
            LocalDateTime resultPublishDate) {
        run(
                """
            INSERT INTO research_periods(period_id,period_name,academic_year,proposal_start_date,proposal_end_date,
            approval_end_date,registration_start_date,registration_end_date,report_deadline,defense_date,result_publish_date,status)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,'PUBLISHED')
            """,
                periodId,
                name,
                academicYear,
                proposalStart,
                proposalEnd,
                approvalEnd,
                registrationStart,
                registrationEnd,
                reportDeadline,
                defenseDate,
                resultPublishDate);
    }

    public void updatePeriodStatus(String periodId, String status) {
        run("UPDATE research_periods SET status=? WHERE period_id=?", status, periodId);
    }

    public Map<String, Object> findPeriodSummaryMetrics(String periodId) {
        return one(
                """
            SELECT
              (SELECT COUNT(*) FROM research_topics WHERE period_id=?) AS total_topics,
              (SELECT COUNT(*) FROM research_topics WHERE period_id=? AND status='PENDING_APPROVAL') AS pending_topics,
              (SELECT COUNT(*) FROM research_topics WHERE period_id=? AND status IN ('APPROVED','FULL_QUOTA')) AS approved_topics,
              (SELECT COUNT(*) FROM research_topics WHERE period_id=? AND status='IN_PROGRESS') AS in_progress_topics,
              (SELECT COUNT(*) FROM research_topics WHERE period_id=? AND status='UNDER_EVALUATION') AS under_evaluation_topics,
              (SELECT COUNT(*) FROM research_topics WHERE period_id=? AND status='EVALUATED') AS evaluated_topics,
              (SELECT COUNT(*) FROM research_topics WHERE period_id=? AND status='UNDER_APPEAL') AS under_appeal_topics,
              (SELECT COUNT(*) FROM research_topics WHERE period_id=? AND status='REJECTED') AS rejected_topics,
              (SELECT ROUND(AVG(final_defense_score),2) FROM research_topics WHERE period_id=? AND final_defense_score IS NOT NULL) AS average_defense_score,
              (SELECT COUNT(*) FROM student_period_memberships WHERE period_id=? AND is_active) AS active_students,
              (SELECT COUNT(*) FROM progress_reports r JOIN research_topics t USING(topic_id) WHERE t.period_id=? AND r.attachment_file_id IS NOT NULL) AS submitted_reports,
              (SELECT COUNT(*) FROM grade_appeals g JOIN research_topics t USING(topic_id) WHERE t.period_id=? AND g.status IN ('PENDING','UNDER_REVIEW')) AS open_appeals
            """,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId,
                periodId);
    }

    public List<Map<String, Object>> findPeriodTopicsForReport(String periodId) {
        return list(
                """
            SELECT t.topic_id,t.topic_code,t.title,t.research_area,a.full_name AS supervisor_name,
            t.status,t.current_approved_students,t.max_quota,t.final_defense_score,
            (SELECT COUNT(*) FROM progress_reports r WHERE r.topic_id=t.topic_id AND r.attachment_file_id IS NOT NULL) AS submitted_reports
            FROM research_topics t JOIN accounts a ON a.account_id=t.supervisor_id
            WHERE t.period_id=? ORDER BY t.topic_code
            """,
                periodId);
    }

    public Map<String, Object> currentPeriod() {
        return optional(
                """
            SELECT p.* FROM research_periods p JOIN system_configs c ON c.config_value=p.period_id
            WHERE c.config_key='current_research_period' AND p.status<>'DRAFT'
            """);
    }

    public List<Map<String, Object>> listShiftSchedule(String periodId) {
        return list(
                """
            SELECT shift_id,shift_name,open_time,close_time,status FROM registration_shifts
            WHERE period_id=? ORDER BY open_time,shift_id
            """,
                periodId);
    }

    public List<Map<String, Object>> listShifts() {
        return list(
                """
            SELECT s.*,p.period_name,(SELECT COUNT(*) FROM shift_topics st WHERE st.shift_id=s.shift_id) topic_count
            FROM registration_shifts s JOIN research_periods p USING(period_id) ORDER BY s.open_time DESC LIMIT 100
            """);
    }

    public Map<String, Object> lockShift(String id) {
        return one("SELECT * FROM registration_shifts WHERE shift_id=? FOR UPDATE", id);
    }

    public boolean existsOverlappingShift(String periodId, LocalDateTime openTime, LocalDateTime closeTime) {
        return optional(
                        """
            SELECT shift_id FROM registration_shifts WHERE period_id=? AND status IN ('UPCOMING','OPEN')
            AND open_time<? AND close_time>? LIMIT 1 FOR UPDATE
            """,
                        periodId,
                        closeTime,
                        openTime)
                != null;
    }

    public void insertShift(
            String shiftId,
            String periodId,
            String shiftName,
            LocalDateTime openTime,
            LocalDateTime closeTime,
            int minQuota) {
        run(
                """
            INSERT INTO registration_shifts(shift_id,period_id,shift_name,open_time,close_time,min_student_quota)
            VALUES(?,?,?,?,?,?)
            """,
                shiftId,
                periodId,
                shiftName,
                openTime,
                closeTime,
                minQuota);
    }

    public String findActiveShiftForTopic(String topicId) {
        return strings(
                        """
            SELECT st.shift_id FROM shift_topics st JOIN registration_shifts s USING(shift_id)
            WHERE st.topic_id=? AND s.status IN ('OPEN','UPCOMING') LIMIT 1
            """,
                        topicId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    public void attachTopicToShift(String shiftId, String topicId) {
        run(
                "INSERT INTO shift_topics(shift_id,topic_id) VALUES(?,?) ON DUPLICATE KEY UPDATE topic_id=VALUES(topic_id)",
                shiftId,
                topicId);
    }

    public void cancelShift(String shiftId, String reason) {
        run(
                "UPDATE registration_shifts SET status='CANCELLED',cancel_reason=?,schedule_version=schedule_version+1 WHERE shift_id=?",
                reason,
                shiftId);
    }

    public void openShift(String shiftId) {
        run("UPDATE registration_shifts SET status='OPEN' WHERE shift_id=?", shiftId);
    }

    public void closeShift(String shiftId, long nextVersion) {
        run("UPDATE registration_shifts SET status='CLOSED',schedule_version=? WHERE shift_id=?", nextVersion, shiftId);
    }

    public Map<String, Object> findOpenShiftForTopicForUpdate(String topicId, LocalDateTime now) {
        return optional(
                """
            SELECT s.shift_id,s.open_time,s.close_time,p.registration_start_date,p.registration_end_date
            FROM shift_topics st JOIN registration_shifts s USING(shift_id) JOIN research_periods p ON p.period_id=s.period_id
            WHERE st.topic_id=? AND s.status='OPEN' AND s.open_time<=? AND s.close_time>? ORDER BY s.open_time LIMIT 1 FOR UPDATE OF s
            """,
                topicId,
                now,
                now);
    }

    public Map<String, Object> findOpenShiftForTopic(String topicId, LocalDateTime now) {
        return optional(
                """
            SELECT s.shift_id,s.open_time,s.close_time,p.registration_start_date,p.registration_end_date
            FROM shift_topics st JOIN registration_shifts s USING(shift_id) JOIN research_periods p ON p.period_id=s.period_id
            WHERE st.topic_id=? AND s.status='OPEN' AND s.open_time<=? AND s.close_time>? ORDER BY s.open_time LIMIT 1
            """,
                topicId,
                now,
                now);
    }

    // --- Registrations, Memberships & Idempotency ---
    public Map<String, Object> findIdempotencyRecord(String student, String operation, String key) {
        return optional(
                """
            SELECT target_resource_id,JSON_UNQUOTE(response_snapshot_json) AS response_id FROM idempotency_records
            WHERE student_id=? AND operation=? AND idempotency_key=? FOR UPDATE
            """,
                student,
                operation,
                key);
    }

    public void saveIdempotencyRecord(
            String id, String student, String operation, String key, String target, String response) {
        run(
                """
            INSERT INTO idempotency_records(record_id,student_id,operation,idempotency_key,target_resource_id,response_snapshot_json)
            VALUES(?,?,?,?,?,?)
            """,
                id,
                student,
                operation,
                key,
                target,
                encode(response));
    }

    public boolean hasAcceptedTopic(String studentId) {
        return count(
                        """
            SELECT EXISTS (
                SELECT 1 FROM student_period_memberships m JOIN research_periods p USING(period_id)
                WHERE m.student_id=? AND m.is_active AND p.status<>'SUMMARIZED'
            ) OR EXISTS (
                SELECT 1 FROM topic_registrations r JOIN research_periods p USING(period_id)
                WHERE r.student_id=? AND r.status='APPROVED' AND p.status<>'SUMMARIZED'
            )
            """,
                        studentId,
                        studentId)
                > 0;
    }

    public boolean existsActiveRegistrationForTopic(String topicId, String studentId) {
        return count(
                        """
            SELECT EXISTS (
                SELECT 1 FROM topic_registrations WHERE topic_id=? AND student_id=? AND status IN ('PENDING','APPROVED')
            )
            """,
                        topicId,
                        studentId)
                > 0;
    }

    public void insertRegistration(
            String registrationId,
            String topicId,
            String studentId,
            String periodId,
            Map<String, Object> snapshot,
            String exceptionReason) {
        run(
                """
            INSERT INTO topic_registrations(registration_id,topic_id,student_id,period_id,profile_snapshot_json,exception_reason)
            VALUES(?,?,?,?,?,?)
            """,
                registrationId,
                topicId,
                studentId,
                periodId,
                encode(snapshot),
                exceptionReason);
    }

    public List<Map<String, Object>> findRegistrationsByStudent(String studentId) {
        return list(
                """
            SELECT r.registration_id,r.status,r.registered_at,r.rejection_or_cancel_reason,r.exception_reason,r.review_note,t.topic_id,t.topic_code,t.title
            FROM topic_registrations r JOIN research_topics t USING(topic_id) WHERE r.student_id=? ORDER BY r.registered_at DESC
            """,
                studentId);
    }

    private static final String APPLICANT_DETAILS =
            """
            SELECT r.registration_id,r.status,r.registered_at,r.rejection_or_cancel_reason,r.profile_snapshot_json,r.exception_reason,r.review_note,
            r.student_id,t.topic_id,t.topic_code,t.title,a.full_name
            FROM topic_registrations r JOIN research_topics t USING(topic_id) JOIN accounts a ON a.account_id=r.student_id
            """;

    public List<Map<String, Object>> findApplicantsBySupervisor(String lecturerId) {
        return list(APPLICANT_DETAILS + " WHERE t.supervisor_id=? ORDER BY r.registered_at DESC", lecturerId);
    }

    public Map<String, Object> findApplicant(String registrationId) {
        return one(APPLICANT_DETAILS + " WHERE r.registration_id=?", registrationId);
    }

    public Map<String, Object> findApplicantCvMeta(String registrationId) {
        return one(
                """
            SELECT t.supervisor_id,p.profile_id,JSON_UNQUOTE(JSON_EXTRACT(r.profile_snapshot_json,'$.cv_file_id')) AS submitted_cv
            FROM topic_registrations r JOIN research_topics t USING(topic_id)
            JOIN student_profiles p ON p.account_id=r.student_id WHERE r.registration_id=?
            """,
                registrationId);
    }

    public Map<String, Object> findRegistrationRef(String registrationId) {
        return one("SELECT student_id,topic_id FROM topic_registrations WHERE registration_id=?", registrationId);
    }

    public Map<String, Object> lockRegistration(String registrationId) {
        return one("SELECT status FROM topic_registrations WHERE registration_id=? FOR UPDATE", registrationId);
    }

    public void updateRegistrationStatus(String registrationId, String status, LocalDateTime at, String reason) {
        run(
                "UPDATE topic_registrations SET status=?,approved_or_rejected_at=?,rejection_or_cancel_reason=? WHERE registration_id=?",
                status,
                at,
                reason,
                registrationId);
    }

    public void saveRegistrationReview(String registrationId, String reviewNote) {
        run("UPDATE topic_registrations SET review_note=? WHERE registration_id=?", reviewNote, registrationId);
    }

    public void saveMembership(String membershipId, String studentId, String periodId, String topicId) {
        run(
                "INSERT INTO student_period_memberships(membership_id,student_id,period_id,topic_id) VALUES(?,?,?,?)",
                membershipId,
                studentId,
                periodId,
                topicId);
    }

    public void deactivateMembership(String studentId, String topicId) {
        run(
                "UPDATE student_period_memberships SET is_active=FALSE WHERE student_id=? AND topic_id=? AND is_active",
                studentId,
                topicId);
    }

    public void cancelOtherPendingRegistrations(String studentId) {
        run(
                """
            UPDATE topic_registrations SET status='CANCELLED',approved_or_rejected_at=CURRENT_TIMESTAMP(3),
            rejection_or_cancel_reason='Sinh viên đã được duyệt vào đề tài khác.'
            WHERE student_id=? AND status='PENDING'
            """,
                studentId);
    }

    public List<String> findPendingStudentsForTopicForUpdate(String topicId) {
        return strings(
                "SELECT student_id FROM topic_registrations WHERE topic_id=? AND status='PENDING' FOR UPDATE", topicId);
    }

    public void rejectRemainingPendingForTopic(String topicId, String reason) {
        run(
                """
            UPDATE topic_registrations SET status='REJECTED',approved_or_rejected_at=CURRENT_TIMESTAMP(3),
            rejection_or_cancel_reason=? WHERE topic_id=? AND status='PENDING'
            """,
                reason,
                topicId);
    }

    public List<String> findPendingStudentsInShift(String shiftId) {
        return strings(
                """
            SELECT DISTINCT r.student_id FROM topic_registrations r JOIN shift_topics st USING(topic_id)
            WHERE st.shift_id=? AND r.status='PENDING'
            """,
                shiftId);
    }

    public void cancelPendingRegistrationsInShift(String shiftId, String reason) {
        run(
                """
            UPDATE topic_registrations r JOIN shift_topics st USING(topic_id)
            SET r.status='CANCELLED',r.rejection_or_cancel_reason=?,r.approved_or_rejected_at=CURRENT_TIMESTAMP(3)
            WHERE st.shift_id=? AND r.status='PENDING'
            """,
                reason,
                shiftId);
    }

    public void rejectPendingRegistrationsInShift(String shiftId, String reason) {
        run(
                """
            UPDATE topic_registrations r JOIN shift_topics st USING(topic_id) SET r.status='REJECTED',
            r.rejection_or_cancel_reason=?,r.approved_or_rejected_at=CURRENT_TIMESTAMP(3)
            WHERE st.shift_id=? AND r.status='PENDING'
            """,
                reason,
                shiftId);
    }

    public List<String> findSupervisorsInShift(String shiftId) {
        return strings(
                """
            SELECT DISTINCT t.supervisor_id FROM shift_topics st JOIN research_topics t USING(topic_id) WHERE st.shift_id=?
            """,
                shiftId);
    }

    public List<Map<String, Object>> findActiveMembersForTopic(String topicId) {
        return list(
                """
            SELECT m.student_id,a.full_name,p.student_code FROM student_period_memberships m
            JOIN accounts a ON a.account_id=m.student_id JOIN student_profiles p ON p.account_id=m.student_id
            WHERE m.topic_id=? AND m.is_active ORDER BY p.student_code
            """,
                topicId);
    }

    public List<String> findActiveMemberIds(String topicId) {
        return strings(
                "SELECT student_id FROM student_period_memberships WHERE topic_id=? AND is_active ORDER BY joined_at,student_id",
                topicId);
    }

    public List<String> findActiveMemberIdsForActiveAccounts(String topicId) {
        return strings(
                """
            SELECT m.student_id FROM student_period_memberships m JOIN accounts a ON a.account_id=m.student_id
            WHERE m.topic_id=? AND m.is_active AND a.status='ACTIVE' ORDER BY m.student_id
            """,
                topicId);
    }

    public List<String> findActiveMemberNames(String topicId) {
        return strings(
                """
            SELECT a.full_name FROM student_period_memberships m JOIN accounts a ON a.account_id=m.student_id
            WHERE m.topic_id=? AND m.is_active ORDER BY a.full_name,m.student_id
            """,
                topicId);
    }

    public List<Map<String, Object>> findActiveMemberProfilesForTopic(String topicId) {
        return list(
                """
            SELECT m.student_id,a.full_name,a.email,p.student_code,p.class_name,p.academic_year,p.gpa,p.cpa,
            p.phone_number,p.skills_json,p.research_interests_json,p.experiences,p.cv_file_id,
            (SELECT r.registration_id FROM topic_registrations r
             WHERE r.topic_id=m.topic_id AND r.student_id=m.student_id AND r.status='APPROVED'
             ORDER BY r.registered_at DESC LIMIT 1) AS registration_id
            FROM student_period_memberships m
            JOIN accounts a ON a.account_id=m.student_id
            LEFT JOIN student_profiles p ON p.account_id=m.student_id
            WHERE m.topic_id=? AND m.is_active
            ORDER BY a.full_name,m.student_id
            """,
                topicId);
    }

    public boolean member(String account, String topic) {
        return count(
                        "SELECT COUNT(*) FROM student_period_memberships WHERE student_id=? AND topic_id=? AND is_active",
                        account,
                        topic)
                > 0;
    }

    public List<Map<String, Object>> findMessages(String topicId, long before) {
        return list(
                """
            SELECT m.message_id,m.sender_id,a.full_name AS sender_name,m.body,m.sent_at,
                f.original_file_name,f.content_type,f.size_bytes
            FROM research_topic_messages m JOIN accounts a ON a.account_id=m.sender_id
            LEFT JOIN attachment_metadata f ON f.file_id=m.attachment_file_id
              AND f.scan_status='CLEAN' AND f.storage_status='AVAILABLE'
            WHERE m.topic_id=? AND m.message_id<? ORDER BY m.message_id DESC LIMIT 50
            """,
                topicId,
                before);
    }

    public long insertMessage(String topicId, String senderId, String body, String fileId) {
        var key = new GeneratedKeyHolder();
        jdbc.update(
                connection -> {
                    var insert = connection.prepareStatement(
                            """
                INSERT INTO research_topic_messages(topic_id,sender_id,body,attachment_file_id) VALUES(?,?,?,?)
                """,
                            Statement.RETURN_GENERATED_KEYS);
                    insert.setString(1, topicId);
                    insert.setString(2, senderId);
                    insert.setString(3, body);
                    insert.setString(4, fileId);
                    return insert;
                },
                key);
        return Objects.requireNonNull(key.getKey()).longValue();
    }

    public String findMessageAttachmentId(String topicId, long messageId) {
        return (String) one(
                        """
            SELECT attachment_file_id FROM research_topic_messages
            WHERE topic_id=? AND message_id=? AND attachment_file_id IS NOT NULL
            """,
                        topicId,
                        messageId)
                .get("attachment_file_id");
    }

    public List<String> findChatRecipients(String topicId, String senderId) {
        return strings(
                """
            SELECT DISTINCT a.account_id FROM (
                SELECT supervisor_id AS account_id,'LECTURER' AS role_code FROM research_topics WHERE topic_id=?
                UNION ALL
                SELECT student_id,'STUDENT' FROM student_period_memberships WHERE topic_id=? AND is_active
            ) participants JOIN accounts a USING(account_id) JOIN account_roles ar USING(account_id)
            JOIN roles r ON r.role_id=ar.role_id AND r.role_code=participants.role_code
            WHERE a.status='ACTIVE' AND a.account_id<>?
            """,
                topicId,
                topicId,
                senderId);
    }

    public boolean isStudentSupervisedBy(String studentId, String lecturerId) {
        return count(
                        """
            SELECT COUNT(*) FROM student_period_memberships m JOIN research_topics t USING(topic_id)
            WHERE m.student_id=? AND m.is_active AND t.supervisor_id=?
            """,
                        studentId,
                        lecturerId)
                > 0;
    }

    // --- Progress Reports ---
    public List<Map<String, Object>> findReportAssignments(String topicId) {
        return list(
                """
            SELECT assignment_id,title,requirements,due_at FROM report_assignments
            WHERE topic_id=? ORDER BY due_at,assignment_id
            """,
                topicId);
    }

    public List<Map<String, Object>> findReportAssignmentSubmissions(String topicId) {
        return list(
                """
            SELECT s.submission_id,s.assignment_id,s.submitted_at,s.submission_status,a.full_name AS submitted_name,f.original_file_name
            FROM report_assignment_submissions s JOIN report_assignments r USING(assignment_id)
            JOIN accounts a ON a.account_id=s.submitted_by JOIN attachment_metadata f ON f.file_id=s.attachment_file_id
            WHERE r.topic_id=? ORDER BY s.submitted_at DESC,s.submission_id DESC
            """,
                topicId);
    }

    public void insertReportAssignment(
            String assignmentId, String topicId, String title, String requirements, LocalDateTime dueAt) {
        run(
                "INSERT INTO report_assignments(assignment_id,topic_id,title,requirements,due_at) VALUES(?,?,?,?,?)",
                assignmentId,
                topicId,
                title,
                requirements,
                dueAt);
    }

    public Map<String, Object> findReportAssignment(String topicId, String assignmentId) {
        return one(
                "SELECT title,due_at FROM report_assignments WHERE topic_id=? AND assignment_id=?",
                topicId,
                assignmentId);
    }

    public Map<String, Object> findReportAssignmentSubmissionByKey(String assignmentId, String studentId, String key) {
        return optional(
                """
            SELECT submission_id FROM report_assignment_submissions WHERE assignment_id=? AND submitted_by=? AND request_key=?
            """,
                assignmentId,
                studentId,
                key);
    }

    public void insertReportAssignmentSubmission(
            String submissionId,
            String assignmentId,
            String studentId,
            String fileId,
            LocalDateTime submittedAt,
            String status,
            String key) {
        run(
                """
            INSERT INTO report_assignment_submissions(submission_id,assignment_id,submitted_by,attachment_file_id,
            submitted_at,submission_status,request_key) VALUES(?,?,?,?,?,?,?)
            """,
                submissionId,
                assignmentId,
                studentId,
                fileId,
                submittedAt,
                status,
                key);
    }

    public String findReportAssignmentSubmissionFile(String topicId, String assignmentId, String submissionId) {
        return (String) one(
                        """
            SELECT s.attachment_file_id FROM report_assignment_submissions s JOIN report_assignments r USING(assignment_id)
            WHERE r.topic_id=? AND s.assignment_id=? AND s.submission_id=?
            """,
                        topicId,
                        assignmentId,
                        submissionId)
                .get("attachment_file_id");
    }

    public List<Map<String, Object>> findStudentActiveTopics(String studentId) {
        return list(
                """
            SELECT t.topic_id,t.topic_code,t.title,t.status,t.supervisor_id,a.full_name AS supervisor_name,
            p.report_deadline,p.defense_date,t.period_id
            FROM research_topics t JOIN research_periods p USING(period_id) JOIN student_period_memberships m USING(topic_id)
            JOIN accounts a ON a.account_id=t.supervisor_id WHERE m.student_id=? AND m.is_active ORDER BY t.topic_code
            """,
                studentId);
    }

    private static final String REPORT_DETAILS =
            """
            SELECT r.report_id,r.topic_id,r.report_type,r.phase_number,r.progress_note,r.attachment_file_id,r.submitted_at,
            r.lecturer_comment,r.process_score,r.submission_status,r.version_no,t.title,a.full_name AS submitted_name,p.report_deadline
            FROM progress_reports r JOIN research_topics t USING(topic_id) JOIN research_periods p USING(period_id)
            JOIN accounts a ON a.account_id=r.submitted_by
            """;

    public List<Map<String, Object>> findReportsByActor(String actorId, boolean staff, String topicId) {
        String scope = staff
                ? "t.supervisor_id=?"
                : """
            EXISTS(SELECT 1 FROM student_period_memberships m WHERE m.topic_id=t.topic_id AND m.student_id=? AND m.is_active)
            """;
        return list(
                REPORT_DETAILS + " WHERE " + scope
                        + " AND (? IS NULL OR r.topic_id=?) ORDER BY r.submitted_at DESC LIMIT 150",
                actorId,
                topicId,
                topicId);
    }

    public Map<String, Object> findReportDetail(String reportId) {
        return one(REPORT_DETAILS + " WHERE r.report_id=?", reportId);
    }

    public Map<String, Object> findLatestReportForUpdate(String topicId, String reportType, int phaseNumber) {
        return optional(
                """
            SELECT report_id,version_no,submission_status FROM progress_reports WHERE topic_id=? AND report_type=? AND phase_number=?
            ORDER BY version_no DESC LIMIT 1 FOR UPDATE
            """,
                topicId,
                reportType,
                phaseNumber);
    }

    public void updateProgressReportSubmission(
            String reportId,
            String submittedBy,
            String note,
            String fileId,
            LocalDateTime submittedAt,
            String status,
            int versionNo) {
        run(
                """
            UPDATE progress_reports SET submitted_by=?,progress_note=?,attachment_file_id=?,submitted_at=?,submission_status=?,version_no=?
            WHERE report_id=?
            """,
                submittedBy,
                note,
                fileId,
                submittedAt,
                status,
                versionNo,
                reportId);
    }

    public void insertProgressReport(
            String reportId,
            String topicId,
            String submittedBy,
            String reportType,
            int phaseNumber,
            String note,
            String fileId,
            LocalDateTime submittedAt,
            String status,
            int versionNo) {
        run(
                """
            INSERT INTO progress_reports(report_id,topic_id,submitted_by,report_type,phase_number,progress_note,
            attachment_file_id,submitted_at,submission_status,version_no) VALUES(?,?,?,?,?,?,?,?,?,?)
            """,
                reportId,
                topicId,
                submittedBy,
                reportType,
                phaseNumber,
                note,
                fileId,
                submittedAt,
                status,
                versionNo);
    }

    public Map<String, Object> findReportTopicId(String reportId) {
        return one("SELECT topic_id FROM progress_reports WHERE report_id=?", reportId);
    }

    public Map<String, Object> lockProgressReport(String reportId) {
        return one("SELECT * FROM progress_reports WHERE report_id=? FOR UPDATE", reportId);
    }

    public void updateProgressReportEvaluation(String reportId, BigDecimal score, String comment) {
        run(
                "UPDATE progress_reports SET process_score=?,lecturer_comment=?,submission_status='EVALUATED' WHERE report_id=?",
                score,
                comment,
                reportId);
    }

    public int countSubmittedPeriodicReports(String topicId) {
        return count(
                "SELECT COUNT(*) FROM progress_reports WHERE topic_id=? AND report_type='PERIODIC' AND attachment_file_id IS NOT NULL",
                topicId);
    }

    public int countReportsByTopic(String topicId) {
        return count("SELECT COUNT(*) FROM progress_reports WHERE topic_id=?", topicId);
    }

    public int countReportAssignmentSubmissionsByTopic(String topicId) {
        return count(
                """
            SELECT COUNT(*) FROM report_assignment_submissions s JOIN report_assignments r USING(assignment_id)
            WHERE r.topic_id=?
            """,
                topicId);
    }

    public List<Map<String, Object>> findReportsByTopic(String topicId) {
        return list(REPORT_DETAILS + " WHERE r.topic_id=? ORDER BY r.submitted_at DESC LIMIT 150", topicId);
    }

    public Map<String, Object> findReportDownloadMeta(String reportId) {
        return one(
                """
            SELECT r.topic_id,r.attachment_file_id,t.supervisor_id FROM progress_reports r
            JOIN research_topics t USING(topic_id) WHERE r.report_id=?
            """,
                reportId);
    }

    public List<Map<String, Object>> findDefenseFinalReports(String topicId) {
        return list(
                """
            SELECT r.report_id,r.attachment_file_id,r.submitted_at,a.original_file_name
            FROM progress_reports r JOIN attachment_metadata a ON a.file_id=r.attachment_file_id
            WHERE r.topic_id=? AND r.report_type='FINAL' ORDER BY r.submitted_at DESC
            """,
                topicId);
    }

    public Map<String, Object> findFinalReportIdByFile(String topicId, String fileId) {
        return one(
                "SELECT report_id FROM progress_reports WHERE topic_id=? AND attachment_file_id=? AND report_type='FINAL'",
                topicId,
                fileId);
    }

    public boolean existsReportForPhaseForUpdate(String topicId, String reportType) {
        return optional(
                        "SELECT report_id FROM progress_reports WHERE topic_id=? AND report_type=? AND phase_number=1 LIMIT 1 FOR UPDATE",
                        topicId,
                        reportType)
                != null;
    }

    public void insertNotSubmittedReport(String reportId, String topicId, String studentId, String reportType) {
        run(
                """
            INSERT INTO progress_reports(report_id,topic_id,submitted_by,report_type,phase_number,submission_status)
            VALUES(?,?,?,?,1,'NOT_SUBMITTED')
            """,
                reportId,
                topicId,
                studentId,
                reportType);
    }
}
