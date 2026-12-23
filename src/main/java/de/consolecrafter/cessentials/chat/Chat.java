package de.consolecrafter.cessentials.chat;

import de.consolecrafter.cessentials.CEssentials;
import de.consolecrafter.cessentials.placeholder.LuckPermsHook;
import de.consolecrafter.cessentials.placeholder.PapiHook;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Chat implements Listener {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();
    private static final Pattern HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private final CEssentials pl;
    private final boolean lp;
    private final boolean ph;

    public Chat(CEssentials pl) {
        this.pl = pl;
        this.lp = pl.getServer().getPluginManager().getPlugin("LuckPerms") != null;
        this.ph = pl.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        if (!pl.getConfig().getBoolean("chat.enabled", false)) {
            return;
        }

        Player p = e.getPlayer();
        String fmt = fmt(p);
        Component msg = LEGACY.deserialize(clean(p, LEGACY.serialize(e.message())));

        e.message(msg);
        e.renderer((source, sourceDisplayName, m, viewer) -> line(fmt, m));
    }

    // paper hängt das als unsigned content an, deshalb das komplette format bauen und nicht nur prefix
    private Component line(String fmt, Component msg) {
        String[] parts = fmt.split("\\{message}", -1);
        Component out = LEGACY.deserialize(parts[0]);

        for (int i = 1; i < parts.length; i++) {
            out = out.append(msg).append(LEGACY.deserialize(parts[i]));
        }

        return out;
    }

    private String fmt(Player p) {
        // gruppen format schlägt das globale, sonst default
        String group = lp ? LuckPermsHook.group(p) : "";
        String f = pl.getConfig().getString("chat.group-formats." + group,
                pl.getConfig().getString("chat.format", "{prefix}{name}&r: {message}"));

        f = f
                .replace("{prefix}", lp ? LuckPermsHook.prefix(p) : "")
                .replace("{suffix}", lp ? LuckPermsHook.suffix(p) : "")
                .replace("{prefixes}", lp ? LuckPermsHook.prefixes(p) : "")
                .replace("{suffixes}", lp ? LuckPermsHook.suffixes(p) : "")
                .replace("{username-color}", lp ? LuckPermsHook.meta(p, "username-color") : "")
                .replace("{message-color}", lp ? LuckPermsHook.meta(p, "message-color") : "")
                .replace("{world}", p.getWorld().getName())
                .replace("{name}", p.getName())
                .replace("{displayname}", LEGACY.serialize(p.displayName()));

        f = hex(f);

        if (ph) {
            f = PapiHook.apply(p, f);
        }

        return colorize(f);
    }

    // wer keine perm hat, verliert nur die codes und nicht die ganze nachricht
    private String clean(Player p, String msg) {
        boolean colors = p.hasPermission("ce.colorcodes.use");
        boolean rgb = p.hasPermission("ce.rgbcodes.use");

        if (colors && rgb) {
            return colorize(hex(msg));
        }

        if (colors) {
            return colorize(noHex(msg));
        }

        if (rgb) {
            return noColors(hex(msg));
        }

        return noColors(noHex(msg));
    }

    private String colorize(String text) {
        char[] b = text.toCharArray();

        for (int i = 0; i < b.length - 1; i++) {
            if (b[i] == '&' && "0123456789abcdefklmnorx".indexOf(Character.toLowerCase(b[i + 1])) >= 0) {
                b[i] = '§';
                b[i + 1] = Character.toLowerCase(b[i + 1]);
            }
        }

        return new String(b);
    }

    private String hex(String text) {
        Matcher m = HEX.matcher(text);
        StringBuffer buf = new StringBuffer();

        while (m.find()) {
            StringBuilder out = new StringBuilder("§x");
            for (char c : m.group(1).toCharArray()) {
                out.append('§').append(c);
            }
            m.appendReplacement(buf, out.toString());
        }

        return m.appendTail(buf).toString();
    }

    private String noColors(String text) {
        return text.replaceAll("&[0-9a-fA-Fk-oK-OrR]", "");
    }

    private String noHex(String text) {
        return text.replaceAll("&#[0-9a-fA-F]{6}", "").replaceAll("&x(&[0-9a-fA-F]){6}", "");
    }
}
