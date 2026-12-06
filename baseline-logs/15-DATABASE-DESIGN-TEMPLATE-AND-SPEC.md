# Baseline Log 15 — Bản mẫu Tài liệu Thiết kế Cơ sở dữ liệu (Database Design — 27 Bảng MySQL 8.0 + 5 ERD)

- **Tài liệu DOCX đích:** `Thiết kế cơ sở dữ liệu (Bản mẫu hoàn chỉnh - Database Design).docx` (thư mục `Thiết kế chi tiết`)
- **Chuẩn tham chiếu:** IBM Rational `Lecture 14: Database Design` (`slide_14_DatabaseDesign.pdf`), ánh xạ trực tiếp từ `14-CLASS-DESIGN-TEMPLATE-AND-SPEC.md` và `DM v1.6`.
- **Lược đồ vật lý:** **27 bảng MySQL 8.0 InnoDB** (`utf8mb4_unicode_ci`, chuẩn 3NF), chia đúng theo 06 lớp `*DB`, gồm 02 Generated Column `UNIQUE` (`active_student_period`, `open_topic_guard`), 02 Trigger chống sửa/xóa `audit_logs`, 07 chỉ mục trọng yếu cho 500 CCU, và toàn văn Flyway migration `V1__init_nckh_schema.sql`.

## 1. Danh mục 27 Bảng theo 06 Lớp Persistence
- **`UserDB` (6):** `roles`, `accounts`, `account_roles`, `student_profiles`, `staff_profiles`, `user_sessions`
- **`ResearchTopicDB` (8):** `research_periods`, `registration_shifts`, `research_topics`, `shift_topics`, `topic_registrations`, `student_period_memberships`, `progress_reports`, `idempotency_records`
- **`EvaluationDB` (3):** `council_assignments`, `evaluation_records`, `grade_appeals`
- **`InteractionDB` (4):** `appointments`, `notifications`, `notification_recipients`, `outbox_events`
- **`AdminDB` (3):** `audit_logs`, `system_error_reports`, `system_configs`
- **`AttachmentDB` & Subsystems (3):** `attachment_metadata`, `scheduled_jobs`, `faculty_sync_tasks`

## 2. Mã nguồn PlantUML 05 Biểu đồ ERD (Visual Paradigm Style)

### `erd_01_overview.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam linetype ortho
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

left to right direction
entity "accounts" as accounts #81D4FA {
  * account_id : CHAR(36) <<PK>>
  --
  username : VARCHAR(64) <<UK>>
  status : VARCHAR(20)
}
entity "roles" as roles #B3E5FC {
  * role_id : CHAR(36) <<PK>>
  --
  role_code : VARCHAR(32) <<UK>>
}
entity "account_roles" as account_roles #B3E5FC {
  * account_role_id : CHAR(36) <<PK>>
  --
  # account_id : CHAR(36) <<FK,UK1>>
  # role_id : CHAR(36) <<FK,UK1>>
}
entity "student_profiles" as student_profiles #B3E5FC {
  * profile_id : CHAR(36) <<PK>>
  --
  # account_id : CHAR(36) <<FK,UK>>
  student_code : VARCHAR(32) <<UK>>
}
entity "staff_profiles" as staff_profiles #B3E5FC {
  * staff_profile_id : CHAR(36) <<PK>>
  --
  # account_id : CHAR(36) <<FK,UK>>
  lecturer_code : VARCHAR(32) <<UK>>
}
entity "research_periods" as research_periods #81D4FA {
  * period_id : CHAR(36) <<PK>>
  --
  period_name : VARCHAR(150)
  status : VARCHAR(32)
}
entity "registration_shifts" as registration_shifts #B3E5FC {
  * shift_id : CHAR(36) <<PK>>
  --
  # period_id : CHAR(36) <<FK>>
  status : VARCHAR(24)
}
entity "research_topics" as research_topics #81D4FA {
  * topic_id : CHAR(36) <<PK>>
  --
  # period_id : CHAR(36) <<FK>>
  # supervisor_id : CHAR(36) <<FK>>
  status : VARCHAR(32)
}
entity "shift_topics" as shift_topics #B3E5FC {
  * shift_id : CHAR(36) <<PK,FK>>
  * topic_id : CHAR(36) <<PK,FK>>
}
entity "topic_registrations" as topic_registrations #B3E5FC {
  * registration_id : CHAR(36) <<PK>>
  --
  # topic_id : CHAR(36) <<FK>>
  # student_id : CHAR(36) <<FK>>
  # period_id : CHAR(36) <<FK>>
}
entity "student_period_memberships" as memberships #FFF5B8 {
  * membership_id : CHAR(36) <<PK>>
  --
  # student_id : CHAR(36) <<FK,UK1>>
  # period_id : CHAR(36) <<FK,UK1>>
  # topic_id : CHAR(36) <<FK>>
}
entity "progress_reports" as progress_reports #B3E5FC {
  * report_id : CHAR(36) <<PK>>
  --
  # topic_id : CHAR(36) <<FK>>
  # attachment_file_id : CHAR(36) <<FK>>
}
entity "council_assignments" as council_assignments #B3E5FC {
  * assignment_id : CHAR(36) <<PK>>
  --
  # topic_id : CHAR(36) <<FK>>
  # council_member_id : CHAR(36) <<FK>>
}
entity "evaluation_records" as evaluation_records #B3E5FC {
  * evaluation_id : CHAR(36) <<PK>>
  --
  # topic_id : CHAR(36) <<FK>>
  # assignment_id : CHAR(36) <<FK>>
  # evaluator_id : CHAR(36) <<FK>>
}
entity "grade_appeals" as grade_appeals #B3E5FC {
  * appeal_id : CHAR(36) <<PK>>
  --
  # topic_id : CHAR(36) <<FK>>
  # student_id : CHAR(36) <<FK>>
}
entity "appointments" as appointments #B3E5FC {
  * appointment_id : CHAR(36) <<PK>>
  --
  # topic_id : CHAR(36) <<FK>>
  # student_id : CHAR(36) <<FK>>
  # lecturer_id : CHAR(36) <<FK>>
}
entity "notifications" as notifications #B3E5FC {
  * notification_id : CHAR(36) <<PK>>
  --
  # sender_id : CHAR(36) <<FK>>
}
entity "notification_recipients" as notif_recips #B3E5FC {
  * recipient_id : CHAR(36) <<PK>>
  --
  # notification_id : CHAR(36) <<FK,UK1>>
  # account_id : CHAR(36) <<FK,UK1>>
}
entity "attachment_metadata" as attachments #E0F2F1 {
  * file_id : CHAR(36) <<PK>>
  --
  # owner_account_id : CHAR(36) <<FK>>
  storage_key : VARCHAR(255) <<UK>>
}
entity "audit_logs" as audit_logs #CFD8DC {
  * log_id : CHAR(36) <<PK>>
  --
  # actor_id : CHAR(36) <<FK>>
  action_name : VARCHAR(100)
}
entity "system_error_reports" as err_reports #E0F2F1 {
  * report_id : CHAR(36) <<PK>>
  --
  # reporter_account_id : CHAR(36) <<FK>>
  # handler_admin_id : CHAR(36) <<FK>>
}
entity "system_configs" as sys_configs #E0F2F1 {
  * config_key : VARCHAR(100) <<PK>>
  --
  # updated_by_admin_id : CHAR(36) <<FK>>
}
entity "user_sessions" as user_sessions #E1F5FE {
  * session_token_hash : CHAR(64) <<PK>>
  --
  # account_id : CHAR(36) <<FK>>
}
entity "outbox_events" as outbox_events #E1F5FE {
  * event_id : CHAR(36) <<PK>>
  --
  # notification_id : CHAR(36) <<FK>>
  # account_id : CHAR(36) <<FK>>
}
entity "scheduled_jobs" as scheduled_jobs #E1F5FE {
  * job_id : CHAR(36) <<PK>>
  --
  job_type : VARCHAR(64)
  target_id : CHAR(36)
}
entity "faculty_sync_tasks" as faculty_sync_tasks #E1F5FE {
  * task_id : CHAR(36) <<PK>>
  --
  # shift_id : CHAR(36) <<FK>>
  idempotency_key : VARCHAR(128) <<UK>>
}
entity "idempotency_records" as idemp_records #E1F5FE {
  * record_id : CHAR(36) <<PK>>
  --
  # student_id : CHAR(36) <<FK,UK1>>
  idempotency_key : VARCHAR(128) <<UK1>>
}

accounts ||--|{ account_roles
roles ||--o{ account_roles
accounts ||--o| student_profiles
accounts ||--o| staff_profiles
accounts ||--o{ user_sessions
research_periods ||--o{ registration_shifts
research_periods ||--o{ research_topics
registration_shifts ||--o{ shift_topics
research_topics ||--o{ shift_topics
research_topics ||--o{ topic_registrations
research_topics ||--o{ memberships
research_topics ||--o{ progress_reports
research_topics ||--o{ council_assignments
research_topics ||--o{ evaluation_records
research_topics ||--o{ grade_appeals
research_topics ||--o{ appointments
council_assignments ||--o{ evaluation_records
notifications ||--o{ notif_recips
notifications ||--o{ outbox_events
registration_shifts ||--o{ faculty_sync_tasks
@enduml
```

### `erd_02_user_auth.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam linetype ortho
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

entity "accounts" as accounts #81D4FA {
  * account_id : CHAR(36) <<PK>>
  --
  * username : VARCHAR(64) <<UK>>
  * password_hash : VARCHAR(100)
  * email : VARCHAR(150) <<UK>>
  * full_name : VARCHAR(150)
  department : VARCHAR(150)
  * status : VARCHAR(20)
  * failed_login_attempts : INT
  failed_window_start : DATETIME(3)
  locked_until : DATETIME(3)
  * created_at : DATETIME(3)
  * updated_at : DATETIME(3)
}

entity "roles" as roles #B3E5FC {
  * role_id : CHAR(36) <<PK>>
  --
  * role_code : VARCHAR(32) <<UK>>
  * role_name : VARCHAR(100)
  description : VARCHAR(255)
}

entity "account_roles" as account_roles #B3E5FC {
  * account_role_id : CHAR(36) <<PK>>
  --
  * account_id : CHAR(36) <<FK,UK1>>
  * role_id : CHAR(36) <<FK,UK1>>
  * assigned_at : DATETIME(3)
  assigned_by : CHAR(36) <<FK>>
}

entity "student_profiles" as student_profiles #B3E5FC {
  * profile_id : CHAR(36) <<PK>>
  --
  * account_id : CHAR(36) <<FK,UK>>
  * student_code : VARCHAR(32) <<UK>>
  class_name : VARCHAR(64)
  academic_year : VARCHAR(32)
  gpa : DECIMAL(3,2)
  cpa : DECIMAL(3,2)
  phone_number : VARCHAR(20)
  skills_json : JSON
  experiences : TEXT
  research_interests_json : JSON
  cv_file_id : CHAR(36) <<FK>>
  * updated_at : DATETIME(3)
}

entity "staff_profiles" as staff_profiles #B3E5FC {
  * staff_profile_id : CHAR(36) <<PK>>
  --
  * account_id : CHAR(36) <<FK,UK>>
  lecturer_code : VARCHAR(32) <<UK>>
  academic_title : VARCHAR(64)
  specialization : VARCHAR(150)
  general_schedule_note : TEXT
  council_role : VARCHAR(64)
  expertise_area : VARCHAR(150)
  faculty_name : VARCHAR(150)
  term_period : VARCHAR(64)
  admin_level : VARCHAR(64)
}

entity "user_sessions" as user_sessions #E1F5FE {
  * session_token_hash : CHAR(64) <<PK>>
  --
  * account_id : CHAR(36) <<FK>>
  * active_roles_json : JSON
  * created_at : DATETIME(3)
  * last_accessed_at : DATETIME(3)
  revoked_at : DATETIME(3)
  * status : VARCHAR(20)
}

accounts ||--|{ account_roles : "has roles"
roles ||--o{ account_roles : "assigned to"
accounts ||--o| student_profiles : "0..1 student ext"
accounts ||--o| staff_profiles : "0..1 staff ext"
accounts ||--o{ user_sessions : "active sessions"
@enduml
```

### `erd_03_research_reg.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam linetype ortho
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

entity "research_periods" as periods #81D4FA {
  * period_id : CHAR(36) <<PK>>
  --
  * period_name : VARCHAR(150)
  * academic_year : VARCHAR(32)
  * proposal_start_date : DATETIME(3)
  * proposal_end_date : DATETIME(3)
  * approval_end_date : DATETIME(3)
  * registration_start_date : DATETIME(3)
  * registration_end_date : DATETIME(3)
  * report_deadline : DATETIME(3)
  * defense_date : DATETIME(3)
  * result_publish_date : DATETIME(3)
  * status : VARCHAR(32)
  * schedule_version : BIGINT
}

entity "registration_shifts" as shifts #B3E5FC {
  * shift_id : CHAR(36) <<PK>>
  --
  * period_id : CHAR(36) <<FK>>
  * shift_name : VARCHAR(150)
  * open_time : DATETIME(3)
  * close_time : DATETIME(3)
  * min_student_quota : INT
  * status : VARCHAR(24)
  cancel_reason : TEXT
  * schedule_version : BIGINT
}

entity "research_topics" as topics #81D4FA {
  * topic_id : CHAR(36) <<PK>>
  --
  * period_id : CHAR(36) <<FK>>
  * supervisor_id : CHAR(36) <<FK>>
  * topic_code : VARCHAR(32) <<UK>>
  * title : VARCHAR(255)
  * research_area : VARCHAR(150)
  * description_and_objectives : TEXT
  selection_criteria : TEXT
  expected_products : TEXT
  * max_quota : INT
  * current_approved_students : INT
  * is_core_locked : BOOLEAN
  final_defense_score : DECIMAL(4,2)
  rejection_reason : TEXT
  * status : VARCHAR(32)
  * version : BIGINT
}

entity "shift_topics" as shift_topics #B3E5FC {
  * shift_id : CHAR(36) <<PK,FK>>
  * topic_id : CHAR(36) <<PK,FK>>
  --
  * added_at : DATETIME(3)
}

entity "topic_registrations" as regs #B3E5FC {
  * registration_id : CHAR(36) <<PK>>
  --
  * topic_id : CHAR(36) <<FK>>
  * student_id : CHAR(36) <<FK>>
  * period_id : CHAR(36) <<FK>>
  * profile_snapshot_json : JSON
  * registered_at : DATETIME(3)
  approved_or_rejected_at : DATETIME(3)
  rejection_or_cancel_reason : TEXT
  * status : VARCHAR(24)
}

entity "student_period_memberships" as members #FFF5B8 {
  * membership_id : CHAR(36) <<PK>>
  --
  * student_id : CHAR(36) <<FK,UK1>>
  * period_id : CHAR(36) <<FK,UK1>>
  * topic_id : CHAR(36) <<FK>>
  * joined_at : DATETIME(3)
  * is_active : BOOLEAN
}

entity "progress_reports" as reports #B3E5FC {
  * report_id : CHAR(36) <<PK>>
  --
  * topic_id : CHAR(36) <<FK>>
  * submitted_by : CHAR(36) <<FK>>
  * report_type : VARCHAR(24)
  * phase_number : INT
  progress_note : TEXT
  attachment_file_id : CHAR(36) <<FK>>
  submitted_at : DATETIME(3)
  lecturer_comment : TEXT
  process_score : DECIMAL(4,2)
  * submission_status : VARCHAR(24)
}

entity "idempotency_records" as idemp #E1F5FE {
  * record_id : CHAR(36) <<PK>>
  --
  * student_id : CHAR(36) <<FK,UK1>>
  * operation : VARCHAR(64) <<UK1>>
  * idempotency_key : VARCHAR(128) <<UK1>>
  * target_resource_id : CHAR(36)
  response_snapshot_json : JSON
  * created_at : DATETIME(3)
}

periods ||--o{ shifts : "1..*"
periods ||--o{ topics : "contains"
shifts ||--o{ shift_topics
topics ||--o{ shift_topics
topics ||--o{ regs : "receives"
topics ||--o{ members : "official group"
periods ||--o{ members : "1 topic/SV/period"
topics ||--o{ reports : "submissions"
@enduml
```

### `erd_04_eval_appeal.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam linetype ortho
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

entity "research_topics" as topics #81D4FA {
  * topic_id : CHAR(36) <<PK>>
  --
  topic_code : VARCHAR(32)
  final_defense_score : DECIMAL(4,2)
  status : VARCHAR(32)
}

entity "council_assignments" as assigns #B3E5FC {
  * assignment_id : CHAR(36) <<PK>>
  --
  * topic_id : CHAR(36) <<FK,UK1>>
  * council_member_id : CHAR(36) <<FK,UK1>>
  * assigned_by_dean_id : CHAR(36) <<FK>>
  * council_type : VARCHAR(20) <<UK1>>
  session_order : INT
  defense_room_or_link : VARCHAR(255)
  defense_time : DATETIME(3)
  * assigned_at : DATETIME(3)
}

entity "evaluation_records" as evals #B3E5FC {
  * evaluation_id : CHAR(36) <<PK>>
  --
  * topic_id : CHAR(36) <<FK,UK1>>
  * assignment_id : CHAR(36) <<FK>>
  * evaluator_id : CHAR(36) <<FK,UK1>>
  * evaluation_round : VARCHAR(24) <<UK1>>
  * score : DECIMAL(4,2)
  comment : TEXT
  * evaluated_at : DATETIME(3)
  * is_finalized : BOOLEAN
  * version : BIGINT
}

entity "grade_appeals" as appeals #B3E5FC {
  * appeal_id : CHAR(36) <<PK>>
  --
  * topic_id : CHAR(36) <<FK>>
  * student_id : CHAR(36) <<FK>>
  appeal_assignment_id : CHAR(36) <<FK>>
  * target_score_category : VARCHAR(64)
  * appeal_reason : TEXT
  evidence_file_id : CHAR(36) <<FK>>
  old_score : DECIMAL(4,2)
  new_appeal_score : DECIMAL(4,2)
  council_resolution_comment : TEXT
  * created_at : DATETIME(3)
  resolved_at : DATETIME(3)
  * status : VARCHAR(24)
  open_topic_guard : CHAR(36) <<UK>>
}

topics ||--o{ assigns : "assigned council"
topics ||--o{ evals : "scores"
assigns ||--o{ evals : "evaluates under"
topics ||--o{ appeals : "appeals"
assigns ||--o{ appeals : "appeal review"
@enduml
```

### `erd_05_interaction_infra.puml`

```plantuml
@startuml
hide circle
skinparam dpi 180
skinparam shadowing false
skinparam roundcorner 0
skinparam linetype ortho
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 10
skinparam backgroundColor #FFFFFF
skinparam ArrowColor #2C3E50
skinparam ArrowFontColor #1E293B
skinparam ArrowThickness 1.1
skinparam ClassBorderColor #2C3E50
skinparam ClassBackgroundColor #B3E5FC
skinparam ClassHeaderBackgroundColor #81D4FA
skinparam ClassFontColor #1E293B
skinparam ClassAttributeFontColor #1E293B
skinparam NoteBackgroundColor #FFFDE7
skinparam NoteBorderColor #C5B358
skinparam NoteFontColor #1E293B

entity "appointments" as appts #B3E5FC {
  * appointment_id : CHAR(36) <<PK>>
  --
  * topic_id : CHAR(36) <<FK>>
  * student_id : CHAR(36) <<FK>>
  * lecturer_id : CHAR(36) <<FK>>
  * start_time : DATETIME(3)
  * end_time : DATETIME(3)
  * meeting_mode : VARCHAR(16)
  location_or_meeting_link : VARCHAR(255)
  discussion_content : TEXT
  rejection_reason : TEXT
  * is_reminder_sent : BOOLEAN
  * status : VARCHAR(20)
  * schedule_version : BIGINT
  * created_at : DATETIME(3)
}

entity "notifications" as notifs #81D4FA {
  * notification_id : CHAR(36) <<PK>>
  --
  sender_id : CHAR(36) <<FK>>
  * title : VARCHAR(200)
  * content : TEXT
  * notification_type : VARCHAR(16)
  * sent_at : DATETIME(3)
  * is_revoked : BOOLEAN
  revoked_at : DATETIME(3)
}

entity "notification_recipients" as recips #B3E5FC {
  * recipient_id : CHAR(36) <<PK>>
  --
  * notification_id : CHAR(36) <<FK,UK1>>
  * account_id : CHAR(36) <<FK,UK1>>
  read_at : DATETIME(3)
  * web_delivery_status : VARCHAR(20)
  * email_delivery_status : VARCHAR(20)
}

entity "outbox_events" as outbox #E1F5FE {
  * event_id : CHAR(36) <<PK>>
  --
  * notification_id : CHAR(36) <<FK>>
  * account_id : CHAR(36) <<FK>>
  * channel : VARCHAR(16)
  * payload_json : JSON
  * status : VARCHAR(24)
  * retry_count : INT
  next_retry_at : DATETIME(3)
  * created_at : DATETIME(3)
}

entity "attachment_metadata" as files #E0F2F1 {
  * file_id : CHAR(36) <<PK>>
  --
  * owner_account_id : CHAR(36) <<FK>>
  * linked_entity_type : VARCHAR(40)
  * linked_entity_id : CHAR(36)
  * attachment_type : VARCHAR(32)
  * original_file_name : VARCHAR(255)
  * storage_key : VARCHAR(255) <<UK>>
  * size_bytes : BIGINT
  * content_type : VARCHAR(120)
  * sha256_checksum : CHAR(64)
  * scan_status : VARCHAR(20)
  * storage_status : VARCHAR(20)
  * uploaded_at : DATETIME(3)
}

entity "audit_logs" as audits #CFD8DC {
  * log_id : CHAR(36) <<PK>>
  --
  * actor_type : VARCHAR(24)
  actor_id : CHAR(36)
  username : VARCHAR(64)
  active_role : VARCHAR(32)
  client_ip_address : VARCHAR(45)
  * action_name : VARCHAR(100)
  * target_entity_name : VARCHAR(64)
  target_entity_id : CHAR(36)
  previous_data_value : JSON
  new_data_value : JSON
  * outcome : VARCHAR(24)
  * timestamp : DATETIME(3)
}

entity "scheduled_jobs" as jobs #E1F5FE {
  * job_id : CHAR(36) <<PK>>
  --
  * job_type : VARCHAR(64)
  * target_id : CHAR(36)
  * scheduled_at : DATETIME(3)
  * status : VARCHAR(24)
  * retry_count : INT
  next_retry_at : DATETIME(3)
  * schedule_version : BIGINT
}

entity "faculty_sync_tasks" as syncs #E1F5FE {
  * task_id : CHAR(36) <<PK>>
  --
  * shift_id : CHAR(36) <<FK>>
  * approved_payload : LONGTEXT
  * status : VARCHAR(36)
  * retry_count : INT
  next_retry_at : DATETIME(3)
  * idempotency_key : VARCHAR(128) <<UK>>
}

entity "system_error_reports" as errs #E0F2F1 {
  * report_id : CHAR(36) <<PK>>
  --
  reporter_account_id : CHAR(36) <<FK>>
  handler_admin_id : CHAR(36) <<FK>>
  * sender_email : VARCHAR(150)
  * title : VARCHAR(200)
  * error_description : TEXT
  attachment_file_id : CHAR(36) <<FK>>
  admin_resolution : TEXT
  rejection_reason : TEXT
  * created_at : DATETIME(3)
  resolved_at : DATETIME(3)
  * status : VARCHAR(24)
}

entity "system_configs" as cfgs #E0F2F1 {
  * config_key : VARCHAR(100) <<PK>>
  --
  * config_value : VARCHAR(255)
  * data_type : VARCHAR(24)
  description : VARCHAR(255)
  updated_by_admin_id : CHAR(36) <<FK>>
  * updated_at : DATETIME(3)
}

notifs ||--o{ recips : "per-user status"
notifs ||--o{ outbox : "staged delivery"
@enduml
```

## 3. Kịch bản SQL DDL chuẩn MySQL 8.0 (`V1__init_nckh_schema.sql`)

```sql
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
```
