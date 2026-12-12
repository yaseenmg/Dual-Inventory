package com.example.dualinventory.client;

import net.neoforged.bus.api.IEventBus;

/** Client-only mod-bus wiring; only touched from DualInventoryMod when running on a client. */
public final class ClientSetup {

    private ClientSetup() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(KeyBindings::register);
    }
}
