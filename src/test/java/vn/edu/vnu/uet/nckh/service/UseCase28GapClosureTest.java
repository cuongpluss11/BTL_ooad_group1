package vn.edu.vnu.uet.nckh.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.api.dto.WorkspaceDTO;
import vn.edu.vnu.uet.nckh.domain.enums.RoleCodeEnum;
import vn.edu.vnu.uet.nckh.persistence.*;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.security.SessionTokenStore;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.*;

class UseCase28GapClosureTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-20T05:00:00Z"), ZoneOffset.ofHours(7));

    @Test
    void uc39BlocksAdminAndHidesDefenseScoreBeforePublishDate() {
        var topics = mock(ResearchTopicDB.class);
        var evaluations = mock(EvaluationDB.class);
        var manager = new CouncilEvaluationManager(
                topics,
                evaluations,
                mock(TopicCatalogManager.class),
                mock(IFileSecurityAndStorageSystem.class),
                mock(INotificationSystem.class),
                mock(IAuditLogSystem.class),
                FIXED_CLOCK);

        var admin = new PrincipalAccount("admin01", "admin01", "Admin", List.of("ADMIN"), "h1");
        assertThatThrownBy(() -> manager.topicResult(admin, "topic-1"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        var student = new PrincipalAccount("sv01", "sv01", "Student", List.of("STUDENT"), "h2");
        var futurePublish = LocalDateTime.of(2026, 12, 25, 12, 0);
        when(topics.findTopicDetail("topic-1"))
                .thenReturn(Map.of(
                        "topic_id", "topic-1",
                        "topic_code", "NCKH-001",
                        "title", "AI Topic",
                        "period_name", "Đợt 1",
                        "supervisor_id", "gv01",
                        "supervisor_name", "GV 1",
                        "status", "EVALUATED",
                        "result_publish_date", futurePublish));
        when(topics.member("sv01", "topic-1")).thenReturn(true);
        when(topics.findReportsByTopic("topic-1")).thenReturn(List.of(Map.of("report_id", "r1")));
        when(topics.findFinalDefenseScore("topic-1")).thenReturn(Map.of("final_defense_score", new BigDecimal("8.75")));

        var unpublished = manager.topicResult(student, "topic-1");
        assertThat(unpublished.published()).isFalse();
        assertThat(unpublished.message()).isEqualTo("Kết quả đánh giá chưa được công bố.");
        assertThat(unpublished.finalDefenseScore()).isNull();
        assertThat(unpublished.defenseEvaluations()).isNull();
        assertThat(unpublished.processReports()).hasSize(1);

        var pastPublish = LocalDateTime.of(2026, 12, 19, 12, 0);
        when(topics.findTopicDetail("topic-1"))
                .thenReturn(Map.of(
                        "topic_id", "topic-1",
                        "topic_code", "NCKH-001",
                        "title", "AI Topic",
                        "period_name", "Đợt 1",
                        "supervisor_id", "gv01",
                        "supervisor_name", "GV 1",
                        "status", "EVALUATED",
                        "result_publish_date", pastPublish));
        when(evaluations.findTopicEvaluationRecords("topic-1")).thenReturn(List.of(Map.of("evaluation_id", "e1")));
        when(evaluations.findAppealsByTopic("topic-1")).thenReturn(List.of());

        var published = manager.topicResult(student, "topic-1");
        assertThat(published.published()).isTrue();
        assertThat(published.finalDefenseScore()).isEqualByComparingTo("8.75");
        assertThat(published.defenseEvaluations()).hasSize(1);
    }

    @Test
    void uc319BlocksSupervisorFromScoringOwnTopicAtEvaluationTime() {
        var topics = mock(ResearchTopicDB.class);
        var manager = new CouncilEvaluationManager(
                topics,
                mock(EvaluationDB.class),
                mock(TopicCatalogManager.class),
                mock(IFileSecurityAndStorageSystem.class),
                mock(INotificationSystem.class),
                mock(IAuditLogSystem.class),
                FIXED_CLOCK);

        when(topics.lockTopic("topic-1")).thenReturn(Map.of("topic_id", "topic-1", "supervisor_id", "gv01"));

        assertThatThrownBy(() -> manager.evaluate(
                        "gv01",
                        "topic-1",
                        new CouncilEvaluationManager.EvaluationInput(new BigDecimal("9.0"), "Ok", null)))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void uc323ExportsCsvAndJsonReportWithAuditLog() {
        var topics = mock(ResearchTopicDB.class);
        var audit = mock(IAuditLogSystem.class);
        var manager = new ScheduleAndCouncilManager(
                topics,
                mock(UserDB.class),
                mock(EvaluationDB.class),
                mock(AdminDB.class),
                mock(IBackgroundJobSchedulerSystem.class),
                mock(INotificationSystem.class),
                audit,
                FIXED_CLOCK);

        when(topics.findPeriodById("p1"))
                .thenReturn(Map.of(
                        "period_id", "p1",
                        "period_name", "Đợt NCKH 2026",
                        "academic_year", "2026-2027",
                        "status", "RESULTS_PUBLISHED"));
        var metrics = new HashMap<String, Object>();
        metrics.put("total_topics", 3);
        metrics.put("pending_topics", 0);
        metrics.put("approved_topics", 0);
        metrics.put("in_progress_topics", 1);
        metrics.put("under_evaluation_topics", 0);
        metrics.put("evaluated_topics", 2);
        metrics.put("under_appeal_topics", 0);
        metrics.put("rejected_topics", 0);
        metrics.put("average_defense_score", new BigDecimal("8.50"));
        metrics.put("active_students", 6);
        metrics.put("submitted_reports", 4);
        metrics.put("open_appeals", 0);
        when(topics.findPeriodSummaryMetrics("p1")).thenReturn(metrics);
        when(topics.findPeriodTopicsForReport("p1"))
                .thenReturn(List.of(Map.of(
                        "topic_code", "NCKH-001",
                        "title", "=SUM(A1:A2)",
                        "research_area", "AI",
                        "supervisor_name", "GV 1",
                        "status", "EVALUATED",
                        "current_approved_students", 2,
                        "max_quota", 3,
                        "submitted_reports", 2,
                        "final_defense_score", new BigDecimal("8.50"))));

        var csv = manager.exportReport("dean01", "p1", "csv", List.of("topics", "scores"));
        String csvText = new String(csv.content(), StandardCharsets.UTF_8);
        assertThat(csv.filename()).isEqualTo("bao-cao-dot-p1.csv");
        assertThat(csvText).startsWith("\uFEFF");
        assertThat(csvText).contains("'=SUM(A1:A2)");
        assertThat(csvText).contains("Điểm nghiệm thu trung bình,8.50");
        assertThat(csvText).doesNotContain("Sinh viên tham gia,");

        var json = manager.exportReport("dean01", "p1", "json", List.of("students"));
        assertThat(json.filename()).isEqualTo("bao-cao-dot-p1.json");
        assertThat(new String(json.content(), StandardCharsets.UTF_8)).contains("\"active_students\" : 6");
        verify(audit, times(2))
                .record(eq("dean01"), eq("PERIOD_REPORT_EXPORTED"), eq("ResearchPeriod"), eq("p1"), any());
    }

    @Test
    void uc324NotifiesUserOnAccountLockAndUnlock() {
        var users = mock(UserDB.class);
        var sessions = mock(SessionTokenStore.class);
        var notify = mock(INotificationSystem.class);
        var audit = mock(IAuditLogSystem.class);
        var manager = new UserAccountManager(users, sessions, notify, audit);

        when(users.lock("admin01")).thenReturn(Map.of("account_id", "admin01", "status", "ACTIVE"));
        when(users.roles("admin01")).thenReturn(List.of("ADMIN"));
        when(users.lock("sv01")).thenReturn(Map.of("account_id", "sv01", "status", "ACTIVE"));
        when(users.roles("sv01")).thenReturn(List.of("STUDENT"));
        when(users.findAccountSummary("sv01")).thenReturn(Map.of("account_id", "sv01", "status", "LOCKED"));

        TransactionSynchronizationManager.initSynchronization();
        try {
            manager.lock("admin01", "sv01", true, "Vi phạm quy chế");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }

        verify(notify)
                .sendLinked(
                        eq("admin01"),
                        eq(List.of("sv01")),
                        eq("Tài khoản đã bị khóa"),
                        eq("Vi phạm quy chế"),
                        eq("BOTH"),
                        eq("#notifications"));
    }

    @Test
    void uc320BlocksSupervisorFromScoringAppealOfOwnTopic() {
        var topics = mock(ResearchTopicDB.class);
        var evalDb = mock(EvaluationDB.class);
        var manager = new GradeAppealManager(
                topics,
                evalDb,
                mock(UserDB.class),
                mock(WorkingDayCalendar.class),
                mock(CouncilEvaluationManager.class),
                mock(IFileSecurityAndStorageSystem.class),
                mock(INotificationSystem.class),
                mock(IAuditLogSystem.class),
                FIXED_CLOCK);

        when(evalDb.findAppealTopicId("app-1")).thenReturn(Map.of("topic_id", "topic-1"));
        when(topics.lockTopic("topic-1")).thenReturn(Map.of("topic_id", "topic-1", "supervisor_id", "gv01"));
        when(evalDb.lockGradeAppeal("app-1")).thenReturn(Map.of("appeal_id", "app-1", "status", "UNDER_REVIEW"));
        when(evalDb.findAppealAssignment("app-1", "gv01")).thenReturn(Map.of("assignment_id", "as-1"));

        assertThatThrownBy(() -> manager.resolve(
                        "gv01",
                        "app-1",
                        new CouncilEvaluationManager.EvaluationInput(new BigDecimal("8.5"), "Giải trình", null)))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void uc326SupportsTargetedRoleGroupsAndDefaultBroadcast() {
        var users = mock(UserDB.class);
        var notify = mock(INotificationSystem.class);
        var audit = mock(IAuditLogSystem.class);
        var manager = new NotificationManager(users, notify, audit);

        when(users.activeWithRoles(List.of("STUDENT", "LECTURER"))).thenReturn(List.of("sv01", "gv01"));
        when(notify.send(eq("admin01"), eq(List.of("sv01", "gv01")), any(), any(), eq("WEB")))
                .thenReturn("n1");

        String id = manager.send(
                "admin01", "Thông báo", "Nội dung", "WEB", List.of(RoleCodeEnum.STUDENT, RoleCodeEnum.LECTURER));

        assertThat(id).isEqualTo("n1");
        verify(users).activeWithRoles(List.of("STUDENT", "LECTURER"));
        verify(users, never()).activeAccountIds();
    }

    @Test
    void uc327NotifiesReporterOnTakeAndEmailsAnonymousReporter() {
        var admin = mock(AdminDB.class);
        var users = mock(UserDB.class);
        var notify = mock(INotificationSystem.class);
        var audit = mock(IAuditLogSystem.class);
        var manager = new SystemErrorReportManager(
                admin, users, mock(IFileSecurityAndStorageSystem.class), notify, audit, FIXED_CLOCK);

        var anonRow = new HashMap<String, Object>();
        anonRow.put("status", "NEW");
        anonRow.put("title", "Lỗi đăng nhập");
        anonRow.put("reporter_account_id", null);
        anonRow.put("sender_email", "guest@vnu.edu.vn");
        when(admin.lockErrorReport("err-1")).thenReturn(anonRow);

        manager.take("admin01", "err-1");
        verify(notify)
                .sendDirectEmail(eq("guest@vnu.edu.vn"), eq("Báo cáo lỗi đang được xử lý"), contains("Lỗi đăng nhập"));

        var userRow = new HashMap<String, Object>();
        userRow.put("status", "NEW");
        userRow.put("title", "Lỗi tải tệp");
        userRow.put("reporter_account_id", "sv01");
        userRow.put("sender_email", "sv01@vnu.edu.vn");
        when(admin.lockErrorReport("err-2")).thenReturn(userRow);

        manager.take("admin01", "err-2");
        verify(notify)
                .sendLinked(
                        eq("admin01"),
                        eq(List.of("sv01")),
                        eq("Báo cáo lỗi đang được xử lý"),
                        contains("Lỗi tải tệp"),
                        eq("BOTH"),
                        eq("#reportError"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void uc328NotifiesBothStudentsAndLecturersWhenShiftCreated() {
        var topics = mock(ResearchTopicDB.class);
        var users = mock(UserDB.class);
        var notify = mock(INotificationSystem.class);
        var manager = new RegistrationShiftManager(
                topics,
                users,
                mock(IBackgroundJobSchedulerSystem.class),
                mock(IFacultyManagementSystem.class),
                notify,
                mock(IAuditLogSystem.class),
                FIXED_CLOCK);

        var open = LocalDateTime.of(2026, 12, 21, 8, 0);
        var close = LocalDateTime.of(2026, 12, 22, 18, 0);
        when(topics.lockPeriod("p1"))
                .thenReturn(Map.of(
                        "period_id",
                        "p1",
                        "status",
                        "REGISTRATION_OPEN",
                        "registration_start_date",
                        open.minusDays(1),
                        "registration_end_date",
                        close.plusDays(1)));
        when(users.activeWithRole("STUDENT")).thenReturn(List.of("sv01"));
        when(users.activeWithRole("LECTURER")).thenReturn(List.of("gv01"));

        manager.create("admin01", new RegistrationShiftManager.ShiftInput("p1", "Ca 1", open, close, 1, List.of()));

        ArgumentCaptor<Collection<String>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(notify)
                .sendLinked(
                        eq("admin01"),
                        captor.capture(),
                        eq("Đã lên lịch ca đăng ký"),
                        eq("Ca 1"),
                        eq("WEB"),
                        eq("#periods"));
        assertThat(captor.getValue()).containsExactlyInAnyOrder("sv01", "gv01");
    }

    @Test
    void uc314HidesPrivateAcademicFieldsFromStudentsInWorkspaceMemberProfile() {
        var row = new HashMap<String, Object>();
        row.put("student_id", "sv01");
        row.put("full_name", "Nguyễn Văn A");
        row.put("student_code", "24020052");
        row.put("class_name", "K69-CS1");
        row.put("academic_year", "2024-2028");
        row.put("email", "24020052@vnu.edu.vn");
        row.put("gpa", new BigDecimal("3.85"));
        row.put("cpa", new BigDecimal("3.72"));
        row.put("phone_number", "0912345678");
        row.put("cv_file_id", "cv-1");
        row.put("registration_id", "reg-1");

        var forStudent = WorkspaceDTO.MemberProfileDTO.from(row, false);
        assertThat(forStudent.fullName()).isEqualTo("Nguyễn Văn A");
        assertThat(forStudent.gpa()).isNull();
        assertThat(forStudent.cpa()).isNull();
        assertThat(forStudent.phoneNumber()).isNull();
        assertThat(forStudent.cvFileId()).isNull();
        assertThat(forStudent.registrationId()).isNull();

        var forSupervisor = WorkspaceDTO.MemberProfileDTO.from(row, true);
        assertThat(forSupervisor.gpa()).isEqualByComparingTo("3.85");
        assertThat(forSupervisor.phoneNumber()).isEqualTo("0912345678");
        assertThat(forSupervisor.registrationId()).isEqualTo("reg-1");
    }
}
