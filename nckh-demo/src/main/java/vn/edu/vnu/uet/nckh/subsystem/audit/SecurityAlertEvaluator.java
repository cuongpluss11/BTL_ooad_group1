package vn.edu.vnu.uet.nckh.subsystem.audit;

import java.time.Clock;
import java.time.LocalDateTime;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditEvent;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Component
class SecurityAlertEvaluator {
    private final AdminDB admin;
    private final UserDB users;
    private final INotificationSystem notifications;
    private final Clock clock;

    SecurityAlertEvaluator(AdminDB admin, UserDB users, INotificationSystem notifications, Clock clock) {
        this.admin = admin;
        this.users = users;
        this.notifications = notifications;
        this.clock = clock;
    }

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    void evaluate(AuditEvent event) {
        if (event.actorId() == null || !"ACCESS_DENIED".equals(event.action())) return;
        Object value = event.newData().get("path");
        if (!(value instanceof String path)
                || !(path.startsWith("/api/v1/admin/") || path.startsWith("/api/v1/councils/"))) return;
        if (admin.countRecentAccessDenials(
                        event.actorId(), LocalDateTime.now(clock).minusMinutes(1))
                > 1) return;
        try {
            notifications.sendLinked(
                    null,
                    users.activeWithRole("ADMIN"),
                    "Cảnh báo truy cập bị từ chối",
                    "Một tài khoản đã bị từ chối truy cập khu vực quản trị hoặc phân công hội đồng. Xem nhật ký để đối chiếu.",
                    "WEB",
                    "#audit");
        } catch (RuntimeException failure) {
            LoggerFactory.getLogger(getClass()).warn("Không thể gửi cảnh báo từ chối quyền", failure);
        }
    }
}
