package de.consolecrafter.cessentials.warp;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Warps {

    private final CEssentials plugin;
    private final File file;
    private YamlConfiguration config;

    public Warps(CEssentials plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "warps.yml");
        config = YamlConfiguration.loadConfiguration(file);
    }

    public void reload() {
        config = YamlConfiguration.loadConfiguration(file);
    }

    public Location get(String name) {
        String path = "warps." + name.toLowerCase();
        World world = plugin.getServer().getWorld(config.getString(path + ".world", ""));

        // welt gibts nicht mehr (gelöscht/umbenannt) - dann ist der warp halt kaputt
        if (world == null) {
            return null;
        }

        return new Location(world,
                config.getDouble(path + ".x"),
                config.getDouble(path + ".y"),
                config.getDouble(path + ".z"),
                (float) config.getDouble(path + ".yaw"),
                (float) config.getDouble(path + ".pitch"));
    }

    public boolean exists(String name) {
        return config.isConfigurationSection("warps." + name.toLowerCase());
    }

    public void set(String name, Location loc) {
        String path = "warps." + name.toLowerCase();
        config.set(path + ".world", loc.getWorld().getName());
        config.set(path + ".x", loc.getX());
        config.set(path + ".y", loc.getY());
        config.set(path + ".z", loc.getZ());
        config.set(path + ".yaw", loc.getYaw());
        config.set(path + ".pitch", loc.getPitch());
        save();
    }

    public void remove(String name) {
        config.set("warps." + name.toLowerCase(), null);
        save();
    }

    public List<String> names() {
        if (config.getConfigurationSection("warps") == null) {
            return new ArrayList<>();
        }

        return new ArrayList<>(config.getConfigurationSection("warps").getKeys(false));
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save warps.yml: " + e.getMessage());
        }
    }
}
