CREATE TABLE report_assignments (
    assignment_id CHAR(36)      NOT NULL PRIMARY KEY,
    topic_id      CHAR(36)      NOT NULL,
    title         VARCHAR(255)  NOT NULL,
    requirements  TEXT          NOT NULL,
    due_at        DATETIME(3)   NOT NULL,
    INDEX idx_report_assignment_topic_due (topic_id, due_at),
    CONSTRAINT fk_report_assignment_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE report_assignment_submissions (
    submission_id     CHAR(36)     NOT NULL PRIMARY KEY,
    assignment_id     CHAR(36)     NOT NULL,
    submitted_by      CHAR(36)     NOT NULL,
    attachment_file_id CHAR(36)     NOT NULL,
    submitted_at      DATETIME(3)  NOT NULL,
    submission_status VARCHAR(24)  NOT NULL,
    request_key       VARCHAR(128) NULL,
    CONSTRAINT uq_report_assignment_submission_key UNIQUE (assignment_id, submitted_by, request_key),
    CONSTRAINT chk_report_assignment_submission_status CHECK (submission_status IN ('ON_TIME','LATE')),
    CONSTRAINT fk_report_assignment_submission_assignment FOREIGN KEY (assignment_id) REFERENCES report_assignments(assignment_id) ON DELETE RESTRICT,
    CONSTRAINT fk_report_assignment_submission_student FOREIGN KEY (submitted_by) REFERENCES accounts(account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_report_assignment_submission_file FOREIGN KEY (attachment_file_id) REFERENCES attachment_metadata(file_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
