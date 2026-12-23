package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AfkCommand implements CommandExecutor {

    private final CEssentials pl;

    public AfkCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }
        User user = pl.users().get(p);
        user.afk = !user.afk;

        pl.messages().send(p, user.afk ? "afk-on" : "afk-off");
        return true;
    }
}
