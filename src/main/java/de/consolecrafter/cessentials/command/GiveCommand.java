package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class GiveCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public GiveCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.give.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "give-usage");
            return true;
        }

        Material mat = find(args[0]);

        if (mat == null) {
            pl.messages().send(sender, "give-unknown", "item", args[0]);
            return true;
        }

        int amount = 1;

        if (args.length >= 2) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[1])));
            } catch (NumberFormatException ignored) {
            }
        }

        Player target = sender instanceof Player ? (Player) sender : null;

        if (args.length >= 3) {
            target = pl.getServer().getPlayer(args[2]);

            if (target == null) {
                pl.messages().send(sender, "player-not-found", "player", args[2]);
                return true;
            }

            if (!sender.hasPermission("ce.give.other")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }
        }

        if (target == null) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        target.getInventory().addItem(new ItemStack(mat, amount));

        if (target.equals(sender)) {
            pl.messages().send(sender, "give-self", "amount", "" + amount, "item", mat.name().toLowerCase());
        } else {
            pl.messages().send(sender, "give-other", "amount", "" + amount, "item", mat.name().toLowerCase(), "player", target.getName());
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1) {
            String typed = args[0].toLowerCase();

            for (Material mat : Material.values()) {
                if (mat.isLegacy() || mat.isAir()) {
                    continue;
                }

                String name = mat.name().toLowerCase();
                if (name.startsWith(typed)) {
                    out.add(name);
                }

                if (out.size() >= 50) {
                    break;
                }
            }
        } else if (args.length == 3) {
            String typed = args[2].toLowerCase();

            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }
        }

        return out;
    }

    private Material find(String name) {
        Material mat = Material.matchMaterial(name);

        if (mat != null) {
            return mat;
        }

        for (Material m : Material.values()) {
            if (!m.isLegacy() && m.name().replace("_", "").equalsIgnoreCase(name)) {
                return m;
            }
        }

        return null;
    }
}
