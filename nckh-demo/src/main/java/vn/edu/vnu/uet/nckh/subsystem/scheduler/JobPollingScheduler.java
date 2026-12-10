package vn.edu.vnu.uet.nckh.subsystem.scheduler;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class JobPollingScheduler {
    private final ScheduledJobHandler handler;

    JobPollingScheduler(ScheduledJobHandler handler) {
        this.handler = handler;
    }

    @EventListener(ApplicationReadyEvent.class)
    void onStartup() {
        handler.executeFallbackRecovery();
    }

    @Scheduled(fixedDelay = 1000, initialDelay = 3000)
    void poll() {
        handler.runDue();
    }
}
