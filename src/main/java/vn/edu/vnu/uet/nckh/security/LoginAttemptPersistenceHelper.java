package vn.edu.vnu.uet.nckh.security;

import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.model.Account.LockoutPolicy;
import vn.edu.vnu.uet.nckh.domain.model.Account.LoginFailures;
import vn.edu.vnu.uet.nckh.persistence.UserDB;

@Component
public class LoginAttemptPersistenceHelper {
    private final UserDB users;

    public record FailedLoginOutcome(String accountId, LoginFailures failures, boolean justLocked) {}

    LoginAttemptPersistenceHelper(UserDB users) {
        this.users = users;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveLoginAttemptState(String accountId, LoginFailures failures) {
        users.saveLoginAttemptState(accountId, failures);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public FailedLoginOutcome recordFailedLogin(String username, LocalDateTime now, LockoutPolicy policy) {
        var account = users.findAccountForLogin(username);
        if (account == null) return null;
        boolean alreadyLocked = account.lockedAt(now);
        var failed = account.recordFailedLogin(
                        now, policy.maxAttempts(), policy.windowMinutes(), policy.lockoutMinutes())
                .loginFailures();
        if (!alreadyLocked) {
            users.saveLoginAttemptState(account.id(), failed);
        }
        return new FailedLoginOutcome(account.id(), failed, !alreadyLocked && failed.lockedUntil() != null);
    }
}
