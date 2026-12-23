package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HologramCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public HologramCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.hologram.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().list(sender, "hologram-help");
            return true;
        }

        String action = args[0].toLowerCase();

        if (action.equals("create")) {
            if (!(sender instanceof Player)) {
                pl.messages().send(sender, "player-only");
                return true;
            }

            if (args.length < 3) {
                pl.messages().list(sender, "hologram-help");
                return true;
            }

            pl.holograms().create(args[1], ((Player) sender).getLocation(), join(args, 2));
            pl.messages().send(sender, "hologram-created", "name", args[1].toLowerCase());
            return true;
        }

        if (action.equals("delete") || action.equals("remove")) {
            if (args.length < 2) {
                pl.messages().list(sender, "hologram-help");
                return true;
            }

            if (!pl.holograms().exists(args[1])) {
                pl.messages().send(sender, "hologram-unknown", "name", args[1]);
                return true;
            }

            pl.holograms().remove(args[1]);
            pl.messages().send(sender, "hologram-removed", "name", args[1].toLowerCase());
            return true;
        }

        if (action.equals("addline")) {
            if (args.length < 3) {
                pl.messages().list(sender, "hologram-help");
                return true;
            }

            if (!pl.holograms().exists(args[1])) {
                pl.messages().send(sender, "hologram-unknown", "name", args[1]);
                return true;
            }

            pl.holograms().addLine(args[1], join(args, 2));
            pl.messages().send(sender, "hologram-line-added", "name", args[1].toLowerCase(), "line", "" + pl.holograms().lines(args[1]).size());
            return true;
        }

        if (action.equals("setline")) {
            if (args.length < 4) {
                pl.messages().list(sender, "hologram-help");
                return true;
            }

            if (!pl.holograms().exists(args[1])) {
                pl.messages().send(sender, "hologram-unknown", "name", args[1]);
                return true;
            }

            int line = line(args[2]);

            if (line < 1 || line > pl.holograms().lines(args[1]).size()) {
                pl.messages().send(sender, "hologram-line-unknown");
                return true;
            }

            pl.holograms().setLine(args[1], line - 1, join(args, 3));
            pl.messages().send(sender, "hologram-line-set", "name", args[1].toLowerCase(), "line", "" + line);
            return true;
        }

        if (action.equals("removeline")) {
            if (args.length < 3) {
                pl.messages().list(sender, "hologram-help");
                return true;
            }

            if (!pl.holograms().exists(args[1])) {
                pl.messages().send(sender, "hologram-unknown", "name", args[1]);
                return true;
            }

            int line = line(args[2]);

            if (line < 1 || line > pl.holograms().lines(args[1]).size()) {
                pl.messages().send(sender, "hologram-line-unknown");
                return true;
            }

            pl.holograms().removeLine(args[1], line - 1);
            pl.messages().send(sender, "hologram-line-removed", "name", args[1].toLowerCase(), "line", "" + line);
            return true;
        }

        if (action.equals("move")) {
            if (!(sender instanceof Player)) {
                pl.messages().send(sender, "player-only");
                return true;
            }

            if (args.length < 2) {
                pl.messages().list(sender, "hologram-help");
                return true;
            }

            if (!pl.holograms().exists(args[1])) {
                pl.messages().send(sender, "hologram-unknown", "name", args[1]);
                return true;
            }

            pl.holograms().move(args[1], ((Player) sender).getLocation());
            pl.messages().send(sender, "hologram-moved", "name", args[1].toLowerCase());
            return true;
        }

        if (action.equals("list")) {
            List<String> names = pl.holograms().names();

            if (names.isEmpty()) {
                pl.messages().send(sender, "hologram-none");
            } else {
                pl.messages().send(sender, "hologram-list", "list", String.join(", ", names));
            }

            return true;
        }

        if (action.equals("reload")) {
            pl.holograms().reload();
            pl.messages().send(sender, "hologram-reloaded");
            return true;
        }

        pl.messages().list(sender, "hologram-help");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1) {
            for (String sub : new String[]{"create", "delete", "addline", "setline", "removeline", "move", "list", "reload"}) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    out.add(sub);
                }
            }
        } else if (args.length == 2 && !args[0].equalsIgnoreCase("create")) {
            for (String name : pl.holograms().names()) {
                if (name.startsWith(args[1].toLowerCase())) {
                    out.add(name);
                }
            }
        }

        return out;
    }

    private String join(String[] args, int from) {
        return String.join(" ", Arrays.asList(args).subList(from, args.length));
    }

    private int line(String arg) {
        try {
            return Integer.parseInt(arg);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
