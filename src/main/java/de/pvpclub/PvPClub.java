package de.pvpclub;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class PvPClub extends JavaPlugin {

    private final Map<UUID, Match> matches = new HashMap<>();
    private NamespacedKey queueKey;
    private ArenaManager arenas;
    private QueueManager queue;

    @Override
    public void onEnable() {
        queueKey = new NamespacedKey(this, "queue_item");
        arenas = new ArenaManager(this);
        queue = new QueueManager(this);
        getServer().getPluginManager().registerEvents(new PvPListener(this), this);
        for (Player p : Bukkit.getOnlinePlayers()) sendToLobby(p);
    }

    @Override
    public void onDisable() {
        for (Match m : new HashSet<>(matches.values())) m.abort();
    }

    public static Component msg(String mini) {
        return MiniMessage.miniMessage().deserialize(mini);
    }

    public Map<UUID, Match> matches() { return matches; }
    public ArenaManager arenas() { return arenas; }
    public QueueManager queue() { return queue; }

    public Location lobbySpawn() {
        World w = Bukkit.getWorlds().get(0);
        return w.getSpawnLocation().add(0.5, 0, 0.5);
    }

    /** Setzt den Spieler komplett zurück und gibt ihm das Queue-Item. */
    public void sendToLobby(Player p) {
        p.setInvulnerable(false);
        p.getInventory().clear();
        p.getActivePotionEffects().forEach(e -> p.removePotionEffect(e.getType()));
        p.setGameMode(GameMode.ADVENTURE);
        p.setHealth(p.getAttribute(Attribute.MAX_HEALTH).getValue());
        p.setFoodLevel(20);
        p.setSaturation(20f);
        p.setFireTicks(0);
        p.teleport(lobbySpawn());
        p.getInventory().setItem(4, queueItem(false));
        p.getInventory().setHeldItemSlot(4);
    }

    public ItemStack queueItem(boolean queued) {
        ItemStack it = new ItemStack(queued ? org.bukkit.Material.RED_DYE : org.bukkit.Material.DIAMOND_SWORD);
        ItemMeta m = it.getItemMeta();
        m.displayName(msg(queued
                ? "<red>Queue verlassen <gray>(Rechtsklick)"
                : "<aqua>Spiel suchen <gray>(Rechtsklick)")
                .decoration(TextDecoration.ITALIC, false));
        m.getPersistentDataContainer().set(queueKey, PersistentDataType.BYTE, (byte) 1);
        it.setItemMeta(m);
        return it;
    }

    public boolean isQueueItem(ItemStack it) {
        return it != null && it.hasItemMeta()
                && it.getItemMeta().getPersistentDataContainer().has(queueKey, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] args) {
        if (!(s instanceof Player p)) return true;
        if (matches.containsKey(p.getUniqueId())) {
            p.sendMessage(msg("<red>Du bist gerade in einem Match."));
            return true;
        }
        if (c.getName().equalsIgnoreCase("leavequeue")) {
            queue.leave(p, true);
        } else {
            p.openInventory(new Menu(queue).getInventory());
        }
        return true;
    }
}
