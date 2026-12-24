package vn.edu.vnu.uet.nckh.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.AccountStatusEnum;
import vn.edu.vnu.uet.nckh.domain.model.Account;
import vn.edu.vnu.uet.nckh.persistence.UserDB;

class LoginAttemptPersistenceHelperTest {

    @Test
    void recordFailedLoginUsesRequiresNewAndPersistsLockoutTransition() throws Exception {
        var method = LoginAttemptPersistenceHelper.class.getMethod(
                "recordFailedLogin", String.class, LocalDateTime.class, Account.LockoutPolicy.class);
        var tx = method.getAnnotation(Transactional.class);
        assertNotNull(tx);
        assertEquals(Propagation.REQUIRES_NEW, tx.propagation());

        var saveMethod = LoginAttemptPersistenceHelper.class.getMethod(
                "saveLoginAttemptState", String.class, Account.LoginFailures.class);
        var saveTx = saveMethod.getAnnotation(Transactional.class);
        assertNotNull(saveTx);
        assertEquals(Propagation.REQUIRES_NEW, saveTx.propagation());

        var users = mock(UserDB.class);
        var now = LocalDateTime.of(2026, 12, 17, 10, 0);
        var account = new Account(
                "u1",
                "sv01",
                "Sinh viên 01",
                AccountStatusEnum.ACTIVE,
                new Account.LoginFailures(4, now.minusMinutes(2), null));
        when(users.findAccountForLogin("sv01")).thenReturn(account);

        var helper = new LoginAttemptPersistenceHelper(users);
        var outcome = helper.recordFailedLogin("sv01", now, new Account.LockoutPolicy(5, 5, 30));

        assertNotNull(outcome);
        assertEquals("u1", outcome.accountId());
        assertEquals(5, outcome.failures().count());
        assertEquals(now.plusMinutes(30), outcome.failures().lockedUntil());
        assertTrue(outcome.justLocked());
        verify(users).saveLoginAttemptState("u1", outcome.failures());
    }
}
