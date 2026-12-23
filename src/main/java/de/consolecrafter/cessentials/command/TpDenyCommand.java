package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.tpa.Tpa;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpDenyCommand implements CommandExecutor {

    private final CEssentials pl;

    public TpDenyCommand(CEssentials pl) {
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

        Player from = pl.getServer().getPlayer(request.from);
        pl.tpa().remove(p);

        pl.messages().send(p, "tpa-denied");
        if (from != null) {
            pl.messages().send(from, "tpa-denied-target", "player", p.getName());
        }

        return true;
    }
}
