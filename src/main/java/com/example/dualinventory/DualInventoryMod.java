package com.example.dualinventory;

import com.example.dualinventory.capability.CapabilityHandler;
import com.example.dualinventory.event.PlayerEvents;
import com.example.dualinventory.network.NetworkHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Dual Inventory (Forge 1.21.1) - gives each player two independently-saved inventories
 * (A and B) that can be instantly swapped with a keybind (default: Z). Swapping covers the
 * main inventory, armor and offhand, and persists across logout/world exit via a Forge
 * capability attached to the player entity.
 */
@Mod(DualInventoryMod.MOD_ID)
public class DualInventoryMod {

    public static final String MOD_ID = "dualinventory";

    public DualInventoryMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();

        CapabilityHandler.register(modBus);
        NetworkHandler.init();

        MinecraftForge.EVENT_BUS.register(PlayerEvents.class);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
