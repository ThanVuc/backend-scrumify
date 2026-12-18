ALTER TABLE pbis ADD COLUMN completed_at TIMESTAMPTZ;
ALTER TABLE tasks ADD COLUMN completed_at TIMESTAMPTZ;

UPDATE pbis SET completed_at = updated_at WHERE status = 'DONE' AND completed_at IS NULL;
UPDATE tasks SET completed_at = updated_at WHERE status = 'DONE' AND completed_at IS NULL;

CREATE TABLE sprint_completion_snapshots (
    id UUID NOT NULL,
    sprint_id UUID NOT NULL,
    committed_story_points INTEGER NOT NULL,
    delivered_story_points INTEGER NOT NULL,
    committed_pbis_count INTEGER NOT NULL,
    completed_pbis_count INTEGER NOT NULL,
    total_tasks_count INTEGER NOT NULL,
    completed_tasks_count INTEGER NOT NULL,
    estimated_hours NUMERIC(10, 2) NOT NULL,
    logged_hours NUMERIC(10, 2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_sprint_completion_snapshots PRIMARY KEY (id),
    CONSTRAINT uq_sprint_completion_snapshots_sprint_id UNIQUE (sprint_id),
    CONSTRAINT fk_sprint_completion_snapshots_sprint_id FOREIGN KEY (sprint_id) REFERENCES sprints(id)
);

CREATE INDEX idx_sprints_project_status_completed_at
    ON sprints(project_id, status, completed_at DESC);
