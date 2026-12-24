package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.math.BigDecimal;

public interface IUniversityDBSystem {
    record AcademicProfile(String className, String academicYear, BigDecimal gpa, BigDecimal cpa) {}

    AcademicProfile syncStudentAcademicInfo(String studentCode);

    default AcademicProfile readAcademicProfile(String code) {
        return syncStudentAcademicInfo(code);
    }
}
