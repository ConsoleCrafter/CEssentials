package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.report.Reports;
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

public class ReportsCommand implements CommandExecutor, TabCompleter {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;

    public ReportsCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.reports.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            return list(sender, args.length > 1 && args[1].equalsIgnoreCase("all"));
        }

        if (args[0].equalsIgnoreCase("all")) {
            return list(sender, true);
        }

        if (args[0].equalsIgnoreCase("close") || args[0].equalsIgnoreCase("done")) {
            if (args.length < 2) {
                pl.messages().send(sender, "reports-usage");
                return true;
            }

            int id = id(args[1]);

            if (!pl.reports().close(id, sender.getName())) {
                pl.messages().send(sender, "reports-unknown", "id", args[1]);
                return true;
            }

            pl.messages().send(sender, "reports-closed", "id", "" + id);
            return true;
        }

        if (args[0].equalsIgnoreCase("tp")) {
            if (!sender.hasPermission("ce.reports.tp")) {
                pl.messages().send(sender, "no-permission");
                return true;
            }

            if (!(sender instanceof Player)) {
                pl.messages().send(sender, "player-only");
                return true;
            }

            if (args.length < 2) {
                pl.messages().send(sender, "reports-usage");
                return true;
            }

            Reports.Report report = pl.reports().get(id(args[1]));

            if (report == null) {
                pl.messages().send(sender, "reports-unknown", "id", args[1]);
                return true;
            }

            Player target = pl.getServer().getPlayer(report.player);

            if (target == null) {
                pl.messages().send(sender, "reports-offline", "player", report.player);
                return true;
            }

            ((Player) sender).teleport(target);
            pl.messages().send(sender, "reports-teleported", "player", target.getName());
            return true;
        }

        pl.messages().send(sender, "reports-usage");
        return true;
    }

    private boolean list(CommandSender sender, boolean all) {
        List<Reports.Report> reports = all ? pl.reports().all() : pl.reports().open();

        if (reports.isEmpty()) {
            pl.messages().send(sender, "reports-none");
            return true;
        }

        pl.messages().send(sender, "reports-header", "count", "" + reports.size());

        for (Reports.Report report : reports) {
            pl.messages().send(sender, "reports-entry", "id", "" + report.id, "player", report.player,
                    "reporter", report.reporter, "reason", report.reason, "world", report.world,
                    "x", "" + (int) report.x, "y", "" + (int) report.y, "z", "" + (int) report.z,
                    "time", DATE.format(new Date(report.time)),
                    "state", report.open ? pl.messages().raw("reports-open") : pl.messages().raw("reports-done"));
        }

        pl.messages().send(sender, "reports-footer");
        return true;
    }

    private int id(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        String typed = args[args.length - 1].toLowerCase();

        if (args.length == 1) {
            for (String sub : Arrays.asList("list", "all", "close", "tp")) {
                if (sub.startsWith(typed)) {
                    out.add(sub);
                }
            }
        }

        if (args.length == 2 && (args[0].equalsIgnoreCase("close") || args[0].equalsIgnoreCase("tp"))) {
            for (Reports.Report report : pl.reports().all()) {
                String id = "" + report.id;

                if (id.startsWith(typed)) {
                    out.add(id);
                }
            }
        }

        return out;
    }
}
