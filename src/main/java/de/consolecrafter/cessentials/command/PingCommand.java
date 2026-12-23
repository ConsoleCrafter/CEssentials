package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class PingCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public PingCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.ping.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = Target.of(pl, sender, args, 0, "ce.ping.other");

        if (target == null) {
            return true;
        }

        if (sender instanceof Player p && !pl.money().charge(p, "ping")) {
            return true;
        }

        pl.messages().send(sender, "ping", "player", target.getName(), "ping", "" + target.getPing());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Target.tab(pl, args);
    }
}
