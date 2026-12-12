package com.example.dualinventory.network;

import com.example.dualinventory.capability.AttachmentHandler;
import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.capability.InventorySwapService;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * Networking for the mod:
 *  - C2S "swap_request": empty payload, client asks the server to swap its inventory.
 *  - S2C "sync_active": one byte (active slot ordinal), keeps the client label accurate.
 */
public final class NetworkHandler {

    private NetworkHandler() {}

    public static void registerServer() {
        PayloadTypeRegistry.serverboundPlay().register(SwapRequestPayload.TYPE, SwapRequestPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncActivePayload.TYPE, SyncActivePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SwapRequestPayload.TYPE,
                (payload, context) -> context.server().execute(() ->
                        InventorySwapService.swap(context.player())));

        // Send the current slot as soon as the player joins, so the client label starts correct.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                syncActiveSlot(handler.player, AttachmentHandler.get(handler.player).getActive()));
    }

    public static void syncActiveSlot(ServerPlayer player, DualInventoryData.Slot slot) {
        ServerPlayNetworking.send(player, new SyncActivePayload((byte) slot.ordinal()));
    }
}
