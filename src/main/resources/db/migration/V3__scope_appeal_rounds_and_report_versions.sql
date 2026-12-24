-- Distinguish independent appeal panels and preserve report submission history.
ALTER TABLE council_assignments
    ADD COLUMN appeal_id CHAR(36) NULL,
    ADD INDEX idx_ca_appeal (appeal_id),
    ADD CONSTRAINT fk_ca_appeal FOREIGN KEY (appeal_id) REFERENCES grade_appeals(appeal_id) ON DELETE RESTRICT;

UPDATE council_assignments a
JOIN grade_appeals g ON g.appeal_assignment_id = a.assignment_id
SET a.appeal_id = g.appeal_id
WHERE a.council_type = 'APPEAL';

ALTER TABLE council_assignments
    DROP INDEX uq_council_assign,
    ADD COLUMN round_scope CHAR(36) GENERATED ALWAYS AS (COALESCE(appeal_id,topic_id)) STORED,
    ADD CONSTRAINT uq_council_assign UNIQUE (topic_id,council_member_id,council_type,round_scope);

ALTER TABLE evaluation_records ADD INDEX idx_evaluation_topic (topic_id);

ALTER TABLE evaluation_records
    DROP INDEX uq_eval_round,
    ADD CONSTRAINT uq_eval_round UNIQUE (assignment_id,evaluation_round);

ALTER TABLE progress_reports
    ADD COLUMN version_no INT NOT NULL DEFAULT 0;

UPDATE progress_reports p
JOIN (
    SELECT report_id,ROW_NUMBER() OVER(PARTITION BY topic_id,report_type,phase_number ORDER BY submitted_at,report_id) AS sequence_no
    FROM progress_reports WHERE submitted_at IS NOT NULL
) history USING(report_id)
SET p.version_no=history.sequence_no;

ALTER TABLE progress_reports
    ADD CONSTRAINT uq_report_version UNIQUE (topic_id,report_type,phase_number,version_no);
