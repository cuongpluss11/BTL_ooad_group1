package vn.edu.vnu.uet.nckh.service;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import vn.edu.vnu.uet.nckh.domain.model.Account.LockoutPolicy;
import vn.edu.vnu.uet.nckh.domain.model.Account.LoginFailures;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.LoginAttemptPersistenceHelper;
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
    private final LoginAttemptPersistenceHelper loginAttempts;
    private final AuthenticationProvider provider;
    private final IAuditLogSystem audit;
    private final INotificationSystem notify;
    private final Clock clock;
    private final TransactionTemplate tx;

    AuthenticationManager(
            UserDB db,
            AdminDB admin,
            SessionTokenStore sessions,
            LoginAttemptTracker tracker,
            LoginAttemptPersistenceHelper loginAttempts,
            AuthenticationProvider provider,
            IAuditLogSystem audit,
            INotificationSystem notify,
            Clock clock,
            PlatformTransactionManager transactionManager) {
        this.db = db;
        this.admin = admin;
        this.sessions = sessions;
        this.tracker = tracker;
        this.loginAttempts = loginAttempts;
        this.provider = provider;
        this.audit = audit;
        this.notify = notify;
        this.clock = clock;
        this.tx = new TransactionTemplate(transactionManager);
    }

    public record LoginOutcome(String token, String id, String username, String name, List<String> roles) {}

    public LoginOutcome login(String username, String password, String ip) {
        if (username == null
                || username.isBlank()
                || username.length() > 64
                || password == null
                || password.getBytes(StandardCharsets.UTF_8).length > 72) return null;
        String normalized = username.strip();
        var account = db.findAccountForLogin(normalized);
        var now = LocalDateTime.now(clock);
        boolean passwordMatches;
        try {
            passwordMatches = provider.authenticate(
                            UsernamePasswordAuthenticationToken.unauthenticated(normalized, password))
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
            var outcome = loginAttempts.recordFailedLogin(normalized, now, policy);
            if (outcome != null) {
                audit.rejected(
                        outcome.accountId(),
                        ip,
                        "LOGIN_FAILED",
                        "Account",
                        outcome.accountId(),
                        Map.of("attempts", outcome.failures().count()));
                if (outcome.justLocked()) alert(ip, policy);
            }
            return null;
        }
        LoginOutcome result = tx.execute(status -> {
            var lockedAccount = db.findAccountForLogin(normalized);
            if (lockedAccount == null || lockedAccount.lockedAt(now)) return null;
            String accountId = lockedAccount.id();
            db.saveLoginAttemptState(accountId, new LoginFailures(0, null, null));
            String token = sessions.create(accountId);
            audit.record(accountId, "LOGIN_SUCCEEDED", "Account", accountId, Map.of());
            return new LoginOutcome(
                    token, accountId, lockedAccount.username(), lockedAccount.fullName(), db.roles(accountId));
        });
        if (result == null) {
            audit.rejected(id, ip, "LOGIN_BLOCKED", "Account", id, Map.of());
        }
        return result;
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
