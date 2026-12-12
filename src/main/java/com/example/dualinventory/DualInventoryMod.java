package com.example.dualinventory;

import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.event.PlayerEvents;
import com.example.dualinventory.network.NetworkHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dual Inventory (Fabric 1.20.1) - gives each player two independently-saved inventories
 * (A and B) that can be instantly swapped with a keybind (default: Z). Swapping covers the
 * main inventory, armor and offhand, and persists across logout/world exit through a
 * persistent Fabric data attachment on the player entity.
 */
public class DualInventoryMod implements ModInitializer {

    public static final String MOD_ID = "dualinventory";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /**
     * Persistent player data. The attachment API saves it with the player's NBT on disk,
     * and copyOnDeath carries it over to the respawned player entity.
     */
    public static final AttachmentType<DualInventoryData> DUAL_INVENTORY =
            AttachmentRegistry.<DualInventoryData>builder()
                    .persistent(DualInventoryData.CODEC)
                    .copyOnDeath()
                    .initializer(DualInventoryData::new)
                    .buildAndRegister(new ResourceLocation(MOD_ID, "dual_inventory"));

    @Override
    public void onInitialize() {
        NetworkHandler.registerServer();
        PlayerEvents.register();
    }

    /** Returns the player's dual-inventory data, creating an empty one if absent. */
    public static DualInventoryData get(Player player) {
        return target(player).getAttachedOrCreate(DUAL_INVENTORY);
    }

    /** Returns the player's dual-inventory data, or null if nothing is attached yet. */
    public static DualInventoryData getOrNull(Player player) {
        return target(player).getAttached(DUAL_INVENTORY);
    }

    /**
     * AttachmentTarget is injected into Entity by the Fabric API at runtime; the cast through
     * Object keeps this compiling whether or not interface injection is enabled in the IDE.
     */
    private static AttachmentTarget target(Player player) {
        return (AttachmentTarget) (Object) player;
    }
}
