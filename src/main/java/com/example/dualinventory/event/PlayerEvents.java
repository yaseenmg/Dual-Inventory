package com.example.dualinventory.event;

import com.example.dualinventory.capability.CapabilityHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Forge replaces the Player object on respawn/dimension travel; capabilities are NOT copied
 * automatically unless explicitly handled here. Regular logout/login within the same world
 * already persists correctly (capabilities save to the player's NBT on disk), so this only
 * covers the in-session "new Player instance" case.
 */
public class PlayerEvents {

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        // Death does not clear the saved A/B inventories (they are stored independently of
        // the live vanilla inventory), so the saved slot data must always carry over.
        Player original = event.getOriginal();
        Player created = event.getEntity();

        HolderLookup.Provider provider = created.level().registryAccess();

        CapabilityHandler.getOptional(original).ifPresent(oldData -> {
            CapabilityHandler.get(created).load(provider, oldData.save(provider));
        });
    }
}
