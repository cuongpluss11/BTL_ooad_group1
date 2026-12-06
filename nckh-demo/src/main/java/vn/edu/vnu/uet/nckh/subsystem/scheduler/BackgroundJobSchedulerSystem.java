package vn.edu.vnu.uet.nckh.subsystem.scheduler;

import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IBackgroundJobSchedulerSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.id;

@Component
public class BackgroundJobSchedulerSystem implements IBackgroundJobSchedulerSystem {
    private final AdminDB db;
    BackgroundJobSchedulerSystem(AdminDB db) { this.db=db; }

    @Override public void schedule(String type, String target, LocalDateTime at, long version) {
        db.run("INSERT INTO scheduled_jobs(job_id,job_type,target_id,scheduled_at,schedule_version) VALUES(?,?,?,?,?)",
            id(),type,target,at,version);
    }

    @Override public void cancel(String target) {
        db.run("UPDATE scheduled_jobs SET status='CANCELLED' WHERE target_id=? AND status='PENDING'",target);
    }
}
