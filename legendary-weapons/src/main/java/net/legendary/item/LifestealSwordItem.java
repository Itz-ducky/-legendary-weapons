package net.legendary.item;

import net.legendary.LegendaryWeapons;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public class LifestealSwordItem extends Item {
    public static final int MAX_SHARPNESS = 7;
    /** Cap on the extra hearts gained from kills. Raise it (or use Integer.MAX_VALUE) if you want no cap. */
    public static final int MAX_BONUS_HEARTS = 20;
    /** Fraction of damage dealt that heals you. */
    public static final float LIFESTEAL_FRACTION = 0.3f;

    public LifestealSwordItem(Settings s) { super(s); }

    private static RegistryEntry<Enchantment> sharp(ServerWorld w) {
        return w.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
    }

    public static void setSharpness(ServerWorld w, ItemStack s, int level) {
        RegistryEntry<Enchantment> e = sharp(w);
        EnchantmentHelper.apply(s, b -> b.set(e, level));
    }

    public static int getSharpness(ServerWorld w, ItemStack s) {
        return EnchantmentHelper.getLevel(sharp(w), s);
    }

    /** +1 sharpness (max 7) on the sword and +1 extra heart on the player for every kill. */
    public static void onKill(ServerPlayerEntity p, ItemStack sword) {
        ServerWorld w = p.getEntityWorld();
        int level = Math.min(MAX_SHARPNESS, Math.max(1, getSharpness(w, sword)) + 1);
        setSharpness(w, sword, level);
        int hearts = Math.min(MAX_BONUS_HEARTS, p.getAttachedOrElse(LegendaryWeapons.BONUS_HEARTS, 0) + 1);
        p.setAttached(LegendaryWeapons.BONUS_HEARTS, hearts);
        LegendaryWeapons.applyHearts(p);
        p.sendMessage(Text.literal("§cSharpness " + level + "  |  +" + hearts + " hearts"), true);
    }
}
