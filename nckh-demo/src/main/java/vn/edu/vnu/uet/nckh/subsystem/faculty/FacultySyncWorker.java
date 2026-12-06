package vn.edu.vnu.uet.nckh.subsystem.faculty;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Component
class FacultySyncWorker {
    private final AdminDB db;
    private final RestClient client;
    private final Clock clock;
    private final String base;
    FacultySyncWorker(AdminDB db, RestClient client, Clock clock, @Value("${nckh.faculty-url}") String base) {
        this.db = db; this.client = client; this.clock = clock; this.base = base;
    }

    @Scheduled(fixedDelay = 1000, initialDelay = 1500)
    void poll() {
        var now = LocalDateTime.now(clock);
        db.run("UPDATE faculty_sync_tasks SET status='PENDING' WHERE status='IN_PROGRESS' AND next_retry_at<=?",now);
        for (var row : db.list("""
            SELECT * FROM faculty_sync_tasks WHERE status='PENDING' AND (next_retry_at IS NULL OR next_retry_at<=?) LIMIT 10
            """,now)) {
            String task = str(row,"task_id");
            if (db.run("UPDATE faculty_sync_tasks SET status='IN_PROGRESS',next_retry_at=? WHERE task_id=? AND status='PENDING'",
                       now.plusMinutes(2),task) != 1) continue;
            int attempts = number(row,"retry_count");
            try {
                var result = client.post().uri(base + "/sync").contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key",str(row,"idempotency_key")).body(str(row,"approved_payload")).retrieve().toBodilessEntity();
                if (result.getStatusCode().is2xxSuccessful()) update(task,"COMPLETED",attempts,null);
                else failed(task,attempts+1,true,now);
            } catch (RestClientResponseException error) {
                int status = error.getStatusCode().value();
                failed(task,attempts+1,status >= 500 || status == 429 || status == 408,now);
            } catch (RestClientException error) {
                failed(task,attempts+1,true,now);
            }
        }
    }

    private void failed(String task, int attempts, boolean retryable, LocalDateTime now) {
        if (retryable && attempts < 5) update(task,"PENDING",attempts,now.plusSeconds(1L << attempts));
        else update(task,"FAILED_INTERVENTION_REQUIRED",attempts,null);
    }

    private void update(String task, String status, int attempts, LocalDateTime retry) {
        db.run("UPDATE faculty_sync_tasks SET status=?,retry_count=?,next_retry_at=? WHERE task_id=? AND status='IN_PROGRESS'",
            status,attempts,retry,task);
    }
}
