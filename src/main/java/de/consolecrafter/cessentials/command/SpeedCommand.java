package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpeedCommand implements CommandExecutor {

    private final CEssentials pl;

    public SpeedCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.speed.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "speed-usage");
            return true;
        }

        Player p = (Player) sender;
        boolean fly = args.length > 1 && args[0].equalsIgnoreCase("fly");

        try {
            int value = Integer.parseInt(args[args.length - 1]);

            if (value < 0 || value > 10) {
                pl.messages().send(p, "speed-usage");
                return true;
            }

            if (!pl.money().charge(p, "speed")) {
                return true;
            }

            // bukkit will 0.0 - 1.0, wir nehmen 0 - 10 wie essentials
            if (fly) {
                p.setFlySpeed(value / 10f);
            } else {
                p.setWalkSpeed(value / 10f);
            }

            pl.messages().send(p, "speed-set", "type", fly ? "fly" : "walk", "value", "" + value);
        } catch (NumberFormatException e) {
            pl.messages().send(p, "speed-usage");
        }

        return true;
    }
}
