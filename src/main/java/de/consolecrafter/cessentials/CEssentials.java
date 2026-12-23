package de.consolecrafter.cessentials;

import de.consolecrafter.cessentials.chat.Chat;
import de.consolecrafter.cessentials.chat.ChatFilter;
import de.consolecrafter.cessentials.chat.SignColor;
import de.consolecrafter.cessentials.command.AfkCommand;
import de.consolecrafter.cessentials.command.BackCommand;
import de.consolecrafter.cessentials.command.BanCommand;
import de.consolecrafter.cessentials.command.BroadcastCommand;
import de.consolecrafter.cessentials.command.ChatClearCommand;
import de.consolecrafter.cessentials.command.ClearCommand;
import de.consolecrafter.cessentials.command.CraftCommand;
import de.consolecrafter.cessentials.command.FeedCommand;
import de.consolecrafter.cessentials.command.FlyCommand;
import de.consolecrafter.cessentials.command.FreezeCommand;
import de.consolecrafter.cessentials.command.GamemodeCommand;
import de.consolecrafter.cessentials.command.GiveCommand;
import de.consolecrafter.cessentials.command.GodCommand;
import de.consolecrafter.cessentials.command.HealCommand;
import de.consolecrafter.cessentials.command.HomeCommand;
import de.consolecrafter.cessentials.command.BaltopCommand;
import de.consolecrafter.cessentials.command.LaggCommand;
import de.consolecrafter.cessentials.command.MaintenanceCommand;
import de.consolecrafter.cessentials.command.ReportCommand;
import de.consolecrafter.cessentials.command.ReportsCommand;
import de.consolecrafter.cessentials.command.SbCommand;
import de.consolecrafter.cessentials.command.SignCommand;
import de.consolecrafter.cessentials.command.TpsCommand;
import de.consolecrafter.cessentials.command.CoordsCommand;
import de.consolecrafter.cessentials.command.EnchantCommand;
import de.consolecrafter.cessentials.command.HatCommand;
import de.consolecrafter.cessentials.command.HistoryCommand;
import de.consolecrafter.cessentials.command.HologramCommand;
import de.consolecrafter.cessentials.command.IgnoreCommand;
import de.consolecrafter.cessentials.command.JailCommand;
import de.consolecrafter.cessentials.command.MsgToggleCommand;
import de.consolecrafter.cessentials.command.MuteCommand;
import de.consolecrafter.cessentials.command.PingCommand;
import de.consolecrafter.cessentials.command.KickCommand;
import de.consolecrafter.cessentials.command.MoneyCommand;
import de.consolecrafter.cessentials.command.MsgCommand;
import de.consolecrafter.cessentials.command.NickCommand;
import de.consolecrafter.cessentials.command.PlaytimeCommand;
import de.consolecrafter.cessentials.command.ReloadCommand;
import de.consolecrafter.cessentials.command.RenameCommand;
import de.consolecrafter.cessentials.command.RepairCommand;
import de.consolecrafter.cessentials.command.SeenCommand;
import de.consolecrafter.cessentials.command.SetSpawnCommand;
import de.consolecrafter.cessentials.command.SitCommand;
import de.consolecrafter.cessentials.command.SkullCommand;
import de.consolecrafter.cessentials.command.SocialSpyCommand;
import de.consolecrafter.cessentials.command.SpawnCommand;
import de.consolecrafter.cessentials.command.SpeedCommand;
import de.consolecrafter.cessentials.command.SudoCommand;
import de.consolecrafter.cessentials.command.TeleportCommand;
import de.consolecrafter.cessentials.command.TimeCommand;
import de.consolecrafter.cessentials.command.TpAcceptCommand;
import de.consolecrafter.cessentials.command.TpDenyCommand;
import de.consolecrafter.cessentials.command.TpaCommand;
import de.consolecrafter.cessentials.command.TpallCommand;
import de.consolecrafter.cessentials.command.TpposCommand;
import de.consolecrafter.cessentials.command.TptoggleCommand;
import de.consolecrafter.cessentials.command.VanishCommand;
import de.consolecrafter.cessentials.command.WarnCommand;
import de.consolecrafter.cessentials.command.WarpCommand;
import de.consolecrafter.cessentials.command.WeatherCommand;
import de.consolecrafter.cessentials.economy.Money;
import de.consolecrafter.cessentials.hologram.Holograms;
import de.consolecrafter.cessentials.jail.JailListener;
import de.consolecrafter.cessentials.jail.Jails;
import de.consolecrafter.cessentials.join.JoinListener;
import de.consolecrafter.cessentials.lag.LagManager;
import de.consolecrafter.cessentials.maintenance.Maintenance;
import de.consolecrafter.cessentials.moderation.Ids;
import de.consolecrafter.cessentials.report.Reports;
import de.consolecrafter.cessentials.webhook.BlockLog;
import de.consolecrafter.cessentials.webhook.Webhook;
import de.consolecrafter.cessentials.moderation.MuteListener;
import de.consolecrafter.cessentials.moderation.BanListener;
import de.consolecrafter.cessentials.moderation.Moderation;
import de.consolecrafter.cessentials.placeholder.Placeholders;
import de.consolecrafter.cessentials.player.PlayerListener;
import de.consolecrafter.cessentials.player.Users;
import de.consolecrafter.cessentials.scoreboard.Board;
import de.consolecrafter.cessentials.spawn.Spawn;
import de.consolecrafter.cessentials.tablist.Tablist;
import de.consolecrafter.cessentials.tpa.Tpa;
import de.consolecrafter.cessentials.warp.Warps;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CEssentials extends JavaPlugin {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private Placeholders placeholders;
    private Messages messages;
    private Warps warps;
    private Holograms holograms;
    private Spawn spawn;
    private Jails jails;
    private Tablist tablist;
    private Board board;
    private Tpa tpa;
    private Users users;
    private Money money;
    private Moderation moderation;
    private ChatFilter filter;
    private Ids ids;
    private Reports reports;
    private Webhook webhook;
    private Maintenance maintenance;
    private LagManager lag;
    private List<String> lastCmds = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // fehlende keys aus der jar nachziehen, bestehende werte bleiben stehen
        patch("config.yml");
        patch("messages.yml");
        patch("ids.yml");
        // nur beim ersten start, sonst meckert paper ins log
        if (!new File(getDataFolder(), "permissions.txt").exists()) {
            saveResource("permissions.txt", false);
        }
        reloadConfig();

        placeholders = new Placeholders(this);
        messages = new Messages(this);
        warps = new Warps(this);
        holograms = new Holograms(this);
        spawn = new Spawn(this);
        jails = new Jails(this);
        tablist = new Tablist(this);
        board = new Board(this);
        tpa = new Tpa(this);
        users = new Users(this);
        money = new Money(this);
        moderation = new Moderation(this);
        filter = new ChatFilter(this);
        ids = new Ids(this);
        reports = new Reports(this);
        webhook = new Webhook(this);
        maintenance = new Maintenance(this);
        lag = new LagManager(this);

        getServer().getPluginManager().registerEvents(tablist, this);
        getServer().getPluginManager().registerEvents(board, this);
        getServer().getPluginManager().registerEvents(new Chat(this), this);
        getServer().getPluginManager().registerEvents(filter, this);
        getServer().getPluginManager().registerEvents(new SignColor(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new BanListener(this), this);
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
        getServer().getPluginManager().registerEvents(new JailListener(this), this);
        getServer().getPluginManager().registerEvents(new MuteListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockLog(this), this);

        commands();
        // erst holos spawnen wenn fertig
        holograms.reload();

        tablist.start();
        board.start();
        lag.start();

        banner();
    }

    @Override
    public void onDisable() {
        // spieler saven, sonst ist beim rejoin alles weg
        if (tablist != null) {
            tablist.stop();
        }
        if (board != null) {
            board.stop();
        }
        if (lag != null) {
            lag.stop();
        }
        if (users != null) {
            users.save();
        }
    }

    public void reload() {
        reloadConfig();
        messages.reload();
        warps.reload();
        money.reload();
        moderation.reload();
        filter.reload();
        holograms.reload();
        spawn.reload();
        jails.reload();
        ids.reload();
        reports.reload();
        writeAliases();

        tablist.stop();
        board.stop();
        tablist.start();
        board.start();
        lag.start();
    }

    public Placeholders placeholders() {
        return placeholders;
    }

    public Messages messages() {
        return messages;
    }

    public Warps warps() {
        return warps;
    }

    public Holograms holograms() {
        return holograms;
    }

    public Spawn spawn() {
        return spawn;
    }

    public Jails jails() {
        return jails;
    }

    public Tablist tablist() {
        return tablist;
    }

    public Board board() {
        return board;
    }

    public Tpa tpa() {
        return tpa;
    }

    public Users users() {
        return users;
    }

    public Money money() {
        return money;
    }

    public Moderation moderation() {
        return moderation;
    }

    public ChatFilter filter() {
        return filter;
    }

    public Ids ids() {
        return ids;
    }

    public Reports reports() {
        return reports;
    }

    public Webhook webhook() {
        return webhook;
    }

    public Maintenance maintenance() {
        return maintenance;
    }

    public LagManager lag() {
        return lag;
    }

    void writeAliases() {
        PluginCommand cmd = getCommand("cessentials");
        if (cmd == null) {
            return;
        }

        List<String> aliases = new ArrayList<>();
        aliases.add("ce");

        for (String alias : getConfig().getStringList("aliases")) {
            if (!aliases.contains(alias)) {
                aliases.add(alias);
            }
        }

        cmd.setAliases(aliases);

        Map<String, Command> known = getServer().getCommandMap().getKnownCommands();
        for (String old : lastCmds) {
            known.remove(old);
        }
        for (String alias : aliases) {
            known.put(alias, cmd);
        }

        lastCmds = aliases;
    }

    private void patch(String name) {
        InputStream stream = getResource(name);
        if (stream == null) {
            return;
        }

        File file = new File(getDataFolder(), name);

        if (!file.exists()) {
            saveResource(name, false);
            return;
        }

        YamlConfiguration def = YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);

        if (cfg.getKeys(false).isEmpty()) {
            getLogger().warning(name + " is empty or broken, leaving it alone");
            return;
        }

        boolean changed = false;

        for (String key : def.getKeys(true)) {
            if (def.isConfigurationSection(key) || cfg.contains(key)) {
                continue;
            }

            cfg.set(key, def.get(key));
            changed = true;
        }

        if (!changed) {
            return;
        }

        try {
            cfg.save(file);
            getLogger().info(name + " got new options");
        } catch (IOException e) {
            getLogger().warning("could not save " + name + ": " + e.getMessage());
        }
    }

    private void commands() {
        ReloadCommand main = new ReloadCommand(this);
        PluginCommand cessentials = getCommand("cessentials");

        if (cessentials != null) {
            cessentials.setExecutor(main);
            cessentials.setTabCompleter(main);
            getServer().getScheduler().runTask(this, this::writeAliases);
        }

        GamemodeCommand gamemode = new GamemodeCommand(this, null);
        reg("gamemode", gamemode);
        reg("gmc", new GamemodeCommand(this, GameMode.CREATIVE));
        reg("gma", new GamemodeCommand(this, GameMode.ADVENTURE));
        reg("gms", new GamemodeCommand(this, GameMode.SURVIVAL));
        reg("gmsp", new GamemodeCommand(this, GameMode.SPECTATOR));

        TeleportCommand tp = new TeleportCommand(this, false);
        reg("tp", tp);
        reg("tpo", tp);

        TeleportCommand tphere = new TeleportCommand(this, true);
        reg("tphere", tphere);

        GiveCommand give = new GiveCommand(this);
        reg("i", give);

        reg("day", new TimeCommand(this, 1000L, "day"));
        reg("night", new TimeCommand(this, 13000L, "night"));

        reg("sun", new WeatherCommand(this, "sun"));
        reg("rain", new WeatherCommand(this, "rain"));
        reg("thunder", new WeatherCommand(this, "thunder"));

        WarpCommand warp = new WarpCommand(this, "warp");
        reg("warp", warp);
        reg("setwarp", new WarpCommand(this, "set"));

        WarpCommand delwarp = new WarpCommand(this, "del");
        reg("delwarp", delwarp);

        HologramCommand holo = new HologramCommand(this);
        reg("hologram", holo);

        reg("hat", new HatCommand(this));
        reg("enchant", new EnchantCommand(this));

        CoordsCommand coords = new CoordsCommand(this);
        reg("coords", coords);

        PingCommand ping = new PingCommand(this);
        reg("ping", ping);

        IgnoreCommand ignore = new IgnoreCommand(this);
        reg("ignore", ignore);

        reg("msgtoggle", new MsgToggleCommand(this));
        reg("baltop", new BaltopCommand(this));

        reg("mute", new MuteCommand(this, "mute"));
        reg("tempmute", new MuteCommand(this, "tempmute"));
        reg("unmute", new MuteCommand(this, "unmute"));

        HistoryCommand history = new HistoryCommand(this);
        reg("history", history);

        JailCommand jail = new JailCommand(this, "jail");
        reg("jail", jail);

        JailCommand unjail = new JailCommand(this, "unjail");
        reg("unjail", unjail);

        JailCommand deljail = new JailCommand(this, "deljail");
        reg("deljail", deljail);

        HealCommand heal = new HealCommand(this);
        reg("heal", heal);

        FeedCommand feed = new FeedCommand(this);
        reg("feed", feed);

        FlyCommand fly = new FlyCommand(this);
        reg("fly", fly);

        reg("spawn", new SpawnCommand(this));
        reg("setspawn", new SetSpawnCommand(this));

        TpaCommand tpa = new TpaCommand(this, false);
        reg("tpa", tpa);

        TpaCommand tpahere = new TpaCommand(this, true);
        reg("tpahere", tpahere);

        reg("tpaccept", new TpAcceptCommand(this));
        reg("tpdeny", new TpDenyCommand(this));
        reg("chatclear", new ChatClearCommand(this));

        reg("sethome", new HomeCommand(this, "set"));

        HomeCommand home = new HomeCommand(this, "home");
        reg("home", home);

        HomeCommand delhome = new HomeCommand(this, "del");
        reg("delhome", delhome);

        reg("homes", new HomeCommand(this, "list"));
        reg("back", new BackCommand(this));
        reg("tppos", new TpposCommand(this));
        reg("tptoggle", new TptoggleCommand(this));
        reg("tpall", new TpallCommand(this));
        reg("god", new GodCommand(this));
        reg("speed", new SpeedCommand(this));
        reg("vanish", new VanishCommand(this));
        reg("afk", new AfkCommand(this));
        reg("nick", new NickCommand(this));
        reg("repair", new RepairCommand(this));
        reg("skull", new SkullCommand(this));
        reg("rename", new RenameCommand(this));
        reg("clear", new ClearCommand(this));

        reg("kick", new KickCommand(this));

        BanCommand ban = new BanCommand(this, "ban");
        reg("ban", ban);

        BanCommand tempban = new BanCommand(this, "tempban");
        reg("tempban", tempban);

        BanCommand unban = new BanCommand(this, "unban");
        reg("unban", unban);

        reg("banlist", new BanCommand(this, "list"));

        WarnCommand warn = new WarnCommand(this, "warn");
        reg("warn", warn);

        WarnCommand warnings = new WarnCommand(this, "list");
        reg("warnings", warnings);

        WarnCommand clearwarn = new WarnCommand(this, "clear");
        reg("clearwarn", clearwarn);

        reg("freeze", new FreezeCommand(this));
        reg("sudo", new SudoCommand(this));

        MsgCommand msg = new MsgCommand(this, false);
        reg("msg", msg);
        reg("reply", new MsgCommand(this, true));

        reg("socialspy", new SocialSpyCommand(this));
        reg("broadcast", new BroadcastCommand(this));

        MoneyCommand moneyCommand = new MoneyCommand(this, "money");
        reg("money", moneyCommand);
        reg("pay", new MoneyCommand(this, "pay"));

        MoneyCommand eco = new MoneyCommand(this, "eco");
        reg("eco", eco);

        reg("seen", new SeenCommand(this));
        reg("sb", new SbCommand(this));
        reg("report", new ReportCommand(this));
        reg("reports", new ReportsCommand(this));
        reg("sign", new SignCommand(this));
        reg("maintenance", new MaintenanceCommand(this));
        reg("tps", new TpsCommand(this));
        override("tps");
        reg("lagg", new LaggCommand(this));

        PlaytimeCommand playtime = new PlaytimeCommand(this);
        reg("playtime", playtime);

        reg("sit", new SitCommand(this, false));
        reg("lay", new SitCommand(this, true));
        reg("craft", new CraftCommand(this, "craft"));
        reg("workbench", new CraftCommand(this, "workbench"));

        CraftCommand recipe = new CraftCommand(this, "recipe");
        reg("recipe", recipe);
    }

    // /tps gehört dem server, also legen wir unser label über das kurze /tps
    private void override(String name) {
        CommandMap map = getServer().getCommandMap();
        Command ours = map.getKnownCommands().get(getName().toLowerCase() + ":" + name);

        if (ours == null) {
            return;
        }

        map.getKnownCommands().put(name, ours);
        sync();
    }

    // client baum neu bauen, sonst kennt der client den befehl nicht
    private void sync() {
        try {
            getServer().getClass().getMethod("syncCommands").invoke(getServer());
        } catch (Exception ignored) {
        }
    }

    // exec + tabcomplete in einem
    private void reg(String name, Object handler) {
        PluginCommand cmd = getCommand(name);
        if (cmd == null) {
            return;
        }

        cmd.setExecutor((CommandExecutor) handler);

        if (handler instanceof TabCompleter) {
            cmd.setTabCompleter((TabCompleter) handler);
        }
    }

    private void banner() {
        String line = "          §8§m--§7§m--§a§m--§2§m--§8( §2§lCEssentials §8)§2§m--§a§m--§7§m--§8§m--";
        String info = "           §7v" + getPluginMeta().getVersion() + " §8▪ §7" + getServer().getName()
                + " " + getServer().getMinecraftVersion() + " §8▪ §7made by §fMHF_Jukebox";

        getComponentLogger().info(LEGACY.deserialize("\n" + line + "\n" + info + "\n" + line + "\n"));
    }
}
