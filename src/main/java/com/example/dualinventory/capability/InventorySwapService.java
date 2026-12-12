package com.example.dualinventory.capability;

import com.example.dualinventory.network.NetworkHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/** The actual swap logic: the heart of the mod. */
public final class InventorySwapService {

    private InventorySwapService() {}

    public static void swap(ServerPlayer player) {
        DualInventoryData data = AttachmentHandler.get(player);

        DualInventoryData.Slot leaving = data.getActive();
        DualInventoryData.Slot entering = data.other();

        data.get(leaving).captureFrom(player);
        data.get(entering).applyTo(player);

        // Optional mod integrations (soft dependencies) are hooked in here when present.

        data.setActive(entering);

        player.getInventory().setChanged();
        // Forces a full, unconditional resync to the client instead of relying on
        // broadcastChanges()' diff-based detection, which can miss direct mutations of the
        // inventory array (as this mod does) rather than normal slot-click code paths.
        player.containerMenu.sendAllDataToRemote();

        playEquipSounds(player);
        sendSwitchMessage(player, entering);
        NetworkHandler.syncActiveSlot(player, entering);
    }

    private static void playEquipSounds(ServerPlayer player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (equippable != null) {
                player.level().playSound(
                        null,
                        player.getX(), player.getY(), player.getZ(),
                        equippable.equipSound().value(),
                        SoundSource.PLAYERS,
                        1.0F, 1.0F
                );
            }
        }
    }

    private static void sendSwitchMessage(ServerPlayer player, DualInventoryData.Slot active) {
        String label = active == DualInventoryData.Slot.A ? "A" : "B";
        player.displayClientMessage(Component.translatable("dualinventory.switched", label), true);
    }
}
