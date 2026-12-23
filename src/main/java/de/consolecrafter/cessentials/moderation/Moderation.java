package de.consolecrafter.cessentials.moderation;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Moderation {

    private final CEssentials pl;
    private final File bansFile;
    private final File mutesFile;
    private final File kicksFile;
    private final File warnsFile;
    private final Map<String, Ban> bans = new LinkedHashMap<>();
    private final Map<String, Ban> mutes = new LinkedHashMap<>();
    private final List<Ban> kicks = new ArrayList<>();
    private YamlConfiguration warns;

    public Moderation(CEssentials pl) {
        this.pl = pl;
        this.bansFile = new File(pl.getDataFolder(), "bans.txt");
        this.mutesFile = new File(pl.getDataFolder(), "mutes.txt");
        this.kicksFile = new File(pl.getDataFolder(), "kicks.txt");
        this.warnsFile = new File(pl.getDataFolder(), "warns.yml");
        this.warns = YamlConfiguration.loadConfiguration(warnsFile);
        load();
    }

    public void reload() {
        bans.clear();
        mutes.clear();
        kicks.clear();
        load();
        warns = YamlConfiguration.loadConfiguration(warnsFile);
    }

    public void ban(String name, String reason, long expires, String by) {
        bans.put(name.toLowerCase(), make(name, reason, expires, by));
        save(bansFile, bans.values());
    }

    public boolean unban(String name) {
        if (bans.remove(name.toLowerCase()) == null) {
            return false;
        }

        save(bansFile, bans.values());
        return true;
    }

    // abgelaufene tempbans fliegen beim nachschauen raus
    public Ban ban(String name) {
        return get(bans, name);
    }

    public Collection<Ban> bans() {
        return bans.values();
    }

    public void mute(String name, String reason, long expires, String by) {
        mutes.put(name.toLowerCase(), make(name, reason, expires, by));
        save(mutesFile, mutes.values());
    }

    public boolean unmute(String name) {
        if (mutes.remove(name.toLowerCase()) == null) {
            return false;
        }

        save(mutesFile, mutes.values());
        return true;
    }

    public Ban mute(String name) {
        return get(mutes, name);
    }

    public Collection<Ban> mutes() {
        return mutes.values();
    }

    public void kick(String name, String reason, String by) {
        kicks.add(make(name, reason, 0, by));
        save(kicksFile, kicks);
    }

    public List<Ban> kicks() {
        return kicks;
    }

    public void warn(String name, String reason, String by) {
        List<String> list = new ArrayList<>(warns.getStringList("warns." + name.toLowerCase()));
        list.add(reason + " (" + by + ")");
        warns.set("warns." + name.toLowerCase(), list);
        flush();
    }

    public List<String> warnings(String name) {
        return warns.getStringList("warns." + name.toLowerCase());
    }

    public boolean clear(String name) {
        if (warnings(name).isEmpty()) {
            return false;
        }

        warns.set("warns." + name.toLowerCase(), null);
        flush();
        return true;
    }

    private Ban get(Map<String, Ban> map, String name) {
        Ban ban = map.get(name.toLowerCase());

        if (ban != null && ban.expires > 0 && ban.expires < System.currentTimeMillis()) {
            map.remove(name.toLowerCase());
            return null;
        }

        return ban;
    }

    private Ban make(String name, String reason, long expires, String by) {
        Ban ban = new Ban();
        ban.name = name;
        ban.reason = reason.replace("|", "/");
        ban.expires = expires;
        ban.by = by;
        ban.time = System.currentTimeMillis();
        return ban;
    }

    private void load() {
        for (Ban ban : read(bansFile)) {
            bans.put(ban.name.toLowerCase(), ban);
        }

        for (Ban ban : read(mutesFile)) {
            mutes.put(ban.name.toLowerCase(), ban);
        }

        kicks.addAll(read(kicksFile));
    }

    // zeile ist name|reason|expires|by|time, alte dateien haben die time nicht
    private List<Ban> read(File file) {
        List<Ban> out = new ArrayList<>();

        if (!file.exists()) {
            return out;
        }

        try {
            for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                String[] parts = line.split("\\|");

                if (parts.length < 4) {
                    continue;
                }

                Ban ban = new Ban();
                ban.name = parts[0];
                ban.reason = parts[1];
                ban.expires = Long.parseLong(parts[2]);
                ban.by = parts[3];
                ban.time = parts.length > 4 ? Long.parseLong(parts[4]) : 0;
                out.add(ban);
            }
        } catch (Exception e) {
            pl.getLogger().warning("Could not read " + file.getName() + ": " + e.getMessage());
        }

        return out;
    }

    // datei komplett neu schreiben, sind eh nur ein paar zeilen
    private void save(File file, Collection<Ban> entries) {
        List<String> lines = new ArrayList<>();

        for (Ban ban : entries) {
            lines.add(ban.name + "|" + ban.reason + "|" + ban.expires + "|" + ban.by + "|" + ban.time);
        }

        try {
            Files.write(file.toPath(), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            pl.getLogger().warning("Could not save " + file.getName() + ": " + e.getMessage());
        }
    }

    private void flush() {
        try {
            warns.save(warnsFile);
        } catch (IOException e) {
            pl.getLogger().warning("Could not save warns.yml: " + e.getMessage());
        }
    }

    public static class Ban {
        public String name;
        public String reason;
        public long expires;
        public String by;
        public long time;
    }
}
