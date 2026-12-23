package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class FeedCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public FeedCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.feed.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = Target.of(pl, sender, args, 0, "ce.feed.other");

        if (target == null) {
            return true;
        }

        target.setFoodLevel(20);
        target.setSaturation(20f);

        if (target.equals(sender)) {
            pl.messages().send(sender, "feed-self");
        } else {
            pl.messages().send(sender, "feed-other", "player", target.getName());
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Target.tab(pl, args);
    }
}
