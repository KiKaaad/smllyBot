package com.kika.smllybot.schedule;

import com.kika.database.sql.guild.guild.GuildTable;
import com.kika.database.sql.guild.guild.MuteType;
import com.kika.database.sql.guild.guild.dto.GuildData;
import com.kika.database.sql.guild.mute.MuteTable;
import com.kika.database.sql.guild.mute.dto.MuteData;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import org.jetbrains.annotations.UnknownNullability;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MuteScheduler {

    private static final Logger log = LoggerFactory.getLogger(MuteScheduler.class);
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final MuteTable muteTable;
    private final JDA jda;

    public MuteScheduler(MuteTable muteTable, JDA jda) {
        this.muteTable = muteTable;
        this.jda = jda;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::checkExpiredMutes, 10, 30, TimeUnit.SECONDS);
    }

    private void checkExpiredMutes() {
        try {
            List<MuteData> expiredMutes = muteTable.getExpiredMutes();

            for (MuteData mute : expiredMutes) {
                Guild guild = jda.getGuildById(mute.getGuildId());
                GuildData guildData = GuildTable.getOrCreateGuild(guild.getIdLong(), guild.getName());
                Role role;
                if (guildData.getMuteRole() != null) role = guild.getRoleById(guildData.getMuteRole());
                else role = null;

                if (guild == null) {
                    muteTable.markAsUnmuted(mute.getDiscordId(), null, mute.getGuildId());
                    break;
                }

                guild.retrieveMemberById(mute.getDiscordId()).queue(
                        member -> processUnmute(guild, member, mute, role),
                        throwable -> {
                            log.warn("🟡 Пользователь помечен размученным, хотя размутить в гильдии его не получилось");
                            muteTable.markAsUnmuted(mute.getDiscordId(), null, mute.getGuildId());
                        }
                );
            }
        } catch (Exception e) {
            log.error("❌ Ошибка при проверке истекших мутов: ", e);
        }
    }

    private void processUnmute(Guild guild, Member member, @UnknownNullability MuteData mute, Role role) {
        if (mute.getMuteType() == MuteType.TIMEOUT) {
            guild.removeTimeout(member)
                    .reason("⏳ Истекло время мута")
                    .queue(
                            success -> muteTable.markAsUnmuted(mute.getId(), null, mute.getGuildId()),
                            error -> muteTable.markAsUnmuted(mute.getId(), null, mute.getGuildId())
                    );
        }
        if (mute.getMuteType() == MuteType.ROLE) {
            guild.removeRoleFromMember(member, role).reason("⏳ Истекло время мута").queue();
            muteTable.markAsUnmuted(mute.getId(), null, mute.getGuildId());
        }
    }
}