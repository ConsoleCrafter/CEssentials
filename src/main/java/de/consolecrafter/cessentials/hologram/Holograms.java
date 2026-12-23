package de.consolecrafter.cessentials.hologram;

import de.consolecrafter.cessentials.CEssentials;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Holograms {

    private final CEssentials plugin;
    private final File folder;
    private final List<UUID> spawned = new ArrayList<>();

    public Holograms(CEssentials plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "holograms");
    }

    public void reload() {
        // erst alles weg, sonst stehen die dinger nach /reload doppelt da
        for (UUID id : spawned) {
            Entity entity = plugin.getServer().getEntity(id);
            if (entity != null) {
                entity.remove();
            }
        }

        spawned.clear();
        folder.mkdirs();

        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.getName().endsWith(".txt")) {
                spawn(file);
            }
        }
    }

    // eine .txt pro hologram: zeile 1 = position, der rest sind die textzeilen
    public void create(String name, Location loc, String text) {
        List<String> lines = new ArrayList<>();
        lines.add(text);
        save(name, loc, lines);
    }

    public void addLine(String name, String text) {
        Location loc = loc(name);

        if (loc == null) {
            return;
        }

        List<String> lines = lines(name);
        lines.add(text);
        save(name, loc, lines);
    }

    public void setLine(String name, int index, String text) {
        Location loc = loc(name);

        if (loc == null) {
            return;
        }

        List<String> lines = lines(name);
        lines.set(index, text);
        save(name, loc, lines);
    }

    public void removeLine(String name, int index) {
        Location loc = loc(name);

        if (loc == null) {
            return;
        }

        List<String> lines = lines(name);
        lines.remove(index);
        save(name, loc, lines);
    }

    public void move(String name, Location loc) {
        save(name, loc, lines(name));
    }

    public void remove(String name) {
        File file = file(name);

        if (file.exists()) {
            file.delete();
        }

        reload();
    }

    public boolean exists(String name) {
        return file(name).exists();
    }

    public List<String> names() {
        List<String> names = new ArrayList<>();
        File[] files = folder.listFiles();

        if (files == null) {
            return names;
        }

        for (File file : files) {
            if (file.getName().endsWith(".txt")) {
                names.add(file.getName().replace(".txt", ""));
            }
        }

        return names;
    }

    public List<String> lines(String name) {
        try {
            List<String> lines = Files.readAllLines(file(name).toPath(), StandardCharsets.UTF_8);
            return new ArrayList<>(lines.subList(1, lines.size()));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public Location loc(String name) {
        try {
            List<String> lines = Files.readAllLines(file(name).toPath(), StandardCharsets.UTF_8);
            String[] pos = lines.get(0).trim().split(" ");
            World world = plugin.getServer().getWorld(pos[0]);

            if (world == null) {
                return null;
            }

            return new Location(world,
                    Double.parseDouble(pos[1]),
                    Double.parseDouble(pos[2]),
                    Double.parseDouble(pos[3]));
        } catch (Exception e) {
            return null;
        }
    }

    private File file(String name) {
        return new File(folder, name.toLowerCase() + ".txt");
    }

    private void save(String name, Location loc, List<String> lines) {
        List<String> out = new ArrayList<>();
        out.add(loc.getWorld().getName() + " " + loc.getX() + " " + loc.getY() + " " + loc.getZ());
        out.addAll(lines);

        folder.mkdirs();

        try {
            Files.write(file(name).toPath(), out, StandardCharsets.UTF_8);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save hologram " + name + ": " + e.getMessage());
        }

        reload();
    }

    private void spawn(File file) {
        try {
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            String[] pos = lines.get(0).trim().split(" ");
            World world = plugin.getServer().getWorld(pos[0]);

            if (world == null) {
                plugin.getLogger().warning("Hologram " + file.getName() + " is in a world that does not exist");
                return;
            }

            Location loc = new Location(world,
                    Double.parseDouble(pos[1]),
                    Double.parseDouble(pos[2]),
                    Double.parseDouble(pos[3]));

            StringBuilder text = new StringBuilder();
            for (int i = 1; i < lines.size(); i++) {
                if (i > 1) {
                    text.append('\n');
                }
                text.append(lines.get(i));
            }

            TextDisplay display = world.spawn(loc, TextDisplay.class);
            display.text(plugin.placeholders().of(null, text.toString()));
            display.setBillboard(Display.Billboard.CENTER);
            display.setPersistent(false);
            spawned.add(display.getUniqueId());
        } catch (Exception e) {
            plugin.getLogger().warning("Could not load hologram " + file.getName() + ": " + e.getMessage());
        }
    }
}
