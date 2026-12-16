package net.legendary.item;

import net.legendary.Cooldowns;
import net.legendary.LegendaryWeapons;
import net.legendary.entity.SpearProjectileEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * Left click = lunge forward (no hunger cost). Key 1 = throw it like a Loyalty trident (60 sec cooldown).
 * Every hit (melee, lunge or throw) sets the target on fire and applies Wither.
 */
public class LegendarySpearItem extends Item implements AbilityItem {
    public static final int THROW_COOLDOWN = 60 * 20;
    public static final int LUNGE_COOLDOWN = 4 * 20;
    public static final float LUNGE_DAMAGE = 8.0f;

    public LegendarySpearItem(Settings s) { super(s); }

    public static void applyHitEffects(LivingEntity target) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 0));
        target.setOnFireFor(5);
    }

    /** Lunge forward and hit everything in the path. No hunger is ever consumed. */
    private static void lunge(ServerPlayerEntity p) {
        if (!Cooldowns.tryUse(p, "spear_lunge", LUNGE_COOLDOWN, true)) return;
        ServerWorld sw = p.getEntityWorld();
        Vec3d look = p.getRotationVector();
        p.setVelocity(look.x * 1.6, look.y * 1.6 + 0.2, look.z * 1.6);
        LegendaryWeapons.sendVelocity(p);
        var box = p.getBoundingBox().stretch(look.multiply(5.0)).expand(1.0);
        for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, box, x -> x != p && x.isAlive())) {
            e.damage(sw, sw.getDamageSources().playerAttack(p), LUNGE_DAMAGE);
            applyHitEffects(e);
        }
    }

    @Override
    public void activate(ServerPlayerEntity p, ItemStack stack, int which) {
        if (which == 3) { lunge(p); return; }   // 3 = left click (sent by the client)
        if (!Cooldowns.tryUse(p, "spear_throw", THROW_COOLDOWN, true)) return;
        ServerWorld w = p.getEntityWorld();
        SpearProjectileEntity spear = new SpearProjectileEntity(w, p);
        spear.setVelocity(p, p.getPitch(), p.getYaw(), 0.0f, 2.5f, 0.5f);
        w.spawnEntity(spear);
    }
}
