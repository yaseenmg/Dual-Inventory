package com.example.dualinventory.client;

import com.example.dualinventory.capability.DualInventoryData;

/** Client-side copy of the active slot, kept in sync by the S2C "sync_active" payload. */
public final class ClientDualInventoryState {

    private static DualInventoryData.Slot active = DualInventoryData.Slot.A;

    private ClientDualInventoryState() {}

    public static void setActive(DualInventoryData.Slot slot) {
        active = slot;
    }

    public static DualInventoryData.Slot getActive() {
        return active;
    }

    public static String label() {
        return active == DualInventoryData.Slot.A ? "A" : "B";
    }
}
