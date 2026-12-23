package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MaintenanceCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public MaintenanceCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.maintenance.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, pl.maintenance().on() ? "maintenance-state-on" : "maintenance-state-off");
            pl.messages().send(sender, "maintenance-usage");
            return true;
        }

        String sub = args[0].toLowerCase();

        if (!sub.equals("on") && !sub.equals("off")) {
            pl.messages().send(sender, "maintenance-usage");
            return true;
        }

        boolean on = sub.equals("on");
        pl.maintenance().set(on);
        pl.getServer().broadcast(pl.messages().get(on ? "maintenance-on" : "maintenance-off",
                "player", sender.getName()));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length != 1) {
            return new ArrayList<>();
        }

        List<String> out = new ArrayList<>();

        for (String sub : Arrays.asList("on", "off")) {
            if (sub.startsWith(args[0].toLowerCase())) {
                out.add(sub);
            }
        }

        return out;
    }
}
