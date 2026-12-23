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

public class TeleportCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final boolean here;

    public TeleportCommand(CEssentials pl, boolean here) {
        this.pl = pl;
        this.here = here;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.teleport.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;

        if (args.length == 3) {
            try {
                double x = Double.parseDouble(args[0]);
                double y = Double.parseDouble(args[1]);
                double z = Double.parseDouble(args[2]);
                p.teleport(new Location(p.getWorld(), x, y, z));
                pl.messages().send(p, "teleport-coords", "x", args[0], "y", args[1], "z", args[2]);
            } catch (NumberFormatException e) {
                pl.messages().send(p, "teleport-usage");
            }

            return true;
        }

        if (args.length == 2) {
            if (!p.hasPermission("ce.teleport.other")) {
                pl.messages().send(p, "no-permission");
                return true;
            }

            Player from = pl.getServer().getPlayer(args[0]);
            Player to = pl.getServer().getPlayer(args[1]);

            if (from == null) {
                pl.messages().send(p, "player-not-found", "player", args[0]);
                return true;
            }

            if (to == null) {
                pl.messages().send(p, "player-not-found", "player", args[1]);
                return true;
            }

            from.teleport(to.getLocation());
            pl.messages().send(p, "teleport-other", "player", from.getName(), "target", to.getName());
            return true;
        }

        if (args.length == 1) {
            Player target = pl.getServer().getPlayer(args[0]);

            if (target == null) {
                pl.messages().send(p, "player-not-found", "player", args[0]);
                return true;
            }

            if (here) {
                if (!p.hasPermission("ce.teleport.other")) {
                    pl.messages().send(p, "no-permission");
                    return true;
                }

                target.teleport(p.getLocation());
                pl.messages().send(p, "teleport-here", "player", target.getName());
            } else {
                p.teleport(target.getLocation());
                pl.messages().send(p, "teleport-self", "player", target.getName());
            }

            return true;
        }

        pl.messages().send(p, "teleport-usage");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length >= 1 && args.length <= 2) {
            String typed = args[args.length - 1].toLowerCase();

            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }
        }

        return out;
    }
}
