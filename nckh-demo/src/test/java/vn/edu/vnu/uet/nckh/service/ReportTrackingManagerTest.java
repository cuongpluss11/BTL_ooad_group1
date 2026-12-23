package vn.edu.vnu.uet.nckh.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;
import vn.edu.vnu.uet.nckh.persistence.ResearchTopicDB;
import vn.edu.vnu.uet.nckh.persistence.UserDB;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IAuditLogSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.IFileSecurityAndStorageSystem;
import vn.edu.vnu.uet.nckh.subsystem.interfaces.INotificationSystem;

class ReportTrackingManagerTest {
    @Test
    void submissionIsRejectedWhenFileScanFinishesAtDefenseStart() {
        var clock = mock(Clock.class);
        var defenseStart = Instant.parse("2026-12-12T02:00:00Z");
        when(clock.instant()).thenReturn(defenseStart.minusSeconds(1), defenseStart);
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        var topics = mock(ResearchTopicDB.class);
        when(topics.lockTopic("topic")).thenReturn(Map.of("status", "IN_PROGRESS", "period_id", "period"));
        when(topics.member("student", "topic")).thenReturn(true);
        when(topics.findPeriodById("period"))
                .thenReturn(Map.of("defense_date", LocalDateTime.ofInstant(defenseStart, ZoneOffset.UTC)));
        when(topics.findLatestReportForUpdate("topic", "PERIODIC", 1)).thenReturn(null);
        var files = mock(IFileSecurityAndStorageSystem.class);
        var upload = mock(IFileSecurityAndStorageSystem.Upload.class);
        var notification = mock(INotificationSystem.class);
        var audit = mock(IAuditLogSystem.class);
        var manager = new ReportTrackingManager(
                topics, mock(UserDB.class), mock(AdminDB.class), files, notification, audit, clock);

        assertThatThrownBy(() -> manager.submit(
                        "student", "topic", new ReportTrackingManager.ReportInput("PERIODIC", 1, ""), upload, null))
                .isInstanceOfSatisfying(ResponseStatusException.class, error -> assertThat(error.getStatusCode())
                        .isEqualTo(HttpStatus.CONFLICT));
        verify(files)
                .store(
                        eq("student"),
                        eq("REPORT"),
                        anyString(),
                        eq(IFileSecurityAndStorageSystem.Purpose.PROGRESS_REPORT),
                        eq(upload));
        verifyNoInteractions(notification, audit);
    }
}
