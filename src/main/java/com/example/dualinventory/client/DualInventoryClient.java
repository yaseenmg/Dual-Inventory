package com.example.dualinventory.client;

import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.network.NetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

public class DualInventoryClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyBindings.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (KeyBindings.SWAP_INVENTORY.consumeClick()) {
                ClientPlayNetworking.send(NetworkHandler.SWAP_REQUEST, PacketByteBufs.empty());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(NetworkHandler.SYNC_ACTIVE,
                (client, handler, buf, responseSender) -> {
                    int ordinal = buf.readByte();
                    client.execute(() -> {
                        DualInventoryData.Slot[] values = DualInventoryData.Slot.values();
                        ClientDualInventoryState.setActive(values[Math.floorMod(ordinal, values.length)]);
                    });
                });
    }
}
