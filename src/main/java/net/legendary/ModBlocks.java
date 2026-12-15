package net.legendary;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.legendary.ritual.RitualAltarBlock;
import net.legendary.ritual.RitualAltarBlockEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModBlocks {
    public static Block ALTAR;
    public static BlockEntityType<RitualAltarBlockEntity> ALTAR_BE;

    public static void init() {
        Identifier id = Identifier.of(LegendaryWeapons.ID, "ritual_altar");
        RegistryKey<Block> bk = RegistryKey.of(RegistryKeys.BLOCK, id);
        ALTAR = Registry.register(Registries.BLOCK, bk,
                new RitualAltarBlock(AbstractBlock.Settings.create().registryKey(bk).strength(5.0f, 1200.0f)));
        RegistryKey<Item> ik = RegistryKey.of(RegistryKeys.ITEM, id);
        Registry.register(Registries.ITEM, ik,
                new BlockItem(ALTAR, new Item.Settings().registryKey(ik).useBlockPrefixedTranslationKey()));
        ALTAR_BE = Registry.register(Registries.BLOCK_ENTITY_TYPE, id,
                FabricBlockEntityTypeBuilder.create(RitualAltarBlockEntity::new, ALTAR).build());
    }
}
