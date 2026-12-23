package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpallCommand implements CommandExecutor {

    private final CEssentials pl;

    public TpallCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.tpall.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;

        // sich selbst nicht, das gibt nur komische packet reihenfolgen
        for (Player other : pl.getServer().getOnlinePlayers()) {
            if (!other.equals(p)) {
                other.teleport(p.getLocation());
            }
        }

        pl.messages().send(p, "tpall");
        return true;
    }
}
