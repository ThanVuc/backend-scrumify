UPDATE sprints
SET status = UPPER(status)
WHERE status IN ('planned', 'active', 'completed');

ALTER TABLE sprints
    DROP CONSTRAINT chk_sprints_status,
    ADD CONSTRAINT chk_sprints_status CHECK (status IN ('PLANNED', 'ACTIVE', 'COMPLETED'));
