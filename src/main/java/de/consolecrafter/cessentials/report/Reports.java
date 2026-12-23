package de.consolecrafter.cessentials.report;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Reports {

    private final CEssentials pl;
    private final File file;
    private YamlConfiguration cfg;
    private final List<Report> list = new ArrayList<>();

    public Reports(CEssentials pl) {
        this.pl = pl;
        this.file = new File(pl.getDataFolder(), "reports.yml");
        load();
    }

    public void reload() {
        list.clear();
        load();
    }

    public Report add(String player, String reporter, String reason, Location where) {
        Report r = new Report();
        r.id = nextId();
        r.player = player;
        r.reporter = reporter;
        r.reason = reason;
        r.world = where == null ? "-" : where.getWorld().getName();
        r.x = where == null ? 0 : Math.round(where.getX());
        r.y = where == null ? 0 : Math.round(where.getY());
        r.z = where == null ? 0 : Math.round(where.getZ());
        r.time = System.currentTimeMillis();

        list.add(r);
        save();
        return r;
    }

    public Report get(int id) {
        for (Report r : list) {
            if (r.id == id) {
                return r;
            }
        }

        return null;
    }

    public boolean close(int id, String by) {
        Report r = get(id);

        if (r == null || !r.open) {
            return false;
        }

        r.open = false;
        r.closed = by;
        save();
        return true;
    }

    public List<Report> all() {
        return list;
    }

    public List<Report> open() {
        List<Report> out = new ArrayList<>();

        for (Report r : list) {
            if (r.open) {
                out.add(r);
            }
        }

        return out;
    }

    private int nextId() {
        int id = 1;

        for (Report r : list) {
            id = Math.max(id, r.id + 1);
        }

        return id;
    }

    private void load() {
        cfg = YamlConfiguration.loadConfiguration(file);

        for (String key : cfg.getKeys(false)) {
            ConfigurationSection sec = cfg.getConfigurationSection(key);

            if (sec == null) {
                continue;
            }

            try {
                Report r = new Report();
                r.id = Integer.parseInt(key);
                r.player = sec.getString("player", "?");
                r.reporter = sec.getString("reporter", "?");
                r.reason = sec.getString("reason", "?");
                r.world = sec.getString("world", "-");
                r.x = sec.getDouble("x");
                r.y = sec.getDouble("y");
                r.z = sec.getDouble("z");
                r.time = sec.getLong("time");
                r.open = sec.getBoolean("open", true);
                r.closed = sec.getString("closed");
                list.add(r);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private void save() {
        for (String key : cfg.getKeys(false)) {
            cfg.set(key, null);
        }

        for (Report r : list) {
            String path = "" + r.id;
            cfg.set(path + ".player", r.player);
            cfg.set(path + ".reporter", r.reporter);
            cfg.set(path + ".reason", r.reason);
            cfg.set(path + ".world", r.world);
            cfg.set(path + ".x", r.x);
            cfg.set(path + ".y", r.y);
            cfg.set(path + ".z", r.z);
            cfg.set(path + ".time", r.time);
            cfg.set(path + ".open", r.open);
            cfg.set(path + ".closed", r.closed);
        }

        try {
            cfg.save(file);
        } catch (IOException e) {
            pl.getLogger().warning("could not save reports.yml: " + e.getMessage());
        }
    }

    public static class Report {

        public int id;
        public String player;
        public String reporter;
        public String reason;
        public String world;
        public double x;
        public double y;
        public double z;
        public long time;
        public boolean open = true;
        public String closed;
    }
}
