package vn.edu.vnu.uet.nckh.subsystem.scheduler;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.ScheduledWorkflow;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Component
class ScheduledJobHandler {
    private final AdminDB db;
    private final Clock clock;
    private final ApplicationEventPublisher events;

    ScheduledJobHandler(AdminDB db, Clock clock, ApplicationEventPublisher events) {
        this.db=db; this.clock=clock; this.events=events;
    }

    @EventListener(ApplicationReadyEvent.class)
    void executeFallbackRecovery() {
        // Demo uses one backend node. Interrupted claims belong to the previous process.
        for (String table : java.util.List.of("scheduled_jobs","outbox_events","faculty_sync_tasks"))
            db.run("UPDATE "+table+" SET status='PENDING',next_retry_at=NULL WHERE status='IN_PROGRESS'");
        runDue();
    }

    @Scheduled(fixedDelay = 1000, initialDelay = 3000)
    void runDue() {
        var now=LocalDateTime.now(clock);
        var jobs=db.list("""
            SELECT * FROM scheduled_jobs WHERE status='PENDING' AND scheduled_at<=?
            AND (next_retry_at IS NULL OR next_retry_at<=?) ORDER BY scheduled_at,job_id LIMIT 30
            """,now,now);
        for (var job : jobs) {
            String jobId=str(job,"job_id");
            if (db.run("UPDATE scheduled_jobs SET status='IN_PROGRESS' WHERE status='PENDING' AND job_id=?",jobId)!=1) continue;
            int attempts=number(job,"retry_count")+1;
            try {
                events.publishEvent(new ScheduledWorkflow(str(job,"job_type"),str(job,"target_id"),
                    ((Number)job.get("schedule_version")).longValue()));
                db.run("UPDATE scheduled_jobs SET status='COMPLETED',next_retry_at=NULL WHERE job_id=?",jobId);
            } catch (RuntimeException error) {
                org.slf4j.LoggerFactory.getLogger(getClass()).warn("Không thể hoàn thành tác vụ {}",jobId,error);
                db.run("UPDATE scheduled_jobs SET status=?,retry_count=?,next_retry_at=? WHERE job_id=?",
                    attempts>=5?"FAILED":"PENDING",attempts,now.plusSeconds(1L<<attempts),jobId);
            }
        }
    }
}
