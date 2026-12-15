package net.legendary.net;

import net.legendary.LegendaryWeapons;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client -> server: "ability key 1 or 2 was pressed". */
public record AbilityPayload(int which) implements CustomPayload {
    public static final CustomPayload.Id<AbilityPayload> ID =
            new CustomPayload.Id<>(Identifier.of(LegendaryWeapons.ID, "ability"));
    public static final PacketCodec<RegistryByteBuf, AbilityPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, AbilityPayload::which, AbilityPayload::new);

    @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}
