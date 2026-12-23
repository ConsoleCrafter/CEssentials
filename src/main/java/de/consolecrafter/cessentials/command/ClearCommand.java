package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class ClearCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public ClearCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.clear.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = Target.of(pl, sender, args, 0, "ce.clear.other");

        if (target == null) {
            return true;
        }

        // vanillas /clear überschreiben wir absichtlich, damit die msg gleich aussieht
        target.getInventory().clear();

        if (target.equals(sender)) {
            pl.messages().send(sender, "clear-self");
        } else {
            pl.messages().send(sender, "clear-other", "player", target.getName());
            pl.messages().send(target, "clear-target");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Target.tab(pl, args);
    }
}
