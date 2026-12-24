package vn.edu.vnu.uet.nckh.subsystem.scheduler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.InteractionDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFacultyManagementSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

class ScheduledJobHandlerTest {

    @Test
    void staleVersionJobTransitionsToSkippedInsteadOfCompleted() {
        var admin = mock(AdminDB.class);
        var topics = mock(ResearchTopicDB.class);
        var interactions = mock(InteractionDB.class);
        var users = mock(UserDB.class);
        var faculty = mock(IFacultyManagementSystem.class);
        var notify = mock(INotificationSystem.class);
        var audit = mock(IAuditLogSystem.class);
        var txManager = mock(PlatformTransactionManager.class);
        when(txManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());

        var zone = ZoneId.of("Asia/Ho_Chi_Minh");
        var clock = Clock.fixed(Instant.parse("2026-12-17T05:00:00Z"), zone);
        var now = LocalDateTime.now(clock);

        when(admin.claimDueJobs(now))
                .thenReturn(List.of(Map.of(
                        "job_id", "job-1",
                        "job_type", "SHIFT_OPEN",
                        "target_id", "shift-1",
                        "schedule_version", 1L,
                        "retry_count", 0)));
        when(admin.leaseScheduledJob("job-1")).thenReturn(true);
        // Shift schedule_version was incremented to 2 -> job version 1 is stale
        when(topics.lockShift("shift-1"))
                .thenReturn(Map.of("shift_id", "shift-1", "status", "CANCELLED", "schedule_version", 2L));

        var handler =
                new ScheduledJobHandler(admin, topics, interactions, users, faculty, notify, audit, clock, txManager);
        handler.runDue();

        verify(admin).updateJobStatus("job-1", "SKIPPED", null, null);
        verify(topics, never()).openShift(any());
    }

    @Test
    void matchingVersionShiftOpenJobTransitionsToCompleted() {
        var admin = mock(AdminDB.class);
        var topics = mock(ResearchTopicDB.class);
        var interactions = mock(InteractionDB.class);
        var users = mock(UserDB.class);
        var faculty = mock(IFacultyManagementSystem.class);
        var notify = mock(INotificationSystem.class);
        var audit = mock(IAuditLogSystem.class);
        var txManager = mock(PlatformTransactionManager.class);
        when(txManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());

        var zone = ZoneId.of("Asia/Ho_Chi_Minh");
        var clock = Clock.fixed(Instant.parse("2026-12-17T05:00:00Z"), zone);
        var now = LocalDateTime.now(clock);

        when(admin.claimDueJobs(now))
                .thenReturn(List.of(Map.of(
                        "job_id", "job-2",
                        "job_type", "SHIFT_OPEN",
                        "target_id", "shift-2",
                        "schedule_version", 0L,
                        "retry_count", 0)));
        when(admin.leaseScheduledJob("job-2")).thenReturn(true);
        when(topics.lockShift("shift-2"))
                .thenReturn(Map.of(
                        "shift_id",
                        "shift-2",
                        "shift_name",
                        "Ca 1",
                        "status",
                        "UPCOMING",
                        "schedule_version",
                        0L,
                        "open_time",
                        now.minusMinutes(1),
                        "close_time",
                        now.plusHours(2)));
        when(users.activeWithRole("STUDENT")).thenReturn(List.of("sv1"));

        var handler =
                new ScheduledJobHandler(admin, topics, interactions, users, faculty, notify, audit, clock, txManager);
        handler.runDue();

        verify(topics).openShift("shift-2");
        verify(admin).updateJobStatus("job-2", "COMPLETED", null, null);
    }
}
