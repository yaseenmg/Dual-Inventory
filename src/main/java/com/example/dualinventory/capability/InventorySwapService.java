package com.example.dualinventory.capability;

import com.example.dualinventory.DualInventoryMod;
import com.example.dualinventory.compat.TrinketsCompat;
import com.example.dualinventory.compat.TravelersBackpackCompat;
import com.example.dualinventory.network.NetworkHandler;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/** The actual swap logic: the heart of the mod. */
public final class InventorySwapService {

    private InventorySwapService() {}

    public static void swap(ServerPlayer player) {
        DualInventoryData data = DualInventoryMod.get(player);

        DualInventoryData.Slot leaving = data.getActive();
        DualInventoryData.Slot entering = data.other();

        data.get(leaving).captureFrom(player.getInventory());
        data.get(entering).applyTo(player.getInventory());

        // Soft dependencies: the compat classes are only referenced inside these guards, so
        // the JVM never loads them (and never throws NoClassDefFoundError) when the optional
        // mod isn't installed.
        if (FabricLoader.getInstance().isModLoaded("travelersbackpack")) {
            data.get(leaving).travelersBackpack = TravelersBackpackCompat.capture(player);
            TravelersBackpackCompat.apply(player, data.get(entering).travelersBackpack);
        }
        if (FabricLoader.getInstance().isModLoaded("trinkets")) {
            data.get(leaving).trinketsData = TrinketsCompat.capture(player);
            TrinketsCompat.apply(player, data.get(entering).trinketsData);
        }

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
            if (slot.getType() != EquipmentSlot.Type.ARMOR) continue;
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof ArmorItem armorItem) {
                player.level().playSound(
                        null,
                        player.getX(), player.getY(), player.getZ(),
                        armorItem.getMaterial().getEquipSound(),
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
