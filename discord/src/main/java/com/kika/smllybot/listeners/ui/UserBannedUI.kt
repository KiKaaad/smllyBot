package com.kika.smllybot.listeners.ui

import com.kika.database.sql.DatabaseManager.query
import com.kika.database.sql.guild.ban.BanTable
import com.kika.database.sql.guild.ban.dto.BanData
import com.kika.smllybot.utils.TimeUtil
import net.dv8tion.jda.api.components.container.Container
import net.dv8tion.jda.api.components.section.Section
import net.dv8tion.jda.api.components.separator.Separator
import net.dv8tion.jda.api.components.textdisplay.TextDisplay
import net.dv8tion.jda.api.components.thumbnail.Thumbnail
import net.dv8tion.jda.api.events.guild.GuildBanEvent

class UserBannedUI {

    companion object {
        @JvmStatic
        fun build(ctx: GuildBanEvent): Container {
            val banTable = BanTable(query)
            val banData: BanData = banTable.getBan(ctx.guild.idLong, ctx.user.idLong)
            val time = TimeUtil.getTimestamp(banData.createdAt)
            val timeRelative = if (banData.until != null) "\\⏳ **Окончится** " + TimeUtil.getTimestampRelative(banData.until) else "\\♾️ Навсегда"

            val header = TextDisplay.of("""
                ## \⛔ Вы заблокированы в гильдии ${ctx.guild.name}
                -# IDG: `${ctx.guild.idLong}`
                """.trimIndent())
            val section = Section.of(
                Thumbnail.fromUrl(ctx.guild.iconUrl!!),
                header
            )
            val separator = Separator.createDivider(Separator.Spacing.SMALL)
            val timeU = TextDisplay.of("\\🗓️ **Дата:** $time")
            val timeR = TextDisplay.of(timeRelative)
            val reason = TextDisplay.of("\\📜 **Причина:** ${banData.reason}")

            val page = buildList {
                if (ctx.guild.iconUrl == null) add(header)
                else add(section)
                add(separator)
                add(timeU)
                add(timeR)
                add(reason)
            }

            return Container.of(page)
        }
    }
}