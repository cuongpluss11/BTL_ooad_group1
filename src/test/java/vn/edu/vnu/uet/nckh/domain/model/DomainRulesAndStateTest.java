package vn.edu.vnu.uet.nckh.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.domain.enums.AccountStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ActorTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ReportStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ReportTypeEnum;
import vn.edu.vnu.uet.nckh.domain.enums.TopicStatusEnum;

class DomainRulesAndStateTest {

    @Test
    void accountLocksAfterFiveFailuresInFiveMinutesAndResetsAfterWindow() {
        var t0 = LocalDateTime.of(2026, 12, 6, 10, 0);
        var account = new Account(
                "sv03", "sv03", "Student 03", AccountStatusEnum.ACTIVE, new Account.LoginFailures(0, null, null));

        // 4 failures within 4 minutes -> not locked yet
        for (int i = 0; i < 4; i++) {
            account = account.recordFailedLogin(t0.plusMinutes(i), 5, 5, 30);
            assertFalse(account.lockedAt(t0.plusMinutes(i)));
        }
        assertEquals(4, account.loginFailures().count());

        // Failure past 5-minute window resets counter to 1
        var reset = account.recordFailedLogin(t0.plusMinutes(6), 5, 5, 30);
        assertEquals(1, reset.loginFailures().count());
        assertNull(reset.loginFailures().lockedUntil());

        // 5th failure inside window triggers 30-minute lock
        var locked = account.recordFailedLogin(t0.plusMinutes(4).plusSeconds(30), 5, 5, 30);
        assertEquals(5, locked.loginFailures().count());
        assertEquals(t0.plusMinutes(34).plusSeconds(30), locked.loginFailures().lockedUntil());
        assertTrue(locked.lockedAt(t0.plusMinutes(20)));
        assertFalse(locked.lockedAt(t0.plusMinutes(35)));
    }

    @Test
    void topicEnforcesCoreLockWhitelistAndQuotaTransitions() {
        var topic = new ResearchTopic(
                "t1",
                "p1",
                "gv01",
                "NCKH-01",
                "Initial title",
                "AI",
                "Objective",
                "Old criteria",
                "Old products",
                2,
                0,
                false,
                null,
                null,
                TopicStatusEnum.PENDING_APPROVAL,
                0);

        topic.approveAndLockCoreFields();
        assertTrue(topic.isCoreLocked());
        assertEquals(TopicStatusEnum.APPROVED, topic.status());

        // NS-05: core fields rejected with 409 Conflict
        var forbidden = new ResearchTopic.UpdateCommand(null, "Changed", null, null, null, null, 5);
        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> topic.updateSupervisedInfo(forbidden));
        assertEquals(409, ex.getStatusCode().value());

        // NS-05: selectionCriteria and expectedProducts allowed
        var allowed = new ResearchTopic.UpdateCommand(null, null, null, null, "GPA >= 3.2", "1 paper + demo", null);
        topic.updateSupervisedInfo(allowed);
        assertEquals("GPA >= 3.2", topic.selectionCriteria());
        assertEquals("1 paper + demo", topic.expectedProducts());

        // Quota transitions to FULL_QUOTA when reaching maxQuota
        assertTrue(topic.incrementApprovedStudents());
        assertEquals(TopicStatusEnum.APPROVED, topic.status());
        assertEquals(1, topic.remainingQuota());
        assertTrue(topic.incrementApprovedStudents());
        assertEquals(TopicStatusEnum.FULL_QUOTA, topic.status());
        assertEquals(0, topic.remainingQuota());
        assertFalse(topic.incrementApprovedStudents());

        // Decrement reopens to APPROVED
        topic.decrementApprovedStudents();
        assertEquals(TopicStatusEnum.APPROVED, topic.status());
        assertEquals(1, topic.remainingQuota());
    }

    @Test
    void progressReportMarksOnTimeVsLateAndAuditLogMasksCopy() {
        var deadline = LocalDateTime.of(2026, 12, 10, 17, 0);
        var draft = new ProgressReport(
                "r1",
                "t1",
                "sv01",
                ReportTypeEnum.PERIODIC,
                1,
                "note",
                "f1",
                null,
                null,
                null,
                ReportStatusEnum.NOT_SUBMITTED,
                1);

        var onTime = draft.markSubmitted(deadline.minusMinutes(1), deadline);
        assertEquals(ReportStatusEnum.ON_TIME, onTime.submissionStatus());

        var late = draft.markSubmitted(deadline.plusSeconds(1), deadline);
        assertEquals(ReportStatusEnum.LATE, late.submissionStatus());

        var log = new AuditLog(
                "l1",
                ActorTypeEnum.USER,
                "hd01",
                "hd01",
                "COUNCIL_MEMBER",
                "127.0.0.1",
                "DEFENSE_SCORED",
                "EvaluationRecord",
                "e1",
                Map.of("oldScore", 7.5),
                Map.of("score", 8.5, "topicId", "t1"),
                "SUCCESS",
                deadline);
        var masked = log.copyWithMaskedScores();
        assertEquals("[MASKED]", ((Map<?, ?>) masked.previousDataValue()).get("oldScore"));
        assertEquals("[MASKED]", ((Map<?, ?>) masked.newDataValue()).get("score"));
        assertEquals("t1", ((Map<?, ?>) masked.newDataValue()).get("topicId"));
    }

    @Test
    void classDesignDomainOperationsFollowStateAndValidationRules() {
        var now = LocalDateTime.of(2026, 12, 10, 10, 0);

        // User package: Account, Role, StudentProfile, StaffProfile
        var acc =
                new Account("u1", "sv01", "SV 01", AccountStatusEnum.ACTIVE, new Account.LoginFailures(0, null, null));
        assertTrue(acc.isActive());
        assertFalse(acc.isTemporarilyLocked(now));
        var tempLocked = acc.recordFailedLogin(now, 1, 5, 30);
        assertTrue(tempLocked.isTemporarilyLocked(now.plusMinutes(5)));
        assertEquals(0, tempLocked.resetFailedAttempts().loginFailures().count());

        var role = new Role("r1", vn.edu.vnu.uet.nckh.domain.enums.RoleCodeEnum.DEAN, "Trưởng khoa", null);
        assertEquals("ROLE_DEAN", role.getAuthorityName());

        var profile = new StudentProfile(
                        "p1", "u1", "24020052", "K69", "2024-2028", null, null, null, null, null, null, null, now)
                .updateSelfDeclaredInfo("0912345678", "[\"Java\"]", "Lab", "[\"AI\"]", now.plusMinutes(1))
                .attachCv("cv-file-1", now.plusMinutes(2));
        assertEquals("0912345678", profile.phoneNumber());
        assertEquals("cv-file-1", profile.cvFileId());

        var staff = new StaffProfile("sp1", "gv1", "GV01", "TS.", "AI", null, null, null, null, null, null)
                .updateGeneralScheduleNote("Thứ 4 14:00-16:00");
        assertEquals("Thứ 4 14:00-16:00", staff.generalScheduleNote());

        // ResearchTopic package: ResearchPeriod, RegistrationShift, ResearchTopic, TopicRegistration, ProgressReport
        var period = new ResearchPeriod(
                "per1",
                "Đợt 1",
                "2026-2027",
                now.plusDays(1),
                now.plusDays(5),
                now.plusDays(10),
                now.plusDays(12),
                now.plusDays(20),
                now.plusDays(60),
                now.plusDays(70),
                now.plusDays(75),
                vn.edu.vnu.uet.nckh.domain.enums.PeriodStatusEnum.PUBLISHED,
                0);
        assertDoesNotThrow(period::validateChronologicalMilestones);
        assertTrue(period.isProposalOpen(now.plusDays(2)));
        assertFalse(period.isResultsPublished(now.plusDays(70)));
        assertTrue(period.isResultsPublished(now.plusDays(75)));
        assertEquals(1, period.incrementScheduleVersion().scheduleVersion());

        var shift = new RegistrationShift(
                        "sh1",
                        "per1",
                        "Ca 1",
                        now.plusHours(1),
                        now.plusHours(5),
                        1,
                        vn.edu.vnu.uet.nckh.domain.enums.ShiftStatusEnum.UPCOMING,
                        null,
                        0)
                .openShift();
        assertEquals(vn.edu.vnu.uet.nckh.domain.enums.ShiftStatusEnum.OPEN, shift.status());
        var closedShift = shift.closeShift();
        assertEquals(vn.edu.vnu.uet.nckh.domain.enums.ShiftStatusEnum.CLOSED, closedShift.status());
        assertEquals(1, closedShift.scheduleVersion());
        var cancelledShift = shift.cancelShift("Điều chỉnh lịch");
        assertEquals(vn.edu.vnu.uet.nckh.domain.enums.ShiftStatusEnum.CANCELLED, cancelledShift.status());

        var rejectedTopic = new ResearchTopic(
                "t2",
                "per1",
                "gv1",
                "NCKH-02",
                "Title",
                "SE",
                "Desc",
                null,
                null,
                2,
                0,
                false,
                null,
                null,
                TopicStatusEnum.PENDING_APPROVAL,
                0);
        rejectedTopic.rejectWithReason("Trùng đề tài");
        assertEquals(TopicStatusEnum.REJECTED, rejectedTopic.status());
        assertEquals("Trùng đề tài", rejectedTopic.rejectionReason());

        var defenseTopic = new ResearchTopic(
                "t3",
                "per1",
                "gv1",
                "NCKH-03",
                "Title",
                "SE",
                "Desc",
                null,
                null,
                2,
                1,
                true,
                null,
                null,
                TopicStatusEnum.UNDER_EVALUATION,
                0);
        defenseTopic.finalizeDefenseScore(new java.math.BigDecimal("8.75"));
        assertEquals(TopicStatusEnum.EVALUATED, defenseTopic.status());
        assertEquals(new java.math.BigDecimal("8.75"), defenseTopic.finalDefenseScore());

        var reg = new TopicRegistration(
                "reg1",
                "t1",
                "sv1",
                "per1",
                "{}",
                now,
                null,
                null,
                vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum.PENDING);
        var approvedReg = reg.approve(now.plusMinutes(5));
        assertEquals(vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum.APPROVED, approvedReg.status());
        assertEquals(
                vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum.UNASSIGNED,
                approvedReg.unassign("Rút nhóm", now.plusMinutes(10)).status());
        assertEquals(
                vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum.CANCELLED,
                reg.cancelDueToOtherApproval(now.plusMinutes(5)).status());

        var report = new ProgressReport(
                        "r1",
                        "t1",
                        "sv1",
                        ReportTypeEnum.FINAL,
                        1,
                        "note",
                        "f1",
                        now,
                        null,
                        null,
                        ReportStatusEnum.ON_TIME,
                        1)
                .evaluate(new java.math.BigDecimal("9.00"), "Tốt");
        assertEquals(ReportStatusEnum.EVALUATED, report.submissionStatus());
        assertEquals(ReportStatusEnum.NOT_SUBMITTED, report.markNotSubmitted().submissionStatus());

        // Evaluation, Interaction, Admin & Tech packages
        var assign = new CouncilAssignment(
                "a1",
                "t1",
                "hd1",
                "dean1",
                vn.edu.vnu.uet.nckh.domain.enums.CouncilTypeEnum.DEFENSE,
                1,
                "P301",
                now,
                now,
                null);
        assertTrue(assign.isDefenseCouncil());
        assertFalse(assign.isAppealCouncil());

        var evalRecord = new EvaluationRecord("ev1", "t1", "a1", "hd1", "INITIAL_DEFENSE");
        evalRecord.updateScore(new java.math.BigDecimal("8.50"), "Đạt", now);
        assertFalse(evalRecord.isFinalized());
        evalRecord.finalizeRecord();
        assertTrue(evalRecord.isFinalized());

        var appeal = new GradeAppeal(
                "ap1",
                "t1",
                "sv1",
                null,
                "FINAL_DEFENSE",
                "Xem lại điểm",
                "f2",
                new java.math.BigDecimal("7.50"),
                null,
                null,
                now,
                null,
                vn.edu.vnu.uet.nckh.domain.enums.AppealStatusEnum.UNDER_REVIEW);
        assertEquals(
                vn.edu.vnu.uet.nckh.domain.enums.AppealStatusEnum.RESOLVED,
                appeal.resolve(new java.math.BigDecimal("8.25"), "Tăng điểm", now.plusDays(1))
                        .status());
        assertEquals(
                vn.edu.vnu.uet.nckh.domain.enums.AppealStatusEnum.REJECTED,
                appeal.reject("Giữ nguyên điểm", now.plusDays(1)).status());

        var appt = new Appointment(
                "apmt1",
                "t1",
                "sv1",
                "gv1",
                now.plusDays(1),
                now.plusDays(1).plusHours(1),
                vn.edu.vnu.uet.nckh.domain.enums.MeetingModeEnum.ONLINE,
                "https://meet",
                "Trao đổi",
                null,
                false,
                vn.edu.vnu.uet.nckh.domain.enums.AppointmentStatusEnum.PENDING,
                0,
                now);
        var confirmed = appt.confirm().markReminderSent();
        assertEquals(vn.edu.vnu.uet.nckh.domain.enums.AppointmentStatusEnum.CONFIRMED, confirmed.status());
        assertTrue(confirmed.reminderSent());
        assertEquals(
                vn.edu.vnu.uet.nckh.domain.enums.AppointmentStatusEnum.CANCELLED,
                confirmed.cancel("Đổi lịch").status());

        var notif = new Notification(
                "n1",
                "admin",
                "t1",
                "Thông báo",
                "Nội dung",
                vn.edu.vnu.uet.nckh.domain.enums.NotificationTypeEnum.BOTH,
                now,
                false,
                null);
        assertTrue(notif.revoke(now.plusMinutes(5)).revoked());

        var recipient = new NotificationRecipient(
                        "nr1",
                        "n1",
                        "sv1",
                        null,
                        vn.edu.vnu.uet.nckh.domain.enums.DeliveryStatusEnum.PENDING,
                        vn.edu.vnu.uet.nckh.domain.enums.DeliveryStatusEnum.PENDING)
                .markRead(now)
                .updateDeliveryStatus("WEB", vn.edu.vnu.uet.nckh.domain.enums.DeliveryStatusEnum.DELIVERED);
        assertEquals(now, recipient.readAt());
        assertEquals(vn.edu.vnu.uet.nckh.domain.enums.DeliveryStatusEnum.DELIVERED, recipient.webDeliveryStatus());

        var att = new AttachmentMetadata(
                "f1",
                "sv1",
                "ProgressReport",
                "r1",
                vn.edu.vnu.uet.nckh.domain.enums.AttachmentTypeEnum.PROGRESS_REPORT,
                "bc.pdf",
                "k1",
                1024,
                "application/pdf",
                "abc",
                vn.edu.vnu.uet.nckh.domain.enums.ScanStatusEnum.CLEAN,
                vn.edu.vnu.uet.nckh.domain.enums.StorageStatusEnum.AVAILABLE,
                now);
        assertTrue(att.isDownloadable());
        assertFalse(att.markUnavailable().isDownloadable());

        var cfg = new SystemConfig("max_login_attempts", "5", "INT", "desc", "admin", now);
        assertEquals(5, cfg.asInt());
        assertEquals(5L, cfg.asLong());

        var session = new UserSession("hash", "u1", java.util.List.of("STUDENT"), now, now, null, "ACTIVE");
        assertFalse(session.isExpired(now.plusMinutes(29), 30));
        assertTrue(session.isExpired(now.plusMinutes(31), 30));
    }
}
