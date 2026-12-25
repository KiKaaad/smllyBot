package com.kika.database.sql.guild.guild.dto

import com.kika.database.sql.guild.guild.MuteType
import com.kika.database.sql.guild.guild.WarnResult

data class GuildData(
    val id: Long,
    val title: String,
    val staging: Boolean,
    val muteType: MuteType,
    val muteRole: Long?,
    val prefix: List<String>?,
    val warnLimit: Int,
    val warnRole: Long?,
    val unsafeCommand: Boolean,
    val channelLogs: Long?,
    val warnResult: WarnResult,
    val muteExceptionChannel: List<Long>?
)
