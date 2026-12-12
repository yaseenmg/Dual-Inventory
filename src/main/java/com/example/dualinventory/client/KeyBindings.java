package com.example.dualinventory.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/**
 * Registered as a normal vanilla KeyMapping, so the player can freely rebind it from
 * Options > Controls just like any other key - "Z" here is only the default.
 */
public final class KeyBindings {

    public static final String CATEGORY = "key.categories.dualinventory";

    public static KeyMapping SWAP_INVENTORY;

    private KeyBindings() {}

    public static void register() {
        SWAP_INVENTORY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dualinventory.swap",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                CATEGORY
        ));
    }
}
