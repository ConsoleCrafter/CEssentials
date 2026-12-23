package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public class SkullCommand implements CommandExecutor {

    private final CEssentials pl;

    public SkullCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.skull.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        String name = args.length > 0 ? args[0] : p.getName();

        if (!pl.money().charge(p, "skull")) {
            return true;
        }

        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        // offlineplayer geht auch, dann zieht sich mojang das skin
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        meta.setOwningPlayer(pl.getServer().getOfflinePlayer(name));
        skull.setItemMeta(meta);

        p.getInventory().addItem(skull);
        pl.messages().send(p, "skull-done", "player", name);
        return true;
    }
}
