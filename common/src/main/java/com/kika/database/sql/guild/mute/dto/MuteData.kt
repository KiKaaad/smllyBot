package com.kika.database.sql.guild.mute.dto

import com.kika.database.sql.guild.guild.MuteType
import java.time.OffsetDateTime

data class MuteData(
    val id: Long,
    val muteType: MuteType,
    val guildId: Long,
    val discordId: Long,
    val byDiscordId: Long,
    val reason: String?,
    val createdAt: OffsetDateTime,
    val until: OffsetDateTime,
    val removedAt: OffsetDateTime?,
    val removedBy: Long?,
    val active: Boolean
)