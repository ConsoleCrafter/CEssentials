package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class TpaCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final boolean here;

    public TpaCommand(CEssentials pl, boolean here) {
        this.pl = pl;
        this.here = here;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission(here ? "ce.tpahere.use" : "ce.tpa.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, here ? "tpahere-usage" : "tpa-usage");
            return true;
        }

        Player p = (Player) sender;
        Player target = pl.getServer().getPlayer(args[0]);

        if (target == null) {
            pl.messages().send(p, "player-not-found", "player", args[0]);
            return true;
        }

        if (target.equals(p)) {
            pl.messages().send(p, "tpa-self");
            return true;
        }

        pl.tpa().request(p, target, here);
        pl.messages().send(p, here ? "tpahere-sent" : "tpa-sent", "player", target.getName());
        pl.messages().send(target, here ? "tpahere-received" : "tpa-received", "player", p.getName());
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
