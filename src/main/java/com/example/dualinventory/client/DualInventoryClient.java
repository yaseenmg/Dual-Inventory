package com.example.dualinventory.client;

import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.network.SwapRequestPayload;
import com.example.dualinventory.network.SyncActivePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class DualInventoryClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyBindings.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (KeyBindings.SWAP_INVENTORY.consumeClick()) {
                ClientPlayNetworking.send(new SwapRequestPayload());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncActivePayload.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    DualInventoryData.Slot[] values = DualInventoryData.Slot.values();
                    ClientDualInventoryState.setActive(values[Math.floorMod(payload.slot(), values.length)]);
                }));
    }
}
