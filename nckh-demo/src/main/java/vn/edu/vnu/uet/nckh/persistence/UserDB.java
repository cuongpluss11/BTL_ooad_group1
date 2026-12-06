package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserDB extends SqlStore {
    UserDB(JdbcTemplate jdbc, ObjectMapper mapper) { super(jdbc, mapper); }

    public Map<String,Object> lock(String id) {
        return one("SELECT account_id, full_name, status FROM accounts WHERE account_id=? FOR UPDATE", id);
    }
    public Map<String,Object> findByUsername(String name) {
        return optional("SELECT * FROM accounts WHERE username=? FOR UPDATE", name);
    }
    public List<String> roles(String id) {
        return strings("SELECT r.role_code FROM account_roles a JOIN roles r USING(role_id) WHERE a.account_id=? ORDER BY r.role_code", id);
    }
    public List<String> activeWithRole(String role) {
        return strings("""
            SELECT a.account_id FROM accounts a JOIN account_roles ar USING(account_id)
            JOIN roles r USING(role_id) WHERE a.status='ACTIVE' AND r.role_code=?
            """, role);
    }
}
