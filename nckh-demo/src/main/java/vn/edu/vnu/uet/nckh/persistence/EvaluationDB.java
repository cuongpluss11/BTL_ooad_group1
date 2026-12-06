package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.vnu.uet.nckh.domain.model.EvaluationRecord;
import vn.edu.vnu.uet.nckh.persistence.repo.EvaluationRecordRepository;

@Repository
public class EvaluationDB extends SqlStore {
    private final EvaluationRecordRepository records;
    EvaluationDB(JdbcTemplate jdbc, ObjectMapper mapper, EvaluationRecordRepository records) {
        super(jdbc, mapper);
        this.records = records;
    }

    public EvaluationRecord findRecord(String id) { return records.findById(id).orElseThrow(); }
    public void save(EvaluationRecord record) {
        records.saveAndFlush(record);
    }
}
