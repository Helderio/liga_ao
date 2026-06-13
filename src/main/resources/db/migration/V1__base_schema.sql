CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TYPE fuel_type AS ENUM ('gasolina', 'gasoleo');
CREATE TYPE station_stock_status AS ENUM ('disponivel', 'pouco', 'sem_stock');
CREATE TYPE station_approval AS ENUM ('pending', 'approved', 'rejected');
CREATE TYPE report_source AS ENUM ('community', 'official');
CREATE TYPE app_role AS ENUM ('admin', 'moderator', 'user', 'station_owner');
CREATE TYPE manager_role AS ENUM ('owner', 'staff');
CREATE TYPE request_status AS ENUM ('pending', 'approved', 'rejected');

CREATE TABLE app_users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  display_name TEXT,
  points INTEGER NOT NULL DEFAULT 0,
  email_verified BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_roles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  role app_role NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, role)
);

CREATE TABLE stations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name TEXT NOT NULL,
  brand TEXT,
  address TEXT,
  province TEXT NOT NULL DEFAULT 'Luanda',
  lat DOUBLE PRECISION NOT NULL,
  lng DOUBLE PRECISION NOT NULL,
  status station_approval NOT NULL DEFAULT 'pending',
  confirmations_count INTEGER NOT NULL DEFAULT 0,
  submitted_by_user_id UUID REFERENCES app_users(id),
  submitted_by_device_id TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX stations_province_idx ON stations(province);
CREATE INDEX stations_status_idx ON stations(status);

CREATE TABLE reports (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  station_id UUID NOT NULL REFERENCES stations(id) ON DELETE CASCADE,
  user_id UUID REFERENCES app_users(id),
  device_id TEXT,
  fuel_type fuel_type NOT NULL,
  status station_stock_status NOT NULL,
  price_kz INTEGER,
  queue_minutes INTEGER,
  note TEXT,
  source report_source NOT NULL DEFAULT 'community',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX reports_station_fuel_created_idx ON reports(station_id, fuel_type, created_at DESC);
CREATE INDEX reports_created_idx ON reports(created_at DESC);
CREATE INDEX reports_source_idx ON reports(station_id, fuel_type, source, created_at DESC);

CREATE TABLE proximity_alerts (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  station_id UUID NOT NULL REFERENCES stations(id) ON DELETE CASCADE,
  fuel_type fuel_type NOT NULL,
  active BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, station_id, fuel_type)
);
CREATE INDEX proximity_alerts_user_idx ON proximity_alerts(user_id);

CREATE TABLE station_managers (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  station_id UUID NOT NULL REFERENCES stations(id) ON DELETE CASCADE,
  role manager_role NOT NULL DEFAULT 'staff',
  verified_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, station_id)
);
CREATE INDEX station_managers_user_idx ON station_managers(user_id);
CREATE INDEX station_managers_station_idx ON station_managers(station_id);

CREATE TABLE station_manager_requests (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  station_id UUID REFERENCES stations(id) ON DELETE CASCADE,
  station_name_hint TEXT,
  full_name TEXT NOT NULL,
  phone TEXT NOT NULL,
  proof TEXT,
  status request_status NOT NULL DEFAULT 'pending',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX station_manager_requests_user_idx ON station_manager_requests(user_id);
CREATE INDEX station_manager_requests_status_idx ON station_manager_requests(status);

CREATE TABLE server_error_logs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  function_name TEXT NOT NULL,
  error_message TEXT NOT NULL,
  error_code TEXT,
  user_id UUID,
  device_id_hash TEXT,
  context JSONB,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX server_error_logs_created_at_idx ON server_error_logs(created_at DESC);
CREATE INDEX server_error_logs_function_name_idx ON server_error_logs(function_name, created_at DESC);

CREATE VIEW station_status_latest AS
SELECT DISTINCT ON (station_id, fuel_type)
  station_id,
  fuel_type,
  status,
  price_kz,
  queue_minutes,
  source,
  created_at AS reported_at
FROM reports
WHERE created_at > now() - INTERVAL '6 hours'
ORDER BY station_id, fuel_type, (source = 'official') DESC, created_at DESC;
