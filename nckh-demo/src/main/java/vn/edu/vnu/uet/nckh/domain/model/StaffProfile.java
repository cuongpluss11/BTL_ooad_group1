package vn.edu.vnu.uet.nckh.domain.model;

public record StaffProfile(
        String staffProfileId,
        String accountId,
        String lecturerCode,
        String academicTitle,
        String specialization,
        String generalScheduleNote,
        String councilRole,
        String expertiseArea,
        String facultyName,
        String termPeriod,
        String adminLevel) {}
