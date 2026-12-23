package de.consolecrafter.cessentials;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class Messages {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private final CEssentials plugin;
    private YamlConfiguration config;

    public Messages(CEssentials plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }

        config = YamlConfiguration.loadConfiguration(file);
    }

    // key als fallback für chat dbg
    public Component get(String key, String... replacements) {
        return build(config.getString(key, key), replacements);
    }

    public void send(CommandSender sender, String key, String... replacements) {
        sender.sendMessage(get(key, replacements));
    }

    public String raw(String key) {
        return config.getString(key, key);
    }

    // ohne prefix, für texte die mitten in einer zeile landen
    public String plain(String key) {
        return raw(key).replace("{prefix}", "").trim();
    }

    // mehrzeilige nachricht als ein component, für kick und ban screens
    public Component lines(String key, String... replacements) {
        return build(String.join("\n", config.getStringList(key)), replacements);
    }

    // rohe zeilen für die webhooks, discord macht das markdown selber
    public List<String> rawList(String key, String... replacements) {
        List<String> out = new ArrayList<>();

        for (String line : config.getStringList(key)) {
            String text = line.replace("{prefix}", "");

            for (int i = 0; i + 1 < replacements.length; i += 2) {
                text = text.replace("{" + replacements[i] + "}", replacements[i + 1]);
            }

            out.add(text);
        }

        return out;
    }

    public void list(CommandSender sender, String key) {
        for (String line : config.getStringList(key)) {
            sender.sendMessage(build(line));
        }
    }

    private Component build(String msg, String... replacements) {
        String text = msg.replace("{prefix}", config.getString("prefix", ""));

        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }

        return SERIALIZER.deserialize(text);
    }
}
