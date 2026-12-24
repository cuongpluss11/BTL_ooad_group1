package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

public record AuditLogDTO(
        @JsonProperty("log_id") String logId,
        @JsonProperty("actor_type") String actorType,
        @JsonProperty("actor_id") String actorId,
        String username,
        @JsonProperty("active_role") String activeRole,
        @JsonProperty("client_ip_address") String clientIpAddress,
        @JsonProperty("action_name") String actionName,
        @JsonProperty("target_entity_name") String targetEntityName,
        @JsonProperty("target_entity_id") String targetEntityId,
        @JsonProperty("previous_data_value") Object previousDataValue,
        @JsonProperty("new_data_value") Object newDataValue,
        String outcome,
        LocalDateTime timestamp) {
    public static AuditLogDTO from(Map<String, Object> row) {
        return new AuditLogDTO(
                str(row, "log_id"),
                str(row, "actor_type"),
                str(row, "actor_id"),
                str(row, "username"),
                str(row, "active_role"),
                str(row, "client_ip_address"),
                str(row, "action_name"),
                str(row, "target_entity_name"),
                str(row, "target_entity_id"),
                row.get("previous_data_value"),
                row.get("new_data_value"),
                str(row, "outcome"),
                time(row, "timestamp"));
    }
}
