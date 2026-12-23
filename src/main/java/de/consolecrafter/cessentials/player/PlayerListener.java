package de.consolecrafter.cessentials.player;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.client.Clients;
import de.consolecrafter.cessentials.vanish.Vanish;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;

public class PlayerListener implements Listener {

    private final CEssentials pl;

    public PlayerListener(CEssentials pl) {
        this.pl = pl;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        User user = pl.users().get(p);

        user.ip = p.getAddress() == null ? null : p.getAddress().getAddress().getHostAddress();
        user.session = System.currentTimeMillis();

        if (user.firstJoin == 0) {
            user.firstJoin = System.currentTimeMillis();
        }

        if (user.nick != null) {
            p.displayName(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacyAmpersand().deserialize(user.nick));
        }

        // brand kommt erst ein paar ticks nach dem join paket
        pl.getServer().getScheduler().runTaskLater(pl, () -> {
            user.brand = Clients.detect(p);
            pl.users().save();
            Vanish.sync(pl, p);
            pl.tablist().apply(p);

            if (pl.getConfig().getBoolean("moderation.client-detector", true)) {
                for (Player staff : pl.getServer().getOnlinePlayers()) {
                    if (staff.hasPermission("ce.clientdetector.use")) {
                        pl.messages().send(staff, "client-detector", "player", p.getName(), "client", user.brand);
                    }
                }
            }
        }, 40L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        User user = pl.users().get(p);

        if (user.session > 0) {
            user.playtime += (System.currentTimeMillis() - user.session) / 1000;
            user.session = 0;
        }

        user.lastSeen = System.currentTimeMillis();
        pl.users().save();
    }

    // auch bei plugin tps, sonst geht /back nach /warp oder /home nicht
    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) {
        pl.users().get(e.getPlayer()).back = e.getFrom();
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        pl.users().get(e.getEntity()).back = e.getEntity().getLocation();
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getTo() == null || !pl.users().get(e.getPlayer()).frozen) {
            return;
        }

        // nur x/z blocken, sonst kann man sich nicht mal umgucken
        if (e.getFrom().getX() != e.getTo().getX() || e.getFrom().getZ() != e.getTo().getZ()) {
            e.setTo(e.getFrom());
        }
    }

    // stuhl weg wenn man aufsteht, sonst bleibt der armorstand rum
    @EventHandler
    public void onExit(VehicleExitEvent e) {
        if (e.getExited() instanceof Player && e.getVehicle() instanceof ArmorStand) {
            e.getVehicle().remove();
        }
    }
}
