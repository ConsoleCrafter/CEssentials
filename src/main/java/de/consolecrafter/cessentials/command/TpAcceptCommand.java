package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.tpa.Tpa;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpAcceptCommand implements CommandExecutor {

    private final CEssentials pl;

    public TpAcceptCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        Tpa.Request request = pl.tpa().get(p);

        if (request == null) {
            pl.messages().send(p, "tpa-none");
            return true;
        }

        if (pl.tpa().expired(request)) {
            pl.tpa().remove(p);
            pl.messages().send(p, "tpa-expired");
            return true;
        }

        Player from = pl.getServer().getPlayer(request.from);

        if (from == null) {
            pl.tpa().remove(p);
            pl.messages().send(p, "tpa-none");
            return true;
        }

        if (request.here) {
            p.teleport(from.getLocation());
        } else {
            from.teleport(p.getLocation());
        }

        pl.tpa().remove(p);
        pl.messages().send(p, "tpa-accepted", "player", from.getName());
        pl.messages().send(from, "tpa-accepted-target", "player", p.getName());
        return true;
    }
}
