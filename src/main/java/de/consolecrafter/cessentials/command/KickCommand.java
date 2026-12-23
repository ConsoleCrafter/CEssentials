package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KickCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public KickCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.kick.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "kick-usage");
            return true;
        }

        Player target = pl.getServer().getPlayer(args[0]);

        if (target == null) {
            pl.messages().send(sender, "player-not-found", "player", args[0]);
            return true;
        }

        String reason = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : pl.messages().raw("reason-none");

        pl.moderation().kick(target.getName(), reason, sender.getName());
        target.kick(pl.messages().get("kick-screen", "reason", reason, "by", sender.getName()));
        pl.getServer().broadcast(pl.messages().get("kick-broadcast", "player", target.getName(), "by", sender.getName(), "reason", reason));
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
