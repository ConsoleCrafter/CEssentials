package de.consolecrafter.cessentials.placeholder;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Placeholders {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final CEssentials plugin;
    private final boolean papi;
    private final boolean luckPerms;

    public Placeholders(CEssentials plugin) {
        this.plugin = plugin;
        // einmal beim start checken reicht, nachinstallieren = restart
        this.papi = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
        this.luckPerms = Bukkit.getPluginManager().getPlugin("LuckPerms") != null;
    }

    public Component of(Player p, String text) {
        return SERIALIZER.deserialize(apply(p, text));
    }

    public String apply(Player p, String text) {
        text = text.replace("[online]", plugin.getConfig().getString("placeholders.online", "&f{value}")
                .replace("{value}", "" + Bukkit.getOnlinePlayers().size()));
        text = text.replace("[max]", plugin.getConfig().getString("placeholders.max", "&f{value}")
                .replace("{value}", "" + Bukkit.getMaxPlayers()));
        text = text.replace("[ping]", plugin.getConfig().getString("placeholders.ping", "&f{value}")
                .replace("{value}", "" + (p == null ? 0 : p.getPing())));
        text = text.replace("[tps]", "" + (Math.round(Bukkit.getTPS()[0] * 10) / 10.0));
        text = text.replace("[time]", LocalTime.now().format(TIME));
        text = text.replace("[date]", LocalDate.now().format(DATE));
        text = text.replace("[server]", plugin.getConfig().getString("server-name", ""));

        if (p == null) {
            return text;
        }

        text = text.replace("[prefix]", luckPerms ? LuckPermsHook.prefix(p) : "");
        text = text.replace("[player]", p.getName());
        text = text.replace("[displayname]", LegacyComponentSerializer.legacySection().serialize(p.displayName()));
        text = text.replace("[world]", p.getWorld().getName());
        text = text.replace("[health]", "" + Math.round(p.getHealth()));
        text = text.replace("[food]", "" + p.getFoodLevel());
        text = text.replace("[level]", "" + p.getLevel());

        if (plugin.money() != null && plugin.money().enabled()) {
            text = text.replace("[money]", plugin.getConfig().getString("placeholders.money", "&a{value}")
                    .replace("{value}", plugin.money().format(plugin.money().get(p))));
        } else {
            text = text.replace("[money]", "");
        }

        if (papi) {
            text = PapiHook.apply(p, text);
        }

        return text;
    }
}
