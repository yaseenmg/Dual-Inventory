package com.example.dualinventory.event;

import com.example.dualinventory.capability.AttachmentHandler;
import com.example.dualinventory.capability.DualInventoryData;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

/**
 * Fabric recreates the player entity on respawn/dimension travel; the persistent attachment
 * is saved on disk and copied on death, but this explicit copy also covers dimension changes
 * within the same session.
 */
public final class PlayerEvents {

    private PlayerEvents() {}

    public static void register() {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            DualInventoryData oldData = AttachmentHandler.getOrNull(oldPlayer);
            if (oldData == null) return;
            AttachmentHandler.get(newPlayer).copyFrom(oldData);
        });
    }
}
