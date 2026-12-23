package de.consolecrafter.cessentials.client;

import org.bukkit.entity.Player;

public class Clients {

    // labymod/lunar/badlion schicken eigene channels, forge erkennt man an fml
    public static String detect(Player p) {
        for (String channel : p.getListeningPluginChannels()) {
            String name = channel.toLowerCase();

            if (name.startsWith("labymod")) {
                return "LabyMod";
            }
            if (name.startsWith("lunar")) {
                return "Lunar Client";
            }
            if (name.startsWith("badlion")) {
                return "Badlion";
            }
            if (name.startsWith("feather")) {
                return "Feather";
            }
            if (name.startsWith("5zig")) {
                return "5zig";
            }
            if (name.startsWith("fml") || name.startsWith("forge")) {
                return "Forge";
            }
        }

        String brand = brand(p);

        if (brand.isEmpty()) {
            return "Vanilla";
        }

        if (brand.toLowerCase().contains("fabric")) {
            return "Fabric";
        }

        return brand;
    }

    public static String brand(Player p) {
        try {
            String brand = p.getClientBrandName();
            return brand == null ? "" : brand;
        } catch (Throwable e) {
            return "";
        }
    }
}
