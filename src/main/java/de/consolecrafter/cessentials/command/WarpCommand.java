package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class WarpCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final String action;

    public WarpCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (action.equals("set")) {
            if (!sender.hasPermission("ce.warp.manage")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }

            if (!(sender instanceof Player)) {
                pl.messages().send(sender, "player-only");
                return true;
            }

            if (args.length == 0) {
                pl.messages().send(sender, "warp-usage");
                return true;
            }

            pl.warps().set(args[0], ((Player) sender).getLocation());
            pl.messages().send(sender, "warp-created", "name", args[0].toLowerCase());
            return true;
        }

        if (action.equals("del")) {
            if (!sender.hasPermission("ce.warp.manage")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }

            if (args.length == 0 || !pl.warps().exists(args[0])) {
                pl.messages().send(sender, "warp-unknown", "name", args.length == 0 ? "" : args[0]);
                return true;
            }

            pl.warps().remove(args[0]);
            pl.messages().send(sender, "warp-deleted", "name", args[0].toLowerCase());
            return true;
        }

        if (!sender.hasPermission("ce.warp.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            List<String> names = pl.warps().names();

            if (names.isEmpty()) {
                pl.messages().send(sender, "warp-none");
            } else {
                pl.messages().send(sender, "warp-list", "warps", String.join(", ", names));
            }

            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Location loc = pl.warps().get(args[0]);

        if (loc == null) {
            pl.messages().send(sender, "warp-unknown", "name", args[0]);
            return true;
        }

        ((Player) sender).teleport(loc);
        pl.messages().send(sender, "warp-teleported", "name", args[0].toLowerCase());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1 && !action.equals("set")) {
            String typed = args[0].toLowerCase();

            for (String name : pl.warps().names()) {
                if (name.startsWith(typed)) {
                    out.add(name);
                }
            }
        }

        return out;
    }
}
