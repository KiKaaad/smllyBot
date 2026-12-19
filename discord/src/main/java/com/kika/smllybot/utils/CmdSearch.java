package com.kika.smllybot.utils;

import com.kika.smllybot.other.BaseCmd;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CmdSearch {

    public static CmdInfo search(ParsedCommand commandBody, Map<String, BaseCmd> commands, Map<String, BaseCmd> unsafeCommands) {
        String searchCommand = commandBody.command().trim().toLowerCase();
        BaseCmd cmd = null;

        Pattern lastSpacePattern = Pattern.compile("\\s\\S*$");

        while (!searchCommand.isEmpty()) {
            if (commands.containsKey(searchCommand)) {
                cmd = commands.get(searchCommand);
                break;
            }

            Matcher matcher = lastSpacePattern.matcher(searchCommand);
            if (matcher.find()) {
                searchCommand = searchCommand.substring(0, matcher.start());
            } else {
                break;
            }

            if (!commandBody.emptyPrefix()) {
                if (unsafeCommands.containsKey(searchCommand)) {
                    cmd = unsafeCommands.get(searchCommand);
                    break;
                }

                matcher = lastSpacePattern.matcher(searchCommand);
                if (matcher.find()) {
                    searchCommand = searchCommand.substring(0, matcher.start());
                } else {
                    break;
                }
            }
        }

        return new CmdInfo(cmd, searchCommand);
    }
}
