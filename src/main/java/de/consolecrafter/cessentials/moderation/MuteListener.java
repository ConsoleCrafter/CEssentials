package de.consolecrafter.cessentials.moderation;

import de.consolecrafter.cessentials.CEssentials;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MuteListener implements Listener {

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final CEssentials pl;

    public MuteListener(CEssentials pl) {
        this.pl = pl;
    }

    // läuft vor dem chat format, gemutete kriegen gar nicht erst was raus
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        Moderation.Ban mute = pl.moderation().mute(e.getPlayer().getName());

        if (mute == null) {
            return;
        }

        e.setCancelled(true);
        pl.messages().send(e.getPlayer(), "mute-chat", "reason", mute.reason,
                "time", mute.expires == 0 ? pl.messages().raw("banlist-permanent") : DATE.format(new Date(mute.expires)));
    }
}
