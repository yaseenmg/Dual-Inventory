package com.example.dualinventory.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Registered as a normal vanilla KeyMapping, so the player can freely rebind it from
 * Options > Controls just like any other key - "Z" here is only the default.
 */
public final class KeyBindings {

    public static final String CATEGORY = "key.categories.dualinventory";

    public static final KeyMapping SWAP_INVENTORY = new KeyMapping(
            "key.dualinventory.swap",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            CATEGORY
    );

    private KeyBindings() {}

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(SWAP_INVENTORY);
    }
}
