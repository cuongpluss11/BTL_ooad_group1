ALTER TABLE staff_profiles
    ADD COLUMN available_slots_json JSON NULL AFTER general_schedule_note;
