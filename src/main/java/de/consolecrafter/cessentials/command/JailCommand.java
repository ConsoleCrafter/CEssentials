package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.jail.Jails;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JailCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final String action;
    private final Map<UUID, Location> pos1 = new HashMap<>();
    private final Map<UUID, Location> pos2 = new HashMap<>();

    public JailCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (action.equals("unjail")) {
            return unjail(sender, args);
        }

        if (action.equals("deljail")) {
            return delete(sender, args);
        }

        if (args.length == 0) {
            pl.messages().send(sender, "jail-usage");
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("pos1") || sub.equals("pos2")) {
            return select(sender, sub);
        }

        if (sub.equals("set")) {
            return create(sender, args);
        }

        if (sub.equals("del") || sub.equals("delete")) {
            return delete(sender, args.length > 1 ? new String[]{args[1]} : new String[0]);
        }

        if (sub.equals("list")) {
            return list(sender);
        }

        return jail(sender, args);
    }

    private boolean select(CommandSender sender, String sub) {
        if (!sender.hasPermission("ce.jail.manage")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (sub.equals("pos1")) {
            pos1.put(p.getUniqueId(), p.getLocation());
            pl.messages().send(p, "jail-pos1", "loc", coords(p.getLocation()));
        } else {
            pos2.put(p.getUniqueId(), p.getLocation());
            pl.messages().send(p, "jail-pos2", "loc", coords(p.getLocation()));
        }

        return true;
    }

    private boolean create(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ce.jail.manage")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length < 2) {
            pl.messages().send(sender, "jail-usage");
            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Location a = pos1.get(p.getUniqueId());
        Location b = pos2.get(p.getUniqueId());

        if (a == null || b == null) {
            pl.messages().send(p, "jail-no-selection");
            return true;
        }

        if (!a.getWorld().equals(b.getWorld())) {
            pl.messages().send(p, "jail-different-world");
            return true;
        }

        pl.jails().create(args[1], a, b);
        pos1.remove(p.getUniqueId());
        pos2.remove(p.getUniqueId());
        pl.messages().send(p, "jail-created", "name", args[1]);
        return true;
    }

    private boolean delete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ce.jail.manage")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "deljail-usage");
            return true;
        }

        if (!pl.jails().delete(args[0])) {
            pl.messages().send(sender, "jail-unknown", "name", args[0]);
            return true;
        }

        pl.messages().send(sender, "jail-deleted", "name", args[0]);
        return true;
    }

    private boolean list(CommandSender sender) {
        if (!sender.hasPermission("ce.jail.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (pl.jails().all().isEmpty()) {
            pl.messages().send(sender, "jail-none");
            return true;
        }

        List<String> names = new ArrayList<>();

        for (Jails.Jail jail : pl.jails().all()) {
            names.add(jail.name);
        }

        pl.messages().send(sender, "jail-list", "jails", String.join(", ", names));
        return true;
    }

    private boolean jail(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ce.jail.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = pl.getServer().getPlayer(args[0]);

        if (target == null) {
            pl.messages().send(sender, "player-not-found", "player", args[0]);
            return true;
        }

        String jailName = args.length > 1 ? args[1] : pl.jails().first();

        if (jailName == null) {
            pl.messages().send(sender, "jail-none");
            return true;
        }

        Jails.Jail jail = pl.jails().get(jailName);

        if (jail == null) {
            pl.messages().send(sender, "jail-unknown", "name", jailName);
            return true;
        }

        Location center = pl.jails().center(jail);

        if (center == null) {
            pl.messages().send(sender, "world-not-found", "world", jail.world);
            return true;
        }

        User user = pl.users().get(target);
        user.jail = jail.name;
        pl.users().save();

        target.teleport(center);
        pl.messages().send(sender, "jail-set", "player", target.getName(), "jail", jail.name);
        pl.messages().send(target, "jail-target", "jail", jail.name);
        return true;
    }

    private boolean unjail(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ce.jail.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "unjail-usage");
            return true;
        }

        Player target = pl.getServer().getPlayer(args[0]);

        if (target == null) {
            pl.messages().send(sender, "player-not-found", "player", args[0]);
            return true;
        }

        User user = pl.users().get(target);

        if (user.jail == null) {
            pl.messages().send(sender, "unjail-none", "player", target.getName());
            return true;
        }

        user.jail = null;
        pl.users().save();

        pl.messages().send(sender, "unjail-done", "player", target.getName());
        pl.messages().send(target, "unjail-target");
        return true;
    }

    private String coords(Location loc) {
        return loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        String typed = args[args.length - 1].toLowerCase();

        if (args.length == 1) {
            for (String sub : List.of("pos1", "pos2", "set", "del", "list")) {
                if (sub.startsWith(typed)) {
                    out.add(sub);
                }
            }

            if (action.equals("jail")) {
                for (Player p : pl.getServer().getOnlinePlayers()) {
                    if (p.getName().toLowerCase().startsWith(typed)) {
                        out.add(p.getName());
                    }
                }
            }
        }

        if (args.length == 2 && (action.equals("jail") || action.equals("deljail"))) {
            for (Jails.Jail jail : pl.jails().all()) {
                if (jail.name.toLowerCase().startsWith(typed)) {
                    out.add(jail.name);
                }
            }
        }

        return out;
    }
}
