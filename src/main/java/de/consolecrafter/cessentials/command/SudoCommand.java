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

public class SudoCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;

    public SudoCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.sudo.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length < 2) {
            pl.messages().send(sender, "sudo-usage");
            return true;
        }

        Player target = pl.getServer().getPlayer(args[0]);

        if (target == null) {
            pl.messages().send(sender, "player-not-found", "player", args[0]);
            return true;
        }

        String text = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        // mit / davor als command, ohne als ganz normale nachricht
        if (text.startsWith("/")) {
            pl.getServer().dispatchCommand(target, text.substring(1));
        } else {
            target.chat(text);
        }

        pl.messages().send(sender, "sudo-done", "player", target.getName(), "text", text);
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
