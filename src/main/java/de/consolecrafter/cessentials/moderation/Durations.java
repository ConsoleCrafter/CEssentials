package de.consolecrafter.cessentials.moderation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Durations {

    private static final Pattern PATTERN = Pattern.compile("(\\d+)(sek|sec|second|min|minute|std|hour|woche|week|monat|month|jahr|year|[smhdwty])");
    private static final String[] SUGGEST = {"1sek", "30sek", "1min", "5min", "15min", "30min", "1h", "6h", "12h",
            "1d", "3d", "7d", "14d", "30d", "1m", "3m", "6m", "1y"};

    // 1d2h30min geht auch, wir summieren einfach alles was matcht
    public static long ms(String text) {
        Matcher matcher = PATTERN.matcher(text.toLowerCase().replace(" ", ""));
        long time = 0;

        while (matcher.find()) {
            long value = Long.parseLong(matcher.group(1));

            switch (matcher.group(2)) {
                case "sek":
                case "sec":
                case "second":
                case "s":
                    time += value * 1000L;
                    break;
                case "min":
                case "minute":
                    time += value * 60000L;
                    break;
                case "std":
                case "hour":
                case "h":
                    time += value * 3600000L;
                    break;
                case "d":
                case "t":
                    time += value * 86400000L;
                    break;
                case "w":
                case "woche":
                case "week":
                    time += value * 604800000L;
                    break;
                case "m":
                case "monat":
                case "month":
                    time += value * 2592000000L;
                    break;
                case "y":
                case "jahr":
                case "year":
                    time += value * 31536000000L;
                    break;
                default:
                    break;
            }
        }

        return time;
    }

    // ms wieder lesbar machen, für die ids-liste
    public static String text(long ms) {
        long sec = ms / 1000L;

        if (sec >= 31536000L && sec % 31536000L == 0) {
            return (sec / 31536000L) + "y";
        }
        if (sec >= 2592000L && sec % 2592000L == 0) {
            return (sec / 2592000L) + "m";
        }
        if (sec >= 604800L && sec % 604800L == 0) {
            return (sec / 604800L) + "w";
        }
        if (sec >= 86400L) {
            return (sec / 86400L) + "d";
        }
        if (sec >= 3600L) {
            return (sec / 3600L) + "h";
        }
        if (sec >= 60L) {
            return (sec / 60L) + "min";
        }

        return sec + "sek";
    }

    public static boolean valid(String text) {
        return ms(text) > 0;
    }

    // fürs tabcomplete, 1d / 12d / 1min usw
    public static List<String> suggest(String typed) {
        List<String> out = new ArrayList<>();
        String lower = typed.toLowerCase();

        for (String s : SUGGEST) {
            if (s.startsWith(lower)) {
                out.add(s);
            }
        }

        return out;
    }
}
