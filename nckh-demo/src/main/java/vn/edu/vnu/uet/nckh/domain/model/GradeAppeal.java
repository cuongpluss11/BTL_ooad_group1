package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.require;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.score;
import static vn.edu.vnu.uet.nckh.domain.model.Rules.text;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import vn.edu.vnu.uet.nckh.domain.enums.AppealStatusEnum;

public record GradeAppeal(
        String appealId,
        String topicId,
        String studentId,
        String appealAssignmentId,
        String targetScoreCategory,
        String appealReason,
        String evidenceFileId,
        BigDecimal oldScore,
        BigDecimal newAppealScore,
        String councilResolutionComment,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt,
        AppealStatusEnum status) {
    public GradeAppeal resolve(BigDecimal newScore, String comment, LocalDateTime now) {
        require(
                status == AppealStatusEnum.UNDER_REVIEW,
                HttpStatus.CONFLICT,
                "Đơn khiếu nại chưa ở trạng thái đang xem xét.");
        return new GradeAppeal(
                appealId,
                topicId,
                studentId,
                appealAssignmentId,
                targetScoreCategory,
                appealReason,
                evidenceFileId,
                oldScore,
                score(newScore),
                text(comment, 5000, "Nhận xét phúc khảo", HttpStatus.UNPROCESSABLE_ENTITY),
                createdAt,
                now,
                AppealStatusEnum.RESOLVED);
    }

    public GradeAppeal reject(String comment, LocalDateTime now) {
        require(
                status == AppealStatusEnum.UNDER_REVIEW,
                HttpStatus.CONFLICT,
                "Đơn khiếu nại chưa ở trạng thái đang xem xét.");
        return new GradeAppeal(
                appealId,
                topicId,
                studentId,
                appealAssignmentId,
                targetScoreCategory,
                appealReason,
                evidenceFileId,
                oldScore,
                oldScore,
                text(comment, 5000, "Nhận xét phúc khảo", HttpStatus.UNPROCESSABLE_ENTITY),
                createdAt,
                now,
                AppealStatusEnum.REJECTED);
    }
}
