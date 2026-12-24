package vn.edu.vnu.uet.nckh.subsystem.faculty;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
class FacultyApiClient {
    private final RestClient client;
    private final String base;
    private final Clock clock;

    FacultyApiClient(RestClient client, @Value("${nckh.faculty-url}") String base, Clock clock) {
        this.client = client;
        this.base = base;
        this.clock = clock;
    }

    record Result(int status, boolean successful, boolean retryable, LocalDateTime retryAt) {}

    Result sync(String key, String payload) {
        try {
            var response = client.post()
                    .uri(base + "/sync")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", key)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            return new Result(
                    response.getStatusCode().value(), response.getStatusCode().is2xxSuccessful(), true, null);
        } catch (RestClientResponseException error) {
            int status = error.getStatusCode().value();
            HttpHeaders headers = error.getResponseHeaders();
            String retryAfter = status == 429 && headers != null ? headers.getFirst(HttpHeaders.RETRY_AFTER) : null;
            return new Result(
                    status, false, status >= 500 || status == 429 || status == 408, parseRetryAfter(retryAfter, clock));
        } catch (RestClientException error) {
            return new Result(0, false, true, null);
        }
    }

    static LocalDateTime parseRetryAfter(String header, Clock clock) {
        if (header == null || header.isBlank()) return null;
        String value = header.strip();
        var now = LocalDateTime.now(clock);
        if (value.matches("[0-9]+")) {
            try {
                var next = now.plusSeconds(Long.parseLong(value));
                return next.getYear() <= 9999 ? next : null;
            } catch (NumberFormatException | DateTimeException | ArithmeticException error) {
                return null;
            }
        }
        try {
            var next = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME)
                    .withZoneSameInstant(clock.getZone())
                    .toLocalDateTime();
            return next.isBefore(now) ? now : next;
        } catch (DateTimeParseException error) {
            return null;
        }
    }
}
