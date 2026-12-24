-- V7 renamed the demo students while their submitted registration snapshots retained the old identity.
UPDATE topic_registrations r
JOIN accounts a ON a.account_id = r.student_id
JOIN student_profiles p ON p.account_id = r.student_id
JOIN (
    SELECT 'sv01' AS account_id, '24020001' AS old_student_code
    UNION ALL SELECT 'sv02', '24020002'
    UNION ALL SELECT 'sv03', '24020003'
) legacy ON legacy.account_id = r.student_id
SET r.profile_snapshot_json = JSON_SET(r.profile_snapshot_json, '$.full_name', a.full_name, '$.student_code', p.student_code)
WHERE JSON_UNQUOTE(JSON_EXTRACT(r.profile_snapshot_json, '$.student_code')) = legacy.old_student_code
    AND p.student_code <> legacy.old_student_code;
