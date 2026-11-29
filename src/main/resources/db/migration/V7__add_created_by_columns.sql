ALTER TABLE sprints
    ADD COLUMN created_by UUID;

UPDATE sprints s
SET created_by = p.created_by
FROM projects p
WHERE s.project_id = p.id;

ALTER TABLE sprints
    ALTER COLUMN created_by SET NOT NULL,
    ADD CONSTRAINT fk_sprints_created_by_users FOREIGN KEY (created_by) REFERENCES users(id);

CREATE INDEX idx_sprints_created_by ON sprints(created_by);

ALTER TABLE epics
    ADD COLUMN created_by UUID;

UPDATE epics e
SET created_by = p.created_by
FROM projects p
WHERE e.project_id = p.id;

ALTER TABLE epics
    ALTER COLUMN created_by SET NOT NULL,
    ADD CONSTRAINT fk_epics_created_by_users FOREIGN KEY (created_by) REFERENCES users(id);

CREATE INDEX idx_epics_created_by ON epics(created_by);

ALTER TABLE pbis
    ADD COLUMN created_by UUID;

UPDATE pbis pb
SET created_by = pr.created_by
FROM backlogs b
JOIN projects pr ON pr.id = b.project_id
WHERE pb.backlog_id = b.id;

ALTER TABLE pbis
    ALTER COLUMN created_by SET NOT NULL,
    ADD CONSTRAINT fk_pbis_created_by_users FOREIGN KEY (created_by) REFERENCES users(id);

CREATE INDEX idx_pbis_created_by ON pbis(created_by);

ALTER TABLE tasks
    ADD COLUMN created_by UUID;

UPDATE tasks t
SET created_by = pr.created_by
FROM pbis pb
JOIN backlogs b ON b.id = pb.backlog_id
JOIN projects pr ON pr.id = b.project_id
WHERE t.pbi_id = pb.id;

ALTER TABLE tasks
    ALTER COLUMN created_by SET NOT NULL,
    ADD CONSTRAINT fk_tasks_created_by_users FOREIGN KEY (created_by) REFERENCES users(id);

CREATE INDEX idx_tasks_created_by ON tasks(created_by);
