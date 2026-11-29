package de.pvpclub;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Erzeugt Arenen zur Laufzeit in einer Void-Welt und räumt sie nach dem Match wieder ab.
 * Jede Arena liegt auf einem eigenen Slot (Abstand SPACING Blöcke entlang der X-Achse).
 */
public class ArenaManager {

    static final int RADIUS = 16;
    static final int HEIGHT = 9;
    static final int SPACING = 128;
    static final int BASE_Y = 64;

    private record Theme(Material floor, Material alt, Material pillar, Material rim) {}

    private static final List<Theme> THEMES = List.of(
            new Theme(Material.STONE_BRICKS, Material.POLISHED_ANDESITE, Material.DEEPSLATE_BRICKS, Material.STONE_BRICK_SLAB),
            new Theme(Material.SMOOTH_SANDSTONE, Material.CUT_SANDSTONE, Material.SANDSTONE, Material.SANDSTONE_SLAB),
            new Theme(Material.NETHER_BRICKS, Material.RED_NETHER_BRICKS, Material.BLACKSTONE, Material.NETHER_BRICK_SLAB),
            new Theme(Material.QUARTZ_BLOCK, Material.SMOOTH_QUARTZ, Material.QUARTZ_PILLAR, Material.QUARTZ_SLAB),
            new Theme(Material.PRISMARINE_BRICKS, Material.DARK_PRISMARINE, Material.PRISMARINE, Material.PRISMARINE_BRICK_SLAB),
            new Theme(Material.END_STONE_BRICKS, Material.PURPUR_BLOCK, Material.PURPUR_PILLAR, Material.PURPUR_SLAB)
    );

    private final World world;
    private final Set<Integer> used = new HashSet<>();
    private final Random rnd = new Random();

    public ArenaManager(PvPClub plugin) {
        World w = Bukkit.getWorld("pvp_arenas");
        if (w == null) {
            WorldCreator wc = new WorldCreator("pvp_arenas");
            wc.generator(new VoidGenerator());
            w = wc.createWorld();
        }
        this.world = w;
        // Dauerhaft Tag und kein Wetter (ohne Gamerules, damit es versionsunabhängig bleibt)
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            world.setTime(6000);
            world.setStorm(false);
            world.setThundering(false);
        }, 0L, 200L);
    }

    public Arena create() {
        int idx = 0;
        while (used.contains(idx)) idx++;
        used.add(idx);

        int cx = idx * SPACING;
        int cz = 0;
        int y = BASE_Y;
        Theme t = THEMES.get(rnd.nextInt(THEMES.size()));
        int r = RADIUS;

        // Boden im Schachbrettmuster
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                boolean even = Math.floorMod(x + z, 2) == 0;
                set(cx + x, y, cz + z, even ? t.floor() : t.alt());
            }
        }

        // Sichtbarer niedriger Rand
        for (int i = -r; i <= r; i++) {
            set(cx + i, y + 1, cz - r, t.rim());
            set(cx + i, y + 1, cz + r, t.rim());
            set(cx - r, y + 1, cz + i, t.rim());
            set(cx + r, y + 1, cz + i, t.rim());
        }

        // Unsichtbare Barrier-Wände und Decke (verhindert Rauslaufen, Perlen, Bögen)
        for (int i = -(r + 1); i <= r + 1; i++) {
            for (int h = 1; h <= HEIGHT; h++) {
                set(cx + i, y + h, cz - (r + 1), Material.BARRIER);
                set(cx + i, y + h, cz + (r + 1), Material.BARRIER);
                set(cx - (r + 1), y + h, cz + i, Material.BARRIER);
                set(cx + (r + 1), y + h, cz + i, Material.BARRIER);
            }
        }
        for (int x = -(r + 1); x <= r + 1; x++) {
            for (int z = -(r + 1); z <= r + 1; z++) {
                set(cx + x, y + HEIGHT, cz + z, Material.BARRIER);
            }
        }

        // Zufällige, gespiegelte Säulen (fair für beide Seiten)
        int pillars = 6 + rnd.nextInt(5);
        for (int i = 0; i < pillars; i++) {
            int dx = rnd.nextInt(17) - 8;   // -8..8, Spawns liegen bei x = ±12
            int dz = rnd.nextInt(27) - 13;  // -13..13
            int height = 2 + rnd.nextInt(2);
            for (int h = 1; h <= height; h++) {
                set(cx + dx, y + h, cz + dz, t.pillar());
                set(cx - dx, y + h, cz - dz, t.pillar());
            }
        }

        Location center = new Location(world, cx + 0.5, y + 1, cz + 0.5);
        Location s1 = new Location(world, cx - 12 + 0.5, y + 1, cz + 0.5, -90f, 0f);
        Location s2 = new Location(world, cx + 12 + 0.5, y + 1, cz + 0.5, 90f, 0f);
        return new Arena(idx, center, s1, s2);
    }

    public void release(Arena arena) {
        int cx = arena.index() * SPACING;
        int r = RADIUS + 1;
        for (Entity e : world.getNearbyEntities(arena.center(), r + 2, HEIGHT + 4, r + 2)) {
            if (!(e instanceof Player)) e.remove();
        }
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                for (int h = 0; h <= HEIGHT; h++) {
                    set(cx + x, BASE_Y + h, z, Material.AIR);
                }
            }
        }
        used.remove(arena.index());
    }

    private void set(int x, int y, int z, Material m) {
        world.getBlockAt(x, y, z).setType(m, false);
    }
}
