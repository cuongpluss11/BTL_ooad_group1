package vn.edu.vnu.uet.nckh.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.json.JsonMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import vn.edu.vnu.uet.nckh.domain.enums.RegistrationStatusEnum;
import vn.edu.vnu.uet.nckh.domain.enums.ReportTypeEnum;
import vn.edu.vnu.uet.nckh.security.PrincipalAccount;
import vn.edu.vnu.uet.nckh.service.RegistrationShiftManager;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager.ReportInput;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager.SubmissionContext;
import vn.edu.vnu.uet.nckh.service.ReportTrackingManager.SubmissionReceipt;
import vn.edu.vnu.uet.nckh.service.TopicRegistrationManager;
import vn.edu.vnu.uet.nckh.service.TopicRegistrationManager.RegistrationReceipt;

class UseCaseApiContractTest {
    private static final PrincipalAccount STUDENT =
            new PrincipalAccount("student", "student", "Sinh viên", List.of("STUDENT"), "session");

    @Test
    void topicRegistrationReturns201ForCreationAnd200WithSameReceiptForReplay() {
        var manager = mock(TopicRegistrationManager.class);
        when(manager.register("student", "topic", "key", null))
                .thenReturn(
                        new RegistrationReceipt("registration", RegistrationStatusEnum.PENDING, true),
                        new RegistrationReceipt("registration", RegistrationStatusEnum.PENDING, false));
        var controller = new TopicRegistrationApiController(manager);

        var created = controller.register(STUDENT, "topic", "key", null);
        var replayed = controller.register(STUDENT, "topic", "key", null);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(replayed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(replayed.getBody()).isEqualTo(created.getBody());
        assertThat(created.getBody().registrationId()).isEqualTo("registration");
    }

    @Test
    void reportContextFeedsMultipartSubmissionAndReplaysKeepTheSameId() throws Exception {
        var reports = mock(ReportTrackingManager.class);
        var deadline = LocalDateTime.of(2026, 11, 15, 23, 59);
        when(reports.getSubmissionContext("student", "topic"))
                .thenReturn(new SubmissionContext(deadline, true, 1, List.of(ReportTypeEnum.PERIODIC)));
        var controller = new ProgressReportApiController(reports);
        var context = controller.getSubmissionContext(STUDENT, "topic");
        var input = new ReportInput(context.reportTypes().getFirst().name(), context.phaseNumber(), "note");
        var file = new MockMultipartFile("file", "report.pdf", "application/pdf", new byte[] {1});
        when(reports.submit(eq("student"), eq("topic"), eq(input), any(), eq("key")))
                .thenReturn(new SubmissionReceipt("report", true), new SubmissionReceipt("report", false));

        var created = controller.submit(STUDENT, "topic", input, file, "key");
        var replayed = controller.submit(STUDENT, "topic", input, file, "key");

        assertThat(context.reportDeadline()).isEqualTo(deadline);
        assertThat(context.submissionsOpen()).isTrue();
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(replayed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(created.getBody().id()).isEqualTo("report");
        assertThat(replayed.getBody()).isEqualTo(created.getBody());
    }

    @Test
    void closingShiftReturns202WithQueuedTaskAndPreservesIdField() throws Exception {
        var shifts = mock(RegistrationShiftManager.class);
        when(shifts.close("admin", "shift")).thenReturn("task");
        var admin = new PrincipalAccount("admin", "admin", "Quản trị viên", List.of("ADMIN"), "session");
        var response = new AdminShiftApiController(shifts).close(admin, "shift");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        var mapper = JsonMapper.builder().build();
        var json = mapper.readTree(mapper.writeValueAsString(response.getBody()));
        assertThat(json.path("id").asText()).isEqualTo("task");
        assertThat(json.path("task_id").asText()).isEqualTo("task");
        assertThat(json.path("shift_id").asText()).isEqualTo("shift");
        assertThat(json.path("status").asText()).isEqualTo("PENDING");
        assertThat(json.path("retry_count").asInt()).isZero();
    }
}
