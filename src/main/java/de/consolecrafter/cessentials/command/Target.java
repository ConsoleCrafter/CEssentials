package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class Target {

    public static Player of(CEssentials pl, CommandSender sender, String[] args, int index, String otherPermission) {
        if (args.length <= index) {
            if (sender instanceof Player) {
                return (Player) sender;
            }

            pl.messages().send(sender, "player-only");
            return null;
        }

        Player target = pl.getServer().getPlayer(args[index]);

        if (target == null) {
            pl.messages().send(sender, "player-not-found", "player", args[index]);
            return null;
        }

        if (!target.equals(sender) && !sender.hasPermission(otherPermission)) {
            pl.messages().send(sender, "no-permission");
            return null;
        }

        return target;
    }

    public static List<String> tab(CEssentials pl, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1) {
            String typed = args[0].toLowerCase();

            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }
        }

        return out;
    }
}
