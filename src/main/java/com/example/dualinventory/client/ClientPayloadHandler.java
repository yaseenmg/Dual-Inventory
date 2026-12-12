package com.example.dualinventory.client;

import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.network.SyncActivePayload;

/** Client-only payload handling, kept in its own class so the server never loads it. */
public final class ClientPayloadHandler {

    private ClientPayloadHandler() {}

    public static void handleSyncActive(SyncActivePayload payload) {
        DualInventoryData.Slot[] values = DualInventoryData.Slot.values();
        ClientDualInventoryState.setActive(values[Math.floorMod(payload.slot(), values.length)]);
    }
}
