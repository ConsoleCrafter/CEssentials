package de.consolecrafter.cessentials.placeholder;

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import org.bukkit.entity.Player;

import java.util.stream.Collectors;

public class LuckPermsHook {

    public static String prefix(Player p) {
        CachedMetaData meta = meta(p);
        return meta == null || meta.getPrefix() == null ? "" : meta.getPrefix();
    }

    public static String suffix(Player p) {
        CachedMetaData meta = meta(p);
        return meta == null || meta.getSuffix() == null ? "" : meta.getSuffix();
    }

    public static String prefixes(Player p) {
        CachedMetaData meta = meta(p);
        if (meta == null) {
            return "";
        }

        return meta.getPrefixes().keySet().stream().map(key -> meta.getPrefixes().get(key)).collect(Collectors.joining());
    }

    public static String suffixes(Player p) {
        CachedMetaData meta = meta(p);
        if (meta == null) {
            return "";
        }

        return meta.getSuffixes().keySet().stream().map(key -> meta.getSuffixes().get(key)).collect(Collectors.joining());
    }

    public static String group(Player p) {
        CachedMetaData meta = meta(p);
        return meta == null || meta.getPrimaryGroup() == null ? "" : meta.getPrimaryGroup();
    }

    public static String meta(Player p, String key) {
        CachedMetaData meta = meta(p);
        String value = meta == null ? null : meta.getMetaValue(key);
        return value == null ? "" : value;
    }

    private static CachedMetaData meta(Player p) {
        User user = LuckPermsProvider.get().getUserManager().getUser(p.getUniqueId());
        return user == null ? null : user.getCachedData().getMetaData();
    }
}
