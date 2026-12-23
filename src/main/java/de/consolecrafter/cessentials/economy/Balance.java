package de.consolecrafter.cessentials.economy;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public interface Balance {

    double get(OfflinePlayer p);

    boolean take(Player p, double amount);

    void add(Player p, double amount);

    void set(Player p, double amount);
}
