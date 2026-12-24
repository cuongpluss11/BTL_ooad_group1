package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.AccountStatusEnum;

public record Account(
        String id, String username, String fullName, AccountStatusEnum status, LoginFailures loginFailures) {
    public record LockoutPolicy(int maxAttempts, int windowMinutes, int lockoutMinutes) {}

    public record LoginFailures(int count, LocalDateTime windowStart, LocalDateTime lockedUntil) {
        public boolean lockedAt(LocalDateTime now) {
            return lockedUntil != null && now.isBefore(lockedUntil);
        }

        public LoginFailures recordFailure(LocalDateTime now, int maxAttempts, int windowMinutes, int lockoutMinutes) {
            if (lockedAt(now)) return this;
            boolean inWindow =
                    lockedUntil == null && windowStart != null && now.isBefore(windowStart.plusMinutes(windowMinutes));
            int nextCount = inWindow ? count + 1 : 1;
            return new LoginFailures(
                    nextCount,
                    inWindow ? windowStart : now,
                    nextCount >= maxAttempts ? now.plusMinutes(lockoutMinutes) : null);
        }
    }

    public boolean isActive() {
        return status == AccountStatusEnum.ACTIVE;
    }

    public boolean isTemporarilyLocked(LocalDateTime now) {
        return loginFailures.lockedAt(now);
    }

    public boolean lockedAt(LocalDateTime now) {
        return status == AccountStatusEnum.LOCKED || loginFailures.lockedAt(now);
    }

    public Account recordFailedLogin(LocalDateTime now, int maxAttempts, int windowMinutes, int lockoutMinutes) {
        return new Account(
                id,
                username,
                fullName,
                status,
                loginFailures.recordFailure(now, maxAttempts, windowMinutes, lockoutMinutes));
    }

    public Account resetFailedAttempts() {
        return new Account(id, username, fullName, status, new LoginFailures(0, null, null));
    }

    public Account lockByAdmin() {
        return new Account(id, username, fullName, AccountStatusEnum.LOCKED, new LoginFailures(0, null, null));
    }

    public Account lockByAdmin(String reason) {
        Rules.text(reason, 1000, "Lý do");
        return lockByAdmin();
    }

    public Account unlockByAdmin() {
        return new Account(id, username, fullName, AccountStatusEnum.ACTIVE, new LoginFailures(0, null, null));
    }
}
