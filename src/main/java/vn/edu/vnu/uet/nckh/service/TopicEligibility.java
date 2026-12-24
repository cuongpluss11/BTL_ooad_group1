package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class TopicEligibility {
    private static final Pattern COHORT = Pattern.compile("^\\s*(\\d{4})(?:\\s*[-–—/]\\s*\\d{4})?\\s*$");
    private static final TypeReference<List<Integer>> YEAR_LIST = new TypeReference<>() {};
    private final ObjectMapper json;
    private final Clock clock;

    TopicEligibility(ObjectMapper json, Clock clock) {
        this.json = json;
        this.clock = clock;
    }

    public record Criteria(BigDecimal minimumGpa, List<Integer> studyYears) {
        Criteria validated() {
            require(
                    minimumGpa == null
                            || (minimumGpa.stripTrailingZeros().scale() <= 2
                                    && minimumGpa.signum() >= 0
                                    && minimumGpa.compareTo(BigDecimal.valueOf(4)) <= 0),
                    HttpStatus.BAD_REQUEST,
                    "GPA tối thiểu phải từ 0 đến 4, tối đa hai chữ số thập phân.");
            List<Integer> years = studyYears == null ? List.of() : studyYears;
            require(
                    years.stream().allMatch(year -> year != null && year >= 1 && year <= 3),
                    HttpStatus.BAD_REQUEST,
                    "Năm học phải là năm 1, 2 hoặc 3.");
            return new Criteria(minimumGpa, years.stream().distinct().sorted().toList());
        }
    }

    public record Result(Integer studyYear, List<String> warnings) {}

    Result check(Map<String, Object> topic, Map<String, Object> profile) {
        var warnings = new ArrayList<String>();
        var minimumGpa = (BigDecimal) topic.get("minimum_gpa");
        var gpa = (BigDecimal) profile.get("gpa");
        Integer year = studyYear((String) profile.get("academic_year"));
        var allowedYears = readYears((String) topic.get("eligible_study_years"));
        if (minimumGpa != null) {
            if (gpa == null) warnings.add("Hồ sơ chưa có GPA để đối chiếu.");
            else if (gpa.compareTo(minimumGpa) < 0) warnings.add("GPA hiện tại thấp hơn mức tối thiểu của đề tài.");
        }
        if (!allowedYears.isEmpty()) {
            if (year == null) warnings.add("Chưa xác định được năm học từ khóa tuyển sinh.");
            else if (!allowedYears.contains(year)) warnings.add("Năm học hiện tại ngoài các năm đề tài tuyển.");
        }
        return new Result(year, List.copyOf(warnings));
    }

    private List<Integer> readYears(String raw) {
        if (raw == null) return List.of();
        try {
            return json.readValue(raw, YEAR_LIST);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Invalid stored topic study years", ex);
        }
    }

    private Integer studyYear(String cohort) {
        if (cohort == null) return null;
        var match = COHORT.matcher(cohort);
        if (!match.matches()) return null;
        var date = LocalDate.now(clock);
        int year = date.getYear() - (date.getMonthValue() < 9 ? 1 : 0) - Integer.parseInt(match.group(1)) + 1;
        return year > 0 ? year : null;
    }
}
