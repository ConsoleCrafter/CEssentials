package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.client.Clients;
import de.consolecrafter.cessentials.moderation.Moderation;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SeenCommand implements CommandExecutor, TabCompleter {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;

    public SeenCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.seen.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "seen-usage");
            return true;
        }

        Player online = pl.getServer().getPlayer(args[0]);
        User user = online != null ? pl.users().get(online) : pl.users().find(args[0]);

        if (user == null) {
            pl.messages().send(sender, "seen-unknown", "player", args[0]);
            return true;
        }

        pl.messages().send(sender, "seen-header", "player", user.name == null ? args[0] : user.name);
        pl.messages().send(sender, online != null ? "seen-online" : "seen-offline");

        if (sender.hasPermission("ce.seen.ip")) {
            pl.messages().send(sender, "seen-ip", "ip", user.ip == null ? "-" : user.ip);
        }

        // online kann man live fragen, offline bleibt nur der gespeicherte brand
        String client = online != null ? Clients.detect(online) : (user.brand == null ? "-" : user.brand);
        pl.messages().send(sender, "seen-client", "client", client);
        pl.messages().send(sender, "seen-playtime", "time", fmt(pl.users().playtime(user)));
        pl.messages().send(sender, "seen-firstjoin", "time", user.firstJoin == 0 ? "-" : DATE.format(new Date(user.firstJoin)));

        if (pl.money().enabled() && online != null) {
            pl.messages().send(sender, "seen-money", "money", pl.money().format(pl.money().get(online)));
        }

        pl.messages().send(sender, "seen-homes", "amount", "" + user.homes.size());

        if (sender.hasPermission("ce.seen.punish")) {
            int warns = pl.moderation().warnings(user.name == null ? args[0] : user.name).size();
            pl.messages().send(sender, "seen-warns", "amount", "" + warns);

            if (user.jail != null) {
                pl.messages().send(sender, "seen-jailed", "jail", user.jail);
            }

            Moderation.Ban mute = pl.moderation().mute(user.name == null ? args[0] : user.name);

            if (mute != null) {
                pl.messages().send(sender, "seen-muted", "until", mute.expires == 0
                        ? pl.messages().raw("banlist-permanent") : DATE.format(new Date(mute.expires)));
            }

            Moderation.Ban ban = pl.moderation().ban(user.name == null ? args[0] : user.name);

            if (ban != null) {
                pl.messages().send(sender, "seen-banned", "until", ban.expires == 0
                        ? pl.messages().raw("banlist-permanent") : DATE.format(new Date(ban.expires)));
            }
        }

        if (online != null) {
            pl.messages().send(sender, "seen-world", "world", online.getWorld().getName());
            pl.messages().send(sender, "seen-health", "health", "" + Math.round(online.getHealth()));
        }

        if (online == null) {
            pl.messages().send(sender, "seen-lastseen", "time", user.lastSeen == 0 ? "-" : DATE.format(new Date(user.lastSeen)));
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

    private String fmt(long seconds) {
        return (seconds / 3600) + "h " + ((seconds % 3600) / 60) + "m";
    }
}
