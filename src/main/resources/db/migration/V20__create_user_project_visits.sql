CREATE TABLE user_project_visits (
    id UUID NOT NULL,
    user_id UUID NOT NULL,
    project_id UUID NOT NULL,
    last_visited_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_user_project_visits PRIMARY KEY (id),
    CONSTRAINT fk_user_project_visits_user_id FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_project_visits_project_id FOREIGN KEY (project_id) REFERENCES projects(id),
    CONSTRAINT uq_user_project_visits_user_id_project_id UNIQUE (user_id, project_id)
);
CREATE INDEX idx_user_project_visits_user_id_last_visited_at
    ON user_project_visits(user_id, last_visited_at DESC);
