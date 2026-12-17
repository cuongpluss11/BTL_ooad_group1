package vn.edu.vnu.uet.nckh.domain.model;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;

public final class ResearchTopic {
    private final String topicId;
    private final String periodId;
    private final String supervisorId;
    private final String topicCode;
    private String title;
    private String researchArea;
    private String descriptionAndObjectives;
    private String selectionCriteria;
    private String expectedProducts;
    private int maxQuota;
    private int currentApprovedStudents;
    private boolean coreLocked;
    private BigDecimal finalDefenseScore;
    private String rejectionReason;
    private TopicStatusEnum status;
    private long version;

    public record UpdateCommand(
            String periodId,
            String title,
            String researchArea,
            String description,
            String selectionCriteria,
            String expectedProducts,
            Integer maxQuota) {}

    public ResearchTopic(
            String topicId,
            String periodId,
            String supervisorId,
            String topicCode,
            String title,
            String researchArea,
            String descriptionAndObjectives,
            String selectionCriteria,
            String expectedProducts,
            int maxQuota,
            int currentApprovedStudents,
            boolean coreLocked,
            BigDecimal finalDefenseScore,
            String rejectionReason,
            TopicStatusEnum status,
            long version) {
        this.topicId = topicId;
        this.periodId = periodId;
        this.supervisorId = supervisorId;
        this.topicCode = topicCode;
        this.title = title;
        this.researchArea = researchArea;
        this.descriptionAndObjectives = descriptionAndObjectives;
        this.selectionCriteria = selectionCriteria;
        this.expectedProducts = expectedProducts;
        this.maxQuota = maxQuota;
        this.currentApprovedStudents = currentApprovedStudents;
        this.coreLocked = coreLocked;
        this.finalDefenseScore = finalDefenseScore;
        this.rejectionReason = rejectionReason;
        this.status = status;
        this.version = version;
    }

    public int remainingQuota() {
        return Math.max(0, maxQuota - currentApprovedStudents);
    }

    public void approveAndLockCoreFields() {
        require(
                status == TopicStatusEnum.PENDING_APPROVAL,
                HttpStatus.CONFLICT,
                "Chỉ duyệt được đề tài đang chờ phê duyệt.");
        this.status = TopicStatusEnum.APPROVED;
        this.coreLocked = true;
        this.version++;
    }

    public void rejectWithReason(String reason) {
        require(
                status == TopicStatusEnum.PENDING_APPROVAL,
                HttpStatus.CONFLICT,
                "Chỉ từ chối được đề tài đang chờ phê duyệt.");
        this.rejectionReason = text(reason, 1000, "Lý do từ chối", HttpStatus.UNPROCESSABLE_ENTITY);
        this.status = TopicStatusEnum.REJECTED;
        this.version++;
    }

    public boolean incrementApprovedStudents() {
        if (status != TopicStatusEnum.APPROVED || currentApprovedStudents >= maxQuota) return false;
        currentApprovedStudents++;
        if (currentApprovedStudents == maxQuota) {
            status = TopicStatusEnum.FULL_QUOTA;
        }
        version++;
        return true;
    }

    public void decrementApprovedStudents() {
        require(currentApprovedStudents > 0, HttpStatus.CONFLICT, "Không có sinh viên để hủy phân công.");
        currentApprovedStudents--;
        if (status == TopicStatusEnum.FULL_QUOTA) {
            status = TopicStatusEnum.APPROVED;
        }
        version++;
    }

    public void finalizeDefenseScore(BigDecimal avgScore) {
        require(
                status == TopicStatusEnum.UNDER_EVALUATION || status == TopicStatusEnum.UNDER_APPEAL,
                HttpStatus.CONFLICT,
                "Đề tài chưa ở giai đoạn chốt điểm nghiệm thu hoặc phúc khảo.");
        this.finalDefenseScore = score(avgScore);
        this.status = TopicStatusEnum.EVALUATED;
        this.version++;
    }

    public void updateSupervisedInfo(UpdateCommand input) {
        require(status != TopicStatusEnum.REJECTED, HttpStatus.CONFLICT, "Đề tài đã bị từ chối.");
        if (coreLocked) {
            require(
                    input == null
                            || (input.title() == null
                                    && input.maxQuota() == null
                                    && input.researchArea() == null
                                    && input.description() == null
                                    && input.periodId() == null),
                    HttpStatus.CONFLICT,
                    "Thông tin cốt lõi đã khóa. Bạn có thể cập nhật tiêu chí, sản phẩm và tài liệu hướng dẫn.");
            if (input != null) {
                if (input.selectionCriteria() != null)
                    this.selectionCriteria = optional(input.selectionCriteria(), 10000);
                if (input.expectedProducts() != null) this.expectedProducts = optional(input.expectedProducts(), 10000);
                if (input.selectionCriteria() != null || input.expectedProducts() != null) this.version++;
            }
            return;
        }
        require(input != null, HttpStatus.BAD_REQUEST, "Thiếu nội dung đề tài.");
        require(
                input.periodId() == null || input.periodId().equals(periodId),
                HttpStatus.BAD_REQUEST,
                "Không thể chuyển đề tài sang đợt khác.");
        require(
                input.maxQuota() != null && input.maxQuota() >= 1 && input.maxQuota() <= 5,
                HttpStatus.BAD_REQUEST,
                "Chỉ tiêu từ 1 đến 5 sinh viên.");
        this.title = text(input.title(), 255, "Tên đề tài");
        this.researchArea = text(input.researchArea(), 150, "Lĩnh vực");
        this.descriptionAndObjectives = text(input.description(), 10000, "Mục tiêu");
        this.selectionCriteria = optional(input.selectionCriteria(), 10000);
        this.expectedProducts = optional(input.expectedProducts(), 10000);
        this.maxQuota = input.maxQuota();
        this.version++;
    }

    public String topicId() {
        return topicId;
    }

    public String periodId() {
        return periodId;
    }

    public String supervisorId() {
        return supervisorId;
    }

    public String topicCode() {
        return topicCode;
    }

    public String title() {
        return title;
    }

    public String researchArea() {
        return researchArea;
    }

    public String descriptionAndObjectives() {
        return descriptionAndObjectives;
    }

    public String selectionCriteria() {
        return selectionCriteria;
    }

    public String expectedProducts() {
        return expectedProducts;
    }

    public int maxQuota() {
        return maxQuota;
    }

    public int currentApprovedStudents() {
        return currentApprovedStudents;
    }

    public boolean isCoreLocked() {
        return coreLocked;
    }

    public BigDecimal finalDefenseScore() {
        return finalDefenseScore;
    }

    public String rejectionReason() {
        return rejectionReason;
    }

    public TopicStatusEnum status() {
        return status;
    }

    public long version() {
        return version;
    }
}
