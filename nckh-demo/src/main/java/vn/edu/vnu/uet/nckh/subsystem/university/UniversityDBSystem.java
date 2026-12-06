package vn.edu.vnu.uet.nckh.subsystem.university;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IUniversityDBSystem;

@Component
public class UniversityDBSystem implements IUniversityDBSystem {
    private final RestClient web;
    private final String base;
    UniversityDBSystem(RestClient web, @Value("${nckh.university-url}") String base) {
        this.web = web;
        this.base = base;
    }

    @Override public AcademicProfile readAcademicProfile(String code) {
        try {
            var profile = web.get().uri(base + "/students/{code}/academic", code).retrieve().body(AcademicProfile.class);
            if (profile == null || profile.className() == null || profile.className().length() > 64 ||
                profile.academicYear() == null || profile.academicYear().length() > 32 ||
                !valid(profile.gpa()) || !valid(profile.cpa())) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Dữ liệu học vụ từ Trường không hợp lệ.");
            }
            return profile;
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa thể lấy dữ liệu học vụ từ Trường.");
        }
    }

    private static boolean valid(BigDecimal score) {
        return score != null && score.scale() <= 2 && score.signum() >= 0 && score.compareTo(BigDecimal.valueOf(4)) <= 0;
    }
}
