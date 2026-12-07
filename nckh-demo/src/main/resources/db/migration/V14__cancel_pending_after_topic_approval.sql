ALTER TABLE topic_registrations
    ADD INDEX idx_reg_student_status (student_id, status);

UPDATE topic_registrations pending
LEFT JOIN student_period_memberships m ON m.student_id=pending.student_id AND m.is_active
LEFT JOIN research_periods membership_period ON membership_period.period_id=m.period_id AND membership_period.status<>'SUMMARIZED'
LEFT JOIN topic_registrations approved ON approved.student_id=pending.student_id AND approved.status='APPROVED'
LEFT JOIN research_periods approval_period ON approval_period.period_id=approved.period_id AND approval_period.status<>'SUMMARIZED'
SET pending.status='CANCELLED',
    pending.approved_or_rejected_at=CURRENT_TIMESTAMP(3),
    pending.rejection_or_cancel_reason='Sinh viên đã được duyệt vào đề tài khác.'
WHERE pending.status='PENDING'
    AND (membership_period.period_id IS NOT NULL OR approval_period.period_id IS NOT NULL);
