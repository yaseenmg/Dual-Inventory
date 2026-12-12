package com.example.dualinventory.capability;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * A plain-data snapshot of everything a swap needs to cover: the main/hotbar slots (size
 * read dynamically - NOT hardcoded to vanilla's 36, so mods that resize the player's real
 * inventory list are fully supported), the 4 armor slots, and the offhand slot.
 * <p>
 * From 1.21.9 the player inventory no longer holds equipment itself (armor/offhand live in
 * EntityEquipment), so capture/apply work on the Player and go through
 * Inventory#getNonEquipmentItems for the main slots and get/setItemSlot for equipment.
 */
public class InventorySnapshot {

    public static final int ARMOR_SIZE = 4;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static final Codec<InventorySnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("Main").orElseGet(ArrayList::new)
                    .forGetter(s -> s.main),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("Armor").orElseGet(ArrayList::new)
                    .forGetter(s -> List.copyOf(s.armor)),
            ItemStack.OPTIONAL_CODEC.fieldOf("Offhand").orElse(ItemStack.EMPTY)
                    .forGetter(s -> s.offhand),
            ItemStack.OPTIONAL_CODEC.fieldOf("TravelersBackpack").orElse(ItemStack.EMPTY)
                    .forGetter(s -> s.travelersBackpack),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("Trinkets").orElseGet(ArrayList::new)
                    .forGetter(s -> s.trinketsData)
    ).apply(instance, InventorySnapshot::new));

    /** Sized dynamically to whatever the live main inventory contained at capture time. */
    public List<ItemStack> main = new ArrayList<>();

    public final NonNullList<ItemStack> armor = NonNullList.withSize(ARMOR_SIZE, ItemStack.EMPTY);
    public ItemStack offhand = ItemStack.EMPTY;

    /** The worn Traveler's Backpack (with its contents preserved), if that mod is installed and one was worn at capture time. */
    public ItemStack travelersBackpack = ItemStack.EMPTY;

    /** Contents of every accessory slot, in slot order, when an accessory mod integration is present. */
    public List<ItemStack> trinketsData = new ArrayList<>();

    public InventorySnapshot() {}

    private InventorySnapshot(List<ItemStack> main, List<ItemStack> armor, ItemStack offhand,
                              ItemStack travelersBackpack, List<ItemStack> trinketsData) {
        this.main = new ArrayList<>(main);
        for (int i = 0; i < ARMOR_SIZE; i++) {
            this.armor.set(i, i < armor.size() ? armor.get(i) : ItemStack.EMPTY);
        }
        this.offhand = offhand;
        this.travelersBackpack = travelersBackpack;
        this.trinketsData = new ArrayList<>(trinketsData);
    }

    /** Copies the live contents of the player's inventory into this snapshot. */
    public void captureFrom(Player player) {
        Inventory inventory = player.getInventory();
        NonNullList<ItemStack> items = inventory.getNonEquipmentItems();
        int liveMainSize = items.size();
        main = new ArrayList<>(liveMainSize);
        for (int i = 0; i < liveMainSize; i++) {
            main.add(items.get(i).copy());
        }
        for (int i = 0; i < ARMOR_SIZE; i++) {
            armor.set(i, player.getItemBySlot(ARMOR_SLOTS[i]).copy());
        }
        offhand = player.getItemBySlot(EquipmentSlot.OFFHAND).copy();
    }

    /**
     * Writes this snapshot into the player's live inventory. Every live main-inventory slot
     * is explicitly written - either the saved item, or EMPTY when this snapshot has no data
     * for that slot - so a slot is never left holding whatever was there before the swap.
     */
    public void applyTo(Player player) {
        Inventory inventory = player.getInventory();
        NonNullList<ItemStack> items = inventory.getNonEquipmentItems();
        int liveMainSize = items.size();
        for (int i = 0; i < liveMainSize; i++) {
            items.set(i, i < main.size() ? main.get(i).copy() : ItemStack.EMPTY);
        }
        for (int i = 0; i < ARMOR_SIZE; i++) {
            player.setItemSlot(ARMOR_SLOTS[i], armor.get(i).copy());
        }
        player.setItemSlot(EquipmentSlot.OFFHAND, offhand.copy());
    }

    public void copyFrom(InventorySnapshot other) {
        this.main = new ArrayList<>(other.main);
        for (int i = 0; i < ARMOR_SIZE; i++) {
            this.armor.set(i, other.armor.get(i));
        }
        this.offhand = other.offhand;
        this.travelersBackpack = other.travelersBackpack;
        this.trinketsData = new ArrayList<>(other.trinketsData);
    }
}
