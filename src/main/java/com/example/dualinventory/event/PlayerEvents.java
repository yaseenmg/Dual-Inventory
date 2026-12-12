package com.example.dualinventory.event;

import com.example.dualinventory.capability.AttachmentHandler;
import com.example.dualinventory.capability.DualInventoryData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * The player entity is recreated on respawn/dimension travel; the attachment is saved on
 * disk and copied on death, but this explicit copy also covers in-session recreation.
 */
public final class PlayerEvents {

    private PlayerEvents() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(PlayerEvents::onPlayerClone);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        // Death does not clear the saved A/B inventories (they are stored independently of
        // the live vanilla inventory), so the data always carries over.
        DualInventoryData oldData = AttachmentHandler.getOrNull(event.getOriginal());
        if (oldData == null) return;
        AttachmentHandler.get(event.getEntity()).copyFrom(oldData);
    }
}
