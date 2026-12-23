package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.player.User;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class NickCommand implements CommandExecutor {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private final CEssentials pl;

    public NickCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.nick.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            pl.messages().send(sender, "nick-usage");
            return true;
        }

        Player target;
        String name;

        if (args.length > 1) {
            if (!sender.hasPermission("ce.nick.other")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }

            target = pl.getServer().getPlayer(args[0]);

            if (target == null) {
                pl.messages().send(sender, "player-not-found", "player", args[0]);
                return true;
            }

            name = args[1];
        } else {
            if (!(sender instanceof Player p)) {
                pl.messages().send(sender, "player-only");
                return true;
            }

            target = p;
            name = args[0];
        }

        User user = pl.users().get(target);

        if (name.equalsIgnoreCase("off")) {
            user.nick = null;
            target.displayName(null); // null = wieder normaler name
            pl.users().save();
            pl.tablist().apply(target);
            pl.messages().send(sender, "nick-off", "player", target.getName());
            return true;
        }

        if (!target.equals(sender) && !pl.money().charge(target, "nick")) {
            return true;
        }

        // ohne ce.nick.color fliegen die codes raus, sonst kann sich jeder admin faken
        if (!sender.hasPermission("ce.nick.color")) {
            name = name.replaceAll("&[0-9a-fk-or]", "");
        }

        user.nick = name;
        target.displayName(SERIALIZER.deserialize(name));
        pl.users().save();
        pl.tablist().apply(target);
        pl.messages().send(sender, "nick-set", "player", target.getName(), "name", name);
        return true;
    }
}
