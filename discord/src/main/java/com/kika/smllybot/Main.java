package com.kika.smllybot;

import com.kika.Config;
import com.kika.smllybot.listeners.*;
import com.kika.smllybot.modules.moderation.ban.BanService;
import com.kika.smllybot.modules.moderation.mute.MuteService;
import com.kika.smllybot.modules.moderation.warn.WarnService;
import com.kika.smllybot.modules.ping.PrefixPing;
import com.kika.smllybot.modules.ping.SlashPing;
import com.kika.smllybot.schedule.BanScheduler;
import com.kika.smllybot.schedule.MuteScheduler;
import com.kika.smllybot.schedule.StarsScheduler;
import com.kika.database.sql.DatabaseManager;
import com.kika.database.sql.guild.ban.BanTable;
import com.kika.database.sql.guild.mute.MuteTable;
import com.kika.database.sql.guild.warn.WarnTable;
import com.kika.smllybot.schedule.StatusScheduler;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.JDAInfo;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.EventListener;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.ChunkingFilter;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import net.dv8tion.jda.api.utils.messages.MessageRequest;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

public class Main implements EventListener {

    private static final Logger log = LoggerFactory.getLogger(Main.class);
    public static List<String> PREFIXES;
    public static final String VERSION = "🫵 v0.9.1-beta (WIP)";
    public static final String OWNER = "<@683345722611073059>";

    static void main() throws InterruptedException {
        Config.getInstance().load();

        DatabaseManager.init();
        JdbcTemplate query = DatabaseManager.getQuery();

        StarsScheduler.minusStarsScheduler();

        String token = Config.getInstance().getString("main.token");

        List<?> configPrefixes = Config.getInstance().getList("main.prefix");
        PREFIXES = configPrefixes.stream()
                .map(Object::toString)
                .collect(Collectors.toList());

        // Таблицы модерации
        MuteTable muteTable = new MuteTable(query);
        MuteService muteService = new MuteService(muteTable);

        BanTable banTable = new BanTable(query);
        BanService banService = new BanService(banTable);

        WarnTable warnTable = new WarnTable(query);
        WarnService warnService = new WarnService(warnTable);

        // Передача сервисов в менеджер
        Manager manager = new Manager(
                muteService, muteTable,
                banTable, banService,
                warnTable, warnService
        );

        MemberCachePolicy memberCachePolicy = Config.getInstance().getMemberCachePolicy("jda.cache_policy");

        JDA jda = JDABuilder.createDefault(token)
                // Cache & Intents
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .enableIntents(GatewayIntent.GUILD_MEMBERS)
                .enableIntents(GatewayIntent.GUILD_PRESENCES)
                .setMemberCachePolicy(memberCachePolicy)
                .setChunkingFilter(ChunkingFilter.NONE)
                .enableCache(CacheFlag.ONLINE_STATUS)
                .setActivity(Activity.customStatus("%s".formatted(VERSION)))

                // Listeners
                .addEventListeners(new Main())
                .addEventListeners(new SlashCommandRegister())
                .addEventListeners(new UserBanned())
                .addEventListeners(new FirstJoin())
                .addEventListeners(new NameSave())
                .addEventListeners(new MessageCounter())
                .addEventListeners(new ReactionCounter())
                .addEventListeners(new SelfUnban(banTable))

                // Ping
                .addEventListeners(new PrefixPing(), new SlashPing())

                // Managers
                .addEventListeners(manager)
                .build();

        // Запрет на пинги
        MessageRequest.setDefaultMentions(EnumSet.noneOf(Message.MentionType.class));
        jda.awaitReady();

        MuteScheduler muteScheduler = new MuteScheduler(muteTable, jda);
        BanScheduler banScheduler = new BanScheduler(banTable, jda);
        banScheduler.start();
        muteScheduler.start();


        String statusUrl = Config.getInstance().getString("status.URL");
        if (!statusUrl.equals("https://example.com")) StatusScheduler.start();

        // Регистрация слеш команд
        SlashCommandRegister.registerCommands(jda);
    }

    @Override
    public void onEvent(@NotNull GenericEvent event) {
        if (event instanceof ReadyEvent) {
            var jdaVersion = JDAInfo.VERSION;
            var jdaGithub = JDAInfo.GITHUB;
            var jdaShardTotal = JDA.ShardInfo.SINGLE.getShardTotal();
            var botName = event.getJDA().getSelfUser().getAsTag();
            var botId = event.getJDA().getSelfUser().getId();
            var guildsCount = ((ReadyEvent) event).getGuildTotalCount();
            var userCount = event.getJDA().getUserCache().stream().count();

            log.info("""
                    \nИнформация JDA:
                    🐾 Версия: {}
                    🐾 Гитхаб: {}
                    Информация бота:
                    ℹ️ Префиксы: {}
                    💾 Версия: {}
                    📎 Гитхаб: https://github.com/KiKaaad/smllyBot
                    🌚 Работает на боте: {} | 🆔 ID: {}
                    🔗 Шардов всего (1 шард = 0 - 2.500 серверов): {}
                    🌃 Серверов: {}
                    💀 Пользователей: {}
                    ✅ Успешно запущено
                    """, jdaVersion, jdaGithub, String.join("][", PREFIXES),
                    VERSION, botName, botId, jdaShardTotal, guildsCount, userCount);
        }
    }

}