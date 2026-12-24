package vn.edu.vnu.uet.nckh.subsystem.scheduler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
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

/** BG-01: bốn nhánh của tác vụ nhắc lịch hẹn, với đồng hồ cố định. */
class AppointmentReminderJobTest {
    private static final String TITLE = "Lịch hẹn sắp bắt đầu";

    private final AdminDB admin = mock(AdminDB.class);
    private final InteractionDB interactions = mock(InteractionDB.class);
    private final INotificationSystem notify = mock(INotificationSystem.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-23T02:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
    private final LocalDateTime now = LocalDateTime.now(clock);
    private final Map<String, Object> appointment = new HashMap<>();
    private ScheduledJobHandler handler;

    @BeforeEach
    void setUp() {
        var transactions = mock(PlatformTransactionManager.class);
        when(transactions.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        when(admin.claimDueJobs(now))
                .thenReturn(List.of(Map.of(
                        "job_id", "job-1",
                        "job_type", "APPOINTMENT_REMINDER",
                        "target_id", "appointment-1",
                        "schedule_version", 1L,
                        "retry_count", 0)));
        when(admin.leaseScheduledJob("job-1")).thenReturn(true);
        appointment.putAll(Map.of(
                "status",
                "CONFIRMED",
                "is_reminder_sent",
                false,
                "schedule_version",
                1L,
                "start_time",
                now.plusMinutes(30),
                "student_id",
                "sv01",
                "lecturer_id",
                "gv01"));
        when(interactions.findAppointmentByIdForUpdate("appointment-1")).thenReturn(appointment);
        handler = new ScheduledJobHandler(
                admin,
                mock(ResearchTopicDB.class),
                interactions,
                mock(UserDB.class),
                mock(IFacultyManagementSystem.class),
                notify,
                mock(IAuditLogSystem.class),
                clock,
                transactions);
    }

    @Test
    void remindsStudentAndLecturerOnBothChannels() {
        handler.runDue();

        verify(interactions).markAppointmentReminderSent("appointment-1");
        verify(notify).sendLinked(isNull(), eq(List.of("sv01")), eq(TITLE), anyString(), eq("BOTH"), eq("#booking"));
        verify(notify)
                .sendLinked(isNull(), eq(List.of("gv01")), eq(TITLE), anyString(), eq("BOTH"), eq("#appointments"));
        verify(admin).updateJobStatus("job-1", "COMPLETED", null, null);
    }

    @Test
    void skipsWhenScheduleVersionChanged() {
        appointment.put("schedule_version", 2L);
        assertSkipped();
    }

    @Test
    void skipsWhenAppointmentAlreadyStarted() {
        appointment.put("start_time", now);
        assertSkipped();
    }

    @Test
    void doesNotRemindTwiceWhenJobRunsAgain() {
        doAnswer(call -> appointment.put("is_reminder_sent", true))
                .when(interactions)
                .markAppointmentReminderSent("appointment-1");

        handler.runDue();
        handler.runDue();

        verify(interactions, times(1)).markAppointmentReminderSent("appointment-1");
        verify(notify, times(2)).sendLinked(any(), any(), eq(TITLE), anyString(), any(), any());
        verify(admin).updateJobStatus("job-1", "COMPLETED", null, null);
        verify(admin).updateJobStatus("job-1", "SKIPPED", null, null);
    }

    private void assertSkipped() {
        handler.runDue();

        verify(interactions, never()).markAppointmentReminderSent(any());
        verifyNoInteractions(notify);
        verify(admin).updateJobStatus("job-1", "SKIPPED", null, null);
    }
}
