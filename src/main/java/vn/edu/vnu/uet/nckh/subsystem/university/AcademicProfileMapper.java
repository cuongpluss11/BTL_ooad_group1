package vn.edu.vnu.uet.nckh.subsystem.university;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IUniversityDBSystem.AcademicProfile;

@Component
class AcademicProfileMapper {
    AcademicProfile validateAndMap(AcademicProfile profile) {
        if (profile == null
                || profile.className() == null
                || profile.className().isBlank()
                || profile.className().length() > 64
                || profile.academicYear() == null
                || profile.academicYear().isBlank()
                || profile.academicYear().length() > 32
                || !validScore(profile.gpa())
                || !validScore(profile.cpa())) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Dữ liệu học vụ từ Trường không hợp lệ.");
        }
        return profile;
    }

    private static boolean validScore(BigDecimal score) {
        return score != null
                && score.scale() <= 2
                && score.signum() >= 0
                && score.compareTo(BigDecimal.valueOf(4)) <= 0;
    }
}
