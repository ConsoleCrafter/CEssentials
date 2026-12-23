package de.consolecrafter.cessentials.economy;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Money {

    private final CEssentials pl;
    private final File file;
    private YamlConfiguration config;
    private Balance vault;
    private List<Map.Entry<String, Double>> cache;
    private long cacheAt;

    public Money(CEssentials pl) {
        this.pl = pl;
        this.file = new File(pl.getDataFolder(), "balances.yml");
        config = YamlConfiguration.loadConfiguration(file);

        // ohne vault/economy plugin bleibt vault null, dann halt balances.yml
        if (pl.getServer().getPluginManager().getPlugin("Vault") != null) {
            try {
                VaultBalance balance = new VaultBalance(pl);

                if (balance.ready()) {
                    vault = balance;
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public void reload() {
        config = YamlConfiguration.loadConfiguration(file);
    }

    public boolean enabled() {
        return pl.getConfig().getBoolean("economy.enabled", false);
    }

    public double get(Player p) {
        if (vault != null) {
            return vault.get(p);
        }

        return config.getDouble("players." + p.getUniqueId(), pl.getConfig().getDouble("economy.start-balance", 0));
    }

    public boolean has(Player p, double amount) {
        return get(p) >= amount;
    }

    public boolean take(Player p, double amount) {
        if (amount <= 0) {
            return true;
        }

        if (!has(p, amount)) {
            return false;
        }

        if (vault != null) {
            vault.take(p, amount);
        } else {
            config.set("players." + p.getUniqueId(), get(p) - amount);
            save();
        }

        return true;
    }

    public void add(Player p, double amount) {
        if (vault != null) {
            vault.add(p, amount);
        } else {
            config.set("players." + p.getUniqueId(), get(p) + amount);
            save();
        }
    }

    public void set(Player p, double amount) {
        if (vault != null) {
            vault.set(p, amount);
        } else {
            config.set("players." + p.getUniqueId(), amount);
            save();
        }
    }

    // {value} ist der betrag, das zeichen aussenrum darf jeder selbst festlegen
    public String format(double amount) {
        return pl.getConfig().getString("economy.format", "{value}€").replace("{value}", String.format("%.2f", amount));
    }

    // baltop, 60s cache weil bei vault alle offline spieler durchgehen müssen
    public List<Map.Entry<String, Double>> top(int limit) {
        if (cache != null && System.currentTimeMillis() - cacheAt < 60000L) {
            return cache;
        }

        Map<String, Double> map = new HashMap<>();

        if (vault != null) {
            for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
                if (op.getName() != null) {
                    map.put(op.getName(), vault.get(op));
                }
            }
        } else {
            ConfigurationSection section = config.getConfigurationSection("players");

            if (section != null) {
                for (String key : section.getKeys(false)) {
                    try {
                        OfflinePlayer op = Bukkit.getOfflinePlayer(UUID.fromString(key));
                        String name = op.getName() == null ? key : op.getName();
                        map.put(name, config.getDouble("players." + key));
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        // online leute mit rein, sonst ist die liste bei frischen setups leer
        for (Player p : pl.getServer().getOnlinePlayers()) {
            map.put(p.getName(), get(p));
        }

        List<Map.Entry<String, Double>> out = new ArrayList<>(map.entrySet());
        out.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        cache = out.size() > limit ? new ArrayList<>(out.subList(0, limit)) : out;
        cacheAt = System.currentTimeMillis();
        return cache;
    }

    public boolean charge(Player p, String feature) {
        if (!enabled()) {
            return true;
        }

        double cost = pl.getConfig().getDouble("economy.costs." + feature, 0);

        // bypass vor dem abziehen, sonst zahlt man trotzdem
        if (cost <= 0 || p.hasPermission("ce." + feature + ".bypass")) {
            return true;
        }

        if (!take(p, cost)) {
            pl.messages().send(p, "no-money", "cost", format(cost));
            return false;
        }

        pl.messages().send(p, "paid", "cost", format(cost));
        return true;
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            pl.getLogger().warning("Could not save balances.yml: " + e.getMessage());
        }
    }
}
