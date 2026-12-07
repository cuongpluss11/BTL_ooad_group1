CREATE TABLE research_topic_messages (
    message_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    topic_id   CHAR(36) NOT NULL,
    sender_id  CHAR(36) NOT NULL,
    body       VARCHAR(2000) NOT NULL,
    sent_at    DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_topic_messages (topic_id, message_id),
    CONSTRAINT fk_topic_message_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT,
    CONSTRAINT fk_topic_message_sender FOREIGN KEY (sender_id) REFERENCES accounts(account_id) ON DELETE RESTRICT
);
