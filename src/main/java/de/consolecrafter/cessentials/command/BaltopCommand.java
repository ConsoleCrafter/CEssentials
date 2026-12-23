package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;

public class BaltopCommand implements CommandExecutor {

    private final CEssentials pl;

    public BaltopCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.baltop.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!pl.money().enabled()) {
            pl.messages().send(sender, "economy-disabled");
            return true;
        }

        int size = Math.max(1, pl.getConfig().getInt("economy.baltop-size", 10));
        List<Map.Entry<String, Double>> top = pl.money().top(size);

        if (top.isEmpty()) {
            pl.messages().send(sender, "baltop-none");
            return true;
        }

        pl.messages().send(sender, "baltop-header", "count", "" + top.size());

        int rank = 1;

        for (Map.Entry<String, Double> entry : top) {
            pl.messages().send(sender, "baltop-entry", "rank", "" + rank, "player", entry.getKey(),
                    "balance", pl.money().format(entry.getValue()));
            rank++;
        }

        return true;
    }
}
