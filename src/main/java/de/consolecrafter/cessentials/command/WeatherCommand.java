package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WeatherCommand implements CommandExecutor {

    private final CEssentials pl;
    private final String weather;

    public WeatherCommand(CEssentials pl, String weather) {
        this.pl = pl;
        this.weather = weather;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.weather.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        World world;

        if (args.length > 0) {
            world = pl.getServer().getWorld(args[0]);

            if (world == null) {
                pl.messages().send(sender, "world-not-found", "world", args[0]);
                return true;
            }
        } else if (sender instanceof Player) {
            world = ((Player) sender).getWorld();
        } else {
            pl.messages().send(sender, "player-only");
            return true;
        }

        if (weather.equals("sun")) {
            world.setStorm(false);
            world.setThundering(false);
        } else if (weather.equals("rain")) {
            world.setStorm(true);
            world.setThundering(false);
        } else {
            world.setStorm(true);
            world.setThundering(true);
        }

        pl.messages().send(sender, "weather-set", "weather", weather, "world", world.getName());
        return true;
    }
}
