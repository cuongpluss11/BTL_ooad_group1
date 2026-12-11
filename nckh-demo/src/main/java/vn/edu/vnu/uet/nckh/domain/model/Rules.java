package vn.edu.vnu.uet.nckh.domain.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Rules {
    private Rules() {}

    public static String id() {
        return UUID.randomUUID().toString();
    }

    public static void require(boolean condition, HttpStatus status, String message) {
        if (!condition) throw new ResponseStatusException(status, message);
    }

    public static String text(String value, int max, String label) {
        return text(value, max, label, HttpStatus.BAD_REQUEST);
    }

    public static String text(String value, int max, String label, HttpStatus status) {
        require(
                value != null && !value.isBlank() && value.strip().length() <= max,
                status,
                label + " là bắt buộc (tối đa " + max + " ký tự).");
        return value.strip();
    }

    public static String optional(String value, int max) {
        require(value == null || value.length() <= max, HttpStatus.BAD_REQUEST, "Nội dung vượt quá độ dài cho phép.");
        return value;
    }

    public static BigDecimal score(BigDecimal score) {
        require(
                score != null && score.scale() <= 2 && score.signum() >= 0 && score.compareTo(BigDecimal.TEN) <= 0,
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Điểm phải trong khoảng 0 đến 10, tối đa hai chữ số thập phân.");
        return score;
    }

    public static LocalDateTime time(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value instanceof Timestamp timestamp ? timestamp.toLocalDateTime() : (LocalDateTime) value;
    }

    public static String str(Map<String, Object> data, String key) {
        return (String) data.get(key);
    }

    public static int number(Map<String, Object> data, String key) {
        return ((Number) data.get(key)).intValue();
    }

    public static boolean flag(Map<String, Object> data, String key) {
        Object value = data.get(key);
        return value instanceof Boolean b ? b : ((Number) value).intValue() == 1;
    }
}
