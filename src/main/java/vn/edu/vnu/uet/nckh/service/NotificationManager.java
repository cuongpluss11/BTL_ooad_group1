package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Service
public class NotificationManager {
    private final UserDB users;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;

    NotificationManager(UserDB users, INotificationSystem notify, IAuditLogSystem audit) {
        this.users = users;
        this.notify = notify;
        this.audit = audit;
    }

    @Transactional
    public String send(String admin, String title, String content, String channel) {
        return send(admin, title, content, channel, null);
    }

    @Transactional
    public String send(
            String admin,
            String title,
            String content,
            String channel,
            List<vn.edu.vnu.uet.nckh.domain.enums.RoleCodeEnum> targetRoles) {
        title = text(title, 200, "Tiêu đề");
        content = text(content, 10000, "Nội dung");
        require(
                channel != null && Set.of("WEB", "EMAIL", "BOTH").contains(channel),
                HttpStatus.BAD_REQUEST,
                "Chọn kênh gửi hợp lệ.");
        List<String> roleCodes = targetRoles == null
                ? List.of()
                : targetRoles.stream()
                        .filter(Objects::nonNull)
                        .map(Enum::name)
                        .distinct()
                        .toList();
        var recipients = roleCodes.isEmpty() ? users.activeAccountIds() : users.activeWithRoles(roleCodes);
        require(
                !recipients.isEmpty(),
                HttpStatus.CONFLICT,
                "Không có tài khoản hoạt động thuộc nhóm người nhận đã chọn.");
        String id = notify.send(admin, recipients, title, content, channel);
        audit.record(
                admin,
                "ANNOUNCEMENT_SENT",
                "Notification",
                id,
                Map.of(
                        "channel",
                        channel,
                        "recipients",
                        recipients.size(),
                        "targetRoles",
                        roleCodes.isEmpty() ? List.of("ALL") : roleCodes));
        return id;
    }

    @Transactional
    public void revoke(String admin, String id) {
        notify.revoke(admin, id);
        audit.record(admin, "ANNOUNCEMENT_REVOKED", "Notification", id, Map.of());
    }

    public List<Map<String, Object>> inbox(String account) {
        return notify.inbox(account);
    }

    public List<Map<String, Object>> sent(String admin) {
        return notify.sent(admin);
    }

    public void read(String account, String id) {
        notify.read(account, id);
    }

    public SseEmitter stream(String account, String hash) {
        return notify.connect(account, hash);
    }
}
