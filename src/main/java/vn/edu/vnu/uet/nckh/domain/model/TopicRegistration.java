package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.text;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum;

public record TopicRegistration(
        String registrationId,
        String topicId,
        String studentId,
        String periodId,
        String profileSnapshotJson,
        LocalDateTime registeredAt,
        LocalDateTime approvedOrRejectedAt,
        String rejectionOrCancelReason,
        RegistrationStatusEnum status) {
    public TopicRegistration approve(LocalDateTime now) {
        require(status == RegistrationStatusEnum.PENDING, HttpStatus.CONFLICT, "Chỉ duyệt được đơn đang chờ.");
        return new TopicRegistration(
                registrationId,
                topicId,
                studentId,
                periodId,
                profileSnapshotJson,
                registeredAt,
                now,
                null,
                RegistrationStatusEnum.APPROVED);
    }

    public TopicRegistration reject(String reason, LocalDateTime now) {
        require(status == RegistrationStatusEnum.PENDING, HttpStatus.CONFLICT, "Chỉ từ chối được đơn đang chờ.");
        String cleaned = text(reason, 1000, "Lý do từ chối", HttpStatus.UNPROCESSABLE_ENTITY);
        return new TopicRegistration(
                registrationId,
                topicId,
                studentId,
                periodId,
                profileSnapshotJson,
                registeredAt,
                now,
                cleaned,
                RegistrationStatusEnum.REJECTED);
    }

    public TopicRegistration cancelDueToOtherApproval(LocalDateTime now) {
        require(status == RegistrationStatusEnum.PENDING, HttpStatus.CONFLICT, "Chỉ hủy được đơn đang chờ.");
        return new TopicRegistration(
                registrationId,
                topicId,
                studentId,
                periodId,
                profileSnapshotJson,
                registeredAt,
                now,
                "Sinh viên đã được duyệt vào đề tài khác.",
                RegistrationStatusEnum.CANCELLED);
    }

    public TopicRegistration unassign(String reason, LocalDateTime now) {
        require(status == RegistrationStatusEnum.APPROVED, HttpStatus.CONFLICT, "Chỉ hủy phân công đơn đã được duyệt.");
        String cleaned = text(reason, 1000, "Lý do hủy phân công", HttpStatus.UNPROCESSABLE_ENTITY);
        return new TopicRegistration(
                registrationId,
                topicId,
                studentId,
                periodId,
                profileSnapshotJson,
                registeredAt,
                now,
                cleaned,
                RegistrationStatusEnum.UNASSIGNED);
    }
}
