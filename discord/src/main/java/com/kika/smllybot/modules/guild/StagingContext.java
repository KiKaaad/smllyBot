package com.kika.smllybot.modules.guild;

import com.kika.database.sql.guild.guild.dto.GuildData;

public record StagingContext(
        GuildData guild,
        long authorId
) {}
