package com.example.dualinventory;

import com.example.dualinventory.capability.AttachmentHandler;
import com.example.dualinventory.client.ClientSetup;
import com.example.dualinventory.event.PlayerEvents;
import com.example.dualinventory.network.NetworkHandler;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Dual Inventory (NeoForge 1.21.1) - gives each player two independently-saved inventories
 * (A and B) that can be instantly swapped with a keybind (default: Z). Swapping covers the
 * main inventory, armor and offhand, and persists across logout/world exit through a
 * NeoForge data attachment on the player entity.
 */
@Mod(DualInventoryMod.MOD_ID)
public class DualInventoryMod {

    public static final String MOD_ID = "dualinventory";

    public DualInventoryMod(IEventBus modBus, ModContainer container) {
        AttachmentHandler.register(modBus);
        NetworkHandler.register(modBus);

        NeoForge.EVENT_BUS.register(PlayerEvents.class);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.register(modBus);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
