ALTER TABLE epics
    ADD COLUMN code VARCHAR(32);

WITH numbered AS (
    SELECT e.id,
           p.code_prefix || '-E' || ROW_NUMBER() OVER (PARTITION BY e.project_id ORDER BY e.created_at, e.id) AS generated_code
    FROM epics e
    JOIN projects p ON p.id = e.project_id
    WHERE e.code IS NULL
)
UPDATE epics e
SET code = n.generated_code
FROM numbered n
WHERE e.id = n.id;

ALTER TABLE epics
    ALTER COLUMN code SET NOT NULL,
    ADD CONSTRAINT uq_epics_project_id_code UNIQUE (project_id, code);
