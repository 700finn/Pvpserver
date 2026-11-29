package de.pvpclub;

import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class Menu implements InventoryHolder {

    private static final int[] SLOTS = {11, 13, 15};
    private final Inventory inv;

    public Menu(QueueManager queue) {
        inv = Bukkit.createInventory(this, 27, PvPClub.msg("<dark_gray>Spielmodus wählen"));
        Kit[] kits = Kit.values();
        for (int i = 0; i < kits.length && i < SLOTS.length; i++) {
            ItemStack it = new ItemStack(kits[i].icon());
            ItemMeta m = it.getItemMeta();
            m.displayName(PvPClub.msg("<aqua>" + kits[i].display())
                    .decoration(TextDecoration.ITALIC, false));
            m.lore(List.of(
                    PvPClub.msg("<gray>In der Queue: <white>" + queue.size(kits[i]))
                            .decoration(TextDecoration.ITALIC, false),
                    PvPClub.msg("<yellow>Klicken zum Beitreten")
                            .decoration(TextDecoration.ITALIC, false)));
            it.setItemMeta(m);
            inv.setItem(SLOTS[i], it);
        }
    }

    public static Kit kitAt(int slot) {
        Kit[] kits = Kit.values();
        for (int i = 0; i < SLOTS.length && i < kits.length; i++) {
            if (SLOTS[i] == slot) return kits[i];
        }
        return null;
    }

    @Override
    public Inventory getInventory() {
        return inv;
    }
}
