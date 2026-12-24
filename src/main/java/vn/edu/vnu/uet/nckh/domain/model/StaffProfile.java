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
        String adminLevel) {
    public StaffProfile updateGeneralScheduleNote(String note) {
        return new StaffProfile(
                staffProfileId,
                accountId,
                lecturerCode,
                academicTitle,
                specialization,
                Rules.optional(note, 10000),
                councilRole,
                expertiseArea,
                facultyName,
                termPeriod,
                adminLevel);
    }
}
