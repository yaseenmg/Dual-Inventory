package com.example.dualinventory.network;

import com.example.dualinventory.DualInventoryMod;
import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.capability.InventorySwapService;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Networking for the mod:
 *  - C2S "swap_request": empty payload, client asks the server to swap its inventory.
 *  - S2C "sync_active": one byte (active slot ordinal), keeps the client label accurate.
 */
public final class NetworkHandler {

    public static final ResourceLocation SWAP_REQUEST =
            new ResourceLocation(DualInventoryMod.MOD_ID, "swap_request");
    public static final ResourceLocation SYNC_ACTIVE =
            new ResourceLocation(DualInventoryMod.MOD_ID, "sync_active");

    private NetworkHandler() {}

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(SWAP_REQUEST,
                (server, player, handler, buf, responseSender) ->
                        server.execute(() -> InventorySwapService.swap(player)));

        // Send the current slot as soon as the player joins, so the client label starts correct.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                syncActiveSlot(handler.player, DualInventoryMod.get(handler.player).getActive()));
    }

    public static void syncActiveSlot(ServerPlayer player, DualInventoryData.Slot slot) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeByte(slot.ordinal());
        ServerPlayNetworking.send(player, SYNC_ACTIVE, buf);
    }
}
