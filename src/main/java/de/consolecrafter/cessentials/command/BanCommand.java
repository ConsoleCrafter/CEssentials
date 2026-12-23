package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.moderation.Durations;
import de.consolecrafter.cessentials.moderation.Ids;
import de.consolecrafter.cessentials.moderation.Moderation;
import de.consolecrafter.cessentials.player.User;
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

public class BanCommand implements CommandExecutor, TabCompleter {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;
    private final String action;

    public BanCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.ban.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (action.equals("list")) {
            return list(sender);
        }

        if (action.equals("unban")) {
            if (args.length == 0) {
                pl.messages().send(sender, "unban-usage");
                return true;
            }

            if (!pl.moderation().unban(args[0])) {
                pl.messages().send(sender, "unban-none", "player", args[0]);
                return true;
            }

            pl.getServer().broadcast(pl.messages().get("unban-broadcast", "player", args[0], "by", sender.getName()));
            return true;
        }

        boolean ids = pl.ids().on();

        // bei ids gibt es kein tempban mehr, die zeit steht in der id
        if (ids && action.equals("tempban")) {
            pl.messages().send(sender, "ban-ids-tempban-off");
            return true;
        }

        if (args.length == 0) {
            if (ids) {
                showIds(sender);
            } else {
                pl.messages().send(sender, action.equals("tempban") ? "tempban-usage" : "ban-usage");
            }

            return true;
        }

        String name = args[0];
        String reason;
        long expires = 0;

        if (ids) {
            Ids.Entry entry = pl.ids().get("ban", args[args.length - 1]);

            if (entry == null) {
                showIds(sender);
                return true;
            }

            reason = entry.reason;
            expires = entry.time > 0 ? System.currentTimeMillis() + entry.time : 0;

            if (args.length > 2) {
                reason += " - " + String.join(" ", Arrays.copyOfRange(args, 1, args.length - 1));
            }
        } else if (action.equals("tempban")) {
            int at = Args.time(args, 1);

            if (at < 0) {
                pl.messages().send(sender, "tempban-usage");
                return true;
            }

            expires = System.currentTimeMillis() + Durations.ms(args[at]);
            reason = Args.rest(args, 1, at);
        } else {
            reason = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                    : pl.messages().plain("reason-none");
        }

        // leerer grund ist ok, dann steht da der standard
        if (reason.isEmpty()) {
            reason = pl.messages().plain("reason-none");
        }

        String time = expires == 0 ? pl.messages().raw("banlist-permanent") : DATE.format(new Date(expires));

        pl.moderation().ban(name, reason, expires, sender.getName());

        Player target = pl.getServer().getPlayer(name);

        if (target != null) {
            target.kick(pl.messages().get("ban-screen", "reason", reason, "by", sender.getName(), "until", time));
        }

        pl.getServer().broadcast(pl.messages().get("ban-broadcast", "player", name, "by", sender.getName(),
                "reason", reason, "until", time));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        String typed = args[args.length - 1].toLowerCase();

        if (action.equals("list")) {
            return out;
        }

        if (args.length == 1) {
            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }

            return out;
        }

        // ids an: die ids aus der ids.yml, egal wie viel info davor steht
        if (pl.ids().on()) {
            for (String id : pl.ids().list("ban")) {
                if (id.startsWith(typed)) {
                    out.add(id);
                }
            }

            return out;
        }

        // ids aus: die zeit darf überall stehen
        if (action.equals("tempban")) {
            return Durations.suggest(typed);
        }

        return out;
    }

    private String time(long expires) {
        return expires == 0 ? pl.messages().raw("banlist-permanent") : DATE.format(new Date(expires));
    }

    private void showIds(CommandSender sender) {
        List<String> ids = pl.ids().list("ban");

        if (ids.isEmpty()) {
            pl.messages().send(sender, "ids-empty");
            return;
        }

        pl.messages().send(sender, "ban-ids-header");
        pl.messages().send(sender, "ban-ids-usage");

        for (String id : ids) {
            Ids.Entry entry = pl.ids().get("ban", id);

            if (entry != null) {
                pl.messages().send(sender, "ban-ids-entry", "id", id, "reason", entry.reason,
                        "time", entry.time > 0 ? Durations.text(entry.time) : pl.messages().raw("banlist-permanent"));
            }
        }

        pl.messages().send(sender, "ban-ids-footer");
    }

    // banlist zeigt alles, also bans, mutes, wer sitzt und die letzten kicks
    private boolean list(CommandSender sender) {
        Moderation mod = pl.moderation();
        int shown = 0;

        if (!mod.bans().isEmpty()) {
            pl.messages().send(sender, "banlist-bans");

            for (Moderation.Ban ban : mod.bans()) {
                pl.messages().send(sender, "banlist-entry", "player", ban.name, "by", ban.by,
                        "reason", ban.reason, "time", time(ban.expires));
                shown++;
            }
        }

        if (!mod.mutes().isEmpty()) {
            pl.messages().send(sender, "banlist-mutes");

            for (Moderation.Ban mute : mod.mutes()) {
                pl.messages().send(sender, "banlist-entry", "player", mute.name, "by", mute.by,
                        "reason", mute.reason, "time", time(mute.expires));
                shown++;
            }
        }

        List<String> jailed = new ArrayList<>();

        for (User user : pl.users().all()) {
            if (user.jail != null) {
                jailed.add(user.name + " (" + user.jail + ")");
            }
        }

        if (!jailed.isEmpty()) {
            pl.messages().send(sender, "banlist-jailed");

            for (String entry : jailed) {
                pl.messages().send(sender, "banlist-jailed-entry", "player", entry);
                shown++;
            }
        }

        if (!mod.kicks().isEmpty()) {
            pl.messages().send(sender, "banlist-kicks");
            List<Moderation.Ban> kicks = mod.kicks();

            for (int i = Math.max(0, kicks.size() - 10); i < kicks.size(); i++) {
                Moderation.Ban kick = kicks.get(i);
                pl.messages().send(sender, "banlist-kick-entry", "player", kick.name, "by", kick.by,
                        "reason", kick.reason, "time", time(kick.time));
                shown++;
            }
        }

        if (shown == 0) {
            pl.messages().send(sender, "banlist-none");
        }

        return true;
    }
}
