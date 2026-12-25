package com.kika.smllybot;

import com.kika.smllybot.annotations.*;
import com.kika.database.sql.guild.ban.BanTable;
import com.kika.database.sql.guild.guild.GuildTable;
import com.kika.database.sql.guild.guild.dto.GuildData;
import com.kika.database.sql.guild.mute.MuteTable;
import com.kika.database.sql.guild.warn.WarnTable;
import com.kika.smllybot.modules.economy.Bag;
import com.kika.smllybot.modules.economy.Dice;
import com.kika.smllybot.modules.economy.Farm;
import com.kika.smllybot.modules.fun.Infa;
import com.kika.smllybot.modules.fun.YesOrNo;
import com.kika.smllybot.modules.fun.soft.*;
import com.kika.smllybot.modules.guild.*;
import com.kika.smllybot.modules.helper.Changelog;
import com.kika.smllybot.modules.helper.GlobalHelp;
import com.kika.smllybot.modules.moderation.ban.Ban;
import com.kika.smllybot.modules.moderation.ban.BanList;
import com.kika.smllybot.modules.moderation.ban.BanService;
import com.kika.smllybot.modules.moderation.ban.Unban;
import com.kika.smllybot.modules.moderation.mute.Mute;
import com.kika.smllybot.modules.moderation.mute.MuteList;
import com.kika.smllybot.modules.moderation.mute.MuteService;
import com.kika.smllybot.modules.moderation.mute.Unmute;
import com.kika.smllybot.modules.moderation.mypunishments.MyBans;
import com.kika.smllybot.modules.moderation.mypunishments.MyMutes;
import com.kika.smllybot.modules.moderation.warn.UnWarns;
import com.kika.smllybot.modules.moderation.warn.Warn;
import com.kika.smllybot.modules.moderation.warn.WarnService;
import com.kika.smllybot.modules.privacy.Privacy;
import com.kika.smllybot.modules.privacy.PrivacyInteraction;
import com.kika.smllybot.modules.statistic.StatisticBot;
import com.kika.smllybot.modules.testing.TestErrors;
import com.kika.smllybot.modules.tops.Global.GlobalTop;
import com.kika.smllybot.modules.user.Global.GlobalProfile;
import com.kika.smllybot.modules.user.Global.Motto;
import com.kika.smllybot.modules.user.Global.ui.GlobalProfileModal;
import com.kika.smllybot.modules.user.Global.ui.GlobalProfilePrivate;
import com.kika.smllybot.modules.user.Local.AboutMe;
import com.kika.smllybot.modules.user.Local.Citizenship;
import com.kika.smllybot.modules.user.Local.Profile;
import com.kika.smllybot.modules.user.Local.ui.ProfileModal;
import com.kika.smllybot.other.BaseCmd;
import com.kika.smllybot.utils.*;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.UserContextInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.EntitySelectInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Manager extends ListenerAdapter {

    private static final Logger log = LoggerFactory.getLogger(Manager.class);

    private final Map<String, BaseCmd> commands = new HashMap<>();
    private final Map<String, BaseCmd> unsafeCommands = new HashMap<>();
    private final Map<String, RegisteredButton> button = new HashMap<>();
    private final Map<String, RegisteredModal> modal = new HashMap<>();
    private final Map<String, RegisteredStringSelect> stringSelect = new HashMap<>();
    private final Map<String, RegisteredEntitySelect> entitySelect = new HashMap<>();

    public Manager(MuteService muteService, MuteTable muteTable,
                   BanTable banTable, BanService banService,
                   WarnTable warnTable, WarnService warnService
    ) {
        // Экономика
        reg(new GlobalTop());
        reg(new Farm());
        reg(new Bag());
        reg(new Dice());
        log.info("✅ Модуль экономики загружен");

        // Статистика
        reg(new StatisticBot());
        reg(new GuildInfo());
        log.info("✅ Модуль статистики загружен");

        // Анкета (глобальная анкета)
        reg(new GlobalProfile());
        reg(new GlobalProfileModal());
        reg(new Motto());
        reg(new GlobalProfilePrivate());
        log.info("✅ Модуль глобальных профилей загружен");

        // Профиль (локальная анкета)
        reg(new Profile());
        reg(new ProfileModal());
        reg(new AboutMe());
        reg(new Citizenship());
        log.info("✅ Модуль локальных профилей загружен");

        // Модерация
        reg(new Mute(muteService), new Unmute(muteService), new MuteList(muteTable));
        reg(new Ban(banService), new Unban(banService), new BanList(banTable));
        reg(new Warn(warnService), new UnWarns(warnService));

        reg(new MyBans(banTable), new MyMutes(muteTable));
        log.info("✅ Модуль модерации загружен");

        // Настройки гильдии
        reg(new GuildPrefix(), new GuildPrefixDelete());
        reg(new Staging());
        reg(new GuildSettings());

        // Интерактивные команды
        reg(new Hug(), new Bite(), new Burn(), new Cuddle(), new Five(), new Fuck(), new Five(), new Fuckin(),
                new Furryfication(), new GigaHit(), new Hit(), new Hold(), new Kick(), new Kill(), new Kiss(),
                new Lick(), new Pat(), new Press(), new Shoot(), new Slap(), new SlapBack(), new Spank(),
                new Tickle(), new Tie(), new Suck(), new Inseminate());
        reg(new Infa(), new YesOrNo());
        log.info("✅ Интерактивные команды загружены");

        // Другое
        reg(new TestErrors());
        reg(new GlobalHelp());
        reg(new Changelog());
        reg(new Privacy());
        reg(new PrivacyInteraction());
    }

    private void reg(BaseCmd... cmds) {
        for (BaseCmd cmd : cmds) {
            boolean unsafe = cmd.getClass().isAnnotationPresent(UnsafeCommand.class);

            // Регистрация команд
            for (String alias : cmd.getAliases()) {
                if (unsafe) unsafeCommands.put(alias.toLowerCase(), cmd);
                else commands.put(alias.toLowerCase(), cmd);
            }

            // Регистрация кнопочек
            for (Method method : cmd.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(ButtonPrefix.class)) {
                    ButtonPrefix annotation = method.getAnnotation(ButtonPrefix.class);
                    String prefix = annotation.value().toLowerCase();
                    log.info("📌 Зарегистрирована кнопка '{}' -> Метод: {} (параметров: {})",
                            prefix, method.toGenericString(), method.getParameterCount());
                    method.setAccessible(true);

                    button.put(prefix, new RegisteredButton(cmd, method));
                }
            }
            // Регистрация модальных окон
            for (Method method : cmd.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(ModalPrefix.class)) {
                    ModalPrefix annotation = method.getAnnotation(ModalPrefix.class);
                    String prefix = annotation.value().toLowerCase();
                    log.info("📌 Получен префикс модального окна: {}", prefix);
                    method.setAccessible(true);

                    modal.put(prefix, new RegisteredModal(cmd, method));
                }
            }

            for (Method method : cmd.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(EntitySelectPrefix.class)) {
                    EntitySelectPrefix annotation = method.getAnnotation(EntitySelectPrefix.class);
                    String prefix = annotation.value().toLowerCase();
                    log.info("📌 Получен префикс энтити-селектора окна: {}", prefix);
                    method.setAccessible(true);

                    entitySelect.put(prefix, new RegisteredEntitySelect(cmd, method));
                }
            }

            for (Method method : cmd.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(StringSelectPrefix.class)) {
                    StringSelectPrefix annotation = method.getAnnotation(StringSelectPrefix.class);
                    String prefix = annotation.value().toLowerCase();
                    log.info("📌 Получен префикс текстового селектора окна: {}", prefix);
                    method.setAccessible(true);

                    stringSelect.put(prefix, new RegisteredStringSelect(cmd, method));
                }
            }
        }
        log.info("👋 Небезопасных команд (примерно): {} | {}", unsafeCommands.size() / 2, commands.size() / 2);
    }

    @Override
    public void onButtonInteraction(ButtonInteractionEvent event) {
        String[] parts = event.getComponentId().split(":");
        if (!Interaction.checkOwner(event, parts)) return;
        if (parts.length == 0) return;

        String prefix = parts[0].toLowerCase();

        log.debug("🪛 Raw button id: {} | Ожидаемый префикс: {}", event.getComponentId(), prefix);
        log.debug("🪛 Доступные кнопки в памяти: {}", button.keySet());

        RegisteredButton handler = button.get(prefix);

        if (handler != null) {
            handler.invoke(event, parts);
        }
    }

    @Override
    public void onModalInteraction(ModalInteractionEvent event) {
        String[] parts = event.getModalId().split(":");

        if (parts.length == 0) return;

        String prefix = parts[0].toLowerCase();

        RegisteredModal handler = modal.get(prefix);

        if (handler != null) {
            handler.invoke(event, parts);
        }
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        long botId = event.getJDA().getSelfUser().getIdLong();

        List<String> prefixes;
        GuildData guildData;

        if (event.isFromGuild()) {
            guildData = GuildTable.getOrCreateGuild(
                    event.getGuild().getIdLong(), event.getGuild().getName()
            );

            if (guildData == null) {
                event.getMessage().replyComponents(
                        Container.of(
                                TextDisplay.of("# \\❌ ОЙ! Что-то КРАЙНЕ сильно пошло не так во время работы бота"),
                                TextDisplay.of("Напишите на сервер поддержки, если проблема повторится или отправьте отчет об ошибке OwO"),
                                ActionRow.of(
                                        Button.link("https://discord.gg/3JSz5fEeee", "🛟 Сервер поддержки"),
                                        Button.primary("id:undefined:author", "📤 Отправить отчет об ошибке").withDisabled(true)
                                )
                        )
                ).useComponentsV2(true).delay(15, TimeUnit.SECONDS).flatMap(Message::delete).queue();
            }

            List<String> guildPrefixes = guildData.getPrefix();
            List<String> base = (guildPrefixes == null || guildPrefixes.isEmpty())
                    ? Main.PREFIXES
                    : guildPrefixes;

            prefixes = Stream.concat(Stream.of("<@" + botId + ">"), base.stream())
                    .distinct()
                    .collect(Collectors.toList());
            prefixes.sort(Comparator.comparingInt(String::length).reversed());
        } else {
            prefixes = Main.PREFIXES;
        }

        String command = event.getMessage().getContentRaw();

        ParsedCommand commandBody = PrefixUtil.parse(command, prefixes);
        if (commandBody == null) return;

        CmdInfo cmdInfo;

        if (commandBody.emptyPrefix() && event.isFromGuild()) {
            guildData = GuildTable.getOrCreateGuild(event.getGuild().getIdLong(), event.getGuild().getName());
            cmdInfo = CmdSearch.search(commandBody, commands, unsafeCommands, guildData.getUnsafeCommand());
            System.out.println(cmdInfo);
        } else cmdInfo = CmdSearch.search(commandBody, commands, unsafeCommands, false);

        if (cmdInfo.getCmd() != null) {
            String arg = commandBody.command().substring(cmdInfo.getSearchCommand().length()).stripLeading().trim();
            cmdInfo.getCmd().execute(event, command, arg);
        }
    }

    @Override
    public void onSlashCommandInteraction(@NonNull SlashCommandInteractionEvent event) {
        BaseCmd cmd;

        if (event.getSubcommandName() != null) {
            cmd = commands.get(event.getName().toLowerCase() + " " + event.getSubcommandName());
        } else cmd = commands.get(event.getName().toLowerCase());

        cmd.onSlashCommandInteraction(event);
    }

    @Override
    public void onUserContextInteraction(UserContextInteractionEvent event) {
        BaseCmd cmd = commands.get(event.getName().toLowerCase());
        cmd.onUserContextInteraction(event);
    }

    @Override
    public void onStringSelectInteraction(StringSelectInteractionEvent event) {
        String[] parts = event.getComponentId().split(":");
        if (!Interaction.checkOwner(event, parts)) return;
        if (parts.length == 0) return;

        String prefix = parts[0].toLowerCase();

        RegisteredStringSelect handler = stringSelect.get(prefix);

        if (handler != null) {
            handler.invoke(event, parts);
        }
    }

    @Override
    public void onEntitySelectInteraction(EntitySelectInteractionEvent event) {
        String[] parts = event.getComponentId().split(":");
        if (!Interaction.checkOwner(event, parts)) return;
        if (parts.length == 0) return;

        String prefix = parts[0].toLowerCase();

        RegisteredEntitySelect handler = entitySelect.get(prefix);

        if (handler != null) {
            handler.invoke(event, parts);
        }
    }
}