package de.consolecrafter.cessentials.tpa;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public class Tpa {

    private final CEssentials plugin;
    private final HashMap<UUID, Request> requests = new HashMap<>();

    public Tpa(CEssentials plugin) {
        this.plugin = plugin;
    }

    public void request(Player from, Player to, boolean here) {
        Request request = new Request();
        request.from = from.getUniqueId();
        request.here = here;
        request.time = System.currentTimeMillis();
        requests.put(to.getUniqueId(), request);
    }

    public Request get(Player target) {
        return requests.get(target.getUniqueId());
    }

    public void remove(Player target) {
        requests.remove(target.getUniqueId());
    }

    // requests laufen nach 60s ab, sonst sammelt sich der kram
    public boolean expired(Request request) {
        return System.currentTimeMillis() - request.time > 60000L;
    }

    public static class Request {
        public UUID from;
        public boolean here;
        public long time;
    }
}
