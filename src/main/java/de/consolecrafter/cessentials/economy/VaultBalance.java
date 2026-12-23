package de.consolecrafter.cessentials.economy;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

// vault api nur hier drin, damit das plugin auch ohne vault lädt
public class VaultBalance implements Balance {

    private final Economy economy;

    public VaultBalance(JavaPlugin pl) {
        RegisteredServiceProvider<Economy> provider = pl.getServer().getServicesManager().getRegistration(Economy.class);
        this.economy = provider == null ? null : provider.getProvider();
    }

    public boolean ready() {
        return economy != null;
    }

    @Override
    public double get(OfflinePlayer p) {
        return economy.getBalance(p);
    }

    @Override
    public boolean take(Player p, double amount) {
        if (amount <= 0) {
            return true;
        }

        if (economy.getBalance((OfflinePlayer) p) < amount) {
            return false;
        }

        economy.withdrawPlayer((OfflinePlayer) p, amount);
        return true;
    }

    @Override
    public void add(Player p, double amount) {
        economy.depositPlayer((OfflinePlayer) p, amount);
    }

    @Override
    public void set(Player p, double amount) {
        economy.withdrawPlayer((OfflinePlayer) p, economy.getBalance((OfflinePlayer) p));
        economy.depositPlayer((OfflinePlayer) p, amount);
    }
}
