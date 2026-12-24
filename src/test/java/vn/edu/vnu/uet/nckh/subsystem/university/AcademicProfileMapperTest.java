package vn.edu.vnu.uet.nckh.subsystem.university;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IUniversityDBSystem.AcademicProfile;

class AcademicProfileMapperTest {
    private final AcademicProfileMapper mapper = new AcademicProfileMapper();

    @Test
    void acceptsCompleteAcademicRecord() {
        var profile = profile("K69-IT", "2024–2028");
        assertThat(mapper.validateAndMap(profile)).isEqualTo(profile);
    }

    @Test
    void rejectsBlankAcademicFieldsBeforeUpdatingLocalProfile() {
        assertThatThrownBy(() -> mapper.validateAndMap(profile(" ", "2024–2028")))
                .isInstanceOfSatisfying(ResponseStatusException.class, error -> assertThat(error.getStatusCode())
                        .isEqualTo(HttpStatus.BAD_GATEWAY));
        assertThatThrownBy(() -> mapper.validateAndMap(profile("K69-IT", "\t")))
                .isInstanceOfSatisfying(ResponseStatusException.class, error -> assertThat(error.getStatusCode())
                        .isEqualTo(HttpStatus.BAD_GATEWAY));
    }

    private static AcademicProfile profile(String className, String academicYear) {
        return new AcademicProfile(className, academicYear, new BigDecimal("3.72"), new BigDecimal("3.61"));
    }
}
