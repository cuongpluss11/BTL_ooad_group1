package vn.edu.vnu.uet.nckh.subsystem.faculty;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;

@Component
class FacultySyncWorker {
    private final AdminDB db;
    private final FacultyApiClient client;
    private final FacultySyncRecoveryHandler recovery;
    private final IAuditLogSystem audit;
    private final Clock clock;

    FacultySyncWorker(
            AdminDB db,
            FacultyApiClient client,
            FacultySyncRecoveryHandler recovery,
            IAuditLogSystem audit,
            Clock clock) {
        this.db = db;
        this.client = client;
        this.recovery = recovery;
        this.audit = audit;
        this.clock = clock;
    }

    @Scheduled(fixedDelay = 1000, initialDelay = 1500)
    void poll() {
        var now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MILLIS);
        int recovered = db.recoverFacultyTasks(now);
        if (recovered > 0) {
            audit.record(
                    null,
                    "SYSTEM_FACULTY_SYNC_RECOVERED",
                    "FacultySyncTask",
                    null,
                    Map.of("recoveredCount", recovered));
        }
        for (var row : db.claimPendingFacultyTasks(now)) {
            String task = str(row, "task_id");
            var claimedAt = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MILLIS);
            var lease = claimedAt.plusMinutes(2);
            if (!db.leaseFacultyTask(task, claimedAt, lease)) continue;
            var result = client.sync(str(row, "idempotency_key"), str(row, "approved_payload"));
            recovery.finish(task, str(row, "shift_id"), lease, number(row, "retry_count"), result);
        }
    }
}
