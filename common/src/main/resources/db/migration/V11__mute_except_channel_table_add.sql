CREATE TABLE IF NOT EXISTS mute_exception (
    guild_id BIGINT PRIMARY KEY REFERENCES guild(id) ON DELETE CASCADE,
    channel  BIGINT[]
);