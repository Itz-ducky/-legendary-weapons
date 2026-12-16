package net.legendary.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.legendary.ModEntities;
import net.legendary.ModItems;
import net.legendary.net.AbilityPayload;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class LegendaryClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // NOTE: on 1.21.9+ KeyBinding needs a Category; MISC is the safest built-in one.
        KeyBinding k1 = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.legendaryweapons.ability1",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, KeyBinding.Category.MISC));
        KeyBinding k2 = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.legendaryweapons.ability2",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (k1.wasPressed()) ClientPlayNetworking.send(new AbilityPayload(1));
            while (k2.wasPressed()) ClientPlayNetworking.send(new AbilityPayload(2));
        });

        // Left click with the spear = lunge (the normal swing still happens too)
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (player.getMainHandStack().isOf(ModItems.SPEAR)) ClientPlayNetworking.send(new AbilityPayload(3));
            return false;
        });

        EntityRendererRegistry.register(ModEntities.SPEAR, FlyingItemEntityRenderer::new);
    }
}
