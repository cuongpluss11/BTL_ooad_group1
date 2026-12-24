package vn.edu.vnu.uet.nckh.subsystem.faculty;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class FacultyApiClientTest {

    @Test
    void parsesNumericAndHttpDateRetryAfterHeaders() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-06T10:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
        // 2026-12-06 17:00:00 +07:00
        assertEquals(LocalDateTime.of(2026, 12, 6, 17, 2, 0), FacultyApiClient.parseRetryAfter("120", clock));
        assertEquals(
                LocalDateTime.of(2026, 12, 6, 17, 5, 0),
                FacultyApiClient.parseRetryAfter("Sun, 06 Dec 2026 10:05:00 GMT", clock));
        assertNull(FacultyApiClient.parseRetryAfter("invalid-value", clock));
    }
}
