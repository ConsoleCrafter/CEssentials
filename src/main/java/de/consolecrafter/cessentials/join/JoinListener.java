package de.consolecrafter.cessentials.join;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerListPingEvent;

import java.util.List;

public class JoinListener implements Listener {

    private final CEssentials pl;

    public JoinListener(CEssentials pl) {
        this.pl = pl;
    }

    // motd in der serverliste, standard aus weil die meisten halt ihre eigene haben
    @EventHandler
    public void onPing(ServerListPingEvent e) {
        // wartung hat ihre eigene motd, die sieht jeder
        if (pl.maintenance().on()) {
            e.motd(text(null, pl.getConfig().getStringList("maintenance.motd")));
            return;
        }

        if (!pl.getConfig().getBoolean("motd.enabled", false)) {
            return;
        }

        e.motd(text(null, pl.getConfig().getStringList("motd.lines")));
    }

    // kickt schon beim login, dann sieht man den wartungs screen
    @EventHandler
    public void onLogin(PlayerLoginEvent e) {
        if (!pl.maintenance().on() || e.getPlayer().hasPermission("ce.maintenance.bypass")) {
            return;
        }

        e.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, pl.messages().lines("maintenance-kick"));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();

        if (pl.maintenance().on() && !p.hasPermission("ce.maintenance.bypass")) {
            pl.maintenance().kick(p);
            return;
        }

        User user = pl.users().get(p);
        boolean first = user.lastSeen == 0;

        String key = first ? "join.messages.first-join" : "join.messages.join";
        String text = pl.getConfig().getString(key, "");

        // leerer eintrag = vanilla join nachricht aus
        if (!text.isEmpty()) {
            e.joinMessage(pl.placeholders().of(p, text));
        } else {
            e.joinMessage(null);
        }

        if (!pl.getConfig().getBoolean("join.motd.enabled", true)) {
            return;
        }

        List<String> lines = pl.getConfig().getStringList("join.motd.lines");
        long delay = Math.max(1L, pl.getConfig().getLong("join.motd.delay", 40L));

        pl.getServer().getScheduler().runTaskLater(pl, () -> {
            if (p.isOnline()) {
                p.sendMessage(text(p, lines));
            }
        }, delay);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        String text = pl.getConfig().getString("join.messages.quit", "");

        if (!text.isEmpty()) {
            e.quitMessage(pl.placeholders().of(e.getPlayer(), text));
        } else {
            e.quitMessage(null);
        }
    }

    // achievements können genervt haben, deshalb abschaltbar
    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent e) {
        if (!pl.getConfig().getBoolean("join.advancements", true)) {
            e.message(null);
        }
    }

    private Component text(Player p, List<String> lines) {
        String text = String.join("\n", lines);

        if (p != null) {
            return pl.placeholders().of(p, text);
        }

        return pl.placeholders().of(null, text);
    }
}
