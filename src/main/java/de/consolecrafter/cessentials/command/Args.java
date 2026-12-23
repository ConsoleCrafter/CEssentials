package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.moderation.Durations;

public final class Args {

    private Args() {
    }

    // die zeit darf überall stehen, wir nehmen das erste was wie eine dauer aussieht
    public static int time(String[] args, int from) {
        for (int i = from; i < args.length; i++) {
            if (Durations.ms(args[i]) > 0) {
                return i;
            }
        }

        return -1;
    }

    // alles ab from, nur ohne den index skip
    public static String rest(String[] args, int from, int skip) {
        StringBuilder sb = new StringBuilder();

        for (int i = from; i < args.length; i++) {
            if (i == skip) {
                continue;
            }

            if (sb.length() > 0) {
                sb.append(' ');
            }

            sb.append(args[i]);
        }

        return sb.toString();
    }
}
