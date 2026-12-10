package vn.edu.vnu.uet.nckh.subsystem.scheduler;

import static vn.edu.vnu.uet.nckh.domain.model.Rules.id;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IBackgroundJobSchedulerSystem;

@Component
public class BackgroundJobSchedulerSystem implements IBackgroundJobSchedulerSystem {
    private final AdminDB db;
    private final ScheduledJobHandler handler;

    BackgroundJobSchedulerSystem(AdminDB db, ScheduledJobHandler handler) {
        this.db = db;
        this.handler = handler;
    }

    @Override
    public void schedulePhaseGateJobs(String periodId, List<LocalDateTime> gateTimes, long version) {
        for (var gate : gateTimes) {
            schedule("PERIOD_REFRESH", periodId, gate, version);
        }
    }

    @Override
    public void scheduleShiftJobs(String shiftId, LocalDateTime openTime, LocalDateTime closeTime, long version) {
        schedule("SHIFT_OPEN", shiftId, openTime, version);
        schedule("SHIFT_CLOSE", shiftId, closeTime, version);
    }

    @Override
    public void scheduleAppointmentReminder(String appointmentId, LocalDateTime remindAt, long version) {
        schedule("APPOINTMENT_REMINDER", appointmentId, remindAt, version);
    }

    @Override
    public void cancelAppointmentReminder(String appointmentId) {
        cancel(appointmentId);
    }

    @Override
    public void scheduleReportDeadlineJob(String periodId, LocalDateTime deadline, long version) {
        schedule("REPORT_DEADLINE", periodId, deadline, version);
    }

    @Override
    public void executeFallbackRecovery() {
        handler.executeFallbackRecovery();
    }

    @Override
    public void schedule(String type, String target, LocalDateTime at, long version) {
        db.saveScheduledJob(id(), type, target, at, version);
    }

    @Override
    public void cancel(String target) {
        db.cancelPendingJobs(target);
    }
}
