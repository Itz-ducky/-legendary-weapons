package net.legendary;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import java.util.HashMap;
import java.util.Map;

/** Simple per-player named cooldowns, measured in server ticks (no particles, no packets). */
public class Cooldowns {
    private static final Map<String, Long> READY_AT = new HashMap<>();

    private static long now(ServerPlayerEntity p) { return p.getEntityWorld().getServer().getTicks(); }

    /** Returns true and starts the cooldown if ready; otherwise tells the player the time left. */
    public static boolean tryUse(ServerPlayerEntity p, String name, int ticks, boolean message) {
        String key = p.getUuid() + ":" + name;
        long now = now(p);
        long ready = READY_AT.getOrDefault(key, 0L);
        if (now < ready) {
            if (message) p.sendMessage(Text.literal("§cOn cooldown: " + ((ready - now + 19) / 20) + "s"), true);
            return false;
        }
        READY_AT.put(key, now + ticks);
        return true;
    }
}
