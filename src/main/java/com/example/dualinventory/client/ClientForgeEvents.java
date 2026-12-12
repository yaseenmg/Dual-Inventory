package com.example.dualinventory.client;

import com.example.dualinventory.DualInventoryMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;

/** Draws the "[A]"/"[B]" label on the vanilla inventory screen. */
@EventBusSubscriber(modid = DualInventoryMod.MOD_ID, value = Dist.CLIENT)
public final class ClientForgeEvents {

    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onInventoryScreenRenderForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!(event.getContainerScreen() instanceof InventoryScreen screen)) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        String label = "[" + ClientDualInventoryState.label() + "]";

        int x = screen.getGuiLeft() + 90;
        int y = screen.getGuiTop() + 6;

        event.getGuiGraphics().text(client.font, label, x, y, 0x55FF55, false);
    }
}
