package com.kika.smllybot.utils;

import net.dv8tion.jda.api.components.container.Container;

import java.util.List;

public record CmdResponse(List<Container> containers, boolean isError) {
    public static CmdResponse ok(List<Container> containers) {
        return new CmdResponse(containers, false);
    }

    public static CmdResponse error(List<Container> containers) {
        return new CmdResponse(containers, true);
    }
}
