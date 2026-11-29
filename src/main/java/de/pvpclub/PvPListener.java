package de.pvpclub;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class PvPListener implements Listener {

    private final PvPClub plugin;

    public PvPListener(PvPClub plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        plugin.sendToLobby(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        plugin.queue().leave(p, false);
        Match m = plugin.matches().get(p.getUniqueId());
        if (m != null) m.end(m.opponent(p), p); // Aufgabe = Niederlage
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack it = e.getItem();
        if (!plugin.isQueueItem(it)) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        if (plugin.matches().containsKey(p.getUniqueId())) return;
        if (plugin.queue().isQueued(p)) {
            plugin.queue().leave(p, true);
        } else {
            p.openInventory(new Menu(plugin.queue()).getInventory());
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getInventory().getHolder() instanceof Menu) {
            e.setCancelled(true);
            if (e.getClickedInventory() == e.getInventory()) {
                Kit k = Menu.kitAt(e.getSlot());
                if (k != null) {
                    p.closeInventory();
                    plugin.queue().join(p, k);
                }
            }
            return;
        }
        if (!plugin.matches().containsKey(p.getUniqueId()) && !p.hasPermission("pvpclub.build")) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Match m = plugin.matches().get(p.getUniqueId());
        if (m == null || m.state() != Match.State.RUNNING) {
            e.setCancelled(true);
            return;
        }
        if (e.getFinalDamage() >= p.getHealth()) {
            e.setCancelled(true); // kein Todesbildschirm
            m.end(m.opponent(p), p);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Match m = plugin.matches().get(e.getPlayer().getUniqueId());
        if (m == null || m.state() != Match.State.COUNTDOWN) return;
        if (e.getFrom().getX() != e.getTo().getX() || e.getFrom().getZ() != e.getTo().getZ()) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent e) {
        if (!plugin.matches().containsKey(e.getPlayer().getUniqueId())) e.setCancelled(true);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (plugin.matches().containsKey(p.getUniqueId()) || !p.hasPermission("pvpclub.build")) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        if (plugin.matches().containsKey(p.getUniqueId()) || !p.hasPermission("pvpclub.build")) {
            e.setCancelled(true);
        }
    }
}
