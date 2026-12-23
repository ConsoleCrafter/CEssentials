package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpposCommand implements CommandExecutor {

    private final CEssentials pl;

    public TpposCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.tppos.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length < 3) {
            pl.messages().send(sender, "tppos-usage");
            return true;
        }

        double x;
        double y;
        double z;

        try {
            x = Double.parseDouble(args[0]);
            y = Double.parseDouble(args[1]);
            z = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            pl.messages().send(sender, "tppos-usage");
            return true;
        }

        Player target;

        // 4. arg = anderer spieler, braucht extra perm
        if (args.length > 3) {
            if (!sender.hasPermission("ce.teleport.other")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }

            target = pl.getServer().getPlayer(args[3]);

            if (target == null) {
                pl.messages().send(sender, "player-not-found", "player", args[3]);
                return true;
            }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (!pl.money().charge(target, "tppos")) {
            return true;
        }

        target.teleport(new Location(target.getWorld(), x, y, z));
        pl.messages().send(sender, "tppos-teleported", "x", args[0], "y", args[1], "z", args[2], "player", target.getName());
        return true;
    }
}
