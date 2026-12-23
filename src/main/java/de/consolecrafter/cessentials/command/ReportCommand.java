package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.report.Reports;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ReportCommand implements CommandExecutor, TabCompleter {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;
    private final Map<UUID, Long> last = new HashMap<>();

    public ReportCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.report.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!pl.getConfig().getBoolean("reports.enabled", true)) {
            pl.messages().send(sender, "report-off");
            return true;
        }

        if (args.length < 2) {
            pl.messages().send(sender, "report-usage");
            return true;
        }

        String name = args[0];
        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        Player target = pl.getServer().getPlayer(name);

        if (target != null && target.equals(sender)) {
            pl.messages().send(sender, "report-self");
            return true;
        }

        if (target != null && target.hasPermission("ce.report.notify")) {
            pl.messages().send(sender, "report-staff");
            return true;
        }

        long cooldown = pl.getConfig().getLong("reports.cooldown", 60L) * 1000L;
        long now = System.currentTimeMillis();

        if (sender instanceof Player) {
            long wait = last.getOrDefault(((Player) sender).getUniqueId(), 0L) + cooldown - now;

            if (wait > 0) {
                pl.messages().send(sender, "report-cooldown", "time", "" + (wait / 1000L + 1));
                return true;
            }

            last.put(((Player) sender).getUniqueId(), now);
        }

        Reports.Report report = pl.reports().add(name, sender.getName(), reason,
                target != null ? target.getLocation() : null);

        pl.messages().send(sender, "report-sent", "player", name);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("ce.report.notify")) {
                pl.messages().send(staff, "report-notify", "id", "" + report.id, "player", name,
                        "reporter", sender.getName(), "reason", reason, "world", report.world,
                        "x", "" + (int) report.x, "y", "" + (int) report.y, "z", "" + (int) report.z);
            }
        }

        pl.webhook().send("reports", pl.messages().rawList("webhook-report",
                "id", "" + report.id, "player", name, "reporter", sender.getName(), "reason", reason,
                "world", report.world, "x", "" + (int) report.x, "y", "" + (int) report.y, "z", "" + (int) report.z,
                "time", DATE.format(new Date(report.time))));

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
        }

        if (args.length == 2) {
            for (String reason : pl.getConfig().getStringList("reports.reasons")) {
                if (reason.toLowerCase().startsWith(typed)) {
                    out.add(reason);
                }
            }
        }

        return out;
    }
}
