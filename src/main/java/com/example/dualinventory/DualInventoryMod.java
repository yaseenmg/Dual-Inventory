package com.example.dualinventory;

import com.example.dualinventory.capability.AttachmentHandler;
import com.example.dualinventory.event.PlayerEvents;
import com.example.dualinventory.network.NetworkHandler;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dual Inventory (Fabric 26.1.2) - gives each player two independently-saved inventories
 * (A and B) that can be instantly swapped with a keybind (default: Z). Swapping covers the
 * main inventory, armor and offhand, and persists across logout/world exit through a
 * persistent Fabric data attachment on the player entity.
 */
public class DualInventoryMod implements ModInitializer {

    public static final String MOD_ID = "dualinventory";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        AttachmentHandler.register();
        NetworkHandler.registerServer();
        PlayerEvents.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
