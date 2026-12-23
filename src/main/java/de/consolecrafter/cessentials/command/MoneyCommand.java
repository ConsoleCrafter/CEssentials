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

public class MoneyCommand implements CommandExecutor, TabCompleter {

    private final CEssentials pl;
    private final String action;

    public MoneyCommand(CEssentials pl, String action) {
        this.pl = pl;
        this.action = action;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!pl.money().enabled()) {
            pl.messages().send(sender, "economy-disabled");
            return true;
        }

        if (action.equals("eco")) {
            if (!sender.hasPermission("ce.eco.use")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }

            if (args.length < 3) {
                pl.messages().send(sender, "eco-usage");
                return true;
            }

            Player target = pl.getServer().getPlayer(args[1]);

            if (target == null) {
                pl.messages().send(sender, "player-not-found", "player", args[1]);
                return true;
            }

            double amount;

            try {
                amount = Double.parseDouble(args[2]);
            } catch (NumberFormatException e) {
                pl.messages().send(sender, "eco-usage");
                return true;
            }

            String sub = args[0].toLowerCase();

            if (sub.equals("give")) {
                pl.money().add(target, amount);
            } else if (sub.equals("take")) {
                pl.money().take(target, amount);
            } else if (sub.equals("set")) {
                pl.money().set(target, amount);
            } else {
                pl.messages().send(sender, "eco-usage");
                return true;
            }

            pl.messages().send(sender, "eco-done", "player", target.getName(), "balance", pl.money().format(pl.money().get(target)));
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;

        // pay und money hängen zusammen, eco ist der admin kram
        if (action.equals("pay")) {
            if (args.length < 2) {
                pl.messages().send(p, "pay-usage");
                return true;
            }

            Player target = pl.getServer().getPlayer(args[0]);

            if (target == null) {
                pl.messages().send(p, "player-not-found", "player", args[0]);
                return true;
            }

            if (target.equals(p)) {
                pl.messages().send(p, "pay-self");
                return true;
            }

            double amount;

            try {
                amount = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                pl.messages().send(p, "pay-usage");
                return true;
            }

            if (amount <= 0) {
                pl.messages().send(p, "pay-usage");
                return true;
            }

            if (!pl.money().take(p, amount)) {
                pl.messages().send(p, "no-money", "cost", pl.money().format(amount));
                return true;
            }

            pl.money().add(target, amount);
            pl.messages().send(p, "pay-sent", "player", target.getName(), "amount", pl.money().format(amount));
            pl.messages().send(target, "pay-received", "player", p.getName(), "amount", pl.money().format(amount));
            return true;
        }

        Player target = p;

        // /money <spieler> nur mit ce.money.other
        if (args.length > 0) {
            if (!sender.hasPermission("ce.money.other")) {
                pl.messages().send(p, "no-permission");
                return true;
            }

            target = pl.getServer().getPlayer(args[0]);

            if (target == null) {
                pl.messages().send(p, "player-not-found", "player", args[0]);
                return true;
            }
        }

        pl.messages().send(p, "money", "player", target.getName(), "balance", pl.money().format(pl.money().get(target)));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();

        if (action.equals("eco") && args.length == 1) {
            for (String sub : Arrays.asList("give", "take", "set")) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    out.add(sub);
                }
            }
        }

        return out;
    }
}
