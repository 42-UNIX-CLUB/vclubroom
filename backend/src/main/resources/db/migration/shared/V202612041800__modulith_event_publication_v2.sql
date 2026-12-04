-- E29: Spring Modulith 2's event publication table (spring-modulith-events-jdbc 2.2.0, schemas/v2/schema-postgresql.sql)
-- adds a status, attempts and the last resubmission. Rows written before get the status matching their completion.
ALTER TABLE event_publication ADD COLUMN IF NOT EXISTS status TEXT;
ALTER TABLE event_publication ADD COLUMN IF NOT EXISTS completion_attempts INT;
ALTER TABLE event_publication ADD COLUMN IF NOT EXISTS last_resubmission_date TIMESTAMP WITH TIME ZONE;
UPDATE event_publication SET status = CASE WHEN completion_date IS NULL THEN 'PUBLISHED' ELSE 'COMPLETED' END WHERE status IS NULL;
