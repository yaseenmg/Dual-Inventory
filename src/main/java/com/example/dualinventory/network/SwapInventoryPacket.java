package com.example.dualinventory.network;

import com.example.dualinventory.DualInventoryMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Empty packet: client asks the server to swap this player's active inventory. */
public final class SwapInventoryPacket {

    public static final StreamCodec<RegistryFriendlyByteBuf, SwapInventoryPacket> CODEC =
            StreamCodec.of((buf, packet) -> {}, buf -> new SwapInventoryPacket());

    public SwapInventoryPacket() {}

    public static void handle(SwapInventoryPacket packet, CustomPayloadEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                com.example.dualinventory.capability.InventorySwapService.swap(player);
            }
        });
        context.setPacketHandled(true);
    }
}
