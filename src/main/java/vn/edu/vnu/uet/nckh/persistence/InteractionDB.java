package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InteractionDB extends SqlStore {
    InteractionDB(JdbcTemplate jdbc, ObjectMapper mapper) {
        super(jdbc, mapper);
    }

    // --- Appointments ---
    private static final String APPOINTMENT_DETAILS =
            """
            SELECT p.*,t.title,a.full_name AS student_name,b.full_name AS lecturer_name
            FROM appointments p JOIN research_topics t USING(topic_id)
            JOIN accounts a ON a.account_id=p.student_id JOIN accounts b ON b.account_id=p.lecturer_id
            """;

    public List<Map<String, Object>> findAppointmentsByParticipant(String accountId, boolean lecturer) {
        return list(
                APPOINTMENT_DETAILS + (lecturer ? " WHERE p.lecturer_id=?" : " WHERE p.student_id=?")
                        + " ORDER BY p.start_time DESC LIMIT 100",
                accountId);
    }

    public Map<String, Object> findAppointmentDetail(String appointmentId) {
        return one(APPOINTMENT_DETAILS + " WHERE p.appointment_id=?", appointmentId);
    }

    public void saveAppointment(
            String appointmentId,
            String topicId,
            String studentId,
            String lecturerId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String meetingMode,
            String location,
            String content) {
        run(
                """
            INSERT INTO appointments(appointment_id,topic_id,student_id,lecturer_id,start_time,end_time,meeting_mode,location_or_meeting_link,discussion_content)
            VALUES(?,?,?,?,?,?,?,?,?)
            """,
                appointmentId,
                topicId,
                studentId,
                lecturerId,
                startTime,
                endTime,
                meetingMode,
                location,
                content);
    }

    public Map<String, Object> findAppointmentParticipants(String appointmentId) {
        return one("SELECT student_id,lecturer_id FROM appointments WHERE appointment_id=?", appointmentId);
    }

    public Map<String, Object> findAppointmentByIdForUpdate(String appointmentId) {
        return one("SELECT * FROM appointments WHERE appointment_id=? FOR UPDATE", appointmentId);
    }

    public void updateAppointmentDecision(String appointmentId, String status, long version, String reason) {
        run(
                "UPDATE appointments SET status=?,schedule_version=?,rejection_reason=? WHERE appointment_id=?",
                status,
                version,
                reason,
                appointmentId);
    }

    public boolean existsConfirmedOverlap(
            String studentId, String lecturerId, LocalDateTime from, LocalDateTime until) {
        return optional(
                        """
            SELECT appointment_id FROM appointments WHERE (lecturer_id=? OR student_id=?) AND status='CONFIRMED'
            AND start_time<? AND end_time>? LIMIT 1 FOR UPDATE
            """,
                        lecturerId,
                        studentId,
                        until,
                        from)
                != null;
    }

    public boolean existsPendingOverlap(String studentId, LocalDateTime from, LocalDateTime until) {
        return optional(
                        """
            SELECT appointment_id FROM appointments WHERE student_id=? AND status='PENDING'
            AND start_time<? AND end_time>? LIMIT 1
            """,
                        studentId,
                        until,
                        from)
                != null;
    }

    public void markAppointmentReminderSent(String appointmentId) {
        run("UPDATE appointments SET is_reminder_sent=TRUE WHERE appointment_id=?", appointmentId);
    }

    // --- Notifications & Outbox ---
    public void saveNotification(
            String notificationId,
            String senderId,
            String title,
            String content,
            String channel,
            String topicId,
            Long chatMessageId,
            String target) {
        run(
                """
            INSERT INTO notifications(notification_id,sender_id,title,content,notification_type,research_topic_id,research_chat_message_id,target_path)
            VALUES(?,?,?,?,?,?,?,?)
            """,
                notificationId,
                senderId,
                title,
                content,
                channel,
                topicId,
                chatMessageId,
                target);
    }

    public void saveNotificationRecipient(
            String recipientId, String notificationId, String accountId, String webStatus, String emailStatus) {
        run(
                """
            INSERT INTO notification_recipients(recipient_id,notification_id,account_id,web_delivery_status,email_delivery_status)
            VALUES(?,?,?,?,?)
            """,
                recipientId,
                notificationId,
                accountId,
                webStatus,
                emailStatus);
    }

    public void stageOutboxEvent(String eventId, String notificationId, String accountId, String channel) {
        run(
                "INSERT INTO outbox_events(event_id,notification_id,account_id,channel,payload_json) VALUES(?,?,?,?,?)",
                eventId,
                notificationId,
                accountId,
                channel,
                encode(Map.of("notificationId", notificationId)));
    }

    public List<Map<String, Object>> findGroupAnnouncements(String topicId) {
        return list(
                """
            SELECT n.notification_id,n.title,n.content,n.sent_at,a.full_name AS sender_name
            FROM notifications n JOIN accounts a ON a.account_id=n.sender_id
            WHERE n.research_topic_id=? AND n.research_chat_message_id IS NULL AND n.is_revoked=FALSE
            ORDER BY n.sent_at DESC,n.notification_id LIMIT 100
            """,
                topicId);
    }

    public List<Map<String, Object>> findInboxByAccount(String accountId) {
        return list(
                """
            SELECT n.notification_id,n.title,n.content,n.sent_at,r.read_at,n.research_topic_id,n.research_chat_message_id,n.target_path FROM notifications n
            JOIN notification_recipients r USING(notification_id)
            WHERE r.account_id=? AND n.is_revoked=FALSE AND n.notification_type<>'EMAIL'
            AND (n.research_topic_id IS NULL OR EXISTS(
                SELECT 1 FROM student_period_memberships m
                WHERE m.topic_id=n.research_topic_id AND m.student_id=r.account_id AND m.is_active
                    AND (n.research_chat_message_id IS NULL OR EXISTS(
                        SELECT 1 FROM account_roles ar JOIN roles ro USING(role_id)
                        WHERE ar.account_id=r.account_id AND ro.role_code='STUDENT'
                    ))
            ) OR (n.research_chat_message_id IS NOT NULL AND EXISTS(
                SELECT 1 FROM research_topics t JOIN account_roles ar ON ar.account_id=t.supervisor_id
                JOIN roles ro ON ro.role_id=ar.role_id AND ro.role_code='LECTURER'
                WHERE t.topic_id=n.research_topic_id AND t.supervisor_id=r.account_id
            ))) ORDER BY n.sent_at DESC,n.notification_id DESC LIMIT 100
            """,
                accountId);
    }

    public List<Map<String, Object>> findSentBySender(String senderId) {
        return list(
                """
            SELECT notification_id,title,content,sent_at,is_revoked FROM notifications
            WHERE sender_id=? AND research_chat_message_id IS NULL ORDER BY sent_at DESC LIMIT 100
            """,
                senderId);
    }

    public boolean markRecipientRead(String accountId, String notificationId) {
        return run(
                        """
            UPDATE notification_recipients r JOIN notifications n USING(notification_id)
            SET r.read_at=COALESCE(r.read_at,CURRENT_TIMESTAMP(3))
            WHERE r.account_id=? AND r.notification_id=? AND n.is_revoked=FALSE
            """,
                        accountId,
                        notificationId)
                > 0;
    }

    public List<String> markNotificationRevoked(String notificationId) {
        one("SELECT notification_id FROM notifications WHERE notification_id=? FOR UPDATE", notificationId);
        run(
                "UPDATE notifications SET is_revoked=TRUE,revoked_at=CURRENT_TIMESTAMP(3) WHERE notification_id=? AND is_revoked=FALSE",
                notificationId);
        run(
                "UPDATE outbox_events SET status='CANCELLED' WHERE notification_id=? AND status IN ('PENDING','IN_PROGRESS')",
                notificationId);
        run(
                """
            UPDATE notification_recipients SET
            web_delivery_status=IF(web_delivery_status='PENDING','CANCELLED',web_delivery_status),
            email_delivery_status=IF(email_delivery_status='PENDING','CANCELLED',email_delivery_status) WHERE notification_id=?
            """,
                notificationId);
        return strings("SELECT account_id FROM notification_recipients WHERE notification_id=?", notificationId);
    }

    public void recoverStuckOutboxEvents(String channel, LocalDateTime now) {
        run(
                "UPDATE outbox_events SET status='PENDING' WHERE channel=? AND status='IN_PROGRESS' AND next_retry_at<=?",
                channel,
                now);
    }

    public List<Map<String, Object>> claimPendingOutboxEvents(String channel, LocalDateTime now) {
        return list(
                """
            SELECT event_id,notification_id,account_id,retry_count FROM outbox_events
            WHERE channel=? AND status='PENDING' AND (next_retry_at IS NULL OR next_retry_at<=?) ORDER BY created_at LIMIT 24
            """,
                channel,
                now);
    }

    public boolean leaseOutboxEvent(String eventId, LocalDateTime leaseUntil) {
        return run(
                        "UPDATE outbox_events SET status='IN_PROGRESS',next_retry_at=? WHERE event_id=? AND status='PENDING'",
                        leaseUntil,
                        eventId)
                == 1;
    }

    public Map<String, Object> findActiveDeliveryTarget(String accountId, String notificationId) {
        return optional(
                """
            SELECT n.title,n.content,a.email FROM notifications n JOIN accounts a ON a.account_id=?
            WHERE n.notification_id=? AND n.is_revoked=FALSE AND a.status='ACTIVE'
            """,
                accountId,
                notificationId);
    }

    public void completeOutboxEvent(String eventId, String channel, String status) {
        String field = "WEB".equals(channel) ? "web_delivery_status" : "email_delivery_status";
        run(
                """
            UPDATE outbox_events o JOIN notification_recipients r USING(notification_id,account_id)
            SET o.status=?,o.next_retry_at=NULL,r.%s=? WHERE o.event_id=? AND o.status='IN_PROGRESS'
            """
                        .formatted(field),
                status,
                status,
                eventId);
    }

    public void requeueOutboxEvent(String eventId, int attempts, LocalDateTime nextRetryAt) {
        run(
                "UPDATE outbox_events SET status='PENDING',retry_count=?,next_retry_at=? WHERE event_id=? AND status='IN_PROGRESS'",
                attempts,
                nextRetryAt,
                eventId);
    }

    public boolean isSessionActive(String sessionHash, LocalDateTime cutoff) {
        return count(
                        "SELECT COUNT(*) FROM user_sessions WHERE session_token_hash=? AND status='ACTIVE' AND last_accessed_at>?",
                        sessionHash,
                        cutoff)
                > 0;
    }
}
