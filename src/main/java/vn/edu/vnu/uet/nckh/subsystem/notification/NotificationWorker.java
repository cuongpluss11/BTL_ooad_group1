package vn.edu.vnu.uet.nckh.subsystem.notification;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;

@Component
class NotificationWorker {
    private final InteractionDB db;
    private final SsePublisherRegistry sse;
    private final EmailNotificationChannel emailChannel;
    private final OutboxRecoveryHandler recovery;
    private final Clock clock;

    NotificationWorker(
            InteractionDB db,
            SsePublisherRegistry sse,
            EmailNotificationChannel emailChannel,
            OutboxRecoveryHandler recovery,
            Clock clock) {
        this.db = db;
        this.sse = sse;
        this.emailChannel = emailChannel;
        this.recovery = recovery;
        this.clock = clock;
    }

    @Scheduled(fixedDelay = 250, initialDelay = 1500)
    void publishWeb() {
        dispatch("WEB");
    }

    @Scheduled(fixedDelay = 750, initialDelay = 1500)
    void publishMail() {
        dispatch("EMAIL");
    }

    private void dispatch(String channel) {
        var now = LocalDateTime.now(clock);
        recovery.recoverStuck(channel, now);
        var rows = db.claimPendingOutboxEvents(channel, now);
        for (var row : rows) {
            String ev = str(row, "event_id"),
                    notification = str(row, "notification_id"),
                    account = str(row, "account_id");
            if (!db.leaseOutboxEvent(ev, now.plusMinutes(10))) continue;
            try {
                var msg = db.findActiveDeliveryTarget(account, notification);
                if (msg == null) {
                    db.completeOutboxEvent(ev, channel, "CANCELLED");
                } else {
                    if ("WEB".equals(channel)) {
                        sse.publish(account, "notification", notification);
                    } else {
                        emailChannel.sendEmail(str(msg, "email"), str(msg, "title"), str(msg, "content"));
                    }
                    db.completeOutboxEvent(ev, channel, "DELIVERED");
                }
            } catch (RuntimeException error) {
                recovery.handleFailure(ev, channel, number(row, "retry_count") + 1, now);
            }
        }
    }
}
