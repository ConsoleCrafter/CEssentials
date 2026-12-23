package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class FreezeCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public FreezeCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.freeze.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "freeze-usage");
            return true;
        }

        Player target = pl.getServer().getPlayer(args[0]);

        if (target == null) {
            pl.messages().send(sender, "player-not-found", "player", args[0]);
            return true;
        }

        // das eigentliche blocken macht der PlayerListener bei move
        User user = pl.users().get(target);
        user.frozen = !user.frozen;

        pl.messages().send(sender, user.frozen ? "freeze-on" : "freeze-off", "player", target.getName());
        pl.messages().send(target, user.frozen ? "freeze-target-on" : "freeze-target-off");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (args.length == 1) {
            String typed = args[0].toLowerCase();

            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }
        }

        return out;
    }
}
