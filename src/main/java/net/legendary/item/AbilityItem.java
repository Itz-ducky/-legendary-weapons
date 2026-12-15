package net.legendary.item;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public interface AbilityItem {
    /** which = 1 for the first ability key (R), 2 for the second (G). Runs on the server. */
    void activate(ServerPlayerEntity player, ItemStack stack, int which);
}
