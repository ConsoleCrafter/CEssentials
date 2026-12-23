package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class HomeCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final String action;

    public HomeCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.home.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        User user = pl.users().get(p);

        if (action.equals("set")) {
            String name = args.length > 0 ? args[0].toLowerCase() : "home";
            int limit = limit(p);

            if (!user.homes.containsKey(name) && user.homes.size() >= limit) {
                pl.messages().send(p, "home-limit", "limit", "" + limit);
                return true;
            }

            if (!pl.money().charge(p, "sethome")) {
                return true;
            }

            user.homes.put(name, p.getLocation());
            pl.users().save();
            pl.messages().send(p, "home-set", "name", name);
            return true;
        }

        if (action.equals("del")) {
            if (args.length == 0) {
                pl.messages().send(p, "home-usage");
                return true;
            }

            String name = args[0].toLowerCase();

            if (user.homes.remove(name) == null) {
                pl.messages().send(p, "home-unknown", "name", name);
                return true;
            }

            pl.users().save();
            pl.messages().send(p, "home-deleted", "name", name);
            return true;
        }

        if (action.equals("list")) {
            if (user.homes.isEmpty()) {
                pl.messages().send(p, "home-none");
            } else {
                pl.messages().send(p, "home-list", "homes", String.join(", ", user.homes.keySet()));
            }

            return true;
        }

        String name = args.length > 0 ? args[0].toLowerCase() : "home";
        Location loc = user.homes.get(name);

        if (loc == null) {
            pl.messages().send(p, "home-unknown", "name", name);
            return true;
        }

        if (!pl.money().charge(p, "home")) {
            return true;
        }

        p.teleport(loc);
        pl.messages().send(p, "home-teleported", "name", name);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1 && !action.equals("set") && sender instanceof Player) {
            for (String name : pl.users().get((Player) sender).homes.keySet()) {
                if (name.startsWith(args[0].toLowerCase())) {
                    out.add(name);
                }
            }
        }

        return out;
    }

    private int limit(Player p) {
        if (p.hasPermission("ce.sethome.unlimited")) {
            return 1000;
        }

        // von 100 runterzählen, damit die höchste perm gewinnt
        for (int i = 100; i > 0; i--) {
            if (p.hasPermission("ce.sethome." + i)) {
                return i;
            }
        }

        return pl.getConfig().getInt("homes.default", 1);
    }
}
