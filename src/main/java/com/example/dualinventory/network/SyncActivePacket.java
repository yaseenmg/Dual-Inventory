package com.example.dualinventory.network;

import com.example.dualinventory.capability.DualInventoryData;
import com.example.dualinventory.client.ClientDualInventoryState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** One byte (active slot ordinal): keeps the client-side [A]/[B] label accurate. */
public record SyncActivePacket(byte slot) {

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncActivePacket> CODEC =
            StreamCodec.of(
                    (buf, packet) -> buf.writeByte(packet.slot()),
                    buf -> new SyncActivePacket(buf.readByte())
            );

    public static void handle(SyncActivePacket packet, CustomPayloadEvent.Context context) {
        context.enqueueWork(() -> {
            DualInventoryData.Slot[] values = DualInventoryData.Slot.values();
            ClientDualInventoryState.setActive(values[Math.floorMod(packet.slot(), values.length)]);
        });
        context.setPacketHandled(true);
    }
}
