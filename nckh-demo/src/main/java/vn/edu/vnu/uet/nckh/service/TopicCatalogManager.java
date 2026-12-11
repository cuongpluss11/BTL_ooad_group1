package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.PeriodStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.AttachmentDB;
import vn.edu.vnu.uet.nckh.persistence.EvaluationDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

@Service
public class TopicCatalogManager {
    public static final int DEFAULT_PAGE_SIZE = 12;

    private final ResearchTopicDB db;
    private final AttachmentDB attachments;
    private final EvaluationDB evaluations;
    private final UserDB users;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    TopicCatalogManager(
            ResearchTopicDB db,
            AttachmentDB attachments,
            EvaluationDB evaluations,
            UserDB users,
            IFileSecurityAndStorageSystem files,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock) {
        this.db = db;
        this.attachments = attachments;
        this.evaluations = evaluations;
        this.users = users;
        this.files = files;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
    }

    public record TopicInput(
            String periodId,
            String title,
            String researchArea,
            String description,
            String selectionCriteria,
            String expectedProducts,
            Integer maxQuota,
            TopicEligibility.Criteria admissionCriteria) {}

    public record Page(List<Map<String, Object>> items, int page, int pageSize, int total) {}

    public Page search(String q, String area, String period, String status, int page, int size) {
        int pageIndex = Math.clamp(page, 0, 1000);
        int pageSize = Math.clamp(size, 1, 100);
        var results = db.searchTopics(q, area, period, status, pageIndex, pageSize);
        int total = db.countTopics(q, area, period, status);
        return new Page(results, pageIndex, pageSize, total);
    }

    public List<Map<String, Object>> own(String lecturer) {
        return db.findTopicsBySupervisor(lecturer);
    }

    public Map<String, Object> detail(String id, PrincipalAccount actor) {
        var topic = db.findVisibleTopicDetail(id);
        topic.put("guidance_files", attachments.findGuidanceFilesByTopic(id, false));
        if (actor != null && !actor.has("ADMIN")) {
            boolean published = !LocalDateTime.now(clock).isBefore(time(topic, "result_publish_date"));
            boolean student = actor.has("STUDENT") && published && db.member(actor.id(), id);
            boolean staff = actor.has("DEAN")
                    || actor.id().equals(topic.get("supervisor_id"))
                    || (actor.has("COUNCIL_MEMBER") && evaluations.isCouncilMemberAssigned(id, actor.id()));
            if (student || staff) topic.putAll(db.findFinalDefenseScore(id));
        }
        return topic;
    }

    public IFileSecurityAndStorageSystem.Download file(String id, String file) {
        db.ensureVisibleTopic(id);
        return files.load("TOPIC", id, file);
    }

    public List<Map<String, Object>> ownFiles(String actor, String topic) {
        require(
                actor.equals(db.findTopicSupervisor(topic).get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Bạn không hướng dẫn đề tài này.");
        return attachments.findGuidanceFilesByTopic(topic, false);
    }

    @Transactional
    public void removeFile(String actor, String topic, String file) {
        require(
                actor.equals(db.lockTopic(topic).get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Bạn không hướng dẫn đề tài này.");
        files.remove("TOPIC", topic, file);
        audit.record(actor, "TOPIC_GUIDANCE_REMOVED", "ResearchTopic", topic, Map.of("fileId", file));
    }

    @Transactional
    public Map<String, Object> propose(String actor, TopicInput input, IFileSecurityAndStorageSystem.Upload upload) {
        var criteria = input.admissionCriteria();
        require(
                criteria != null && criteria.minimumGpa() != null,
                HttpStatus.BAD_REQUEST,
                "Vui lòng nhập GPA tối thiểu.");
        criteria = criteria.validated();
        require(
                !criteria.studyYears().isEmpty(),
                HttpStatus.BAD_REQUEST,
                "Vui lòng chọn ít nhất một năm học được tuyển.");
        var period = db.lockPeriod(text(input.periodId(), 36, "Đợt"));
        var now = LocalDateTime.now(clock);
        require(
                !PeriodStatusEnum.DRAFT.name().equals(period.get("status"))
                        && !now.isBefore(time(period, "proposal_start_date"))
                        && now.isBefore(time(period, "proposal_end_date")),
                HttpStatus.CONFLICT,
                "Đợt đang ngoài thời gian nhận đề xuất.");
        String topic = id();
        db.insertTopic(
                topic,
                input.periodId(),
                actor,
                "NCKH-" + topic.substring(0, 8).toUpperCase(Locale.ROOT),
                title(input),
                area(input),
                description(input),
                optional(input.selectionCriteria(), 10000),
                optional(input.expectedProducts(), 10000),
                quota(input));
        db.updateAdmissionCriteria(topic, criteria.minimumGpa(), criteria.studyYears());
        if (upload != null)
            files.store(actor, "TOPIC", topic, IFileSecurityAndStorageSystem.Purpose.GUIDANCE_DOC, upload);
        notify.sendLinked(
                actor,
                users.activeWithRole("COUNCIL_MEMBER"),
                "Đề xuất nghiên cứu mới",
                input.title(),
                "WEB",
                "#approvals");
        audit.record(actor, "TOPIC_PROPOSED", "ResearchTopic", topic, Map.of("title", title(input)));
        return mutationDetail(topic);
    }

    @Transactional
    public Map<String, Object> edit(String actor, String topicId, TopicInput input, IFileSecurityAndStorageSystem.Upload upload) {
        var topic = db.lockTopic(topicId);
        require(
                actor.equals(topic.get("supervisor_id")),
                HttpStatus.FORBIDDEN,
                "Chỉ giảng viên hướng dẫn được cập nhật đề tài.");
        require(
                !TopicStatusEnum.REJECTED.name().equals(topic.get("status")),
                HttpStatus.CONFLICT,
                "Đề tài đã bị từ chối.");
        if (flag(topic, "is_core_locked")) {
            require(
                    input == null
                            || (input.title() == null
                                    && input.maxQuota() == null
                                    && input.researchArea() == null
                                    && input.description() == null
                                    && input.periodId() == null),
                    HttpStatus.CONFLICT,
                    "Thông tin cốt lõi đã khóa. Bạn có thể cập nhật tiêu chí, sản phẩm và tài liệu hướng dẫn.");
            if (input != null && (input.selectionCriteria() != null || input.expectedProducts() != null)) {
                db.updateSupervisedDetails(
                        topicId, optional(input.selectionCriteria(), 10000), optional(input.expectedProducts(), 10000));
            }
        } else {
            require(input != null, HttpStatus.BAD_REQUEST, "Thiếu nội dung đề tài.");
            require(
                    input.periodId() == null || input.periodId().equals(topic.get("period_id")),
                    HttpStatus.BAD_REQUEST,
                    "Không thể chuyển đề tài sang đợt khác.");
            db.updateTopicFull(
                    topicId,
                    title(input),
                    area(input),
                    description(input),
                    optional(input.selectionCriteria(), 10000),
                    optional(input.expectedProducts(), 10000),
                    quota(input));
        }
        if (input != null) saveAdmissionCriteria(topicId, input);
        if (upload != null)
            files.store(actor, "TOPIC", topicId, IFileSecurityAndStorageSystem.Purpose.GUIDANCE_DOC, upload);
        audit.record(
                actor, "TOPIC_UPDATED", "ResearchTopic", topicId, Map.of("coreLocked", flag(topic, "is_core_locked")));
        return mutationDetail(topicId);
    }

    Map<String, Object> mutationDetail(String topicId) {
        var topic = db.findTopicDetail(topicId);
        topic.put("guidance_files", attachments.findGuidanceFilesByTopic(topicId, false));
        return topic;
    }

    private void saveAdmissionCriteria(String topic, TopicInput input) {
        if (input.admissionCriteria() == null) return;
        var criteria = input.admissionCriteria().validated();
        db.updateAdmissionCriteria(topic, criteria.minimumGpa(), criteria.studyYears());
    }

    private static String title(TopicInput dto) {
        return text(dto.title(), 255, "Tên đề tài");
    }

    private static String area(TopicInput dto) {
        return text(dto.researchArea(), 150, "Lĩnh vực");
    }

    private static String description(TopicInput dto) {
        return text(dto.description(), 10000, "Mục tiêu");
    }

    private static int quota(TopicInput dto) {
        require(
                dto.maxQuota() != null && dto.maxQuota() >= 1 && dto.maxQuota() <= 5,
                HttpStatus.BAD_REQUEST,
                "Chỉ tiêu từ 1 đến 5 sinh viên.");
        return dto.maxQuota();
    }
}
