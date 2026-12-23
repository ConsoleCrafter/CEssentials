package de.consolecrafter.cessentials.player;

import org.bukkit.Location;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class User {

    public final UUID uuid;
    public String name;
    public final Map<String, Location> homes = new LinkedHashMap<>();
    public String nick;
    public String lastPartner;
    public String ip;
    public String brand;
    public Location back;
    public long playtime;
    public long firstJoin;
    public long lastSeen;
    public boolean tptoggle;
    public boolean socialspy;
    public boolean god;
    public boolean frozen;
    public boolean afk;
    public boolean vanish;
    public boolean msgtoggle;
    public boolean sb = true;
    public String jail;
    public final java.util.Set<String> ignored = new java.util.HashSet<>();
    public long session;

    public User(UUID uuid) {
        this.uuid = uuid;
    }
}
