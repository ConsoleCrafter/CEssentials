package de.consolecrafter.cessentials.chat;

import de.consolecrafter.cessentials.CEssentials;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

public final class ChatFilter implements Listener {

    private static final Pattern AD = Pattern.compile("(?i)([a-z0-9-]+\\.)+(de|com|net|org|eu|at|ch|tv|gg|io|xyz|info|shop|store|online|site|club|app|tk|ml|ga|cf|gq|ru|to|cc|me|link|top|vip|win|bid|fun|live|space|website|host|icu|buzz|sbs|pro|pw|ws|su|d3|d5|d0|dl|nl|be|fr|it|es|pl|tr|br|jp|kr|cn|in|ir|se|no|fi|dk|cz|sk|hu|ro|bg|gr|pt)");
    private static final Pattern IP = Pattern.compile("\\d{1,3}([.\\s,-]+\\d{1,3}){3,}");
    private static final Pattern SYMBOLS = Pattern.compile("[\\u1D00-\\u1D7F\\uFF00-\\uFFEF\\u0400-\\u04FF]");
    private static final Pattern REPEAT = Pattern.compile("(.)\\1{6,}");

    private final CEssentials pl;
    private final Map<UUID, Long> last = new HashMap<>();
    private final Map<UUID, String> lastText = new HashMap<>();
    private final Map<UUID, Long> lastTextAt = new HashMap<>();
    private Pattern swear;

    public ChatFilter(CEssentials pl) {
        this.pl = pl;
        reload();
    }

    public void reload() {
        List<String> words = pl.getConfig().getStringList("chat.filter.words");

        if (words.isEmpty()) {
            swear = null;
            return;
        }

        StringBuilder sb = new StringBuilder("(?i)(?<![a-zäöüß0-9])(");

        for (int i = 0; i < words.size(); i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(Pattern.quote(words.get(i).toLowerCase()));
        }

        sb.append(")(?![a-zäöüß0-9])");
        swear = Pattern.compile(sb.toString());
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        if (!pl.getConfig().getBoolean("chat.enabled", false)) {
            return;
        }

        Player p = e.getPlayer();

        if (p.hasPermission("ce.chatfilter.bypass")) {
            return;
        }

        String reason = check(p, PlainTextComponentSerializer.plainText().serialize(e.message()));

        if (reason != null) {
            e.setCancelled(true);
            pl.messages().send(p, reason);
        }
    }

    private String check(Player p, String message) {
        String plain = message.toLowerCase();
        // erst leet ersetzen, sonst schreibt man das wort einfach mit zahlen
        String clean = leet(plain);
        int cooldown = pl.getConfig().getInt("chat.filter.cooldown", 0);

        if (cooldown > 0 && !p.hasPermission("ce.chatfilter.bypass")) {
            long now = System.currentTimeMillis();

            if (last.containsKey(p.getUniqueId()) && now - last.get(p.getUniqueId()) < cooldown * 1000L) {
                return "filter-cooldown";
            }

            last.put(p.getUniqueId(), now);
        }

        // gleicher text innerhalb von x sekunden = spam, danach darf man wieder
        long now = System.currentTimeMillis();
        long secs = pl.getConfig().getLong("chat.filter.spam-seconds", 5);

        if (pl.getConfig().getBoolean("chat.filter.spam", true)
                && lastText.getOrDefault(p.getUniqueId(), "").equals(clean)
                && now - lastTextAt.getOrDefault(p.getUniqueId(), 0L) < secs * 1000L) {
            return "filter-spam";
        }

        lastText.put(p.getUniqueId(), clean);
        lastTextAt.put(p.getUniqueId(), now);

        if (pl.getConfig().getBoolean("chat.filter.caps", true) && caps(message)) {
            return "filter-caps";
        }

        if (pl.getConfig().getBoolean("chat.filter.symbols", true) && (SYMBOLS.matcher(message).find() || REPEAT.matcher(message).find())) {
            return "filter-symbols";
        }

        if (swear != null && pl.getConfig().getBoolean("chat.filter.swear", true) && swear.matcher(clean).find()) {
            return "filter-swear";
        }

        if (pl.getConfig().getBoolean("chat.filter.ad", true) && ad(plain)) {
            return "filter-ad";
        }

        return null;
    }

    private boolean caps(String message) {
        int letters = 0;
        int upper = 0;

        for (char c : message.toCharArray()) {
            if (Character.isLetter(c)) {
                letters++;

                if (Character.isUpperCase(c)) {
                    upper++;
                }
            }
        }

        // erst ab 8 buchstaben, sonst fliegt jedes "OK" raus
        int percent = pl.getConfig().getInt("chat.filter.caps-percent", 60);
        return letters >= 8 && upper * 100 / letters >= percent;
    }

    private boolean ad(String message) {
        // leerzeichen raus, sonst umgeht man die ip erkennung mit "1. 2 . 3 . 456"
        String compact = message.replaceAll("\\s", "");
        return IP.matcher(compact).find() || AD.matcher(compact).find();
    }

    private String leet(String message) {
        return message
                .replace('0', 'o')
                .replace('1', 'i')
                .replace('3', 'e')
                .replace('4', 'a')
                .replace('5', 's')
                .replace('7', 't')
                .replace('@', 'a')
                .replace('$', 's')
                .replace('€', 'e');
    }
}
