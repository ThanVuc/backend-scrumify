CREATE TABLE daily_checkins (
    id UUID NOT NULL,
    user_id UUID NOT NULL,
    checkin_date DATE NOT NULL,
    target_date DATE NOT NULL,
    status VARCHAR(32) NOT NULL,
    no_worklog_reason VARCHAR(32),
    custom_reason TEXT,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_daily_checkins PRIMARY KEY (id),
    CONSTRAINT fk_daily_checkins_user_id_users FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_daily_checkins_user_id_checkin_date UNIQUE (user_id, checkin_date),
    CONSTRAINT chk_daily_checkins_status CHECK (status IN ('LOGGED', 'NO_WORKLOG_REASON', 'ACKNOWLEDGED')),
    CONSTRAINT chk_daily_checkins_no_worklog_reason CHECK (
        no_worklog_reason IS NULL OR no_worklog_reason IN ('DAY_OFF', 'MEETINGS', 'BLOCKED', 'NO_PROGRESS', 'OTHER')
    ),
    CONSTRAINT chk_daily_checkins_reason_status CHECK (
        (status = 'NO_WORKLOG_REASON' AND no_worklog_reason IS NOT NULL)
        OR (status IN ('LOGGED', 'ACKNOWLEDGED') AND no_worklog_reason IS NULL)
    ),
    CONSTRAINT chk_daily_checkins_custom_reason CHECK (
        (no_worklog_reason = 'OTHER' AND custom_reason IS NOT NULL AND length(trim(custom_reason)) > 0)
        OR (no_worklog_reason IS DISTINCT FROM 'OTHER')
    )
);
CREATE INDEX idx_daily_checkins_user_id ON daily_checkins(user_id);
CREATE INDEX idx_worklogs_assignee_id_log_date ON worklogs(assignee_id, log_date);
