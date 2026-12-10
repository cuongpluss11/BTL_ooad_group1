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
}
