package vn.edu.vnu.uet.nckh.persistence.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.vnu.uet.nckh.domain.model.EvaluationRecord;

public interface EvaluationRecordRepository extends JpaRepository<EvaluationRecord, String> {}
