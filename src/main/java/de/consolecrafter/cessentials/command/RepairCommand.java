package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class RepairCommand implements CommandExecutor {

    private final CEssentials pl;

    public RepairCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.repair.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        boolean all = args.length > 0 && args[0].equalsIgnoreCase("all");
        ItemStack hand = p.getInventory().getItemInMainHand();

        if (!all && (hand.getType() == Material.AIR || hand.getType().getMaxDurability() == 0)) {
            pl.messages().send(p, "repair-nothing");
            return true;
        }

        if (!pl.money().charge(p, "repair")) {
            return true;
        }

        if (all) {
            for (ItemStack item : p.getInventory().getContents()) {
                repair(item);
            }
        } else {
            repair(hand);
        }

        pl.messages().send(p, "repair-done");
        return true;
    }

    // nur zeug mit durability, sonst fliegt bei steinen ne ClassCastException
    private void repair(ItemStack item) {
        if (item == null || !(item.getItemMeta() instanceof Damageable)) {
            return;
        }

        Damageable meta = (Damageable) item.getItemMeta();
        meta.setDamage(0);
        item.setItemMeta(meta);
    }
}
