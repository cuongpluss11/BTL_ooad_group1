package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Map;

public record StudentProfileDTO(
        @JsonProperty("profile_id") String profileId,
        @JsonProperty("student_code") String studentCode,
        @JsonProperty("class_name") String className,
        @JsonProperty("academic_year") String academicYear,
        BigDecimal gpa,
        BigDecimal cpa,
        @JsonProperty("phone_number") String phoneNumber,
        @JsonProperty("skills_json") String skillsJson,
        String experiences,
        @JsonProperty("research_interests_json") String researchInterestsJson,
        @JsonProperty("cv_file_id") String cvFileId,
        @JsonProperty("full_name") String fullName,
        String email) {
    public static StudentProfileDTO from(Map<String, Object> row) {
        return new StudentProfileDTO(
                str(row, "profile_id"),
                str(row, "student_code"),
                str(row, "class_name"),
                str(row, "academic_year"),
                decimal(row, "gpa"),
                decimal(row, "cpa"),
                str(row, "phone_number"),
                str(row, "skills_json"),
                str(row, "experiences"),
                str(row, "research_interests_json"),
                str(row, "cv_file_id"),
                str(row, "full_name"),
                str(row, "email"));
    }
}
