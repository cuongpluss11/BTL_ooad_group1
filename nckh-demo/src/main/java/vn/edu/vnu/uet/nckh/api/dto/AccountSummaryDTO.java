package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record AccountSummaryDTO(
        @JsonProperty("account_id") String accountId,
        String username,
        @JsonProperty("full_name") String fullName,
        String email,
        String status,
        String roles) {
    public static AccountSummaryDTO from(Map<String, Object> row) {
        return new AccountSummaryDTO(
                str(row, "account_id"),
                str(row, "username"),
                str(row, "full_name"),
                str(row, "email"),
                str(row, "status"),
                str(row, "roles"));
    }
}
