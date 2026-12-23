package de.consolecrafter.cessentials.vanish;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

public class Vanish {

    // bukkit kann keine tab einträge löschen, also per packet + reflection (mojang mappings)
    public static void hide(CEssentials pl, Player p) {
        for (Player v : pl.getServer().getOnlinePlayers()) {
            if (v.equals(p) || v.hasPermission("ce.vanish.see")) {
                continue;
            }

            v.hidePlayer(pl, p);
            tabOut(v, p);
        }
    }

    public static void show(CEssentials pl, Player p) {
        for (Player v : pl.getServer().getOnlinePlayers()) {
            v.showPlayer(pl, p);
            tabIn(v, p);
        }
    }

    // beim join kommt die ganze liste, vanished müssen da wieder raus
    public static void sync(CEssentials pl, Player viewer) {
        for (Player p : pl.getServer().getOnlinePlayers()) {
            if (!p.equals(viewer) && pl.users().get(p).vanish && !viewer.hasPermission("ce.vanish.see")) {
                tabOut(viewer, p);
            }
        }
    }

    private static void tabOut(Player viewer, Player p) {
        try {
            Object packet = Class.forName("net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket")
                    .getConstructor(List.class).newInstance(List.of(p.getUniqueId()));
            send(viewer, packet);
            return;
        } catch (Throwable ignored) {
        }

        // falls sich die klasse verschiebt, halt nur leerer name
        p.playerListName(Component.empty());
    }

    private static void tabIn(Player viewer, Player p) {
        try {
            Object packet = Class.forName("net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket")
                    .getMethod("createPlayerInitializing", Collection.class)
                    .invoke(null, List.of(nms(p)));
            send(viewer, packet);
        } catch (Throwable ignored) {
        }
    }

    private static Object nms(Player p) throws Exception {
        return p.getClass().getMethod("getHandle").invoke(p);
    }

    private static void send(Player viewer, Object packet) throws Exception {
        Object conn = nms(viewer).getClass().getField("connection").get(nms(viewer));
        conn.getClass().getMethod("send", Class.forName("net.minecraft.network.protocol.Packet")).invoke(conn, packet);
    }
}
