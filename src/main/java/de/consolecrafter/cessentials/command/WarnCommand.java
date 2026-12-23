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

public class WarnCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final String action;

    public WarnCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // warnsystem ist absichtlich opt-in
        if (!pl.getConfig().getBoolean("moderation.warn-enabled", false)) {
            pl.messages().send(sender, "warn-disabled");
            return true;
        }

        if (!sender.hasPermission("ce.warn.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, action.equals("clear") ? "warn-clear-usage" : "warn-usage");
            return true;
        }

        String name = args[0];

        if (action.equals("clear")) {
            if (!pl.moderation().clear(name)) {
                pl.messages().send(sender, "warn-none", "player", name);
                return true;
            }

            pl.messages().send(sender, "warn-cleared", "player", name);
            return true;
        }

        if (action.equals("list")) {
            List<String> warnings = pl.moderation().warnings(name);

            if (warnings.isEmpty()) {
                pl.messages().send(sender, "warn-none", "player", name);
                return true;
            }

            pl.messages().send(sender, "warn-header", "player", name, "count", "" + warnings.size());

            for (String warning : warnings) {
                pl.messages().send(sender, "warn-entry", "reason", warning);
            }

            return true;
        }

        String reason = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : pl.messages().raw("reason-none");
        pl.moderation().warn(name, reason, sender.getName());

        pl.messages().send(sender, "warn-set", "player", name, "reason", reason);

        Player target = pl.getServer().getPlayer(name);

        if (target != null) {
            pl.messages().send(target, "warn-received", "reason", reason);
        }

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
