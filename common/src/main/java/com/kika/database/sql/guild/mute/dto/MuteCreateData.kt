package com.kika.database.sql.guild.mute.dto

import com.kika.database.sql.guild.guild.MuteType
import java.time.OffsetDateTime

data class MuteCreateData(
    val muteType: MuteType,
    val guildId: Long,
    val discordId: Long,
    val byDiscordId: Long,
    val reason: String? = null,
    val until: OffsetDateTime? = null,
)