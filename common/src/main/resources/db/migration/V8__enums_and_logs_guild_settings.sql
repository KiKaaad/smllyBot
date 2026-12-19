CREATE TABLE warn_settings (
    guild_id        BIGINT PRIMARY KEY REFERENCES guild(id) ON DELETE CASCADE,
    role_id         BIGINT,
    warn_limit      INT NOT NULL DEFAULT 3,
    punish_duration INTERVAL,
    reason          VARCHAR(255),
    result          TEXT NOT NULL DEFAULT 'KICK'
);

ALTER TABLE guild
    DROP COLUMN warn_limit,
    DROP COLUMN warn_role;