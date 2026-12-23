package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MsgToggleCommand implements CommandExecutor {

    private final CEssentials pl;

    public MsgToggleCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.msgtoggle.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        User user = pl.users().get(p);
        user.msgtoggle = !user.msgtoggle;
        pl.users().save();

        pl.messages().send(p, user.msgtoggle ? "msgtoggle-on" : "msgtoggle-off");
        return true;
    }
}
