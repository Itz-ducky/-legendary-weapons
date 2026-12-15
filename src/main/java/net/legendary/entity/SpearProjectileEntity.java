package net.legendary.entity;

import net.legendary.ModEntities;
import net.legendary.ModItems;
import net.legendary.item.LegendarySpearItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Flies straight, hits once (or hits a block), then flies back to the thrower like a Loyalty trident. */
public class SpearProjectileEntity extends ThrownItemEntity {
    private boolean returning = false;
    private int age = 0;

    public SpearProjectileEntity(EntityType<? extends SpearProjectileEntity> type, World world) { super(type, world); }

    public SpearProjectileEntity(World world, LivingEntity owner) {
        super(ModEntities.SPEAR, owner, world, new ItemStack(ModItems.SPEAR));
    }

    @Override protected Item getDefaultItem() { return ModItems.SPEAR; }
    @Override protected double getGravity() { return 0.0; }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        if (returning) return;
        if (getEntityWorld() instanceof ServerWorld sw && hit.getEntity() instanceof LivingEntity target && target != getOwner()) {
            target.damage(sw, sw.getDamageSources().thrown(this, getOwner()), 10.0f);
            LegendarySpearItem.applyHitEffects(target);
        }
        returning = true;
    }

    @Override
    protected void onCollision(HitResult hit) {
        if (returning) return;
        if (hit.getType() == HitResult.Type.ENTITY) onEntityHit((EntityHitResult) hit);
        else returning = true; // hit a block: come back (don't discard)
    }

    @Override
    public void tick() {
        super.tick();
        if (getEntityWorld().isClient()) return;
        age++;
        if (age > 20) returning = true;      // max flight out: 1 second
        if (age > 200) { discard(); return; }
        if (returning) {
            Entity owner = getOwner();
            if (owner == null || !owner.isAlive()) { discard(); return; }
            Vec3d to = owner.getEyePos().subtract(getEntityPos());
            if (to.length() < 1.5) { discard(); return; }
            setVelocity(to.normalize().multiply(1.6));
            velocityModified = true;
        }
    }
}
