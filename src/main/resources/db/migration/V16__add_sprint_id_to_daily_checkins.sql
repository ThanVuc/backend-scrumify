DELETE FROM daily_checkins;

ALTER TABLE daily_checkins
    ADD COLUMN sprint_id UUID NOT NULL;

ALTER TABLE daily_checkins
    ADD CONSTRAINT fk_daily_checkins_sprint_id_sprints
        FOREIGN KEY (sprint_id) REFERENCES sprints(id);

ALTER TABLE daily_checkins
    DROP CONSTRAINT uq_daily_checkins_user_id_checkin_date;

ALTER TABLE daily_checkins
    ADD CONSTRAINT uq_daily_checkins_user_id_sprint_id_checkin_date
        UNIQUE (user_id, sprint_id, checkin_date);

CREATE INDEX idx_daily_checkins_sprint_id ON daily_checkins(sprint_id);
