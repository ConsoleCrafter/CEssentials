package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TimeCommand implements CommandExecutor {

    private final CEssentials pl;
    private final long time;
    private final String name;

    public TimeCommand(CEssentials pl, long time, String name) {
        this.pl = pl;
        this.time = time;
        this.name = name;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.time.use")) {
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

        world.setTime(time);
        pl.messages().send(sender, "time-set", "time", name, "world", world.getName());
        return true;
    }
}
