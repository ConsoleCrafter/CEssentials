package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

import java.util.ArrayList;
import java.util.List;

public class CraftCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final String action;

    public CraftCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce." + action + ".use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;

        if (action.equals("recipe")) {
            if (args.length == 0) {
                pl.messages().send(p, "recipe-usage");
                return true;
            }

            Material mat = Material.matchMaterial(args[0]);

            if (mat == null) {
                pl.messages().send(p, "give-unknown", "item", args[0]);
                return true;
            }

            List<Recipe> recipes = pl.getServer().getRecipesFor(new ItemStack(mat));

            if (recipes.isEmpty()) {
                pl.messages().send(p, "recipe-none", "item", mat.name().toLowerCase());
                return true;
            }

            if (!pl.money().charge(p, "recipe")) {
                return true;
            }

            // recipe hat kein getKey, deshalb der cast
            for (Recipe recipe : recipes) {
                if (recipe instanceof Keyed) {
                    p.discoverRecipe(((Keyed) recipe).getKey());
                }
            }

            pl.messages().send(p, "recipe-unlocked", "item", mat.name().toLowerCase());
            return true;
        }

        if (!pl.money().charge(p, action)) {
            return true;
        }

        p.openWorkbench(null, true);
        pl.messages().send(p, action.equals("craft") ? "craft-open" : "workbench-open");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (action.equals("recipe") && args.length == 1) {
            String typed = args[0].toLowerCase();

            // legacy mats würden die liste nur vollmüllen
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
        }

        return out;
    }
}
