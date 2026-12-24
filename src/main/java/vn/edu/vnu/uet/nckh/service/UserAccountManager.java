package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import vn.edu.vnu.uet.nckh.domain.enums.AccountStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.RoleCodeEnum;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditLogFilter;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Service
public class UserAccountManager {
    private final UserDB users;
    private final SessionTokenStore sessions;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;

    UserAccountManager(UserDB users, SessionTokenStore sessions, INotificationSystem notify, IAuditLogSystem audit) {
        this.users = users;
        this.sessions = sessions;
        this.notify = notify;
        this.audit = audit;
    }

    public List<Map<String, Object>> audit(AuditLogFilter filter) {
        return audit.retrieveAuditLogs(filter);
    }

    public List<Map<String, Object>> list(String q, String role, String status, int page) {
        return users.findAccountsByFilter(q, role, status, page);
    }

    @Transactional
    public Map<String, Object> roles(String actor, String account, List<RoleCodeEnum> roles) {
        require(
                roles != null && !roles.isEmpty() && roles.stream().noneMatch(Objects::isNull),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Chọn ít nhất một vai trò.");
        var target = lockAdminMutation(actor, account);
        if (!roles.contains(RoleCodeEnum.ADMIN)) protectLastAdmin(account, target);
        var roleCodes = roles.stream().map(Enum::name).distinct().toList();
        boolean changed = !Set.copyOf(users.roles(account)).equals(Set.copyOf(roleCodes));
        users.saveAccountAndRoles(account, actor, roleCodes);
        invalidate(account);
        audit.record(actor, "ACCOUNT_ROLES_UPDATED", "Account", account, Map.of("roles", roleCodes));
        if (changed) {
            notify.sendLinked(
                    actor,
                    List.of(account),
                    "Vai trò tài khoản đã thay đổi",
                    "Đăng nhập lại để sử dụng quyền hiện tại.",
                    "WEB",
                    "#notifications");
        }
        return users.findAccountSummary(account);
    }

    @Transactional
    public Map<String, Object> lock(String actor, String account, boolean lock, String reason) {
        reason = text(reason, 1000, "Lý do", HttpStatus.UNPROCESSABLE_ENTITY);
        var target = lockAdminMutation(actor, account);
        if (lock) protectLastAdmin(account, target);
        users.updateAccountStatus(account, (lock ? AccountStatusEnum.LOCKED : AccountStatusEnum.ACTIVE).name());
        if (lock) invalidate(account);
        notify.sendLinked(
                actor,
                List.of(account),
                lock ? "Tài khoản đã bị khóa" : "Tài khoản đã được mở khóa",
                reason,
                "BOTH",
                "#notifications");
        audit.record(actor, lock ? "ACCOUNT_LOCKED" : "ACCOUNT_UNLOCKED", "Account", account, Map.of("reason", reason));
        return users.findAccountSummary(account);
    }

    private Map<String, Object> lockAdminMutation(String actor, String account) {
        users.lockAdminRole();
        var self = users.lock(actor);
        require(
                AccountStatusEnum.ACTIVE.name().equals(self.get("status"))
                        && users.roles(actor).contains("ADMIN"),
                HttpStatus.FORBIDDEN,
                "Vai trò quản trị đã thay đổi.");
        return users.lock(account);
    }

    private void protectLastAdmin(String account, Map<String, Object> target) {
        require(
                !AccountStatusEnum.ACTIVE.name().equals(target.get("status"))
                        || !users.roles(account).contains("ADMIN")
                        || users.activeWithRole("ADMIN").size() > 1,
                HttpStatus.CONFLICT,
                "Cần giữ ít nhất một quản trị viên đang hoạt động.");
    }

    private void invalidate(String account) {
        sessions.revokeDbSessionsInTx(account);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    notify.closeAccount(account);
                } catch (RuntimeException e) {
                    LoggerFactory.getLogger(UserAccountManager.class)
                            .warn("SSE sẽ được đóng ở kiểm tra phiên kế tiếp", e);
                }
            }
        });
    }
}
