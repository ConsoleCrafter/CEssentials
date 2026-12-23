package de.consolecrafter.cessentials.lag;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Horse;
import org.bukkit.entity.ArmorStand;
import org.bukkit.scheduler.BukkitTask;

public class LagManager {

    private final CEssentials pl;
    private BukkitTask ticker;
    private BukkitTask lava;
    private BukkitTask passive;
    private long next;
    private boolean warned1;
    private boolean warned2;

    public LagManager(CEssentials pl) {
        this.pl = pl;
    }

    public boolean on() {
        return pl.getConfig().getBoolean("lagmanager.enabled", false);
    }

    public void start() {
        stop();

        if (!on()) {
            return;
        }

        next = System.currentTimeMillis() + interval() * 1000L;
        ticker = Bukkit.getScheduler().runTaskTimer(pl, this::tick, 20L, 20L);

        if (pl.getConfig().getBoolean("lagmanager.lava-cleanup", true)) {
            lava = Bukkit.getScheduler().runTaskTimer(pl, this::lava, 300L, 300L);
        }

        passive = Bukkit.getScheduler().runTaskTimer(pl, this::animals, 2400L, 2400L);
    }

    public void stop() {
        for (BukkitTask task : new BukkitTask[]{ticker, lava, passive}) {
            if (task != null) {
                task.cancel();
            }
        }

        ticker = null;
        lava = null;
        passive = null;
        warned1 = false;
        warned2 = false;
    }

    public long nextIn() {
        return Math.max(0L, next - System.currentTimeMillis());
    }

    private void tick() {
        long left = next - System.currentTimeMillis();
        long warn1 = pl.getConfig().getLong("lagmanager.warn-1", 60) * 1000L;
        long warn2 = pl.getConfig().getLong("lagmanager.warn-2", 20) * 1000L;

        if (left <= warn1 && !warned1) {
            warned1 = true;
            Bukkit.broadcast(pl.messages().get("lagmanager-warn-1", "seconds", "" + (warn1 / 1000L)));
        }

        if (left <= warn2 && !warned2) {
            warned2 = true;
            Bukkit.broadcast(pl.messages().get("lagmanager-warn-2", "seconds", "" + (warn2 / 1000L)));
        }

        if (left > 0) {
            return;
        }

        int amount = clear();
        Bukkit.broadcast(pl.messages().get("lagmanager-cleared", "amount", "" + amount));
        next = System.currentTimeMillis() + interval() * 1000L;
        warned1 = false;
        warned2 = false;
    }

    public int clear() {
        int amount = 0;

        for (World world : Bukkit.getWorlds()) {
            for (Entity e : world.getEntities()) {
                if (trash(e)) {
                    e.remove();
                    amount++;
                }
            }
        }

        return amount;
    }

    public int killMobs() {
        int amount = 0;

        for (World world : Bukkit.getWorlds()) {
            for (LivingEntity e : world.getLivingEntities()) {
                if (e instanceof Player || keep(e)) {
                    continue;
                }

                e.remove();
                amount++;
            }
        }

        return amount;
    }

    private boolean trash(Entity e) {
        if (e instanceof Item || e instanceof ExperienceOrb || e instanceof FallingBlock || e instanceof TNTPrimed
                || e instanceof Snowball || e instanceof Egg || e instanceof Fireball || e instanceof SmallFireball) {
            return true;
        }

        if (e instanceof Arrow) {
            return ((Arrow) e).isOnGround();
        }

        if (e instanceof Boat) {
            return ((Boat) e).getPassengers().isEmpty();
        }

        if (e instanceof Minecart) {
            return ((Minecart) e).getPassengers().isEmpty();
        }

        return false;
    }

    // tiere, villager, benannte und gezähmte bleiben stehen
    private boolean keep(LivingEntity e) {
        boolean tamed = e instanceof Tameable && ((Tameable) e).isTamed();

        return e instanceof Villager || e instanceof Wolf || e instanceof Horse || e instanceof ArmorStand
                || tamed || e.customName() != null;
    }

    private void lava() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity e : world.getEntities()) {
                if (!(e instanceof Item)) {
                    continue;
                }

                switch (e.getLocation().getBlock().getType()) {
                    case LAVA:
                    case FIRE:
                    case SOUL_FIRE:
                    case MAGMA_BLOCK:
                        e.remove();
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private void animals() {
        int limit = pl.getConfig().getInt("lagmanager.passive-limit", 300);
        int count = 0;

        for (World world : Bukkit.getWorlds()) {
            for (LivingEntity e : world.getLivingEntities()) {
                if (e instanceof org.bukkit.entity.Animals && e.customName() == null) {
                    count++;
                }
            }
        }

        if (count <= limit) {
            return;
        }

        int removed = 0;

        for (World world : Bukkit.getWorlds()) {
            for (LivingEntity e : world.getLivingEntities()) {
                if (e instanceof org.bukkit.entity.Animals && e.customName() == null) {
                    e.remove();
                    removed++;
                }
            }
        }

        pl.getLogger().info(removed + " animals removed (over " + limit + ")");
    }

    private long interval() {
        return Math.max(30L, pl.getConfig().getLong("lagmanager.interval", 460L));
    }
}
