package com.example.dualinventory.client;

import com.example.dualinventory.DualInventoryMod;
import com.example.dualinventory.network.SwapRequestPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

@EventBusSubscriber(modid = DualInventoryMod.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {

    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().player == null) return;
        while (KeyBindings.SWAP_INVENTORY.consumeClick()) {
            ClientPacketDistributor.sendToServer(new SwapRequestPayload());
        }
    }
}
