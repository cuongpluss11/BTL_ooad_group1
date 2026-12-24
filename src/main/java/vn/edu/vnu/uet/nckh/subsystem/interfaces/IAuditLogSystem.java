package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.util.List;
import java.util.Map;

public interface IAuditLogSystem {
    void recordImmutableLog(AuditEvent event);

    void recordRejectedLog(AuditEvent event);

    List<Map<String, Object>> retrieveAuditLogs(AuditLogFilter filter);

    void record(String actor, String action, String target, String id, Map<String, ?> data);

    void rejected(String actor, String ip, String action, String target, String id, Map<String, ?> data);

    default void recordChange(
            String actor, String action, String target, String id, Map<String, ?> previous, Map<String, ?> data) {
        recordImmutableLog(new AuditEvent(actor, null, action, target, id, previous, data));
    }
}
