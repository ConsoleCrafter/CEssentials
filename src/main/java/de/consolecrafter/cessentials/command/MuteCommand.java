package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.moderation.Durations;
import de.consolecrafter.cessentials.moderation.Ids;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class MuteCommand implements CommandExecutor, TabCompleter {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;
    private final String action;

    public MuteCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.mute.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (action.equals("unmute")) {
            if (args.length == 0) {
                pl.messages().send(sender, "unmute-usage");
                return true;
            }

            if (!pl.moderation().unmute(args[0])) {
                pl.messages().send(sender, "mute-none", "player", args[0]);
                return true;
            }

            pl.getServer().broadcast(pl.messages().get("unmute-broadcast", "player", args[0], "by", sender.getName()));
            return true;
        }

        boolean ids = pl.ids().on();

        // bei ids gibt es kein tempmute mehr
        if (ids && action.equals("tempmute")) {
            pl.messages().send(sender, "mute-ids-tempmute-off");
            return true;
        }

        if (args.length == 0) {
            if (ids) {
                showIds(sender);
            } else {
                pl.messages().send(sender, "mute-usage");
            }

            return true;
        }

        String name = args[0];
        String reason;
        long expires = 0;

        if (ids) {
            Ids.Entry entry = pl.ids().get("mute", args[args.length - 1]);

            if (entry == null) {
                showIds(sender);
                return true;
            }

            reason = entry.reason;
            expires = entry.time > 0 ? System.currentTimeMillis() + entry.time : 0;

            if (args.length > 2) {
                reason += " - " + String.join(" ", Arrays.copyOfRange(args, 1, args.length - 1));
            }
        } else {
            int at = Args.time(args, 1);

            // tempmute heisst tempmute, ohne zeit gibt es die usage
            if (at < 0 && action.equals("tempmute")) {
                pl.messages().send(sender, "tempmute-usage");
                return true;
            }

            if (at >= 0) {
                expires = System.currentTimeMillis() + Durations.ms(args[at]);
            }

            reason = Args.rest(args, 1, at);
        }

        if (reason.isEmpty()) {
            reason = pl.messages().plain("reason-none");
        }

        String time = expires == 0 ? pl.messages().raw("banlist-permanent") : DATE.format(new Date(expires));

        pl.moderation().mute(name, reason, expires, sender.getName());
        pl.getServer().broadcast(pl.messages().get("mute-broadcast", "player", name, "by", sender.getName(),
                "reason", reason, "time", time));

        Player target = pl.getServer().getPlayer(name);

        if (target != null) {
            pl.messages().send(target, "mute-target", "reason", reason, "time", time);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        String typed = args[args.length - 1].toLowerCase();

        if (args.length == 1) {
            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }

            return out;
        }

        if (pl.ids().on()) {
            for (String id : pl.ids().list("mute")) {
                if (id.startsWith(typed)) {
                    out.add(id);
                }
            }

            return out;
        }

        return Durations.suggest(typed);
    }

    private void showIds(CommandSender sender) {
        List<String> ids = pl.ids().list("mute");

        if (ids.isEmpty()) {
            pl.messages().send(sender, "ids-empty");
            return;
        }

        pl.messages().send(sender, "mute-ids-header");
        pl.messages().send(sender, "mute-ids-usage");

        for (String id : ids) {
            Ids.Entry entry = pl.ids().get("mute", id);

            if (entry != null) {
                pl.messages().send(sender, "mute-ids-entry", "id", id, "reason", entry.reason,
                        "time", entry.time > 0 ? Durations.text(entry.time) : pl.messages().raw("banlist-permanent"));
            }
        }

        pl.messages().send(sender, "mute-ids-footer");
    }
}
