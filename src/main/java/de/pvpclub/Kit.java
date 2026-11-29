package de.pvpclub;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

public enum Kit {
    NODEBUFF("NoDebuff", Material.SPLASH_POTION),
    SWORD("Sword", Material.DIAMOND_SWORD),
    AXE("Axe + Schild", Material.DIAMOND_AXE);

    private final String display;
    private final Material icon;

    Kit(String display, Material icon) {
        this.display = display;
        this.icon = icon;
    }

    public String display() { return display; }
    public Material icon() { return icon; }

    public void apply(org.bukkit.entity.Player p) {
        PlayerInventory inv = p.getInventory();
        inv.clear();
        switch (this) {
            case NODEBUFF -> {
                armor(inv, Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE,
                        Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS);
                inv.setItem(0, new ItemStack(Material.DIAMOND_SWORD));
                inv.setItem(1, new ItemStack(Material.ENDER_PEARL, 16));
                ItemStack pot = new ItemStack(Material.SPLASH_POTION);
                PotionMeta pm = (PotionMeta) pot.getItemMeta();
                pm.setBasePotionType(PotionType.STRONG_HEALING);
                pot.setItemMeta(pm);
                for (int i = 0; i < 34; i++) inv.addItem(pot.clone());
            }
            case SWORD -> {
                armor(inv, Material.IRON_HELMET, Material.IRON_CHESTPLATE,
                        Material.IRON_LEGGINGS, Material.IRON_BOOTS);
                inv.setItem(0, new ItemStack(Material.DIAMOND_SWORD));
                inv.setItem(1, new ItemStack(Material.GOLDEN_APPLE, 6));
                inv.setItem(2, new ItemStack(Material.COOKED_BEEF, 16));
            }
            case AXE -> {
                armor(inv, Material.IRON_HELMET, Material.IRON_CHESTPLATE,
                        Material.IRON_LEGGINGS, Material.IRON_BOOTS);
                inv.setItem(0, new ItemStack(Material.DIAMOND_AXE));
                inv.setItemInOffHand(new ItemStack(Material.SHIELD));
                inv.setItem(1, new ItemStack(Material.GOLDEN_APPLE, 4));
            }
        }
        inv.setHeldItemSlot(0);
    }

    private static void armor(PlayerInventory inv, Material h, Material c, Material l, Material b) {
        inv.setHelmet(new ItemStack(h));
        inv.setChestplate(new ItemStack(c));
        inv.setLeggings(new ItemStack(l));
        inv.setBoots(new ItemStack(b));
    }
}
