package com.kika.smllybot.modules.helper.ui

import net.dv8tion.jda.api.components.actionrow.ActionRow
import net.dv8tion.jda.api.components.buttons.Button
import net.dv8tion.jda.api.components.buttons.ButtonStyle
import net.dv8tion.jda.api.components.container.Container
import net.dv8tion.jda.api.components.container.ContainerChildComponent
import net.dv8tion.jda.api.components.mediagallery.MediaGallery
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem
import net.dv8tion.jda.api.components.section.Section
import net.dv8tion.jda.api.components.separator.Separator
import net.dv8tion.jda.api.components.textdisplay.TextDisplay
import kotlin.collections.buildList

class GlobalHelpUI {

    companion object {
        val footer = TextDisplay.of("""
        -# \ℹ️ **< >** — необязательные аргументы | **[ ]** — обязательные аргументы
        -# \⬇️ — знаком вниз помечаются аргументы которые пишутся на следующей строке (shift + enter) 
        """.trimIndent())

        @JvmStatic
        fun defaultHelp(discordId: Long, page: Int): Container {

            val header: ContainerChildComponent = TextDisplay.of("# \\ℹ️ Справочная информация")
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                """
                Здесь содержится вся информация о боте которая может быть полезна вам.
                На сервере поддержки также можно предложить свои идеи для бота.
                """.trimIndent()
            )
            val buttons: ContainerChildComponent = ActionRow.of(
                Button.of(ButtonStyle.LINK, "https://discord.gg/3JSz5fEeee", "🛟 Сервер поддержки"),
                Button.of(ButtonStyle.LINK, "https://github.com/KiKaaad/smllyBot", "🐈‍⬛ Гитхаб"),
                Button.of(ButtonStyle.LINK, "https://github.com/KiKaaad/smllyBot/issues", "🐞 Нашел ошибку"),
                Button.of(ButtonStyle.LINK, "https://bot.smlly.cc", "🌐 Сайт"),
                Button.of(ButtonStyle.LINK, "https://discord.com/oauth2/authorize?client_id=873596380659191859", "➕ Установить себе :3")
            )
            val help = Section.of(
                Button.of(ButtonStyle.LINK, "https://smlly.gitbook.io/i", "🛟 Вики"),
                TextDisplay.of("## Что-то не понятно?"),
                TextDisplay.of("""
                    У бота есть крутецкая документация с видео-иллюстрациями.
                    Там вы точно все поймете!
                    """.trimIndent())
            )
            val developer = Section.of(
                Button.of(ButtonStyle.LINK, "https://t.me/kikaaad", "Мой разработчик >w<"),
                TextDisplay.of("""
                    ### Разработчик:
                    <:kika:1577656566411173888> kikaaad | <@683345722611073059>
                    """.trimIndent())
            )
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val userModule: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:anketaAndProfile:$discordId", "➡️"),
                TextDisplay.of("## \\👤 Профили & Анкеты"),
                TextDisplay
                    .of("### Анкеты и профили описывают конкретного юзера, которую пользователь указал у себя в профиле.")
            )
            val moderationModule: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:moderation:$discordId", "➡️"),
                TextDisplay.of("## \\🛡️ Модерация \\🅱️"),
                TextDisplay.of("### Позволяет модерировать дискорд-сервер и держать его в чистоте и порядке")
            )
            val tops: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:tops:$discordId", "➡️"),
                TextDisplay.of("## \\🏆 Топы"),
                TextDisplay.of("### Топы позволяют посмотреть лидирующих пользователей или гильдии по каким-либо параметрам.")
            )
            val economy: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:economy:$discordId", "➡️"),
                TextDisplay.of("## \\🏦 Экономика"),
                TextDisplay.of("### Экономика бота позволяет зарабатывать ирис-коины, обменивать их на ириски и зарабатывать звездность (репутацию)")
            )
            val statistic: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:statistic:$discordId", "➡️"),
                TextDisplay.of("## \\📊 Статистика"),
                TextDisplay.of("### Показывает статистику бота, гильдии, пользователя: Чарты участников, сообщений и другого")
            )
            val interactive: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:interactive:$discordId", "➡️"),
                TextDisplay.of("## \\🥰 Интерактивные, рп-команды"),
                TextDisplay.of("### Позволяют взаимодействовать с другими пользователями путем ответа на его сообщение определенном командой")
            )
            val guild = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:guild:$discordId", "➡️"),
                TextDisplay.of("## \\🏰 Команды гильдии"),
                TextDisplay.of("### Информация о гильдии и большая настройка бота под локальные задачи сервера")
            )
            val others: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:other:$discordId", "➡️"),
                TextDisplay.of("## \\❔ Другое"),
                TextDisplay.of("### Все команды, что не поддаются описаниям категорий выше")
            )
            val pagination = ActionRow.of(
                Button.of(ButtonStyle.PRIMARY, "help:undo:$page:$discordId", "⬅️ Назадㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤ").withDisabled(page <= 1),
                Button.of(ButtonStyle.PRIMARY, "help:redo:$page:$discordId", "ㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤㅤВперед ➡️").withDisabled(page >= 2)
            )

            val page1 = if (page == 1) buildList {
                add(header)
                add(mainInfo)
                add(buttons)
                add(help)
                add(developer)
                add(separator)
                add(userModule)
                add(separator)
                add(moderationModule)
                add(separator)
                add(tops)
                add(separator)
                add(economy)
                add(pagination)
            } else {
                buildList {
                    add(header)
                    add(mainInfo)
                    add(buttons)
                    add(help)
                    add(developer)
                    add(separator)
                    add(statistic)
                    add(separator)
                    add(interactive)
                    add(separator)
                    add(guild)
                    add(separator)
                    add(others)
                    add(pagination)
                }
            }

            return Container.of(page1)
        }

        @JvmStatic
        fun profileAndAnketa(discordId: Long): Container {

            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\👤 Анкеты & Профили")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Анкеты и профили описывают конкретного юзера, которую пользователь указал у себя в профиле.")
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val anketaModule: ContainerChildComponent = TextDisplay.of("""
                ## Анкеты
                - `анкета <юзернейм / айди / никнейм>` — выводит глобальный профиль пользователя, который одинаковый во всех гильдиях
                - `девиз` — показывает ваш текущий девиз
                   - `-девиз` — удаляет ваш девиз
                   - `+девиз` <девиз>\⬇️ & `девиз` <девиз>\⬇️ — устанавливает девиз который указан со следующей строки после команды (shift + enter)
                - `приватность` — показывает ваши текущие настройки приватности
                """.trimIndent())
            val profileModule: ContainerChildComponent = TextDisplay.of("""
                ## Профили
                - `профиль <юзернейм / айди / никнейм>` — выводит локальный профиль пользователя, который уникален для каждой гильдии
                - `о себе` — показывает ваш текущее описание о себе
                   - `+о себе` <о себе>\⬇️ & `о себе` <о себе>\⬇️ — устанавливает описание которое указано со следующей строки после команды (shift + enter)
                   - `-о себе` — удаляет ваше описание
                - `гражданство` — показывает ваше текущее гражданство
                   - `+гражданство` — устанавливает гражданство в той гильдии, где прописана команда
                   - `-гражданство` — удаляет гражданство
                """.trimIndent())
            val components = buildList {
                add(header)
                add(mainInfo)
                add(separator)
                add(anketaModule)
                add(separator)
                add(profileModule)
                add(footer)
            }

            return Container.of(components)
        }

        @JvmStatic
        fun tops(discordId: Long): Container {

            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\🏆 Топы")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Топы позволяют посмотреть лидирующих пользователей или гильдии по каким-либо параметрам.")
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val globalTopModule: ContainerChildComponent = TextDisplay.of("""
                ## Глобальные топы
                - `гтоп [ириски / коины]` — показывает глобальный топ в зависимости от параметров
                   - `ириски` — показывает топ по ирискам (\🍬)
                   - `коины` — показывает топ по ирис-коинам (\☢️)
                """.trimIndent())
            val localTopModule: ContainerChildComponent = TextDisplay.of("""
                ## Локальные топы
                Когда нибудь, в скором времени, оно появится...
                """.trimIndent())

            val components = buildList {
                add(header)
                add(mainInfo)
                add(separator)
                add(globalTopModule)
                add(separator)
                add(localTopModule)
                add(footer)
            }

            return Container.of(components)
        }

        @JvmStatic
        fun economy(discordId: Long): Container {

            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\🏦 Экономика")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Экономика бота позволяет зарабатывать ирис-коины, обменивать их на ириски и зарабатывать звездность (репутацию).")
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val economyModule: ContainerChildComponent = TextDisplay.of("""
                - `мешок <юзернейм / айди / никнейм>` — покажет мешок: ириски (\🍬) , ирис-коины (\☢️) и звездность (\⭐)
                - `ферма` — позволяет зарабатывать ирис-коины (\☢️)
                """.trimIndent())
            val components = buildList {
                add(header)
                add(mainInfo)
                add(separator)
                add(economyModule)
                add(separator)
                add(footer)
            }

            return Container.of(components)
        }

        @JvmStatic
        fun statistic(discordId: Long): Container {

            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\📊 Статистика")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Показывает статистику бота, гильдии, пользователя: Чарты участников, сообщений и другого.")
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val statisticModule: ContainerChildComponent = TextDisplay.of("""
                - `статбот` — покажет статистику бота: Нагрузка на ЦП, использование ОЗУ, количество серверов и пользователей в кэше, а также количество шардов, версию бота и JDA (Java Discord API)
                - `пинг` — покажет Rest и Gateway пинг бота 
                """.trimIndent())
            val components = buildList {
                add(header)
                add(mainInfo)
                add(separator)
                add(statisticModule)
                add(separator)
                add(footer)
            }

            return Container.of(components)
        }

        @JvmStatic
        fun interactive(discordId: Long): Container {

            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\🥰 Интерактивные, рп-команды")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Позволяют взаимодействовать с другими пользователями путем ответа на его сообщение определенном командой.")
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val interactiveModule: ContainerChildComponent = TextDisplay.of("""
                - `рп-команда <действие>` — в ответ на сообщение пользователя. Также можно указать реплику со следующей строки
                - `обнять`, `погладить`, `убить`, `сжечь`, `ударить`, `уебать`, `выебать`, `трахнуть`, `осеменить`, `поцеловать`, `шлепнуть`, `отсосать`, `укусить`, `связать`, `офурить`, `дать пять`, `потискать`, `лизнуть`, `выстрелить`, `прижать`, `пнуть`, `взять за руку`, `отшлепать`
                """.trimIndent())
            val components = buildList {
                add(header)
                add(mainInfo)
                add(separator)
                add(interactiveModule)
                add(separator)
                add(footer)
            }

            return Container.of(components)
        }

        @JvmStatic
        fun moderation(discordId: Long): Container {

            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\🛡️ Модерация \\🅱️"),
                TextDisplay
                    .of("### \\🅱️ — крайне нестабильный и не протестированный модуль. Используйте осторожно и сообщайте об ошибках")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Позволяет модерировать дискорд-сервер и держать его в чистоте и порядке.")
            val illustration = MediaGallery.of(MediaGalleryItem.fromUrl("https://github.com/KiKaaad/smllyBot/blob/gitbook/docs/docs/changelog/.gitbook/assets/v0.7.0.gif?raw=true"))
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val interactiveModule: ContainerChildComponent = TextDisplay.of("""
                - `мут` <юзернейм / айди / никнейм> <время> <тип> <причина>\⬇️ — мутит пользователь на указанное время
                   - `размут` <юзернейм / айди / никнейм> — размутить пользователя
                - `мутлист` — показывает все муты, которые когда либо были
                - `бан` <юзернейм / айди / никнейм> <время> <тип> <причина>\⬇️ — блокирует пользователь на указанное время
                   - `разбан` <юзернейм / айди / никнейм> — разблокировать пользователя
                - `банлист` — показывает все баны, которые когда либо были
                - `варн` <юзернейм / айди / никнейм> <время> <тип> <причина>\⬇️ — выдает предупреждение пользователю на указанное время
                  - `снять варны` или `-варны` <юзернейм / айди / никнейм> — снимает все активные варны пользователя
                """.trimIndent())
            val components = buildList {
                add(header)
                add(mainInfo)
                add(illustration)
                add(separator)
                add(interactiveModule)
                add(separator)
                add(footer)
            }

            return Container.of(components)
        }

        @JvmStatic
        fun guild(discordId: Long): Container {
            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\🏰 Команды гильдии")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Информация о гильдии и большая настройка бота под локальные задачи сервера")
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val otherModule: ContainerChildComponent = TextDisplay.of("""
                - `гильдия` — информация о гильдии, количество участников, бустов, статус раннего доступа и многое другое
                - `установить префиксы` [префикс, префикс, префикс] — устанавливает кастомные префиксы для вашей гильдии
                """.trimIndent())
            val components = buildList {
                add(header)
                add(mainInfo)
                add(separator)
                add(otherModule)
                add(separator)
                add(footer)
            }

            return Container.of(components)
        }

        @JvmStatic
        fun other(discordId: Long): Container {
            val header: ContainerChildComponent = Section.of(
                Button.of(ButtonStyle.SECONDARY, "help:back:$discordId", "🔙"),
                TextDisplay.of("# \\❔ Другое")
            )
            val mainInfo: ContainerChildComponent = TextDisplay.of(
                "### Все команды, что не поддаются описаниям других категорий.")
            val separator: ContainerChildComponent = Separator.createDivider(Separator.Spacing.SMALL)
            val otherModule: ContainerChildComponent = TextDisplay.of("""
                Пока что тут ничего нет, но тут обязательно когда-нибудь что-то появится!
                """.trimIndent())
            val components = buildList {
                add(header)
                add(mainInfo)
                add(separator)
                add(otherModule)
                add(separator)
                add(footer)
            }

            return Container.of(components)
        }
    }
}