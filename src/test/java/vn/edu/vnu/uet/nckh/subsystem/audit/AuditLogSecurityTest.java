package vn.edu.vnu.uet.nckh.subsystem.audit;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AuditLogSecurityTest {

    @Test
    void sanitizerStripsSensitiveKeysRecursivelyWithoutMutatingInput() {
        var nested = new LinkedHashMap<String, Object>();
        nested.put("token", "secret-jwt");
        nested.put("safe", "ok");

        var original = new LinkedHashMap<String, Object>();
        original.put("username", "sv01");
        original.put("password", "Demo@123456");
        original.put("passwordHash", "$2a$10$hash");
        original.put("secret", "top-secret");
        original.put("nested", nested);

        Map<String, Object> sanitized = AuditEventSanitizer.sanitize(original);

        assertEquals("sv01", sanitized.get("username"));
        assertFalse(sanitized.containsKey("password"));
        assertFalse(sanitized.containsKey("passwordHash"));
        assertFalse(sanitized.containsKey("secret"));
        assertEquals(Map.of("safe", "ok"), sanitized.get("nested"));
        // Original remains untouched
        assertEquals("Demo@123456", original.get("password"));
        assertEquals("secret-jwt", nested.get("token"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void scoreMaskingFilterMasksRecursivelyWithoutMutatingSource() {
        var detail = new LinkedHashMap<String, Object>();
        detail.put("oldScore", new BigDecimal("7.50"));
        detail.put("newScore", new BigDecimal("8.50"));
        detail.put("comment", "Private panel note");

        var original = new LinkedHashMap<String, Object>();
        original.put("topicId", "topic-1");
        original.put("score", new BigDecimal("9.00"));
        original.put("finalDefenseScore", new BigDecimal("8.75"));
        original.put("entries", List.of(detail));

        var masked = (Map<String, Object>) ScoreMaskingFilter.mask(original);

        assertEquals("topic-1", masked.get("topicId"));
        assertEquals("[MASKED]", masked.get("score"));
        assertEquals("[MASKED]", masked.get("finalDefenseScore"));
        var maskedEntries = (List<Map<String, Object>>) masked.get("entries");
        assertEquals("[MASKED]", maskedEntries.getFirst().get("oldScore"));
        assertEquals("[MASKED]", maskedEntries.getFirst().get("newScore"));
        assertEquals("[MASKED]", maskedEntries.getFirst().get("comment"));
        // Source is not mutated
        assertEquals(new BigDecimal("9.00"), original.get("score"));
        assertEquals("Private panel note", detail.get("comment"));
    }
}
