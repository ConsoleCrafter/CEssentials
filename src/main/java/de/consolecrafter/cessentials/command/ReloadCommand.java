package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.Collections;
import java.util.List;

public class ReloadCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public ReloadCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.reload")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            pl.messages().send(sender, "reload-usage");
            return true;
        }

        pl.reload();
        pl.messages().send(sender, "reloaded");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("ce.reload")) {
            return List.of("reload");
        }

        return Collections.emptyList();
    }
}
