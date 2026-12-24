package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.vnu.uet.nckh.domain.enums.ActorTypeEnum;
import vn.edu.vnu.uet.nckh.domain.model.Account.LockoutPolicy;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditEvent;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditLogFilter;

@Repository
public class AdminDB extends SqlStore {
    AdminDB(JdbcTemplate jdbc, ObjectMapper mapper) {
        super(jdbc, mapper);
    }

    public LockoutPolicy loginPolicy() {
        return new LockoutPolicy(
                getIntConfigValue("auth_max_failed_attempts", 5),
                getIntConfigValue("auth_failed_window_minutes", 5),
                getIntConfigValue("auth_lockout_minutes", 30));
    }

    public String lockLoginIpCounter(String key) {
        run(
                """
            INSERT INTO system_configs(config_key,config_value,data_type) VALUES(?,'0','COUNTER')
            ON DUPLICATE KEY UPDATE config_key=config_key
            """,
                key);
        return one("SELECT config_value FROM system_configs WHERE config_key=? FOR UPDATE", key)
                .get("config_value")
                .toString();
    }

    public void saveLoginIpCounter(String key, String value, LocalDateTime now) {
        run("UPDATE system_configs SET config_value=?,updated_at=? WHERE config_key=?", value, now, key);
    }

    public void trimExpiredLoginCounters() {
        run(
                "DELETE FROM system_configs WHERE data_type='COUNTER' AND config_key LIKE 'login_ip:%' AND updated_at < CURRENT_TIMESTAMP - INTERVAL 1 DAY");
    }

    public void insertAuditLog(
            String id, ActorTypeEnum actorType, String username, String activeRole, AuditEvent event, String outcome) {
        run(
                """
            INSERT INTO audit_logs(log_id,actor_type,actor_id,username,active_role,client_ip_address,action_name,
                target_entity_name,target_entity_id,previous_data_value,new_data_value,outcome)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,?)
            """,
                id,
                actorType.name(),
                event.actorId(),
                username,
                activeRole,
                event.clientIp(),
                event.action(),
                event.target(),
                event.targetId(),
                encode(event.previousData()),
                encode(event.newData()),
                outcome);
    }

    public List<Map<String, Object>> findAuditLogs(AuditLogFilter filter) {
        return list(
                """
            SELECT log_id,actor_type,actor_id,username,active_role,client_ip_address,action_name,
                target_entity_name,target_entity_id,previous_data_value,new_data_value,outcome,timestamp
            FROM audit_logs
            WHERE (? IS NULL OR action_name=?) AND (? IS NULL OR actor_id=?)
                AND (? IS NULL OR timestamp>=?) AND (? IS NULL OR timestamp<=?)
            ORDER BY timestamp DESC,log_id DESC LIMIT ? OFFSET ?
            """,
                filter.action(),
                filter.action(),
                filter.actorId(),
                filter.actorId(),
                filter.from(),
                filter.from(),
                filter.to(),
                filter.to(),
                filter.size(),
                filter.page() * filter.size());
    }

    public int countRecentAccessDenials(String actor, LocalDateTime since) {
        return count(
                "SELECT COUNT(*) FROM audit_logs WHERE actor_id=? AND action_name='ACCESS_DENIED' AND timestamp>=?",
                actor,
                since);
    }

    public void insertFacultySyncTask(String task, String shift, String payload, String key) {
        run(
                "INSERT INTO faculty_sync_tasks(task_id,shift_id,approved_payload,idempotency_key) VALUES(?,?,?,?)",
                task,
                shift,
                payload,
                key);
    }

    public int recoverFacultyTasks(LocalDateTime now) {
        return run(
                "UPDATE faculty_sync_tasks SET status='PENDING' WHERE status='IN_PROGRESS' AND next_retry_at<=?", now);
    }

    public List<Map<String, Object>> claimPendingFacultyTasks(LocalDateTime now) {
        return list(
                """
            SELECT * FROM faculty_sync_tasks WHERE status='PENDING' AND (next_retry_at IS NULL OR next_retry_at<=?)
            ORDER BY next_retry_at,task_id LIMIT 10
            """,
                now);
    }

    public boolean leaseFacultyTask(String task, LocalDateTime now, LocalDateTime lease) {
        return run(
                        """
            UPDATE faculty_sync_tasks SET status='IN_PROGRESS',next_retry_at=? WHERE task_id=?
            AND status='PENDING' AND (next_retry_at IS NULL OR next_retry_at<=?)
            """,
                        lease,
                        task,
                        now)
                == 1;
    }

    public boolean updateFacultyTaskStatus(
            String task, LocalDateTime lease, String status, int attempts, LocalDateTime retry) {
        return run(
                        """
            UPDATE faculty_sync_tasks SET status=?,retry_count=?,next_retry_at=?
            WHERE task_id=? AND status='IN_PROGRESS' AND next_retry_at=?
            """,
                        status,
                        attempts,
                        retry,
                        task,
                        lease)
                == 1;
    }

    public boolean requeueFacultyTask(String task) {
        one("SELECT task_id FROM faculty_sync_tasks WHERE task_id=?", task);
        return run(
                        """
            UPDATE faculty_sync_tasks SET status='PENDING',retry_count=0,next_retry_at=NULL
            WHERE task_id=? AND status='FAILED_INTERVENTION_REQUIRED'
            """,
                        task)
                == 1;
    }

    public List<Map<String, Object>> listFacultyTasks() {
        return list(
                """
            SELECT task_id,shift_id,status,retry_count,next_retry_at,idempotency_key FROM faculty_sync_tasks
            ORDER BY status,task_id LIMIT 100
            """);
    }

    public Optional<String> getConfigValue(String key) {
        var row = optional("SELECT config_value FROM system_configs WHERE config_key=? AND data_type<>'COUNTER'", key);
        return row == null
                ? Optional.empty()
                : Optional.of(row.get("config_value").toString());
    }

    public int getIntConfigValue(String key, int fallback) {
        var row = optional("SELECT config_value FROM system_configs WHERE config_key=? AND data_type='INTEGER'", key);
        if (row == null) return fallback;
        try {
            int configured = Integer.parseInt(row.get("config_value").toString());
            return configured > 0 ? configured : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public void upsertConfigValue(String key, String value, String dataType, String description) {
        run(
                """
            INSERT INTO system_configs(config_key,config_value,data_type,description) VALUES(?,?,?,?)
            ON DUPLICATE KEY UPDATE config_value=VALUES(config_value)
            """,
                key,
                value,
                dataType,
                description);
    }

    public List<Map<String, Object>> listEditableConfigs() {
        return list(
                """
            SELECT config_key,config_value,data_type,description,updated_by_admin_id,updated_at
            FROM system_configs WHERE data_type<>'COUNTER' ORDER BY config_key
            """);
    }

    public Map<String, Object> findEditableConfigForUpdate(String key) {
        return one(
                """
            SELECT config_key,config_value,data_type,description,updated_by_admin_id,updated_at
            FROM system_configs WHERE config_key=? AND data_type<>'COUNTER' FOR UPDATE
            """,
                key);
    }

    public void updateEditableConfig(String key, String value, String adminId) {
        run(
                "UPDATE system_configs SET config_value=?,updated_by_admin_id=? WHERE config_key=? AND data_type<>'COUNTER'",
                value,
                adminId,
                key);
    }

    public void insertErrorReport(
            String reportId,
            String reporterAccountId,
            String senderEmail,
            String title,
            String description,
            String fileId) {
        run(
                """
            INSERT INTO system_error_reports(report_id,reporter_account_id,sender_email,title,error_description,attachment_file_id)
            VALUES(?,?,?,?,?,?)
            """,
                reportId,
                reporterAccountId,
                senderEmail,
                title,
                description,
                fileId);
    }

    public List<Map<String, Object>> listErrorReports(String status) {
        return list(
                """
            SELECT r.report_id,r.reporter_account_id,r.handler_admin_id,r.sender_email,r.title,r.error_description,
            r.attachment_file_id,r.admin_resolution,r.rejection_reason,r.created_at,r.resolved_at,r.status,
            rep.full_name AS reporter_name,adm.full_name AS handler_name
            FROM system_error_reports r
            LEFT JOIN accounts rep ON rep.account_id=r.reporter_account_id
            LEFT JOIN accounts adm ON adm.account_id=r.handler_admin_id
            WHERE (?='' OR r.status=?) ORDER BY r.created_at DESC LIMIT 100
            """,
                status,
                status);
    }

    public Map<String, Object> lockErrorReport(String reportId) {
        return one("SELECT * FROM system_error_reports WHERE report_id=? FOR UPDATE", reportId);
    }

    public Map<String, Object> findErrorReportFile(String reportId) {
        return one("SELECT report_id,attachment_file_id FROM system_error_reports WHERE report_id=?", reportId);
    }

    public void updateErrorReportStatus(
            String reportId,
            String handlerAdminId,
            String status,
            String resolution,
            String rejectionReason,
            LocalDateTime resolvedAt) {
        run(
                """
            UPDATE system_error_reports SET handler_admin_id=?,status=?,admin_resolution=?,rejection_reason=?,resolved_at=?
            WHERE report_id=?
            """,
                handlerAdminId,
                status,
                resolution,
                rejectionReason,
                resolvedAt,
                reportId);
    }

    public int countRecentReminders(String topicId, LocalDateTime since) {
        return count(
                """
            SELECT COUNT(*) FROM audit_logs WHERE action_name='REPORT_REMINDER_SENT' AND target_entity_id=? AND timestamp>=?
            """,
                topicId,
                since);
    }

    public void saveScheduledJob(
            String jobId, String jobType, String targetId, LocalDateTime scheduledAt, long version) {
        run(
                "INSERT INTO scheduled_jobs(job_id,job_type,target_id,scheduled_at,schedule_version) VALUES(?,?,?,?,?)",
                jobId,
                jobType,
                targetId,
                scheduledAt,
                version);
    }

    public void cancelPendingJobs(String targetId) {
        run("UPDATE scheduled_jobs SET status='CANCELLED' WHERE target_id=? AND status='PENDING'", targetId);
    }

    public int resetInterruptedJobs() {
        int total = 0;
        for (String table : List.of("scheduled_jobs", "outbox_events", "faculty_sync_tasks")) {
            total += run("UPDATE " + table + " SET status='PENDING',next_retry_at=NULL WHERE status='IN_PROGRESS'");
        }
        return total;
    }

    public int countOverduePendingJobs(LocalDateTime now) {
        return count("SELECT COUNT(*) FROM scheduled_jobs WHERE status='PENDING' AND scheduled_at<=?", now);
    }

    public List<Map<String, Object>> claimDueJobs(LocalDateTime now) {
        return list(
                """
            SELECT * FROM scheduled_jobs WHERE status='PENDING' AND scheduled_at<=?
            AND (next_retry_at IS NULL OR next_retry_at<=?) ORDER BY scheduled_at,job_id LIMIT 30
            """,
                now,
                now);
    }

    public boolean leaseScheduledJob(String jobId) {
        return run("UPDATE scheduled_jobs SET status='IN_PROGRESS' WHERE status='PENDING' AND job_id=?", jobId) == 1;
    }

    public void updateJobStatus(String jobId, String status, Integer attempts, LocalDateTime nextRetryAt) {
        if (attempts == null) {
            run("UPDATE scheduled_jobs SET status=?,next_retry_at=NULL WHERE job_id=?", status, jobId);
        } else {
            run(
                    "UPDATE scheduled_jobs SET status=?,retry_count=?,next_retry_at=? WHERE job_id=?",
                    status,
                    attempts,
                    nextRetryAt,
                    jobId);
        }
    }
}
