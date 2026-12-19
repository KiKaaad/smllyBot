package com.kika.database.sql.guild.guild;

public enum MuteType {
    TIMEOUT("TIMEOUT"),
    ROLE("ROLE");

    private final String value;

    MuteType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
