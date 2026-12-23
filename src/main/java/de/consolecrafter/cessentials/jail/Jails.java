package de.consolecrafter.cessentials.jail;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class Jails {

    private final CEssentials pl;
    private final File file;
    private final Map<String, Jail> jails = new LinkedHashMap<>();
    private YamlConfiguration cfg;

    public Jails(CEssentials pl) {
        this.pl = pl;
        this.file = new File(pl.getDataFolder(), "jails.yml");
        this.cfg = YamlConfiguration.loadConfiguration(file);
        load();
    }

    public void reload() {
        jails.clear();
        cfg = YamlConfiguration.loadConfiguration(file);
        load();
    }

    public void create(String name, Location a, Location b) {
        Jail jail = new Jail();
        jail.name = name;
        jail.world = a.getWorld().getName();
        jail.minX = Math.min(a.getX(), b.getX());
        jail.minY = Math.min(a.getY(), b.getY());
        jail.minZ = Math.min(a.getZ(), b.getZ());
        jail.maxX = Math.max(a.getX(), b.getX());
        jail.maxY = Math.max(a.getY(), b.getY());
        jail.maxZ = Math.max(a.getZ(), b.getZ());
        jails.put(name.toLowerCase(), jail);
        save();
    }

    public boolean delete(String name) {
        if (jails.remove(name.toLowerCase()) == null) {
            return false;
        }

        save();
        return true;
    }

    public Jail get(String name) {
        return name == null ? null : jails.get(name.toLowerCase());
    }

    public Collection<Jail> all() {
        return jails.values();
    }

    // erster jail in der liste, falls beim /jail keiner angegeben wurde
    public String first() {
        return jails.isEmpty() ? null : jails.values().iterator().next().name;
    }

    public boolean inside(Jail jail, Location loc) {
        if (!jail.world.equals(loc.getWorld().getName())) {
            return false;
        }

        return loc.getX() >= jail.minX && loc.getX() <= jail.maxX + 1
                && loc.getY() >= jail.minY && loc.getY() <= jail.maxY + 1
                && loc.getZ() >= jail.minZ && loc.getZ() <= jail.maxZ + 1;
    }

    // mitte der zelle, ein block über dem boden
    public Location center(Jail jail) {
        World world = pl.getServer().getWorld(jail.world);

        if (world == null) {
            return null;
        }

        return new Location(world,
                (jail.minX + jail.maxX) / 2 + 0.5,
                jail.minY + 1,
                (jail.minZ + jail.maxZ) / 2 + 0.5);
    }

    private void load() {
        ConfigurationSection root = cfg.getConfigurationSection("jails");

        if (root == null) {
            return;
        }

        for (String key : root.getKeys(false)) {
            String path = "jails." + key;

            Jail jail = new Jail();
            jail.name = cfg.getString(path + ".name", key);
            jail.world = cfg.getString(path + ".world", "world");
            jail.minX = cfg.getDouble(path + ".min-x");
            jail.minY = cfg.getDouble(path + ".min-y");
            jail.minZ = cfg.getDouble(path + ".min-z");
            jail.maxX = cfg.getDouble(path + ".max-x");
            jail.maxY = cfg.getDouble(path + ".max-y");
            jail.maxZ = cfg.getDouble(path + ".max-z");
            jails.put(key, jail);
        }
    }

    private void save() {
        cfg.set("jails", null);

        for (Jail jail : jails.values()) {
            String path = "jails." + jail.name.toLowerCase();
            cfg.set(path + ".name", jail.name);
            cfg.set(path + ".world", jail.world);
            cfg.set(path + ".min-x", jail.minX);
            cfg.set(path + ".min-y", jail.minY);
            cfg.set(path + ".min-z", jail.minZ);
            cfg.set(path + ".max-x", jail.maxX);
            cfg.set(path + ".max-y", jail.maxY);
            cfg.set(path + ".max-z", jail.maxZ);
        }

        try {
            cfg.save(file);
        } catch (IOException e) {
            pl.getLogger().warning("Could not save jails.yml: " + e.getMessage());
        }
    }

    public static class Jail {
        public String name;
        public String world;
        public double minX;
        public double minY;
        public double minZ;
        public double maxX;
        public double maxY;
        public double maxZ;
    }
}
