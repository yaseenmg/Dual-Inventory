package com.example.dualinventory.network;

import com.example.dualinventory.DualInventoryMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** One byte (active slot ordinal): keeps the client-side [A]/[B] label accurate. */
public record SyncActivePayload(byte slot) implements CustomPacketPayload {

    public static final Type<SyncActivePayload> TYPE =
            new Type<>(DualInventoryMod.id("sync_active"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncActivePayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeByte(payload.slot()),
                    buf -> new SyncActivePayload(buf.readByte())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
