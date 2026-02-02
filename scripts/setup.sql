-- 1. Create user (only if not already present)
CREATE USER app_user WITH PASSWORD 'IIMS';

-- 2. Grant privileges on existing database
GRANT ALL PRIVILEGES ON DATABASE "pulsedb" TO app_user;

GRANT USAGE ON SCHEMA public TO app_user;
GRANT CREATE ON SCHEMA public TO app_user;

GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO app_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO app_user;

-- For future tables
ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL ON TABLES TO app_user;

CREATE SCHEMA IF NOT EXISTS pls_global;
CREATE SCHEMA IF NOT EXISTS pls_tnt;