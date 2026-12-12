package com.example.dualinventory;

import com.example.dualinventory.capability.CapabilityHandler;
import com.example.dualinventory.network.NetworkHandler;
import net.minecraft.resources.Identifier;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Dual Inventory (Forge 26.3) - gives each player two independently-saved inventories
 * (A and B) that can be instantly swapped with a keybind (default: Z). Swapping covers the
 * main inventory, armor and offhand, and persists across logout/world exit via a Forge
 * capability attached to the player entity.
 */
@Mod(DualInventoryMod.MOD_ID)
public class DualInventoryMod {

    public static final String MOD_ID = "dualinventory";

    public DualInventoryMod(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();

        CapabilityHandler.register(modBusGroup);
        NetworkHandler.init();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
