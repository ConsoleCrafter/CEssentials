package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GodCommand implements CommandExecutor {

    private final CEssentials pl;

    public GodCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.god.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }
        User user = pl.users().get(p);

        if (!user.god && !pl.money().charge(p, "god")) {
            return true;
        }

        user.god = !user.god;
        p.setInvulnerable(user.god); // greift auch bei /kill und fallschaden
        pl.messages().send(p, user.god ? "god-on" : "god-off");
        return true;
    }
}
