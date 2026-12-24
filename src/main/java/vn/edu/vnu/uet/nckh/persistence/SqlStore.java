package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

abstract class SqlStore {
    protected final JdbcTemplate jdbc;
    protected final ObjectMapper json;

    SqlStore(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    protected List<Map<String, Object>> list(String sql, Object... args) {
        return jdbc.queryForList(sql, args);
    }

    protected Map<String, Object> optional(String sql, Object... args) {
        return list(sql, args).stream().findFirst().orElse(null);
    }

    protected Map<String, Object> one(String sql, Object... args) {
        var row = optional(sql, args);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dữ liệu.");
        return row;
    }

    protected int run(String sql, Object... args) {
        return jdbc.update(sql, args);
    }

    protected int count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    protected List<String> strings(String sql, Object... args) {
        return jdbc.queryForList(sql, String.class, args);
    }

    protected String encode(Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Không thể mã hóa dữ liệu", e);
        }
    }
}
