package com.example.dualinventory.capability;

import com.example.dualinventory.DualInventoryMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.player.Player;

/**
 * Player data wiring: one persistent data attachment for {@link DualInventoryData}.
 * The attachment API saves it with the player's NBT, and copyOnDeath carries it over to the
 * respawned player entity.
 */
public final class AttachmentHandler {

    public static final AttachmentType<DualInventoryData> DUAL_INVENTORY =
            AttachmentRegistry.<DualInventoryData>builder()
                    .persistent(DualInventoryData.CODEC)
                    .copyOnDeath()
                    .initializer(DualInventoryData::new)
                    .buildAndRegister(DualInventoryMod.id("dual_inventory"));

    private AttachmentHandler() {}

    /** Called from the mod initializer (the attachment is registered eagerly above). */
    public static void register() {
        // nothing else needed
    }

    public static DualInventoryData get(Player player) {
        return target(player).getAttachedOrCreate(DUAL_INVENTORY);
    }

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
