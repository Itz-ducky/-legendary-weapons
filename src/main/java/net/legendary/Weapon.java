package net.legendary;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.LinkedHashMap;
import java.util.Map;

/** The five legendary weapons and their ritual recipes (item -> total count). */
public enum Weapon {
    FROSTBITE("Frostbite"),
    VOID_WALKER("Void Walker"),
    LIFESTEAL_SWORD("Lifesteal Sword"),
    ALL_ENCHANT_TRIDENT("Trident of All Enchants"),
    SPEAR("Legendary Spear");

    public final String display;
    Weapon(String display) { this.display = display; }

    public Item item() {
        return switch (this) {
            case FROSTBITE -> ModItems.FROSTBITE;
            case VOID_WALKER -> ModItems.VOID_WALKER;
            case LIFESTEAL_SWORD -> ModItems.LIFESTEAL_SWORD;
            case ALL_ENCHANT_TRIDENT -> ModItems.TRIDENT;
            case SPEAR -> ModItems.SPEAR;
        };
    }

    public Map<Item, Integer> recipe() {
        Map<Item, Integer> r = new LinkedHashMap<>();
        switch (this) {
            case FROSTBITE -> { // YOUR recipe: 1 heavy core, 16 breeze rods, 32 diamond blocks, 6 stacks of ice
                r.put(Items.HEAVY_CORE, 1);
                r.put(Items.BREEZE_ROD, 16);
                r.put(Items.DIAMOND_BLOCK, 32);
                r.put(Items.ICE, 6 * 64);
            }
            // ---- PLACEHOLDER recipes: replace with your own ----
            case VOID_WALKER -> {
                r.put(Items.HEAVY_CORE, 1);
                r.put(Items.ENDER_EYE, 32);
                r.put(Items.DIAMOND_BLOCK, 32);
                r.put(Items.OBSIDIAN, 2 * 64);
            }
            case LIFESTEAL_SWORD -> {
                r.put(Items.NETHER_STAR, 1);
                r.put(Items.DIAMOND_BLOCK, 32);
                r.put(Items.REDSTONE_BLOCK, 64);
            }
            case ALL_ENCHANT_TRIDENT -> {
                r.put(Items.TRIDENT, 1);
                r.put(Items.HEART_OF_THE_SEA, 1);
                r.put(Items.DIAMOND_BLOCK, 32);
                r.put(Items.PRISMARINE, 2 * 64);
            }
            case SPEAR -> {
                r.put(Items.NETHERITE_INGOT, 4);
                r.put(Items.DIAMOND_BLOCK, 32);
                r.put(Items.BLAZE_ROD, 32);
                r.put(Items.WITHER_SKELETON_SKULL, 3);
            }
        }
        return r;
    }

    public static Weapon byName(String s) {
        for (Weapon w : values()) if (w.name().equalsIgnoreCase(s)) return w;
        return null;
    }
}
