package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LaggCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public LaggCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.lagg.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length > 0 && (args[0].equalsIgnoreCase("clear") || args[0].equalsIgnoreCase("killmobs"))) {
            if (!sender.hasPermission("ce.lagg.clear")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }

            if (args[0].equalsIgnoreCase("clear")) {
                pl.messages().send(sender, "lagg-cleared", "amount", "" + pl.lag().clear());
            } else {
                pl.messages().send(sender, "lagg-killed", "amount", "" + pl.lag().killMobs());
            }

            return true;
        }

        pl.messages().send(sender, "lagg-header");
        pl.messages().send(sender, "lagg-clear-line");
        pl.messages().send(sender, "lagg-killmobs-line");

        if (pl.lag().on()) {
            long left = pl.lag().nextIn();
            long min = left / 60000L;
            long sec = (left / 1000L) % 60L;
            pl.messages().send(sender, "lagg-next", "time", min + ":" + (sec < 10 ? "0" + sec : "" + sec));
        } else {
            pl.messages().send(sender, "lagg-off");
        }

        pl.messages().send(sender, "lagg-footer");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length != 1) {
            return new ArrayList<>();
        }

        List<String> out = new ArrayList<>();

        for (String sub : Arrays.asList("clear", "killmobs")) {
            if (sub.startsWith(args[0].toLowerCase())) {
                out.add(sub);
            }
        }

        return out;
    }
}
