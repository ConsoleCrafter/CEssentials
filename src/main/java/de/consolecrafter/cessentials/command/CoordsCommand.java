package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class CoordsCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public CoordsCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.coords.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = Target.of(pl, sender, args, 0, "ce.coords.other");

        if (target == null) {
            return true;
        }

        if (sender instanceof Player p && !pl.money().charge(p, "coords")) {
            return true;
        }

        Location loc = target.getLocation();
        pl.messages().send(sender, "coords", "player", target.getName(),
                "x", "" + loc.getBlockX(), "y", "" + loc.getBlockY(), "z", "" + loc.getBlockZ(),
                "world", loc.getWorld().getName());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Target.tab(pl, args);
    }
}
