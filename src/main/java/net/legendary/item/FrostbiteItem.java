package net.legendary.item;

import net.legendary.Cooldowns;
import net.legendary.LegendaryWeapons;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class FrostbiteItem extends Item implements AbilityItem {
    public static final int FREEZE_COOLDOWN = 60 * 20;   // freeze can trigger once every 60 sec
    public static final int LUNGE_COOLDOWN = 10 * 20;    // change if you want
    public static final double LUNGE_VELOCITY = 1.343;   // ~10 blocks of height

    public FrostbiteItem(Settings s) { super(s); }

    /** Called from the damage event on every melee hit. */
    public static void onHit(ServerPlayerEntity attacker, LivingEntity target) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 0), attacker); // Slowness I
        if (Cooldowns.tryUse(attacker, "frostbite_freeze", FREEZE_COOLDOWN, false)) {
            // "Freeze": Slowness VII (can't move) for 3s + the powdered-snow freeze overlay
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 6), attacker);
            target.setFrozenTicks(target.getMinFreezeDamageTicks() + 60);
            attacker.sendMessage(Text.literal("§bFrozen!"), true);
        }
    }

    @Override
    public void activate(ServerPlayerEntity p, ItemStack stack, int which) {
        if (!Cooldowns.tryUse(p, "frostbite_lunge", LUNGE_COOLDOWN, true)) return;
        LegendaryWeapons.launch(p, LUNGE_VELOCITY);
    }
}
