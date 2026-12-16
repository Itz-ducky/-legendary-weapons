package net.legendary;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.legendary.item.AbilityItem;
import net.legendary.item.FrostbiteItem;
import net.legendary.item.LegendarySpearItem;
import net.legendary.item.LifestealSwordItem;
import net.legendary.net.AbilityPayload;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class LegendaryWeapons implements ModInitializer {
    public static final String ID = "legendaryweapons";

    /** Extra hearts earned by the lifesteal sword (kept across death and restarts). */
    public static final AttachmentType<Integer> BONUS_HEARTS = AttachmentRegistry.create(
            Identifier.of(ID, "bonus_hearts"), b -> b.persistent(Codec.INT).copyOnDeath().initializer(() -> 0));

    /** Weapons that already exist or are being crafted (only 1 copy of each, stored on the overworld). */
    public static final AttachmentType<List<String>> TAKEN = AttachmentRegistry.createPersistent(
            Identifier.of(ID, "taken_weapons"), Codec.STRING.listOf());

    private static final Identifier HEART_MOD_ID = Identifier.of(ID, "kill_hearts");
    /** Players who just launched themselves -> tick of launch (they take no fall damage until they land). */
    private static final Map<UUID, Long> NO_FALL = new HashMap<>();

    @Override
    public void onInitialize() {
        ModItems.init();
        ModBlocks.init();
        ModEntities.init();

        PayloadTypeRegistry.playC2S().register(AbilityPayload.ID, AbilityPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AbilityPayload.ID, (payload, ctx) -> {
            ServerPlayerEntity p = ctx.player();
            ItemStack held = p.getMainHandStack();
            if (held.getItem() instanceof AbilityItem a) a.activate(p, held, payload.which());
        });

        // Melee hit effects: Frostbite slowness/freeze, spear wither+fire, lifesteal healing
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, base, taken, blocked) -> {
            if (blocked || !(source.getAttacker() instanceof ServerPlayerEntity p) || source.getSource() != p) return;
            ItemStack held = p.getMainHandStack();
            if (held.isOf(ModItems.FROSTBITE)) FrostbiteItem.onHit(p, target);
            else if (held.isOf(ModItems.SPEAR)) LegendarySpearItem.applyHitEffects(target);
            else if (held.isOf(ModItems.LIFESTEAL_SWORD)) p.heal(taken * LifestealSwordItem.LIFESTEAL_FRACTION);
        });

        // Every kill with the sword: +1 sharpness (max 7) and +1 heart
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getAttacker() instanceof ServerPlayerEntity p && p.getMainHandStack().isOf(ModItems.LIFESTEAL_SWORD)) {
                LifestealSwordItem.onKill(p, p.getMainHandStack());
            }
        });

        // No fall damage after Frostbite's lunge / Void Walker's launch
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity instanceof ServerPlayerEntity p && NO_FALL.containsKey(p.getUuid()) && source.isIn(DamageTypeTags.IS_FALL)));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getTicks();
            NO_FALL.entrySet().removeIf(e -> {
                ServerPlayerEntity p = server.getPlayerManager().getPlayer(e.getKey());
                long age = now - e.getValue();
                return p == null || age > 600 || (age > 5 && p.isOnGround());
            });
            if (now % 20 == 0) for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) applyHearts(p);
        });

        registerCommands();
    }

    // ---------- helpers used by items ----------
    public static void launch(ServerPlayerEntity p, double upwardVelocity) {
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x, upwardVelocity, v.z);
        sendVelocity(p);
        p.fallDistance = 0;
        NO_FALL.put(p.getUuid(), (long) p.getEntityWorld().getServer().getTicks());
    }

    /** Tells the player's client about a velocity change we made on the server. */
    public static void sendVelocity(ServerPlayerEntity p) {
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(p));
    }

    public static void applyHearts(ServerPlayerEntity p) {
        EntityAttributeInstance attr = p.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (attr == null) return;
        double want = p.getAttachedOrElse(BONUS_HEARTS, 0) * 2.0;
        EntityAttributeModifier cur = attr.getModifier(HEART_MOD_ID);
        if (cur != null && cur.value() == want) return;
        attr.removeModifier(HEART_MOD_ID);
        if (want > 0) attr.addPersistentModifier(new EntityAttributeModifier(HEART_MOD_ID, want, EntityAttributeModifier.Operation.ADD_VALUE));
    }

    // ---------- "only 1 copy" bookkeeping ----------
    public static boolean isTaken(ServerWorld world, Weapon w) {
        return world.getServer().getOverworld().getAttachedOrElse(TAKEN, List.<String>of()).contains(w.name());
    }

    public static void setTaken(ServerWorld world, Weapon w, boolean taken) {
        ServerWorld ow = world.getServer().getOverworld();
        List<String> list = new ArrayList<>(ow.getAttachedOrElse(TAKEN, List.<String>of()));
        list.remove(w.name());
        if (taken) list.add(w.name());
        ow.setAttached(TAKEN, list);
    }

    // ---------- /legendary give|reset <weapon> ----------
    private void registerCommands() {
        List<String> names = Arrays.stream(Weapon.values()).map(Enum::name).toList();
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
            CommandManager.literal("legendary")
                // NOTE: if this line fails to compile on 1.21.11, use .requires(src -> src.hasPermissionLevel(2))
                .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("give").then(CommandManager.argument("weapon", StringArgumentType.word())
                    .suggests((c, b) -> CommandSource.suggestMatching(names, b))
                    .executes(c -> {
                        Weapon w = Weapon.byName(StringArgumentType.getString(c, "weapon"));
                        ServerPlayerEntity p = c.getSource().getPlayer();
                        if (w == null || p == null) return 0;
                        p.giveItemStack(ModItems.create(w, p.getEntityWorld()));
                        return 1;
                    })))
                .then(CommandManager.literal("reset").then(CommandManager.argument("weapon", StringArgumentType.word())
                    .suggests((c, b) -> CommandSource.suggestMatching(names, b))
                    .executes(c -> {
                        Weapon w = Weapon.byName(StringArgumentType.getString(c, "weapon"));
                        if (w == null) return 0;
                        setTaken(c.getSource().getWorld(), w, false);
                        c.getSource().sendFeedback(() -> Text.literal(w.display + " can be crafted again."), true);
                        return 1;
                    })))));
    }
}
