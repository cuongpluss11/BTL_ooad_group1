package vn.edu.vnu.uet.nckh.api.dto;

import static vn.edu.vnu.uet.nckh.api.dto.RowValues.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificationDTO(
        @JsonProperty("notification_id") String notificationId,
        String title,
        String content,
        @JsonProperty("sent_at") LocalDateTime sentAt,
        @JsonProperty("read_at") LocalDateTime readAt,
        @JsonProperty("research_topic_id") String researchTopicId,
        @JsonProperty("research_chat_message_id") Long researchChatMessageId,
        @JsonProperty("target_path") String targetPath,
        @JsonProperty("is_revoked") Boolean revoked,
        @JsonProperty("sender_name") String senderName) {
    public static NotificationDTO from(Map<String, Object> row) {
        return new NotificationDTO(
                str(row, "notification_id"),
                str(row, "title"),
                str(row, "content"),
                time(row, "sent_at"),
                time(row, "read_at"),
                str(row, "research_topic_id"),
                longVal(row, "research_chat_message_id"),
                str(row, "target_path"),
                bool(row, "is_revoked"),
                str(row, "sender_name"));
    }
}
