package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;

import java.time.LocalDateTime;
import java.util.Arrays;
import org.springframework.http.HttpStatus;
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
    public void validateChronologicalMilestones() {
        var dates = Arrays.asList(
                proposalStartDate,
                proposalEndDate,
                approvalEndDate,
                registrationStartDate,
                registrationEndDate,
                reportDeadline,
                defenseDate,
                resultPublishDate);
        require(!dates.contains(null), HttpStatus.UNPROCESSABLE_ENTITY, "Điền đủ các mốc thời gian của đợt NCKH.");
        for (int i = 1; i < dates.size(); i++) {
            require(
                    dates.get(i).isAfter(dates.get(i - 1)),
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Các mốc thời gian phải tăng theo thứ tự.");
        }
    }

    public boolean isProposalOpen(LocalDateTime now) {
        return status != PeriodStatusEnum.DRAFT
                && status != PeriodStatusEnum.SUMMARIZED
                && !now.isBefore(proposalStartDate)
                && now.isBefore(proposalEndDate);
    }

    public boolean isResultsPublished(LocalDateTime now) {
        return status != PeriodStatusEnum.DRAFT && !now.isBefore(resultPublishDate);
    }

    public ResearchPeriod incrementScheduleVersion() {
        return new ResearchPeriod(
                periodId,
                periodName,
                academicYear,
                proposalStartDate,
                proposalEndDate,
                approvalEndDate,
                registrationStartDate,
                registrationEndDate,
                reportDeadline,
                defenseDate,
                resultPublishDate,
                status,
                scheduleVersion + 1);
    }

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
