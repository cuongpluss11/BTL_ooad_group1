INSERT INTO system_configs(config_key, config_value, data_type, description)
VALUES
    ('auth_max_failed_attempts', '5', 'INTEGER', 'Ngưỡng khóa đăng nhập'),
    ('auth_failed_window_minutes', '5', 'INTEGER', 'Cửa sổ đếm lần đăng nhập sai'),
    ('auth_lockout_minutes', '30', 'INTEGER', 'Thời hạn khóa đăng nhập')
ON DUPLICATE KEY UPDATE config_key = config_key;
