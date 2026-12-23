package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import de.consolecrafter.cessentials.vanish.Vanish;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class VanishCommand implements CommandExecutor {

    private final CEssentials pl;

    public VanishCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.vanish.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("list")) {
            List<String> names = new ArrayList<>();

            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (pl.users().get(p).vanish) {
                    names.add(p.getName());
                }
            }

            if (names.isEmpty()) {
                pl.messages().send(sender, "vanish-none");
            } else {
                pl.messages().send(sender, "vanish-list", "players", String.join(", ", names));
            }

            return true;
        }

        if (!(sender instanceof Player p)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        User user = pl.users().get(p);
        user.vanish = !user.vanish;

        if (user.vanish) {
            Vanish.hide(pl, p);
        } else {
            Vanish.show(pl, p);
            pl.tablist().apply(p);
        }

        pl.messages().send(p, user.vanish ? "vanish-on" : "vanish-off");
        return true;
    }
}
