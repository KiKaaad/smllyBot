package com.kika.database.sql.guild.guild;

import com.kika.database.sql.DatabaseManager;
import com.kika.database.sql.guild.guild.dto.GuildData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Arrays;
import java.util.List;

public class GuildTable {

    private static final Logger log = LoggerFactory.getLogger(GuildTable.class);

    private static final RowMapper<GuildData> GUILD_MAPPER = (rs, rowNum) -> {
        Array arr = rs.getArray("prefix");
        List<String> prefix = arr != null ? Arrays.asList((String[]) arr.getArray()) : List.of();
        Array channel = rs.getArray("channel");
        List<Long> channels = channel != null ? Arrays.asList((Long[]) channel.getArray()) : List.of();

        WarnResult warnResult = WarnResult.valueOf(rs.getString("result"));
        MuteType muteType = MuteType.valueOf(rs.getString("mute_type"));

        return new GuildData(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getBoolean("staging"),
                muteType,
                rs.getLong("mute_role"),
                prefix,
                rs.getInt("warn_limit"),
                rs.getLong("role_id"),
                rs.getBoolean("unsafe_command"),
                rs.getLong("channel_logs"),
                warnResult,
                channels
        );
    };

    public static GuildData getOrCreateGuild(long id, String guildName) {
        JdbcTemplate query = DatabaseManager.getQuery();
        TransactionTemplate tx = DatabaseManager.getTransaction();

        String selectSql = """
                SELECT g.id, g.title, g.staging, g.mute_type, g.mute_role, g.prefix, g.unsafe_command, g.channel_logs,
                       w.warn_limit, w.role_id, w.result, m.channel
                FROM guild g
                LEFT JOIN warn_settings w ON w.guild_id = g.id
                LEFT JOIN mute_exception m ON m.guild_id = g.id
                WHERE id = ?
                """;

        String insertGuild = """
                INSERT INTO guild (id, title) VALUES (?, ?)
                ON CONFLICT (id) DO UPDATE SET id = EXCLUDED.id;
                """;
        String insertWarnSettings = """
                INSERT INTO warn_settings (guild_id) VALUES (?)
                ON CONFLICT (guild_id) DO UPDATE SET guild_id = EXCLUDED.guild_id;
                """;
        String insertExceptionChannels = """
                INSERT INTO mute_exception (guild_id) VALUES (?)
                ON CONFLICT (guild_id) DO UPDATE SET guild_id = EXCLUDED.guild_id;
                """;

        return tx.execute(status -> {
            query.update(insertGuild, id, guildName);
            query.update(insertWarnSettings, id);
            query.update(insertExceptionChannels, id);
            return query.queryForObject(selectSql, GUILD_MAPPER, id);
        });
    }

    public static void editStaging(long guildId, boolean staging) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = "UPDATE guild SET staging = ? WHERE id = ?";

        try {
            query.update(sql, staging, guildId);
        } catch (Exception e) {
            log.error("❌ Возникла ошибка при попытке обновить STAGING", e);
        }
    }

    public static void editUnsafeCommand(long guildId, boolean unsafeCommand) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = "UPDATE guild SET unsafe_command = ? WHERE id = ?";

        try {
            query.update(sql, unsafeCommand, guildId);
        } catch (Exception e) {
            log.error("❌ Возникла ошибка при попытке обновить UNSAFE_COMMAND", e);
        }
    }

    public static void editResultWarn(long guildId, WarnResult warnResult) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = "UPDATE warn_settings SET result = ? WHERE guild_id = ?";

        try {
            query.update(sql, warnResult.getValue(), guildId);
        } catch (DataAccessException e) {
            log.error("Возникла ошибка при попытке изменить результат варнов: ", e);
        }
    }

    public static void editMuteType(long guildId, MuteType muteType) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = "UPDATE guild SET mute_type = ? WHERE id = ?";

        try {
            query.update(sql, muteType.getValue(), guildId);
        } catch (DataAccessException e) {
            log.error("Возникла ошибка при попытке изменить тип мутов: ", e);
        }
    }

    public static void editMuteRole(long guildId, long roleId) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = "UPDATE guild SET mute_role = ? WHERE id = ?";

        try {
            query.update(sql, roleId, guildId);
        } catch (DataAccessException e) {
            log.error("Возникла ошибка при попытке добавить роль для мутов: ", e);
        }
    }

    public static void editPrefix(long guildId, List<String> prefix) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = """
            INSERT INTO guild (id, prefix) VALUES (?, ?)
            ON CONFLICT (id) DO UPDATE SET prefix = EXCLUDED.prefix
            """;

        try {
            query.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setLong(1, guildId);
                ps.setArray(2, con.createArrayOf("text", prefix.toArray(new String[0])));
                return ps;
            });
        } catch (DataAccessException e) {
            log.error("❌ Возникла ошибка при попытке обновить префиксы гильдии {}", guildId, e);
            throw e;
        }
    }

    public static void editMuteException(long guildId, List<Long> channel) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = """
            INSERT INTO mute_exception (guild_id, channel) VALUES (?, ?)
            ON CONFLICT (guild_id) DO UPDATE SET channel = EXCLUDED.channel
            """;

        try {
            query.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setLong(1, guildId);
                ps.setArray(2, con.createArrayOf("bigint", channel.toArray(new Long[0])));
                return ps;
            });
        } catch (DataAccessException e) {
            log.error("❌ Возникла ошибка при попытке обновить каналы-исключения гильдии {}", guildId, e);
            throw e;
        }
    }

    public static void deletePrefix(long guildId) {
        JdbcTemplate query = DatabaseManager.getQuery();
        String sql = "UPDATE guild SET prefix = NULL WHERE id = ?";

        try {
            query.update(sql, guildId);
        } catch (Exception e) {
            log.error("❌ Не удалось сбросить префиксы в гильдии {}", guildId, e);
        }
    }
}
