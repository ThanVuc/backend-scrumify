CREATE TABLE sprint_retrospectives (
    id UUID NOT NULL,
    project_id UUID NOT NULL,
    sprint_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'COLLECTING',
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_sprint_retrospectives PRIMARY KEY (id),
    CONSTRAINT fk_sprint_retrospectives_project_id_projects FOREIGN KEY (project_id) REFERENCES projects(id),
    CONSTRAINT fk_sprint_retrospectives_sprint_id_sprints FOREIGN KEY (sprint_id) REFERENCES sprints(id),
    CONSTRAINT uq_sprint_retrospectives_sprint_id UNIQUE (sprint_id),
    CONSTRAINT chk_sprint_retrospectives_status CHECK (status IN ('COLLECTING', 'COMPLETED'))
);
CREATE INDEX idx_sprint_retrospectives_project_id ON sprint_retrospectives(project_id);

CREATE TABLE retrospective_submissions (
    id UUID NOT NULL,
    retrospective_id UUID NOT NULL,
    user_id UUID NOT NULL,
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_retrospective_submissions PRIMARY KEY (id),
    CONSTRAINT fk_retrospective_submissions_retro_id FOREIGN KEY (retrospective_id) REFERENCES sprint_retrospectives(id),
    CONSTRAINT fk_retrospective_submissions_user_id_users FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_retrospective_submissions_retro_id_user_id UNIQUE (retrospective_id, user_id)
);

CREATE TABLE retrospective_items (
    id UUID NOT NULL,
    retrospective_id UUID NOT NULL,
    category VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    is_dismissed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_retrospective_items PRIMARY KEY (id),
    CONSTRAINT fk_retrospective_items_retro_id FOREIGN KEY (retrospective_id) REFERENCES sprint_retrospectives(id),
    CONSTRAINT chk_retrospective_items_category CHECK (category IN ('WENT_WELL', 'NEEDS_IMPROVEMENT'))
);
CREATE INDEX idx_retrospective_items_retro_id ON retrospective_items(retrospective_id);

CREATE TABLE retrospective_action_items (
    id UUID NOT NULL,
    retrospective_id UUID NOT NULL,
    improvement_item_id UUID NOT NULL,
    title VARCHAR(256) NOT NULL,
    description TEXT,
    assignee_id UUID NOT NULL,
    due_date DATE,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_retrospective_action_items PRIMARY KEY (id),
    CONSTRAINT fk_retro_action_items_retro_id FOREIGN KEY (retrospective_id) REFERENCES sprint_retrospectives(id),
    CONSTRAINT fk_retro_action_items_improvement_item_id FOREIGN KEY (improvement_item_id) REFERENCES retrospective_items(id),
    CONSTRAINT fk_retro_action_items_assignee_id_users FOREIGN KEY (assignee_id) REFERENCES users(id),
    CONSTRAINT chk_retro_action_items_status CHECK (status IN ('OPEN', 'DONE'))
);
CREATE INDEX idx_retro_action_items_retro_id_status ON retrospective_action_items(retrospective_id, status);
CREATE INDEX idx_retro_action_items_improvement_item_id ON retrospective_action_items(improvement_item_id);
