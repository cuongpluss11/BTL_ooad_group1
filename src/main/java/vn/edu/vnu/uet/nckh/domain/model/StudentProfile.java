package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;

public record StudentProfile(
        String profileId,
        String accountId,
        String studentCode,
        String className,
        String academicYear,
        BigDecimal gpa,
        BigDecimal cpa,
        String phoneNumber,
        String skillsJson,
        String experiences,
        String researchInterestsJson,
        String cvFileId,
        LocalDateTime updatedAt) {
    public StudentProfile updateAcademicFields(
            String className, String academicYear, BigDecimal gpa, BigDecimal cpa, LocalDateTime now) {
        require(
                gpa == null || (gpa.compareTo(BigDecimal.ZERO) >= 0 && gpa.compareTo(BigDecimal.valueOf(4)) <= 0),
                HttpStatus.BAD_REQUEST,
                "GPA phải nằm trong khoảng [0, 4].");
        require(
                cpa == null || (cpa.compareTo(BigDecimal.ZERO) >= 0 && cpa.compareTo(BigDecimal.valueOf(4)) <= 0),
                HttpStatus.BAD_REQUEST,
                "CPA phải nằm trong khoảng [0, 4].");
        return new StudentProfile(
                profileId,
                accountId,
                studentCode,
                className,
                academicYear,
                gpa,
                cpa,
                phoneNumber,
                skillsJson,
                experiences,
                researchInterestsJson,
                cvFileId,
                now);
    }

    public StudentProfile updateSelfDeclaredInfo(
            String phone, String skillsJson, String experiences, String researchInterestsJson, LocalDateTime now) {
        return new StudentProfile(
                profileId,
                accountId,
                studentCode,
                className,
                academicYear,
                gpa,
                cpa,
                Rules.optional(phone, 20),
                skillsJson,
                Rules.optional(experiences, 10000),
                researchInterestsJson,
                cvFileId,
                now);
    }

    public StudentProfile attachCv(String fileId, LocalDateTime now) {
        return new StudentProfile(
                profileId,
                accountId,
                studentCode,
                className,
                academicYear,
                gpa,
                cpa,
                phoneNumber,
                skillsJson,
                experiences,
                researchInterestsJson,
                Rules.text(fileId, 36, "Mã tệp CV"),
                now);
    }
}
