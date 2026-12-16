package net.legendary.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * Has every trident enchant at once, except that Loyalty / Riptide / Channeling can't coexist in vanilla,
 * so key 1 cycles which one of those three is active. Never gets Sharpness.
 */
public class TridentOfAllItem extends TridentItem implements AbilityItem {
    private static final String[] MODE_NAMES = {"Loyalty", "Riptide", "Channeling"};
    private static final RegistryKey<Enchantment>[] MODES = new RegistryKey[]{
            Enchantments.LOYALTY, Enchantments.RIPTIDE, Enchantments.CHANNELING};
    private static final int[] MODE_LEVELS = {3, 3, 1};

    public TridentOfAllItem(net.minecraft.item.Item.Settings s) { super(s); }

    private static RegistryEntry<Enchantment> entry(ServerWorld w, RegistryKey<Enchantment> k) {
        return w.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(k);
    }

    public static void applyMode(ServerWorld w, ItemStack stack, int mode) {
        EnchantmentHelper.apply(stack, b -> {
            b.remove(e -> true);
            b.set(entry(w, MODES[mode]), MODE_LEVELS[mode]);
            b.set(entry(w, Enchantments.IMPALING), 10);
            b.set(entry(w, Enchantments.UNBREAKING), 5);
            b.set(entry(w, Enchantments.MENDING), 1);
        });
    }

    @Override
    public void activate(ServerPlayerEntity p, ItemStack stack, int which) {
        ServerWorld w = p.getEntityWorld();
        int current = 0;
        for (int i = 0; i < MODES.length; i++) {
            if (EnchantmentHelper.getLevel(entry(w, MODES[i]), stack) > 0) current = i;
        }
        int next = (current + 1) % MODES.length;
        applyMode(w, stack, next);
        p.sendMessage(Text.literal("§3Trident mode: " + MODE_NAMES[next]), true);
    }
}
