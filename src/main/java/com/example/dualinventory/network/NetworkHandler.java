package com.example.dualinventory.network;

import com.example.dualinventory.DualInventoryMod;
import com.example.dualinventory.capability.CapabilityHandler;
import com.example.dualinventory.capability.DualInventoryData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/**
 * Networking for the mod:
 *  - C2S "swap_request": empty payload, client asks the server to swap its inventory.
 *  - S2C "sync_active": one byte (active slot ordinal), keeps the client label accurate.
 */
public final class NetworkHandler {

    private static final int PROTOCOL_VERSION = 1;

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(DualInventoryMod.id("main"))
            .networkProtocolVersion(PROTOCOL_VERSION)
            .simpleChannel()
            .play()
            .serverbound()
            .addMain(SwapInventoryPacket.class, SwapInventoryPacket.CODEC, SwapInventoryPacket::handle)
            .clientbound()
            .addMain(SyncActivePacket.class, SyncActivePacket.CODEC, SyncActivePacket::handle)
            .build();

    private NetworkHandler() {}

    /** Touching this class registers the channel (static initializer above). */
    public static void init() {
        // no-op
    }

    public static void syncActiveSlot(ServerPlayer player, DualInventoryData.Slot slot) {
        CHANNEL.send(new SyncActivePacket((byte) slot.ordinal()), PacketDistributor.PLAYER.with(player));
    }
}
