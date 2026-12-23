package de.consolecrafter.cessentials.moderation;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Ids {

    private final CEssentials pl;
    private final File file;
    private YamlConfiguration cfg;

    public Ids(CEssentials pl) {
        this.pl = pl;
        this.file = new File(pl.getDataFolder(), "ids.yml");
        reload();
    }

    public void reload() {
        if (!file.exists()) {
            pl.saveResource("ids.yml", false);
        }

        cfg = YamlConfiguration.loadConfiguration(file);
    }

    public boolean on() {
        return pl.getConfig().getBoolean("moderation.ids", false);
    }

    public Entry get(String type, String id) {
        ConfigurationSection sec = cfg.getConfigurationSection(type);

        if (sec == null || !sec.isConfigurationSection(id)) {
            return null;
        }

        String reason = sec.getString(id + ".reason", "?");

        return new Entry(id, reason, Durations.ms(sec.getString(id + ".time", "")));
    }

    public List<String> list(String type) {
        ConfigurationSection sec = cfg.getConfigurationSection(type);

        if (sec == null) {
            return new ArrayList<>();
        }

        List<String> out = new ArrayList<>(sec.getKeys(false));
        Collections.sort(out, (a, b) -> Integer.compare(num(a), num(b)));
        return out;
    }

    private static int num(String id) {
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            return 999;
        }
    }

    public static class Entry {

        public final String id;
        public final String reason;
        public final long time;

        public Entry(String id, String reason, long time) {
            this.id = id;
            this.reason = reason;
            this.time = time;
        }
    }
}
