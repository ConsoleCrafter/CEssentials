package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class GamemodeCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final GameMode fixed;

    public GamemodeCommand(CEssentials pl, GameMode fixed) {
        this.pl = pl;
        this.fixed = fixed;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.gamemode.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        GameMode mode = fixed;
        int next = 0;

        if (mode == null) {
            if (args.length == 0) {
                pl.messages().send(sender, "gamemode-usage");
                return true;
            }

            mode = gm(args[0]);
            if (mode == null) {
                pl.messages().send(sender, "gamemode-unknown", "mode", args[0]);
                return true;
            }

            next = 1;
        }

        Player target;

        if (args.length > next) {
            target = pl.getServer().getPlayer(args[next]);

            if (target == null) {
                pl.messages().send(sender, "player-not-found", "player", args[next]);
                return true;
            }

            if (!target.equals(sender) && !sender.hasPermission("ce.gamemode.other")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            pl.messages().send(sender, "player-only");
            return true;
        }

        target.setGameMode(mode);

        if (target.equals(sender)) {
            pl.messages().send(sender, "gamemode-self", "mode", mode.name().toLowerCase());
        } else {
            pl.messages().send(sender, "gamemode-other", "player", target.getName(), "mode", mode.name().toLowerCase());
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (fixed == null && args.length == 1) {
            for (String mode : new String[]{"survival", "creative", "adventure", "spectator"}) {
                if (mode.startsWith(args[0].toLowerCase())) {
                    out.add(mode);
                }
            }
        } else if (args.length == (fixed == null ? 2 : 1)) {
            String typed = args[args.length - 1].toLowerCase();

            for (Player p : pl.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(typed)) {
                    out.add(p.getName());
                }
            }
        }

        return out;
    }

    private GameMode gm(String arg) {
        switch (arg.toLowerCase()) {
            case "0": case "s": case "survival":
                return GameMode.SURVIVAL;
            case "1": case "c": case "creative":
                return GameMode.CREATIVE;
            case "2": case "a": case "adventure":
                return GameMode.ADVENTURE;
            case "3": case "sp": case "spectator":
                return GameMode.SPECTATOR;
            default:
                return null;
        }
    }
}
