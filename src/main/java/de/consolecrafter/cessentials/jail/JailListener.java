package de.consolecrafter.cessentials.jail;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JailListener implements Listener {

    private final CEssentials pl;
    private final Map<UUID, Long> saidAt = new HashMap<>();

    public JailListener(CEssentials pl) {
        this.pl = pl;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getTo() == null) {
            return;
        }

        User user = pl.users().get(e.getPlayer());

        if (user.jail == null) {
            return;
        }

        Jails.Jail jail = pl.jails().get(user.jail);

        if (jail == null) {
            return;
        }

        if (pl.jails().inside(jail, e.getTo())) {
            return;
        }

        Location center = pl.jails().center(jail);

        if (center != null) {
            e.setTo(center);

            // nicht bei jedem move event spammen
            long now = System.currentTimeMillis();
            if (now - saidAt.getOrDefault(e.getPlayer().getUniqueId(), 0L) > 2000L) {
                saidAt.put(e.getPlayer().getUniqueId(), now);
                pl.messages().send(e.getPlayer(), "jail-moved-back");
            }
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        if (!pl.getConfig().getBoolean("jail.block-commands", true)) {
            return;
        }

        User user = pl.users().get(e.getPlayer());

        if (user.jail == null || e.getPlayer().hasPermission("ce.jail.bypass")) {
            return;
        }

        String cmd = e.getMessage().toLowerCase();

        // /jail und /unjail sollen noch gehen, sonst kommt man nie wieder raus
        if (cmd.startsWith("/jail") || cmd.startsWith("/unjail")) {
            return;
        }

        e.setCancelled(true);
        pl.messages().send(e.getPlayer(), "jail-blocked-command");
    }

    // gejailte schreiben nur mit den leuten die jail bypass haben
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        if (!pl.getConfig().getBoolean("jail.block-chat", true)) {
            return;
        }

        Player p = e.getPlayer();
        User user = pl.users().get(p);

        if (user.jail == null) {
            return;
        }

        e.setCancelled(true);
        String text = PlainTextComponentSerializer.plainText().serialize(e.message());
        p.sendMessage(pl.messages().get("jail-chat-self", "message", text));

        for (Player staff : pl.getServer().getOnlinePlayers()) {
            if (!staff.equals(p) && staff.hasPermission("ce.jail.bypass")) {
                pl.messages().send(staff, "jail-chat", "player", p.getName(), "message", text);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        User user = pl.users().get(e.getPlayer());

        if (user.jail == null) {
            return;
        }

        Jails.Jail jail = pl.jails().get(user.jail);
        Location center = jail == null ? null : pl.jails().center(jail);

        if (center != null) {
            pl.getServer().getScheduler().runTaskLater(pl, () -> e.getPlayer().teleport(center), 10L);
        }
    }
}
