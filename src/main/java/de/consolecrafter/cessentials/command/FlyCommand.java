package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class FlyCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public FlyCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.fly.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = Target.of(pl, sender, args, 0, "ce.fly.other");

        if (target == null) {
            return true;
        }

        target.setAllowFlight(!target.getAllowFlight());

        if (!target.getAllowFlight() && target.isFlying()) {
            target.setFlying(false);
        }

        pl.messages().send(sender, target.getAllowFlight() ? "fly-on" : "fly-off");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Target.tab(pl, args);
    }
}
