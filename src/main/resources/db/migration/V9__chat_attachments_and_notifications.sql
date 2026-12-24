-- Demo extension outside the Assignment 03 schema. Preserve all existing text messages and notifications.
ALTER TABLE attachment_metadata
    DROP CHECK chk_att_type,
    ADD CONSTRAINT chk_att_type CHECK (attachment_type IN (
        'CV','PROGRESS_REPORT','GUIDANCE_DOC','APPEAL_EVIDENCE','ERROR_ATTACHMENT','CHAT_ATTACHMENT'
    ));

ALTER TABLE research_topic_messages
    ADD COLUMN attachment_file_id CHAR(36) NULL,
    ADD CONSTRAINT fk_chat_message_attachment FOREIGN KEY (attachment_file_id)
        REFERENCES attachment_metadata(file_id) ON DELETE RESTRICT;

ALTER TABLE notifications
    ADD COLUMN research_chat_message_id BIGINT NULL,
    ADD UNIQUE KEY uk_chat_message_notice (research_chat_message_id),
    ADD CONSTRAINT fk_chat_message_notice FOREIGN KEY (research_chat_message_id)
        REFERENCES research_topic_messages(message_id) ON DELETE RESTRICT;
