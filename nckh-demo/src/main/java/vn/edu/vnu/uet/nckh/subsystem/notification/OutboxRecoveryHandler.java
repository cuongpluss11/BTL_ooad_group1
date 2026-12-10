package vn.edu.vnu.uet.nckh.subsystem.notification;

import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;

@Component
class OutboxRecoveryHandler {
    private final InteractionDB db;

    OutboxRecoveryHandler(InteractionDB db) {
        this.db = db;
    }

    void recoverStuck(String channel, LocalDateTime now) {
        db.recoverStuckOutboxEvents(channel, now);
    }

    void handleFailure(String eventId, String channel, int attempts, LocalDateTime now) {
        if (attempts >= 5) {
            db.completeOutboxEvent(eventId, channel, "FAILED");
        } else {
            db.requeueOutboxEvent(eventId, attempts, now.plusSeconds(1L << attempts));
        }
    }
}
