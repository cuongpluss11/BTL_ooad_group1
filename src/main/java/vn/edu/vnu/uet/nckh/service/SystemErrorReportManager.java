package vn.edu.vnu.uet.nckh.service;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.vnu.uet.nckh.domain.enums.ErrorReportStatusEnum;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.AuditEvent;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

@Service
public class SystemErrorReportManager {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AdminDB admin;
    private final UserDB users;
    private final IFileSecurityAndStorageSystem files;
    private final INotificationSystem notify;
    private final IAuditLogSystem audit;
    private final Clock clock;

    SystemErrorReportManager(
            AdminDB admin,
            UserDB users,
            IFileSecurityAndStorageSystem files,
            INotificationSystem notify,
            IAuditLogSystem audit,
            Clock clock) {
        this.admin = admin;
        this.users = users;
        this.files = files;
        this.notify = notify;
        this.audit = audit;
        this.clock = clock;
    }

    public record ErrorReportInput(String senderEmail, String title, String errorDescription) {}

    public record ResolutionInput(String resolution) {}

    @Transactional
    public String submit(
            PrincipalAccount actor,
            String clientIp,
            ErrorReportInput input,
            IFileSecurityAndStorageSystem.Upload attachment) {
        require(input != null, HttpStatus.BAD_REQUEST, "Thiếu nội dung báo cáo lỗi.");
        String reporterId = actor == null ? null : actor.id();
        String rawEmail = (input.senderEmail() == null || input.senderEmail().isBlank()) && reporterId != null
                ? users.email(reporterId)
                : input.senderEmail();
        String email = text(rawEmail, 150, "Email liên hệ");
        require(EMAIL.matcher(email).matches(), HttpStatus.BAD_REQUEST, "Địa chỉ email không hợp lệ.");
        String title = text(input.title(), 200, "Tiêu đề lỗi");
        String description = text(input.errorDescription(), 8000, "Mô tả lỗi");
        String reportId = id();
        String fileId = null;
        if (attachment != null) {
            require(reporterId != null, HttpStatus.BAD_REQUEST, "Vui lòng đăng nhập để đính kèm tệp minh chứng.");
            fileId = files.store(
                    reporterId,
                    "ERROR_REPORT",
                    reportId,
                    IFileSecurityAndStorageSystem.Purpose.ERROR_ATTACHMENT,
                    attachment);
        }
        admin.insertErrorReport(reportId, reporterId, email, title, description, fileId);
        var admins = users.activeWithRole("ADMIN");
        if (!admins.isEmpty()) {
            notify.sendLinked(
                    reporterId, admins, "Báo cáo lỗi hệ thống mới", title + " (" + email + ")", "WEB", "#errorReports");
        }
        audit.recordImmutableLog(new AuditEvent(
                reporterId,
                clientIp,
                "ERROR_REPORT_SUBMITTED",
                "SystemErrorReport",
                reportId,
                Map.of(),
                Map.of("title", title, "anonymous", reporterId == null)));
        return reportId;
    }

    public List<Map<String, Object>> list(String status) {
        String normalized = status == null ? "" : status.strip();
        if (!normalized.isEmpty()) {
            require(
                    Set.of(
                                    ErrorReportStatusEnum.NEW.name(),
                                    ErrorReportStatusEnum.IN_PROGRESS.name(),
                                    ErrorReportStatusEnum.RESOLVED.name(),
                                    ErrorReportStatusEnum.REJECTED.name())
                            .contains(normalized),
                    HttpStatus.BAD_REQUEST,
                    "Trạng thái báo cáo lỗi không hợp lệ.");
        }
        return admin.listErrorReports(normalized);
    }

    @Transactional
    public void take(String adminId, String reportId) {
        var row = admin.lockErrorReport(reportId);
        require(
                ErrorReportStatusEnum.NEW.name().equals(row.get("status")),
                HttpStatus.CONFLICT,
                "Chỉ tiếp nhận được báo cáo lỗi ở trạng thái mới.");
        admin.updateErrorReportStatus(reportId, adminId, ErrorReportStatusEnum.IN_PROGRESS.name(), null, null, null);
        notifyReporter(
                adminId,
                row,
                "Báo cáo lỗi đang được xử lý",
                "Quản trị viên đã tiếp nhận báo cáo lỗi: " + str(row, "title"));
        audit.recordChange(
                adminId,
                "ERROR_REPORT_TAKEN",
                "SystemErrorReport",
                reportId,
                Map.of("status", row.get("status")),
                Map.of("status", ErrorReportStatusEnum.IN_PROGRESS.name()));
    }

    @Transactional
    public void resolve(String adminId, String reportId, String resolution) {
        String textResolution = text(resolution, 4000, "Kết quả xử lý");
        var row = admin.lockErrorReport(reportId);
        require(
                Set.of(ErrorReportStatusEnum.NEW.name(), ErrorReportStatusEnum.IN_PROGRESS.name())
                        .contains(row.get("status")),
                HttpStatus.CONFLICT,
                "Báo cáo lỗi đã kết thúc xử lý.");
        admin.updateErrorReportStatus(
                reportId,
                adminId,
                ErrorReportStatusEnum.RESOLVED.name(),
                textResolution,
                null,
                LocalDateTime.now(clock));
        notifyReporter(adminId, row, "Báo cáo lỗi đã được xử lý", textResolution);
        audit.recordChange(
                adminId,
                "ERROR_REPORT_RESOLVED",
                "SystemErrorReport",
                reportId,
                Map.of("status", row.get("status")),
                Map.of("status", ErrorReportStatusEnum.RESOLVED.name()));
    }

    @Transactional
    public void reject(String adminId, String reportId, String reason) {
        String textReason = text(reason, 4000, "Lý do từ chối");
        var row = admin.lockErrorReport(reportId);
        require(
                Set.of(ErrorReportStatusEnum.NEW.name(), ErrorReportStatusEnum.IN_PROGRESS.name())
                        .contains(row.get("status")),
                HttpStatus.CONFLICT,
                "Báo cáo lỗi đã kết thúc xử lý.");
        admin.updateErrorReportStatus(
                reportId, adminId, ErrorReportStatusEnum.REJECTED.name(), null, textReason, LocalDateTime.now(clock));
        notifyReporter(adminId, row, "Báo cáo lỗi bị từ chối", textReason);
        audit.recordChange(
                adminId,
                "ERROR_REPORT_REJECTED",
                "SystemErrorReport",
                reportId,
                Map.of("status", row.get("status")),
                Map.of("status", ErrorReportStatusEnum.REJECTED.name()));
    }

    private void notifyReporter(String adminId, Map<String, Object> row, String subject, String content) {
        String reporterId = str(row, "reporter_account_id");
        if (reporterId != null) {
            notify.sendLinked(adminId, List.of(reporterId), subject, content, "BOTH", "#reportError");
        } else {
            notify.sendDirectEmail(str(row, "sender_email"), subject, content);
        }
    }

    public IFileSecurityAndStorageSystem.Download attachment(String reportId, String fileId) {
        var row = admin.findErrorReportFile(reportId);
        require(fileId.equals(row.get("attachment_file_id")), HttpStatus.NOT_FOUND, "Tệp không thuộc báo cáo lỗi này.");
        return files.load("ERROR_REPORT", reportId, fileId);
    }
}
