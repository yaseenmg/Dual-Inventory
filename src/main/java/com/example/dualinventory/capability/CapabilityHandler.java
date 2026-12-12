package com.example.dualinventory.capability;

import com.example.dualinventory.DualInventoryMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Optional;

public class CapabilityHandler {

    public static Capability<DualInventoryData> DUAL_INVENTORY =
            CapabilityManager.get(new CapabilityToken<>() {});

    private static final ResourceLocation ID = DualInventoryMod.id("dual_inventory");

    public static void register(IEventBus modBus) {
        modBus.addListener(CapabilityHandler::onRegisterCapabilities);
        MinecraftForge.EVENT_BUS.register(Registrar.class);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(DualInventoryData.class);
    }

    /** Convenience accessor with a safe empty-data fallback. */
    public static DualInventoryData get(Player player) {
        return player.getCapability(DUAL_INVENTORY).orElseGet(DualInventoryData::new);
    }

    public static Optional<DualInventoryData> getOptional(Player player) {
        return player.getCapability(DUAL_INVENTORY).resolve();
    }

    /** Separate holder so the attach listener can be registered on the Forge event bus. */
    public static final class Registrar {
        private Registrar() {}

        @SubscribeEvent
        public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                event.addCapability(ID, new DualInventoryProvider());
            }
        }
    }
}
