package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class EnchantCommand implements CommandExecutor {

    private final CEssentials pl;

    public EnchantCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.enchant.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(p, "enchant-usage");
            return true;
        }

        ItemStack item = p.getInventory().getItemInMainHand();

        if (item.getType() == Material.AIR) {
            pl.messages().send(p, "enchant-nothing");
            return true;
        }

        Enchantment ench = Enchantment.getByKey(NamespacedKey.minecraft(args[0].toLowerCase()));

        if (ench == null) {
            pl.messages().send(p, "enchant-unknown", "enchant", args[0]);
            return true;
        }

        int level = 1;

        if (args.length > 1) {
            try {
                level = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                pl.messages().send(p, "enchant-usage");
                return true;
            }
        }

        // ohne die perm nicht über das max level hinaus, sonst wirds schnell cheaty
        if (!p.hasPermission("ce.enchant.unsafe") && level > ench.getMaxLevel()) {
            level = ench.getMaxLevel();
        }

        if (!pl.money().charge(p, "enchant")) {
            return true;
        }

        item.addUnsafeEnchantment(ench, level);
        pl.messages().send(p, "enchant-done", "enchant", args[0].toLowerCase(), "level", "" + level);
        return true;
    }
}
