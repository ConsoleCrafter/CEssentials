package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

public class SitCommand implements CommandExecutor {

    private final CEssentials pl;
    private final boolean lay;

    public SitCommand(CEssentials pl, boolean lay) {
        this.pl = pl;
        this.lay = lay;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission(lay ? "ce.lay.use" : "ce.sit.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player)) {
            pl.messages().send(sender, "player-only");
            return true;
        }

        Player p = (Player) sender;

        if (p.getVehicle() != null) {
            pl.messages().send(p, "sit-already");
            return true;
        }

        // armorstand als stuhl, das -0.3 damit man nicht drüber schwebt
        Location loc = p.getLocation().clone();
        loc.setY(loc.getY() - 0.3);

        ArmorStand stand = p.getWorld().spawn(loc, ArmorStand.class, entity -> {
            entity.setVisible(false);
            entity.setMarker(true);
            entity.setSmall(true);
            entity.setGravity(false);
            entity.setInvulnerable(true);
            entity.setPersistent(false);
        });

        stand.addPassenger(p);
        pl.messages().send(p, lay ? "lay-on" : "sit-on");
        return true;
    }
}
