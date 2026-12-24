package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.text;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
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

    public RegistrationShift openShift() {
        require(status == ShiftStatusEnum.UPCOMING, HttpStatus.CONFLICT, "Chỉ mở được ca đang chờ mở.");
        return new RegistrationShift(
                shiftId,
                periodId,
                shiftName,
                openTime,
                closeTime,
                minStudentQuota,
                ShiftStatusEnum.OPEN,
                cancelReason,
                scheduleVersion);
    }

    public RegistrationShift closeShift() {
        require(
                status == ShiftStatusEnum.OPEN || status == ShiftStatusEnum.UPCOMING,
                HttpStatus.CONFLICT,
                "Ca đăng ký không thể đóng ở trạng thái hiện tại.");
        return new RegistrationShift(
                shiftId,
                periodId,
                shiftName,
                openTime,
                closeTime,
                minStudentQuota,
                ShiftStatusEnum.CLOSED,
                cancelReason,
                scheduleVersion + 1);
    }

    public RegistrationShift cancelShift(String reason) {
        require(
                status == ShiftStatusEnum.UPCOMING || status == ShiftStatusEnum.OPEN,
                HttpStatus.CONFLICT,
                "Chỉ hủy được ca chưa đóng.");
        String cleaned = text(reason, 1000, "Lý do hủy ca", HttpStatus.UNPROCESSABLE_ENTITY);
        return new RegistrationShift(
                shiftId,
                periodId,
                shiftName,
                openTime,
                closeTime,
                minStudentQuota,
                ShiftStatusEnum.CANCELLED,
                cleaned,
                scheduleVersion + 1);
    }
}
