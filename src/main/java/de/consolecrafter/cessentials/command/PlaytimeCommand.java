package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class PlaytimeCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public PlaytimeCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.playtime.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = Target.of(pl, sender, args, 0, "ce.playtime.other");

        if (target == null) {
            return true;
        }

        // playtime() rechnet die laufende session mit rein
        long seconds = pl.users().playtime(pl.users().get(target));
        pl.messages().send(sender, "playtime", "player", target.getName(),
                "time", (seconds / 3600) + "h " + ((seconds % 3600) / 60) + "m");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Target.tab(pl, args);
    }
}
