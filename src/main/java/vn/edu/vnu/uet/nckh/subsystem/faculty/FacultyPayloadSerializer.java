package vn.edu.vnu.uet.nckh.subsystem.faculty;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
class FacultyPayloadSerializer {
    private final ObjectMapper json;

    FacultyPayloadSerializer(ObjectMapper json) {
        this.json = json;
    }

    String serialize(String shift, List<Map<String, Object>> topics) {
        try {
            return json.writeValueAsString(Map.of("shiftId", shift, "topics", topics));
        } catch (JsonProcessingException error) {
            throw new IllegalStateException("Không thể mã hóa dữ liệu đồng bộ Khoa.", error);
        }
    }
}
