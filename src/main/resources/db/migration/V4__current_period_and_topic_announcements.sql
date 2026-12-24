-- Publish a single calendar while retaining the other periods and memberships.
INSERT INTO system_configs(config_key,config_value,data_type,description)
SELECT 'current_research_period',period_id,'STRING','Đợt hiển thị trên lịch NCKH và trang đề tài của sinh viên'
FROM research_periods
WHERE status <> 'DRAFT'
ORDER BY CASE
    WHEN period_id='period-registration' THEN 1
    WHEN period_id IN ('period-proposal','period-execution','period-defense','period-results') THEN 2
    ELSE 0
END, proposal_start_date DESC, period_id
LIMIT 1;

ALTER TABLE notifications
    ADD COLUMN research_topic_id CHAR(36) NULL,
    ADD INDEX idx_notif_research_topic (research_topic_id,sent_at),
    ADD CONSTRAINT fk_notif_research_topic FOREIGN KEY (research_topic_id)
        REFERENCES research_topics(topic_id) ON DELETE RESTRICT;
