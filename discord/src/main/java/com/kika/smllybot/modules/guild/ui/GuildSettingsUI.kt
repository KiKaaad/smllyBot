package com.kika.smllybot.modules.guild.ui

import com.kika.database.sql.guild.guild.MuteType
import com.kika.database.sql.guild.guild.WarnResult
import com.kika.database.sql.guild.guild.dto.GuildData
import net.dv8tion.jda.api.components.actionrow.ActionRow
import net.dv8tion.jda.api.components.buttons.Button
import net.dv8tion.jda.api.components.container.Container
import net.dv8tion.jda.api.components.container.ContainerChildComponent
import net.dv8tion.jda.api.components.section.Section
import net.dv8tion.jda.api.components.selections.EntitySelectMenu
import net.dv8tion.jda.api.components.selections.EntitySelectMenu.SelectTarget
import net.dv8tion.jda.api.components.selections.StringSelectMenu
import net.dv8tion.jda.api.components.separator.Separator
import net.dv8tion.jda.api.components.textdisplay.TextDisplay
import net.dv8tion.jda.api.entities.channel.ChannelType
import net.dv8tion.jda.api.modals.Modal
import net.dv8tion.jda.api.components.label.Label
import net.dv8tion.jda.api.components.radiogroup.RadioGroup
import net.dv8tion.jda.api.components.textinput.TextInput
import net.dv8tion.jda.api.components.textinput.TextInputStyle
import net.dv8tion.jda.api.entities.Guild

class GuildSettingsUI {

    companion object {
        @JvmStatic
        val separator = Separator.createDivider(Separator.Spacing.SMALL)

        @JvmStatic
        fun build(authorId: Long, guild: GuildData, guildDiscord: Guild): Container {
            val components: MutableList<ContainerChildComponent?> = ArrayList(10)

            val header = TextDisplay.of("# \\⚙️ Настройки гильдии")
            val separatorLarge = Separator.createDivider(Separator.Spacing.LARGE)
            val channelLogs = TextDisplay.of("## \\📝 Канал логов")
            val channelLogsDescription = TextDisplay.of("Канал логов это то, куда записываются все события, происходящие в гильдии: удаленные сообщения, баны, муты, изменение настроек гильдии и др.")
            val selectChannelLogs = ActionRow.of(
                EntitySelectMenu.create("channel-log", SelectTarget.CHANNEL)
                    .setPlaceholder("📝 Канал для логов")
                    .setChannelTypes(ChannelType.TEXT)
                    .setRequiredRange(0, 1)
                    .setDisabled(true)
                    .build()
            )

            val unsafeButton = if (guild.unsafeCommand) Button.success("guild_settings:unsafe_command:on:$authorId", "✅")
            else Button.danger("guild_settings:unsafe_command:off:$authorId", "❌")
            val unsafeCommands = Section.of(
                unsafeButton,
                TextDisplay.of("## \\☠️ Небезопасные команды"),
                TextDisplay.of("Небезопасными считаются те, что могут потенциально нанести вред гильдии, например случайно забанить участника или очистить множество сообщений"),
            )

            val stagingButton = if (guild.staging) Button.success("guild_settings:staging:on:$authorId", "✅")
            else Button.danger("guild_settings:staging:off:$authorId", "❌")
            val staging = Section.of(
                stagingButton,
                TextDisplay.of("## \\🆕 Ранний доступ"),
                TextDisplay.of("Ранний доступ позволяет включить нестабильные и новые команды для гильдии. Потенциально могут содержать ошибки, в том числе **критические**")
            )

            val displays = listOfNotNull(
                TextDisplay.of("## \\🏓 Кастомные префиксы"),
                TextDisplay.of("Кастомные префиксы позволяют вам вручную управлять тем, с каким началом сообщения бот будет отвечать"),
                guild.prefix
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { TextDisplay.of("**Префиксы:** ${it.joinToString(", ") { prefix -> "`$prefix`" }}") }
            )

            val customPrefix = Section.of(
                Button.secondary("guild_settings:value:$authorId", "➕"),
                displays
            )
            val removePrefixes = ActionRow.of(
                Button.danger("guild_settings:remove_prefixes:$authorId", "🧹 Очистить префиксы")
            )

            val muteButton = if (guild.muteType == MuteType.TIMEOUT) Button.primary("guild_settings:timeout:$authorId", "🔇 Тайм-аут")
            else Button.primary("guild_settings:role:$authorId", "👔 Роль")
            val muteType = Section.of(
                muteButton,
                TextDisplay.of("## \\🔇 Тип мутов"),
                TextDisplay.of("**Тайм-аут** – это встроенная система мутов от дискорда. Мутит везде и максимум до 28 дней (1 месяца)"),
                TextDisplay.of("**Роль** – система мутов бота, позволяет мутить на неограниченное время и настраивать, какие каналы / категории не будут подпадать под муты")
            )

            val channelDefaults: List<EntitySelectMenu.DefaultValue> = guild.muteExceptionChannel!!
                .filter { guildDiscord.getGuildChannelById(it) != null}
                .map { EntitySelectMenu.DefaultValue.channel(it) }

            val muteRoleException = ActionRow.of(
                EntitySelectMenu.create("role_exception:$authorId", SelectTarget.CHANNEL)
                    .setPlaceholder("🚭 Выберите каналы-исключения для мутов")
                    .setDefaultValues(channelDefaults)
                    .setRequiredRange(0, 25)
                    .build()
            )

            val warnHeader = Section.of(
                Button.secondary("guild_settings:warn:$authorId", "⚙️"),
                TextDisplay.of("## \\⚠️ Исход для варнов"),
                TextDisplay.of("По умолчанию, за 3 варна бот кикает пользователя. Тут вы можете настроить исход более детально, если хочется")
            )

            val defaultSelectOption = when (guild.warnResult) {
                WarnResult.BAN -> "ban"
                WarnResult.MUTE -> "mute"
                WarnResult.KICK -> "kick"
                WarnResult.ROLE -> "role"
                WarnResult.EMPTY -> "empty"
            }
            val selectRoleWarn = ActionRow.of(
                StringSelectMenu.create("warn_result_select:$authorId")
                    .setPlaceholder("❌ УПС! Что-то пошло не так...")
                    .addOption("⛔ Заблокировать пользователя", "ban", "Пользователь будет заблокирован на время, указанное в настройках")
                    .addOption("🔇 Замутить пользователя", "mute", "Пользователь будет замучен на время, указанное в настройках")
                    .addOption("📛 Кикнуть пользователя", "kick", "Пользователь сможет вступить обратно, если у него есть ссылка")
                    .addOption("👔 Выдать роль", "role", "Пользователю будет выдана роль с уведомлением о достижении лимита")
                    .addOption("🆗 Ничего не делать", "empty", "По достижению 3 варнов они просто снимутся")
                    .setDefaultValues(defaultSelectOption)
                    .setRequiredRange(0, 1)
                    .setDisabled(false)
                    .build()
            )

            components.add(header)
            components.add(separatorLarge)
            components.add(muteType)
            if (guild.muteType == MuteType.ROLE) components.add(muteRoleException)
            components.add(separator)
            components.add(customPrefix)
            if (!guild.prefix.isNullOrEmpty()) components.add(removePrefixes)
            components.add(separator)
            components.add(staging)
            components.add(separator)
            components.add(unsafeCommands)
            components.add(separator)
            components.add(warnHeader)
            components.add(selectRoleWarn)
            components.add(separator)
            components.add(channelLogs)
            components.add(channelLogsDescription)
            components.add(selectChannelLogs)

            return Container.of(components)
        }

        @JvmStatic
        fun buildWarnModal(): Modal {
            return Modal.create("warn", "⚠️ Исход для варнов")
                .addComponents(
                    Label.of("📝 Причина для исхода", "Эта причина будет отправлена пользователю в личные сообщения",
                        TextInput.create("reason", TextInputStyle.PARAGRAPH)
                            .setPlaceholder("Получил 3 варна")
                            .setRequiredRange(0, 1000)
                            .setRequired(false)
                            .build()
                    ),
                    Label.of("📶 Лимит предупреждений",
                        TextInput.create("warn_limit", TextInputStyle.SHORT)
                            .setPlaceholder("3... Указывайте число")
                            .setRequiredRange(0, 16)
                            .setRequired(true)
                            .build()
                    ),
                    Label.of(
                        "🕐 Срок наказания",
                        TextInput.create("time", TextInputStyle.SHORT)
                            .setPlaceholder("20... Указывайте число")
                            .setRequiredRange(0, 16)
                            .setRequired(false)
                            .build()
                    ),
                    Label.of("🚀 Интервал",
                        RadioGroup.create("interval")
                            .addOption("Года", "years")
                            .addOption("Месяца", "months")
                            .addOption("Недели", "weeks")
                            .addOption("Дни", "days")
                            .addOption("Часы", "hours")
                            .addOption("Минуты", "minutes")
                            .addOption("Секунды", "seconds")
                            .setRequired(false)
                            .build()
                    )
                ).build()
        }

        @JvmStatic
        fun buildPrefixModal(guild: GuildData): Modal {
            var prefixes: String? = guild.prefix?.joinToString(",")
            if (prefixes.isNullOrBlank()) prefixes = "ирис,бот,!,."

            return Modal.create("custom_prefix", "🏓 Кастомные префиксы")
                .addComponents(
                    Label.of("🕹️ Префиксы",
                        TextInput.create("prefixes", TextInputStyle.SHORT)
                            .setRequiredRange(0, 64)
                            .setPlaceholder(prefixes)
                            .setRequired(true)
                            .build()
                    )
                ).build()
        }
    }
}