package com.example.dualinventory.network;

import com.example.dualinventory.DualInventoryMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Empty payload: client asks the server to swap this player's active inventory. */
public record SwapRequestPayload() implements CustomPacketPayload {

    public static final Type<SwapRequestPayload> TYPE =
            new Type<>(DualInventoryMod.id("swap_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SwapRequestPayload> CODEC =
            StreamCodec.of((buf, payload) -> {}, buf -> new SwapRequestPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
