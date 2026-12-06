package vn.edu.vnu.uet.nckh.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ResearchTopicDB extends SqlStore {
    ResearchTopicDB(JdbcTemplate jdbc, ObjectMapper mapper) { super(jdbc, mapper); }

    public Map<String,Object> lockTopic(String id) {
        return one("SELECT * FROM research_topics WHERE topic_id=? FOR UPDATE", id);
    }
    public Map<String,Object> lockPeriod(String id) {
        return one("SELECT * FROM research_periods WHERE period_id=? FOR UPDATE", id);
    }
    public Map<String,Object> lockShift(String id) {
        return one("SELECT * FROM registration_shifts WHERE shift_id=? FOR UPDATE", id);
    }
    public boolean member(String account, String topic) {
        return count("SELECT COUNT(*) FROM student_period_memberships WHERE student_id=? AND topic_id=? AND is_active", account, topic) > 0;
    }

    public Map<String,Object> currentPeriod() {
        return optional("""
            SELECT p.* FROM research_periods p JOIN system_configs c ON c.config_value=p.period_id
            WHERE c.config_key='current_research_period' AND p.status<>'DRAFT'
            """);
    }

    public List<Map<String,Object>> guidanceFiles(String topic,boolean includeWorkspace) {
        return list("""
            SELECT file_id,original_file_name,size_bytes,uploaded_at,linked_entity_type FROM attachment_metadata
            WHERE (linked_entity_type='TOPIC' OR (? AND linked_entity_type='RESEARCH_WORKSPACE'))
            AND linked_entity_id=? AND attachment_type='GUIDANCE_DOC'
            AND storage_status='AVAILABLE' AND scan_status='CLEAN' ORDER BY uploaded_at DESC,file_id
            """,includeWorkspace,topic);
    }
}
