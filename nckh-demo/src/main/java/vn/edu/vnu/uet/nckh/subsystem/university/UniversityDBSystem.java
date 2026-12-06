package vn.edu.vnu.uet.nckh.subsystem.university;

import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IUniversityDBSystem;

@Component
public class UniversityDBSystem implements IUniversityDBSystem {
    private final UniversityApiAdapter adapter;
    private final AcademicProfileMapper mapper;

    UniversityDBSystem(UniversityApiAdapter adapter, AcademicProfileMapper mapper) {
        this.adapter = adapter;
        this.mapper = mapper;
    }

    @Override
    public AcademicProfile syncStudentAcademicInfo(String studentCode) {
        return mapper.validateAndMap(adapter.fetchAcademicProfile(studentCode));
    }
}
