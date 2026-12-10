package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ReportAssignmentDTO(
        String id, String title, String requirements, LocalDateTime dueAt, List<Submission> submissions) {
    public record Submission(
            String id, String submittedName, LocalDateTime submittedAt, String status, String fileName) {
        public static Submission from(Map<String, Object> row) {
            return new Submission(
                    str(row, "submission_id"),
                    str(row, "submitted_name"),
                    time(row, "submitted_at"),
                    str(row, "submission_status"),
                    str(row, "original_file_name"));
        }
    }

    public static ReportAssignmentDTO from(Map<String, Object> row, List<Submission> submissions) {
        return new ReportAssignmentDTO(
                str(row, "assignment_id"),
                str(row, "title"),
                str(row, "requirements"),
                time(row, "due_at"),
                submissions);
    }
}
