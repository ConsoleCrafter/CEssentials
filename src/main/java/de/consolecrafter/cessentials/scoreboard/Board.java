package de.consolecrafter.cessentials.scoreboard;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class Board implements Listener {

    private final CEssentials plugin;
    private final HashMap<UUID, Scoreboard> boards = new HashMap<>();
    private BukkitTask task;

    public Board(CEssentials plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (!plugin.getConfig().getBoolean("scoreboard.enabled", false)) {
            return;
        }

        long ticks = Math.max(1L, plugin.getConfig().getLong("scoreboard.update-interval", 20L));
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                apply(p);
            }
        }, 0L, ticks);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }

        boards.clear();
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }

    public void apply(Player p) {
        if (!plugin.getConfig().getBoolean("scoreboard.enabled", false)) {
            return;
        }

        if (!plugin.users().get(p).sb) {
            return;
        }

        List<String> lines = plugin.getConfig().getStringList("scoreboard.lines");
        Scoreboard board = boards.get(p.getUniqueId());

        if (board == null || board.getTeams().size() != lines.size()) {
            board = create(p, lines);
            boards.put(p.getUniqueId(), board);
        }

        // nach /sb an oder nem relog wieder draufsetzen
        if (p.getScoreboard() != board) {
            p.setScoreboard(board);
        }

        Objective obj = board.getObjective("cessentials");
        Component title = plugin.placeholders().of(p, plugin.getConfig().getString("scoreboard.title", ""));

        if (!title.equals(obj.displayName())) {
            obj.displayName(title);
        }

        int score = lines.size();
        for (String line : lines) {
            board.getTeam("line" + score).prefix(plugin.placeholders().of(p, line));
            score--;
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        apply(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        boards.remove(e.getPlayer().getUniqueId());
    }

    private Scoreboard create(Player p, List<String> lines) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = board.registerNewObjective("cessentials", Criteria.DUMMY,
                plugin.placeholders().of(p, plugin.getConfig().getString("scoreboard.title", "")));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        // rote zahlen rechts weg, geht nur über die paper api
        try {
            Class<?> format = Class.forName("io.papermc.paper.scoreboard.numbers.NumberFormat");
            Objective.class.getMethod("numberFormat", format).invoke(obj, format.getMethod("blank").invoke(null));
        } catch (Exception ignored) {
        }

        // pro zeile ein eigener entry, sonst kann man keine doppelten zeilen haben
        int score = lines.size();
        for (int i = 0; i < lines.size(); i++) {
            String entry = "§" + Integer.toHexString(score % 16) + "§" + Integer.toHexString(score / 16) + "§r";
            Team team = board.registerNewTeam("line" + score);
            team.addEntry(entry);
            obj.getScore(entry).setScore(score);
            score--;
        }

        return board;
    }
}
