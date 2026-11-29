package de.pvpclub;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class QueueManager {

    private final PvPClub plugin;
    private final Map<Kit, Deque<UUID>> queues = new EnumMap<>(Kit.class);
    private final Map<UUID, Kit> queued = new HashMap<>();

    public QueueManager(PvPClub plugin) {
        this.plugin = plugin;
        for (Kit k : Kit.values()) queues.put(k, new ArrayDeque<>());
    }

    public int size(Kit kit) {
        return queues.get(kit).size();
    }

    public boolean isQueued(Player p) {
        return queued.containsKey(p.getUniqueId());
    }

    public void join(Player p, Kit kit) {
        if (plugin.matches().containsKey(p.getUniqueId())) return;
        leave(p, false);
        queues.get(kit).addLast(p.getUniqueId());
        queued.put(p.getUniqueId(), kit);
        p.getInventory().setItem(4, plugin.queueItem(true));
        p.sendMessage(PvPClub.msg("<green>Du suchst jetzt ein <white>" + kit.display() + "<green>-Spiel ..."));
        tryMatch(kit);
    }

    public void leave(Player p, boolean notify) {
        Kit k = queued.remove(p.getUniqueId());
        if (k == null) {
            if (notify) p.sendMessage(PvPClub.msg("<red>Du bist in keiner Queue."));
            return;
        }
        queues.get(k).remove(p.getUniqueId());
        if (!plugin.matches().containsKey(p.getUniqueId())) {
            p.getInventory().setItem(4, plugin.queueItem(false));
        }
        if (notify) p.sendMessage(PvPClub.msg("<yellow>Du hast die Queue verlassen."));
    }

    private void tryMatch(Kit kit) {
        Deque<UUID> q = queues.get(kit);
        while (q.size() >= 2) {
            Player a = Bukkit.getPlayer(q.pollFirst());
            Player b = Bukkit.getPlayer(q.pollFirst());
            if (a == null || !a.isOnline()) {
                if (b != null && b.isOnline()) q.addFirst(b.getUniqueId());
                continue;
            }
            if (b == null || !b.isOnline()) {
                q.addFirst(a.getUniqueId());
                continue;
            }
            queued.remove(a.getUniqueId());
            queued.remove(b.getUniqueId());
            Arena arena = plugin.arenas().create();
            new Match(plugin, a, b, kit, arena).start();
        }
    }
}
