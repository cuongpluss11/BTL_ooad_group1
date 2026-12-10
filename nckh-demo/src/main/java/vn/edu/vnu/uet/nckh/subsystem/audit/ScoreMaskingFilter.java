package vn.edu.vnu.uet.nckh.subsystem.audit;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

final class ScoreMaskingFilter {
    private ScoreMaskingFilter() {}

    static Object mask(Object value) {
        if (value instanceof Map<?, ?> map) {
            var copy = new LinkedHashMap<String, Object>();
            map.forEach((key, item) -> {
                String name = key.toString();
                String lower = name.toLowerCase(Locale.ROOT);
                copy.put(name, lower.contains("score") || lower.contains("comment") ? "[MASKED]" : mask(item));
            });
            return copy;
        }
        if (value instanceof Collection<?> list)
            return list.stream().map(ScoreMaskingFilter::mask).toList();
        return value;
    }
}
