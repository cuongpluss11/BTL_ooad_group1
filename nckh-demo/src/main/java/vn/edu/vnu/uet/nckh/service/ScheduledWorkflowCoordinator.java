package vn.edu.vnu.uet.nckh.service;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.ScheduledWorkflow;

@Component
class ScheduledWorkflowCoordinator {
    private final RegistrationShiftManager shifts;
    private final ScheduleAndCouncilManager schedule;
    private final ReportTrackingManager reports;
    private final AppointmentCoordinator appointments;

    ScheduledWorkflowCoordinator(RegistrationShiftManager shifts,ScheduleAndCouncilManager schedule,
                                 ReportTrackingManager reports,AppointmentCoordinator appointments) {
        this.shifts=shifts; this.schedule=schedule; this.reports=reports; this.appointments=appointments;
    }

    @EventListener
    public void run(ScheduledWorkflow job) {
        switch(job.type()) {
            case "SHIFT_OPEN","SHIFT_CLOSE" -> shifts.scheduled(job.targetId(),job.version(),job.type().equals("SHIFT_OPEN"));
            case "PERIOD_REFRESH" -> schedule.refresh(job.targetId(),job.version());
            case "REPORT_DEADLINE" -> {
                schedule.refresh(job.targetId(),job.version());
                reports.markOverdue(job.targetId(),job.version());
            }
            case "APPOINTMENT_REMINDER" -> appointments.remind(job.targetId(),job.version());
            default -> throw new IllegalArgumentException("Loại tác vụ không hợp lệ: "+job.type());
        }
    }
}
