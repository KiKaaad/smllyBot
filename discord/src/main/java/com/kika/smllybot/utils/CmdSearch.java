package com.kika.smllybot.utils;

import com.kika.smllybot.other.BaseCmd;

import java.util.Map;

public class CmdSearch {

    public static CmdInfo search(ParsedCommand commandBody,
                                 Map<String, BaseCmd> commands,
                                 Map<String, BaseCmd> unsafeCommands,
                                 boolean unsafe) {

        String searchCommand = commandBody.command().trim().toLowerCase();
        BaseCmd cmd = null;
        boolean canUseUnsafe = unsafe || !commandBody.emptyPrefix();

        while (!searchCommand.isEmpty()) {
            if (commands.containsKey(searchCommand)) {
                cmd = commands.get(searchCommand);
                break;
            }

            if (canUseUnsafe && unsafeCommands.containsKey(searchCommand)) {
                cmd = unsafeCommands.get(searchCommand);
                break;
            }

            int lastSpaceIndex = searchCommand.lastIndexOf(' ');
            if (lastSpaceIndex == -1) {
                break;
            }
            searchCommand = searchCommand.substring(0, lastSpaceIndex).trim();
        }

        return new CmdInfo(cmd, searchCommand);
    }
}
