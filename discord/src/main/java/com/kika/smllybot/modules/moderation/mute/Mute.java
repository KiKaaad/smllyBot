package com.kika.smllybot.modules.moderation.mute;

import com.kika.database.sql.guild.guild.GuildTable;
import com.kika.database.sql.guild.guild.MuteType;
import com.kika.database.sql.guild.guild.dto.GuildData;
import com.kika.smllybot.annotations.UnsafeCommand;
import com.kika.smllybot.handler.ErrorThrow;
import com.kika.smllybot.modules.moderation.TargetUser;
import com.kika.smllybot.modules.moderation.Typification;
import com.kika.smllybot.other.BaseCmd;
import com.kika.smllybot.utils.CmdResponse;
import com.kika.smllybot.utils.Responser;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@UnsafeCommand
public class Mute extends BaseCmd {

    private static final Logger log = LoggerFactory.getLogger(Mute.class);

    private final MuteService muteService;

    public Mute(MuteService muteService) {
        super(Set.of("мут", "мьют", "mute"));
        this.muteService = muteService;
    }

    @Override
    public void execute(MessageReceivedEvent event, String raw, String args) {
        if (!event.isFromGuild()) return;
        GuildData guildData = GuildTable.getOrCreateGuild(event.getGuild().getIdLong(), event.getGuild().getName());
        if (!guildData.getStaging()) {
            Responser.sendTo15(event, ErrorThrow.onlyOnStaging());
            return;
        }

        Guild guild = event.getGuild();
        Member moderator = event.getMember();

        // Проверка прав модератора и бота
        if (moderator == null || !moderator.hasPermission(Permission.MODERATE_MEMBERS)) {
            Responser.sendTo15(event, ErrorThrow.noAccessPermission(Permission.MODERATE_MEMBERS));
            return;
        }

        if (!guild.getSelfMember().hasPermission(Permission.MODERATE_MEMBERS)) {
            Responser.sendTo15(event, ErrorThrow.noAccessPermission(Permission.MODERATE_MEMBERS));
            return;
        }

        Typification typification = new Typification();
        TargetUser targetUser = typification.find(event, args);

        if (guildData.getMuteType() == MuteType.ROLE) {
            CmdResponse response = muteService.role(guild, guildData, moderator, targetUser);

            event.getChannel().sendMessageComponents(response.containers()).useComponentsV2(true).queue();
            return;
        }

        muteService.timeout(event.getGuild(), moderator, targetUser)
                .thenAccept(response -> {
                    event.getChannel().sendMessageComponents(response.containers()).useComponentsV2(true).queue(
                            hook -> {
                                if (response.isError()) hook.delete().queueAfter(15, TimeUnit.SECONDS);
                            });
                });
    }

    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        if (event.getName().equals("мут")) {
            Member moderator = event.getMember();

            UserSnowflake user = event.getOptionsByName("юзер").getFirst().getAsUser();
            Long duration = event.getOptionsByName("время").getFirst().getAsLong();
            String unit = event.getOptionsByName("интервал").getFirst().getAsString();
            String reason = null;
            if (!event.getOptionsByName("причина").isEmpty()) reason = event.getOptionsByName("причина").getFirst().getAsString();

            TargetUser targetUser = new TargetUser(user, duration, unit, reason);

            GuildData guildData = GuildTable.getOrCreateGuild(event.getGuild().getIdLong(), event.getGuild().getName());
            Guild guild = event.getGuild();

            if (guildData.getMuteType() == MuteType.ROLE) {
                CmdResponse response = muteService.role(guild, guildData, moderator, targetUser);

                event.getChannel().sendMessageComponents(response.containers()).useComponentsV2(true).queue();
                return;
            }

            muteService.timeout(event.getGuild(), moderator, targetUser)
                    .thenAccept(response -> event.getHook()
                            .sendMessageComponents(response.containers())
                            .useComponentsV2(true)
                            .queue(hook -> {
                                if (response.isError()) hook.delete().queueAfter(15, TimeUnit.SECONDS);
                            }));
        }
    }

}
