package de.consolecrafter.cessentials.webhook;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;

import java.util.List;

public class BlockLog implements Listener {

    private final CEssentials pl;

    public BlockLog(CEssentials pl) {
        this.pl = pl;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        log(e.getPlayer(), "break", e.getBlock(), "");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        log(e.getPlayer(), "place", e.getBlock(), "");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSign(SignChangeEvent e) {
        String text = PlainTextComponentSerializer.plainText()
                .serialize(Component.join(JoinConfiguration.separator(Component.text(" ")), e.lines())).trim();

        log(e.getPlayer(), "sign", e.getBlock(), text);
    }

    private void log(Player p, String type, Block block, String extra) {
        if (!pl.webhook().enabled("blocklog")) {
            return;
        }

        if (!pl.getConfig().getBoolean("webhooks.blocklog.events." + type, true)) {
            return;
        }

        if (!pl.getConfig().getBoolean("webhooks.blocklog.creative", false)
                && p.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        List<String> worlds = pl.getConfig().getStringList("webhooks.blocklog.worlds");

        if (!worlds.isEmpty() && !worlds.contains(block.getWorld().getName())) {
            return;
        }

        pl.webhook().send("blocklog", pl.messages().rawList("webhook-block-" + type,
                "player", p.getName(),
                "block", block.getType().name().toLowerCase(),
                "world", block.getWorld().getName(),
                "x", "" + block.getX(), "y", "" + block.getY(), "z", "" + block.getZ(),
                "text", extra));
    }
}
