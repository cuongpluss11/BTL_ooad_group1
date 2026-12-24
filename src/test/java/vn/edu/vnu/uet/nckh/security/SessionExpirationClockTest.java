package vn.edu.vnu.uet.nckh.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import vn.edu.vnu.uet.nckh.persistence.UserDB;

class SessionExpirationClockTest {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String RAW_TOKEN = "a".repeat(43);

    @Test
    void authenticatesAt29Minutes59SecondsAndTouchesSession() {
        Instant lastAccess = Instant.parse("2026-12-23T08:00:00Z");
        Instant now = lastAccess.plusSeconds(29 * 60 + 59);
        LocalDateTime nowLocal = LocalDateTime.ofInstant(now, VIETNAM);
        LocalDateTime cutoff = nowLocal.minusMinutes(30);
        assertTrue(LocalDateTime.ofInstant(lastAccess, VIETNAM).isAfter(cutoff));

        String hash = SessionTokenStore.digest(RAW_TOKEN);
        UserDB users = mock(UserDB.class);
        when(users.findActiveSession(hash, cutoff))
                .thenReturn(Map.of(
                        "account_id", "sv01",
                        "username", "24020052",
                        "full_name", "Nguyễn Mạnh Cường",
                        "active_roles_json", "[\"STUDENT\"]"));
        when(users.touchSession(hash, nowLocal, cutoff)).thenReturn(true);

        var store = new SessionTokenStore(users, Clock.fixed(now, VIETNAM));
        var principal = store.authenticate(RAW_TOKEN, true);

        assertNotNull(principal);
        assertEquals("sv01", principal.id());
        assertEquals("24020052", principal.username());
        assertEquals(List.of("STUDENT"), principal.roles());
        assertEquals(hash, principal.sessionHash());
        verify(users).findActiveSession(hash, cutoff);
        verify(users).touchSession(hash, nowLocal, cutoff);
    }

    @Test
    void rejectsAt30Minutes01SecondWithoutTouchingSession() {
        Instant lastAccess = Instant.parse("2026-12-23T08:00:00Z");
        Instant now = lastAccess.plusSeconds(30 * 60 + 1);
        LocalDateTime nowLocal = LocalDateTime.ofInstant(now, VIETNAM);
        LocalDateTime cutoff = nowLocal.minusMinutes(30);
        assertFalse(LocalDateTime.ofInstant(lastAccess, VIETNAM).isAfter(cutoff));

        String hash = SessionTokenStore.digest(RAW_TOKEN);
        UserDB users = mock(UserDB.class);
        when(users.findActiveSession(hash, cutoff)).thenReturn(null);

        var store = new SessionTokenStore(users, Clock.fixed(now, VIETNAM));
        var principal = store.authenticate(RAW_TOKEN, true);

        assertNull(principal);
        verify(users).findActiveSession(hash, cutoff);
        verify(users, never()).touchSession(any(), any(), any());
    }

    @Test
    void sseReadDoesNotTouchSession() {
        Instant now = Instant.parse("2026-12-23T08:20:00Z");
        LocalDateTime cutoff = LocalDateTime.ofInstant(now, VIETNAM).minusMinutes(30);
        String hash = SessionTokenStore.digest(RAW_TOKEN);
        UserDB users = mock(UserDB.class);
        when(users.findActiveSession(eq(hash), eq(cutoff)))
                .thenReturn(Map.of(
                        "account_id", "sv04",
                        "username", "24020097",
                        "full_name", "Vũ Việt Dũng",
                        "active_roles_json", "[\"STUDENT\"]"));

        var store = new SessionTokenStore(users, Clock.fixed(now, VIETNAM));
        var principal = store.authenticate(RAW_TOKEN, false);

        assertNotNull(principal);
        assertEquals("sv04", principal.id());
        verify(users).findActiveSession(hash, cutoff);
        verify(users, never()).touchSession(any(), any(), any());
    }
}
