package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.PeriodStatusEnum;

public record ResearchPeriod(
        String periodId,
        String periodName,
        String academicYear,
        LocalDateTime proposalStartDate,
        LocalDateTime proposalEndDate,
        LocalDateTime approvalEndDate,
        LocalDateTime registrationStartDate,
        LocalDateTime registrationEndDate,
        LocalDateTime reportDeadline,
        LocalDateTime defenseDate,
        LocalDateTime resultPublishDate,
        PeriodStatusEnum status,
        long scheduleVersion) {
    public PeriodStatusEnum resolveStatusAt(LocalDateTime now) {
        if (status == PeriodStatusEnum.DRAFT || status == PeriodStatusEnum.SUMMARIZED) return status;
        if (!now.isBefore(resultPublishDate)) return PeriodStatusEnum.RESULTS_PUBLISHED;
        if (!now.isBefore(reportDeadline)) return PeriodStatusEnum.DEFENSE_PHASE;
        if (!now.isBefore(registrationEndDate)) return PeriodStatusEnum.IN_EXECUTION;
        if (!now.isBefore(registrationStartDate)) return PeriodStatusEnum.REGISTRATION_OPEN;
        if (!now.isBefore(proposalStartDate)) return PeriodStatusEnum.PROPOSAL_OPEN;
        return PeriodStatusEnum.PUBLISHED;
    }
}
