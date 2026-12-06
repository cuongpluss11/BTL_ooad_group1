package vn.edu.vnu.uet.nckh.subsystem.notification;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Component
class NotificationWorker {
    private final InteractionDB db;
    private final SseEmitterRegistry sse;
    private final JavaMailSender mail;
    private final Clock clock;

    NotificationWorker(InteractionDB db, SseEmitterRegistry sse, JavaMailSender mail, Clock clock) {
        this.db = db; this.sse = sse; this.mail = mail; this.clock = clock;
    }

    @Scheduled(fixedDelay = 250, initialDelay = 1500)
    void publishWeb() { dispatch("WEB"); }

    @Scheduled(fixedDelay = 750, initialDelay = 1500)
    void publishMail() { dispatch("EMAIL"); }

    private void dispatch(String channel) {
        var now = LocalDateTime.now(clock);
        db.run("UPDATE outbox_events SET status='PENDING' WHERE channel=? AND status='IN_PROGRESS' AND next_retry_at<=?",channel,now);
        var rows = db.list("""
            SELECT event_id,notification_id,account_id,retry_count FROM outbox_events
            WHERE channel=? AND status='PENDING' AND (next_retry_at IS NULL OR next_retry_at<=?) ORDER BY created_at LIMIT 24
            """, channel, now);
        for (var row : rows) {
            String ev = str(row,"event_id"), notification = str(row,"notification_id"), account = str(row,"account_id");
            if (db.run("""
                UPDATE outbox_events SET status='IN_PROGRESS',next_retry_at=?
                WHERE event_id=? AND status='PENDING'
                """, now.plusMinutes(10),ev) != 1) continue;
            try {
                var msg = db.optional("""
                    SELECT n.title,n.content,a.email FROM notifications n JOIN accounts a ON a.account_id=?
                    WHERE n.notification_id=? AND n.is_revoked=FALSE AND a.status='ACTIVE'
                    """, account, notification);
                if (msg == null) {
                    finish(ev,notification,account,channel,"CANCELLED");
                } else {
                    if (channel.equals("WEB")) sse.publish(account,"notification",notification);
                    else {
                        var email = new SimpleMailMessage();
                        email.setFrom("nckh@uet.demo");
                        email.setTo(str(msg,"email"));
                        email.setSubject(str(msg,"title"));
                        email.setText(str(msg,"content"));
                        mail.send(email);
                    }
                    finish(ev,notification,account,channel,"DELIVERED");
                }
            } catch (RuntimeException error) {
                int attempts = number(row,"retry_count") + 1;
                if (attempts >= 5) finish(ev,notification,account,channel,"FAILED");
                else db.run("""
                    UPDATE outbox_events SET status='PENDING',retry_count=?,next_retry_at=?
                    WHERE event_id=? AND status='IN_PROGRESS'
                    """,attempts,now.plusSeconds(1L << attempts),ev);
            }
        }
    }

    private void finish(String ev, String notification, String account, String channel, String status) {
        String field = channel.equals("WEB") ? "web_delivery_status" : "email_delivery_status";
        db.run("""
            UPDATE outbox_events o JOIN notification_recipients r USING(notification_id,account_id)
            SET o.status=?,o.next_retry_at=NULL,r.%s=? WHERE o.event_id=? AND o.status='IN_PROGRESS'
            """.formatted(field),status,status,ev);
    }
}
