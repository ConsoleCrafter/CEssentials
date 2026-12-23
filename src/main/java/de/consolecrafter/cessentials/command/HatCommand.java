package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class HatCommand implements CommandExecutor {

    private final CEssentials pl;

    public HatCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.hat.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        ItemStack hand = p.getInventory().getItemInMainHand();

        if (hand.getType() == Material.AIR) {
            pl.messages().send(p, "hat-nothing");
            return true;
        }

        if (!pl.money().charge(p, "hat")) {
            return true;
        }

        ItemStack hat = hand.clone();
        hat.setAmount(1);
        ItemStack old = p.getInventory().getHelmet();
        p.getInventory().setHelmet(hat);

        if (hand.getAmount() > 1) {
            hand.setAmount(hand.getAmount() - 1);
        } else {
            p.getInventory().setItemInMainHand(null);
        }

        // alter hut zurück ins inv, und wenns voll ist halt auf den boden
        if (old != null && !old.getType().isAir()) {
            for (Map.Entry<Integer, ItemStack> rest : p.getInventory().addItem(old).entrySet()) {
                p.getWorld().dropItem(p.getLocation(), rest.getValue());
            }
        }

        pl.messages().send(p, "hat-done");
        return true;
    }
}
