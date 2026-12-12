package com.example.dualinventory.network;

import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.capability.InventorySwapService;
import com.example.dualinventory.client.ClientPayloadHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Networking for the mod:
 *  - C2S "swap_request": empty payload, client asks the server to swap its inventory.
 *  - S2C "sync_active": one byte (active slot ordinal), keeps the client label accurate.
 */
public final class NetworkHandler {

    private NetworkHandler() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(NetworkHandler::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(SwapRequestPayload.TYPE, SwapRequestPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        InventorySwapService.swap(player);
                    }
                }));

        registrar.playToClient(SyncActivePayload.TYPE, SyncActivePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientPayloadHandler.handleSyncActive(payload)));
    }

    public static void syncActiveSlot(ServerPlayer player, DualInventoryData.Slot slot) {
        PacketDistributor.sendToPlayer(player, new SyncActivePayload((byte) slot.ordinal()));
    }
}
