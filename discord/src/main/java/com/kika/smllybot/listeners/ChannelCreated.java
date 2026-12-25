package com.kika.smllybot.listeners;

import com.kika.database.sql.guild.guild.GuildTable;
import com.kika.database.sql.guild.guild.dto.GuildData;
import com.kika.smllybot.modules.guild.GuildSettings;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.PermissionOverride;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.attribute.IPermissionContainer;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.events.channel.ChannelCreateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.RestAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class ChannelCreated extends ListenerAdapter {

    private static final Logger log = LoggerFactory.getLogger(ChannelCreated.class);

    EnumSet<Permission> deny = EnumSet.of(
            Permission.MESSAGE_SEND,
            Permission.MESSAGE_SEND_IN_THREADS,
            Permission.CREATE_PUBLIC_THREADS,
            Permission.MESSAGE_ADD_REACTION,
            Permission.VOICE_SPEAK
    );

    @Override
    public void onChannelCreate(ChannelCreateEvent event) {
        Guild guild = event.getGuild();
        String guildTitle = guild.getName();
        long guildId = guild.getIdLong();

        GuildData guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

        // Если в бд есть роль
        if (guildData.getMuteRole() != null || guildData.getMuteRole() != 0) {
            Role muteRole = event.getGuild().getRoleById(guildData.getMuteRole());

            // Если в бд есть роль, но она была удалена на сервере
            if (muteRole == null) {
                event.getGuild().createRole().setName("smlly MUTE").queue(
                        role -> {
                            long roleId = role.getIdLong();
                            GuildTable.editMuteRole(guildId, roleId);
                        }
                );
            }

            // Заново получаем данные гильдии
            guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);
            muteRole = event.getGuild().getRoleById(guildData.getMuteRole());

            List<RestAction<PermissionOverride>> actions = new ArrayList<>();


            if (event.getChannel() instanceof IPermissionContainer container) {
                actions.add(container.upsertPermissionOverride(muteRole).deny(deny));
            }

            RestAction.allOf(actions).queue(
                    done -> log.info("✅ Права обновлены в {} каналах", done.size()),
                    error -> log.error("❌ Не удалось обновить права", error)
            );
        }
    }
}
