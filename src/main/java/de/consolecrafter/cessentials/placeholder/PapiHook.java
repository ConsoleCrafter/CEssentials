package de.consolecrafter.cessentials.placeholder;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

public class PapiHook {

    public static String apply(Player p, String text) {
        return PlaceholderAPI.setPlaceholders(p, text);
    }
}
