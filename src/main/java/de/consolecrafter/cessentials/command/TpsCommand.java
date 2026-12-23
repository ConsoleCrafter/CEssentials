package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class TpsCommand implements CommandExecutor {

    private final CEssentials pl;

    public TpsCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.tps.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        double[] tps = Bukkit.getTPS();
        double mspt = Bukkit.getAverageTickTime();

        int entities = 0;
        int chunks = 0;

        for (World world : Bukkit.getWorlds()) {
            entities += world.getEntities().size();
            chunks += world.getLoadedChunks().length;
        }

        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
        long max = rt.maxMemory() / 1048576L;

        pl.messages().send(sender, "tps-header");
        pl.messages().send(sender, "tps-line", "m1", fmt(tps[0]), "m5", fmt(tps[1]), "m15", fmt(tps[2]));
        pl.messages().send(sender, "tps-mspt", "mspt", String.format("%.1f", mspt), "bar", bar(tps[0]));
        pl.messages().send(sender, "tps-entities", "entities", "" + entities, "chunks", "" + chunks);
        pl.messages().send(sender, "tps-ram", "used", "" + used, "max", "" + max);
        pl.messages().send(sender, "tps-footer");
        return true;
    }

    private String fmt(double tps) {
        return String.format("%.2f", Math.min(tps, 20.0));
    }

    private String bar(double tps) {
        int full = (int) Math.round(Math.min(tps, 20.0) / 20.0 * 20);
        String color = tps >= 18 ? "&a" : tps >= 15 ? "&e" : "&c";
        return color + "|".repeat(Math.max(0, full)) + "&8" + "|".repeat(Math.max(0, 20 - full));
    }
}
