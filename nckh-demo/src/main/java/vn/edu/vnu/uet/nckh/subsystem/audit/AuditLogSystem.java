package vn.edu.vnu.uet.nckh.subsystem.audit;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.id;

@Component
public class AuditLogSystem implements IAuditLogSystem {
    private final AdminDB db;
    private final ObjectMapper mapper;
    AuditLogSystem(AdminDB db, ObjectMapper mapper) { this.db = db; this.mapper = mapper; }

    @Override public void record(String actor, String action, String target, String targetId, Map<String,?> data) {
        insert(actor, null, action, target, targetId, data, "SUCCESS");
    }

    @Override @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void rejected(String actor, String ip, String action, String target, String targetId, Map<String,?> data) {
        insert(actor, ip, action, target, targetId, data, "REJECTED");
    }

    private void insert(String actor, String ip, String action, String target, String targetId, Map<String,?> data, String outcome) {
        db.run("""
            INSERT INTO audit_logs(log_id,actor_type,actor_id,client_ip_address,action_name,target_entity_name,target_entity_id,new_data_value,outcome)
            VALUES(?,?,?,?,?,?,?,?,?)
            """, id(), actor == null ? (ip == null ? "SYSTEM" : "ANONYMOUS") : "USER", actor, ip,
            action, target, targetId, db.encode(sanitize(data)), outcome);
    }

    @Override public List<Map<String,Object>> listMasked() {
        return db.list("""
            SELECT log_id,actor_type,actor_id,action_name,target_entity_name,target_entity_id,
            previous_data_value,new_data_value,outcome,timestamp FROM audit_logs
            ORDER BY timestamp DESC,log_id DESC LIMIT 150
            """).stream().map(row -> {
                row.put("new_data_value", readMasked(row.get("new_data_value")));
                row.put("previous_data_value", readMasked(row.get("previous_data_value")));
                return row;
            }).toList();
    }

    private Object readMasked(Object json) {
        if (json == null) return null;
        try {
            return mask(mapper.readValue(json.toString(), new TypeReference<Map<String,Object>>() {}));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            return "[MASKED]";
        }
    }

    private static Object mask(Object value) {
        if (value instanceof Map<?,?> map) {
            var copy = new LinkedHashMap<String,Object>();
            map.forEach((key,item) -> {
                String name = key.toString();
                String lower = name.toLowerCase(java.util.Locale.ROOT);
                copy.put(name, lower.contains("score") || lower.contains("comment") ? "[MASKED]" : mask(item));
            });
            return copy;
        }
        if (value instanceof List<?> list) return list.stream().map(AuditLogSystem::mask).toList();
        return value;
    }

    private static Map<String,Object> sanitize(Map<String,?> data) {
        var clean = new LinkedHashMap<String,Object>();
        data.forEach((key,value) -> {
            String lower = key.toLowerCase(java.util.Locale.ROOT);
            if (!Set.of("password", "passwordhash", "token", "sessiontoken", "secret", "authorization").contains(lower))
                clean.put(key, value);
        });
        return clean;
    }
}
