package vn.edu.vnu.uet.nckh.service;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import vn.edu.vnu.uet.nckh.domain.enums.RoleCode;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

@Service
public class UserAccountManager {
    private final UserDB users;
    private final SessionTokenStore sessions;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;

    UserAccountManager(UserDB users, SessionTokenStore sessions, INotificationSystem notify, IAuditLogSystem audit) {
        this.users=users; this.sessions=sessions; this.notify=notify; this.audit=audit;
    }

    public List<Map<String,Object>> list(String q, String role, String status, int page) {
        return users.list("""
            SELECT a.account_id,a.username,a.full_name,a.email,a.status,
            (SELECT GROUP_CONCAT(r.role_code ORDER BY r.role_code) FROM roles r JOIN account_roles x USING(role_id)
             WHERE x.account_id=a.account_id) roles
            FROM accounts a WHERE (a.username LIKE ? OR a.full_name LIKE ?) AND (?='' OR a.status=?)
            AND (?='' OR EXISTS(SELECT 1 FROM account_roles y JOIN roles rr USING(role_id)
                 WHERE y.account_id=a.account_id AND rr.role_code=?))
            ORDER BY a.username LIMIT 50 OFFSET ?
            ""","%"+q+"%","%"+q+"%",status,status,role,role,Math.clamp(page,0,1000)*50);
    }

    @Transactional
    public void roles(String actor, String account, List<RoleCode> roles) {
        require(roles != null && !roles.isEmpty() && !roles.contains(null),HttpStatus.BAD_REQUEST,"Chọn ít nhất một vai trò.");
        var target = lockAdminMutation(actor,account);
        if (!roles.contains(RoleCode.ADMIN)) protectLastAdmin(account,target);
        users.run("DELETE FROM account_roles WHERE account_id=?",account);
        for (var role : roles.stream().distinct().toList()) {
            users.run("""
                INSERT INTO account_roles(account_role_id,account_id,role_id,assigned_by)
                SELECT ?,?,role_id,? FROM roles WHERE role_code=?
                """, id(),account,actor,role.name());
        }
        invalidate(account);
        audit.record(actor,"ACCOUNT_ROLES_UPDATED","Account",account,Map.of("roles",roles));
    }

    @Transactional
    public void lock(String actor, String account, boolean lock, String reason) {
        reason = text(reason,1000,"Lý do");
        var target = lockAdminMutation(actor,account);
        if (lock) protectLastAdmin(account,target);
        users.run("UPDATE accounts SET status=?,locked_until=NULL,failed_login_attempts=0,failed_window_start=NULL WHERE account_id=?",
            lock ? "LOCKED" : "ACTIVE",account);
        if (lock) invalidate(account);
        audit.record(actor,lock ? "ACCOUNT_LOCKED" : "ACCOUNT_UNLOCKED","Account",account,Map.of("reason",reason));
    }

    private Map<String,Object> lockAdminMutation(String actor, String account) {
        users.one("SELECT role_id FROM roles WHERE role_code='ADMIN' FOR UPDATE");
        var self = users.lock(actor);
        require("ACTIVE".equals(self.get("status")) && users.roles(actor).contains("ADMIN"),HttpStatus.FORBIDDEN,"Vai trò quản trị đã thay đổi.");
        return users.lock(account);
    }

    private void protectLastAdmin(String account, Map<String,Object> target) {
        require(!"ACTIVE".equals(target.get("status")) || !users.roles(account).contains("ADMIN") ||
            users.activeWithRole("ADMIN").size() > 1,HttpStatus.CONFLICT,"Cần giữ ít nhất một quản trị viên đang hoạt động.");
    }

    private void invalidate(String account) {
        sessions.revokeDbSessionsInTx(account);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                try { notify.closeAccount(account); }
                catch (RuntimeException e) { org.slf4j.LoggerFactory.getLogger(UserAccountManager.class).warn("SSE sẽ được đóng ở kiểm tra phiên kế tiếp",e); }
            }
        });
    }
}
