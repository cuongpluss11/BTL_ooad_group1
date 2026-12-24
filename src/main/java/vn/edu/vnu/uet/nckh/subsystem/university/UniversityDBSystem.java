package vn.edu.vnu.uet.nckh.subsystem.university;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IUniversityDBSystem;

@Component
class UniversityDBSystem implements IUniversityDBSystem {
    private final UniversityApiAdapter adapter;
    private final AcademicProfileMapper mapper;

    UniversityDBSystem(UniversityApiAdapter adapter, AcademicProfileMapper mapper) {
        this.adapter = adapter;
        this.mapper = mapper;
    }

    @Override
    public AcademicProfile syncStudentAcademicInfo(String studentCode) {
        if (studentCode == null || studentCode.isBlank() || studentCode.length() > 32) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Mã sinh viên dùng để đồng bộ không hợp lệ.");
        }
        return mapper.validateAndMap(adapter.fetchAcademicProfile(studentCode));
    }
}
