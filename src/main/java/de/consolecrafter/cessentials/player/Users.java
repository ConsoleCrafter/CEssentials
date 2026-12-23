package de.consolecrafter.cessentials.player;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Users {

    private final CEssentials pl;
    private final File file;
    private YamlConfiguration config;
    private final Map<UUID, User> users = new HashMap<>();

    public Users(CEssentials pl) {
        this.pl = pl;
        this.file = new File(pl.getDataFolder(), "players.yml");
        config = YamlConfiguration.loadConfiguration(file);
        load();
    }

    public User get(Player p) {
        User user = users.get(p.getUniqueId());

        if (user == null) {
            user = new User(p.getUniqueId());
            users.put(p.getUniqueId(), user);
        }

        user.name = p.getName();
        return user;
    }

    public User get(UUID id) {
        User user = users.get(id);

        if (user == null) {
            user = new User(id);
            users.put(id, user);
        }

        return user;
    }

    public java.util.Collection<User> all() {
        return users.values();
    }

    public User find(String name) {
        for (User user : users.values()) {
            if (user.name != null && user.name.equalsIgnoreCase(name)) {
                return user;
            }
        }

        return null;
    }

    public void load() {
        ConfigurationSection section = config.getConfigurationSection("players");

        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            try {
                User user = new User(UUID.fromString(key));
                String path = "players." + key;

                user.name = config.getString(path + ".name");
                user.nick = config.getString(path + ".nick");
                user.ip = config.getString(path + ".ip");
                user.brand = config.getString(path + ".brand");
                user.playtime = config.getLong(path + ".playtime");
                user.firstJoin = config.getLong(path + ".first-join");
                user.lastSeen = config.getLong(path + ".last-seen");
                user.back = pos(config.getString(path + ".back"));
                user.jail = config.getString(path + ".jail");
                user.msgtoggle = config.getBoolean(path + ".msgtoggle");
                user.sb = config.getBoolean(path + ".sb", true);
                user.ignored.addAll(config.getStringList(path + ".ignored"));

                ConfigurationSection homes = config.getConfigurationSection(path + ".homes");

                if (homes != null) {
                    for (String home : homes.getKeys(false)) {
                        Location loc = pos(homes.getString(home));

                        if (loc != null) {
                            user.homes.put(home, loc);
                        }
                    }
                }

                users.put(user.uuid, user);
            } catch (Exception ignored) {
            }
        }
    }

    // alles neu schreiben statt diffen, sind eh nur ein paar spieler
    public void save() {
        config.set("players", null);

        for (User user : users.values()) {
            String path = "players." + user.uuid;

            config.set(path + ".name", user.name);
            config.set(path + ".nick", user.nick);
            config.set(path + ".ip", user.ip);
            config.set(path + ".brand", user.brand);
            config.set(path + ".playtime", user.playtime);
            config.set(path + ".first-join", user.firstJoin);
            config.set(path + ".last-seen", user.lastSeen);
            config.set(path + ".jail", user.jail);
            config.set(path + ".msgtoggle", user.msgtoggle);
            config.set(path + ".sb", user.sb);

            if (!user.ignored.isEmpty()) {
                config.set(path + ".ignored", new ArrayList<>(user.ignored));
            }

            if (user.back != null) {
                config.set(path + ".back", pos(user.back));
            }

            for (Map.Entry<String, Location> home : user.homes.entrySet()) {
                config.set(path + ".homes." + home.getKey(), pos(home.getValue()));
            }
        }

        try {
            config.save(file);
        } catch (IOException e) {
            pl.getLogger().warning("Could not save players.yml: " + e.getMessage());
        }
    }

    public long playtime(User user) {
        return user.playtime + (user.session > 0 ? (System.currentTimeMillis() - user.session) / 1000 : 0);
    }

    // world;x;y;z;yaw;pitch - simpel, aber reicht und ist lesbar
    private String pos(Location loc) {
        return loc.getWorld().getName() + ";" + loc.getX() + ";" + loc.getY() + ";" + loc.getZ() + ";" + loc.getYaw() + ";" + loc.getPitch();
    }

    private Location pos(String text) {
        if (text == null) {
            return null;
        }

        String[] parts = text.split(";");

        if (parts.length < 4) {
            return null;
        }

        World world = pl.getServer().getWorld(parts[0]);

        if (world == null) {
            return null;
        }

        return new Location(world,
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]),
                Double.parseDouble(parts[3]),
                parts.length > 4 ? Float.parseFloat(parts[4]) : 0f,
                parts.length > 5 ? Float.parseFloat(parts[5]) : 0f);
    }
}
