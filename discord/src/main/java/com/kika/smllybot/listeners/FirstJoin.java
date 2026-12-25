package com.kika.smllybot.listeners;

import com.kika.database.sql.guild.guild.GuildTable;
import com.kika.database.sql.guild.guild.dto.GuildData;
import com.kika.smllybot.listeners.ui.FirstJoinUI;
import com.kika.smllybot.modules.guild.ui.GuildSettingsUI;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class FirstJoin extends ListenerAdapter {

    @Override
    public void onGuildJoin(GuildJoinEvent event) {
        String avatar = event.getJDA().getSelfUser().getEffectiveAvatarUrl();
        long author = event.getGuild().getOwnerIdLong();

        Container response = FirstJoinUI.defaultHelp(avatar, author);

        event.getGuild().getDefaultChannel().asStandardGuildMessageChannel()
                .sendMessageComponents(response)
                .useComponentsV2(true)
                .queue();
    }

    @Override
    public void onButtonInteraction(ButtonInteractionEvent event) {
        String[] component = event.getComponentId().split(":");
        long author = event.getMember().getIdLong();
        if (component.length < 2) return;

        if (component[0].equals("first_settings")) {
            if (Long.parseLong(component[1]) != author) {
                event.reply("\\❌ **УПС!** Это не ваша кнопочка. Не трогайте ее... Пожалуйста")
                        .setEphemeral(true)
                        .queue();

                return;
            }
            long guildId = event.getGuild().getIdLong();
            Guild guild = event.getGuild();
            GuildData guildData = GuildTable.getOrCreateGuild(guildId, guild.getName());

            var response = GuildSettingsUI.build(author, guildData, guild);
            event.editComponents(response).useComponentsV2(true).queue();
        }
    }
}
