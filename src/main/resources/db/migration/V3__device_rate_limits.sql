CREATE TABLE device_rate_limits (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id TEXT NOT NULL,
  action TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX device_rate_limits_lookup_idx ON device_rate_limits(device_id, action, created_at DESC);
