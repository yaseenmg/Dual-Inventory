package com.example.dualinventory.capability;

import com.example.dualinventory.DualInventoryMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

public class CapabilityHandler {

    public static Capability<DualInventoryData> DUAL_INVENTORY =
            CapabilityManager.get(new CapabilityToken<>() {});

    private static final net.minecraft.resources.Identifier ID = DualInventoryMod.id("dual_inventory");

    public static void register(BusGroup modBusGroup) {
        // DualInventoryData is annotated with @AutoRegisterCapability, so Forge registers the
        // capability automatically while scanning this mod during loading.
    }

    /** Convenience accessor with a safe empty-data fallback. */
    public static DualInventoryData get(Player player) {
        return player.getCapability(DUAL_INVENTORY).orElseGet(DualInventoryData::new);
    }

    public static Optional<DualInventoryData> getOptional(Player player) {
        return player.getCapability(DUAL_INVENTORY).resolve();
    }

    /** Game-bus listener that attaches the provider to every player entity. */
    @Mod.EventBusSubscriber(modid = DualInventoryMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Registrar {

        private Registrar() {}

        @SubscribeEvent
        public static void onAttachCapabilities(AttachCapabilitiesEvent.Entities event) {
            if (event.getObject() instanceof Player) {
                event.addCapability(ID, new DualInventoryProvider());
            }
        }
    }
}
