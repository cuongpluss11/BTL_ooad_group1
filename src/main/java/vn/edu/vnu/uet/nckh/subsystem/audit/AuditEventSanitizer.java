package vn.edu.vnu.uet.nckh.subsystem.audit;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class AuditEventSanitizer {
    private static final Set<String> SECRETS = Set.of(
            "password",
            "passwordhash",
            "token",
            "accesstoken",
            "refreshtoken",
            "sessiontoken",
            "sessionhash",
            "secret",
            "authorization",
            "apikey");

    private AuditEventSanitizer() {}

    static Map<String, Object> sanitize(Map<?, ?> data) {
        var clean = new LinkedHashMap<String, Object>();
        if (data != null)
            data.forEach((key, value) -> {
                String name = key.toString();
                if (!SECRETS.contains(name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", ""))) {
                    clean.put(name, sanitizeValue(value));
                }
            });
        return clean;
    }

    private static Object sanitizeValue(Object value) {
        if (value instanceof Map<?, ?> map) return sanitize(map);
        if (value instanceof Collection<?> items)
            return items.stream().map(AuditEventSanitizer::sanitizeValue).toList();
        if (value instanceof Object[] items)
            return Arrays.stream(items).map(AuditEventSanitizer::sanitizeValue).toList();
        return value;
    }
}
