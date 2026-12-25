package com.kika.database.sql.guild.ban;

import com.kika.database.sql.DatabaseManager;
import com.kika.database.sql.guild.ban.dto.BanCreateData;
import com.kika.database.sql.guild.ban.dto.BanData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class BanTable {

    private static final Logger log = LoggerFactory.getLogger(BanTable.class);

    private static final RowMapper<BanData> BAN_MAPPER = DataClassRowMapper.newInstance(BanData.class);

    private final JdbcTemplate query;

    public BanTable(JdbcTemplate query) {
        this.query = query;
    }

    public void createBan(BanCreateData data) {
        String sql = """
                INSERT INTO ban (guild_id, discord_id, by_discord_id, reason, until)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (guild_id, discord_id) WHERE active = true
                DO UPDATE SET
                by_discord_id = EXCLUDED.by_discord_id,
                reason        = EXCLUDED.reason,
                until         = EXCLUDED.until,
                created_at    = NOW();
                """;

        try {
            query.update(
                    sql,
                    data.getGuildId(),
                    data.getDiscordId(),
                    data.getByDiscordId(),
                    data.getReason(),
                    data.getUntil()
            );
        } catch (Exception e) {
            log.error("❌ Возникла ошибка при попытке забанить пользователя", e);
        }
    }

    public BanData getBan(long guildId, long discordId) {
        String sql = """
                SELECT * FROM ban
                WHERE active = true
                  AND guild_id = ?
                  AND discord_id = ?
                """;

        return DatabaseManager.getQuery().queryForObject(sql, BAN_MAPPER, guildId, discordId);
    }

    public List<BanData> getExpiredBans() {
        String sql = """
            SELECT * FROM ban
            WHERE active = true
              AND until IS NOT NULL
              AND until <= NOW();
            """;

        return DatabaseManager.getQuery().query(sql, BAN_MAPPER);
    }

    public List<BanData> getBanList(long guildId) {
        String sql = """
                SELECT * FROM ban
                WHERE guild_id = ?
                """;

        return query.query(sql, BAN_MAPPER, guildId);
    }

    public List<BanData> getMemberBans(long discordId) {
        String sql = """
                SELECT * FROM ban
                WHERE discord_id = ?
                """;

        return query.query(sql, BAN_MAPPER, discordId);
    }

    public void markAsUnbanned(long discordId, Long removedByDiscordId, long guildId) {
        String sql = """
            UPDATE ban
            SET active = false,
                removed_at = NOW(),
                removed_by = ?
            WHERE discord_id = ? and active = true and guild_id = ?;
            """;

        try {
            query.update(sql, removedByDiscordId, discordId, guildId);
        } catch (Exception e) {
            log.error("Возникла ошибка при попытке разбанить пользователя", e);
        }
    }

}
