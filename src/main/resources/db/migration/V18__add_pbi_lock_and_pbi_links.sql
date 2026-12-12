ALTER TABLE pbis
    ADD COLUMN locked_at TIMESTAMPTZ;

CREATE TABLE pbi_links (
    id UUID NOT NULL,
    source_pbi_id UUID NOT NULL,
    target_pbi_id UUID NOT NULL,
    created_by UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_pbi_links PRIMARY KEY (id),
    CONSTRAINT fk_pbi_links_source_pbi_id_pbis FOREIGN KEY (source_pbi_id) REFERENCES pbis(id),
    CONSTRAINT fk_pbi_links_target_pbi_id_pbis FOREIGN KEY (target_pbi_id) REFERENCES pbis(id),
    CONSTRAINT fk_pbi_links_created_by_users FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT chk_pbi_links_no_self_link CHECK (source_pbi_id <> target_pbi_id),
    CONSTRAINT uq_pbi_links_source_target UNIQUE (source_pbi_id, target_pbi_id)
);
CREATE INDEX idx_pbi_links_source_pbi_id ON pbi_links(source_pbi_id);
CREATE INDEX idx_pbi_links_target_pbi_id ON pbi_links(target_pbi_id);
