package vn.edu.vnu.uet.nckh.security;

import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.UserDB;

@Component
public class LoginAttemptTracker {
    private final UserDB users;
    LoginAttemptTracker(UserDB users) { this.users = users; }

    public boolean unknownAttempt(String ip, LocalDateTime now) {
        String key = "login_ip:" + SessionTokenStore.digest(ip);
        users.run("""
            INSERT INTO system_configs(config_key,config_value,data_type) VALUES(?,'0','COUNTER')
            ON DUPLICATE KEY UPDATE config_key=config_key
            """, key);
        var row = users.one("SELECT config_value FROM system_configs WHERE config_key=? FOR UPDATE", key);
        String[] parts = row.get("config_value").toString().split("\\|");
        if (parts.length == 3 && LocalDateTime.parse(parts[2]).isAfter(now)) return false;
        LocalDateTime start = parts.length >= 2 ? LocalDateTime.parse(parts[1]) : now;
        int count = start.plusMinutes(5).isAfter(now) ? Integer.parseInt(parts[0]) + 1 : 1;
        if (count == 1) start = now;
        String value = count + "|" + start + (count >= 5 ? "|" + now.plusMinutes(30) : "");
        users.run("UPDATE system_configs SET config_value=?,updated_at=? WHERE config_key=?", value, now, key);
        return count == 5;
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 3600000)
    void trimExpired() {
        users.run("DELETE FROM system_configs WHERE data_type='COUNTER' AND config_key LIKE 'login_ip:%' AND updated_at < CURRENT_TIMESTAMP - INTERVAL 1 DAY");
    }
}
