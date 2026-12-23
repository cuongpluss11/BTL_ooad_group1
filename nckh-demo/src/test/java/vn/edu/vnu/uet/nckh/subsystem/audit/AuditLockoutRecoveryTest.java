package vn.edu.vnu.uet.nckh.subsystem.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Constructor;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.domain.enums.AccountStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ActorTypeEnum;
import vn.edu.vnu.uet.nckh.domain.model.Account;
import vn.edu.vnu.uet.nckh.domain.model.Account.LoginFailures;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.LoginAttemptPersistenceHelper;
import vn.edu.vnu.uet.nckh.security.LoginAttemptTracker;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.service.AuthenticationManager;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditEvent;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditLogFilter;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

/** BG-05 & FI-05: 30-minute lockout expiry, background SYSTEM audits, REQUIRES_NEW intrusion alerts & masking. */
class AuditLockoutRecoveryTest {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void bg05LockoutBlocksBefore30MinutesAndRecoversAfterExpiry() throws Exception {
        Instant lockStart = Instant.parse("2026-12-23T03:00:00Z"); // 10:00 UTC+7
        LocalDateTime lockStartLocal = LocalDateTime.ofInstant(lockStart, VIETNAM);
        LocalDateTime lockedUntil = lockStartLocal.plusMinutes(30);
        var lockedAccount = new Account(
                "sv05",
                "24020025",
                "Tạ Duy Anh",
                AccountStatusEnum.ACTIVE,
                new LoginFailures(5, lockStartLocal.minusMinutes(2), lockedUntil));

        var users = mock(UserDB.class);
        var admin = mock(AdminDB.class);
        var sessions = mock(SessionTokenStore.class);
        var tracker = mock(LoginAttemptTracker.class);
        var attempts = mock(LoginAttemptPersistenceHelper.class);
        var provider = mock(AuthenticationProvider.class);
        var audit = mock(IAuditLogSystem.class);
        var notify = mock(INotificationSystem.class);
        var tx = mock(PlatformTransactionManager.class);
        when(tx.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        when(users.findAccountForLogin("24020025")).thenReturn(lockedAccount);
        Authentication authenticated = UsernamePasswordAuthenticationToken.authenticated("24020025", "Demo@123456", List.of());
        when(provider.authenticate(any())).thenReturn(authenticated);

        Constructor<AuthenticationManager> ctor = AuthenticationManager.class.getDeclaredConstructor(
                UserDB.class,
                AdminDB.class,
                SessionTokenStore.class,
                LoginAttemptTracker.class,
                LoginAttemptPersistenceHelper.class,
                AuthenticationProvider.class,
                IAuditLogSystem.class,
                INotificationSystem.class,
                Clock.class,
                PlatformTransactionManager.class);
        ctor.setAccessible(true);

        // At 29m59s: valid password is still blocked
        Clock beforeExpiry = Clock.fixed(lockStart.plusSeconds(29 * 60 + 59), VIETNAM);
        AuthenticationManager authBefore = ctor.newInstance(
                users, admin, sessions, tracker, attempts, provider, audit, notify, beforeExpiry, tx);
        assertThat(authBefore.login("24020025", "Demo@123456", "10.0.0.5")).isNull();
        verify(audit).rejected("sv05", "10.0.0.5", "LOGIN_BLOCKED", "Account", "sv05", Map.of());
        verify(sessions, never()).create(any());

        // At 30m01s: lockout expired, login succeeds and resets failed counter
        when(sessions.create("sv05")).thenReturn("raw-token-sv05");
        when(users.roles("sv05")).thenReturn(List.of("STUDENT"));
        Clock afterExpiry = Clock.fixed(lockStart.plusSeconds(30 * 60 + 1), VIETNAM);
        AuthenticationManager authAfter = ctor.newInstance(
                users, admin, sessions, tracker, attempts, provider, audit, notify, afterExpiry, tx);
        var outcome = authAfter.login("24020025", "Demo@123456", "10.0.0.5");

        assertThat(outcome).isNotNull();
        assertThat(outcome.id()).isEqualTo("sv05");
        assertThat(outcome.token()).isEqualTo("raw-token-sv05");
        verify(users).saveLoginAttemptState("sv05", new LoginFailures(0, null, null));
        verify(audit).record("sv05", "LOGIN_SUCCEEDED", "Account", "sv05", Map.of());
    }

    @Test
    void bg05BackgroundAuditRecordsSystemActorTypeWhenActorIdIsNull() {
        var admin = mock(AdminDB.class);
        var users = mock(UserDB.class);
        var events = mock(ApplicationEventPublisher.class);
        var system = new AuditLogSystem(admin, users, new ObjectMapper(), events);

        system.record(null, "PERIOD_PHASE_CHANGED", "ResearchPeriod", "period-1", Map.of("status", "DEFENSE_PHASE"));

        var captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(admin).insertAuditLog(
                any(),
                eq(ActorTypeEnum.SYSTEM),
                isNull(),
                isNull(),
                captor.capture(),
                eq("SUCCESS"));
        assertThat(captor.getValue().actorId()).isNull();
        assertThat(captor.getValue().action()).isEqualTo("PERIOD_PHASE_CHANGED");
        assertThat(captor.getValue().newData().get("status")).isEqualTo("DEFENSE_PHASE");
    }

    @Test
    void fi05RejectedLogUsesRequiresNewAndTriggersAdminAlertWithinCooldown() throws Exception {
        var recordRejected = AuditLogSystem.class.getDeclaredMethod("recordRejectedLog", AuditEvent.class);
        assertThat(recordRejected.getAnnotation(Transactional.class).propagation())
                .isEqualTo(Propagation.REQUIRES_NEW);
        var rejected = AuditLogSystem.class.getDeclaredMethod(
                "rejected", String.class, String.class, String.class, String.class, String.class, Map.class);
        assertThat(rejected.getAnnotation(Transactional.class).propagation())
                .isEqualTo(Propagation.REQUIRES_NEW);
        var evalMethod = SecurityAlertEvaluator.class.getDeclaredMethod("evaluate", AuditEvent.class);
        assertThat(evalMethod.getAnnotation(Transactional.class).propagation())
                .isEqualTo(Propagation.REQUIRES_NEW);

        var admin = mock(AdminDB.class);
        var users = mock(UserDB.class);
        var events = mock(ApplicationEventPublisher.class);
        var system = new AuditLogSystem(admin, users, new ObjectMapper(), events);

        var deniedEvent = new AuditEvent(
                "sv01",
                "192.168.1.25",
                "ACCESS_DENIED",
                "HttpRequest",
                null,
                Map.of(),
                Map.of("path", "/api/v1/admin/audit", "method", "GET", "reason", "Access denied"));
        system.recordRejectedLog(deniedEvent);

        verify(admin).insertAuditLog(
                any(), eq(ActorTypeEnum.USER), isNull(), isNull(), any(AuditEvent.class), eq("REJECTED"));
        verify(events).publishEvent(deniedEvent);

        var notify = mock(INotificationSystem.class);
        Clock fixed = Clock.fixed(Instant.parse("2026-12-23T04:00:00Z"), VIETNAM);
        var evaluator = new SecurityAlertEvaluator(admin, users, notify, fixed);
        LocalDateTime since = LocalDateTime.now(fixed).minusMinutes(1);
        when(users.activeWithRole("ADMIN")).thenReturn(List.of("admin01", "admin02"));

        when(admin.countRecentAccessDenials("sv01", since)).thenReturn(1);
        evaluator.evaluate(deniedEvent);
        verify(notify).sendLinked(
                isNull(),
                eq(List.of("admin01", "admin02")),
                eq("Cảnh báo truy cập bị từ chối"),
                any(String.class),
                eq("WEB"),
                eq("#audit"));

        // Second denial within 1 minute does not spam duplicate alert
        when(admin.countRecentAccessDenials("sv01", since)).thenReturn(2);
        evaluator.evaluate(deniedEvent);
        verify(notify).sendLinked(any(), any(), any(), any(), any(), any());
    }

    @Test
    void fi05RetrieveAuditLogsBlocksNonAdminAndMasksScoresAndComments() {
        var admin = mock(AdminDB.class);
        var users = mock(UserDB.class);
        var events = mock(ApplicationEventPublisher.class);
        var system = new AuditLogSystem(admin, users, new ObjectMapper(), events);
        var filter = new AuditLogFilter(null, null, null, null, 0, 50);

        var student = new PrincipalAccount("sv01", "24020052", "Student", List.of("STUDENT"), "h-sv");
        SecurityContextHolder.getContext()
                .setAuthentication(UsernamePasswordAuthenticationToken.authenticated(student, null, List.of()));
        assertThatThrownBy(() -> system.retrieveAuditLogs(filter))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        var adminUser = new PrincipalAccount("admin01", "admin01", "Admin", List.of("ADMIN"), "h-adm");
        SecurityContextHolder.getContext()
                .setAuthentication(UsernamePasswordAuthenticationToken.authenticated(adminUser, null, List.of()));
        var row = new HashMap<String, Object>();
        row.put("log_id", "log-1");
        row.put("action_name", "DEFENSE_SCORED");
        row.put("previous_data_value", "{\"score\":7.0,\"password\":\"leak\"}");
        row.put("new_data_value", "{\"score\":8.75,\"comment\":\"Hội đồng chấm\",\"topicId\":\"topic-defense\"}");
        when(admin.findAuditLogs(filter)).thenReturn(List.of(row));

        var results = system.retrieveAuditLogs(filter);
        assertThat(results).hasSize(1);
        @SuppressWarnings("unchecked")
        var prev = (Map<String, Object>) results.getFirst().get("previous_data_value");
        @SuppressWarnings("unchecked")
        var next = (Map<String, Object>) results.getFirst().get("new_data_value");
        assertThat(prev).containsEntry("score", "[MASKED]").doesNotContainKey("password");
        assertThat(next)
                .containsEntry("score", "[MASKED]")
                .containsEntry("comment", "[MASKED]")
                .containsEntry("topicId", "topic-defense");
    }
}
