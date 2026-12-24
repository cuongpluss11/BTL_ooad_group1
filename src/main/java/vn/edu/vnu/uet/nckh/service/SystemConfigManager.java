package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;

@Service
public class SystemConfigManager {
    private final AdminDB admin;
    private final IAuditLogSystem audit;

    SystemConfigManager(AdminDB admin, IAuditLogSystem audit) {
        this.admin = admin;
        this.audit = audit;
    }

    public record ConfigUpdateInput(String value) {}

    public List<Map<String, Object>> list() {
        return admin.listEditableConfigs();
    }

    @Transactional
    public Map<String, Object> update(String adminId, String key, String rawValue) {
        String configKey = text(key, 100, "Khóa cấu hình");
        var existing = admin.findEditableConfigForUpdate(configKey);
        String dataType = str(existing, "data_type");
        String value = text(rawValue, 255, "Giá trị cấu hình");
        if ("INTEGER".equals(dataType)) {
            int parsed;
            try {
                parsed = Integer.parseInt(value);
            } catch (NumberFormatException error) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giá trị phải là số nguyên dương.");
            }
            require(parsed > 0 && parsed <= 100000, HttpStatus.BAD_REQUEST, "Giá trị số nguyên phải từ 1 đến 100000.");
            value = Integer.toString(parsed);
        }
        String previous = str(existing, "config_value");
        admin.updateEditableConfig(configKey, value, adminId);
        audit.recordChange(
                adminId,
                "SYSTEM_CONFIG_UPDATED",
                "SystemConfig",
                null,
                Map.of("key", configKey, "value", previous),
                Map.of("key", configKey, "value", value));
        return admin.findEditableConfigForUpdate(configKey);
    }
}
