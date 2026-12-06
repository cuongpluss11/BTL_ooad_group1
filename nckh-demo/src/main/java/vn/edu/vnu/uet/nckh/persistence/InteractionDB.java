package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InteractionDB extends SqlStore {
    InteractionDB(JdbcTemplate jdbc, ObjectMapper mapper) { super(jdbc, mapper); }
}
