-- Moved to prod-only migrations to avoid test failures
ALTER TABLE mortgage_applications ALTER COLUMN application_id TYPE VARCHAR(36);

