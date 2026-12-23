package de.consolecrafter.cessentials.tablist;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Method;

public class Tablist implements Listener {

    private final CEssentials plugin;
    private Method orderMethod;
    private BukkitTask task;

    public Tablist(CEssentials plugin) {
        this.plugin = plugin;

        try {
            orderMethod = Player.class.getMethod("setPlayerListOrder", int.class);
        } catch (Exception ignored) {
        }
    }

    public void start() {
        if (!plugin.getConfig().getBoolean("tablist.enabled", false)) {
            return;
        }

        // 0 wäre ein crash, also mindestens 1 tick
        long ticks = Math.max(1L, plugin.getConfig().getLong("tablist.update-interval", 20L));
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                // vanished spieler haben keinen tab eintrag, den nicht wieder anlegen
                if (plugin.users().get(p).vanish) {
                    continue;
                }

                apply(p);
            }
        }, 0L, ticks);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
            p.playerListName(Component.text(p.getName()));
        }
    }

    public void apply(Player p) {
        if (!plugin.getConfig().getBoolean("tablist.enabled", false)) {
            return;
        }

        Component header = plugin.placeholders().of(p, String.join("\n", plugin.getConfig().getStringList("tablist.header")));
        Component footer = plugin.placeholders().of(p, String.join("\n", plugin.getConfig().getStringList("tablist.footer")));
        p.sendPlayerListHeaderAndFooter(header, footer);

        String format = plugin.getConfig().getString("tablist.player-format", "[prefix][player]");
        if (!format.isEmpty()) {
            p.playerListName(plugin.placeholders().of(p, format));
        }

        if (orderMethod == null) {
            return;
        }

        String[] roles = plugin.getConfig().getString("tablist.roles", "").split(",");
        int order = roles.length;

        for (int i = 0; i < roles.length; i++) {
            String role = roles[i].trim();
            if (!role.isEmpty() && p.hasPermission("group." + role)) {
                order = i;
                break;
            }
        }

        try {
            orderMethod.invoke(p, order);
        } catch (Exception ignored) {
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        apply(e.getPlayer());
    }
}
