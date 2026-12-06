package vn.edu.vnu.uet.nckh.subsystem.notification;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Component
public class NotificationSystem implements INotificationSystem {
    private final InteractionDB db;
    private final SseEmitterRegistry registry;
    NotificationSystem(InteractionDB db, SseEmitterRegistry registry) { this.db = db; this.registry = registry; }

    @Override @Transactional
    public String send(String sender, Collection<String> recipients, String title, String content, String channel) {
        return stageNotification(null,sender,recipients,title,content,channel);
    }

    @Override @Transactional
    public String sendToResearchGroup(String topic, String sender, Collection<String> recipients, String title, String content) {
        return stageNotification(topic,sender,recipients,title,content,"WEB");
    }

    private String stageNotification(String topic,String sender,Collection<String> recipients,String title,String content,String channel) {
        String notification = id();
        db.run("INSERT INTO notifications(notification_id,sender_id,title,content,notification_type,research_topic_id) VALUES(?,?,?,?,?,?)",
            notification,sender,title,content,channel,topic);
        for (String account : recipients.stream().distinct().toList()) {
            db.run("""
                INSERT INTO notification_recipients(recipient_id,notification_id,account_id,web_delivery_status,email_delivery_status)
                VALUES(?,?,?,?,?)
                """, id(),notification,account,channel.equals("EMAIL") ? "SKIPPED" : "PENDING",channel.equals("WEB") ? "SKIPPED" : "PENDING");
            if (!channel.equals("EMAIL")) stage(notification, account, "WEB");
            if (!channel.equals("WEB")) stage(notification, account, "EMAIL");
        }
        return notification;
    }

    @Override public List<Map<String,Object>> researchGroupAnnouncements(String topic) {
        return db.list("""
            SELECT n.notification_id,n.title,n.content,n.sent_at,a.full_name AS sender_name
            FROM notifications n JOIN accounts a ON a.account_id=n.sender_id
            WHERE n.research_topic_id=? AND n.is_revoked=FALSE ORDER BY n.sent_at DESC,n.notification_id LIMIT 100
            """,topic);
    }

    private void stage(String notification, String account, String channel) {
        db.run("INSERT INTO outbox_events(event_id,notification_id,account_id,channel,payload_json) VALUES(?,?,?,?,?)",
            id(),notification,account,channel,db.encode(Map.of("notificationId",notification)));
    }

    @Override public List<Map<String,Object>> inbox(String account) {
        return db.list("""
            SELECT n.notification_id,n.title,n.content,n.sent_at,r.read_at,n.research_topic_id FROM notifications n
            JOIN notification_recipients r USING(notification_id)
            WHERE r.account_id=? AND n.is_revoked=FALSE AND n.notification_type<>'EMAIL'
            AND (n.research_topic_id IS NULL OR EXISTS(
                SELECT 1 FROM student_period_memberships m
                WHERE m.topic_id=n.research_topic_id AND m.student_id=r.account_id AND m.is_active
            )) ORDER BY n.sent_at DESC LIMIT 100
            """,account);
    }

    @Override public List<Map<String,Object>> sent(String sender) {
        return db.list("SELECT notification_id,title,content,sent_at,is_revoked FROM notifications WHERE sender_id=? ORDER BY sent_at DESC LIMIT 100", sender);
    }

    @Override public void read(String account, String id) {
        require(db.run("""
            UPDATE notification_recipients r JOIN notifications n USING(notification_id)
            SET r.read_at=COALESCE(r.read_at,CURRENT_TIMESTAMP(3))
            WHERE r.account_id=? AND r.notification_id=? AND n.is_revoked=FALSE
            """,account,id) > 0, HttpStatus.NOT_FOUND,"Không tìm thấy thông báo.");
    }

    @Override @Transactional
    public void revoke(String actor, String id) {
        db.one("SELECT notification_id FROM notifications WHERE notification_id=? FOR UPDATE",id);
        db.run("UPDATE notifications SET is_revoked=TRUE,revoked_at=CURRENT_TIMESTAMP(3) WHERE notification_id=? AND is_revoked=FALSE",id);
        db.run("UPDATE outbox_events SET status='CANCELLED' WHERE notification_id=? AND status IN ('PENDING','IN_PROGRESS')",id);
        db.run("""
            UPDATE notification_recipients SET
            web_delivery_status=IF(web_delivery_status='PENDING','CANCELLED',web_delivery_status),
            email_delivery_status=IF(email_delivery_status='PENDING','CANCELLED',email_delivery_status) WHERE notification_id=?
            """,id);
        var recipients = db.strings("SELECT account_id FROM notification_recipients WHERE notification_id=?",id);
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
            new org.springframework.transaction.support.TransactionSynchronization() {
                @Override public void afterCommit() {
                    recipients.forEach(account -> registry.publish(account, "revoked", id));
                }
            });
    }

    @Override public SseEmitter connect(String account, String sessionHash) { return registry.connect(account,sessionHash); }
    @Override public void closeAccount(String account) { registry.close(account, null); }
    @Override public void closeSession(String sessionHash) { registry.close(null, sessionHash); }
}
