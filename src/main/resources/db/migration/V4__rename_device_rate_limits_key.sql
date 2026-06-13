ALTER TABLE device_rate_limits RENAME COLUMN device_id TO rate_limit_key;

ALTER TABLE device_rate_limits ADD COLUMN key_type TEXT NOT NULL DEFAULT 'device';
