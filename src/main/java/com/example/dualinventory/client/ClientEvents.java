package com.example.dualinventory.client;

import com.example.dualinventory.DualInventoryMod;
import com.example.dualinventory.network.NetworkHandler;
import com.example.dualinventory.network.SwapInventoryPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = DualInventoryMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {

    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        if (Minecraft.getInstance().player == null) return;
        while (KeyBindings.SWAP_INVENTORY.consumeClick()) {
            NetworkHandler.CHANNEL.send(new SwapInventoryPacket(), PacketDistributor.SERVER.noArg());
        }
    }
}
