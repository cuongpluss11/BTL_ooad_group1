ALTER TABLE research_topics
    ADD COLUMN minimum_gpa DECIMAL(3,2) NULL,
    ADD COLUMN eligible_study_years JSON NULL,
    ADD CONSTRAINT chk_topic_minimum_gpa CHECK (minimum_gpa BETWEEN 0 AND 4);

ALTER TABLE topic_registrations
    ADD COLUMN exception_reason TEXT NULL,
    ADD COLUMN review_note TEXT NULL;

ALTER TABLE notifications ADD COLUMN target_path VARCHAR(255) NULL;
