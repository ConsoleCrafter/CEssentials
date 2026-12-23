package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MsgCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final boolean reply;

    public MsgCommand(CEssentials pl, boolean reply) {
        this.pl = pl;
        this.reply = reply;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;
        Player target;
        String text;

        if (reply) {
            if (args.length == 0) {
                pl.messages().send(p, "msg-usage");
                return true;
            }

            String name = pl.users().get(p).lastPartner;

            if (name == null) {
                pl.messages().send(p, "msg-no-reply");
                return true;
            }

            target = pl.getServer().getPlayer(name);

            if (target == null) {
                pl.messages().send(p, "player-not-found", "player", name);
                return true;
            }

            text = String.join(" ", args);
        } else {
            if (args.length < 2) {
                pl.messages().send(p, "msg-usage");
                return true;
            }

            target = pl.getServer().getPlayer(args[0]);

            if (target == null) {
                pl.messages().send(p, "player-not-found", "player", args[0]);
                return true;
            }

            text = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        }

        if (target.equals(p)) {
            pl.messages().send(p, "msg-self");
            return true;
        }

        if (pl.moderation().mute(p.getName()) != null) {
            pl.messages().send(p, "mute-chat", "reason", pl.moderation().mute(p.getName()).reason, "time", "-");
            return true;
        }

        User user = pl.users().get(p);
        User other = pl.users().get(target);

        if (other.msgtoggle) {
            pl.messages().send(p, "msg-disabled", "player", target.getName());
            return true;
        }

        if (other.ignored.contains(p.getName().toLowerCase())) {
            pl.messages().send(p, "msg-ignored", "player", target.getName());
            return true;
        }

        // beide richtungen merken, sonst geht /r nur ein mal
        user.lastPartner = target.getName();
        other.lastPartner = p.getName();

        pl.messages().send(p, "msg-sent", "player", target.getName(), "message", text);
        pl.messages().send(target, "msg-received", "player", p.getName(), "message", text);

        for (Player spy : pl.getServer().getOnlinePlayers()) {
            if (!spy.equals(p) && !spy.equals(target) && pl.users().get(spy).socialspy) {
                pl.messages().send(spy, "socialspy-msg", "player", p.getName(), "target", target.getName(), "message", text);
            }
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (!reply && args.length == 1) {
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
