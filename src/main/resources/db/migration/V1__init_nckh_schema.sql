-- ============================================================================
-- Flyway Migration V1__init_nckh_schema.sql
-- Hệ thống Quản lý Sinh viên Nghiên cứu Khoa học (NCKH) - Nhóm 1 (UET)
-- RDBMS: MySQL 8.0+ (InnoDB, utf8mb4_unicode_ci, Asia/Ho_Chi_Minh)
-- ============================================================================

CREATE TABLE roles (
    role_id         CHAR(36)      NOT NULL PRIMARY KEY,
    role_code       VARCHAR(32)   NOT NULL UNIQUE,
    role_name       VARCHAR(100)  NOT NULL,
    description     VARCHAR(255)  NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE accounts (
    account_id            CHAR(36)      NOT NULL PRIMARY KEY,
    username              VARCHAR(64)   NOT NULL UNIQUE,
    password_hash         VARCHAR(100)  NOT NULL,
    email                 VARCHAR(150)  NOT NULL UNIQUE,
    full_name             VARCHAR(150)  NOT NULL,
    department            VARCHAR(150)  NULL,
    status                VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    failed_login_attempts INT           NOT NULL DEFAULT 0,
    failed_window_start   DATETIME(3)   NULL,
    locked_until          DATETIME(3)   NULL,
    created_at            DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at            DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    CONSTRAINT chk_accounts_status CHECK (status IN ('ACTIVE','LOCKED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE account_roles (
    account_role_id CHAR(36)    NOT NULL PRIMARY KEY,
    account_id      CHAR(36)    NOT NULL,
    role_id         CHAR(36)    NOT NULL,
    assigned_at     DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    assigned_by     CHAR(36)    NULL,
    CONSTRAINT uq_account_role UNIQUE (account_id, role_id),
    CONSTRAINT fk_ar_account FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
    CONSTRAINT fk_ar_role FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE attachment_metadata (
    file_id            CHAR(36)     NOT NULL PRIMARY KEY,
    owner_account_id   CHAR(36)     NOT NULL,
    linked_entity_type VARCHAR(40)  NOT NULL,
    linked_entity_id   CHAR(36)     NOT NULL,
    attachment_type    VARCHAR(32)  NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    storage_key        VARCHAR(255) NOT NULL UNIQUE,
    size_bytes         BIGINT       NOT NULL,
    content_type       VARCHAR(120) NOT NULL,
    sha256_checksum    CHAR(64)     NOT NULL,
    scan_status        VARCHAR(20)  NOT NULL,
    storage_status     VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    uploaded_at        DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_att_linked (linked_entity_type, linked_entity_id),
    CONSTRAINT chk_att_type CHECK (attachment_type IN ('CV','PROGRESS_REPORT','GUIDANCE_DOC','APPEAL_EVIDENCE','ERROR_ATTACHMENT')),
    CONSTRAINT fk_att_owner FOREIGN KEY (owner_account_id) REFERENCES accounts(account_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE student_profiles (
    profile_id              CHAR(36)      NOT NULL PRIMARY KEY,
    account_id              CHAR(36)      NOT NULL UNIQUE,
    student_code            VARCHAR(32)   NOT NULL UNIQUE,
    class_name              VARCHAR(64)   NULL,
    academic_year           VARCHAR(32)   NULL,
    gpa                     DECIMAL(3,2)  NULL,
    cpa                     DECIMAL(3,2)  NULL,
    phone_number            VARCHAR(20)   NULL,
    skills_json             JSON          NULL,
    experiences             TEXT          NULL,
    research_interests_json JSON          NULL,
    cv_file_id              CHAR(36)      NULL,
    updated_at              DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    CONSTRAINT chk_sp_gpa CHECK (gpa IS NULL OR (gpa >= 0.00 AND gpa <= 4.00)),
    CONSTRAINT chk_sp_cpa CHECK (cpa IS NULL OR (cpa >= 0.00 AND cpa <= 4.00)),
    CONSTRAINT fk_sp_account FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
    CONSTRAINT fk_sp_cv FOREIGN KEY (cv_file_id) REFERENCES attachment_metadata(file_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE staff_profiles (
    staff_profile_id      CHAR(36)     NOT NULL PRIMARY KEY,
    account_id            CHAR(36)     NOT NULL UNIQUE,
    lecturer_code         VARCHAR(32)  NULL UNIQUE,
    academic_title        VARCHAR(64)  NULL,
    specialization        VARCHAR(150) NULL,
    general_schedule_note TEXT         NULL,
    council_role          VARCHAR(64)  NULL,
    expertise_area        VARCHAR(150) NULL,
    faculty_name          VARCHAR(150) NULL,
    term_period           VARCHAR(64)  NULL,
    admin_level           VARCHAR(64)  NULL,
    CONSTRAINT fk_stf_account FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_sessions (
    session_token_hash CHAR(64)    NOT NULL PRIMARY KEY,
    account_id         CHAR(36)    NOT NULL,
    active_roles_json  JSON        NOT NULL,
    created_at         DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    last_accessed_at   DATETIME(3) NOT NULL,
    revoked_at         DATETIME(3) NULL,
    status             VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    INDEX idx_sess_account_status (account_id, status),
    CONSTRAINT fk_sess_account FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE research_periods (
    period_id               CHAR(36)     NOT NULL PRIMARY KEY,
    period_name             VARCHAR(150) NOT NULL,
    academic_year           VARCHAR(32)  NOT NULL,
    proposal_start_date     DATETIME(3)  NOT NULL,
    proposal_end_date       DATETIME(3)  NOT NULL,
    approval_end_date       DATETIME(3)  NOT NULL,
    registration_start_date DATETIME(3)  NOT NULL,
    registration_end_date   DATETIME(3)  NOT NULL,
    report_deadline         DATETIME(3)  NOT NULL,
    defense_date            DATETIME(3)  NOT NULL,
    result_publish_date     DATETIME(3)  NOT NULL,
    status                  VARCHAR(32)  NOT NULL DEFAULT 'DRAFT',
    schedule_version        BIGINT       NOT NULL DEFAULT 0,
    INDEX idx_period_status (status, academic_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE registration_shifts (
    shift_id          CHAR(36)     NOT NULL PRIMARY KEY,
    period_id         CHAR(36)     NOT NULL,
    shift_name        VARCHAR(150) NOT NULL,
    open_time         DATETIME(3)  NOT NULL,
    close_time        DATETIME(3)  NOT NULL,
    min_student_quota INT          NOT NULL DEFAULT 1,
    status            VARCHAR(24)  NOT NULL DEFAULT 'UPCOMING',
    cancel_reason     TEXT         NULL,
    schedule_version  BIGINT       NOT NULL DEFAULT 0,
    INDEX idx_shift_period_status (period_id, status, open_time),
    CONSTRAINT chk_shift_times CHECK (open_time < close_time),
    CONSTRAINT fk_shift_period FOREIGN KEY (period_id) REFERENCES research_periods(period_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE research_topics (
    topic_id                   CHAR(36)      NOT NULL PRIMARY KEY,
    period_id                  CHAR(36)      NOT NULL,
    supervisor_id              CHAR(36)      NOT NULL,
    topic_code                 VARCHAR(32)   NOT NULL UNIQUE,
    title                      VARCHAR(255)  NOT NULL,
    research_area              VARCHAR(150)  NOT NULL,
    description_and_objectives TEXT          NOT NULL,
    selection_criteria         TEXT          NULL,
    expected_products          TEXT          NULL,
    max_quota                  INT           NOT NULL,
    current_approved_students  INT           NOT NULL DEFAULT 0,
    is_core_locked             BOOLEAN       NOT NULL DEFAULT FALSE,
    final_defense_score        DECIMAL(4,2)  NULL,
    rejection_reason           TEXT          NULL,
    status                     VARCHAR(32)   NOT NULL DEFAULT 'PENDING_APPROVAL',
    version                    BIGINT        NOT NULL DEFAULT 0,
    INDEX idx_topic_search (period_id, status, research_area),
    INDEX idx_topic_supervisor (supervisor_id, status),
    CONSTRAINT chk_topic_quota CHECK (max_quota BETWEEN 1 AND 5 AND current_approved_students BETWEEN 0 AND max_quota),
    CONSTRAINT fk_topic_period FOREIGN KEY (period_id) REFERENCES research_periods(period_id) ON DELETE RESTRICT,
    CONSTRAINT fk_topic_supervisor FOREIGN KEY (supervisor_id) REFERENCES accounts(account_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE shift_topics (
    shift_id CHAR(36)    NOT NULL,
    topic_id CHAR(36)    NOT NULL,
    added_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (shift_id, topic_id),
    CONSTRAINT fk_st_shift FOREIGN KEY (shift_id) REFERENCES registration_shifts(shift_id) ON DELETE CASCADE,
    CONSTRAINT fk_st_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE topic_registrations (
    registration_id            CHAR(36)    NOT NULL PRIMARY KEY,
    topic_id                   CHAR(36)    NOT NULL,
    student_id                 CHAR(36)    NOT NULL,
    period_id                  CHAR(36)    NOT NULL,
    profile_snapshot_json      JSON        NOT NULL,
    registered_at              DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    approved_or_rejected_at    DATETIME(3) NULL,
    rejection_or_cancel_reason TEXT        NULL,
    status                     VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    INDEX idx_reg_topic_status (topic_id, status),
    INDEX idx_reg_student_period (student_id, period_id, status),
    CONSTRAINT fk_reg_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT,
    CONSTRAINT fk_reg_student FOREIGN KEY (student_id) REFERENCES accounts(account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_reg_period FOREIGN KEY (period_id) REFERENCES research_periods(period_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE student_period_memberships (
    membership_id CHAR(36)    NOT NULL PRIMARY KEY,
    student_id    CHAR(36)    NOT NULL,
    period_id     CHAR(36)    NOT NULL,
    topic_id      CHAR(36)    NOT NULL,
    joined_at     DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    is_active     BOOLEAN     NOT NULL DEFAULT TRUE,
    -- Generated column enforces max 1 ACTIVE topic per student per period (R-07)
    active_student_period VARCHAR(73) GENERATED ALWAYS AS (IF(is_active = TRUE, CONCAT(student_id, ':', period_id), NULL)) STORED,
    CONSTRAINT uq_active_student_period UNIQUE (active_student_period),
    INDEX idx_mem_topic (topic_id, is_active),
    CONSTRAINT fk_mem_student FOREIGN KEY (student_id) REFERENCES accounts(account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_mem_period FOREIGN KEY (period_id) REFERENCES research_periods(period_id) ON DELETE RESTRICT,
    CONSTRAINT fk_mem_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE progress_reports (
    report_id          CHAR(36)     NOT NULL PRIMARY KEY,
    topic_id           CHAR(36)     NOT NULL,
    submitted_by       CHAR(36)     NOT NULL,
    report_type        VARCHAR(24)  NOT NULL,
    phase_number       INT          NOT NULL,
    progress_note      TEXT         NULL,
    attachment_file_id CHAR(36)     NULL,
    submitted_at       DATETIME(3)  NULL,
    lecturer_comment   TEXT         NULL,
    process_score      DECIMAL(4,2) NULL,
    submission_status  VARCHAR(24)  NOT NULL,
    INDEX idx_rep_topic_phase (topic_id, report_type, phase_number),
    CONSTRAINT chk_rep_score CHECK (process_score IS NULL OR (process_score >= 0.00 AND process_score <= 10.00)),
    CONSTRAINT fk_rep_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT,
    CONSTRAINT fk_rep_submitter FOREIGN KEY (submitted_by) REFERENCES accounts(account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_rep_file FOREIGN KEY (attachment_file_id) REFERENCES attachment_metadata(file_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE council_assignments (
    assignment_id        CHAR(36)     NOT NULL PRIMARY KEY,
    topic_id             CHAR(36)     NOT NULL,
    council_member_id    CHAR(36)     NOT NULL,
    assigned_by_dean_id  CHAR(36)     NOT NULL,
    council_type         VARCHAR(20)  NOT NULL,
    session_order        INT          NULL,
    defense_room_or_link VARCHAR(255) NULL,
    defense_time         DATETIME(3)  NULL,
    assigned_at          DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    CONSTRAINT uq_council_assign UNIQUE (topic_id, council_member_id, council_type),
    INDEX idx_ca_member (council_member_id, council_type),
    CONSTRAINT fk_ca_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT,
    CONSTRAINT fk_ca_member FOREIGN KEY (council_member_id) REFERENCES accounts(account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_ca_dean FOREIGN KEY (assigned_by_dean_id) REFERENCES accounts(account_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE evaluation_records (
    evaluation_id    CHAR(36)     NOT NULL PRIMARY KEY,
    topic_id         CHAR(36)     NOT NULL,
    assignment_id    CHAR(36)     NOT NULL,
    evaluator_id     CHAR(36)     NOT NULL,
    evaluation_round VARCHAR(24)  NOT NULL,
    score            DECIMAL(4,2) NOT NULL,
    comment          TEXT         NULL,
    evaluated_at     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    is_finalized     BOOLEAN      NOT NULL DEFAULT FALSE,
    version          BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uq_eval_round UNIQUE (topic_id, evaluator_id, evaluation_round),
    CONSTRAINT chk_eval_score CHECK (score >= 0.00 AND score <= 10.00),
    CONSTRAINT fk_ev_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT,
    CONSTRAINT fk_ev_assign FOREIGN KEY (assignment_id) REFERENCES council_assignments(assignment_id) ON DELETE RESTRICT,
    CONSTRAINT fk_ev_evaluator FOREIGN KEY (evaluator_id) REFERENCES accounts(account_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE grade_appeals (
    appeal_id                  CHAR(36)     NOT NULL PRIMARY KEY,
    topic_id                   CHAR(36)     NOT NULL,
    student_id                 CHAR(36)     NOT NULL,
    appeal_assignment_id       CHAR(36)     NULL,
    target_score_category      VARCHAR(64)  NOT NULL,
    appeal_reason              TEXT         NOT NULL,
    evidence_file_id           CHAR(36)     NULL,
    old_score                  DECIMAL(4,2) NULL,
    new_appeal_score           DECIMAL(4,2) NULL,
    council_resolution_comment TEXT         NULL,
    created_at                 DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    resolved_at                DATETIME(3)  NULL,
    status                     VARCHAR(24)  NOT NULL DEFAULT 'PENDING',
    open_topic_guard           CHAR(36)     GENERATED ALWAYS AS (IF(status IN ('PENDING','UNDER_REVIEW'), topic_id, NULL)) STORED,
    CONSTRAINT uq_open_appeal_per_topic UNIQUE (open_topic_guard),
    CONSTRAINT fk_ga_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT,
    CONSTRAINT fk_ga_student FOREIGN KEY (student_id) REFERENCES accounts(account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_ga_file FOREIGN KEY (evidence_file_id) REFERENCES attachment_metadata(file_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE appointments (
    appointment_id           CHAR(36)     NOT NULL PRIMARY KEY,
    topic_id                 CHAR(36)     NOT NULL,
    student_id               CHAR(36)     NOT NULL,
    lecturer_id              CHAR(36)     NOT NULL,
    start_time               DATETIME(3)  NOT NULL,
    end_time                 DATETIME(3)  NOT NULL,
    meeting_mode             VARCHAR(16)  NOT NULL,
    location_or_meeting_link VARCHAR(255) NULL,
    discussion_content       TEXT         NULL,
    rejection_reason         TEXT         NULL,
    is_reminder_sent         BOOLEAN      NOT NULL DEFAULT FALSE,
    status                   VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    schedule_version         BIGINT       NOT NULL DEFAULT 0,
    created_at               DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_appt_lecturer_time (lecturer_id, status, start_time, end_time),
    CONSTRAINT chk_appt_times CHECK (start_time < end_time),
    CONSTRAINT fk_appt_topic FOREIGN KEY (topic_id) REFERENCES research_topics(topic_id) ON DELETE RESTRICT,
    CONSTRAINT fk_appt_student FOREIGN KEY (student_id) REFERENCES accounts(account_id) ON DELETE RESTRICT,
    CONSTRAINT fk_appt_lecturer FOREIGN KEY (lecturer_id) REFERENCES accounts(account_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notifications (
    notification_id   CHAR(36)     NOT NULL PRIMARY KEY,
    sender_id         CHAR(36)     NULL,
    title             VARCHAR(200) NOT NULL,
    content           TEXT         NOT NULL,
    notification_type VARCHAR(16)  NOT NULL DEFAULT 'BOTH',
    sent_at           DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    is_revoked        BOOLEAN      NOT NULL DEFAULT FALSE,
    revoked_at        DATETIME(3)  NULL,
    CONSTRAINT fk_noti_sender FOREIGN KEY (sender_id) REFERENCES accounts(account_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notification_recipients (
    recipient_id          CHAR(36)    NOT NULL PRIMARY KEY,
    notification_id       CHAR(36)    NOT NULL,
    account_id            CHAR(36)    NOT NULL,
    read_at               DATETIME(3) NULL,
    web_delivery_status   VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    email_delivery_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT uq_notif_recipient UNIQUE (notification_id, account_id),
    INDEX idx_nr_account_read (account_id, read_at),
    CONSTRAINT fk_nr_notif FOREIGN KEY (notification_id) REFERENCES notifications(notification_id) ON DELETE CASCADE,
    CONSTRAINT fk_nr_account FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE outbox_events (
    event_id        CHAR(36)    NOT NULL PRIMARY KEY,
    notification_id CHAR(36)    NOT NULL,
    account_id      CHAR(36)    NOT NULL,
    channel         VARCHAR(16) NOT NULL,
    payload_json    JSON        NOT NULL,
    status          VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    retry_count     INT         NOT NULL DEFAULT 0,
    next_retry_at   DATETIME(3) NULL,
    created_at      DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_outbox_poll (status, next_retry_at, created_at),
    CONSTRAINT fk_ob_notif FOREIGN KEY (notification_id) REFERENCES notifications(notification_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE scheduled_jobs (
    job_id           CHAR(36)    NOT NULL PRIMARY KEY,
    job_type         VARCHAR(64) NOT NULL,
    target_id        CHAR(36)    NOT NULL,
    scheduled_at     DATETIME(3) NOT NULL,
    status           VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    retry_count      INT         NOT NULL DEFAULT 0,
    next_retry_at    DATETIME(3) NULL,
    schedule_version BIGINT      NOT NULL DEFAULT 0,
    INDEX idx_jobs_due (status, scheduled_at, next_retry_at),
    INDEX idx_jobs_target (job_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE faculty_sync_tasks (
    task_id          CHAR(36)     NOT NULL PRIMARY KEY,
    shift_id         CHAR(36)     NOT NULL,
    approved_payload LONGTEXT     NOT NULL,
    status           VARCHAR(36)  NOT NULL DEFAULT 'PENDING',
    retry_count      INT          NOT NULL DEFAULT 0,
    next_retry_at    DATETIME(3)  NULL,
    idempotency_key  VARCHAR(128) NOT NULL UNIQUE,
    INDEX idx_fsync_poll (status, next_retry_at),
    CONSTRAINT fk_fsync_shift FOREIGN KEY (shift_id) REFERENCES registration_shifts(shift_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE idempotency_records (
    record_id              CHAR(36)     NOT NULL PRIMARY KEY,
    student_id             CHAR(36)     NOT NULL,
    operation              VARCHAR(64)  NOT NULL,
    idempotency_key        VARCHAR(128) NOT NULL,
    target_resource_id     CHAR(36)     NOT NULL,
    response_snapshot_json JSON         NULL,
    created_at             DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    CONSTRAINT uq_idemp_scope UNIQUE (student_id, operation, idempotency_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_logs (
    log_id              CHAR(36)     NOT NULL PRIMARY KEY,
    actor_type          VARCHAR(24)  NOT NULL,
    actor_id            CHAR(36)     NULL,
    username            VARCHAR(64)  NULL,
    active_role         VARCHAR(32)  NULL,
    client_ip_address   VARCHAR(45)  NULL,
    action_name         VARCHAR(100) NOT NULL,
    target_entity_name  VARCHAR(64)  NOT NULL,
    target_entity_id    CHAR(36)     NULL,
    previous_data_value JSON         NULL,
    new_data_value      JSON         NULL,
    outcome             VARCHAR(24)  NOT NULL,
    timestamp           DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_audit_time_action (timestamp, action_name),
    INDEX idx_audit_target (target_entity_name, target_entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE system_error_reports (
    report_id           CHAR(36)     NOT NULL PRIMARY KEY,
    reporter_account_id CHAR(36)     NULL,
    handler_admin_id    CHAR(36)     NULL,
    sender_email        VARCHAR(150) NOT NULL,
    title               VARCHAR(200) NOT NULL,
    error_description   TEXT         NOT NULL,
    attachment_file_id  CHAR(36)     NULL,
    admin_resolution    TEXT         NULL,
    rejection_reason    TEXT         NULL,
    created_at          DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    resolved_at         DATETIME(3)  NULL,
    status              VARCHAR(24)  NOT NULL DEFAULT 'NEW',
    CONSTRAINT fk_err_reporter FOREIGN KEY (reporter_account_id) REFERENCES accounts(account_id) ON DELETE SET NULL,
    CONSTRAINT fk_err_handler FOREIGN KEY (handler_admin_id) REFERENCES accounts(account_id) ON DELETE SET NULL,
    CONSTRAINT fk_err_file FOREIGN KEY (attachment_file_id) REFERENCES attachment_metadata(file_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE system_configs (
    config_key          VARCHAR(100) NOT NULL PRIMARY KEY,
    config_value        VARCHAR(255) NOT NULL,
    data_type           VARCHAR(24)  NOT NULL,
    description         VARCHAR(255) NULL,
    updated_by_admin_id CHAR(36)     NULL,
    updated_at          DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    CONSTRAINT fk_cfg_admin FOREIGN KEY (updated_by_admin_id) REFERENCES accounts(account_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Append-only immutability triggers on audit_logs (NFR 2.4 & R-05)
DELIMITER //
CREATE TRIGGER trg_audit_logs_no_update
BEFORE UPDATE ON audit_logs FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'AuditLog is append-only: UPDATE forbidden';
END//
CREATE TRIGGER trg_audit_logs_no_delete
BEFORE DELETE ON audit_logs FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'AuditLog is append-only: DELETE forbidden';
END//
DELIMITER ;
