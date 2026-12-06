package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AttachmentDB extends SqlStore {
    AttachmentDB(JdbcTemplate jdbc, ObjectMapper mapper) { super(jdbc, mapper); }
}
