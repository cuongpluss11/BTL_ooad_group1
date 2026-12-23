package vn.edu.vnu.uet.nckh.subsystem.faculty;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.net.SocketTimeoutException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class FacultyFaultInjectionTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-24T00:00:00Z"), ZoneOffset.UTC);
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server =
            MockRestServiceServer.bindTo(builder).build();
    private final FacultyApiClient client = new FacultyApiClient(builder.build(), "http://faculty.test", clock);

    @Test
    void tooManyRequestsRespectsRetryAfter() {
        server.expect(requestTo("http://faculty.test/sync"))
                .andExpect(header("Idempotency-Key", "qa-key"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS).header("Retry-After", "3"));
        var result = client.sync("qa-key", "[]");
        server.verify();
        assertTrue(result.retryable());
        assertEquals(LocalDateTime.now(clock).plusSeconds(3), result.retryAt());
    }

    // Theo thiết kế, chỉ 429 dùng Retry-After; 5xx lùi theo hàm mũ nên retryAt để trống.
    @Test
    void serviceUnavailableUsesExponentialBackoff() {
        server.expect(requestTo("http://faculty.test/sync"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE).header("Retry-After", "3"));
        var result = client.sync("qa-key", "[]");
        server.verify();
        assertFalse(result.successful());
        assertTrue(result.retryable());
        assertNull(result.retryAt());
    }

    @Test
    void timeoutIsRetryable() {
        server.expect(requestTo("http://faculty.test/sync"))
                .andRespond(withException(new SocketTimeoutException("QA timeout")));
        var result = client.sync("qa-key", "[]");
        server.verify();
        assertFalse(result.successful());
        assertTrue(result.retryable());
    }

    @Test
    void unprocessablePayloadNeedsIntervention() {
        server.expect(requestTo("http://faculty.test/sync")).andRespond(withStatus(HttpStatus.valueOf(422)));
        var result = client.sync("qa-key", "[]");
        server.verify();
        assertEquals(422, result.status());
        assertFalse(result.retryable());
    }
}
