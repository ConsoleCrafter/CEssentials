package de.consolecrafter.cessentials.moderation;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.text.SimpleDateFormat;
import java.util.Date;

public class BanListener implements Listener {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;

    public BanListener(CEssentials pl) {
        this.pl = pl;
    }

    // async, hier also bloss keine bukkit welt-sachen anfassen
    @EventHandler
    public void onLogin(AsyncPlayerPreLoginEvent e) {
        Moderation.Ban ban = pl.moderation().ban(e.getName());

        if (ban == null) {
            return;
        }

        String time = ban.expires == 0 ? pl.messages().raw("banlist-permanent") : DATE.format(new Date(ban.expires));
        e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                pl.messages().get("ban-screen", "reason", ban.reason, "by", ban.by, "until", time));
    }
}
