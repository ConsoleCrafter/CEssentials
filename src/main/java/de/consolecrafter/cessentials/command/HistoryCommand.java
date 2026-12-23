package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.moderation.Moderation;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HistoryCommand implements CommandExecutor, TabCompleter {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;

    public HistoryCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.history.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "history-usage");
            return true;
        }

        String name = args[0];
        Moderation mod = pl.moderation();
        int shown = 0;

        pl.messages().send(sender, "history-header", "player", name);

        for (Moderation.Ban ban : mod.bans()) {
            if (ban.name.equalsIgnoreCase(name)) {
                shown += print(sender, "BAN", ban);
            }
        }

        for (Moderation.Ban mute : mod.mutes()) {
            if (mute.name.equalsIgnoreCase(name)) {
                shown += print(sender, "MUTE", mute);
            }
        }

        for (Moderation.Ban kick : mod.kicks()) {
            if (kick.name.equalsIgnoreCase(name)) {
                shown += print(sender, "KICK", kick);
            }
        }

        for (String warn : mod.warnings(name)) {
            pl.messages().send(sender, "history-entry", "type", "WARN", "reason", warn, "by", "-", "time", "-");
            shown++;
        }

        if (shown == 0) {
            pl.messages().send(sender, "history-none");
        }

        return true;
    }

    private int print(CommandSender sender, String type, Moderation.Ban entry) {
        pl.messages().send(sender, "history-entry", "type", type, "reason", entry.reason, "by", entry.by,
                "time", entry.time == 0 ? "-" : DATE.format(new Date(entry.time)));
        return 1;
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
