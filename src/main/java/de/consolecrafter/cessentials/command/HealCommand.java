package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public class HealCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public HealCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.heal.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        Player target = Target.of(pl, sender, args, 0, "ce.heal.other");

        if (target == null) {
            return true;
        }

        fullHealth(target);

        target.setFireTicks(0);

        if (target.equals(sender)) {
            pl.messages().send(sender, "heal-self");
        } else {
            pl.messages().send(sender, "heal-other", "player", target.getName());
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        return Target.tab(pl, args);
    }

    // deprecated, aber der attribute name hat sich in 1.21.3 geändert,
    // so läuft es auf 1.20 und auf 26 ohne unterschied
    @SuppressWarnings("deprecation")
    private void fullHealth(Player p) {
        p.setHealth(p.getMaxHealth());
    }
}
