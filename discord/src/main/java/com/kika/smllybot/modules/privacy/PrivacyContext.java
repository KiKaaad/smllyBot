package com.kika.smllybot.modules.privacy;

import com.kika.database.sql.user.privacy.dto.PrivacyAccount;

public record PrivacyContext(long discordId, PrivacyAccount privacy) {
}
