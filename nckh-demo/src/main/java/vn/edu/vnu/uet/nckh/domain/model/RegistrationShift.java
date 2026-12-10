package vn.edu.vnu.uet.nckh.domain.model;

import java.time.LocalDateTime;
import vn.edu.vnu.uet.nckh.domain.enums.ShiftStatusEnum;

public record RegistrationShift(
        String shiftId,
        String periodId,
        String shiftName,
        LocalDateTime openTime,
        LocalDateTime closeTime,
        int minStudentQuota,
        ShiftStatusEnum status,
        String cancelReason,
        long scheduleVersion) {
    public boolean isOpenAt(LocalDateTime now) {
        return status == ShiftStatusEnum.OPEN && !now.isBefore(openTime) && now.isBefore(closeTime);
    }
}
