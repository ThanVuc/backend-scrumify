ALTER TABLE pbis
    ADD COLUMN sprint_id UUID;

UPDATE pbis p
SET sprint_id = latest.sprint_id
FROM (
    SELECT DISTINCT ON (sp.pbi_id) sp.pbi_id, sp.sprint_id
    FROM sprint_pbis sp
    JOIN sprints s ON s.id = sp.sprint_id
    WHERE s.status <> 'COMPLETED'
    ORDER BY sp.pbi_id, sp.added_at DESC
) latest
WHERE p.id = latest.pbi_id;

ALTER TABLE pbis
    ADD CONSTRAINT fk_pbis_sprint_id_sprints FOREIGN KEY (sprint_id) REFERENCES sprints(id);

CREATE INDEX idx_pbis_sprint_id ON pbis(sprint_id);
