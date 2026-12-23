package de.consolecrafter.cessentials.maintenance;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.entity.Player;

import java.util.List;

public class Maintenance {

    private final CEssentials pl;

    public Maintenance(CEssentials pl) {
        this.pl = pl;
    }

    public boolean on() {
        return pl.getConfig().getBoolean("maintenance.active", false);
    }

    public void set(boolean on) {
        pl.getConfig().set("maintenance.active", on);
        pl.saveConfig();

        // whitelist geht mit an und wieder aus, team kommt mit drauf sonst kommt keiner mehr rein
        if (pl.getConfig().getBoolean("maintenance.whitelist", true)) {
            if (on) {
                for (Player p : pl.getServer().getOnlinePlayers()) {
                    if (p.hasPermission("ce.maintenance.bypass")) {
                        p.setWhitelisted(true);
                    }
                }
            }

            pl.getServer().setWhitelist(on);
        }

        if (!on) {
            return;
        }

        for (Player p : pl.getServer().getOnlinePlayers()) {
            if (!p.hasPermission("ce.maintenance.bypass")) {
                kick(p);
            }
        }
    }

    // config liste gewinnt, sonst die zeilen aus der messages.yml
    public void kick(Player p) {
        List<String> lines = pl.getConfig().getStringList("maintenance.kick");

        if (lines.isEmpty()) {
            p.kick(pl.messages().lines("maintenance-kick"));
            return;
        }

        p.kick(pl.placeholders().of(p, String.join("\n", lines)));
    }
}
