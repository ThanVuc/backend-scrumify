ALTER TABLE tasks
    ADD COLUMN code VARCHAR(32);

WITH numbered AS (
    SELECT t.id,
           pr.code_prefix || '-T' || ROW_NUMBER() OVER (PARTITION BY pr.id ORDER BY t.created_at, t.id) AS generated_code
    FROM tasks t
    JOIN pbis pb ON pb.id = t.pbi_id
    JOIN backlogs b ON b.id = pb.backlog_id
    JOIN projects pr ON pr.id = b.project_id
    WHERE t.code IS NULL
)
UPDATE tasks t
SET code = n.generated_code
FROM numbered n
WHERE t.id = n.id;

ALTER TABLE tasks
    ALTER COLUMN code SET NOT NULL;

CREATE INDEX idx_tasks_code ON tasks(code);
