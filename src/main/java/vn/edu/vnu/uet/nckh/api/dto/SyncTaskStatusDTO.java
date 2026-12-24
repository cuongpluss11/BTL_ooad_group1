package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

public record SyncTaskStatusDTO(
        @JsonProperty("task_id") String taskId,
        @JsonProperty("shift_id") String shiftId,
        String status,
        @JsonProperty("retry_count") Integer retryCount,
        @JsonProperty("next_retry_at") LocalDateTime nextRetryAt,
        @JsonProperty("idempotency_key") String idempotencyKey) {
    public static SyncTaskStatusDTO from(Map<String, Object> row) {
        return new SyncTaskStatusDTO(
                str(row, "task_id"),
                str(row, "shift_id"),
                str(row, "status"),
                integer(row, "retry_count"),
                time(row, "next_retry_at"),
                str(row, "idempotency_key"));
    }
}
