CREATE TABLE project_daily_notes (
    id UUID NOT NULL,
    project_id UUID NOT NULL,
    note_date DATE NOT NULL,
    what_we_did TEXT NOT NULL DEFAULT '',
    whats_next TEXT NOT NULL DEFAULT '',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_project_daily_notes PRIMARY KEY (id),
    CONSTRAINT fk_project_daily_notes_project_id FOREIGN KEY (project_id) REFERENCES projects(id),
    CONSTRAINT uq_project_daily_notes_project_id_note_date UNIQUE (project_id, note_date)
);
