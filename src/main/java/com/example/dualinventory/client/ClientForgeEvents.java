package com.example.dualinventory.client;

import com.example.dualinventory.capability.CapabilityHandler;
import com.example.dualinventory.capability.DualInventoryData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Draws the "[A]"/"[B]" label on the vanilla inventory screen. Registered separately from
 * {@link ClientSetup} because ScreenEvent.Render.Post fires on MinecraftForge.EVENT_BUS
 * (a regular Forge-bus event, NOT IModBusEvent) - bundling it with a mod-bus-only class
 * (like FMLClientSetupEvent's handler) causes Forge to reject the whole class at registration
 * time with an IllegalArgumentException, since it validates every @SubscribeEvent method's
 * parameter type against the specific bus the class is registered on.
 * <p>
 * leftPos/topPos are protected in AbstractContainerScreen; this mod ships an
 * accesstransformer.cfg that widens them to public, so they can be read directly here.
 */
public class ClientForgeEvents {

    @SubscribeEvent
    public static void onInventoryScreenRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen screen)) return;

        var player = Minecraft.getInstance().player;
        if (player == null) return;

        DualInventoryData.Slot active = CapabilityHandler.getOptional(player)
                .map(DualInventoryData::getActive)
                .orElse(DualInventoryData.Slot.A);

        String label = "[" + (active == DualInventoryData.Slot.A ? "A" : "B") + "]";

        int x = screen.leftPos + 90;
        int y = screen.topPos + 6;

        event.getGuiGraphics().drawString(Minecraft.getInstance().font, label, x, y, 0x55FF55, false);
    }
}
