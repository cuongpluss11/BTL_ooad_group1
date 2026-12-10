package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import vn.edu.vnu.uet.nckh.domain.enums.ActorTypeEnum;

public record AuditLog(
        String logId,
        ActorTypeEnum actorType,
        String actorId,
        String username,
        String activeRole,
        String clientIpAddress,
        String actionName,
        String targetEntityName,
        String targetEntityId,
        Object previousDataValue,
        Object newDataValue,
        String outcome,
        LocalDateTime timestamp) {
    private static final Set<String> MASKED_KEYS = Set.of(
            "score",
            "oldscore",
            "newscore",
            "newappealscore",
            "finaldefensescore",
            "processscore",
            "comment",
            "lecturercomment",
            "councilresolutioncomment");

    public AuditLog copyWithMaskedScores() {
        return new AuditLog(
                logId,
                actorType,
                actorId,
                username,
                activeRole,
                clientIpAddress,
                actionName,
                targetEntityName,
                targetEntityId,
                maskValue(previousDataValue),
                maskValue(newDataValue),
                outcome,
                timestamp);
    }

    private static Object maskValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            var copy = new LinkedHashMap<String, Object>();
            for (var entry : map.entrySet()) {
                String key = String.valueOf(entry.getKey());
                String normalized = key.toLowerCase(Locale.ROOT).replace("_", "");
                copy.put(key, MASKED_KEYS.contains(normalized) ? "[MASKED]" : maskValue(entry.getValue()));
            }
            return copy;
        }
        if (value instanceof List<?> list) {
            return list.stream().map(AuditLog::maskValue).toList();
        }
        return value;
    }
}
