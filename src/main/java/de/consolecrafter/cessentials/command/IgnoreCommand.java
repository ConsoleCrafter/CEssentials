package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class IgnoreCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public IgnoreCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.ignore.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(p, "ignore-usage");
            return true;
        }

        User user = pl.users().get(p);

        if (args[0].equalsIgnoreCase("list")) {
            if (user.ignored.isEmpty()) {
                pl.messages().send(p, "ignore-none");
            } else {
                pl.messages().send(p, "ignore-list", "players", String.join(", ", user.ignored));
            }

            return true;
        }

        String name = args[0];

        if (name.equalsIgnoreCase(p.getName())) {
            pl.messages().send(p, "ignore-self");
            return true;
        }

        if (user.ignored.remove(name.toLowerCase())) {
            pl.messages().send(p, "ignore-removed", "player", name);
        } else {
            user.ignored.add(name.toLowerCase());
            pl.messages().send(p, "ignore-added", "player", name);
        }

        pl.users().save();
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1) {
            String typed = args[0].toLowerCase();

            if ("list".startsWith(typed)) {
                out.add("list");
            }

            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }
        }

        return out;
    }
}
