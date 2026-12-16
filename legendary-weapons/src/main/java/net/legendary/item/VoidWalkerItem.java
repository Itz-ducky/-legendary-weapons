package net.legendary.item;

import net.legendary.Cooldowns;
import net.legendary.LegendaryWeapons;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class VoidWalkerItem extends Item implements AbilityItem {
    public static final int PEARL_COOLDOWN = 15 * 20;    // 15 sec
    public static final int LAUNCH_COOLDOWN = 20 * 20;   // change if you want
    public static final double LAUNCH_VELOCITY = 1.693;  // ~15 blocks of height

    public VoidWalkerItem(Settings s) { super(s); }

    @Override
    public void activate(ServerPlayerEntity p, ItemStack stack, int which) {
        if (which == 1) { // key 1: throw an (infinite) ender pearl
            if (!Cooldowns.tryUse(p, "void_pearl", PEARL_COOLDOWN, true)) return;
            ServerWorld world = p.getEntityWorld();
            EnderPearlEntity pearl = new EnderPearlEntity(world, p, new ItemStack(Items.ENDER_PEARL));
            pearl.setVelocity(p, p.getPitch(), p.getYaw(), 0.0f, 1.5f, 1.0f);
            world.spawnEntity(pearl);
        } else { // key 2: fling yourself up 15 blocks
            if (!Cooldowns.tryUse(p, "void_launch", LAUNCH_COOLDOWN, true)) return;
            LegendaryWeapons.launch(p, LAUNCH_VELOCITY);
        }
    }
}
