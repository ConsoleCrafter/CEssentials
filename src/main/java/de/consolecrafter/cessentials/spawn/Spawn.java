package de.consolecrafter.cessentials.spawn;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

// spawn hat absichtlich ne eigene datei, ist kein warp und soll /delwarp nicht in die quere kommen
public class Spawn {

    private final CEssentials plugin;
    private final File file;
    private YamlConfiguration config;

    public Spawn(CEssentials plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "spawn.yml");
        config = YamlConfiguration.loadConfiguration(file);
    }

    public void reload() {
        config = YamlConfiguration.loadConfiguration(file);
    }

    public Location get() {
        World world = plugin.getServer().getWorld(config.getString("world", ""));

        if (world == null) {
            return null;
        }

        return new Location(world,
                config.getDouble("x"),
                config.getDouble("y"),
                config.getDouble("z"),
                (float) config.getDouble("yaw"),
                (float) config.getDouble("pitch"));
    }

    public void set(Location loc) {
        config.set("world", loc.getWorld().getName());
        config.set("x", loc.getX());
        config.set("y", loc.getY());
        config.set("z", loc.getZ());
        config.set("yaw", loc.getYaw());
        config.set("pitch", loc.getPitch());

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save spawn.yml: " + e.getMessage());
        }
    }
}
