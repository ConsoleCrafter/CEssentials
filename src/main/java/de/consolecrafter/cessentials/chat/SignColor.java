package de.consolecrafter.cessentials.chat;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;

public class SignColor implements Listener {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private final CEssentials pl;

    public SignColor(CEssentials pl) {
        this.pl = pl;
    }

    // signchange feuert beim abschicken, da kann man die zeilen noch tauschen
    @EventHandler
    public void onSign(SignChangeEvent e) {
        if (!pl.getConfig().getBoolean("signs.color", true)) {
            return;
        }

        if (!e.getPlayer().hasPermission("ce.signs.color")) {
            return;
        }

        for (int i = 0; i < 4; i++) {
            String line = PlainTextComponentSerializer.plainText().serialize(e.line(i));

            if (!line.isEmpty()) {
                e.line(i, SERIALIZER.deserialize(line));
            }
        }
    }
}
