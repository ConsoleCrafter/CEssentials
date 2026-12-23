package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SignCommand implements CommandExecutor {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private final CEssentials pl;
    private final NamespacedKey key;

    public SignCommand(CEssentials pl) {
        this.pl = pl;
        this.key = new NamespacedKey(pl, "signed");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.sign.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        ItemStack item = p.getInventory().getItemInMainHand();

        if (item.getType().isAir()) {
            pl.messages().send(p, "sign-no-item");
            return true;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            pl.messages().send(p, "sign-done");
            return true;
        }

        if (!pl.money().charge(p, "sign")) {
            return true;
        }

        List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
        String text = args.length == 0 ? "" : " " + String.join(" ", args);

        for (String line : pl.getConfig().getStringList("sign.lore")) {
            lore.add(LEGACY.deserialize(line
                    .replace("{player}", p.getName())
                    .replace("{text}", text)
                    .replace("{date}", DATE.format(new Date()))));
        }

        meta.lore(lore);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);

        pl.messages().send(p, "sign-signed");
        return true;
    }
}
