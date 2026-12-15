package net.legendary;

import net.legendary.entity.SpearProjectileEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final RegistryKey<EntityType<?>> SPEAR_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(LegendaryWeapons.ID, "spear_projectile"));
    public static final EntityType<SpearProjectileEntity> SPEAR = Registry.register(Registries.ENTITY_TYPE, SPEAR_KEY,
            EntityType.Builder.<SpearProjectileEntity>create(SpearProjectileEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5f, 0.5f).maxTrackingRange(4).trackingTickInterval(10).build(SPEAR_KEY));

    public static void init() { }
}
