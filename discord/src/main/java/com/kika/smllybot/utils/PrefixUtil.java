package com.kika.smllybot.utils;

import java.util.List;

public class PrefixUtil {

    public static ParsedCommand parse(String content, List<String> prefixes) {
        if (content == null || content.isEmpty()) return null;

        String match = null;

        for (String prefix : prefixes) {
            if (content.regionMatches(true, 0, prefix, 0, prefix.length())) {
                if (match == null || prefix.length() > match.length()) {
                    match = prefix;
                }
            }
        }

        if (match != null) {
            String commandBody = content.substring(match.length()).trim();
            boolean emptyPrefix = match.isBlank();

            if (commandBody.isEmpty()) return null;

            return new ParsedCommand(commandBody, emptyPrefix);
        }

        return null;
    }

}


