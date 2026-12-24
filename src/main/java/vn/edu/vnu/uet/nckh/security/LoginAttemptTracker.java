package vn.edu.vnu.uet.nckh.security;

import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.model.Account.LockoutPolicy;
import vn.edu.vnu.uet.nckh.domain.model.Account.LoginFailures;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;

@Component
public class LoginAttemptTracker {
    private final AdminDB admin;

    LoginAttemptTracker(AdminDB admin) {
        this.admin = admin;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean unknownAttempt(String ip, LocalDateTime now, LockoutPolicy policy) {
        String key = "login_ip:" + SessionTokenStore.digest(ip);
        String[] parts = admin.lockLoginIpCounter(key).split("\\|");
        var previous = new LoginFailures(
                Integer.parseInt(parts[0]),
                parts.length >= 2 ? LocalDateTime.parse(parts[1]) : null,
                parts.length == 3 ? LocalDateTime.parse(parts[2]) : null);
        if (previous.lockedAt(now)) return false;
        var next = previous.recordFailure(now, policy.maxAttempts(), policy.windowMinutes(), policy.lockoutMinutes());
        String value =
                next.count() + "|" + next.windowStart() + (next.lockedUntil() == null ? "" : "|" + next.lockedUntil());
        admin.saveLoginIpCounter(key, value, now);
        return next.lockedUntil() != null;
    }

    @Scheduled(fixedDelay = 3600000)
    void trimExpired() {
        admin.trimExpiredLoginCounters();
    }
}
