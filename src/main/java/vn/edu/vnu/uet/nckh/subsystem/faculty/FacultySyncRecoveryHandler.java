package vn.edu.vnu.uet.nckh.subsystem.faculty;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Component
class FacultySyncRecoveryHandler {
    private final AdminDB db;
    private final UserDB users;
    private final IAuditLogSystem audit;
    private final INotificationSystem notifications;
    private final Clock clock;

    FacultySyncRecoveryHandler(
            AdminDB db, UserDB users, IAuditLogSystem audit, INotificationSystem notifications, Clock clock) {
        this.db = db;
        this.users = users;
        this.audit = audit;
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional
    void finish(String task, String shift, LocalDateTime lease, int attempts, FacultyApiClient.Result result) {
        if (result.successful()) {
            if (db.updateFacultyTaskStatus(task, lease, "COMPLETED", attempts, null)) {
                audit.record(
                        null,
                        "FACULTY_SYNC_COMPLETED",
                        "FacultySyncTask",
                        task,
                        Map.of("shiftId", shift, "attempts", attempts));
            }
            return;
        }
        int failures = attempts + 1;
        if (result.retryable() && failures < 5) {
            var retry =
                    result.retryAt() == null ? LocalDateTime.now(clock).plusSeconds(1L << failures) : result.retryAt();
            db.updateFacultyTaskStatus(task, lease, "PENDING", failures, retry);
        } else if (db.updateFacultyTaskStatus(task, lease, "FAILED_INTERVENTION_REQUIRED", failures, null)) {
            audit.recordRejectedLog(new vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditEvent(
                    null,
                    null,
                    "FACULTY_SYNC_FAILED",
                    "FacultySyncTask",
                    task,
                    Map.of(),
                    Map.of("shiftId", shift, "status", result.status(), "attempts", failures)));
            var admins = users.activeWithRole("ADMIN");
            if (!admins.isEmpty())
                notifications.sendLinked(
                        null,
                        admins,
                        "Lỗi đồng bộ Hệ thống Khoa",
                        "Chưa gửi được danh sách sang Khoa (mã " + task + "). Mở mục Ca đăng ký để gửi lại.",
                        "BOTH",
                        "#shifts");
        }
    }
}
