package de.pvpclub;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class Match {

    public enum State { COUNTDOWN, RUNNING, ENDED }

    private final PvPClub plugin;
    private final Player a;
    private final Player b;
    private final Kit kit;
    private final Arena arena;
    private State state = State.COUNTDOWN;
    private boolean finished = false;

    public Match(PvPClub plugin, Player a, Player b, Kit kit, Arena arena) {
        this.plugin = plugin;
        this.a = a;
        this.b = b;
        this.kit = kit;
        this.arena = arena;
    }

    public State state() { return state; }

    public Player opponent(Player p) {
        return p.getUniqueId().equals(a.getUniqueId()) ? b : a;
    }

    public void start() {
        plugin.matches().put(a.getUniqueId(), this);
        plugin.matches().put(b.getUniqueId(), this);
        prepare(a, arena.spawn1(), b);
        prepare(b, arena.spawn2(), a);

        new BukkitRunnable() {
            int t = 5;

            @Override
            public void run() {
                if (state == State.ENDED) {
                    cancel();
                    return;
                }
                if (t == 0) {
                    state = State.RUNNING;
                    both(Title.title(PvPClub.msg("<green><bold>LOS!"), Component.empty()), Sound.ENTITY_ENDER_DRAGON_GROWL);
                    cancel();
                    return;
                }
                both(Title.title(PvPClub.msg("<yellow>" + t), Component.empty()), Sound.BLOCK_NOTE_BLOCK_PLING);
                t--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void prepare(Player p, Location spawn, Player opponent) {
        p.closeInventory();
        p.setGameMode(GameMode.SURVIVAL);
        p.getActivePotionEffects().forEach(e -> p.removePotionEffect(e.getType()));
        p.setHealth(p.getAttribute(Attribute.MAX_HEALTH).getValue());
        p.setFoodLevel(20);
        p.setSaturation(20f);
        p.setFireTicks(0);
        p.teleport(spawn);
        kit.apply(p);
        p.sendMessage(PvPClub.msg("<gray>Match gegen <white>" + opponent.getName()
                + " <gray>(" + kit.display() + ")"));
    }

    private void both(Title title, Sound sound) {
        for (Player p : new Player[]{a, b}) {
            if (!p.isOnline()) continue;
            p.showTitle(title);
            p.playSound(p.getLocation(), sound, 1f, 1f);
        }
    }

    public void end(Player winner, Player loser) {
        if (state == State.ENDED) return;
        state = State.ENDED;

        winner.sendMessage(PvPClub.msg("<green>Du hast gegen <white>" + loser.getName() + "<green> gewonnen!"));
        winner.showTitle(Title.title(PvPClub.msg("<gold><bold>SIEG"), Component.empty()));
        winner.setInvulnerable(true);
        if (loser.isOnline()) {
            loser.sendMessage(PvPClub.msg("<red>Du hast gegen <white>" + winner.getName() + "<red> verloren."));
            loser.showTitle(Title.title(PvPClub.msg("<red><bold>NIEDERLAGE"), Component.empty()));
            loser.setGameMode(GameMode.SPECTATOR);
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, this::finish, 80L);
    }

    /** Beim Herunterfahren: sofort aufräumen. */
    public void abort() {
        state = State.ENDED;
        finish();
    }

    private void finish() {
        if (finished) return;
        finished = true;
        for (Player p : new Player[]{a, b}) {
            UUID id = p.getUniqueId();
            plugin.matches().remove(id);
            if (p.isOnline()) plugin.sendToLobby(p);
        }
        plugin.arenas().release(arena);
    }
}
