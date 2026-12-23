package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BackCommand implements CommandExecutor {

    private final CEssentials pl;

    public BackCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.back.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        // wird im PlayerListener bei tp und death gesetzt
        User user = pl.users().get(p);
        Location back = user.back;

        if (back == null) {
            pl.messages().send(p, "back-none");
            return true;
        }

        if (!pl.money().charge(p, "back")) {
            return true;
        }

        p.teleport(back);
        pl.messages().send(p, "back-teleported");
        return true;
    }
}
