package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SbCommand implements CommandExecutor {

    private final CEssentials pl;

    public SbCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.sb.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        User user = pl.users().get(p);
        user.sb = !user.sb;

        if (user.sb) {
            pl.board().apply(p);
            pl.messages().send(p, "sb-on");
        } else {
            p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            pl.messages().send(p, "sb-off");
        }

        return true;
    }
}
