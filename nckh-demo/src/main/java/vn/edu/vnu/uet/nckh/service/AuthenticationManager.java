package vn.edu.vnu.uet.nckh.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.model.Account.LockoutPolicy;
import vn.edu.vnu.uet.nckh.domain.model.Account.LoginFailures;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.LoginAttemptTracker;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Service
public class AuthenticationManager {
    private final UserDB db;
    private final AdminDB admin;
    private final SessionTokenStore sessions;
    private final LoginAttemptTracker tracker;
    private final AuthenticationProvider provider;
    private final IAuditLogSystem audit;
    private final INotificationSystem notify;
    private final Clock clock;

    AuthenticationManager(
            UserDB db,
            AdminDB admin,
            SessionTokenStore sessions,
            LoginAttemptTracker tracker,
            AuthenticationProvider provider,
            IAuditLogSystem audit,
            INotificationSystem notify,
            Clock clock) {
        this.db = db;
        this.admin = admin;
        this.sessions = sessions;
        this.tracker = tracker;
        this.provider = provider;
        this.audit = audit;
        this.notify = notify;
        this.clock = clock;
    }

    public record LoginOutcome(String token, String id, String username, String name, java.util.List<String> roles) {}

    @Transactional
    public LoginOutcome login(String username, String password, String ip) {
        if (username == null
                || username.isBlank()
                || username.length() > 64
                || password == null
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) return null;
        var account = db.findAccountForLogin(username.strip());
        var now = LocalDateTime.now(clock);
        boolean passwordMatches;
        try {
            passwordMatches = provider.authenticate(
                            UsernamePasswordAuthenticationToken.unauthenticated(username.strip(), password))
                    .isAuthenticated();
        } catch (AuthenticationException refused) {
            passwordMatches = false;
        }
        if (account == null) {
            var policy = admin.loginPolicy();
            boolean locked = tracker.unknownAttempt(ip, now, policy);
            audit.rejected(null, ip, "LOGIN_FAILED", "Account", null, Map.of());
            if (locked) alert(ip, policy);
            return null;
        }
        String id = account.id();
        if (account.lockedAt(now)) {
            audit.rejected(id, ip, "LOGIN_BLOCKED", "Account", id, Map.of());
            return null;
        }
        if (!passwordMatches) {
            var policy = admin.loginPolicy();
            var failed = account.recordFailedLogin(
                            now, policy.maxAttempts(), policy.windowMinutes(), policy.lockoutMinutes())
                    .loginFailures();
            db.saveLoginAttemptState(id, failed);
            audit.rejected(id, ip, "LOGIN_FAILED", "Account", id, Map.of("attempts", failed.count()));
            if (failed.lockedUntil() != null) alert(ip, policy);
            return null;
        }
        db.saveLoginAttemptState(id, new LoginFailures(0, null, null));
        String token = sessions.create(id);
        audit.record(id, "LOGIN_SUCCEEDED", "Account", id, Map.of());
        return new LoginOutcome(token, id, account.username(), account.fullName(), db.roles(id));
    }

    public void logout(PrincipalAccount actor) {
        sessions.revoke(actor.sessionHash());
        notify.closeSession(actor.sessionHash());
    }

    private void alert(String ip, LockoutPolicy policy) {
        notify.sendLinked(
                null,
                db.activeWithRole("ADMIN"),
                "Cảnh báo đăng nhập",
                "Phát hiện %d lần đăng nhập sai trong %d phút từ %s. Tạm khóa %d phút."
                        .formatted(policy.maxAttempts(), policy.windowMinutes(), ip, policy.lockoutMinutes()),
                "BOTH",
                "#audit");
    }
}
