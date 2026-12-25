package com.kika.smllybot.modules.guild;

import com.kika.database.sql.guild.guild.GuildTable;
import com.kika.database.sql.guild.guild.MuteType;
import com.kika.database.sql.guild.guild.WarnResult;
import com.kika.database.sql.guild.guild.dto.GuildData;
import com.kika.smllybot.annotations.ButtonPrefix;
import com.kika.smllybot.annotations.EntitySelectPrefix;
import com.kika.smllybot.annotations.ModalPrefix;
import com.kika.smllybot.annotations.StringSelectPrefix;
import com.kika.smllybot.modules.guild.ui.GuildSettingsUI;
import com.kika.smllybot.other.BaseCmd;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.PermissionOverride;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.attribute.IPermissionContainer;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.EntitySelectInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.modals.Modal;
import net.dv8tion.jda.api.requests.RestAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class GuildSettings extends BaseCmd {

    public GuildSettings() {
        super(Set.of("настройки гильдия", "настройки гильдии"));
    }

    private static final Logger log = LoggerFactory.getLogger(GuildSettings.class);

    @Override
    public void execute(MessageReceivedEvent event, String raw, String args) {
        if (!event.isFromGuild()) return;
        String guildTitle = event.getGuild().getName();
        long guildId = event.getGuild().getIdLong();

        long authorId = event.getMember().getIdLong();

        GuildData guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

        Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
        event.getChannel().sendMessageComponents(response).useComponentsV2(true).queue();
    }

    @ButtonPrefix("guild_settings")
    public void onButtonInteraction(ButtonInteractionEvent event, String[] parts) {
        long authorId = event.getUser().getIdLong();
        String guildTitle = event.getGuild().getName();
        long guildId = event.getGuild().getIdLong();

        GuildData guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

        if (parts[1].equals("role")) {
            GuildTable.editMuteType(guildId, MuteType.TIMEOUT);

            guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

            Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());

            event.editComponents(response).useComponentsV2(true).queue();
        } else if (parts[1].equals("timeout")) {
            GuildTable.editMuteType(guildId, MuteType.ROLE);

            if (guildData.getMuteRole() == null || guildData.getMuteRole() == 0) {
                event.getGuild().createRole().setName("smlly MUTE").queue(
                        role -> {
                            Guild guild = event.getGuild();
                            long roleId = role.getIdLong();
                            Role muteRole = guild.getRoleById(roleId);
                            GuildTable.editMuteRole(guildId, roleId);

                            EnumSet<Permission> deny = EnumSet.of(
                                    Permission.MESSAGE_SEND,
                                    Permission.MESSAGE_SEND_IN_THREADS,
                                    Permission.CREATE_PUBLIC_THREADS,
                                    Permission.MESSAGE_ADD_REACTION,
                                    Permission.VOICE_SPEAK
                            );

                            List<RestAction<PermissionOverride>> actions = new ArrayList<>();

                            for (GuildChannel channel : guild.getChannels()) {
                                if (channel instanceof IPermissionContainer container) {
                                    actions.add(container.upsertPermissionOverride(muteRole).deny(deny));
                                }
                            }

                            RestAction.allOf(actions).queue(
                                    done -> log.info("✅ Права обновлены в {} каналах", done.size()),
                                    error -> log.error("❌ Не удалось обновить права", error)
                            );
                        }
                );
            }

            guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);
            Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());

            event.editComponents(response).useComponentsV2(true).queue();
        }

        if (parts[1].equals("remove_prefixes")) {
            GuildTable.deletePrefix(guildId);

            guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);
            Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());

            event.editComponents(response).useComponentsV2(true).queue();
        }
        // ВКЛ / ВЫКЛ: Небезопасные команды
        if (parts[1].equals("unsafe_command")) {
            if (parts[2].equals("on")) GuildTable.editUnsafeCommand(guildId, false);
            else if (parts[2].equals("off")) GuildTable.editUnsafeCommand(guildId, true);

            guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

            Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
            event.editComponents(response).useComponentsV2(true).queue();
        }
        // ВКЛ / ВЫКЛ: Режим раннего доступа
        if (parts[1].equals("staging")) {
            if (parts[2].equals("on")) GuildTable.editStaging(guildId, false);
            else if (parts[2].equals("off")) GuildTable.editStaging(guildId, true);

            guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

            Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
            event.editComponents(response).useComponentsV2(true).queue();
        }
        if (parts[1].equals("warn")) {
            Modal modal = GuildSettingsUI.buildWarnModal();

            event.replyModal(modal).queue();
        }
        if (parts[1].equals("value")) {
            guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

            Modal modal = GuildSettingsUI.buildPrefixModal(guildData);

            event.replyModal(modal).queue();
        }
    }

    @StringSelectPrefix("warn_result_select")
    public void onStringSelectInteraction(StringSelectInteractionEvent event, String[] parts) {
        long authorId = event.getUser().getIdLong();
        String guildTitle = event.getGuild().getName();
        long guildId = event.getGuild().getIdLong();

        GuildData guildData;

        Container response;

        switch (event.getValues().getFirst().toLowerCase()) {
            case "ban" -> {
                GuildTable.editResultWarn(guildId, WarnResult.BAN);

                guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

                response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
                response(event, response);
            }
            case "mute" -> {
                GuildTable.editResultWarn(guildId, WarnResult.MUTE);

                guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

                response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
                response(event, response);
            }
            case "kick" -> {
                GuildTable.editResultWarn(guildId, WarnResult.KICK);

                guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

                response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
                response(event, response);
            }
            case "role" -> {
                GuildTable.editResultWarn(guildId, WarnResult.ROLE);

                guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

                response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
                response(event, response);
            }
            case "empty" -> {
                GuildTable.editResultWarn(guildId, WarnResult.EMPTY);

                guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

                response = GuildSettingsUI.build(authorId, guildData, event.getGuild());
                response(event, response);
            }
        }
    }

    @ModalPrefix("custom_prefix")
    public void onModal(ModalInteractionEvent event, String[] parts) {
        long authorId = event.getUser().getIdLong();
        String guildTitle = event.getGuild().getName();
        long guildId = event.getGuild().getIdLong();

        if (event.getValue("prefixes") == null && event.getValue("prefixes").getAsString().isBlank()) {
            GuildTable.deletePrefix(guildId);
        } else {
            String prefixes = event.getValue("prefixes").getAsString();
            List<String> splitPrefixes = Arrays.stream(prefixes.split(","))
                    .map(String::strip)
                    .distinct()
                    .toList();

            GuildTable.editPrefix(guildId, splitPrefixes);
        }

        GuildData guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

        Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());

        event.editComponents(response).useComponentsV2(true).queue();
    }

    @EntitySelectPrefix("role_exception")
    public void onEntitySelectInteraction(EntitySelectInteractionEvent event, String[] args) {
        Guild guild = event.getGuild();
        long guildId = event.getGuild().getIdLong();
        String guildTitle = event.getGuild().getName();
        long authorId = event.getUser().getIdLong();

        GuildData guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

        Role muteRole = guild.getRoleById(guildData.getMuteRole());

        List<Long> exceptionChannelOld = guildData.getMuteExceptionChannel();

        List<Long> exceptionChannel = event.getInteraction().getMentions().getChannels().stream()
                .map(GuildChannel::getIdLong)
                .toList();

        List<Long> diffExceptionChannel = exceptionChannelOld.stream()
                .filter(it -> !exceptionChannel.contains(it))
                .toList();

        GuildTable.editMuteException(guildId, exceptionChannel);

        guildData = GuildTable.getOrCreateGuild(guildId, guildTitle);

        List<GuildChannel> guildChannels = guildData.getMuteExceptionChannel().stream()
                .filter(it -> guild.getGuildChannelById(it) != null)
                .map(guild::getGuildChannelById)
                .toList();

        EnumSet<Permission> deny = EnumSet.of(
                Permission.MESSAGE_SEND,
                Permission.MESSAGE_SEND_IN_THREADS,
                Permission.CREATE_PUBLIC_THREADS,
                Permission.MESSAGE_ADD_REACTION,
                Permission.VOICE_SPEAK
        );

        List<RestAction<PermissionOverride>> permsOverride = new ArrayList<>();

        if (!diffExceptionChannel.isEmpty()) {
            for (GuildChannel channel : diffExceptionChannel.stream().map(guild::getGuildChannelById).toList()) {
                if (channel instanceof IPermissionContainer container) {
                    permsOverride.add(container.upsertPermissionOverride(muteRole).deny(deny));
                }
            }
        }

        List<RestAction<Void>> actions = new ArrayList<>();

        for (GuildChannel channel : guildChannels) {
            if (channel instanceof IPermissionContainer container) {
                var override = container.getPermissionOverride(muteRole);
                if (override != null) actions.add(override.delete());
            }
        }

        if (!permsOverride.isEmpty()) {
            RestAction.allOf(permsOverride).queue(
                    done -> log.info("✅ Права переопределены под мут в {} каналах", done.size()),
                    error -> log.error("❌ Не удалось переопределить права под мут", error)
            );
        }

        if (!actions.isEmpty()) {
            RestAction.allOf(actions).queue(
                    done -> log.info("✅ Права роли мута очищены в {} каналах", done.size()),
                    error -> log.error("❌ Не удалось очистить права роли мута", error)
            );
        }

        Container response = GuildSettingsUI.build(authorId, guildData, event.getGuild());

        event.editComponents(response).useComponentsV2(true).queue();
    }

    private void response(StringSelectInteractionEvent event, Container response) {
        event.editComponents(response).useComponentsV2(true).queue();
    }
}