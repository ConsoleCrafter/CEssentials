package de.consolecrafter.cessentials.webhook;

import de.consolecrafter.cessentials.CEssentials;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

public class Webhook {

    private final CEssentials pl;
    private final HttpClient http = HttpClient.newHttpClient();

    public Webhook(CEssentials pl) {
        this.pl = pl;
    }

    public boolean enabled(String name) {
        return pl.getConfig().getBoolean("webhooks." + name + ".enabled", false)
                && !pl.getConfig().getString("webhooks." + name + ".url", "").isEmpty();
    }

    public void send(String name, List<String> lines) {
        if (lines.isEmpty() || !enabled(name)) {
            return;
        }

        String url = pl.getConfig().getString("webhooks." + name + ".url", "");
        String user = pl.getConfig().getString("webhooks." + name + ".username", "CEssentials");
        String text = String.join("\n", lines);

        // discord kappt bei 2000 zeichen
        if (text.length() > 1900) {
            text = text.substring(0, 1900) + "...";
        }

        String body = "{\"username\":\"" + esc(user) + "\",\"content\":\"" + esc(text) + "\"}";

        // async, sonst hängt der server am webhook
        pl.getServer().getScheduler().runTaskAsynchronously(pl, () -> {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                        .build();
                http.send(req, HttpResponse.BodyHandlers.discarding());
            } catch (Exception e) {
                pl.getLogger().warning("webhook " + name + " failed: " + e.getMessage());
            }
        });
    }

    public void send(String name, String... lines) {
        send(name, Arrays.asList(lines));
    }

    private static String esc(String text) {
        StringBuilder sb = new StringBuilder(text.length() + 16);

        for (char c : text.toCharArray()) {
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }

        return sb.toString();
    }
}
