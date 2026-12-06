package vn.edu.vnu.uet.nckh.subsystem.faculty;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFacultyManagementSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Component
public class FacultyManagementSystem implements IFacultyManagementSystem {
    private final AdminDB db;
    FacultyManagementSystem(AdminDB db) { this.db = db; }

    @Override public String stage(String shiftId, long version, List<Map<String,Object>> approved) {
        String task = id();
        String key = "shift:" + shiftId + ":" + version;
        db.run("""
            INSERT INTO faculty_sync_tasks(task_id,shift_id,approved_payload,idempotency_key)
            VALUES(?,?,?,?)
            """, task,shiftId,db.encode(Map.of("shiftId",shiftId,"topics",approved)),key);
        return task;
    }

    @Override public void retrySync(String taskId) {
        db.one("SELECT task_id FROM faculty_sync_tasks WHERE task_id=?",taskId);
        require(db.run("""
            UPDATE faculty_sync_tasks SET status='PENDING',retry_count=0,next_retry_at=NULL
            WHERE task_id=? AND status IN ('FAILED_INTERVENTION_REQUIRED','PENDING') AND retry_count>0
            """,taskId) == 1,HttpStatus.CONFLICT,"Tác vụ chưa ở trạng thái có thể thử lại.");
    }

    @Override public List<Map<String,Object>> tasks() {
        return db.list("""
            SELECT task_id,shift_id,status,retry_count,next_retry_at,idempotency_key FROM faculty_sync_tasks
            ORDER BY status,task_id LIMIT 100
            """);
    }
}
