package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class RenameCommand implements CommandExecutor {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private final CEssentials pl;

    public RenameCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.rename.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "rename-usage");
            return true;
        }

        Player p = (Player) sender;
        ItemStack item = p.getInventory().getItemInMainHand();

        if (item.getType() == Material.AIR) {
            pl.messages().send(p, "rename-nothing");
            return true;
        }

        if (!pl.money().charge(p, "rename")) {
            return true;
        }

        // & codes dürfen hier rein, der meta nimmt components
        ItemMeta meta = item.getItemMeta();
        meta.displayName(SERIALIZER.deserialize(String.join(" ", args)));
        item.setItemMeta(meta);

        pl.messages().send(p, "rename-done");
        return true;
    }
}
