package com.example.dualinventory.capability;

import com.example.dualinventory.DualInventoryMod;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Player data wiring: registers one persistent {@link AttachmentType} for
 * {@link DualInventoryData}. NeoForge saves/loads it with the player entity automatically,
 * and copyOnDeath carries it over to the respawned player.
 */
public final class AttachmentHandler {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DualInventoryMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<DualInventoryData>> DUAL_INVENTORY =
            ATTACHMENT_TYPES.register("dual_inventory", () ->
                    AttachmentType.builder(DualInventoryData::new)
                            .serialize(DualInventoryData.MAP_CODEC)
                            .copyOnDeath()
                            .build());

    private AttachmentHandler() {}

    public static void register(IEventBus modBus) {
        ATTACHMENT_TYPES.register(modBus);
    }

    public static DualInventoryData get(Player player) {
        return player.getData(DUAL_INVENTORY.get());
    }

    public static DualInventoryData getOrNull(Player player) {
        return player.getExistingDataOrNull(DUAL_INVENTORY.get());
    }
}
