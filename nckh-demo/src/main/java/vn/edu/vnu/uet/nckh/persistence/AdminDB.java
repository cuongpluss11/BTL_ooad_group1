package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminDB extends SqlStore {
    AdminDB(JdbcTemplate jdbc, ObjectMapper mapper) { super(jdbc, mapper); }
}
