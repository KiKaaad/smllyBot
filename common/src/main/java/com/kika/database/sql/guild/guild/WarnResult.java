package com.kika.database.sql.guild.guild;

public enum WarnResult {
    BAN("BAN"),
    MUTE("MUTE"),
    KICK("KICK"),
    ROLE("ROLE"),
    EMPTY("EMPTY");

    private final String value;

    WarnResult(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
