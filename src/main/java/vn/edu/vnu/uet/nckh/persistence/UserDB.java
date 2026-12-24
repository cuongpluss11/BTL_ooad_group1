package vn.edu.vnu.uet.nckh.persistence;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.vnu.uet.nckh.domain.enums.AccountStatusEnum;
import vn.edu.vnu.uet.nckh.domain.model.Account;

@Repository
public class UserDB extends SqlStore {
    UserDB(JdbcTemplate jdbc, ObjectMapper mapper) {
        super(jdbc, mapper);
    }

    public Map<String, Object> lock(String id) {
        return one("SELECT account_id, full_name, status FROM accounts WHERE account_id=? FOR UPDATE", id);
    }

    public Map<String, Object> findByUsername(String name) {
        return optional("SELECT * FROM accounts WHERE username=? FOR UPDATE", name);
    }

    public Account findAccountForLogin(String username) {
        var row = optional(
                """
            SELECT account_id,username,full_name,status,failed_login_attempts,failed_window_start,locked_until
            FROM accounts WHERE username=? FOR UPDATE
            """,
                username);
        return row == null
                ? null
                : new Account(
                        str(row, "account_id"),
                        str(row, "username"),
                        str(row, "full_name"),
                        AccountStatusEnum.valueOf(str(row, "status")),
                        new Account.LoginFailures(
                                number(row, "failed_login_attempts"),
                                time(row, "failed_window_start"),
                                time(row, "locked_until")));
    }

    public void saveLoginAttemptState(String id, Account.LoginFailures failures) {
        run(
                "UPDATE accounts SET failed_login_attempts=?,failed_window_start=?,locked_until=? WHERE account_id=?",
                failures.count(),
                failures.windowStart(),
                failures.lockedUntil(),
                id);
    }

    public String username(String id) {
        var row = optional("SELECT username FROM accounts WHERE account_id=?", id);
        return row == null ? null : str(row, "username");
    }

    public String email(String id) {
        var row = optional("SELECT email FROM accounts WHERE account_id=?", id);
        return row == null ? null : str(row, "email");
    }

    public List<String> roles(String id) {
        return strings(
                "SELECT r.role_code FROM account_roles a JOIN roles r USING(role_id) WHERE a.account_id=? ORDER BY r.role_code",
                id);
    }

    public List<String> activeWithRole(String role) {
        return strings(
                """
            SELECT a.account_id FROM accounts a JOIN account_roles ar USING(account_id)
            JOIN roles r USING(role_id) WHERE a.status='ACTIVE' AND r.role_code=?
            """,
                role);
    }

    public List<String> activeWithRoles(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) return List.of();
        String placeholders = String.join(",", Collections.nCopies(roleCodes.size(), "?"));
        return strings(
                """
            SELECT DISTINCT a.account_id FROM accounts a JOIN account_roles ar USING(account_id)
            JOIN roles r USING(role_id) WHERE a.status='ACTIVE' AND r.role_code IN (%s)
            """
                        .formatted(placeholders),
                roleCodes.toArray());
    }

    public List<String> activeAccountIds() {
        return strings("SELECT account_id FROM accounts WHERE status='ACTIVE'");
    }

    private static final String ACCOUNT_SUMMARY =
            """
            SELECT a.account_id,a.username,a.full_name,a.email,a.status,
            (SELECT GROUP_CONCAT(r.role_code ORDER BY r.role_code) FROM roles r JOIN account_roles x USING(role_id)
             WHERE x.account_id=a.account_id) roles
            FROM accounts a
            """;

    public List<Map<String, Object>> findAccountsByFilter(String q, String role, String status, int page) {
        return list(
                ACCOUNT_SUMMARY
                        + """
             WHERE (a.username LIKE ? OR a.full_name LIKE ?) AND (?='' OR a.status=?)
            AND (?='' OR EXISTS(SELECT 1 FROM account_roles y JOIN roles rr USING(role_id)
                 WHERE y.account_id=a.account_id AND rr.role_code=?))
            ORDER BY a.username LIMIT 50 OFFSET ?
            """,
                "%" + q + "%",
                "%" + q + "%",
                status,
                status,
                role,
                role,
                Math.clamp(page, 0, 1000) * 50);
    }

    public Map<String, Object> findAccountSummary(String accountId) {
        return one(ACCOUNT_SUMMARY + " WHERE a.account_id=?", accountId);
    }

    public void lockAdminRole() {
        one("SELECT role_id FROM roles WHERE role_code='ADMIN' FOR UPDATE");
    }

    public void saveAccountAndRoles(String accountId, String assignedBy, List<String> roleCodes) {
        run("DELETE FROM account_roles WHERE account_id=?", accountId);
        for (String role : roleCodes.stream().distinct().toList()) {
            run(
                    """
                INSERT INTO account_roles(account_role_id,account_id,role_id,assigned_by)
                SELECT ?,?,role_id,? FROM roles WHERE role_code=?
                """,
                    id(),
                    accountId,
                    assignedBy,
                    role);
        }
    }

    public void updateAccountStatus(String accountId, String status) {
        run(
                "UPDATE accounts SET status=?,locked_until=NULL,failed_login_attempts=0,failed_window_start=NULL WHERE account_id=?",
                status,
                accountId);
    }

    public List<Map<String, Object>> findAvailableCouncilMembers() {
        return list(
                """
            SELECT a.account_id,a.full_name FROM accounts a JOIN account_roles x USING(account_id)
            JOIN roles r USING(role_id) WHERE a.status='ACTIVE' AND r.role_code='COUNCIL_MEMBER' ORDER BY a.full_name
            """);
    }

    public Map<String, Object> findStudentProfileByAccountId(String accountId) {
        return one(
                """
            SELECT p.profile_id,p.student_code,p.class_name,p.academic_year,p.gpa,p.cpa,p.phone_number,p.skills_json,
            p.experiences,p.research_interests_json,p.cv_file_id,a.full_name,a.email FROM student_profiles p
            JOIN accounts a USING(account_id) WHERE p.account_id=?
            """,
                accountId);
    }

    public Map<String, Object> lockStudentProfileByAccountId(String accountId) {
        return one("SELECT profile_id FROM student_profiles WHERE account_id=? FOR UPDATE", accountId);
    }

    public Map<String, Object> findStudentProfileSnapshot(String accountId) {
        return one(
                """
            SELECT p.student_code,p.class_name,p.academic_year,p.gpa,p.cpa,p.phone_number,p.skills_json,
            p.experiences,p.research_interests_json,p.cv_file_id,a.full_name,a.email
            FROM student_profiles p JOIN accounts a USING(account_id) WHERE p.account_id=? FOR UPDATE OF p
            """,
                accountId);
    }

    public void updateReadOnlyAcademicFields(
            String accountId, String className, String academicYear, BigDecimal gpa, BigDecimal cpa) {
        run(
                "UPDATE student_profiles SET class_name=?,academic_year=?,gpa=?,cpa=? WHERE account_id=?",
                className,
                academicYear,
                gpa,
                cpa,
                accountId);
    }

    public void saveStudentProfile(
            String accountId,
            String phoneNumber,
            List<String> skills,
            String experiences,
            List<String> researchInterests) {
        run(
                "UPDATE student_profiles SET phone_number=?,skills_json=?,experiences=?,research_interests_json=? WHERE account_id=?",
                phoneNumber,
                skills == null ? null : encode(skills),
                experiences,
                researchInterests == null ? null : encode(researchInterests),
                accountId);
    }

    public void updateStudentCvFile(String accountId, String fileId) {
        run("UPDATE student_profiles SET cv_file_id=? WHERE account_id=?", fileId, accountId);
    }

    public Map<String, Object> findStaffScheduleNote(String lecturerId) {
        return optional(
                "SELECT general_schedule_note,available_slots_json FROM staff_profiles WHERE account_id=?", lecturerId);
    }

    public void upsertStaffScheduleNote(String staffProfileId, String lecturerId, String note, String slotsJson) {
        run(
                """
            INSERT INTO staff_profiles(staff_profile_id,account_id,general_schedule_note,available_slots_json) VALUES(?,?,?,?)
            ON DUPLICATE KEY UPDATE general_schedule_note=VALUES(general_schedule_note),
            available_slots_json=VALUES(available_slots_json)
            """,
                staffProfileId,
                lecturerId,
                note,
                slotsJson);
    }

    public void saveSession(String tokenHash, String accountId, List<String> roles, LocalDateTime lastAccessedAt) {
        run(
                "INSERT INTO user_sessions(session_token_hash,account_id,active_roles_json,last_accessed_at) VALUES(?,?,?,?)",
                tokenHash,
                accountId,
                encode(roles),
                lastAccessedAt);
    }

    public Map<String, Object> findActiveSession(String tokenHash, LocalDateTime cutoff) {
        return optional(
                """
            SELECT a.account_id,a.username,a.full_name,s.active_roles_json FROM user_sessions s
            JOIN accounts a ON a.account_id=s.account_id
            WHERE s.session_token_hash=? AND s.status='ACTIVE' AND a.status='ACTIVE' AND s.last_accessed_at>?
            """,
                tokenHash,
                cutoff);
    }

    public boolean touchSession(String tokenHash, LocalDateTime now, LocalDateTime cutoff) {
        return run(
                        """
            UPDATE user_sessions SET last_accessed_at=GREATEST(last_accessed_at,?)
            WHERE session_token_hash=? AND status='ACTIVE' AND last_accessed_at>?
            """,
                        now,
                        tokenHash,
                        cutoff)
                > 0;
    }

    public void revokeSession(String tokenHash, LocalDateTime now) {
        run(
                "UPDATE user_sessions SET status='REVOKED',revoked_at=? WHERE session_token_hash=? AND status='ACTIVE'",
                now,
                tokenHash);
    }

    public void revokeDbSessionsInTx(String accountId, LocalDateTime now) {
        run(
                "UPDATE user_sessions SET status='REVOKED',revoked_at=? WHERE account_id=? AND status='ACTIVE'",
                now,
                accountId);
    }
}
