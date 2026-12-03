package com.cashmod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CashSyncPayload(long amount) implements CustomPayload {
    public static final CustomPayload.Id<CashSyncPayload> ID =
            new CustomPayload.Id<>(Identifier.of(CashMod.MODID, "cash_sync"));
    public static final PacketCodec<RegistryByteBuf, CashSyncPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_LONG, CashSyncPayload::amount, CashSyncPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
