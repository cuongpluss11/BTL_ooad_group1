package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

public record SystemConfigDTO(
        @JsonProperty("config_key") String configKey,
        @JsonProperty("config_value") String configValue,
        @JsonProperty("data_type") String dataType,
        String description,
        @JsonProperty("updated_by_admin_id") String updatedByAdminId,
        @JsonProperty("updated_at") LocalDateTime updatedAt) {
    public static SystemConfigDTO from(Map<String, Object> row) {
        return new SystemConfigDTO(
                str(row, "config_key"),
                str(row, "config_value"),
                str(row, "data_type"),
                str(row, "description"),
                str(row, "updated_by_admin_id"),
                time(row, "updated_at"));
    }
}
