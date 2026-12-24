package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.time.LocalDateTime;
import java.util.List;

public interface IBackgroundJobSchedulerSystem {
    void schedulePhaseGateJobs(String periodId, List<LocalDateTime> gateTimes, long version);

    void scheduleShiftJobs(String shiftId, LocalDateTime openTime, LocalDateTime closeTime, long version);

    void scheduleAppointmentReminder(String appointmentId, LocalDateTime remindAt, long version);

    void cancelAppointmentReminder(String appointmentId);

    void scheduleReportDeadlineJob(String periodId, LocalDateTime deadline, long version);

    void executeFallbackRecovery();

    void schedule(String type, String target, LocalDateTime at, long version);

    void cancel(String target);
}
