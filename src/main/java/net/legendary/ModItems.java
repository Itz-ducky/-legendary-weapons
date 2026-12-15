package net.legendary;

import net.legendary.item.*;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import java.util.function.Function;

public class ModItems {
    public static Item FROSTBITE, VOID_WALKER, LIFESTEAL_SWORD, TRIDENT, SPEAR;

    /** damage = total attack damage shown on the tooltip, speed = attacks per second (vanilla sword = 1.6). */
    static AttributeModifiersComponent attrs(double damage, double speed) {
        return AttributeModifiersComponent.builder()
                .add(EntityAttributes.ATTACK_DAMAGE, new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                        damage - 1.0, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.ATTACK_SPEED, new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                        speed - 4.0, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
                .build();
    }

    static <T extends Item> T reg(String name, Function<Item.Settings, T> factory, AttributeModifiersComponent a) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(LegendaryWeapons.ID, name));
        Item.Settings s = new Item.Settings().registryKey(key).maxCount(1).rarity(Rarity.EPIC).fireproof().attributeModifiers(a);
        return Registry.register(Registries.ITEM, key, factory.apply(s));
    }

    public static void init() {
        FROSTBITE = reg("frostbite", FrostbiteItem::new, attrs(8, 0.6));
        VOID_WALKER = reg("void_walker", VoidWalkerItem::new, attrs(8, 1.0));
        LIFESTEAL_SWORD = reg("lifesteal_sword", LifestealSwordItem::new, attrs(7, 1.6));
        // Trident: 10 damage, 0.6s between swings = 1/0.6 = ~1.67 attacks per second
        TRIDENT = reg("all_enchant_trident", TridentOfAllItem::new, attrs(10, 1.0 / 0.6));
        SPEAR = reg("spear", LegendarySpearItem::new, attrs(8, 1.6));
    }

    /** Builds a ready-to-use stack (sharpness 1 on the sword, enchants on the trident). */
    public static ItemStack create(Weapon w, ServerWorld world) {
        ItemStack s = new ItemStack(w.item());
        if (w == Weapon.LIFESTEAL_SWORD) LifestealSwordItem.setSharpness(world, s, 1);
        if (w == Weapon.ALL_ENCHANT_TRIDENT) TridentOfAllItem.applyMode(world, s, 0);
        return s;
    }
}
