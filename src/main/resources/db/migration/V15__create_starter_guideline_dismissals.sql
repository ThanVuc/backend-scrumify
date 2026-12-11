CREATE TABLE starter_guideline_dismissals (
    id UUID NOT NULL,
    project_id UUID NOT NULL,
    user_id UUID NOT NULL,
    dismissed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_starter_guideline_dismissals PRIMARY KEY (id),
    CONSTRAINT fk_starter_guideline_dismissals_project_id_projects FOREIGN KEY (project_id) REFERENCES projects(id),
    CONSTRAINT fk_starter_guideline_dismissals_user_id_users FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_starter_guideline_dismissals_project_id_user_id UNIQUE (project_id, user_id)
);
CREATE INDEX idx_starter_guideline_dismissals_user_id ON starter_guideline_dismissals(user_id);
